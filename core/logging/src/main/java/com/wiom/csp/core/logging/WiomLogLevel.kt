package com.wiom.csp.core.logging

import android.util.Log

/**
 * Log levels in ascending priority order.
 * [androidPriority] maps to Android's Log.* constants so Timber can use them directly.
 */
enum class WiomLogLevel(
    /** Single-char symbol written to log files. */
    val symbol: Char,
    /** Android Log priority constant. */
    val androidPriority: Int,
) {
    VERBOSE('V', Log.VERBOSE),
    DEBUG('D', Log.DEBUG),
    INFO('I', Log.INFO),
    WARN('W', Log.WARN),
    ERROR('E', Log.ERROR);

    companion object {
        fun fromAndroidPriority(priority: Int): WiomLogLevel? =
            entries.firstOrNull { it.androidPriority == priority }

        fun fromName(name: String): WiomLogLevel? =
            entries.firstOrNull { it.name.equals(name, ignoreCase = true) }
    }
}
