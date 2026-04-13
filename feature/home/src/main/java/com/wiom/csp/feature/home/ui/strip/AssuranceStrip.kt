package com.wiom.csp.feature.home.ui.strip

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.wiom.csp.core.common.theme.WiomColors
import com.wiom.csp.core.common.theme.WiomSpacing
import com.wiom.csp.core.model.AssuranceChipData

/** §2 — 2×2 equal grid. All 4 chips identical size. No scroll. */
@Composable
fun AssuranceStrip(
    chips: List<AssuranceChipData>,
    onChipClick: (AssuranceChipData) -> Unit,
    onDebugClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(WiomColors.bgSurface),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = WiomSpacing.xl, vertical = WiomSpacing.sm),
        ) {
            val rows = chips.chunked(2)
            for ((index, row) in rows.withIndex()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Max),
                    horizontalArrangement = Arrangement.spacedBy(WiomSpacing.sm),
                ) {
                    for (chip in row) {
                        AssuranceChip(
                            chip = chip,
                            onClick = { onChipClick(chip) },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                        )
                    }
                    // Fill remaining space if odd number of chips
                    if (row.size == 1) {
                        androidx.compose.foundation.layout.Spacer(Modifier.weight(1f))
                    }
                }
                if (index < rows.lastIndex) {
                    androidx.compose.foundation.layout.Spacer(
                        Modifier.height(WiomSpacing.sm)
                    )
                }
            }
        }

        // Debug icon — top-right corner of the strip
        if (onDebugClick != null) {
            Icon(
                imageVector = Icons.Filled.BugReport,
                contentDescription = "Assurance Debug",
                tint = WiomColors.textHint.copy(alpha = 0.5f),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(4.dp)
                    .size(16.dp)
                    .clickable(onClick = onDebugClick),
            )
        }
    }
    Divider(color = WiomColors.strokePrimary, thickness = 1.dp)
}
