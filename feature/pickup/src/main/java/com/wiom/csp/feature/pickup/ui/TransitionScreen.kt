package com.wiom.csp.feature.pickup.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.unit.dp
import com.wiom.csp.core.common.labels.WiomLabels
import com.wiom.csp.core.common.theme.*
import com.wiom.csp.feature.pickup.viewmodel.PickupViewModel

@Composable
fun TransitionScreen(
    viewModel: PickupViewModel,
    onClose: () -> Unit,
) {
    val state by viewModel.uiState.collectAsState()
    val isSuccess = state.isSuccess

    // 5-second animation
    val animProgress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        animProgress.animateTo(1f, tween(5000, easing = LinearEasing))
        viewModel.onTransitionComplete()
    }

    val progress = animProgress.value

    // Circle: scale 1→2 over full duration, fade out 0→30%
    val circleScale = 1f + progress
    val circleFadeEnd = 0.3f
    val circleAlpha = if (progress < circleFadeEnd) 1f - (progress / circleFadeEnd) else 0f

    // Content: fade in 30%→100%
    val contentFadeStart = 0.3f
    val contentAlpha = if (progress > contentFadeStart) (progress - contentFadeStart) / (1f - contentFadeStart) else 0f

    val circleColor = if (isSuccess) WiomColors.statePositive else WiomColors.stateNegative

    Scaffold(
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = WiomSpacing.xs, vertical = WiomSpacing.xs),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onClose) {
                    Icon(Icons.Filled.Close, contentDescription = "Close", tint = WiomColors.textPrimary)
                }
                Text(
                    text = WiomLabels.get("pickup.verification.help"),
                    style = WiomTextStyle.headerTitle,
                    color = WiomColors.stateInfo,
                    modifier = Modifier
                        .clickable { /* mock help */ }
                        .padding(WiomSpacing.md),
                )
            }
        },
        containerColor = WiomColors.bgSurface,
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentAlignment = Alignment.Center,
        ) {
            // Background circle (animated out)
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .scale(circleScale)
                    .alpha(circleAlpha)
                    .clip(CircleShape)
                    .background(circleColor),
            )

            // Foreground content (fades in)
            Column(
                modifier = Modifier.alpha(contentAlpha),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Icon(
                    imageVector = if (isSuccess) Icons.Filled.CheckCircle else Icons.Filled.Cancel,
                    contentDescription = null,
                    tint = circleColor,
                    modifier = Modifier.size(80.dp),
                )
                Spacer(Modifier.height(WiomSpacing.xl))
                Text(
                    text = WiomLabels.get(if (isSuccess) "pickup.transition.success" else "pickup.transition.failure"),
                    style = WiomTextStyle.chipValue,
                    color = WiomColors.textPrimary,
                )
            }
        }
    }
}
