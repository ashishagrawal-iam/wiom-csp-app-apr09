package com.wiom.csp.feature.pickup.ui

import android.Manifest
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.wiom.csp.core.common.labels.WiomLabels
import com.wiom.csp.core.common.theme.*
import com.wiom.csp.feature.pickup.scanner.CameraPreviewView
import com.wiom.csp.feature.pickup.scanner.DeviceIdAnalyzer
import com.wiom.csp.feature.pickup.viewmodel.PickupViewModel
import kotlinx.coroutines.delay

private const val SCAN_TIMEOUT_MS = 8000L
private val SCAN_WINDOW_HEIGHT = 70.dp

@Composable
fun ScanDeviceIdScreen(
    viewModel: PickupViewModel,
    onBack: () -> Unit,
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val screenHeight = LocalConfiguration.current.screenHeightDp.dp

    // Camera permission state
    var hasCameraPermission by remember { mutableStateOf(false) }
    var permissionDenied by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
        permissionDenied = !granted
    }

    // Request camera permission on first composition
    LaunchedEffect(Unit) {
        val granted = context.checkSelfPermission(Manifest.permission.CAMERA) ==
            android.content.pm.PackageManager.PERMISSION_GRANTED
        if (granted) {
            hasCameraPermission = true
        } else {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    // Create analyzer that calls viewModel.onScanResult on match
    val analyzer = remember(state.deviceId) {
        DeviceIdAnalyzer(
            expectedDeviceId = state.deviceId,
            onMatch = { matchedText -> viewModel.onScanResult(matchedText) },
            onDebugText = { barcodes, ocrText -> viewModel.onDebugText(barcodes, ocrText) },
        )
    }

    // Toast for testing — shows scanned device ID on match
    LaunchedEffect(state.foundDeviceId) {
        state.foundDeviceId?.let { deviceId ->
            Toast.makeText(context, "Scan match: $deviceId", Toast.LENGTH_LONG).show()
        }
    }

    // Toast on scan timeout — shows what OCR actually read
    LaunchedEffect(state.showScanError, state.showScanFailDialog) {
        if (state.showScanError) {
            val msg = buildString {
                append("No match (attempt ${state.scanAttempts})")
                append("\nBarcodes: ${state.lastDebugBarcodes.ifEmpty { "(none)" }}")
                append("\nOCR: ${state.lastDebugOcrText.take(100).ifEmpty { "(none)" }}")
            }
            Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
        }
        if (state.showScanFailDialog) {
            val msg = buildString {
                append("Scan failed (${state.scanAttempts} attempts)")
                append("\nBarcodes: ${state.lastDebugBarcodes.ifEmpty { "(none)" }}")
                append("\nOCR: ${state.lastDebugOcrText.take(100).ifEmpty { "(none)" }}")
            }
            Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
        }
    }

    // Scan timeout — if scanning for SCAN_TIMEOUT_MS with no match, trigger timeout
    LaunchedEffect(state.isScanning) {
        if (state.isScanning) {
            delay(SCAN_TIMEOUT_MS)
            if (state.isScanning && state.foundDeviceId == null) {
                viewModel.onScanTimeout()
            }
        }
    }

    // Clean up analyzer on dispose
    DisposableEffect(Unit) {
        onDispose { analyzer.close() }
    }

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

    // Top half height: screen / 2 - scanWindow / 2 (places scan window at vertical center)
    val topHalfHeight = screenHeight / 2 - SCAN_WINDOW_HEIGHT / 2

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
    ) {
        // Real camera preview (behind overlay)
        if (hasCameraPermission && state.isScanning && state.foundDeviceId == null) {
            CameraPreviewView(
                modifier = Modifier.fillMaxSize(),
                analyzer = analyzer,
                isActive = true,
            )
        }

        // Semi-transparent overlay with cutout effect
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = if (state.isScanning) 0.4f else 0.6f)),
        )

        // Main UI content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
        ) {
            // ── TOP HALF: Close button at top, info/error at bottom ──
            // Uses Arrangement.SpaceBetween like Flutter's MainAxisAlignment.spaceBetween
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(topHalfHeight)
                    .padding(horizontal = WiomSpacing.md),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                // Close button (top)
                IconButton(onClick = onBack) {
                    Icon(Icons.Filled.Close, contentDescription = "Close", tint = WiomColors.textInverse)
                }

                // Bottom of top half: info text OR error shake (just above scan window)
                Column {
                    // Info text
                    if (!state.showScanError) {
                        Row(
                            modifier = Modifier.padding(start = 20.dp, end = 16.dp, top = 20.dp, bottom = 20.dp),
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

                    // Error shake widget (positioned at bottom of top half = just above scan window)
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

                    // Permission denied message
                    if (permissionDenied && !hasCameraPermission) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(WiomRadius.card))
                                .background(WiomColors.bgWarning)
                                .padding(WiomSpacing.lg),
                        ) {
                            Column {
                                Text(
                                    WiomLabels.get("pickup.scan.cameraPermissionNeeded"),
                                    style = WiomTextStyle.body,
                                    color = WiomColors.textInverse,
                                )
                                Spacer(Modifier.height(WiomSpacing.md))
                                TextButton(onClick = {
                                    permissionLauncher.launch(Manifest.permission.CAMERA)
                                }) {
                                    Text(
                                        WiomLabels.get("pickup.scan.grantPermission"),
                                        color = WiomColors.brandPrimary,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // ── SCAN WINDOW (at vertical center of screen) ──
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(SCAN_WINDOW_HEIGHT)
                    .padding(horizontal = 32.dp),
                contentAlignment = Alignment.Center,
            ) {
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

            // ── BOTTOM HALF: instruction text, spacer, buttons ──
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = WiomSpacing.md),
            ) {
                Spacer(Modifier.height(20.dp))

                // Instruction text (after failed attempts)
                if (state.scanAttempts >= 1 && !state.isScanning && state.foundDeviceId == null) {
                    Text(
                        text = WiomLabels.get("pickup.scan.ensureDevice").replace("{deviceId}", state.deviceId),
                        style = WiomTextStyle.batchCount,
                        color = WiomColors.textInverse,
                        modifier = Modifier.padding(horizontal = WiomSpacing.sm),
                    )
                }

                Spacer(Modifier.weight(1f))

                // Start Scanning button
                if (!state.isScanning && !state.showTryAgainCta && !state.showScanFailDialog) {
                    Button(
                        onClick = { viewModel.startScan() },
                        modifier = Modifier.fillMaxWidth().height(WiomComponent.ctaHeight),
                        shape = RoundedCornerShape(WiomRadius.cta),
                        colors = ButtonDefaults.buttonColors(containerColor = WiomColors.brandPrimary),
                        enabled = hasCameraPermission,
                    ) {
                        Text(WiomLabels.get("pickup.scan.startScanning"), style = WiomTextStyle.cta, color = WiomColors.textOnBrand)
                    }
                }

                // Try Again button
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

                // Mock: Scan Success shortcut (kept for testing)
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
