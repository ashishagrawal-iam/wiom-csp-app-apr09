package com.wiom.csp.feature.sla.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import com.wiom.csp.core.common.navigation.AppRoutes
import com.wiom.csp.feature.sla.ui.SlaHomeScreen

const val SLA_GRAPH_ROUTE = "sla_graph"

fun NavGraphBuilder.slaNavGraph(navController: NavController) {
    navigation(startDestination = SlaRoutes.HOME, route = SLA_GRAPH_ROUTE) {
        composable(route = SlaRoutes.HOME) {
            SlaHomeScreen(onBack = {
                navController.navigate(AppRoutes.HOME) {
                    popUpTo(navController.graph.startDestinationId) {
                        saveState = true
                    }
                    launchSingleTop = true
                    restoreState = true
                }
            })
        }
    }
}
