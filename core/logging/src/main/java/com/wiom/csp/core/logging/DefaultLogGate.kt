package com.wiom.csp.core.logging

/**
 * Default [WiomLogGate] implementation.
 *
 * Debug builds: logcat + file logging both active, all CSP IDs allowed.
 * Release builds: everything off — override with a Firebase RC-backed gate to
 *   re-enable per-CSP without a new APK.
 */
class DefaultLogGate : WiomLogGate {

    override fun isLogcatEnabled(): Boolean = BuildConfig.DEBUG

    override fun isFileLoggingEnabled(): Boolean = BuildConfig.DEBUG

    /**
     * On debug, all CSP IDs are allowed.
     * On release this returns false; the RC-backed gate overrides this to
     * allow specific CSP IDs via the `wiom_logging_allowed_csp_ids` key.
     */
    override fun isEnabledForCsp(cspId: String?): Boolean = BuildConfig.DEBUG

    override fun minLogcatLevel(): WiomLogLevel = WiomLogLevel.VERBOSE

    override fun minFileLevel(): WiomLogLevel = WiomLogLevel.DEBUG
}
