package com.wiom.csp.feature.pickup.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.wiom.csp.core.common.labels.WiomLabels
import com.wiom.csp.core.common.theme.*
import com.wiom.csp.feature.pickup.viewmodel.PickupViewModel

@Composable
fun BackPhotoDemoScreen(
    viewModel: PickupViewModel,
    onClose: () -> Unit,
) {
    var showExitDialog by remember { mutableStateOf(false) }

    Scaffold(containerColor = WiomColors.bgSurface) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
        ) {
            // Back button — shows confirmation dialog
            IconButton(onClick = { showExitDialog = true }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = WiomColors.textPrimary)
            }

            Text(
                text = WiomLabels.get("pickup.photo.backTitle"),
                style = WiomTextStyle.cta,
                color = WiomColors.textPrimary,
                modifier = Modifier.padding(horizontal = WiomSpacing.xl),
            )

            Spacer(Modifier.height(WiomSpacing.xl))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = WiomSpacing.sm),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                ImageExampleBox(
                    isCorrect = true,
                    label = WiomLabels.get("pickup.photo.correctBack"),
                    modifier = Modifier.weight(1f).padding(horizontal = WiomSpacing.xs),
                )
                ImageExampleBox(
                    isCorrect = false,
                    label = WiomLabels.get("pickup.photo.wrongBack"),
                    modifier = Modifier.weight(1f).padding(horizontal = WiomSpacing.xs),
                )
            }

            Spacer(Modifier.weight(1f))

            Button(
                onClick = { viewModel.navigateToBackCapture() },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = WiomSpacing.xl, vertical = WiomSpacing.lg)
                    .height(WiomComponent.ctaHeight),
                shape = RoundedCornerShape(WiomRadius.cta),
                colors = ButtonDefaults.buttonColors(containerColor = WiomColors.brandPrimary),
            ) {
                Text(WiomLabels.get("pickup.photo.takeMacPhoto"), style = WiomTextStyle.cta, color = WiomColors.textOnBrand)
            }
        }
    }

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
