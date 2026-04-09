package com.wiom.csp.feature.netbox.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.wiom.csp.feature.netbox.ui.components.CarryFeeDeviceRow
import com.wiom.csp.feature.netbox.viewmodel.NetBoxViewModel

/**
 * Surface 1c — Carry Fee Detail.
 * Entry: tap carry fee strip. Purpose: "Where is money bleeding? Act now."
 * BOTH visibility + action surface (§1c).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CarryFeeDetailScreen(
    navController: NavController,
    viewModel: NetBoxViewModel = hiltViewModel(),
) {
    val uiState by viewModel.carryFeeState.collectAsStateWithLifecycle()

    Scaffold(
        containerColor = WiomColors.bgScreen,
        topBar = {
            androidx.compose.material3.TopAppBar(
                title = {
                    Text(
                        text = WiomLabels.get("device.costBlock.title"),
                        style = WiomTextStyle.headerTitle,
                        color = WiomColors.textPrimary,
                    )
                },
                navigationIcon = {
                    androidx.compose.material3.IconButton(onClick = { navController.popBackStack() }) {
                        androidx.compose.material3.Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = WiomLabels.get("device.carryFee.detailBack"),
                            tint = WiomColors.textPrimary,
                        )
                    }
                },
                colors = androidx.compose.material3.TopAppBarDefaults.topAppBarColors(
                    containerColor = WiomColors.bgSurface,
                ),
            )
        },
    ) { paddingValues ->
        when (val state = uiState) {
            is CarryFeeDetailUiState.Loading -> {
                androidx.compose.foundation.layout.Box(
                    modifier = Modifier.fillMaxSize().padding(paddingValues),
                    contentAlignment = androidx.compose.ui.Alignment.Center,
                ) {
                    androidx.compose.material3.CircularProgressIndicator(color = WiomColors.brandPrimary)
                }
            }

            is CarryFeeDetailUiState.Success -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                ) {
                    // Cost header (§1c.2) — bg.urgent bg
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = WiomSpacing.lg)
                                .background(
                                    WiomColors.bgUrgent,
                                    RoundedCornerShape(
                                        topStart = WiomRadius.card,
                                        topEnd = WiomRadius.card,
                                    ),
                                )
                                .padding(WiomSpacing.lg),
                        ) {
                            Text(
                                text = WiomLabels.get("device.costBlock.title"),
                                style = WiomTextStyle.cardIdentity,
                                color = WiomColors.stateWarning,
                            )
                            Spacer(Modifier.height(WiomSpacing.xs))
                            Text(
                                text = "\u20B9${state.totalDailyRate}/${WiomLabels.get("device.carryFee.accumulated")}",
                                style = WiomTextStyle.chipValue,
                                color = WiomColors.stateWarning,
                            )
                            Spacer(Modifier.height(WiomSpacing.xs))
                            Text(
                                text = WiomLabels.format(
                                    "device.carryFee.detailSubtitle",
                                    mapOf("n" to state.deviceCount),
                                ),
                                style = WiomTextStyle.bodySmall,
                                color = WiomColors.stateWarning,
                            )
                        }
                    }

                    item { Spacer(Modifier.height(WiomSpacing.md)) }

                    // Device rows (§1c.3) — server-ordered, highest cost first
                    items(
                        items = state.devices,
                        key = { it.id },
                    ) { device ->
                        CarryFeeDeviceRow(
                            device = device,
                            onRowClick = { navController.navigate(NetBoxRoutes.deviceDetail(it)) },
                            onReturnClick = { navController.navigate(NetBoxRoutes.returnFlow(it)) },
                        )
                        Divider(
                            color = WiomColors.strokePrimary,
                            thickness = 1.dp,
                            modifier = Modifier.padding(horizontal = WiomSpacing.lg),
                        )
                    }
                }
            }
        }
    }
}
