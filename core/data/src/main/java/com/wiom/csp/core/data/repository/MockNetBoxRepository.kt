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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Mock implementation of NetBoxRepository.
 * Returns hardcoded data simulating server responses (Hindi strings = server-sent).
 * Will be replaced by RealNetBoxRepository when backend is ready.
 */
@Singleton
class MockNetBoxRepository @Inject constructor() : NetBoxRepository {

    private var debugConfig = NetBoxDebugConfig()
    // by lazy: data fields read by build*Data() are declared later in this file
    private val homeFlow by lazy { MutableStateFlow(buildHomeData()) }
    private val carryFeeFlow by lazy { MutableStateFlow(buildCarryFeeData()) }
    private val inventoryFlow by lazy { MutableStateFlow(buildInventoryData()) }

    override fun getNetBoxHome(): Flow<Result<NetBoxHomeData>> =
        homeFlow.map { Result.success(it) }

    override fun getCarryFeeDetail(): Flow<Result<CarryFeeData>> =
        carryFeeFlow.map { Result.success(it) }

    override fun getInventory(): Flow<Result<InventoryData>> =
        inventoryFlow.map { Result.success(it) }

    override fun getDeviceDetail(deviceId: String): Flow<Result<NetBoxDevice>> {
        val allDevicesLocal = allDevices + actionableDevices
        return MutableStateFlow(
            allDevicesLocal.find { it.id == deviceId }
                ?.let { Result.success(it) }
                ?: Result.failure(NoSuchElementException("Device $deviceId not found"))
        )
    }

    override fun getDeployedDevices(): Flow<Result<List<NetBoxDevice>>> =
        MutableStateFlow(Result.success(deployedDevices.take(20)))

    override suspend fun initiateReturn(deviceId: String): Result<Unit> = Result.success(Unit)

    override suspend fun submitConditionReport(deviceId: String, condition: String): Result<Unit> = Result.success(Unit)

    override suspend fun submitRequest(quantity: Int): Result<Unit> = Result.success(Unit)

    override suspend fun acceptReturn(deviceId: String): Result<Unit> = Result.success(Unit)

    override suspend fun confirmOrderReceipt(orderId: String): Result<Unit> = Result.success(Unit)

    // ── Debug panel support ──

    fun debugOverride(config: NetBoxDebugConfig) {
        debugConfig = config
        homeFlow.value = buildDebugHomeData(config)
        carryFeeFlow.value = buildDebugCarryFeeData(config)
        inventoryFlow.value = buildDebugInventoryData(config)
    }

    fun triggerEvent(event: NetBoxDebugEvent) {
        val current = homeFlow.value
        homeFlow.value = when (event) {
            is NetBoxDebugEvent.NewBoxAssigned -> current.copy(
                totalDeviceCount = current.totalDeviceCount + 1,
                actionableCountTotal = current.actionableCountTotal + 1,
            )
            is NetBoxDebugEvent.PickupOverdueAlert -> current.copy(
                actionableDevices = current.actionableDevices + NetBoxDevice(
                    id = "NB#OVD-${(100..999).random()}",
                    stateLabelKey = "device.state.retrievalPending",
                    stateRaw = "RETRIEVAL_PENDING",
                    consequenceLabelKey = "device.consequence.pickupOverdue",
                    accentType = AccentType.OVERDUE,
                ),
                actionableCountTotal = current.actionableCountTotal + 1,
            )
            is NetBoxDebugEvent.CarryFeeTick -> {
                val fee = current.totalDailyCarryFee.toIntOrNull() ?: 0
                current.copy(totalDailyCarryFee = "${fee + 20}")
            }
            is NetBoxDebugEvent.DamageReportSubmitted -> current.copy(
                actionableDevices = current.actionableDevices + NetBoxDevice(
                    id = "NB#DMG-${(100..999).random()}",
                    stateLabelKey = "device.state.damaged",
                    stateRaw = "DAMAGED",
                    consequenceLabelKey = "device.consequence.pendingResolution",
                    accentType = AccentType.OVERDUE,
                ),
            )
            is NetBoxDebugEvent.BoxReturnedSuccessfully -> {
                val devices = current.actionableDevices.toMutableList()
                if (devices.isNotEmpty()) devices.removeFirst()
                current.copy(
                    actionableDevices = devices,
                    actionableCountTotal = maxOf(0, current.actionableCountTotal - 1),
                    returnableCount = maxOf(0, current.returnableCount - 1),
                )
            }
        }
    }

