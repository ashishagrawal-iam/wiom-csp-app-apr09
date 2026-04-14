package com.wiom.csp.core.common.permissions.checker

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import com.wiom.csp.core.common.permissions.DeviceHelper
import com.wiom.csp.core.common.permissions.PermissionResult
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Xiaomi devices require additional permissions for autostart and lock screen display
 * that are not part of the standard Android permission model.
 *
 * These permissions are managed through Xiaomi's Security app.
 * Since there's no reliable API to check grant status, we track whether the user
 * has been shown the settings screen via SharedPreferences.
 */
@Singleton
class XiaomiPermissionChecker @Inject constructor() : PermissionChecker {

    override fun check(context: Context): PermissionResult {
        if (!DeviceHelper.isXiaomiDevice()) {
            return PermissionResult.NotApplicable
        }
        // Android Go Xiaomi devices on older OS versions are exempted.
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q &&
            DeviceHelper.isAndroidGoDevice(context)
        ) {
            return PermissionResult.NotApplicable
        }
        // No reliable API to check Xiaomi autostart permission.
        // We consider it "granted" if the user has visited the settings page at least once.
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return if (prefs.getBoolean(KEY_XIAOMI_PERMISSION_SHOWN, false)) {
            PermissionResult.Granted
        } else {
            PermissionResult.Denied
        }
    }

    override val requiresSettingsIntent: Boolean get() = true

    /**
     * Mark Xiaomi permissions as shown — called when user opens the Xiaomi autostart settings.
     */
    fun markAsShown(context: Context) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_XIAOMI_PERMISSION_SHOWN, true)
            .apply()
    }

    /**
     * Build an Intent to open Xiaomi's autostart manager.
     * Returns null if the activity doesn't resolve (non-MIUI ROM).
     */
    fun buildXiaomiAutostartIntent(context: Context): Intent? {
        val intent = Intent().apply {
            component = ComponentName(
                "com.miui.securitycenter",
                "com.miui.permcenter.autostart.AutoStartManagementActivity",
            )
        }
        return if (intent.resolveActivity(context.packageManager) != null) intent else null
    }

    companion object {
        private const val PREFS_NAME = "xiaomi_permissions"
        private const val KEY_XIAOMI_PERMISSION_SHOWN = "xiaomi_permission_shown"
    }
}
