package com.wiom.csp.feature.recharge.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.wiom.csp.core.common.labels.WiomLabels
import com.wiom.csp.core.common.theme.WiomColors
import com.wiom.csp.core.common.theme.WiomRadius
import com.wiom.csp.core.common.theme.WiomSpacing
import com.wiom.csp.core.common.theme.WiomTextStyle
import com.wiom.csp.core.model.recharge.RechargeCustomer

/**
 * Customer card for the recharge list — redesigned to match csp-5-features-v2 Phase 0
 * acknowledgment flow. Layout:
 *
 *   ┌───────────────────────────────────────────────┐
 *   │  Name (bold, 16sp)                      [ ☐ ] │
 *   │                                                │
 *   │  📞  *****34210     💻  WM-D-78901             │
 *   │  फोन नंबर           डिवाइस ID                  │
 *   │                                                │
 *   │  ⚡  100 Mbps       👤  WIOM-1001              │
 *   │  स्पीड              यूज़र नेम                    │
 *   └───────────────────────────────────────────────┘
 *
 * Selected state: 1.5dp brandSecondary (#443152) border.
 * Unselected state: 1dp strokePrimary border.
 */
@Composable
fun RechargeCustomerCard(
    customer: RechargeCustomer,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val borderColor =
        if (customer.isChecked) WiomColors.brandSecondary else WiomColors.strokePrimary
    val borderWidth = if (customer.isChecked) 1.5.dp else 1.dp
    val shape = RoundedCornerShape(WiomRadius.card)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(WiomColors.bgSurface)
            .border(width = borderWidth, color = borderColor, shape = shape)
            .clickable { onCheckedChange(!customer.isChecked) }
            .padding(WiomSpacing.lg),
        verticalAlignment = Alignment.Top,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            // ── Name ──
            Text(
                text = customer.customerName,
                style = WiomTextStyle.headerTitle,
                color = WiomColors.textPrimary,
            )

            Spacer(modifier = Modifier.height(WiomSpacing.md))

            // ── Row 1: Phone + Device ID ──
            Row(modifier = Modifier.fillMaxWidth()) {
                LabeledField(
                    icon = Icons.Default.Phone,
                    value = maskPhone(customer.customerPhone),
                    label = WiomLabels.get("recharge.card.label.phone"),
                    modifier = Modifier.weight(1f),
                )
                LabeledField(
                    icon = Icons.Default.Devices,
                    value = customer.deviceId,
                    label = WiomLabels.get("recharge.card.label.deviceId"),
                    modifier = Modifier.weight(1f),
                )
            }

            Spacer(modifier = Modifier.height(WiomSpacing.sm))

            // ── Row 2: Speed + Identifier (as User name) ──
            Row(modifier = Modifier.fillMaxWidth()) {
                LabeledField(
                    icon = Icons.Default.Speed,
                    value = WiomLabels.format(
                        "recharge.speed.mbps",
                        mapOf("speed" to customer.speedLimit),
                    ),
                    label = WiomLabels.get("recharge.card.label.speed"),
                    modifier = Modifier.weight(1f),
                )
                LabeledField(
                    icon = Icons.Default.Person,
                    value = customer.identifier,
                    label = WiomLabels.get("recharge.card.label.identifier"),
                    modifier = Modifier.weight(1f),
                )
            }
        }

        Spacer(modifier = Modifier.width(WiomSpacing.md))

        Checkbox(
            checked = customer.isChecked,
            onCheckedChange = onCheckedChange,
            colors = CheckboxDefaults.colors(
                checkedColor = WiomColors.brandPrimary,
                uncheckedColor = WiomColors.textHint,
            ),
        )
    }
}

@Composable
private fun LabeledField(
    icon: ImageVector,
    value: String,
    label: String,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = WiomColors.textHint,
                modifier = Modifier.size(14.dp),
            )
            Spacer(modifier = Modifier.width(WiomSpacing.xs))
            Text(
                text = value,
                style = WiomTextStyle.body,
                color = WiomColors.textPrimary,
            )
        }
        Text(
            text = label,
            style = WiomTextStyle.bodySmall,
            color = WiomColors.textHint,
        )
    }
}

private fun maskPhone(phone: String): String {
    val digits = phone.filter { it.isDigit() }
    val last5 = if (digits.length >= 5) digits.takeLast(5) else digits
    return "*****$last5"
}

@Composable
fun LoadingScreen(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center,
    ) {
        CircularProgressIndicator(color = WiomColors.brandPrimary)
    }
}

@Composable
fun ErrorScreen(
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Default.Info,
                contentDescription = null,
                modifier = Modifier.size(48.dp),
                tint = WiomColors.textSecondary,
            )
            Spacer(modifier = Modifier.height(WiomSpacing.md))
            Text(
                text = WiomLabels.get("recharge.error.title"),
                style = WiomTextStyle.body,
                color = WiomColors.textPrimary,
            )
            Spacer(modifier = Modifier.height(WiomSpacing.sm))
            Text(
                text = WiomLabels.get("recharge.error.retry"),
                style = WiomTextStyle.bodySmall,
                color = WiomColors.brandPrimary,
                modifier = Modifier.clickable { onRetry() },
            )
        }
    }
}

@Composable
fun EmptyState(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = WiomLabels.get("recharge.empty"),
            style = WiomTextStyle.body,
            color = WiomColors.textSecondary,
        )
    }
}
