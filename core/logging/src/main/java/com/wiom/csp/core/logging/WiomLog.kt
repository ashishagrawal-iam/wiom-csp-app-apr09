package com.wiom.csp.core.logging

import timber.log.Timber

/**
 * Central logging API for the Wiom CSP app.
 *
 * Every tag is prefixed with `Wiom::` so you can filter all app logs in one shot:
 *   adb logcat | grep "Wiom::"          — all Wiom logs
 *   adb logcat | grep "Wiom::HomeVM"    — one class
 *
 * ──────────────────────────────────────────────────────────────────────────────
 * USAGE — class-bound (recommended for ViewModels, Repositories, Services):
 *
 *   private val log = WiomLog.forClass<MyViewModel>()
 *   log.d("Something happened")                    // tag → "Wiom::MyViewModel"
 *   log.d("checkout", "Cart updated")              // tag → "Wiom::MyViewModel::checkout"
 *   log.e("Payment failed", throwable)
 *
 * USAGE — explicit tag (for Composables where `this` is a lambda scope):
 *
 *   val log = WiomLog.logger("HomeScreen")         // tag → "Wiom::HomeScreen"
 *   log.i("Rendered with ${items.size} items")
 *
 * USAGE — static, tag auto-detected from call-site class name:
 *
 *   WiomLog.d("Quick one-liner")                   // tag → "Wiom::CallerClass"
 *   WiomLog.e("Oops", throwable)
 *
 * USAGE — static, explicit tag:
 *
 *   WiomLog.d("SomeTag", "Explicit message")       // tag → "Wiom::SomeTag"
 * ──────────────────────────────────────────────────────────────────────────────
 */
object WiomLog {

    internal const val PREFIX = "Wiom::"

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

    // ── Static helpers — explicit tag (prefix applied automatically) ─────────

    fun v(tag: String, message: String) = Timber.tag("$PREFIX$tag").v(message)
    fun d(tag: String, message: String) = Timber.tag("$PREFIX$tag").d(message)
    fun i(tag: String, message: String) = Timber.tag("$PREFIX$tag").i(message)
    fun w(tag: String, message: String) = Timber.tag("$PREFIX$tag").w(message)
    fun e(tag: String, message: String, t: Throwable? = null) {
        val prefixed = "$PREFIX$tag"
        if (t != null) Timber.tag(prefixed).e(t, message) else Timber.tag(prefixed).e(message)
    }

    /**
     * Walks the current thread's stacktrace to find the first frame that isn't
     * inside [WiomLog], [BoundWiomLog], [Timber], or [Thread] itself.
     * Returns `"Wiom::ClassName"` (inner class `$` stripped).
     * Falls back to `"Wiom::WiomApp"` if the stack is unexpectedly shallow.
     */
    fun autoTag(): String {
        val self = WiomLog::class.java.name
        val bound = BoundWiomLog::class.java.name
        val name = Thread.currentThread().stackTrace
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
        return "$PREFIX$name"
    }
}

/**
 * A logger pre-bound to `Wiom::[rawTag]`.
 *
 * Calling `log.d("subTag", "msg")` emits tag `"Wiom::ClassName::subTag"` so
 * log-file searches can narrow to a specific flow without losing the owning
 * class context.
 */
class BoundWiomLog(rawTag: String) {

    private val baseTag = "${WiomLog.PREFIX}$rawTag"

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
