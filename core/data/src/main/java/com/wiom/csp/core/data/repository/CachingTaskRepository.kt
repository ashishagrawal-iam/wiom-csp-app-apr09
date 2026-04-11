package com.wiom.csp.core.data.repository

import com.wiom.csp.core.database.dao.TaskDao
import com.wiom.csp.core.database.entity.TaskEntity
import com.wiom.csp.core.model.AssuranceChipData
import com.wiom.csp.core.model.AssuranceData
import com.wiom.csp.core.model.ChipValueType
import com.wiom.csp.core.model.ConnectionGroup
import com.wiom.csp.core.model.ConnectionRow
import com.wiom.csp.core.model.EarningsBucket
import com.wiom.csp.core.model.EarningsData
import com.wiom.csp.core.model.ExposureData
import com.wiom.csp.core.model.P15Window
import com.wiom.csp.core.model.QualityData
import com.wiom.csp.core.model.QualityDomain
import com.wiom.csp.core.model.RecoveryProgress
import com.wiom.csp.core.model.TaskDetail
import com.wiom.csp.core.model.TaskFeedData
import com.wiom.csp.core.model.TillDateData
import com.wiom.csp.core.model.ZoneData
import com.wiom.csp.core.network.service.ConnectionsApiResponse
import com.wiom.csp.core.network.service.EarningsApiResponse
import com.wiom.csp.core.network.service.ExposureApiResponse
import com.wiom.csp.core.network.service.HomeApiService
import com.wiom.csp.core.network.service.QualityApiResponse
import com.wiom.csp.core.network.service.StripApiResponse
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Cache-first TaskRepository.
 *
 * Pattern (per Constitution v2.1 + android-creating-screens skill):
 * - UI observes Room Flow → instant cache render (< 500ms)
 * - Network fetch (currently mock) writes to Room → Flow auto-emits → UI updates
 * - Offline = show cached data, never block
 *
 * When real API arrives: replace fetchFromNetwork() with Retrofit call.
 * Room layer and UI observation stay unchanged.
 */
@Singleton
class CachingTaskRepository @Inject constructor(
    private val taskDao: TaskDao,
    private val mockDataSource: MockTaskRepository,
    private val homeApi: HomeApiService,
) : TaskRepository {

    // In-memory detail cache — keyed by task ID.
    // Room stores id/type/state (lightweight). Full TaskDetail lives here.
    // When real API arrives, this becomes rawJson deserialization from Room.
    private val detailCache = MutableStateFlow<Map<String, TaskDetail>>(emptyMap())

    // Feed metadata (CSP name, batches, incidents, etc.) — not per-task, cached in memory
    private val feedMetaCache = MutableStateFlow<TaskFeedData?>(null)

    override fun getTaskFeed(): Flow<Result<TaskFeedData>> {
        return combine(taskDao.observeAll(), detailCache, feedMetaCache) { entities, details, meta ->
            if (meta == null || details.isEmpty()) {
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
            Timber.e(e, "Failed to fetch assurance data")
            emit(Result.failure(e))
        }
    }

    /**
     * Refresh from data source (currently mock, will be network).
     * Writes to Room + updates detail cache → Room Flow emits → UI auto-updates.
     *
     * Called by ViewModel's refreshOnOpen() in init {}.
     */
    suspend fun refreshFromSource() {
        // Fetch from source (mock now, API later)
        val feedResult = fetchFromSource()
        val feed = feedResult.getOrNull() ?: return

        // Update in-memory detail cache
        val detailMap = feed.tasks.associateBy { it.id }
        detailCache.value = detailMap

        // Update feed metadata
        feedMetaCache.value = feed

        // Write to Room — triggers observeAll() Flow emission → UI re-renders
        // Clear first so stale cached tasks (from previous app versions) are removed.
        taskDao.deleteAll()
        val entities = feed.tasks.map { task ->
            TaskEntity(
                id = task.id,
                taskType = task.taskType,
                currentState = task.currentState,
                updatedAt = System.currentTimeMillis(),
            )
        }
        taskDao.upsertAll(entities)
    }

    /**
     * Morph a task in cache — used by ViewModel for optimistic updates.
     * Updates both Room (triggers Flow) and detail cache.
     */
    suspend fun morphTask(taskId: String, transform: (TaskDetail) -> TaskDetail) {
        val current = detailCache.value[taskId] ?: return
        val updated = transform(current)

        // Update detail cache
        detailCache.value = detailCache.value + (taskId to updated)

        // Update Room — triggers Flow
        taskDao.upsertAll(
            listOf(
                TaskEntity(
                    id = updated.id,
                    taskType = updated.taskType,
                    currentState = updated.currentState,
                    updatedAt = System.currentTimeMillis(),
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

    // -- Data source (swap this for real API) --

    private suspend fun fetchFromSource(): Result<TaskFeedData> {
        // Currently returns mock data. When API is ready:
        // return walletApiService.getTaskFeed().toResult()
        var result: Result<TaskFeedData> = Result.failure(Exception("No data"))
        mockDataSource.getTaskFeed().collect { r ->
            result = r
        }
        return result
    }
}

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
    val earned = buckets.firstOrNull { it.id == "earned" }
    val bonus = buckets.firstOrNull { it.id == "bonus" }
    return EarningsData(
        compState = compState,
        earned = EarningsBucket(
            labelKey = earned?.labelKey ?: "earnings.base_section",
            amount = earned?.amountDisplay ?: "",
            stateLabel = earned?.stateLabel ?: "",
            details = earned?.details?.map { it.text } ?: emptyList(),
        ),
        bonus = EarningsBucket(
            labelKey = bonus?.labelKey ?: "earnings.bonus_section",
            amount = bonus?.amountDisplay ?: "",
            stateLabel = bonus?.stateLabel ?: "",
            details = bonus?.details?.map { it.text } ?: emptyList(),
        ),
        adjustments = adjustments?.takeIf { it.visible }?.let {
            EarningsBucket(
                labelKey = it.labelKey,
                amount = it.amountDisplay ?: "",
                stateLabel = "",
                details = it.details.map { d -> d.text },
            )
        },
        tillDate = tillDate?.let {
            TillDateData(
                labelKey = it.labelKey,
                details = it.details.map { d -> d.text },
            )
        },
    )
}

private fun QualityApiResponse.toQualityData(): QualityData = QualityData(
    compositeState = compositeState,
    stateWordHi = header.stateWord,
    bonusTier = summaryBar.bonusTier,
    gateStatus = summaryBar.gateStatus,
    lastEvaluated = summaryBar.lastEvaluated,
    nextEvaluation = summaryBar.nextEvaluation,
    domains = domains.map { d ->
        QualityDomain(
            name = d.name,
            state = d.state,
            stateLabelHi = d.stateLabel,
            metric = d.metric,
            threshold = d.threshold,
            gap = d.gap,
        )
    },
    p15Window = p15Window?.takeIf { it.active }?.let {
        P15Window(
            stateChange = it.stateChange,
            countdownHours = it.countdownHours,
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
            eligibilityLabelHi = z.eligibilityLabel,
            loadRatio = z.loadRatio,
            capacityLabel = z.capacityLabel,
            activeCount = z.activeCount,
            pendingCount = z.pendingCount,
            cap = z.cap,
            capFloor = z.capFloor,
            calibratedDate = z.calibratedDate,
            capChange = z.capChange?.takeIf { it.direction != "UNCHANGED" }?.display,
            classification = z.classification,
        )
    },
)
