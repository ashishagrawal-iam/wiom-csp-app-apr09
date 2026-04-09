package com.wiom.csp.feature.home.ui.drilldowns.restore

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wiom.csp.core.data.repository.TaskRepository
import com.wiom.csp.core.model.ExecutionMode
import com.wiom.csp.core.model.ProofStepInfo
import com.wiom.csp.core.model.TaskDetail
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Restore ViewModel — manages card list, drilldown, proof flow, action sheets.
 */
@HiltViewModel
class RestoreViewModel @Inject constructor(
    private val repository: TaskRepository,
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

    init {
        viewModelScope.launch {
            repository.getTaskFeed().collect { result ->
                result.fold(
                    onSuccess = { feed ->
                        _cards.value = feed.tasks.filter { it.taskType == "RESTORE" }
                        _executors.value = feed.restoreExecutors.map {
                            RestoreExecutorData(it.id, it.name, it.isSelf)
                        }
                        scheduleTerminalDismissals()
                    },
                    onFailure = { /* empty stays */ },
                )
            }
        }
    }

    private fun scheduleTerminalDismissals() {
        viewModelScope.launch {
            _cards.value.filter { it.autoDismiss && it.dismissAfterSeconds > 0 }.forEach { card ->
                launch {
                    delay(card.dismissAfterSeconds * 1000L)
                    _cards.value = _cards.value.filter { it.id != card.id }
                }
            }
        }
    }

    fun onCardCtaClick(card: TaskDetail) {
        when (card.executionMode) {
            ExecutionMode.DIRECT -> {
                when (card.currentState) {
                    "RESPOND_NOW" -> startWorkOptimistic(card)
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
        if (card.autoDismiss) return
        if (card.currentState == "ESCALATED_PLATFORM_TAKEOVER") return
        openDrilldown(card)
    }

    private fun openDrilldown(card: TaskDetail) {
        _activeDrilldown.value = card
    }

    fun closeDrilldown() {
        _activeDrilldown.value = null
    }

    private fun startWorkOptimistic(card: TaskDetail) {
        val originalCards = _cards.value
        _cards.value = _cards.value.map {
            if (it.id == card.id) {
                it.copy(
                    currentState = "WORKING",
                    reasonTimerDisplay = "ठीक कर रहे हैं",
                    ctaLabelKey = "cta.resolve",
                    executionMode = ExecutionMode.DRILLDOWN_REQUIRED,
                )
            } else it
        }

        viewModelScope.launch {
            delay(1000)
            val serverRejects = false
            if (serverRejects) {
                _cards.value = originalCards
                _toastMessage.emit("शुरू नहीं हो पाया — फिर कोशिश करें")
            }
        }
    }

    fun onDrilldownCtaClick() {
        val drilldown = _activeDrilldown.value ?: return
        val restoreState = RestoreState.fromString(drilldown.currentState)
        when (restoreState) {
            RestoreState.RESPOND_NOW -> {
                val card = _cards.value.find { it.id == drilldown.id }
                if (card != null) startWorkOptimistic(card)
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

    private fun resolveFromDrilldown(drilldown: TaskDetail) {
        viewModelScope.launch {
            _cards.value = _cards.value.map {
                if (it.id == drilldown.id) {
                    it.copy(
                        currentState = "VERIFICATION_PENDING",
                        reasonTimerDisplay = "जाँच हो रही है",
                        ctaLabelKey = null,
                        isPassive = true,
                    )
                } else it
            }
            closeDrilldown()
        }
    }

    fun onProofStepAction(step: ProofStepInfo) {
        val drilldown = _activeDrilldown.value ?: return

        viewModelScope.launch {
            delay(1500)

            val result = if (step.id == "system_check") "PASS" else "PENDING"

            val updatedSteps = drilldown.proofSteps.map {
                if (it.id == step.id) it.copy(result = result) else it
            }

            val anyPass = updatedSteps.any { it.result == "PASS" }

            val finalSteps = if (result == "FAIL" && step.id == "system_check") {
                updatedSteps + ProofStepInfo(
                    id = "customer_confirm",
                    labelKey = "proof.customer_confirm",
                    result = "PENDING",
                    actionLabelKey = "proof.request_confirm",
                )
            } else {
                updatedSteps
            }

            _activeDrilldown.value = drilldown.copy(
                proofSteps = finalSteps,
                resolveEnabled = anyPass,
            )
        }
    }

    fun onMaskedCallClick() {
        viewModelScope.launch {
            delay(500)
            val callFailed = false
            if (callFailed) {
                _toastMessage.emit("कॉल विफल — फिर कोशिश करें")
            }
        }
    }

    fun onAssignClick() {
        _showExecutorSheet.value = true
    }

    fun onExecutorSheetDismiss() {
        _showExecutorSheet.value = false
    }

    fun onExecutorAssigned(executor: RestoreExecutorData) {
        _showExecutorSheet.value = false
        val drilldown = _activeDrilldown.value ?: return
        _activeDrilldown.value = drilldown.copy(
            executor = com.wiom.csp.core.model.ExecutorInfo(executor.id, executor.name, executor.isSelf),
        )
    }

    fun onDiagnoseClick() {
        _showDiagnoseSheet.value = true
    }

    fun onDiagnoseSheetDismiss() {
        _showDiagnoseSheet.value = false
    }

    fun onDiagnosisSubmitted(deviceId: String, faultCode: FaultCode) {
        _showDiagnoseSheet.value = false
        val drilldown = _activeDrilldown.value ?: return

        viewModelScope.launch {
            delay(1000)
            val systemConfirms = true

            if (systemConfirms) {
                _cards.value = _cards.value.map {
                    if (it.id == drilldown.id) {
                        it.copy(
                            currentState = "RECLASSIFIED",
                            reasonTimerDisplay = "Device issue — प्लेटफ़ॉर्म देखेगा",
                            ctaLabelKey = null,
                            isPassive = true,
                            autoDismiss = true,
                            dismissAfterSeconds = 4,
                        )
                    } else it
                }
                closeDrilldown()
                launch {
                    delay(4000)
                    _cards.value = _cards.value.filter { it.id != drilldown.id }
                }
            } else {
                _toastMessage.emit("Diagnosis not confirmed")
            }
        }
    }
}
