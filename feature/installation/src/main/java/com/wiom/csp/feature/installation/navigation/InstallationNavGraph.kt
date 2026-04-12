package com.wiom.csp.feature.installation.navigation

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import com.wiom.csp.feature.installation.ui.AadhaarScreen
import com.wiom.csp.feature.installation.ui.InstallationEvent
import com.wiom.csp.feature.installation.ui.SelfieScreen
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
    const val SELFIE = "installation_selfie"
    const val AADHAAR = "installation_aadhaar"
}

// ---------------------------------------------------------------------------
// Nav graph builder extension
// ---------------------------------------------------------------------------

/**
 * Registers the installation feature navigation graph.
 *
 * The ViewModel ([InstallationViewModel]) is scoped to [INSTALLATION_GRAPH_ROUTE]
 * so its state — captured photo URIs, submission status — survives navigation
 * between the Selfie and Aadhaar screens without re-fetching.
 *
 * ENG-12 pattern: every `getBackStackEntry` call is wrapped in `remember(backStackEntry)`
 * to prevent crashes during exit recomposition (back-stack graph entry already popped).
 *
 * Caller responsibilities:
 *   [onBack]           – navigate the agent out of the installation flow (e.g. pop to home).
 *   [onPayment]        – navigate to the payment screen (Step 2.5).
 *   [onSwitchDevice]   – navigate to the switch-on device screen (Step 3, already-paid path).
 *
 * The installation module intentionally does NOT depend on AppRoutes — destinations
 * outside this module are injected as lambdas. This keeps the feature decoupled.
 */
fun NavGraphBuilder.installationNavGraph(
    navController: NavController,
    onBack: () -> Unit,
    onPayment: () -> Unit,
    onSwitchDevice: () -> Unit,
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

            // Collect one-shot events and drive navigation from the graph layer.
            LaunchedEffect(viewModel) {
                viewModel.events.collect { event ->
                    when (event) {
                        is InstallationEvent.NavigateToAadhaar ->
                            navController.navigate(InstallationRoutes.AADHAAR)
                        else -> { /* Aadhaar-step events — not emitted from Selfie */ }
                    }
                }
            }

            SelfieScreen(
                viewModel = viewModel,
                onBack = onBack,
            )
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
                        is InstallationEvent.NavigateToSwitchDevice -> onSwitchDevice()
                        else -> { /* Selfie-step events — handled on the previous screen */ }
                    }
                }
            }

            AadhaarScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
            )
        }
    }
}
