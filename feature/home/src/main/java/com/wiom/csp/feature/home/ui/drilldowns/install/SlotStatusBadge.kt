package com.wiom.csp.feature.home.ui.drilldowns.install

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.wiom.csp.core.common.labels.WiomLabels
import com.wiom.csp.core.common.theme.WiomColors
import com.wiom.csp.core.common.theme.WiomSpacing
import com.wiom.csp.core.common.theme.WiomTextStyle

/**
 * Slot status badge per Visual Spec Section 5 — Slot status badges.
 * PROPOSED = text.secondary, no bg
 * ACTIVE = state.info, bg.info pill
 * CONFIRMED = state.positive, bg.positive pill
 * EXPIRED/CANCELLED = text.hint, strikethrough
 */
@Composable
fun SlotStatusBadge(
    status: SlotStatus,
    modifier: Modifier = Modifier,
) {
    val labelKey = when (status) {
        SlotStatus.PROPOSED -> "slot.proposed"
        SlotStatus.ACTIVE -> "slot.active"
        SlotStatus.CONFIRMED -> "slot.confirmed"
        SlotStatus.EXPIRED -> "slot.expired"
        SlotStatus.CANCELLED -> "slot.expired"
    }

    val textColor = when (status) {
        SlotStatus.PROPOSED -> WiomColors.textSecondary
        SlotStatus.ACTIVE -> WiomColors.stateInfo
        SlotStatus.CONFIRMED -> WiomColors.statePositive
        SlotStatus.EXPIRED, SlotStatus.CANCELLED -> WiomColors.textHint
    }

    val bgColor: Color? = when (status) {
        SlotStatus.ACTIVE -> WiomColors.bgInfo
        SlotStatus.CONFIRMED -> WiomColors.bgPositive
        else -> null
    }

    val decoration = when (status) {
        SlotStatus.EXPIRED, SlotStatus.CANCELLED -> TextDecoration.LineThrough
        else -> TextDecoration.None
    }

    val badgeModifier = if (bgColor != null) {
        modifier
            .background(bgColor, RoundedCornerShape(4.dp))
            .padding(horizontal = WiomSpacing.xs, vertical = WiomSpacing.xxs)
    } else {
        modifier
    }

    Text(
        text = WiomLabels.get(labelKey),
        style = WiomTextStyle.bodySmall,
        color = textColor,
        textDecoration = decoration,
        modifier = badgeModifier,
    )
}
