package com.wiom.csp.feature.wallet.ui.components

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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Warning
import androidx.compose.runtime.getValue
import androidx.compose.ui.draw.rotate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.wiom.csp.core.common.labels.WiomLabels
import com.wiom.csp.core.common.theme.WiomColors
import com.wiom.csp.core.common.theme.WiomComponent
import com.wiom.csp.core.common.theme.WiomElevation
import com.wiom.csp.core.common.theme.WiomRadius
import com.wiom.csp.core.common.theme.WiomSpacing
import com.wiom.csp.core.common.theme.WiomTextStyle
import com.wiom.csp.core.model.wallet.BonusStatus
import com.wiom.csp.core.model.wallet.CashStatus
import com.wiom.csp.core.model.wallet.LedgerEntry
import com.wiom.csp.core.model.wallet.TransactionDirection
import com.wiom.csp.core.model.wallet.WalletState

// ── State Banner (§5.2, §6.1, §7.1, §8.1) ──

@Composable
fun StateBanner(
    state: WalletState,
    reasonText: String,
    stateSince: String,
    modifier: Modifier = Modifier,
) {
    val (bg, textColor, icon) = when (state) {
        WalletState.ACTIVE -> Triple(WiomColors.bgPositive, WiomColors.statePositive, Icons.Filled.CheckCircle)
        WalletState.HOLD -> Triple(WiomColors.bgWarning, WiomColors.stateWarning, Icons.Filled.Warning)
        WalletState.FROZEN -> Triple(WiomColors.bgNegative, WiomColors.stateNegative, Icons.Filled.Error)
        WalletState.SETTLING -> Triple(WiomColors.bgNegative, WiomColors.stateNegative, Icons.Filled.Error)
        WalletState.CLOSED -> Triple(WiomColors.bgSecondary, WiomColors.textSecondary, Icons.Filled.Error)
    }

    val stateLabel = when (state) {
        WalletState.ACTIVE -> WiomLabels.get("wallet.state.active")
        WalletState.HOLD -> "${WiomLabels.get("wallet.state.hold")} \u00B7 $stateSince"
        WalletState.FROZEN -> "${WiomLabels.get("wallet.state.frozen")} \u00B7 $stateSince"
        WalletState.SETTLING -> WiomLabels.get("wallet.state.settling")
        WalletState.CLOSED -> WiomLabels.get("wallet.state.closed")
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(bg, RoundedCornerShape(WiomRadius.chip))
            .heightIn(min = WiomComponent.bannerMinHeight)
            .padding(WiomSpacing.sm)
            .semantics { contentDescription = "$stateLabel, $reasonText" },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = textColor,
            modifier = Modifier.size(WiomComponent.bannerIconSize),
        )
        Spacer(Modifier.width(WiomSpacing.sm))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stateLabel,
                style = WiomTextStyle.bannerText,
                color = textColor,
            )
            if (reasonText.isNotEmpty()) {
                Text(
                    text = reasonText,
                    style = WiomTextStyle.bodySmall,
                    color = textColor,
                )
            }
        }
    }
}

// ── Transaction Row (Rendering §13) ──

