package com.wiom.csp.feature.wallet.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wiom.csp.core.common.connectivity.OfflineGuard
import com.wiom.csp.core.data.repository.WalletRepository
import com.wiom.csp.core.model.wallet.ActorRole
import com.wiom.csp.core.model.wallet.BankAccountResponse
import com.wiom.csp.core.model.wallet.BankAddRequest
import com.wiom.csp.core.model.wallet.BankAddResponse
import com.wiom.csp.core.model.wallet.DepositResponse
import com.wiom.csp.core.model.wallet.LedgerEntry
import com.wiom.csp.core.model.wallet.LedgerResponse
import com.wiom.csp.core.model.wallet.TransferResponse
import com.wiom.csp.core.model.wallet.WalletHomeResponse
import com.wiom.csp.core.model.wallet.WalletState
import com.wiom.csp.core.model.wallet.WithdrawResponse
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Wallet module ViewModel. Manages state for all 8 wallet surfaces.
 * No business logic — server sends states, app renders.
 * Data flows: Repository -> ViewModel -> UI composables.
 */
@HiltViewModel
class WalletViewModel @Inject constructor(
    private val repository: WalletRepository,
    private val offlineGuard: OfflineGuard,
) : ViewModel() {

    // ── Wallet Home ──
    private val _homeState = MutableStateFlow<WalletHomeUiState>(WalletHomeUiState.Loading)
    val homeState: StateFlow<WalletHomeUiState> = _homeState.asStateFlow()

    // ── Ledger ──
    private val _ledgerState = MutableStateFlow<LedgerUiState>(LedgerUiState.Loading)
    val ledgerState: StateFlow<LedgerUiState> = _ledgerState.asStateFlow()

    private val _ledgerFilter = MutableStateFlow("all")
    val ledgerFilter: StateFlow<String> = _ledgerFilter.asStateFlow()

    // ── Deposit ──
    private val _depositState = MutableStateFlow<DepositUiState>(DepositUiState.Loading)
    val depositState: StateFlow<DepositUiState> = _depositState.asStateFlow()

    // ── Bank Account ──
    private val _bankState = MutableStateFlow<BankAccountUiState>(BankAccountUiState.Loading)
    val bankState: StateFlow<BankAccountUiState> = _bankState.asStateFlow()

    // ── Withdraw Flow ──
    private val _withdrawState = MutableStateFlow(WithdrawFlowState())
    val withdrawState: StateFlow<WithdrawFlowState> = _withdrawState.asStateFlow()

    // ── Add Bank Flow ──
    private val _addBankState = MutableStateFlow(AddBankFlowState())
    val addBankState: StateFlow<AddBankFlowState> = _addBankState.asStateFlow()

    // ── Deactivate Bank ──
    private val _deactivateState = MutableStateFlow(DeactivateBankState())
    val deactivateState: StateFlow<DeactivateBankState> = _deactivateState.asStateFlow()

    // ── Transfer Flow ──
    private val _transferState = MutableStateFlow(TransferFlowState())
    val transferState: StateFlow<TransferFlowState> = _transferState.asStateFlow()

    // ── Toast ──
    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    // Actor role — mock as OWNER for now
    private val _actorRole = MutableStateFlow(ActorRole.OWNER)
    val actorRole: StateFlow<ActorRole> = _actorRole.asStateFlow()

    init {
        loadWalletHome()
    }

    // ── Home ──

    fun loadWalletHome() {
        _homeState.value = WalletHomeUiState.Loading
        viewModelScope.launch {
            repository.getWalletHome()
                .catch { _homeState.value = WalletHomeUiState.Error }
                .collect { result ->
                    result.fold(
                        onSuccess = { _homeState.value = WalletHomeUiState.Loaded(it) },
                        onFailure = { _homeState.value = WalletHomeUiState.Error },
                    )
                }
        }
    }

    // ── Ledger ──

    fun loadLedger() {
        _ledgerState.value = LedgerUiState.Loading
        viewModelScope.launch {
            repository.getLedger(_ledgerFilter.value, null)
                .catch { _ledgerState.value = LedgerUiState.Error }
                .collect { result ->
                    result.fold(
                        onSuccess = { resp ->
                            if (resp.entries.isEmpty()) {
                                _ledgerState.value = LedgerUiState.Empty
                            } else {
                                _ledgerState.value = LedgerUiState.Loaded(resp)
                            }
                        },
                        onFailure = { _ledgerState.value = LedgerUiState.Error },
                    )
                }
        }
    }

    fun setLedgerFilter(filter: String) {
        _ledgerFilter.value = filter
        loadLedger()
    }

    fun toggleLedgerEntryExpansion(entryId: String) {
        val current = _ledgerState.value
        if (current !is LedgerUiState.Loaded) return
        val updatedEntries = current.data.entries.map { entry ->
            when {
                entry.id == entryId -> entry.copy(isExpanded = !entry.isExpanded)
                entry.isExpanded -> entry.copy(isExpanded = false) // Collapse others (C2)
                else -> entry
            }
        }
        _ledgerState.value = current.copy(data = current.data.copy(entries = updatedEntries))
    }

    fun loadMoreLedger() {
        val current = _ledgerState.value
        if (current !is LedgerUiState.Loaded || !current.data.hasMore) return
        _ledgerState.update { (it as LedgerUiState.Loaded).copy(loadingMore = true) }
        viewModelScope.launch {
            repository.getLedger(_ledgerFilter.value, current.data.nextCursor)
                .catch { _ledgerState.update { (it as LedgerUiState.Loaded).copy(loadingMore = false) } }
                .collect { result ->
                    result.fold(
                        onSuccess = { resp ->
                            _ledgerState.value = LedgerUiState.Loaded(
                                data = current.data.copy(
                                    entries = current.data.entries + resp.entries,
                                    hasMore = resp.hasMore,
                                    nextCursor = resp.nextCursor,
                                ),
                                loadingMore = false,
                            )
                        },
                        onFailure = {
                            _ledgerState.update { (it as LedgerUiState.Loaded).copy(loadingMore = false) }
                        },
                    )
                }
        }
    }

    // ── Deposit ──

    fun loadDeposit() {
        _depositState.value = DepositUiState.Loading
        viewModelScope.launch {
            repository.getDeposit()
                .catch { _depositState.value = DepositUiState.Error }
                .collect { result ->
                    result.fold(
                        onSuccess = { _depositState.value = DepositUiState.Loaded(it) },
                        onFailure = { _depositState.value = DepositUiState.Error },
                    )
                }
        }
    }

    // ── Bank Account ──

    fun loadBankAccount() {
        _bankState.value = BankAccountUiState.Loading
        viewModelScope.launch {
            repository.getBankAccount()
                .catch { _bankState.value = BankAccountUiState.Error }
                .collect { result ->
                    result.fold(
                        onSuccess = { _bankState.value = BankAccountUiState.Loaded(it) },
                        onFailure = { _bankState.value = BankAccountUiState.Error },
                    )
                }
        }
    }

    // ── Withdraw Flow ──

    fun initWithdraw(balanceDisplay: String, balancePaise: Long, bankDisplay: String, bankHolder: String) {
        _withdrawState.value = WithdrawFlowState(
            step = WithdrawStep.INPUT,
            balanceDisplay = balanceDisplay,
            balancePaise = balancePaise,
            bankDisplay = bankDisplay,
            bankHolder = bankHolder,
        )
    }

    fun setWithdrawAmount(text: String) {
        val amountPaise = text.toLongOrNull()?.times(100) ?: 0L
        val balancePaise = _withdrawState.value.balancePaise
        val error = when {
            text.isEmpty() -> null
            amountPaise <= 0 -> "wallet.error.invalidAmount"
            amountPaise > balancePaise -> "wallet.error.insufficientBalance"
            else -> null
        }
        _withdrawState.update {
            it.copy(amountText = text, amountPaise = amountPaise, validationErrorKey = error)
        }
    }

    fun showWithdrawConfirm() {
        _withdrawState.update { it.copy(step = WithdrawStep.CONFIRM) }
    }

    fun confirmWithdraw() {
        if (!offlineGuard.checkOrToast()) return
        _withdrawState.update { it.copy(step = WithdrawStep.PROCESSING) }
        viewModelScope.launch {
            val result = repository.withdraw(_withdrawState.value.amountPaise)
            result.fold(
                onSuccess = { resp ->
                    if (resp.outcome == "COMPLETED") {
                        _withdrawState.update {
                            it.copy(
                                step = WithdrawStep.SUCCESS,
                                resultAmountDisplay = resp.amountDisplay,
                                resultBankDisplay = resp.bankAccountDisplay,
                                resultBankHolder = resp.bankHolderName,
                                resultBalanceAfterDisplay = resp.walletBalanceAfterDisplay,
                            )
                        }
                    } else {
                        _withdrawState.update {
                            it.copy(
                                step = WithdrawStep.FAILURE,
                                errorKey = resp.failureReasonKey ?: "wallet.error.withdrawalFailedRetryManually",
                            )
                        }
                    }
                },
                onFailure = { error ->
                    // Withdraw API already returns structured error via resp.failureReasonKey on success path.
                    // This path fires only on network/server exceptions — map to specific error type.
                    // TODO: No backend change needed for withdraw — this is correct behavior.
                    _withdrawState.update {
                        it.copy(
                            step = WithdrawStep.FAILURE,
                            errorKey = mapExceptionToErrorKey(
                                error,
                                fallbackKey = "wallet.error.withdrawalFailedRetryManually",
                            ),
                        )
                    }
                },
            )
        }
    }

    fun resetWithdrawToInput() {
        _withdrawState.update { it.copy(step = WithdrawStep.INPUT, errorKey = null) }
    }

    fun dismissWithdrawConfirm() {
        _withdrawState.update { it.copy(step = WithdrawStep.INPUT) }
    }

    // ── Add Bank ──

    fun initAddBank() {
        _addBankState.value = AddBankFlowState(step = AddBankStep.FORM)
    }

    fun updateBankForm(bankName: String? = null, accountNumber: String? = null, ifsc: String? = null, holderName: String? = null) {
        _addBankState.update {
            it.copy(
                bankName = bankName ?: it.bankName,
                accountNumber = accountNumber ?: it.accountNumber,
                ifscCode = ifsc ?: it.ifscCode,
                holderName = holderName ?: it.holderName,
            )
        }
    }

    fun showBankConfirm() {
        _addBankState.update { it.copy(step = AddBankStep.CONFIRM) }
    }

    fun dismissBankConfirm() {
        _addBankState.update { it.copy(step = AddBankStep.FORM) }
    }

    fun confirmAddBank() {
        if (!offlineGuard.checkOrToast()) return
        val state = _addBankState.value
        _addBankState.update { it.copy(step = AddBankStep.PROCESSING) }
        viewModelScope.launch {
            val result = repository.addBankAccount(
                BankAddRequest(
                    bankName = state.bankName,
                    accountNumber = state.accountNumber,
                    ifscCode = state.ifscCode,
                    accountHolderName = state.holderName,
                )
            )
            result.fold(
                onSuccess = { resp ->
                    _addBankState.update {
                        it.copy(
                            step = AddBankStep.SUCCESS,
                            resultBankName = resp.bankName,
                            resultAccountMasked = resp.accountNumberMasked,
                            wasReplace = resp.previousAccountAction?.occurred == true,
                        )
                    }
                },
                onFailure = { error ->
                    // TODO: Remove mapException when backend ships structured errors.
                    // See TODO_2026-04-11.md §1.1 — AddBank API needs failure_reason field.
                    _addBankState.update {
                        it.copy(
                            step = AddBankStep.FAILURE,
                            errorKey = mapExceptionToErrorKey(
                                error,
                                fallbackKey = "wallet.error.bankVerificationFailed",
                            ),
                        )
                    }
                },
            )
        }
    }

    fun resetAddBankToForm() {
        _addBankState.update { it.copy(step = AddBankStep.FORM, errorKey = null) }
    }

    // ── Deactivate Bank ──

    fun initDeactivate(bankDisplay: String) {
        _deactivateState.value = DeactivateBankState(bankDisplay = bankDisplay, isVisible = true)
    }

    fun confirmDeactivate() {
        if (!offlineGuard.checkOrToast()) return
        _deactivateState.update { it.copy(isProcessing = true) }
        viewModelScope.launch {
            val result = repository.deactivateBankAccount()
            result.fold(
                onSuccess = {
                    _deactivateState.update { it.copy(isVisible = false, isProcessing = false) }
                    _toastMessage.value = "wallet.toast.bankDeactivated"
                    loadBankAccount() // Refresh to empty state
                },
                onFailure = { error ->
                    // TODO: Remove mapException when backend ships structured errors.
                    // See TODO_2026-04-11.md §1.1 — Deactivate API needs failure_reason field.
                    _deactivateState.update {
                        it.copy(
                            isProcessing = false,
                            errorKey = mapExceptionToErrorKey(
                                error,
                                fallbackKey = "wallet.error.bankOpsBlockedInSettling",
                            ),
                        )
                    }
                },
            )
        }
    }

    fun dismissDeactivate() {
        _deactivateState.update { it.copy(isVisible = false) }
    }

    // ── Transfer ──

    fun initTransfer(walletBalanceDisplay: String, walletBalancePaise: Long, depositBalanceDisplay: String) {
        _transferState.value = TransferFlowState(
            step = TransferStep.INPUT,
            walletBalanceDisplay = walletBalanceDisplay,
            walletBalancePaise = walletBalancePaise,
            depositBalanceDisplay = depositBalanceDisplay,
        )
    }

    fun setTransferAmount(text: String) {
        val amountPaise = text.toLongOrNull()?.times(100) ?: 0L
        val error = when {
            text.isEmpty() -> null
            amountPaise <= 0 -> "wallet.error.invalidAmount"
            amountPaise > _transferState.value.walletBalancePaise -> "wallet.error.insufficientBalance"
            else -> null
        }
        _transferState.update { it.copy(amountText = text, amountPaise = amountPaise, validationErrorKey = error) }
    }

    fun showTransferConfirm() {
        _transferState.update { it.copy(step = TransferStep.CONFIRM) }
    }

    fun dismissTransferConfirm() {
        _transferState.update { it.copy(step = TransferStep.INPUT) }
    }

    fun confirmTransfer() {
        if (!offlineGuard.checkOrToast()) return
        _transferState.update { it.copy(step = TransferStep.PROCESSING) }
        viewModelScope.launch {
            val result = repository.transferToDeposit(_transferState.value.amountPaise)
            result.fold(
                onSuccess = { resp ->
                    _transferState.update {
                        it.copy(
                            step = TransferStep.SUCCESS,
                            resultAmountDisplay = resp.amountDisplay,
                            resultWalletAfterDisplay = resp.walletBalanceAfterDisplay,
                            resultDepositAfterDisplay = resp.depositBalanceAfterDisplay,
                        )
                    }
                },
                onFailure = { error ->
                    // ENG-02 fix: don't hardcode "insufficientBalance" — inspect exception type.
                    // TODO: Remove mapException when backend ships structured errors.
                    // See TODO_2026-04-11.md §1.1 — Transfer API needs failure_reason field.
                    _transferState.update {
                        it.copy(
                            step = TransferStep.FAILURE,
                            errorKey = mapExceptionToErrorKey(
                                error,
                                fallbackKey = "wallet.error.transferFailedRetryManually",
                            ),
                        )
                    }
                },
            )
        }
    }

    fun resetTransferToInput() {
        _transferState.update { it.copy(step = TransferStep.INPUT, errorKey = null) }
    }

    fun dismissToast() {
        _toastMessage.value = null
    }

    /**
     * Helper: get current wallet state for cross-screen checks
     */
    fun currentWalletState(): WalletState? {
        val home = _homeState.value
        return if (home is WalletHomeUiState.Loaded) home.data.wallet.state else null
    }

    /**
     * Map a Throwable to a wallet error label key based on exception type.
     *
     * TEMPORARY WORKAROUND. Transfer/AddBank/Deactivate APIs don't return structured
     * error responses (only Withdraw does). Until backend extends the other endpoints
     * with `outcome` + `failure_reason` + `retry_guidance_key` fields, we inspect the
     * exception type client-side.
     *
     * REMOVE WHEN: Backend ships structured errors for all write endpoints.
     * See: TODO_2026-04-11.md §1.1 and §8 for the cleanup checklist.
     *
     * @param fallbackKey Error key to use when exception type is unknown
     */
    private fun mapExceptionToErrorKey(error: Throwable, fallbackKey: String): String {
        // Network failures (no connection, timeout, DNS, etc.) — IOException catches them all
        if (error is java.io.IOException) return "wallet.error.network"

        // Retrofit HttpException carries HTTP status code.
        // Referenced by class name instead of import so core:network dep isn't required here.
        val className = error::class.qualifiedName ?: ""
        if (className == "retrofit2.HttpException") {
            // Use reflection to read code() without importing retrofit2
            val code = try {
                val method = error::class.java.getMethod("code")
                method.invoke(error) as? Int ?: 0
            } catch (_: Exception) {
                0
            }
            return when (code) {
                401, 403 -> "wallet.error.authExpired"
                429 -> "wallet.error.rateLimit"
                in 500..599 -> "wallet.error.server"
                else -> fallbackKey
            }
        }

        return fallbackKey
    }

    // --- Debug panel support ---

    fun applyDebugConfig(
        walletState: WalletState,
        isAdmin: Boolean,
        hasBank: Boolean,
        balancePaise: Long,
        ctaMode: String,
    ) {
        val repo = repository
        if (repo is com.wiom.csp.core.data.repository.MockWalletRepository) {
            repo.debugOverride(walletState, isAdmin, hasBank, balancePaise, ctaMode)
        }
        loadWalletHome()
    }

    fun triggerDebugEvent(eventId: String) {
        val repo = repository
        if (repo is com.wiom.csp.core.data.repository.MockWalletRepository) {
            repo.triggerEvent(eventId)
        }
        loadWalletHome()
    }
}

