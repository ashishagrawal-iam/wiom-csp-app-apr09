package com.wiom.csp.feature.wallet.navigation

import androidx.compose.runtime.remember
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

/**
 * Wallet module navigation graph — 8 surfaces.
 * Internal navigation. Parent wires the entry point (WalletRoutes.HOME).
 *
 * ENG-12 fix: getBackStackEntry(WALLET_GRAPH_ROUTE) must be wrapped in remember(backStackEntry).
 * Without remember, the lookup re-runs during exit recomposition (after BackHandler pops to HOME),
 * and throws IllegalArgumentException because wallet_graph is already off the stack. With remember
 * keyed on the current backStackEntry, the lookup happens once at first composition and the cached
 * parentEntry is reused during teardown.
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
                viewModel = androidx.hilt.navigation.compose.hiltViewModel(parentEntry),
            )
        }

        composable(route = WalletRoutes.LEDGER) { backStackEntry ->
            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(WALLET_GRAPH_ROUTE)
            }
            WalletLedgerScreen(navController = navController, viewModel = androidx.hilt.navigation.compose.hiltViewModel(parentEntry))
        }

        composable(route = WalletRoutes.DEPOSIT) { backStackEntry ->
            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(WALLET_GRAPH_ROUTE)
            }
            DepositDetailScreen(navController = navController, viewModel = androidx.hilt.navigation.compose.hiltViewModel(parentEntry))
        }

        composable(route = WalletRoutes.BANK_ACCOUNT) { backStackEntry ->
            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(WALLET_GRAPH_ROUTE)
            }
            BankAccountScreen(navController = navController, viewModel = androidx.hilt.navigation.compose.hiltViewModel(parentEntry))
        }

        composable(route = WalletRoutes.WITHDRAW) { backStackEntry ->
            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(WALLET_GRAPH_ROUTE)
            }
            WithdrawFlowScreen(navController = navController, viewModel = androidx.hilt.navigation.compose.hiltViewModel(parentEntry))
        }

        composable(route = WalletRoutes.ADD_BANK) { backStackEntry ->
            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(WALLET_GRAPH_ROUTE)
            }
            AddBankFlowScreen(navController = navController, viewModel = androidx.hilt.navigation.compose.hiltViewModel(parentEntry))
        }

        composable(route = WalletRoutes.DEACTIVATE_BANK) { backStackEntry ->
            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(WALLET_GRAPH_ROUTE)
            }
            DeactivateBankSheet(navController = navController, viewModel = androidx.hilt.navigation.compose.hiltViewModel(parentEntry))
        }

        composable(route = WalletRoutes.TRANSFER) { backStackEntry ->
            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(WALLET_GRAPH_ROUTE)
            }
            TransferFlowScreen(navController = navController, viewModel = androidx.hilt.navigation.compose.hiltViewModel(parentEntry))
        }

        // Debug panel — shares ViewModel with wallet graph
        composable(route = WalletRoutes.DEBUG) { backStackEntry ->
            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(WALLET_GRAPH_ROUTE)
            }
            val viewModel: com.wiom.csp.feature.wallet.viewmodel.WalletViewModel =
                androidx.hilt.navigation.compose.hiltViewModel(parentEntry)
            WalletDebugScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
            )
        }
    }
}
