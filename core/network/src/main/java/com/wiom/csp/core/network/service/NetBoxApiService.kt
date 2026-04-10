package com.wiom.csp.core.network.service

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface NetBoxApiService {

    @GET("netbox/home")
    suspend fun getHome(): NetBoxHomeApiResponse

    @GET("netbox/carry-fee-detail")
    suspend fun getCarryFeeDetail(): NetBoxCarryFeeApiResponse

    @GET("netbox/inventory")
    suspend fun getInventory(
        @Query("bucket") bucket: String? = null,
        @Query("limit") limit: Int = 50,
        @Query("cursor") cursor: String? = null,
    ): NetBoxInventoryApiResponse

    @GET("netbox/device/{netbox_id}")
    suspend fun getDeviceDetail(@Path("netbox_id") netboxId: String): NetBoxDeviceDetailApiResponse

    @GET("netbox/order/{request_id}")
    suspend fun getOrder(@Path("request_id") requestId: String): NetBoxOrderDetailApiResponse

    @POST("netbox/initiate-return")
    suspend fun initiateReturn(@Body request: InitiateReturnRequest): NetBoxTransitionApiResponse

    @POST("netbox/batch-return")
    suspend fun batchReturn(@Body request: BatchReturnRequest): BatchReturnApiResponse

    @POST("netbox/report-condition")
    suspend fun reportCondition(@Body request: ReportConditionRequest): NetBoxTransitionApiResponse

    @POST("netbox/request-devices")
    suspend fun requestDevices(@Body request: RequestDevicesRequest): RequestDevicesApiResponse

    @POST("netbox/accept-customer-return")
    suspend fun acceptCustomerReturn(@Body request: AcceptReturnRequest): NetBoxTransitionApiResponse

    @POST("netbox/confirm-receipt")
    suspend fun confirmReceipt(@Body request: ConfirmReceiptRequest): ConfirmReceiptApiResponse
}

// ── Request bodies ────────────────────────────────────────────────────────────

@Serializable
data class InitiateReturnRequest(
    @SerialName("netbox_id") val netboxId: String,
    @SerialName("idempotency_token") val idempotencyToken: String,
)

@Serializable
data class BatchReturnRequest(
    @SerialName("netbox_ids") val netboxIds: List<String>,
    @SerialName("idempotency_token") val idempotencyToken: String,
)

@Serializable
data class ReportConditionRequest(
    @SerialName("netbox_id") val netboxId: String,
    @SerialName("condition") val condition: String,
    @SerialName("circumstances") val circumstances: String? = null,
    @SerialName("idempotency_token") val idempotencyToken: String,
)

@Serializable
data class RequestDevicesRequest(
    @SerialName("quantity") val quantity: Int,
    @SerialName("idempotency_token") val idempotencyToken: String,
)

@Serializable
data class AcceptReturnRequest(
    @SerialName("netbox_id") val netboxId: String,
    @SerialName("idempotency_token") val idempotencyToken: String,
)

@Serializable
data class ConfirmReceiptRequest(
    @SerialName("request_id") val requestId: String,
    @SerialName("netbox_ids") val netboxIds: List<String>,
    @SerialName("idempotency_token") val idempotencyToken: String,
)

// ── Response DTOs ─────────────────────────────────────────────────────────────

@Serializable
data class NetBoxHomeApiResponse(
    @SerialName("summary") val summary: NetBoxSummaryDto,
    @SerialName("order_banner") val orderBanner: OrderBannerDto? = null,
    @SerialName("action_window") val actionWindow: ActionWindowDto,
    @SerialName("eligibility") val eligibility: EligibilityDto,
    @SerialName("ctas") val ctas: HomeCtasDto? = null,
)

@Serializable
data class NetBoxSummaryDto(
    @SerialName("total_device_count") val totalDeviceCount: Int = 0,
    @SerialName("total_daily_carry_fee_display") val totalDailyCarryFeeDisplay: String? = null,
    @SerialName("total_daily_carry_fee_paise") val totalDailyCarryFeePaise: Long = 0,
    @SerialName("has_carry_fee") val hasCarryFee: Boolean = false,
)

@Serializable
data class OrderBannerDto(
    @SerialName("visible") val visible: Boolean = false,
    @SerialName("request_id") val requestId: String? = null,
    @SerialName("order_state") val orderState: String? = null,
    @SerialName("quantity") val quantity: Int? = null,
)

