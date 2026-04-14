package com.wiom.csp.core.logging

import timber.log.Timber

/**
 * Central logging API for the Wiom CSP app.
 *
 * ──────────────────────────────────────────────────────────────────────────────
 * USAGE — class-bound (recommended for ViewModels, Repositories, Services):
 *
 *   private val log = WiomLog.forClass<MyViewModel>()
 *   log.d("Something happened")
 *   log.d("checkout", "Cart updated")  // tag → "MyViewModel::checkout"
 *   log.e("Payment failed", throwable)
 *
 * USAGE — explicit tag (for Composables where `this` is a lambda scope):
 *
 *   val log = WiomLog.logger("HomeScreen")
 *   log.i("Rendered with ${items.size} items")
 *
 * USAGE — static, tag auto-detected from call-site class name:
 *
 *   WiomLog.d("Quick one-liner")
 *   WiomLog.e("Oops", throwable)
 *
 * USAGE — static, explicit tag:
 *
 *   WiomLog.d("SomeTag", "Explicit message")
 * ──────────────────────────────────────────────────────────────────────────────
 *
 * Tag format: `"ClassName"` or `"ClassName::subTag"` (double-colon separator).
 * The tag column in log files is fixed at 30 chars so entries always align.
 */
object WiomLog {

    /** Create a logger bound to [T]'s simple class name. */
    inline fun <reified T : Any> forClass(): BoundWiomLog =
        BoundWiomLog(T::class.java.simpleName)

    /** Create a logger with an explicit tag — use for Composables. */
    fun logger(tag: String): BoundWiomLog = BoundWiomLog(tag)

    // ── Static helpers — tag auto-inferred from call-site ────────────────────

    fun v(message: String) = Timber.tag(autoTag()).v(message)
    fun d(message: String) = Timber.tag(autoTag()).d(message)
    fun i(message: String) = Timber.tag(autoTag()).i(message)
    fun w(message: String) = Timber.tag(autoTag()).w(message)
    fun e(message: String, t: Throwable? = null) {
        val tag = autoTag()
        if (t != null) Timber.tag(tag).e(t, message) else Timber.tag(tag).e(message)
    }

    // ── Static helpers — explicit tag ────────────────────────────────────────

    fun v(tag: String, message: String) = Timber.tag(tag).v(message)
    fun d(tag: String, message: String) = Timber.tag(tag).d(message)
    fun i(tag: String, message: String) = Timber.tag(tag).i(message)
    fun w(tag: String, message: String) = Timber.tag(tag).w(message)
    fun e(tag: String, message: String, t: Throwable? = null) {
        if (t != null) Timber.tag(tag).e(t, message) else Timber.tag(tag).e(message)
    }

    /**
     * Walks the current thread's stacktrace to find the first frame that isn't
     * inside [WiomLog], [BoundWiomLog], [Timber], or [Thread] itself.
     * Returns the simple class name of that frame (inner class `$` stripped).
     * Falls back to `"WiomApp"` if the stack is unexpectedly shallow.
     */
    fun autoTag(): String {
        val self = WiomLog::class.java.name
        val bound = BoundWiomLog::class.java.name
        return Thread.currentThread().stackTrace
            .firstOrNull { frame ->
                !frame.className.startsWith(self) &&
                !frame.className.startsWith(bound) &&
                !frame.className.startsWith("java.lang.Thread") &&
                !frame.className.startsWith("timber.log")
            }
            ?.className
            ?.substringAfterLast('.')
            ?.substringBefore('$')
            ?: "WiomApp"
    }
}

/**
 * A logger pre-bound to [baseTag].
 *
 * Calling `log.d("subTag", "msg")` emits tag `"baseTag::subTag"` so log-file
 * searches can narrow to a specific flow without losing the owning class context.
 */
class BoundWiomLog(private val baseTag: String) {

    // ── Verbose ───────────────────────────────────────────────────────────────
    fun v(message: String) = Timber.tag(baseTag).v(message)
    fun v(subTag: String, message: String) = Timber.tag("$baseTag::$subTag").v(message)

    // ── Debug ─────────────────────────────────────────────────────────────────
    fun d(message: String) = Timber.tag(baseTag).d(message)
    fun d(subTag: String, message: String) = Timber.tag("$baseTag::$subTag").d(message)

    // ── Info ──────────────────────────────────────────────────────────────────
    fun i(message: String) = Timber.tag(baseTag).i(message)
    fun i(subTag: String, message: String) = Timber.tag("$baseTag::$subTag").i(message)

    // ── Warn ──────────────────────────────────────────────────────────────────
    fun w(message: String) = Timber.tag(baseTag).w(message)
    fun w(subTag: String, message: String) = Timber.tag("$baseTag::$subTag").w(message)

    // ── Error ─────────────────────────────────────────────────────────────────
    fun e(message: String, t: Throwable? = null) {
        if (t != null) Timber.tag(baseTag).e(t, message) else Timber.tag(baseTag).e(message)
    }
    fun e(subTag: String, message: String, t: Throwable? = null) {
        val tag = "$baseTag::$subTag"
        if (t != null) Timber.tag(tag).e(t, message) else Timber.tag(tag).e(message)
    }
}
