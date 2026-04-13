package com.wiom.csp.core.network.service

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

/**
 * Retrofit service for Restore Flow (Service Resolution) endpoints.
 * Maps to Surface Contract — Restore Flow v1.0, Sections 1.2–1.7.
 */
interface RestoreApiService {

    // §1.2 GET /service-resolution/{task_id}/detail — full drilldown data
    @GET("service-resolution/{task_id}/detail")
    suspend fun getTaskDetail(
        @Path("task_id") taskId: String,
    ): RestoreDetailResponse

    // §1.3 POST /service-resolution/start-work — RESPOND_NOW → WORKING
    @POST("service-resolution/start-work")
    suspend fun startWork(
        @Body request: StartWorkRequest,
    ): RestoreActionResponse

    // §1.4 POST /service-resolution/resolve — → VERIFICATION_PENDING
    @POST("service-resolution/resolve")
    suspend fun resolve(
        @Body request: ResolveRequest,
    ): RestoreActionResponse

    // §1.5 POST /service-resolution/diagnose-fault — router fault reclassification
    @POST("service-resolution/diagnose-fault")
    suspend fun diagnoseFault(
        @Body request: DiagnoseFaultRequest,
    ): RestoreActionResponse

    // §1.6 POST /service-resolution/assign-executor — delegation
    @POST("service-resolution/assign-executor")
    suspend fun assignExecutor(
        @Body request: AssignExecutorRequest,
    ): RestoreActionResponse

    // §1.7 POST /service-resolution/initiate-masked-call — fire-and-forget
    @POST("service-resolution/initiate-masked-call")
    suspend fun initiateMaskedCall(
        @Body request: MaskedCallRequest,
    ): MaskedCallResponse
}

// ── Request DTOs ──

@Serializable
data class StartWorkRequest(
    @SerialName("task_id") val taskId: String,
)

@Serializable
data class ResolveRequest(
    @SerialName("task_id") val taskId: String,
    @SerialName("proof_steps") val proofSteps: List<ProofStepSubmission>,
)

@Serializable
data class ProofStepSubmission(
    @SerialName("step_id") val stepId: String,
    val result: String,
)

@Serializable
data class DiagnoseFaultRequest(
    @SerialName("task_id") val taskId: String,
    @SerialName("device_id") val deviceId: String,
    @SerialName("fault_code") val faultCode: String,
)

@Serializable
data class AssignExecutorRequest(
    @SerialName("task_id") val taskId: String,
    @SerialName("executor_id") val executorId: String,
)

@Serializable
data class MaskedCallRequest(
    @SerialName("task_id") val taskId: String,
)

// ── Response DTOs ──

/** Shared action response — returned by start-work, resolve, diagnose-fault, assign-executor */
@Serializable
data class RestoreActionResponse(
    val outcome: String = "",  // ACCEPTED, REJECTED, CONFIRMED, DENIED
    val task: RestoreTaskDetailDto? = null,
)

/** Masked call response — fire-and-forget, no task returned */
@Serializable
data class MaskedCallResponse(
    val outcome: String = "",  // CALL_INITIATED
)

/** Full task detail response — §1.2 GET detail */
@Serializable
data class RestoreDetailResponse(
    val task: RestoreTaskDetailDto,
)

// ── Task Detail DTO (superset of card fields) — §1.2 ──

@Serializable
data class RestoreTaskDetailDto(
    val id: String = "",
    @SerialName("task_type") val taskType: String = "",
    @SerialName("current_state") val currentState: String = "",
    @SerialName("connection_id") val connectionId: String? = null,
    val locality: String = "",
    @SerialName("type_icon") val typeIcon: String = "",
    @SerialName("type_label_key") val typeLabelKey: String = "",
    @SerialName("reason_key") val reasonKey: String = "",
    @SerialName("reason_template") val reasonTemplate: String = "",
    @SerialName("deadline_display") val deadlineDisplay: String = "",
    @SerialName("timer_state") val timerState: String = "NORMAL",
    @SerialName("update_count") val updateCount: Int = 0,
    @SerialName("last_update_time") val lastUpdateTime: String = "",
    @SerialName("executor_name") val executorName: String? = null,
    @SerialName("escalation_tier") val escalationTier: Int = 0,
    @SerialName("show_escalation_warning") val showEscalationWarning: Boolean = false,
    @SerialName("execution_mode") val executionMode: String = "DIRECT",
    @SerialName("cta_label_key") val ctaLabelKey: String? = null,
    @SerialName("allowed_actions") val allowedActions: List<String> = emptyList(),

    // Detail-only fields
    val status: RestoreStatusDto? = null,
    val escalation: RestoreEscalationDto? = null,
    val location: RestoreLocationDto? = null,
    val proof: RestoreProofDto? = null,
    val executor: RestoreExecutorDto? = null,
    val contact: RestoreContactDto? = null,
    val diagnose: RestoreDiagnoseDto? = null,
    val timeline: RestoreTimelineDto? = null,
)

@Serializable
data class RestoreStatusDto(
    val label: String = "",
    @SerialName("label_key") val labelKey: String = "",
    @SerialName("deadline_display") val deadlineDisplay: String = "",
    @SerialName("deadline_minutes_remaining") val deadlineMinutesRemaining: Int = 0,
    @SerialName("timer_state") val timerState: String = "NORMAL",
)

@Serializable
data class RestoreEscalationDto(
    val tier: Int = 0,
    @SerialName("label_key") val labelKey: String = "",
    @SerialName("show_warning") val showWarning: Boolean = false,
)

@Serializable
data class RestoreLocationDto(
    @SerialName("service_address") val serviceAddress: String = "",
    @SerialName("issue_type") val issueType: String = "",
    @SerialName("issue_type_label_key") val issueTypeLabelKey: String = "",
)

@Serializable
data class RestoreProofDto(
    val steps: List<RestoreProofStepDto> = emptyList(),
    @SerialName("resolve_enabled") val resolveEnabled: Boolean = false,
)

@Serializable
data class RestoreProofStepDto(
    val id: String = "",
    @SerialName("label_key") val labelKey: String = "",
    val result: String = "PENDING",
    @SerialName("is_automatic") val isAutomatic: Boolean = false,
    @SerialName("action_label_key") val actionLabelKey: String? = null,
)

@Serializable
data class RestoreExecutorDto(
    val id: String = "",
    val name: String = "",
    @SerialName("is_self") val isSelf: Boolean = false,
    @SerialName("can_reassign") val canReassign: Boolean = false,
)

@Serializable
data class RestoreContactDto(
    @SerialName("masked_call_available") val maskedCallAvailable: Boolean = false,
    @SerialName("call_label_key") val callLabelKey: String = "",
)

@Serializable
data class RestoreDiagnoseDto(
    val available: Boolean = false,
    @SerialName("reclass_window_active") val reclassWindowActive: Boolean = false,
    @SerialName("fault_codes") val faultCodes: List<RestoreFaultCodeDto> = emptyList(),
)

@Serializable
data class RestoreFaultCodeDto(
    val code: String = "",
    @SerialName("label_key") val labelKey: String = "",
)

@Serializable
data class RestoreTimelineDto(
    val events: List<RestoreTimelineEventDto> = emptyList(),
    @SerialName("total_count") val totalCount: Int = 0,
    val cursor: String? = null,
)

@Serializable
data class RestoreTimelineEventDto(
    val timestamp: String = "",
    val description: String = "",
    @SerialName("event_type") val eventType: String = "",
)
