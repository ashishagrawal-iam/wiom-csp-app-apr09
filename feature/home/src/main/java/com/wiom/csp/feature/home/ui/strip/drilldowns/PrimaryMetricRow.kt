package com.wiom.csp.feature.home.ui.strip.drilldowns

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import com.wiom.csp.core.common.labels.WiomLabels
import com.wiom.csp.core.common.theme.WiomColors
import com.wiom.csp.core.common.theme.WiomSpacing
import com.wiom.csp.core.common.theme.WiomTextStyle
import com.wiom.csp.core.model.QualityMetric

/**
 * v1.3.2 §B.4 — Primary metric row with container-style layout.
 *
 * Used exclusively inside the Primary Failing Metrics section (not in domain blocks).
 *
 * Visual:
 *   ▌ Uptime                              [↓]
 *     93% → ≥95% · लंबे समय से खराब
 *
 *   - 4dp left accent bar (color by duration: SUSTAINED=warning, RECENT=hint)
 *   - Line 1: label (cardIdentity 14sp/600) + trend icon
 *   - Line 2: value → threshold · duration (all bodySmall, mixed colors)
 *
 * When intensity != HIGH (P15 active), accent bar steps down to accentDefault.
 */
@Composable
fun PrimaryMetricRow(
    metric: QualityMetric,
    intensityLevel: MetricIntensity = MetricIntensity.HIGH,
    modifier: Modifier = Modifier,
) {
    val label = WiomLabels.get(primaryMetricLabelKey(metric.metricId))

    // Accent color by duration + intensity (§B.4.D)
    val accentColor = when {
        intensityLevel != MetricIntensity.HIGH -> WiomColors.accentDefault
        metric.durationLabel == "SUSTAINED" -> WiomColors.stateWarning
        else -> WiomColors.textHint // RECENT or missing
    }

    // Label color by intensity (§B.8)
    val labelColor = when (intensityLevel) {
        MetricIntensity.HIGH -> WiomColors.textPrimary
        MetricIntensity.MEDIUM -> WiomColors.textSecondary
        MetricIntensity.LIGHT -> WiomColors.textSecondary
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min),
    ) {
        // Left accent bar (4dp, color by duration)
        Box(
            modifier = Modifier
                .width(4.dp)
                .fillMaxHeight()
                .background(accentColor),
        )
        Spacer(Modifier.width(WiomSpacing.sm))
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(vertical = WiomSpacing.sm),
        ) {
            // Line 1: label + trend icon
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = label,
                    style = WiomTextStyle.cardIdentity,
                    color = labelColor,
                    modifier = Modifier.weight(1f),
                )
                val (trendIcon, trendColor) = when (metric.trend) {
                    "IMPROVING" -> Icons.Filled.TrendingUp to WiomColors.statePositive
                    "DECLINING" -> Icons.Filled.TrendingDown to WiomColors.stateWarning
                    else -> Icons.Filled.TrendingFlat to WiomColors.textSecondary
                }
                val intensityAdjustedTrend = if (intensityLevel == MetricIntensity.HIGH) {
                    trendColor
                } else {
                    WiomColors.textSecondary
                }
                Icon(
                    imageVector = trendIcon,
                    contentDescription = null,
                    tint = intensityAdjustedTrend,
                    modifier = Modifier.size(16.dp),
                )
            }

            if (metric.metricState == "INSUFFICIENT_DATA") {
                Text(
                    text = WiomLabels.get("quality.insufficient.metric"),
                    style = WiomTextStyle.bodySmall,
                    color = WiomColors.textHint,
                )
                return@Column
            }

            // Line 2: value (लक्ष्य ≥threshold) · duration  — no → arrow (parenthetical threshold)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "${metric.currentValue}%",
                    style = WiomTextStyle.bodySmall,
                    color = WiomColors.textSecondary,
                )
                Spacer(Modifier.width(WiomSpacing.sm))
                // Parenthetical threshold: "(लक्ष्य ≥90%)"
                Text(
                    text = "(${WiomLabels.get("quality.metric.thresholdPrefix")} \u2265${metric.threshold}%)",
                    style = WiomTextStyle.bodySmall,
                    color = WiomColors.textSecondary,
                )
                if (metric.durationLabel.isNotEmpty()) {
                    Text(
                        text = "  ·  ",
                        style = WiomTextStyle.bodySmall,
                        color = WiomColors.textHint,
                    )
                    val (durationText, durationColor) = when (metric.durationLabel) {
                        "SUSTAINED" -> WiomLabels.get("quality.duration.sustained") to WiomColors.stateWarning
                        "RECENT" -> WiomLabels.get("quality.duration.recent") to WiomColors.textHint
                        else -> "" to WiomColors.textHint
                    }
                    val intensityAdjustedDuration = if (intensityLevel == MetricIntensity.HIGH) {
                        durationColor
                    } else {
                        WiomColors.textHint
                    }
                    if (durationText.isNotEmpty()) {
                        Text(
                            text = durationText,
                            style = WiomTextStyle.bodySmall,
                            color = intensityAdjustedDuration,
                        )
                    }
                }
            }
        }
    }
}

private fun primaryMetricLabelKey(metricId: String): String = when (metricId) {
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
