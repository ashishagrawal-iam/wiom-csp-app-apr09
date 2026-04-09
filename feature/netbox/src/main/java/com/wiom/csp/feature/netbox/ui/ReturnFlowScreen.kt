package com.wiom.csp.feature.netbox.ui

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
 * Surface 3 — Return Flow (single device).
 * Full-screen confirmation (Decision 8). One primary action.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReturnFlowScreen(
    navController: NavController,
    deviceId: String,
    viewModel: NetBoxViewModel = hiltViewModel(),
) {
    val returnState by viewModel.returnState.collectAsStateWithLifecycle()

    Scaffold(
        containerColor = WiomColors.bgScreen,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = WiomLabels.get("return.confirm.title"),
                        style = WiomTextStyle.headerTitle,
                        color = WiomColors.textPrimary,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = {
                        viewModel.resetReturnState()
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(WiomSpacing.lg),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            when (returnState) {
                is ActionResultState.Idle -> {
                    Text(
                        text = deviceId,
                        style = WiomTextStyle.batchCount,
                        color = WiomColors.textPrimary,
                    )
                    Spacer(Modifier.height(WiomSpacing.lg))
                    Text(
                        text = WiomLabels.get("return.confirm.title"),
                        style = WiomTextStyle.body,
                        color = WiomColors.textSecondary,
                    )
                    Spacer(Modifier.height(WiomSpacing.lg))
                    Button(
                        onClick = { viewModel.initiateReturn(deviceId) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = WiomColors.brandPrimary,
                            contentColor = WiomColors.textOnBrand,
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

                is ActionResultState.InProgress -> {
                    CircularProgressIndicator(color = WiomColors.brandPrimary)
                }

                is ActionResultState.Success -> {
                    val msgKey = (returnState as ActionResultState.Success).messageLabelKey
                    Text(
                        text = WiomLabels.get(msgKey),
                        style = WiomTextStyle.batchCount,
                        color = WiomColors.statePositive,
                    )
                    LaunchedEffect(Unit) {
                        kotlinx.coroutines.delay(1500)
                        viewModel.resetReturnState()
                        navController.popBackStack()
                    }
                }

                is ActionResultState.Failure -> {
                    val msgKey = (returnState as ActionResultState.Failure).messageLabelKey
                    Text(
                        text = WiomLabels.get(msgKey),
                        style = WiomTextStyle.batchCount,
                        color = WiomColors.stateNegative,
                    )
                }
            }
        }
    }
}
