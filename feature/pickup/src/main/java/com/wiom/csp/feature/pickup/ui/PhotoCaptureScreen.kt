package com.wiom.csp.feature.pickup.ui

import android.Manifest
import android.content.Context
import android.net.Uri
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.concurrent.futures.await
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil3.compose.AsyncImage
import com.wiom.csp.core.common.labels.WiomLabels
import com.wiom.csp.core.common.theme.*
import com.wiom.csp.feature.pickup.viewmodel.PickupViewModel
import kotlinx.coroutines.launch
import timber.log.Timber
import java.io.File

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
        // Camera mode — real camera preview with capture button
        CameraCaptureMode(
            context = context,
            isFront = isFront,
            onCapture = { uri ->
                if (isFront) viewModel.onFrontPhotoCaptured(uri)
                else viewModel.onBackPhotoCaptured(uri)
            },
            onCloseRequest = { showExitDialog = true },
        )
    } else {
        // Photo review mode — show captured image
        PhotoReviewMode(
            viewModel = viewModel,
            isFront = isFront,
            capturedUri = capturedUri,
            isSubmitting = state.isSubmitting,
            onCloseRequest = { showExitDialog = true },
        )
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

@Composable
private fun CameraCaptureMode(
    context: Context,
    isFront: Boolean,
    onCapture: (Uri) -> Unit,
    onCloseRequest: () -> Unit,
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()

    // Check permission
    var hasCameraPermission by remember {
        mutableStateOf(
            context.checkSelfPermission(Manifest.permission.CAMERA) ==
                android.content.pm.PackageManager.PERMISSION_GRANTED
        )
    }

    val imageCapture = remember { ImageCapture.Builder().build() }

    val previewView = remember {
        PreviewView(context).apply {
            layoutParams = android.view.ViewGroup.LayoutParams(
                android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                android.view.ViewGroup.LayoutParams.MATCH_PARENT,
            )
            scaleType = PreviewView.ScaleType.FILL_CENTER
        }
    }

    // Bind camera
    DisposableEffect(hasCameraPermission) {
        if (!hasCameraPermission) return@DisposableEffect onDispose { }

        val job = scope.launch {
            try {
                val cameraProvider = ProcessCameraProvider.getInstance(context).await()
                val preview = Preview.Builder().build().also {
                    it.surfaceProvider = previewView.surfaceProvider
                }
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(
                    lifecycleOwner,
                    CameraSelector.DEFAULT_BACK_CAMERA,
                    preview,
                    imageCapture,
                )
            } catch (e: Exception) {
                Timber.e(e, "CameraX bind failed")
            }
        }

        onDispose {
            job.cancel()
            scope.launch {
                try {
                    val cameraProvider = ProcessCameraProvider.getInstance(context).await()
                    cameraProvider.unbindAll()
                } catch (e: Exception) {
                    Timber.e(e, "CameraX unbind failed")
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
    ) {
        // Real camera preview
        if (hasCameraPermission) {
            AndroidView(
                factory = { previewView },
                modifier = Modifier.fillMaxSize(),
            )
        }

        // Semi-transparent overlay
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.3f)),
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
            IconButton(onClick = onCloseRequest) {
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
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .border(4.dp, Color.White, CircleShape)
                        .padding(5.dp)
                        .clickable {
                            val photoFile = File(
                                context.cacheDir,
                                "pickup_${if (isFront) "front" else "back"}_${System.currentTimeMillis()}.jpg"
                            )
                            val outputOptions = ImageCapture.OutputFileOptions.Builder(photoFile).build()
                            imageCapture.takePicture(
                                outputOptions,
                                ContextCompat.getMainExecutor(context),
                                object : ImageCapture.OnImageSavedCallback {
                                    override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                                        onCapture(Uri.fromFile(photoFile))
                                    }
                                    override fun onError(exception: ImageCaptureException) {
                                        Timber.e(exception, "Photo capture failed")
                                    }
                                },
                            )
                        },
                    contentAlignment = Alignment.Center,
                ) {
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
}

@Composable
private fun PhotoReviewMode(
    viewModel: PickupViewModel,
    isFront: Boolean,
    capturedUri: Uri,
    isSubmitting: Boolean,
    onCloseRequest: () -> Unit,
) {
    Scaffold(
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(WiomSpacing.sm),
            ) {
                IconButton(onClick = onCloseRequest) {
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

            // Photo preview — actual captured image
            Box(modifier = Modifier.fillMaxWidth()) {
                AsyncImage(
                    model = capturedUri,
                    contentDescription = if (isFront) "Front photo" else "Back photo",
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(WiomRadius.cta)),
                    contentScale = ContentScale.Crop,
                )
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
                enabled = !isSubmitting,
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(color = WiomColors.textOnBrand, modifier = Modifier.size(24.dp))
                } else {
                    Text(WiomLabels.get("pickup.camera.submitPhoto"), style = WiomTextStyle.cta, color = WiomColors.textOnBrand)
                }
            }

            Spacer(Modifier.height(WiomSpacing.xl))
        }
    }
}
