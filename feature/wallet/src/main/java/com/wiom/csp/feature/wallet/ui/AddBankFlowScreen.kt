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
                    val isIfscValid = state.ifscCode.matches(Regex("^[A-Z]{4}0[A-Z0-9]{6}$"))
                    val isAccountValid = state.accountNumber.matches(Regex("^[0-9]{9,18}$"))
                    val allFilled = state.bankName.isNotBlank() &&
                        state.accountNumber.isNotBlank() &&
                        state.ifscCode.isNotBlank() &&
                        state.holderName.isNotBlank()

                    BankFormContent(
                        bankName = state.bankName,
                        accountNumber = state.accountNumber,
                        ifscCode = state.ifscCode,
                        holderName = state.holderName,
                        errorKey = state.errorKey,
                        ifscError = if (state.ifscCode.isNotBlank() && !isIfscValid) WiomLabels.get("bank.error.ifscFormat") else null,
                        accountError = if (state.accountNumber.isNotBlank() && !isAccountValid) WiomLabels.get("bank.error.accountLength") else null,
                        onBankNameChange = { viewModel.updateBankForm(bankName = it) },
                        onAccountNumberChange = { viewModel.updateBankForm(accountNumber = it) },
                        onIfscChange = { viewModel.updateBankForm(ifsc = it.uppercase()) },
                        onHolderNameChange = { viewModel.updateBankForm(holderName = it) },
                        onSubmit = { viewModel.showBankConfirm() },
                        isValid = allFilled && isIfscValid && isAccountValid,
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
                        WiomLabels.get("bank.success.replace")
                    } else {
                        WiomLabels.get("bank.success.add")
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
    ifscError: String? = null,
    accountError: String? = null,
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
            errorText = accountError,
        )

        Spacer(Modifier.height(WiomSpacing.md))

        BankFormField(
            label = WiomLabels.get("bank.field.ifsc"),
            value = ifscCode,
            onValueChange = onIfscChange,
            keyboardType = KeyboardType.Text,
            capitalization = KeyboardCapitalization.Characters,
            errorText = ifscError,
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
            text = WiomLabels.get("wallet.help.formProblem"),
            style = WiomTextStyle.bodySmall,
            color = WiomColors.textHint,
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
    errorText: String? = null,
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
        isError = errorText != null,
        keyboardOptions = KeyboardOptions(
            keyboardType = keyboardType,
            capitalization = capitalization,
        ),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = if (errorText != null) WiomColors.stateNegative else WiomColors.brandPrimary,
            unfocusedBorderColor = if (errorText != null) WiomColors.stateNegative else WiomColors.inputFieldBorder,
            focusedContainerColor = WiomColors.inputFieldBg,
            unfocusedContainerColor = WiomColors.inputFieldBg,
        ),
        shape = RoundedCornerShape(WiomRadius.chip),
    )
    if (errorText != null) {
        Spacer(Modifier.height(WiomSpacing.xxs))
        Text(
            text = errorText,
            style = WiomTextStyle.bodySmall,
            color = WiomColors.stateNegative,
        )
    }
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
            text = WiomLabels.get("bank.confirm.title"),
            style = WiomTextStyle.cta,
            color = WiomColors.textPrimary,
            textAlign = TextAlign.Center,
        )

        Spacer(Modifier.height(WiomSpacing.md))

        Text(
            text = WiomLabels.format("bank.confirm.body", mapOf("bankName" to bankName, "last4" to accountNumber.takeLast(4))),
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
