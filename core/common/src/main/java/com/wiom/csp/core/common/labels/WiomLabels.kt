package com.wiom.csp.core.common.labels

import android.content.Context
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

/**
 * Label loader — reads hi/en JSON from assets. Hindi primary, English fallback.
 * All UI text must come through WiomLabels.get() or WiomLabels.format().
 */
object WiomLabels {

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

    /** Get Hindi label. Falls back to English, then raw key. */
    fun get(key: String): String {
        val entry = labels[key] ?: return key
        return entry.hi.ifEmpty { entry.en.ifEmpty { key } }
    }

    /** Get English label. */
    fun getEn(key: String): String {
        val entry = labels[key] ?: return key
        return entry.en.ifEmpty { key }
    }

    /** Format label with {param} substitution. Strips unresolved placeholders (Rule 9). */
    fun format(key: String, params: Map<String, Any>): String {
        var text = get(key)
        for ((param, value) in params) {
            text = text.replace("{$param}", value.toString())
        }
        // Strip any remaining unresolved {placeholders}
        text = text.replace(Regex("\\{[^}]+\\}"), "")
        return text.trim()
    }
}
