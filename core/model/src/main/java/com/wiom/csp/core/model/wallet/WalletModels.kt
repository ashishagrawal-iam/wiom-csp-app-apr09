package com.wiom.csp.core.model.wallet

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Unified data models for Wallet module.
 * Maps to Surface Contract §1.1 - §1.8 response schemas.
 * All display strings are server-sent (Hindi). App never computes business values.
 */

// ── §1.1 GET /wallet/home ──

@Serializable
data class WalletHomeResponse(
    val wallet: WalletSummary,
    @SerialName("deposit_summary") val depositSummary: DepositSummary,
    @SerialName("recent_activity") val recentActivity: List<LedgerEntry> = emptyList(),
    @SerialName("current_cycle_summary") val currentCycleSummary: CycleSummary? = null,
    @SerialName("bank_account_summary") val bankAccountSummary: BankAccountSummary,
    val ctas: WalletCtas,
    @SerialName("withdrawal_eligibility") val withdrawalEligibility: WithdrawalEligibility? = null,
    val meta: ResponseMeta? = null,
)

@Serializable
data class WalletSummary(
    val state: WalletState,
    @SerialName("state_reason_key") val stateReasonKey: String = "",
    @SerialName("state_since") val stateSince: String = "",
    @SerialName("balance_display") val balanceDisplay: String = "",
    @SerialName("balance_paise") val balancePaise: Long = 0L,
    @SerialName("liability_balance_display") val liabilityBalanceDisplay: String? = null,
    @SerialName("liability_balance_paise") val liabilityBalancePaise: Long = 0L,
    @SerialName("liability_explainer_key") val liabilityExplainerKey: String? = null,
    @SerialName("exit_financial_status") val exitFinancialStatus: String? = null,
)

@Serializable
enum class WalletState {
    ACTIVE, HOLD, FROZEN, SETTLING, CLOSED
}

@Serializable
data class DepositSummary(
    @SerialName("balance_display") val balanceDisplay: String = "",
    @SerialName("devices_under_custody") val devicesIssued: Int = 0,
    @SerialName("return_pending") val returnPending: Int = 0,
    @SerialName("explainer_key") val explainerKey: String = "",
)

@Serializable
data class CycleSummary(
    @SerialName("cycle_label_hindi") val cycleLabelHindi: String = "",
    @SerialName("base_payout_total_display") val basePayoutDisplay: String = "",
    @SerialName("base_payout_count") val basePayoutCredits: Int = 0,
    @SerialName("bonus_total_display") val bonusDisplay: String = "",
    @SerialName("bonus_status") val bonusStatus: BonusStatus = BonusStatus.PROVISIONAL,
)

@Serializable
enum class BonusStatus {
    PROVISIONAL, FINAL, NOT_ELIGIBLE, NOT_EVALUABLE
}

@Serializable
data class BankAccountSummary(
    @SerialName("has_active_account") val hasActiveAccount: Boolean = false,
    @SerialName("bank_name") val bankName: String? = null,
    @SerialName("account_number_masked") val accountNumberMasked: String? = null,
    @SerialName("account_holder_name") val accountHolderName: String? = null,
    @SerialName("state") val stateKey: String? = null,
)

@Serializable
data class WalletCtas(
    val withdraw: CtaState = CtaState(),
    @SerialName("add_bank_account") val bankAdd: CtaState = CtaState(),
    @SerialName("replace_bank_account") val bankReplace: CtaState = CtaState(),
    @SerialName("deactivate_bank_account") val bankDeactivate: CtaState = CtaState(),
    @SerialName("transfer_to_deposit") val transferToDeposit: CtaState = CtaState(),
)

@Serializable
data class CtaState(
    val available: Boolean = false,
    @SerialName("blocked_reasons") val blockedReasons: List<BlockedReason> = emptyList(),
)

@Serializable
data class BlockedReason(
    val code: String = "",
    @SerialName("reason_display_key") val messageKey: String = "",
)

