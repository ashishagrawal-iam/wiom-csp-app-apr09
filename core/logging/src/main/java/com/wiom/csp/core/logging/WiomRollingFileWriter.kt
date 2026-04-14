package com.wiom.csp.core.logging

import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Non-blocking, sequential file writer for log entries.
 *
 * Entries are enqueued onto an unlimited [Channel] and consumed on a single
 * [Dispatchers.IO] coroutine — the calling thread is never blocked, and writes
 * are always serialized (no concurrent file access).
 *
 * Rolling behaviour:
 *   - A new file is opened when the current file reaches [WiomLogConfig.maxFileSizeBytes].
 *   - Oldest files are deleted when the count exceeds [WiomLogConfig.maxFiles].
 *   - File names: `wiom_YYYYMMDD_HHmmss_SSS.log` — naturally sortable.
 */
internal class WiomRollingFileWriter(
    context: Context,
    private val config: WiomLogConfig,
) {
    private val logsDir = File(context.filesDir, config.logsDirName).also { it.mkdirs() }
    private val channel = Channel<String>(Channel.UNLIMITED)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private var currentFile: File? = null
    private var currentWriter: FileWriter? = null

    init {
        scope.launch { consumeLoop() }
    }

    /** Enqueue [text] for writing. Never blocks. Safe to call from any thread. */
    fun write(text: String) {
        channel.trySend(text)
    }

    /** Returns all log files in the log directory, sorted oldest-first by name. */
    fun getAllLogFiles(): List<File> =
        logsDir.listFiles()
            ?.filter { it.extension == "log" }
            ?.sortedBy { it.name }
            ?: emptyList()

    fun close() {
        channel.close()
        currentWriter?.runCatching { flush(); close() }
    }

    // ── Internal ─────────────────────────────────────────────────────────────

    private suspend fun consumeLoop() {
        for (text in channel) {
            try {
                ensureWriterReady()
                currentWriter?.apply {
                    write(text)
                    write("\n")
                    flush()
                }
                rotateIfNeeded()
            } catch (_: Exception) {
                // Never let a write failure propagate — logging must not crash the app.
                currentWriter = null
                currentFile = null
            }
        }
    }

    private fun ensureWriterReady() {
        if (currentWriter == null || currentFile?.exists() == false) {
            openNewFile()
        }
    }

    private fun openNewFile() {
        currentWriter?.runCatching { flush(); close() }
        val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss_SSS", Locale.US).format(Date())
        val file = File(logsDir, "wiom_$timestamp.log")
        currentFile = file
        currentWriter = FileWriter(file, /* append = */ true)
        pruneOldFiles()
    }

    private fun rotateIfNeeded() {
        val file = currentFile ?: return
        if (file.length() >= config.maxFileSizeBytes) {
            currentWriter?.runCatching { flush(); close() }
            currentWriter = null
            currentFile = null
            // Next write will call ensureWriterReady → openNewFile
        }
    }

    private fun pruneOldFiles() {
        val files = logsDir.listFiles()
            ?.filter { it.extension == "log" }
            ?.sortedBy { it.name }
            ?: return
        if (files.size > config.maxFiles) {
            files.take(files.size - config.maxFiles).forEach { it.delete() }
        }
    }
}
