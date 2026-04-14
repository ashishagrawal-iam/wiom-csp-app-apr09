package com.wiom.csp.core.common.permissions

/**
 * Sequential permission types checked during onboarding.
 * Order matters — mirrors partner-app flow: Notification → Location → Battery → Overlay → Xiaomi.
 */
enum class PermissionType(val step: Int) {
    NOTIFICATION(1),
    LOCATION(2),
    BATTERY_OPTIMIZATION(3),
    DISPLAY_OVER_OTHER_APP(4),
    XIAOMI_PERMISSIONS(5);

    companion object {
        fun fromStep(step: Int): PermissionType? = entries.find { it.step == step }
    }
}

/** Represents the outcome of a single permission check/request cycle. */
sealed interface PermissionResult {
    data object Granted : PermissionResult
    data object Denied : PermissionResult
    data object PermanentlyDenied : PermissionResult
    /** Permission is not applicable on this device/OS version — skip to next. */
    data object NotApplicable : PermissionResult
}

/** UI state exposed by [PermissionManager] to drive the permission flow screens. */
sealed interface PermissionFlowState {
    /** Checking which permission to request next. */
    data object Checking : PermissionFlowState

    /** Requesting a specific permission — system dialog is expected. */
    data class Requesting(val type: PermissionType) : PermissionFlowState

    /** Permission was denied (not permanent) — show retry bottom sheet. */
    data class ShowRetrySheet(val type: PermissionType) : PermissionFlowState

    /** Permission was permanently denied — show education screen with Settings link. */
    data class ShowEducationScreen(val type: PermissionType) : PermissionFlowState

    /** All required permissions have been granted. */
    data object AllGranted : PermissionFlowState

    /** Flow has not started yet. */
    data object Idle : PermissionFlowState
}
