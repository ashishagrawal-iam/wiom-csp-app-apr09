package com.wiom.csp.feature.home.ui.strip.drilldowns

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingFlat
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.wiom.csp.core.common.composables.StateIcon
import com.wiom.csp.core.common.labels.WiomLabels
import com.wiom.csp.core.common.theme.WiomColors
import com.wiom.csp.core.common.theme.WiomSpacing
import com.wiom.csp.core.common.theme.WiomTextStyle
import com.wiom.csp.core.model.QualityMetric

/**
 * v1.3 §B.4 — Metric row with icon composables (no literal Unicode state chars).
 *
 * intensityLevel drives color token selection per §B.8 visual weight hierarchy.
 * - HIGH:   text.primary, full contrast
 * - MEDIUM: text.primary but slightly reduced weight (same as HIGH for now)
 * - LIGHT:  text.secondary for labels, text.hint for values
 */
enum class MetricIntensity { HIGH, MEDIUM, LIGHT }

@Composable
fun MetricRow(
    metric: QualityMetric,
    compactMode: Boolean = false,
    isPass: Boolean = false,
    intensityLevel: MetricIntensity = MetricIntensity.HIGH,
    modifier: Modifier = Modifier,
) {
    val label = WiomLabels.get(metricLabelKey(metric.metricId))

    // Color selection by intensity (§B.8)
    val labelColor = when {
        isPass -> WiomColors.textSecondary
        intensityLevel == MetricIntensity.LIGHT -> WiomColors.textSecondary
        else -> WiomColors.textPrimary
    }
    val valueColor = when (intensityLevel) {
        MetricIntensity.LIGHT -> WiomColors.textHint
        else -> if (isPass) WiomColors.textSecondary else WiomColors.textPrimary
    }

    Column(
        modifier = modifier.fillMaxWidth().padding(vertical = WiomSpacing.md),
    ) {
        // Line 1: label (with StateIcon prefix when PASS)
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (isPass) {
                StateIcon(stateType = "COMPLIANT", size = 16.dp)
                Spacer(Modifier.width(WiomSpacing.xs))
            }
            Text(text = label, style = WiomTextStyle.cardIdentity, color = labelColor)
        }

        if (metric.metricState == "INSUFFICIENT_DATA") {
            Text(
                text = WiomLabels.get("quality.insufficient.metric"),
                style = WiomTextStyle.bodySmall,
                color = WiomColors.textHint,
            )
            Text(
                text = WiomLabels.get("quality.insufficient.no_impact"),
                style = WiomTextStyle.bodySmall,
                color = WiomColors.textHint,
            )
            return@Column
        }

        // Line 2: value (लक्ष्य ≥threshold) + trend — no → arrow (parenthetical threshold)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "${metric.currentValue}%",
                style = WiomTextStyle.body,
                color = valueColor,
            )
            Spacer(Modifier.width(WiomSpacing.sm))
            // Parenthetical threshold: "(लक्ष्य ≥90%)"
            Text(
                text = "(${WiomLabels.get("quality.metric.thresholdPrefix")} \u2265${metric.threshold}%)",
                style = WiomTextStyle.body,
                color = WiomColors.textSecondary,
            )
            Spacer(Modifier.width(WiomSpacing.sm))
            val (trendIcon, trendColor) = when (metric.trend) {
                "IMPROVING" -> Icons.Filled.TrendingUp to WiomColors.statePositive
                "DECLINING" -> Icons.Filled.TrendingDown to WiomColors.stateWarning
                else -> Icons.Filled.TrendingFlat to WiomColors.textSecondary
            }
            Icon(
                imageVector = trendIcon,
                contentDescription = null,
                tint = trendColor,
                modifier = Modifier.size(16.dp),
            )
        }

        // Line 3: duration label (SUSTAINED / RECENT)
        if (!compactMode && !isPass && metric.durationLabel.isNotEmpty()) {
            val (durationText, durationColor) = when (metric.durationLabel) {
                "SUSTAINED" -> WiomLabels.get("quality.duration.sustained") to WiomColors.stateWarning
                "RECENT" -> WiomLabels.get("quality.duration.recent") to WiomColors.textHint
                else -> "" to WiomColors.textHint
            }
            if (durationText.isNotEmpty()) {
                Text(text = durationText, style = WiomTextStyle.bodySmall, color = durationColor)
            }
        }
    }
}

private fun metricLabelKey(metricId: String): String = when (metricId) {
    "QU-M-01" -> "quality.metric.ontime_install"
    "QU-M-02" -> "quality.metric.first7day_complaint"
    "QU-M-03" -> "quality.metric.tat_resolution"
    "QU-M-04" -> "quality.metric.unresolved_complaints"
    "QU-M-05" -> "quality.metric.uptime"
    "QU-M-06" -> "quality.metric.speed_latency"
    "QU-M-07" -> "quality.metric.service_rating"
    "QU-M-08" -> "quality.metric.complaint_ratio"
    else -> "quality.metric.unknown"
}
