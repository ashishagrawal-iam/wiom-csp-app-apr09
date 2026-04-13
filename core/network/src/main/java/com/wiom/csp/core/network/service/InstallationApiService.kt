package com.wiom.csp.core.network.service

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.http.Body
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path

// ---------------------------------------------------------------------------
// Request / Response DTOs
// ---------------------------------------------------------------------------

/**
 * Response from the document-upload endpoint.
 * The server returns either a top-level `url` or a nested `data.url`.
 */
@Serializable
data class UploadDocumentResponse(
    @SerialName("url") val url: String? = null,
    @SerialName("data") val data: UploadDocumentData? = null,
)

@Serializable
data class UploadDocumentData(
    @SerialName("url") val url: String? = null,
)

/**
 * Request body for closing an installation step.
 *
 * The `extraData` payload differs per step:
 *   SELFIE          → { "image": "<mobile>/SELFIE" }
 *   AADHAR          → { "aadhar_front": "<mobile>/AADHAR_FRONT",
 *                       "aadhar_back":  "<mobile>/AADHAR_BACK" }
 *
 * All values are strings; the backend resolves S3 keys server-side.
 *
 * TODO: Confirm the final endpoint path with the backend team before
 *       connecting to production. The path below mirrors the task-service
 *       convention used by the Flutter `task_repository_client` package.
 */
@Serializable
data class CloseInstallationStepRequest(
    @SerialName("type") val type: String,
    @SerialName("extraData") val extraData: Map<String, String> = emptyMap(),
)

/**
 * Response from the close-step endpoint.
 *   status == 0  → success
 *   status == 1, errorCode == "STEP_MISMATCH" → step already completed / out of order
 *   status == 1, other errorCode / msg        → generic failure
 */
@Serializable
data class CloseInstallationStepResponse(
    @SerialName("status") val status: Int = 0,
    @SerialName("msg") val msg: String? = null,
    @SerialName("errorCode") val errorCode: String? = null,
)

// ---------------------------------------------------------------------------
// Device-verification DTOs (Step 5a)
// ---------------------------------------------------------------------------

/**
 * Response from the device-verify endpoint.
 * On status == 0, [data] carries the inventory record.
 * On failure, [errorCode] identifies the reason (CS005, CS006, CS007, CS008).
 */
@Serializable
data class VerifyDeviceResponse(
    @SerialName("status") val status: Int = 0,
    @SerialName("msg") val msg: String? = null,
    @SerialName("errorCode") val errorCode: String? = null,
    @SerialName("data") val data: InventoryData? = null,
)

@Serializable
data class InventoryData(
    @SerialName("id") val id: String = "",
    @SerialName("mac") val mac: String = "",
    @SerialName("type") val type: Int = 0,
    @SerialName("ssid") val ssid: String = "",
)

// ---------------------------------------------------------------------------
// validateMac DTOs (Step 5b — WiFi connect pre-check)
// ---------------------------------------------------------------------------

/**
 * Network entry for the validateMac payload.
 * Each entry is one WiFi AP visible to the device.
 */
@Serializable
data class WifiNetworkEntry(
    @SerialName("ssid") val ssid: String,
    @SerialName("bssid") val bssid: String,
)

/**
 * Request body for the validateMac endpoint.
 *
 * Mirrors the Flutter `taskRepo.validateMac(payload)` call:
 *   networks   — current WiFi scan results (SSID + BSSID pairs)
 *   device_id  — ONT/router serial ID
 *   device_mac — router MAC from [InventoryData]
 *   protocol   — "pppoe" | "static" | "dhcp"
 *
 * TODO: Confirm exact endpoint path with the backend team.
 */
@Serializable
data class ValidateMacRequest(
    @SerialName("networks") val networks: List<WifiNetworkEntry>,
    @SerialName("device_id") val deviceId: String,
    @SerialName("device_mac") val deviceMac: String,
    @SerialName("protocol") val protocol: String,
)

/**
 * Response from the validateMac endpoint.
 * On success, [bssid] is the BSSID of the router's WiFi AP to connect to.
 */
@Serializable
data class ValidateMacResponse(
    @SerialName("status") val status: Int = 0,
    @SerialName("msg") val msg: String? = null,
    @SerialName("bssid") val bssid: String? = null,
)

// ---------------------------------------------------------------------------
// Service interface
// ---------------------------------------------------------------------------

interface InstallationApiService {

    /**
     * Uploads an installation document (selfie, Aadhaar front/back, device photos)
     * to S3 via the partner-service multipart endpoint.
     *
     * Parts:
     *   file            – the raw image bytes
     *   documentType    – one of InstallationDocumentType.*
     *   cxMobileNumber  – customer phone number (used as the S3 key prefix)
     */
    @Multipart
    @POST("api/files/installation/upload")
    suspend fun uploadDocument(
        @Part file: MultipartBody.Part,
        @Part("documentType") documentType: RequestBody,
        @Part("cxMobileNumber") cxMobileNumber: RequestBody,
    ): UploadDocumentResponse

    /**
     * Closes (completes) a single installation step on the task-service.
     *
     * TODO: Verify path with backend — currently mirroring the Flutter
     *       TaskService.postTaskClose() convention.
     */
    @POST("api/v1/tasks/{taskId}/steps/close")
    suspend fun closeStep(
        @Path("taskId") taskId: String,
        @Body request: CloseInstallationStepRequest,
    ): CloseInstallationStepResponse

    /**
     * Verifies the device serial ID against the inventory.
     * Returns an [InventoryData] (MAC + device type) on success.
     *
     * Error codes:
     *   CS005 — wrong device ID / defective device
     *   CS006 — device already in use by another task
     *   CS007 — service pickup ticket not yet generated
     *   CS008 — POD pending but marked as delivered
     *
     * TODO: Confirm endpoint path with backend.
     */
    @POST("api/v1/tasks/check-device/{deviceId}")
    suspend fun verifyDevice(
        @Path("deviceId") deviceId: String,
    ): VerifyDeviceResponse

    /**
     * Validates the router MAC against the visible WiFi networks and returns
     * the BSSID of the target AP to connect to.
     *
     * Called just before the WiFi-connect phase of [RouterConfigOrchestrator].
     *
     * TODO: Confirm endpoint path with backend.
     */
    @POST("api/v1/tasks/{taskId}/validate-mac")
    suspend fun validateMac(
        @Path("taskId") taskId: String,
        @Body request: ValidateMacRequest,
    ): ValidateMacResponse
}
