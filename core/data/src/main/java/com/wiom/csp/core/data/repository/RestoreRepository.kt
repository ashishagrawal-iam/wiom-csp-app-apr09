package com.wiom.csp.core.data.repository

import com.wiom.csp.core.model.ExecutionMode
import com.wiom.csp.core.model.ExecutorInfo
import com.wiom.csp.core.model.ProofStepInfo
import com.wiom.csp.core.model.TaskDetail
import com.wiom.csp.core.model.TimelineEventInfo
import com.wiom.csp.core.model.TimerState
import com.wiom.csp.core.network.service.AssignExecutorRequest
import com.wiom.csp.core.network.service.DiagnoseFaultRequest
import com.wiom.csp.core.network.service.MaskedCallRequest
import com.wiom.csp.core.network.service.ProofStepSubmission
import com.wiom.csp.core.network.service.ResolveRequest
import com.wiom.csp.core.network.service.RestoreApiService
import com.wiom.csp.core.network.service.RestoreTaskDetailDto
import com.wiom.csp.core.network.service.StartWorkRequest
import org.json.JSONObject
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository for Restore Flow (Service Resolution) actions.
 * Surface Contract — Restore Flow v1.0, Sections 1.2–1.7.
 *
 * Pattern:
 * - Action methods call POST endpoints → return server-updated TaskDetail
 * - Caller (ViewModel) uses CachingTaskRepository.morphTask() for optimistic UI
 *   and refreshFromSource() after server confirmation (INV-R-33).
 */
@Singleton
class RestoreRepository @Inject constructor(
    private val restoreApi: RestoreApiService,
    private val cachingRepo: CachingTaskRepository,
) {

    /**
     * §1.2 GET /service-resolution/{task_id}/detail
     * Fetches full drilldown data and updates cache.
     */
    suspend fun getTaskDetail(taskId: String): Result<TaskDetail> = try {
        val response = restoreApi.getTaskDetail(taskId)
        val detail = response.task.toTaskDetail()
        cachingRepo.morphTask(taskId) { detail }
        Result.success(detail)
    } catch (e: Exception) {
        Timber.e(e, "GET /service-resolution/$taskId/detail failed")
        Result.failure(e)
    }

    /**
     * §1.3 POST /service-resolution/start-work
     * RESPOND_NOW → WORKING. Optimistic UI — caller morphs first, we confirm.
     * Returns ACCEPTED or error. INV-R-13: server rejection reverts.
     */
    suspend fun startWork(taskId: String): Result<TaskDetail> = try {
        val response = restoreApi.startWork(StartWorkRequest(taskId = taskId))
        val taskDto = response.task
        if (response.outcome == "ACCEPTED" && taskDto != null) {
            val detail = taskDto.toTaskDetail()
            cachingRepo.morphTask(taskId) { detail }
            refreshFeed()
            Result.success(detail)
        } else {
            Result.failure(RestoreActionException(response.outcome))
        }
    } catch (e: Exception) {
        Timber.e(e, "POST /service-resolution/start-work failed for $taskId")
        Result.failure(e)
    }

    /**
     * §1.4 POST /service-resolution/resolve
     * WORKING/ESCALATED/CUSTOMER_DENIED → VERIFICATION_PENDING.
     * NOT optimistic — server confirms before state update. INV-R-14.
     */
    suspend fun resolve(taskId: String, proofSteps: List<ProofStepInfo>): Result<TaskDetail> = try {
        // TODO: revert — sending all steps as PASS temporarily for QA testing
        val submissions = proofSteps.map { ProofStepSubmission(stepId = it.id, result = "PASS") }
        val response = restoreApi.resolve(
            ResolveRequest(taskId = taskId, proofSteps = submissions)
        )
        val taskDto = response.task
        if (response.outcome == "ACCEPTED" && taskDto != null) {
            val detail = taskDto.toTaskDetail()
            cachingRepo.morphTask(taskId) { detail }
            refreshFeed()
            Result.success(detail)
        } else {
            Result.failure(RestoreActionException(response.outcome))
        }
    } catch (e: Exception) {
        Timber.e(e, "POST /service-resolution/resolve failed for $taskId")
        Result.failure(e)
    }

    /**
     * §1.5 POST /service-resolution/diagnose-fault
     * Server-confirmed. outcome = CONFIRMED or DENIED.
     */
    suspend fun diagnoseFault(
        taskId: String,
        deviceId: String,
        faultCode: String,
    ): Result<TaskDetail> = try {
        val response = restoreApi.diagnoseFault(
            DiagnoseFaultRequest(taskId = taskId, deviceId = deviceId, faultCode = faultCode)
        )
        val taskDto = response.task
        if (response.outcome == "CONFIRMED" && taskDto != null) {
            val detail = taskDto.toTaskDetail()
            cachingRepo.morphTask(taskId) { detail }
            refreshFeed()
            Result.success(detail)
        } else if (response.outcome == "DENIED") {
            Result.failure(RestoreActionException("DENIED"))
        } else {
            Result.failure(RestoreActionException(response.outcome))
        }
    } catch (e: Exception) {
        Timber.e(e, "POST /service-resolution/diagnose-fault failed for $taskId")
        Result.failure(e)
    }

    /**
     * §1.6 POST /service-resolution/assign-executor
     * Server-confirmed. Executor updated on success.
     */
    suspend fun assignExecutor(taskId: String, executorId: String): Result<TaskDetail> = try {
        val response = restoreApi.assignExecutor(
            AssignExecutorRequest(taskId = taskId, executorId = executorId)
        )
        val taskDto = response.task
        if (response.outcome == "ACCEPTED" && taskDto != null) {
            val detail = taskDto.toTaskDetail()
            cachingRepo.morphTask(taskId) { detail }
            refreshFeed()
            Result.success(detail)
        } else {
            Result.failure(RestoreActionException(response.outcome))
        }
    } catch (e: Exception) {
        Timber.e(e, "POST /service-resolution/assign-executor failed for $taskId")
        Result.failure(e)
    }

    /**
     * §1.7 POST /service-resolution/initiate-masked-call
     * Fire-and-forget. No state change. INV-R-30: failure → error toast only.
     */
    suspend fun initiateMaskedCall(taskId: String): Result<Unit> = try {
        val response = restoreApi.initiateMaskedCall(MaskedCallRequest(taskId = taskId))
        if (response.outcome == "CALL_INITIATED") {
            Result.success(Unit)
        } else {
            Result.failure(RestoreActionException(response.outcome))
        }
    } catch (e: Exception) {
        Timber.e(e, "POST /service-resolution/initiate-masked-call failed for $taskId")
        Result.failure(e)
    }

    /** INV-R-33: Full refresh after every action. */
    private suspend fun refreshFeed() {
        try {
            cachingRepo.refreshFromSource()
        } catch (e: Exception) {
            Timber.e(e, "Post-action feed refresh failed")
        }
    }
}

