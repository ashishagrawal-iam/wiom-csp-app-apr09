package com.wiom.csp

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import com.clevertap.android.sdk.CleverTapAPI
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.wiom.csp.core.common.labels.WiomLabels
import com.wiom.csp.core.logging.WiomLog
import com.wiom.csp.core.logging.WiomLogManager
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class WiomCspApplication : Application() {

    @Inject
    lateinit var logManager: WiomLogManager

    companion object {
        const val TASK_NOTIFICATION_CHANNEL_ID = "wiom_task_alerts"
    }

    override fun onCreate() {
        super.onCreate()

        logManager.init(
            appVersion = BuildConfig.VERSION_NAME,
            versionCode = BuildConfig.VERSION_CODE,
            flavor = BuildConfig.FLAVOR,
            buildType = BuildConfig.BUILD_TYPE,
        )

        WiomLog.i("App", "WiomCSP starting — ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE}) ${BuildConfig.FLAVOR}/${BuildConfig.BUILD_TYPE}")

        if (BuildConfig.DEBUG) {
            CleverTapAPI.setDebugLevel(CleverTapAPI.LogLevel.DEBUG)
        }

        WiomLabels.init(this)

        initCrashlytics()
        createNotificationChannels()
    }

    private fun initCrashlytics() {
        try {
            val crashlytics = FirebaseCrashlytics.getInstance()

            // Enable for all build types — staging builds report to Firebase for QA crash visibility
            crashlytics.isCrashlyticsCollectionEnabled = true

            // Set build context so every crash knows where it came from
            crashlytics.setCustomKey("build_type", BuildConfig.BUILD_TYPE)
            crashlytics.setCustomKey("flavor", BuildConfig.FLAVOR)

            // Restore user identity if the CSP was already logged in (app restart)
            // Reads directly from SharedPreferences — same backing store as SessionManager
            val prefs = getSharedPreferences("session", Context.MODE_PRIVATE)
            val token = prefs.getString("auth_token", null)
            if (token != null) {
                val accountId = prefs.getLong("account_id", 0L)
                val cspName = prefs.getString("csp_name", null)
                if (accountId != 0L) crashlytics.setUserId(accountId.toString())
                if (cspName != null) crashlytics.setCustomKey("csp_name", cspName)
            }
        } catch (_: Exception) {
            // Firebase not initialized — staging placeholder google-services.json
            // Silently no-op; prod builds with real JSON will initialize correctly
        }
    }

    /**
     * Notification channels (Android 8+) — required for FCM push.
     */
    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                TASK_NOTIFICATION_CHANNEL_ID,
                "Task Alerts",
                NotificationManager.IMPORTANCE_HIGH,
            ).apply {
                description = "Notifications for task assignments, escalations, and updates"
            }
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }
}
