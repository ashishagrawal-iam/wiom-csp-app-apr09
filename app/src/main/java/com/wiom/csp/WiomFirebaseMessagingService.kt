package com.wiom.csp

import android.app.PendingIntent
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.wiom.csp.core.data.repository.CachingTaskRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

/**
 * Firebase Cloud Messaging service.
 * Receives push notifications for task events → triggers data refresh → UI auto-updates via Room Flow.
 *
 * Push payload expected format:
 * {
 *   "type": "TASK_UPDATE" | "TASK_NEW" | "ESCALATION",
 *   "task_id": "INS-1041",
 *   "title_hi": "नया काम मिला",
 *   "body_hi": "Sector 8 — समय भेजें"
 * }
 */
@AndroidEntryPoint
class WiomFirebaseMessagingService : FirebaseMessagingService() {

    @Inject
    lateinit var cachingTaskRepository: CachingTaskRepository

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Timber.d("FCM token refreshed: ${token.take(20)}...")
        // TODO: Send token to backend for push targeting (see TODO.md #19)
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)

        val data = message.data
        val type = data["type"] ?: "UNKNOWN"
        val taskId = data["task_id"]
        val titleHi = data["title_hi"] ?: "Wiom"
        val bodyHi = data["body_hi"] ?: ""

        Timber.d("FCM received: type=$type taskId=$taskId")

        // Trigger data refresh — Room Flow will auto-update UI
        serviceScope.launch {
            try {
                cachingTaskRepository.refreshFromSource()
            } catch (e: Exception) {
                Timber.e(e, "FCM refresh failed")
            }
        }

        // Show notification
        showNotification(titleHi, bodyHi, taskId)
    }

    private fun showNotification(title: String, body: String, taskId: String?) {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            taskId?.let { putExtra("task_id", it) }
        }
        val pendingIntent = PendingIntent.getActivity(
            this, 0, intent,
            PendingIntent.FLAG_ONE_SHOT or PendingIntent.FLAG_IMMUTABLE,
        )

        val notification = NotificationCompat.Builder(this, WiomCspApplication.TASK_NOTIFICATION_CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info) // Replace with Wiom icon
            .setContentTitle(title)
            .setContentText(body)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()

        try {
            NotificationManagerCompat.from(this).notify(taskId?.hashCode() ?: 0, notification)
        } catch (_: SecurityException) {
            // POST_NOTIFICATIONS permission not granted (Android 13+)
            Timber.w("Cannot show notification — permission not granted")
        }
    }
}
