package com.wiom.csp.feature.auth.viewmodel

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.core.app.ActivityCompat
import androidx.lifecycle.ViewModel
import com.wiom.csp.core.common.permissions.PermissionFlowState
import com.wiom.csp.core.common.permissions.PermissionManager
import com.wiom.csp.core.common.permissions.PermissionType
import com.wiom.csp.core.common.permissions.checker.XiaomiPermissionChecker
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

@HiltViewModel
class PermissionViewModel @Inject constructor(
    private val permissionManager: PermissionManager,
    private val xiaomiChecker: XiaomiPermissionChecker,
) : ViewModel() {

    val flowState: StateFlow<PermissionFlowState> = permissionManager.flowState

    fun startPermissionFlow(context: Context) {
        permissionManager.startFlow(context)
    }

    /**
     * Called after a standard runtime permission request returns (notification, location).
     * Determines if the denial was permanent and routes accordingly.
     */
    fun onRuntimePermissionResult(activity: Activity, permission: String, granted: Boolean) {
        if (granted) {
            permissionManager.onPermissionResult(activity, granted = true)
        } else {
            // shouldShowRequestPermissionRationale returns false when permanently denied.
            val isPermanent = !ActivityCompat.shouldShowRequestPermissionRationale(activity, permission)
            if (isPermanent) {
                permissionManager.onPermissionPermanentlyDenied()
            } else {
                permissionManager.onPermissionResult(activity, granted = false)
            }
        }
    }

    /** Called when user returns from a Settings screen (battery, overlay, Xiaomi). */
    fun onResumeFromSettings(context: Context) {
        permissionManager.recheckCurrentStep(context)
    }

    /** Retry button tapped on the bottom sheet. */
    fun onRetryPermission() {
        permissionManager.retryCurrentStep()
    }

    /** Get the runtime permission string to request for the current step. */
    fun currentRuntimePermission(): String? = permissionManager.currentRuntimePermission()

    /** Whether the current step requires a Settings intent instead of a runtime dialog. */
    fun currentStepRequiresSettings(): Boolean = permissionManager.currentStepRequiresSettings()

    /**
     * Build the appropriate Settings intent for the current permission type.
     */
    fun buildSettingsIntent(context: Context, type: PermissionType): Intent? = when (type) {
        PermissionType.BATTERY_OPTIMIZATION -> {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
                    data = Uri.parse("package:${context.packageName}")
                }
            } else null
        }
        PermissionType.DISPLAY_OVER_OTHER_APP -> {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION).apply {
                    data = Uri.parse("package:${context.packageName}")
                }
            } else null
        }
        PermissionType.XIAOMI_PERMISSIONS -> {
            xiaomiChecker.buildXiaomiAutostartIntent(context)
        }
        PermissionType.NOTIFICATION, PermissionType.LOCATION -> {
            // For permanently denied runtime permissions, open app settings.
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.parse("package:${context.packageName}")
            }
        }
    }

    /** Mark Xiaomi permissions as shown when user navigates to settings. */
    fun markXiaomiShown(context: Context) {
        permissionManager.markXiaomiPermissionShown(context)
    }
}
