package com.wiom.csp.feature.home.ui.strip.drilldowns

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.CurrencyRupee
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.wiom.csp.core.common.composables.ChipDrilldownSheet
import com.wiom.csp.core.common.composables.DrilldownBlock
import com.wiom.csp.core.common.composables.StateIcon
import com.wiom.csp.core.common.composables.WiomBanner
import com.wiom.csp.core.model.BannerData
import com.wiom.csp.core.model.BannerSeverity
import com.wiom.csp.core.common.labels.WiomLabels
import com.wiom.csp.core.common.theme.WiomColors
import com.wiom.csp.core.common.theme.WiomRadius
import com.wiom.csp.core.common.theme.WiomSpacing
import com.wiom.csp.core.common.theme.WiomTextStyle
import com.wiom.csp.core.model.BonusWindow
import com.wiom.csp.core.model.EarningsData

/**
 * §6 — Earnings Drilldown (v1.1 amendment — LOCKED).
 *
 * Content hierarchy (§6.1):
 *   1. Header
 *   2. Bonus At-Risk Banner        [conditional]
 *   3. Comp State Banner            [conditional — if not COMP_STATE_FULL]
 *   4. Cycle Summary (three-concept breakdown)
 *   5. Base Earnings Block          [expanded by default]
 *   6. Bonus Block                  [6 possible states]
 *   7. Pickup Fee Block             [conditional — if > 0]
 *   8. Carry Fee Block              [conditional — if > 0]
 *   9. अब तक की कमाई                [always — collapsed]
 *
 * Key v1.1 changes from v1.0:
 *   - Chip and drilldown both show confirmed_net (single source of truth)
 *   - Three-concept separation: कमाई / pickup से / carry fee
 *   - Bonus block has 6 rendering states (confirmed/open/at-risk/not-eligible/below-floor/pending)
 *   - Tier labels in Hindi (एक अच्छा / दोनों अच्छे / एक बेहतरीन) — no system names, no percentages
 *   - "अब तक की कमाई" cumulative total visible on collapsed header
 *   - Carry fee amount always visible at collapsed state (financial honesty)
 *
 * Certainty rules (non-negotiable):
 *   - "पक्की कमाई" never includes pending bonus
 *   - Open windows show "अभी तय नहीं" — never an estimated rupee amount
 *   - Confirmed bonus shows formula only after window closes
 *
 * @param onCrossLinkToQuality Called when CSP taps "Quality ठीक करो → देखें" or similar
 */
