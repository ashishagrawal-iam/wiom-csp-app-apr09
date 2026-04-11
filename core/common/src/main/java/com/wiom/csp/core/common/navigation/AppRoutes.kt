package com.wiom.csp.core.common.navigation

object AppRoutes {
    const val HOME_GRAPH = "home_graph"
    const val HOME = "home"
    const val TASK_DRILLDOWN = "task_drilldown/{taskId}/{taskType}/{currentState}"

    fun taskDrilldown(taskId: String, taskType: String, currentState: String) =
        "task_drilldown/$taskId/$taskType/$currentState"

    // Auth routes — handled by feature:auth module's authNavGraph()
    const val AUTH_GRAPH = "auth_graph"
}
