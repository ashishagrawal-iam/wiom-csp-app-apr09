package com.wiom.csp.feature.installation.config

import com.wiom.csp.core.data.repository.InstallationRepository
import com.wiom.csp.core.model.installation.ConfigPhase
import com.wiom.csp.core.model.installation.DeviceType
import kotlinx.coroutines.delay
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Sequential router-internet verification orchestrator (Step 5b).
 *
 * Direct Android port of Flutter's [PingConfigRunner.processConfigV2]:
 * ─────────────────────────────────────────────────────────────────────────────
 *  Phase 1 — WiFi (mirrors _wifiPhase)
 *    • 20 s initial silence on first reconnect (router WiFi stack restart)
 *    • Scan every 3 s; double-confirm any BSSID hit to filter ghost detections
 *    • AP-detect timeout: 75 s (GX/SY) / 120 s (TP-Link)
 *    • Connect attempts: 3 (GX/SY) / 5 (TP-Link)
 *    • Per-attempt BSSID poll window: 15 s
 *
 *  Phase 2 — SSH ping (mirrors _pingPhase)
 *    • Initial wait before first SSH: 20 s (GX/SY) / 60 s (TP-Link)
 *    • Max SSH ping attempts: 6 (GX/SY) / 8 (TP-Link)
 *    • Between attempts: 10 s delay
 *    • Command: "ping -c 1 -W 5 8.8.8.8 || ping -c 1 -W 5 1.1.1.1; echo EXIT_CODE:$?"
 *    • forceWifiUsage(true) = [WifiHelper.bindProcessToWifi] before each SSH connect
 *    • forceWifiUsage(false) = [WifiHelper.releaseWifiBinding] after ping success
 * ─────────────────────────────────────────────────────────────────────────────
 *
 * Budget: 298 s (DEFAULT_CONFIGURATION_TIMER in Flutter).
 * The outer loop retries Phase 1 + 2 until budget is exhausted or success.
 *
 * Concurrency: suspending function — run in [viewModelScope].
 * The caller cancels via [kotlinx.coroutines.Job.cancel]; the suspension points
 * inside cooperate with coroutine cancellation automatically.
 *
 * @param wifiHelper  WiFi scan + connect (Android WifiManager / ConnectivityManager).
 * @param sshHelper   SSH client (JSch).
 * @param repository  For [validateMac] — maps visible networks → target BSSID.
 */
