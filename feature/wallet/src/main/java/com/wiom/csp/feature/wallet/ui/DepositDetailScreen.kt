package com.wiom.csp.feature.wallet.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.wiom.csp.core.common.composables.ModuleHeader
import com.wiom.csp.core.common.labels.WiomLabels
import com.wiom.csp.core.common.theme.WiomColors
import com.wiom.csp.core.common.theme.WiomRadius
import com.wiom.csp.core.common.theme.WiomSpacing
import com.wiom.csp.core.common.theme.WiomTextStyle
import com.wiom.csp.core.model.wallet.DepositResponse
import com.wiom.csp.core.model.wallet.TransactionDirection
import com.wiom.csp.core.model.wallet.WalletState
import com.wiom.csp.feature.wallet.navigation.WalletRoutes
import com.wiom.csp.feature.wallet.ui.components.CashStatusPill
import com.wiom.csp.feature.wallet.ui.components.ShimmerCard
import com.wiom.csp.feature.wallet.ui.components.TransactionDivider
import com.wiom.csp.feature.wallet.ui.components.WalletCard
import com.wiom.csp.feature.wallet.ui.components.WalletSecondaryCta
import com.wiom.csp.feature.wallet.viewmodel.DepositUiState
import com.wiom.csp.feature.wallet.viewmodel.WalletHomeUiState
import com.wiom.csp.feature.wallet.viewmodel.WalletViewModel

@Composable
fun DepositDetailScreen(
    navController: NavController,
    viewModel: WalletViewModel = hiltViewModel(),
) {
    val depositState by viewModel.depositState.collectAsStateWithLifecycle()
    val homeState by viewModel.homeState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.loadDeposit()
    }

    Scaffold(
        topBar = {
            ModuleHeader(
                title = WiomLabels.get("deposit.screen.title"),
                onBackClick = { navController.popBackStack() },
            )
        },
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(WiomColors.bgScreen),
        ) {
            when (val state = depositState) {
                is DepositUiState.Loading -> {
                    Column(modifier = Modifier.padding(WiomSpacing.lg)) {
                        repeat(3) { ShimmerCard(); Spacer(Modifier.height(WiomSpacing.sm)) }
                    }
                }

                is DepositUiState.Error -> {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(WiomSpacing.lg),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Spacer(Modifier.height(48.dp))
                        Icon(
                            imageVector = Icons.Filled.ErrorOutline,
                            contentDescription = null,
                            tint = WiomColors.textHint,
                            modifier = Modifier.size(32.dp),
                        )
                        Spacer(Modifier.height(WiomSpacing.lg))
                        WalletSecondaryCta(
                            text = WiomLabels.get("error.cta.retry"),
                            onClick = { viewModel.loadDeposit() },
                        )
                    }
                }

                is DepositUiState.Loaded -> {
                    DepositLoadedContent(
                        data = state.data,
                        homeState = homeState,
                        navController = navController,
                        viewModel = viewModel,
                    )
                }
            }
        }
    }
}

@Composable
private fun DepositLoadedContent(
    data: DepositResponse,
    homeState: WalletHomeUiState,
    navController: NavController,
    viewModel: WalletViewModel,
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(WiomSpacing.lg),
    ) {
        // Top info card
        WalletCard {
            Text(
                text = WiomLabels.get(data.explainerKey),
                style = WiomTextStyle.bodySmall,
                color = WiomColors.textSecondary,
            )

            Spacer(Modifier.height(WiomSpacing.md))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(text = WiomLabels.get("deposit.label.totalNetBox"), style = WiomTextStyle.body, color = WiomColors.textPrimary)
                Text(text = "${data.devicesIssued}", style = WiomTextStyle.body, color = WiomColors.textPrimary)
            }

            Spacer(Modifier.height(WiomSpacing.xs))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(text = WiomLabels.get("deposit.label.returnBaaki"), style = WiomTextStyle.body, color = WiomColors.textPrimary)
                Text(text = "${data.returnPending}", style = WiomTextStyle.body, color = WiomColors.textPrimary)
            }
        }

        Spacer(Modifier.height(WiomSpacing.lg))

        // Deposit entries
        Text(
            text = WiomLabels.get("deposit.label.recentActivity"),
            style = WiomTextStyle.cardIdentity,
            color = WiomColors.textPrimary,
        )

        Spacer(Modifier.height(WiomSpacing.sm))

        WalletCard {
            data.entries.forEachIndexed { index, entry ->
                val amountColor = if (entry.direction == TransactionDirection.CREDIT) {
                    WiomColors.statePositive
                } else {
                    WiomColors.stateNegative
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        // ENG-11 fix: typeLabel holds a label KEY. Resolve via WiomLabels.
                        text = WiomLabels.get(entry.typeLabel),
                        style = WiomTextStyle.body,
                        color = WiomColors.textPrimary,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = entry.amountDisplay,
                        style = WiomTextStyle.body.copy(fontWeight = FontWeight.SemiBold),
                        color = amountColor,
                    )
                }

                Spacer(Modifier.height(WiomSpacing.xxs))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = entry.occurredAtDisplay,
                        style = WiomTextStyle.bodySmall,
                        color = WiomColors.textHint,
                    )
                    if (entry.netboxId != null) {
                        Text(
                            text = " \u00B7 ${entry.netboxId}",
                            style = WiomTextStyle.bodySmall,
                            color = WiomColors.textHint,
                        )
                    }
                }

                Spacer(Modifier.height(WiomSpacing.xs))

                CashStatusPill(status = entry.cashStatus, label = entry.cashStatusLabel)

                if (index < data.entries.lastIndex) {
                    TransactionDivider()
                    Spacer(Modifier.height(WiomSpacing.sm))
                }
            }
        }

        Spacer(Modifier.height(WiomSpacing.lg))

        // Deposit top-up CTA (§12.3)
        val walletState = viewModel.currentWalletState()
        if (walletState == WalletState.ACTIVE) {
            val home = homeState
            if (home is WalletHomeUiState.Loaded && home.data.wallet.balancePaise > 0) {
                WalletSecondaryCta(
                    text = WiomLabels.get("wallet.cta.depositTopUp"),
                    onClick = {
                        viewModel.initTransfer(
                            walletBalanceDisplay = home.data.wallet.balanceDisplay,
                            walletBalancePaise = home.data.wallet.balancePaise,
                            depositBalanceDisplay = data.balanceDisplay,
                        )
                        navController.navigate(WalletRoutes.TRANSFER)
                    },
                )
            }
        }

        Spacer(Modifier.height(WiomSpacing.lg))
    }
}
