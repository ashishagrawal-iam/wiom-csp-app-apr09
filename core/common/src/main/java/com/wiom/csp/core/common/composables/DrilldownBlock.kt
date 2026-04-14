package com.wiom.csp.core.common.composables

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import com.wiom.csp.core.common.theme.WiomColors
import com.wiom.csp.core.common.theme.WiomSpacing
import com.wiom.csp.core.common.theme.WiomTextStyle

/**
 * Reusable expandable block for drilldowns.
 * Layer 1 = H1 + state (always visible).
 * Layer 2 = detail content (expanded only).
 *
 * Uses §2.15 Expand Disclosure pattern: 40dp circular FilledTonalIconButton
 * containing ExpandMore icon that rotates 180° on expand.
 *
 * Previously used Unicode ▸/▾ text characters — replaced to fix accessibility,
 * rendering consistency, and add ripple + rotation animation.
 */
@Composable
fun DrilldownBlock(
    title: String,
    trailingText: String? = null,
    stateIcon: (@Composable () -> Unit)? = null,
    expanded: Boolean,
    onToggle: () -> Unit,
    titleStyle: TextStyle = WiomTextStyle.batchCount,
    titleColor: Color = WiomColors.textPrimary,
    content: @Composable () -> Unit,
) {
    // 180° rotation animation when toggling expand/collapse
    val rotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = tween(durationMillis = 200),
        label = "expand_rotation",
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = WiomSpacing.sm),
    ) {
        // H1 row: title + state + expand circle
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onToggle)
                .padding(vertical = WiomSpacing.xs),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = title,
                style = titleStyle,
                color = titleColor,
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
            // Expand disclosure — §2.15 circular FilledTonalIconButton pattern
            // Outer surface = 40dp circle (Material 3 tap target), icon = 20dp
            // Note: we use Surface instead of FilledTonalIconButton because the
            // whole row already handles click — this is just the visual affordance.
            Surface(
                shape = CircleShape,
                color = WiomColors.bgSecondary,
                modifier = Modifier.size(40.dp),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(40.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.ExpandMore,
                        contentDescription = if (expanded) "Collapse" else "Expand",
                        tint = WiomColors.textSecondary,
                        modifier = Modifier
                            .size(20.dp)
                            .rotate(rotation),
                    )
                }
            }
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
