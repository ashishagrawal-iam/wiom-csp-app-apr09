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
import com.wiom.csp.core.data.repository.RestoreDebugConfig
import com.wiom.csp.core.data.repository.RestoreDebugEvent
import com.wiom.csp.feature.home.viewmodel.HomeViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RestoreDebugScreen(
    viewModel: HomeViewModel,
    onBack: () -> Unit,
) {
    var cardState by remember { mutableStateOf("RESPOND_NOW") }
    var timerState by remember { mutableStateOf("NORMAL") }
    var escalationTier by remember { mutableIntStateOf(0) }
    var issueType by remember { mutableStateOf("SERVICE_ISSUE") }
    var proofStepsConfig by remember { mutableStateOf("1_AUTO_2_MANUAL_PENDING") }
    var diagnoseAvailable by remember { mutableStateOf(true) }
    var maskedCallAvailable by remember { mutableStateOf(true) }
    var executor by remember { mutableStateOf("SELF") }
    var canReassign by remember { mutableStateOf(true) }
    var customerPhoneAvailable by remember { mutableStateOf(true) }

    Scaffold(
        topBar = { ModuleHeader(title = "Restore Debug Panel", onBackClick = onBack) },
        containerColor = WiomColors.bgScreen,
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(WiomSpacing.lg),
        ) {
            // Section: Card State
            SectionLabel("Card State")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(WiomSpacing.sm)) {
                listOf(
                    "AWAITING_DETAILS", "RESPOND_NOW", "WORKING", "VERIFICATION_PENDING", "RESOLVED",
                ).forEach { option ->
                    FilterChip(
                        selected = cardState == option,
                        onClick = { cardState = option },
                        label = { Text(option.replace("_", "\n"), style = WiomTextStyle.bodySmall) },
                    )
                }
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(WiomSpacing.sm)) {
                listOf(
                    "RECLASSIFIED", "EXPIRED", "DEFERRED", "CANCELLED", "ESCALATED",
                ).forEach { option ->
                    FilterChip(
                        selected = cardState == option,
                        onClick = { cardState = option },
                        label = { Text(option.replace("_", "\n"), style = WiomTextStyle.bodySmall) },
                    )
                }
            }

            Spacer(Modifier.height(WiomSpacing.lg))

            // Section: Timer State
            SectionLabel("Timer State")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(WiomSpacing.sm)) {
                listOf("NORMAL", "URGENT", "OVERDUE").forEach { option ->
                    FilterChip(
                        selected = timerState == option,
                        onClick = { timerState = option },
                        label = { Text(option, style = WiomTextStyle.bodySmall) },
                    )
                }
            }

            Spacer(Modifier.height(WiomSpacing.lg))

            // Section: Escalation Tier
            SectionLabel("Escalation Tier")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(WiomSpacing.sm)) {
                (0..3).forEach { tier ->
                    FilterChip(
                        selected = escalationTier == tier,
                        onClick = { escalationTier = tier },
                        label = { Text("Tier $tier", style = WiomTextStyle.bodySmall) },
                    )
                }
            }

            Spacer(Modifier.height(WiomSpacing.lg))

            // Section: Issue Type
            SectionLabel("Issue Type")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(WiomSpacing.sm)) {
                listOf("SERVICE_ISSUE", "INSTALLATION_DEFECT", "NETWORK_OUTAGE", "EQUIPMENT_FAILURE", "CUSTOMER_REPORTED").forEach { option ->
                    FilterChip(
                        selected = issueType == option,
                        onClick = { issueType = option },
                        label = { Text(option.replace("_", "\n"), style = WiomTextStyle.bodySmall) },
                    )
                }
            }

            Spacer(Modifier.height(WiomSpacing.lg))

            // Section: Proof Steps Configuration
            SectionLabel("Proof Steps Configuration")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(WiomSpacing.sm)) {
                listOf(
                    "ZERO_STEPS" to "0 steps",
                    "1_AUTO_0_MANUAL" to "1 auto + 0 manual",
                    "1_AUTO_2_MANUAL_PENDING" to "1a+2m PENDING",
                    "1_AUTO_2_MANUAL_PASS" to "1a+2m PASS",
                    "1_AUTO_2_MANUAL_1_FAIL" to "1a+2m 1 FAIL",
                ).forEach { (value, label) ->
                    FilterChip(
                        selected = proofStepsConfig == value,
                        onClick = { proofStepsConfig = value },
                        label = { Text(label, style = WiomTextStyle.bodySmall) },
                    )
                }
            }

            Spacer(Modifier.height(WiomSpacing.lg))

            // Section: Diagnose Available
            SectionLabel("Diagnose Available")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(WiomSpacing.sm)) {
                FilterChip(
                    selected = diagnoseAvailable,
                    onClick = { diagnoseAvailable = true },
                    label = { Text("YES", style = WiomTextStyle.bodySmall) },
                )
                FilterChip(
                    selected = !diagnoseAvailable,
                    onClick = { diagnoseAvailable = false },
                    label = { Text("NO", style = WiomTextStyle.bodySmall) },
                )
            }

            Spacer(Modifier.height(WiomSpacing.lg))

            // Section: Masked Call Available
            SectionLabel("Masked Call Available")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(WiomSpacing.sm)) {
                FilterChip(
                    selected = maskedCallAvailable,
                    onClick = { maskedCallAvailable = true },
                    label = { Text("YES", style = WiomTextStyle.bodySmall) },
                )
                FilterChip(
                    selected = !maskedCallAvailable,
                    onClick = { maskedCallAvailable = false },
                    label = { Text("NO", style = WiomTextStyle.bodySmall) },
                )
            }

            Spacer(Modifier.height(WiomSpacing.lg))

            // Section: Executor
            SectionLabel("Executor")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(WiomSpacing.sm)) {
                listOf("SELF", "OTHER").forEach { option ->
                    FilterChip(
                        selected = executor == option,
                        onClick = { executor = option },
                        label = { Text(option, style = WiomTextStyle.bodySmall) },
                    )
                }
            }
            Spacer(Modifier.height(WiomSpacing.xs))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(WiomSpacing.sm)) {
                FilterChip(
                    selected = canReassign,
                    onClick = { canReassign = true },
                    label = { Text("Can reassign", style = WiomTextStyle.bodySmall) },
                )
                FilterChip(
                    selected = !canReassign,
                    onClick = { canReassign = false },
                    label = { Text("Cannot reassign", style = WiomTextStyle.bodySmall) },
                )
            }

            Spacer(Modifier.height(WiomSpacing.lg))

            // Section: Customer Phone
            SectionLabel("Customer Phone Available")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(WiomSpacing.sm)) {
                FilterChip(
                    selected = customerPhoneAvailable,
                    onClick = { customerPhoneAvailable = true },
                    label = { Text("YES", style = WiomTextStyle.bodySmall) },
                )
                FilterChip(
                    selected = !customerPhoneAvailable,
                    onClick = { customerPhoneAvailable = false },
                    label = { Text("NO", style = WiomTextStyle.bodySmall) },
                )
            }

            Spacer(Modifier.height(WiomSpacing.lg))

            // Section: Trigger Events
            SectionLabel("Trigger Events")
            val events = listOf(
                "Customer denied service (-> DEFERRED)" to RestoreDebugEvent.CustomerDeniedService,
                "Auto-resolve trigger (-> RESOLVED)" to RestoreDebugEvent.AutoResolve,
                "Backend reassigns executor" to RestoreDebugEvent.BackendReassigns,
                "Timer escalates to OVERDUE" to RestoreDebugEvent.TimerEscalatesToOverdue,
                "Reclassification confirmed" to RestoreDebugEvent.ReclassificationConfirmed,
                "Proof step auto-completes" to RestoreDebugEvent.ProofStepAutoCompletes,
            )
            events.forEach { (label, event) ->
                OutlinedButton(
                    onClick = { viewModel.triggerRestoreDebugEvent(event) },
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
                    viewModel.applyRestoreDebugConfig(
                        RestoreDebugConfig(
                            cardState = cardState,
                            timerState = timerState,
                            escalationTier = escalationTier,
                            issueType = issueType,
                            proofStepsConfig = proofStepsConfig,
                            diagnoseAvailable = diagnoseAvailable,
                            maskedCallAvailable = maskedCallAvailable,
                            executor = executor,
                            canReassign = canReassign,
                            customerPhoneAvailable = customerPhoneAvailable,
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
                Text("Apply & Return to Restore", style = WiomTextStyle.cta)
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
