package com.wiom.csp.feature.netbox.navigation

/** Internal navigation routes for the NetBox module (10 surfaces + debug). */
object NetBoxRoutes {
    const val HOME = "netbox_home"
    const val CARRY_FEE_DETAIL = "netbox_carry_fee_detail"
    const val INVENTORY = "netbox_inventory"
    const val DEVICE_DETAIL = "netbox_device_detail/{deviceId}"
    const val RETURN_FLOW = "netbox_return_flow/{deviceId}"
    const val BATCH_SELECT = "netbox_batch_select"
    const val CONDITION_REPORT = "netbox_condition_report/{deviceId}"
    const val REQUEST_NEW = "netbox_request_new"
    const val ACCEPT_RETURN = "netbox_accept_return"
    const val ORDER_DETAIL = "netbox_order_detail"
    const val DEBUG = "netbox_debug"

    fun deviceDetail(deviceId: String): String = "netbox_device_detail/$deviceId"
    fun returnFlow(deviceId: String): String = "netbox_return_flow/$deviceId"
    fun conditionReport(deviceId: String): String = "netbox_condition_report/$deviceId"
}
