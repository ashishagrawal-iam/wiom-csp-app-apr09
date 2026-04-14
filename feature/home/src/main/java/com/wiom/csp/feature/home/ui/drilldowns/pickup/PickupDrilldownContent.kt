package com.wiom.csp.feature.home.ui.drilldowns.pickup

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Router
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.wiom.csp.core.common.labels.WiomLabels
import com.wiom.csp.core.common.theme.*
import com.wiom.csp.core.model.TaskDetail

@Composable
fun PickupDrilldownContent(
    task: TaskDetail,
    onBackClick: () -> Unit,
    onStartPickup: () -> Unit,
    onCallClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(WiomSpacing.lg),
    ) {
        // Customer info card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = WiomColors.bgSurface),
            shape = androidx.compose.foundation.shape.RoundedCornerShape(WiomRadius.card),
        ) {
            Column(modifier = Modifier.padding(WiomSpacing.lg)) {
                // Customer name + call
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = task.serviceAddress.ifBlank { "Customer" },
                        style = WiomTextStyle.cardIdentity,
                        color = WiomColors.textPrimary,
                        modifier = Modifier.weight(1f),
                    )
                    if (task.maskedCallAvailable) {
                        IconButton(onClick = onCallClick) {
                            Icon(
                                imageVector = Icons.Filled.Call,
                                contentDescription = "Call",
                                tint = WiomColors.brandPrimary,
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(WiomSpacing.sm))

                // Phone
                if (task.customerPhone.isNotBlank()) {
                    Text(
                        text = task.customerPhone,
                        style = WiomTextStyle.body,
                        color = WiomColors.textSecondary,
                    )
                    Spacer(modifier = Modifier.height(WiomSpacing.xs))
                }

                // Address
                if (task.serviceAddress.isNotBlank()) {
                    Text(
                        text = task.serviceAddress,
                        style = WiomTextStyle.body,
                        color = WiomColors.textSecondary,
                    )
                    Spacer(modifier = Modifier.height(WiomSpacing.sm))
                }

                HorizontalDivider(color = WiomColors.strokePrimary)
                Spacer(modifier = Modifier.height(WiomSpacing.sm))

                // Device ID
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Router,
                        contentDescription = "Router",
                        tint = WiomColors.textSecondary,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(WiomSpacing.sm))
                    Text(
                        text = "Device: ${task.id}",
                        style = WiomTextStyle.body,
                        color = WiomColors.textSecondary,
                    )
                }

                // Deadline
                if (task.deadlineDisplay.isNotBlank()) {
                    Spacer(modifier = Modifier.height(WiomSpacing.sm))
                    Text(
                        text = task.deadlineDisplay,
                        style = WiomTextStyle.bodySmall,
                        color = WiomColors.stateWarning,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(WiomSpacing.lg))

        // Timeline
        if (task.timeline.isNotEmpty()) {
            Text(
                text = "Timeline",
                style = WiomTextStyle.batchCount,
                color = WiomColors.textPrimary,
            )
            Spacer(modifier = Modifier.height(WiomSpacing.sm))
            task.timeline.forEach { event ->
                Row(modifier = Modifier.padding(vertical = WiomSpacing.xs)) {
                    Text(
                        text = event.timestamp,
                        style = WiomTextStyle.bodySmall,
                        color = WiomColors.textHint,
                        modifier = Modifier.width(100.dp),
                    )
                    Text(
                        text = event.description,
                        style = WiomTextStyle.body,
                        color = WiomColors.textSecondary,
                    )
                }
            }
            Spacer(modifier = Modifier.height(WiomSpacing.lg))
        }

        Spacer(modifier = Modifier.weight(1f))

        // CTA Button
        Button(
            onClick = onStartPickup,
            modifier = Modifier
                .fillMaxWidth()
                .height(WiomComponent.ctaHeight),
            shape = androidx.compose.foundation.shape.RoundedCornerShape(WiomRadius.cta),
            colors = ButtonDefaults.buttonColors(containerColor = WiomColors.brandPrimary),
        ) {
            Text(
                text = WiomLabels.get("pickup.cta.startPickup"),
                style = WiomTextStyle.cta,
                color = WiomColors.textOnBrand,
            )
        }
    }
}
