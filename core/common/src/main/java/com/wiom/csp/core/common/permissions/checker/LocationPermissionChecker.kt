package com.wiom.csp.core.common.permissions.checker

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import com.wiom.csp.core.common.permissions.PermissionResult
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LocationPermissionChecker @Inject constructor() : PermissionChecker {

    override fun check(context: Context): PermissionResult {
        val fineGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION,
        ) == PackageManager.PERMISSION_GRANTED

        return if (fineGranted) PermissionResult.Granted else PermissionResult.Denied
    }

    override fun runtimePermission(): String = Manifest.permission.ACCESS_FINE_LOCATION
}
