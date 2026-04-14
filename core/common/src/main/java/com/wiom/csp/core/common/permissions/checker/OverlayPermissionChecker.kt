package com.wiom.csp.core.common.permissions.checker

import android.content.Context
import android.os.Build
import android.provider.Settings
import com.wiom.csp.core.common.permissions.DeviceHelper
import com.wiom.csp.core.common.permissions.PermissionResult
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OverlayPermissionChecker @Inject constructor() : PermissionChecker {

    override fun check(context: Context): PermissionResult {
        // SYSTEM_ALERT_WINDOW was freely grantable before API 23.
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) {
            return PermissionResult.NotApplicable
        }
        // Partner app exempts Android Go devices on Android < 14.
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.UPSIDE_DOWN_CAKE &&
            DeviceHelper.isAndroidGoDevice(context)
        ) {
            return PermissionResult.NotApplicable
        }
        return if (Settings.canDrawOverlays(context)) {
            PermissionResult.Granted
        } else {
            PermissionResult.Denied
        }
    }

    override val requiresSettingsIntent: Boolean get() = true
}
