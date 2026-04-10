package com.wiom.csp.core.data.analytics

import android.os.Bundle
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.crashlytics.FirebaseCrashlytics
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Firebase implementation of AnalyticsTracker.
 * Sends events to Firebase Analytics + breadcrumbs to Crashlytics.
 * Will silently no-op if google-services.json is placeholder (Firebase not initialized).
 */
@Singleton
class FirebaseAnalyticsTracker @Inject constructor(
    private val analytics: FirebaseAnalytics,
    private val crashlytics: FirebaseCrashlytics,
    private val screenContext: ScreenContextHolder,
) : AnalyticsTracker {

    // Identity is handled by CleverTap — Firebase user ID is set via Crashlytics in AuthRepository
    override fun identifyUser(userId: String, name: String?, phone: String?) = Unit

    override fun track(eventName: String, key: String, properties: Map<String, Any>) {
        try {
            // Firebase Analytics event
            val bundle = Bundle().apply {
                putString("page", screenContext.pageName)
                putString("flow", screenContext.flow)
                if (key.isNotEmpty()) putString("key", key)
                properties.forEach { (k, v) ->
                    when (v) {
                        is String -> putString(k, v)
                        is Int -> putInt(k, v)
                        is Long -> putLong(k, v)
                        is Boolean -> putBoolean(k, v)
                        is Double -> putDouble(k, v)
                        else -> putString(k, v.toString())
                    }
                }
            }
            analytics.logEvent(eventName, bundle)

            // Crashlytics breadcrumb
            crashlytics.log("EVENT: $eventName | $key | page=${screenContext.pageName}")
        } catch (_: Exception) {
            // Firebase not initialized (placeholder google-services.json) — silently skip
        }
    }
}