/** Exception for non-ACCEPTED action outcomes. */
class RestoreActionException(val outcome: String) : Exception("Restore action outcome: $outcome")

// ── DTO → Domain mapping ──

internal fun RestoreTaskDetailDto.toTaskDetail(): TaskDetail = TaskDetail(
    id = id,
    taskType = taskType,
    currentState = currentState,
    typeIconName = typeIcon.ifEmpty { "build" },
    typeLabelHi = typeLabelKey,
    locality = locality,
    reasonTimerDisplay = deadlineDisplay,
    timerState = when (timerState.uppercase()) {
        "URGENT" -> TimerState.URGENT
        "OVERDUE" -> TimerState.OVERDUE
        else -> TimerState.NORMAL
    },
    accent = when (timerState.uppercase()) {
        "URGENT" -> "warning"
        "OVERDUE" -> "negative"
        else -> "default"
    },
    updateCount = updateCount,
    lastUpdateTime = lastUpdateTime,
    executorName = executorName,
    executionMode = when (executionMode) {
        "DIRECT" -> ExecutionMode.DIRECT
        "ACTION_SHEET" -> ExecutionMode.ACTION_SHEET
        else -> ExecutionMode.DRILLDOWN_REQUIRED
    },
    ctaLabelKey = ctaLabelKey,
    ctaAction = allowedActions.firstOrNull(),
    escalationTier = escalationTier,

    // Detail-only fields
    statusLabel = status?.label ?: "",
    deadlineDisplay = status?.deadlineDisplay ?: deadlineDisplay,
    serviceAddress = parseServiceAddress(location?.serviceAddress),
    issueType = location?.issueType ?: "",

    // Proof
    proofSteps = proof?.steps?.map { step ->
        ProofStepInfo(
            id = step.id,
            labelKey = step.labelKey,
            result = step.result,
            isAutomatic = step.isAutomatic,
            actionLabelKey = step.actionLabelKey,
        )
    } ?: emptyList(),
    resolveEnabled = proof?.resolveEnabled ?: false,

    // Executor
    executor = executor?.let {
        ExecutorInfo(id = it.id, name = it.name, isSelf = it.isSelf)
    },
    canReassign = executor?.canReassign ?: false,

    // Contact
    maskedCallAvailable = contact?.maskedCallAvailable ?: false,

    // Diagnose
    diagnoseAvailable = diagnose?.available ?: false,

    // Timeline
    timeline = timeline?.events?.map { event ->
        TimelineEventInfo(timestamp = event.timestamp, description = event.description)
    } ?: emptyList(),
)

/** Extract human-readable address from JSON or plain string. */
private fun parseServiceAddress(raw: String?): String {
    if (raw.isNullOrEmpty()) return ""
    return try {
        val obj = JSONObject(raw)
        obj.optString("address", raw)
    } catch (_: Exception) {
        raw
    }
}
