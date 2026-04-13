package com.wiom.csp.core.data.repository

/**
 * Debug configuration data classes for all 4 debug panels.
 * Used by MockTaskRepository and MockNetBoxRepository to rebuild mock state.
 * Debug-only — never shipped in production builds.
 */

// ── Home Debug ──

data class HomeDebugConfig(
    val bannerSeverity: String = "WARNING",        // NONE / WARNING / CRITICAL / INFO
    val bannerDismissible: Boolean = true,
    val bannerType: String = "capability_reset",   // capability_reset / quality_review / payout_pending / system_notice
    val taskFeedComposition: String = "ALL_TYPES", // ALL_TYPES / INSTALL_ONLY / RESTORE_ONLY / NETBOX_ONLY / EMPTY
    val taskCount: Int = 3,                        // 0 / 1 / 3 / 5 / 10
    val batchBlock: String = "BOTH",               // NONE / RECHARGE_ONLY / NETBOX_RETURN_ONLY / BOTH
    val batchItemCount: Int = 4,                   // 1 / 4 / 8 / 15
    val incidentBlock: String = "OPEN",            // NONE / OPEN / RESOLVED / MULTIPLE
    val incidentSeverity: String = "major",        // minor / major / critical
    val cspProfile: String = "HAPPY",              // HAPPY / NEW_CSP / VETERAN
)

sealed class HomeDebugEvent {
    data object AddRestoreTask : HomeDebugEvent()
    data object RemoveTopTask : HomeDebugEvent()
    data object BannerAppearsMidSession : HomeDebugEvent()
    data object IncidentEscalates : HomeDebugEvent()
    data object PullToRefreshSimulation : HomeDebugEvent()
}

// ── Assurance Debug ──

data class AssuranceDebugConfig(
    val connectionCount: Int = 45,                          // 0 / 5 / 25 / 45 / 100
    val rechargePendingCount: Int = 3,                      // 0 / 3 / 10
    val qualityState: String = "AT_RISK",                   // COMPLIANT / AT_RISK / BLOCKED / RECOVERING
    val failingMetricCount: Int = 2,                        // 0..5
    val earningsCompState: String = "COMP_STATE_FULL",      // COMP_STATE_FULL / COMP_STATE_PARTIAL / COMP_STATE_NONE / COMP_STATE_BONUS_AT_RISK
    val earningsAmount: String = "9000",                    // 0 / 2500 / 9000 / 47300
    val bonusWindow: String = "OPEN_ON_TRACK",              // NO_WINDOW / OPEN_ON_TRACK / OPEN_AT_RISK / CONFIRMED_GOOD / CONFIRMED_EXCELLENT / EXPIRED
    val exposureEligibility: String = "AUTHORIZED",         // AUTHORIZED / FROZEN_QUALITY / FROZEN_DEMAND / DEACTIVATED
    val exposureTrajectory: String = "EXPANDED",            // EXPANDED / REDUCED / UNCHANGED
    val exposureChangeCount: Int = 5,
    val qualityDomains: String = "ONE_AT_RISK",             // ALL_HEALTHY / ONE_AT_RISK / TWO_AT_RISK / RECOVERY_IN_PROGRESS / INSUFFICIENT_DATA
    val p15Window: String = "NONE",                         // NONE / ACTIVE_RECOVERY / ACTIVE_GRACE
)

sealed class AssuranceDebugEvent {
    data object QualityDegrades : AssuranceDebugEvent()
    data object NewRechargeCollected : AssuranceDebugEvent()
    data object ConnectionAdded : AssuranceDebugEvent()
    data object P15WindowStarts : AssuranceDebugEvent()
}

// ── Restore Debug ──

data class RestoreDebugConfig(
    val cardState: String = "RESPOND_NOW",        // AWAITING_DETAILS / RESPOND_NOW / WORKING / VERIFICATION_PENDING / RESOLVED / RECLASSIFIED / EXPIRED / DEFERRED / CANCELLED / ESCALATED
    val timerState: String = "NORMAL",             // NORMAL / URGENT / OVERDUE
    val escalationTier: Int = 0,                   // 0 / 1 / 2 / 3
    val issueType: String = "SERVICE_ISSUE",       // SERVICE_ISSUE / INSTALLATION_DEFECT / NETWORK_OUTAGE / EQUIPMENT_FAILURE / CUSTOMER_REPORTED
    val proofStepsConfig: String = "1_AUTO_2_MANUAL_PENDING", // ZERO_STEPS / 1_AUTO_0_MANUAL / 1_AUTO_2_MANUAL_PENDING / 1_AUTO_2_MANUAL_PASS / 1_AUTO_2_MANUAL_1_FAIL
    val diagnoseAvailable: Boolean = true,
    val maskedCallAvailable: Boolean = true,
    val executor: String = "SELF",                 // SELF / OTHER
    val canReassign: Boolean = true,
    val customerPhoneAvailable: Boolean = true,
)

sealed class RestoreDebugEvent {
    data object CustomerDeniedService : RestoreDebugEvent()
    data object AutoResolve : RestoreDebugEvent()
    data object BackendReassigns : RestoreDebugEvent()
    data object TimerEscalatesToOverdue : RestoreDebugEvent()
    data object ReclassificationConfirmed : RestoreDebugEvent()
    data object ProofStepAutoCompletes : RestoreDebugEvent()
}

// ── NetBox Debug ──

data class NetBoxDebugConfig(
    val inventoryCount: Int = 3,                   // 0 / 1 / 3 / 8 / 15
    val inventoryStateMix: String = "ALL_GOOD",    // ALL_GOOD / SOME_DAMAGED / ALL_DAMAGED / MIXED_AGES
    val boxAgeDistribution: String = "RECENT",     // NEW / RECENT / AGED / OLD / EXPIRED
    val carryFeeState: String = "ACCRUING",        // NONE / ACCRUING / DUE_THIS_CYCLE / OVERDUE / WRITTEN_OFF
    val carryFeeAmount: String = "250",            // 0 / 50 / 250 / 1200
    val pickupStatus: String = "NONE_PENDING",     // NONE_PENDING / 1_PENDING / 3_PENDING / OVERDUE
    val deviceCondition: String = "GOOD",          // GOOD / MINOR_WEAR / MAJOR_DAMAGE / NON_RETURNABLE
    val returnEligibility: String = "ELIGIBLE",    // ELIGIBLE / BLOCKED_DAMAGE / BLOCKED_LOCATION / BLOCKED_DOC
)

sealed class NetBoxDebugEvent {
    data object NewBoxAssigned : NetBoxDebugEvent()
    data object PickupOverdueAlert : NetBoxDebugEvent()
    data object CarryFeeTick : NetBoxDebugEvent()
    data object DamageReportSubmitted : NetBoxDebugEvent()
    data object BoxReturnedSuccessfully : NetBoxDebugEvent()
}
