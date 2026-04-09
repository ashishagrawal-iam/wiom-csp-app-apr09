package com.wiom.csp.core.data.repository

import com.wiom.csp.core.model.netbox.AccentType
import com.wiom.csp.core.model.netbox.BucketColorType
import com.wiom.csp.core.model.netbox.CarryFeeData
import com.wiom.csp.core.model.netbox.InventoryBucket
import com.wiom.csp.core.model.netbox.InventoryData
import com.wiom.csp.core.model.netbox.NetBoxDevice
import com.wiom.csp.core.model.netbox.NetBoxHomeData
import com.wiom.csp.core.model.netbox.NetBoxOrder
import com.wiom.csp.core.model.netbox.OutcomeItem
import com.wiom.csp.core.model.netbox.TimelineEntry
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Mock implementation of NetBoxRepository.
 * Returns hardcoded data simulating server responses (Hindi strings = server-sent).
 * Will be replaced by RealNetBoxRepository when backend is ready.
 */
@Singleton
class MockNetBoxRepository @Inject constructor() : NetBoxRepository {

    override fun getNetBoxHome(): Flow<Result<NetBoxHomeData>> = flow {
        emit(Result.success(buildHomeData()))
    }

    override fun getCarryFeeDetail(): Flow<Result<CarryFeeData>> = flow {
        emit(Result.success(buildCarryFeeData()))
    }

    override fun getInventory(): Flow<Result<InventoryData>> = flow {
        emit(Result.success(buildInventoryData()))
    }

    override fun getDeviceDetail(deviceId: String): Flow<Result<NetBoxDevice>> = flow {
        val device = allDevices.find { it.id == deviceId }
            ?: actionableDevices.find { it.id == deviceId }
        if (device != null) {
            emit(Result.success(device))
        } else {
            emit(Result.failure(NoSuchElementException("Device $deviceId not found")))
        }
    }

    override fun getDeployedDevices(): Flow<Result<List<NetBoxDevice>>> = flow {
        emit(Result.success(deployedDevices.take(20)))
    }

    override suspend fun initiateReturn(deviceId: String): Result<Unit> = Result.success(Unit)

    override suspend fun submitConditionReport(deviceId: String, condition: String): Result<Unit> = Result.success(Unit)

    override suspend fun submitRequest(quantity: Int): Result<Unit> = Result.success(Unit)

    override suspend fun acceptReturn(deviceId: String): Result<Unit> = Result.success(Unit)

    override suspend fun confirmOrderReceipt(orderId: String): Result<Unit> = Result.success(Unit)

    // ── Mock data ──

    private val primaryFocusDevice = NetBoxDevice(
        id = "NB#201",
        stateLabelKey = "device.state.idle",
        stateRaw = "IDLE",
        isPrimaryFocus = true,
        dailyRate = "20",
        accumulated = "240",
        idleDays = 12,
        allowedActions = listOf("INITIATE_RETURN", "REPORT_CONDITION"),
        consequenceLabelKey = "device.consequence.carryFeeActive",
        consequenceParams = mapOf("rate" to "20"),
        accentType = AccentType.URGENT,
        outcomes = listOf(
            OutcomeItem("device.outcome.carryFee", mapOf("amt" to "240")),
        ),
        timeline = listOf(
            TimelineEntry("device.state.idle", dateParams = mapOf("date" to "28 Mar")),
            TimelineEntry("device.state.custodied", dateParams = mapOf("date" to "15 Mar")),
        ),
    )

    private val actionableDevices = listOf(
        primaryFocusDevice,
        NetBoxDevice(
            id = "NB#305",
            stateLabelKey = "device.state.idle",
            stateRaw = "IDLE",
            dailyRate = "20",
            accumulated = "100",
            idleDays = 5,
            allowedActions = listOf("INITIATE_RETURN", "REPORT_CONDITION"),
            consequenceLabelKey = "device.consequence.carryFeeActive",
            consequenceParams = mapOf("rate" to "20"),
            accentType = AccentType.URGENT,
        ),
        NetBoxDevice(
            id = "NB#410",
            stateLabelKey = "device.state.custodied",
            stateRaw = "CUSTODIED",
            dailyRate = "20",
            accumulated = "600",
            idleDays = 30,
            allowedActions = listOf("INITIATE_RETURN"),
            consequenceLabelKey = "device.consequence.carryFeeActive",
            consequenceParams = mapOf("rate" to "20"),
            accentType = AccentType.OVERDUE,
        ),
        NetBoxDevice(
            id = "NB#122",
            stateLabelKey = "device.state.retrievalPending",
            stateRaw = "RETRIEVAL_PENDING",
            consequenceLabelKey = "device.consequence.pendingResolution",
            consequenceParams = mapOf("days" to "3"),
            accentType = AccentType.NORMAL,
        ),
        NetBoxDevice(
            id = "NB#078",
            stateLabelKey = "device.state.damaged",
            stateRaw = "DAMAGED",
            consequenceLabelKey = "device.consequence.pendingResolution",
            consequenceParams = mapOf("days" to "7"),
            accentType = AccentType.OVERDUE,
            outcomes = listOf(
                OutcomeItem("device.outcome.damageClaim", mapOf("amt" to "1500")),
            ),
        ),
    )

