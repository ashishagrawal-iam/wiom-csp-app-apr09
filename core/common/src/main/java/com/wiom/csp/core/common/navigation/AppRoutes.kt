package com.wiom.csp.core.common.navigation

object AppRoutes {
    const val HOME_GRAPH = "home_graph"
    const val HOME = "home"
    const val TASK_DRILLDOWN = "task_drilldown/{taskId}/{taskType}/{currentState}"

    fun taskDrilldown(taskId: String, taskType: String, currentState: String) =
        "task_drilldown/$taskId/$taskType/$currentState"

    // Debug panel routes — debug builds only
    const val HOME_DEBUG = "home_debug"
    const val ASSURANCE_DEBUG = "assurance_debug"
    const val RESTORE_DEBUG = "restore_debug"

    // Auth routes — handled by feature:auth module's authNavGraph()
    const val AUTH_GRAPH = "auth_graph"

    // Recharge routes
    const val RECHARGE_GRAPH = "recharge_graph"
}
