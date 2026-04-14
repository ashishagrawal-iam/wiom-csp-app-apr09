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

/** §6 — Earnings drilldown data (v1.1 amendment — LOCKED) */
data class EarningsData(
    val compState: String = "COMP_STATE_FULL", // COMP_STATE_FULL / BONUS_SUSPENDED / FINANCIAL_HOLD / PAYOUT_FROZEN
    val cycleLabel: String = "", // Server-sent, e.g. "इस महीने · 1–30 अप्रैल"
    // Cycle summary (§6.5) — three-concept breakdown
    val baseTotalPaise: Long = 0L,
    val baseTotalDisplay: String = "",
    val rechargeCount: Int = 0,
    val ratePerRechargeDisplay: String = "",
    val lastRechargeRelativeTime: String = "", // "2 घंटे पहले"
    val lastRechargeReferenceShort: String = "", // "#91234"
    val confirmedBonusTotalPaise: Long = 0L,
    val confirmedBonusTotalDisplay: String = "",
    val pickupFeeTotalPaise: Long = 0L,
    val pickupFeeTotalDisplay: String = "",
    val carryFeeTotalPaise: Long = 0L,
    val carryFeeTotalDisplay: String = "",
    val confirmedNetPaise: Long = 0L, // base + confirmed bonus + pickup - carry (server-computed)
    val confirmedNetDisplay: String = "",
    // Bonus block (§6.7)
    val bonusWindows: List<BonusWindow> = emptyList(),
    val networkQualityState: String = "HEALTHY", // HEALTHY / AT_RISK / BELOW_FLOOR
    val compositeQualityState: String = "COMPLIANT", // COMPLIANT / AT_RISK / NON_COMPLIANT — drives NOT_ELIGIBLE state
    val bonusRateBasePerRecharge: String = "", // "₹[Z]/recharge" — from Compensation OS
    val bonusRateGoodPerRecharge: String = "", // "₹[Y]/recharge"
    val bonusRateExcellentPerRecharge: String = "", // "₹[X]/recharge"
    // At-risk signal (§6.3 banner + home screen banner §6.11)
    val bonusAtRisk: Boolean = false,
    val daysBelowThreshold: Int = 0,
    val atRiskMetric: String = "", // SPEED / LATENCY / BOTH
    val currentWindowOpen: Boolean = false,
    // Pickup block detail (§6.8)
    val pickupCount: Int = 0,
    val pickupRateDisplay: String = "",
    val lastPickupDate: String = "",
    // Carry fee block detail (§6.9)
    val carryFeeLineItems: List<CarryFeeLineItem> = emptyList(),
    // Cumulative (§6.10)
    val cumulativeNetPaise: Long = 0L,
    val cumulativeNetDisplay: String = "",
    val monthsActive: Int = 0,
    val cumulativeMonthly: List<MonthlyEarning> = emptyList(),
)

/** §6.7 — Per-window bonus data */
data class BonusWindow(
    val startDate: String, // "1 अप्रैल"
    val endDate: String, // "15 अप्रैल"
    val rangeDisplay: String = "", // Server-sent formatted "1–15 अप्रैल"
    val status: String = "", // CONFIRMED / OPEN
    val tierLabel: String = "", // BASE / GOOD / EXCELLENT (server returns enum, client maps to Hindi)
    val rechargeCount: Int = 0,
    val ratePerRechargeDisplay: String = "",
    val totalPayoutPaise: Long? = null, // null if window is OPEN
    val totalPayoutDisplay: String? = null,
)

/** §6.9 — Per-device carry fee breakdown */
data class CarryFeeLineItem(
    val deviceCount: Int,
    val ratePerDayDisplay: String, // "₹10/day"
    val days: Int,
    val lineTotalDisplay: String, // "₹240"
    val deviceIdsCompact: String = "", // "NBX-301, NBX-302, NBX-303"
)

/** §6.10 — Per-month cumulative earning */
data class MonthlyEarning(
    val monthLabel: String, // "मार्च 2026"
    val netDisplay: String, // "₹9,100"
    val confirmed: Boolean = true, // ✓ shown when true
)

/** §7 — Quality drilldown data (v1.2 amendment — metric-first) */
data class QualityData(
    val compositeState: String, // COMPLIANT, AT_RISK, NON_COMPLIANT, RECOVERY, INSUFFICIENT_DATA
    val stateWordHi: String,
    val failingMetricCount: Int = 0,
    val eligibleBelowFloor: Boolean = false,
    val hasPersistentIssue: Boolean = false,
    val primaryFailingMetrics: List<QualityMetric> = emptyList(),
    val additionalFailingCount: Int = 0,
    val recentlyRecoveredMetrics: List<QualityMetric> = emptyList(),
    val domains: List<QualityDomain>,
    val p15Window: P15Window? = null,
    val recovery: RecoveryProgress? = null,
)

data class QualityDomain(
    val id: String = "",       // QUAL_DOMAIN_II, QUAL_DOMAIN_SS, etc.
    val name: String,
    val state: String, // COMPLIANT, AT_RISK, NON_COMPLIANT, INSUFFICIENT_DATA
    val stateLabelHi: String,
    val passCount: Int = 0,
    val evaluatedCount: Int = 0,
    val unavailableCount: Int = 0,
    val metrics: List<QualityMetric> = emptyList(),
    // v1.3: recovered metrics now live per-domain (moved from top-level recentlyRecoveredMetrics)
    val recoveredMetrics: List<QualityMetric> = emptyList(),
)

data class QualityMetric(
    val metricId: String,           // QU-M-01 .. QU-M-08
    val currentValue: Float = 0f,
    val threshold: Float = 0f,
    val trend: String = "STABLE",   // IMPROVING, STABLE, DECLINING
    val durationLabel: String = "", // SUSTAINED, RECENT
    val metricState: String = "",   // PASS, FAIL, INSUFFICIENT_DATA
    val sustainedFail: Boolean = false,
)

data class P15Window(
    val stateChange: String,
    val failingMetricCount: Int = 0,
    val messageHi: String,
)

data class RecoveryProgress(
    val completedWindows: Int,
    val totalWindows: Int,
    val failingMetricCount: Int = 0,
)

/** §8 — Exposure drilldown data */
data class ExposureData(
    val stateWordHi: String,
    val zones: List<ZoneData>,
)

/**
 * Exposure drilldown zone data — v1.1 amendment (locality / eligibility-first).
 *
 * "Zone" is an internal model name only. CSP-facing UI uses "locality" language
 * per v1.1 §8 language rules (no zone/area/cap/territory terms).
 */
data class ZoneData(
    val name: String,                                   // Locality name (plain, no "zone" word in UI)
    val eligibility: String,                            // AUTHORIZED, SUSPENDED, REVOKED
    val activeCount: Int = 0,
    val pendingCount: Int = 0,
    val maxConnections: Int = 0,                        // v1.1: replaces cap — drives bar scale
    val floorConnections: Int = 0,                      // v1.1: replaces capFloor — minimum guaranteed
    val calibratedDate: String = "",
    val capReason: String? = null,                      // v1.1: QUALITY_GATE / DEMAND_LOW / CAPACITY_SPLIT / INFRASTRUCTURE_LIMIT / WIOM_HOLD / null
    val connectionChangeDirection: String = "UNCHANGED", // v1.1: EXPANDED / CONTRACTED / UNCHANGED
    val connectionChangeCount: Int = 0,                 // v1.1: absolute count of change (+5, -3)
)
