package com.wiom.csp.core.model

data class BatchBlockData(
    val id: String,
    val titleKey: String,
    val count: Int,
    val earliestDeadline: String,
    val items: List<BatchItemData>,
)

data class BatchItemData(
    val id: String,
    val locality: String,
    val deadline: String,
    val ctaLabelKey: String,
)
