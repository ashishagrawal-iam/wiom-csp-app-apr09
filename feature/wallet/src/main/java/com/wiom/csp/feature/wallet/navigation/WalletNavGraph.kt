package com.wiom.csp.feature.wallet.navigation

import androidx.compose.runtime.remember
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import com.wiom.csp.feature.wallet.ui.AddBankFlowScreen
import com.wiom.csp.feature.wallet.ui.BankAccountScreen
import com.wiom.csp.feature.wallet.ui.DeactivateBankSheet
import com.wiom.csp.feature.wallet.ui.DepositDetailScreen
import com.wiom.csp.feature.wallet.ui.TransferFlowScreen
import com.wiom.csp.feature.wallet.ui.WalletDebugScreen
import com.wiom.csp.feature.wallet.ui.WalletHomeScreen
import com.wiom.csp.feature.wallet.ui.WalletLedgerScreen
import com.wiom.csp.feature.wallet.ui.WithdrawFlowScreen
import com.wiom.csp.feature.wallet.viewmodel.WalletViewModel

/**
 * Wallet module navigation graph — 8 surfaces.
 * Internal navigation. Parent wires the entry point (WalletRoutes.HOME).
 *
 * Every composable wraps getBackStackEntry in remember(backStackEntry) to prevent
 * IllegalArgumentException during exit animations when wallet_graph is no longer
 * on the back stack but the composable is still being recomposed.
 */
const val WALLET_GRAPH_ROUTE = "wallet_graph"

fun NavGraphBuilder.walletNavGraph(navController: NavController) {
    navigation(
        startDestination = WalletRoutes.HOME,
        route = WALLET_GRAPH_ROUTE,
    ) {
        composable(route = WalletRoutes.HOME) { backStackEntry ->
            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(WALLET_GRAPH_ROUTE)
            }
            WalletHomeScreen(
                navController = navController,
                viewModel = hiltViewModel(parentEntry),
            )
        }

        composable(route = WalletRoutes.LEDGER) { backStackEntry ->
            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(WALLET_GRAPH_ROUTE)
            }
            WalletLedgerScreen(
                navController = navController,
                viewModel = hiltViewModel(parentEntry),
            )
        }

        composable(route = WalletRoutes.DEPOSIT) { backStackEntry ->
            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(WALLET_GRAPH_ROUTE)
            }
            DepositDetailScreen(
                navController = navController,
                viewModel = hiltViewModel(parentEntry),
            )
        }

        composable(route = WalletRoutes.BANK_ACCOUNT) { backStackEntry ->
            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(WALLET_GRAPH_ROUTE)
            }
            BankAccountScreen(
                navController = navController,
                viewModel = hiltViewModel(parentEntry),
            )
        }

        composable(route = WalletRoutes.WITHDRAW) { backStackEntry ->
            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(WALLET_GRAPH_ROUTE)
            }
            WithdrawFlowScreen(
                navController = navController,
                viewModel = hiltViewModel(parentEntry),
            )
        }

        composable(route = WalletRoutes.ADD_BANK) { backStackEntry ->
            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(WALLET_GRAPH_ROUTE)
            }
            AddBankFlowScreen(
                navController = navController,
                viewModel = hiltViewModel(parentEntry),
            )
        }

        composable(route = WalletRoutes.DEACTIVATE_BANK) { backStackEntry ->
            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(WALLET_GRAPH_ROUTE)
            }
            DeactivateBankSheet(
                navController = navController,
                viewModel = hiltViewModel(parentEntry),
            )
        }

        composable(route = WalletRoutes.TRANSFER) { backStackEntry ->
            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(WALLET_GRAPH_ROUTE)
            }
            TransferFlowScreen(
                navController = navController,
                viewModel = hiltViewModel(parentEntry),
            )
        }

        composable(route = WalletRoutes.DEBUG) { backStackEntry ->
            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(WALLET_GRAPH_ROUTE)
            }
            WalletDebugScreen(
                viewModel = hiltViewModel<WalletViewModel>(parentEntry),
                onBack = { navController.popBackStack() },
            )
        }
    }
}
