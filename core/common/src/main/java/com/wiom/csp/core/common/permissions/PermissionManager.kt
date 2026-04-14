package com.wiom.csp.core.common.permissions

import android.content.Context
import com.wiom.csp.core.common.permissions.checker.BatteryOptimizationChecker
import com.wiom.csp.core.common.permissions.checker.LocationPermissionChecker
import com.wiom.csp.core.common.permissions.checker.NotificationPermissionChecker
import com.wiom.csp.core.common.permissions.checker.OverlayPermissionChecker
import com.wiom.csp.core.common.permissions.checker.PermissionChecker
import com.wiom.csp.core.common.permissions.checker.XiaomiPermissionChecker
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Orchestrates the sequential permission check flow.
 *
 * Flow: Notification → Location → Battery Optimization → Overlay → Xiaomi (if applicable).
 * Each step checks → if granted, moves to next → if denied, emits appropriate UI state.
 *
 * Usage from Compose:
 * 1. Collect [flowState] to drive UI (bottom sheets, education screens)
 * 2. Call [startFlow] in LaunchedEffect to begin
 * 3. After system dialog result, call [onPermissionResult] with the granted boolean
 * 4. After user returns from Settings, call [recheckCurrentStep]
 */
@Singleton
class PermissionManager @Inject constructor(
    private val notificationChecker: NotificationPermissionChecker,
    private val locationChecker: LocationPermissionChecker,
    private val batteryChecker: BatteryOptimizationChecker,
    private val overlayChecker: OverlayPermissionChecker,
    private val xiaomiChecker: XiaomiPermissionChecker,
) {

    private val _flowState = MutableStateFlow<PermissionFlowState>(PermissionFlowState.Idle)
    val flowState: StateFlow<PermissionFlowState> = _flowState.asStateFlow()

    private var currentStep: Int = 1

    private fun checkerForType(type: PermissionType): PermissionChecker = when (type) {
        PermissionType.NOTIFICATION -> notificationChecker
        PermissionType.LOCATION -> locationChecker
        PermissionType.BATTERY_OPTIMIZATION -> batteryChecker
        PermissionType.DISPLAY_OVER_OTHER_APP -> overlayChecker
        PermissionType.XIAOMI_PERMISSIONS -> xiaomiChecker
    }

    /**
     * Start the sequential permission flow from step 1.
     * Finds the first permission that needs to be requested.
     */
    fun startFlow(context: Context) {
        currentStep = 1
        advanceToNextUngranted(context)
    }

    /**
     * Called after a standard runtime permission dialog returns.
     * [granted] is true if the user tapped "Allow".
     */
    fun onPermissionResult(context: Context, granted: Boolean) {
        val type = PermissionType.fromStep(currentStep) ?: return
        if (granted) {
            currentStep++
            advanceToNextUngranted(context)
        } else {
            // Check if the permission is permanently denied (shouldShowRequestPermissionRationale = false).
            // We can't check that here (need Activity), so the UI layer determines this and calls
            // either onPermissionPermanentlyDenied() or shows the retry sheet.
            _flowState.value = PermissionFlowState.ShowRetrySheet(type)
        }
    }

    /**
     * Called when the UI layer determines the permission was permanently denied
     * (shouldShowRequestPermissionRationale returns false after denial).
     */
    fun onPermissionPermanentlyDenied() {
        val type = PermissionType.fromStep(currentStep) ?: return
        _flowState.value = PermissionFlowState.ShowEducationScreen(type)
    }

    /**
     * Called when user dismisses the retry bottom sheet or education screen.
     * Re-checks the current step — if user granted from Settings, advances; otherwise stays.
     */
    fun recheckCurrentStep(context: Context) {
        val type = PermissionType.fromStep(currentStep) ?: run {
            _flowState.value = PermissionFlowState.AllGranted
            return
        }
        val result = checkerForType(type).check(context)
        when (result) {
            PermissionResult.Granted, PermissionResult.NotApplicable -> {
                currentStep++
                advanceToNextUngranted(context)
            }
            else -> {
                // Still denied — re-request
                _flowState.value = PermissionFlowState.Requesting(type)
            }
        }
    }

    /**
     * Called by retry sheet "Try Again" — re-emit Requesting state for current step.
     */
    fun retryCurrentStep() {
        val type = PermissionType.fromStep(currentStep) ?: return
        _flowState.value = PermissionFlowState.Requesting(type)
    }

    /**
     * Mark Xiaomi permissions as shown (user opened the settings page).
     */
    fun markXiaomiPermissionShown(context: Context) {
        xiaomiChecker.markAsShown(context)
    }

    /**
     * Get the runtime permission string for the current step (if applicable).
     */
    fun currentRuntimePermission(): String? {
        val type = PermissionType.fromStep(currentStep) ?: return null
        return checkerForType(type).runtimePermission()
    }

    /**
     * Whether the current step requires opening a Settings screen.
     */
    fun currentStepRequiresSettings(): Boolean {
        val type = PermissionType.fromStep(currentStep) ?: return false
        return checkerForType(type).requiresSettingsIntent
    }

    /**
     * Walk from [currentStep] forward, skipping any step that is already granted or not applicable.
     * Emits [PermissionFlowState.Requesting] for the first step that needs attention,
     * or [PermissionFlowState.AllGranted] if everything is covered.
     */
    private fun advanceToNextUngranted(context: Context) {
        while (currentStep <= PermissionType.entries.size) {
            val type = PermissionType.fromStep(currentStep) ?: break
            val checker = checkerForType(type)
            when (checker.check(context)) {
                PermissionResult.Granted, PermissionResult.NotApplicable -> {
                    currentStep++
                }
                else -> {
                    _flowState.value = PermissionFlowState.Requesting(type)
                    return
                }
            }
        }
        _flowState.value = PermissionFlowState.AllGranted
    }
}
