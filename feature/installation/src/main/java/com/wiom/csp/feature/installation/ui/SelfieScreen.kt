package com.wiom.csp.feature.installation.ui

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.wiom.csp.feature.installation.viewmodel.InstallationViewModel
import java.io.File

/**
 * Step 1 of the installation flow — Selfie capture.
 *
 * UI behaviour mirrors the Flutter [TakeSelfieView]:
 * - Camera launches automatically on first entry.
 * - Captured photo fills the preview area; a "×" in the corner lets the agent retake.
 * - "Proceed to Aadhaar" CTA is enabled only when a photo is captured.
 * - Shows a loading indicator while the close-step API call is in-flight.
 *
 * Navigation and events are handled by the NavGraph; this screen exposes
 * [onBack] for the close (×) AppBar action.
 *
 * Camera setup note:
 *   The system camera is launched via [ActivityResultContracts.TakePicture].
 *   The app module must declare a [FileProvider] authority matching
 *   `"${applicationId}.provider"` in its AndroidManifest.xml and
 *   res/xml/file_paths.xml (cache-path entry for the temp files).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SelfieScreen(
    viewModel: InstallationViewModel,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // Stable temp file — recreated only on first composition.
    val selfieFile = remember {
        File(context.cacheDir, "installation_selfie_${System.currentTimeMillis()}.jpg")
            .also { it.createNewFile() }
    }
    val selfieFileUri: Uri = remember(selfieFile) {
        FileProvider.getUriForFile(
            context,
            "${context.packageName}.provider",
            selfieFile,
        )
    }

    // Track whether we have launched the camera at least once.
    val cameraLaunched = remember { mutableStateOf(false) }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture(),
    ) { success ->
        if (success) {
            viewModel.onSelfieCapture(selfieFile)
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            cameraLaunched.value = true
            cameraLauncher.launch(selfieFileUri)
        }
    }

    // Auto-launch camera on first entry — request permission if not yet granted.
    LaunchedEffect(Unit) {
        if (!cameraLaunched.value) {
            val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
            if (granted) {
                cameraLaunched.value = true
                cameraLauncher.launch(selfieFileUri)
            } else {
                permissionLauncher.launch(Manifest.permission.CAMERA)
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Installation — Step 1 of 2", fontSize = 16.sp) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.Close, contentDescription = "Cancel")
                    }
                },
                actions = {
                    TextButton(onClick = {
                        viewModel.skipStep(InstallationEvent.NavigateToAadhaar)
                    }) { Text("Skip") }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                ),
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = "You are looking like a rockstar!",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(24.dp))

            // Photo preview / placeholder
            val launchCamera = {
                val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                    PackageManager.PERMISSION_GRANTED
                if (granted) cameraLauncher.launch(selfieFileUri)
                else permissionLauncher.launch(Manifest.permission.CAMERA)
            }
            SelfieCaptureCard(
                capturedUri = uiState.selfieUri,
                onTap = { viewModel.clearSelfie(); launchCamera() },
                onRetake = { viewModel.clearSelfie(); launchCamera() },
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Proceed CTA
            val canProceed = uiState.selfieUri != null && !uiState.isSubmitting
            Button(
                onClick = { viewModel.submitSelfie(selfieFile) },
                enabled = canProceed,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                ),
                shape = RoundedCornerShape(12.dp),
            ) {
                if (uiState.isSubmitting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = Color.White,
                    )
                } else {
                    Text(
                        text = "Take Aadhaar Card Photo",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}

@Composable
private fun SelfieCaptureCard(
    capturedUri: Uri?,
    onTap: () -> Unit,
    onRetake: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(16.dp)

    Box(
        modifier = modifier
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .border(1.dp, MaterialTheme.colorScheme.outline, shape)
            .clickable(enabled = capturedUri == null, onClick = onTap),
        contentAlignment = Alignment.Center,
    ) {
        if (capturedUri != null) {
            // Show captured photo
            AsyncImage(
                model = capturedUri,
                contentDescription = "Captured selfie",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize().clip(shape),
            )
            // Retake (×) button — top-right corner
            IconButton(
                onClick = onRetake,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Retake selfie",
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
        } else {
            // Empty-state placeholder
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.Default.CameraAlt,
                    contentDescription = null,
                    modifier = Modifier.size(48.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "+ Take Selfie",
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}
