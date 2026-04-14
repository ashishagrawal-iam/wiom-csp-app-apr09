package com.wiom.csp.feature.pickup.scanner

import android.view.ViewGroup
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.concurrent.futures.await
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlinx.coroutines.launch
import timber.log.Timber
import java.util.concurrent.Executors

/**
 * Composable that wraps CameraX Preview + ImageAnalysis in an AndroidView.
 * Provides a live camera feed and runs [analyzer] on each frame.
 */
@Composable
fun CameraPreviewView(
    modifier: Modifier = Modifier,
    analyzer: ImageAnalysis.Analyzer,
    isActive: Boolean = true,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()
    val analysisExecutor = remember { Executors.newSingleThreadExecutor() }

    val previewView = remember {
        PreviewView(context).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT,
            )
            scaleType = PreviewView.ScaleType.FILL_CENTER
        }
    }

    DisposableEffect(isActive) {
        if (!isActive) return@DisposableEffect onDispose { }

        val job = scope.launch {
            try {
                val cameraProvider = ProcessCameraProvider.getInstance(context).await()

                val preview = Preview.Builder().build().also {
                    it.surfaceProvider = previewView.surfaceProvider
                }

                val imageAnalysis = ImageAnalysis.Builder()
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build()
                    .also { it.setAnalyzer(analysisExecutor, analyzer) }

                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(
                    lifecycleOwner,
                    CameraSelector.DEFAULT_BACK_CAMERA,
                    preview,
                    imageAnalysis,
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

    AndroidView(
        factory = { previewView },
        modifier = modifier,
    )
}
