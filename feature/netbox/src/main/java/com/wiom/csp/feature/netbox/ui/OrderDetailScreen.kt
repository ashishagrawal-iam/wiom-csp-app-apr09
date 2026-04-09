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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import com.wiom.csp.feature.netbox.viewmodel.NetBoxViewModel

/**
 * Surface 8 — Order Detail.
 * Entry: tap order banner on NetBox Home.
 * Shows order status + confirm receipt CTA (for DISPATCHED state).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderDetailScreen(
    navController: NavController,
    viewModel: NetBoxViewModel = hiltViewModel(),
) {
    val orderState by viewModel.orderDetailState.collectAsStateWithLifecycle()

    Scaffold(
        containerColor = WiomColors.bgScreen,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = WiomLabels.get("order.title"),
                        style = WiomTextStyle.headerTitle,
                        color = WiomColors.textPrimary,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = {
                        viewModel.resetOrderState()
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
        when (orderState.actionResult) {
            is ActionResultState.InProgress -> {
                Box(
                    modifier = Modifier.fillMaxSize().padding(paddingValues),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(color = WiomColors.brandPrimary)
                }
            }

            is ActionResultState.Success -> {
                val msgKey = (orderState.actionResult as ActionResultState.Success).messageLabelKey
                Box(
                    modifier = Modifier.fillMaxSize().padding(paddingValues),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = WiomLabels.get(msgKey),
                        style = WiomTextStyle.batchCount,
                        color = WiomColors.statePositive,
                    )
                }
                LaunchedEffect(Unit) {
                    kotlinx.coroutines.delay(1500)
                    viewModel.resetOrderState()
                    navController.popBackStack()
                }
            }

            else -> {
                val order = orderState.order

                if (order != null) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(paddingValues)
                            .padding(WiomSpacing.lg),
                        verticalArrangement = Arrangement.spacedBy(WiomSpacing.md),
                    ) {
                        // Order info card
                        Surface(
                            color = WiomColors.bgSurface,
                            shape = RoundedCornerShape(WiomRadius.card),
                            border = androidx.compose.foundation.BorderStroke(1.dp, WiomColors.strokePrimary),
                        ) {
                            Column(modifier = Modifier.padding(WiomSpacing.lg)) {
                                Text(
                                    text = order.id,
                                    style = WiomTextStyle.batchCount,
                                    color = WiomColors.textPrimary,
                                )
                                Spacer(Modifier.height(WiomSpacing.sm))

                                // Status
                                Text(
                                    text = WiomLabels.get(order.stateLabelKey),
                                    style = WiomTextStyle.cardIdentity,
                                    color = WiomColors.stateInfo,
                                )

                                Spacer(Modifier.height(WiomSpacing.md))

                                // Quantity
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        text = WiomLabels.get("order.quantity"),
                                        style = WiomTextStyle.body,
                                        color = WiomColors.textSecondary,
                                    )
                                    Text(
                                        text = order.quantity.toString(),
                                        style = WiomTextStyle.cardIdentity,
                                        color = WiomColors.textPrimary,
                                    )
                                }

                                Spacer(Modifier.height(WiomSpacing.sm))

                                // Date
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        text = WiomLabels.get("order.date"),
                                        style = WiomTextStyle.body,
                                        color = WiomColors.textSecondary,
                                    )
                                    Text(
                                        text = order.date,
                                        style = WiomTextStyle.cardIdentity,
                                        color = WiomColors.textPrimary,
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.weight(1f))

                        // Confirm receipt CTA (only for DISPATCHED)
                        if (order.stateRaw == "DISPATCHED") {
                            Button(
                                onClick = { viewModel.confirmOrderReceipt() },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = WiomColors.brandPrimary,
                                    contentColor = WiomColors.textOnBrand,
                                ),
                                shape = RoundedCornerShape(WiomRadius.cta),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = WiomLabels.get("order.confirmReceipt"),
                                    style = WiomTextStyle.cta,
                                )
                            }
                        }
                    }
                } else {
                    Box(
                        modifier = Modifier.fillMaxSize().padding(paddingValues),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "—",
                            style = WiomTextStyle.body,
                            color = WiomColors.textHint,
                        )
                    }
                }
            }
        }
    }
}
