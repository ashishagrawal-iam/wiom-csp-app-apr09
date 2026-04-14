package com.wiom.csp.feature.installation.ui

import android.net.Uri
import com.wiom.csp.core.model.installation.ConfigPhase
import com.wiom.csp.core.model.installation.RouterPhotoStep
import com.wiom.csp.core.model.installation.SpeedTestPhase

/**
 * Whole-flow UI state for the installation feature (Steps 1 – 5).
 *
 * A single [InstallationUiState] is held by [InstallationViewModel] and shared
 * across all screens via the graph-scoped ViewModel instance.
 *
 * Step 1 — Selfie
 *   [selfieUri]              Set as soon as the agent captures the selfie photo.
 *
 * Step 2 — Aadhaar
 *   [aadhaarFrontUri]        Set after Aadhaar front is captured.
 *   [aadhaarBackUri]         Set after Aadhaar back is captured.
 *
 * Step 3 — Switch On Device
 *   [switchOnCountdownSeconds] Starts at 59, decrements every second to 0.
 *   [switchOnReady]            True when the countdown reaches 0; checkbox becomes visible.
 *
 * Step 4 — Confirm Customer Details
 *   [customerName]            Loaded from repository on screen entry.
 *   [customerAddress]         Loaded from repository on screen entry.
 *   [isCustomerDetailsLoading] True while the details fetch is in flight.
 *
 * Step 5a — Router Config / Device Verification
 *   [deviceId]                ONT / router device serial ID (typed by agent).
 *   [isDeviceVerifying]       True while verifyDevice API call is in-flight.
 *   [isDeviceVerified]        True once verifyDevice returns success.
 *   [deviceVerifyError]       Non-null when verifyDevice failed; surfaced as inline error text.
 *   [inventoryMac]            Router MAC from InventoryModel (used for validateMac).
 *   [inventoryType]           Device type from InventoryModel (drives SSH auth).
 *   [connectionType]          0 = PPPOE, 1 = Static IP, 2 = DHCP.
 *   [pppoeUsername] / [pppoePassword]
 *   [staticIpAddress] / [staticNetmask] / [staticGateway]
 *
 * Step 5b — Configuring Router (WiFi + SSH orchestrator)
 *   [configPhase]             Current phase of [RouterConfigOrchestrator].
 *   [configCountdownSeconds]  Remaining seconds from 298 (decremented by orchestrator).
 *   [configProgressText]      Human-readable progress description.
 *   [isInternetReady]         True once the SSH ping confirms EXIT_CODE:0.
 *
 * Step 5c — Optical Power
 *   [opticalPower]    Optical power reading in dBm (entered by agent from router admin page).
 *
 * Step 6 — Speed Test
 *   [speedTestPhase]          Current phase: IDLE → TESTING_DOWNLOAD → TESTING_UPLOAD → COMPLETE/FAILED.
 *   [downloadSpeedMbps]       Measured download speed; set when download phase completes.
 *   [uploadSpeedMbps]         Measured upload speed; set when upload phase completes.
 *
 * Step 7 — Happy Code (customer OTP)
 *   [happyCode]       4-digit code entered by the customer.
 *   [happyCodeError]  True when the server rejected the code; cleared on next input.
 *
 * Step 8 — Rating
 *   [rating]          0 = not yet selected, 1–5 = star rating chosen by the agent.
 *
 * Shared
 *   [isSubmitting]    True while a close-step API call is in-flight (disables CTAs).
 *   [toastMessage]    Non-null when a transient error should be shown; cleared after display.
 */
data class InstallationUiState(
    // Step 1 — Selfie
    val selfieUri: Uri? = null,

    // Step 2 — Aadhaar
    val aadhaarFrontUri: Uri? = null,
    val aadhaarBackUri: Uri? = null,

    // Step 3 — Switch On Device
    val switchOnCountdownSeconds: Int = 59,
    val switchOnReady: Boolean = false,

    // Step 4 — Confirm Customer Details
    val customerName: String = "",
    val customerAddress: String = "",
    val isCustomerDetailsLoading: Boolean = false,

    // Step 5a — Device verification
    val deviceId: String = "",
    val isDeviceVerifying: Boolean = false,
    val isDeviceVerified: Boolean = false,
    val deviceVerifyError: String? = null,
    val inventoryMac: String = "",
    val inventoryType: Int = 0, // DeviceType constant

    // Step 5a — ISP form
    val connectionType: Int = 0,
    val pppoeUsername: String = "",
    val pppoePassword: String = "",
    val staticIpAddress: String = "",
    val staticNetmask: String = "",
    val staticGateway: String = "",

    // Step 5b — Router photos (taken while orchestrator runs in background)
    val routerPhotoStep: RouterPhotoStep = RouterPhotoStep.DEVICE,
    val devicePhotoUri: Uri? = null,
    val threePinPhotoUri: Uri? = null,
    val wiringPhotoUri: Uri? = null,
    val threePinUploadEnabled: Boolean = true,

    // Step 5b — Router config orchestrator
    val configPhase: ConfigPhase = ConfigPhase.IDLE,
    val configCountdownSeconds: Int = 300,
    val configProgressText: String = "",
    val isInternetReady: Boolean = false,

    // Step 5c — Optical Power
    val opticalPower: String = "",

    // Step 6 — Speed Test
    val speedTestPhase: SpeedTestPhase = SpeedTestPhase.IDLE,
    val downloadSpeedMbps: Int = 0,
    val uploadSpeedMbps: Int = 0,

    // Step 7 — Happy Code (customer OTP)
    val happyCode: String = "",
    val happyCodeError: Boolean = false,

    // Step 8 — Rating
    val rating: Int = 0,

    // Shared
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

    /** Step 2 (Aadhaar) accepted; customer already paid — go to Switch On Device. */
    data object NavigateToSwitchDevice : InstallationEvent

    /** Step 3 (Switch On Device) checkbox ticked — go to Confirm Customer Details. */
    data object NavigateToConfirmCustomerDetails : InstallationEvent

    /** Step 4 (Confirm Customer Details) CTA tapped — go to Router Config. */
    data object NavigateToRouterConfig : InstallationEvent

    /**
     * Step 5a (Router Config) ISP form submitted + closeStep accepted —
     * go to ConfiguringRouter where the WiFi+SSH orchestrator runs.
     */
    data object NavigateToConfiguringRouter : InstallationEvent

    /**
     * Step 5b (ConfiguringRouter) internet verified — proceed to optical power check.
     * New steps follow (optical power → speed test → happy code → rating) before going home.
     */
    data object NavigateToOpticalPower : InstallationEvent

    /** Step 5c (OpticalPower) confirmed — proceed to speed test. */
    data object NavigateToSpeedTest : InstallationEvent

    /** Step 6 (SpeedTest) submitted — show hand-off screen before happy code entry. */
    data object NavigateToAskCustomerToRate : InstallationEvent

    /** Step 6b (AskCustomerToRate) CTA tapped — customer enters happy code. */
    data object NavigateToHappyCode : InstallationEvent

    /** Step 7 (HappyCode) OTP verified — proceed to rating. */
    data object NavigateToRating : InstallationEvent

    /** Step 8 (Rating) submitted — show completion / thank-you screen. */
    data object NavigateToInstallationComplete : InstallationEvent

    /** Transient error to surface as a toast / snackbar. */
    data class ShowError(val message: String) : InstallationEvent
}
