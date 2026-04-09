package com.wiom.csp.feature.netbox.ui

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
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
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
import com.wiom.csp.feature.netbox.viewmodel.NetBoxViewModel

/**
 * Surface 7 — Accept Customer Return (no ticket).
 * Elevated as primary in bottom sheet (§1.6). User-initiated channel.
 * CSP selects a deployed device that the customer physically returned.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AcceptReturnScreen(
    navController: NavController,
    viewModel: NetBoxViewModel = hiltViewModel(),
) {
    val acceptState by viewModel.acceptReturnState.collectAsStateWithLifecycle()

    Scaffold(
        containerColor = WiomColors.bgScreen,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = WiomLabels.get("acceptReturn.title"),
                        style = WiomTextStyle.headerTitle,
                        color = WiomColors.textPrimary,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = {
                        viewModel.resetAcceptReturnState()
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
        when (acceptState.actionResult) {
            is ActionResultState.InProgress -> {
                Box(
                    modifier = Modifier.fillMaxSize().padding(paddingValues),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(color = WiomColors.brandPrimary)
                }
            }

            is ActionResultState.Success -> {
                val msgKey = (acceptState.actionResult as ActionResultState.Success).messageLabelKey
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
                    viewModel.resetAcceptReturnState()
                    navController.popBackStack()
                }
            }

            else -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                ) {
                    // Confirmation text (if device selected)
                    if (acceptState.selectedDeviceId != null) {
                        Text(
                            text = WiomLabels.format(
                                "acceptReturn.confirm",
                                mapOf("device" to acceptState.selectedDeviceId!!),
                            ),
                            style = WiomTextStyle.body,
                            color = WiomColors.textSecondary,
                            modifier = Modifier.padding(WiomSpacing.lg),
                        )
                    }

                    LazyColumn(
                        modifier = Modifier.weight(1f),
                    ) {
                        items(
                            items = acceptState.deployedDevices,
                            key = { it.id },
                        ) { device ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { viewModel.selectReturnDevice(device.id) }
                                    .padding(horizontal = WiomSpacing.lg, vertical = WiomSpacing.sm),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                RadioButton(
                                    selected = device.id == acceptState.selectedDeviceId,
                                    onClick = { viewModel.selectReturnDevice(device.id) },
                                    colors = RadioButtonDefaults.colors(
                                        selectedColor = WiomColors.brandPrimary,
                                    ),
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = device.id,
                                        style = WiomTextStyle.cardIdentity,
                                        color = WiomColors.textPrimary,
                                    )
                                    if (device.customerName != null) {
                                        Text(
                                            text = device.customerName!!,
                                            style = WiomTextStyle.bodySmall,
                                            color = WiomColors.textSecondary,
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

                    // Confirm CTA
                    Button(
                        onClick = { viewModel.confirmAcceptReturn() },
                        enabled = acceptState.selectedDeviceId != null,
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
                            text = WiomLabels.get("device.action.acceptReturn"),
                            style = WiomTextStyle.cta,
                        )
                    }
                }
            }
        }
    }
}
