package com.wiom.csp.feature.home.ui.strip.drilldowns

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Link
import androidx.compose.material3.Divider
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
import com.wiom.csp.core.common.labels.WiomLabels
import com.wiom.csp.core.common.theme.WiomColors
import com.wiom.csp.core.common.theme.WiomSpacing
import com.wiom.csp.core.common.theme.WiomTextStyle
import com.wiom.csp.core.model.ConnectionGroup
import com.wiom.csp.core.model.ConnectionRow

/**
 * §5 — Connections Drilldown.
 * Grouped list with ▸/▾. ONE group expanded (Active). Lazy load 20. Cross-link chevrons.
 */
@Composable
fun ConnectionsDrilldown(
    groups: List<ConnectionGroup>,
    activeCount: Int,
    totalCount: Int,
    onDismiss: () -> Unit,
    onConnectionRowClick: (ConnectionRow) -> Unit = {},  // ENG-07 fix
) {
    val expandedGroup = remember { mutableStateOf("Active") }

    ChipDrilldownSheet(
        headerIcon = {
            Icon(
                imageVector = Icons.Filled.Link,
                contentDescription = null,
                tint = WiomColors.textSecondary,
                modifier = Modifier.size(20.dp),
            )
        },
        headerLabel = WiomLabels.get("chip.connections.label"),
        headerState = "$activeCount active · $totalCount total",
        onDismiss = onDismiss,
    ) {
        for (group in groups) {
            if (group.count == 0 && group.name != "Active") continue

            DrilldownBlock(
                title = group.name,
                trailingText = "${group.count}",
                expanded = expandedGroup.value == group.name,
                onToggle = {
                    expandedGroup.value = if (expandedGroup.value == group.name) "" else group.name
                },
            ) {
                // Actionable hint
                if (!group.actionHint.isNullOrEmpty()) {
                    Text(
                        text = "⚡ ${group.actionHint}",
                        style = WiomTextStyle.bodySmall,
                        color = WiomColors.stateInfo,
                        modifier = Modifier.padding(bottom = WiomSpacing.sm),
                    )
                }

                // Connection rows (max 20 per lazy load)
                val visibleRows = group.connections.take(20)
                for ((index, row) in visibleRows.withIndex()) {
                    if (index > 0) {
                        Divider(color = WiomColors.strokePrimary, thickness = 1.dp)
                    }
                    ConnectionRowItem(
                        row = row,
                        onClick = { onConnectionRowClick(row) },
                    )
                }
                if (group.connections.size > 20) {
                    Text(
                        text = "Load more...",
                        style = WiomTextStyle.bodySmall,
                        color = WiomColors.brandPrimary,
                        modifier = Modifier
                            .padding(top = WiomSpacing.sm)
                            .clickable { /* Load more */ },
                    )
                }
            }
        }

        // Empty state
        if (groups.all { it.count == 0 }) {
            Spacer(Modifier.height(WiomSpacing.lg))
            Text(
                text = WiomLabels.get("empty.no_connections"),
                style = WiomTextStyle.body,
                color = WiomColors.textSecondary,
            )
        }
    }
}

@Composable
private fun ConnectionRowItem(
    row: ConnectionRow,
    onClick: () -> Unit,
) {
    val statusColor = when (row.statusColor) {
        "warning" -> WiomColors.stateWarning
        "info" -> WiomColors.stateInfo
        "secondary" -> WiomColors.textSecondary
        else -> WiomColors.textPrimary
    }

    // ENG-07 fix: row is clickable only when it has an active task (deterministic destination).
    // Per §2.14 Navigate Chevron rule: chevron shown = row MUST be clickable.
    // Material 3 ripple appears automatically on .clickable().
    val rowModifier = if (row.hasActiveTask) {
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = WiomSpacing.sm)
    } else {
        Modifier
            .fillMaxWidth()
            .padding(vertical = WiomSpacing.sm)
    }

    Row(
        modifier = rowModifier,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "#${row.id} · ${row.locality}",
            style = WiomTextStyle.body,
            color = WiomColors.textPrimary,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = row.statusDetail,
            style = WiomTextStyle.bodySmall,
            color = statusColor,
        )
        if (row.hasActiveTask) {
            // §2.14 Navigate Chevron: 20dp, text.hint
            Icon(
                imageVector = Icons.Filled.ChevronRight,
                contentDescription = "Open task",
                tint = WiomColors.textHint,
                modifier = Modifier
                    .size(20.dp)
                    .padding(start = WiomSpacing.xs),
            )
        }
    }
}
