package com.wiom.csp.feature.home.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.wiom.csp.core.common.composables.ModuleHeader
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.hilt.navigation.compose.hiltViewModel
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
import com.wiom.csp.feature.home.ui.drilldowns.restore.RestoreDrilldownContent
import com.wiom.csp.feature.home.ui.drilldowns.restore.RestoreExecutorSheet
import com.wiom.csp.feature.home.ui.drilldowns.restore.RestoreViewModel

@Composable
fun TaskDrilldownScreen(
    task: TaskDetail,
    installExecutors: List<ExecutorInfo> = emptyList(),
    onBack: () -> Unit,
    onSlotSubmitted: (String) -> Unit = {},
    onExecutorAssigned: (String, String, Boolean) -> Unit = { _, _, _ -> },
    onExitConfirmed: (String) -> Unit = {},
) {
    var showSlotSheet by remember { mutableStateOf(false) }
    var showExecutorSheet by remember { mutableStateOf(false) }
    var showExitSheet by remember { mutableStateOf(false) }
    var showDiagnoseSheet by remember { mutableStateOf(false) }
    var toastMessage by remember { mutableStateOf<String?>(null) }

    when (task.taskType) {
        // RESTORE — wired to RestoreViewModel for real API calls
        "RESTORE" -> {
            val restoreVm: RestoreViewModel = hiltViewModel()
            val restoreDrilldown by restoreVm.activeDrilldown.collectAsState()
            val showRestoreExecutorSheet by restoreVm.showExecutorSheet.collectAsState()
            val showRestoreDiagnoseSheet by restoreVm.showDiagnoseSheet.collectAsState()
            val restoreExecutors by restoreVm.executorList.collectAsState()

            // Open drilldown in ViewModel so it fetches detail from API (§1.2)
            LaunchedEffect(task.id) {
                restoreVm.onCardBodyClick(task)
            }

            // Collect toast messages from ViewModel
            LaunchedEffect(Unit) {
                restoreVm.toastMessage.collect { msg ->
                    toastMessage = msg
                }
            }

            // Use the API-enriched detail if available, fall back to feed card data
            val displayTask = restoreDrilldown ?: task

            RestoreDrilldownContent(
                task = displayTask,
                onBackClick = {
                    restoreVm.closeDrilldown()
                    onBack()
                },
                onCtaClick = { restoreVm.onDrilldownCtaClick() },
                onCallClick = { restoreVm.onMaskedCallClick() },
                onDiagnoseClick = { restoreVm.onDiagnoseClick() },
                onProofStepAction = { step -> restoreVm.onProofStepAction(step) },
                onAssignClick = { restoreVm.onAssignClick() },
            )

            // Restore-specific sheets
            if (showRestoreExecutorSheet) {
                RestoreExecutorSheet(
                    executors = restoreExecutors.toList(),
                    onDismiss = { restoreVm.onExecutorSheetDismiss() },
                    onAssign = { executor -> restoreVm.onExecutorAssigned(executor) },
                )
            }
            if (showRestoreDiagnoseSheet) {
                DiagnoseFaultSheet(
                    onDismiss = { restoreVm.onDiagnoseSheetDismiss() },
                    onSubmit = { deviceId, faultCode -> restoreVm.onDiagnosisSubmitted(deviceId, faultCode) },
                )
            }
        }

        // INSTALL and other types — use generic Scaffold with ModuleHeader
        else -> {
            val typeLabel = when (task.taskType) {
                "INSTALL" -> WiomLabels.get("drilldown.title.install")
                "NETBOX" -> WiomLabels.get("drilldown.title.netbox")
                else -> task.taskType
            }
            val title = "$typeLabel · #${task.id}"

            Scaffold(
                topBar = { ModuleHeader(title = title, onBackClick = onBack) },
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
                                        "SCHEDULED" -> toastMessage = WiomLabels.get("toast.dispatching")
                                        else -> showSlotSheet = true
                                    }
                                },
                                onCallClick = { toastMessage = WiomLabels.get("toast.call_connecting") },
                                onExitClick = { showExitSheet = true },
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
        }
    }

    WiomToast(message = toastMessage, onDismiss = { toastMessage = null })

    // Action sheets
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
}
