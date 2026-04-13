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
import androidx.compose.foundation.layout.width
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
import com.wiom.csp.feature.wallet.viewmodel.WalletViewModel
import com.wiom.csp.feature.wallet.viewmodel.WithdrawStep

private val QUICK_AMOUNTS = listOf(1000L, 5000L, 10000L)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WithdrawFlowScreen(
    navController: NavController,
    viewModel: WalletViewModel = hiltViewModel(),
) {
    val state by viewModel.withdrawState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            ModuleHeader(
                title = WiomLabels.get("withdraw.screen.title"),
                onBackClick = {
                    if (state.step == WithdrawStep.SUCCESS) {
                        viewModel.loadWalletHome()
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
                WithdrawStep.INPUT, WithdrawStep.FAILURE -> {
                    WithdrawInputContent(
                        balanceDisplay = state.balanceDisplay,
                        bankDisplay = state.bankDisplay,
                        amountText = state.amountText,
                        validationErrorKey = state.validationErrorKey,
                        errorKey = state.errorKey,
                        isAmountValid = state.amountPaise > 0 && state.validationErrorKey == null,
                        onAmountChange = { viewModel.setWithdrawAmount(it) },
                        onQuickAmount = { viewModel.setWithdrawAmount(it.toString()) },
                        onSubmit = { viewModel.showWithdrawConfirm() },
                        eligibilityText = WiomLabels.format(
                            "wallet.eligibility.remainingToday",
                            mapOf("remaining_count" to "1", "daily_cap" to "1"),
                        ),
                    )
                }

                WithdrawStep.CONFIRM, WithdrawStep.PROCESSING -> {
                    // Show input behind, bottom sheet on top
                    WithdrawInputContent(
                        balanceDisplay = state.balanceDisplay,
                        bankDisplay = state.bankDisplay,
                        amountText = state.amountText,
                        validationErrorKey = null,
                        errorKey = null,
                        isAmountValid = true,
                        onAmountChange = { /* Sheet overlay active */ },
                        onQuickAmount = { /* Sheet overlay active */ },
                        onSubmit = { /* Sheet overlay active */ },
                        eligibilityText = "",
                    )

                    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
                    ModalBottomSheet(
                        onDismissRequest = { viewModel.dismissWithdrawConfirm() },
                        sheetState = sheetState,
                        containerColor = WiomColors.dialogBg,
                        shape = RoundedCornerShape(topStart = WiomRadius.dialog, topEnd = WiomRadius.dialog),
                    ) {
                        WithdrawConfirmContent(
                            amountDisplay = "\u20B9${state.amountText}",
                            bankDisplay = "${state.bankDisplay}",
                            bankHolder = state.bankHolder,
                            balanceAfterDisplay = formatBalanceAfter(state.balancePaise, state.amountPaise),
                            isProcessing = state.step == WithdrawStep.PROCESSING,
                            onConfirm = { viewModel.confirmWithdraw() },
                            onCancel = { viewModel.dismissWithdrawConfirm() },
                        )
                    }
                }

                WithdrawStep.SUCCESS -> {
                    SuccessScreen(
                        amountDisplay = state.resultAmountDisplay,
                        subtitle = WiomLabels.format("withdraw.success.subtitle", mapOf("bank" to state.resultBankDisplay)),
                        details = listOf(
                            WiomLabels.get("wallet.label.balanceAfter") to state.resultBalanceAfterDisplay,
                        ),
                        ctaText = WiomLabels.get("wallet.cta.return"),
                        onCtaClick = {
                            viewModel.loadWalletHome()
                            navController.popBackStack()
                        },
                    )

                    // Auto-return after 3 seconds
                    LaunchedEffect(Unit) {
                        kotlinx.coroutines.delay(3000)
                        viewModel.loadWalletHome()
                        navController.popBackStack()
                    }
                }
            }
        }
    }
}

@Composable
private fun WithdrawInputContent(
    balanceDisplay: String,
    bankDisplay: String,
    amountText: String,
    validationErrorKey: String?,
    errorKey: String?,
    isAmountValid: Boolean,
    onAmountChange: (String) -> Unit,
    onQuickAmount: (Long) -> Unit,
    onSubmit: () -> Unit,
    eligibilityText: String,
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(WiomSpacing.lg),
    ) {
        // Error banner (failure state)
        if (errorKey != null) {
            ErrorBanner(errorKey = errorKey)
            Spacer(Modifier.height(WiomSpacing.lg))
        }

        // Balance + bank destination
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(text = WiomLabels.get("wallet.label.walletMe"), style = WiomTextStyle.body, color = WiomColors.textPrimary)
            Text(text = balanceDisplay, style = WiomTextStyle.body, color = WiomColors.textPrimary)
        }

        Spacer(Modifier.height(WiomSpacing.xs))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(text = WiomLabels.get("wallet.label.bankDestination"), style = WiomTextStyle.body, color = WiomColors.textPrimary)
            Text(text = bankDisplay, style = WiomTextStyle.bodySmall, color = WiomColors.textPrimary)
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
            QUICK_AMOUNTS.forEach { amount ->
                WalletSecondaryCta(
                    text = "\u20B9${String.format("%,d", amount)}",
                    onClick = { onQuickAmount(amount) },
                    modifier = Modifier.weight(1f),
                )
            }
        }

        Spacer(Modifier.height(WiomSpacing.md))

        if (eligibilityText.isNotEmpty()) {
            Text(
                text = eligibilityText,
                style = WiomTextStyle.bodySmall,
                color = WiomColors.textSecondary,
            )
        }

        Spacer(Modifier.height(WiomSpacing.lg))

        WalletPrimaryCta(
            text = WiomLabels.get("wallet.cta.withdraw"),
            onClick = onSubmit,
            enabled = isAmountValid,
        )

        Spacer(Modifier.height(WiomSpacing.lg))

        Text(
            text = WiomLabels.get("wallet.help.withdrawProblem"),
            style = WiomTextStyle.bodySmall,
            color = WiomColors.textHint,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun WithdrawConfirmContent(
    amountDisplay: String,
    bankDisplay: String,
    bankHolder: String,
    balanceAfterDisplay: String,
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
            text = WiomLabels.get("withdraw.confirm.title"),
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

        Spacer(Modifier.height(WiomSpacing.md))

        Text(
            text = WiomLabels.format("withdraw.confirm.bankTarget", mapOf("bank" to bankDisplay)),
            style = WiomTextStyle.body,
            color = WiomColors.textSecondary,
            textAlign = TextAlign.Center,
        )
        Text(
            text = bankHolder,
            style = WiomTextStyle.body,
            color = WiomColors.textSecondary,
            textAlign = TextAlign.Center,
        )

        Spacer(Modifier.height(WiomSpacing.md))

        Text(
            text = WiomLabels.format("withdraw.confirm.balanceAfter", mapOf("amount" to balanceAfterDisplay)),
            style = WiomTextStyle.bodySmall,
            color = WiomColors.textHint,
            textAlign = TextAlign.Center,
        )

        Spacer(Modifier.height(WiomSpacing.lg))

        WalletPrimaryCta(
            text = WiomLabels.get("wallet.cta.withdrawConfirm"),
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

private fun formatBalanceAfter(balancePaise: Long, amountPaise: Long): String {
    val after = (balancePaise - amountPaise) / 100
    return "\u20B9${String.format("%,d", after)}"
}
