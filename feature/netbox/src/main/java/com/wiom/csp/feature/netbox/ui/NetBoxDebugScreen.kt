package com.wiom.csp.feature.netbox.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.wiom.csp.core.common.composables.ModuleHeader
import com.wiom.csp.core.common.theme.WiomColors
import com.wiom.csp.core.common.theme.WiomSpacing
import com.wiom.csp.core.common.theme.WiomTextStyle
import com.wiom.csp.core.data.repository.NetBoxDebugConfig
import com.wiom.csp.core.data.repository.NetBoxDebugEvent
import com.wiom.csp.feature.netbox.viewmodel.NetBoxViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NetBoxDebugScreen(
    viewModel: NetBoxViewModel,
    onBack: () -> Unit,
) {
    var inventoryCount by remember { mutableIntStateOf(3) }
    var inventoryStateMix by remember { mutableStateOf("ALL_GOOD") }
    var boxAgeDistribution by remember { mutableStateOf("RECENT") }
    var carryFeeState by remember { mutableStateOf("ACCRUING") }
    var carryFeeAmount by remember { mutableStateOf("250") }
    var pickupStatus by remember { mutableStateOf("NONE_PENDING") }
    var deviceCondition by remember { mutableStateOf("GOOD") }
    var returnEligibility by remember { mutableStateOf("ELIGIBLE") }

    Scaffold(
        topBar = { ModuleHeader(title = "NetBox Debug Panel", onBackClick = onBack) },
        containerColor = WiomColors.bgScreen,
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(WiomSpacing.lg),
        ) {
            // Section: Inventory Count
            SectionLabel("Inventory Count")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(WiomSpacing.sm)) {
                listOf(0, 1, 3, 8, 15).forEach { count ->
                    FilterChip(
                        selected = inventoryCount == count,
                        onClick = { inventoryCount = count },
                        label = { Text("$count boxes", style = WiomTextStyle.bodySmall) },
                    )
                }
            }

            Spacer(Modifier.height(WiomSpacing.lg))

            // Section: Inventory State Mix
            SectionLabel("Inventory State Mix")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(WiomSpacing.sm)) {
                listOf("ALL_GOOD", "SOME_DAMAGED", "ALL_DAMAGED", "MIXED_AGES").forEach { option ->
                    FilterChip(
                        selected = inventoryStateMix == option,
                        onClick = { inventoryStateMix = option },
                        label = { Text(option.replace("_", "\n"), style = WiomTextStyle.bodySmall) },
                    )
                }
            }

            Spacer(Modifier.height(WiomSpacing.lg))

            // Section: Box Age Distribution
            SectionLabel("Box Age Distribution")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(WiomSpacing.sm)) {
                listOf(
                    "NEW" to "NEW (0-7d)",
                    "RECENT" to "RECENT (8-30d)",
                    "AGED" to "AGED (30-90d)",
                    "OLD" to "OLD (90d+)",
                    "EXPIRED" to "EXPIRED",
                ).forEach { (value, label) ->
                    FilterChip(
                        selected = boxAgeDistribution == value,
                        onClick = { boxAgeDistribution = value },
                        label = { Text(label, style = WiomTextStyle.bodySmall) },
                    )
                }
            }

            Spacer(Modifier.height(WiomSpacing.lg))

            // Section: Carry Fee State
            SectionLabel("Carry Fee State")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(WiomSpacing.sm)) {
                listOf("NONE", "ACCRUING", "DUE_THIS_CYCLE", "OVERDUE", "WRITTEN_OFF").forEach { option ->
                    FilterChip(
                        selected = carryFeeState == option,
                        onClick = { carryFeeState = option },
                        label = { Text(option.replace("_", "\n"), style = WiomTextStyle.bodySmall) },
                    )
                }
            }

            Spacer(Modifier.height(WiomSpacing.lg))

            // Section: Carry Fee Amount
            SectionLabel("Carry Fee Amount")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(WiomSpacing.sm)) {
                listOf("0" to "\u20B90", "50" to "\u20B950", "250" to "\u20B9250", "1200" to "\u20B91,200").forEach { (value, label) ->
                    FilterChip(
                        selected = carryFeeAmount == value,
                        onClick = { carryFeeAmount = value },
                        label = { Text(label, style = WiomTextStyle.bodySmall) },
                    )
                }
            }

            Spacer(Modifier.height(WiomSpacing.lg))

            // Section: Pickup Status
            SectionLabel("Pickup Status")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(WiomSpacing.sm)) {
                listOf("NONE_PENDING", "1_PENDING", "3_PENDING", "OVERDUE").forEach { option ->
                    FilterChip(
                        selected = pickupStatus == option,
                        onClick = { pickupStatus = option },
                        label = { Text(option.replace("_", "\n"), style = WiomTextStyle.bodySmall) },
                    )
                }
            }

            Spacer(Modifier.height(WiomSpacing.lg))

            // Section: Device Condition
            SectionLabel("Device Condition")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(WiomSpacing.sm)) {
                listOf("GOOD", "MINOR_WEAR", "MAJOR_DAMAGE", "NON_RETURNABLE").forEach { option ->
                    FilterChip(
                        selected = deviceCondition == option,
                        onClick = { deviceCondition = option },
                        label = { Text(option.replace("_", "\n"), style = WiomTextStyle.bodySmall) },
                    )
                }
            }

            Spacer(Modifier.height(WiomSpacing.lg))

            // Section: Return Eligibility
            SectionLabel("Return Eligibility")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(WiomSpacing.sm)) {
                listOf("ELIGIBLE", "BLOCKED_DAMAGE", "BLOCKED_LOCATION", "BLOCKED_DOC").forEach { option ->
                    FilterChip(
                        selected = returnEligibility == option,
                        onClick = { returnEligibility = option },
                        label = { Text(option.replace("_", "\n"), style = WiomTextStyle.bodySmall) },
                    )
                }
            }

            Spacer(Modifier.height(WiomSpacing.lg))

            // Section: Trigger Events
            SectionLabel("Trigger Events")
            val events = listOf(
                "New box assigned to CSP" to NetBoxDebugEvent.NewBoxAssigned,
                "Pickup overdue alert" to NetBoxDebugEvent.PickupOverdueAlert,
                "Carry fee tick (+1 day)" to NetBoxDebugEvent.CarryFeeTick,
                "Damage report submitted" to NetBoxDebugEvent.DamageReportSubmitted,
                "Box returned successfully" to NetBoxDebugEvent.BoxReturnedSuccessfully,
            )
            events.forEach { (label, event) ->
                OutlinedButton(
                    onClick = { viewModel.triggerNetBoxDebugEvent(event) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = WiomSpacing.xxs),
                ) {
                    Text(label, style = WiomTextStyle.body, color = WiomColors.textPrimary)
                }
            }

            Spacer(Modifier.height(WiomSpacing.xl))

            // Apply button
            Button(
                onClick = {
                    viewModel.applyNetBoxDebugConfig(
                        NetBoxDebugConfig(
                            inventoryCount = inventoryCount,
                            inventoryStateMix = inventoryStateMix,
                            boxAgeDistribution = boxAgeDistribution,
                            carryFeeState = carryFeeState,
                            carryFeeAmount = carryFeeAmount,
                            pickupStatus = pickupStatus,
                            deviceCondition = deviceCondition,
                            returnEligibility = returnEligibility,
                        )
                    )
                    onBack()
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = WiomColors.brandPrimary,
                    contentColor = WiomColors.textOnBrand,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
            ) {
                Text("Apply & Return to NetBox", style = WiomTextStyle.cta)
            }

            Spacer(Modifier.height(WiomSpacing.lg))
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = WiomTextStyle.batchCount,
        color = WiomColors.textPrimary,
        modifier = Modifier.padding(bottom = WiomSpacing.sm),
    )
}
