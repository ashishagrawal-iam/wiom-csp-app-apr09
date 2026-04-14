package com.wiom.csp.feature.recharge.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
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

    // When releaseCommission succeeds, the VM emits CommissionReleased as a terminal
    // state. We do not render it — CommissionSuccessDialog is the last user-facing
    // surface. This effect dismisses the dialog and performs the post-release side
    // effect (reload list if more recharges are pending, else go home).
    LaunchedEffect(dialogState) {
        val ds = dialogState
        if (ds is RechargeDialogState.CommissionReleased) {
            viewModel.dismissDialog()
            if (ds.pendingRechargeCount > 0) {
                viewModel.loadCustomers()
            } else {
                navigateBack()
            }
        }
    }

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
            if (uiState is RechargeUiState.Loaded &&
                (uiState as RechargeUiState.Loaded).customers.isNotEmpty()
            ) {
                RechargeBottomBar(
                    allSelected = viewModel.areAllSelected,
                    selectedCount = viewModel.selectedCount,
                    onToggleSelectAll = { viewModel.toggleSelectAll() },
                    onRechargeDone = { viewModel.onRechargeDoneClicked() },
                )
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
                        LazyColumn(
                            contentPadding = PaddingValues(
                                horizontal = WiomSpacing.lg,
                                vertical = WiomSpacing.md,
                            ),
                            verticalArrangement = Arrangement.spacedBy(WiomSpacing.md),
                        ) {
                            itemsIndexed(
                                items = state.customers,
                                key = { _, customer -> customer.rechargeTicketId },
                            ) { index, customer ->
                                RechargeCustomerCard(
                                    customer = customer,
                                    onCheckedChange = { viewModel.toggleCustomerSelection(index) },
                                )
                            }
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
            // Terminal state — no UI. Handled by LaunchedEffect(dialogState) above,
            // which dismisses the dialog and navigates back or reloads the list.
        }
    }
}

// ── Confirmation Dialog (Phase 0 style) ──

@Composable
private fun ConfirmationDialog(
    selectedCount: Int,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(WiomRadius.card))
                .background(WiomColors.bgSurface)
                .padding(WiomSpacing.lg),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = null,
                tint = WiomColors.statePositive,
                modifier = Modifier.size(48.dp),
            )

            Spacer(modifier = Modifier.height(WiomSpacing.lg))

            Text(
                text = WiomLabels.format(
                    "recharge.confirm.title",
                    mapOf("count" to selectedCount),
                ),
                style = WiomTextStyle.headerTitle,
                color = WiomColors.textPrimary,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(WiomSpacing.sm))

            Text(
                text = WiomLabels.get("recharge.confirm.body"),
                style = WiomTextStyle.bodySmall,
                color = WiomColors.textHint,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(WiomSpacing.lg))

            Button(
                onClick = onConfirm,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = WiomColors.brandPrimary,
                    contentColor = WiomColors.textOnBrand,
                ),
                shape = RoundedCornerShape(WiomRadius.cta),
            ) {
                Text(
                    text = WiomLabels.get("recharge.confirm.yes"),
                    style = WiomTextStyle.cta,
                )
            }

            Spacer(modifier = Modifier.height(WiomSpacing.md))

            Text(
                text = WiomLabels.get("recharge.confirm.cancel"),
                style = WiomTextStyle.ctaSecondary,
                color = WiomColors.textHint,
                modifier = Modifier.clickable { onDismiss() },
            )
        }
    }
}

// ── Processing Dialog (Phase 0 shell) ──

@Composable
private fun ProcessingDialog() {
    Dialog(onDismissRequest = { /* non-dismissable */ }) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(WiomRadius.card))
                .background(WiomColors.bgSurface)
                .padding(WiomSpacing.lg),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(48.dp),
                color = WiomColors.brandPrimary,
                strokeWidth = 3.dp,
            )

            Spacer(modifier = Modifier.height(WiomSpacing.lg))

            Text(
                text = WiomLabels.get("recharge.processing"),
                style = WiomTextStyle.body,
                color = WiomColors.textPrimary,
                textAlign = TextAlign.Center,
            )
        }
    }
}

// ── Commission Calculated → Claim Dialog (Phase 0 shell) ──

