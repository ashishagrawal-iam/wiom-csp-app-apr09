package com.wiom.csp.feature.netbox.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Router
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.wiom.csp.core.common.labels.WiomLabels
import com.wiom.csp.core.common.theme.WiomColors
import com.wiom.csp.core.common.theme.WiomElevation
import com.wiom.csp.core.common.theme.WiomRadius
import com.wiom.csp.core.common.theme.WiomSpacing
import com.wiom.csp.core.common.theme.WiomTextStyle
import com.wiom.csp.core.model.netbox.AccentType
import com.wiom.csp.core.model.netbox.NetBoxDevice

/**
 * DeviceCard for action window — renders one actionable device.
 * Accent = decision-relevance (Invariant 25). Variable height (Invariant 22).
 */
@Composable
fun DeviceActionCard(
    device: NetBoxDevice,
    onCardClick: (String) -> Unit,
    onReturnClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val accentColor = when (device.accentType) {
        AccentType.OVERDUE -> WiomColors.stateNegative
        AccentType.URGENT -> WiomColors.stateWarning
        AccentType.NORMAL -> WiomColors.accentDefault
    }

    val bgColor = if (device.isPrimaryFocus) WiomColors.bgBrandTint else WiomColors.bgSurface

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = WiomSpacing.lg),
        color = bgColor,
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
                    .clickable { onCardClick(device.id) }
                    .padding(WiomSpacing.md),
            ) {
                // Row 1: [icon] ID · [state badge]                    ›
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Filled.Router,
                        contentDescription = null,
                        tint = WiomColors.textSecondary,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = " ${device.id} · ",
                        style = WiomTextStyle.cardIdentity,
                        color = WiomColors.textPrimary,
                        modifier = Modifier.padding(start = WiomSpacing.xs),
                    )
                    StateBadge(labelKey = device.stateLabelKey)
                    Spacer(Modifier.weight(1f))
                    Icon(
                        imageVector = Icons.Filled.ChevronRight,
                        contentDescription = null,
                        tint = WiomColors.textHint,
                        modifier = Modifier.size(16.dp),
                    )
                }

                // Row 2: Cost line (if carry fee exists)
                if (device.dailyRate != null) {
                    Spacer(Modifier.height(WiomSpacing.xs))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(WiomSpacing.sm),
                    ) {
                        Text(
                            text = WiomLabels.format("device.carryFee.daily", mapOf("rate" to device.dailyRate!!)),
                            style = WiomTextStyle.bodySmall,
                            color = WiomColors.stateWarning,
                        )
                        if (device.accumulated != null) {
                            Text(
                                text = "${WiomLabels.get("device.carryFee.accumulated")} ₹${device.accumulated!!}",
                                style = WiomTextStyle.bodySmall,
                                color = WiomColors.stateWarning,
                            )
                        }
                        if (device.idleDays != null) {
                            Text(
                                text = "${device.idleDays!!} days",
                                style = WiomTextStyle.bodySmall,
                                color = WiomColors.textSecondary,
                            )
                        }
                    }
                }

                // Row 3: Consequence line (server-driven)
                if (device.consequenceLabelKey != null) {
                    Spacer(Modifier.height(WiomSpacing.xs))
                    Text(
                        text = WiomLabels.format(device.consequenceLabelKey!!, device.consequenceParams),
                        style = WiomTextStyle.bodySmall,
                        color = WiomColors.textSecondary,
                    )
                }

                // Row 4: CTA (right-aligned, max 1 primary)
                if ("INITIATE_RETURN" in device.allowedActions) {
                    Spacer(Modifier.height(WiomSpacing.sm))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                    ) {
                        Button(
                            onClick = { onReturnClick(device.id) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = WiomColors.brandPrimary,
                                contentColor = WiomColors.textOnBrand,
                            ),
                            shape = RoundedCornerShape(WiomRadius.cta),
                        ) {
                            Text(
                                text = WiomLabels.get("device.action.return"),
                                style = WiomTextStyle.cta,
                            )
                        }
                    }
                }
            }
        }
    }
}

/** State badge pill (same pattern as task cards) */
@Composable
fun StateBadge(
    labelKey: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = "[${WiomLabels.get(labelKey)}]",
        style = WiomTextStyle.chipState,
        color = WiomColors.textSecondary,
        modifier = modifier,
    )
}

/**
 * Carry fee strip inside summary bar — tappable, leads to §1c.
 * bg.urgent, state.warning text, chevron trailing.
 */
