package com.wiom.csp.feature.pickup.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.wiom.csp.core.common.labels.WiomLabels
import com.wiom.csp.core.common.theme.*
import com.wiom.csp.feature.pickup.viewmodel.PickupViewModel

@Composable
fun FrontPhotoDemoScreen(
    viewModel: PickupViewModel,
    onBack: () -> Unit,
) {
    Scaffold(containerColor = WiomColors.bgSurface) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
        ) {
            // Back button
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = WiomColors.textPrimary)
            }

            // Title
            Text(
                text = WiomLabels.get("pickup.photo.frontTitle"),
                style = WiomTextStyle.cta,
                color = WiomColors.textPrimary,
                modifier = Modifier.padding(horizontal = WiomSpacing.xl),
            )

            Spacer(Modifier.height(WiomSpacing.xl))

            // Image example boxes
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = WiomSpacing.sm),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                // Correct example
                ImageExampleBox(
                    isCorrect = true,
                    label = WiomLabels.get("pickup.photo.correctFront"),
                    modifier = Modifier.weight(1f).padding(horizontal = WiomSpacing.xs),
                )
                // Wrong example
                ImageExampleBox(
                    isCorrect = false,
                    label = WiomLabels.get("pickup.photo.wrongFront"),
                    modifier = Modifier.weight(1f).padding(horizontal = WiomSpacing.xs),
                )
            }

            Spacer(Modifier.weight(1f))

            // CTA button
            Button(
                onClick = { viewModel.navigateToFrontCapture() },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = WiomSpacing.xl, vertical = WiomSpacing.lg)
                    .height(WiomComponent.ctaHeight),
                shape = RoundedCornerShape(WiomRadius.cta),
                colors = ButtonDefaults.buttonColors(containerColor = WiomColors.brandPrimary),
            ) {
                Text(WiomLabels.get("pickup.photo.takeFrontPhoto"), style = WiomTextStyle.cta, color = WiomColors.textOnBrand)
            }
        }
    }
}

@Composable
fun ImageExampleBox(
    isCorrect: Boolean,
    label: String,
    modifier: Modifier = Modifier,
) {
    val bgColor = if (isCorrect) WiomColors.bgPositive else WiomColors.bgNegative
    val borderColor = if (isCorrect) WiomColors.statePositive else WiomColors.stateNegative
    val icon = if (isCorrect) Icons.Filled.CheckCircle else Icons.Filled.Cancel

    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Box {
            // Image placeholder
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(0.75f)
                    .clip(RoundedCornerShape(WiomRadius.card))
                    .background(bgColor)
                    .border(1.dp, borderColor, RoundedCornerShape(WiomRadius.card)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Filled.Router, contentDescription = null, tint = borderColor.copy(alpha = 0.5f), modifier = Modifier.size(48.dp))
            }
            // Badge
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(WiomSpacing.sm)
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(if (isCorrect) WiomColors.statePositive else WiomColors.stateNegative),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = WiomColors.textInverse, modifier = Modifier.size(16.dp))
            }
        }
        Spacer(Modifier.height(WiomSpacing.sm))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(borderColor),
            )
            Spacer(Modifier.width(WiomSpacing.xs))
            Text(text = label, style = WiomTextStyle.bodySmall, color = WiomColors.textPrimary, maxLines = 2)
        }
    }
}
