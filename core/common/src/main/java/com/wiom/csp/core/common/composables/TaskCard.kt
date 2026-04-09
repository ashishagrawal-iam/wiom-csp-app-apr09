package com.wiom.csp.core.common.composables

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Healing
import androidx.compose.material.icons.filled.Router
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.wiom.csp.core.common.labels.WiomLabels
import com.wiom.csp.core.common.theme.WiomColors
import com.wiom.csp.core.common.theme.WiomElevation
import com.wiom.csp.core.common.theme.WiomRadius
import com.wiom.csp.core.common.theme.WiomSpacing
import com.wiom.csp.core.common.theme.WiomTextStyle

import com.wiom.csp.core.model.TaskCardData
import com.wiom.csp.core.model.TimerState

/**
 * ONE generic TaskCard renderer. No per-type screens (Rule 3).
 * Schema[type][state] → identity + reason + 0-1 CTA.
 */
@Composable
fun TaskCard(
    card: TaskCardData,
    onCtaClick: (TaskCardData) -> Unit,
    onCardBodyClick: (TaskCardData) -> Unit,
    modifier: Modifier = Modifier,
) {
    // Accent driven by timer_state (urgency), not task type — per Component Registry §4
    val accentColor = when (card.timerState) {
        TimerState.OVERDUE -> WiomColors.stateNegative
        TimerState.URGENT -> WiomColors.stateWarning
        TimerState.NORMAL -> WiomColors.accentDefault
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = WiomSpacing.lg)
            .clip(RoundedCornerShape(WiomRadius.card)),
        color = WiomColors.bgSurface,
        shape = RoundedCornerShape(WiomRadius.card),
        border = androidx.compose.foundation.BorderStroke(1.dp, WiomColors.strokePrimary),
    ) {
        Row(modifier = Modifier.height(IntrinsicSize.Min)) {
            // Left accent border — fills card height
            Box(
                modifier = Modifier
                    .width(WiomElevation.accentBorderWidth)
                    .fillMaxHeight()
                    .background(accentColor),
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .clickable { onCardBodyClick(card) }
                    .padding(WiomSpacing.md),
            ) {
                // Row 1: [icon] TYPE · #ID · Locality              देखें ›
                val typeIcon = when (card.typeIconName) {
                    "build" -> Icons.Filled.Build
                    "healing" -> Icons.Filled.Healing
                    "router" -> Icons.Filled.Router
                    else -> Icons.Filled.Build
                }
                // Icon color tied to task type (§2.8), not urgency
                val iconColor = if (card.taskType == "RESTORE") {
                    WiomColors.stateNegative
                } else {
                    WiomColors.textSecondary
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = typeIcon,
                        contentDescription = null,
                        tint = iconColor,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = " ${card.typeLabelHi} · #${card.id}",
                        style = WiomTextStyle.cardIdentity,
                        color = WiomColors.textPrimary,
                        maxLines = 1,
                        modifier = Modifier.padding(start = WiomSpacing.xs),
                    )
                    if (card.locality.isNotEmpty()) {
                        Text(
                            text = " · ${card.locality}",
                            style = WiomTextStyle.cardIdentity,
                            color = WiomColors.textSecondary,
                            maxLines = 1,
                        )
                    }
                    Spacer(Modifier.weight(1f))
                    // "देखें ›" on active + non-terminal cards
                    if (!card.isPassive || !card.autoDismiss) {
                        Text(
                            text = "देखें ›",
                            style = WiomTextStyle.bodySmall,
                            color = WiomColors.brandPrimary,
                            modifier = Modifier.clickable { onCardBodyClick(card) },
                        )
                    }
                }

                Spacer(Modifier.height(WiomSpacing.sm))

                // Row 2: Merged reason+timer line
                val (timerStyle, timerColor, timerBg) = when (card.timerState) {
                    TimerState.NORMAL -> Triple(WiomTextStyle.reasonTimer, WiomColors.textPrimary, null)
                    TimerState.URGENT -> Triple(WiomTextStyle.reasonTimer, WiomColors.stateWarning, WiomColors.bgUrgent)
                    TimerState.OVERDUE -> Triple(WiomTextStyle.reasonTimerOverdue, WiomColors.stateNegative, WiomColors.bgOverdue)
                }
                val timerModifier = if (timerBg != null) {
                    Modifier
                        .fillMaxWidth()
                        .background(timerBg)
                        .padding(horizontal = WiomSpacing.xs, vertical = WiomSpacing.xxs)
                } else {
                    Modifier
                }
                Text(
                    text = card.reasonTimerDisplay,
                    style = timerStyle,
                    color = timerColor,
                    modifier = timerModifier,
                )

                Spacer(Modifier.height(WiomSpacing.sm))

                // Row 3: Primary CTA (0 or 1), right-aligned
                val ctaKey = card.ctaLabelKey
                if (!card.isPassive && ctaKey != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Spacer(Modifier.weight(1f))
                        Button(
                            onClick = { onCtaClick(card) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = WiomColors.brandPrimary,
                                contentColor = WiomColors.textOnBrand,
                            ),
                            shape = RoundedCornerShape(WiomRadius.cta),
                        ) {
                            Text(
                                text = WiomLabels.get(ctaKey),
                                style = WiomTextStyle.cta,
                            )
                        }
                    }
                }
            }
        }
    }
}
