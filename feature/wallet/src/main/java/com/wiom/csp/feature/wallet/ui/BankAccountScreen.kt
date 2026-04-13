package com.wiom.csp.feature.wallet.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.wiom.csp.core.model.wallet.ActorRole
import com.wiom.csp.core.model.wallet.BankAccountResponse
import com.wiom.csp.core.model.wallet.WalletState
import com.wiom.csp.feature.wallet.navigation.WalletRoutes
import com.wiom.csp.feature.wallet.ui.components.InfoStrip
import com.wiom.csp.feature.wallet.ui.components.ShimmerCard
import com.wiom.csp.feature.wallet.ui.components.WalletCard
import com.wiom.csp.feature.wallet.ui.components.WalletPrimaryCta
import com.wiom.csp.feature.wallet.ui.components.WalletSecondaryCta
import com.wiom.csp.feature.wallet.viewmodel.BankAccountUiState
import com.wiom.csp.feature.wallet.viewmodel.WalletViewModel

@Composable
fun BankAccountScreen(
    navController: NavController,
    viewModel: WalletViewModel = hiltViewModel(),
) {
    val bankState by viewModel.bankState.collectAsStateWithLifecycle()
    val actorRole by viewModel.actorRole.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.loadBankAccount()
    }

    Scaffold(
        topBar = {
            ModuleHeader(
                title = WiomLabels.get("bank.screen.title"),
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
            when (val state = bankState) {
                is BankAccountUiState.Loading -> {
                    Column(modifier = Modifier.padding(WiomSpacing.lg)) { ShimmerCard() }
                }

                is BankAccountUiState.Error -> {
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
                            onClick = { viewModel.loadBankAccount() },
                        )
                    }
                }

                is BankAccountUiState.Loaded -> {
                    BankLoadedContent(
                        data = state.data,
                        actorRole = actorRole,
                        navController = navController,
                        viewModel = viewModel,
                    )
                }
            }
        }
    }
}

@Composable
private fun BankLoadedContent(
    data: BankAccountResponse,
    actorRole: ActorRole,
    navController: NavController,
    viewModel: WalletViewModel,
) {
    val scrollState = rememberScrollState()
    val walletState = viewModel.currentWalletState()
    var showReplaceConfirm by remember { mutableStateOf(false) }

    if (showReplaceConfirm) {
        AlertDialog(
            onDismissRequest = { showReplaceConfirm = false },
            title = { Text(WiomLabels.get("wallet.bank.replaceTitle"), style = WiomTextStyle.cardIdentity) },
            text = { Text(WiomLabels.get("wallet.bank.replaceWarning"), style = WiomTextStyle.body) },
            confirmButton = {
                TextButton(onClick = {
                    showReplaceConfirm = false
                    viewModel.initAddBank()
                    navController.navigate(WalletRoutes.ADD_BANK)
                }) {
                    Text(WiomLabels.get("bank.cta.verify"), color = WiomColors.brandPrimary)
                }
            },
            dismissButton = {
                TextButton(onClick = { showReplaceConfirm = false }) {
                    Text(WiomLabels.get("wallet.cta.cancel"), color = WiomColors.textSecondary)
                }
            },
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(WiomSpacing.lg),
    ) {
        val account = data.bankAccount
        if (data.hasActiveAccount && account != null) {

            // Bank card
            WalletCard {
                Icon(
                    imageVector = Icons.Filled.AccountBalance,
                    contentDescription = null,
                    tint = WiomColors.textSecondary,
                    modifier = Modifier.size(24.dp),
                )

                Spacer(Modifier.height(WiomSpacing.sm))

                Text(
                    text = account.bankName,
                    style = WiomTextStyle.cardIdentity,
                    color = WiomColors.textPrimary,
                )

                Text(
                    text = account.accountNumberMasked,
                    style = WiomTextStyle.cardIdentity,
                    color = WiomColors.textPrimary,
                )

                Text(
                    text = account.accountHolderName,
                    style = WiomTextStyle.body,
                    color = WiomColors.textPrimary,
                )

                Text(
                    text = "${WiomLabels.get("bank.label.ifsc")}: ${account.ifscCode}",
                    style = WiomTextStyle.bodySmall,
                    color = WiomColors.textPrimary,
                )

                Spacer(Modifier.height(WiomSpacing.sm))

                // Active pill
                Text(
                    text = WiomLabels.get("bank.state.active"),
                    style = WiomTextStyle.chipLabel,
                    color = WiomColors.statePositive,
                    modifier = Modifier
                        .background(WiomColors.bgPositive, RoundedCornerShape(WiomRadius.chip))
                        .padding(horizontal = WiomSpacing.xs, vertical = WiomSpacing.xxs),
                )

                Spacer(Modifier.height(WiomSpacing.xs))

                Text(
                    text = account.createdAtDisplay,
                    style = WiomTextStyle.bodySmall,
                    color = WiomColors.textHint,
                )
            }

            Spacer(Modifier.height(WiomSpacing.lg))

            // CTAs based on wallet state + actor role
            val bankOpsAllowed = walletState == WalletState.ACTIVE ||
                walletState == WalletState.HOLD ||
                walletState == WalletState.FROZEN

            if (bankOpsAllowed && actorRole == ActorRole.OWNER) {
                WalletSecondaryCta(
                    text = WiomLabels.get("wallet.cta.bankReplace"),
                    onClick = { showReplaceConfirm = true },
                )

                Spacer(Modifier.height(WiomSpacing.md))

                WalletSecondaryCta(
                    text = WiomLabels.get("wallet.cta.bankDeactivate"),
                    onClick = {
                        viewModel.initDeactivate(
                            bankDisplay = "${account.bankName} ${account.accountNumberMasked}",
                        )
                        navController.navigate(WalletRoutes.DEACTIVATE_BANK)
                    },
                    isDestructive = true,
                )
            } else if (bankOpsAllowed && actorRole == ActorRole.ADMIN) {
                InfoStrip(text = WiomLabels.get("wallet.info.ownerOnlyBank"))
            } else if (walletState == WalletState.SETTLING) {
                InfoStrip(text = WiomLabels.get("wallet.blocked.bankOpsInSettling"))
            } else if (walletState == WalletState.CLOSED) {
                InfoStrip(text = WiomLabels.get("wallet.blocked.bankOpsInClosed"))
            }
        } else {
            // Empty state (§13.2)
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Spacer(Modifier.height(48.dp))

                Icon(
                    imageVector = Icons.Filled.AccountBalance,
                    contentDescription = null,
                    tint = WiomColors.textHint,
                    modifier = Modifier.size(48.dp),
                )

                Spacer(Modifier.height(WiomSpacing.lg))

                Text(
                    text = WiomLabels.get("bank.empty.title"),
                    style = WiomTextStyle.cardIdentity,
                    color = WiomColors.textPrimary,
                    textAlign = TextAlign.Center,
                )

                Spacer(Modifier.height(WiomSpacing.sm))

                Text(
                    text = WiomLabels.get("wallet.blocked.noBankAccount"),
                    style = WiomTextStyle.body,
                    color = WiomColors.textSecondary,
                    textAlign = TextAlign.Center,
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
                } else {
                    InfoStrip(text = WiomLabels.get("wallet.info.ownerOnlyBank"))
                }
            }
        }
    }
}
