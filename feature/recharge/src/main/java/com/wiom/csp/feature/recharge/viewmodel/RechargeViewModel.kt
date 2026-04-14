package com.wiom.csp.feature.recharge.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wiom.csp.core.data.repository.RechargeRepository
import com.wiom.csp.core.model.recharge.CalculateCommissionResult
import com.wiom.csp.core.model.recharge.RechargeCommissionItem
import com.wiom.csp.core.model.recharge.RechargeConfig
import com.wiom.csp.core.model.recharge.RechargeCustomer
import com.wiom.csp.core.model.recharge.ReleaseCommissionResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RechargeViewModel @Inject constructor(
    private val repository: RechargeRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<RechargeUiState>(RechargeUiState.Loading)
    val uiState: StateFlow<RechargeUiState> = _uiState.asStateFlow()

    private val _dialogState = MutableStateFlow<RechargeDialogState>(RechargeDialogState.None)
    val dialogState: StateFlow<RechargeDialogState> = _dialogState.asStateFlow()

    init {
        loadCustomers()
    }

    fun loadCustomers(flowType: String = "") {
        _uiState.value = RechargeUiState.Loading
        viewModelScope.launch {
            repository.getPendingClaims(flowType)
                .catch { _uiState.value = RechargeUiState.Error }
                .collect { result ->
                    result.fold(
                        onSuccess = { response ->
                            _uiState.value = RechargeUiState.Loaded(
                                customers = response.customers,
                                config = response.config,
                            )
                        },
                        onFailure = { _uiState.value = RechargeUiState.Error },
                    )
                }
        }
    }

    fun toggleCustomerSelection(index: Int) {
        val current = _uiState.value
        if (current !is RechargeUiState.Loaded) return
        val updated = current.customers.mapIndexed { i, customer ->
            if (i == index) customer.copy(isChecked = !customer.isChecked) else customer
        }
        _uiState.value = current.copy(customers = updated)
    }

    fun toggleSelectAll() {
        val current = _uiState.value as? RechargeUiState.Loaded ?: return
        val shouldSelectAll = current.customers.any { !it.isChecked }
        _uiState.value = current.copy(
            customers = current.customers.map { it.copy(isChecked = shouldSelectAll) },
        )
    }

    val areAllSelected: Boolean
        get() {
            val current = _uiState.value
            return current is RechargeUiState.Loaded &&
                current.customers.isNotEmpty() &&
                current.customers.all { it.isChecked }
        }

    val selectedCount: Int
        get() {
            val current = _uiState.value
            return if (current is RechargeUiState.Loaded) {
                current.customers.count { it.isChecked }
            } else 0
        }

    fun onRechargeDoneClicked() {
        val current = _uiState.value as? RechargeUiState.Loaded ?: return
        val selected = current.customers.filter { it.isChecked }
        if (selected.isEmpty()) return
        _dialogState.value = RechargeDialogState.Confirmation(selectedCount = selected.size)
    }

    fun onConfirmRecharge() {
        val current = _uiState.value as? RechargeUiState.Loaded ?: return
        val selected = current.customers.filter { it.isChecked }
        if (selected.isEmpty()) return

        val items = selected.map {
            RechargeCommissionItem(
                nasId = it.nasId,
                fdmId = it.fdmId,
                rechargeTicketId = it.rechargeTicketId,
            )
        }

        _dialogState.value = RechargeDialogState.Processing
        viewModelScope.launch {
            val calcResult = repository.calculateCommission(items)
            calcResult.fold(
                onSuccess = { commission ->
                    if (commission.isSuccess) {
                        val pendingCount = current.customers.size - selected.size
                        _dialogState.value = RechargeDialogState.CommissionCalculated(
                            commission = commission,
                            pendingRechargeCount = pendingCount,
                            commissionItems = items,
                        )
                    } else {
                        _dialogState.value = RechargeDialogState.None
                    }
                },
                onFailure = {
                    _dialogState.value = RechargeDialogState.None
                },
            )
        }
    }

    fun onClaimCommission() {
        val current = _dialogState.value
        if (current !is RechargeDialogState.CommissionCalculated) return

        _dialogState.value = RechargeDialogState.Processing
        viewModelScope.launch {
            val releaseResult = repository.releaseCommission(current.commissionItems)
            releaseResult.fold(
                onSuccess = { release ->
                    if (release.isSuccess) {
                        _dialogState.value = RechargeDialogState.CommissionReleased(
                            release = release,
                            pendingRechargeCount = current.pendingRechargeCount,
                        )
                    } else {
                        _dialogState.value = RechargeDialogState.None
                    }
                },
                onFailure = {
                    _dialogState.value = RechargeDialogState.None
                },
            )
        }
    }

    fun dismissDialog() {
        _dialogState.value = RechargeDialogState.None
    }

    val hasSelectedCustomers: Boolean
        get() {
            val current = _uiState.value
            return current is RechargeUiState.Loaded && current.customers.any { it.isChecked }
        }
}

// ── UI State ──

sealed interface RechargeUiState {
    data object Loading : RechargeUiState
    data object Error : RechargeUiState
    data class Loaded(
        val customers: List<RechargeCustomer> = emptyList(),
        val config: RechargeConfig = RechargeConfig(),
    ) : RechargeUiState
}

// ── Dialog State ──

sealed interface RechargeDialogState {
    data object None : RechargeDialogState
    data class Confirmation(val selectedCount: Int) : RechargeDialogState
    data object Processing : RechargeDialogState
    data class CommissionCalculated(
        val commission: CalculateCommissionResult,
        val pendingRechargeCount: Int,
        val commissionItems: List<RechargeCommissionItem>,
    ) : RechargeDialogState
    data class CommissionReleased(
        val release: ReleaseCommissionResult,
        val pendingRechargeCount: Int,
    ) : RechargeDialogState
}
