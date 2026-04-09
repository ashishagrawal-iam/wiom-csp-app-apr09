package com.wiom.csp.feature.home.ui.strip.drilldowns

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CurrencyRupee
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.wiom.csp.core.common.composables.ChipDrilldownSheet
import com.wiom.csp.core.common.composables.DrilldownBlock
import com.wiom.csp.core.common.labels.WiomLabels
import com.wiom.csp.core.common.theme.WiomColors
import com.wiom.csp.core.common.theme.WiomSpacing
import com.wiom.csp.core.common.theme.WiomTextStyle
import com.wiom.csp.core.model.EarningsData

/**
 * §6 — Earnings Drilldown.
 * 3 bucket blocks. ONE expanded (Earned). NO bonus amounts. Till Date Layer 3.
 */
@Composable
fun EarningsDrilldown(
    data: EarningsData,
    onDismiss: () -> Unit,
) {
    val expandedBlock = remember { mutableStateOf("earned") }

    ChipDrilldownSheet(
        headerIcon = {
            Icon(
                imageVector = Icons.Filled.CurrencyRupee,
                contentDescription = null,
                tint = WiomColors.textSecondary,
                modifier = Modifier.size(20.dp),
            )
        },
        headerLabel = WiomLabels.get("chip.earnings.label"),
        onDismiss = onDismiss,
    ) {
        // Comp state banner (if not FULL)
        if (data.compState != "COMP_STATE_FULL") {
            val (bannerText, bannerBg) = when (data.compState) {
                "BONUS_SUSPENDED" -> "Bonus paused — base continues" to WiomColors.bgWarning
                "FINANCIAL_HOLD" -> "Hold on balance — base continues" to WiomColors.bgWarning
                "PAYOUT_FROZEN" -> "Payout frozen — earnings recorded" to WiomColors.bgNegative
                else -> "" to WiomColors.bgWarning
            }
            if (bannerText.isNotEmpty()) {
                Text(
                    text = bannerText,
                    style = WiomTextStyle.bannerText,
                    color = WiomColors.stateWarning,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(bannerBg)
                        .padding(WiomSpacing.sm),
                )
                Spacer(Modifier.height(WiomSpacing.md))
            }
        }

        // Earned bucket (primary — always expanded first)
        DrilldownBlock(
            title = WiomLabels.get(data.earned.labelKey),
            trailingText = data.earned.amount,
            expanded = expandedBlock.value == "earned",
            onToggle = { expandedBlock.value = if (expandedBlock.value == "earned") "" else "earned" },
        ) {
            for (detail in data.earned.details) {
                Text(
                    text = detail,
                    style = WiomTextStyle.body,
                    color = WiomColors.textPrimary,
                )
            }
        }

        // Bonus bucket — NO bonus amount, show tier + gate
        DrilldownBlock(
            title = WiomLabels.get(data.bonus.labelKey),
            trailingText = data.bonus.stateLabel,
            expanded = expandedBlock.value == "bonus",
            onToggle = { expandedBlock.value = if (expandedBlock.value == "bonus") "" else "bonus" },
        ) {
            for (detail in data.bonus.details) {
                Text(
                    text = detail,
                    style = WiomTextStyle.body,
                    color = WiomColors.textPrimary,
                )
            }
        }

        // Adjustments bucket (only if exists)
        val adjustments = data.adjustments
        if (adjustments != null) {
            DrilldownBlock(
                title = WiomLabels.get(adjustments.labelKey),
                trailingText = adjustments.amount,
                expanded = expandedBlock.value == "adjustments",
                onToggle = { expandedBlock.value = if (expandedBlock.value == "adjustments") "" else "adjustments" },
            ) {
                for (detail in adjustments.details) {
                    Text(
                        text = detail,
                        style = WiomTextStyle.body,
                        color = WiomColors.textPrimary,
                    )
                }
            }
        }

        // Till Date (Layer 3 — collapsed)
        val tillDate = data.tillDate
        if (tillDate != null) {
            Spacer(Modifier.height(WiomSpacing.sm))
            DrilldownBlock(
                title = WiomLabels.get(tillDate.labelKey),
                expanded = expandedBlock.value == "tilldate",
                onToggle = { expandedBlock.value = if (expandedBlock.value == "tilldate") "" else "tilldate" },
            ) {
                for (detail in tillDate.details) {
                    Text(
                        text = detail,
                        style = WiomTextStyle.bodySmall,
                        color = WiomColors.textSecondary,
                    )
                }
            }
        }
    }
}
