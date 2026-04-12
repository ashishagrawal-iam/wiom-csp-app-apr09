package com.wiom.csp.feature.installation.config

import com.jcraft.jsch.ChannelExec
import com.jcraft.jsch.JSch
import com.jcraft.jsch.Session
import com.wiom.csp.core.model.installation.DeviceType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import timber.log.Timber
import java.io.ByteArrayOutputStream
import javax.inject.Inject
import javax.inject.Singleton

/**
 * SSH client helper for Wiom router internet verification (Step 5b).
 *
 * Replaces Flutter's `dartssh2` [SSHClient] + [SSHSocket.connect].
 * Uses JSch (com.github.mwiede:jsch) which supports RSA private keys
 * and password authentication.
 *
 * Authentication strategy per device type (mirrors [PingConfigRunner._buildSshClient]):
 *   GX (type 2) → private key PEM + passphrase "smortsecurity", user "wiom"
 *   SY (type 1) → password auth, user "wiom", password "wiom@SY2023*"
 *   TP (type 0) → private key PEM + passphrase "avengers", user "root"
 *
 * Usage:
 *   val result = sshHelper.ping(host, port, deviceType)
 *   if (result.internetReady) { ... }
 */
@Singleton
class SshHelper @Inject constructor() {

    companion object {
        private const val TAG = "SshHelper"

        /**
         * Ping command mirrored from PingConfigRunner:
         * Try 8.8.8.8 first; fall back to 1.1.1.1. Echo exit code for reliable parse.
         */
        private const val PING_COMMAND =
            "ping -c 1 -W 5 8.8.8.8 || ping -c 1 -W 5 1.1.1.1; echo EXIT_CODE:\$?"

        private const val CONNECT_TIMEOUT_MS = 5_000
        private const val COMMAND_TIMEOUT_MS = 20_000
    }

    /**
     * Connects to the router via SSH and runs a WAN ping to verify internet.
     * Returns [PingResult.internetReady] = true when output contains "EXIT_CODE:0".
     *
     * Mirrors [PingConfigRunner._pingPhase] inner loop body (single attempt):
     *   WiFiForIoTPlugin.forceWifiUsage(true) is the caller's responsibility —
     *   [WifiHelper.bindProcessToWifi] must be called before this function.
     *
     * @param host       Router IP — [RouterSecrets.SSH_HOST]
     * @param port       SSH port — [RouterSecrets.SSH_PORT]
     * @param deviceType One of [DeviceType] constants (GX=2, SY=1, TP=0)
     */
    suspend fun ping(
        host: String = RouterSecrets.SSH_HOST,
        port: Int = RouterSecrets.SSH_PORT,
        deviceType: Int,
    ): PingResult = withContext(Dispatchers.IO) {
        var session: Session? = null
        var channel: ChannelExec? = null
        try {
            Timber.d("$TAG: ping → connecting TCP $host:$port (deviceType=$deviceType)")
            session = buildSession(host, port, deviceType)
            session.connect(CONNECT_TIMEOUT_MS)
            Timber.d("$TAG: ping → SSH authenticated, running ping command")

            channel = session.openChannel("exec") as ChannelExec
            channel.setCommand(PING_COMMAND)
            val output = ByteArrayOutputStream()
            channel.outputStream = output
            channel.connect(CONNECT_TIMEOUT_MS)

            // Poll until channel closes or command timeout reached.
            val deadline = System.currentTimeMillis() + COMMAND_TIMEOUT_MS
            while (!channel.isClosed && System.currentTimeMillis() < deadline) {
                delay(200)
            }

            val result = output.toString(Charsets.UTF_8.name())
            Timber.d("$TAG: ping → output: ${result.take(200)}")

            if (result.contains("EXIT_CODE:0")) {
                Timber.d("$TAG: ping → internet verified (EXIT_CODE:0)")
                PingResult(internetReady = true, output = result)
            } else {
                Timber.d("$TAG: ping → ping failed, output=${result.take(200)}")
                PingResult(internetReady = false, output = result)
            }
        } catch (e: Exception) {
            val stage = if (session?.isConnected == true) "ssh_run" else "tcp_connect"
            Timber.w(e, "$TAG: ping [$stage] ${e.javaClass.simpleName}: ${e.message?.take(200)}")
            PingResult(internetReady = false, error = e)
        } finally {
            try { channel?.disconnect() } catch (_: Exception) {}
            try { session?.disconnect() } catch (_: Exception) {}
        }
    }

    // ── Private helpers ────────────────────────────────────────────────────────

    /**
     * Builds a [Session] with the appropriate auth for the given device type.
     * Mirrors [PingConfigRunner._buildSshClient].
     */
    private fun buildSession(host: String, port: Int, deviceType: Int): Session {
        val jsch = JSch()
        return when (deviceType) {
            DeviceType.GX -> {
                jsch.addIdentity(
                    "gx_router",
                    RouterSecrets.GX_PRIVATE_KEY_PEM.trimIndent().toByteArray(),
                    null, // public key — not needed when PEM contains both
                    RouterSecrets.GX_SSH_PASSPHRASE.toByteArray(),
                )
                val session = jsch.getSession(RouterSecrets.GX_SSH_USER, host, port)
                session.applyCommonConfig()
                session
            }
            DeviceType.SY -> {
                val session = jsch.getSession(RouterSecrets.SY_SSH_USER, host, port)
                session.setPassword(RouterSecrets.SY_SSH_PASSWORD)
                session.applyCommonConfig()
                session
            }
            else -> {
                // TP-Link (DeviceType.TP = 0) and any unrecognised type
                jsch.addIdentity(
                    "tp_router",
                    RouterSecrets.TP_PRIVATE_KEY_PEM.trimIndent().toByteArray(),
                    null,
                    RouterSecrets.TP_SSH_PASSPHRASE.toByteArray(),
                )
                val session = jsch.getSession(RouterSecrets.TP_SSH_USER, host, port)
                session.applyCommonConfig()
                session
            }
        }
    }

    private fun Session.applyCommonConfig() {
        // Disable host key checking — the router is on a private local network.
        setConfig("StrictHostKeyChecking", "no")
        setConfig("PreferredAuthentications", "publickey,password")
    }
}

/**
 * Result of a single SSH ping attempt.
 * [internetReady] == true when EXIT_CODE:0 was seen in the output.
 */
data class PingResult(
    val internetReady: Boolean,
    val output: String = "",
    val error: Exception? = null,
)
