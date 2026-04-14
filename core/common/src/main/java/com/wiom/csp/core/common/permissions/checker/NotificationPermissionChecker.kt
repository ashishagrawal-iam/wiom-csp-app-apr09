package com.wiom.csp.core.common.permissions.checker

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import com.wiom.csp.core.common.permissions.PermissionResult
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NotificationPermissionChecker @Inject constructor() : PermissionChecker {

    override fun check(context: Context): PermissionResult {
        // POST_NOTIFICATIONS only exists on Android 13+ (API 33).
        // On older versions, notifications are enabled by default.
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            return PermissionResult.NotApplicable
        }
        return when {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED -> PermissionResult.Granted
            else -> PermissionResult.Denied
        }
    }

    override fun runtimePermission(): String? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.POST_NOTIFICATIONS
        } else {
            null
        }
    }
}
