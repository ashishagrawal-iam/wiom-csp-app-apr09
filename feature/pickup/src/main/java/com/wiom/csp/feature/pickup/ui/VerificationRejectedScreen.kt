package com.wiom.csp.feature.pickup.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.wiom.csp.core.common.labels.WiomLabels
import com.wiom.csp.core.common.theme.*
import com.wiom.csp.feature.pickup.viewmodel.PickupViewModel

@Composable
fun VerificationRejectedScreen(
    viewModel: PickupViewModel,
    onClose: () -> Unit,
) {
    val state by viewModel.uiState.collectAsState()
    val isFirstAttempt = state.attempts <= 1

    Scaffold(
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = WiomSpacing.xs, vertical = WiomSpacing.xs),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onClose) {
                    Icon(Icons.Filled.Close, contentDescription = "Close", tint = WiomColors.textSecondary)
                }
                Text(
                    text = WiomLabels.get("pickup.verification.help"),
                    style = WiomTextStyle.headerTitle,
                    color = WiomColors.stateInfo,
                    modifier = Modifier
                        .clickable { /* mock help */ }
                        .padding(WiomSpacing.md),
                )
            }
        },
        containerColor = WiomColors.bgScreen,
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(WiomSpacing.lg),
        ) {
            // Title
            Text(
                text = WiomLabels.get(if (isFirstAttempt) "pickup.verification.rejectedTitle1" else "pickup.verification.rejectedTitle2"),
                style = WiomTextStyle.chipValue,
                color = WiomColors.textPrimary,
            )
            Spacer(Modifier.height(WiomSpacing.xl))

            // Photo preview row (two placeholder boxes)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(WiomSpacing.md)) {
                listOf("Front", "Back").forEach { label ->
                    Box(modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(156.dp)
                                .clip(RoundedCornerShape(WiomRadius.cta))
                                .border(1.dp, WiomColors.stateNegative, RoundedCornerShape(WiomRadius.cta))
                                .background(WiomColors.bgNegative),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Filled.Warning, contentDescription = null, tint = WiomColors.stateNegative, modifier = Modifier.size(40.dp))
                        }
                        // Warning badge on top
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .offset(y = (-18).dp)
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(WiomColors.bgNegative),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Filled.Warning, contentDescription = null, tint = WiomColors.stateNegative, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }

            Spacer(Modifier.height(WiomSpacing.lg))

            // Rejection reason
            Text(
                text = state.rejectionReason ?: "Photo quality insufficient for device verification",
                style = WiomTextStyle.body,
                color = WiomColors.stateNegative,
            )

            Spacer(Modifier.weight(1f))

            // Info box
            val boxBg = if (isFirstAttempt) WiomColors.bgInfo else WiomColors.bgWarning
            val tagBg = if (isFirstAttempt) WiomColors.stateInfo else WiomColors.stateNegative
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(WiomSpacing.sm))
                    .background(boxBg)
                    .padding(start = WiomSpacing.md, end = WiomSpacing.md, top = WiomSpacing.lg, bottom = WiomSpacing.md),
            ) {
                Text(
                    text = WiomLabels.get(if (isFirstAttempt) "pickup.verification.attentionRequired" else "pickup.verification.pickupUnsuccessful"),
                    style = WiomTextStyle.cardIdentity,
                    color = WiomColors.textInverse,
                    modifier = Modifier
                        .clip(RoundedCornerShape(WiomRadius.card))
                        .background(tagBg)
                        .padding(horizontal = WiomSpacing.md, vertical = WiomSpacing.xs),
                )
                Spacer(Modifier.height(WiomSpacing.md))
                Row(verticalAlignment = Alignment.Top) {
                    Box(modifier = Modifier.width(WiomSpacing.xxs).height(40.dp).background(tagBg))
                    Spacer(Modifier.width(WiomSpacing.sm))
                    Text(
                        text = WiomLabels.get(if (isFirstAttempt) "pickup.verification.followInstructions" else "pickup.verification.cantUpload"),
                        style = WiomTextStyle.body,
                        color = WiomColors.textPrimary,
                    )
                }
            }

            Spacer(Modifier.height(WiomComponent.ctaHeight))

            // Buttons
            if (isFirstAttempt) {
                Button(
                    onClick = { viewModel.retryVerification() },
                    modifier = Modifier.fillMaxWidth().height(WiomComponent.ctaHeight),
                    shape = RoundedCornerShape(WiomRadius.cta),
                    colors = ButtonDefaults.buttonColors(containerColor = WiomColors.brandPrimary),
                ) {
                    Text(WiomLabels.get("pickup.verification.viewRetake"), style = WiomTextStyle.cta, color = WiomColors.textOnBrand)
                }
                Spacer(Modifier.height(WiomSpacing.md))
                TextButton(
                    onClick = { /* mock change member */ },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(WiomLabels.get("pickup.verification.changeMember"), style = WiomTextStyle.headerTitle, color = WiomColors.brandPrimary)
                }
            } else {
                TextButton(
                    onClick = { /* mock talk to wiom */ },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(WiomLabels.get("pickup.verification.talkToWiom"), style = WiomTextStyle.headerTitle, color = WiomColors.brandPrimary)
                }
            }
            Spacer(Modifier.height(WiomSpacing.md))
        }
    }
}
