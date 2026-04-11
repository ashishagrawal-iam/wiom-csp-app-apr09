package com.wiom.csp.core.network.service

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
    val labelKey: String = "",
    val iconName: String = "",
    val valueType: String = "",
    val primaryValue: String = "",
    val secondaryValue: String? = null,
    val stateType: String? = null,
)

// ── §1.2 /home/strip/connections — grouped connection rows ──

@Serializable
data class ConnectionsApiResponse(
    val header: ConnectionHeaderDto = ConnectionHeaderDto(),
    val groups: List<ConnectionGroupDto> = emptyList(),
)

@Serializable
data class ConnectionHeaderDto(
    val iconName: String = "",
    val labelKey: String = "",
    val stateDisplay: String = "",
)

@Serializable
data class ConnectionGroupDto(
    val name: String = "",
    val nameKey: String = "",
    val count: Int = 0,
    val actionHint: String? = null,
    val actionHintIcon: String? = null,
    val expandedDefault: Boolean = false,
    val hideIfZero: Boolean = false,
    val connections: List<ConnectionRowDto> = emptyList(),
    val cursor: String? = null,
    val hasMore: Boolean = false,
)

@Serializable
data class ConnectionRowDto(
    val connectionId: String = "",
    val locality: String = "",
    val statusDetail: String = "",
    val statusDetailKey: String = "",
    val accent: String = "primary",
    val hasActiveTask: Boolean = false,
    val taskType: String? = null,
)

// ── §1.3 /home/strip/earnings — base + bonus + adjustments + till_date ──

@Serializable
data class EarningsApiResponse(
    val header: EarningsHeaderDto = EarningsHeaderDto(),
    val compState: String = "COMP_STATE_FULL",
    val compStateBanner: CompStateBannerDto? = null,
    val buckets: List<EarningsBucketDto> = emptyList(),
    val adjustments: AdjustmentsDto? = null,
    val tillDate: TillDateDto? = null,
)

@Serializable
data class EarningsHeaderDto(
    val iconName: String = "",
    val labelKey: String = "",
)

@Serializable
data class CompStateBannerDto(
    val text: String = "",
    val textKey: String = "",
    val accent: String = "",
)

@Serializable
data class EarningsBucketDto(
    val id: String = "",
    val labelKey: String = "",
    val amountDisplay: String? = null,
    val amountPaise: Long? = null,
    val stateLabel: String? = null,
    val expandedDefault: Boolean = false,
    val details: List<BucketDetailDto> = emptyList(),
)

@Serializable
data class BucketDetailDto(
    val text: String = "",
    val textKey: String? = null,
    val style: String = "body",
)

@Serializable
data class AdjustmentsDto(
    val id: String = "",
    val labelKey: String = "",
    val amountDisplay: String? = null,
    val amountPaise: Long? = null,
    val expandedDefault: Boolean = false,
    val visible: Boolean = false,
    val details: List<BucketDetailDto> = emptyList(),
)

@Serializable
data class TillDateDto(
    val id: String = "",
    val labelKey: String = "",
    val expandedDefault: Boolean = false,
    val details: List<BucketDetailDto> = emptyList(),
)

// ── §1.4 /home/strip/quality — composite + 4 domains + p15 + recovery ──

@Serializable
data class QualityApiResponse(
    val header: QualityHeaderDto = QualityHeaderDto(),
    val compositeState: String = "",
    val summaryBar: SummaryBarDto = SummaryBarDto(),
    val p15Window: P15WindowDto? = null,
    val domains: List<QualityDomainDto> = emptyList(),
    val recovery: RecoveryDto? = null,
)

@Serializable
data class QualityHeaderDto(
    val iconName: String = "",
    val labelKey: String = "",
    val stateWord: String = "",
    val stateWordKey: String = "",
)

@Serializable
data class SummaryBarDto(
    val bonusTier: String = "",
    val bonusTierKey: String = "",
    val gateStatus: String = "",
    val gateStatusKey: String = "",
    val lastEvaluated: String = "",
    val nextEvaluation: String = "",
)

@Serializable
data class P15WindowDto(
    val active: Boolean = false,
    val titleKey: String = "",
    val stateChange: String = "",
    val countdownHours: Int = 0,
    val countdownDisplay: String = "",
    val messageKey: String = "",
    val accent: String = "",
)

@Serializable
data class QualityDomainDto(
    val domainId: String = "",
    val name: String = "",
    val nameKey: String = "",
    val state: String = "",
    val stateLabel: String = "",
    val stateLabelKey: String = "",
    val expandedDefault: Boolean = false,
    val metric: String = "",
    val threshold: String = "",
    val gap: String = "",
)

@Serializable
data class RecoveryDto(
    val completedWindows: Int = 0,
    val totalWindows: Int = 0,
)

// ── §1.5 /home/strip/exposure — zones with load + eligibility + cap ──

@Serializable
data class ExposureApiResponse(
    val header: ExposureHeaderDto = ExposureHeaderDto(),
    val zones: List<ZoneDto> = emptyList(),
)

@Serializable
data class ExposureHeaderDto(
    val iconName: String = "",
    val labelKey: String = "",
    val stateWord: String = "",
    val stateWordKey: String = "",
)

@Serializable
data class ZoneDto(
    val zoneId: String = "",
    val name: String = "",
    val classification: String = "",
    val eligibility: String = "AUTHORIZED",
    val eligibilityLabel: String = "",
    val eligibilityLabelKey: String = "",
    val eligibilityStateType: String = "",
    val expandedDefault: Boolean = false,
    val loadRatio: Float = 0f,
    val loadRatioPercent: Int = 0,
    val capacityLabel: String = "",
    val capacityLabelKey: String = "",
    val activeCount: Int = 0,
    val pendingCount: Int = 0,
    val cap: Int = 0,
    val capFloor: Int = 0,
    val calibratedDate: String = "",
    val capChange: CapChangeDto? = null,
)

@Serializable
data class CapChangeDto(
    val direction: String = "",
    val display: String = "",
    val displayKey: String = "",
    val accent: String = "",
)
