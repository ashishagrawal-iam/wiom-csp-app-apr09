package com.wiom.csp.feature.home.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.wiom.csp.core.common.theme.WiomColors
import com.wiom.csp.core.model.TimerState

/**
 * Pulsing animated warning dot — matches Flutter's WarningDot widget.
 * Color based on timer state: green (NORMAL), orange (URGENT), red (OVERDUE).
 * 2-second repeating animation, opacity 0.5 → 1.0 with glow.
 */
@Composable
fun WarningDot(
    timerState: TimerState,
    modifier: Modifier = Modifier,
) {
    val dotColor = when (timerState) {
        TimerState.NORMAL -> WiomColors.statePositive
        TimerState.URGENT -> WiomColors.stateWarning
        TimerState.OVERDUE -> WiomColors.stateNegative
    }

    val infiniteTransition = rememberInfiniteTransition(label = "warningDot")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.5f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2000),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "warningDotAlpha",
    )

    Box(
        modifier = modifier
            .size(10.dp)
            .shadow(
                elevation = 4.dp,
                shape = CircleShape,
                ambientColor = dotColor.copy(alpha = 0.5f),
                spotColor = dotColor.copy(alpha = 0.5f),
            )
            .background(
                color = dotColor.copy(alpha = alpha),
                shape = CircleShape,
            ),
    )
}