@Composable
fun EarningsDrilldown(
    data: EarningsData,
    onDismiss: () -> Unit,
    onCrossLinkToQuality: (() -> Unit)? = null,
) {
    val baseExpanded = remember { mutableStateOf(true) } // Spec §6.6: expanded by default
    val bonusExpanded = remember { mutableStateOf(false) }
    val pickupExpanded = remember { mutableStateOf(false) }
    val carryExpanded = remember { mutableStateOf(false) }
    val cumulativeExpanded = remember { mutableStateOf(false) }
    val howBonusWorksExpanded = remember { mutableStateOf(false) }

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
        // ── §6.3 Bonus At-Risk Banner (conditional) ──
        // Only when bonus_at_risk AND current_window_open AND composite = COMPLIANT
        val showBonusAtRiskBanner = data.bonusAtRisk &&
            data.currentWindowOpen &&
            data.compositeQualityState == "COMPLIANT"
        if (showBonusAtRiskBanner) {
            BonusAtRiskBanner(data = data)
            Spacer(Modifier.height(WiomSpacing.md))
        }

        // ── §6.4 Comp State Banner (conditional) ──
        if (data.compState != "COMP_STATE_FULL") {
            CompStateBanner(compState = data.compState)
            Spacer(Modifier.height(WiomSpacing.md))
        }

        // ── §6.5 Cycle Summary (always visible) ──
        CycleSummaryCard(data = data)
        Spacer(Modifier.height(WiomSpacing.md))

        // ── §6.6 Base Earnings Block (DrilldownBlock, expanded by default) ──
        BaseEarningsBlock(
            data = data,
            expanded = baseExpanded.value,
            onToggle = { baseExpanded.value = !baseExpanded.value },
        )
        Spacer(Modifier.height(WiomSpacing.sm))

        // ── §6.7 Bonus Block ──
        BonusBlock(
            data = data,
            expanded = bonusExpanded.value,
            onToggle = { bonusExpanded.value = !bonusExpanded.value },
            howBonusWorksExpanded = howBonusWorksExpanded.value,
            onHowBonusWorksToggle = { howBonusWorksExpanded.value = !howBonusWorksExpanded.value },
            onCrossLinkToQuality = onCrossLinkToQuality,
        )
        Spacer(Modifier.height(WiomSpacing.sm))

        // ── §6.8 Pickup Fee Block (conditional) ──
        if (data.pickupFeeTotalPaise > 0) {
            PickupFeeBlock(
                data = data,
                expanded = pickupExpanded.value,
                onToggle = { pickupExpanded.value = !pickupExpanded.value },
            )
            Spacer(Modifier.height(WiomSpacing.sm))
        }

        // ── §6.9 Carry Fee Block (conditional) ──
        if (data.carryFeeTotalPaise > 0) {
            CarryFeeBlock(
                data = data,
                expanded = carryExpanded.value,
                onToggle = { carryExpanded.value = !carryExpanded.value },
            )
            Spacer(Modifier.height(WiomSpacing.sm))
        }

        // ── §6.10 अब तक की कमाई (always collapsed, always last) ──
        Spacer(Modifier.height(WiomSpacing.md))
        CumulativeBlock(
            data = data,
            expanded = cumulativeExpanded.value,
            onToggle = { cumulativeExpanded.value = !cumulativeExpanded.value },
        )
    }
}

// ── §6.3 Bonus At-Risk Banner (uses shared WiomBanner per Component Registry §2.5) ──

@Composable
private fun BonusAtRiskBanner(data: EarningsData) {
    val patternKey = when (data.atRiskMetric) {
        "SPEED" -> "earnings.banner.speedDegrading"
        "LATENCY" -> "earnings.banner.latencyDegrading"
        "BOTH" -> "earnings.banner.bothDegrading"
        else -> "earnings.banner.speedDegrading"
    }
    // Compose the two-line banner text — pattern + action — into a single string
    // since WiomBanner takes a single textHi field. Multi-line via newline.
    val patternText = WiomLabels.format(patternKey, mapOf("days" to data.daysBelowThreshold))
    val actionText = WiomLabels.get("earnings.banner.action")
    WiomBanner(
        banner = BannerData(
            type = "bonus_at_risk",
            severity = BannerSeverity.WARNING,
            textHi = "$patternText\n$actionText",
            textEn = "",
            dismissible = false,
        ),
    )
}

// ── §6.4 Comp State Banner (uses shared WiomBanner per Component Registry §2.5) ──

@Composable
private fun CompStateBanner(compState: String) {
    val (labelKey, severity) = when (compState) {
        "BONUS_SUSPENDED" -> "earnings.compState.bonusSuspended" to BannerSeverity.WARNING
        "FINANCIAL_HOLD" -> "earnings.compState.financialHold" to BannerSeverity.WARNING
        "PAYOUT_FROZEN" -> "earnings.compState.payoutFrozen" to BannerSeverity.CRITICAL
        else -> return
    }
    WiomBanner(
        banner = BannerData(
            type = "comp_state",
            severity = severity,
            textHi = WiomLabels.get(labelKey),
            textEn = "",
            dismissible = false,
        ),
    )
}

// ── §6.5 Cycle Summary Card (wallet-card standard: bordered + 4dp brand accent bar) ──

