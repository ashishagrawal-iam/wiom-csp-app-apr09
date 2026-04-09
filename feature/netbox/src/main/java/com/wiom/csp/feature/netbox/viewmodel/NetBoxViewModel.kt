package com.wiom.csp.feature.netbox.viewmodel

import androidx.lifecycle.ViewModel
import com.wiom.csp.feature.netbox.mock.NetBoxMockData
import com.wiom.csp.feature.netbox.ui.AcceptReturnState
import com.wiom.csp.feature.netbox.ui.ActionResultState
import com.wiom.csp.feature.netbox.ui.BatchSelectionState
import com.wiom.csp.feature.netbox.ui.CarryFeeDetailUiState
import com.wiom.csp.feature.netbox.ui.ConditionReportState
import com.wiom.csp.feature.netbox.ui.DeviceDetailUiState
import com.wiom.csp.feature.netbox.ui.InventoryUiState
import com.wiom.csp.feature.netbox.ui.NetBoxDevice
import com.wiom.csp.feature.netbox.ui.NetBoxHomeUiState
import com.wiom.csp.feature.netbox.ui.OrderDetailState
import com.wiom.csp.feature.netbox.ui.RequestNewState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

/**
 * NetBox module ViewModel. Manages state for all 10 surfaces.
 * No business logic — server sends states, app renders.
 * Mock data for Phase 4; replaced by repository in production.
 */
@HiltViewModel
class NetBoxViewModel @Inject constructor() : ViewModel() {

    // Surface 1: NetBox Home (Action Window)
    private val _homeState = MutableStateFlow<NetBoxHomeUiState>(NetBoxHomeUiState.Loading)
    val homeState: StateFlow<NetBoxHomeUiState> = _homeState.asStateFlow()

    // Surface 1c: Carry Fee Detail
    private val _carryFeeState = MutableStateFlow<CarryFeeDetailUiState>(CarryFeeDetailUiState.Loading)
    val carryFeeState: StateFlow<CarryFeeDetailUiState> = _carryFeeState.asStateFlow()

    // Surface 1b: Inventory View
    private val _inventoryState = MutableStateFlow<InventoryUiState>(InventoryUiState.Loading)
    val inventoryState: StateFlow<InventoryUiState> = _inventoryState.asStateFlow()

    // Surface 2: Device Detail
    private val _deviceDetailState = MutableStateFlow<DeviceDetailUiState>(DeviceDetailUiState.Loading)
    val deviceDetailState: StateFlow<DeviceDetailUiState> = _deviceDetailState.asStateFlow()

    // Surface 3: Return Flow
    private val _returnState = MutableStateFlow<ActionResultState>(ActionResultState.Idle)
    val returnState: StateFlow<ActionResultState> = _returnState.asStateFlow()

    // Surface 4: Batch Selection
    private val _batchState = MutableStateFlow(BatchSelectionState())
    val batchState: StateFlow<BatchSelectionState> = _batchState.asStateFlow()

    // Surface 5: Condition Report
    private val _conditionState = MutableStateFlow(ConditionReportState())
    val conditionState: StateFlow<ConditionReportState> = _conditionState.asStateFlow()

    // Surface 6: Request New
    private val _requestState = MutableStateFlow(RequestNewState())
    val requestState: StateFlow<RequestNewState> = _requestState.asStateFlow()

    // Surface 7: Accept Customer Return
    private val _acceptReturnState = MutableStateFlow(AcceptReturnState())
    val acceptReturnState: StateFlow<AcceptReturnState> = _acceptReturnState.asStateFlow()

    // Surface 8: Order Detail
    private val _orderDetailState = MutableStateFlow(OrderDetailState())
    val orderDetailState: StateFlow<OrderDetailState> = _orderDetailState.asStateFlow()

    init {
        loadMockData()
    }

