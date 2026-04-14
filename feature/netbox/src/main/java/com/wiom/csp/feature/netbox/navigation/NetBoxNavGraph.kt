package com.wiom.csp.feature.netbox.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.navigation.navigation
import androidx.compose.runtime.remember
import androidx.hilt.navigation.compose.hiltViewModel
import com.wiom.csp.feature.netbox.ui.AcceptReturnScreen
import com.wiom.csp.feature.netbox.ui.BatchSelectScreen
import com.wiom.csp.feature.netbox.ui.CarryFeeDetailScreen
import com.wiom.csp.feature.netbox.ui.ConditionReportScreen
import com.wiom.csp.feature.netbox.ui.DeviceDetailScreen
import com.wiom.csp.feature.netbox.ui.InventoryScreen
import com.wiom.csp.feature.netbox.ui.NetBoxDebugScreen
import com.wiom.csp.feature.netbox.ui.NetBoxHomeScreen
import com.wiom.csp.feature.netbox.viewmodel.NetBoxViewModel
import com.wiom.csp.feature.netbox.ui.OrderDetailScreen
import com.wiom.csp.feature.netbox.ui.RequestNewScreen
import com.wiom.csp.feature.netbox.ui.ReturnFlowScreen

/**
 * NetBox module navigation graph — 10 surfaces.
 * Internal navigation. Parent wires the entry point (NetBoxRoutes.HOME).
 */
const val NETBOX_GRAPH_ROUTE = "netbox_graph"

fun NavGraphBuilder.netBoxNavGraph(navController: NavController) {
    navigation(
        startDestination = NetBoxRoutes.HOME,
        route = NETBOX_GRAPH_ROUTE,
    ) {
        // Surface 1: NetBox Home (Action Window)
        composable(route = NetBoxRoutes.HOME) {
            NetBoxHomeScreen(navController = navController)
        }

        // Surface 1c: Carry Fee Detail
        composable(route = NetBoxRoutes.CARRY_FEE_DETAIL) {
            CarryFeeDetailScreen(navController = navController)
        }

        // Surface 1b: Inventory View
        composable(route = NetBoxRoutes.INVENTORY) {
            InventoryScreen(navController = navController)
        }

        // Surface 2: Device Detail
        composable(
            route = NetBoxRoutes.DEVICE_DETAIL,
            arguments = listOf(navArgument("deviceId") { type = NavType.StringType }),
        ) { backStackEntry ->
            val deviceId = backStackEntry.arguments?.getString("deviceId") ?: return@composable
            DeviceDetailScreen(
                navController = navController,
                deviceId = deviceId,
            )
        }

        // Surface 3: Return Flow (single)
        composable(
            route = NetBoxRoutes.RETURN_FLOW,
            arguments = listOf(navArgument("deviceId") { type = NavType.StringType }),
        ) { backStackEntry ->
            val deviceId = backStackEntry.arguments?.getString("deviceId") ?: return@composable
            ReturnFlowScreen(
                navController = navController,
                deviceId = deviceId,
            )
        }

        // Surface 4: Batch Selection + Batch Return
        composable(route = NetBoxRoutes.BATCH_SELECT) {
            BatchSelectScreen(navController = navController)
        }

        // Surface 5: Condition Report
        composable(
            route = NetBoxRoutes.CONDITION_REPORT,
            arguments = listOf(navArgument("deviceId") { type = NavType.StringType }),
        ) { backStackEntry ->
            val deviceId = backStackEntry.arguments?.getString("deviceId") ?: return@composable
            ConditionReportScreen(
                navController = navController,
                deviceId = deviceId,
            )
        }

        // Surface 6: Request New NetBox
        composable(route = NetBoxRoutes.REQUEST_NEW) {
            RequestNewScreen(navController = navController)
        }

        // Surface 7: Accept Customer Return
        composable(route = NetBoxRoutes.ACCEPT_RETURN) {
            AcceptReturnScreen(navController = navController)
        }

        // Surface 8: Order Detail
        composable(route = NetBoxRoutes.ORDER_DETAIL) {
            OrderDetailScreen(navController = navController)
        }

        // Debug panel — shares ViewModel with NetBox Home via parentEntry
        composable(route = NetBoxRoutes.DEBUG) { backStackEntry ->
            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(NETBOX_GRAPH_ROUTE)
            }
            val netBoxViewModel: NetBoxViewModel = hiltViewModel(parentEntry)
            NetBoxDebugScreen(
                viewModel = netBoxViewModel,
                onBack = { navController.popBackStack() },
            )
        }
    }
}