@Serializable
data class ActionWindowDto(
    @SerialName("actionable_count_total") val actionableCountTotal: Int = 0,
    @SerialName("devices") val devices: List<NetBoxDeviceDto> = emptyList(),
)

@Serializable
data class EligibilityDto(
    @SerialName("is_owner") val isOwner: Boolean = false,
    @SerialName("has_active_order") val hasActiveOrder: Boolean = false,
    @SerialName("returnable_count") val returnableCount: Int = 0,
    @SerialName("deployed_count") val deployedCount: Int = 0,
)

@Serializable
data class CtaVisibilityDto(
    @SerialName("visible") val visible: Boolean = false,
)

@Serializable
data class HomeCtasDto(
    @SerialName("accept_return") val acceptReturn: CtaVisibilityDto = CtaVisibilityDto(),
    @SerialName("request_new") val requestNew: CtaVisibilityDto = CtaVisibilityDto(),
    @SerialName("batch_return") val batchReturn: CtaVisibilityDto = CtaVisibilityDto(),
    @SerialName("view_inventory") val viewInventory: CtaVisibilityDto = CtaVisibilityDto(),
)

@Serializable
data class NetBoxDeviceDto(
    @SerialName("netbox_id") val netboxId: String?,
    @SerialName("state") val state: String,
    @SerialName("is_primary_focus") val isPrimaryFocus: Boolean = false,
    @SerialName("accent_type") val accentType: String? = null,
    @SerialName("idle_days") val idleDays: Int? = null,
    @SerialName("daily_carry_fee_display") val dailyCarryFeeDisplay: String? = null,
    @SerialName("daily_carry_fee_paise") val dailyCarryFeePaise: Long? = null,
    @SerialName("accumulated_carry_fee_display") val accumulatedCarryFeeDisplay: String? = null,
    @SerialName("accumulated_carry_fee_paise") val accumulatedCarryFeePaise: Long? = null,
    @SerialName("carry_fee_capped") val carryFeeCapped: Boolean = false,
    @SerialName("consequence") val consequence: ConsequenceDto? = null,
    @SerialName("allowed_actions") val allowedActions: List<String> = emptyList(),
    @SerialName("ctas") val ctas: List<CtaDto> = emptyList(),
    @SerialName("outcomes") val outcomes: List<OutcomeDto> = emptyList(),
    @SerialName("customer_name") val customerName: String? = null,
)

@Serializable
data class ConsequenceDto(
    @SerialName("type") val type: String,
    @SerialName("params") val params: Map<String, String> = emptyMap(),
)

@Serializable
data class CtaDto(
    @SerialName("action") val action: String,
    @SerialName("execution_mode") val executionMode: String? = null,
    @SerialName("permission") val permission: String? = null,
    @SerialName("blocked_reasons") val blockedReasons: List<String> = emptyList(),
)

@Serializable
data class OutcomeDto(
    @SerialName("type") val type: String,
    @SerialName("amount_display") val amountDisplay: String? = null,
    @SerialName("amount_paise") val amountPaise: Long? = null,
)

// ── Carry fee detail ──────────────────────────────────────────────────────────

@Serializable
data class NetBoxCarryFeeApiResponse(
    @SerialName("cost_header") val costHeader: CarryFeeHeaderDto,
    @SerialName("devices") val devices: List<NetBoxDeviceDto> = emptyList(),
)

@Serializable
data class CarryFeeHeaderDto(
    @SerialName("total_daily_carry_fee_display") val totalDailyCarryFeeDisplay: String? = null,
    @SerialName("total_daily_carry_fee_paise") val totalDailyCarryFeePaise: Long = 0,
    @SerialName("carry_fee_device_count") val carryFeeDeviceCount: Int = 0,
)

// ── Inventory ─────────────────────────────────────────────────────────────────

@Serializable
data class NetBoxInventoryApiResponse(
    @SerialName("distribution") val distribution: List<BucketDto> = emptyList(),
    @SerialName("devices") val devices: PaginatedDevicesDto,
)

@Serializable
data class BucketDto(
    @SerialName("key") val key: String,
    @SerialName("count") val count: Int = 0,
)

@Serializable
data class PaginatedDevicesDto(
    @SerialName("items") val items: List<NetBoxDeviceDto> = emptyList(),
    @SerialName("pagination") val pagination: PaginationDto? = null,
)

