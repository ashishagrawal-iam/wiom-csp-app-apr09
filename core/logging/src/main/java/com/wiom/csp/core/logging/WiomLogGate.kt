package com.wiom.csp.core.logging

/**
 * Controls whether logging is active and at what level.
 *
 * Swap the default implementation with a Firebase Remote Config-backed one
 * to enable/disable logging at runtime — including targeting specific CSP IDs
 * on prod without redeploying.
 *
 * Firebase RC keys to use (add these to your RC console):
 *   wiom_logging_logcat_enabled   → boolean, default false
 *   wiom_logging_file_enabled     → boolean, default false
 *   wiom_logging_allowed_csp_ids  → string,  comma-separated IDs or "*" for all
 *   wiom_logging_min_logcat_level → string,  VERBOSE/DEBUG/INFO/WARN/ERROR
 *   wiom_logging_min_file_level   → string,  VERBOSE/DEBUG/INFO/WARN/ERROR
 */
interface WiomLogGate {

    /**
     * Whether logcat output is active.
     * Debug default: true. Release default: false (override via RC).
     */
    fun isLogcatEnabled(): Boolean

    /**
     * Whether file logging is active.
     * Debug default: true. Release default: false (override via RC).
     */
    fun isFileLoggingEnabled(): Boolean

    /**
     * Whether logging is enabled for the given CSP ID.
     * Allows prod log activation for a specific agent without enabling it globally.
     * If [cspId] is null, falls back to build-type rule.
     */
    fun isEnabledForCsp(cspId: String?): Boolean

    /**
     * Minimum level for logcat output. Messages below this are silently dropped.
     */
    fun minLogcatLevel(): WiomLogLevel

    /**
     * Minimum level for file output.
     */
    fun minFileLevel(): WiomLogLevel
}