    private fun loadMockData() {
        _homeState.value = NetBoxHomeUiState.Success(
            totalDeviceCount = NetBoxMockData.TOTAL_DEVICE_COUNT,
            totalDailyCarryFee = NetBoxMockData.TOTAL_DAILY_CARRY_FEE,
            actionableCountTotal = NetBoxMockData.ACTIONABLE_COUNT_TOTAL,
            actionableDevices = NetBoxMockData.actionableDevices,
            activeOrder = NetBoxMockData.activeOrder,
            returnableCount = NetBoxMockData.RETURNABLE_COUNT,
            deployedCount = NetBoxMockData.DEPLOYED_COUNT,
            hasActiveOrder = true,
            isOwner = true,
        )

        _carryFeeState.value = CarryFeeDetailUiState.Success(
            totalDailyRate = NetBoxMockData.TOTAL_DAILY_CARRY_FEE,
            deviceCount = NetBoxMockData.CARRY_FEE_DEVICE_COUNT,
            devices = NetBoxMockData.carryFeeDevices,
        )

        val allDevs = NetBoxMockData.allDevices
        _inventoryState.value = InventoryUiState.Success(
            buckets = NetBoxMockData.inventoryBuckets,
            allDevices = allDevs,
            filteredDevices = allDevs,
        )

        _batchState.value = BatchSelectionState(
            availableDevices = NetBoxMockData.actionableDevices.filter {
                "INITIATE_RETURN" in it.allowedActions
            },
        )

        _acceptReturnState.value = AcceptReturnState(
            deployedDevices = NetBoxMockData.deployedDevices.take(20),
        )

        _requestState.value = RequestNewState(
            maxCap = NetBoxMockData.MAX_REQUEST_CAP,
            currentCount = NetBoxMockData.TOTAL_DEVICE_COUNT,
        )

        _orderDetailState.value = OrderDetailState(
            order = NetBoxMockData.activeOrder,
        )
    }

    // --- Actions ---

    fun toggleBottomSheet() {
        updateHomeSuccess { it.copy(showBottomSheet = !it.showBottomSheet) }
    }

    fun dismissBottomSheet() {
        updateHomeSuccess { it.copy(showBottomSheet = false) }
    }

    fun loadDeviceDetail(deviceId: String) {
        val device = NetBoxMockData.allDevices.find { it.id == deviceId }
            ?: NetBoxMockData.actionableDevices.find { it.id == deviceId }
        if (device != null) {
            _deviceDetailState.value = DeviceDetailUiState.Success(device)
        }
    }

    fun loadConditionReport(deviceId: String) {
        val device = NetBoxMockData.allDevices.find { it.id == deviceId }
            ?: NetBoxMockData.actionableDevices.find { it.id == deviceId }
        _conditionState.value = ConditionReportState(device = device)
    }

    // Return flow
    fun initiateReturn(deviceId: String) {
        _returnState.value = ActionResultState.InProgress
        // Mock: simulate success
        _returnState.value = ActionResultState.Success("return.result.success")
    }

    fun resetReturnState() {
        _returnState.value = ActionResultState.Idle
    }

    // Batch selection
    fun toggleBatchSelection(deviceId: String) {
        _batchState.update { current ->
            val newSelected = if (deviceId in current.selectedIds) {
                current.selectedIds - deviceId
            } else {
                current.selectedIds + deviceId
            }
            current.copy(selectedIds = newSelected)
        }
    }

    fun executeBatchReturn() {
        _batchState.update { it.copy(actionResult = ActionResultState.InProgress) }
        val count = _batchState.value.selectedIds.size
        _batchState.update {
            it.copy(actionResult = ActionResultState.Success("return.batch.success"))
        }
    }

    fun resetBatchState() {
        _batchState.update { it.copy(selectedIds = emptySet(), actionResult = ActionResultState.Idle) }
    }

    // Condition report
    fun selectCondition(condition: String) {
        _conditionState.update { it.copy(selectedCondition = condition) }
    }

    fun submitConditionReport() {
        _conditionState.update { it.copy(actionResult = ActionResultState.InProgress) }
        _conditionState.update { it.copy(actionResult = ActionResultState.Success("condition.result.success")) }
    }

