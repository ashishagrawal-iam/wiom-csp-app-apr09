package com.wiom.csp.feature.recharge.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.wiom.csp.core.common.composables.ModuleHeader
import com.wiom.csp.core.common.labels.WiomLabels
import com.wiom.csp.core.common.navigation.AppRoutes
import com.wiom.csp.core.common.theme.WiomColors
import com.wiom.csp.core.common.theme.WiomRadius
import com.wiom.csp.core.common.theme.WiomSpacing
import com.wiom.csp.core.common.theme.WiomTextStyle
import com.wiom.csp.feature.recharge.ui.components.EmptyState
import com.wiom.csp.feature.recharge.ui.components.ErrorScreen
import com.wiom.csp.feature.recharge.ui.components.LoadingScreen
import com.wiom.csp.feature.recharge.ui.components.RechargeCustomerCard
import com.wiom.csp.feature.recharge.viewmodel.RechargeDialogState
import com.wiom.csp.feature.recharge.viewmodel.RechargeUiState
import com.wiom.csp.feature.recharge.viewmodel.RechargeViewModel

@Composable
fun RechargeCustomerListScreen(
    navController: NavController,
    viewModel: RechargeViewModel,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val dialogState by viewModel.dialogState.collectAsStateWithLifecycle()

    val navigateBack: () -> Unit = {
        navController.navigate(AppRoutes.HOME) {
            popUpTo(AppRoutes.HOME_GRAPH) { inclusive = false }
            launchSingleTop = true
            restoreState = true
        }
    }

    BackHandler { navigateBack() }

    Scaffold(
        topBar = {
            ModuleHeader(
                title = WiomLabels.get("recharge.screen.title"),
                onBackClick = navigateBack,
                actions = {
                    IconButton(onClick = { viewModel.loadCustomers() }) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = WiomLabels.get("recharge.icon.refresh"),
                            tint = WiomColors.textInverse,
                        )
                    }
                },
            )
        },
        bottomBar = {
            if (uiState is RechargeUiState.Loaded && viewModel.hasSelectedCustomers) {
                Button(
                    onClick = { viewModel.onRechargeDoneClicked() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(WiomSpacing.lg),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = WiomColors.brandPrimary,
                        contentColor = WiomColors.textOnBrand,
                    ),
                    shape = RoundedCornerShape(WiomRadius.cta),
                ) {
                    Text(
                        text = WiomLabels.get("recharge.cta.done"),
                        style = WiomTextStyle.cta,
                    )
                }
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            when (val state = uiState) {
                is RechargeUiState.Loading -> {
                    LoadingScreen(modifier = Modifier.fillMaxSize())
                }

                is RechargeUiState.Error -> {
                    ErrorScreen(
                        onRetry = { viewModel.loadCustomers() },
                        modifier = Modifier.fillMaxSize(),
                    )
                }

                is RechargeUiState.Loaded -> {
                    if (state.customers.isEmpty()) {
                        EmptyState(modifier = Modifier.fillMaxSize())
                    } else {
                        LazyColumn {
                            itemsIndexed(
                                items = state.customers,
                                key = { _, customer -> customer.rechargeTicketId },
                            ) { index, customer ->
                                RechargeCustomerCard(
                                    customer = customer,
                                    onCheckedChange = { viewModel.toggleCustomerSelection(index) },
                                )
                            }
                            // Bottom spacing so last card isn't hidden behind bottom bar
                            item { Spacer(modifier = Modifier.height(80.dp)) }
                        }
                    }
                }
            }
        }
    }

    // ── Dialogs ──
    when (val dialog = dialogState) {
        is RechargeDialogState.None -> { /* no dialog */ }

        is RechargeDialogState.Confirmation -> {
            ConfirmationDialog(
                selectedCount = dialog.selectedCount,
                onConfirm = { viewModel.onConfirmRecharge() },
                onDismiss = { viewModel.dismissDialog() },
            )
        }

        is RechargeDialogState.Processing -> {
            ProcessingDialog()
        }

        is RechargeDialogState.CommissionCalculated -> {
            CommissionSuccessDialog(
                commissionAmount = dialog.commission.amount,
                pendingCount = dialog.pendingRechargeCount,
                onClaim = { viewModel.onClaimCommission() },
                onDismiss = { viewModel.dismissDialog() },
            )
        }

        is RechargeDialogState.CommissionReleased -> {
            CommissionReleasedDialog(
                amount = dialog.release.amount,
                pendingCount = dialog.pendingRechargeCount,
                onDone = {
                    viewModel.dismissDialog()
                    if (dialog.pendingRechargeCount > 0) {
                        viewModel.loadCustomers()
                    } else {
                        navigateBack()
                    }
                },
            )
        }
    }
}

// ── Confirmation Dialog ──

