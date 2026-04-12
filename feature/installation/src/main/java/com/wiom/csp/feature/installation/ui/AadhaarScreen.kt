package com.wiom.csp.feature.installation.ui

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
 * Step 2 of the installation flow — Aadhaar card capture (front + back).
 *
 * UI behaviour mirrors the Flutter [InstallationAadharCardView]:
 * - Front card slot is shown immediately; back slot appears only after front
 *   is captured ([AnimatedVisibility]).
 * - Each slot shows a camera placeholder or the captured image; a "×" retakes.
 * - "Check Customer Status" CTA is enabled only when both photos are captured.
 * - Tapping a slot launches the system camera with the **back** lens via
 *   [ActivityResultContracts.TakePicture].
 *
 * Card aspect ratio (0.642) matches the physical Aadhaar card dimension and
 * the crop used in the Flutter implementation.
 *
 * Camera setup note: see [SelfieScreen] — same [FileProvider] requirement.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AadhaarScreen(
    viewModel: InstallationViewModel,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // Stable temp files — one per slot.
    val frontFile = remember {
        File(context.cacheDir, "installation_aadhaar_front_${System.currentTimeMillis()}.jpg")
            .also { it.createNewFile() }
    }
    val backFile = remember {
        File(context.cacheDir, "installation_aadhaar_back_${System.currentTimeMillis()}.jpg")
            .also { it.createNewFile() }
    }

    val frontFileUri: Uri = remember(frontFile) {
        FileProvider.getUriForFile(context, "${context.packageName}.provider", frontFile)
    }
    val backFileUri: Uri = remember(backFile) {
        FileProvider.getUriForFile(context, "${context.packageName}.provider", backFile)
    }

    // Tracks which slot the pending camera launch is for.
    val pendingCaptureFront = remember { mutableStateOf(true) }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture(),
    ) { success ->
        if (success) {
            if (pendingCaptureFront.value) {
                viewModel.onAadhaarFrontCapture(frontFile)
            } else {
                viewModel.onAadhaarBackCapture(backFile)
            }
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            val uri = if (pendingCaptureFront.value) frontFileUri else backFileUri
            cameraLauncher.launch(uri)
        }
    }

    fun launchCamera(front: Boolean) {
        pendingCaptureFront.value = front
        val uri = if (front) frontFileUri else backFileUri
        val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
            PackageManager.PERMISSION_GRANTED
        if (granted) cameraLauncher.launch(uri)
        else permissionLauncher.launch(Manifest.permission.CAMERA)
    }

    val hasFront = uiState.aadhaarFrontUri != null
    val hasBack = uiState.aadhaarBackUri != null
    val canSubmit = hasFront && hasBack && !uiState.isSubmitting

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Installation — Step 2 of 2", fontSize = 16.sp) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.Close, contentDescription = "Cancel")
                    }
                },
                actions = {
                    TextButton(onClick = {
                        viewModel.skipStep(InstallationEvent.NavigateToSwitchDevice)
                    }) { Text("Next") }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                ),
            )
        },
        bottomBar = {
            // CTA rendered in bottomBar so it stays pinned while content scrolls.
            Button(
                onClick = viewModel::submitAadhaar,
                enabled = canSubmit,
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(16.dp)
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
                        text = "Check Customer Status",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            val titleText = if (!hasFront || !hasBack) {
                "Ask customer for Aadhaar card and take a good photo of it"
            } else {
                "Aadhaar card photos captured successfully"
            }
            Text(
                text = titleText,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Front slot — always visible
            AadhaarCardSlot(
                label = "Aadhaar Front",
                capturedUri = uiState.aadhaarFrontUri,
                onTap = { launchCamera(front = true) },
                onRetake = { viewModel.clearAadhaarFront(); launchCamera(front = true) },
            )

            // Back slot — slides in only after front is captured
            AnimatedVisibility(
                visible = hasFront,
                enter = fadeIn() + slideInVertically(initialOffsetY = { it / 2 }),
            ) {
                Column {
                    Spacer(modifier = Modifier.height(20.dp))
                    AadhaarCardSlot(
                        label = "Aadhaar Back",
                        capturedUri = uiState.aadhaarBackUri,
                        onTap = { launchCamera(front = false) },
                        onRetake = { viewModel.clearAadhaarBack(); launchCamera(front = false) },
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

/**
 * A single Aadhaar card capture slot.
 *
 * Empty state shows a camera icon and label ("+ Take Photo").
 * Filled state shows the captured image with a "×" retake button.
 * Aspect ratio 0.642 matches the Aadhaar card dimensions (85.6 × 54 mm ≈ 1 : 0.630;
 * the Flutter implementation uses 0.642 which is close enough for card framing).
 */
@Composable
private fun AadhaarCardSlot(
    label: String,
    capturedUri: Uri?,
    onTap: () -> Unit,
    onRetake: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(16.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f / 0.642f)
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .border(1.dp, MaterialTheme.colorScheme.outline, shape)
            .clickable(enabled = capturedUri == null, onClick = onTap),
        contentAlignment = Alignment.Center,
    ) {
        if (capturedUri != null) {
            AsyncImage(
                model = capturedUri,
                contentDescription = label,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize().clip(shape),
            )
            IconButton(
                onClick = onRetake,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Retake $label",
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
        } else {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = label,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(16.dp))
                Icon(
                    imageVector = Icons.Default.CameraAlt,
                    contentDescription = null,
                    modifier = Modifier.size(40.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "+ Take Photo",
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}
