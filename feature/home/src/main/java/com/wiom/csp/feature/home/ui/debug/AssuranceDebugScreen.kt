package com.wiom.csp.feature.home.ui.debug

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
import com.wiom.csp.core.data.repository.AssuranceDebugConfig
import com.wiom.csp.core.data.repository.AssuranceDebugEvent
import com.wiom.csp.feature.home.viewmodel.HomeViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AssuranceDebugScreen(
    viewModel: HomeViewModel,
    onBack: () -> Unit,
) {
    var connectionCount by remember { mutableIntStateOf(45) }
    var rechargePendingCount by remember { mutableIntStateOf(3) }
    var qualityState by remember { mutableStateOf("AT_RISK") }
    var failingMetricCount by remember { mutableIntStateOf(2) }
    var earningsCompState by remember { mutableStateOf("COMP_STATE_FULL") }
    var earningsAmount by remember { mutableStateOf("9000") }
    var bonusWindow by remember { mutableStateOf("OPEN_ON_TRACK") }
    var exposureEligibility by remember { mutableStateOf("AUTHORIZED") }
    var exposureTrajectory by remember { mutableStateOf("EXPANDED") }
    var exposureChangeCount by remember { mutableIntStateOf(5) }
    var qualityDomains by remember { mutableStateOf("ONE_AT_RISK") }
    var p15Window by remember { mutableStateOf("NONE") }

    Scaffold(
        topBar = { ModuleHeader(title = "Assurance Debug Panel", onBackClick = onBack) },
        containerColor = WiomColors.bgScreen,
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(WiomSpacing.lg),
        ) {
            // Section: Connections Chip
            SectionLabel("Connections Count")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(WiomSpacing.sm)) {
                listOf(0, 5, 25, 45, 100).forEach { count ->
                    FilterChip(
                        selected = connectionCount == count,
                        onClick = { connectionCount = count },
                        label = { Text("$count", style = WiomTextStyle.bodySmall) },
                    )
                }
            }

            Spacer(Modifier.height(WiomSpacing.sm))
            SectionLabel("Recharge Pending Count")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(WiomSpacing.sm)) {
                listOf(0, 3, 10).forEach { count ->
                    FilterChip(
                        selected = rechargePendingCount == count,
                        onClick = { rechargePendingCount = count },
                        label = { Text("$count", style = WiomTextStyle.bodySmall) },
                    )
                }
            }

            Spacer(Modifier.height(WiomSpacing.lg))

            // Section: Quality (SLA) State
            SectionLabel("Quality (SLA) State")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(WiomSpacing.sm)) {
                listOf("COMPLIANT", "AT_RISK", "BLOCKED", "RECOVERING").forEach { option ->
                    FilterChip(
                        selected = qualityState == option,
                        onClick = { qualityState = option },
                        label = { Text(option, style = WiomTextStyle.bodySmall) },
                    )
                }
            }
            Spacer(Modifier.height(WiomSpacing.xs))
            SectionLabel("Failing Metric Count")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(WiomSpacing.sm)) {
                (0..5).forEach { count ->
                    FilterChip(
                        selected = failingMetricCount == count,
                        onClick = { failingMetricCount = count },
                        label = { Text("$count", style = WiomTextStyle.bodySmall) },
                    )
                }
            }

            Spacer(Modifier.height(WiomSpacing.lg))

            // Section: Earnings Compensation State
            SectionLabel("Earnings Comp State")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(WiomSpacing.sm)) {
                listOf("COMP_STATE_FULL", "COMP_STATE_PARTIAL", "COMP_STATE_NONE", "COMP_STATE_BONUS_AT_RISK").forEach { option ->
                    FilterChip(
                        selected = earningsCompState == option,
                        onClick = { earningsCompState = option },
                        label = { Text(option.removePrefix("COMP_STATE_"), style = WiomTextStyle.bodySmall) },
                    )
                }
            }

            Spacer(Modifier.height(WiomSpacing.lg))

            // Section: Earnings Amount
            SectionLabel("Earnings Amount")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(WiomSpacing.sm)) {
                listOf("0" to "\u20B90", "2500" to "\u20B92,500", "9000" to "\u20B99,000", "47300" to "\u20B947,300").forEach { (value, label) ->
                    FilterChip(
                        selected = earningsAmount == value,
                        onClick = { earningsAmount = value },
                        label = { Text(label, style = WiomTextStyle.bodySmall) },
                    )
                }
            }

            Spacer(Modifier.height(WiomSpacing.lg))

            // Section: Bonus Window
            SectionLabel("Bonus Window")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(WiomSpacing.sm)) {
                listOf("NO_WINDOW", "OPEN_ON_TRACK", "OPEN_AT_RISK", "CONFIRMED_GOOD", "CONFIRMED_EXCELLENT", "EXPIRED").forEach { option ->
                    FilterChip(
                        selected = bonusWindow == option,
                        onClick = { bonusWindow = option },
                        label = { Text(option.replace("_", "\n"), style = WiomTextStyle.bodySmall) },
                    )
                }
            }

            Spacer(Modifier.height(WiomSpacing.lg))

            // Section: Exposure Eligibility
            SectionLabel("Exposure Eligibility")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(WiomSpacing.sm)) {
                listOf("AUTHORIZED", "FROZEN_QUALITY", "FROZEN_DEMAND", "DEACTIVATED").forEach { option ->
                    FilterChip(
                        selected = exposureEligibility == option,
                        onClick = { exposureEligibility = option },
                        label = { Text(option.replace("_", "\n"), style = WiomTextStyle.bodySmall) },
                    )
                }
            }

            Spacer(Modifier.height(WiomSpacing.lg))

            // Section: Exposure Trajectory
            SectionLabel("Exposure Trajectory")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(WiomSpacing.sm)) {
                listOf("EXPANDED", "REDUCED", "UNCHANGED").forEach { option ->
                    FilterChip(
                        selected = exposureTrajectory == option,
                        onClick = { exposureTrajectory = option },
                        label = { Text(option, style = WiomTextStyle.bodySmall) },
                    )
                }
            }
            Spacer(Modifier.height(WiomSpacing.xs))
            SectionLabel("Change Count")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(WiomSpacing.sm)) {
                listOf(0, 1, 3, 5, 10).forEach { count ->
                    FilterChip(
                        selected = exposureChangeCount == count,
                        onClick = { exposureChangeCount = count },
                        label = { Text("$count", style = WiomTextStyle.bodySmall) },
                    )
                }
            }

            Spacer(Modifier.height(WiomSpacing.lg))

            // Section: Quality Domains
            SectionLabel("Quality Domains")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(WiomSpacing.sm)) {
                listOf("ALL_HEALTHY", "ONE_AT_RISK", "TWO_AT_RISK", "RECOVERY_IN_PROGRESS", "INSUFFICIENT_DATA").forEach { option ->
                    FilterChip(
                        selected = qualityDomains == option,
                        onClick = { qualityDomains = option },
                        label = { Text(option.replace("_", "\n"), style = WiomTextStyle.bodySmall) },
                    )
                }
            }

            Spacer(Modifier.height(WiomSpacing.lg))

            // Section: P15 Window
            SectionLabel("P15 Window")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(WiomSpacing.sm)) {
                listOf("NONE", "ACTIVE_RECOVERY", "ACTIVE_GRACE").forEach { option ->
                    FilterChip(
                        selected = p15Window == option,
                        onClick = { p15Window = option },
                        label = { Text(option.replace("_", "\n"), style = WiomTextStyle.bodySmall) },
                    )
                }
            }

            Spacer(Modifier.height(WiomSpacing.lg))

            // Section: Trigger Events
            SectionLabel("Trigger Events")
            val events = listOf(
                "Quality degrades (compliant -> at-risk)" to AssuranceDebugEvent.QualityDegrades,
                "New recharge collected (earnings +)" to AssuranceDebugEvent.NewRechargeCollected,
                "Connection added (exposure +1)" to AssuranceDebugEvent.ConnectionAdded,
                "P15 window starts" to AssuranceDebugEvent.P15WindowStarts,
            )
            events.forEach { (label, event) ->
                OutlinedButton(
                    onClick = { viewModel.triggerAssuranceDebugEvent(event) },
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
                    viewModel.applyAssuranceDebugConfig(
                        AssuranceDebugConfig(
                            connectionCount = connectionCount,
                            rechargePendingCount = rechargePendingCount,
                            qualityState = qualityState,
                            failingMetricCount = failingMetricCount,
                            earningsCompState = earningsCompState,
                            earningsAmount = earningsAmount,
                            bonusWindow = bonusWindow,
                            exposureEligibility = exposureEligibility,
                            exposureTrajectory = exposureTrajectory,
                            exposureChangeCount = exposureChangeCount,
                            qualityDomains = qualityDomains,
                            p15Window = p15Window,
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
                Text("Apply & Return to Home", style = WiomTextStyle.cta)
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
