package com.wiom.csp.feature.wallet.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.wiom.csp.core.common.composables.ModuleHeader
import com.wiom.csp.core.common.composables.WiomToast
import com.wiom.csp.core.common.labels.WiomLabels
import com.wiom.csp.core.common.theme.WiomColors
import com.wiom.csp.core.common.theme.WiomElevation
import com.wiom.csp.core.common.theme.WiomRadius
import com.wiom.csp.core.common.theme.WiomSpacing
import com.wiom.csp.core.common.theme.WiomTextStyle
import com.wiom.csp.core.model.wallet.ActorRole
import com.wiom.csp.core.model.wallet.WalletHomeResponse
import com.wiom.csp.core.model.wallet.WalletState
import com.wiom.csp.feature.wallet.navigation.WalletRoutes
import com.wiom.csp.feature.wallet.ui.components.BonusChip
import com.wiom.csp.feature.wallet.ui.components.EligibilityLine
import com.wiom.csp.feature.wallet.ui.components.InfoStrip
import com.wiom.csp.feature.wallet.ui.components.LiabilityStrip
import com.wiom.csp.feature.wallet.ui.components.ShimmerCard
import com.wiom.csp.feature.wallet.ui.components.StateBanner
import com.wiom.csp.feature.wallet.ui.components.TransactionDivider
import com.wiom.csp.feature.wallet.ui.components.TransactionRow
import com.wiom.csp.feature.wallet.ui.components.WalletCard
import com.wiom.csp.feature.wallet.ui.components.WalletPrimaryCta
import com.wiom.csp.feature.wallet.ui.components.WalletSecondaryCta
import com.wiom.csp.feature.wallet.viewmodel.WalletHomeUiState
import com.wiom.csp.feature.wallet.viewmodel.WalletViewModel

@Composable
fun WalletHomeScreen(
    navController: NavController,
    viewModel: WalletViewModel = hiltViewModel(),
) {
    val homeState by viewModel.homeState.collectAsStateWithLifecycle()
    val actorRole by viewModel.actorRole.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()

    // Navigate back to HOME using the same drawer-style pattern.
    // Plain popBackStack fails because the drawer's popUpTo(saveState=true) removed HOME
    // from the active back stack. We must navigate forward to HOME with restoreState.
    val navigateHome: () -> Unit = {
        navController.navigate(com.wiom.csp.core.common.navigation.AppRoutes.HOME) {
            popUpTo(navController.graph.startDestinationId) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BackHandler { navigateHome() }

    Scaffold(
        topBar = {
            ModuleHeader(
                title = WiomLabels.get("wallet.screen.title"),
                onBackClick = navigateHome,
            )
        },
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(WiomColors.bgScreen),
        ) {
            when (val state = homeState) {
                is WalletHomeUiState.Loading -> WalletHomeLoading()
                is WalletHomeUiState.Error -> WalletHomeError(onRetry = { viewModel.loadWalletHome() })
                is WalletHomeUiState.Loaded -> WalletHomeLoaded(
                    data = state.data,
                    actorRole = actorRole,
                    navController = navController,
                    viewModel = viewModel,
                )
            }

            WiomToast(
                message = toastMessage?.let { WiomLabels.get(it) },
                onDismiss = { viewModel.dismissToast() },
                modifier = Modifier.align(Alignment.BottomCenter),
            )
        }
    }
}

@Composable
private fun WalletHomeLoading() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(WiomSpacing.lg),
    ) {
        ShimmerCard()
        Spacer(Modifier.height(WiomSpacing.lg))
        ShimmerCard()
    }
}

@Composable
private fun WalletHomeError(onRetry: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(WiomSpacing.lg),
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
        Text(
            text = WiomLabels.get("error.screen.title"),
            style = WiomTextStyle.cardIdentity,
            color = WiomColors.textPrimary,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(WiomSpacing.sm))
        Text(
            text = WiomLabels.get("error.screen.body"),
            style = WiomTextStyle.bodySmall,
            color = WiomColors.textSecondary,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(WiomSpacing.lg))
        WalletSecondaryCta(
            text = WiomLabels.get("error.cta.retry"),
            onClick = onRetry,
        )
    }
}

