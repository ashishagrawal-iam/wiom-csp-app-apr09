package com.wiom.csp.feature.home.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.wiom.csp.core.common.composables.ModuleHeader
import com.wiom.csp.core.common.composables.WiomToast
import com.wiom.csp.core.common.labels.WiomLabels
import com.wiom.csp.core.common.theme.WiomColors
import com.wiom.csp.core.common.theme.WiomSpacing
import com.wiom.csp.core.common.theme.WiomTextStyle
import com.wiom.csp.core.model.ExecutorInfo
import com.wiom.csp.core.model.TaskDetail
import com.wiom.csp.feature.home.ui.drilldowns.install.ExitReasonSheet
import com.wiom.csp.feature.home.ui.drilldowns.install.ExecutorAssignmentSheet
import com.wiom.csp.feature.home.ui.drilldowns.install.ExecutorData
import com.wiom.csp.feature.home.ui.drilldowns.install.InstallDrilldownContent
import com.wiom.csp.feature.home.ui.drilldowns.install.SlotProposalSheet
import com.wiom.csp.feature.home.ui.drilldowns.restore.DiagnoseFaultSheet
import com.wiom.csp.feature.home.ui.drilldowns.pickup.PickupDrilldownContent
import com.wiom.csp.feature.home.ui.drilldowns.restore.RestoreDrilldownContent
import com.wiom.csp.feature.home.ui.drilldowns.restore.RestoreExecutorData
import com.wiom.csp.feature.home.ui.drilldowns.restore.RestoreExecutorSheet

@Composable
fun TaskDrilldownScreen(
    task: TaskDetail,
    installExecutors: List<ExecutorInfo> = emptyList(),
    restoreExecutors: List<ExecutorInfo> = emptyList(),
    onBack: () -> Unit,
    onSlotSubmitted: (String) -> Unit = {},
    onExecutorAssigned: (String, String, Boolean) -> Unit = { _, _, _ -> },  // taskId, executorName, isSelf
    onExitConfirmed: (String) -> Unit = {},
    onStartInstallation: (taskId: String, customerMobile: String, bookingPaid: Boolean) -> Unit = { _, _, _ -> },
    onRestoreExecutorAssigned: (String, String, Boolean) -> Unit = { _, _, _ -> },
    onRestoreProofAction: (String, com.wiom.csp.core.model.ProofStepInfo) -> Unit = { _, _ -> },
    onRestoreResolve: (String) -> Unit = {},
    onRestoreDebugClick: (() -> Unit)? = null,
    onStartPickup: (taskId: String) -> Unit = {},
) {
    val typeLabel = when (task.taskType) {
        "INSTALL" -> WiomLabels.get("drilldown.title.install")
        "RESTORE" -> WiomLabels.get("drilldown.title.restore")
        "NETBOX" -> WiomLabels.get("drilldown.title.netbox")
        else -> task.taskType
    }
    val title = "$typeLabel · #${task.id}"

    var showSlotSheet by remember { mutableStateOf(false) }
    var showExecutorSheet by remember { mutableStateOf(false) }
    var showExitSheet by remember { mutableStateOf(false) }
    var showDiagnoseSheet by remember { mutableStateOf(false) }
    var showRestoreExecutorSheet by remember { mutableStateOf(false) }
    var toastMessage by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            ModuleHeader(
                title = title,
                onBackClick = onBack,
                actions = {
                    if (task.taskType == "RESTORE" && onRestoreDebugClick != null) {
                        IconButton(onClick = onRestoreDebugClick) {
                            Icon(
                                imageVector = Icons.Filled.BugReport,
                                contentDescription = "Debug",
                                tint = WiomColors.textInverse.copy(alpha = 0.7f),
                            )
                        }
                    }
                },
            )
        },
        containerColor = WiomColors.bgScreen,
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
        ) {
            when (task.taskType) {
                "INSTALL" -> {
                    InstallDrilldownContent(
                        task = task,
                        onBackClick = onBack,
                        onCtaClick = {
                            when (task.currentState) {
                                "AWAITING_SLOT_PROPOSAL", "NEEDS_RESCHEDULING" -> showSlotSheet = true
                                "SLOT_CONFIRMED" -> showExecutorSheet = true
                                "SCHEDULED" -> onStartInstallation(task.id, task.customerMobile, task.bookingPaid)
                                else -> showSlotSheet = true
                            }
                        },
                        onCallClick = { toastMessage = WiomLabels.get("toast.call_connecting") },
                        onExitClick = { showExitSheet = true },
                    )
                }
                "NETBOX" -> {
                    PickupDrilldownContent(
                        task = task,
                        onBackClick = onBack,
                        onStartPickup = { onStartPickup(task.id) },
                        onCallClick = { toastMessage = WiomLabels.get("toast.call_connecting") },
                    )
                }
                "RESTORE" -> {
                    RestoreDrilldownContent(
                        task = task,
                        onBackClick = onBack,
                        onCtaClick = {
                            when (task.currentState) {
                                "RESPOND_NOW" -> showRestoreExecutorSheet = true
                                "WORKING", "ESCALATED_CSP_ACTIVE", "CUSTOMER_DENIED" -> onRestoreResolve(task.id)
                                else -> {}
                            }
                        },
                        onCallClick = { toastMessage = WiomLabels.get("toast.call_connecting") },
                        onDiagnoseClick = { showDiagnoseSheet = true },
                        onProofStepAction = { proofStep -> onRestoreProofAction(task.id, proofStep) },
                        onAssignClick = { showRestoreExecutorSheet = true },
                    )
                }
                else -> {
                    Column(modifier = Modifier.padding(WiomSpacing.lg)) {
                        Text(text = "Task #${task.id}", style = WiomTextStyle.batchCount, color = WiomColors.textPrimary)
                        Text(text = "State: ${task.currentState}", style = WiomTextStyle.body, color = WiomColors.textSecondary)
                    }
                }
            }
        }
    }

    WiomToast(message = toastMessage, onDismiss = { toastMessage = null })

    // Action sheets — CSP stays inside drilldown after action. No auto-back.
    // Sheet closes → drilldown shows updated state → CSP presses back when ready.
    if (showSlotSheet) {
        SlotProposalSheet(
            onDismiss = { showSlotSheet = false },
            onSubmit = { _, _, _, _ -> showSlotSheet = false; onSlotSubmitted(task.id) },
        )
    }
    if (showExecutorSheet) {
        ExecutorAssignmentSheet(
            executors = installExecutors.map { ExecutorData(it.id, it.name, it.isSelf) },
            onDismiss = { showExecutorSheet = false },
            onAssign = { executor -> showExecutorSheet = false; onExecutorAssigned(task.id, executor.name, executor.isSelf) },
        )
    }
    if (showExitSheet) {
        ExitReasonSheet(
            onDismiss = { showExitSheet = false },
            onConfirm = { showExitSheet = false; onExitConfirmed(task.id); onBack() },
        )
    }
    if (showDiagnoseSheet) {
        DiagnoseFaultSheet(
            onDismiss = { showDiagnoseSheet = false },
            onSubmit = { _, _ -> showDiagnoseSheet = false },
        )
    }
    if (showRestoreExecutorSheet) {
        RestoreExecutorSheet(
            executors = restoreExecutors.map { RestoreExecutorData(it.id, it.name, it.isSelf) },
            onDismiss = { showRestoreExecutorSheet = false },
            onAssign = { executor ->
                showRestoreExecutorSheet = false
                onRestoreExecutorAssigned(task.id, executor.name, executor.isSelf)
            },
        )
    }
}