@Singleton
class RouterConfigOrchestrator @Inject constructor(
    private val wifiHelper: WifiHelper,
    private val sshHelper: SshHelper,
    private val repository: InstallationRepository,
) {
    companion object {
        const val BUDGET_SECONDS = 298

        // ── WiFi phase constants ────────────────────────────────────────────
        private const val AP_DETECT_SECONDS_NONTP = 75
        private const val AP_DETECT_SECONDS_TP = 120
        private const val CONNECT_ATTEMPTS_NONTP = 3
        private const val CONNECT_ATTEMPTS_TP = 5
        private const val CONNECT_CONFIRM_WINDOW_MS = 15_000L
        private const val SCAN_POLL_DELAY_MS = 3_000L
        private const val INITIAL_SILENCE_MS = 20_000L

        // ── SSH ping phase constants ────────────────────────────────────────
        private const val MAX_PING_ATTEMPTS_NONTP = 6
        private const val MAX_PING_ATTEMPTS_TP = 8
        private const val PING_INITIAL_WAIT_MS_NONTP = 20_000L
        private const val PING_INITIAL_WAIT_MS_TP = 60_000L
        private const val PING_DELAY_MS = 10_000L

        private const val TAG = "RouterConfigOrchestrator"
    }

    /**
     * Entry point. Call from [InstallationViewModel.launchOrchestratorIfNeeded].
     *
     * Returns true if WAN internet was verified (EXIT_CODE:0 from SSH ping).
     * Returns false if budget exhausted, an error occurred, or [shouldStop] returned true.
     *
     * [taskId]       — installation task ID (for validateMac API)
     * [deviceId]     — router serial ID
     * [mac]          — router MAC (from InventoryModel, for validateMac)
     * [deviceType]   — [DeviceType] constant
     * [protocol]     — "pppoe" | "static" | "dhcp" (for validateMac)
     * [onProgress]   — called whenever phase or countdown changes (update UI state)
     * [shouldStop]   — returns true when user cancels / ViewModel is cleared
     */
    suspend fun run(
        taskId: String,
        deviceId: String,
        mac: String,
        deviceType: Int,
        protocol: String,
        onProgress: (phase: ConfigPhase, progressText: String, countdown: Int) -> Unit,
        shouldStop: () -> Boolean,
    ): Boolean {
        val isNonTp = deviceType == DeviceType.GX || deviceType == DeviceType.SY
        val deadline = System.currentTimeMillis() + BUDGET_SECONDS * 1_000L
        var countdown = BUDGET_SECONDS

        // forceWifiUsage(true) — bind process to WiFi for the whole config flow.
        wifiHelper.bindProcessToWifi()

        Timber.d("$TAG: starting budget=${BUDGET_SECONDS}s deviceType=$deviceType isNonTp=$isNonTp")

        // ── Step 1: Scan + validateMac → get target BSSID ────────────────────

        onProgress(ConfigPhase.SCANNING_WIFI, "Scanning for router network…", countdown)
        if (shouldStop()) return false

        val networks = try {
            wifiHelper.scanNetworks()
        } catch (e: Exception) {
            Timber.w(e, "$TAG: WiFi scan threw — continuing with empty list")
            emptyList()
        }

        val bssid: String = repository.validateMac(
            taskId = taskId,
            deviceId = deviceId,
            mac = mac,
            networks = networks,
            protocol = protocol,
        ).getOrElse { e ->
            Timber.w(e, "$TAG: validateMac failed — using MAC as fallback BSSID")
            mac.lowercase()
        }

        Timber.d("$TAG: target BSSID = $bssid (${networks.size} networks scanned)")

        if (bssid.isBlank()) {
            Timber.e("$TAG: empty BSSID after validateMac — aborting")
            onProgress(ConfigPhase.FAILED, "Could not identify router network.", countdown)
            return false
        }

        // ── Outer loop: WiFi phase → SSH ping phase ──────────────────────────

        var silenceDone = false
        var isInternetReady = false

        while (!isInternetReady && !shouldStop()) {
            countdown = ((deadline - System.currentTimeMillis()) / 1_000).toInt().coerceAtLeast(0)
            if (countdown <= 1) {
                Timber.d("$TAG: budget exhausted in outer loop")
                break
            }

            // Phase 1 — WiFi connect
            val (connected, updatedSilence) = wifiPhase(
                bssid = bssid,
                deadline = deadline,
                isNonTp = isNonTp,
                silenceDone = silenceDone,
                onProgress = { phase, text ->
                    countdown = ((deadline - System.currentTimeMillis()) / 1_000).toInt().coerceAtLeast(0)
                    onProgress(phase, text, countdown)
                },
                shouldStop = shouldStop,
            )
            silenceDone = updatedSilence

            if (!connected || shouldStop()) break

            countdown = ((deadline - System.currentTimeMillis()) / 1_000).toInt().coerceAtLeast(0)
            if (countdown <= 1) {
                Timber.d("$TAG: budget exhausted before SSH phase")
                break
            }

            // Phase 2 — SSH ping
            isInternetReady = pingPhase(
                bssid = bssid,
                deadline = deadline,
                isNonTp = isNonTp,
                deviceType = deviceType,
                onProgress = { text ->
                    countdown = ((deadline - System.currentTimeMillis()) / 1_000).toInt().coerceAtLeast(0)
                    onProgress(ConfigPhase.SSH_PING, text, countdown)
                },
                shouldStop = shouldStop,
            )

            if (!isInternetReady && !shouldStop()) {
                Timber.d("$TAG: SSH ping exhausted — re-checking WiFi (loop back)")
            }
        }

        if (isInternetReady) {
            // Release WiFi binding so subsequent API calls go via mobile data.
            wifiHelper.releaseWifiBinding()
            onProgress(ConfigPhase.SUCCESS, "Internet verified.", countdown)
            Timber.d("$TAG: internet verified — binding released")
        } else {
            onProgress(ConfigPhase.FAILED, "Could not verify internet connectivity.", countdown)
            Timber.d("$TAG: budget exhausted or stopped — isInternetReady=false")
        }

        wifiHelper.cleanup()
        return isInternetReady
    }

    // ── Phase 1: WiFi connect (mirrors PingConfigRunner._wifiPhase) ───────────
    //
    // Returns Pair(connected, silenceDone) — silenceDone is threaded across outer
    // loop iterations so the 20 s silence fires only on the first reconnect.

    private suspend fun wifiPhase(
        bssid: String,
        deadline: Long,
        isNonTp: Boolean,
        silenceDone: Boolean,
        onProgress: (ConfigPhase, String) -> Unit,
        shouldStop: () -> Boolean,
    ): Pair<Boolean, Boolean> {
        val currentBssid = wifiHelper.getCurrentBssid()
        val onTarget = currentBssid?.lowercase() == bssid.lowercase()

        if (onTarget) {
            Timber.d("$TAG: WiFi already on target BSSID ($currentBssid), skipping reconnect")
            return Pair(true, true)
        }

        onProgress(ConfigPhase.SCANNING_WIFI, "Detecting router WiFi…")

        val apDetectMs = (if (isNonTp) AP_DETECT_SECONDS_NONTP else AP_DETECT_SECONDS_TP) * 1_000L
        val maxConnectAttempts = if (isNonTp) CONNECT_ATTEMPTS_NONTP else CONNECT_ATTEMPTS_TP
        var connected = false
        var silenceDoneLocal = silenceDone

        connectLoop@ while (!connected && !shouldStop() && System.currentTimeMillis() < deadline) {

            // 20 s initial silence — only on first reconnect (router WiFi stack restart).
            if (!silenceDoneLocal) {
                Timber.d("$TAG: WiFi: 20 s silence (router WiFi stack restarting)")
                delay(INITIAL_SILENCE_MS)
                silenceDoneLocal = true
                if (System.currentTimeMillis() >= deadline) break@connectLoop
            }

            // Scan loop: poll every 3 s + double-confirm to filter ghost hits.
            val apDeadline = System.currentTimeMillis() + apDetectMs
            var apDetected = false
            var firstHitSeen = false
            var latestScan: List<Map<String, String>> = emptyList()

            scanLoop@ while (!apDetected &&
                System.currentTimeMillis() < apDeadline &&
                System.currentTimeMillis() < deadline) {

                delay(SCAN_POLL_DELAY_MS)
                try {
                    latestScan = wifiHelper.scanNetworks()
                } catch (_: Exception) {
                    continue@scanLoop
                }
                onProgress(ConfigPhase.SCANNING_WIFI, "Scanning… (${latestScan.size} networks)")

                val found = latestScan.any { n ->
                    n["bssid"]?.lowercase() == bssid.lowercase()
                }

                if (found) {
                    if (!firstHitSeen) {
                        firstHitSeen = true
                        Timber.d("$TAG: WiFi: first hit — double-confirming in 3 s")
                        delay(SCAN_POLL_DELAY_MS)
                        try {
                            val confirmScan = wifiHelper.scanNetworks()
                            val stillThere = confirmScan.any { n ->
                                n["bssid"]?.lowercase() == bssid.lowercase()
                            }
                            if (stillThere) {
                                latestScan = confirmScan
                                apDetected = true
                                Timber.d("$TAG: WiFi: BSSID double-confirmed — AP stable")
                            } else {
                                Timber.d("$TAG: WiFi: ghost hit — AP vanished on confirm")
                                firstHitSeen = false
                            }
                        } catch (_: Exception) {
                            firstHitSeen = false
                        }
                    }
                } else {
                    firstHitSeen = false
                }
            } // end scanLoop

            if (!apDetected) {
                Timber.d("$TAG: WiFi: target BSSID not detected in ${if (isNonTp) AP_DETECT_SECONDS_NONTP else AP_DETECT_SECONDS_TP}s")
                continue@connectLoop
            }

            // Find SSID for the target BSSID.
            val targetSsid = latestScan.firstOrNull { n ->
                n["bssid"]?.lowercase() == bssid.lowercase()
            }?.get("ssid") ?: ""

            if (targetSsid.isBlank()) {
                Timber.d("$TAG: WiFi: target BSSID found but SSID missing — retrying detect")
                continue@connectLoop
            }

            onProgress(ConfigPhase.CONNECTING_WIFI, "Connecting to $targetSsid…")

            // TP: 5 connect attempts; GX/SY: 3.
            for (attempt in 0 until maxConnectAttempts) {
                if (connected || shouldStop()) break

                Timber.d("$TAG: WiFi: connect attempt ${attempt + 1}/$maxConnectAttempts → $targetSsid / $bssid")
                try {
                    wifiHelper.connectToOpenNetwork(ssid = targetSsid, bssid = bssid)
                } catch (e: Exception) {
                    Timber.w(e, "$TAG: WiFi: connect threw on attempt ${attempt + 1}")
                }

                // Poll BSSID for CONNECT_CONFIRM_WINDOW_MS.
                val bssidPollDeadline = System.currentTimeMillis() + CONNECT_CONFIRM_WINDOW_MS
                while (System.currentTimeMillis() < bssidPollDeadline) {
                    delay(1_000)
                    val cur = try { wifiHelper.getCurrentBssid() } catch (_: Exception) { null }
                    if (cur?.lowercase() == bssid.lowercase()) {
                        connected = true
                        Timber.d("$TAG: WiFi: BSSID confirmed after attempt ${attempt + 1}")
                        break
                    }
                }

                if (!connected) {
                    Timber.d("$TAG: WiFi: attempt ${attempt + 1} — BSSID not confirmed in ${CONNECT_CONFIRM_WINDOW_MS / 1_000}s")
                }
            }

            if (!connected) {
                Timber.d("$TAG: WiFi: all $maxConnectAttempts attempts failed — retrying AP detection")
            }
        } // end connectLoop

        return Pair(connected, silenceDoneLocal)
    }

    // ── Phase 2: SSH ping (mirrors PingConfigRunner._pingPhase) ──────────────
    //
    // Returns true if EXIT_CODE:0 was seen. Retries up to maxPingAttempts.
    // [WifiHelper.bindProcessToWifi] is called before each SSH attempt so the
    // socket is guaranteed to be routed over WiFi (mirrors forceWifiUsage(true)).

    private suspend fun pingPhase(
        bssid: String,
        deadline: Long,
        isNonTp: Boolean,
        deviceType: Int,
        onProgress: (String) -> Unit,
        shouldStop: () -> Boolean,
    ): Boolean {
        val maxAttempts = if (isNonTp) MAX_PING_ATTEMPTS_NONTP else MAX_PING_ATTEMPTS_TP
        val initialWaitMs = if (isNonTp) PING_INITIAL_WAIT_MS_NONTP else PING_INITIAL_WAIT_MS_TP

        Timber.d("$TAG: SSH ping: starting (max $maxAttempts attempts)")

        val remaining = deadline - System.currentTimeMillis()
        if (remaining > initialWaitMs) {
            Timber.d("$TAG: SSH ping: initial wait ${initialWaitMs / 1_000}s")
            onProgress("Waiting for router to boot…")
            delay(initialWaitMs)
        } else {
            Timber.d("$TAG: SSH ping: skipping initial wait — only ${remaining / 1_000}s left")
        }

        if (shouldStop()) return false

        for (attempt in 0 until maxAttempts) {
            if (shouldStop()) return false
            if (System.currentTimeMillis() >= deadline) {
                Timber.d("$TAG: SSH ping: budget expired at attempt ${attempt + 1}")
                return false
            }

            // Check we're still on the right BSSID.
            val currentBssid = try { wifiHelper.getCurrentBssid() } catch (_: Exception) { null }
            if (currentBssid?.lowercase() != bssid.lowercase()) {
                Timber.d("$TAG: SSH ping attempt ${attempt + 1}: wrong BSSID ($currentBssid vs $bssid)")
                if (attempt < maxAttempts - 1) delay(PING_DELAY_MS)
                continue
            }

            // forceWifiUsage(true) immediately before each TCP connect.
            wifiHelper.bindProcessToWifi()

            onProgress("Verifying internet… (attempt ${attempt + 1}/$maxAttempts)")
            Timber.d("$TAG: SSH ping attempt ${attempt + 1}: bindToWifi → TCP to ${RouterSecrets.SSH_HOST}:${RouterSecrets.SSH_PORT}")

            val result = sshHelper.ping(
                host = RouterSecrets.SSH_HOST,
                port = RouterSecrets.SSH_PORT,
                deviceType = deviceType,  // GX=2 (key), SY=1 (password), TP=0 (key)
            )

            if (result.internetReady) {
                Timber.d("$TAG: SSH ping attempt ${attempt + 1}: internet verified (EXIT_CODE:0)")
                return true
            }

            Timber.d("$TAG: SSH ping attempt ${attempt + 1}: ping returned failure")
            if (attempt < maxAttempts - 1) delay(PING_DELAY_MS)
        }

        Timber.d("$TAG: SSH ping: all $maxAttempts attempts exhausted")
        return false
    }
}