    fun resetConditionState() {
        _conditionState.update { it.copy(selectedCondition = null, actionResult = ActionResultState.Idle) }
    }

    // Request new
    fun updateRequestQuantity(qty: Int) {
        _requestState.update { it.copy(requestedQuantity = qty) }
    }

    fun submitRequest() {
        _requestState.update { it.copy(actionResult = ActionResultState.InProgress) }
        _requestState.update { it.copy(actionResult = ActionResultState.Success("request.result.approved")) }
    }

    fun resetRequestState() {
        _requestState.update { it.copy(requestedQuantity = 1, actionResult = ActionResultState.Idle) }
    }

    // Accept return
    fun selectReturnDevice(deviceId: String) {
        _acceptReturnState.update { it.copy(selectedDeviceId = deviceId) }
    }

    fun confirmAcceptReturn() {
        _acceptReturnState.update { it.copy(actionResult = ActionResultState.InProgress) }
        _acceptReturnState.update {
            it.copy(actionResult = ActionResultState.Success("acceptReturn.result.success"))
        }
    }

    fun resetAcceptReturnState() {
        _acceptReturnState.update { it.copy(selectedDeviceId = null, actionResult = ActionResultState.Idle) }
    }

    // Order detail
    fun confirmOrderReceipt() {
        _orderDetailState.update { it.copy(actionResult = ActionResultState.InProgress) }
        _orderDetailState.update {
            it.copy(actionResult = ActionResultState.Success("device.action.confirmReceipt"))
        }
    }

    fun resetOrderState() {
        _orderDetailState.update { it.copy(actionResult = ActionResultState.Idle) }
    }

    // Inventory filtering
    fun filterInventory(filterKey: String?) {
        val currentState = _inventoryState.value
        if (currentState is InventoryUiState.Success) {
            val filtered = if (filterKey == null) {
                currentState.allDevices
            } else {
                currentState.allDevices.filter { matchesFilter(it, filterKey) }
            }
            _inventoryState.value = currentState.copy(
                filteredDevices = filtered,
                activeFilter = filterKey,
            )
        }
    }

    fun searchInventory(query: String) {
        val currentState = _inventoryState.value
        if (currentState is InventoryUiState.Success) {
            val baseDevices = if (currentState.activeFilter != null) {
                currentState.allDevices.filter { matchesFilter(it, currentState.activeFilter) }
            } else {
                currentState.allDevices
            }
            val filtered = if (query.isBlank()) {
                baseDevices
            } else {
                baseDevices.filter { it.id.contains(query, ignoreCase = true) }
            }
            _inventoryState.value = currentState.copy(
                filteredDevices = filtered,
                searchQuery = query,
            )
        }
    }

    fun dismissToast() {
        updateHomeSuccess { it.copy(toastMessage = null) }
    }

    fun refreshHome() {
        updateHomeSuccess { it.copy(isRefreshing = true) }
        // Mock: simulate refresh
        loadMockData()
    }

    // --- Helpers ---

    private fun matchesFilter(device: NetBoxDevice, filterKey: String): Boolean {
        return when (filterKey) {
            "DEPLOYED" -> device.stateRaw == "DEPLOYED"
            "WITH_ME" -> device.stateRaw in listOf("CUSTODIED", "IDLE")
            "ON_ORDER" -> device.stateRaw in listOf("REQUESTED", "APPROVED", "DISPATCHED")
            "RETURNING" -> device.stateRaw == "RETRIEVAL_PENDING"
            "RETURNED" -> device.stateRaw == "RETURNED"
            "PROBLEM" -> device.stateRaw in listOf("DAMAGED", "LOST", "WRITTEN_OFF")
            else -> true
        }
    }

    private fun updateHomeSuccess(transform: (NetBoxHomeUiState.Success) -> NetBoxHomeUiState.Success) {
        _homeState.update { current ->
            if (current is NetBoxHomeUiState.Success) transform(current) else current
        }
    }
}
