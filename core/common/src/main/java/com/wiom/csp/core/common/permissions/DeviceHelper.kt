package com.wiom.csp.core.common.permissions

import android.app.ActivityManager
import android.content.Context
import android.os.Build

/**
 * Device detection utilities for permission flow.
 * Xiaomi devices need special permission handling (autostart, lock screen).
 * Android Go (low-RAM) devices are exempted from certain permission checks.
 */
object DeviceHelper {

    private val XIAOMI_MANUFACTURERS = setOf("xiaomi", "redmi", "poco")

    fun isXiaomiDevice(): Boolean {
        val manufacturer = Build.MANUFACTURER.lowercase()
        return XIAOMI_MANUFACTURERS.any { manufacturer.contains(it) }
    }

    fun isAndroidGoDevice(context: Context): Boolean {
        val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        return activityManager?.isLowRamDevice == true
    }
}