@Serializable
data class PaginationDto(
    @SerialName("cursor") val cursor: String? = null,
    @SerialName("has_more") val hasMore: Boolean = false,
    @SerialName("limit") val limit: Int = 50,
)

// ── Device detail ─────────────────────────────────────────────────────────────

@Serializable
data class NetBoxDeviceDetailApiResponse(
    @SerialName("device") val device: DeviceDetailDto,
    @SerialName("cost") val cost: DeviceCostDto? = null,
    @SerialName("allowed_actions") val allowedActions: List<String> = emptyList(),
    @SerialName("ctas") val ctas: List<CtaDto> = emptyList(),
    @SerialName("outcomes") val outcomes: List<OutcomeDto> = emptyList(),
    @SerialName("timeline") val timeline: List<TimelineDto> = emptyList(),
)

@Serializable
data class DeviceDetailDto(
    @SerialName("netbox_id") val netboxId: String,
    @SerialName("state") val state: String,
    @SerialName("state_since") val stateSince: String? = null,
    @SerialName("idle_days") val idleDays: Int? = null,
    @SerialName("customer_id") val customerId: String? = null,
    @SerialName("customer_name") val customerName: String? = null,
    @SerialName("connection_id") val connectionId: String? = null,
)

@Serializable
data class DeviceCostDto(
    @SerialName("daily_carry_fee_display") val dailyCarryFeeDisplay: String? = null,
    @SerialName("accumulated_carry_fee_display") val accumulatedCarryFeeDisplay: String? = null,
    @SerialName("carry_fee_cap_display") val carryFeeCapDisplay: String? = null,
    @SerialName("cap_reached") val capReached: Boolean = false,
)

@Serializable
data class TimelineDto(
    @SerialName("state") val state: String,
    @SerialName("timestamp") val timestamp: String,
    @SerialName("reason") val reason: String? = null,
)

// ── Order detail ──────────────────────────────────────────────────────────────

@Serializable
data class NetBoxOrderDetailApiResponse(
    @SerialName("order") val order: OrderDetailDto,
    @SerialName("ctas") val ctas: List<CtaDto> = emptyList(),
)

@Serializable
data class OrderDetailDto(
    @SerialName("request_id") val requestId: String,
    @SerialName("state") val state: String,
    @SerialName("quantity_requested") val quantityRequested: Int = 0,
    @SerialName("quantity_approved") val quantityApproved: Int? = null,
    @SerialName("requested_at") val requestedAt: String? = null,
    @SerialName("dispatched_at") val dispatchedAt: String? = null,
    @SerialName("confirmation_deadline") val confirmationDeadline: String? = null,
    @SerialName("rejection_reason") val rejectionReason: String? = null,
    @SerialName("dispatch_ref") val dispatchRef: String? = null,
)

// ── Mutation responses ────────────────────────────────────────────────────────

@Serializable
data class NetBoxTransitionApiResponse(
    @SerialName("netbox_id") val netboxId: String,
    @SerialName("previous_state") val previousState: String? = null,
    @SerialName("new_state") val newState: String? = null,
    @SerialName("transitioned_at") val transitionedAt: String? = null,
)

@Serializable
data class BatchReturnApiResponse(
    @SerialName("total_requested") val totalRequested: Int = 0,
    @SerialName("total_succeeded") val totalSucceeded: Int = 0,
    @SerialName("total_failed") val totalFailed: Int = 0,
    @SerialName("results") val results: List<BatchReturnResultDto> = emptyList(),
)

@Serializable
data class BatchReturnResultDto(
    @SerialName("netbox_id") val netboxId: String,
    @SerialName("success") val success: Boolean,
    @SerialName("new_state") val newState: String? = null,
    @SerialName("error") val error: String? = null,
)

@Serializable
data class RequestDevicesApiResponse(
    @SerialName("request_id") val requestId: String,
    @SerialName("state") val state: String,
    @SerialName("quantity_requested") val quantityRequested: Int = 0,
    @SerialName("requested_at") val requestedAt: String? = null,
)

@Serializable
data class ConfirmReceiptApiResponse(
    @SerialName("request_id") val requestId: String,
    @SerialName("order_state") val orderState: String,
    @SerialName("devices_created") val devicesCreated: Int = 0,
    @SerialName("netbox_ids") val netboxIds: List<String> = emptyList(),
)
