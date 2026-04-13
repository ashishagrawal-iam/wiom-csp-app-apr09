package com.wiom.csp.feature.home.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wiom.csp.core.common.theme.WiomColors
import com.wiom.csp.core.model.TimerState

/**
 * Time slider widget — countdown progress bar matching Flutter's TimeSliderWidget.
 *
 * Shows a 6dp rounded progress bar with color based on timer state:
 * - NORMAL: green fill
 * - URGENT: orange fill
 * - OVERDUE: red fill
 *
 * Below the bar: deadline display text (server-composed).
 */
@Composable
fun TimeSliderWidget(
    deadlineDisplay: String,
    timerState: TimerState,
    statusLabel: String,
    modifier: Modifier = Modifier,
) {
    val progressColor = when (timerState) {
        TimerState.NORMAL -> WiomColors.statePositive
        TimerState.URGENT -> WiomColors.stateWarning
        TimerState.OVERDUE -> WiomColors.stateNegative
    }

    val trackColor = WiomColors.bgDisabled // #D7D3E0

    // Progress fraction: OVERDUE = full red, URGENT = ~40%, NORMAL = ~80%
    val progressFraction = when (timerState) {
        TimerState.NORMAL -> 0.8f
        TimerState.URGENT -> 0.4f
        TimerState.OVERDUE -> 1.0f
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(WiomColors.bgSecondary) // #E8E4F0
            .padding(horizontal = 20.dp, vertical = 12.dp),
    ) {
        // Progress bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(trackColor),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progressFraction)
                    .height(6.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(progressColor),
            )
        }

        Spacer(Modifier.height(8.dp))

        // Time info row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (statusLabel.isNotEmpty()) {
                Text(
                    text = statusLabel,
                    fontSize = 12.sp,
                    color = WiomColors.textSecondary,
                )
            }
            Spacer(Modifier.weight(1f))
            Text(
                text = deadlineDisplay,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = when (timerState) {
                    TimerState.OVERDUE -> WiomColors.stateNegative
                    TimerState.URGENT -> WiomColors.stateWarning
                    TimerState.NORMAL -> WiomColors.textPrimary
                },
                maxLines = 2,
            )
        }
    }
}
