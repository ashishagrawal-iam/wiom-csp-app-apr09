package com.wiom.csp

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.wiom.csp.core.common.labels.WiomLabels
import dagger.hilt.android.HiltAndroidApp
import timber.log.Timber

@HiltAndroidApp
class WiomCspApplication : Application() {

    companion object {
        const val TASK_NOTIFICATION_CHANNEL_ID = "wiom_task_alerts"
    }

    override fun onCreate() {
        super.onCreate()

        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
        }

        WiomLabels.init(this)

        // Crashlytics — disabled in debug, enabled in release.
        // Will silently no-op if google-services.json is placeholder.
        try {
            FirebaseCrashlytics.getInstance().isCrashlyticsCollectionEnabled = !BuildConfig.DEBUG
        } catch (_: Exception) {
            // Firebase not initialized — placeholder google-services.json
        }

        createNotificationChannels()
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
