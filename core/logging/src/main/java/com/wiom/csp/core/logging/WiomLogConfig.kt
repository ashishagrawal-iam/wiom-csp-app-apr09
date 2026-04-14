package com.wiom.csp.core.logging

/**
 * Configures file-rolling behaviour and log level thresholds.
 *
 * Rolling math:
 *   maxFiles = maxTotalSizeBytes / maxFileSizeBytes  (floored, minimum 1)
 *
 * Example defaults → 10 MB total / 1 MB per file = 10 rolling files.
 * Adjust [maxFileSizeBytes] to get more, finer-grained files or fewer large ones.
 */
data class WiomLogConfig(
    /** Max size of a single log file before rotation. Default: 1 MB. */
    val maxFileSizeBytes: Long = 1L * 1024 * 1024,

    /** Max total size of all log files combined. Default: 10 MB. */
    val maxTotalSizeBytes: Long = 10L * 1024 * 1024,

    /** Subdirectory name inside Context.filesDir where log files live. */
    val logsDirName: String = "wiom_logs",

    /** Minimum level written to log files. */
    val minFileLogLevel: WiomLogLevel = WiomLogLevel.DEBUG,

    /** Minimum level written to logcat (only used when logcat is enabled). */
    val minLogcatLevel: WiomLogLevel = WiomLogLevel.VERBOSE,
) {
    /** Derived: how many rolling files to keep. */
    val maxFiles: Int
        get() = (maxTotalSizeBytes / maxFileSizeBytes).toInt().coerceAtLeast(1)
}