@Composable
private fun CycleSummaryCard(data: EarningsData) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .background(WiomColors.bgSurface, RoundedCornerShape(WiomRadius.card))
            .border(1.dp, WiomColors.strokePrimary, RoundedCornerShape(WiomRadius.card))
            .clip(RoundedCornerShape(WiomRadius.card)),
    ) {
        // 4dp left accent bar — brand pink (standard card format)
        Box(
            modifier = Modifier
                .width(4.dp)
                .fillMaxHeight()
                .background(WiomColors.brandPrimary),
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(WiomSpacing.md),
        ) {
            // Cycle label
            if (data.cycleLabel.isNotEmpty()) {
                Text(
                    text = data.cycleLabel,
                    style = WiomTextStyle.bodySmall,
                    color = WiomColors.textSecondary,
                )
                Spacer(Modifier.height(WiomSpacing.sm))
            }

        // कमाई — base + confirmed bonus
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(
                text = WiomLabels.get("earnings.cycleSummary.kamai"),
                style = WiomTextStyle.bodySmall,
                color = WiomColors.textSecondary,
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = data.baseTotalDisplay,
                    style = WiomTextStyle.body,
                    color = WiomColors.textPrimary,
                )
                if (data.rechargeCount > 0) {
                    Spacer(Modifier.width(WiomSpacing.xs))
                    Text(
                        text = WiomLabels.format(
                            "earnings.cycleSummary.rechargeDetail",
                            mapOf("count" to data.rechargeCount),
                        ),
                        style = WiomTextStyle.bodySmall,
                        color = WiomColors.textHint,
                    )
                }
            }
        }
        if (data.confirmedBonusTotalPaise > 0) {
            Spacer(Modifier.height(WiomSpacing.xs))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                Text(
                    text = "+${data.confirmedBonusTotalDisplay}",
                    style = WiomTextStyle.body,
                    color = WiomColors.textPrimary,
                )
                Spacer(Modifier.width(WiomSpacing.xs))
                Text(
                    text = WiomLabels.get("earnings.cycleSummary.bonusConfirmed"),
                    style = WiomTextStyle.bodySmall,
                    color = WiomColors.statePositive,
                )
            }
        }

        // pickup से (conditional)
        if (data.pickupFeeTotalPaise > 0) {
            Spacer(Modifier.height(WiomSpacing.xs))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(
                    text = WiomLabels.get("earnings.cycleSummary.pickupSe"),
                    style = WiomTextStyle.bodySmall,
                    color = WiomColors.textSecondary,
                )
                Text(
                    text = "+${data.pickupFeeTotalDisplay}",
                    style = WiomTextStyle.body,
                    color = WiomColors.textPrimary,
                )
            }
        }

        // carry fee (conditional)
        if (data.carryFeeTotalPaise > 0) {
            Spacer(Modifier.height(WiomSpacing.xs))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(
                    text = WiomLabels.get("earnings.cycleSummary.carryFee"),
                    style = WiomTextStyle.bodySmall,
                    color = WiomColors.textSecondary,
                )
                Text(
                    text = "−${data.carryFeeTotalDisplay}",
                    style = WiomTextStyle.body,
                    color = WiomColors.stateNegative,
                )
            }
        }

        // Divider + पक्की कमाई
        Spacer(Modifier.height(WiomSpacing.sm))
        HorizontalDivider(thickness = 0.5.dp, color = WiomColors.strokePrimary)
        Spacer(Modifier.height(WiomSpacing.sm))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(
                text = WiomLabels.get("earnings.cycleSummary.pakkiKamai"),
                style = WiomTextStyle.batchCount,
                color = WiomColors.textPrimary,
            )
            Text(
                text = data.confirmedNetDisplay,
                style = WiomTextStyle.batchCount,
                color = WiomColors.textPrimary,
            )
        }

        // Pending bonus line (if at least one window open)
        val hasOpenWindow = data.bonusWindows.any { it.status == "OPEN" }
        if (hasOpenWindow && data.compositeQualityState == "COMPLIANT") {
            Spacer(Modifier.height(WiomSpacing.sm))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = WiomLabels.get("earnings.cycleSummary.bonusPendingLabel"),
                    style = WiomTextStyle.body,
                    color = WiomColors.textHint,
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = WiomLabels.get("earnings.cycleSummary.bonusPendingValue"),
                        style = WiomTextStyle.body,
                        color = WiomColors.textHint,
                    )
                    Spacer(Modifier.width(WiomSpacing.xs))
                    Icon(
                        imageVector = Icons.Filled.AccessTime,
                        contentDescription = null,
                        tint = WiomColors.textHint,
                        modifier = Modifier.size(14.dp),
                    )
                }
            }
        }
        } // end Column (weight 1f)
    } // end Row (outer card with accent bar)
}

