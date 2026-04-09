package com.wiom.csp.feature.netbox.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wiom.csp.core.data.repository.NetBoxRepository
import com.wiom.csp.core.model.netbox.NetBoxDevice
import com.wiom.csp.feature.netbox.ui.AcceptReturnState
import com.wiom.csp.feature.netbox.ui.ActionResultState
import com.wiom.csp.feature.netbox.ui.BatchSelectionState
import com.wiom.csp.feature.netbox.ui.CarryFeeDetailUiState
import com.wiom.csp.feature.netbox.ui.ConditionReportState
import com.wiom.csp.feature.netbox.ui.DeviceDetailUiState
import com.wiom.csp.feature.netbox.ui.InventoryUiState
import com.wiom.csp.feature.netbox.ui.NetBoxHomeUiState
import com.wiom.csp.feature.netbox.ui.OrderDetailState
import com.wiom.csp.feature.netbox.ui.RequestNewState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * NetBox module ViewModel. Manages state for all 10 surfaces.
 * No business logic — server sends states, app renders.
 * Data loaded from repository; actions stay local until API integration.
 */
@HiltViewModel
class NetBoxViewModel @Inject constructor(
    private val repository: NetBoxRepository,
) : ViewModel() {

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
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            repository.getNetBoxHome().collect { result ->
                result.fold(
                    onSuccess = { data ->
                        _homeState.value = NetBoxHomeUiState.Success(
                            totalDeviceCount = data.totalDeviceCount,
                            totalDailyCarryFee = data.totalDailyCarryFee,
                            actionableCountTotal = data.actionableCountTotal,
                            actionableDevices = data.actionableDevices,
                            activeOrder = data.activeOrder,
                            returnableCount = data.returnableCount,
                            deployedCount = data.deployedCount,
                            hasActiveOrder = data.activeOrder != null,
                            isOwner = true,
                        )
                        // Derived states from home data
                        _batchState.value = BatchSelectionState(
                            availableDevices = data.actionableDevices.filter {
                                "INITIATE_RETURN" in it.allowedActions
                            },
                        )
                        _requestState.value = RequestNewState(
                            maxCap = data.maxRequestCap,
                            currentCount = data.totalDeviceCount,
                        )
                        _orderDetailState.value = OrderDetailState(
                            order = data.activeOrder,
                        )
                    },
                    onFailure = { _homeState.value = NetBoxHomeUiState.Error(it.message ?: "Unknown error") },
                )
            }
        }
        viewModelScope.launch {
            repository.getCarryFeeDetail().collect { result ->
                result.fold(
                    onSuccess = { data ->
                        _carryFeeState.value = CarryFeeDetailUiState.Success(
                            totalDailyRate = data.totalDailyRate,
                            deviceCount = data.deviceCount,
                            devices = data.devices,
                        )
                    },
                    onFailure = { /* Loading stays */ },
                )
            }
        }
        viewModelScope.launch {
            repository.getInventory().collect { result ->
                result.fold(
                    onSuccess = { data ->
                        _inventoryState.value = InventoryUiState.Success(
                            buckets = data.buckets,
                            allDevices = data.allDevices,
                            filteredDevices = data.allDevices,
                        )
                    },
                    onFailure = { /* Loading stays */ },
                )
            }
        }
        viewModelScope.launch {
            repository.getDeployedDevices().collect { result ->
                result.fold(
                    onSuccess = { devices ->
                        _acceptReturnState.value = AcceptReturnState(deployedDevices = devices)
                    },
                    onFailure = { /* Default stays */ },
                )
            }
        }
    }

    // --- Actions ---

    fun toggleBottomSheet() {
        updateHomeSuccess { it.copy(showBottomSheet = !it.showBottomSheet) }
    }

    fun dismissBottomSheet() {
        updateHomeSuccess { it.copy(showBottomSheet = false) }
    }

    fun loadDeviceDetail(deviceId: String) {
        viewModelScope.launch {
            repository.getDeviceDetail(deviceId).collect { result ->
                result.fold(
                    onSuccess = { device -> _deviceDetailState.value = DeviceDetailUiState.Success(device) },
                    onFailure = { /* Loading stays */ },
                )
            }
        }
    }

    fun loadConditionReport(deviceId: String) {
        viewModelScope.launch {
            repository.getDeviceDetail(deviceId).collect { result ->
                result.fold(
                    onSuccess = { device -> _conditionState.value = ConditionReportState(device = device) },
                    onFailure = { /* Default stays */ },
                )
            }
        }
    }

    // Return flow
    fun initiateReturn(deviceId: String) {
        _returnState.value = ActionResultState.InProgress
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
        loadData()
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
