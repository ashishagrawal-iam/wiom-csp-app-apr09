package com.wiom.csp.core.model.netbox

/**
 * NetBox domain models. All display-ready — server computes, app renders.
 * No business logic, no local computation of money or time values.
 */

data class NetBoxDevice(
    val id: String,
    val stateLabelKey: String,
    val stateRaw: String,
    val isPrimaryFocus: Boolean = false,
    val dailyRate: String? = null,
    val accumulated: String? = null,
    val idleDays: Int? = null,
    val capReached: Boolean = false,
    val allowedActions: List<String> = emptyList(),
    val consequenceLabelKey: String? = null,
    val consequenceParams: Map<String, Any> = emptyMap(),
    val outcomes: List<OutcomeItem> = emptyList(),
    val timeline: List<TimelineEntry> = emptyList(),
    val accentType: AccentType = AccentType.NORMAL,
    val customerName: String? = null,
)

data class OutcomeItem(
    val labelKey: String,
    val params: Map<String, Any>,
)

data class TimelineEntry(
    val stateLabelKey: String,
    val dateLabelKey: String = "device.stateChange.since",
    val dateParams: Map<String, Any>,
)

enum class AccentType { NORMAL, URGENT, OVERDUE }

data class NetBoxOrder(
    val id: String,
    val stateLabelKey: String,
    val stateRaw: String,
    val quantity: Int,
    val date: String,
    val bannerTextHi: String,
)

data class InventoryBucket(
    val labelKey: String,
    val count: Int,
    val colorType: BucketColorType,
    val filterKey: String,
)

enum class BucketColorType { POSITIVE, WARNING, INFO, SECONDARY, NEGATIVE }

// --- Repository response data classes ---

data class NetBoxHomeData(
    val totalDeviceCount: Int,
    val totalDailyCarryFee: String,
    val actionableCountTotal: Int,
    val actionableDevices: List<NetBoxDevice>,
    val activeOrder: NetBoxOrder?,
    val returnableCount: Int,
    val deployedCount: Int,
    val maxRequestCap: Int,
    val isOwner: Boolean = false,
)

data class CarryFeeData(
    val totalDailyRate: String,
    val deviceCount: Int,
    val devices: List<NetBoxDevice>,
)

data class InventoryData(
    val buckets: List<InventoryBucket>,
    val allDevices: List<NetBoxDevice>,
)
