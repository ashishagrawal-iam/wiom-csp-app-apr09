package com.wiom.csp.core.logging

import timber.log.Timber

/**
 * [Timber.Tree] that writes formatted entries to rolling log files via [WiomRollingFileWriter].
 *
 * Gate checks happen on every [log] call so RC changes take effect immediately
 * without restarting the app — just call [updateGate] after a remote config fetch.
 */
internal class WiomFileTree(
    private var gate: WiomLogGate,
    private val writer: WiomRollingFileWriter,
    private var cspId: String?,
    private val sessionId: String,
) : Timber.Tree() {

    fun updateCspId(id: String?) {
        cspId = id
    }

    fun updateGate(newGate: WiomLogGate) {
        gate = newGate
    }

    override fun isLoggable(tag: String?, priority: Int): Boolean {
        if (!gate.isFileLoggingEnabled()) return false
        if (!gate.isEnabledForCsp(cspId)) return false
        val level = WiomLogLevel.fromAndroidPriority(priority) ?: return false
        return level.androidPriority >= gate.minFileLevel().androidPriority
    }

    override fun log(priority: Int, tag: String?, message: String, t: Throwable?) {
        val level = WiomLogLevel.fromAndroidPriority(priority) ?: return
        // Ensure every file entry carries the prefix — even bare Timber.e() calls
        // that didn't go through WiomLog still land here with their raw tag.
        val effectiveTag = tag?.let {
            if (it.startsWith(WiomLog.PREFIX)) it else "${WiomLog.PREFIX}$it"
        } ?: "${WiomLog.PREFIX}???"
        val entry = WiomLogEntry(
            timestampMs = System.currentTimeMillis(),
            level = level,
            tag = effectiveTag,
            message = message,
            throwable = t,
            cspId = cspId,
            sessionId = sessionId,
        )
        writer.write(WiomLogFormatter.formatEntry(entry))
    }
}
