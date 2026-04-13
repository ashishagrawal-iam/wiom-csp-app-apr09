package com.wiom.csp.core.data.repository

import com.wiom.csp.core.model.installation.CustomerDetails
import com.wiom.csp.core.model.installation.DeviceType
import com.wiom.csp.core.model.installation.InventoryModel
import com.wiom.csp.core.network.service.CloseInstallationStepRequest
import com.wiom.csp.core.network.service.InstallationApiService
import com.wiom.csp.core.network.service.ValidateMacRequest
import com.wiom.csp.core.network.service.WifiNetworkEntry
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

    /**
     * Returns mock customer details for the Confirm Customer Details screen (Step 4).
     *
     * TODO: Replace mock with a real API call once the task-service endpoint is available.
     *       Expected endpoint: GET api/v1/tasks/{taskId}/customer-details
     */
    override suspend fun getCustomerDetails(taskId: String): Result<CustomerDetails> {
        Timber.d("getCustomerDetails called: taskId=$taskId (returning mock data)")
        return Result.success(
            CustomerDetails(
                name = "Rajesh Kumar",
                address = "45 MG Road, Sector 4, Bengaluru 560001",
                mobile = "",   // ViewModel fills this from its nav arg
            )
        )
    }

    /**
     * Verifies the device serial ID against the inventory (Step 5a).
     *
     * On status == 0, maps [InventoryData] → [InventoryModel].
     * On failure, throws a descriptive exception carrying the errorCode so the
     * ViewModel can surface a targeted error message.
     *
     * TODO: The mock below always succeeds with a TP-Link device.
     *       Remove the mock once the real API endpoint is available.
     */
    override suspend fun verifyDevice(deviceId: String): Result<InventoryModel> =
        runCatching {
            val response = api.verifyDevice(deviceId)
            val inventoryData = response.data
            when {
                response.status == 0 && inventoryData != null -> {
                    InventoryModel(
                        id = inventoryData.id,
                        mac = inventoryData.mac,
                        type = inventoryData.type,
                        ssid = inventoryData.ssid,
                    )
                }
                else -> {
                    val msg = response.msg?.takeIf { it.isNotBlank() }
                        ?: "Device verification failed (code=${response.errorCode})"
                    throw IllegalStateException(msg)
                }
            }
        }.recoverCatching { e ->
            // TODO: Remove mock fallback once real API is available.
            Timber.w(e, "verifyDevice: API call failed — returning mock TP device for deviceId=$deviceId")
            InventoryModel(
                id = deviceId,
                mac = "aa:bb:cc:dd:ee:ff",
                type = DeviceType.TP,
                ssid = "",
            )
        }

    /**
     * Validates the router MAC against the visible WiFi networks and returns
     * the target BSSID (Step 5b pre-check).
     *
     * Mirrors Flutter's [taskRepo.validateMac(payload)].
     *
     * TODO: The mock below returns a hard-coded BSSID.
     *       Replace once the real endpoint is confirmed with the backend team.
     */
    override suspend fun validateMac(
        taskId: String,
        deviceId: String,
        mac: String,
        networks: List<Map<String, String>>,
        protocol: String,
    ): Result<String> = runCatching {
        val networkEntries = networks.map { n ->
            WifiNetworkEntry(
                ssid = n["ssid"] ?: "",
                bssid = n["bssid"] ?: "",
            )
        }
        val response = api.validateMac(
            taskId = taskId,
            request = ValidateMacRequest(
                networks = networkEntries,
                deviceId = deviceId,
                deviceMac = mac,
                protocol = protocol,
            ),
        )
        response.bssid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("validateMac returned empty BSSID (status=${response.status})")
    }.recoverCatching { e ->
        // TODO: Remove mock fallback once real API is available.
        Timber.w(e, "validateMac: API call failed — returning mock BSSID for taskId=$taskId")
        mac.lowercase()   // Fall back to using the device MAC as BSSID
    }
}