// ── UI State types ──

sealed interface WalletHomeUiState {
    data object Loading : WalletHomeUiState
    data object Error : WalletHomeUiState
    data class Loaded(val data: WalletHomeResponse) : WalletHomeUiState
}

sealed interface LedgerUiState {
    data object Loading : LedgerUiState
    data object Error : LedgerUiState
    data object Empty : LedgerUiState
    data class Loaded(val data: LedgerResponse, val loadingMore: Boolean = false) : LedgerUiState
}

sealed interface DepositUiState {
    data object Loading : DepositUiState
    data object Error : DepositUiState
    data class Loaded(val data: DepositResponse) : DepositUiState
}

sealed interface BankAccountUiState {
    data object Loading : BankAccountUiState
    data object Error : BankAccountUiState
    data class Loaded(val data: BankAccountResponse) : BankAccountUiState
}

// ── Flow states ──

data class WithdrawFlowState(
    val step: WithdrawStep = WithdrawStep.INPUT,
    val balanceDisplay: String = "",
    val balancePaise: Long = 0L,
    val bankDisplay: String = "",
    val bankHolder: String = "",
    val amountText: String = "",
    val amountPaise: Long = 0L,
    val validationErrorKey: String? = null,
    val errorKey: String? = null,
    val resultAmountDisplay: String = "",
    val resultBankDisplay: String = "",
    val resultBankHolder: String = "",
    val resultBalanceAfterDisplay: String = "",
)

