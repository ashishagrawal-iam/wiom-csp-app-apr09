package com.wiom.csp.feature.installation.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.wiom.csp.core.model.installation.ConfigPhase
import com.wiom.csp.feature.installation.config.RouterConfigOrchestrator
import com.wiom.csp.feature.installation.viewmodel.InstallationViewModel

/**
 * Step 5b of the installation flow — Configuring Router (WiFi + SSH verification).
 *
 * Mirrors Flutter [NewConfiguringRouterView]:
 *  - 298 s countdown (decremented by the [RouterConfigOrchestrator]).
 *  - Phase indicator text: scanning → connecting → SSH ping → success/failed.
 *  - Progress bar driven by countdown / 298.
 *  - On [ConfigPhase.SUCCESS]: shows success state — internet verified.
 *  - On [ConfigPhase.FAILED]: shows failure state with "Retry" option.
 *
 * The orchestrator is launched exactly once via [LaunchedEffect(Unit)] →
 * [InstallationViewModel.launchOrchestratorIfNeeded].
 * On success the ViewModel emits [InstallationEvent.NavigateToHome] which is
 * collected in the NavGraph.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConfiguringRouterScreen(
    viewModel: InstallationViewModel,
    onCancel: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // Start the orchestrator exactly once on screen entry.
    LaunchedEffect(Unit) {
        viewModel.launchOrchestratorIfNeeded()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Configuring Router", fontSize = 16.sp) },
                navigationIcon = {
                    // Cancel is only available while the orchestrator is running.
                    if (uiState.configPhase != ConfigPhase.SUCCESS) {
                        IconButton(onClick = {
                            viewModel.cancelRouterConfig()
                            onCancel()
                        }) {
                            Icon(Icons.Default.Close, contentDescription = "Cancel")
                        }
                    }
                },
                actions = {
                    if (uiState.configPhase != ConfigPhase.SUCCESS) {
                        TextButton(onClick = {
                            viewModel.skipStep(InstallationEvent.NavigateToOpticalPower)
                        }) { Text("Skip") }
                    }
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
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            AnimatedContent(
                targetState = uiState.configPhase,
                transitionSpec = { fadeIn(tween(300)) togetherWith fadeOut(tween(300)) },
                label = "config_phase_content",
            ) { phase ->
                when (phase) {
                    ConfigPhase.SUCCESS -> SuccessContent()
                    ConfigPhase.FAILED  -> FailedContent(onRetry = {
                        viewModel.launchOrchestratorIfNeeded()
                    })
                    else -> ProgressContent(
                        phase = phase,
                        countdown = uiState.configCountdownSeconds,
                        progressText = uiState.configProgressText,
                    )
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Private sub-composables
// ---------------------------------------------------------------------------

/**
 * In-progress content: spinner + phase label + countdown bar + progress text.
 * Mirrors the 298 s countdown timer in Flutter [NewConfiguringRouterView].
 */
@Composable
private fun ProgressContent(
    phase: ConfigPhase,
    countdown: Int,
    progressText: String,
) {
    val progress by animateFloatAsState(
        targetValue = countdown.toFloat() / RouterConfigOrchestrator.BUDGET_SECONDS,
        animationSpec = tween(1_000, easing = LinearEasing),
        label = "countdown_progress",
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        // Router WiFi icon + spinner overlay
        Box(contentAlignment = Alignment.Center) {
            CircularProgressIndicator(
                modifier = Modifier.size(80.dp),
                strokeWidth = 4.dp,
                color = MaterialTheme.colorScheme.primary,
            )
            Icon(
                imageVector = Icons.Default.Wifi,
                contentDescription = null,
                modifier = Modifier.size(36.dp),
                tint = MaterialTheme.colorScheme.primary,
            )
        }

        Text(
            text = phaseLabel(phase),
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )

        // Countdown
        Text(
            text = "${countdown}s remaining",
            fontSize = 15.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        // Progress bar
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp),
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
        )

        // Detailed progress text from orchestrator
        if (progressText.isNotBlank()) {
            Text(
                text = progressText,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Do not close the app or lock the screen.",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
            textAlign = TextAlign.Center,
        )
    }
}

/** Shown when [ConfigPhase.SUCCESS] — internet verified. */
@Composable
private fun SuccessContent() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Icon(
            imageVector = Icons.Default.CheckCircle,
            contentDescription = "Internet verified",
            modifier = Modifier.size(80.dp),
            tint = MaterialTheme.colorScheme.primary,
        )
        Text(
            text = "Device is Ready!",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )
        Text(
            text = "Internet connectivity verified successfully.",
            fontSize = 15.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

/** Shown when [ConfigPhase.FAILED] — budget exhausted or error. */
@Composable
private fun FailedContent(onRetry: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = "Could not verify internet",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.error,
        )
        Text(
            text = "The 298 s configuration window elapsed without a successful\nSSH ping from the router.",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Button(
            onClick = onRetry,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
            ),
        ) {
            Text("Retry", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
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