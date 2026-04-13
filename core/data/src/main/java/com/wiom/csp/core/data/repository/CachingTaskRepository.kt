package com.wiom.csp.core.data.repository

import com.wiom.csp.core.database.dao.TaskDao
import com.wiom.csp.core.database.entity.TaskEntity
import com.wiom.csp.core.model.AssuranceChipData
import com.wiom.csp.core.model.AssuranceData
import com.wiom.csp.core.model.ChipValueType
import com.wiom.csp.core.model.ConnectionGroup
import com.wiom.csp.core.model.ConnectionRow
import com.wiom.csp.core.model.EarningsData
import com.wiom.csp.core.model.ExposureData
import com.wiom.csp.core.model.P15Window
import com.wiom.csp.core.model.QualityData
import com.wiom.csp.core.model.QualityDomain
import com.wiom.csp.core.model.RecoveryProgress
import com.wiom.csp.core.model.TaskDetail
import com.wiom.csp.core.model.TaskFeedData
import com.wiom.csp.core.model.ZoneData
import com.wiom.csp.core.model.BannerData
import com.wiom.csp.core.model.BannerSeverity
import com.wiom.csp.core.model.BatchBlockData
import com.wiom.csp.core.model.BatchItemData
import com.wiom.csp.core.model.ExecutionMode
import com.wiom.csp.core.model.ExecutorInfo
import com.wiom.csp.core.model.IncidentBlockData
import com.wiom.csp.core.model.TimerState
import com.wiom.csp.core.network.service.BatchApiDto
import com.wiom.csp.core.network.service.BatchItemApiDto
import com.wiom.csp.core.network.service.ConnectionsApiResponse
import com.wiom.csp.core.network.service.EarningsApiResponse
import com.wiom.csp.core.network.service.ExposureApiResponse
import com.wiom.csp.core.network.service.FeedApiResponse
import com.wiom.csp.core.network.service.FeedBannerDto
import com.wiom.csp.core.network.service.HomeApiService
import com.wiom.csp.core.network.service.IncidentApiDto
import com.wiom.csp.core.network.service.QualityApiResponse
import com.wiom.csp.core.network.service.StripApiResponse
import com.wiom.csp.core.network.service.TaskCardDto
import com.wiom.csp.core.data.session.CspProfileSource
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Cache-first TaskRepository.
 *
 * Pattern (per Constitution v2.1 + android-creating-screens skill):
 * - UI observes Room Flow → instant cache render (< 500ms)
 * - GET /home/feed writes to Room → Flow auto-emits → UI updates
 * - Offline = show cached data, never block
 */