@Composable
fun TransactionRow(
    entry: LedgerEntry,
    onTap: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val amountColor = if (entry.direction == TransactionDirection.CREDIT) {
        WiomColors.statePositive
    } else {
        WiomColors.stateNegative
    }

    // ENG-10 fix: chevron affordance indicates row is expandable.
    // Rotates 180° when expanded. Per Component Registry §2.15 Expand Disclosure.
    val chevronRotation by animateFloatAsState(
        targetValue = if (entry.isExpanded) 180f else 0f,
        animationSpec = tween(durationMillis = 200),
        label = "transaction_row_chevron",
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onTap)
            .padding(vertical = WiomSpacing.sm)
            .semantics { contentDescription = WiomLabels.get("ledger.row.detailTap") },
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                // ENG-11 fix: entry.typeLabel holds a label KEY (e.g. "ledger.type.BASE_PAYOUT").
                // Resolve via WiomLabels.get. Missing keys show [key] in debug (WiomLabels v1.1).
                text = WiomLabels.get(entry.typeLabel),
                style = WiomTextStyle.body,
                color = WiomColors.textPrimary,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = entry.amountDisplay,
                style = WiomTextStyle.batchCount,
                color = amountColor,
            )
            Spacer(Modifier.width(WiomSpacing.xs))
            Icon(
                imageVector = Icons.Filled.ExpandMore,
                contentDescription = if (entry.isExpanded) "Collapse details" else "Expand details",
                tint = WiomColors.textHint,
                modifier = Modifier
                    .size(20.dp)
                    .rotate(chevronRotation),
            )
        }

        Spacer(Modifier.height(WiomSpacing.xxs))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = entry.occurredAtDisplay,
                style = WiomTextStyle.bodySmall,
                color = WiomColors.textHint,
            )
            if (entry.referenceDisplay != null) {
                Text(
                    text = " \u00B7 ${entry.referenceDisplay}",
                    style = WiomTextStyle.bodySmall,
                    color = WiomColors.textHint,
                )
            }
            entry.withdrawalOutcomeKey?.let { outcomeKey ->
                Spacer(Modifier.width(WiomSpacing.xs))
                WithdrawalOutcomePill(
                    outcomeKey = outcomeKey,
                    outcome = entry.withdrawalOutcome ?: "",
                )
            }
        }

        // Expanded detail (C2)
        if (entry.isExpanded) {
            Spacer(Modifier.height(WiomSpacing.sm))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(WiomColors.bgScreen, RoundedCornerShape(WiomRadius.chip))
                    .padding(WiomSpacing.sm),
            ) {
                entry.sourceEventRef?.let { ref ->
                    DetailRow(label = "Source", value = ref)
                }
                entry.netboxId?.let { id ->
                    DetailRow(label = "NetBox", value = id)
                }
                entry.correctionRef?.let { ref ->
                    DetailRow(label = "Correction", value = ref)
                }
                entry.walletBalanceAfterDisplay?.let { balance ->
                    DetailRow(label = "Balance after", value = balance)
                }
            }
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = WiomSpacing.xxs),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(text = label, style = WiomTextStyle.bodySmall, color = WiomColors.textSecondary)
        Text(text = value, style = WiomTextStyle.bodySmall, color = WiomColors.textPrimary)
    }
}

// ── Withdrawal Outcome Pill ──

@Composable
fun WithdrawalOutcomePill(outcomeKey: String, outcome: String) {
    val (bg, textColor, icon) = when (outcome) {
        "COMPLETED" -> Triple(WiomColors.bgPositive, WiomColors.statePositive, Icons.Filled.Check)
        "FAILED" -> Triple(WiomColors.bgNegative, WiomColors.stateNegative, Icons.Filled.Error)
        else -> Triple(WiomColors.bgSecondary, WiomColors.textSecondary, Icons.Filled.Error)
    }

    Row(
        modifier = Modifier
            .background(bg, RoundedCornerShape(WiomRadius.chip))
            .padding(horizontal = WiomSpacing.xs, vertical = WiomSpacing.xxs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = textColor,
            modifier = Modifier.size(12.dp),
        )
        Spacer(Modifier.width(WiomSpacing.xxs))
        Text(
            text = WiomLabels.get(outcomeKey),
            style = WiomTextStyle.chipLabel,
            color = textColor,
        )
    }
}

// ── Cash Status Pill (§12.2) ──

@Composable
fun CashStatusPill(status: CashStatus, label: String) {
    val (bg, textColor, icon) = when (status) {
        CashStatus.PENDING_SETTLEMENT -> Triple(WiomColors.bgWarning, WiomColors.stateWarning, Icons.Filled.AccessTime)
        CashStatus.SETTLED -> Triple(WiomColors.bgPositive, WiomColors.statePositive, Icons.Filled.Check)
    }

    Row(
        modifier = Modifier
            .background(bg, RoundedCornerShape(WiomRadius.chip))
            .padding(horizontal = WiomSpacing.xs, vertical = WiomSpacing.xxs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = textColor,
            modifier = Modifier.size(12.dp),
        )
        Spacer(Modifier.width(WiomSpacing.xxs))
        Text(text = WiomLabels.get(label), style = WiomTextStyle.chipLabel, color = textColor)
    }
}

