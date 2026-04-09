package com.wiom.csp.feature.netbox.ui

/**
 * NetBox module data models. All display-ready — server computes, app renders.
 * No business logic, no local computation of money or time values.
 */

/** Device states — mapped from server strings to label keys via WiomLabels */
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

/** Order data for banner + detail */
data class NetBoxOrder(
    val id: String,
    val stateLabelKey: String,
    val stateRaw: String,
    val quantity: Int,
    val date: String,
    val bannerTextHi: String,
)

/** Inventory distribution bucket */
data class InventoryBucket(
    val labelKey: String,
    val count: Int,
    val colorType: BucketColorType,
    val filterKey: String,
)

enum class BucketColorType { POSITIVE, WARNING, INFO, SECONDARY, NEGATIVE }

/** Bottom sheet item */
data class SheetItem(
    val labelKey: String,
    val subtitleKey: String,
    val iconType: SheetIconType,
    val isPrimary: Boolean = false,
    val visible: Boolean = true,
    val targetRoute: String,
)

enum class SheetIconType { ACCEPT_RETURN, REQUEST_NEW, BATCH_SELECT, INVENTORY }
