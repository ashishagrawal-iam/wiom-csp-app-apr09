package com.wiom.csp.core.model

/**
 * Unified task data — single source of truth for both card and drilldown.
 * Card renders summary fields. Drilldown renders detail fields. Same object.
 *
 * When backend arrives: API returns ONE response → maps to this model.
 * No separate card vs drilldown data objects.
 */
data class TaskDetail(
    // === Card-level fields (rendered by TaskCard on Home feed) ===
    val id: String,
    val taskType: String,             // INSTALL, RESTORE, NETBOX
    val currentState: String,         // Server-sent state code
    val typeIconName: String,         // home, build, router
    val typeLabelHi: String,
    val locality: String = "",
    val reasonTimerDisplay: String,
    val timerState: TimerState = TimerState.NORMAL,
    val updateCount: Int = 0,         // Badge — state transitions since last opened
    val lastUpdateTime: String = "",   // Timestamp of last state change (e.g. "2:30 PM")
    val executorName: String? = null,  // For delegation context in Line 2

    // === Drilldown-level fields (rendered by drilldown screen) ===
    // Note: executionMode + ctaLabelKey are drilldown-internal only. NOT rendered on card.
    val executionMode: ExecutionMode = ExecutionMode.DRILLDOWN_REQUIRED,
    val ctaLabelKey: String? = null,
    val serviceAddress: String = "",
    val nearestConnection: String = "",
    val issueType: String = "",
    val statusLabel: String = "",
    val deadlineDisplay: String = "",

    // Scheduling (Install)
    val slot1: SlotInfo? = null,
    val slot2: SlotInfo? = null,
    val assignmentSource: String = "NEW", // NEW, RETRY, REALLOCATION

    // Executor (Install + Restore)
    val executor: ExecutorInfo? = null,
    val canReassign: Boolean = false,

    // Contact
    val maskedCallAvailable: Boolean = false,
    val isSlotDay: Boolean = false,

    // Proof (Restore)
    val proofSteps: List<ProofStepInfo> = emptyList(),
    val resolveEnabled: Boolean = false,

    // Escalation (Restore)
    val escalationTier: Int = 0,

    // Diagnose (Restore)
    val diagnoseAvailable: Boolean = false,

    // Exit (Install only)
    val exitAvailable: Boolean = false,

    // Timeline
    val timeline: List<TimelineEventInfo> = emptyList(),
)

data class SlotInfo(
    val date: String = "",
    val timeRange: String = "",
    val status: String = "PROPOSED", // PROPOSED, ACTIVE, CONFIRMED, EXPIRED, CANCELLED
)

data class ExecutorInfo(
    val id: String,
    val name: String,
    val isSelf: Boolean = false,
)

data class ProofStepInfo(
    val id: String,
    val labelKey: String,
    val result: String = "PENDING", // PASS, FAIL, PENDING
    val isAutomatic: Boolean = false,
    val actionLabelKey: String? = null,
)

data class TimelineEventInfo(
    val timestamp: String,
    val description: String,
)

enum class TimerState { NORMAL, URGENT, OVERDUE }

enum class ExecutionMode { DIRECT, ACTION_SHEET, DRILLDOWN_REQUIRED }