// ── Bonus Chip (§4.2 cycle card) ──

@Composable
fun BonusChip(status: BonusStatus) {
    val (bg, textColor, key) = when (status) {
        BonusStatus.PROVISIONAL -> Triple(WiomColors.bgWarning, WiomColors.stateWarning, "wallet.badge.bonusProvisional")
        BonusStatus.FINAL -> Triple(WiomColors.bgPositive, WiomColors.statePositive, "wallet.badge.bonusFinal")
        BonusStatus.NOT_ELIGIBLE -> Triple(WiomColors.bgNegative, WiomColors.stateNegative, "wallet.badge.bonusNotEligible")
        BonusStatus.NOT_EVALUABLE -> Triple(WiomColors.bgSecondary, WiomColors.textSecondary, "wallet.badge.bonusNotEvaluable")
    }

    Text(
        text = WiomLabels.get(key),
        style = WiomTextStyle.chipLabel,
        color = textColor,
        modifier = Modifier
            .background(bg, RoundedCornerShape(WiomRadius.chip))
            .padding(horizontal = WiomSpacing.xs, vertical = WiomSpacing.xxs),
    )
}

// ── Eligibility Line (§4.1) ──

@Composable
fun EligibilityLine(
    text: String,
    isOk: Boolean,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (isOk) {
            Icon(
                imageVector = Icons.Filled.Check,
                contentDescription = null,
                tint = WiomColors.statePositive,
                modifier = Modifier.size(16.dp),
            )
            Spacer(Modifier.width(WiomSpacing.xs))
        }
        Text(
            text = text,
            style = WiomTextStyle.body,
            color = WiomColors.textPrimary,
        )
    }
}

// ── Liability Strip (§4.1) ──

@Composable
fun LiabilityStrip(
    liabilityDisplay: String,
    explainerText: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(WiomColors.bgWarning, RoundedCornerShape(WiomRadius.chip))
            .padding(WiomSpacing.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "$liabilityDisplay liability \u00B7 $explainerText",
            style = WiomTextStyle.bodySmall,
            color = WiomColors.stateWarning,
        )
    }
}

// ── Primary CTA Button ──

@Composable
fun WalletPrimaryCta(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false,
) {
    Button(
        onClick = onClick,
        enabled = enabled && !isLoading,
        modifier = modifier
            .fillMaxWidth()
            .height(WiomComponent.ctaHeight),
        shape = RoundedCornerShape(WiomRadius.cta),
        colors = ButtonDefaults.buttonColors(
            containerColor = WiomColors.brandPrimary,
            contentColor = WiomColors.textOnBrand,
            disabledContainerColor = WiomColors.bgDisabled,
            disabledContentColor = WiomColors.textHint,
        ),
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                color = WiomColors.textOnBrand,
                strokeWidth = 2.dp,
            )
        } else {
            Text(text = text, style = WiomTextStyle.cta)
        }
    }
}

// ── Secondary CTA Button ──

@Composable
fun WalletSecondaryCta(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isDestructive: Boolean = false,
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(WiomComponent.ctaHeight - 4.dp),
        shape = RoundedCornerShape(WiomRadius.cta),
        colors = ButtonDefaults.buttonColors(
            containerColor = WiomColors.brandTint,
            contentColor = WiomColors.brandPrimary,
        ),
        border = if (isDestructive) {
            androidx.compose.foundation.BorderStroke(1.dp, WiomColors.stateNegative)
        } else {
            null
        },
    ) {
        Text(text = text, style = WiomTextStyle.ctaSecondary)
    }
}

// ── Wallet Card Container ──

@Composable
fun WalletCard(
    modifier: Modifier = Modifier,
    accentColor: Color = WiomColors.accentDefault,
    content: @Composable () -> Unit,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .background(WiomColors.bgSurface, RoundedCornerShape(WiomRadius.card))
            .border(WiomElevation.cardBorderWidth, WiomColors.strokePrimary, RoundedCornerShape(WiomRadius.card))
            .clip(RoundedCornerShape(WiomRadius.card)),
    ) {
        Box(
            modifier = Modifier
                .width(WiomElevation.accentBorderWidth)
                .fillMaxHeight()
                .background(accentColor),
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(WiomSpacing.md),
        ) {
            content()
        }
    }
}

