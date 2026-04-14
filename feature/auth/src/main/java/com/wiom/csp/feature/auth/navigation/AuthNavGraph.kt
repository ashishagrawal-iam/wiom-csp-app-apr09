package com.wiom.csp.feature.auth.navigation

import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import com.wiom.csp.feature.auth.ui.IdLoginScreen
import com.wiom.csp.feature.auth.ui.LoginScreen
import com.wiom.csp.feature.auth.ui.OtpScreen
import com.wiom.csp.feature.auth.viewmodel.AuthViewModel
import com.wiom.csp.feature.auth.viewmodel.PermissionViewModel

const val AUTH_GRAPH_ROUTE = "auth_graph"

private object AuthRoutes {
    const val LOGIN = "auth_login"
    const val OTP = "auth_otp"
    const val ID_LOGIN = "auth_id_login"
}

fun NavGraphBuilder.authNavGraph(
    navController: NavController,
    onAuthenticated: () -> Unit,
) {
    navigation(
        startDestination = AuthRoutes.LOGIN,
        route = AUTH_GRAPH_ROUTE,
    ) {
        composable(route = AuthRoutes.LOGIN) { backStackEntry ->
            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(AUTH_GRAPH_ROUTE)
            }
            val viewModel: AuthViewModel = hiltViewModel(parentEntry)
            val permissionViewModel: PermissionViewModel = hiltViewModel(parentEntry)
            LoginScreen(
                viewModel = viewModel,
                permissionViewModel = permissionViewModel,
                onOtpSent = {
                    navController.navigate(AuthRoutes.OTP) {
                        launchSingleTop = true
                    }
                },
                onLoginWithId = {
                    navController.navigate(AuthRoutes.ID_LOGIN) {
                        launchSingleTop = true
                    }
                },
            )
        }

        composable(route = AuthRoutes.OTP) { backStackEntry ->
            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(AUTH_GRAPH_ROUTE)
            }
            val viewModel: AuthViewModel = hiltViewModel(parentEntry)
            val phoneNumber by viewModel.pendingPhone.collectAsStateWithLifecycle()
            OtpScreen(
                phoneNumber = phoneNumber,
                viewModel = viewModel,
                onVerified = onAuthenticated,
                onChangeNumber = {
                    viewModel.backToPhone()
                    navController.popBackStack()
                },
            )
        }

        composable(route = AuthRoutes.ID_LOGIN) { backStackEntry ->
            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(AUTH_GRAPH_ROUTE)
            }
            val viewModel: AuthViewModel = hiltViewModel(parentEntry)
            IdLoginScreen(
                viewModel = viewModel,
                onVerified = onAuthenticated,
                onBackToOtp = {
                    viewModel.resetError()
                    navController.popBackStack()
                },
            )
        }
    }
}