enum class WithdrawStep { INPUT, CONFIRM, PROCESSING, SUCCESS, FAILURE }

data class AddBankFlowState(
    val step: AddBankStep = AddBankStep.FORM,
    val bankName: String = "",
    val accountNumber: String = "",
    val ifscCode: String = "",
    val holderName: String = "",
    val errorKey: String? = null,
    val resultBankName: String = "",
    val resultAccountMasked: String = "",
    val wasReplace: Boolean = false,
)

enum class AddBankStep { FORM, CONFIRM, PROCESSING, SUCCESS, FAILURE }

data class DeactivateBankState(
    val bankDisplay: String = "",
    val isVisible: Boolean = false,
    val isProcessing: Boolean = false,
    val errorKey: String? = null,
)

data class TransferFlowState(
    val step: TransferStep = TransferStep.INPUT,
    val walletBalanceDisplay: String = "",
    val walletBalancePaise: Long = 0L,
    val depositBalanceDisplay: String = "",
    val amountText: String = "",
    val amountPaise: Long = 0L,
    val validationErrorKey: String? = null,
    val errorKey: String? = null,
    val resultAmountDisplay: String = "",
    val resultWalletAfterDisplay: String = "",
    val resultDepositAfterDisplay: String = "",
)

enum class TransferStep { INPUT, CONFIRM, PROCESSING, SUCCESS, FAILURE }
