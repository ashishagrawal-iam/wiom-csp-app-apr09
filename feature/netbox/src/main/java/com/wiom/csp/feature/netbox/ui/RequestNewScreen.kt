package com.wiom.csp.feature.netbox.ui

import androidx.compose.ui.unit.dp
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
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
 * Surface 6 — Request New NetBox.
 * Request -> Wallet deep-link (Decision 11). Full-screen (Decision 8).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RequestNewScreen(
    navController: NavController,
    viewModel: NetBoxViewModel = hiltViewModel(),
) {
    val requestState by viewModel.requestState.collectAsStateWithLifecycle()

    Scaffold(
        containerColor = WiomColors.bgScreen,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = WiomLabels.get("request.title"),
                        style = WiomTextStyle.headerTitle,
                        color = WiomColors.textPrimary,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = {
                        viewModel.resetRequestState()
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
        when (requestState.actionResult) {
            is ActionResultState.InProgress -> {
                Box(
                    modifier = Modifier.fillMaxSize().padding(paddingValues),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(color = WiomColors.brandPrimary)
                }
            }

            is ActionResultState.Success -> {
                val msgKey = (requestState.actionResult as ActionResultState.Success).messageLabelKey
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
                    viewModel.resetRequestState()
                    navController.popBackStack()
                }
            }

            else -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .padding(WiomSpacing.lg),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Spacer(Modifier.height(48.dp))

                    Text(
                        text = WiomLabels.get("request.title"),
                        style = WiomTextStyle.batchCount,
                        color = WiomColors.textPrimary,
                    )
                    Spacer(Modifier.height(WiomSpacing.xs))
                    Text(
                        text = WiomLabels.format("request.maxCap", mapOf("n" to requestState.maxCap)),
                        style = WiomTextStyle.bodySmall,
                        color = WiomColors.textSecondary,
                    )

                    Spacer(Modifier.height(48.dp))

                    // Quantity selector
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(WiomSpacing.lg),
                    ) {
                        IconButton(
                            onClick = {
                                if (requestState.requestedQuantity > 1) {
                                    viewModel.updateRequestQuantity(requestState.requestedQuantity - 1)
                                }
                            },
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Remove,
                                contentDescription = null,
                                tint = WiomColors.textPrimary,
                                modifier = Modifier.size(32.dp),
                            )
                        }

                        Text(
                            text = requestState.requestedQuantity.toString(),
                            style = WiomTextStyle.chipValue,
                            color = WiomColors.textPrimary,
                        )

                        IconButton(
                            onClick = {
                                if (requestState.requestedQuantity < requestState.maxCap) {
                                    viewModel.updateRequestQuantity(requestState.requestedQuantity + 1)
                                }
                            },
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = null,
                                tint = WiomColors.textPrimary,
                                modifier = Modifier.size(32.dp),
                            )
                        }
                    }

                    // Exceeds cap warning
                    if (requestState.requestedQuantity > requestState.maxCap) {
                        Spacer(Modifier.height(WiomSpacing.sm))
                        Text(
                            text = WiomLabels.get("request.error.exceedsCap"),
                            style = WiomTextStyle.bodySmall,
                            color = WiomColors.stateNegative,
                        )
                    }

                    Spacer(Modifier.weight(1f))

                    // Submit CTA
                    Button(
                        onClick = { viewModel.submitRequest() },
                        enabled = requestState.requestedQuantity in 1..requestState.maxCap,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = WiomColors.brandPrimary,
                            contentColor = WiomColors.textOnBrand,
                            disabledContainerColor = WiomColors.textHint,
                        ),
                        shape = RoundedCornerShape(WiomRadius.cta),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = WiomLabels.get("device.action.requestNew"),
                            style = WiomTextStyle.cta,
                        )
                    }

                    Spacer(Modifier.height(WiomSpacing.sm))

                    // Pay deposit link — tappable (ENG-08 fix).
                    // Navigates to Wallet deposit screen. Hardcoded route string because
                    // feature modules should not directly depend on other feature modules.
                    // Material 3 ripple appears automatically via .clickable().
                    Text(
                        text = WiomLabels.get("request.payDeposit"),
                        style = WiomTextStyle.bodySmall,
                        color = WiomColors.brandPrimary,
                        modifier = Modifier.clickable {
                            navController.navigate("wallet_deposit")
                        },
                    )
                }
            }
        }
    }
}
