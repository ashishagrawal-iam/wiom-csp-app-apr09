package com.wiom.csp.feature.home.ui.feed

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.wiom.csp.core.common.labels.WiomLabels
import com.wiom.csp.core.common.theme.WiomColors
import com.wiom.csp.core.common.theme.WiomElevation
import com.wiom.csp.core.common.theme.WiomRadius
import com.wiom.csp.core.common.theme.WiomSpacing
import com.wiom.csp.core.common.theme.WiomTextStyle
import com.wiom.csp.core.model.BatchBlockData
import com.wiom.csp.core.model.BatchItemData

/**
 * §4 — Batch Block Card. Grey accent border.
 * Title + earliest deadline only. Whole card is tappable for navigation; no inline expand CTA.
 */
@Composable
fun BatchBlockCard(
    batch: BatchBlockData,
    onItemCtaClick: (BatchItemData) -> Unit,
    onCardClick: (BatchBlockData) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = WiomSpacing.lg)
            .clickable { onCardClick(batch) },
        color = WiomColors.bgSurface,
        shape = RoundedCornerShape(WiomRadius.card),
        border = BorderStroke(1.dp, WiomColors.strokePrimary),
    ) {
        Row {
            // Grey accent border
            Box(
                modifier = Modifier
                    .width(WiomElevation.accentBorderWidth)
                    .heightIn(min = 80.dp)
                    .background(WiomColors.accentDefault),
            )

            Column(modifier = Modifier.padding(WiomSpacing.md)) {
                Text(
                    text = WiomLabels.format(batch.titleKey, mapOf("n" to batch.count)),
                    style = WiomTextStyle.batchCount,
                    color = WiomColors.textPrimary,
                )
                Text(
                    text = WiomLabels.format("batch.earliest", mapOf("time" to batch.earliestDeadline)),
                    style = WiomTextStyle.body,
                    color = WiomColors.textSecondary,
                )
            }
        }
    }
}

