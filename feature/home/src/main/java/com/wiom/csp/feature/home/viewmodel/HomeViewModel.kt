package com.wiom.csp.feature.home.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wiom.csp.core.data.repository.TaskRepository
import com.wiom.csp.core.model.AssuranceChipData
import com.wiom.csp.core.model.ExecutionMode
import com.wiom.csp.core.model.TaskDetail
import com.wiom.csp.core.model.TimerState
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
class HomeViewModel @Inject constructor(
    private val repository: TaskRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            repository.getTaskFeed().collect { result ->
                result.fold(
                    onSuccess = { feed ->
                        _uiState.value = HomeUiState.Success(
                            cspName = feed.cspName,
                            roleLabel = feed.roleLabel,
                            cspId = feed.cspId,
                            chips = emptyList(), // Loaded separately via assurance data
                            tasks = feed.tasks,
                            batches = feed.batches,
                            incidents = feed.incidents,
                            banner = feed.banner,
                            installExecutors = feed.installExecutors,
                            restoreExecutors = feed.restoreExecutors,
                        )
                    },
                    onFailure = { _uiState.value = HomeUiState.Error(it.message ?: "Unknown error") },
                )
            }
        }
        viewModelScope.launch {
            repository.getAssuranceData().collect { result ->
                result.fold(
                    onSuccess = { data ->
                        updateSuccess { state ->
                            state.copy(
                                chips = data.chips,
                                connectionGroups = data.connectionGroups,
                                earningsData = data.earningsData,
                                qualityData = data.qualityData,
                                exposureData = data.exposureData,
                            )
                        }
                    },
                    onFailure = { /* chips stay empty */ },
                )
            }
        }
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
                when (card.currentState) {
                    "SCHEDULED" -> {
                        morphCard(card.id) { it.copy(
                            currentState = "IN_PROGRESS",
                            reasonTimerDisplay = "\u091A\u0932 \u0930\u0939\u093E \u0939\u0948",
                            timerState = TimerState.NORMAL,
                            ctaLabelKey = null,
                            isPassive = true,
                        )}
                        updateSuccess { it.copy(toastMessage = "${card.typeLabelHi} #${card.id} \u2014 \u0936\u0941\u0930\u0942 \u0939\u094B \u0917\u092F\u093E") }
                    }
                    "RESPOND_NOW" -> {
                        morphCard(card.id) { it.copy(
                            currentState = "WORKING",
                            reasonTimerDisplay = "3 \u0918\u0902\u091F\u0947 20 \u092E\u093F\u0928\u091F \u092C\u093E\u0915\u0940",
                            timerState = TimerState.URGENT,
                            ctaLabelKey = "cta.resolve",
                            executionMode = ExecutionMode.DRILLDOWN_REQUIRED,
                        )}
                        updateSuccess { it.copy(toastMessage = "\u0930\u093F\u0938\u094D\u091F\u094B\u0930 #${card.id} \u2014 \u0936\u0941\u0930\u0942 \u0939\u094B \u0917\u092F\u093E") }
                    }
                    else -> {
                        updateSuccess { it.copy(toastMessage = "${card.typeLabelHi} #${card.id} \u2014 \u092D\u0947\u091C\u093E \u091C\u093E \u0930\u0939\u093E \u0939\u0948") }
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

    fun onSlotSubmitted(cardId: String) {
        _actionSheetTask.value = null

        morphCard(cardId) { it.copy(
            currentState = "AWAITING_CUSTOMER_SELECTION",
            reasonTimerDisplay = "\u0917\u094D\u0930\u093E\u0939\u0915 \u091A\u0941\u0928 \u0930\u0939\u093E \u0939\u0948",
            timerState = TimerState.NORMAL,
            ctaLabelKey = null,
            isPassive = true,
            executionMode = ExecutionMode.DIRECT,
        )}
        updateSuccess { it.copy(toastMessage = "\u0938\u092E\u092F \u092D\u0947\u091C \u0926\u093F\u092F\u093E \u0917\u092F\u093E") }

        viewModelScope.launch {
            delay(3000)
            morphCard(cardId) { it.copy(
                currentState = "SLOT_CONFIRMED",
                reasonTimerDisplay = "\u0915\u0932 3-5 PM \u00B7 \u0935\u094D\u092F\u0915\u094D\u0924\u093F \u091A\u0941\u0928\u0947\u0902",
                timerState = TimerState.NORMAL,
                ctaLabelKey = "cta.assign",
                isPassive = false,
                executionMode = ExecutionMode.ACTION_SHEET,
            )}
            updateSuccess { it.copy(toastMessage = "\u0917\u094D\u0930\u093E\u0939\u0915 \u0928\u0947 \u0938\u092E\u092F \u091A\u0941\u0928 \u0932\u093F\u092F\u093E") }
        }
    }

    fun onExecutorAssigned(cardId: String) {
        _actionSheetTask.value = null

        morphCard(cardId) { it.copy(
            currentState = "SCHEDULED",
            reasonTimerDisplay = "\u0906\u091C 3-5 PM \u00B7 \u0936\u0941\u0930\u0942 \u0915\u0930\u0947\u0902",
            timerState = TimerState.NORMAL,
            ctaLabelKey = "cta.start_work",
            isPassive = false,
            executionMode = ExecutionMode.DIRECT,
        )}
        updateSuccess { it.copy(toastMessage = "\u0935\u094D\u092F\u0915\u094D\u0924\u093F \u0924\u092F \u0939\u094B \u0917\u092F\u093E") }
    }

    fun onExitConfirmed(cardId: String) {
        removeCard(cardId)
        updateSuccess { it.copy(toastMessage = "\u0915\u093E\u092E \u0935\u093E\u092A\u0938 \u0915\u0930 \u0926\u093F\u092F\u093E") }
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
        _uiState.value = HomeUiState.Loading
        loadData()
    }

    private fun updateSuccess(transform: (HomeUiState.Success) -> HomeUiState.Success) {
        _uiState.update { current ->
            if (current is HomeUiState.Success) transform(current) else current
        }
    }
}
