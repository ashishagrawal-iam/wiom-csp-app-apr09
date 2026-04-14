package com.wiom.csp.feature.support.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import com.wiom.csp.core.common.navigation.AppRoutes
import com.wiom.csp.feature.support.ui.SupportHomeScreen

const val SUPPORT_GRAPH_ROUTE = "support_graph"

fun NavGraphBuilder.supportNavGraph(navController: NavController) {
    navigation(startDestination = SupportRoutes.HOME, route = SUPPORT_GRAPH_ROUTE) {
        composable(route = SupportRoutes.HOME) {
            SupportHomeScreen(onBack = {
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