@Composable
private fun WalletHomeLoaded(
    data: WalletHomeResponse,
    actorRole: ActorRole,
    navController: NavController,
    viewModel: WalletViewModel,
) {
    val showBelowFold = data.wallet.state != WalletState.SETTLING && data.wallet.state != WalletState.CLOSED

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = WiomSpacing.lg, vertical = WiomSpacing.lg),
    ) {
        // ── Wallet Card ──
        item(key = "wallet_card") {
            WalletCardSection(data = data, actorRole = actorRole, navController = navController, viewModel = viewModel)
            Spacer(Modifier.height(WiomSpacing.lg))
        }

        // ── Deposit Card ──
        item(key = "deposit_card") {
            DepositCardSection(data = data, navController = navController)
        }

        // Below fold: only for ACTIVE, HOLD, FROZEN
        if (showBelowFold) {
            // ── Recent Activity Card ──
            if (data.recentActivity.isNotEmpty()) {
                item(key = "recent_activity") {
                    Spacer(Modifier.height(WiomSpacing.lg))
                    RecentActivityCard(
                        entries = data.recentActivity,
                        onViewAll = { navController.navigate(WalletRoutes.LEDGER) },
                    )
                }
            }

            // ── Cycle Card ──
            if (data.currentCycleSummary != null) {
                item(key = "cycle_card") {
                    Spacer(Modifier.height(WiomSpacing.lg))
                    CycleCard(
                        cycle = data.currentCycleSummary!!,
                        onViewDetails = { navController.navigate(WalletRoutes.LEDGER) },
                    )
                }
            }

            // ── Bank Account Card ──
            if (data.bankAccountSummary.hasActiveAccount) {
                item(key = "bank_card") {
                    Spacer(Modifier.height(WiomSpacing.lg))
                    BankSummaryCard(
                        data = data,
                        onViewDetails = { navController.navigate(WalletRoutes.BANK_ACCOUNT) },
                    )
                }
            }

            // Debug panel link (debug builds only)
            item(key = "debug") {
                Spacer(Modifier.height(WiomSpacing.lg))
                Text(
                    text = "🔧 Debug Panel",
                    style = WiomTextStyle.bodySmall,
                    color = WiomColors.textHint,
                    modifier = Modifier
                        .clickable { navController.navigate(WalletRoutes.DEBUG) }
                        .padding(WiomSpacing.sm),
                )
                Spacer(Modifier.height(WiomSpacing.lg))
            }
        }
    }
}

