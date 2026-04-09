package com.wiom.csp.feature.wallet.navigation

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
 */
const val WALLET_GRAPH_ROUTE = "wallet_graph"

fun NavGraphBuilder.walletNavGraph(navController: NavController) {
    navigation(
        startDestination = WalletRoutes.HOME,
        route = WALLET_GRAPH_ROUTE,
    ) {
        composable(route = WalletRoutes.HOME) { backStackEntry ->
            val parentEntry = navController.getBackStackEntry(WALLET_GRAPH_ROUTE)
            WalletHomeScreen(
                navController = navController,
                viewModel = androidx.hilt.navigation.compose.hiltViewModel(parentEntry),
            )
        }

        composable(route = WalletRoutes.LEDGER) {
            WalletLedgerScreen(navController = navController)
        }

        composable(route = WalletRoutes.DEPOSIT) {
            DepositDetailScreen(navController = navController)
        }

        composable(route = WalletRoutes.BANK_ACCOUNT) {
            BankAccountScreen(navController = navController)
        }

        composable(route = WalletRoutes.WITHDRAW) {
            WithdrawFlowScreen(navController = navController)
        }

        composable(route = WalletRoutes.ADD_BANK) {
            AddBankFlowScreen(navController = navController)
        }

        composable(route = WalletRoutes.DEACTIVATE_BANK) {
            DeactivateBankSheet(navController = navController)
        }

        composable(route = WalletRoutes.TRANSFER) {
            TransferFlowScreen(navController = navController)
        }

        // Debug panel — shares ViewModel with wallet graph
        composable(route = WalletRoutes.DEBUG) { backStackEntry ->
            val parentEntry = navController.getBackStackEntry(WALLET_GRAPH_ROUTE)
            val viewModel: com.wiom.csp.feature.wallet.viewmodel.WalletViewModel =
                androidx.hilt.navigation.compose.hiltViewModel(parentEntry)
            WalletDebugScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
            )
        }
    }
}
