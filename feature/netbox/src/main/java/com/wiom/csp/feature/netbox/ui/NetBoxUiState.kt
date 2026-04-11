package com.wiom.csp.feature.netbox.ui

import com.wiom.csp.core.model.netbox.InventoryBucket
import com.wiom.csp.core.model.netbox.NetBoxDevice
import com.wiom.csp.core.model.netbox.NetBoxOrder

/**
 * UI state for all NetBox surfaces. Sealed hierarchy for Loading/Error/Success.
 */
sealed interface NetBoxHomeUiState {
    data object Loading : NetBoxHomeUiState
    data class Error(val message: String) : NetBoxHomeUiState
    data class Success(
        val totalDeviceCount: Int,
        val totalDailyCarryFee: String,
        val actionableCountTotal: Int,
        val actionableDevices: List<NetBoxDevice>,
        val activeOrder: NetBoxOrder? = null,
        val returnableCount: Int = 0,
        val deployedCount: Int = 0,
        val hasActiveOrder: Boolean = false,
        val isOwner: Boolean = true,
        val showBottomSheet: Boolean = false,
        val toastMessage: String? = null,
        val isRefreshing: Boolean = false,
    ) : NetBoxHomeUiState
}

sealed interface CarryFeeDetailUiState {
    data object Loading : CarryFeeDetailUiState
    data class Success(
        val totalDailyRate: String,
        val deviceCount: Int,
        val devices: List<NetBoxDevice>,
    ) : CarryFeeDetailUiState
}

sealed interface InventoryUiState {
    data object Loading : InventoryUiState
    data class Success(
        val buckets: List<InventoryBucket>,
        val allDevices: List<NetBoxDevice>,
        val filteredDevices: List<NetBoxDevice>,
        val activeFilter: String? = null,
        val searchQuery: String = "",
    ) : InventoryUiState
}

sealed interface DeviceDetailUiState {
    data object Loading : DeviceDetailUiState
    data class Success(
        val device: NetBoxDevice,
    ) : DeviceDetailUiState
    data class Error(val messageLabelKey: String) : DeviceDetailUiState
}

/** Shared action flow result state */
sealed interface ActionResultState {
    data object Idle : ActionResultState
    data object InProgress : ActionResultState
    data class Success(val messageLabelKey: String) : ActionResultState
    data class Failure(val messageLabelKey: String) : ActionResultState
}

/** Batch selection state */
data class BatchSelectionState(
    val availableDevices: List<NetBoxDevice> = emptyList(),
    val selectedIds: Set<String> = emptySet(),
    val actionResult: ActionResultState = ActionResultState.Idle,
)

/** Condition report state */
data class ConditionReportState(
    val device: NetBoxDevice? = null,
    val selectedCondition: String? = null,
    val actionResult: ActionResultState = ActionResultState.Idle,
)

/** Request new state */
data class RequestNewState(
    val maxCap: Int = 10,
    val currentCount: Int = 0,
    val requestedQuantity: Int = 1,
    val actionResult: ActionResultState = ActionResultState.Idle,
)

/** Accept customer return state */
data class AcceptReturnState(
    val deployedDevices: List<NetBoxDevice> = emptyList(),
    val selectedDeviceId: String? = null,
    val actionResult: ActionResultState = ActionResultState.Idle,
)

/** Order detail state */
data class OrderDetailState(
    val order: NetBoxOrder? = null,
    val actionResult: ActionResultState = ActionResultState.Idle,
)
