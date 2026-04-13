package com.wiom.csp.core.common.composables

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.wiom.csp.core.common.theme.WiomColors
import com.wiom.csp.core.common.theme.WiomSpacing
import com.wiom.csp.core.common.theme.WiomTextStyle

/**
 * Shared section header used across all drilldowns (Install, Restore, Quality, Connections).
 *
 * Visual: short line on the left, title (with optional leading icon), long line extending right.
 * ```
 * ━━━ [icon] Title ━━━━━━━━━━━━━━━━━━━━━━━
 * ```
 *
 * When to use:
 * - Non-collapsible content that needs a labelled group boundary
 * - An umbrella label above multiple DrilldownBlocks that share a theme
 * - Custom non-collapsible groupings
 *
 * When NOT to use:
 * - Content already wrapped in a DrilldownBlock (which has its own built-in header)
 * - Single-group content where no grouping label adds value
 *
 * @param title Section label text (should come from WiomLabels)
 * @param titleColor Optional override for title color (defaults to textPrimary)
 * @param leadingIcon Optional leading composable (e.g. Icon + Spacer) rendered before the title
 */
@Composable
fun SectionHeader(
    title: String,
    titleColor: androidx.compose.ui.graphics.Color = WiomColors.textPrimary,
    leadingIcon: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        HorizontalDivider(
            modifier = Modifier.width(12.dp),
            color = WiomColors.strokePrimary,
        )
        Spacer(Modifier.width(WiomSpacing.sm))
        if (leadingIcon != null) {
            leadingIcon()
            Spacer(Modifier.width(WiomSpacing.xs))
        }
        Text(
            text = title,
            style = WiomTextStyle.batchCount,
            color = titleColor,
        )
        Spacer(Modifier.width(WiomSpacing.sm))
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            color = WiomColors.strokePrimary,
        )
    }
    Spacer(Modifier.height(WiomSpacing.sm))
}
