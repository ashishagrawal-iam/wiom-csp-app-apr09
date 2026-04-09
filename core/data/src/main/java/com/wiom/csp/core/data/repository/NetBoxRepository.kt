package com.wiom.csp.core.data.repository

import com.wiom.csp.core.model.netbox.CarryFeeData
import com.wiom.csp.core.model.netbox.InventoryData
import com.wiom.csp.core.model.netbox.NetBoxDevice
import com.wiom.csp.core.model.netbox.NetBoxHomeData
import kotlinx.coroutines.flow.Flow

/**
 * NetBox repository interface — defines all data operations for the NetBox module.
 * MockNetBoxRepository provides hardcoded data now.
 * RealNetBoxRepository will call actual endpoints later — ViewModel and UI stay unchanged.
 */
interface NetBoxRepository {
    fun getNetBoxHome(): Flow<Result<NetBoxHomeData>>
    fun getCarryFeeDetail(): Flow<Result<CarryFeeData>>
    fun getInventory(): Flow<Result<InventoryData>>
    fun getDeviceDetail(deviceId: String): Flow<Result<NetBoxDevice>>
    fun getDeployedDevices(): Flow<Result<List<NetBoxDevice>>>
    suspend fun initiateReturn(deviceId: String): Result<Unit>
    suspend fun submitConditionReport(deviceId: String, condition: String): Result<Unit>
    suspend fun submitRequest(quantity: Int): Result<Unit>
    suspend fun acceptReturn(deviceId: String): Result<Unit>
    suspend fun confirmOrderReceipt(orderId: String): Result<Unit>
}