@Composable
private fun WalletCardSection(
    data: WalletHomeResponse,
    actorRole: ActorRole,
    navController: NavController,
    viewModel: WalletViewModel,
) {
    val wallet = data.wallet
    val walletState = wallet.state
    val stateAccent = when (walletState) {
        WalletState.ACTIVE -> WiomColors.statePositive
        WalletState.HOLD, WalletState.SETTLING -> WiomColors.stateWarning
        WalletState.FROZEN, WalletState.CLOSED -> WiomColors.stateNegative
    }

    WalletCard(accentColor = stateAccent) {
        // State banner
        if (walletState != WalletState.ACTIVE) {
            StateBanner(
                state = walletState,
                reasonText = WiomLabels.get(wallet.stateReasonKey),
                stateSince = wallet.stateSince,
            )
            if (walletState == WalletState.FROZEN) {
                Spacer(Modifier.height(WiomSpacing.xs))
                InfoStrip(text = WiomLabels.get("wallet.frozen.supportInfo"))
            }
            Spacer(Modifier.height(WiomSpacing.sm))
        } else {
            // ACTIVE: small state badge strip
            StateBanner(
                state = WalletState.ACTIVE,
                reasonText = "",
                stateSince = "",
            )
            Spacer(Modifier.height(WiomSpacing.sm))
        }

        // Hero balance
        val balanceSuffix = when (walletState) {
            WalletState.HOLD, WalletState.SETTLING -> " (${walletState.name})"
            else -> ""
        }

        Text(
            text = wallet.balanceDisplay,
            style = WiomTextStyle.chipValue,
            color = WiomColors.textPrimary,
            modifier = Modifier
                .fillMaxWidth()
                .semantics {
                    contentDescription = "${WiomLabels.get("wallet.label.withdrawable")}: ${wallet.balanceDisplay}"
                },
            textAlign = TextAlign.Center,
        )

        Text(
            text = WiomLabels.get("wallet.label.withdrawable") + balanceSuffix,
            style = WiomTextStyle.bodySmall,
            color = WiomColors.textSecondary,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
        )

        Spacer(Modifier.height(WiomSpacing.md))

        // Liability strip (only if > 0)
        val liabilityDisplay = wallet.liabilityBalanceDisplay
        if (wallet.liabilityBalancePaise > 0 && liabilityDisplay != null) {
            LiabilityStrip(
                liabilityDisplay = liabilityDisplay,
                explainerText = WiomLabels.get(wallet.liabilityExplainerKey ?: "wallet.liability.autoAdjustExplainer"),
            )
            Spacer(Modifier.height(WiomSpacing.md))
        }

        // Eligibility line + Withdraw CTA (ACTIVE only)
        if (walletState == WalletState.ACTIVE) {
            val withdrawCta = data.ctas.withdraw
            val eligibility = data.withdrawalEligibility

            if (withdrawCta.available && eligibility != null) {
                // Enabled state
                EligibilityLine(
                    text = WiomLabels.format("wallet.eligibility.ok", mapOf("remaining_count" to eligibility.remainingCountToday)),
                    isOk = true,
                )
                Spacer(Modifier.height(WiomSpacing.lg))

                if (actorRole == ActorRole.OWNER) {
                    WalletPrimaryCta(
                        text = WiomLabels.get("wallet.cta.withdraw"),
                        onClick = {
                            viewModel.initWithdraw(
                                balanceDisplay = wallet.balanceDisplay,
                                balancePaise = wallet.balancePaise,
                                bankDisplay = data.bankAccountSummary.accountNumberMasked ?: "",
                                bankHolder = data.bankAccountSummary.accountHolderName ?: "",
                            )
                            navController.navigate(WalletRoutes.WITHDRAW)
                        },
                    )
                } else {
                    // Admin: info strip instead of Withdraw
                    InfoStrip(text = WiomLabels.get("wallet.info.ownerOnlyWithdraw"))
                }
            } else if (!withdrawCta.available) {
                val reason = withdrawCta.blockedReasons.firstOrNull()
                when (reason?.code) {
                    "NO_BANK_ACCOUNT" -> {
                        // Replace with "Bank account jodein" CTA
                        Text(
                            text = WiomLabels.get("wallet.blocked.noBankAccount"),
                            style = WiomTextStyle.body,
                            color = WiomColors.textPrimary,
                        )
                        Spacer(Modifier.height(WiomSpacing.lg))
                        if (actorRole == ActorRole.OWNER) {
                            WalletPrimaryCta(
                                text = WiomLabels.get("wallet.cta.bankAdd"),
                                onClick = {
                                    viewModel.initAddBank()
                                    navController.navigate(WalletRoutes.ADD_BANK)
                                },
                            )
                        }
                    }
                    "WITHDRAWAL_DAILY_LIMIT_REACHED" -> {
                        // CTA disabled
                        Text(
                            text = WiomLabels.get("wallet.blocked.dailyLimitReached"),
                            style = WiomTextStyle.body,
                            color = WiomColors.textPrimary,
                        )
                        Spacer(Modifier.height(WiomSpacing.lg))
                        WalletPrimaryCta(
                            text = WiomLabels.get("wallet.cta.withdraw"),
                            onClick = { /* disabled - no action */ },
                            enabled = false,
                        )
                    }
                    "INSUFFICIENT_BALANCE" -> {
                        // CTA absent
                        Text(
                            text = WiomLabels.get("wallet.blocked.noBalance"),
                            style = WiomTextStyle.body,
                            color = WiomColors.textPrimary,
                        )
                    }
                    "WITHDRAWAL_WINDOW_CLOSED" -> {
                        // CTA absent
                        Text(
                            text = WiomLabels.format(
                                "wallet.blocked.notWithdrawalDay",
                                mapOf("next_withdrawal_day" to (eligibility?.nextWithdrawalDayDisplay ?: "")),
                            ),
                            style = WiomTextStyle.body,
                            color = WiomColors.textPrimary,
                        )
                    }
                    else -> {
                        // Default blocked
                        if (actorRole == ActorRole.ADMIN) {
                            InfoStrip(text = WiomLabels.get("wallet.info.ownerOnlyWithdraw"))
                        }
                    }
                }
            }
        }

        // CLOSED: show ledger history CTA
        if (walletState == WalletState.CLOSED) {
            val exitStatus = wallet.exitFinancialStatus
            if (exitStatus != null) {
                val exitKey = when (exitStatus) {
                    "CLEAN" -> "wallet.exit.clean"
                    "RESIDUAL_DUE" -> "wallet.exit.residualDue"
                    "WRITTEN_OFF" -> "wallet.exit.writtenOff"
                    else -> "wallet.exit.clean"
                }
                Text(
                    text = WiomLabels.get(exitKey),
                    style = WiomTextStyle.body,
                    color = WiomColors.textPrimary,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(WiomSpacing.md))
            }
            WalletSecondaryCta(
                text = WiomLabels.get("ledger.cta.viewAll"),
                onClick = { navController.navigate(WalletRoutes.LEDGER) },
            )
        }
    }
}