@Singleton
class CachingTaskRepository @Inject constructor(
    private val taskDao: TaskDao,
    private val homeApi: HomeApiService,
    private val profileSource: CspProfileSource,
    private val mockDataSource: MockTaskRepository,
) : TaskRepository {

    companion object {
        // Flip to true to skip all network calls and serve mock data (staging / no-backend QA).
        private const val USE_MOCK = true
    }

    // In-memory detail cache — keyed by task ID.
    // Room stores id/type/state (lightweight). Full TaskDetail lives here.
    // When real API arrives, this becomes rawJson deserialization from Room.
    private val detailCache = MutableStateFlow<Map<String, TaskDetail>>(emptyMap())

    // Feed metadata (CSP name, batches, incidents, etc.) — not per-task, cached in memory
    private val feedMetaCache = MutableStateFlow<TaskFeedData?>(null)

    override fun getTaskFeed(): Flow<Result<TaskFeedData>> {
        return combine(taskDao.observeAll(), detailCache, feedMetaCache) { entities, details, meta ->
            if (meta == null) {
                // No cache yet — will be populated by refreshFromSource()
                Result.failure(Exception("Cache empty — awaiting first load"))
            } else {
                // Rebuild feed from Room-ordered entities + detail cache
                val orderedTasks = entities.mapNotNull { entity -> details[entity.id] }
                Result.success(meta.copy(tasks = orderedTasks))
            }
        }
    }

    override fun getAssuranceData(): Flow<Result<AssuranceData>> = flow {
        if (USE_MOCK) {
            mockDataSource.getAssuranceData().collect { emit(it) }
            return@flow
        }
        try {
            coroutineScope {
                val stripJob = async { homeApi.getStrip() }
                val connectionsJob = async { homeApi.getConnections() }
                val earningsJob = async { homeApi.getEarnings() }
                val qualityJob = async { homeApi.getQuality() }
                val exposureJob = async { homeApi.getExposure() }

                emit(
                    Result.success(
                        AssuranceData(
                            chips = stripJob.await().toChips(),
                            connectionGroups = connectionsJob.await().toConnectionGroups(),
                            earningsData = earningsJob.await().toEarningsData(),
                            qualityData = qualityJob.await().toQualityData(),
                            exposureData = exposureJob.await().toExposureData(),
                        )
                    )
                )
            }
        } catch (e: Exception) {
            Timber.e(e, "Failed to fetch assurance data from API — falling back to mock")
            try {
                mockDataSource.getAssuranceData().collect { mockResult ->
                    emit(mockResult)
                }
            } catch (mockError: Exception) {
                Timber.e(mockError, "Mock fallback also failed")
                emit(Result.failure(e))
            }
        }
    }

    /**
     * Refresh from GET /home/feed.
     * Writes to Room + updates detail cache → Room Flow emits → UI auto-updates.
     *
     * Dev scaffold: on API failure, falls back to MockTaskRepository so the home screen
     * stays usable when QA backend is down. Mirrors the getAssuranceData() pattern.
     * Removal tracked in TODO_Backend_Integrations.md — remove once /home/feed is stable.
     */
    suspend fun refreshFromSource() {
        val feed = if (USE_MOCK) fetchFeedFromMock() else fetchFromApi().getOrNull() ?: fetchFeedFromMock()
        feed ?: return

        // Update in-memory detail cache
        val detailMap = feed.tasks.associateBy { it.id }
        detailCache.value = detailMap

        // Update feed metadata
        feedMetaCache.value = feed

        // Write to Room — triggers observeAll() Flow emission → UI re-renders
        // Clear first so stale cached tasks (from previous app versions) are removed.
        taskDao.deleteAll()
        // Assign decreasing timestamps so ORDER BY updated_at DESC preserves server order:
        // index 0 (highest priority) gets the highest timestamp → appears first.
        val baseTime = System.currentTimeMillis()
        val entities = feed.tasks.mapIndexed { index, task ->
            TaskEntity(
                id = task.id,
                taskType = task.taskType,
                currentState = task.currentState,
                updatedAt = baseTime - index,
            )
        }
        taskDao.upsertAll(entities)
    }

    /**
     * Morph a task in cache — used by ViewModel for optimistic updates.
     * Updates both Room (triggers Flow) and detail cache.
     * Preserves original updatedAt to maintain server-defined feed order [SC INV-HF-12].
     */
    suspend fun morphTask(taskId: String, transform: (TaskDetail) -> TaskDetail) {
        val current = detailCache.value[taskId] ?: return
        val updated = transform(current)

        // Update detail cache
        detailCache.value = detailCache.value + (taskId to updated)

        // Preserve original updatedAt so ORDER BY updated_at DESC keeps server order intact
        val originalUpdatedAt = taskDao.getById(taskId)?.updatedAt ?: System.currentTimeMillis()
        taskDao.upsertAll(
            listOf(
                TaskEntity(
                    id = updated.id,
                    taskType = updated.taskType,
                    currentState = updated.currentState,
                    updatedAt = originalUpdatedAt,
                )
            )
        )
    }

    /**
     * Remove a task from cache — used for terminal state removal after acknowledgement.
     */
    suspend fun removeTask(taskId: String) {
        detailCache.value = detailCache.value - taskId
        taskDao.deleteById(taskId)
    }

    private suspend fun fetchFromApi(): Result<TaskFeedData> {
        return try {
            val feedResponse = homeApi.getFeed()
            Result.success(feedResponse.toTaskFeedData(
                cspName = profileSource.cspName ?: "",
                roleLabel = profileSource.roleLabel ?: "",
                cspId = profileSource.cspId ?: "",
            ))
        } catch (e: Exception) {
            Timber.e(e, "GET /home/feed failed")
            Result.failure(e)
        }
    }

    private suspend fun fetchFeedFromMock(): TaskFeedData? {
        Timber.w("Feed API failed — falling back to mock")
        return try {
            mockDataSource.getTaskFeed().first().getOrNull()
        } catch (e: Exception) {
            Timber.e(e, "Mock feed fallback also failed")
            null
        }
    }
}

