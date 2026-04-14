package com.wiom.csp.core.model.pickup

data class PickupTicket(
    val id: String,
    val status: String,                  // PENDING, IN_PROGRESS, COMPLETED
    val verificationStatus: String?,     // null, PENDING, APPROVED, REJECTED
    val rejectionReason: String?,
    val attempts: Int = 0,               // 0, 1, 2+ (drives UI on rejection screen)
    val customerName: String,
    val customerMobile: String,
    val customerAddress: String,
    val deviceId: String,
    val createdAt: String,
    val dueDate: String,
    val assigneeName: String,
    val assigneeMobile: String,
    val comments: List<PickupComment> = emptyList(),
    val frontPhotoUrl: String? = null,
    val backPhotoUrl: String? = null,
)

data class PickupComment(
    val author: String,
    val text: String,
    val timestamp: String,
    val isMe: Boolean = false,
)

data class PickupScore(
    val balls: Int,
    val runs: Int,
    val strikeRate: Int,
)
