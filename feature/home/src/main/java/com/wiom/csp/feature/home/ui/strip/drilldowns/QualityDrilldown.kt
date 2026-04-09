package com.wiom.csp.feature.home.ui.strip.drilldowns

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.wiom.csp.core.common.composables.ChipDrilldownSheet
import com.wiom.csp.core.common.composables.DrilldownBlock
import com.wiom.csp.core.common.composables.StateIcon
import com.wiom.csp.core.common.labels.WiomLabels
import com.wiom.csp.core.common.theme.WiomColors
import com.wiom.csp.core.common.theme.WiomSpacing
import com.wiom.csp.core.common.theme.WiomTextStyle
import com.wiom.csp.core.model.QualityData

/**
 * §7 — Quality Drilldown.
 * 4 domain blocks, fixed order II→SS→SR→CE. ONE worst expanded. P15 window. INSUFFICIENT_DATA muted.
 */
@Composable
fun QualityDrilldown(
    data: QualityData,
    onDismiss: () -> Unit,
) {
    // Find worst domain to expand by default
    val worstDomain = data.domains.firstOrNull { it.state == "NON_COMPLIANT" }
        ?: data.domains.firstOrNull { it.state == "AT_RISK" }
        ?: data.domains.firstOrNull { it.state == "RECOVERY" }
        ?: data.domains.firstOrNull()

    val expandedDomain = remember { mutableStateOf(worstDomain?.name ?: "") }

    ChipDrilldownSheet(
        headerIcon = {
            Icon(
                imageVector = Icons.Filled.Shield,
                contentDescription = null,
                tint = WiomColors.textSecondary,
                modifier = Modifier.size(20.dp),
            )
        },
        headerLabel = WiomLabels.get("chip.sla.label"),
        headerState = data.stateWordHi,
        onDismiss = onDismiss,
    ) {
        // P15 Visibility Window (§7 — MOST IMPORTANT when active)
        val p15 = data.p15Window
        if (p15 != null) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(WiomColors.bgUrgent)
                    .padding(WiomSpacing.md),
            ) {
                Text(
                    text = "⏳ Self-Correction Window",
                    style = WiomTextStyle.batchCount,
                    color = WiomColors.textPrimary,
                )
                Text(
                    text = p15.stateChange,
                    style = WiomTextStyle.body,
                    color = WiomColors.textPrimary,
                )
                Text(
                    text = "Consequences activate in: ${p15.countdownHours} hours",
                    style = WiomTextStyle.body,
                    color = WiomColors.stateWarning,
                )
                Text(
                    text = p15.messageHi,
                    style = WiomTextStyle.bodySmall,
                    color = WiomColors.textSecondary,
                )
            }
            Spacer(Modifier.height(WiomSpacing.md))
        }

        // Summary bar
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = WiomSpacing.md),
        ) {
            Text(
                text = "Bonus: ${data.bonusTier} · Eligibility: ${data.gateStatus}",
                style = WiomTextStyle.body,
                color = WiomColors.textPrimary,
            )
            Text(
                text = "Last evaluated: ${data.lastEvaluated} · Next: ${data.nextEvaluation}",
                style = WiomTextStyle.bodySmall,
                color = WiomColors.textSecondary,
            )
        }

        // Domain blocks — FIXED ORDER: II → SS → SR → CE. Never reordered.
        for (domain in data.domains) {
            val isInsufficient = domain.state == "INSUFFICIENT_DATA"

            DrilldownBlock(
                title = domain.name,
                stateIcon = if (!isInsufficient) {
                    { StateIcon(stateType = domain.state, size = 20.dp) }
                } else null,
                trailingText = if (isInsufficient) WiomLabels.get("quality.insufficient.label") else domain.stateLabelHi,
                expanded = if (isInsufficient) true else expandedDomain.value == domain.name,
                onToggle = {
                    if (!isInsufficient) {
                        expandedDomain.value = if (expandedDomain.value == domain.name) "" else domain.name
                    }
                },
            ) {
                if (isInsufficient) {
                    // INSUFFICIENT_DATA — always expanded, muted, not hidden
                    Text(
                        text = WiomLabels.get("quality.insufficient.noData"),
                        style = WiomTextStyle.bodySmall,
                        color = WiomColors.textHint,
                    )
                    Text(
                        text = WiomLabels.get("quality.insufficient.noImpact"),
                        style = WiomTextStyle.bodySmall,
                        color = WiomColors.textHint,
                    )
                } else {
                    // V1: metric
                    if (domain.metric.isNotEmpty()) {
                        Text(
                            text = domain.metric,
                            style = WiomTextStyle.body,
                            color = WiomColors.textPrimary,
                        )
                    }
                    // V2: threshold
                    if (domain.threshold.isNotEmpty()) {
                        Text(
                            text = domain.threshold,
                            style = WiomTextStyle.bodySmall,
                            color = WiomColors.textSecondary,
                        )
                    }
                    // V3: gap (only for degraded)
                    if (domain.gap.isNotEmpty()) {
                        val gapColor = when (domain.state) {
                            "NON_COMPLIANT" -> WiomColors.stateNegative
                            "AT_RISK" -> WiomColors.stateWarning
                            else -> WiomColors.textSecondary
                        }
                        Text(
                            text = domain.gap,
                            style = WiomTextStyle.bodySmall,
                            color = gapColor,
                        )
                    }
                }
            }
        }

        // Recovery progress (§7 — only if composite = RECOVERY)
        val recovery = data.recovery
        if (recovery != null) {
            Spacer(Modifier.height(WiomSpacing.sm))
            Column(modifier = Modifier.fillMaxWidth()) {
                StateIcon(stateType = "RECOVERY", size = 20.dp)
                Text(
                    text = "${recovery.completedWindows} of ${recovery.totalWindows} compliant windows completed",
                    style = WiomTextStyle.body,
                    color = WiomColors.textPrimary,
                )
                Text(
                    text = "Recovery resets if any domain degrades",
                    style = WiomTextStyle.bodySmall,
                    color = WiomColors.textSecondary,
                )
            }
        }
    }
}