// ── §6.6 Base Earnings Block ──

@Composable
private fun BaseEarningsBlock(
    data: EarningsData,
    expanded: Boolean,
    onToggle: () -> Unit,
) {
    DrilldownBlock(
        title = WiomLabels.get("earnings.base.title"),
        trailingText = data.baseTotalDisplay,
        expanded = expanded,
        onToggle = onToggle,
    ) {
        if (data.rechargeCount > 0 && data.ratePerRechargeDisplay.isNotEmpty()) {
            Text(
                text = WiomLabels.format(
                    "earnings.base.rechargeDetail",
                    mapOf("count" to data.rechargeCount, "rate" to data.ratePerRechargeDisplay),
                ),
                style = WiomTextStyle.body,
                color = WiomColors.textPrimary,
            )
        }
        if (data.lastRechargeRelativeTime.isNotEmpty()) {
            Text(
                text = WiomLabels.format(
                    "earnings.base.lastRecharge",
                    mapOf(
                        "time" to data.lastRechargeRelativeTime,
                        "ref" to data.lastRechargeReferenceShort,
                    ),
                ),
                style = WiomTextStyle.bodySmall,
                color = WiomColors.textSecondary,
            )
        }
    }
}

// ── §6.7 Bonus Block (6 possible states) ──

@Composable
private fun BonusBlock(
    data: EarningsData,
    expanded: Boolean,
    onToggle: () -> Unit,
    howBonusWorksExpanded: Boolean,
    onHowBonusWorksToggle: () -> Unit,
    onCrossLinkToQuality: (() -> Unit)?,
) {
    // Compute the trailing text based on state
    val notEligible = data.compositeQualityState == "AT_RISK" ||
        data.compositeQualityState == "NON_COMPLIANT"
    val belowFloor = data.compositeQualityState == "COMPLIANT" &&
        data.networkQualityState == "BELOW_FLOOR"
    val hasConfirmedBonus = data.confirmedBonusTotalPaise > 0

    val trailing = when {
        notEligible -> WiomLabels.get("earnings.bonus.nahiMilega")
        belowFloor -> WiomLabels.get("earnings.bonus.abhiNahi")
        hasConfirmedBonus -> data.confirmedBonusTotalDisplay
        else -> WiomLabels.get("earnings.bonus.abhiTayNahi")
    }

    DrilldownBlock(
        title = WiomLabels.get("earnings.bonus.title"),
        trailingText = trailing,
        expanded = expanded,
        onToggle = onToggle,
    ) {
        when {
            notEligible -> {
                // NOT_ELIGIBLE state
                Text(
                    text = WiomLabels.get("earnings.bonus.notEligible.primary"),
                    style = WiomTextStyle.body,
                    color = WiomColors.stateNegative,
                )
                Spacer(Modifier.height(WiomSpacing.xs))
                if (onCrossLinkToQuality != null) {
                    Text(
                        text = WiomLabels.get("earnings.bonus.notEligible.link"),
                        style = WiomTextStyle.body,
                        color = WiomColors.brandPrimary,
                        modifier = Modifier.clickable { onCrossLinkToQuality() },
                    )
                }
            }
            belowFloor -> {
                // COMPLIANT but below bonus floor — calm improvement nudge
                Text(
                    text = WiomLabels.get("earnings.bonus.belowFloor.primary"),
                    style = WiomTextStyle.body,
                    color = WiomColors.textPrimary,
                )
                Spacer(Modifier.height(WiomSpacing.xs))
                Text(
                    text = WiomLabels.get("earnings.bonus.belowFloor.action"),
                    style = WiomTextStyle.bodySmall,
                    color = WiomColors.textSecondary,
                )
            }
            else -> {
                // Normal state — render window rows
                data.bonusWindows.forEachIndexed { index, window ->
                    if (index > 0) Spacer(Modifier.height(WiomSpacing.sm))
                    BonusWindowRow(
                        window = window,
                        bonusAtRisk = data.bonusAtRisk,
                        atRiskMetric = data.atRiskMetric,
                    )
                }
            }
        }

        // "Bonus कब कितना मिलता है?" — always present, collapsed by default
        Spacer(Modifier.height(WiomSpacing.md))
        DrilldownBlock(
            title = WiomLabels.get("earnings.bonus.howItWorks.title"),
            titleStyle = WiomTextStyle.body,
            titleColor = WiomColors.textSecondary,
            expanded = howBonusWorksExpanded,
            onToggle = onHowBonusWorksToggle,
        ) {
            HowBonusWorksContent(data = data, onCrossLinkToQuality = onCrossLinkToQuality)
        }
    }
}

