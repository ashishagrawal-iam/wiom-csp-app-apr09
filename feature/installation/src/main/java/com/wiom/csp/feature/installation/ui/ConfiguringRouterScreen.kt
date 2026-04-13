package com.wiom.csp.feature.installation.ui

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import kotlinx.coroutines.delay
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.wiom.csp.core.model.installation.ConfigPhase
import com.wiom.csp.core.model.installation.RouterPhotoStep
import com.wiom.csp.feature.installation.config.RouterConfigOrchestrator
import com.wiom.csp.feature.installation.viewmodel.InstallationViewModel
import java.io.File

/**
 * Step 5b — Configuring Router.
 *
 * Two-phase screen that mirrors Flutter [NewConfig]:
 *
 * Phase 1 — Photo taking ([RouterPhotoStep] != DONE), orchestrator runs silently in background:
 *   1. Device photo   — router placement photo  (DEVICE doc type)
 *   2. Three-pin photo — plug adapter photo     (THREE_PIN, conditional on [threePinUploadEnabled])
 *   3. Wiring photo   — device + wiring photo   (WIRING doc type)
 *   A live countdown badge shows remaining orchestrator time throughout.
 *
 * Phase 2 — Orchestrator progress ([RouterPhotoStep.DONE]):
 *   Full-screen progress: spinner + phase label + countdown bar.
 *   SUCCESS → NavGraph emits [InstallationEvent.NavigateToOpticalPower].
 *   FAILED  → Retry button re-runs the orchestrator.
 *
 * Photos are fire-and-forget uploaded while the orchestrator runs.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConfiguringRouterScreen(
    viewModel: InstallationViewModel,
    onCancel: () -> Unit,
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // Start the orchestrator exactly once on screen entry.
    LaunchedEffect(Unit) {
        viewModel.launchOrchestratorIfNeeded()
    }

    // Local countdown that ticks every second so the badge always updates.
    // Synced down whenever the orchestrator fires a lower value.
    val localCountdown = remember { mutableIntStateOf(uiState.configCountdownSeconds) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1_000L)
            if (localCountdown.intValue > 0) localCountdown.intValue--
        }
    }
    LaunchedEffect(uiState.configCountdownSeconds) {
        // Orchestrator fired a new value — adopt it if it's lower than our local tick.
        if (uiState.configCountdownSeconds < localCountdown.intValue) {
            localCountdown.intValue = uiState.configCountdownSeconds
        }
    }

    // Stable temp files — one per photo slot.
    val deviceFile = remember {
        File(context.cacheDir, "router_device_${System.currentTimeMillis()}.jpg")
            .also { it.createNewFile() }
    }
    val threePinFile = remember {
        File(context.cacheDir, "router_three_pin_${System.currentTimeMillis()}.jpg")
            .also { it.createNewFile() }
    }
    val wiringFile = remember {
        File(context.cacheDir, "router_wiring_${System.currentTimeMillis()}.jpg")
            .also { it.createNewFile() }
    }

    val deviceFileUri = remember(deviceFile) {
        FileProvider.getUriForFile(context, "${context.packageName}.provider", deviceFile)
    }
    val threePinFileUri = remember(threePinFile) {
        FileProvider.getUriForFile(context, "${context.packageName}.provider", threePinFile)
    }
    val wiringFileUri = remember(wiringFile) {
        FileProvider.getUriForFile(context, "${context.packageName}.provider", wiringFile)
    }

    val pendingPhotoStep = remember { mutableStateOf(RouterPhotoStep.DEVICE) }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture(),
    ) { success ->
        if (success) {
            when (pendingPhotoStep.value) {
                RouterPhotoStep.DEVICE    -> viewModel.onDevicePhotoCapture(deviceFile)
                RouterPhotoStep.THREE_PIN -> viewModel.onThreePinPhotoCapture(threePinFile)
                RouterPhotoStep.WIRING    -> viewModel.onWiringPhotoCapture(wiringFile)
                RouterPhotoStep.DONE      -> Unit
            }
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            val uri = when (pendingPhotoStep.value) {
                RouterPhotoStep.DEVICE    -> deviceFileUri
                RouterPhotoStep.THREE_PIN -> threePinFileUri
                RouterPhotoStep.WIRING    -> wiringFileUri
                RouterPhotoStep.DONE      -> return@rememberLauncherForActivityResult
            }
            cameraLauncher.launch(uri)
        }
    }

    fun launchCamera(step: RouterPhotoStep) {
        pendingPhotoStep.value = step
        val uri = when (step) {
            RouterPhotoStep.DEVICE    -> deviceFileUri
            RouterPhotoStep.THREE_PIN -> threePinFileUri
            RouterPhotoStep.WIRING    -> wiringFileUri
            RouterPhotoStep.DONE      -> return
        }
        val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
            PackageManager.PERMISSION_GRANTED
        if (granted) cameraLauncher.launch(uri)
        else permissionLauncher.launch(Manifest.permission.CAMERA)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Configuring Router", fontSize = 16.sp) },
                navigationIcon = {
                    if (uiState.configPhase != ConfigPhase.SUCCESS) {
                        IconButton(onClick = {
                            viewModel.cancelRouterConfig()
                            onCancel()
                        }) {
                            Icon(Icons.Default.Close, contentDescription = "Cancel")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                ),
            )
        },
    ) { innerPadding ->
        AnimatedContent(
            targetState = uiState.routerPhotoStep,
            transitionSpec = { fadeIn(tween(300)) togetherWith fadeOut(tween(300)) },
            label = "router_phase",
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) { photoStep ->
            if (photoStep == RouterPhotoStep.DONE) {
                OrchestratorProgressView(
                    phase = uiState.configPhase,
                    countdown = localCountdown.intValue,
                    progressText = uiState.configProgressText,
                    onRetry = { viewModel.launchOrchestratorIfNeeded() },
                    onProceed = { viewModel.skipStep(InstallationEvent.NavigateToOpticalPower) },
                )
            } else {
                PhotoTakingPhase(
                    uiState = uiState,
                    countdown = localCountdown.intValue,
                    onLaunchCamera = ::launchCamera,
                    onConfirmDevice = viewModel::confirmDevicePhoto,
                    onConfirmThreePin = viewModel::confirmThreePinPhoto,
                    onConfirmWiring = viewModel::confirmWiringPhoto,
                    onClearDevice = viewModel::clearDevicePhoto,
                    onClearThreePin = viewModel::clearThreePinPhoto,
                    onClearWiring = viewModel::clearWiringPhoto,
                )
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Phase 1 — Photo taking
// ---------------------------------------------------------------------------

@Composable
private fun PhotoTakingPhase(
    uiState: InstallationUiState,
    countdown: Int,
    onLaunchCamera: (RouterPhotoStep) -> Unit,
    onConfirmDevice: () -> Unit,
    onConfirmThreePin: () -> Unit,
    onConfirmWiring: () -> Unit,
    onClearDevice: () -> Unit,
    onClearThreePin: () -> Unit,
    onClearWiring: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Spacer(modifier = Modifier.height(4.dp))

        CountdownBadge(seconds = countdown)

        // Device photo
        RouterPhotoCard(
            title = "Take Device Photo",
            instruction = "Place the router in the right position and take a clear photo.",
            capturedUri = uiState.devicePhotoUri,
            isActive = uiState.routerPhotoStep == RouterPhotoStep.DEVICE,
            isDone = uiState.routerPhotoStep != RouterPhotoStep.DEVICE && uiState.devicePhotoUri != null,
            onTakePhoto = { onLaunchCamera(RouterPhotoStep.DEVICE) },
            onRetake = { onClearDevice(); onLaunchCamera(RouterPhotoStep.DEVICE) },
            onConfirm = onConfirmDevice,
        )

        // Three-pin plug photo (conditional)
        if (uiState.threePinUploadEnabled) {
            AnimatedVisibility(visible = uiState.devicePhotoUri != null) {
                RouterPhotoCard(
                    title = "Take Three-Pin Plug Photo",
                    instruction = "Connect the 3-pin adapter and take a clear photo of the plug.",
                    capturedUri = uiState.threePinPhotoUri,
                    isActive = uiState.routerPhotoStep == RouterPhotoStep.THREE_PIN,
                    isDone = uiState.routerPhotoStep != RouterPhotoStep.THREE_PIN && uiState.threePinPhotoUri != null,
                    onTakePhoto = { onLaunchCamera(RouterPhotoStep.THREE_PIN) },
                    onRetake = { onClearThreePin(); onLaunchCamera(RouterPhotoStep.THREE_PIN) },
                    onConfirm = onConfirmThreePin,
                )
            }
        }

        // Wiring photo
        val showWiring = if (uiState.threePinUploadEnabled) {
            uiState.threePinPhotoUri != null
        } else {
            uiState.devicePhotoUri != null
        }
        AnimatedVisibility(visible = showWiring) {
            RouterPhotoCard(
                title = "Take Wiring Photo",
                instruction = "Ensure wiring is correct and take a photo of the connected device.",
                capturedUri = uiState.wiringPhotoUri,
                isActive = uiState.routerPhotoStep == RouterPhotoStep.WIRING,
                isDone = false, // Once confirmed, routerPhotoStep becomes DONE — card not shown
                onTakePhoto = { onLaunchCamera(RouterPhotoStep.WIRING) },
                onRetake = { onClearWiring(); onLaunchCamera(RouterPhotoStep.WIRING) },
                onConfirm = onConfirmWiring,
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun RouterPhotoCard(
    title: String,
    instruction: String,
    capturedUri: Uri?,
    isActive: Boolean,
    isDone: Boolean,
    onTakePhoto: () -> Unit,
    onRetake: () -> Unit,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(12.dp)
    val borderColor = when {
        isDone   -> MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
        isActive -> MaterialTheme.colorScheme.primary
        else     -> MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
    }
    val contentAlpha = if (isActive || isDone) 1f else 0.45f

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(if (isActive) 2.dp else 1.dp, borderColor),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (isDone) {
                    Icon(
                        Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp),
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .background(
                                color = if (isActive) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                                shape = CircleShape,
                            ),
                    )
                }
                Text(
                    text = title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = contentAlpha),
                )
            }

            if (isActive || isDone) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = instruction,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(12.dp))

                if (capturedUri != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f)
                            .clip(RoundedCornerShape(8.dp))
                            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp)),
                    ) {
                        AsyncImage(
                            model = capturedUri,
                            contentDescription = title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                        if (!isDone) {
                            IconButton(
                                onClick = onRetake,
                                modifier = Modifier.align(Alignment.TopEnd).padding(4.dp),
                            ) {
                                Icon(
                                    Icons.Default.Close,
                                    contentDescription = "Retake",
                                    tint = Color.White,
                                    modifier = Modifier
                                        .background(Color.Black.copy(alpha = 0.45f), CircleShape)
                                        .padding(4.dp),
                                )
                            }
                        }
                    }
                    if (!isDone) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TextButton(onClick = onRetake, modifier = Modifier.weight(1f)) {
                                Text("Retake")
                            }
                            Button(
                                onClick = onConfirm,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                ),
                            ) {
                                Text("Confirm", color = Color.White, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.surface)
                            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp))
                            .clickable(onClick = onTakePhoto),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                Icons.Default.CameraAlt,
                                contentDescription = null,
                                modifier = Modifier.size(36.dp),
                                tint = MaterialTheme.colorScheme.primary,
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "+ Take Photo",
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CountdownBadge(seconds: Int) {
    val minutes = seconds / 60
    val secs = seconds % 60
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(14.dp),
                strokeWidth = 2.dp,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = "Router configuring in background — %d:%02d remaining".format(minutes, secs),
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                fontWeight = FontWeight.Medium,
            )
        }
    }
}

// ---------------------------------------------------------------------------
// Phase 2 — Orchestrator progress
// ---------------------------------------------------------------------------

@Composable
private fun OrchestratorProgressView(
    phase: ConfigPhase,
    countdown: Int,
    progressText: String,
    onRetry: () -> Unit,
    onProceed: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        AnimatedContent(
            targetState = phase,
            transitionSpec = { fadeIn(tween(300)) togetherWith fadeOut(tween(300)) },
            label = "config_phase_content",
        ) { p ->
            when (p) {
                ConfigPhase.SUCCESS -> OrchestratorSuccessContent(onProceed = onProceed)
                ConfigPhase.FAILED  -> OrchestratorFailedContent(onRetry = onRetry, onProceed = onProceed)
                else -> OrchestratorInProgressContent(
                    phase = p,
                    countdown = countdown,
                    progressText = progressText,
                    onProceed = onProceed,
                )
            }
        }
    }
}

@Composable
private fun OrchestratorInProgressContent(phase: ConfigPhase, countdown: Int, progressText: String, onProceed: () -> Unit) {
    val progress by animateFloatAsState(
        targetValue = countdown.toFloat() / RouterConfigOrchestrator.BUDGET_SECONDS,
        animationSpec = tween(1_000, easing = LinearEasing),
        label = "countdown_progress",
    )
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        Box(contentAlignment = Alignment.Center) {
            CircularProgressIndicator(
                modifier = Modifier.size(80.dp),
                strokeWidth = 4.dp,
                color = MaterialTheme.colorScheme.primary,
            )
            Icon(
                Icons.Default.Wifi,
                contentDescription = null,
                modifier = Modifier.size(36.dp),
                tint = MaterialTheme.colorScheme.primary,
            )
        }
        Text(phaseLabel(phase), fontSize = 20.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        Text("${countdown}s remaining", fontSize = 15.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier.fillMaxWidth().height(6.dp),
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
        )
        if (progressText.isNotBlank()) {
            Text(progressText, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
        }
        Text(
            "Do not close the app or lock the screen.",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
            textAlign = TextAlign.Center,
        )
        Button(
            onClick = onProceed,
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
        ) {
            Text("Next", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
        }
    }
}

@Composable
private fun OrchestratorSuccessContent(onProceed: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(80.dp), tint = MaterialTheme.colorScheme.primary)
        Text("Device is Ready!", fontSize = 22.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        Text("Internet connectivity verified successfully.", fontSize = 15.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
        Button(
            onClick = onProceed,
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
        ) {
            Text("Next", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
        }
    }
}

@Composable
private fun OrchestratorFailedContent(onRetry: () -> Unit, onProceed: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("Could not verify internet", fontSize = 20.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.error)
        Text(
            "The 298 s configuration window elapsed without a successful SSH ping from the router.",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Button(
            onClick = onRetry,
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
        ) {
            Text("Retry", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
        }
        TextButton(onClick = onProceed, modifier = Modifier.fillMaxWidth()) {
            Text("Skip and proceed", fontSize = 15.sp)
        }
    }
}

private fun phaseLabel(phase: ConfigPhase): String = when (phase) {
    ConfigPhase.SCANNING_WIFI   -> "Scanning for router WiFi…"
    ConfigPhase.CONNECTING_WIFI -> "Connecting to router WiFi…"
    ConfigPhase.SSH_PING        -> "Verifying internet connection…"
    ConfigPhase.SUCCESS         -> "Device is Ready!"
    ConfigPhase.FAILED          -> "Verification failed"
    ConfigPhase.IDLE            -> "Starting…"
}
