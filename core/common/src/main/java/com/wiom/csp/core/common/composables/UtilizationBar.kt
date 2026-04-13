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
 * §8 — UtilizationBar. Pure positional indicator, branded fill.
 *
 * v1.2 (locked): 6dp height, single fill color regardless of load ratio.
 * Alert signaling belongs in the eligibility block, not the bar.
 * The bar is a visual anchor for position context only.
 *
 * Post-v1.2 tweak: fill uses brandPrimary (Wiom pink) instead of neutral gray.
 * Brand pink is non-state-colored so it doesn't conflict with the eligibility
 * block's alert signal, while remaining clearly visible and branded.
 *
 * Previously: 8dp height with threshold-based coloring (positive/warning/negative)
 * — removed in v1.2 because colored thresholds created alert signals that
 * contradicted the eligibility block.
 */
@Composable
fun UtilizationBar(
    loadRatio: Float,
    modifier: Modifier = Modifier,
) {
    val clampedRatio = loadRatio.coerceIn(0f, 1f)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(6.dp)
            .clip(RoundedCornerShape(3.dp))
            .background(WiomColors.strokePrimary),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(clampedRatio)
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(WiomColors.brandPrimary),
        )
    }
}
