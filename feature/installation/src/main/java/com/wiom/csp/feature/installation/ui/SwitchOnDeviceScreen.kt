package com.wiom.csp.feature.installation.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Router
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.wiom.csp.feature.installation.viewmodel.InstallationViewModel

/**
 * Step 3 of the installation flow — Switch On Device.
 *
 * UI behaviour mirrors the Flutter [SwitchOnDevice]:
 * - A 59-second countdown starts automatically when the screen opens.
 * - A device illustration (router icon) is shown while the countdown runs.
 * - While the timer is live, a [CircularProgressIndicator] + formatted countdown text
 *   and a "This might take up to 1 minute" hint are displayed.
 * - Once the countdown reaches 0 ([InstallationUiState.switchOnReady] = true), the
 *   checkbox "Device is switched on" slides into view.
 * - Ticking the checkbox immediately navigates to Confirm Customer Details (Step 4).
 *
 * The countdown is managed by [InstallationViewModel.startSwitchOnCountdown] so that
 * it survives recompositions and is only started once.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SwitchOnDeviceScreen(
    viewModel: InstallationViewModel,
    onBack: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // Kick off the countdown exactly once when the screen enters composition.
    LaunchedEffect(Unit) {
        viewModel.startSwitchOnCountdown()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Installation — Step 3 of 5", fontSize = 16.sp) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.Close, contentDescription = "Cancel")
                    }
                },
                actions = {
//                    TextButton(onClick = {
//                        viewModel.skipStep(InstallationEvent.NavigateToConfirmCustomerDetails)
//                    }) { Text("Next") }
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
                text = "Switch On Your Device",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(24.dp))

            // Device illustration — router icon in a large rounded container.
            DeviceIllustration(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Countdown area — either the spinner+timer or the "device on" checkbox.
            if (!uiState.switchOnReady) {
                SwitchOnCountdown(seconds = uiState.switchOnCountdownSeconds)
            }

            AnimatedVisibility(
                visible = uiState.switchOnReady,
                enter = fadeIn() + slideInVertically(initialOffsetY = { it / 2 }),
            ) {
                SwitchOnCheckbox(
                    onConfirmed = viewModel::onSwitchOnConfirmed,
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

// ---------------------------------------------------------------------------
// Private sub-composables
// ---------------------------------------------------------------------------

/**
 * A centred router icon inside a card — placeholder for the device illustration
 * asset used in the Flutter build.
 */
@Composable
private fun DeviceIllustration(modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(16.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .border(1.dp, MaterialTheme.colorScheme.outline, shape),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Default.Router,
                    contentDescription = null,
                    modifier = Modifier.size(56.dp),
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Connect the power cable and switch on",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/** Spinning indicator + countdown text + hint shown while the device boots. */
@Composable
private fun SwitchOnCountdown(seconds: Int) {
    val formatted = "00:%02d".format(seconds)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                strokeWidth = 2.dp,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = formatted,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
        Text(
            text = "This might take up to 1 minute",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/**
 * "Device is switched on" row with a [Checkbox].
 * Ticking the checkbox calls [onConfirmed] and immediately navigates forward.
 */
@Composable
private fun SwitchOnCheckbox(onConfirmed: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
    ) {
        Checkbox(
            checked = false,
            onCheckedChange = { if (it) onConfirmed() },
            colors = CheckboxDefaults.colors(
                uncheckedColor = MaterialTheme.colorScheme.onSurface,
            ),
        )
        Text(
            text = "Device is switched on",
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(start = 8.dp),
        )
    }
}
