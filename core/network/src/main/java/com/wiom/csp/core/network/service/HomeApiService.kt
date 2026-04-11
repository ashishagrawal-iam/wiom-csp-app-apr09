package com.wiom.csp.core.network.service

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import retrofit2.http.GET

/**
 * Retrofit service for Assurance Strip endpoints.
 * Maps to Surface Contract §1.1 - §1.5.
 * All 5 endpoints are read-only GETs — zero CTAs, zero POSTs.
 */
interface HomeApiService {

    @GET("home/strip")
    suspend fun getStrip(): StripApiResponse

    @GET("home/strip/connections")
    suspend fun getConnections(): ConnectionsApiResponse

    @GET("home/strip/earnings")
    suspend fun getEarnings(): EarningsApiResponse

    @GET("home/strip/quality")
    suspend fun getQuality(): QualityApiResponse

    @GET("home/strip/exposure")
    suspend fun getExposure(): ExposureApiResponse
}

// ── §1.1 /home/strip — 4 chip values ──

@Serializable
data class StripApiResponse(
    val chips: List<ChipApiDto> = emptyList(),
)

@Serializable
data class ChipApiDto(
    val id: String = "",
    @SerialName("label_key") val labelKey: String = "",
    @SerialName("icon_name") val iconName: String = "",
    @SerialName("value_type") val valueType: String = "",
    @SerialName("primary_value") val primaryValue: String = "",
    @SerialName("secondary_value") val secondaryValue: String? = null,
    @SerialName("state_type") val stateType: String? = null,
)

// ── §1.2 /home/strip/connections — grouped connection rows ──

@Serializable
data class ConnectionsApiResponse(
    val header: ConnectionHeaderDto = ConnectionHeaderDto(),
    val groups: List<ConnectionGroupDto> = emptyList(),
)

@Serializable
data class ConnectionHeaderDto(
    @SerialName("icon_name") val iconName: String = "",
    @SerialName("label_key") val labelKey: String = "",
    @SerialName("state_display") val stateDisplay: String = "",
)

@Serializable
data class ConnectionGroupDto(
    val name: String = "",
    @SerialName("name_key") val nameKey: String = "",
    val count: Int = 0,
    @SerialName("action_hint") val actionHint: String? = null,
    @SerialName("action_hint_icon") val actionHintIcon: String? = null,
    @SerialName("expanded_default") val expandedDefault: Boolean = false,
    @SerialName("hide_if_zero") val hideIfZero: Boolean = false,
    val connections: List<ConnectionRowDto> = emptyList(),
    val cursor: String? = null,
    @SerialName("has_more") val hasMore: Boolean = false,
)

@Serializable
data class ConnectionRowDto(
    @SerialName("connection_id") val connectionId: String = "",
    val locality: String = "",
    @SerialName("status_detail") val statusDetail: String = "",
    @SerialName("status_detail_key") val statusDetailKey: String = "",
    val accent: String = "primary",
    @SerialName("has_active_task") val hasActiveTask: Boolean = false,
    @SerialName("task_type") val taskType: String? = null,
)

// ── §1.3 /home/strip/earnings — base + bonus + adjustments + till_date ──

@Serializable
data class EarningsApiResponse(
    val header: EarningsHeaderDto = EarningsHeaderDto(),
    @SerialName("comp_state") val compState: String = "COMP_STATE_FULL",
    @SerialName("comp_state_banner") val compStateBanner: CompStateBannerDto? = null,
    val buckets: List<EarningsBucketDto> = emptyList(),
    val adjustments: AdjustmentsDto? = null,
    @SerialName("till_date") val tillDate: TillDateDto? = null,
)

@Serializable
data class EarningsHeaderDto(
    @SerialName("icon_name") val iconName: String = "",
    @SerialName("label_key") val labelKey: String = "",
)

@Serializable
data class CompStateBannerDto(
    val text: String = "",
    @SerialName("text_key") val textKey: String = "",
    val accent: String = "",
)

@Serializable
data class EarningsBucketDto(
    val id: String = "",
    @SerialName("label_key") val labelKey: String = "",
    @SerialName("amount_display") val amountDisplay: String? = null,
    @SerialName("amount_paise") val amountPaise: Long? = null,
    @SerialName("state_label") val stateLabel: String? = null,
    @SerialName("expanded_default") val expandedDefault: Boolean = false,
    val details: List<BucketDetailDto> = emptyList(),
)

@Serializable
data class BucketDetailDto(
    val text: String = "",
    @SerialName("text_key") val textKey: String? = null,
    val style: String = "body",
)

