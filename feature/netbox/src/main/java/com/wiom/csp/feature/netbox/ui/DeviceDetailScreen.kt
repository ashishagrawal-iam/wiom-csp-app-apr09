package com.wiom.csp.feature.netbox.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import com.wiom.csp.feature.netbox.navigation.NetBoxRoutes
import com.wiom.csp.feature.netbox.ui.components.StateBadge
import com.wiom.csp.feature.netbox.viewmodel.NetBoxViewModel

/**
 * Surface 2 — Device Detail.
 * Sequence: State -> Cost -> Action -> Outcome -> Timeline (Decision 2).
 * Entry: tap any device card/row.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeviceDetailScreen(
    navController: NavController,
    deviceId: String,
    viewModel: NetBoxViewModel = hiltViewModel(),
) {
    LaunchedEffect(deviceId) {
        viewModel.loadDeviceDetail(deviceId)
    }

    val uiState by viewModel.deviceDetailState.collectAsStateWithLifecycle()

    Scaffold(
        containerColor = WiomColors.bgScreen,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = WiomLabels.get("device.detail.title"),
                        style = WiomTextStyle.headerTitle,
                        color = WiomColors.textPrimary,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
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
        when (val state = uiState) {
            is DeviceDetailUiState.Loading -> {
                Box(
                    modifier = Modifier.fillMaxSize().padding(paddingValues),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(color = WiomColors.brandPrimary)
                }
            }

            // ENG-01 fix: render Error state with Hindi retry CTA.
            is DeviceDetailUiState.Error -> {
                Box(
                    modifier = Modifier.fillMaxSize().padding(paddingValues).padding(WiomSpacing.lg),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = WiomLabels.get(state.messageLabelKey),
                            style = WiomTextStyle.body,
                            color = WiomColors.textPrimary,
                        )
                        Spacer(Modifier.height(WiomSpacing.md))
                        Button(
                            onClick = { viewModel.loadDeviceDetail(deviceId) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = WiomColors.brandPrimary,
                                contentColor = WiomColors.textOnBrand,
                            ),
                            shape = RoundedCornerShape(WiomRadius.cta),
                        ) {
                            Text(
                                text = WiomLabels.get("netbox.error.retry"),
                                style = WiomTextStyle.cta,
                            )
                        }
                    }
                }
            }

            is DeviceDetailUiState.Success -> {
                val device = state.device

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .padding(horizontal = WiomSpacing.lg),
                    verticalArrangement = Arrangement.spacedBy(WiomSpacing.md),
                ) {
                    item { Spacer(Modifier.height(WiomSpacing.lg)) }

                    // Section 1: State
                    item {
                        Surface(
                            color = WiomColors.bgSurface,
                            shape = RoundedCornerShape(WiomRadius.card),
                            border = androidx.compose.foundation.BorderStroke(1.dp, WiomColors.strokePrimary),
                        ) {
                            Column(modifier = Modifier.padding(WiomSpacing.md)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = device.id,
                                        style = WiomTextStyle.batchCount,
                                        color = WiomColors.textPrimary,
                                    )
                                    StateBadge(labelKey = device.stateLabelKey)
                                }
                                if (device.consequenceLabelKey != null) {
                                    Spacer(Modifier.height(WiomSpacing.sm))
                                    Text(
                                        text = WiomLabels.format(device.consequenceLabelKey!!, device.consequenceParams),
                                        style = WiomTextStyle.body,
                                        color = WiomColors.textSecondary,
                                    )
                                }
                            }
                        }
                    }

                    // Section 2: Cost (carry fee block)
                    if (device.dailyRate != null) {
                        item {
                            Surface(
                                color = WiomColors.bgSurface,
                                shape = RoundedCornerShape(WiomRadius.card),
                                border = androidx.compose.foundation.BorderStroke(1.dp, WiomColors.strokePrimary),
                            ) {
                                Column(modifier = Modifier.padding(WiomSpacing.md)) {
                                    Text(
                                        text = WiomLabels.get("device.costBlock.title"),
                                        style = WiomTextStyle.cardIdentity,
                                        color = WiomColors.stateWarning,
                                    )
                                    Spacer(Modifier.height(WiomSpacing.sm))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(WiomSpacing.lg),
                                    ) {
                                        Column {
                                            Text(
                                                text = WiomLabels.format(
                                                    "device.carryFee.daily",
                                                    mapOf("rate" to (device.dailyRate ?: "—")),
                                                ),
                                                style = WiomTextStyle.cardIdentity,
                                                color = WiomColors.stateWarning,
                                            )
                                        }
                                        if (device.accumulated != null) {
                                            Column {
                                                Text(
                                                    text = WiomLabels.get("device.carryFee.accumulated"),
                                                    style = WiomTextStyle.bodySmall,
                                                    color = WiomColors.textSecondary,
                                                )
                                                Text(
                                                    text = "\u20B9${device.accumulated}",
                                                    style = WiomTextStyle.cardIdentity,
                                                    color = WiomColors.stateWarning,
                                                )
                                            }
                                        }
                                    }
                                    if (device.capReached) {
                                        Spacer(Modifier.height(WiomSpacing.sm))
                                        Text(
                                            text = WiomLabels.get("device.carryFee.capReached"),
                                            style = WiomTextStyle.chipState,
                                            color = WiomColors.stateWarning,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Section 3: Actions (max 1 primary + 1 secondary — Decision 21)
                    if (device.allowedActions.isNotEmpty()) {
                        item {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(WiomSpacing.sm),
                            ) {
                                if ("INITIATE_RETURN" in device.allowedActions) {
                                    Button(
                                        onClick = { navController.navigate(NetBoxRoutes.returnFlow(device.id)) },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = WiomColors.brandPrimary,
                                            contentColor = WiomColors.textOnBrand,
                                        ),
                                        shape = RoundedCornerShape(WiomRadius.cta),
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        Text(
                                            text = WiomLabels.get("device.action.return"),
                                            style = WiomTextStyle.cta,
                                        )
                                    }
                                }
                                if ("REPORT_CONDITION" in device.allowedActions) {
                                    OutlinedButton(
                                        onClick = { navController.navigate(NetBoxRoutes.conditionReport(device.id)) },
                                        colors = ButtonDefaults.outlinedButtonColors(
                                            containerColor = WiomColors.brandTint,
                                            contentColor = WiomColors.brandPrimary,
                                        ),
                                        border = androidx.compose.foundation.BorderStroke(1.dp, WiomColors.brandStroke),
                                        shape = RoundedCornerShape(WiomRadius.cta),
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        Text(
                                            text = WiomLabels.get("device.action.reportCondition"),
                                            style = WiomTextStyle.ctaSecondary,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Section 4: Outcomes (device-scoped — Invariant 23)
                    if (device.outcomes.isNotEmpty()) {
                        item {
                            Surface(
                                color = WiomColors.bgSurface,
                                shape = RoundedCornerShape(WiomRadius.card),
                                border = androidx.compose.foundation.BorderStroke(1.dp, WiomColors.strokePrimary),
                            ) {
                                Column(modifier = Modifier.padding(WiomSpacing.md)) {
                                    Text(
                                        text = WiomLabels.get("device.outcomeBlock.title"),
                                        style = WiomTextStyle.cardIdentity,
                                        color = WiomColors.textPrimary,
                                    )
                                    Spacer(Modifier.height(WiomSpacing.sm))
                                    device.outcomes.forEach { outcome ->
                                        Text(
                                            text = WiomLabels.format(outcome.labelKey, outcome.params),
                                            style = WiomTextStyle.body,
                                            color = WiomColors.textSecondary,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Section 5: Timeline (state history)
                    if (device.timeline.isNotEmpty()) {
                        item {
                            Surface(
                                color = WiomColors.bgSurface,
                                shape = RoundedCornerShape(WiomRadius.card),
                                border = androidx.compose.foundation.BorderStroke(1.dp, WiomColors.strokePrimary),
                            ) {
                                Column(modifier = Modifier.padding(WiomSpacing.md)) {
                                    Text(
                                        text = WiomLabels.get("device.timeline.title"),
                                        style = WiomTextStyle.cardIdentity,
                                        color = WiomColors.textPrimary,
                                    )
                                    Spacer(Modifier.height(WiomSpacing.sm))
                                    device.timeline.forEach { entry ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = WiomSpacing.xs),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                        ) {
                                            Text(
                                                text = WiomLabels.get(entry.stateLabelKey),
                                                style = WiomTextStyle.body,
                                                color = WiomColors.textPrimary,
                                            )
                                            Text(
                                                text = WiomLabels.format(entry.dateLabelKey, entry.dateParams),
                                                style = WiomTextStyle.bodySmall,
                                                color = WiomColors.textSecondary,
                                            )
                                        }
                                        Divider(color = WiomColors.strokePrimary, thickness = 1.dp)
                                    }
                                }
                            }
                        }
                    }

                    item { Spacer(Modifier.height(WiomSpacing.lg)) }
                }
            }
        }
    }
}
