package com.wiom.csp.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.navArgument
import com.wiom.csp.core.common.navigation.AppRoutes
import com.wiom.csp.feature.auth.navigation.AUTH_GRAPH_ROUTE
import com.wiom.csp.feature.auth.navigation.authNavGraph
import com.wiom.csp.feature.installation.navigation.installationGraphRoute
import com.wiom.csp.feature.installation.navigation.installationNavGraph
import com.wiom.csp.feature.pickup.navigation.pickupGraphRoute
import com.wiom.csp.feature.pickup.navigation.pickupNavGraph
import com.wiom.csp.feature.home.ui.HomeScreen
import com.wiom.csp.feature.home.ui.HomeUiState
import com.wiom.csp.feature.home.ui.TaskDrilldownScreen
import com.wiom.csp.feature.home.ui.debug.AssuranceDebugScreen
import com.wiom.csp.feature.home.ui.debug.HomeDebugScreen
import com.wiom.csp.feature.home.ui.debug.RestoreDebugScreen
import com.wiom.csp.feature.home.viewmodel.HomeViewModel
import com.wiom.csp.feature.myteam.navigation.myTeamNavGraph
import com.wiom.csp.feature.netbox.navigation.netBoxNavGraph
import com.wiom.csp.feature.policies.navigation.policiesNavGraph
import com.wiom.csp.feature.settings.navigation.settingsNavGraph
import com.wiom.csp.feature.sla.navigation.slaNavGraph
import com.wiom.csp.feature.support.navigation.supportNavGraph
import com.wiom.csp.feature.recharge.navigation.rechargeNavGraph
import com.wiom.csp.feature.wallet.navigation.walletNavGraph

