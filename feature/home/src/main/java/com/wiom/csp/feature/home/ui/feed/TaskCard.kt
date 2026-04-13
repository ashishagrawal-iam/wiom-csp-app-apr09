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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wiom.csp.core.common.labels.WiomLabels
import com.wiom.csp.core.common.theme.WiomColors
import com.wiom.csp.core.common.theme.WiomElevation
import com.wiom.csp.core.common.theme.WiomRadius
import com.wiom.csp.core.common.theme.WiomSpacing
import com.wiom.csp.core.common.theme.WiomTextStyle
import com.wiom.csp.core.model.TaskDetail
import com.wiom.csp.core.model.TimerState
import kotlinx.coroutines.delay

/**
 * Task card — generic renderer for all task types. No per-type branching. [SC INV-HF-04]
 *
 * Line 1: [icon] Type · #ID · Locality              2:30 PM
 * Line 2: reason_timer_display                            ●3
 * Line 3: [CTA button]                              देखें ›  (active cards only)
 *
 * Active card  : is_passive=false, cta!=null → Lines 1+2+3
 * Passive card : is_passive=true,  cta=null  → Lines 1+2 only; body tap → drilldown
 * Auto-dismiss : auto_dismiss=true → fades out after dismiss_after_seconds [SC INV-HF-14]
 *
 * Accent border driven by server-sent `accent` field, NOT derived from timer_state [SC INV-HF-08].
 */
@Composable
fun TaskCard(
    card: TaskDetail,
    onCardBodyClick: (TaskDetail) -> Unit,
    onCtaClick: (TaskDetail) -> Unit = {},
    onAutoDismiss: (TaskDetail) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    // Auto-dismiss: start countdown when card is first composed [SC INV-HF-14]
    if (card.autoDismiss && card.dismissAfterSeconds > 0) {
        LaunchedEffect(card.id) {
            delay(card.dismissAfterSeconds * 1000L)
            onAutoDismiss(card)
        }
    }

    // Accent border color is server-sent, not derived from timer_state [SC INV-HF-08]
    val accentColor = when (card.accent) {
        "negative" -> WiomColors.stateNegative
        "warning" -> WiomColors.stateWarning
        else -> WiomColors.accentDefault
    }

    // Restore-specific: tinted background when overdue
    val cardBgColor = if (card.taskType == "RESTORE" && card.timerState == TimerState.OVERDUE) {
        WiomColors.bgNegative // light red tint #FFEBEE
    } else {
        WiomColors.bgSurface
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = WiomSpacing.lg)
            .clip(RoundedCornerShape(WiomRadius.card)),
        color = cardBgColor,
        shape = RoundedCornerShape(WiomRadius.card),
        border = androidx.compose.foundation.BorderStroke(1.dp, WiomColors.strokePrimary),
    ) {
        Row(modifier = Modifier.height(IntrinsicSize.Min)) {
            // Left accent border [SC INV-HF-08]
            Box(
                modifier = Modifier
                    .width(WiomElevation.accentBorderWidth)
                    .fillMaxHeight()
                    .background(accentColor),
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .clickable(enabled = card.drilldownAvailable) { onCardBodyClick(card) }
                    .padding(WiomSpacing.md),
            ) {
                // Line 1: [icon] TYPE · #ID · Locality              timestamp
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

                // Line 2: reason_timer_display (server-composed, never split) [SC INV-HF-06]
                val (timerStyle, timerColor, timerBg) = when (card.timerState) {
                    TimerState.NORMAL -> Triple(WiomTextStyle.reasonTimer, WiomColors.textPrimary, null)
                    TimerState.URGENT -> Triple(WiomTextStyle.reasonTimer, WiomColors.stateWarning, WiomColors.bgUrgent)
                    TimerState.OVERDUE -> Triple(WiomTextStyle.reasonTimerOverdue, WiomColors.stateNegative, WiomColors.bgOverdue)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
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

                    // Badge circle — brand color, right-aligned [SC Component Registry §2.1]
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

                // Line 3: CTA button + "देखें ›" — active cards only [SC INV-HF-07, INV-HF-09]
                // Max 1 CTA per card [SC FD-2]
                val ctaLabel = card.ctaLabelDisplay
                    ?: card.ctaLabelKey?.let { WiomLabels.get(it) }
                val showCta = !card.isPassive && ctaLabel != null
                // "देखें ›" shown on active+non-terminal cards. Not on auto-dismiss. [SC INV-HF-09]
                val showDrilldown = card.drilldownAvailable && !card.autoDismiss

                if (showCta) {
                    Spacer(Modifier.height(WiomSpacing.sm))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Button(
                            onClick = { onCtaClick(card) },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = WiomColors.brandPrimary,
                                contentColor = WiomColors.textOnBrand,
                            ),
                            shape = RoundedCornerShape(WiomRadius.cta),
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(
                                horizontal = WiomSpacing.md,
                                vertical = WiomSpacing.sm,
                            ),
                        ) {
                            Text(
                                text = ctaLabel!!,
                                style = WiomTextStyle.ctaSecondary,
                            )
                        }
                        if (showDrilldown) {
                            Spacer(Modifier.width(WiomSpacing.md))
                            Text(
                                text = WiomLabels.get("card.viewHint"),
                                style = WiomTextStyle.ctaSecondary,
                                color = WiomColors.brandPrimary,
                                modifier = Modifier.clickable { onCardBodyClick(card) },
                            )
                        }
                    }
                }
            }
        }
    }
}
