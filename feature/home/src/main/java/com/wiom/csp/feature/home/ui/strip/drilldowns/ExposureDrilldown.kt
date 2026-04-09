package com.wiom.csp.feature.home.ui.strip.drilldowns

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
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
import com.wiom.csp.core.common.composables.UtilizationBar
import com.wiom.csp.core.common.labels.WiomLabels
import com.wiom.csp.core.common.theme.WiomColors
import com.wiom.csp.core.common.theme.WiomSpacing
import com.wiom.csp.core.common.theme.WiomTextStyle
import com.wiom.csp.core.model.ExposureData

/**
 * §8 — काम की स्थिति Drilldown.
 * Zone block with UtilizationBar. "How cap works" Layer 3.
 */
@Composable
fun ExposureDrilldown(
    data: ExposureData,
    onDismiss: () -> Unit,
) {
    // Single zone = always expanded. Multi-zone = worst expanded.
    val firstZone = data.zones.firstOrNull()?.name ?: ""
    val expandedZone = remember { mutableStateOf(firstZone) }
    val howCapExpanded = remember { mutableStateOf(false) }

    ChipDrilldownSheet(
        headerIcon = {
            Icon(
                imageVector = Icons.Filled.LocationOn,
                contentDescription = null,
                tint = WiomColors.textSecondary,
                modifier = Modifier.size(20.dp),
            )
        },
        headerLabel = WiomLabels.get("chip.exposure.label"),
        headerState = data.stateWordHi,
        onDismiss = onDismiss,
    ) {
        for (zone in data.zones) {
            val eligibilityState = when (zone.eligibility) {
                "AUTHORIZED" -> "COMPLIANT"
                "SUSPENDED" -> "AT_RISK"
                "REVOKED" -> "NON_COMPLIANT"
                else -> "COMPLIANT"
            }

            DrilldownBlock(
                title = zone.name,
                stateIcon = { StateIcon(stateType = eligibilityState, size = 20.dp) },
                trailingText = zone.eligibilityLabelHi,
                expanded = expandedZone.value == zone.name,
                onToggle = {
                    expandedZone.value = if (expandedZone.value == zone.name) "" else zone.name
                },
            ) {
                // Bar + state label
                UtilizationBar(
                    loadRatio = zone.loadRatio,
                    modifier = Modifier.padding(vertical = WiomSpacing.xs),
                )
                Text(
                    text = zone.capacityLabel,
                    style = WiomTextStyle.body,
                    color = when {
                        zone.loadRatio < 0.7f -> WiomColors.textPrimary
                        zone.loadRatio < 0.9f -> WiomColors.stateWarning
                        else -> WiomColors.stateNegative
                    },
                )

                Spacer(Modifier.height(WiomSpacing.sm))

                // Layer 2 detail
                Text(
                    text = "Active: ${zone.activeCount} · Pending: ${zone.pendingCount} · Cap: ${zone.cap}",
                    style = WiomTextStyle.body,
                    color = WiomColors.textPrimary,
                )
                val capChange = zone.capChange
                if (!capChange.isNullOrEmpty()) {
                    val changeColor = if (capChange.startsWith("↑")) {
                        WiomColors.statePositive
                    } else {
                        WiomColors.stateWarning
                    }
                    Text(
                        text = capChange,
                        style = WiomTextStyle.bodySmall,
                        color = changeColor,
                    )
                }
                Text(
                    text = "Cap floor: ${zone.capFloor}",
                    style = WiomTextStyle.bodySmall,
                    color = WiomColors.textSecondary,
                )
                Text(
                    text = "Calibrated: ${zone.calibratedDate}",
                    style = WiomTextStyle.bodySmall,
                    color = WiomColors.textSecondary,
                )
                if (zone.classification.isNotEmpty()) {
                    Text(
                        text = "${zone.classification} (routing classification, not rating)",
                        style = WiomTextStyle.bodySmall,
                        color = WiomColors.textSecondary,
                    )
                }
                Text(
                    text = "Pending installs count toward capacity.",
                    style = WiomTextStyle.bodySmall,
                    color = WiomColors.textHint,
                )
            }
        }

        // "How cap works" — Layer 3, always collapsed
        Spacer(Modifier.height(WiomSpacing.md))
        DrilldownBlock(
            title = WiomLabels.get("exposure.howCapWorks"),
            expanded = howCapExpanded.value,
            onToggle = { howCapExpanded.value = !howCapExpanded.value },
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                val principles = listOf(
                    "Cap grows with sustained quality under load.",
                    "Cap contracts if quality degrades.",
                    "Cap never goes below your zone floor.",
                    "Quality is the gate — not request.",
                )
                for (p in principles) {
                    Text(
                        text = p,
                        style = WiomTextStyle.bodySmall,
                        color = WiomColors.textSecondary,
                        modifier = Modifier.padding(bottom = WiomSpacing.xs),
                    )
                }
            }
        }
    }
}
