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
