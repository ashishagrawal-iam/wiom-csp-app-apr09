package com.wiom.csp.feature.home.ui.strip.drilldowns

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.wiom.csp.core.common.labels.WiomLabels
import com.wiom.csp.core.common.theme.WiomColors
import com.wiom.csp.core.common.theme.WiomSpacing
import com.wiom.csp.core.common.theme.WiomTextStyle
import com.wiom.csp.core.model.QualityMetric

@Composable
fun RecoveredMetricRow(metric: QualityMetric, modifier: Modifier = Modifier) {
    val labelKey = when (metric.metricId) {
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
    Row(
        modifier = modifier.fillMaxWidth().padding(vertical = WiomSpacing.xs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = WiomLabels.get(labelKey), style = WiomTextStyle.body, color = WiomColors.textSecondary)
        Spacer(Modifier.width(WiomSpacing.sm))
        Text(text = WiomLabels.get("quality.recovered.status"), style = WiomTextStyle.body, color = WiomColors.statePositive)
    }
}