@Composable
fun AppNavGraph(
    navController: NavHostController,
    isLoggedIn: Boolean,
) {
    // When already logged in, go straight to home_graph (ViewModel only created here,
    // so getStrip() is never fired before the auth token exists).
    val startDestination = if (isLoggedIn) AppRoutes.HOME_GRAPH else AUTH_GRAPH_ROUTE

    NavHost(
        navController = navController,
        startDestination = startDestination,
    ) {
        // Auth flow — entry point when not logged in
        authNavGraph(
            navController = navController,
            onAuthenticated = {
                // Navigate to HOME_GRAPH (not HOME directly) so HomeViewModel is only
                // instantiated after the token has been written to SharedPreferences.
                navController.navigate(AppRoutes.HOME_GRAPH) {
                    popUpTo(AUTH_GRAPH_ROUTE) { inclusive = true }
                }
            },
        )

        // Home graph — HomeViewModel is scoped here so it's only created after auth.
        // Both HOME and TASK_DRILLDOWN share the same ViewModel instance via parentEntry.
        navigation(
            startDestination = AppRoutes.HOME,
            route = AppRoutes.HOME_GRAPH,
        ) {
            composable(AppRoutes.HOME) { backStackEntry: NavBackStackEntry ->
                val parentEntry = remember(backStackEntry) {
                    navController.getBackStackEntry(AppRoutes.HOME_GRAPH)
                }
                val homeViewModel: HomeViewModel = hiltViewModel(parentEntry)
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
            ) { backStackEntry: NavBackStackEntry ->
                val parentEntry = remember(backStackEntry) {
                    navController.getBackStackEntry(AppRoutes.HOME_GRAPH)
                }
                val homeViewModel: HomeViewModel = hiltViewModel(parentEntry)
                val selectedTask by homeViewModel.selectedTask.collectAsStateWithLifecycle()
                val uiState by homeViewModel.uiState.collectAsStateWithLifecycle()
                val installExecutors = (uiState as? HomeUiState.Success)?.installExecutors ?: emptyList()
                val restoreExecutors = (uiState as? HomeUiState.Success)?.restoreExecutors ?: emptyList()
                // Observe live task from the list — not the snapshot.
                // After morph, the task in the list is updated; drilldown re-renders.
                val taskId = selectedTask?.id
                val liveTask = (uiState as? HomeUiState.Success)?.tasks?.find { it.id == taskId } ?: selectedTask
                // Intercept system back so selectedTask is cleared before NavController pops.
                // Without this, HomeScreen's LaunchedEffect re-fires navigation in a loop.
                BackHandler {
                    homeViewModel.onDismissTaskDrilldown()
                    navController.popBackStack()
                }

                // Auto-pop back to home when ViewModel clears selectedTask (e.g. after resolve)
                if (selectedTask == null) {
                    androidx.compose.runtime.LaunchedEffect(Unit) {
                        navController.popBackStack()
                    }
                }

                if (liveTask != null) {
                    TaskDrilldownScreen(
                        task = liveTask,
                        installExecutors = installExecutors,
                        restoreExecutors = restoreExecutors,
                        onBack = {
                            homeViewModel.onDismissTaskDrilldown()
                            navController.popBackStack()
                        },
                        onSlotSubmitted = { id -> homeViewModel.onSlotSubmitted(id) },
                        onExecutorAssigned = { id, name, isSelf -> homeViewModel.onExecutorAssigned(id, name, isSelf) },
                        onExitConfirmed = { id -> homeViewModel.onExitConfirmed(id) },
                        onRestoreExecutorAssigned = { id, name, isSelf -> homeViewModel.onRestoreExecutorAssigned(id, name, isSelf) },
                        onRestoreProofAction = { id, step -> homeViewModel.onRestoreProofAction(id, step) },
                        onRestoreResolve = { id -> homeViewModel.onRestoreResolve(id) },
                        onRestoreDebugClick = { navController.navigate(AppRoutes.RESTORE_DEBUG) },
                        onStartInstallation = { taskId, customerMobile, bookingPaid ->
                            navController.navigate(installationGraphRoute(taskId, customerMobile, bookingPaid))
                        },
                        onStartPickup = { ticketId ->
                            navController.navigate(pickupGraphRoute(ticketId))
                        },
                    )
                }
            }

            // Debug panels — share HomeViewModel via parentEntry
            composable(AppRoutes.HOME_DEBUG) { backStackEntry ->
                val parentEntry = remember(backStackEntry) {
                    navController.getBackStackEntry(AppRoutes.HOME_GRAPH)
                }
                val homeViewModel: HomeViewModel = hiltViewModel(parentEntry)
                HomeDebugScreen(
                    viewModel = homeViewModel,
                    onBack = { navController.popBackStack() },
                )
            }

            composable(AppRoutes.ASSURANCE_DEBUG) { backStackEntry ->
                val parentEntry = remember(backStackEntry) {
                    navController.getBackStackEntry(AppRoutes.HOME_GRAPH)
                }
                val homeViewModel: HomeViewModel = hiltViewModel(parentEntry)
                AssuranceDebugScreen(
                    viewModel = homeViewModel,
                    onBack = { navController.popBackStack() },
                )
            }

            composable(AppRoutes.RESTORE_DEBUG) { backStackEntry ->
                val parentEntry = remember(backStackEntry) {
                    navController.getBackStackEntry(AppRoutes.HOME_GRAPH)
                }
                val homeViewModel: HomeViewModel = hiltViewModel(parentEntry)
                RestoreDebugScreen(
                    viewModel = homeViewModel,
                    onBack = { navController.popBackStack() },
                )
            }
        }

        // Installation flow — launched from SCHEDULED task drilldown CTA (Steps 1–5)
        installationNavGraph(
            navController = navController,
            onBack = { navController.popBackStack() },
            onPayment = { navController.popBackStack() }, // TODO: replace with payment route
            onInstallationComplete = {
                // Pop the entire installation graph back to home when Step 5 is done.
                navController.navigate(AppRoutes.HOME) {
                    popUpTo(AppRoutes.HOME_GRAPH) { inclusive = false }
                }
            },
        )

        // Pickup flow — launched from NETBOX task drilldown CTA
        pickupNavGraph(
            navController = navController,
            onBack = { navController.popBackStack() },
            onPickupComplete = {
                // Clear selectedTask so HomeScreen's LaunchedEffect doesn't re-navigate to drilldown
                try {
                    val homeEntry = navController.getBackStackEntry(AppRoutes.HOME_GRAPH)
                    androidx.lifecycle.ViewModelProvider(homeEntry)[HomeViewModel::class.java]
                        .onDismissTaskDrilldown()
                } catch (_: Exception) { }
                navController.navigate(AppRoutes.HOME) {
                    popUpTo(AppRoutes.HOME_GRAPH) { inclusive = false }
                }
            },
        )

        // Recharge module — standard recharge flow
        rechargeNavGraph(navController)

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
