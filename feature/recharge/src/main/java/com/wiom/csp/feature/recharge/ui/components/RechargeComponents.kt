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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.wiom.csp.core.common.labels.WiomLabels
import com.wiom.csp.core.common.theme.WiomColors
import com.wiom.csp.core.common.theme.WiomRadius
import com.wiom.csp.core.common.theme.WiomSpacing
import com.wiom.csp.core.common.theme.WiomTextStyle
import com.wiom.csp.core.model.recharge.RechargeCustomer
import java.time.Duration
import java.time.Instant

/**
 * Customer card for the recharge list — mirrors GetPaidCustomerCardWidget from Flutter.
 * Shows customer details, speed badge, pending-since time, and checkbox.
 */
@Composable
fun RechargeCustomerCard(
    customer: RechargeCustomer,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val borderColor = if (customer.isChecked) WiomColors.brandSelection else WiomColors.bgSecondary

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = WiomSpacing.md, vertical = WiomSpacing.xs)
            .border(
                width = 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(WiomRadius.card),
            )
            .clickable { onCheckedChange(!customer.isChecked) },
        colors = CardDefaults.cardColors(containerColor = WiomColors.bgSurface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        shape = RoundedCornerShape(WiomRadius.card),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(WiomSpacing.md),
            verticalAlignment = Alignment.Top,
        ) {
            // Checkbox
            Checkbox(
                checked = customer.isChecked,
                onCheckedChange = onCheckedChange,
                colors = CheckboxDefaults.colors(
                    checkedColor = WiomColors.brandPrimary,
                    uncheckedColor = WiomColors.textHint,
                ),
            )

            Spacer(modifier = Modifier.width(WiomSpacing.sm))

            // Customer info
            Column(modifier = Modifier.weight(1f)) {
                // Name
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = WiomColors.textSecondary,
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = customer.customerName,
                        style = WiomTextStyle.cardIdentity,
                        color = WiomColors.textPrimary,
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = customer.customerPhone,
                    style = WiomTextStyle.bodySmall,
                    color = WiomColors.textSecondary,
                )

                Spacer(modifier = Modifier.height(4.dp))

                // Device ID + identifier
                Text(
                    text = "${customer.deviceId} · ${customer.identifier}",
                    style = WiomTextStyle.bodySmall,
                    color = WiomColors.textSecondary,
                )

                Spacer(modifier = Modifier.height(WiomSpacing.sm))

                // Speed badge + migration chip
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(WiomSpacing.sm),
                ) {
                    SpeedBadge(speedLimit = customer.speedLimit)

                    if (customer.isMigratedFrom50To100) {
                        MigrationChip(newSpeed = customer.newSpeedLimit)
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Pending since
                if (customer.addedTime.isNotEmpty()) {
                    PendingSinceLabel(addedTime = customer.addedTime)
                }
            }
        }
    }
}

@Composable
fun SpeedBadge(speedLimit: Int, modifier: Modifier = Modifier) {
    val bgColor = if (speedLimit >= 100) WiomColors.bgPositive else WiomColors.bgWarning
    val textColor = if (speedLimit >= 100) WiomColors.statePositive else WiomColors.stateWarning

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(4.dp))
            .background(bgColor)
            .padding(horizontal = 8.dp, vertical = 2.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.Speed,
                contentDescription = null,
                modifier = Modifier.size(14.dp),
                tint = textColor,
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = WiomLabels.format("recharge.speed.mbps", mapOf("speed" to speedLimit)),
                style = WiomTextStyle.bodySmall,
                color = textColor,
                fontWeight = FontWeight.Medium,
            )
        }
    }
}

@Composable
fun MigrationChip(newSpeed: Int, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(4.dp))
            .background(WiomColors.bgBrandTint)
            .padding(horizontal = 8.dp, vertical = 2.dp),
    ) {
        Text(
            text = WiomLabels.format("recharge.migration.label", mapOf("speed" to newSpeed)),
            style = WiomTextStyle.bodySmall,
            color = WiomColors.brandPrimary,
            fontWeight = FontWeight.Medium,
        )
    }
}

@Composable
fun PendingSinceLabel(addedTime: String, modifier: Modifier = Modifier) {
    val hoursAgo = try {
        val instant = Instant.parse(addedTime)
        Duration.between(instant, Instant.now()).toHours()
    } catch (_: Exception) {
        0L
    }

    val isOverdue = hoursAgo > 12
    val textColor = if (isOverdue) WiomColors.stateNegative else WiomColors.textSecondary

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (isOverdue) {
            Icon(
                imageVector = Icons.Default.Info,
                contentDescription = null,
                modifier = Modifier.size(14.dp),
                tint = WiomColors.stateNegative,
            )
            Spacer(modifier = Modifier.width(4.dp))
        }
        Text(
            text = WiomLabels.format("recharge.pending.since", mapOf("hours" to hoursAgo)),
            style = WiomTextStyle.bodySmall,
            color = textColor,
        )
    }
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
