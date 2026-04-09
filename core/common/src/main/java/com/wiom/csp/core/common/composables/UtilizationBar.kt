package com.wiom.csp.core.common.composables

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.wiom.csp.core.common.theme.WiomColors

/**
 * §8 — UtilizationBar. 8dp height, colored by load ratio.
 * Fill: positive (<70%) / warning (70-90%) / negative (>90%)
 */
@Composable
fun UtilizationBar(
    loadRatio: Float,
    modifier: Modifier = Modifier,
) {
    val fillColor = when {
        loadRatio < 0.7f -> WiomColors.statePositive
        loadRatio < 0.9f -> WiomColors.stateWarning
        else -> WiomColors.stateNegative
    }
    val clampedRatio = loadRatio.coerceIn(0f, 1f)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(8.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(WiomColors.strokePrimary),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(clampedRatio)
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(fillColor),
        )
    }
}
