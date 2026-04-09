package com.wiom.csp.core.common.navigation

object AppRoutes {
    const val HOME = "home"
    const val TASK_DRILLDOWN = "task_drilldown/{taskId}/{taskType}/{currentState}"

    fun taskDrilldown(taskId: String, taskType: String, currentState: String) =
        "task_drilldown/$taskId/$taskType/$currentState"
}