@Composable
private fun ConfirmationDialog(
    selectedCount: Int,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = WiomColors.bgSurface,
        title = {
            Text(
                text = WiomLabels.get("recharge.confirm.title"),
                style = WiomTextStyle.headerTitle,
                color = WiomColors.textPrimary,
            )
        },
        text = {
            Column {
                Text(
                    text = WiomLabels.format("recharge.confirm.body", mapOf("count" to selectedCount)),
                    style = WiomTextStyle.body,
                    color = WiomColors.textPrimary,
                )
                Spacer(modifier = Modifier.height(WiomSpacing.sm))
                Text(
                    text = WiomLabels.get("recharge.confirm.warning"),
                    style = WiomTextStyle.body,
                    color = WiomColors.stateNegative,
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(
                    containerColor = WiomColors.brandPrimary,
                    contentColor = WiomColors.textOnBrand,
                ),
                shape = RoundedCornerShape(WiomRadius.cta),
            ) {
                Text(text = WiomLabels.get("recharge.confirm.yes"), style = WiomTextStyle.cta)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = WiomLabels.get("recharge.confirm.cancel"),
                    color = WiomColors.textSecondary,
                    style = WiomTextStyle.ctaSecondary,
                )
            }
        },
    )
}

// ── Processing Dialog ──

@Composable
private fun ProcessingDialog() {
    AlertDialog(
        onDismissRequest = { /* non-dismissable */ },
        containerColor = WiomColors.bgSurface,
        text = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    color = WiomColors.brandPrimary,
                    strokeWidth = 2.dp,
                )
                Spacer(modifier = Modifier.width(WiomSpacing.lg))
                Text(
                    text = WiomLabels.get("recharge.processing"),
                    style = WiomTextStyle.body,
                    color = WiomColors.textPrimary,
                )
            }
        },
        confirmButton = {},
    )
}

// ── Commission Calculated → Claim Dialog ──

@Composable
private fun CommissionSuccessDialog(
    commissionAmount: Double,
    pendingCount: Int,
    onClaim: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = { /* non-dismissable */ },
        containerColor = WiomColors.bgSurface,
        icon = {
            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = null,
                modifier = Modifier.size(48.dp),
                tint = WiomColors.statePositive,
            )
        },
        title = {
            Text(
                text = WiomLabels.get("recharge.commission.title"),
                style = WiomTextStyle.headerTitle,
                color = WiomColors.textPrimary,
            )
        },
        text = {
            Column {
                Text(
                    text = WiomLabels.format("recharge.commission.body", mapOf("amount" to "%.0f".format(commissionAmount))),
                    style = WiomTextStyle.body,
                    color = WiomColors.textPrimary,
                )
                if (pendingCount > 0) {
                    Spacer(modifier = Modifier.height(WiomSpacing.sm))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = WiomColors.stateWarning,
                        )
                        Spacer(modifier = Modifier.width(WiomSpacing.xs))
                        Text(
                            text = WiomLabels.format("recharge.commission.pending", mapOf("count" to pendingCount)),
                            style = WiomTextStyle.body,
                            color = WiomColors.stateWarning,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onClaim,
                colors = ButtonDefaults.buttonColors(
                    containerColor = WiomColors.brandPrimary,
                    contentColor = WiomColors.textOnBrand,
                ),
                shape = RoundedCornerShape(WiomRadius.cta),
            ) {
                Text(
                    text = if (pendingCount > 0) WiomLabels.get("recharge.commission.cta.rechargeNow") else WiomLabels.get("recharge.commission.cta.otherTasks"),
                    style = WiomTextStyle.cta,
                )
            }
        },
    )
}

// ── Commission Released Dialog ──

@Composable
private fun CommissionReleasedDialog(
    amount: Double,
    pendingCount: Int,
    onDone: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = { /* non-dismissable */ },
        containerColor = WiomColors.bgSurface,
        icon = {
            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = null,
                modifier = Modifier.size(48.dp),
                tint = WiomColors.statePositive,
            )
        },
        title = {
            Text(
                text = WiomLabels.get("recharge.released.title"),
                style = WiomTextStyle.headerTitle,
                color = WiomColors.textPrimary,
            )
        },
        text = {
            Text(
                text = WiomLabels.format("recharge.released.body", mapOf("amount" to "%.0f".format(amount))),
                style = WiomTextStyle.body,
                color = WiomColors.textPrimary,
            )
        },
        confirmButton = {
            Button(
                onClick = onDone,
                colors = ButtonDefaults.buttonColors(
                    containerColor = WiomColors.brandPrimary,
                    contentColor = WiomColors.textOnBrand,
                ),
                shape = RoundedCornerShape(WiomRadius.cta),
            ) {
                Text(
                    text = if (pendingCount > 0) WiomLabels.get("recharge.released.cta.more") else WiomLabels.get("recharge.released.cta.otherTasks"),
                    style = WiomTextStyle.cta,
                )
            }
        },
    )
}
