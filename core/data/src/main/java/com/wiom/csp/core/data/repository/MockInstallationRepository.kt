package com.wiom.csp.core.data.repository

import com.wiom.csp.core.model.installation.CustomerDetails
import com.wiom.csp.core.model.installation.DeviceType
import com.wiom.csp.core.model.installation.InventoryModel
import timber.log.Timber
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Mock implementation of [InstallationRepository] used in the `mock` product flavor.
 *
 * Every method returns an instant [Result.success] without making any network calls.
 * This lets the full installation flow complete end-to-end without a real device,
 * real backend, or real WiFi connection — used for demo, QA, and development.
 */
@Singleton
class MockInstallationRepository @Inject constructor() : InstallationRepository {

    override suspend fun uploadDocument(
        file: File,
        documentType: String,
        customerMobile: String,
    ): Result<String> {
        val key = "$customerMobile/$documentType"
        Timber.d("[Mock] uploadDocument: returning key=$key")
        return Result.success(key)
    }

    override suspend fun closeStep(
        taskId: String,
        stepType: String,
        extraData: Map<String, String>,
    ): Result<Unit> {
        Timber.d("[Mock] closeStep: taskId=$taskId stepType=$stepType")
        return Result.success(Unit)
    }

    override suspend fun getCustomerDetails(taskId: String): Result<CustomerDetails> {
        Timber.d("[Mock] getCustomerDetails: taskId=$taskId")
        return Result.success(
            CustomerDetails(
                name = "Rajesh Kumar",
                address = "45 MG Road, Sector 4, Bengaluru 560001",
                mobile = "",   // ViewModel fills this from its nav arg
            )
        )
    }

    override suspend fun verifyDevice(deviceId: String): Result<InventoryModel> {
        val id = deviceId.ifBlank { "MOCK_DEVICE_001" }
        Timber.d("[Mock] verifyDevice: deviceId=$id")
        return Result.success(
            InventoryModel(
                id = id,
                mac = "aa:bb:cc:dd:ee:ff",
                type = DeviceType.TP,
                ssid = "",
            )
        )
    }

    override suspend fun validateMac(
        taskId: String,
        deviceId: String,
        mac: String,
        networks: List<Map<String, String>>,
        protocol: String,
    ): Result<String> {
        val bssid = mac.lowercase().ifBlank { "aa:bb:cc:dd:ee:ff" }
        Timber.d("[Mock] validateMac: returning bssid=$bssid")
        return Result.success(bssid)
    }
}