    private val carryFeeDevices = listOf(
        NetBoxDevice(
            id = "NB#410",
            stateLabelKey = "device.state.custodied",
            stateRaw = "CUSTODIED",
            dailyRate = "20",
            accumulated = "600",
            idleDays = 30,
            allowedActions = listOf("INITIATE_RETURN"),
            accentType = AccentType.OVERDUE,
        ),
        primaryFocusDevice,
        NetBoxDevice(
            id = "NB#305",
            stateLabelKey = "device.state.idle",
            stateRaw = "IDLE",
            dailyRate = "20",
            accumulated = "100",
            idleDays = 5,
            allowedActions = listOf("INITIATE_RETURN", "REPORT_CONDITION"),
            accentType = AccentType.URGENT,
        ),
        NetBoxDevice(
            id = "NB#512",
            stateLabelKey = "device.state.idle",
            stateRaw = "IDLE",
            dailyRate = "15",
            accumulated = "450",
            idleDays = 30,
            capReached = true,
            allowedActions = listOf("INITIATE_RETURN"),
            accentType = AccentType.NORMAL,
        ),
    )

    private val deployedDevices = List(870) { index ->
        NetBoxDevice(
            id = "NB#${1000 + index}",
            stateLabelKey = "device.state.deployed",
            stateRaw = "DEPLOYED",
            customerName = "Customer ${index + 1}",
            accentType = AccentType.NORMAL,
        )
    }

    private val allDevices: List<NetBoxDevice> = actionableDevices + deployedDevices.take(10) + listOf(
        NetBoxDevice(
            id = "NB#900",
            stateLabelKey = "device.state.returned",
            stateRaw = "RETURNED",
            accentType = AccentType.NORMAL,
            outcomes = listOf(OutcomeItem("device.outcome.returnCredit", mapOf("amt" to "500"))),
        ),
        NetBoxDevice(
            id = "NB#901",
            stateLabelKey = "device.state.lost",
            stateRaw = "LOST",
            accentType = AccentType.OVERDUE,
            outcomes = listOf(OutcomeItem("device.outcome.lossRecovery", mapOf("amt" to "3000"))),
        ),
    )

    private val inventoryBuckets = listOf(
        InventoryBucket("inventory.bucket.deployed", 870, BucketColorType.POSITIVE, "DEPLOYED"),
        InventoryBucket("inventory.bucket.withMe", 45, BucketColorType.WARNING, "WITH_ME"),
        InventoryBucket("inventory.bucket.onOrder", 5, BucketColorType.INFO, "ON_ORDER"),
        InventoryBucket("inventory.bucket.returning", 12, BucketColorType.INFO, "RETURNING"),
        InventoryBucket("inventory.bucket.returned", 60, BucketColorType.SECONDARY, "RETURNED"),
        InventoryBucket("inventory.bucket.problem", 8, BucketColorType.NEGATIVE, "PROBLEM"),
    )

    private val activeOrder = NetBoxOrder(
        id = "ORD#501",
        stateLabelKey = "order.state.dispatched",
        stateRaw = "DISPATCHED",
        quantity = 5,
        date = "5 Apr 2026",
        bannerTextHi = "5 NetBox \u092D\u0947\u091C \u0926\u093F\u090F \u2014 \u092A\u0941\u0937\u094D\u091F\u093F \u0915\u0930\u0947\u0902",
    )

    // ── Data builders ──

    private fun buildHomeData() = NetBoxHomeData(
        totalDeviceCount = 1000,
        totalDailyCarryFee = "340",
        actionableCountTotal = 17,
        actionableDevices = actionableDevices,
        activeOrder = activeOrder,
        returnableCount = 3,
        deployedCount = 870,
        maxRequestCap = 50,
    )

    private fun buildCarryFeeData() = CarryFeeData(
        totalDailyRate = "340",
        deviceCount = 4,
        devices = carryFeeDevices,
    )

    private fun buildInventoryData() = InventoryData(
        buckets = inventoryBuckets,
        allDevices = allDevices,
    )
}
