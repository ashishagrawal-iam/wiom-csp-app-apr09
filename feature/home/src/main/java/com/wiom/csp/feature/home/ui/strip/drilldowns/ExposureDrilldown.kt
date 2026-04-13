package com.wiom.csp.feature.home.ui.strip.drilldowns

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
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
import com.wiom.csp.core.common.composables.StateIcon
import com.wiom.csp.core.common.composables.UtilizationBar
import com.wiom.csp.core.common.labels.WiomLabels
import com.wiom.csp.core.common.theme.WiomColors
import com.wiom.csp.core.common.theme.WiomSpacing
import com.wiom.csp.core.common.theme.WiomTextStyle
import com.wiom.csp.core.model.ExposureData
import com.wiom.csp.core.model.ZoneData

/**
 * §8 — नया काम (New Work) Drilldown — v1.2 amendment + v1.2.1 revision (LOCKED).
 *
 * Content hierarchy:
 *   1. Eligibility Block — primary signal, answers "क्या मुझे नया काम मिलेगा?"
 *   2. Utilization Block — 3-tier: headroom (action) / bar+count (context) / Layer 2 (details)
 *   3. Blocked Reason — conditional, when new work unavailable
 *   4. "और connections कैसे मिलते हैं?" — always collapsed, always last
 *
 * Key v1.2 changes from v1.1:
 *   - Header shows chip label only (no state word suffix — removed duplication with §B.3)
 *   - Headroom line added above bar as primary action answer
 *   - Bar neutralized (single color regardless of load — via UtilizationBar component)
 *   - Connection change signal inlined next to count (↑+5 / ↓-3), not a separate line
 *   - Past-tense change copy ("Limit +5 बढ़ी") — unambiguous historical framing
 *   - "और connections कैसे मिलते हैं?" uses default DrilldownBlock styling (matches Quality)
 *
 * v1.2.1 revision:
 *   - Eligibility state is server-authoritative via `eligibility` enum.
 *     "AT_CAP" is a server-returned value — client MUST NOT compute at-cap from counts.
 *     Backend work tracked in TODO_Backend_Integrations.md EX-BE-07.
 *
 * Language rules: no zone/area/cap/territory words. Connection counts, not percentages.
 * "Limit" permitted as technical loanword (parallel to "Active", "Install pending").
 * Multi-locality (§8.8) deferred to v2 — renders first zone only if multiple present.
 *
 * @param onCrossLinkToQuality Called when CSP taps "देखें क्या सुधारना है →"
 */
@Composable
fun ExposureDrilldown(
    data: ExposureData,
    onDismiss: () -> Unit,
    onCrossLinkToQuality: (() -> Unit)? = null,
) {
    // v1 — single locality only. Multi-locality (§8.8) deferred to v2.
    val zone = data.zones.firstOrNull() ?: return

    val howItWorksExpanded = remember { mutableStateOf(false) }
    val utilizationExpanded = remember { mutableStateOf(false) }

    ChipDrilldownSheet(
        headerIcon = {
            Icon(
                imageVector = Icons.Filled.LocationOn,
                contentDescription = null,
                tint = WiomColors.textSecondary,
                modifier = Modifier.size(20.dp),
            )
        },
        headerLabel = WiomLabels.get("exposure.header.label"),
        // v1.2 §B.1: state word removed from header. Eligibility block owns state communication.
        headerState = "",
        onDismiss = onDismiss,
    ) {
        // ── §B.3 Eligibility Block ──
        EligibilityBlock(zone = zone, onCrossLinkToQuality = onCrossLinkToQuality)
        Spacer(Modifier.height(WiomSpacing.md))

        // ── §B.4 Utilization Block (3-tier hierarchy) ──
        UtilizationBlock(
            zone = zone,
            expanded = utilizationExpanded.value,
            onToggle = { utilizationExpanded.value = !utilizationExpanded.value },
        )

        // ── §B.5 Blocked Reason Block (conditional) ──
        // Only when we have a cap_reason AND it's not already covered by §B.3 (QUALITY_GATE).
        val reason = zone.capReason
        if (reason != null && reason != "QUALITY_GATE" && reason != "CAPACITY_SPLIT") {
            Spacer(Modifier.height(WiomSpacing.md))
            BlockedReasonBlock(capReason = reason)
        }

        Spacer(Modifier.height(WiomSpacing.lg))

        // ── §B.7 "और connections कैसे मिलते हैं?" — always collapsed, always last ──
        // v1.2: uses default DrilldownBlock styling (no custom titleStyle/titleColor override)
        // for consistency with Quality drilldown's "How Quality Works" section.
        DrilldownBlock(
            title = WiomLabels.get("exposure.howItWorks.title"),
            expanded = howItWorksExpanded.value,
            onToggle = { howItWorksExpanded.value = !howItWorksExpanded.value },
        ) {
            Text(
                text = WiomLabels.get("exposure.howItWorks.body"),
                style = WiomTextStyle.body,
                color = WiomColors.textPrimary,
            )
            Spacer(Modifier.height(WiomSpacing.sm))
            if (onCrossLinkToQuality != null) {
                Text(
                    text = WiomLabels.get("exposure.howItWorks.qualityLink"),
                    style = WiomTextStyle.body,
                    color = WiomColors.brandPrimary,
                    modifier = Modifier.clickable { onCrossLinkToQuality() },
                )
            }
        }
    }
}