@Serializable
data class WithdrawalEligibility(
    @SerialName("is_withdrawal_day") val isWithdrawalDay: Boolean = false,
    @SerialName("today_date") val todayDate: String = "",
    @SerialName("next_withdrawal_day") val nextWithdrawalDay: String = "",
    @SerialName("next_withdrawal_day_display") val nextWithdrawalDayDisplay: String? = null,
    @SerialName("withdrawals_today_used") val withdrawalsTodayUsed: Int = 0,
    @SerialName("withdrawals_today_max") val dailyCap: Int = 0,
    @SerialName("withdrawals_today_remaining") val remainingCountToday: Int = 0,
    @SerialName("can_withdraw") val canWithdraw: Boolean = false,
    @SerialName("blocked_reasons") val blockedReasons: List<BlockedReason> = emptyList(),
    @SerialName("eligibility_line_key") val eligibilityLineKey: String = "",
)

@Serializable
data class ResponseMeta(
    @SerialName("refresh_strategy") val refreshStrategy: String = "",
    @SerialName("last_sync_time_display") val lastSyncTimeDisplay: String? = null,
)

// ── §1.2 GET /wallet/ledger ──

@Serializable
data class LedgerResponse(
    @SerialName("ledger") val entries: List<LedgerEntry> = emptyList(),
    @SerialName("has_more") val hasMore: Boolean = false,
    @SerialName("next_cursor") val nextCursor: String? = null,
    @SerialName("total_count") val totalCount: Int = 0,
)

@Serializable
data class LedgerEntry(
    val id: String = "",
    @SerialName("entry_type") val entryType: WalletEntryType = WalletEntryType.BASE_PAYOUT,
    @SerialName("reason_label_key") val typeLabel: String = "",
    @SerialName("amount_display") val amountDisplay: String = "",
    @SerialName("amount_paise") val amountPaise: Long = 0L,
    val direction: TransactionDirection = TransactionDirection.CREDIT,
    @SerialName("occurred_at_display") val occurredAtDisplay: String = "",
    @SerialName("relative_time_display") val relativeTimeDisplay: String? = null,
    @SerialName("date_group_label") val dateGroupLabel: String? = null,
    @SerialName("reference_display") val referenceDisplay: String? = null,
    @SerialName("netbox_id") val netboxId: String? = null,
    @SerialName("withdrawal_id") val withdrawalId: String? = null,
    @SerialName("withdrawal_outcome") val withdrawalOutcome: String? = null,
    @SerialName("withdrawal_outcome_key") val withdrawalOutcomeKey: String? = null,
    @SerialName("bank_account_display") val bankAccountDisplay: String? = null,
    @SerialName("source_event_ref") val sourceEventRef: String? = null,
    @SerialName("correction_ref") val correctionRef: String? = null,
    @SerialName("wallet_balance_after_display") val walletBalanceAfterDisplay: String? = null,
    val isExpanded: Boolean = false,
)

@Serializable
enum class WalletEntryType {
    BASE_PAYOUT, BONUS_CREDIT, FPV_RELEASED, INTERVENTION_CREDIT,
    CARRY_FEE, LIABILITY_AUTO_ADJUST, NETBOX_SECURITY_DEDUCTION,
    FPV_DEDUCTION, WITHDRAWAL
}

@Serializable
enum class TransactionDirection {
    @SerialName("credit") CREDIT,
    @SerialName("debit") DEBIT,
}

// ── §1.3 GET /wallet/deposit ──

@Serializable
data class DepositResponse(
    @SerialName("balance_display") val balanceDisplay: String = "",
    @SerialName("devices_issued") val devicesIssued: Int = 0,
    @SerialName("return_pending") val returnPending: Int = 0,
    @SerialName("explainer_key") val explainerKey: String = "",
    @SerialName("ledger") val entries: List<DepositEntry> = emptyList(),
)

