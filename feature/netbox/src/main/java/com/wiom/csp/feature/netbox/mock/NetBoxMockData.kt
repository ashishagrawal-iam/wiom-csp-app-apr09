package com.wiom.csp.feature.netbox.mock

import com.wiom.csp.feature.netbox.ui.AccentType
import com.wiom.csp.feature.netbox.ui.BucketColorType
import com.wiom.csp.feature.netbox.ui.InventoryBucket
import com.wiom.csp.feature.netbox.ui.NetBoxDevice
import com.wiom.csp.feature.netbox.ui.NetBoxOrder
import com.wiom.csp.feature.netbox.ui.OutcomeItem
import com.wiom.csp.feature.netbox.ui.TimelineEntry

/**
 * Mock data for all 10 NetBox surfaces. Replaced by repository in production.
 * Server computes all values — app renders.
 */
object NetBoxMockData {

    val primaryFocusDevice = NetBoxDevice(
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

    val actionableDevices = listOf(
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

    val carryFeeDevices = listOf(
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

    val deployedDevices = List(870) { index ->
        NetBoxDevice(
            id = "NB#${1000 + index}",
            stateLabelKey = "device.state.deployed",
            stateRaw = "DEPLOYED",
            customerName = "Customer ${index + 1}",
            accentType = AccentType.NORMAL,
        )
    }

    val allDevices: List<NetBoxDevice> = actionableDevices + deployedDevices.take(10) + listOf(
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

    val inventoryBuckets = listOf(
        InventoryBucket("inventory.bucket.deployed", 870, BucketColorType.POSITIVE, "DEPLOYED"),
        InventoryBucket("inventory.bucket.withMe", 45, BucketColorType.WARNING, "WITH_ME"),
        InventoryBucket("inventory.bucket.onOrder", 5, BucketColorType.INFO, "ON_ORDER"),
        InventoryBucket("inventory.bucket.returning", 12, BucketColorType.INFO, "RETURNING"),
        InventoryBucket("inventory.bucket.returned", 60, BucketColorType.SECONDARY, "RETURNED"),
        InventoryBucket("inventory.bucket.problem", 8, BucketColorType.NEGATIVE, "PROBLEM"),
    )

    val activeOrder = NetBoxOrder(
        id = "ORD#501",
        stateLabelKey = "order.state.dispatched",
        stateRaw = "DISPATCHED",
        quantity = 5,
        date = "5 Apr 2026",
        bannerTextHi = "5 NetBox भेज दिए — पुष्टि करें",
    )

    const val TOTAL_DEVICE_COUNT = 1000
    const val TOTAL_DAILY_CARRY_FEE = "340"
    const val ACTIONABLE_COUNT_TOTAL = 17
    const val CARRY_FEE_DEVICE_COUNT = 4
    const val RETURNABLE_COUNT = 3
    const val DEPLOYED_COUNT = 870
    const val MAX_REQUEST_CAP = 50
}
