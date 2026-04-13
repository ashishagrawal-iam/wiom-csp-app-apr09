package com.wiom.csp.core.model

/** Data model for a single assurance strip chip — server-driven. */
data class AssuranceChipData(
    val id: String,
    val labelKey: String,
    val iconName: String,
    val valueType: ChipValueType,
    val primaryValue: String = "",
    val secondaryValue: String? = null,
    val stateType: String? = null, // COMPLIANT, AT_RISK, NON_COMPLIANT, RECOVERY
    val failingMetricCount: Int = 0, // Q-CHIP-OVERRIDE-01: shown on quality chip when AT_RISK/NON_COMPLIANT
)

enum class ChipValueType {
    NUMBER,   // Connections: show number
    CURRENCY, // Earnings: show ₹ amount
    STATE,    // Quality/Exposure: show StateIcon
}
