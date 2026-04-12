package com.wiom.csp.core.data.repository

import com.wiom.csp.core.network.service.CloseInstallationStepRequest
import com.wiom.csp.core.network.service.InstallationApiService
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import timber.log.Timber
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

private const val STEP_MISMATCH_ERROR = "STEP_MISMATCH"

@Singleton
class RealInstallationRepository @Inject constructor(
    private val api: InstallationApiService,
) : InstallationRepository {

    /**
     * Reads the file from disk, builds a multipart request, and posts to the
     * upload endpoint. Returns the canonical S3 key on success.
     *
     * The upload is always fire-and-forget from the ViewModel; any failure here
     * is logged but does not block the UI. If the upload silently fails the
     * backend will reject the close-step call with a missing-document error.
     */
    override suspend fun uploadDocument(
        file: File,
        documentType: String,
        customerMobile: String,
    ): Result<String> = runCatching {
        val bytes = file.readBytes()
        val fileBody = bytes.toRequestBody("image/jpeg".toMediaTypeOrNull())
        val filePart = MultipartBody.Part.createFormData("file", file.name, fileBody)
        val typePart = documentType.toRequestBody("text/plain".toMediaTypeOrNull())
        val mobilePart = customerMobile.toRequestBody("text/plain".toMediaTypeOrNull())

        api.uploadDocument(filePart, typePart, mobilePart)
        val key = "$customerMobile/$documentType"
        Timber.d("Installation upload success: $key")
        key
    }.onFailure {
        Timber.e(it, "Installation upload failed: documentType=$documentType")
    }

    /**
     * Sends the close-step request.
     * Throws a descriptive exception for status != 0 so [Result.failure] carries
     * a human-readable reason the ViewModel can surface as a toast.
     */
    override suspend fun closeStep(
        taskId: String,
        stepType: String,
        extraData: Map<String, String>,
    ): Result<Unit> = runCatching {
        val response = api.closeStep(
            taskId = taskId,
            request = CloseInstallationStepRequest(type = stepType, extraData = extraData),
        )
        when {
            response.status == 0 -> {
                Timber.d("Installation closeStep success: taskId=$taskId stepType=$stepType")
            }
            response.errorCode == STEP_MISMATCH_ERROR -> {
                throw IllegalStateException(
                    "Step already completed or out of order (STEP_MISMATCH) — taskId=$taskId step=$stepType"
                )
            }
            else -> {
                throw IllegalStateException(
                    response.msg?.takeIf { it.isNotBlank() }
                        ?: "Step close failed (status=${response.status})"
                )
            }
        }
    }.onFailure {
        Timber.e(it, "Installation closeStep failed: taskId=$taskId stepType=$stepType")
    }
}
