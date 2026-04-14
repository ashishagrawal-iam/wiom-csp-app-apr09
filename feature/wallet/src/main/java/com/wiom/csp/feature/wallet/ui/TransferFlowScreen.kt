package com.wiom.csp.feature.wallet.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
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
import com.wiom.csp.feature.wallet.ui.components.ErrorBanner
import com.wiom.csp.feature.wallet.ui.components.SuccessScreen
import com.wiom.csp.feature.wallet.ui.components.WalletPrimaryCta
import com.wiom.csp.feature.wallet.ui.components.WalletSecondaryCta
import com.wiom.csp.feature.wallet.viewmodel.TransferStep
import com.wiom.csp.feature.wallet.viewmodel.WalletViewModel

private val TRANSFER_QUICK_AMOUNTS = listOf(500L, 1000L, 2000L)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransferFlowScreen(
    navController: NavController,
    viewModel: WalletViewModel = hiltViewModel(),
) {
    val state by viewModel.transferState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            ModuleHeader(
                title = WiomLabels.get("transfer.screen.title"),
                onBackClick = {
                    if (state.step == TransferStep.SUCCESS) {
                        viewModel.loadWalletHome()
                        viewModel.loadDeposit()
                    }
                    navController.popBackStack()
                },
            )
        },
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(WiomColors.bgScreen),
        ) {
            when (state.step) {
                TransferStep.INPUT, TransferStep.FAILURE -> {
                    TransferInputContent(
                        walletBalanceDisplay = state.walletBalanceDisplay,
                        depositBalanceDisplay = state.depositBalanceDisplay,
                        amountText = state.amountText,
                        validationErrorKey = state.validationErrorKey,
                        errorKey = state.errorKey,
                        isAmountValid = state.amountPaise > 0 && state.validationErrorKey == null,
                        onAmountChange = { viewModel.setTransferAmount(it) },
                        onQuickAmount = { viewModel.setTransferAmount(it.toString()) },
                        onSubmit = { viewModel.showTransferConfirm() },
                    )
                }

                TransferStep.CONFIRM, TransferStep.PROCESSING -> {
                    TransferInputContent(
                        walletBalanceDisplay = state.walletBalanceDisplay,
                        depositBalanceDisplay = state.depositBalanceDisplay,
                        amountText = state.amountText,
                        validationErrorKey = null,
                        errorKey = null,
                        isAmountValid = true,
                        onAmountChange = { /* Sheet overlay active */ },
                        onQuickAmount = { /* Sheet overlay active */ },
                        onSubmit = { /* Sheet overlay active */ },
                    )

                    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
                    ModalBottomSheet(
                        onDismissRequest = { viewModel.dismissTransferConfirm() },
                        sheetState = sheetState,
                        containerColor = WiomColors.dialogBg,
                        shape = RoundedCornerShape(topStart = WiomRadius.dialog, topEnd = WiomRadius.dialog),
                    ) {
                        TransferConfirmContent(
                            amountDisplay = "\u20B9${state.amountText}",
                            walletAfterDisplay = formatBalance(state.walletBalancePaise - state.amountPaise),
                            depositAfterDisplay = formatDepositAfter(state.depositBalanceDisplay, state.amountPaise),
                            isProcessing = state.step == TransferStep.PROCESSING,
                            onConfirm = { viewModel.confirmTransfer() },
                            onCancel = { viewModel.dismissTransferConfirm() },
                        )
                    }
                }

                TransferStep.SUCCESS -> {
                    SuccessScreen(
                        amountDisplay = state.resultAmountDisplay,
                        subtitle = WiomLabels.get("transfer.success.subtitle"),
                        details = listOf(
                            WiomLabels.get("deposit.label.title") to state.resultDepositAfterDisplay,
                            WiomLabels.get("wallet.label.withdrawable") to state.resultWalletAfterDisplay,
                        ),
                        ctaText = WiomLabels.get("transfer.success.cta"),
                        onCtaClick = {
                            viewModel.loadWalletHome()
                            viewModel.loadDeposit()
                            navController.popBackStack()
                        },
                    )

                    LaunchedEffect(Unit) {
                        kotlinx.coroutines.delay(3000)
                        viewModel.loadWalletHome()
                        viewModel.loadDeposit()
                        navController.popBackStack()
                    }
                }
            }
        }
    }
}

