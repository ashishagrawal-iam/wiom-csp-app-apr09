package com.wiom.csp.core.logging

import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings

/**
 * Firebase Remote Config-backed [WiomLogGate].
 *
 * Startup flow:
 *  1. [WiomLogManager.init] is called → `RcLogGate` is already the active gate.
 *  2. RC in-code defaults are set (matches our [@Volatile] field defaults) so that
 *     `getBoolean(key)` works correctly even before the first fetch completes.
 *  3. Any values *already activated* from a previous session's fetch are applied
 *     synchronously inside the `setDefaultsAsync` callback.
 *  4. [WiomLogManager.init] calls [startFetch]; on success, fresh RC values are
 *     applied and `onActivated` is invoked so [WiomLogManager.updateGate] can
 *     signal [WiomFileTree] that the gate has refreshed.
 *
 * RC console keys  (add these in Firebase → Remote Config):
 *   wiom_logging_logcat_enabled   → boolean   default false (debug override: true)
 *   wiom_logging_file_enabled     → boolean   default false (debug override: true)
 *   wiom_logging_allowed_csp_ids  → string    "*" for all, or "id1,id2" for specific
 *   wiom_logging_min_logcat_level → string    VERBOSE/DEBUG/INFO/WARN/ERROR
 *   wiom_logging_min_file_level   → string    VERBOSE/DEBUG/INFO/WARN/ERROR
 *
 * Example: enable file logging for CSP 42 on prod without a new APK:
 *   wiom_logging_file_enabled    = true
 *   wiom_logging_allowed_csp_ids = "42"
 */
internal class RcLogGate(
    private val rc: FirebaseRemoteConfig,
) : WiomLogGate {

    // Safe defaults — used immediately at startup before RC fetch resolves.
    // On debug: logging fully on. On release: everything off until RC says otherwise.
    @Volatile private var logcatEnabled: Boolean = BuildConfig.DEBUG
    @Volatile private var fileEnabled: Boolean = BuildConfig.DEBUG
    @Volatile private var allowedCspIds: Set<String> = if (BuildConfig.DEBUG) setOf("*") else emptySet()
    @Volatile private var minLogcat: WiomLogLevel = WiomLogLevel.VERBOSE
    @Volatile private var minFile: WiomLogLevel = WiomLogLevel.DEBUG

    init {
        // Push in-code defaults so RC reads return sensible values on first install
        // (before the first network fetch). The addOnCompleteListener callback then
        // applies whatever is already activated from a previous session's fetch.
        rc.setConfigSettingsAsync(
            FirebaseRemoteConfigSettings.Builder()
                .setMinimumFetchIntervalInSeconds(if (BuildConfig.DEBUG) 0L else 3600L)
                .build()
        )
        rc.setDefaultsAsync(buildDefaultsMap()).addOnCompleteListener {
            applyActiveValues()
        }
    }

    /**
     * Kicks off a background RC fetch + activate.
     * [onActivated] is called on the main thread when fresh values are applied.
     * Failures are silently swallowed — the current in-memory values remain active.
     */
    fun startFetch(onActivated: () -> Unit) {
        rc.fetchAndActivate().addOnCompleteListener { task ->
            if (task.isSuccessful) {
                applyActiveValues()
                onActivated()
            }
            // On failure: keep current values — no crash, no noise.
        }
    }

    // ── WiomLogGate ──────────────────────────────────────────────────────────

    override fun isLogcatEnabled(): Boolean = logcatEnabled

    override fun isFileLoggingEnabled(): Boolean = fileEnabled

    override fun isEnabledForCsp(cspId: String?): Boolean =
        "*" in allowedCspIds || (cspId != null && cspId in allowedCspIds)

    override fun minLogcatLevel(): WiomLogLevel = minLogcat

    override fun minFileLevel(): WiomLogLevel = minFile

    // ── Internal ─────────────────────────────────────────────────────────────

    private fun applyActiveValues() {
        logcatEnabled = rc.getBoolean(KEY_LOGCAT_ENABLED)
        fileEnabled = rc.getBoolean(KEY_FILE_ENABLED)
        val raw = rc.getString(KEY_ALLOWED_CSP_IDS)
        allowedCspIds = raw.split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .toSet()
        minLogcat = WiomLogLevel.fromName(rc.getString(KEY_MIN_LOGCAT_LEVEL))
            ?: WiomLogLevel.VERBOSE
        minFile = WiomLogLevel.fromName(rc.getString(KEY_MIN_FILE_LEVEL))
            ?: WiomLogLevel.DEBUG
    }

    private fun buildDefaultsMap(): Map<String, Any> = mapOf(
        KEY_LOGCAT_ENABLED to BuildConfig.DEBUG,
        KEY_FILE_ENABLED to BuildConfig.DEBUG,
        KEY_ALLOWED_CSP_IDS to if (BuildConfig.DEBUG) "*" else "",
        KEY_MIN_LOGCAT_LEVEL to "VERBOSE",
        KEY_MIN_FILE_LEVEL to "DEBUG",
    )

    companion object {
        const val KEY_LOGCAT_ENABLED    = "wiom_logging_logcat_enabled"
        const val KEY_FILE_ENABLED      = "wiom_logging_file_enabled"
        const val KEY_ALLOWED_CSP_IDS   = "wiom_logging_allowed_csp_ids"
        const val KEY_MIN_LOGCAT_LEVEL  = "wiom_logging_min_logcat_level"
        const val KEY_MIN_FILE_LEVEL    = "wiom_logging_min_file_level"
    }
}
