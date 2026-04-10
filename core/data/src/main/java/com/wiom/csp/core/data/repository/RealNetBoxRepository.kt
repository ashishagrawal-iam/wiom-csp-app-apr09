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
import com.wiom.csp.core.network.service.AcceptReturnRequest
import com.wiom.csp.core.network.service.BucketDto
import com.wiom.csp.core.network.service.ConfirmReceiptRequest
import com.wiom.csp.core.network.service.InitiateReturnRequest
import com.wiom.csp.core.network.service.NetBoxApiService
import com.wiom.csp.core.network.service.NetBoxDeviceDto
import com.wiom.csp.core.network.service.OutcomeDto
import com.wiom.csp.core.network.service.ReportConditionRequest
import com.wiom.csp.core.network.service.RequestDevicesRequest
import com.wiom.csp.core.network.service.TimelineDto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import timber.log.Timber
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RealNetBoxRepository @Inject constructor(
    private val api: NetBoxApiService,
) : NetBoxRepository {

    override fun getNetBoxHome(): Flow<Result<NetBoxHomeData>> = flow {
        emit(runCatching {
            val r = api.getHome()
            NetBoxHomeData(
                totalDeviceCount = r.summary.totalDeviceCount,
                totalDailyCarryFee = r.summary.totalDailyCarryFeeDisplay ?: "0",
                actionableCountTotal = r.actionWindow.actionableCountTotal,
                actionableDevices = r.actionWindow.devices.mapNotNull { it.toDomain() },
                activeOrder = r.orderBanner?.takeIf { it.visible }?.let { banner ->
                    NetBoxOrder(
                        id = banner.requestId ?: "",
                        stateLabelKey = orderStateLabelKey(banner.orderState ?: ""),
                        stateRaw = banner.orderState ?: "",
                        quantity = banner.quantity ?: 0,
                        date = "",
                        bannerTextHi = "",
                    )
                },
                returnableCount = r.eligibility.returnableCount,
                deployedCount = r.eligibility.deployedCount,
                maxRequestCap = 50,
                isOwner = r.eligibility.isOwner,
            )
        }.onFailure { Timber.e(it, "getNetBoxHome failed") })
    }

    override fun getCarryFeeDetail(): Flow<Result<CarryFeeData>> = flow {
        emit(runCatching {
            val r = api.getCarryFeeDetail()
            CarryFeeData(
                totalDailyRate = r.costHeader.totalDailyCarryFeeDisplay ?: "0",
                deviceCount = r.costHeader.carryFeeDeviceCount,
                devices = r.devices.mapNotNull { it.toDomain() },
            )
        }.onFailure { Timber.e(it, "getCarryFeeDetail failed") })
    }

    override fun getInventory(): Flow<Result<InventoryData>> = flow {
        emit(runCatching {
            val r = api.getInventory(limit = 100)
            InventoryData(
                buckets = r.distribution.map { it.toDomain() },
                allDevices = r.devices.items.mapNotNull { it.toDomain() },
            )
        }.onFailure { Timber.e(it, "getInventory failed") })
    }

    override fun getDeviceDetail(deviceId: String): Flow<Result<NetBoxDevice>> = flow {
        emit(runCatching {
            val r = api.getDeviceDetail(deviceId)
            NetBoxDevice(
                id = r.device.netboxId,
                stateLabelKey = stateLabelKey(r.device.state),
                stateRaw = r.device.state,
                idleDays = r.device.idleDays,
                dailyRate = r.cost?.dailyCarryFeeDisplay,
                accumulated = r.cost?.accumulatedCarryFeeDisplay,
                capReached = r.cost?.capReached ?: false,
                allowedActions = r.allowedActions,
                outcomes = r.outcomes.map { it.toDomain() },
                timeline = r.timeline.map { it.toDomain() },
                customerName = r.device.customerName,
            )
        }.onFailure { Timber.e(it, "getDeviceDetail($deviceId) failed") })
    }

    override fun getDeployedDevices(): Flow<Result<List<NetBoxDevice>>> = flow {
        emit(runCatching {
            val r = api.getInventory(bucket = "DEPLOYED", limit = 100)
            r.devices.items.mapNotNull { it.toDomain() }
        }.onFailure { Timber.e(it, "getDeployedDevices failed") })
    }

    override suspend fun initiateReturn(deviceId: String): Result<Unit> = runCatching {
        api.initiateReturn(
            InitiateReturnRequest(
                netboxId = deviceId,
                idempotencyToken = UUID.randomUUID().toString(),
            )
        )
        Unit
    }.onFailure { Timber.e(it, "initiateReturn($deviceId) failed") }

    override suspend fun submitConditionReport(deviceId: String, condition: String): Result<Unit> = runCatching {
        api.reportCondition(
            ReportConditionRequest(
                netboxId = deviceId,
                condition = condition,
                idempotencyToken = UUID.randomUUID().toString(),
            )
        )
        Unit
    }.onFailure { Timber.e(it, "submitConditionReport($deviceId) failed") }

    override suspend fun submitRequest(quantity: Int): Result<Unit> = runCatching {
        api.requestDevices(
            RequestDevicesRequest(
                quantity = quantity,
                idempotencyToken = UUID.randomUUID().toString(),
            )
        )
        Unit
    }.onFailure { Timber.e(it, "submitRequest($quantity) failed") }

    override suspend fun acceptReturn(deviceId: String): Result<Unit> = runCatching {
        api.acceptCustomerReturn(
            AcceptReturnRequest(
                netboxId = deviceId,
                idempotencyToken = UUID.randomUUID().toString(),
            )
        )
        Unit
    }.onFailure { Timber.e(it, "acceptReturn($deviceId) failed") }

    // netboxIds are empty until the device-scan flow is implemented (TODO: NetBox Scan libs)
    override suspend fun confirmOrderReceipt(orderId: String): Result<Unit> = runCatching {
        api.confirmReceipt(
            ConfirmReceiptRequest(
                requestId = orderId,
                netboxIds = emptyList(),
                idempotencyToken = UUID.randomUUID().toString(),
            )
        )
        Unit
    }.onFailure { Timber.e(it, "confirmOrderReceipt($orderId) failed") }

    // ── DTO → Domain mappers ──────────────────────────────────────────────────

    // Returns null for devices where server sent null netbox_id (incomplete records — skip them)
    private fun NetBoxDeviceDto.toDomain(): NetBoxDevice? {
        val id = netboxId ?: return null
        return NetBoxDevice(
            id = id,
            stateLabelKey = stateLabelKey(state),
            stateRaw = state,
            isPrimaryFocus = isPrimaryFocus,
            dailyRate = dailyCarryFeeDisplay,
            accumulated = accumulatedCarryFeeDisplay,
            idleDays = idleDays,
            capReached = carryFeeCapped,
            allowedActions = allowedActions,
            consequenceLabelKey = consequence?.let { consequenceLabelKey(it.type) },
            consequenceParams = consequence?.params ?: emptyMap(),
            outcomes = outcomes.map { it.toDomain() },
            accentType = accentTypeFromString(accentType),
            customerName = customerName,
        )
    }

    private fun OutcomeDto.toDomain(): OutcomeItem = OutcomeItem(
        labelKey = outcomeLabelKey(type),
        params = buildMap {
            amountDisplay?.let { put("amt", it) }
        },
    )

    private fun TimelineDto.toDomain(): TimelineEntry = TimelineEntry(
        stateLabelKey = stateLabelKey(state),
        dateParams = mapOf("date" to timestamp),
    )

    private fun BucketDto.toDomain(): InventoryBucket = InventoryBucket(
        labelKey = bucketLabelKey(key),
        count = count,
        colorType = bucketColorType(key),
        filterKey = key,
    )

    // ── String → enum / label key mappers ────────────────────────────────────

    private fun stateLabelKey(state: String): String = when (state) {
        "IDLE" -> "device.state.idle"
        "CUSTODIED" -> "device.state.custodied"
        "RETRIEVAL_PENDING" -> "device.state.retrievalPending"
        "DAMAGED" -> "device.state.damaged"
        "DEPLOYED" -> "device.state.deployed"
        "RETURNED" -> "device.state.returned"
        "LOST" -> "device.state.lost"
        "WRITTEN_OFF" -> "device.state.writtenOff"
        "REQUESTED" -> "device.state.requested"
        "APPROVED" -> "device.state.approved"
        "DISPATCHED" -> "device.state.dispatched"
        else -> "device.state.unknown"
    }

    private fun orderStateLabelKey(state: String): String = when (state) {
        "REQUESTED" -> "order.state.requested"
        "APPROVED" -> "order.state.approved"
        "DISPATCHED" -> "order.state.dispatched"
        "COMPLETED" -> "order.state.completed"
        "REJECTED" -> "order.state.rejected"
        else -> "order.state.unknown"
    }

    private fun accentTypeFromString(raw: String?): AccentType = when (raw) {
        "URGENT" -> AccentType.URGENT
        "OVERDUE" -> AccentType.OVERDUE
        else -> AccentType.NORMAL
    }

    private fun consequenceLabelKey(type: String): String = when (type) {
        "CARRY_FEE_ACTIVE" -> "device.consequence.carryFeeActive"
        "PENDING_RESOLUTION" -> "device.consequence.pendingResolution"
        else -> "device.consequence.${snakeToCamel(type)}"
    }

    private fun outcomeLabelKey(type: String): String = when (type) {
        "CARRY_FEE" -> "device.outcome.carryFee"
        "DAMAGE_CLAIM" -> "device.outcome.damageClaim"
        "RETURN_CREDIT" -> "device.outcome.returnCredit"
        "LOSS_RECOVERY" -> "device.outcome.lossRecovery"
        else -> "device.outcome.${snakeToCamel(type)}"
    }

    private fun bucketLabelKey(key: String): String = when (key) {
        "DEPLOYED" -> "inventory.bucket.deployed"
        "WITH_ME" -> "inventory.bucket.withMe"
        "ON_ORDER" -> "inventory.bucket.onOrder"
        "RETURNING" -> "inventory.bucket.returning"
        "RETURNED" -> "inventory.bucket.returned"
        "PROBLEM" -> "inventory.bucket.problem"
        else -> "inventory.bucket.${snakeToCamel(key)}"
    }

    private fun bucketColorType(key: String): BucketColorType = when (key) {
        "DEPLOYED" -> BucketColorType.POSITIVE
        "WITH_ME" -> BucketColorType.WARNING
        "ON_ORDER", "RETURNING" -> BucketColorType.INFO
        "RETURNED" -> BucketColorType.SECONDARY
        "PROBLEM" -> BucketColorType.NEGATIVE
        else -> BucketColorType.INFO
    }

    private fun snakeToCamel(snake: String): String =
        snake.lowercase().replace(Regex("_([a-z])")) { it.groupValues[1].uppercase() }
}
