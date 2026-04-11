package com.wiom.csp.feature.home.ui.drilldowns.install

/**
 * Install-specific state enum. Drives drilldown content and CTA visibility.
 */
enum class InstallState {
    AWAITING_SLOT_PROPOSAL,
    AWAITING_CUSTOMER_SELECTION,
    SLOT_CONFIRMED,
    SCHEDULED,
    NEEDS_RESCHEDULING,
    SCHEDULING_FAILED,
    IN_PROGRESS,
    INSTALL_SUBMITTED,
    DELEGATED_NOT_STARTED,
    DELEGATED_IN_PROGRESS,
    DELEGATED_OVERDUE,
    VERIFICATION_PENDING,
    RESOLVED;

    companion object {
        fun fromString(state: String): InstallState =
            entries.firstOrNull { it.name == state } ?: AWAITING_SLOT_PROPOSAL
    }
}

/** Slot status for scheduling badges in drilldown. */
enum class SlotStatus {
    PROPOSED, ACTIVE, CONFIRMED, EXPIRED, CANCELLED;

    companion object {
        fun fromString(status: String): SlotStatus =
            entries.firstOrNull { it.name == status } ?: PROPOSED
    }
}

/** Assignment source — all render identically (text.secondary, no color-coding). */
enum class AssignmentSource { NEW, RETRY, REALLOCATION }

/** Exit reason codes — structured, no free text. */
enum class ExitReason {
    LOCATION_UNREACHABLE,
    CAPACITY_FULL,
    CUSTOMER_CANCELLED,
    TECHNICIAN_UNAVAILABLE,
}

/** Executor (team member or self) — used by ExecutorAssignmentSheet UI. */
data class ExecutorData(
    val id: String,
    val name: String,
    val isSelf: Boolean = false,
)