// ── §B.3 Eligibility Block ──

/**
 * v1.2.1: eligibility state driven by server-returned enum.
 * Client MUST NOT compute AT_CAP from activeCount + pendingCount >= maxConnections.
 * That computation belongs server-side. See TODO_Backend_Integrations.md EX-BE-07.
 *
 * Until backend ships the AT_CAP enum value, the client will never render the at-cap
 * branch — all AUTHORIZED CSPs will see the positive block regardless of load. This
 * is the correct interim behavior: trust the server signal, don't second-guess it.
 */
@Composable
private fun EligibilityBlock(
    zone: ZoneData,
    onCrossLinkToQuality: (() -> Unit)?,
) {
    when (zone.eligibility) {
        "AUTHORIZED" -> {
            // Positive — new work available
            Row(verticalAlignment = Alignment.CenterVertically) {
                StateIcon(stateType = "COMPLIANT", size = 20.dp)
                Spacer(Modifier.width(WiomSpacing.sm))
                Text(
                    text = WiomLabels.get("exposure.eligibility.available"),
                    style = WiomTextStyle.batchCount,
                    color = WiomColors.statePositive,
                )
            }
        }

        "AT_CAP" -> {
            // v1.2.1: eligible but at/over capacity (server-computed)
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    StateIcon(stateType = "NON_COMPLIANT", size = 20.dp)
                    Spacer(Modifier.width(WiomSpacing.sm))
                    Text(
                        text = WiomLabels.get("exposure.eligibility.atCap.primary"),
                        style = WiomTextStyle.batchCount,
                        color = WiomColors.stateNegative,
                    )
                }
                Spacer(Modifier.height(WiomSpacing.xs))
                Text(
                    text = WiomLabels.format(
                        "exposure.eligibility.atCap.count",
                        mapOf("max" to zone.maxConnections),
                    ),
                    style = WiomTextStyle.body,
                    color = WiomColors.textSecondary,
                )
                if (onCrossLinkToQuality != null) {
                    Spacer(Modifier.height(WiomSpacing.xs))
                    Text(
                        text = WiomLabels.get("exposure.crossLink.quality"),
                        style = WiomTextStyle.body,
                        color = WiomColors.brandPrimary,
                        modifier = Modifier.clickable { onCrossLinkToQuality() },
                    )
                }
            }
        }

        "SUSPENDED" -> {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    StateIcon(stateType = "NON_COMPLIANT", size = 20.dp)
                    Spacer(Modifier.width(WiomSpacing.sm))
                    Text(
                        text = WiomLabels.get("exposure.eligibility.suspended.primary"),
                        style = WiomTextStyle.batchCount,
                        color = WiomColors.stateNegative,
                    )
                }
                Spacer(Modifier.height(WiomSpacing.xs))
                Text(
                    text = WiomLabels.get("exposure.eligibility.suspended.reason"),
                    style = WiomTextStyle.body,
                    color = WiomColors.textSecondary,
                )
                if (onCrossLinkToQuality != null) {
                    Spacer(Modifier.height(WiomSpacing.xs))
                    Text(
                        text = WiomLabels.get("exposure.crossLink.quality"),
                        style = WiomTextStyle.body,
                        color = WiomColors.brandPrimary,
                        modifier = Modifier.clickable { onCrossLinkToQuality() },
                    )
                }
            }
        }

        "REVOKED" -> {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    StateIcon(stateType = "NON_COMPLIANT", size = 20.dp)
                    Spacer(Modifier.width(WiomSpacing.sm))
                    Text(
                        text = WiomLabels.get("exposure.eligibility.revoked.primary"),
                        style = WiomTextStyle.batchCount,
                        color = WiomColors.stateNegative,
                    )
                }
                Spacer(Modifier.height(WiomSpacing.xs))
                // Plain text — support infra not built yet. See TODO_V2_Features.md W-V2-01 pattern.
                Text(
                    text = WiomLabels.get("exposure.eligibility.revoked.support"),
                    style = WiomTextStyle.body,
                    color = WiomColors.brandPrimary,
                )
            }
        }

        else -> {
            // Fallback — new CSP / no data
            Text(
                text = WiomLabels.get("exposure.edge.newCsp"),
                style = WiomTextStyle.body,
                color = WiomColors.textSecondary,
            )
        }
    }
}

// ── §B.4 Utilization Block — 3-tier hierarchy ──

/**
 * v1.2 §B.4 three-tier layout:
 *   1. Headroom line (ACTION layer) — primary answer to "how many can I take?"
 *   2. Bar + count + inline change marker (CONTEXT layer)
 *   3. Layer 2 expanded details including full change copy
 */
