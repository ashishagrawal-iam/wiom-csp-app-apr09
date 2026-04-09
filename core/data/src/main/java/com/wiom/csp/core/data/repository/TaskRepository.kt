package com.wiom.csp.core.data.repository

import com.wiom.csp.core.model.AssuranceData
import com.wiom.csp.core.model.TaskFeedData
import kotlinx.coroutines.flow.Flow

/**
 * Task repository interface — defines data operations for the Home feed.
 * MockTaskRepository provides hardcoded data now.
 * RealTaskRepository will call actual endpoints later — ViewModel and UI stay unchanged.
 */
interface TaskRepository {
    fun getTaskFeed(): Flow<Result<TaskFeedData>>
    fun getAssuranceData(): Flow<Result<AssuranceData>>
}
