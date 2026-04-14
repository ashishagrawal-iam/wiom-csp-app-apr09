package com.wiom.csp.feature.pickup.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.wiom.csp.core.common.labels.WiomLabels
import com.wiom.csp.core.common.theme.*
import com.wiom.csp.feature.pickup.viewmodel.PickupViewModel

@Composable
fun ScanDeviceIdScreen(
    viewModel: PickupViewModel,
    onBack: () -> Unit,
) {
    val state by viewModel.uiState.collectAsState()

    // Scan line animation
    val scanProgress = rememberInfiniteTransition(label = "scan")
    val scanLinePos by scanProgress.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = EaseInOut),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "scanLine",
    )

    // Shake animation for error
    val shakeOffset = remember { Animatable(0f) }
    LaunchedEffect(state.showScanError) {
        if (state.showScanError) {
            repeat(4) {
                shakeOffset.animateTo(20f, tween(75))
                shakeOffset.animateTo(-20f, tween(75))
            }
            shakeOffset.animateTo(0f, tween(75))
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
    ) {
        // Semi-transparent overlay (simulating HolePainter)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.6f)),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(WiomSpacing.md),
        ) {
            // Close button
            IconButton(onClick = onBack) {
                Icon(Icons.Filled.Close, contentDescription = "Close", tint = WiomColors.textInverse)
            }

            Spacer(Modifier.height(WiomSpacing.xl))

            // Info text
            if (!state.showScanError) {
                Row(
                    modifier = Modifier.padding(horizontal = WiomSpacing.sm),
                    verticalAlignment = Alignment.Top,
                ) {
                    Icon(Icons.Filled.Info, contentDescription = null, tint = WiomColors.textInverse, modifier = Modifier.size(24.dp))
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = WiomLabels.get(if (state.isScanning) "pickup.scan.verifying" else "pickup.scan.placeDevice"),
                        style = WiomTextStyle.cta,
                        color = WiomColors.textInverse,
                    )
                }
            }

            // Error shake widget
            if (state.showScanError) {
                Box(
                    modifier = Modifier
                        .offset(x = shakeOffset.value.dp)
                        .padding(bottom = 24.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(WiomColors.bgWarning)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.SentimentDissatisfied, contentDescription = null, tint = WiomColors.stateWarning)
                        Spacer(Modifier.width(12.dp))
                        Text(
                            WiomLabels.get("pickup.scan.incorrectId"),
                            style = WiomTextStyle.body,
                            color = WiomColors.textInverse,
                        )
                    }
                }
            }

            Spacer(Modifier.weight(0.4f))

            // Scan window area
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp)
                    .padding(horizontal = 32.dp),
                contentAlignment = Alignment.Center,
            ) {
                // Dotted/solid border rectangle
                val borderColor = if (state.showScanError) WiomColors.stateNegative else WiomColors.strokeSecondary
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxSize()
                        .drawBehind {
                            val pathEffect = if (state.showScanError) {
                                PathEffect.dashPathEffect(floatArrayOf(20f, 10f), 0f)
                            } else null
                            drawRoundRect(
                                color = borderColor,
                                cornerRadius = CornerRadius(12.dp.toPx()),
                                style = Stroke(width = 2.dp.toPx(), pathEffect = pathEffect),
                            )
                        },
                ) {
                    // Animated green scan line
                    if (state.isScanning) {
                        Box(
                            modifier = Modifier
                                .offset(x = (scanLinePos * (maxWidth - 3.dp).value).dp)
                                .padding(vertical = 5.dp)
                                .width(3.dp)
                                .fillMaxHeight()
                                .background(WiomColors.statePositive),
                        )
                    }
                }
            }

            Spacer(Modifier.height(WiomSpacing.xl))

            // Instruction text (after failed attempts)
            if (state.scanAttempts >= 1 && !state.isScanning && state.foundDeviceId == null) {
                Text(
                    text = WiomLabels.get("pickup.scan.ensureDevice").replace("{deviceId}", state.deviceId),
                    style = WiomTextStyle.batchCount,
                    color = WiomColors.textInverse,
                    modifier = Modifier.padding(horizontal = WiomSpacing.lg),
                )
            }

            Spacer(Modifier.weight(0.6f))

            // Bottom buttons
            if (!state.isScanning && !state.showTryAgainCta && !state.showScanFailDialog) {
                Button(
                    onClick = { viewModel.startScan() },
                    modifier = Modifier.fillMaxWidth().height(WiomComponent.ctaHeight),
                    shape = RoundedCornerShape(WiomRadius.cta),
                    colors = ButtonDefaults.buttonColors(containerColor = WiomColors.brandPrimary),
                ) {
                    Text(WiomLabels.get("pickup.scan.startScanning"), style = WiomTextStyle.cta, color = WiomColors.textOnBrand)
                }
            }

            if (state.showTryAgainCta) {
                Button(
                    onClick = {
                        viewModel.onTryAgainScan()
                        viewModel.startScan()
                    },
                    modifier = Modifier.fillMaxWidth().height(WiomComponent.ctaHeight),
                    shape = RoundedCornerShape(WiomRadius.cta),
                    colors = ButtonDefaults.buttonColors(containerColor = WiomColors.brandPrimary),
                ) {
                    Text(WiomLabels.get("pickup.scan.tryAgain"), style = WiomTextStyle.cta, color = WiomColors.textOnBrand)
                }
            }

            // Mock: Scan Success shortcut
            if (!state.isScanning && !state.showScanFailDialog) {
                Spacer(Modifier.height(WiomSpacing.sm))
                OutlinedButton(
                    onClick = { viewModel.onMockScanSuccess() },
                    modifier = Modifier.fillMaxWidth().height(WiomComponent.ctaHeight),
                    shape = RoundedCornerShape(WiomRadius.cta),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = WiomColors.textInverse),
                    border = androidx.compose.foundation.BorderStroke(1.dp, WiomColors.statePositive),
                ) {
                    Text("Mock: Scan Success", style = WiomTextStyle.cta, color = WiomColors.statePositive)
                }
            }

            Spacer(Modifier.height(WiomSpacing.lg))
        }
    }

    // Scan fail dialog
    if (state.showScanFailDialog) {
        AlertDialog(
            onDismissRequest = { },
            icon = { Icon(Icons.Filled.Warning, contentDescription = null, tint = WiomColors.stateWarning, modifier = Modifier.size(48.dp)) },
            title = { Text(WiomLabels.get("pickup.scan.failTitle"), style = WiomTextStyle.cta, color = WiomColors.textPrimary) },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.onScanAgain()
                        viewModel.startScan()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = WiomColors.brandPrimary),
                ) {
                    Text(WiomLabels.get("pickup.scan.scanAgain"), color = WiomColors.textOnBrand)
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.onNeedMoreHelp() }) {
                    Text(WiomLabels.get("pickup.scan.needMoreHelp"), color = WiomColors.brandPrimary)
                }
            },
        )
    }
}

private val EaseInOut = CubicBezierEasing(0.42f, 0f, 0.58f, 1f)
