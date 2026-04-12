package com.wiom.csp.feature.installation.navigation

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import com.wiom.csp.feature.installation.ui.AadhaarScreen
import com.wiom.csp.feature.installation.ui.AskCustomerToRateScreen
import com.wiom.csp.feature.installation.ui.ConfiguringRouterScreen
import com.wiom.csp.feature.installation.ui.ConfirmCustomerDetailsScreen
import com.wiom.csp.feature.installation.ui.HappyCodeScreen
import com.wiom.csp.feature.installation.ui.InstallationCompleteScreen
import com.wiom.csp.feature.installation.ui.InstallationEvent
import com.wiom.csp.feature.installation.ui.OpticalPowerScreen
import com.wiom.csp.feature.installation.ui.RatingScreen
import com.wiom.csp.feature.installation.ui.RouterConfigScreen
import com.wiom.csp.feature.installation.ui.SelfieScreen
import com.wiom.csp.feature.installation.ui.SpeedTestScreen
import com.wiom.csp.feature.installation.ui.SwitchOnDeviceScreen
import com.wiom.csp.feature.installation.viewmodel.InstallationViewModel

// ---------------------------------------------------------------------------
// Route constants
// ---------------------------------------------------------------------------

/**
 * The installation graph route pattern.
 *
 * Arguments embedded as path segments (all are safe alphanumeric/bool strings):
 *   taskId         – numeric task identifier (passed as String for nav safety)
 *   customerMobile – 10-digit mobile number
 *   bookingPaid    – "true" / "false"
 *
 * Entry point for the host (AppNavGraph or task drilldown):
 *   navController.navigate(installationGraphRoute(taskId, mobile, paid))
 */
const val INSTALLATION_GRAPH_ROUTE =
    "installation_graph/{taskId}/{customerMobile}/{bookingPaid}"

/**
 * Builds the fully-qualified graph entry route string with concrete argument values.
 * Use this when calling [NavController.navigate] from outside the module.
 */
fun installationGraphRoute(
    taskId: String,
    customerMobile: String,
    bookingPaid: Boolean,
): String = "installation_graph/$taskId/$customerMobile/$bookingPaid"

internal object InstallationRoutes {
    const val SELFIE                   = "installation_selfie"
    const val AADHAAR                  = "installation_aadhaar"
    const val SWITCH_ON_DEVICE         = "installation_switch_on_device"
    const val CONFIRM_CUSTOMER_DETAILS = "installation_confirm_customer_details"
    const val ROUTER_CONFIG            = "installation_router_config"
    const val CONFIGURING_ROUTER       = "installation_configuring_router"
    const val OPTICAL_POWER            = "installation_optical_power"
    const val SPEED_TEST               = "installation_speed_test"
    const val ASK_CUSTOMER_TO_RATE     = "installation_ask_customer_to_rate"
    const val HAPPY_CODE               = "installation_happy_code"
    const val RATING                   = "installation_rating"
    const val INSTALLATION_COMPLETE    = "installation_complete"
}

// ---------------------------------------------------------------------------
// Nav graph builder extension
// ---------------------------------------------------------------------------

/**
 * Registers the full installation feature navigation graph (Steps 1 – 9).
 *
 * The ViewModel ([InstallationViewModel]) is scoped to [INSTALLATION_GRAPH_ROUTE]
 * so its state — captured photo URIs, form values, speed test results — survives
 * navigation between steps without re-fetching.
 *
 * Flow overview:
 *   Selfie (1) → Aadhaar (2) → Switch On Device (3) → Confirm Customer Details (4)
 *   → Router Config (5a) → Configuring Router (5b) → Optical Power (5c)
 *   → Speed Test (6) → Ask Customer to Rate (6b)
 *   → Happy Code (7) → Rating (8) → Installation Complete (9)
 *
 * Caller responsibilities:
 *   [onBack]                 – exit installation flow (e.g. pop back to home/task list).
 *   [onPayment]              – navigate to the payment screen (Step 2.5, unpaid path).
 *   [onInstallationComplete] – called after Step 9 (InstallationComplete) auto-dismisses.
 */
