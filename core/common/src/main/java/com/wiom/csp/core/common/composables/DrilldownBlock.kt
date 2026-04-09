package com.wiom.csp.core.common.composables

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.wiom.csp.core.common.theme.WiomColors
import com.wiom.csp.core.common.theme.WiomSpacing
import com.wiom.csp.core.common.theme.WiomTextStyle

/**
 * Reusable ▸/▾ expandable block for drilldowns.
 * Layer 1 = H1 + state (always visible).
 * Layer 2 = detail content (expanded only).
 */
@Composable
fun DrilldownBlock(
    title: String,
    trailingText: String? = null,
    stateIcon: (@Composable () -> Unit)? = null,
    expanded: Boolean,
    onToggle: () -> Unit,
    content: @Composable () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = WiomSpacing.sm),
    ) {
        // H1 row: title + state + ▸/▾
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onToggle),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = title,
                style = WiomTextStyle.batchCount,
                color = WiomColors.textPrimary,
                modifier = Modifier.weight(1f),
            )
            if (stateIcon != null) {
                stateIcon()
                Spacer(Modifier.padding(start = WiomSpacing.xs))
            }
            if (trailingText != null) {
                Text(
                    text = trailingText,
                    style = WiomTextStyle.cardIdentity,
                    color = WiomColors.textSecondary,
                    modifier = Modifier.padding(end = WiomSpacing.sm),
                )
            }
            Text(
                text = if (expanded) "▾" else "▸",
                style = WiomTextStyle.batchCount,
                color = WiomColors.textSecondary,
            )
        }

        // Layer 2: detail content
        AnimatedVisibility(visible = expanded) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = WiomSpacing.sm),
            ) {
                content()
            }
        }

        Spacer(Modifier.height(WiomSpacing.sm))
    }
}
