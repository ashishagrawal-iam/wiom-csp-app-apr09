package com.wiom.csp.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.wiom.csp.core.common.navigation.AppRoutes
import com.wiom.csp.feature.auth.navigation.AUTH_GRAPH_ROUTE
import com.wiom.csp.feature.auth.navigation.authNavGraph
import com.wiom.csp.feature.home.ui.HomeScreen
import com.wiom.csp.feature.home.ui.HomeUiState
import com.wiom.csp.feature.home.ui.TaskDrilldownScreen
import com.wiom.csp.feature.home.viewmodel.HomeViewModel
import com.wiom.csp.feature.myteam.navigation.myTeamNavGraph
import com.wiom.csp.feature.netbox.navigation.netBoxNavGraph
import com.wiom.csp.feature.policies.navigation.policiesNavGraph
import com.wiom.csp.feature.settings.navigation.settingsNavGraph
import com.wiom.csp.feature.sla.navigation.slaNavGraph
import com.wiom.csp.feature.support.navigation.supportNavGraph
import com.wiom.csp.feature.wallet.navigation.walletNavGraph

@Composable
fun AppNavGraph(
    navController: NavHostController,
    isLoggedIn: Boolean,
) {
    val startDestination = if (isLoggedIn) AppRoutes.HOME else AUTH_GRAPH_ROUTE

    // Shared HomeViewModel scoped to nav graph so drilldown can call state machine
    val homeViewModel: HomeViewModel = hiltViewModel()

    NavHost(
        navController = navController,
        startDestination = startDestination,
    ) {
        // Auth flow — entry point when not logged in
        authNavGraph(
            navController = navController,
            onAuthenticated = {
                navController.navigate(AppRoutes.HOME) {
                    popUpTo(AUTH_GRAPH_ROUTE) { inclusive = true }
                }
            },
        )

        composable(AppRoutes.HOME) {
            HomeScreen(
                navController = navController,
                viewModel = homeViewModel,
            )
        }

        // Task drilldown — full screen (§2.11: action drilldown)
        // Route kept for deep linking; actual data comes from shared ViewModel
        composable(
            route = AppRoutes.TASK_DRILLDOWN,
            arguments = listOf(
                navArgument("taskId") { type = NavType.StringType },
                navArgument("taskType") { type = NavType.StringType },
                navArgument("currentState") { type = NavType.StringType },
            ),
        ) {
            val selectedTask by homeViewModel.selectedTask.collectAsStateWithLifecycle()
            val uiState by homeViewModel.uiState.collectAsStateWithLifecycle()
            val installExecutors = (uiState as? HomeUiState.Success)?.installExecutors ?: emptyList()
            // Observe live task from the list — not the snapshot.
            // After morph, the task in the list is updated; drilldown re-renders.
            val taskId = selectedTask?.id
            val liveTask = (uiState as? HomeUiState.Success)?.tasks?.find { it.id == taskId } ?: selectedTask
            if (liveTask != null) {
                TaskDrilldownScreen(
                    task = liveTask,
                    installExecutors = installExecutors,
                    onBack = {
                        homeViewModel.onDismissTaskDrilldown()
                        navController.popBackStack()
                    },
                    onSlotSubmitted = { id -> homeViewModel.onSlotSubmitted(id) },
                    onExecutorAssigned = { id, name, isSelf -> homeViewModel.onExecutorAssigned(id, name, isSelf) },
                    onExitConfirmed = { id -> homeViewModel.onExitConfirmed(id) },
                )
            }
        }

        // Wallet module (8 screens) — drawer entry
        walletNavGraph(navController)

        // NetBox module (10 surfaces) — drawer entry
        netBoxNavGraph(navController)

        // Stub modules — awaiting specs
        myTeamNavGraph(navController)
        slaNavGraph(navController)
        settingsNavGraph(navController)
        policiesNavGraph(navController)
        supportNavGraph(navController)
    }
}
