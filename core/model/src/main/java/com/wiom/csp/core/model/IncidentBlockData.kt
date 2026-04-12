package com.wiom.csp.core.model

data class IncidentBlockData(
    val id: String,
    val titleKey: String,
    val titleDisplay: String = "",         // Pre-resolved title (server-sent)
    val affectedCount: Int,
    val statusKey: String,
    val statusDisplay: String = "",        // Pre-resolved status (server-sent)
    val ctaLabelKey: String,
    val ctaAction: String = "",            // VIEW_INCIDENT_STATUS
    val ctaExecutionMode: String = "DRILLDOWN_REQUIRED",
)
