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
}
