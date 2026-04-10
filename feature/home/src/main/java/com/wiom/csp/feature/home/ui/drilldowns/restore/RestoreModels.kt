package com.wiom.csp.feature.home.ui.drilldowns.restore

/**
 * Restore-specific state enum. Drives drilldown variants and CTA visibility.
 */
enum class RestoreState {
    RESPOND_NOW,
    WORKING,
    ESCALATED_CSP_ACTIVE,
    ESCALATED_PLATFORM_TAKEOVER,
    VERIFICATION_PENDING,
    CUSTOMER_DENIED,
    RESOLVED,
    RECLASSIFIED,
    DELEGATED_NOT_STARTED,
    DELEGATED_IN_PROGRESS,
    DELEGATED_OVERDUE;

    companion object {
        fun fromString(state: String): RestoreState =
            entries.firstOrNull { it.name == state } ?: RESPOND_NOW
    }
}

/** Proof step result states. */
enum class ProofResult {
    PASS, FAIL, PENDING;

    companion object {
        fun fromString(result: String): ProofResult =
            entries.firstOrNull { it.name == result } ?: PENDING
    }
}

/** A single proof step in the guided proof flow — UI rendering type. */
data class ProofStep(
    val id: String,
    val labelKey: String,
    val result: ProofResult = ProofResult.PENDING,
    val isAutomatic: Boolean = false,
    val actionLabelKey: String? = null,
)

/** Fault codes for Diagnose Router Fault sheet. */
enum class FaultCode {
    DEVICE_MALFUNCTION,
    POWER_FAILURE,
    PHYSICAL_DAMAGE,
    FIRMWARE_ISSUE,
}

/** Executor data for Restore — used by RestoreExecutorSheet UI. */
data class RestoreExecutorData(
    val id: String,
    val name: String,
    val isSelf: Boolean = false,
)