@Composable
private fun BonusWindowRow(
    window: BonusWindow,
    bonusAtRisk: Boolean,
    atRiskMetric: String,
) {
    // Accent color by state: green if confirmed, orange if at-risk, gray if open
    val accentColor = when {
        window.status == "CONFIRMED" -> WiomColors.statePositive
        window.status == "OPEN" && bonusAtRisk -> WiomColors.stateWarning
        else -> WiomColors.accentDefault
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .background(WiomColors.bgSurface, RoundedCornerShape(WiomRadius.card))
            .border(1.dp, WiomColors.strokePrimary, RoundedCornerShape(WiomRadius.card))
            .clip(RoundedCornerShape(WiomRadius.card)),
    ) {
        // 4dp left accent bar — state-colored (standard card format)
        Box(
            modifier = Modifier
                .width(4.dp)
                .fillMaxHeight()
                .background(accentColor),
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(WiomSpacing.md),
        ) {
        // Top line: date range + status
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = window.rangeDisplay,
                style = WiomTextStyle.body,
                color = WiomColors.textPrimary,
            )
            if (window.status == "OPEN") {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = WiomLabels.get("earnings.bonus.windowPending"),
                        style = WiomTextStyle.body,
                        color = WiomColors.textHint,
                    )
                    Spacer(Modifier.width(WiomSpacing.xs))
                    Icon(
                        imageVector = Icons.Filled.AccessTime,
                        contentDescription = null,
                        tint = WiomColors.textHint,
                        modifier = Modifier.size(14.dp),
                    )
                }
            }
        }

        if (window.status == "CONFIRMED" && window.totalPayoutDisplay != null) {
            // Confirmed formula
            Spacer(Modifier.height(WiomSpacing.xs))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = WiomLabels.format(
                        "earnings.bonus.windowConfirmedFormula",
                        mapOf<String, Any>(
                            "tier" to WiomLabels.get(tierLabelKey(window.tierLabel)),
                            "count" to window.rechargeCount,
                            "rate" to window.ratePerRechargeDisplay,
                            "total" to (window.totalPayoutDisplay ?: ""),
                        ),
                    ),
                    style = WiomTextStyle.body,
                    color = WiomColors.textPrimary,
                )
                Spacer(Modifier.width(WiomSpacing.xs))
                StateIcon(stateType = "COMPLIANT", size = 14.dp)
            }
        } else if (window.status == "OPEN" && bonusAtRisk) {
            // At-risk warning
            Spacer(Modifier.height(WiomSpacing.xs))
            val atRiskKey = when (atRiskMetric) {
                "SPEED" -> "earnings.bonus.atRisk.speed"
                "LATENCY" -> "earnings.bonus.atRisk.latency"
                "BOTH" -> "earnings.bonus.atRisk.both"
                else -> "earnings.bonus.atRisk.speed"
            }
            Text(
                text = WiomLabels.get(atRiskKey),
                style = WiomTextStyle.bodySmall,
                color = WiomColors.stateWarning,
            )
            Text(
                text = WiomLabels.get("earnings.bonus.atRisk.action"),
                style = WiomTextStyle.bodySmall,
                color = WiomColors.stateWarning,
            )
        }
        } // end Column (weight 1f)
    } // end Row (outer card with accent bar)
}