    private fun buildDebugHomeData(config: NetBoxDebugConfig): NetBoxHomeData {
        val devices = buildDebugDevices(config)
        val feeAmount = config.carryFeeAmount.toIntOrNull() ?: 0
        return NetBoxHomeData(
            totalDeviceCount = config.inventoryCount + 870,
            totalDailyCarryFee = if (config.carryFeeState == "NONE") "0" else config.carryFeeAmount,
            actionableCountTotal = devices.size,
            actionableDevices = devices,
            activeOrder = null,
            returnableCount = when (config.pickupStatus) {
                "1_PENDING" -> 1
                "3_PENDING" -> 3
                "OVERDUE" -> 5
                else -> 0
            },
            deployedCount = 870,
            maxRequestCap = 50,
        )
    }

    private fun buildDebugCarryFeeData(config: NetBoxDebugConfig): CarryFeeData {
        val feeDevices = buildDebugDevices(config).filter { it.dailyRate != null }
        return CarryFeeData(
            totalDailyRate = if (config.carryFeeState == "NONE") "0" else config.carryFeeAmount,
            deviceCount = feeDevices.size,
            devices = feeDevices,
        )
    }

    private fun buildDebugInventoryData(config: NetBoxDebugConfig): InventoryData {
        return InventoryData(
            buckets = inventoryBuckets,
            allDevices = buildDebugDevices(config) + deployedDevices.take(5),
        )
    }

    private fun buildDebugDevices(config: NetBoxDebugConfig): List<NetBoxDevice> {
        val count = config.inventoryCount
        if (count == 0) return emptyList()
        return (1..count).map { i ->
            val (state, stateLabel, accent) = when (config.inventoryStateMix) {
                "SOME_DAMAGED" -> if (i % 3 == 0) Triple("DAMAGED", "device.state.damaged", AccentType.OVERDUE)
                    else Triple("IDLE", "device.state.idle", AccentType.URGENT)
                "ALL_DAMAGED" -> Triple("DAMAGED", "device.state.damaged", AccentType.OVERDUE)
                "MIXED_AGES" -> when (i % 4) {
                    0 -> Triple("CUSTODIED", "device.state.custodied", AccentType.OVERDUE)
                    1 -> Triple("IDLE", "device.state.idle", AccentType.URGENT)
                    2 -> Triple("RETRIEVAL_PENDING", "device.state.retrievalPending", AccentType.NORMAL)
                    else -> Triple("IDLE", "device.state.idle", AccentType.NORMAL)
                }
                else -> Triple("IDLE", "device.state.idle", AccentType.NORMAL) // ALL_GOOD
            }

            val idleDays = when (config.boxAgeDistribution) {
                "NEW" -> (0..7).random()
                "RECENT" -> (8..30).random()
                "AGED" -> (31..90).random()
                "OLD" -> (91..180).random()
                "EXPIRED" -> (181..365).random()
                else -> (1..30).random()
            }

            val dailyRate = when (config.carryFeeState) {
                "NONE" -> null
                else -> "20"
            }

            val actions = when (config.returnEligibility) {
                "ELIGIBLE" -> listOf("INITIATE_RETURN", "REPORT_CONDITION")
                "BLOCKED_DAMAGE" -> listOf("REPORT_CONDITION")
                else -> emptyList()
            }

            NetBoxDevice(
                id = "NB#D$i",
                stateLabelKey = stateLabel,
                stateRaw = state,
                dailyRate = dailyRate,
                accumulated = dailyRate?.let { "${it.toInt() * idleDays}" },
                idleDays = idleDays,
                allowedActions = actions,
                accentType = accent,
                consequenceLabelKey = when (config.carryFeeState) {
                    "OVERDUE" -> "device.consequence.carryFeeOverdue"
                    "WRITTEN_OFF" -> "device.consequence.writtenOff"
                    "NONE" -> null
                    else -> "device.consequence.carryFeeActive"
                },
            )
        }
    }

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