@Serializable
data class DepositEntry(
    val id: String = "",
    @SerialName("entry_type") val entryType: DepositEntryType = DepositEntryType.INITIAL_DEPOSIT,
    @SerialName("reason_label_key") val typeLabel: String = "",
    @SerialName("amount_display") val amountDisplay: String = "",
    val direction: TransactionDirection = TransactionDirection.CREDIT,
    @SerialName("occurred_at") val occurredAtDisplay: String = "",
    @SerialName("netbox_id") val netboxId: String? = null,
    @SerialName("cash_status") val cashStatus: CashStatus = CashStatus.PENDING_SETTLEMENT,
    @SerialName("cash_status_label_key") val cashStatusLabel: String = "",
    @SerialName("correlation_id") val correlationId: String? = null,
)

@Serializable
enum class DepositEntryType {
    INITIAL_DEPOSIT, DEVICE_ISSUED, DEVICE_RETURN_CREDIT,
    DAMAGE_CLAIM, LOSS_RECOVERY, SECURITY_PAID,
    SECURITY_FROM_WALLET, DEPOSIT_FORFEITURE, SETTLEMENT_RELEASE
}

@Serializable
enum class CashStatus { PENDING_SETTLEMENT, SETTLED }

// ── §1.4 GET /wallet/bank-account ──

@Serializable
data class BankAccountResponse(
    @SerialName("has_active_account") val hasActiveAccount: Boolean = false,
    @SerialName("bank_account") val bankAccount: BankAccountDetail? = null,
)

@Serializable
data class BankAccountDetail(
    @SerialName("bank_name") val bankName: String = "",
    @SerialName("account_number_masked") val accountNumberMasked: String = "",
    @SerialName("account_holder_name") val accountHolderName: String = "",
    @SerialName("ifsc_code") val ifscCode: String = "",
    val state: String = "",
    @SerialName("created_at_display") val createdAtDisplay: String = "",
)

// ── §1.5 POST /wallet/withdraw ──

@Serializable
data class WithdrawResponse(
    val outcome: String = "",
    @SerialName("amount_display") val amountDisplay: String = "",
    @SerialName("bank_account_display") val bankAccountDisplay: String = "",
    @SerialName("bank_holder_name") val bankHolderName: String = "",
    @SerialName("wallet_balance_after_display") val walletBalanceAfterDisplay: String = "",
    @SerialName("failure_reason") val failureReason: String? = null,
    @SerialName("failure_reason_key") val failureReasonKey: String? = null,
)

// ── §1.6 POST /wallet/bank-account ──

@Serializable
data class BankAddRequest(
    @SerialName("bank_name") val bankName: String,
    @SerialName("account_number") val accountNumber: String,
    @SerialName("ifsc_code") val ifscCode: String,
    @SerialName("account_holder_name") val accountHolderName: String,
)

@Serializable
data class BankAddResponse(
    val outcome: String = "",
    @SerialName("bank_name") val bankName: String = "",
    @SerialName("account_number_masked") val accountNumberMasked: String = "",
    @SerialName("previous_account_action") val previousAccountAction: PreviousAccountAction? = null,
)

@Serializable
data class PreviousAccountAction(
    val occurred: Boolean = false,
    @SerialName("deactivation_reason") val deactivationReason: String? = null,
)

// ── §1.7 POST /wallet/bank-account/deactivate ──
// Result<Unit> — no body on success

// ── §1.8 POST /wallet/transfer-to-deposit ──

@Serializable
data class TransferResponse(
    val outcome: String = "",
    @SerialName("amount_display") val amountDisplay: String = "",
    @SerialName("wallet_balance_after_display") val walletBalanceAfterDisplay: String = "",
    @SerialName("deposit_balance_after_display") val depositBalanceAfterDisplay: String = "",
)

// ── Permission ──

@Serializable
enum class ActorRole { OWNER, ADMIN }
