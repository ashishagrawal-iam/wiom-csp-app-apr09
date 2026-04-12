package com.wiom.csp.feature.installation.ui

import android.net.Uri

/**
 * Whole-flow UI state for the installation feature (Steps 1 & 2).
 *
 * A single [InstallationUiState] is held by [InstallationViewModel] and shared
 * across both screens via the graph-scoped ViewModel instance.
 *
 * - [selfieUri]       Set as soon as the agent captures the selfie photo.
 * - [aadhaarFrontUri] Set after Aadhaar front is captured.
 * - [aadhaarBackUri]  Set after Aadhaar back is captured.
 * - [isSubmitting]    True while a close-step API call is in-flight (disables CTAs).
 * - [toastMessage]    Non-null when a transient error should be shown; cleared after display.
 */
data class InstallationUiState(
    val selfieUri: Uri? = null,
    val aadhaarFrontUri: Uri? = null,
    val aadhaarBackUri: Uri? = null,
    val isSubmitting: Boolean = false,
    val toastMessage: String? = null,
)

/**
 * One-shot navigation / side-effect events emitted via SharedFlow.
 *
 * The NavGraph collects these and drives [NavController] calls so that
 * screens themselves stay navigation-agnostic.
 */
sealed interface InstallationEvent {
    /** Step 1 (Selfie) accepted by backend — move to Aadhaar screen. */
    data object NavigateToAadhaar : InstallationEvent

    /** Step 2 (Aadhaar) accepted; customer has not yet paid — go to payment. */
    data object NavigateToPayment : InstallationEvent

    /** Step 2 (Aadhaar) accepted; customer already paid — skip to device setup. */
    data object NavigateToSwitchDevice : InstallationEvent

    /** Transient error to surface as a toast / snackbar. */
    data class ShowError(val message: String) : InstallationEvent
}