@Composable
private fun TransferInputContent(
    walletBalanceDisplay: String,
    depositBalanceDisplay: String,
    amountText: String,
    validationErrorKey: String?,
    errorKey: String?,
    isAmountValid: Boolean,
    onAmountChange: (String) -> Unit,
    onQuickAmount: (Long) -> Unit,
    onSubmit: () -> Unit,
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(WiomSpacing.lg),
    ) {
        if (errorKey != null) {
            ErrorBanner(errorKey = errorKey)
            Spacer(Modifier.height(WiomSpacing.lg))
        }

        // Wallet + Deposit balances
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(text = WiomLabels.get("wallet.label.walletMe"), style = WiomTextStyle.body, color = WiomColors.textPrimary)
            Text(text = walletBalanceDisplay, style = WiomTextStyle.body, color = WiomColors.textPrimary)
        }

        Spacer(Modifier.height(WiomSpacing.xs))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(text = WiomLabels.get("wallet.label.depositMe"), style = WiomTextStyle.body, color = WiomColors.textPrimary)
            Text(text = depositBalanceDisplay, style = WiomTextStyle.body, color = WiomColors.textPrimary)
        }

        Spacer(Modifier.height(WiomSpacing.lg))

        // Amount input
        OutlinedTextField(
            value = amountText,
            onValueChange = onAmountChange,
            modifier = Modifier.fillMaxWidth(),
            prefix = { Text(text = "\u20B9", style = WiomTextStyle.chipValue) },
            placeholder = {
                Text(
                    text = WiomLabels.get("wallet.label.amountPlaceholder"),
                    style = WiomTextStyle.body,
                    color = WiomColors.textHint,
                )
            },
            textStyle = WiomTextStyle.chipValue,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            isError = validationErrorKey != null,
            supportingText = if (validationErrorKey != null) {
                { Text(text = WiomLabels.get(validationErrorKey), style = WiomTextStyle.bodySmall, color = WiomColors.stateNegative) }
            } else {
                null
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = WiomColors.brandPrimary,
                unfocusedBorderColor = WiomColors.inputFieldBorder,
                errorBorderColor = WiomColors.stateNegative,
                focusedContainerColor = WiomColors.inputFieldBg,
                unfocusedContainerColor = WiomColors.inputFieldBg,
            ),
            shape = RoundedCornerShape(WiomRadius.chip),
        )

        Spacer(Modifier.height(WiomSpacing.md))

        // Quick amounts
        Text(text = WiomLabels.get("wallet.label.quickAmounts"), style = WiomTextStyle.bodySmall, color = WiomColors.textSecondary)
        Spacer(Modifier.height(WiomSpacing.sm))

        Row(horizontalArrangement = Arrangement.spacedBy(WiomSpacing.sm)) {
            TRANSFER_QUICK_AMOUNTS.forEach { amount ->
                WalletSecondaryCta(
                    text = "\u20B9${String.format("%,d", amount)}",
                    onClick = { onQuickAmount(amount) },
                    modifier = Modifier.weight(1f),
                )
            }
        }

        Spacer(Modifier.height(WiomSpacing.lg))

        // One-way info block (SK41)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(WiomColors.bgInfo, RoundedCornerShape(WiomRadius.chip))
                .padding(WiomSpacing.sm),
        ) {
            Text(
                text = WiomLabels.get("wallet.info.depositOneWay"),
                style = WiomTextStyle.bodySmall,
                color = WiomColors.stateInfo,
            )
        }

        Spacer(Modifier.height(WiomSpacing.lg))

        WalletPrimaryCta(
            text = WiomLabels.get("wallet.cta.depositTopUp"),
            onClick = onSubmit,
            enabled = isAmountValid,
        )
    }
}

@Composable
private fun TransferConfirmContent(
    amountDisplay: String,
    walletAfterDisplay: String,
    depositAfterDisplay: String,
    isProcessing: Boolean,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(WiomSpacing.lg),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = WiomLabels.get("transfer.confirm.title"),
            style = WiomTextStyle.cta,
            color = WiomColors.textPrimary,
            textAlign = TextAlign.Center,
        )

        Spacer(Modifier.height(WiomSpacing.lg))

        Text(
            text = amountDisplay,
            style = WiomTextStyle.chipValue,
            color = WiomColors.textPrimary,
            textAlign = TextAlign.Center,
        )

        Spacer(Modifier.height(WiomSpacing.sm))

        Text(
            text = WiomLabels.get("transfer.confirm.direction"),
            style = WiomTextStyle.body,
            color = WiomColors.textSecondary,
            textAlign = TextAlign.Center,
        )

        Spacer(Modifier.height(WiomSpacing.md))

        Text(
            text = WiomLabels.format("transfer.confirm.walletAfter", mapOf("amount" to walletAfterDisplay)),
            style = WiomTextStyle.bodySmall,
            color = WiomColors.textHint,
            textAlign = TextAlign.Center,
        )
        Text(
            text = WiomLabels.format("transfer.confirm.depositAfter", mapOf("amount" to depositAfterDisplay)),
            style = WiomTextStyle.bodySmall,
            color = WiomColors.textHint,
            textAlign = TextAlign.Center,
        )

        Spacer(Modifier.height(WiomSpacing.sm))

        Text(
            text = WiomLabels.get("transfer.confirm.exitNote"),
            style = WiomTextStyle.bodySmall,
            color = WiomColors.textSecondary,
            textAlign = TextAlign.Center,
        )

        Spacer(Modifier.height(WiomSpacing.lg))

        WalletPrimaryCta(
            text = WiomLabels.get("wallet.cta.transferConfirm"),
            onClick = onConfirm,
            isLoading = isProcessing,
        )

        Spacer(Modifier.height(WiomSpacing.sm))

        WalletSecondaryCta(
            text = WiomLabels.get("wallet.cta.cancel"),
            onClick = onCancel,
        )

        Spacer(Modifier.height(WiomSpacing.lg))
    }
}

private fun formatBalance(paise: Long): String {
    val rupees = paise / 100
    return "\u20B9${String.format("%,d", rupees)}"
}

private fun formatDepositAfter(currentDisplay: String, addedPaise: Long): String {
    // Simple: parse current display and add. For mock, we'll approximate.
    val currentRupees = currentDisplay.replace("\u20B9", "").replace(",", "").toLongOrNull() ?: 0L
    val after = currentRupees + (addedPaise / 100)
    return "\u20B9${String.format("%,d", after)}"
}
