package com.wiom.csp.feature.policies.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import com.wiom.csp.core.common.navigation.AppRoutes
import com.wiom.csp.feature.policies.ui.PoliciesHomeScreen

const val POLICIES_GRAPH_ROUTE = "policies_graph"

fun NavGraphBuilder.policiesNavGraph(navController: NavController) {
    navigation(startDestination = PoliciesRoutes.HOME, route = POLICIES_GRAPH_ROUTE) {
        composable(route = PoliciesRoutes.HOME) {
            PoliciesHomeScreen(onBack = {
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
