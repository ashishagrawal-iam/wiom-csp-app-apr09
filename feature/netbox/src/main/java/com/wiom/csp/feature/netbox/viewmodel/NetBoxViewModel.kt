package com.wiom.csp.feature.netbox.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wiom.csp.core.common.connectivity.OfflineGuard
import com.wiom.csp.core.data.repository.MockNetBoxRepository
import com.wiom.csp.core.data.repository.NetBoxDebugConfig
import com.wiom.csp.core.data.repository.NetBoxDebugEvent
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
    private val offlineGuard: OfflineGuard,
    private val mockNetBoxRepository: MockNetBoxRepository,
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
                            isOwner = data.isOwner,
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
        _deviceDetailState.value = DeviceDetailUiState.Loading
        viewModelScope.launch {
            repository.getDeviceDetail(deviceId).collect { result ->
                result.fold(
                    onSuccess = { device -> _deviceDetailState.value = DeviceDetailUiState.Success(device) },
                    // ENG-01 fix: previously onFailure was empty → infinite spinner.
                    // Now sets Error state so the screen can show retry CTA.
                    onFailure = { _deviceDetailState.value = DeviceDetailUiState.Error("netbox.error.deviceLoadFailed") },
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

    // Return flow — through repository
    fun initiateReturn(deviceId: String) {
        if (!offlineGuard.checkOrToast()) return
        viewModelScope.launch {
            _returnState.value = ActionResultState.InProgress
            repository.initiateReturn(deviceId).fold(
                onSuccess = {
                    _returnState.value = ActionResultState.Success("return.result.success")
                    refreshHome()
                },
                onFailure = { _returnState.value = ActionResultState.Failure(it.message ?: "return.error") },
            )
        }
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
        if (!offlineGuard.checkOrToast()) return
        viewModelScope.launch {
            _batchState.update { it.copy(actionResult = ActionResultState.InProgress) }
            // Return each selected device through repository
            val selectedIds = _batchState.value.selectedIds.toList()
            var failed = false
            for (deviceId in selectedIds) {
                repository.initiateReturn(deviceId).onFailure { failed = true }
            }
            _batchState.update {
                it.copy(
                    actionResult = if (failed) ActionResultState.Failure("return.batch.error")
                    else ActionResultState.Success("return.batch.success")
                )
            }
            if (!failed) refreshHome()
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
        if (!offlineGuard.checkOrToast()) return
        val device = _conditionState.value.device ?: return
        val condition = _conditionState.value.selectedCondition ?: return
        viewModelScope.launch {
            _conditionState.update { it.copy(actionResult = ActionResultState.InProgress) }
            repository.submitConditionReport(device.id, condition).fold(
                onSuccess = {
                    _conditionState.update { it.copy(actionResult = ActionResultState.Success("condition.result.success")) }
                    refreshHome()
                },
                onFailure = { e ->
                    _conditionState.update { it.copy(actionResult = ActionResultState.Failure(e.message ?: "condition.error")) }
                },
            )
        }
    }

    fun resetConditionState() {
        _conditionState.update { it.copy(selectedCondition = null, actionResult = ActionResultState.Idle) }
    }

    // Request new
    fun updateRequestQuantity(qty: Int) {
        _requestState.update { it.copy(requestedQuantity = qty) }
    }

    fun submitRequest() {
        if (!offlineGuard.checkOrToast()) return
        val qty = _requestState.value.requestedQuantity
        viewModelScope.launch {
            _requestState.update { it.copy(actionResult = ActionResultState.InProgress) }
            repository.submitRequest(qty).fold(
                onSuccess = {
                    _requestState.update { it.copy(actionResult = ActionResultState.Success("request.result.approved")) }
                    refreshHome()
                },
                onFailure = { e ->
                    _requestState.update { it.copy(actionResult = ActionResultState.Failure(e.message ?: "request.error")) }
                },
            )
        }
    }

    fun resetRequestState() {
        _requestState.update { it.copy(requestedQuantity = 1, actionResult = ActionResultState.Idle) }
    }

    // Accept return
    fun selectReturnDevice(deviceId: String) {
        _acceptReturnState.update { it.copy(selectedDeviceId = deviceId) }
    }

    fun confirmAcceptReturn() {
        if (!offlineGuard.checkOrToast()) return
        val deviceId = _acceptReturnState.value.selectedDeviceId ?: return
        viewModelScope.launch {
            _acceptReturnState.update { it.copy(actionResult = ActionResultState.InProgress) }
            repository.acceptReturn(deviceId).fold(
                onSuccess = {
                    _acceptReturnState.update { it.copy(actionResult = ActionResultState.Success("acceptReturn.result.success")) }
                    refreshHome()
                },
                onFailure = { e ->
                    _acceptReturnState.update { it.copy(actionResult = ActionResultState.Failure(e.message ?: "acceptReturn.error")) }
                },
            )
        }
    }

    fun resetAcceptReturnState() {
        _acceptReturnState.update { it.copy(selectedDeviceId = null, actionResult = ActionResultState.Idle) }
    }

    // Order detail
    fun confirmOrderReceipt() {
        if (!offlineGuard.checkOrToast()) return
        val orderId = _orderDetailState.value.order?.id ?: return
        viewModelScope.launch {
            _orderDetailState.update { it.copy(actionResult = ActionResultState.InProgress) }
            repository.confirmOrderReceipt(orderId).fold(
                onSuccess = {
                    _orderDetailState.update { it.copy(actionResult = ActionResultState.Success("device.action.confirmReceipt")) }
                    refreshHome()
                },
                onFailure = { e ->
                    _orderDetailState.update { it.copy(actionResult = ActionResultState.Failure(e.message ?: "order.error")) }
                },
            )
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

    // --- Debug panel support ---

    fun applyNetBoxDebugConfig(config: NetBoxDebugConfig) {
        viewModelScope.launch {
            mockNetBoxRepository.debugOverride(config)
        }
    }

    fun triggerNetBoxDebugEvent(event: NetBoxDebugEvent) {
        viewModelScope.launch {
            mockNetBoxRepository.triggerEvent(event)
        }
    }
}
