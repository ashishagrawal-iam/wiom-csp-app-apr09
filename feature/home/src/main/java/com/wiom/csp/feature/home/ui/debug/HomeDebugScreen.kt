package com.wiom.csp.feature.home.ui.debug

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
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
import com.wiom.csp.core.data.repository.HomeDebugConfig
import com.wiom.csp.core.data.repository.HomeDebugEvent
import com.wiom.csp.feature.home.viewmodel.HomeViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeDebugScreen(
    viewModel: HomeViewModel,
    onBack: () -> Unit,
) {
    var bannerSeverity by remember { mutableStateOf("WARNING") }
    var bannerDismissible by remember { mutableStateOf(true) }
    var bannerType by remember { mutableStateOf("capability_reset") }
    var taskFeedComposition by remember { mutableStateOf("ALL_TYPES") }
    var taskCount by remember { mutableIntStateOf(3) }
    var batchBlock by remember { mutableStateOf("BOTH") }
    var batchItemCount by remember { mutableIntStateOf(4) }
    var incidentBlock by remember { mutableStateOf("OPEN") }
    var incidentSeverity by remember { mutableStateOf("major") }
    var cspProfile by remember { mutableStateOf("HAPPY") }

    Scaffold(
        topBar = { ModuleHeader(title = "Home Debug Panel", onBackClick = onBack) },
        containerColor = WiomColors.bgScreen,
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(WiomSpacing.lg),
        ) {
            // Section: Banner Severity
            SectionLabel("Banner Severity")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(WiomSpacing.sm)) {
                listOf("NONE", "WARNING", "CRITICAL", "INFO").forEach { option ->
                    FilterChip(
                        selected = bannerSeverity == option,
                        onClick = { bannerSeverity = option },
                        label = { Text(option, style = WiomTextStyle.bodySmall) },
                    )
                }
            }
            Spacer(Modifier.height(WiomSpacing.xs))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(WiomSpacing.sm)) {
                FilterChip(
                    selected = bannerDismissible,
                    onClick = { bannerDismissible = true },
                    label = { Text("Dismissible", style = WiomTextStyle.bodySmall) },
                )
                FilterChip(
                    selected = !bannerDismissible,
                    onClick = { bannerDismissible = false },
                    label = { Text("Persistent", style = WiomTextStyle.bodySmall) },
                )
            }

            Spacer(Modifier.height(WiomSpacing.lg))

            // Section: Banner Type
            SectionLabel("Banner Type")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(WiomSpacing.sm)) {
                listOf("capability_reset", "quality_review", "payout_pending", "system_notice").forEach { option ->
                    FilterChip(
                        selected = bannerType == option,
                        onClick = { bannerType = option },
                        label = { Text(option.replace("_", "\n"), style = WiomTextStyle.bodySmall) },
                    )
                }
            }

            Spacer(Modifier.height(WiomSpacing.lg))

            // Section: Task Feed Composition
            SectionLabel("Task Feed Composition")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(WiomSpacing.sm)) {
                listOf("ALL_TYPES", "INSTALL_ONLY", "RESTORE_ONLY", "NETBOX_ONLY", "EMPTY").forEach { option ->
                    FilterChip(
                        selected = taskFeedComposition == option,
                        onClick = { taskFeedComposition = option },
                        label = { Text(option.replace("_", "\n"), style = WiomTextStyle.bodySmall) },
                    )
                }
            }

            Spacer(Modifier.height(WiomSpacing.lg))

            // Section: Task Count
            SectionLabel("Task Count")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(WiomSpacing.sm)) {
                listOf(0, 1, 3, 5, 10).forEach { count ->
                    FilterChip(
                        selected = taskCount == count,
                        onClick = { taskCount = count },
                        label = { Text("$count", style = WiomTextStyle.bodySmall) },
                    )
                }
            }

            Spacer(Modifier.height(WiomSpacing.lg))

            // Section: Batch Block
            SectionLabel("Batch Block")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(WiomSpacing.sm)) {
                listOf("NONE", "RECHARGE_ONLY", "NETBOX_RETURN_ONLY", "BOTH").forEach { option ->
                    FilterChip(
                        selected = batchBlock == option,
                        onClick = { batchBlock = option },
                        label = { Text(option.replace("_", "\n"), style = WiomTextStyle.bodySmall) },
                    )
                }
            }

            Spacer(Modifier.height(WiomSpacing.lg))

            // Section: Batch Item Count
            SectionLabel("Batch Item Count")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(WiomSpacing.sm)) {
                listOf(1, 4, 8, 15).forEach { count ->
                    FilterChip(
                        selected = batchItemCount == count,
                        onClick = { batchItemCount = count },
                        label = { Text("$count", style = WiomTextStyle.bodySmall) },
                    )
                }
            }

            Spacer(Modifier.height(WiomSpacing.lg))

            // Section: Incident Block
            SectionLabel("Incident Block")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(WiomSpacing.sm)) {
                listOf("NONE", "OPEN", "RESOLVED", "MULTIPLE").forEach { option ->
                    FilterChip(
                        selected = incidentBlock == option,
                        onClick = { incidentBlock = option },
                        label = { Text(option, style = WiomTextStyle.bodySmall) },
                    )
                }
            }

            Spacer(Modifier.height(WiomSpacing.lg))

            // Section: Incident Severity
            SectionLabel("Incident Severity")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(WiomSpacing.sm)) {
                listOf("minor", "major", "critical").forEach { option ->
                    FilterChip(
                        selected = incidentSeverity == option,
                        onClick = { incidentSeverity = option },
                        label = { Text(option, style = WiomTextStyle.bodySmall) },
                    )
                }
            }

            Spacer(Modifier.height(WiomSpacing.lg))

            // Section: CSP Profile
            SectionLabel("CSP Profile")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(WiomSpacing.sm)) {
                listOf("HAPPY", "NEW_CSP", "VETERAN").forEach { option ->
                    FilterChip(
                        selected = cspProfile == option,
                        onClick = { cspProfile = option },
                        label = { Text(option, style = WiomTextStyle.bodySmall) },
                    )
                }
            }

            Spacer(Modifier.height(WiomSpacing.lg))

            // Section: Trigger Events
            SectionLabel("Trigger Events")
            val events = listOf(
                "Add new RESTORE task" to HomeDebugEvent.AddRestoreTask,
                "Remove top task" to HomeDebugEvent.RemoveTopTask,
                "Banner appears mid-session" to HomeDebugEvent.BannerAppearsMidSession,
                "Incident escalates" to HomeDebugEvent.IncidentEscalates,
                "Pull-to-refresh simulation" to HomeDebugEvent.PullToRefreshSimulation,
            )
            events.forEach { (label, event) ->
                OutlinedButton(
                    onClick = { viewModel.triggerHomeDebugEvent(event) },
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
                    viewModel.applyHomeDebugConfig(
                        HomeDebugConfig(
                            bannerSeverity = bannerSeverity,
                            bannerDismissible = bannerDismissible,
                            bannerType = bannerType,
                            taskFeedComposition = taskFeedComposition,
                            taskCount = taskCount,
                            batchBlock = batchBlock,
                            batchItemCount = batchItemCount,
                            incidentBlock = incidentBlock,
                            incidentSeverity = incidentSeverity,
                            cspProfile = cspProfile,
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
