package com.wiom.csp.core.model

data class IncidentBlockData(
    val id: String,
    val titleKey: String,
    val affectedCount: Int,
    val statusKey: String,
    val ctaLabelKey: String,
)
