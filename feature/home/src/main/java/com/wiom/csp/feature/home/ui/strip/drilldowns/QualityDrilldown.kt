package com.wiom.csp.feature.home.ui.strip.drilldowns

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.wiom.csp.core.common.composables.ChipDrilldownSheet
import com.wiom.csp.core.common.composables.DrilldownBlock
import com.wiom.csp.core.common.composables.SectionHeader
import com.wiom.csp.core.common.composables.StateIcon
import com.wiom.csp.core.common.labels.WiomLabels
import com.wiom.csp.core.common.theme.WiomColors
import com.wiom.csp.core.common.theme.WiomRadius
import com.wiom.csp.core.common.theme.WiomSpacing
import com.wiom.csp.core.common.theme.WiomTextStyle
import com.wiom.csp.core.model.QualityData

/**
 * §B — Quality Drilldown (v1.3 amendment — visual weight hierarchy).
 *
 * Content hierarchy (§B.1):
 *   1. Header (count line)
 *   2. P15 Visibility Window Banner (if active)
 *   3. Primary Failing Metrics (max 2)
 *   4. Domain Blocks (always — II → SS → SR → CE)
 *   5. Recovery Block (if composite = RECOVERY)
 *   6. Pattern Signal (if has_persistent_issue)
 *   7. How Quality Works (always — collapsed)
 *
 * Visual weight hierarchy (§B.8): only ONE section is HIGH at a time.
 *   - P15 active: P15 = HIGH, metrics = MEDIUM, domains = LIGHT
 *   - P15 inactive: metrics = HIGH, domains = MEDIUM
 *   - COMPLIANT / RECOVERY: no section HIGH except Recovery block itself
 */
