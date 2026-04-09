package com.wiom.csp.core.model

/**
 * Generic task card data — rendered by ONE TaskCard composable.
 * No per-type models. Schema[type][state] → this data class.
 */
data class TaskCardData(
    val id: String,
    val taskType: String,
    val currentState: String,
    val typeIconName: String,
    val typeLabelHi: String,
    val locality: String = "",
    val reasonTimerDisplay: String,
    val timerState: TimerState = TimerState.NORMAL,
    val ctaLabelKey: String? = null,
    val executionMode: ExecutionMode = ExecutionMode.DIRECT,
    val isPassive: Boolean = false,
    val autoDismiss: Boolean = false,
    val dismissAfterSeconds: Int = 0,
)

enum class TimerState { NORMAL, URGENT, OVERDUE }

enum class ExecutionMode { DIRECT, ACTION_SHEET, DRILLDOWN_REQUIRED }
