package com.wiom.csp.core.logging

/**
 * Immutable snapshot of a single log event.
 *
 * [sessionId] ties the entry back to the session header written at app start,
 * allowing a log reader/LLM to group entries by session without parsing timestamps.
 */
data class WiomLogEntry(
    val timestampMs: Long,
    val level: WiomLogLevel,
    /** Full tag — may be "ClassName" or "ClassName::subTag". */
    val tag: String,
    val message: String,
    val throwable: Throwable? = null,
    val cspId: String? = null,
    val sessionId: String,
)