@Composable
fun QualityDrilldown(
    data: QualityData,
    onDismiss: () -> Unit,
    onEarningsClick: (() -> Unit)? = null,
) {
    // §B.5: Expansion default — domain containing top item from primaryFailingMetrics[0]
    val topMetricId = data.primaryFailingMetrics.firstOrNull()?.metricId
    val topMetricDomainId = topMetricId?.let { findDomainForMetric(it, data.domains) }
    val defaultExpanded = topMetricDomainId
        ?: data.domains.firstOrNull()?.id
        ?: ""

    val expandedDomain = remember { mutableStateOf(defaultExpanded) }
    val howItWorksExpanded = remember { mutableStateOf(false) }

    // Build set of metric IDs in primary section (for compact mode in domain blocks)
    val primaryMetricIds = data.primaryFailingMetrics.map { it.metricId }.toSet()

    // §B.8: Compute intensity levels based on drilldown state
    val p15Active = data.p15Window != null
    val primaryIntensity = when {
        p15Active -> MetricIntensity.MEDIUM
        data.compositeState == "COMPLIANT" || data.compositeState == "RECOVERY" -> MetricIntensity.LIGHT
        else -> MetricIntensity.HIGH
    }
    val domainIntensity = when {
        p15Active -> MetricIntensity.LIGHT
        data.compositeState == "COMPLIANT" || data.compositeState == "RECOVERY" -> MetricIntensity.MEDIUM
        else -> MetricIntensity.MEDIUM
    }

    // Section header colors per intensity
    val primaryHeaderColor = when (primaryIntensity) {
        MetricIntensity.HIGH -> WiomColors.textPrimary
        MetricIntensity.MEDIUM -> WiomColors.textSecondary
        MetricIntensity.LIGHT -> WiomColors.textSecondary
    }

    ChipDrilldownSheet(
        headerIcon = {
            Icon(
                imageVector = Icons.Filled.Shield,
                contentDescription = null,
                tint = WiomColors.textSecondary,
                modifier = Modifier.size(20.dp),
            )
        },
        headerLabel = WiomLabels.get("chip.quality"),
        headerState = data.stateWordHi,
        onDismiss = onDismiss,
    ) {
        // §B.2: Header count line (only when not COMPLIANT)
        if (data.compositeState != "COMPLIANT" && data.failingMetricCount > 0) {
            val countColor = when (data.compositeState) {
                "NON_COMPLIANT" -> WiomColors.stateNegative
                else -> WiomColors.stateWarning
            }
            Text(
                text = "${data.failingMetricCount} ${WiomLabels.get("quality.count_line")}",
                style = WiomTextStyle.batchCount,
                color = countColor,
            )
            Spacer(Modifier.height(WiomSpacing.sm))
        }

        // §B.2: eligible_below_floor link (COMPLIANT only)
        if (data.compositeState == "COMPLIANT" && data.eligibleBelowFloor) {
            Text(
                text = WiomLabels.get("quality.eligible_below_floor"),
                style = WiomTextStyle.bodySmall,
                color = WiomColors.brandPrimary,
                modifier = Modifier.clickable { onEarningsClick?.invoke() },
            )
            Spacer(Modifier.height(WiomSpacing.sm))
        }

        // ── §B.3: P15 Visibility Window Banner ──
        // No emoji, no count line, calm + direct copy, bg.urgent + border
        val p15 = data.p15Window
        if (p15 != null) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(WiomColors.bgUrgent, RoundedCornerShape(WiomRadius.card))
                    .border(1.dp, WiomColors.stateWarning, RoundedCornerShape(WiomRadius.card))
                    .padding(WiomSpacing.md),
            ) {
                Text(
                    text = WiomLabels.get("p15.banner.title"),
                    style = WiomTextStyle.batchCount,
                    color = WiomColors.textPrimary,
                )
                Spacer(Modifier.height(WiomSpacing.xs))
                Text(
                    text = p15.stateChange,
                    style = WiomTextStyle.body,
                    color = WiomColors.textPrimary,
                )
                Spacer(Modifier.height(WiomSpacing.xs))
                Text(
                    text = WiomLabels.get("p15.correction_active"),
                    style = WiomTextStyle.body,
                    color = WiomColors.stateWarning,
                )
                Spacer(Modifier.height(WiomSpacing.xs))
                Text(
                    text = WiomLabels.get("p15.self_correct"),
                    style = WiomTextStyle.bodySmall,
                    color = WiomColors.textHint,
                )
            }
            Spacer(Modifier.height(WiomSpacing.md))
        }

        // ── §B.4: Primary Failing Metrics Section (v1.3.2) ──
        // Shared SectionHeader + row-level accent bars. No outer container.
        if (data.failingMetricCount > 0 && data.primaryFailingMetrics.isNotEmpty()) {
            val headerIconColor = when (data.compositeState) {
                "NON_COMPLIANT" -> WiomColors.stateNegative
                else -> WiomColors.stateWarning
            }

            Spacer(Modifier.height(WiomSpacing.lg))
            SectionHeader(
                title = WiomLabels.get("quality.primary.sectionHeader"),
                titleColor = primaryHeaderColor,
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.Warning,
                        contentDescription = null,
                        tint = if (primaryIntensity == MetricIntensity.HIGH) headerIconColor else WiomColors.textSecondary,
                        modifier = Modifier.size(16.dp),
                    )
                },
            )
            Spacer(Modifier.height(WiomSpacing.xs))

            // Max 2 metric rows (Q-12)
            val maxMetrics = 2
            val renderedMetrics = data.primaryFailingMetrics.take(maxMetrics)
            renderedMetrics.forEachIndexed { index, metric ->
                if (index > 0) {
                    Spacer(Modifier.height(WiomSpacing.sm))
                }
                PrimaryMetricRow(metric = metric, intensityLevel = primaryIntensity)
            }

            // Overflow line
            val beyondRendered = (data.primaryFailingMetrics.size - maxMetrics).coerceAtLeast(0)
            val overflow = data.additionalFailingCount + beyondRendered
            if (overflow > 0) {
                Spacer(Modifier.height(WiomSpacing.sm))
                Text(
                    text = "+$overflow ${WiomLabels.get("quality.overflow")}",
                    style = WiomTextStyle.bodySmall,
                    color = WiomColors.textSecondary,
                )
            }
            Spacer(Modifier.height(WiomSpacing.lg))
        }

        // ── §B.5 umbrella: "पूरी जानकारी" section header above all 4 domain blocks ──
        val domainHeaderColor = when (domainIntensity) {
            MetricIntensity.LIGHT -> WiomColors.textSecondary
            else -> WiomColors.textPrimary
        }
        SectionHeader(
            title = WiomLabels.get("quality.domains.sectionHeader"),
            titleColor = domainHeaderColor,
        )

        // ── §B.5: Domain Blocks — FIXED ORDER: II → SS → SR → CE ──
        // v1.3.2 typography: domain headers use cardIdentity (14sp/600) + textSecondary
        // (visually subordinate to metric labels which use cardIdentity + textPrimary — domains
        // are context containers, metrics are the action layer).
        for (domain in data.domains) {
            val isInsufficient = domain.state == "INSUFFICIENT_DATA"
            val passFailText = buildPassFailText(domain.passCount, domain.evaluatedCount, domain.unavailableCount)

            DrilldownBlock(
                title = domain.name,
                titleStyle = WiomTextStyle.cardIdentity,
                titleColor = if (domainIntensity == MetricIntensity.LIGHT) {
                    WiomColors.textHint
                } else {
                    WiomColors.textSecondary
                },
                // StateIcon composable only — no literal char in trailing text
                stateIcon = if (!isInsufficient) {
                    { StateIcon(stateType = domain.state, size = 20.dp) }
                } else null,
                // Trailing text: just "passCount/evaluatedCount" — no state icon character
                trailingText = if (isInsufficient) {
                    WiomLabels.get("domain.insufficient_data")
                } else {
                    passFailText
                },
                expanded = if (isInsufficient) true else expandedDomain.value == domain.id,
                onToggle = {
                    if (!isInsufficient) {
                        expandedDomain.value = if (expandedDomain.value == domain.id) "" else domain.id
                    }
                },
            ) {
                if (isInsufficient) {
                    Text(
                        text = WiomLabels.get("quality.domain.no_data"),
                        style = WiomTextStyle.bodySmall,
                        color = WiomColors.textHint,
                    )
                    Text(
                        text = WiomLabels.get("quality.domain.no_impact"),
                        style = WiomTextStyle.bodySmall,
                        color = WiomColors.textHint,
                    )
                } else {
                    // Render both metrics per domain
                    for (metric in domain.metrics) {
                        val isInPrimary = metric.metricId in primaryMetricIds
                        val isPass = metric.metricState == "PASS"

                        MetricRow(
                            metric = metric,
                            compactMode = isInPrimary, // suppress duration_label if shown in primary
                            isPass = isPass,
                            intensityLevel = domainIntensity,
                        )
                    }

                    // Recovered metrics (v1.3: per-domain, not top-level)
                    if (domain.recoveredMetrics.isNotEmpty()) {
                        Spacer(Modifier.height(WiomSpacing.sm))
                        // Dashed-feel separator — lightweight spacer line
                        Spacer(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(WiomColors.strokeSecondary),
                        )
                        Spacer(Modifier.height(WiomSpacing.sm))
                        for (recovered in domain.recoveredMetrics) {
                            RecoveredMetricRow(metric = recovered)
                        }
                    }

                    // Asterisk footnote when unavailable_count > 0
                    if (domain.unavailableCount > 0) {
                        Text(
                            text = WiomLabels.get("quality.domain.footnote_asterisk"),
                            style = WiomTextStyle.bodySmall,
                            color = WiomColors.textHint,
                            modifier = Modifier.padding(top = WiomSpacing.xs),
                        )
                    }
                }
            }
        }

        // ── §B.6: Recovery Block (v1.3.2 — SectionHeader + plain content) ──
        val recovery = data.recovery
        if (recovery != null) {
            Spacer(Modifier.height(WiomSpacing.lg))
            SectionHeader(
                title = WiomLabels.get("quality.recovery.sectionHeader"),
                titleColor = WiomColors.stateInfo,
                leadingIcon = { StateIcon(stateType = "RECOVERY", size = 16.dp) },
            )
            Spacer(Modifier.height(WiomSpacing.xs))
            Text(
                text = WiomLabels.format(
                    "quality.recovery.metricsOk",
                    mapOf("count" to recovery.failingMetricCount),
                ),
                style = WiomTextStyle.body,
                color = if (recovery.failingMetricCount == 0) WiomColors.statePositive else WiomColors.textPrimary,
            )
            Text(
                text = WiomLabels.format(
                    "quality.recovery.windowProgress",
                    mapOf(
                        "completed" to recovery.completedWindows,
                        "total" to recovery.totalWindows,
                    ),
                ),
                style = WiomTextStyle.body,
                color = WiomColors.textPrimary,
            )
            Spacer(Modifier.height(WiomSpacing.xs))
            Text(
                text = WiomLabels.get("quality.recovery.resetWarning"),
                style = WiomTextStyle.bodySmall,
                color = WiomColors.textSecondary,
            )
        }

        // ── §B.7: Pattern Signal ──
        if (data.hasPersistentIssue) {
            Spacer(Modifier.height(WiomSpacing.md))
            PatternSignal()
        }

        // ── §B.8: How Quality Works — always present, always collapsed, always last ──
        Spacer(Modifier.height(WiomSpacing.md))
        DrilldownBlock(
            title = WiomLabels.get("quality.how_it_works.title"),
            expanded = howItWorksExpanded.value,
            onToggle = { howItWorksExpanded.value = !howItWorksExpanded.value },
        ) {
            Text(
                text = WiomLabels.get("quality.how_it_works"),
                style = WiomTextStyle.bodySmall,
                color = WiomColors.textSecondary,
            )
        }
    }
}

/** Find which domain a metric belongs to based on metric ID prefix mapping. */
private fun findDomainForMetric(metricId: String, domains: List<com.wiom.csp.core.model.QualityDomain>): String? {
    val domainIdForMetric = when (metricId) {
        "QU-M-01", "QU-M-02" -> "QUAL_DOMAIN_II"
        "QU-M-05", "QU-M-06" -> "QUAL_DOMAIN_SS"
        "QU-M-03", "QU-M-04" -> "QUAL_DOMAIN_SR"
        "QU-M-07", "QU-M-08" -> "QUAL_DOMAIN_CE"
        else -> null
    }
    return domains.firstOrNull { it.id == domainIdForMetric }?.id
}

/** Build pass/fail count string for domain header. No state icon char — StateIcon composable handles that. */
private fun buildPassFailText(passCount: Int, evaluatedCount: Int, unavailableCount: Int): String {
    if (evaluatedCount == 0 && unavailableCount > 0) return ""
    val suffix = if (unavailableCount > 0) "*" else ""
    return "$passCount/$evaluatedCount$suffix"
}
