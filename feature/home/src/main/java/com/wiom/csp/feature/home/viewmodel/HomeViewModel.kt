package com.wiom.csp.feature.home.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wiom.csp.core.model.AssuranceChipData
import com.wiom.csp.core.model.ExecutionMode
import com.wiom.csp.core.model.TaskDetail
import com.wiom.csp.core.model.TimerState
import com.wiom.csp.feature.home.mock.MockData
import com.wiom.csp.feature.home.ui.HomeUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor() : ViewModel() {

    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        _uiState.value = HomeUiState.Success(
            cspName = "Rajesh Kumar",
            roleLabel = "एडमिन",
            cspId = "CSP-1042",
            chips = MockData.chips,
            tasks = MockData.tasks,
            batches = MockData.batches,
            incidents = listOf(MockData.incident),
            banner = MockData.banner,
        )
    }

    // --- Card state machine: morph card in place ---

    private fun morphCard(cardId: String, transform: (TaskDetail) -> TaskDetail) {
        updateSuccess { state ->
            state.copy(tasks = state.tasks.map { card ->
                if (card.id == cardId) transform(card) else card
            })
        }
    }

    private fun removeCard(cardId: String) {
        updateSuccess { state ->
            state.copy(tasks = state.tasks.filter { it.id != cardId })
        }
    }

    // --- CTA tap routing by execution mode ---

    private val _actionSheetTask = MutableStateFlow<TaskDetail?>(null)
    val actionSheetTask: StateFlow<TaskDetail?> = _actionSheetTask.asStateFlow()

    fun onCtaClick(card: TaskDetail) {
        when (card.executionMode) {
            ExecutionMode.DIRECT -> {
                // Optimistic morph: SCHEDULED -> IN_PROGRESS, RESPOND_NOW -> WORKING
                when (card.currentState) {
                    "SCHEDULED" -> {
                        morphCard(card.id) { it.copy(
                            currentState = "IN_PROGRESS",
                            reasonTimerDisplay = "चल रहा है",
                            timerState = TimerState.NORMAL,
                            ctaLabelKey = null,
                            isPassive = true,
                        )}
                        updateSuccess { it.copy(toastMessage = "${card.typeLabelHi} #${card.id} — शुरू हो गया") }
                    }
                    "RESPOND_NOW" -> {
                        morphCard(card.id) { it.copy(
                            currentState = "WORKING",
                            reasonTimerDisplay = "3 घंटे 20 मिनट बाकी",
                            timerState = TimerState.URGENT,
                            ctaLabelKey = "cta.resolve",
                            executionMode = ExecutionMode.DRILLDOWN_REQUIRED,
                        )}
                        updateSuccess { it.copy(toastMessage = "रिस्टोर #${card.id} — शुरू हो गया") }
                    }
                    else -> {
                        updateSuccess { it.copy(toastMessage = "${card.typeLabelHi} #${card.id} — भेजा जा रहा है") }
                    }
                }
            }
            ExecutionMode.ACTION_SHEET -> {
                _actionSheetTask.value = card
            }
            ExecutionMode.DRILLDOWN_REQUIRED -> {
                _selectedTask.value = card
            }
        }
    }

    fun onDismissActionSheet() {
        _actionSheetTask.value = null
    }

    // --- Action sheet completion callbacks ---

    /** Slot Proposal submitted -> card morphs to AWAITING_CUSTOMER_SELECTION -> then SLOT_CONFIRMED */
    fun onSlotSubmitted(cardId: String) {
        _actionSheetTask.value = null

        // Step 1: morph to AWAITING_CUSTOMER_SELECTION (passive)
        morphCard(cardId) { it.copy(
            currentState = "AWAITING_CUSTOMER_SELECTION",
            reasonTimerDisplay = "ग्राहक चुन रहा है",
            timerState = TimerState.NORMAL,
            ctaLabelKey = null,
            isPassive = true,
            executionMode = ExecutionMode.DIRECT,
        )}
        updateSuccess { it.copy(toastMessage = "समय भेज दिया गया") }

        // Step 2: simulate customer confirmation after 3 seconds -> SLOT_CONFIRMED
        viewModelScope.launch {
            delay(3000)
            morphCard(cardId) { it.copy(
                currentState = "SLOT_CONFIRMED",
                reasonTimerDisplay = "कल 3-5 PM · व्यक्ति चुनें",
                timerState = TimerState.NORMAL,
                ctaLabelKey = "cta.assign",
                isPassive = false,
                executionMode = ExecutionMode.ACTION_SHEET,
            )}
            updateSuccess { it.copy(toastMessage = "ग्राहक ने समय चुन लिया") }
        }
    }

    /** Executor assigned -> card morphs to SCHEDULED */
    fun onExecutorAssigned(cardId: String) {
        _actionSheetTask.value = null

        morphCard(cardId) { it.copy(
            currentState = "SCHEDULED",
            reasonTimerDisplay = "आज 3-5 PM · शुरू करें",
            timerState = TimerState.NORMAL,
            ctaLabelKey = "cta.start_work",
            isPassive = false,
            executionMode = ExecutionMode.DIRECT,
        )}
        updateSuccess { it.copy(toastMessage = "व्यक्ति तय हो गया") }
    }

    /** Exit confirmed -> card disappears */
    fun onExitConfirmed(cardId: String) {
        removeCard(cardId)
        updateSuccess { it.copy(toastMessage = "काम वापस कर दिया") }
    }

    // --- Card body tap -> drilldown (full screen) ---

    private val _selectedTask = MutableStateFlow<TaskDetail?>(null)
    val selectedTask: StateFlow<TaskDetail?> = _selectedTask.asStateFlow()

    fun onCardBodyClick(card: TaskDetail) {
        _selectedTask.value = card
    }

    fun onDismissTaskDrilldown() {
        _selectedTask.value = null
    }

    // --- Chip tap -> assurance drilldown ---

    private val _selectedChip = MutableStateFlow<AssuranceChipData?>(null)
    val selectedChip: StateFlow<AssuranceChipData?> = _selectedChip.asStateFlow()

    fun onChipClick(chip: AssuranceChipData) {
        _selectedChip.value = chip
    }

    fun onDismissDrilldown() {
        _selectedChip.value = null
    }

    // --- Banner, toast, retry ---

    fun onDismissBanner() {
        updateSuccess { it.copy(showBanner = false) }
    }

    fun onDismissToast() {
        updateSuccess { it.copy(toastMessage = null) }
    }

    fun onRetry() {
        _uiState.value = HomeUiState.Success(
            cspName = "Rajesh Kumar",
            roleLabel = "एडमिन",
            cspId = "CSP-1042",
            chips = MockData.chips,
            tasks = MockData.tasks,
            batches = MockData.batches,
            incidents = listOf(MockData.incident),
            banner = MockData.banner,
        )
    }

    private fun updateSuccess(transform: (HomeUiState.Success) -> HomeUiState.Success) {
        _uiState.update { current ->
            if (current is HomeUiState.Success) transform(current) else current
        }
    }
}
