package com.wiom.csp.feature.pickup.ui

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.wiom.csp.core.common.labels.WiomLabels
import com.wiom.csp.core.common.theme.*
import com.wiom.csp.feature.pickup.viewmodel.PickupViewModel

@Composable
fun PhotoCaptureScreen(
    viewModel: PickupViewModel,
    isFront: Boolean,
    onClose: () -> Unit,
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val capturedUri = if (isFront) state.frontPhotoUri else state.backPhotoUri
    var showExitDialog by remember { mutableStateOf(false) }

    if (capturedUri == null) {
        // Camera mode
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black),
        ) {
            // Dark overlay simulating camera viewfinder
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(WiomColors.textPrimary),
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(WiomSpacing.md),
            ) {
                Spacer(Modifier.height(WiomSpacing.xl))

                // Close button
                IconButton(onClick = { showExitDialog = true }) {
                    Icon(Icons.Filled.Close, contentDescription = "Close", tint = WiomColors.textInverse)
                }

                // Instructions
                Text(
                    text = WiomLabels.get(if (isFront) "pickup.camera.frontInstruction" else "pickup.camera.backInstruction"),
                    style = WiomTextStyle.cta,
                    color = WiomColors.textInverse,
                    modifier = Modifier.padding(horizontal = WiomSpacing.sm, vertical = WiomSpacing.lg),
                )

                Spacer(Modifier.weight(1f))

                // Capture button (centered at bottom)
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    // Outer ring
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .border(4.dp, Color.White, CircleShape)
                            .padding(5.dp)
                            .clickable {
                                val uri = viewModel.generateMockPhoto(context, isFront)
                                if (isFront) viewModel.onFrontPhotoCaptured(uri)
                                else viewModel.onBackPhotoCaptured(uri)
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        // Inner white circle
                        Box(
                            modifier = Modifier
                                .size(60.dp)
                                .clip(CircleShape)
                                .background(Color.White),
                        )
                    }
                }

                Spacer(Modifier.height(WiomSpacing.xl))
            }
        }
    } else {
        // Photo review mode
        Scaffold(
            topBar = {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(WiomSpacing.sm),
                ) {
                    IconButton(onClick = { showExitDialog = true }) {
                        Icon(Icons.Filled.Close, contentDescription = "Close", tint = WiomColors.textPrimary)
                    }
                }
            },
            containerColor = WiomColors.bgSurface,
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = WiomSpacing.xl),
            ) {
                Spacer(Modifier.height(WiomSpacing.xl))

                Text(
                    WiomLabels.get("pickup.camera.isPhotoOk"),
                    style = WiomTextStyle.cta,
                    color = WiomColors.textPrimary,
                )
                Text(
                    WiomLabels.get(if (isFront) "pickup.camera.frontCheck" else "pickup.camera.backCheck"),
                    style = WiomTextStyle.body,
                    color = WiomColors.textSecondary,
                )

                Spacer(Modifier.height(WiomSpacing.xl))

                // Photo preview placeholder
                Box(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(WiomRadius.cta))
                            .background(if (isFront) WiomColors.brandSecondary else WiomColors.bgDisabled),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Filled.Photo, contentDescription = null, tint = WiomColors.textInverse, modifier = Modifier.size(48.dp))
                            Text(
                                if (isFront) "FRONT PHOTO" else "BACK PHOTO",
                                style = WiomTextStyle.cta,
                                color = WiomColors.textInverse,
                            )
                        }
                    }
                    // Cancel button top-right
                    IconButton(
                        onClick = {
                            if (isFront) viewModel.clearFrontPhoto() else viewModel.clearBackPhoto()
                        },
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(WiomSpacing.sm),
                    ) {
                        Icon(Icons.Filled.Cancel, contentDescription = "Remove", tint = WiomColors.textInverse)
                    }
                }

                Spacer(Modifier.height(WiomSpacing.xl))

                // Submit button
                Button(
                    onClick = {
                        if (isFront) viewModel.onFrontPhotoConfirmed()
                        else viewModel.onBackPhotoConfirmed()
                    },
                    modifier = Modifier.fillMaxWidth().height(WiomComponent.ctaHeight),
                    shape = RoundedCornerShape(WiomRadius.cta),
                    colors = ButtonDefaults.buttonColors(containerColor = WiomColors.brandPrimary),
                    enabled = !state.isSubmitting,
                ) {
                    if (state.isSubmitting) {
                        CircularProgressIndicator(color = WiomColors.textOnBrand, modifier = Modifier.size(24.dp))
                    } else {
                        Text(WiomLabels.get("pickup.camera.submitPhoto"), style = WiomTextStyle.cta, color = WiomColors.textOnBrand)
                    }
                }

                Spacer(Modifier.height(WiomSpacing.xl))
            }
        }
    }

    // Exit confirmation dialog
    if (showExitDialog) {
        AlertDialog(
            onDismissRequest = { showExitDialog = false },
            title = { Text(WiomLabels.get("pickup.camera.closeConfirm"), style = WiomTextStyle.cta, color = WiomColors.textPrimary) },
            text = { Text(WiomLabels.get("pickup.camera.workAgain"), style = WiomTextStyle.body, color = WiomColors.textSecondary) },
            confirmButton = {
                TextButton(onClick = { showExitDialog = false }) {
                    Text(WiomLabels.get("pickup.camera.continueWorking"), color = WiomColors.brandPrimary)
                }
            },
            dismissButton = {
                TextButton(onClick = { showExitDialog = false; onClose() }) {
                    Text(WiomLabels.get("pickup.verification.checkOtherWork"), color = WiomColors.brandPrimary)
                }
            },
        )
    }
}
