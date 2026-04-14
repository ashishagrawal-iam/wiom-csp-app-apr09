package com.wiom.csp.feature.pickup.navigation

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import com.wiom.csp.feature.pickup.ui.FrontPhotoDemoScreen
import com.wiom.csp.feature.pickup.ui.BackPhotoDemoScreen
import com.wiom.csp.feature.pickup.ui.PhotoCaptureScreen
import com.wiom.csp.feature.pickup.ui.PickupEvent
import com.wiom.csp.feature.pickup.ui.ScanDeviceIdScreen
import com.wiom.csp.feature.pickup.ui.ScoreScreen
import com.wiom.csp.feature.pickup.ui.TicketDetailsScreen
import com.wiom.csp.feature.pickup.ui.TransitionScreen
import com.wiom.csp.feature.pickup.ui.VerificationPendingScreen
import com.wiom.csp.feature.pickup.ui.VerificationRejectedScreen
import com.wiom.csp.feature.pickup.viewmodel.PickupViewModel

const val PICKUP_GRAPH_ROUTE = "pickup_graph/{ticketId}"

fun pickupGraphRoute(ticketId: String): String = "pickup_graph/$ticketId"

internal object PickupRoutes {
    const val TICKET_DETAILS        = "pickup_ticket_details"
    const val VERIFICATION_PENDING  = "pickup_verification_pending"
    const val VERIFICATION_REJECTED = "pickup_verification_rejected"
    const val SCAN_DEVICE_ID        = "pickup_scan_device_id"
    const val FRONT_PHOTO_DEMO      = "pickup_front_photo_demo"
    const val FRONT_PHOTO_CAPTURE   = "pickup_front_photo_capture"
    const val BACK_PHOTO_DEMO       = "pickup_back_photo_demo"
    const val BACK_PHOTO_CAPTURE    = "pickup_back_photo_capture"
    const val TRANSITION            = "pickup_transition"
    const val SCORE                 = "pickup_score"
}