fun NavGraphBuilder.installationNavGraph(
    navController: NavController,
    onBack: () -> Unit,
    onPayment: () -> Unit,
    onInstallationComplete: () -> Unit,
) {
    navigation(
        startDestination = InstallationRoutes.SELFIE,
        route = INSTALLATION_GRAPH_ROUTE,
    ) {
        // -----------------------------------------------------------------
        // Screen 1 — Selfie
        // -----------------------------------------------------------------
        composable(route = InstallationRoutes.SELFIE) { backStackEntry ->
            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(INSTALLATION_GRAPH_ROUTE)
            }
            val viewModel: InstallationViewModel = hiltViewModel(parentEntry)

            LaunchedEffect(viewModel) {
                viewModel.events.collect { event ->
                    when (event) {
                        is InstallationEvent.NavigateToAadhaar ->
                            navController.navigate(InstallationRoutes.AADHAAR)
                        else -> { /* Events for later steps */ }
                    }
                }
            }

            SelfieScreen(viewModel = viewModel, onBack = onBack)
        }

        // -----------------------------------------------------------------
        // Screen 2 — Aadhaar
        // -----------------------------------------------------------------
        composable(route = InstallationRoutes.AADHAAR) { backStackEntry ->
            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(INSTALLATION_GRAPH_ROUTE)
            }
            val viewModel: InstallationViewModel = hiltViewModel(parentEntry)

            LaunchedEffect(viewModel) {
                viewModel.events.collect { event ->
                    when (event) {
                        is InstallationEvent.NavigateToPayment -> onPayment()
                        is InstallationEvent.NavigateToSwitchDevice ->
                            navController.navigate(InstallationRoutes.SWITCH_ON_DEVICE)
                        else -> { /* Events for other steps */ }
                    }
                }
            }

            AadhaarScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
        }

        // -----------------------------------------------------------------
        // Screen 3 — Switch On Device
        // -----------------------------------------------------------------
        composable(route = InstallationRoutes.SWITCH_ON_DEVICE) { backStackEntry ->
            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(INSTALLATION_GRAPH_ROUTE)
            }
            val viewModel: InstallationViewModel = hiltViewModel(parentEntry)

            LaunchedEffect(viewModel) {
                viewModel.events.collect { event ->
                    when (event) {
                        is InstallationEvent.NavigateToConfirmCustomerDetails ->
                            navController.navigate(InstallationRoutes.CONFIRM_CUSTOMER_DETAILS)
                        else -> { /* Events for other steps */ }
                    }
                }
            }

            SwitchOnDeviceScreen(viewModel = viewModel, onBack = onBack)
        }

        // -----------------------------------------------------------------
        // Screen 4 — Confirm Customer Details
        // -----------------------------------------------------------------
        composable(route = InstallationRoutes.CONFIRM_CUSTOMER_DETAILS) { backStackEntry ->
            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(INSTALLATION_GRAPH_ROUTE)
            }
            val viewModel: InstallationViewModel = hiltViewModel(parentEntry)

            LaunchedEffect(viewModel) {
                viewModel.events.collect { event ->
                    when (event) {
                        is InstallationEvent.NavigateToRouterConfig ->
                            navController.navigate(InstallationRoutes.ROUTER_CONFIG)
                        else -> { /* Events for other steps */ }
                    }
                }
            }

            ConfirmCustomerDetailsScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
            )
        }

        // -----------------------------------------------------------------
        // Screen 5a — Router Config (device verification + ISP form)
        // -----------------------------------------------------------------
        composable(route = InstallationRoutes.ROUTER_CONFIG) { backStackEntry ->
            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(INSTALLATION_GRAPH_ROUTE)
            }
            val viewModel: InstallationViewModel = hiltViewModel(parentEntry)

            LaunchedEffect(viewModel) {
                viewModel.events.collect { event ->
                    when (event) {
                        is InstallationEvent.NavigateToConfiguringRouter ->
                            navController.navigate(InstallationRoutes.CONFIGURING_ROUTER)
                        else -> { /* Events for other steps */ }
                    }
                }
            }

            RouterConfigScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
            )
        }

        // -----------------------------------------------------------------
        // Screen 5b — Configuring Router (WiFi + SSH orchestrator)
        // -----------------------------------------------------------------
        composable(route = InstallationRoutes.CONFIGURING_ROUTER) { backStackEntry ->
            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(INSTALLATION_GRAPH_ROUTE)
            }
            val viewModel: InstallationViewModel = hiltViewModel(parentEntry)

            LaunchedEffect(viewModel) {
                viewModel.events.collect { event ->
                    when (event) {
                        is InstallationEvent.NavigateToOpticalPower ->
                            navController.navigate(InstallationRoutes.OPTICAL_POWER)
                        else -> { /* Events for other steps */ }
                    }
                }
            }

            ConfiguringRouterScreen(
                viewModel = viewModel,
                // "Cancel" pops back to RouterConfig so the agent can adjust settings.
                onCancel = { navController.popBackStack() },
            )
        }

        // -----------------------------------------------------------------
        // Screen 5c — Optical Power Check
        // -----------------------------------------------------------------
        composable(route = InstallationRoutes.OPTICAL_POWER) { backStackEntry ->
            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(INSTALLATION_GRAPH_ROUTE)
            }
            val viewModel: InstallationViewModel = hiltViewModel(parentEntry)

            LaunchedEffect(viewModel) {
                viewModel.events.collect { event ->
                    when (event) {
                        is InstallationEvent.NavigateToSpeedTest ->
                            navController.navigate(InstallationRoutes.SPEED_TEST)
                        else -> { /* Events for other steps */ }
                    }
                }
            }

            OpticalPowerScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
            )
        }

        // -----------------------------------------------------------------
        // Screen 6 — Speed Test
        // -----------------------------------------------------------------
        composable(route = InstallationRoutes.SPEED_TEST) { backStackEntry ->
            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(INSTALLATION_GRAPH_ROUTE)
            }
            val viewModel: InstallationViewModel = hiltViewModel(parentEntry)

            LaunchedEffect(viewModel) {
                viewModel.events.collect { event ->
                    when (event) {
                        is InstallationEvent.NavigateToAskCustomerToRate ->
                            navController.navigate(InstallationRoutes.ASK_CUSTOMER_TO_RATE)
                        else -> { /* Events for other steps */ }
                    }
                }
            }

            SpeedTestScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
            )
        }

        // -----------------------------------------------------------------
        // Screen 6b — Ask Customer to Rate (hand-off screen)
        // -----------------------------------------------------------------
        composable(route = InstallationRoutes.ASK_CUSTOMER_TO_RATE) { backStackEntry ->
            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(INSTALLATION_GRAPH_ROUTE)
            }
            val viewModel: InstallationViewModel = hiltViewModel(parentEntry)

            LaunchedEffect(viewModel) {
                viewModel.events.collect { event ->
                    when (event) {
                        is InstallationEvent.NavigateToHappyCode ->
                            navController.navigate(InstallationRoutes.HAPPY_CODE)
                        else -> { /* Events for other steps */ }
                    }
                }
            }

            AskCustomerToRateScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
            )
        }

        // -----------------------------------------------------------------
        // Screen 7 — Happy Code (customer 4-digit OTP)
        // -----------------------------------------------------------------
        composable(route = InstallationRoutes.HAPPY_CODE) { backStackEntry ->
            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(INSTALLATION_GRAPH_ROUTE)
            }
            val viewModel: InstallationViewModel = hiltViewModel(parentEntry)

            LaunchedEffect(viewModel) {
                viewModel.events.collect { event ->
                    when (event) {
                        is InstallationEvent.NavigateToRating ->
                            navController.navigate(InstallationRoutes.RATING)
                        else -> { /* Events for other steps */ }
                    }
                }
            }

            HappyCodeScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
            )
        }

        // -----------------------------------------------------------------
        // Screen 8 — Rating
        // -----------------------------------------------------------------
        composable(route = InstallationRoutes.RATING) { backStackEntry ->
            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(INSTALLATION_GRAPH_ROUTE)
            }
            val viewModel: InstallationViewModel = hiltViewModel(parentEntry)

            LaunchedEffect(viewModel) {
                viewModel.events.collect { event ->
                    when (event) {
                        is InstallationEvent.NavigateToInstallationComplete ->
                            navController.navigate(InstallationRoutes.INSTALLATION_COMPLETE)
                        else -> { /* Events for other steps */ }
                    }
                }
            }

            RatingScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
            )
        }

        // -----------------------------------------------------------------
        // Screen 9 — Installation Complete (thank-you / auto-dismiss)
        // -----------------------------------------------------------------
        composable(route = InstallationRoutes.INSTALLATION_COMPLETE) {
            // No ViewModel needed — this screen is purely presentational.
            // onComplete pops the whole installation graph and hands control back to AppNavGraph.
            InstallationCompleteScreen(
                onComplete = onInstallationComplete,
            )
        }
    }
}
