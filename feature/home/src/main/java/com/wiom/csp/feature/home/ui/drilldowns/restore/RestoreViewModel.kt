package com.wiom.csp.feature.home.ui.drilldowns.restore

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wiom.csp.core.common.labels.WiomLabels
import com.wiom.csp.core.data.repository.CachingTaskRepository
import com.wiom.csp.core.data.repository.RestoreRepository
import com.wiom.csp.core.data.repository.TaskRepository
import com.wiom.csp.core.model.ExecutionMode
import com.wiom.csp.core.model.ProofStepInfo
import com.wiom.csp.core.model.TaskDetail
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import android.util.Log
import javax.inject.Inject

/**
 * Restore ViewModel — manages card list, drilldown, proof flow, action sheets.
 * Wired to real API via RestoreRepository (SC — Restore Flow v1.0).
 */
@HiltViewModel
class RestoreViewModel @Inject constructor(
    private val repository: TaskRepository,
    private val restoreRepo: RestoreRepository,
    private val cachingRepo: CachingTaskRepository,
) : ViewModel() {

    private val _cards = MutableStateFlow<List<TaskDetail>>(emptyList())
    val cards: StateFlow<List<TaskDetail>> = _cards.asStateFlow()

    private val _activeDrilldown = MutableStateFlow<TaskDetail?>(null)
    val activeDrilldown: StateFlow<TaskDetail?> = _activeDrilldown.asStateFlow()

    private val _showExecutorSheet = MutableStateFlow(false)
    val showExecutorSheet: StateFlow<Boolean> = _showExecutorSheet.asStateFlow()

    private val _showDiagnoseSheet = MutableStateFlow(false)
    val showDiagnoseSheet: StateFlow<Boolean> = _showDiagnoseSheet.asStateFlow()

    private val _toastMessage = MutableSharedFlow<String>()
    val toastMessage: SharedFlow<String> = _toastMessage.asSharedFlow()

    private val _executors = MutableStateFlow<List<RestoreExecutorData>>(emptyList())
    val executorList: StateFlow<List<RestoreExecutorData>> = _executors.asStateFlow()

    val executors: List<RestoreExecutorData> get() = _executors.value

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init {
        // Subscribe to cached feed (auto-updates on morph/refresh)
        viewModelScope.launch {
            repository.getTaskFeed().collect { result ->
                result.fold(
                    onSuccess = { feed ->
                        _cards.value = feed.tasks.filter { it.taskType == "RESTORE" }
                        _executors.value = feed.restoreExecutors.map {
                            RestoreExecutorData(it.id, it.name, it.isSelf)
                        }
                    },
                    onFailure = { /* empty stays */ },
                )
            }
        }
        // §1.1: Refresh feed from network to ensure latest card-level data
        viewModelScope.launch {
            try {
                cachingRepo.refreshFromSource()
            } catch (e: Exception) {
                Log.e("RestoreVM", "Feed refresh on drilldown open failed", e)
            }
        }
    }

    fun onCardCtaClick(card: TaskDetail) {
        when (card.executionMode) {
            ExecutionMode.DIRECT -> {
                when (card.currentState) {
                    "RESPOND_NOW" -> startWork(card)
                }
            }
            ExecutionMode.DRILLDOWN_REQUIRED -> {
                openDrilldown(card)
            }
            ExecutionMode.ACTION_SHEET -> {
                // No ACTION_SHEET CTA on restore cards directly
            }
        }
    }

    fun onCardBodyClick(card: TaskDetail) {
        openDrilldown(card)
    }

    private fun openDrilldown(card: TaskDetail) {
        // §1.2: Fetch full detail from server to populate drilldown
        viewModelScope.launch {
            _activeDrilldown.value = card // Show immediately with card data
            restoreRepo.getTaskDetail(card.id).fold(
                onSuccess = { detail -> _activeDrilldown.value = detail },
                onFailure = { Log.e("RestoreVM", "Failed to fetch drilldown detail") },
            )
        }
    }

    fun closeDrilldown() {
        _activeDrilldown.value = null
    }

    /**
     * §1.3 Start Work — optimistic UI (INV-R-13).
     * Morph card to WORKING immediately, confirm with server.
     * Revert on failure (INV-R-29).
     */
    private fun startWork(card: TaskDetail) {
        // Save original for rollback
        val originalCards = _cards.value

        // Optimistic update
        _cards.value = _cards.value.map {
            if (it.id == card.id) {
                it.copy(
                    currentState = "WORKING",
                    reasonTimerDisplay = WiomLabels.get("reason.working"),
                    ctaLabelKey = "cta.resolve",
                    executionMode = ExecutionMode.DRILLDOWN_REQUIRED,
                )
            } else it
        }

        viewModelScope.launch {
            restoreRepo.startWork(card.id).fold(
                onSuccess = {
                    // Server confirmed — feed refresh already done by repository
                },
                onFailure = {
                    // INV-R-29: Revert to RESPOND_NOW + error toast
                    _cards.value = originalCards
                    _toastMessage.emit(WiomLabels.get("toast.start_work_failed"))
                    Log.e("RestoreVM", "Start work failed for ${card.id}")
                },
            )
        }
    }

    fun onDrilldownCtaClick() {
        val drilldown = _activeDrilldown.value ?: return
        val restoreState = RestoreState.fromString(drilldown.currentState)
        when (restoreState) {
            RestoreState.RESPOND_NOW -> {
                val card = _cards.value.find { it.id == drilldown.id }
                if (card != null) startWork(card)
                closeDrilldown()
            }
            RestoreState.WORKING,
            RestoreState.ESCALATED_CSP_ACTIVE,
            RestoreState.CUSTOMER_DENIED -> {
                if (drilldown.resolveEnabled) {
                    resolveFromDrilldown(drilldown)
                }
            }
            else -> {}
        }
    }

    /**
     * §1.4 Resolve — NOT optimistic (INV-R-14).
     * Server confirms before state update.
     */
    private fun resolveFromDrilldown(drilldown: TaskDetail) {
        viewModelScope.launch {
            _isLoading.value = true
            restoreRepo.resolve(drilldown.id, drilldown.proofSteps).fold(
                onSuccess = {
                    _toastMessage.emit(WiomLabels.get("toast.resolve_submitted"))
                    closeDrilldown()
                },
                onFailure = {
                    _toastMessage.emit(WiomLabels.get("toast.resolve_rejected"))
                    Log.e("RestoreVM", "Resolve failed for ${drilldown.id}")
                },
            )
            _isLoading.value = false
        }
    }

    /**
     * Proof steps are now server-driven.
     * When user taps a proof action, we trigger server-side check.
     * For now, GET detail refresh updates proof state.
     */
    fun onProofStepAction(step: ProofStepInfo) {
        val drilldown = _activeDrilldown.value ?: return
        viewModelScope.launch {
            _isLoading.value = true
            // Refresh detail to get updated proof state from server
            restoreRepo.getTaskDetail(drilldown.id).fold(
                onSuccess = { detail -> _activeDrilldown.value = detail },
                onFailure = { Log.e("RestoreVM", "Proof refresh failed") },
            )
            _isLoading.value = false
        }
    }

    /**
     * §1.7 Masked Call — fire-and-forget (INV-R-30).
     * Failure → error toast only. No state change.
     */
    fun onMaskedCallClick() {
        val drilldown = _activeDrilldown.value ?: return
        viewModelScope.launch {
            restoreRepo.initiateMaskedCall(drilldown.id).fold(
                onSuccess = { /* call initiated — no UI change */ },
                onFailure = {
                    _toastMessage.emit(WiomLabels.get("toast.call_failed"))
                    Log.e("RestoreVM", "Masked call failed for ${drilldown.id}")
                },
            )
        }
    }

    fun onAssignClick() {
        _showExecutorSheet.value = true
    }

    fun onExecutorSheetDismiss() {
        _showExecutorSheet.value = false
    }

    /**
     * §1.6 Assign Executor — server-confirmed.
     */
    fun onExecutorAssigned(executor: RestoreExecutorData) {
        _showExecutorSheet.value = false
        val drilldown = _activeDrilldown.value ?: return

        viewModelScope.launch {
            _isLoading.value = true
            restoreRepo.assignExecutor(drilldown.id, executor.id).fold(
                onSuccess = { detail ->
                    _activeDrilldown.value = detail
                    _toastMessage.emit(WiomLabels.get("toast.executor_assigned"))
                },
                onFailure = {
                    _toastMessage.emit(WiomLabels.get("toast.executor_failed"))
                    Log.e("RestoreVM", "Assign executor failed for ${drilldown.id}")
                },
            )
            _isLoading.value = false
        }
    }

    fun onDiagnoseClick() {
        _showDiagnoseSheet.value = true
    }

    fun onDiagnoseSheetDismiss() {
        _showDiagnoseSheet.value = false
    }

    /**
     * §1.5 Diagnose Fault — server-confirmed.
     * outcome = CONFIRMED → RECLASSIFIED. DENIED → toast + stay.
     * INV-R-31: rejection returns card to previous state.
     */
    fun onDiagnosisSubmitted(deviceId: String, faultCode: FaultCode) {
        _showDiagnoseSheet.value = false
        val drilldown = _activeDrilldown.value ?: return

        viewModelScope.launch {
            _isLoading.value = true
            restoreRepo.diagnoseFault(
                taskId = drilldown.id,
                deviceId = deviceId,
                faultCode = faultCode.name,
            ).fold(
                onSuccess = {
                    _toastMessage.emit(WiomLabels.get("toast.diagnosis_confirmed"))
                    closeDrilldown()
                    // INV-R-34: RECLASSIFIED card stays until CSP acknowledges
                },
                onFailure = {
                    // INV-R-31: Return to previous state + toast
                    _toastMessage.emit(WiomLabels.get("toast.diagnosis_denied"))
                    Log.e("RestoreVM", "Diagnose fault failed for ${drilldown.id}")
                },
            )
            _isLoading.value = false
        }
    }
}
