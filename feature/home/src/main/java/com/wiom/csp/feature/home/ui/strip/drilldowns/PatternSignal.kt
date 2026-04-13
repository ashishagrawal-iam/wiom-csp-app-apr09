package com.wiom.csp.feature.home.ui.strip.drilldowns

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.dp
import com.wiom.csp.core.common.labels.WiomLabels
import com.wiom.csp.core.common.theme.WiomColors
import com.wiom.csp.core.common.theme.WiomTextStyle

@Composable
fun PatternSignal(modifier: Modifier = Modifier) {
    val accentColor = WiomColors.stateWarning
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(40.dp)
            .background(WiomColors.bgSurface)
            .drawBehind {
                drawLine(color = accentColor, start = Offset(0f, 0f), end = Offset(0f, size.height), strokeWidth = 0.5.dp.toPx())
            }
            .padding(horizontal = 12.dp, vertical = 10.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Text(text = WiomLabels.get("quality.pattern_signal"), style = WiomTextStyle.bodySmall, color = WiomColors.textSecondary)
    }
}
