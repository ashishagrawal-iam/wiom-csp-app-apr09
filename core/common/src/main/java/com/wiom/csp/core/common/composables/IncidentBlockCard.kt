package com.wiom.csp.core.common.composables

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.wiom.csp.core.common.labels.WiomLabels
import com.wiom.csp.core.common.theme.WiomColors
import com.wiom.csp.core.common.theme.WiomRadius
import com.wiom.csp.core.common.theme.WiomSpacing
import com.wiom.csp.core.common.theme.WiomTextStyle
import com.wiom.csp.core.model.IncidentBlockData

private val IncidentBg = Color(0xFFFFFDE7)        // Spec §5: tinted bg
private val IncidentAmber = Color(0xFFFFC107)      // 3dp amber top border

/**
 * §5 — Incident Block Card.
 * Distinct from task cards: 3dp amber top border, tinted bg, no left accent,
 * text-only CTA link. "Know this" not "do this."
 */
@Composable
fun IncidentBlockCard(
    incident: IncidentBlockData,
    onCtaClick: (IncidentBlockData) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = WiomSpacing.lg),
        color = IncidentBg,
        shape = RoundedCornerShape(WiomRadius.card),
        border = BorderStroke(1.dp, WiomColors.strokePrimary),
    ) {
        Column {
            // 3dp amber top border
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .background(IncidentAmber),
            )

            Column(modifier = Modifier.padding(WiomSpacing.md)) {
                // Title
                Text(
                    text = WiomLabels.get(incident.titleKey),
                    style = WiomTextStyle.cardIdentity,
                    color = WiomColors.textPrimary,
                )

                Spacer(Modifier.height(WiomSpacing.xs))

                // Affected count
                Text(
                    text = WiomLabels.format("incident.affected", mapOf("n" to incident.affectedCount)),
                    style = WiomTextStyle.body,
                    color = WiomColors.textSecondary,
                )

                // Status
                Text(
                    text = WiomLabels.get(incident.statusKey),
                    style = WiomTextStyle.bodySmall,
                    color = WiomColors.textSecondary,
                )

                Spacer(Modifier.height(WiomSpacing.sm))

                // Text-only CTA link — NOT a filled button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Spacer(Modifier.weight(1f))
                    Text(
                        text = "${WiomLabels.get(incident.ctaLabelKey)} →",
                        style = WiomTextStyle.ctaSecondary,
                        color = WiomColors.brandPrimary,
                        modifier = Modifier.clickable { onCtaClick(incident) },
                    )
                }
            }
        }
    }
}
