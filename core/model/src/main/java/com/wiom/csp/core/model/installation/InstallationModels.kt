package com.wiom.csp.core.model.installation

/**
 * A single subtask within an installation task (e.g. SELFIE, AADHAR).
 * The server drives the order and set of subtasks; the app renders steps
 * by iterating this list in sequence.
 */
data class InstallationSubTask(
    val type: String,
    val status: String,
)

/**
 * Minimal task context needed to drive the installation flow.
 * Richer task detail (plan speed, address, etc.) lives on the home/task feed;
 * only what the installation steps themselves need is carried here.
 */
data class InstallationTask(
    val id: String,
    val customerMobile: String,
    val subTasks: List<InstallationSubTask>,
    /** True when the customer has already paid (skips payment screen after Aadhaar). */
    val bookingPaid: Boolean,
)

/** Canonical step-type strings that match the backend's LeadInstallationStatus enum. */
object InstallationStepType {
    const val SELFIE = "SELFIE"
    const val AADHAR = "AADHAR"
    const val SHARED = "SHARED"
    const val CONNECTION_INFO = "CONNECTION_INFO"
    const val DEVICE_PHOTO = "DEVICE_PHOTO"
    const val SPEED_TEST = "SPEED_TEST"
    const val OTP_VERIFIED = "OTP_VERIFIED"
    const val RATING = "RATING"
}

/**
 * Document-type identifiers sent to the upload endpoint.
 * The S3 key is formed as "<customerMobile>/<documentType>".
 */
object InstallationDocumentType {
    const val SELFIE = "SELFIE"
    const val AADHAR_FRONT = "AADHAR_FRONT"
    const val AADHAR_BACK = "AADHAR_BACK"
    const val DEVICE = "DEVICE"
    const val WIRING = "WIRING"
    const val THREE_PIN = "THREE_PIN"
}

/**
 * Minimal customer details displayed on the Confirm Customer Details screen (Step 4).
 * In production these come from the task record; the repository returns mock data while
 * the customer-details API endpoint is being finalised.
 */
data class CustomerDetails(
    val name: String,
    val address: String,
    val mobile: String,
)

/** Connection types supported by the router config screen (Step 5). */
object ConnectionType {
    const val PPPOE = 0
    const val STATIC_IP = 1
    const val DHCP = 2
}

/**
 * Router device types — mirrors the integer enum used by the Flutter
 * [checkDeviceIdForRouter] helper and the backend inventory model.
 *   GX = 2 — GX router  (private key PEM + passphrase, SSH user "wiom")
 *   SY = 1 — SY router  (password auth, SSH user "wiom")
 *   TP = 0 — TP-Link    (private key PEM + passphrase, SSH user "root")
 */
object DeviceType {
    const val TP = 0
    const val SY = 1
    const val GX = 2
}

/**
 * Inventory record returned by the device-verification endpoint (Step 5a).
 *
 * [mac]  — router MAC address; sent to validateMac so the backend can match
 *           the device to the scanned WiFi networks and return the target BSSID.
 * [type] — one of [DeviceType] constants; drives SSH auth strategy in the
 *           router config orchestrator.
 * [ssid] — router SSID if pre-configured on the backend.
 */
data class InventoryModel(
    val id: String,
    val mac: String,
    val type: Int = DeviceType.TP,
    val ssid: String = "",
)

/**
 * Sequential photo steps on the Configuring Router screen (Step 5b).
 * Photos are taken while the orchestrator runs in the background.
 *
 * DEVICE    — Router placement photo (always required)
 * THREE_PIN — Three-pin plug adapter photo (conditional on [threePinUploadEnabled])
 * WIRING    — Device with wiring connected (always required)
 * DONE      — All photos captured; show orchestrator progress full-screen
 */
enum class RouterPhotoStep { DEVICE, THREE_PIN, WIRING, DONE }

/**
 * Phases of the sequential router-config orchestrator (Step 5b).
 *
 * Rendered on [ConfiguringRouterScreen] to show progress to the agent.
 */
enum class ConfigPhase {
    IDLE,           // Before the orchestrator starts
    SCANNING_WIFI,  // Scanning for router AP by BSSID
    CONNECTING_WIFI,// Attempting to connect to the target BSSID
    SSH_PING,       // SSH connection to router; running ping
    SUCCESS,        // EXIT_CODE:0 received — internet verified
    FAILED,         // Budget exhausted or unrecoverable error
}

/**
 * Phases of the internet speed test (Step 6).
 *
 * IDLE → TESTING_DOWNLOAD → TESTING_UPLOAD → COMPLETE (or FAILED).
 */
enum class SpeedTestPhase {
    IDLE,
    TESTING_DOWNLOAD,
    TESTING_UPLOAD,
    COMPLETE,
    FAILED,
}
