package com.wiom.csp.feature.pickup.ui

import android.net.Uri

sealed interface PickupEvent {
    data object NavigateToVerificationPending : PickupEvent
    data object NavigateToVerificationRejected : PickupEvent
    data object NavigateToTicketDetails : PickupEvent
    data object NavigateToScanDeviceId : PickupEvent
    data object NavigateToFrontDemo : PickupEvent
    data object NavigateToFrontCapture : PickupEvent
    data object NavigateToBackDemo : PickupEvent
    data object NavigateToBackCapture : PickupEvent
    data object NavigateToTransition : PickupEvent
    data object NavigateToScore : PickupEvent
    data object NavigateToHome : PickupEvent
    data class ShowError(val message: String) : PickupEvent
}

data class PickupUiState(
    // Ticket details
    val ticketId: String = "",
    val customerName: String = "",
    val customerMobile: String = "",
    val customerAddress: String = "",
    val deviceId: String = "",
    val createdAt: String = "",
    val dueDate: String = "",
    val assigneeName: String = "",
    val isLoading: Boolean = true,
    val isInProgress: Boolean = true,

    // Verification
    val verificationStatus: String? = null,
    val rejectionReason: String? = null,
    val attempts: Int = 0,

    // Comments (kept as list of display-ready pairs)
    val comments: List<CommentUi> = emptyList(),

    // OCR Scan state
    val scanAttempts: Int = 0,
    val isScanning: Boolean = false,
    val foundDeviceId: String? = null,
    val showScanError: Boolean = false,
    val showTryAgainCta: Boolean = false,
    val showScanFailDialog: Boolean = false,
    val lastDebugBarcodes: String = "",
    val lastDebugOcrText: String = "",

    // Photo capture
    val frontPhotoUri: Uri? = null,
    val backPhotoUri: Uri? = null,

    // Submission
    val isSubmitting: Boolean = false,

    // Score (mock)
    val scoreBalls: Int = 12,
    val scoreRuns: Int = 10,
    val strikeRate: Int = 83,
    val isSuccess: Boolean = true,
)

data class CommentUi(
    val author: String,
    val text: String,
    val timestamp: String,
    val isMe: Boolean,
)