fun NavGraphBuilder.pickupNavGraph(
    navController: NavController,
    onBack: () -> Unit,
    onPickupComplete: () -> Unit,
) {
    navigation(
        startDestination = PickupRoutes.TICKET_DETAILS,
        route = PICKUP_GRAPH_ROUTE,
    ) {
        // -----------------------------------------------------------------
        // Screen 1 — Ticket Details
        // -----------------------------------------------------------------
        composable(route = PickupRoutes.TICKET_DETAILS) { backStackEntry ->
            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(PICKUP_GRAPH_ROUTE)
            }
            val viewModel: PickupViewModel = hiltViewModel(parentEntry)

            LaunchedEffect(viewModel) {
                viewModel.events.collect { event ->
                    when (event) {
                        is PickupEvent.NavigateToVerificationPending ->
                            navController.navigate(PickupRoutes.VERIFICATION_PENDING)
                        is PickupEvent.NavigateToVerificationRejected ->
                            navController.navigate(PickupRoutes.VERIFICATION_REJECTED)
                        is PickupEvent.NavigateToScanDeviceId ->
                            navController.navigate(PickupRoutes.SCAN_DEVICE_ID)
                        is PickupEvent.NavigateToHome -> onPickupComplete()
                        else -> { /* handled by other screens */ }
                    }
                }
            }

            TicketDetailsScreen(viewModel = viewModel, onBack = onBack)
        }

        // -----------------------------------------------------------------
        // Screen 2 — Verification Pending
        // -----------------------------------------------------------------
        composable(route = PickupRoutes.VERIFICATION_PENDING) { backStackEntry ->
            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(PICKUP_GRAPH_ROUTE)
            }
            val viewModel: PickupViewModel = hiltViewModel(parentEntry)

            LaunchedEffect(viewModel) {
                viewModel.events.collect { event ->
                    when (event) {
                        is PickupEvent.NavigateToTicketDetails ->
                            navController.popBackStack(PickupRoutes.TICKET_DETAILS, inclusive = false)
                        else -> { }
                    }
                }
            }

            VerificationPendingScreen(
                viewModel = viewModel,
                onClose = onPickupComplete,
            )
        }

        // -----------------------------------------------------------------
        // Screen 3 — Verification Rejected
        // -----------------------------------------------------------------
        composable(route = PickupRoutes.VERIFICATION_REJECTED) { backStackEntry ->
            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(PICKUP_GRAPH_ROUTE)
            }
            val viewModel: PickupViewModel = hiltViewModel(parentEntry)

            LaunchedEffect(viewModel) {
                viewModel.events.collect { event ->
                    when (event) {
                        is PickupEvent.NavigateToFrontDemo ->
                            navController.navigate(PickupRoutes.FRONT_PHOTO_DEMO)
                        else -> { }
                    }
                }
            }

            VerificationRejectedScreen(viewModel = viewModel, onClose = onPickupComplete)
        }

        // -----------------------------------------------------------------
        // Screen 4 — Scan Device ID
        // -----------------------------------------------------------------
        composable(route = PickupRoutes.SCAN_DEVICE_ID) { backStackEntry ->
            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(PICKUP_GRAPH_ROUTE)
            }
            val viewModel: PickupViewModel = hiltViewModel(parentEntry)

            LaunchedEffect(viewModel) {
                viewModel.events.collect { event ->
                    when (event) {
                        is PickupEvent.NavigateToFrontDemo ->
                            navController.navigate(PickupRoutes.FRONT_PHOTO_DEMO)
                        is PickupEvent.NavigateToTransition ->
                            navController.navigate(PickupRoutes.TRANSITION)
                        else -> { }
                    }
                }
            }

            ScanDeviceIdScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
        }

        // -----------------------------------------------------------------
        // Screen 5 — Front Photo Demo
        // -----------------------------------------------------------------
        composable(route = PickupRoutes.FRONT_PHOTO_DEMO) { backStackEntry ->
            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(PICKUP_GRAPH_ROUTE)
            }
            val viewModel: PickupViewModel = hiltViewModel(parentEntry)

            LaunchedEffect(viewModel) {
                viewModel.events.collect { event ->
                    when (event) {
                        is PickupEvent.NavigateToFrontCapture ->
                            navController.navigate(PickupRoutes.FRONT_PHOTO_CAPTURE)
                        else -> { }
                    }
                }
            }

            FrontPhotoDemoScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
        }

        // -----------------------------------------------------------------
        // Screen 6 — Front Photo Capture
        // -----------------------------------------------------------------
        composable(route = PickupRoutes.FRONT_PHOTO_CAPTURE) { backStackEntry ->
            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(PICKUP_GRAPH_ROUTE)
            }
            val viewModel: PickupViewModel = hiltViewModel(parentEntry)

            LaunchedEffect(viewModel) {
                viewModel.events.collect { event ->
                    when (event) {
                        is PickupEvent.NavigateToBackDemo ->
                            navController.navigate(PickupRoutes.BACK_PHOTO_DEMO)
                        else -> { }
                    }
                }
            }

            PhotoCaptureScreen(
                viewModel = viewModel,
                isFront = true,
                onClose = onPickupComplete,
            )
        }

        // -----------------------------------------------------------------
        // Screen 7 — Back Photo Demo
        // -----------------------------------------------------------------
        composable(route = PickupRoutes.BACK_PHOTO_DEMO) { backStackEntry ->
            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(PICKUP_GRAPH_ROUTE)
            }
            val viewModel: PickupViewModel = hiltViewModel(parentEntry)

            LaunchedEffect(viewModel) {
                viewModel.events.collect { event ->
                    when (event) {
                        is PickupEvent.NavigateToBackCapture ->
                            navController.navigate(PickupRoutes.BACK_PHOTO_CAPTURE)
                        else -> { }
                    }
                }
            }

            BackPhotoDemoScreen(viewModel = viewModel, onClose = onPickupComplete)
        }

        // -----------------------------------------------------------------
        // Screen 8 — Back Photo Capture
        // -----------------------------------------------------------------
        composable(route = PickupRoutes.BACK_PHOTO_CAPTURE) { backStackEntry ->
            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(PICKUP_GRAPH_ROUTE)
            }
            val viewModel: PickupViewModel = hiltViewModel(parentEntry)

            LaunchedEffect(viewModel) {
                viewModel.events.collect { event ->
                    when (event) {
                        is PickupEvent.NavigateToTransition ->
                            navController.navigate(PickupRoutes.TRANSITION)
                        else -> { }
                    }
                }
            }

            PhotoCaptureScreen(
                viewModel = viewModel,
                isFront = false,
                onClose = onPickupComplete,
            )
        }

        // -----------------------------------------------------------------
        // Screen 9 — Transition (success/failure animation)
        // -----------------------------------------------------------------
        composable(route = PickupRoutes.TRANSITION) { backStackEntry ->
            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(PICKUP_GRAPH_ROUTE)
            }
            val viewModel: PickupViewModel = hiltViewModel(parentEntry)

            LaunchedEffect(viewModel) {
                viewModel.events.collect { event ->
                    when (event) {
                        is PickupEvent.NavigateToScore ->
                            navController.navigate(PickupRoutes.SCORE)
                        else -> { }
                    }
                }
            }

            TransitionScreen(viewModel = viewModel, onClose = onPickupComplete)
        }

        // -----------------------------------------------------------------
        // Screen 10 — Score
        // -----------------------------------------------------------------
        composable(route = PickupRoutes.SCORE) {
            val parentEntry = remember(it) {
                navController.getBackStackEntry(PICKUP_GRAPH_ROUTE)
            }
            val viewModel: PickupViewModel = hiltViewModel(parentEntry)

            ScoreScreen(viewModel = viewModel, onComplete = onPickupComplete)
        }
    }
}
