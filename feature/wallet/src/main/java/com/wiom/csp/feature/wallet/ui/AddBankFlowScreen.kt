package com.wiom.csp.feature.wallet.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardCapitalization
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
import com.wiom.csp.feature.wallet.viewmodel.AddBankStep
import com.wiom.csp.feature.wallet.viewmodel.WalletViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddBankFlowScreen(
    navController: NavController,
    viewModel: WalletViewModel = hiltViewModel(),
) {
    val state by viewModel.addBankState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            ModuleHeader(
                title = WiomLabels.get("bankAdd.screen.title"),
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
            when (state.step) {
                AddBankStep.FORM, AddBankStep.FAILURE -> {
                    BankFormContent(
                        bankName = state.bankName,
                        accountNumber = state.accountNumber,
                        ifscCode = state.ifscCode,
                        holderName = state.holderName,
                        errorKey = state.errorKey,
                        onBankNameChange = { viewModel.updateBankForm(bankName = it) },
                        onAccountNumberChange = { viewModel.updateBankForm(accountNumber = it) },
                        onIfscChange = { viewModel.updateBankForm(ifsc = it.uppercase()) },
                        onHolderNameChange = { viewModel.updateBankForm(holderName = it) },
                        onSubmit = { viewModel.showBankConfirm() },
                        isValid = state.bankName.isNotBlank() &&
                            state.accountNumber.isNotBlank() &&
                            state.ifscCode.isNotBlank() &&
                            state.holderName.isNotBlank(),
                    )
                }

                AddBankStep.CONFIRM, AddBankStep.PROCESSING -> {
                    BankFormContent(
                        bankName = state.bankName,
                        accountNumber = state.accountNumber,
                        ifscCode = state.ifscCode,
                        holderName = state.holderName,
                        errorKey = null,
                        onBankNameChange = { /* Sheet overlay active */ },
                        onAccountNumberChange = { /* Sheet overlay active */ },
                        onIfscChange = { /* Sheet overlay active */ },
                        onHolderNameChange = { /* Sheet overlay active */ },
                        onSubmit = { /* Sheet overlay active */ },
                        isValid = true,
                    )

                    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
                    ModalBottomSheet(
                        onDismissRequest = { viewModel.dismissBankConfirm() },
                        sheetState = sheetState,
                        containerColor = WiomColors.dialogBg,
                        shape = RoundedCornerShape(topStart = WiomRadius.dialog, topEnd = WiomRadius.dialog),
                    ) {
                        BankConfirmContent(
                            bankName = state.bankName,
                            accountNumber = state.accountNumber,
                            isProcessing = state.step == AddBankStep.PROCESSING,
                            onConfirm = { viewModel.confirmAddBank() },
                            onCancel = { viewModel.dismissBankConfirm() },
                        )
                    }
                }

                AddBankStep.SUCCESS -> {
                    val subtitle = if (state.wasReplace) {
                        "Naya bank account jud gaya. Purana hata diya."
                    } else {
                        "Bank account jud gaya. Ab withdraw kar sakte hain."
                    }
                    SuccessScreen(
                        amountDisplay = state.resultBankName,
                        subtitle = subtitle,
                        details = listOf("Account" to state.resultAccountMasked),
                        ctaText = WiomLabels.get("wallet.cta.return"),
                        onCtaClick = {
                            viewModel.loadBankAccount()
                            viewModel.loadWalletHome()
                            navController.popBackStack()
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun BankFormContent(
    bankName: String,
    accountNumber: String,
    ifscCode: String,
    holderName: String,
    errorKey: String?,
    onBankNameChange: (String) -> Unit,
    onAccountNumberChange: (String) -> Unit,
    onIfscChange: (String) -> Unit,
    onHolderNameChange: (String) -> Unit,
    onSubmit: () -> Unit,
    isValid: Boolean,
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

        BankFormField(
            label = WiomLabels.get("bank.field.bankName"),
            value = bankName,
            onValueChange = onBankNameChange,
            keyboardType = KeyboardType.Text,
        )

        Spacer(Modifier.height(WiomSpacing.md))

        BankFormField(
            label = WiomLabels.get("bank.field.accountNumber"),
            value = accountNumber,
            onValueChange = onAccountNumberChange,
            keyboardType = KeyboardType.Number,
        )

        Spacer(Modifier.height(WiomSpacing.md))

        BankFormField(
            label = WiomLabels.get("bank.field.ifsc"),
            value = ifscCode,
            onValueChange = onIfscChange,
            keyboardType = KeyboardType.Text,
            capitalization = KeyboardCapitalization.Characters,
        )

        Spacer(Modifier.height(WiomSpacing.md))

        BankFormField(
            label = WiomLabels.get("bank.field.holderName"),
            value = holderName,
            onValueChange = onHolderNameChange,
            keyboardType = KeyboardType.Text,
        )

        Spacer(Modifier.height(WiomSpacing.lg))

        WalletPrimaryCta(
            text = WiomLabels.get("bank.cta.verify"),
            onClick = onSubmit,
            enabled = isValid,
        )

        Spacer(Modifier.height(WiomSpacing.lg))

        Text(
            text = "Form bharne me problem?",
            style = WiomTextStyle.bodySmall,
            color = WiomColors.brandPrimary,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun BankFormField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    keyboardType: KeyboardType,
    capitalization: KeyboardCapitalization = KeyboardCapitalization.None,
) {
    Text(
        text = label,
        style = WiomTextStyle.bodySmall,
        color = WiomColors.textSecondary,
    )
    Spacer(Modifier.height(WiomSpacing.xs))
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        textStyle = WiomTextStyle.body,
        singleLine = true,
        keyboardOptions = KeyboardOptions(
            keyboardType = keyboardType,
            capitalization = capitalization,
        ),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = WiomColors.brandPrimary,
            unfocusedBorderColor = WiomColors.inputFieldBorder,
            focusedContainerColor = WiomColors.inputFieldBg,
            unfocusedContainerColor = WiomColors.inputFieldBg,
        ),
        shape = RoundedCornerShape(WiomRadius.chip),
    )
}

@Composable
private fun BankConfirmContent(
    bankName: String,
    accountNumber: String,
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
            text = "Verify karein",
            style = WiomTextStyle.cta,
            color = WiomColors.textPrimary,
            textAlign = TextAlign.Center,
        )

        Spacer(Modifier.height(WiomSpacing.md))

        Text(
            text = "Hum $bankName ke account **** ${accountNumber.takeLast(4)} par \u20B91 bhejenge verify karne ke liye",
            style = WiomTextStyle.body,
            color = WiomColors.textSecondary,
            textAlign = TextAlign.Center,
        )

        Spacer(Modifier.height(WiomSpacing.lg))

        WalletPrimaryCta(
            text = WiomLabels.get("bank.cta.verify"),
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
