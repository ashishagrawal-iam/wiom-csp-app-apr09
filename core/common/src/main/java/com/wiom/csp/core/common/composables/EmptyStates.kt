package com.wiom.csp.core.common.composables

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import com.wiom.csp.core.common.labels.WiomLabels
import com.wiom.csp.core.common.theme.WiomColors
import com.wiom.csp.core.common.theme.WiomRadius
import com.wiom.csp.core.common.theme.WiomSpacing
import com.wiom.csp.core.common.theme.WiomTextStyle

/** §2.10 — Empty States: no tasks, first time, loading shimmer, error, offline */

@Composable
fun EmptyNoTasks(modifier: Modifier = Modifier) {
    EmptyStateText(
        title = WiomLabels.get("empty.noTasks.title"),
        subtitle = WiomLabels.get("empty.noTasks.subtitle"),
        modifier = modifier,
    )
}

@Composable
fun EmptyFirstTime(modifier: Modifier = Modifier) {
    EmptyStateText(
        title = WiomLabels.get("empty.firstTime.title"),
        subtitle = WiomLabels.get("empty.firstTime.subtitle"),
        modifier = modifier,
    )
}

@Composable
fun EmptyError(onRetry: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(WiomSpacing.lg),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = WiomLabels.get("empty.error.title"),
            style = WiomTextStyle.cardIdentity,
            color = WiomColors.textPrimary,
        )
        Spacer(Modifier.height(WiomSpacing.xs))
        Text(
            text = WiomLabels.get("empty.error.subtitle"),
            style = WiomTextStyle.body,
            color = WiomColors.textSecondary,
        )
        Spacer(Modifier.height(WiomSpacing.md))
        Button(
            onClick = onRetry,
            colors = ButtonDefaults.buttonColors(
                containerColor = WiomColors.brandPrimary,
                contentColor = WiomColors.textOnBrand,
            ),
            shape = RoundedCornerShape(WiomRadius.cta),
        ) {
            Text(
                text = WiomLabels.get("empty.error.retry"),
                style = WiomTextStyle.cta,
            )
        }
    }
}

@Composable
fun ShimmerLoading(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "shimmer")
    val translateAnim by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(tween(1200), RepeatMode.Restart),
        label = "shimmer",
    )
    val shimmerBrush = Brush.linearGradient(
        colors = listOf(
            WiomColors.bgSecondary.copy(alpha = 0.3f),
            WiomColors.bgSecondary.copy(alpha = 0.7f),
            WiomColors.bgSecondary.copy(alpha = 0.3f),
        ),
        start = Offset(translateAnim - 200f, 0f),
        end = Offset(translateAnim, 0f),
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = WiomSpacing.lg),
    ) {
        repeat(3) {
            Spacer(Modifier.height(WiomSpacing.sm))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
                    .clip(RoundedCornerShape(WiomRadius.card))
                    .background(shimmerBrush),
            )
        }
    }
}

@Composable
private fun EmptyStateText(title: String, subtitle: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(WiomSpacing.lg),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = title,
            style = WiomTextStyle.cardIdentity,
            color = WiomColors.textPrimary,
        )
        Spacer(Modifier.height(WiomSpacing.xs))
        Text(
            text = subtitle,
            style = WiomTextStyle.body,
            color = WiomColors.textSecondary,
        )
    }
}