// ── DTO → model mapping (Task Feed) ──

private fun FeedApiResponse.toTaskFeedData(
    cspName: String,
    roleLabel: String,
    cspId: String,
): TaskFeedData = TaskFeedData(
    cspName = cspName,
    roleLabel = roleLabel,
    cspId = cspId,
    tasks = tasks.map { it.toTaskDetail() },
    batches = batches.map { it.toBatchBlockData() },
    incidents = incidents.map { it.toIncidentBlockData() },
    banner = banner?.toBannerData(),
    installExecutors = installExecutors.map { ExecutorInfo(it.id, it.name, it.isSelf) },
    restoreExecutors = restoreExecutors.map { ExecutorInfo(it.id, it.name, it.isSelf) },
)

private fun TaskCardDto.toTaskDetail(): TaskDetail = TaskDetail(
    id = id,
    taskType = taskType,
    currentState = currentState,
    typeIconName = typeIconName,
    typeLabelHi = typeLabelDisplay,
    locality = locality,
    reasonTimerDisplay = reasonTimerDisplay,
    timerState = when (timerState) {
        "urgent" -> TimerState.URGENT
        "overdue" -> TimerState.OVERDUE
        else -> TimerState.NORMAL
    },
    accent = accent,
    executionMode = when (cta?.executionMode) {
        "DIRECT" -> ExecutionMode.DIRECT
        "ACTION_SHEET" -> ExecutionMode.ACTION_SHEET
        else -> ExecutionMode.DRILLDOWN_REQUIRED
    },
    ctaLabelKey = cta?.labelKey,
    ctaLabelDisplay = cta?.labelDisplay,
    ctaAction = cta?.action,
    isPassive = isPassive,
    autoDismiss = autoDismiss,
    dismissAfterSeconds = dismissAfterSeconds,
    drilldownAvailable = drilldownAvailable,
)

private fun BatchApiDto.toBatchBlockData(): BatchBlockData = BatchBlockData(
    id = id,
    batchType = batchType,
    titleKey = titleKey,
    titleDisplay = titleDisplay,
    count = count,
    earliestDeadline = earliestDeadline,
    earliestDisplay = earliestDisplay,
    items = items.map { it.toBatchItemData() },
)

private fun BatchItemApiDto.toBatchItemData(): BatchItemData = BatchItemData(
    id = id,
    connectionId = connectionId,
    locality = locality,
    deadline = deadline,
    ctaLabelKey = cta.labelKey,
    ctaLabelDisplay = cta.labelDisplay,
    ctaAction = cta.action,
    ctaExecutionMode = cta.executionMode,
)

private fun IncidentApiDto.toIncidentBlockData(): IncidentBlockData = IncidentBlockData(
    id = id,
    titleKey = titleKey,
    titleDisplay = titleDisplay,
    affectedCount = affectedCount,
    statusKey = statusKey,
    statusDisplay = statusDisplay,
    ctaLabelKey = cta.labelKey,
    ctaAction = cta.action,
    ctaExecutionMode = cta.executionMode,
)

private fun FeedBannerDto.toBannerData(): BannerData = BannerData(
    id = id,
    type = type,
    severity = when (severity) {
        "critical" -> BannerSeverity.CRITICAL
        "info" -> BannerSeverity.INFO
        else -> BannerSeverity.WARNING
    },
    textHi = textDisplay,
    textEn = "",
    dismissible = dismissible,
)

