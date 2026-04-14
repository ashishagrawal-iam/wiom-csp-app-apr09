package com.wiom.csp.core.common.permissions.checker

import android.content.Context
import android.os.Build
import android.os.PowerManager
import com.wiom.csp.core.common.permissions.PermissionResult
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BatteryOptimizationChecker @Inject constructor() : PermissionChecker {

    override fun check(context: Context): PermissionResult {
        // Battery optimization exemption only relevant on Android 6+ (API 23).
        // Partner app skips on Android < 10, but we check from API 23 since the API exists.
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) {
            return PermissionResult.NotApplicable
        }
        val powerManager = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
            ?: return PermissionResult.NotApplicable
        return if (powerManager.isIgnoringBatteryOptimizations(context.packageName)) {
            PermissionResult.Granted
        } else {
            PermissionResult.Denied
        }
    }

    override val requiresSettingsIntent: Boolean get() = true
}