@Composable
fun CarryFeeStrip(
    dailyFee: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = WiomSpacing.sm)
            .background(WiomColors.bgUrgent, RoundedCornerShape(WiomRadius.chip))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = WiomSpacing.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = WiomLabels.format("device.summary.dailyBleed", mapOf("n" to dailyFee)),
            style = WiomTextStyle.cardIdentity,
            color = WiomColors.stateWarning,
            modifier = Modifier.weight(1f),
        )
        Icon(
            imageVector = Icons.Filled.ChevronRight,
            contentDescription = null,
            tint = WiomColors.stateWarning,
            modifier = Modifier.size(16.dp),
        )
    }
}

/**
 * Carry Fee Detail device row — cost breakdown + return CTA per device.
 * §1c.3 spec.
 */
@Composable
fun CarryFeeDeviceRow(
    device: NetBoxDevice,
    onRowClick: (String) -> Unit,
    onReturnClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onRowClick(device.id) }
            .padding(horizontal = 14.dp, vertical = 10.dp),
    ) {
        // Line 1: ID · state · idle days
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(WiomSpacing.xs),
        ) {
            Text(
                text = device.id,
                style = WiomTextStyle.cardIdentity,
                color = WiomColors.textPrimary,
            )
            Text(
                text = "·",
                style = WiomTextStyle.cardIdentity,
                color = WiomColors.textSecondary,
            )
            Text(
                text = WiomLabels.get(device.stateLabelKey),
                style = WiomTextStyle.bodySmall,
                color = WiomColors.textSecondary,
            )
            if (device.idleDays != null) {
                Text(
                    text = "· ${device.idleDays} days",
                    style = WiomTextStyle.bodySmall,
                    color = WiomColors.textSecondary,
                )
            }
        }

        Spacer(Modifier.height(WiomSpacing.xs))

        // Line 2: Daily rate · accumulated · return CTA
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (device.capReached) {
                Text(
                    text = WiomLabels.get("device.carryFee.capReached"),
                    style = WiomTextStyle.bodySmall,
                    color = WiomColors.stateWarning,
                )
            } else {
                if (device.dailyRate != null) {
                    Text(
                        text = WiomLabels.format("device.carryFee.daily", mapOf("rate" to device.dailyRate!!)),
                        style = WiomTextStyle.bodySmall,
                        color = WiomColors.stateWarning,
                    )
                }
                if (device.accumulated != null) {
                    Spacer(Modifier.width(WiomSpacing.sm))
                    Text(
                        text = "${WiomLabels.get("device.carryFee.accumulated")} ₹${device.accumulated}",
                        style = WiomTextStyle.bodySmall,
                        color = WiomColors.stateWarning,
                    )
                }
            }

            Spacer(Modifier.weight(1f))

            if ("INITIATE_RETURN" in device.allowedActions) {
                OutlinedButton(
                    onClick = { onReturnClick(device.id) },
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = WiomColors.brandTint,
                        contentColor = WiomColors.brandPrimary,
                    ),
                    border = androidx.compose.foundation.BorderStroke(1.dp, WiomColors.brandStroke),
                    shape = RoundedCornerShape(WiomRadius.cta),
                    modifier = Modifier.height(32.dp),
                ) {
                    Text(
                        text = WiomLabels.get("device.action.return"),
                        style = WiomTextStyle.ctaSecondary,
                    )
                }
            }
        }
    }
}

/**
 * Compact device row for inventory view — §1b.5.
 * 48dp height, ID · state · carry fee. No CTA.
 */
@Composable
fun CompactDeviceRow(
    device: NetBoxDevice,
    onClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .clickable { onClick(device.id) }
            .padding(horizontal = WiomSpacing.lg),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Left accent
        val accentColor = when (device.accentType) {
            AccentType.OVERDUE -> WiomColors.stateNegative
            AccentType.URGENT -> WiomColors.stateWarning
            AccentType.NORMAL -> WiomColors.accentDefault
        }
        Box(
            modifier = Modifier
                .width(WiomElevation.accentBorderWidth)
                .height(48.dp)
                .background(accentColor),
        )

        Spacer(Modifier.width(WiomSpacing.sm))

        Text(
            text = device.id,
            style = WiomTextStyle.cardIdentity,
            color = WiomColors.textPrimary,
        )
        Spacer(Modifier.width(WiomSpacing.xs))
        StateBadge(labelKey = device.stateLabelKey)
        Spacer(Modifier.weight(1f))

        if (device.dailyRate != null && !device.capReached) {
            Text(
                text = WiomLabels.format("device.carryFee.daily", mapOf("rate" to device.dailyRate!!)),
                style = WiomTextStyle.bodySmall,
                color = WiomColors.stateWarning,
            )
        }
    }
}
