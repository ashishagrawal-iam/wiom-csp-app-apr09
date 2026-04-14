package com.wiom.csp.feature.home.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wiom.csp.core.common.connectivity.ConnectivityObserver
import com.wiom.csp.core.common.connectivity.OfflineGuard
import com.wiom.csp.core.common.labels.WiomLabels
import com.wiom.csp.core.data.repository.AssuranceDebugConfig
import com.wiom.csp.core.data.repository.AssuranceDebugEvent
import com.wiom.csp.core.data.repository.CachingTaskRepository
import com.wiom.csp.core.data.repository.HomeDebugConfig
import com.wiom.csp.core.data.repository.HomeDebugEvent
import com.wiom.csp.core.data.repository.MockTaskRepository
import com.wiom.csp.core.data.repository.RestoreDebugConfig
import com.wiom.csp.core.data.repository.RestoreDebugEvent
import com.wiom.csp.core.data.repository.TaskRepository
import com.wiom.csp.core.model.AssuranceChipData
import com.wiom.csp.core.model.BannerData
import com.wiom.csp.core.model.BannerSeverity
import com.wiom.csp.core.model.ExecutionMode
import com.wiom.csp.core.model.TaskDetail
import com.wiom.csp.feature.home.ui.HomeUiState
import com.wiom.csp.core.logging.WiomLog
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: TaskRepository,
    private val connectivity: ConnectivityObserver,
    private val offlineGuard: OfflineGuard,
    private val mockTaskRepository: MockTaskRepository,
) : ViewModel() {

    private val log = WiomLog.forClass<HomeViewModel>()

    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    // Tracks whether a pull-to-refresh is in progress (shown in UI)
    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    // Cast for cache operations — safe because DI always provides CachingTaskRepository
    private val cachingRepo get() = repository as CachingTaskRepository

    // Assurance data cached here — applied whenever task feed state transitions to Success
    private var cachedAssurance: com.wiom.csp.core.model.AssuranceData? = null

    companion object {
        private const val POLL_INTERVAL_MS = 30_000L // 30 seconds
    }

    init {
        log.d("init", "HomeViewModel created")
        loadAssuranceData()
        observeCache()
        observeConnectivity()
        observeOfflineToasts()
        refreshOnOpen()
        // startPeriodicPoll() — activate when real API replaces mock (see TODO.md #8)
    }

    /**
     * Observe connectivity. When offline, inject synthetic banner.
     * When online, clear offline banner (other banners stay).
     */
    private fun observeConnectivity() {
        connectivity.isOnline.onEach { online ->
            log.i("connectivity", if (online) "online" else "offline — injecting banner")
            updateSuccess { state ->
                if (!online) {
                    state.copy(
                        banner = BannerData(
                            type = "offline",
                            severity = BannerSeverity.WARNING,
                            textHi = WiomLabels.get("banner.offline"),
                            textEn = "Offline — showing last data",
                            dismissible = false,
                        ),
                        showBanner = true,
                    )
                } else {
                    // Clear offline banner if it was the current one. Leave other banners intact.
                    if (state.banner?.type == "offline") {
                        state.copy(banner = null)
                    } else state
                }
            }
        }.launchIn(viewModelScope)
    }

    /**
     * Observe offline guard toasts — forward to UI as toastMessage.
     */
    private fun observeOfflineToasts() {
        offlineGuard.toastEvents.onEach { msg ->
            updateSuccess { it.copy(toastMessage = msg) }
        }.launchIn(viewModelScope)
    }

    /**
     * Load assurance data first — store it so it can be applied when task feed arrives.
     */
    private fun loadAssuranceData() {
        viewModelScope.launch {
            repository.getAssuranceData().collect { result ->
                result.onSuccess { data ->
                    log.d("assurance", "loaded — chips=${data.chips.size}")
                    cachedAssurance = data
                    // Apply immediately if state is already Success
                    updateSuccess { state ->
                        state.copy(
                            chips = data.chips,
                            connectionGroups = data.connectionGroups,
                            earningsData = data.earningsData,
                            qualityData = data.qualityData,
                            exposureData = data.exposureData,
                        )
                    }
                }.onFailure { log.e("assurance", "load failed", it) }
            }
        }
    }

    /**
     * Observe Room Flow — instant cache render (< 500ms).
     * Per Constitution v2.1: "Every screen renders from local cache (SQLite)."
     */
    private fun observeCache() {
        viewModelScope.launch {
            repository.getTaskFeed().collect { result ->
                result.fold(
                    onSuccess = { feed ->
                        log.d("feed", "cache emit — tasks=${feed.tasks.size} batches=${feed.batches.size} incidents=${feed.incidents.size}")
                        val existing = _uiState.value as? HomeUiState.Success
                        val assurance = cachedAssurance
                        _uiState.value = HomeUiState.Success(
                            cspName = feed.cspName,
                            roleLabel = feed.roleLabel,
                            cspId = feed.cspId,
                            // Apply assurance data from cache or existing state
                            chips = assurance?.chips ?: existing?.chips ?: emptyList(),
                            connectionGroups = assurance?.connectionGroups ?: existing?.connectionGroups ?: emptyList(),
                            earningsData = assurance?.earningsData ?: existing?.earningsData,
                            qualityData = assurance?.qualityData ?: existing?.qualityData,
                            exposureData = assurance?.exposureData ?: existing?.exposureData,
                            showBanner = existing?.showBanner ?: true,
                            toastMessage = existing?.toastMessage,
                            // Feed data from Room
                            tasks = feed.tasks,
                            batches = feed.batches,
                            incidents = feed.incidents,
                            banner = feed.banner,
                            installExecutors = feed.installExecutors,
                            restoreExecutors = feed.restoreExecutors,
                        )
                    },
                    onFailure = {
                        // Only show error if no cached data exists
                        if (_uiState.value is HomeUiState.Loading) {
                            // Wait for refresh to populate cache
                        }
                    },
                )
            }
        }
    }

    // Whether initial data has been loaded (prevents refresh from overwriting local morphs with mock data)
    private var initialLoadDone = false

    /**
     * Initial load — fetches from source on cold start only.
     * Per android-creating-screens skill: fires on cold start.
     * Errors are non-fatal — log only, cached data stays visible.
     */
    private fun refreshOnOpen() {
        if (initialLoadDone) return // Don't overwrite local morphs with mock data
        viewModelScope.launch {
            log.d("refresh", "starting cold-start refresh")
            _isRefreshing.value = true
            try {
                cachingRepo.refreshFromSource()
                initialLoadDone = true
                log.d("refresh", "cold-start refresh complete")
            } catch (e: Exception) {
                log.e("refresh", "background refresh failed — showing cached data", e)
            } finally {
                _isRefreshing.value = false
            }
        }
    }

    /**
     * Pull-to-refresh — user-triggered swipe down.
     * With real API: fetches latest from server.
     * With mock: briefly shows indicator then completes (doesn't overwrite morphed state).
     */
    fun onPullToRefresh() {
        viewModelScope.launch {
            _isRefreshing.value = true
            try {
                cachingRepo.refreshFromSource()
            } catch (e: Exception) {
                Log.e("HomeViewModel", "Pull-to-refresh failed", e)
            } finally {
                _isRefreshing.value = false
            }
        }
    }

    /**
     * Periodic poll — every 30s, silently refresh in background.
     * When real API arrives, this calls cachingRepo.refreshFromSource()
     * to pick up server-side state changes. With mock, it's a no-op.
     */
    private fun startPeriodicPoll() {
        viewModelScope.launch {
            while (true) {
                delay(POLL_INTERVAL_MS)
                // With real API: cachingRepo.refreshFromSource()
                // With mock: no-op (local morphs are the source of truth)
            }
        }
    }

    // --- Card state machine: morph via Room (triggers Flow → UI auto-updates) ---

    private fun morphCard(cardId: String, transform: (TaskDetail) -> TaskDetail) {
        viewModelScope.launch {
            cachingRepo.morphTask(cardId, transform)
        }
    }

    private fun removeCard(cardId: String) {
        viewModelScope.launch {
            cachingRepo.removeTask(cardId)
        }
    }

    // --- Action sheets (triggered from drilldown, not card) ---

    private val _actionSheetTask = MutableStateFlow<TaskDetail?>(null)
    val actionSheetTask: StateFlow<TaskDetail?> = _actionSheetTask.asStateFlow()

    fun onDismissActionSheet() {
        _actionSheetTask.value = null
    }

    // --- Action sheet completion callbacks ---

    fun onSlotSubmitted(cardId: String) {
        if (!offlineGuard.checkOrToast()) return
        _actionSheetTask.value = null

        morphCard(cardId) { it.copy(
            currentState = "AWAITING_CUSTOMER_SELECTION",
            reasonTimerDisplay = WiomLabels.get("morph.awaiting_customer"),
            ctaLabelKey = null,  // No action — waiting on customer
        )}
        updateSuccess { it.copy(toastMessage = WiomLabels.get("toast.slot_submitted")) }

        viewModelScope.launch {
            delay(3000)
            morphCard(cardId) { it.copy(
                currentState = "SLOT_CONFIRMED",
                reasonTimerDisplay = WiomLabels.get("morph.slot_confirmed"),
                ctaLabelKey = "cta.assign_executor",  // Next action
            )}
            updateSuccess { it.copy(toastMessage = WiomLabels.get("toast.slot_confirmed")) }
        }
    }

    fun onExecutorAssigned(cardId: String, executorName: String, isSelf: Boolean) {
        if (!offlineGuard.checkOrToast()) return
        _actionSheetTask.value = null

        val displayName = if (isSelf) WiomLabels.get("morph.executor_self") else WiomLabels.format("morph.executor_delegated", mapOf("name" to executorName))
        val state = if (isSelf) "SCHEDULED" else "DELEGATED_NOT_STARTED"
        morphCard(cardId) { it.copy(
            currentState = state,
            reasonTimerDisplay = displayName,
            executorName = if (isSelf) null else executorName,
            executor = com.wiom.csp.core.model.ExecutorInfo(
                id = executorName.lowercase().replace(" ", "_"),
                name = executorName,
                isSelf = isSelf,
            ),
            ctaLabelKey = if (isSelf) "cta.start_work" else null,
        )}
        updateSuccess { it.copy(toastMessage = WiomLabels.format("toast.executor_assigned", mapOf("name" to executorName))) }
    }

    fun onExitConfirmed(cardId: String) {
        if (!offlineGuard.checkOrToast()) return
        removeCard(cardId)
        updateSuccess { it.copy(toastMessage = WiomLabels.get("toast.exit_confirmed")) }
    }

    // --- CTA tap → routing based on execution_mode [SC INV-HF-10] ---

    fun onCtaTapped(task: TaskDetail) {
        when (task.executionMode) {
            ExecutionMode.DIRECT -> {
                if (!offlineGuard.checkOrToast()) return
                // Fire action immediately. With real API: POST fires here, server pushes morph.
                // With mock: optimistic morph simulates server response [SC INV-HF-11].
                morphCard(task.id) { it.copy(
                    currentState = "IN_PROGRESS",
                    reasonTimerDisplay = WiomLabels.get("morph.in_progress"),
                    ctaLabelKey = null,
                    ctaLabelDisplay = null,
                    ctaAction = null,
                    isPassive = true,
                )}
                updateSuccess { it.copy(toastMessage = WiomLabels.get("toast.work_started")) }
            }
            ExecutionMode.ACTION_SHEET -> _actionSheetTask.value = task
            ExecutionMode.DRILLDOWN_REQUIRED -> _selectedTask.value = task
        }
    }

    // --- Card auto-dismiss [SC INV-HF-14] ---

    fun onCardAutoDismiss(cardId: String) {
        removeCard(cardId)
    }

    // --- Restore flow callbacks ---

    fun onRestoreExecutorAssigned(cardId: String, executorName: String, isSelf: Boolean) {
        if (!offlineGuard.checkOrToast()) return

        val executor = com.wiom.csp.core.model.ExecutorInfo(
            id = executorName.lowercase().replace(" ", "_"),
            name = executorName,
            isSelf = isSelf,
        )

        if (isSelf) {
            // Self → transition to WORKING with resolve CTA
            morphCard(cardId) { it.copy(
                currentState = "WORKING",
                statusLabel = "\u0915\u093E\u092E \u091A\u0932 \u0930\u0939\u093E \u0939\u0948",
                reasonTimerDisplay = "\u0915\u093E\u092E \u0936\u0941\u0930\u0942 \u00B7 \u0906\u092A",
                executor = executor,
                canReassign = true,
                ctaLabelKey = "cta.resolve",
            )}
            updateSuccess { it.copy(toastMessage = "\u0915\u093E\u092E \u0936\u0941\u0930\u0942") }
        } else {
            // Team member → DELEGATED_NOT_STARTED
            morphCard(cardId) { it.copy(
                currentState = "DELEGATED_NOT_STARTED",
                reasonTimerDisplay = "$executorName \u0915\u094B \u0926\u093F\u092F\u093E",
                executor = executor,
                ctaLabelKey = null,
            )}
            updateSuccess { it.copy(toastMessage = "$executorName \u0915\u094B \u0926\u093F\u092F\u093E \u0917\u092F\u093E") }
        }
    }

    fun onRestoreProofAction(cardId: String, proofStep: com.wiom.csp.core.model.ProofStepInfo) {
        viewModelScope.launch {
            delay(1500)
            // Mark this step as PASS and check if all done
            var allPass = false
            morphCard(cardId) { task ->
                val updatedSteps = task.proofSteps.map { step ->
                    if (step.id == proofStep.id) step.copy(result = "PASS") else step
                }
                allPass = updatedSteps.all { it.result == "PASS" }
                task.copy(proofSteps = updatedSteps)
            }
            updateSuccess { it.copy(toastMessage = "\u2713 \u091C\u093E\u0901\u091A \u092A\u0942\u0930\u0940") }

            // All steps passed → auto-resolve → auto-back
            if (allPass) {
                delay(1000)
                morphCard(cardId) { it.copy(
                    currentState = "RESOLVED",
                    statusLabel = "\u2713 \u0939\u0932 \u0939\u094B \u0917\u092F\u093E",
                    reasonTimerDisplay = "\u2713 \u0939\u0932 \u0939\u094B \u0917\u092F\u093E",
                    ctaLabelKey = null,
                )}
                updateSuccess { it.copy(toastMessage = "\u2713 \u0939\u0932 \u0939\u094B \u0917\u092F\u093E") }
                delay(2000)
                // Remove resolved card from feed before navigating back
                removeCard(cardId)
                _selectedTask.value = null
            }
        }
    }

    fun onRestoreResolve(cardId: String) {
        if (!offlineGuard.checkOrToast()) return
        // Inject proof steps (all non-automatic so user can tap each)
        morphCard(cardId) { it.copy(
            currentState = "VERIFICATION_PENDING",
            statusLabel = "\u091C\u093E\u0901\u091A \u0915\u0930\u0947\u0902",
            ctaLabelKey = null,
            proofSteps = listOf(
                com.wiom.csp.core.model.ProofStepInfo(id = "system_check", labelKey = "proof.system_check", isAutomatic = false, actionLabelKey = "proof.run_check"),
                com.wiom.csp.core.model.ProofStepInfo(id = "customer_confirm", labelKey = "proof.customer_confirm", isAutomatic = false, actionLabelKey = "proof.request_confirm"),
            ),
        )}
    }

    // --- Card body tap → drilldown (full screen) ---

    private val _selectedTask = MutableStateFlow<TaskDetail?>(null)
    val selectedTask: StateFlow<TaskDetail?> = _selectedTask.asStateFlow()

    fun onCardBodyClick(card: TaskDetail) {
        if (!card.drilldownAvailable) return  // passive resolved cards have no drilldown [SC INV-HF-13]
        _selectedTask.value = card
        // No updateCount reset here — CSP needs to see timeline highlights inside.
        // Acknowledgement happens on exit (onDismissTaskDrilldown).
    }

    fun onDismissTaskDrilldown() {
        val task = _selectedTask.value
        _selectedTask.value = null
        if (task != null) {
            // Acknowledge — server resets update_count. With mock: simulate server reset.
            morphCard(task.id) { it.copy(updateCount = 0, lastUpdateTime = "") }

            // Terminal cards removed after acknowledgement
            val currentState = (_uiState.value as? HomeUiState.Success)
                ?.tasks?.find { it.id == task.id }?.currentState
            if (currentState in listOf("RESOLVED", "RECLASSIFIED")) {
                log.d("drilldown", "removing terminal task=${task.id} state=$currentState")
                removeCard(task.id)
            }
        }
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

    /**
     * Cross-link from one drilldown to another (e.g. Exposure → Quality).
     * Finds the target chip by id in the current chip list and selects it.
     * No-op if the target chip isn't in the current assurance strip.
     */
    fun onCrossLinkToChip(targetChipId: String) {
        val chips = (_uiState.value as? HomeUiState.Success)?.chips ?: return
        val target = chips.find { it.id == targetChipId } ?: return
        _selectedChip.value = target
    }

    /**
     * ENG-07 fix: handle cross-link click from ConnectionRowItem.
     * When CSP taps a connection row that has an active task, navigate to that task card.
     * Close the chip drilldown sheet and open the task drilldown.
     */
    fun onConnectionRowClick(row: com.wiom.csp.core.model.ConnectionRow) {
        // Find the task associated with this connection (match by ID or locality)
        val task = (_uiState.value as? HomeUiState.Success)?.tasks?.find { it.id == row.id }
        if (task != null) {
            _selectedChip.value = null  // close chip drilldown
            _selectedTask.value = task  // open task drilldown
        }
        // If no matching task found, do nothing (defensive — shouldn't happen per §2.14 rule
        // "chevron only shown if hasActiveTask AND destination is deterministic").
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
        refreshOnOpen()
    }

    private fun updateSuccess(transform: (HomeUiState.Success) -> HomeUiState.Success) {
        _uiState.update { current ->
            if (current is HomeUiState.Success) transform(current) else current
        }
    }

    // --- Debug panel support ---

    fun applyHomeDebugConfig(config: HomeDebugConfig) {
        viewModelScope.launch {
            mockTaskRepository.debugOverrideHome(config)
            cachingRepo.refreshFromSource()
        }
    }

    fun applyAssuranceDebugConfig(config: AssuranceDebugConfig) {
        viewModelScope.launch {
            mockTaskRepository.debugOverrideAssurance(config)
        }
    }

    fun applyRestoreDebugConfig(config: RestoreDebugConfig) {
        viewModelScope.launch {
            mockTaskRepository.debugOverrideRestore(config)
            cachingRepo.refreshFromSource()
        }
    }

    fun triggerHomeDebugEvent(event: HomeDebugEvent) {
        viewModelScope.launch {
            mockTaskRepository.triggerHomeEvent(event)
            cachingRepo.refreshFromSource()
        }
    }

    fun triggerAssuranceDebugEvent(event: AssuranceDebugEvent) {
        viewModelScope.launch {
            mockTaskRepository.triggerAssuranceEvent(event)
        }
    }

    fun triggerRestoreDebugEvent(event: RestoreDebugEvent) {
        viewModelScope.launch {
            mockTaskRepository.triggerRestoreEvent(event)
            cachingRepo.refreshFromSource()
        }
    }
}
