package com.wiom.csp.feature.auth.ui

import android.app.Activity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.wiom.csp.core.common.permissions.PermissionFlowState
import com.wiom.csp.core.common.permissions.PermissionType
import com.wiom.csp.core.common.permissions.ui.PermissionEducationScreen
import com.wiom.csp.core.common.permissions.ui.PermissionRetryBottomSheet
import com.wiom.csp.feature.auth.viewmodel.PermissionViewModel

/**
 * Hosts the entire permission flow as an overlay on the login screen.
 *
 * Manages:
 * - System permission dialog launchers (notification, location)
 * - Settings intent launchers (battery, overlay, Xiaomi)
 * - Retry bottom sheet for non-permanent denials
 * - Full-screen education screen for permanent denials
 * - Lifecycle-aware re-checking when user returns from Settings
 */
@Composable
fun PermissionFlowHost(
    viewModel: PermissionViewModel,
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val flowState by viewModel.flowState.collectAsStateWithLifecycle()

    // Track whether we're waiting for user to return from Settings.
    var awaitingSettingsReturn by remember { mutableStateOf(false) }

    // Track the last permission string we requested (to pass to onRuntimePermissionResult).
    var lastRequestedPermission by remember { mutableStateOf<String?>(null) }

    // Standard runtime permission launcher (for notification, location).
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        val permission = lastRequestedPermission
        if (activity != null && permission != null) {
            viewModel.onRuntimePermissionResult(activity, permission, granted)
        }
    }

    // Settings intent launcher (for battery optimization, overlay, Xiaomi).
    val settingsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
    ) {
        // Result doesn't carry grant info — we re-check on resume.
        awaitingSettingsReturn = true
    }

    // Start the flow on first composition.
    LaunchedEffect(Unit) {
        viewModel.startPermissionFlow(context)
    }

    // When returning from Settings, re-check the current permission step.
    LifecycleEventEffect(event = Lifecycle.Event.ON_RESUME) {
        if (awaitingSettingsReturn) {
            awaitingSettingsReturn = false
            viewModel.onResumeFromSettings(context)
        }
    }

    // React to state changes — launch system dialogs or Settings intents.
    LaunchedEffect(flowState) {
        when (val state = flowState) {
            is PermissionFlowState.Requesting -> {
                if (viewModel.currentStepRequiresSettings()) {
                    // Battery, Overlay, Xiaomi — open Settings.
                    val intent = viewModel.buildSettingsIntent(context, state.type)
                    if (intent != null) {
                        if (state.type == PermissionType.XIAOMI_PERMISSIONS) {
                            viewModel.markXiaomiShown(context)
                        }
                        awaitingSettingsReturn = true
                        settingsLauncher.launch(intent)
                    } else {
                        // Intent didn't resolve (e.g., non-Xiaomi for Xiaomi intent) — skip.
                        viewModel.onResumeFromSettings(context)
                    }
                } else {
                    // Notification, Location — standard runtime dialog.
                    val permission = viewModel.currentRuntimePermission()
                    if (permission != null) {
                        lastRequestedPermission = permission
                        permissionLauncher.launch(permission)
                    }
                }
            }
            else -> { /* UI states handled below */ }
        }
    }

    // Show retry bottom sheet.
    if (flowState is PermissionFlowState.ShowRetrySheet) {
        val type = (flowState as PermissionFlowState.ShowRetrySheet).type
        PermissionRetryBottomSheet(
            permissionType = type,
            onRetry = { viewModel.onRetryPermission() },
            onDismiss = { viewModel.onRetryPermission() },
        )
    }

    // Show education screen (full screen overlay).
    if (flowState is PermissionFlowState.ShowEducationScreen) {
        val type = (flowState as PermissionFlowState.ShowEducationScreen).type
        PermissionEducationScreen(
            permissionType = type,
            onOpenSettings = {
                val intent = viewModel.buildSettingsIntent(context, type)
                if (intent != null) {
                    awaitingSettingsReturn = true
                    settingsLauncher.launch(intent)
                }
            },
            onBack = {
                viewModel.onResumeFromSettings(context)
            },
        )
    }
}
