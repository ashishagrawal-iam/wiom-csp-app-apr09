package com.wiom.csp.core.common.labels

import android.content.Context
import android.util.Log
import com.wiom.csp.core.common.BuildConfig
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

/**
 * Label loader — reads hi/en JSON from assets. Hindi primary, English fallback.
 * All UI text must come through WiomLabels.get() or WiomLabels.format().
 *
 * Missing key policy (ENG-03 fix):
 * - Debug: returns `[key]` marker so developer sees the problem immediately on screen
 * - Release: reports to Crashlytics via reflection (no dep on core:common), returns "—"
 * - Never returns the raw key silently — previously `reason.delegated_working` leaked to UI
 */
object WiomLabels {

    private const val TAG = "WiomLabels"
    private const val RELEASE_FALLBACK = "—"

    private var labels: Map<String, LabelEntry> = emptyMap()

    data class LabelEntry(val hi: String, val en: String)

    fun init(context: Context) {
        val combined = mutableMapOf<String, LabelEntry>()
        val assets = context.assets.list("") ?: emptyArray()
        for (file in assets) {
            if (file.endsWith("_hi_en.json")) {
                val json = context.assets.open(file).bufferedReader().readText()
                val parsed = Json.parseToJsonElement(json).jsonObject
                for ((key, value) in parsed) {
                    val obj = value.jsonObject
                    val hi = obj["hi"]?.jsonPrimitive?.content ?: ""
                    val en = obj["en"]?.jsonPrimitive?.content ?: ""
                    combined[key] = LabelEntry(hi = hi, en = en)
                }
            }
        }
        labels = combined
    }

    /**
     * Get Hindi label. Never returns raw key.
     * - Found + hi present → returns hi
     * - Found + hi empty → returns en
     * - Found + both empty → handled as missing
     * - Not found → [key] in debug, reported to Crashlytics in release, returns "—"
     */
    fun get(key: String): String {
        val entry = labels[key]
        if (entry == null || (entry.hi.isEmpty() && entry.en.isEmpty())) {
            return handleMissing(key)
        }
        return entry.hi.ifEmpty { entry.en }
    }

    /** Get English label. */
    fun getEn(key: String): String {
        val entry = labels[key]
        if (entry == null || entry.en.isEmpty()) {
            return handleMissing(key)
        }
        return entry.en
    }

    /** Format label with {param} substitution. Strips unresolved placeholders. */
    fun format(key: String, params: Map<String, Any>): String {
        var text = get(key)
        // If get() returned a missing marker, don't substitute into it — return as-is
        if (text == RELEASE_FALLBACK || (text.startsWith("[") && text.endsWith("]"))) {
            return text
        }
        for ((param, value) in params) {
            text = text.replace("{$param}", value.toString())
        }
        // Strip any remaining unresolved {placeholders}
        text = text.replace(Regex("\\{[^}]+\\}"), "")
        return text.trim()
    }

    /**
     * Handle missing key lookup.
     * - Debug: log error + return visible `[key]` marker so developers catch it on screen
     * - Release: report to Crashlytics via reflection, return neutral fallback
     */
    private fun handleMissing(key: String): String {
        return if (BuildConfig.DEBUG) {
            Log.e(TAG, "MISSING LABEL KEY: $key")
            "[$key]"
        } else {
            reportToCrashlytics(key)
            RELEASE_FALLBACK
        }
    }

    /**
     * Report missing key to Crashlytics via reflection — no compile-time dep on firebase.
     * Silently no-ops if Crashlytics isn't available or initialized.
     */
    private fun reportToCrashlytics(key: String) {
        try {
            val crashlyticsClass = Class.forName("com.google.firebase.crashlytics.FirebaseCrashlytics")
            val getInstance = crashlyticsClass.getMethod("getInstance")
            val instance = getInstance.invoke(null)
            val recordException = crashlyticsClass.getMethod("recordException", Throwable::class.java)
            recordException.invoke(instance, IllegalStateException("Missing label key: $key"))
        } catch (_: Throwable) {
            // Crashlytics not available or not initialized — silently skip
        }
    }
}
