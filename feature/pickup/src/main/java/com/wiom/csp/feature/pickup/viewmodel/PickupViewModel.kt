package com.wiom.csp.feature.pickup.viewmodel

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.net.Uri
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wiom.csp.core.data.repository.PickupRepository
import com.wiom.csp.feature.pickup.ui.CommentUi
import com.wiom.csp.feature.pickup.ui.PickupEvent
import com.wiom.csp.feature.pickup.ui.PickupUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import timber.log.Timber
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject

@HiltViewModel
class PickupViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: PickupRepository,
) : ViewModel() {

    val ticketId: String = checkNotNull(savedStateHandle["ticketId"])

    private val _uiState = MutableStateFlow(PickupUiState())
    val uiState: StateFlow<PickupUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<PickupEvent>(extraBufferCapacity = 1)
    val events: SharedFlow<PickupEvent> = _events.asSharedFlow()

    init {
        loadTicket()
    }

    private fun loadTicket() {
        viewModelScope.launch {
            repository.getPickupTicket(ticketId).collect { result ->
                result.onSuccess { ticket ->
                    _uiState.value = _uiState.value.copy(
                        ticketId = ticket.id,
                        customerName = ticket.customerName,
                        customerMobile = ticket.customerMobile,
                        customerAddress = ticket.customerAddress,
                        deviceId = ticket.deviceId,
                        createdAt = ticket.createdAt,
                        dueDate = ticket.dueDate,
                        assigneeName = ticket.assigneeName,
                        isLoading = false,
                        verificationStatus = ticket.verificationStatus,
                        rejectionReason = ticket.rejectionReason,
                        attempts = ticket.attempts,
                        comments = ticket.comments.map { c ->
                            CommentUi(c.author, c.text, c.timestamp, c.isMe)
                        },
                    )
                }
                result.onFailure { e ->
                    Timber.e(e, "Failed to load pickup ticket")
                    _uiState.value = _uiState.value.copy(isLoading = false)
                    _events.tryEmit(PickupEvent.ShowError("Failed to load ticket"))
                }
            }
        }
    }

    /** Called when "Resolve" is tapped — checks verification status first. */
    fun checkVerification() {
        val status = _uiState.value.verificationStatus
        when (status) {
            "PENDING" -> _events.tryEmit(PickupEvent.NavigateToVerificationPending)
            "REJECTED" -> _events.tryEmit(PickupEvent.NavigateToVerificationRejected)
            else -> {
                // APPROVED or null → proceed normally (show confirm sheet in the screen)
            }
        }
    }

    /** Called when user confirms "Yes" on the "Did you pick up?" sheet. */
    fun onDevicePickedYes() {
        _events.tryEmit(PickupEvent.NavigateToScanDeviceId)
    }

    /** Called when user submits cancellation reason. */
    fun onCancellationReasonSubmitted(reason: String) {
        viewModelScope.launch {
            repository.submitCancellationReason(ticketId, reason)
        }
    }

    /** Adds a comment. */
    fun addComment(comment: String) {
        viewModelScope.launch {
            repository.addComment(ticketId, comment)
        }
    }

    // ── Scan methods ──

    /** Enables camera scanning — analyzer runs on frames automatically. */
    fun startScan() {
        _uiState.value = _uiState.value.copy(
            isScanning = true,
            showScanError = false,
            showTryAgainCta = false,
            showScanFailDialog = false,
        )
    }

    /**
     * Called by DeviceIdAnalyzer when a barcode/OCR match is found.
     * Navigates directly to the transition screen.
     */
    fun onScanResult(scannedText: String) {
        if (_uiState.value.foundDeviceId != null) return // already matched
        _uiState.value = _uiState.value.copy(
            isScanning = false,
            foundDeviceId = scannedText,
            showScanError = false,
            showTryAgainCta = false,
            showScanFailDialog = false,
        )
        Timber.d("Scan matched: $scannedText")
        _events.tryEmit(PickupEvent.NavigateToTransition)
    }

    /** Called by DeviceIdAnalyzer with whatever text it read (for debug toasts). */
    fun onDebugText(barcodes: String, ocrText: String) {
        _uiState.value = _uiState.value.copy(
            lastDebugBarcodes = barcodes,
            lastDebugOcrText = ocrText,
        )
    }

    /**
     * Called when scan times out (no match found within time limit).
     * Increments attempt count and shows error or fail dialog.
     */
    fun onScanTimeout() {
        val attempts = _uiState.value.scanAttempts + 1
        if (attempts >= 3) {
            _uiState.value = _uiState.value.copy(
                scanAttempts = attempts,
                isScanning = false,
                showScanFailDialog = true,
            )
        } else {
            _uiState.value = _uiState.value.copy(
                scanAttempts = attempts,
                isScanning = false,
                showScanError = true,
                showTryAgainCta = true,
            )
        }
    }

    fun onTryAgainScan() {
        _uiState.value = _uiState.value.copy(
            showScanError = false,
            showTryAgainCta = false,
        )
    }

    fun onScanAgain() {
        _uiState.value = _uiState.value.copy(
            scanAttempts = 0,
            showScanFailDialog = false,
            showScanError = false,
        )
    }

    fun onNeedMoreHelp() {
        _uiState.value = _uiState.value.copy(showScanFailDialog = false)
        _events.tryEmit(PickupEvent.NavigateToFrontDemo)
    }

    fun onMockScanSuccess() {
        _uiState.value = _uiState.value.copy(
            isScanning = false,
            showScanError = false,
            showTryAgainCta = false,
            showScanFailDialog = false,
            foundDeviceId = _uiState.value.deviceId,
        )
        _events.tryEmit(PickupEvent.NavigateToTransition)
    }

    // ── Photo methods ──

    fun navigateToFrontCapture() {
        _events.tryEmit(PickupEvent.NavigateToFrontCapture)
    }

    fun navigateToBackCapture() {
        _events.tryEmit(PickupEvent.NavigateToBackCapture)
    }

    /** Generate a mock photo bitmap and save to a temp file. */
    fun generateMockPhoto(context: Context, isFront: Boolean): Uri {
        val label = if (isFront) "FRONT PHOTO" else "BACK PHOTO"
        val bgColor = if (isFront) Color.DKGRAY else Color.GRAY
        val bitmap = Bitmap.createBitmap(400, 400, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(bgColor)
        val paint = Paint().apply {
            color = Color.WHITE
            textSize = 40f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(label, 200f, 210f, paint)
        canvas.drawText("MOCK", 200f, 260f, paint)

        val file = File(context.cacheDir, "mock_${if (isFront) "front" else "back"}_photo.jpg")
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out)
        }
        bitmap.recycle()
        return Uri.fromFile(file)
    }

    fun onFrontPhotoCaptured(uri: Uri) {
        _uiState.value = _uiState.value.copy(frontPhotoUri = uri)
    }

    fun clearFrontPhoto() {
        _uiState.value = _uiState.value.copy(frontPhotoUri = null)
    }

    fun onFrontPhotoConfirmed() {
        _events.tryEmit(PickupEvent.NavigateToBackDemo)
    }

    fun onBackPhotoCaptured(uri: Uri) {
        _uiState.value = _uiState.value.copy(backPhotoUri = uri)
    }

    fun clearBackPhoto() {
        _uiState.value = _uiState.value.copy(backPhotoUri = null)
    }

    fun onBackPhotoConfirmed() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSubmitting = true)
            val front = _uiState.value.frontPhotoUri?.toString() ?: ""
            val back = _uiState.value.backPhotoUri?.toString() ?: ""
            repository.submitPickup(ticketId, front, back)
            _uiState.value = _uiState.value.copy(isSubmitting = false)
            _events.tryEmit(PickupEvent.NavigateToTransition)
        }
    }

    // ── Transition / Score ──

    fun onTransitionComplete() {
        _events.tryEmit(PickupEvent.NavigateToScore)
    }

    fun onScoreComplete() {
        _events.tryEmit(PickupEvent.NavigateToHome)
    }

    // ── Verification ──

    /** Mock: auto-approve after pending screen delay. */
    fun onVerificationAutoApproved() {
        _uiState.value = _uiState.value.copy(verificationStatus = null)
        _events.tryEmit(PickupEvent.NavigateToTicketDetails)
    }

    fun retryVerification() {
        viewModelScope.launch {
            repository.retryVerification(ticketId)
            // After retry, navigate to front demo (APPROVED means photos can be retaken)
            _events.tryEmit(PickupEvent.NavigateToFrontDemo)
        }
    }
}
