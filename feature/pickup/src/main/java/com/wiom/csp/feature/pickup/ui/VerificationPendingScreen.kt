package com.wiom.csp.feature.pickup.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.wiom.csp.core.common.labels.WiomLabels
import com.wiom.csp.core.common.theme.*
import com.wiom.csp.feature.pickup.viewmodel.PickupViewModel
import kotlinx.coroutines.delay

@Composable
fun VerificationPendingScreen(
    viewModel: PickupViewModel,
    onClose: () -> Unit,
) {
    // Mock: auto-approve verification after 3s → navigate back to ticket details
    LaunchedEffect(Unit) {
        delay(3000)
        viewModel.onVerificationAutoApproved()
    }

    Scaffold(containerColor = WiomColors.bgScreen) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
        ) {
            // Header row: Close + Help
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = WiomSpacing.xs, vertical = WiomSpacing.xs),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onClose) {
                    Icon(Icons.Filled.Close, contentDescription = "Close", tint = WiomColors.textPrimary)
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

            // Body
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = WiomSpacing.lg),
            ) {
                Spacer(Modifier.height(WiomSpacing.xl))

                // Illustration placeholder
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Filled.HourglassTop,
                        contentDescription = null,
                        tint = WiomColors.stateInfo,
                        modifier = Modifier.size(120.dp),
                    )
                }

                Spacer(Modifier.height(WiomSpacing.xl))

                // Title
                Text(
                    text = WiomLabels.get("pickup.verification.pendingTitle"),
                    style = WiomTextStyle.chipValue,  // t2_24Bold
                    color = WiomColors.textPrimary,
                )

                Spacer(Modifier.height(WiomSpacing.xl))

                // Info box
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(WiomSpacing.sm))
                        .background(WiomColors.bgInfo)
                        .padding(WiomSpacing.md),
                ) {
                    // Tag pill
                    Text(
                        text = WiomLabels.get("pickup.verification.beMindful"),
                        style = WiomTextStyle.cardIdentity,
                        color = WiomColors.textInverse,
                        modifier = Modifier
                            .clip(RoundedCornerShape(WiomRadius.card))
                            .background(WiomColors.stateInfo)
                            .padding(horizontal = WiomSpacing.md, vertical = WiomSpacing.xs),
                    )
                    Spacer(Modifier.height(WiomSpacing.md))
                    // Message with left border
                    Row {
                        Box(
                            modifier = Modifier
                                .width(WiomSpacing.xxs)
                                .height(40.dp)
                                .background(WiomColors.stateInfo),
                        )
                        Spacer(Modifier.width(WiomSpacing.sm))
                        Text(
                            text = WiomLabels.get("pickup.verification.bonusWarning"),
                            style = WiomTextStyle.body,
                            color = WiomColors.textPrimary,
                        )
                    }
                }
            }

            // Footer link
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onClose() }
                    .padding(WiomSpacing.lg),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = WiomLabels.get("pickup.verification.checkOtherWork"),
                    style = WiomTextStyle.headerTitle,
                    color = WiomColors.stateInfo,
                )
            }
        }
    }
}
