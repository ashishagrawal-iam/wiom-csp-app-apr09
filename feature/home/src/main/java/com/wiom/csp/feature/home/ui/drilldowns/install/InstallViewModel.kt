package com.wiom.csp.feature.home.ui.drilldowns.install

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wiom.csp.core.data.repository.TaskRepository
import com.wiom.csp.core.model.ExecutionMode
import com.wiom.csp.core.model.ExecutorInfo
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
 * Install ViewModel — manages card list, drilldown, action sheet flows.
 * Handles optimistic dispatch morph + rollback + toast.
 * No business logic — server sends states, app renders.
 */
@HiltViewModel
class InstallViewModel @Inject constructor(
    private val repository: TaskRepository,
) : ViewModel() {

    private val _cards = MutableStateFlow<List<TaskDetail>>(emptyList())
    val cards: StateFlow<List<TaskDetail>> = _cards.asStateFlow()

    private val _activeDrilldown = MutableStateFlow<TaskDetail?>(null)
    val activeDrilldown: StateFlow<TaskDetail?> = _activeDrilldown.asStateFlow()

    private val _showSlotSheet = MutableStateFlow(false)
    val showSlotSheet: StateFlow<Boolean> = _showSlotSheet.asStateFlow()

    private val _showExecutorSheet = MutableStateFlow(false)
    val showExecutorSheet: StateFlow<Boolean> = _showExecutorSheet.asStateFlow()

    private val _showExitSheet = MutableStateFlow(false)
    val showExitSheet: StateFlow<Boolean> = _showExitSheet.asStateFlow()

    private val _toastMessage = MutableSharedFlow<String>()
    val toastMessage: SharedFlow<String> = _toastMessage.asSharedFlow()

    private val _executors = MutableStateFlow<List<ExecutorData>>(emptyList())
    val executorList: StateFlow<List<ExecutorData>> = _executors.asStateFlow()

    // Keep property for backward compatibility with existing composable refs
    val executors: List<ExecutorData> get() = _executors.value

    init {
        viewModelScope.launch {
            repository.getTaskFeed().collect { result ->
                result.fold(
                    onSuccess = { feed ->
                        _cards.value = feed.tasks.filter { it.taskType == "INSTALL" }
                        _executors.value = feed.installExecutors.map {
                            ExecutorData(it.id, it.name, it.isSelf)
                        }
                    },
                    onFailure = { /* empty stays */ },
                )
            }
        }
    }

    /**
     * Handle CTA click from card — routes based on execution mode.
     */
    fun onCardCtaClick(card: TaskDetail) {
        when (card.executionMode) {
            ExecutionMode.ACTION_SHEET -> {
                when (card.currentState) {
                    "AWAITING_SLOT_PROPOSAL", "NEEDS_RESCHEDULING" -> _showSlotSheet.value = true
                    "SLOT_CONFIRMED" -> _showExecutorSheet.value = true
                }
            }
            ExecutionMode.DIRECT -> {
                when (card.currentState) {
                    "SCHEDULED" -> dispatchOptimistic(card)
                }
            }
            ExecutionMode.DRILLDOWN_REQUIRED -> {
                openDrilldown(card)
            }
        }
    }

    /**
     * Open drilldown for card body tap or "dekhein >" tap.
     */
    fun onCardBodyClick(card: TaskDetail) {
        openDrilldown(card)
    }

    private fun openDrilldown(card: TaskDetail) {
        _activeDrilldown.value = card
    }

    fun closeDrilldown() {
        _activeDrilldown.value = null
    }

    /**
     * DIRECT optimistic dispatch: SCHEDULED -> IN_PROGRESS.
     * Rollback + toast on server reject.
     */
    private fun dispatchOptimistic(card: TaskDetail) {
        val originalCards = _cards.value
        // Optimistic morph
        _cards.value = _cards.value.map {
            if (it.id == card.id) {
                it.copy(
                    currentState = "IN_PROGRESS",
                    reasonTimerDisplay = "इंस्टॉल चल रहा है",
                    ctaLabelKey = null,
                    // Card no longer has passive state — all cards behave identically
                )
            } else it
        }

        // Simulate server call
        viewModelScope.launch {
            delay(1000)
            val serverRejects = false // Mock: server accepts
            if (serverRejects) {
                // Rollback
                _cards.value = originalCards
                _toastMessage.emit("डिस्पैच विफल — फिर कोशिश करें")
            }
        }
    }

    /**
     * Masked call — DIRECT, no state change. Fail -> error toast.
     */
    fun onMaskedCallClick() {
        viewModelScope.launch {
            delay(500)
            val callFailed = false
            if (callFailed) {
                _toastMessage.emit("कॉल विफल — फिर कोशिश करें")
            }
        }
    }

    // -- Sheet actions --

    fun onSlotSheetDismiss() {
        _showSlotSheet.value = false
    }

    fun onSlotsSubmitted(s1Date: String, s1Time: String, s2Date: String, s2Time: String) {
        _showSlotSheet.value = false
        viewModelScope.launch {
            _cards.value = _cards.value.map {
                if (it.currentState in listOf("AWAITING_SLOT_PROPOSAL", "NEEDS_RESCHEDULING")) {
                    it.copy(
                        currentState = "AWAITING_CUSTOMER_SELECTION",
                        reasonTimerDisplay = "ग्राहक चुन रहा है",
                        ctaLabelKey = null,
                        // Card no longer has passive state — all cards behave identically
                    )
                } else it
            }
        }
    }

    fun onExecutorSheetDismiss() {
        _showExecutorSheet.value = false
    }

    fun onExecutorAssigned(executor: ExecutorData) {
        _showExecutorSheet.value = false
        viewModelScope.launch {
            _cards.value = _cards.value.map {
                if (it.currentState == "SLOT_CONFIRMED") {
                    it.copy(
                        currentState = "SCHEDULED",
                        reasonTimerDisplay = "तैयार — भेजने से पहले",
                        ctaLabelKey = "cta.dispatch",
                        executionMode = ExecutionMode.DIRECT,
                    )
                } else it
            }
        }
    }

    fun onExitSheetDismiss() {
        _showExitSheet.value = false
    }

    fun onExitClick() {
        _showExitSheet.value = true
    }

    fun onExitConfirmed(reason: ExitReason) {
        _showExitSheet.value = false
        viewModelScope.launch {
            val drilldownId = _activeDrilldown.value?.id
            _activeDrilldown.value = null
            _cards.value = _cards.value.filter { it.id != drilldownId }
        }
    }

    /**
     * Drilldown CTA click — same logic as card CTA.
     */
    fun onDrilldownCtaClick() {
        val drilldown = _activeDrilldown.value ?: return
        when (drilldown.executionMode) {
            ExecutionMode.ACTION_SHEET -> {
                val installState = InstallState.fromString(drilldown.currentState)
                when (installState) {
                    InstallState.AWAITING_SLOT_PROPOSAL,
                    InstallState.NEEDS_RESCHEDULING -> _showSlotSheet.value = true
                    InstallState.SLOT_CONFIRMED -> _showExecutorSheet.value = true
                    else -> {}
                }
            }
            ExecutionMode.DIRECT -> {
                val card = _cards.value.find { it.id == drilldown.id }
                if (card != null) dispatchOptimistic(card)
            }
            ExecutionMode.DRILLDOWN_REQUIRED -> {}
        }
    }
}
