package com.wiom.csp.feature.installation.viewmodel

import android.net.Uri
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wiom.csp.core.data.repository.InstallationRepository
import com.wiom.csp.core.model.installation.InstallationDocumentType
import com.wiom.csp.core.model.installation.InstallationStepType
import com.wiom.csp.feature.installation.ui.InstallationEvent
import com.wiom.csp.feature.installation.ui.InstallationUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import timber.log.Timber
import java.io.File
import javax.inject.Inject

/**
 * ViewModel for the installation flow (Steps 1 — Selfie, 2 — Aadhaar).
 *
 * Scoped to [INSTALLATION_GRAPH_ROUTE] so both [SelfieScreen] and [AadhaarScreen]
 * share the same instance — photo URIs captured in one step remain available in the
 * next without re-fetching.
 *
 * Navigation arguments injected via [SavedStateHandle]:
 *   - taskId        : String  — installation task identifier
 *   - customerMobile: String  — customer phone (drives S3 key prefix + API calls)
 *   - bookingPaid   : Boolean — if true, Aadhaar success skips the payment screen
 */
@HiltViewModel
class InstallationViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: InstallationRepository,
) : ViewModel() {

    // Navigation args — non-null; app crashes early if the caller omits them.
    val taskId: String = checkNotNull(savedStateHandle["taskId"]) {
        "InstallationViewModel requires 'taskId' navigation argument"
    }
    val customerMobile: String = checkNotNull(savedStateHandle["customerMobile"]) {
        "InstallationViewModel requires 'customerMobile' navigation argument"
    }
    private val bookingPaid: Boolean =
        savedStateHandle.get<String>("bookingPaid")?.toBoolean() ?: false

    // -------------------------------------------------------------------------
    // UI state
    // -------------------------------------------------------------------------

    private val _uiState = MutableStateFlow(InstallationUiState())
    val uiState: StateFlow<InstallationUiState> = _uiState.asStateFlow()

    // -------------------------------------------------------------------------
    // One-shot navigation / side-effect events
    // -------------------------------------------------------------------------

    private val _events = MutableSharedFlow<InstallationEvent>(extraBufferCapacity = 1)
    val events: SharedFlow<InstallationEvent> = _events.asSharedFlow()

    // =========================================================================
    // Step 1 — Selfie
    // =========================================================================

    /**
     * Called by [SelfieScreen] immediately after the system camera writes the
     * photo to [file].
     *
     * Stores the display URI and fires a **fire-and-forget** upload so the image
     * is already on S3 before the agent taps "Proceed".
     */
    fun onSelfieCapture(file: File) {
        _uiState.update { it.copy(selfieUri = Uri.fromFile(file)) }
        viewModelScope.launch {
            repository.uploadDocument(
                file = file,
                documentType = InstallationDocumentType.SELFIE,
                customerMobile = customerMobile,
            ).onFailure { e ->
                Timber.w(e, "Selfie background upload failed — will retry on closeStep")
            }
        }
    }

    /**
     * Called when the agent taps "Proceed to Aadhaar".
     * Guards: selfie must be captured before calling this.
     */
    fun submitSelfie(file: File) {
        val key = "$customerMobile/${InstallationDocumentType.SELFIE}"
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, toastMessage = null) }
            repository.closeStep(
                taskId = taskId,
                stepType = InstallationStepType.SELFIE,
                extraData = mapOf("image" to key),
            ).fold(
                onSuccess = {
                    _uiState.update { it.copy(isSubmitting = false) }
                    _events.emit(InstallationEvent.NavigateToAadhaar)
                },
                onFailure = { e ->
                    val msg = e.message ?: "Something went wrong. Please try again."
                    _uiState.update { it.copy(isSubmitting = false, toastMessage = msg) }
                    _events.emit(InstallationEvent.ShowError(msg))
                },
            )
        }
    }

    // =========================================================================
    // Step 2 — Aadhaar
    // =========================================================================

    /**
     * Called immediately after the agent captures the Aadhaar **front** photo.
     * Stores URI and fires a background upload.
     */
    fun onAadhaarFrontCapture(file: File) {
        _uiState.update { it.copy(aadhaarFrontUri = Uri.fromFile(file)) }
        viewModelScope.launch {
            repository.uploadDocument(
                file = file,
                documentType = InstallationDocumentType.AADHAR_FRONT,
                customerMobile = customerMobile,
            ).onFailure { e ->
                Timber.w(e, "Aadhaar front background upload failed")
            }
        }
    }

    /**
     * Called immediately after the agent captures the Aadhaar **back** photo.
     * Stores URI and fires a background upload.
     */
    fun onAadhaarBackCapture(file: File) {
        _uiState.update { it.copy(aadhaarBackUri = Uri.fromFile(file)) }
        viewModelScope.launch {
            repository.uploadDocument(
                file = file,
                documentType = InstallationDocumentType.AADHAR_BACK,
                customerMobile = customerMobile,
            ).onFailure { e ->
                Timber.w(e, "Aadhaar back background upload failed")
            }
        }
    }

    /**
     * Called when the agent taps "Check Customer Status".
     * Guards: both front and back must be captured before calling this.
     *
     * On success, emits [InstallationEvent.NavigateToPayment] or
     * [InstallationEvent.NavigateToSwitchDevice] depending on [bookingPaid].
     */
    fun submitAadhaar() {
        val extraData = mapOf(
            "aadhar_front" to "$customerMobile/${InstallationDocumentType.AADHAR_FRONT}",
            "aadhar_back" to "$customerMobile/${InstallationDocumentType.AADHAR_BACK}",
        )
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, toastMessage = null) }
            repository.closeStep(
                taskId = taskId,
                stepType = InstallationStepType.AADHAR,
                extraData = extraData,
            ).fold(
                onSuccess = {
                    _uiState.update { it.copy(isSubmitting = false) }
                    val destination = if (bookingPaid) {
                        InstallationEvent.NavigateToSwitchDevice
                    } else {
                        InstallationEvent.NavigateToPayment
                    }
                    _events.emit(destination)
                },
                onFailure = { e ->
                    val msg = e.message ?: "Something went wrong. Please try again."
                    _uiState.update { it.copy(isSubmitting = false, toastMessage = msg) }
                    _events.emit(InstallationEvent.ShowError(msg))
                },
            )
        }
    }

    // =========================================================================
    // Shared helpers
    // =========================================================================

    /** Clears a displayed toast so it is not re-shown on recomposition. */
    fun onToastShown() {
        _uiState.update { it.copy(toastMessage = null) }
    }

    /** Lets the agent retake the selfie (resets URI; upload is re-triggered on recapture). */
    fun clearSelfie() {
        _uiState.update { it.copy(selfieUri = null) }
    }

    /** Lets the agent retake Aadhaar front. */
    fun clearAadhaarFront() {
        _uiState.update { it.copy(aadhaarFrontUri = null) }
    }

    /** Lets the agent retake Aadhaar back. */
    fun clearAadhaarBack() {
        _uiState.update { it.copy(aadhaarBackUri = null) }
    }
}
