package com.wiom.csp.core.data.repository

import com.wiom.csp.core.model.installation.CustomerDetails
import com.wiom.csp.core.model.installation.InventoryModel
import java.io.File

/**
 * Data contract for the installation module.
 *
 * Each method returns [Result] so the ViewModel can handle success/failure
 * uniformly without try/catch at the call site.
 *
 * Upload and closeStep are intentionally separate operations:
 * - [uploadDocument] is fire-and-forget (called immediately on photo capture).
 * - [closeStep] is the authoritative submit that moves the task to the next state.
 *   The backend resolves the S3 key written during upload; the key is passed as
 *   part of [extraData].
 */
interface InstallationRepository {

    /**
     * Uploads a captured photo to the installation document endpoint.
     *
     * @param file         The captured image file (written by the system camera).
     * @param documentType One of [com.wiom.csp.core.model.installation.InstallationDocumentType].
     * @param customerMobile Customer phone number — used as the S3 key prefix.
     * @return [Result.success] with the resolved S3 key (`"<mobile>/<documentType>"`)
     *         on success, or [Result.failure] on network / server error.
     */
    suspend fun uploadDocument(
        file: File,
        documentType: String,
        customerMobile: String,
    ): Result<String>

    /**
     * Closes (completes) a single installation step on the backend.
     *
     * @param taskId    The installation task ID.
     * @param stepType  One of [com.wiom.csp.core.model.installation.InstallationStepType].
     * @param extraData Step-specific payload (image keys, config values, etc.).
     * @return [Result.success] on status == 0, [Result.failure] with a descriptive
     *         exception otherwise (step-mismatch, server error, network failure).
     */
    suspend fun closeStep(
        taskId: String,
        stepType: String,
        extraData: Map<String, String>,
    ): Result<Unit>

    /**
     * Returns the customer details required for the Confirm Customer Details screen (Step 4).
     *
     * TODO: Wire to the task-service endpoint once it is available.
     *       The [RealInstallationRepository] currently returns mock data.
     */
    suspend fun getCustomerDetails(taskId: String): Result<CustomerDetails>

    /**
     * Verifies the device serial ID against the inventory (Step 5a).
     *
     * On success returns an [InventoryModel] carrying the router MAC and type.
     * On failure the [Result.failure] exception message can be surfaced directly
     * to the agent as a toast.
     *
     * Error codes mirrored from Flutter [DeviceIdErrorCodes]:
     *   CS005 — wrong device ID
     *   CS006 — device already in use
     *   CS007 — service pickup ticket not generated
     *   CS008 — POD pending but delivered
     */
    suspend fun verifyDevice(deviceId: String): Result<InventoryModel>

    /**
     * Validates the router MAC against the currently visible WiFi networks and
     * returns the BSSID of the router's AP to connect to (Step 5b pre-check).
     *
     * [networks] — list of {ssid, bssid} maps from the WiFi scan.
     * [protocol] — "pppoe" | "static" | "dhcp"
     *
     * Returns [Result.success] with the target BSSID string on success.
     * Returns [Result.failure] if the backend cannot match the device MAC to any
     * visible network.
     */
    suspend fun validateMac(
        taskId: String,
        deviceId: String,
        mac: String,
        networks: List<Map<String, String>>,
        protocol: String,
    ): Result<String>
}
