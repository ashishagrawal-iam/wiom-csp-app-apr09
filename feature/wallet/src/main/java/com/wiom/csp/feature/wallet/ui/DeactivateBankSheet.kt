package com.wiom.csp.feature.wallet.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.wiom.csp.core.common.theme.WiomComponent
import com.wiom.csp.core.common.theme.WiomRadius
import com.wiom.csp.core.common.theme.WiomSpacing
import com.wiom.csp.core.common.theme.WiomTextStyle
import com.wiom.csp.feature.wallet.ui.components.ErrorBanner
import com.wiom.csp.feature.wallet.ui.components.WalletPrimaryCta
import com.wiom.csp.feature.wallet.ui.components.WalletSecondaryCta
import com.wiom.csp.feature.wallet.viewmodel.WalletViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeactivateBankSheet(
    navController: NavController,
    viewModel: WalletViewModel = hiltViewModel(),
) {
    val state by viewModel.deactivateState.collectAsStateWithLifecycle()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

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
            // Show bottom sheet overlay
            if (state.isVisible) {
                ModalBottomSheet(
                    onDismissRequest = {
                        viewModel.dismissDeactivate()
                        navController.popBackStack()
                    },
                    sheetState = sheetState,
                    containerColor = WiomColors.dialogBg,
                    shape = RoundedCornerShape(topStart = WiomRadius.dialog, topEnd = WiomRadius.dialog),
                ) {
                    DeactivateSheetContent(
                        bankDisplay = state.bankDisplay,
                        isProcessing = state.isProcessing,
                        errorKey = state.errorKey,
                        onConfirm = { viewModel.confirmDeactivate() },
                        onCancel = {
                            viewModel.dismissDeactivate()
                            navController.popBackStack()
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun DeactivateSheetContent(
    bankDisplay: String,
    isProcessing: Boolean,
    errorKey: String?,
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
            text = "${WiomLabels.get("wallet.cta.bankDeactivate")}?",
            style = WiomTextStyle.cta,
            color = WiomColors.textPrimary,
            textAlign = TextAlign.Center,
        )

        Spacer(Modifier.height(WiomSpacing.md))

        Text(
            text = bankDisplay,
            style = WiomTextStyle.body,
            color = WiomColors.textPrimary,
            textAlign = TextAlign.Center,
        )

        Spacer(Modifier.height(WiomSpacing.md))

        // Warning block (SK40)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(WiomColors.bgWarning, RoundedCornerShape(WiomRadius.chip))
                .padding(WiomSpacing.sm),
            verticalAlignment = Alignment.Top,
        ) {
            Icon(
                imageVector = Icons.Filled.Warning,
                contentDescription = null,
                tint = WiomColors.stateWarning,
                modifier = Modifier.size(WiomComponent.bannerIconSize),
            )
            Spacer(Modifier.width(WiomSpacing.sm))
            Text(
                text = "Hatne ke baad withdraw nahin kar sakte. Naya account jodna padega.",
                style = WiomTextStyle.bodySmall,
                color = WiomColors.stateWarning,
            )
        }

        if (errorKey != null) {
            Spacer(Modifier.height(WiomSpacing.sm))
            ErrorBanner(errorKey = errorKey)
        }

        Spacer(Modifier.height(WiomSpacing.lg))

        WalletPrimaryCta(
            text = WiomLabels.get("wallet.cta.bankDeactivateConfirm"),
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
