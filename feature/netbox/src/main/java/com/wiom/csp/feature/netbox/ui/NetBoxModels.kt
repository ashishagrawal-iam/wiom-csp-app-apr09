package com.wiom.csp.feature.netbox.ui

/**
 * NetBox UI-only models. These are used exclusively by the NetBox feature UI
 * and are not needed by the repository layer.
 *
 * Domain models (NetBoxDevice, NetBoxOrder, InventoryBucket, etc.) live in
 * core/model/netbox/NetBoxModels.kt for repository access.
 */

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