// ── Success Screen (Rendering §7) ──

@Composable
fun SuccessScreen(
    amountDisplay: String,
    subtitle: String,
    details: List<Pair<String, String>>,
    ctaText: String,
    onCtaClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(WiomSpacing.lg),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(48.dp))

        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(WiomColors.statePositive),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Filled.Check,
                contentDescription = null,
                tint = WiomColors.textInverse,
                modifier = Modifier.size(32.dp),
            )
        }

        Spacer(Modifier.height(WiomSpacing.lg))

        Text(
            text = amountDisplay,
            style = WiomTextStyle.chipValue,
            color = WiomColors.textPrimary,
            textAlign = TextAlign.Center,
        )

        Spacer(Modifier.height(WiomSpacing.sm))

        Text(
            text = subtitle,
            style = WiomTextStyle.body,
            color = WiomColors.textSecondary,
            textAlign = TextAlign.Center,
        )

        Spacer(Modifier.height(WiomSpacing.md))

        details.forEach { (label, value) ->
            Text(
                text = "$label: $value",
                style = WiomTextStyle.bodySmall,
                color = WiomColors.textHint,
                textAlign = TextAlign.Center,
            )
        }

        Spacer(Modifier.height(WiomSpacing.xl))

        WalletSecondaryCta(
            text = ctaText,
            onClick = onCtaClick,
        )
    }
}

// ── Info Strip (§9 Admin) ──

@Composable
fun InfoStrip(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text,
        style = WiomTextStyle.bodySmall,
        color = WiomColors.textSecondary,
        modifier = modifier
            .fillMaxWidth()
            .background(WiomColors.bgSecondary, RoundedCornerShape(WiomRadius.chip))
            .padding(horizontal = WiomSpacing.md, vertical = WiomSpacing.sm),
    )
}

// ── Error Banner (§14.5) ──

@Composable
fun ErrorBanner(
    errorKey: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = WiomComponent.bannerMinHeight)
            .background(WiomColors.bgNegative, RoundedCornerShape(WiomRadius.chip))
            .padding(WiomSpacing.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Filled.Warning,
            contentDescription = null,
            tint = WiomColors.stateNegative,
            modifier = Modifier.size(WiomComponent.bannerIconSize),
        )
        Spacer(Modifier.width(WiomSpacing.sm))
        Text(
            text = WiomLabels.get(errorKey),
            style = WiomTextStyle.bannerText,
            color = WiomColors.stateNegative,
        )
    }
}

// ── Shimmer Placeholder Card ──

@Composable
fun ShimmerCard(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(WiomColors.bgSurface, RoundedCornerShape(WiomRadius.card))
            .border(WiomElevation.cardBorderWidth, WiomColors.strokePrimary, RoundedCornerShape(WiomRadius.card))
            .padding(WiomSpacing.lg),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(0.4f)
                .height(16.dp)
                .background(WiomColors.bgSecondary, RoundedCornerShape(WiomRadius.chip)),
        )
        Spacer(Modifier.height(WiomSpacing.md))
        Box(
            modifier = Modifier
                .fillMaxWidth(0.6f)
                .height(24.dp)
                .background(WiomColors.bgSecondary, RoundedCornerShape(WiomRadius.chip)),
        )
        Spacer(Modifier.height(WiomSpacing.md))
        Box(
            modifier = Modifier
                .fillMaxWidth(0.8f)
                .height(14.dp)
                .background(WiomColors.bgSecondary, RoundedCornerShape(WiomRadius.chip)),
        )
        Spacer(Modifier.height(WiomSpacing.lg))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(WiomComponent.ctaHeight)
                .background(WiomColors.bgSecondary, RoundedCornerShape(WiomRadius.cta)),
        )
    }
}

// ── Transaction Row Divider ──

@Composable
fun TransactionDivider() {
    Divider(
        color = WiomColors.strokePrimary,
        thickness = WiomElevation.cardBorderWidth,
        modifier = Modifier.padding(vertical = WiomSpacing.xxs),
    )
}
