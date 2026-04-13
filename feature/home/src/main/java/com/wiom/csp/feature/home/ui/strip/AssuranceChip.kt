package com.wiom.csp.feature.home.ui.strip

import androidx.compose.foundation.border
import com.wiom.csp.core.common.composables.StateIcon
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CurrencyRupee
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.wiom.csp.core.common.labels.WiomLabels
import com.wiom.csp.core.common.theme.WiomColors
import com.wiom.csp.core.common.theme.WiomRadius
import com.wiom.csp.core.common.theme.WiomSpacing
import com.wiom.csp.core.common.theme.WiomTextStyle
import com.wiom.csp.core.model.AssuranceChipData
import com.wiom.csp.core.model.ChipValueType

@Composable
fun AssuranceChip(
    chip: AssuranceChipData,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val label = WiomLabels.get(chip.labelKey)
    val a11yDesc = "$label: ${chip.primaryValue}. ${WiomLabels.get("a11y.chipTapHint")}"

    Surface(
        modifier = modifier
            .clickable(onClick = onClick)
            .border(1.dp, WiomColors.strokePrimary, RoundedCornerShape(WiomRadius.chip))
            .semantics { contentDescription = a11yDesc },
        color = WiomColors.bgSurface,
        shape = RoundedCornerShape(WiomRadius.chip),
    ) {
        Column(
            modifier = Modifier.padding(WiomSpacing.md),
        ) {
            // Icon + label row
            Row(verticalAlignment = Alignment.CenterVertically) {
                val icon = when (chip.iconName) {
                    "link" -> Icons.Filled.Link
                    "shield" -> Icons.Filled.Shield
                    "currency_rupee" -> Icons.Filled.CurrencyRupee
                    "location_on" -> Icons.Filled.LocationOn
                    else -> Icons.Filled.Link
                }
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = WiomColors.textSecondary,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = label,
                    style = WiomTextStyle.chipLabel,
                    color = WiomColors.textSecondary,
                    modifier = Modifier.padding(start = WiomSpacing.xs),
                )
            }

            // Row 2: Value + secondary inline
            when (chip.valueType) {
                ChipValueType.NUMBER, ChipValueType.CURRENCY -> {
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        modifier = Modifier.padding(top = WiomSpacing.xs),
                    ) {
                        Text(
                            text = chip.primaryValue,
                            style = WiomTextStyle.chipValue,
                            color = WiomColors.textPrimary,
                        )
                        val secondary = chip.secondaryValue
                        if (!secondary.isNullOrEmpty()) {
                            Text(
                                text = " $secondary",
                                style = WiomTextStyle.bodySmall,
                                color = WiomColors.textSecondary,
                                modifier = Modifier.padding(bottom = WiomSpacing.xxs),
                            )
                        }
                    }
                }
                ChipValueType.STATE -> {
                    // Q-CHIP-OVERRIDE-01: Quality chip shows icon + count when degraded
                    val state = chip.stateType ?: "COMPLIANT"
                    val showCount = chip.failingMetricCount > 0 &&
                        state in listOf("AT_RISK", "NON_COMPLIANT")
                    if (showCount) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(top = WiomSpacing.xs),
                        ) {
                            StateIcon(stateType = state, size = 20.dp)
                            val countColor = when (state) {
                                "NON_COMPLIANT" -> WiomColors.stateNegative
                                else -> WiomColors.stateWarning
                            }
                            Text(
                                text = "${chip.failingMetricCount} ${WiomLabels.get("quality.chip.issues")}",
                                style = WiomTextStyle.bodySmall,
                                color = countColor,
                                modifier = Modifier.padding(start = WiomSpacing.xs),
                            )
                        }
                    } else {
                        StateIcon(
                            stateType = state,
                            modifier = Modifier.padding(top = WiomSpacing.xs),
                        )
                    }
                }
            }
        }
    }
}
