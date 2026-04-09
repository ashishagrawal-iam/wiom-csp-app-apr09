package com.wiom.csp.feature.netbox.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.wiom.csp.core.common.labels.WiomLabels
import com.wiom.csp.core.common.theme.WiomColors
import com.wiom.csp.core.common.theme.WiomRadius
import com.wiom.csp.core.common.theme.WiomSpacing
import com.wiom.csp.core.common.theme.WiomTextStyle
import com.wiom.csp.feature.netbox.ui.components.StateBadge
import com.wiom.csp.feature.netbox.viewmodel.NetBoxViewModel

/**
 * Surface 4 — Batch Selection + Batch Return.
 * Separate screen, not mode (Decision 27). Compressed result (Decision 12).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BatchSelectScreen(
    navController: NavController,
    viewModel: NetBoxViewModel = hiltViewModel(),
) {
    val batchState by viewModel.batchState.collectAsStateWithLifecycle()

    Scaffold(
        containerColor = WiomColors.bgScreen,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = WiomLabels.get("return.batch.selectTitle"),
                        style = WiomTextStyle.headerTitle,
                        color = WiomColors.textPrimary,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = {
                        viewModel.resetBatchState()
                        navController.popBackStack()
                    }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = WiomLabels.get("device.carryFee.detailBack"),
                            tint = WiomColors.textPrimary,
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = WiomColors.bgSurface),
            )
        },
    ) { paddingValues ->
        when (batchState.actionResult) {
            is ActionResultState.InProgress -> {
                androidx.compose.foundation.layout.Box(
                    modifier = Modifier.fillMaxSize().padding(paddingValues),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(color = WiomColors.brandPrimary)
                }
            }

            is ActionResultState.Success -> {
                val msgKey = (batchState.actionResult as ActionResultState.Success).messageLabelKey
                androidx.compose.foundation.layout.Box(
                    modifier = Modifier.fillMaxSize().padding(paddingValues),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = WiomLabels.format(msgKey, mapOf("n" to batchState.selectedIds.size)),
                        style = WiomTextStyle.batchCount,
                        color = WiomColors.statePositive,
                    )
                }
                LaunchedEffect(Unit) {
                    kotlinx.coroutines.delay(1500)
                    viewModel.resetBatchState()
                    navController.popBackStack()
                }
            }

            else -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                ) {
                    // Selection count header
                    if (batchState.selectedIds.isNotEmpty()) {
                        Text(
                            text = WiomLabels.format(
                                "device.batch.selected",
                                mapOf("n" to batchState.selectedIds.size),
                            ),
                            style = WiomTextStyle.batchCount,
                            color = WiomColors.brandPrimary,
                            modifier = Modifier.padding(WiomSpacing.lg),
                        )
                    }

                    LazyColumn(
                        modifier = Modifier.weight(1f),
                    ) {
                        items(
                            items = batchState.availableDevices,
                            key = { it.id },
                        ) { device ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { viewModel.toggleBatchSelection(device.id) }
                                    .padding(horizontal = WiomSpacing.lg, vertical = WiomSpacing.sm),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Checkbox(
                                    checked = device.id in batchState.selectedIds,
                                    onCheckedChange = { viewModel.toggleBatchSelection(device.id) },
                                    colors = CheckboxDefaults.colors(
                                        checkedColor = WiomColors.brandPrimary,
                                    ),
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(WiomSpacing.xs),
                                    ) {
                                        Text(
                                            text = device.id,
                                            style = WiomTextStyle.cardIdentity,
                                            color = WiomColors.textPrimary,
                                        )
                                        StateBadge(labelKey = device.stateLabelKey)
                                    }
                                    if (device.dailyRate != null) {
                                        Text(
                                            text = WiomLabels.format(
                                                "device.carryFee.daily",
                                                mapOf("rate" to device.dailyRate!!),
                                            ),
                                            style = WiomTextStyle.bodySmall,
                                            color = WiomColors.stateWarning,
                                        )
                                    }
                                }
                            }
                            Divider(
                                color = WiomColors.strokePrimary,
                                thickness = 1.dp,
                                modifier = Modifier.padding(horizontal = WiomSpacing.lg),
                            )
                        }
                    }

                    // Batch return CTA
                    Button(
                        onClick = { viewModel.executeBatchReturn() },
                        enabled = batchState.selectedIds.isNotEmpty(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = WiomColors.brandPrimary,
                            contentColor = WiomColors.textOnBrand,
                            disabledContainerColor = WiomColors.textHint,
                        ),
                        shape = RoundedCornerShape(WiomRadius.cta),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(WiomSpacing.lg),
                    ) {
                        Text(
                            text = if (batchState.selectedIds.isNotEmpty()) {
                                WiomLabels.format(
                                    "return.batch.title",
                                    mapOf("n" to batchState.selectedIds.size),
                                )
                            } else {
                                WiomLabels.get("device.action.batchReturn")
                            },
                            style = WiomTextStyle.cta,
                        )
                    }
                }
            }
        }
    }
}
