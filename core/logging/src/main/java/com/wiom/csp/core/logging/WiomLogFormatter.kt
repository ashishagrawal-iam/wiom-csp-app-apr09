package com.wiom.csp.core.logging

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Converts [WiomLogEntry] instances and session metadata into human-readable
 * (and LLM-parseable) strings for file output.
 *
 * Line format:
 *   `HH:mm:ss.SSS L [TAG_________________] message`
 *   Tag column is fixed at 30 chars — shorter tags are right-padded with spaces,
 *   longer ones are truncated, so columns always align.
 *
 * ERROR entries are wrapped in fences so they stand out visually and are easy
 * to extract with a regex (`┌──── ERROR` … `└──────`).
 *
 * Session header format (written once per process start):
 *   ═══...═══
 *     WIOM CSP LOG SESSION
 *     Started : yyyy-MM-dd HH:mm:ss z
 *     App     : <version> (<code>)
 *     ...
 *   ═══...═══
 */
internal object WiomLogFormatter {

    private val timeFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.US)
    private val sessionDateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss z", Locale.US)
    private const val TAG_COLUMN_WIDTH = 30
    private const val DIVIDER = "════════════════════════════════════════════════════════════════════════════════"
    private const val ERROR_OPEN  = "┌──── ERROR ──────────────────────────────────────────────────────────────────"
    private const val ERROR_CLOSE = "└─────────────────────────────────────────────────────────────────────────────"

    fun formatSessionHeader(
        appVersion: String,
        versionCode: Int,
        flavor: String,
        buildType: String,
        cspId: String?,
        sessionId: String,
    ): String = buildString {
        appendLine(DIVIDER)
        appendLine("  WIOM CSP LOG SESSION")
        appendLine("  Started : ${sessionDateFormat.format(Date())}")
        appendLine("  App     : $appVersion ($versionCode)")
        appendLine("  Flavor  : $flavor / $buildType")
        appendLine("  CSP ID  : ${cspId ?: "unknown"}")
        appendLine("  Session : $sessionId")
        append(DIVIDER)
    }

    fun formatEntry(entry: WiomLogEntry): String = buildString {
        val time = timeFormat.format(Date(entry.timestampMs))
        val paddedTag = entry.tag.padEnd(TAG_COLUMN_WIDTH).take(TAG_COLUMN_WIDTH)

        if (entry.level == WiomLogLevel.ERROR) {
            appendLine(ERROR_OPEN)
        }

        append("$time ${entry.level.symbol} [$paddedTag] ${entry.message}")

        entry.throwable?.let { t ->
            appendLine()
            append("  ${t.javaClass.name}: ${t.message}")
            t.stackTrace.take(8).forEach { frame ->
                appendLine()
                append("    at $frame")
            }
            val cause = t.cause
            if (cause != null) {
                appendLine()
                append("  Caused by: ${cause.javaClass.name}: ${cause.message}")
                cause.stackTrace.take(4).forEach { frame ->
                    appendLine()
                    append("    at $frame")
                }
            }
        }

        if (entry.level == WiomLogLevel.ERROR) {
            appendLine()
            append(ERROR_CLOSE)
        }
    }
}