private fun tierLabelKey(tier: String): String = when (tier) {
    "BASE" -> "earnings.bonus.tier.base"
    "GOOD" -> "earnings.bonus.tier.good"
    "EXCELLENT" -> "earnings.bonus.tier.excellent"
    else -> "earnings.bonus.tier.base"
}

@Composable
private fun HowBonusWorksContent(
    data: EarningsData,
    onCrossLinkToQuality: (() -> Unit)?,
) {
    Text(
        text = WiomLabels.get("earnings.bonus.howItWorks.intro"),
        style = WiomTextStyle.body,
        color = WiomColors.textPrimary,
    )
    Spacer(Modifier.height(WiomSpacing.sm))
    // Tier rate lines
    if (data.bonusRateBasePerRecharge.isNotEmpty()) {
        Text(
            text = WiomLabels.format(
                "earnings.bonus.howItWorks.tierLine",
                mapOf(
                    "tier" to WiomLabels.get("earnings.bonus.tier.base"),
                    "rate" to data.bonusRateBasePerRecharge,
                ),
            ),
            style = WiomTextStyle.body,
            color = WiomColors.textPrimary,
        )
    }
    if (data.bonusRateGoodPerRecharge.isNotEmpty()) {
        Text(
            text = WiomLabels.format(
                "earnings.bonus.howItWorks.tierLine",
                mapOf(
                    "tier" to WiomLabels.get("earnings.bonus.tier.good"),
                    "rate" to data.bonusRateGoodPerRecharge,
                ),
            ),
            style = WiomTextStyle.body,
            color = WiomColors.textPrimary,
        )
    }
    if (data.bonusRateExcellentPerRecharge.isNotEmpty()) {
        Text(
            text = WiomLabels.format(
                "earnings.bonus.howItWorks.tierLine",
                mapOf(
                    "tier" to WiomLabels.get("earnings.bonus.tier.excellent"),
                    "rate" to data.bonusRateExcellentPerRecharge,
                ),
            ),
            style = WiomTextStyle.body,
            color = WiomColors.textPrimary,
        )
    }
    Spacer(Modifier.height(WiomSpacing.sm))
    Text(
        text = WiomLabels.get("earnings.bonus.howItWorks.requirementsTitle"),
        style = WiomTextStyle.body,
        color = WiomColors.textSecondary,
    )
    Text(
        text = "· " + WiomLabels.get("earnings.bonus.howItWorks.req1"),
        style = WiomTextStyle.bodySmall,
        color = WiomColors.textSecondary,
    )
    Text(
        text = "· " + WiomLabels.get("earnings.bonus.howItWorks.req2"),
        style = WiomTextStyle.bodySmall,
        color = WiomColors.textSecondary,
    )
    if (onCrossLinkToQuality != null) {
        Spacer(Modifier.height(WiomSpacing.sm))
        Text(
            text = WiomLabels.get("earnings.bonus.howItWorks.qualityLink"),
            style = WiomTextStyle.body,
            color = WiomColors.brandPrimary,
            modifier = Modifier.clickable { onCrossLinkToQuality() },
        )
    }
}