@Composable
private fun UtilizationBlock(
    zone: ZoneData,
    expanded: Boolean,
    onToggle: () -> Unit,
) {
    val occupied = zone.activeCount + zone.pendingCount
    val headroom = (zone.maxConnections - occupied).coerceAtLeast(0)
    val loadRatio = if (zone.maxConnections > 0) {
        occupied.toFloat() / zone.maxConnections.toFloat()
    } else {
        0f
    }
    val showHeadroomLine = zone.maxConnections > 0

    Column(modifier = Modifier.clickable { onToggle() }) {
        // ── Layer 1a: Headroom line (§B.4.2) ──
        if (showHeadroomLine) {
            val headroomText = if (headroom > 0) {
                WiomLabels.format(
                    "exposure.utilization.headroom",
                    mapOf("count" to headroom),
                )
            } else {
                WiomLabels.get("exposure.utilization.headroomZero")
            }
            Text(
                text = headroomText,
                style = WiomTextStyle.batchCount,
                color = WiomColors.textPrimary,
            )
            Spacer(Modifier.height(WiomSpacing.sm))
        }

        // ── Layer 1b: Bar + count ──
        Row(verticalAlignment = Alignment.CenterVertically) {
            UtilizationBar(
                loadRatio = loadRatio,
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(WiomSpacing.sm))
            Text(
                text = "${zone.activeCount} / ${zone.maxConnections}",
                style = WiomTextStyle.body,
                color = WiomColors.textSecondary,
            )
        }

        // ── Layer 1c: Caption line — change signal (always visible when direction != UNCHANGED) ──
        // Self-explaining past-tense line: icon + action + reason
        // "↑ Limit +5 बढ़ी — अच्छी quality से"
        if (zone.connectionChangeDirection != "UNCHANGED" && zone.connectionChangeCount > 0) {
            Spacer(Modifier.height(WiomSpacing.xs))
            Row(verticalAlignment = Alignment.CenterVertically) {
                val (iconVec, captionColor) = when (zone.connectionChangeDirection) {
                    "EXPANDED" -> Icons.Filled.TrendingUp to WiomColors.statePositive
                    "CONTRACTED" -> Icons.Filled.TrendingDown to WiomColors.stateWarning
                    else -> Icons.Filled.TrendingUp to WiomColors.textSecondary
                }
                Icon(
                    imageVector = iconVec,
                    contentDescription = null,
                    tint = captionColor,
                    modifier = Modifier.size(14.dp),
                )
                Spacer(Modifier.width(WiomSpacing.xs))
                val captionKey = when (zone.connectionChangeDirection) {
                    "EXPANDED" -> "exposure.change.expanded"
                    "CONTRACTED" -> "exposure.change.contracted"
                    else -> "exposure.change.expanded"
                }
                Text(
                    text = WiomLabels.format(
                        captionKey,
                        mapOf("count" to zone.connectionChangeCount),
                    ),
                    style = WiomTextStyle.bodySmall,
                    color = captionColor,
                )
            }
        }

        // ── Layer 2: expanded details (§B.4.5) ──
        if (expanded) {
            Spacer(Modifier.height(WiomSpacing.sm))
            Text(
                text = WiomLabels.format(
                    "exposure.utilization.activePending",
                    mapOf("active" to zone.activeCount, "pending" to zone.pendingCount),
                ),
                style = WiomTextStyle.body,
                color = WiomColors.textPrimary,
            )
            Text(
                text = WiomLabels.format(
                    "exposure.utilization.floor",
                    mapOf("floor" to zone.floorConnections),
                ),
                style = WiomTextStyle.bodySmall,
                color = WiomColors.textSecondary,
            )
            if (zone.calibratedDate.isNotEmpty()) {
                Text(
                    text = WiomLabels.format(
                        "exposure.utilization.calibrated",
                        mapOf("date" to zone.calibratedDate),
                    ),
                    style = WiomTextStyle.bodySmall,
                    color = WiomColors.textHint,
                )
            }
            Text(
                text = WiomLabels.get("exposure.utilization.pendingNote"),
                style = WiomTextStyle.bodySmall,
                color = WiomColors.textHint,
            )
            // Note: change signal copy now lives on Layer 1 (caption below bar).
            // Layer 2 no longer duplicates it.
        }
    }
}

// ── §B.5 Blocked Reason Block ──

@Composable
private fun BlockedReasonBlock(capReason: String) {
    val reasonKey = when (capReason) {
        "DEMAND_LOW" -> "exposure.reason.demand_low"
        "INFRASTRUCTURE_LIMIT" -> "exposure.reason.infrastructure_limit"
        "WIOM_HOLD" -> "exposure.reason.wiom_hold"
        // CAPACITY_SPLIT never surfaces — treated as DEMAND_LOW per §8.5 (E-05 invariant)
        "CAPACITY_SPLIT" -> "exposure.reason.demand_low"
        else -> "exposure.reason.demand_low"
    }
    Text(
        text = WiomLabels.get(reasonKey),
        style = WiomTextStyle.body,
        color = WiomColors.textSecondary,
    )
}
