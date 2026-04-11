package com.wiom.csp.core.data.analytics

import com.clevertap.android.sdk.CleverTapAPI
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CleverTapAnalyticsTracker @Inject constructor(
    private val cleverTap: CleverTapAPI?,
    private val screenContext: ScreenContextHolder,
) : AnalyticsTracker {

    override fun track(eventName: String, key: String, properties: Map<String, Any>) {
        try {
            val eventProps = HashMap<String, Any>(properties).apply {
                put("page", screenContext.pageName)
                put("flow", screenContext.flow)
                if (key.isNotEmpty()) put("key", key)
            }
            cleverTap?.pushEvent(eventName, eventProps)
        } catch (e: Exception) {
            Timber.w(e, "CleverTap track failed: $eventName")
        }
    }

    override fun identifyUser(userId: String, name: String?, phone: String?) {
        try {
            val profile = HashMap<String, Any>().apply {
                put("Identity", userId)
                if (name != null) put("Name", name)
                if (phone != null) put("Phone", "+91$phone")
            }
            cleverTap?.onUserLogin(profile)
        } catch (e: Exception) {
            Timber.w(e, "CleverTap identifyUser failed: $userId")
        }
    }
}