// ── §6.8 Pickup Fee Block ──

@Composable
private fun PickupFeeBlock(
    data: EarningsData,
    expanded: Boolean,
    onToggle: () -> Unit,
) {
    DrilldownBlock(
        title = WiomLabels.get("earnings.pickup.title"),
        trailingText = "+${data.pickupFeeTotalDisplay}",
        expanded = expanded,
        onToggle = onToggle,
    ) {
        if (data.pickupCount > 0) {
            Text(
                text = WiomLabels.format(
                    "earnings.pickup.detail",
                    mapOf("count" to data.pickupCount, "rate" to data.pickupRateDisplay),
                ),
                style = WiomTextStyle.body,
                color = WiomColors.textPrimary,
            )
        }
        if (data.lastPickupDate.isNotEmpty()) {
            Text(
                text = WiomLabels.format(
                    "earnings.pickup.lastPickup",
                    mapOf("date" to data.lastPickupDate),
                ),
                style = WiomTextStyle.bodySmall,
                color = WiomColors.textSecondary,
            )
        }
    }
}

// ── §6.9 Carry Fee Block ──

@Composable
private fun CarryFeeBlock(
    data: EarningsData,
    expanded: Boolean,
    onToggle: () -> Unit,
) {
    DrilldownBlock(
        title = WiomLabels.get("earnings.carryFee.title"),
        trailingText = "−${data.carryFeeTotalDisplay}",
        expanded = expanded,
        onToggle = onToggle,
    ) {
        for (item in data.carryFeeLineItems) {
            Text(
                text = WiomLabels.format(
                    "earnings.carryFee.lineItem",
                    mapOf(
                        "count" to item.deviceCount,
                        "rate" to item.ratePerDayDisplay,
                        "days" to item.days,
                        "total" to item.lineTotalDisplay,
                    ),
                ),
                style = WiomTextStyle.body,
                color = WiomColors.textPrimary,
            )
            if (item.deviceIdsCompact.isNotEmpty()) {
                Text(
                    text = item.deviceIdsCompact,
                    style = WiomTextStyle.bodySmall,
                    color = WiomColors.textHint,
                )
            }
        }
        // Note: deviceLink cross-link to NetBox module deferred — NetBox is drawer module,
        // not a chip drilldown. Flagged in TODO_V2_Features.md EA-V2-01.
    }
}

// ── §6.10 अब तक की कमाई ──

@Composable
private fun CumulativeBlock(
    data: EarningsData,
    expanded: Boolean,
    onToggle: () -> Unit,
) {
    DrilldownBlock(
        title = WiomLabels.get("earnings.cumulative.title"),
        trailingText = data.cumulativeNetDisplay,
        titleStyle = WiomTextStyle.body,
        titleColor = WiomColors.textSecondary,
        expanded = expanded,
        onToggle = onToggle,
    ) {
        if (data.monthsActive > 0) {
            Text(
                text = WiomLabels.format(
                    "earnings.cumulative.monthsActive",
                    mapOf("months" to data.monthsActive),
                ),
                style = WiomTextStyle.bodySmall,
                color = WiomColors.textHint,
            )
            Spacer(Modifier.height(WiomSpacing.xs))
            HorizontalDivider(thickness = 0.5.dp, color = WiomColors.strokePrimary)
            Spacer(Modifier.height(WiomSpacing.xs))
        }
        for (month in data.cumulativeMonthly) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = WiomSpacing.xxs),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = month.monthLabel,
                    style = WiomTextStyle.body,
                    color = WiomColors.textPrimary,
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = month.netDisplay,
                        style = WiomTextStyle.body,
                        color = WiomColors.textPrimary,
                    )
                    if (month.confirmed) {
                        Spacer(Modifier.width(WiomSpacing.xs))
                        StateIcon(stateType = "COMPLIANT", size = 12.dp)
                    }
                }
            }
        }
    }
}