@Composable
private fun DepositCardSection(
    data: WalletHomeResponse,
    navController: NavController,
) {
    val deposit = data.depositSummary

    WalletCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Filled.Savings,
                contentDescription = null,
                tint = WiomColors.textSecondary,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(WiomSpacing.xs))
            Text(
                text = WiomLabels.get("deposit.label.title"),
                style = WiomTextStyle.batchCount,
                color = WiomColors.textPrimary,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = deposit.balanceDisplay,
                style = WiomTextStyle.batchCount,
                color = WiomColors.textPrimary,
            )
        }

        Spacer(Modifier.height(WiomSpacing.sm))

        Text(
            text = WiomLabels.get(deposit.explainerKey),
            style = WiomTextStyle.bodySmall,
            color = WiomColors.textSecondary,
        )

        Spacer(Modifier.height(WiomSpacing.xs))

        Text(
            text = WiomLabels.format("deposit.home.summary", mapOf("issued" to deposit.devicesIssued, "pending" to deposit.returnPending)),
            style = WiomTextStyle.bodySmall,
            color = WiomColors.textPrimary,
        )

        Spacer(Modifier.height(WiomSpacing.sm))

        WalletSecondaryCta(
            text = WiomLabels.get("deposit.cta.details"),
            onClick = { navController.navigate(WalletRoutes.DEPOSIT) },
        )
    }
}

@Composable
private fun RecentActivityCard(
    entries: List<com.wiom.csp.core.model.wallet.LedgerEntry>,
    onViewAll: () -> Unit,
) {
    WalletCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Filled.Receipt,
                contentDescription = null,
                tint = WiomColors.textSecondary,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(WiomSpacing.xs))
            Text(
                text = WiomLabels.get("wallet.label.recentActivity"),
                style = WiomTextStyle.batchCount,
                color = WiomColors.textPrimary,
            )
        }

        Spacer(Modifier.height(WiomSpacing.sm))

        entries.forEachIndexed { index, entry ->
            TransactionRow(
                entry = entry,
                onTap = onViewAll,
            )
            if (index < entries.lastIndex) {
                TransactionDivider()
            }
        }

        Spacer(Modifier.height(WiomSpacing.sm))

        WalletSecondaryCta(
            text = WiomLabels.get("ledger.cta.viewAll"),
            onClick = onViewAll,
        )
    }
}

@Composable
private fun CycleCard(
    cycle: com.wiom.csp.core.model.wallet.CycleSummary,
    onViewDetails: () -> Unit,
) {
    WalletCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Filled.CalendarMonth,
                contentDescription = null,
                tint = WiomColors.textSecondary,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(WiomSpacing.xs))
            Text(
                text = cycle.cycleLabelHindi,
                style = WiomTextStyle.batchCount,
                color = WiomColors.textPrimary,
            )
        }

        Spacer(Modifier.height(WiomSpacing.sm))

        Row(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "${WiomLabels.get("wallet.label.cycleBasePayout")} (${cycle.basePayoutCredits} credits)",
                style = WiomTextStyle.body,
                color = WiomColors.textPrimary,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = cycle.basePayoutDisplay,
                style = WiomTextStyle.body,
                color = WiomColors.textPrimary,
            )
        }

        Spacer(Modifier.height(WiomSpacing.xs))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = WiomLabels.get("wallet.label.cycleBonus"),
                style = WiomTextStyle.body,
                color = WiomColors.textPrimary,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = cycle.bonusDisplay,
                style = WiomTextStyle.body,
                color = WiomColors.textPrimary,
            )
        }

        Spacer(Modifier.height(WiomSpacing.xs))

        BonusChip(status = cycle.bonusStatus)

        Spacer(Modifier.height(WiomSpacing.sm))

        WalletSecondaryCta(
            text = WiomLabels.get("wallet.cta.cycleDetails"),
            onClick = onViewDetails,
        )
    }
}

@Composable
private fun BankSummaryCard(
    data: WalletHomeResponse,
    onViewDetails: () -> Unit,
) {
    val bank = data.bankAccountSummary

    WalletCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Filled.AccountBalance,
                contentDescription = null,
                tint = WiomColors.textSecondary,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(WiomSpacing.xs))
            Text(
                text = bank.bankName ?: "",
                style = WiomTextStyle.batchCount,
                color = WiomColors.textPrimary,
            )
        }

        Text(
            text = bank.accountNumberMasked ?: "",
            style = WiomTextStyle.body,
            color = WiomColors.textPrimary,
        )

        Text(
            text = bank.accountHolderName ?: "",
            style = WiomTextStyle.bodySmall,
            color = WiomColors.textPrimary,
        )

        Spacer(Modifier.height(WiomSpacing.xs))

        // Active pill
        val bankStateLabelKey = bank.stateKey?.let { "bank.state.${it.lowercase()}" } ?: "bank.state.active"
        Text(
            text = WiomLabels.get(bankStateLabelKey),
            style = WiomTextStyle.chipLabel,
            color = WiomColors.statePositive,
            modifier = Modifier
                .background(WiomColors.bgPositive, RoundedCornerShape(WiomRadius.chip))
                .padding(horizontal = WiomSpacing.xs, vertical = WiomSpacing.xxs),
        )

        Spacer(Modifier.height(WiomSpacing.sm))

        WalletSecondaryCta(
            text = WiomLabels.get("wallet.cta.bankDetails"),
            onClick = onViewDetails,
        )
    }
}