// ── DTO → model mapping (Assurance Strip) ──

private fun StripApiResponse.toChips(): List<AssuranceChipData> = chips.map { dto ->
    AssuranceChipData(
        id = dto.id,
        labelKey = dto.labelKey,
        iconName = dto.iconName,
        valueType = when (dto.valueType) {
            "CURRENCY" -> ChipValueType.CURRENCY
            "STATE" -> ChipValueType.STATE
            else -> ChipValueType.NUMBER
        },
        primaryValue = dto.primaryValue,
        secondaryValue = dto.secondaryValue,
        stateType = dto.stateType,
    )
}

private fun ConnectionsApiResponse.toConnectionGroups(): List<ConnectionGroup> =
    groups.map { group ->
        ConnectionGroup(
            name = group.name,
            count = group.count,
            actionHint = group.actionHint,
            connections = group.connections.map { row ->
                ConnectionRow(
                    id = row.connectionId,
                    locality = row.locality,
                    statusDetail = row.statusDetail,
                    statusColor = row.accent,
                    hasActiveTask = row.hasActiveTask,
                )
            },
        )
    }

private fun EarningsApiResponse.toEarningsData(): EarningsData {
    // v1.1 migration: EarningsData structure expanded for three-concept breakdown + bonus windows.
    // Backend still returns v1.0 structure (earned/bonus/adjustments/tillDate buckets).
    // Map what we can; v1.1 fields default to safe values until backend ships new contract.
    // See TODO_Backend_Integrations.md EA-BE-01..12.
    val earned = buckets.firstOrNull { it.id == "earned" }
    val bonus = buckets.firstOrNull { it.id == "bonus" }
    return EarningsData(
        compState = compState,
        baseTotalDisplay = earned?.amountDisplay ?: "",
        confirmedBonusTotalDisplay = bonus?.amountDisplay ?: "",
        confirmedNetDisplay = earned?.amountDisplay ?: "", // best-effort until backend ships confirmed_net
        // All v1.1 fields default to safe values (empty strings, zero counts, empty lists).
        // UI handles empty state gracefully until surface contract is upgraded.
    )
}

private fun QualityApiResponse.toQualityData(): QualityData = QualityData(
    compositeState = compositeState,
    stateWordHi = header.stateWord,
    // v1.2: metric-first fields — populated when API supports them, default empty for now
    domains = domains.map { d ->
        QualityDomain(
            id = d.domainId,
            name = d.name,
            state = d.state,
            stateLabelHi = d.stateLabel,
        )
    },
    p15Window = p15Window?.takeIf { it.active }?.let {
        P15Window(
            stateChange = it.stateChange,
            messageHi = it.messageKey,
        )
    },
    recovery = recovery?.let {
        RecoveryProgress(
            completedWindows = it.completedWindows,
            totalWindows = it.totalWindows,
        )
    },
)

private fun ExposureApiResponse.toExposureData(): ExposureData = ExposureData(
    stateWordHi = header.stateWord,
    zones = zones.map { z ->
        ZoneData(
            name = z.name,
            eligibility = z.eligibility,
            activeCount = z.activeCount,
            pendingCount = z.pendingCount,
            // v1.1 migration: cap → maxConnections, capFloor → floorConnections
            maxConnections = z.cap,
            floorConnections = z.capFloor,
            calibratedDate = z.calibratedDate,
            // v1.1 new fields — backend not shipping yet. Defaults safe.
            // TODO_Backend_Integrations.md EX-BE-01..04 tracks rollout.
            capReason = null,
            connectionChangeDirection = z.capChange?.direction ?: "UNCHANGED",
            // Backend doesn't ship count yet; parse from display string as best-effort, else 0.
            connectionChangeCount = z.capChange?.display?.filter { it.isDigit() }?.toIntOrNull() ?: 0,
        )
    },
)
