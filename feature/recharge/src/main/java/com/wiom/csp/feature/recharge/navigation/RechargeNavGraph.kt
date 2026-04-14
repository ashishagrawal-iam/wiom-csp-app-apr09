package com.wiom.csp.feature.recharge.navigation

import androidx.compose.runtime.remember
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import com.wiom.csp.feature.recharge.ui.RechargeCustomerListScreen

const val RECHARGE_GRAPH_ROUTE = "recharge_graph"

fun NavGraphBuilder.rechargeNavGraph(navController: NavController) {
    navigation(
        startDestination = RechargeRoutes.CUSTOMER_LIST,
        route = RECHARGE_GRAPH_ROUTE,
    ) {
        composable(route = RechargeRoutes.CUSTOMER_LIST) { backStackEntry ->
            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(RECHARGE_GRAPH_ROUTE)
            }
            RechargeCustomerListScreen(
                navController = navController,
                viewModel = androidx.hilt.navigation.compose.hiltViewModel(parentEntry),
            )
        }
    }
}