@Serializable
data class AdjustmentsDto(
    val id: String = "",
    @SerialName("label_key") val labelKey: String = "",
    @SerialName("amount_display") val amountDisplay: String? = null,
    @SerialName("amount_paise") val amountPaise: Long? = null,
    @SerialName("expanded_default") val expandedDefault: Boolean = false,
    val visible: Boolean = false,
    val details: List<BucketDetailDto> = emptyList(),
)

@Serializable
data class TillDateDto(
    val id: String = "",
    @SerialName("label_key") val labelKey: String = "",
    @SerialName("expanded_default") val expandedDefault: Boolean = false,
    val details: List<BucketDetailDto> = emptyList(),
)

// ── §1.4 /home/strip/quality — composite + 4 domains + p15 + recovery ──

@Serializable
data class QualityApiResponse(
    val header: QualityHeaderDto = QualityHeaderDto(),
    @SerialName("composite_state") val compositeState: String = "",
    @SerialName("summary_bar") val summaryBar: SummaryBarDto = SummaryBarDto(),
    @SerialName("p15_window") val p15Window: P15WindowDto? = null,
    val domains: List<QualityDomainDto> = emptyList(),
    val recovery: RecoveryDto? = null,
)

@Serializable
data class QualityHeaderDto(
    @SerialName("icon_name") val iconName: String = "",
    @SerialName("label_key") val labelKey: String = "",
    @SerialName("state_word") val stateWord: String = "",
    @SerialName("state_word_key") val stateWordKey: String = "",
)

@Serializable
data class SummaryBarDto(
    @SerialName("bonus_tier") val bonusTier: String = "",
    @SerialName("bonus_tier_key") val bonusTierKey: String = "",
    @SerialName("gate_status") val gateStatus: String = "",
    @SerialName("gate_status_key") val gateStatusKey: String = "",
    @SerialName("last_evaluated") val lastEvaluated: String = "",
    @SerialName("next_evaluation") val nextEvaluation: String = "",
)

@Serializable
data class P15WindowDto(
    val active: Boolean = false,
    @SerialName("title_key") val titleKey: String = "",
    @SerialName("state_change") val stateChange: String = "",
    @SerialName("countdown_hours") val countdownHours: Int = 0,
    @SerialName("countdown_display") val countdownDisplay: String = "",
    @SerialName("message_key") val messageKey: String = "",
    val accent: String = "",
)

@Serializable
data class QualityDomainDto(
    @SerialName("domain_id") val domainId: String = "",
    val name: String = "",
    @SerialName("name_key") val nameKey: String = "",
    val state: String = "",
    @SerialName("state_label") val stateLabel: String = "",
    @SerialName("state_label_key") val stateLabelKey: String = "",
    @SerialName("expanded_default") val expandedDefault: Boolean = false,
    val metric: String = "",
    val threshold: String = "",
    val gap: String = "",
)

@Serializable
data class RecoveryDto(
    @SerialName("completed_windows") val completedWindows: Int = 0,
    @SerialName("total_windows") val totalWindows: Int = 0,
)

// ── §1.5 /home/strip/exposure — zones with load + eligibility + cap ──

@Serializable
data class ExposureApiResponse(
    val header: ExposureHeaderDto = ExposureHeaderDto(),
    val zones: List<ZoneDto> = emptyList(),
)

@Serializable
data class ExposureHeaderDto(
    @SerialName("icon_name") val iconName: String = "",
    @SerialName("label_key") val labelKey: String = "",
    @SerialName("state_word") val stateWord: String = "",
    @SerialName("state_word_key") val stateWordKey: String = "",
)

@Serializable
data class ZoneDto(
    @SerialName("zone_id") val zoneId: String = "",
    val name: String = "",
    val classification: String = "",
    val eligibility: String = "AUTHORIZED",
    @SerialName("eligibility_label") val eligibilityLabel: String = "",
    @SerialName("eligibility_label_key") val eligibilityLabelKey: String = "",
    @SerialName("eligibility_state_type") val eligibilityStateType: String = "",
    @SerialName("expanded_default") val expandedDefault: Boolean = false,
    @SerialName("load_ratio") val loadRatio: Float = 0f,
    @SerialName("load_ratio_percent") val loadRatioPercent: Int = 0,
    @SerialName("capacity_label") val capacityLabel: String = "",
    @SerialName("capacity_label_key") val capacityLabelKey: String = "",
    @SerialName("active_count") val activeCount: Int = 0,
    @SerialName("pending_count") val pendingCount: Int = 0,
    val cap: Int = 0,
    @SerialName("cap_floor") val capFloor: Int = 0,
    @SerialName("calibrated_date") val calibratedDate: String = "",
    @SerialName("cap_change") val capChange: CapChangeDto? = null,
)

@Serializable
data class CapChangeDto(
    val direction: String = "",
    val display: String = "",
    @SerialName("display_key") val displayKey: String = "",
    val accent: String = "",
)
