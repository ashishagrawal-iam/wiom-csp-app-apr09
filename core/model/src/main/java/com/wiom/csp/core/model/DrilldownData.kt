package com.wiom.csp.core.model

/** §5 — Connections drilldown data */
data class ConnectionGroup(
    val name: String,
    val count: Int,
    val actionHint: String? = null,
    val connections: List<ConnectionRow> = emptyList(),
)

data class ConnectionRow(
    val id: String,
    val locality: String,
    val statusDetail: String,
    val statusColor: String = "primary", // primary, warning, info, secondary
    val hasActiveTask: Boolean = false,
)

/** §6 — Earnings drilldown data */
data class EarningsData(
    val compState: String = "COMP_STATE_FULL",
    val earned: EarningsBucket,
    val bonus: EarningsBucket,
    val adjustments: EarningsBucket? = null,
    val tillDate: TillDateData? = null,
)

data class EarningsBucket(
    val labelKey: String,
    val amount: String = "",
    val stateLabel: String = "",
    val details: List<String> = emptyList(),
)

data class TillDateData(
    val labelKey: String,
    val details: List<String> = emptyList(),
)

/** §7 — Quality drilldown data */
data class QualityData(
    val compositeState: String, // COMPLIANT, AT_RISK, NON_COMPLIANT, RECOVERY
    val stateWordHi: String,
    val bonusTier: String = "",
    val gateStatus: String = "",
    val lastEvaluated: String = "",
    val nextEvaluation: String = "",
    val domains: List<QualityDomain>,
    val p15Window: P15Window? = null,
    val recovery: RecoveryProgress? = null,
)

data class QualityDomain(
    val name: String,
    val state: String, // COMPLIANT, AT_RISK, NON_COMPLIANT, INSUFFICIENT_DATA
    val stateLabelHi: String,
    val metric: String = "",
    val threshold: String = "",
    val gap: String = "",
)

data class P15Window(
    val stateChange: String,
    val countdownHours: Int,
    val messageHi: String,
)

data class RecoveryProgress(
    val completedWindows: Int,
    val totalWindows: Int,
)

/** §8 — Exposure drilldown data */
data class ExposureData(
    val stateWordHi: String,
    val zones: List<ZoneData>,
)

data class ZoneData(
    val name: String,
    val eligibility: String, // AUTHORIZED, SUSPENDED, REVOKED
    val eligibilityLabelHi: String,
    val loadRatio: Float,
    val capacityLabel: String,
    val activeCount: Int = 0,
    val pendingCount: Int = 0,
    val cap: Int = 0,
    val capFloor: Int = 0,
    val calibratedDate: String = "",
    val capChange: String? = null,
    val classification: String = "",
)
