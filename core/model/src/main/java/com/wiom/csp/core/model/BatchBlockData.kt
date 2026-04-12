package com.wiom.csp.core.model

data class BatchBlockData(
    val id: String,
    val batchType: String = "",           // RECHARGE, NETBOX_PICKUP, NETBOX_RETURN
    val titleKey: String,
    val titleDisplay: String = "",        // Pre-resolved title (server-sent)
    val count: Int,
    val earliestDeadline: String,
    val earliestDisplay: String = "",     // Pre-resolved "पहला: 2:30 PM तक" (server-sent)
    val items: List<BatchItemData>,
)

data class BatchItemData(
    val id: String,
    val connectionId: String? = null,     // Connection reference
    val locality: String,
    val deadline: String,
    val ctaLabelKey: String,
    val ctaLabelDisplay: String = "",     // Pre-resolved CTA label (server-sent)
    val ctaAction: String = "",           // COLLECT_RECHARGE, CONFIRM_RETURN, etc.
    val ctaExecutionMode: String = "DIRECT",
)
