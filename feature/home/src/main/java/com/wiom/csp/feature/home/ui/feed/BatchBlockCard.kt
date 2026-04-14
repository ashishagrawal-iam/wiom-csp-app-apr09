package com.wiom.csp.feature.home.ui.feed

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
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
 * Collapsed: title + earliest deadline + expand CTA.
 * Expanded: inline accordion, 44dp rows, max 6 visible then scroll.
 */
@Composable
fun BatchBlockCard(
    batch: BatchBlockData,
    onItemCtaClick: (BatchItemData) -> Unit,
    onCardClick: (BatchBlockData) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }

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
                // Row 1: title
                Text(
                    text = WiomLabels.format(batch.titleKey, mapOf("n" to batch.count)),
                    style = WiomTextStyle.batchCount,
                    color = WiomColors.textPrimary,
                )

                // Row 2: earliest deadline
                Text(
                    text = WiomLabels.format("batch.earliest", mapOf("time" to batch.earliestDeadline)),
                    style = WiomTextStyle.body,
                    color = WiomColors.textSecondary,
                )

                // Expanded rows
                AnimatedVisibility(visible = expanded) {
                    Column {
                        val visibleItems = batch.items.take(6)
                        for ((index, item) in visibleItems.withIndex()) {
                            if (index > 0) {
                                Divider(color = WiomColors.strokePrimary, thickness = 1.dp)
                            }
                            BatchRow(item = item, onCtaClick = onItemCtaClick)
                        }
                        if (batch.items.size > 6) {
                            Text(
                                text = WiomLabels.format("batch.moreRows", mapOf("n" to (batch.items.size - 6))),
                                style = WiomTextStyle.bodySmall,
                                color = WiomColors.textSecondary,
                                modifier = Modifier.padding(top = WiomSpacing.sm),
                            )
                        }
                    }
                }

                Spacer(Modifier.height(WiomSpacing.sm))

                // Bottom-right: text-only CTA link (same pattern as Incident card)
                Row(modifier = Modifier.fillMaxWidth()) {
                    Spacer(Modifier.weight(1f))
                    Text(
                        text = "${if (expanded) WiomLabels.get("batch.collapse") else WiomLabels.get("batch.expand")} →",
                        style = WiomTextStyle.ctaSecondary,
                        color = WiomColors.brandPrimary,
                        modifier = Modifier.clickable { expanded = !expanded },
                    )
                }
            }
        }
    }
}

@Composable
private fun BatchRow(
    item: BatchItemData,
    onCtaClick: (BatchItemData) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp)
            .padding(vertical = WiomSpacing.xs),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "#${item.id} · ${item.locality}",
                style = WiomTextStyle.batchRow,
                color = WiomColors.textPrimary,
                maxLines = 1,
            )
            Text(
                text = item.deadline,
                style = WiomTextStyle.bodySmall,
                color = WiomColors.textSecondary,
                maxLines = 1,
            )
        }
        Button(
            onClick = { onCtaClick(item) },
            modifier = Modifier.height(32.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = WiomColors.brandPrimary,
                contentColor = WiomColors.textOnBrand,
            ),
            shape = RoundedCornerShape(WiomRadius.cta),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(
                horizontal = WiomSpacing.sm,
                vertical = WiomSpacing.xxs,
            ),
        ) {
            Text(
                text = WiomLabels.get(item.ctaLabelKey),
                style = WiomTextStyle.bodySmall.copy(color = WiomColors.textOnBrand),
            )
        }
    }
}
