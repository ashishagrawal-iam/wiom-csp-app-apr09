package com.wiom.csp.feature.netbox.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
 * Surface 5 — Condition Report.
 * Structured: 2 options only (Decision 28). Full-screen (Decision 8).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConditionReportScreen(
    navController: NavController,
    deviceId: String,
    viewModel: NetBoxViewModel = hiltViewModel(),
) {
    LaunchedEffect(deviceId) {
        viewModel.loadConditionReport(deviceId)
    }

    val conditionState by viewModel.conditionState.collectAsStateWithLifecycle()

    Scaffold(
        containerColor = WiomColors.bgScreen,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = WiomLabels.get("condition.title"),
                        style = WiomTextStyle.headerTitle,
                        color = WiomColors.textPrimary,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = {
                        viewModel.resetConditionState()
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
        when (conditionState.actionResult) {
            is ActionResultState.InProgress -> {
                Box(
                    modifier = Modifier.fillMaxSize().padding(paddingValues),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(color = WiomColors.brandPrimary)
                }
            }

            is ActionResultState.Success -> {
                val msgKey = (conditionState.actionResult as ActionResultState.Success).messageLabelKey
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
                    viewModel.resetConditionState()
                    navController.popBackStack()
                }
            }

            else -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .padding(WiomSpacing.lg),
                    verticalArrangement = Arrangement.spacedBy(WiomSpacing.md),
                ) {
                    Text(
                        text = deviceId,
                        style = WiomTextStyle.batchCount,
                        color = WiomColors.textPrimary,
                    )

                    Spacer(Modifier.height(WiomSpacing.lg))

                    // Option 1: Damaged
                    ConditionOption(
                        labelKey = "condition.damaged",
                        isSelected = conditionState.selectedCondition == "DAMAGED",
                        onClick = { viewModel.selectCondition("DAMAGED") },
                    )

                    // Option 2: Lost
                    ConditionOption(
                        labelKey = "condition.lost",
                        isSelected = conditionState.selectedCondition == "LOST",
                        onClick = { viewModel.selectCondition("LOST") },
                    )

                    // Confirmation text
                    if (conditionState.selectedCondition != null) {
                        Spacer(Modifier.height(WiomSpacing.sm))
                        val conditionLabel = if (conditionState.selectedCondition == "DAMAGED") {
                            WiomLabels.get("condition.damaged")
                        } else {
                            WiomLabels.get("condition.lost")
                        }
                        Text(
                            text = WiomLabels.format(
                                "condition.confirm.template",
                                mapOf("device" to deviceId, "condition" to conditionLabel),
                            ),
                            style = WiomTextStyle.body,
                            color = WiomColors.textSecondary,
                        )
                    }

                    Spacer(Modifier.weight(1f))

                    // Confirm CTA
                    Button(
                        onClick = { viewModel.submitConditionReport() },
                        enabled = conditionState.selectedCondition != null,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = WiomColors.brandPrimary,
                            contentColor = WiomColors.textOnBrand,
                            disabledContainerColor = WiomColors.textHint,
                        ),
                        shape = RoundedCornerShape(WiomRadius.cta),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = WiomLabels.get("device.action.confirm"),
                            style = WiomTextStyle.cta,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ConditionOption(
    labelKey: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val borderColor = if (isSelected) WiomColors.brandPrimary else WiomColors.strokePrimary
    val bgColor = if (isSelected) WiomColors.brandTint else WiomColors.bgSurface

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        color = bgColor,
        shape = RoundedCornerShape(WiomRadius.card),
        border = BorderStroke(if (isSelected) 2.dp else 1.dp, borderColor),
    ) {
        Text(
            text = WiomLabels.get(labelKey),
            style = WiomTextStyle.cardIdentity,
            color = if (isSelected) WiomColors.brandPrimary else WiomColors.textPrimary,
            modifier = Modifier.padding(WiomSpacing.lg),
        )
    }
}
