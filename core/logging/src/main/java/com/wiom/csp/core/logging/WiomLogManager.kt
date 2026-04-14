package com.wiom.csp.core.logging

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Singleton that owns the logging infrastructure lifecycle.
 *
 * Call [init] once from [Application.onCreate] — it plants the appropriate
 * Timber trees and writes the session header to the log file.
 *
 * After Firebase Remote Config fetches, call [updateGate] to swap in the
 * RC-backed implementation so the new policy takes effect immediately.
 *
 * After a successful login, call [setCspId] so per-CSP gating and log
 * file context are both updated.
 */
@Singleton
class WiomLogManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val config: WiomLogConfig,
    private val gate: WiomLogGate,
) {
    private val sessionId: String = UUID.randomUUID().toString().take(8).uppercase()

    private var fileWriter: WiomRollingFileWriter? = null
    private var fileTree: WiomFileTree? = null

    /**
     * Plants Timber trees and writes the session header.
     * Must be called exactly once, before any logging occurs.
     *
     * @param appVersion  e.g. `BuildConfig.VERSION_NAME`
     * @param versionCode e.g. `BuildConfig.VERSION_CODE`
     * @param flavor      e.g. `BuildConfig.FLAVOR`
     * @param buildType   e.g. `BuildConfig.BUILD_TYPE`
     * @param cspId       CSP ID if already known at startup (e.g. restored session); null otherwise
     */
    fun init(
        appVersion: String,
        versionCode: Int,
        flavor: String,
        buildType: String,
        cspId: String? = null,
    ) {
        // Logcat tree — let gate decide (debug=on, release=off by default)
        if (gate.isLogcatEnabled()) {
            timber.log.Timber.plant(timber.log.Timber.DebugTree())
        }

        // File tree — always planted so the gate can activate it on prod via RC
        val writer = WiomRollingFileWriter(context, config)
        fileWriter = writer

        val tree = WiomFileTree(
            gate = gate,
            writer = writer,
            cspId = cspId,
            sessionId = sessionId,
        )
        fileTree = tree
        timber.log.Timber.plant(tree)

        // Session header lands at the top of the first (or current) log file
        writer.write(
            WiomLogFormatter.formatSessionHeader(
                appVersion = appVersion,
                versionCode = versionCode,
                flavor = flavor,
                buildType = buildType,
                cspId = cspId,
                sessionId = sessionId,
            )
        )

        // Trigger a background RC fetch. When fresh values land, updateGate re-signals
        // WiomFileTree so the new policy takes effect on the very next log call.
        (gate as? RcLogGate)?.startFetch { updateGate(gate) }
    }

    /**
     * Update the active CSP ID — call after a successful login or session restore.
     * Subsequent log entries will carry the new ID, and per-CSP gate checks will
     * re-evaluate against the updated value.
     */
    fun setCspId(cspId: String?) {
        fileTree?.updateCspId(cspId)
    }

    /**
     * Swap in a new [WiomLogGate] — call after Firebase RC fetch completes.
     * The change takes effect on the very next log call; no restart required.
     */
    fun updateGate(newGate: WiomLogGate) {
        fileTree?.updateGate(newGate)
    }

    /**
     * Returns all on-device log files, sorted oldest-first.
     * Pass these to a share intent or upload to a server for remote diagnosis.
     */
    fun getLogFiles(): List<File> = fileWriter?.getAllLogFiles() ?: emptyList()
}
