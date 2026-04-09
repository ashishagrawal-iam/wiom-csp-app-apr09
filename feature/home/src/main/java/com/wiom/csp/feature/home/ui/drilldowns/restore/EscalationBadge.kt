package com.wiom.csp.feature.home.ui.drilldowns.restore

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.wiom.csp.core.common.theme.WiomColors
import com.wiom.csp.core.common.theme.WiomSpacing
import com.wiom.csp.core.common.theme.WiomTextStyle
import com.wiom.csp.core.model.TimerState

/**
 * Escalation badge — warning prefix on card reason line.
 * Handles timer stacking per Visual Spec Section 2.7:
 * - normal: state.warning text, no bg
 * - urgent: state.warning text, bg.urgent
 * - overdue: state.NEGATIVE text (not warning), bg.overdue — contrast preservation
 */
@Composable
fun EscalationBadge(
    reasonText: String,
    timerState: TimerState,
    modifier: Modifier = Modifier,
) {
    // Timer stacking rule: overdue -> use state.negative for contrast
    val textColor = when (timerState) {
        TimerState.OVERDUE -> WiomColors.stateNegative
        else -> WiomColors.stateWarning
    }

    val bgColor = when (timerState) {
        TimerState.URGENT -> WiomColors.bgUrgent
        TimerState.OVERDUE -> WiomColors.bgOverdue
        TimerState.NORMAL -> null
    }

    val bgModifier = if (bgColor != null) {
        modifier
            .fillMaxWidth()
            .background(bgColor)
            .padding(horizontal = WiomSpacing.xs, vertical = WiomSpacing.xxs)
    } else {
        modifier.fillMaxWidth()
    }

    Row(
        modifier = bgModifier,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "⚠",
            style = WiomTextStyle.reasonTimer,
            color = textColor,
        )
        Spacer(Modifier.width(WiomSpacing.xs))
        Text(
            text = reasonText,
            style = WiomTextStyle.reasonTimer,
            color = textColor,
            maxLines = 1,
        )
    }
}
