package com.wiom.csp.core.data.repository

import com.wiom.csp.core.database.dao.TaskDao
import com.wiom.csp.core.database.entity.TaskEntity
import com.wiom.csp.core.model.AssuranceData
import com.wiom.csp.core.model.TaskDetail
import com.wiom.csp.core.model.TaskFeedData
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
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

    override fun getAssuranceData(): Flow<Result<AssuranceData>> {
        // Assurance data passes through from mock (not task-specific, separate cache in future)
        return mockDataSource.getAssuranceData()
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