@Composable
private fun CommissionSuccessDialog(
    commissionAmount: Double,
    pendingCount: Int,
    onClaim: () -> Unit,
    onDismiss: () -> Unit,
) {
    Dialog(onDismissRequest = { /* non-dismissable */ }) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(WiomRadius.card))
                .background(WiomColors.bgSurface)
                .padding(WiomSpacing.lg),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = null,
                tint = WiomColors.statePositive,
                modifier = Modifier.size(48.dp),
            )

            Spacer(modifier = Modifier.height(WiomSpacing.lg))

            Text(
                text = WiomLabels.get("recharge.commission.title"),
                style = WiomTextStyle.headerTitle,
                color = WiomColors.textPrimary,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(WiomSpacing.sm))

            Text(
                text = WiomLabels.format(
                    "recharge.commission.body",
                    mapOf("amount" to "%.0f".format(commissionAmount)),
                ),
                style = WiomTextStyle.bodySmall,
                color = WiomColors.textHint,
                textAlign = TextAlign.Center,
            )

            if (pendingCount > 0) {
                Spacer(modifier = Modifier.height(WiomSpacing.md))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = WiomColors.stateWarning,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(WiomSpacing.xs))
                    Text(
                        text = WiomLabels.format(
                            "recharge.commission.pending",
                            mapOf("count" to pendingCount),
                        ),
                        style = WiomTextStyle.bodySmall,
                        color = WiomColors.stateWarning,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }

            Spacer(modifier = Modifier.height(WiomSpacing.lg))

            Button(
                onClick = onClaim,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = WiomColors.brandPrimary,
                    contentColor = WiomColors.textOnBrand,
                ),
                shape = RoundedCornerShape(WiomRadius.cta),
            ) {
                Text(
                    text = if (pendingCount > 0) {
                        WiomLabels.get("recharge.commission.cta.rechargeNow")
                    } else {
                        WiomLabels.get("recharge.commission.cta.otherTasks")
                    },
                    style = WiomTextStyle.cta,
                )
            }
        }
    }
}

// ── Bottom bar: always-visible Select-All row + two-state CTA ──

@Composable
private fun RechargeBottomBar(
    allSelected: Boolean,
    selectedCount: Int,
    onToggleSelectAll: () -> Unit,
    onRechargeDone: () -> Unit,
) {
    val hasSelection = selectedCount > 0

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(WiomColors.bgSurface)
            .navigationBarsPadding(),
    ) {
        HorizontalDivider(
            thickness = 1.dp,
            color = WiomColors.strokePrimary,
        )

        // Select-All row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onToggleSelectAll() }
                .padding(
                    start = WiomSpacing.md,
                    end = WiomSpacing.lg,
                    top = WiomSpacing.sm,
                    bottom = WiomSpacing.xs,
                ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Checkbox(
                checked = allSelected,
                onCheckedChange = { onToggleSelectAll() },
                colors = CheckboxDefaults.colors(
                    checkedColor = WiomColors.brandPrimary,
                    uncheckedColor = WiomColors.textHint,
                ),
            )
            Text(
                text = WiomLabels.format(
                    "recharge.select.all",
                    mapOf("count" to selectedCount),
                ),
                style = WiomTextStyle.cardIdentity,
                color = WiomColors.textPrimary,
            )
        }

        // Primary CTA
        Button(
            onClick = { if (hasSelection) onRechargeDone() },
            enabled = hasSelection,
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = WiomSpacing.lg,
                    end = WiomSpacing.lg,
                    top = WiomSpacing.xs,
                    bottom = WiomSpacing.lg,
                ),
            colors = ButtonDefaults.buttonColors(
                containerColor = WiomColors.brandPrimary,
                contentColor = WiomColors.textOnBrand,
                disabledContainerColor = WiomColors.brandPrimary.copy(alpha = 0.4f),
                disabledContentColor = WiomColors.textOnBrand,
            ),
            shape = RoundedCornerShape(WiomRadius.cta),
        ) {
            Text(
                text = if (hasSelection) {
                    WiomLabels.format(
                        "recharge.cta.done.count",
                        mapOf("count" to selectedCount),
                    )
                } else {
                    WiomLabels.get("recharge.cta.prompt")
                },
                style = WiomTextStyle.cta,
            )
        }
    }
}
