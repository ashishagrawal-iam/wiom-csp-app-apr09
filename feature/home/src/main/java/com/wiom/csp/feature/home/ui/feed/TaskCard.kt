package com.wiom.csp.feature.home.ui.feed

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Healing
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Router
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wiom.csp.core.common.theme.WiomColors
import com.wiom.csp.core.common.theme.WiomElevation
import com.wiom.csp.core.common.theme.WiomRadius
import com.wiom.csp.core.common.theme.WiomSpacing
import com.wiom.csp.core.common.theme.WiomTextStyle

import com.wiom.csp.core.model.TaskDetail
import com.wiom.csp.core.model.TimerState

/**
 * Task card — 2 lines only. No CTA. No "देखें ›". Tap → drilldown.
 *
 * Line 1: [icon] Type · #ID · Locality              2:30 PM
 * Line 2: context · urgency                              ●3
 *
 * Badge = brand-colored circle (WhatsApp pattern). Timestamp + badge only when updateCount > 0.
 */
@Composable
fun TaskCard(
    card: TaskDetail,
    onCardClick: (TaskDetail) -> Unit,
    modifier: Modifier = Modifier,
) {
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
            // Left accent border
            Box(
                modifier = Modifier
                    .width(WiomElevation.accentBorderWidth)
                    .fillMaxHeight()
                    .background(accentColor),
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .clickable { onCardClick(card) }
                    .padding(WiomSpacing.md),
            ) {
                // Line 1: [icon] TYPE · #ID · Locality              2:30 PM
                val typeIcon = when (card.typeIconName) {
                    "home" -> Icons.Filled.Home
                    "build" -> Icons.Filled.Build
                    "healing" -> Icons.Filled.Healing
                    "router" -> Icons.Filled.Router
                    else -> Icons.Filled.Build
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = typeIcon,
                        contentDescription = null,
                        tint = WiomColors.textSecondary,
                        modifier = Modifier.size(18.dp),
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
                    // Timestamp — right-aligned, only when updates exist
                    if (card.updateCount > 0 && card.lastUpdateTime.isNotEmpty()) {
                        Text(
                            text = card.lastUpdateTime,
                            style = WiomTextStyle.bodySmall,
                            color = WiomColors.textSecondary,
                        )
                    }
                }

                Spacer(Modifier.height(WiomSpacing.sm))

                // Line 2: context · urgency                              ●3
                val (timerStyle, timerColor, timerBg) = when (card.timerState) {
                    TimerState.NORMAL -> Triple(WiomTextStyle.reasonTimer, WiomColors.textPrimary, null)
                    TimerState.URGENT -> Triple(WiomTextStyle.reasonTimer, WiomColors.stateWarning, WiomColors.bgUrgent)
                    TimerState.OVERDUE -> Triple(WiomTextStyle.reasonTimerOverdue, WiomColors.stateNegative, WiomColors.bgOverdue)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    // Context text with optional urgency background
                    val timerModifier = if (timerBg != null) {
                        Modifier
                            .weight(1f)
                            .background(timerBg)
                            .padding(horizontal = WiomSpacing.xs, vertical = WiomSpacing.xxs)
                    } else {
                        Modifier.weight(1f)
                    }
                    Text(
                        text = card.reasonTimerDisplay,
                        style = timerStyle,
                        color = timerColor,
                        maxLines = 1,
                        modifier = timerModifier,
                    )

                    // Badge circle — right-aligned, brand color, WhatsApp style
                    if (card.updateCount > 0) {
                        Spacer(Modifier.width(WiomSpacing.sm))
                        val badgeText = if (card.updateCount > 9) "9+" else card.updateCount.toString()
                        Box(
                            modifier = Modifier
                                .widthIn(min = 22.dp)
                                .height(22.dp)
                                .background(WiomColors.brandPrimary, CircleShape)
                                .padding(horizontal = 4.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = badgeText,
                                color = WiomColors.textOnBrand,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                lineHeight = 12.sp,
                            )
                        }
                    }
                }
            }
        }
    }
}
