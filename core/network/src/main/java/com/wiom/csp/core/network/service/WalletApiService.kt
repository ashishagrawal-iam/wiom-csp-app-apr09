package com.wiom.csp.core.network.service

import com.wiom.csp.core.model.wallet.BankAccountSummary
import com.wiom.csp.core.model.wallet.BankAddRequest
import com.wiom.csp.core.model.wallet.BonusStatus
import com.wiom.csp.core.model.wallet.CtaState
import com.wiom.csp.core.model.wallet.WalletCtas
import com.wiom.csp.core.model.wallet.WalletState
import com.wiom.csp.core.model.wallet.WithdrawalEligibility
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

/**
 * Retrofit service for Wallet module endpoints.
 * Maps to Surface Contract §1.1 - §1.8.
 */
interface WalletApiService {

    @GET("wallet/home")
    suspend fun getWalletHome(): WalletHomeApiResponse

    @GET("wallet/ledger")
    suspend fun getLedger(
        @Query("filter") filter: String,
        @Query("cursor") cursor: String? = null,
    ): LedgerApiResponse

    @GET("wallet/deposit")
    suspend fun getDeposit(): DepositApiResponse

    @GET("wallet/bank-account")
    suspend fun getBankAccount(): BankAccountApiResponse

    @POST("wallet/withdraw")
    suspend fun withdraw(@Body request: WithdrawRequest): WithdrawApiResponse

    @POST("wallet/bank-account")
    suspend fun addBankAccount(@Body request: BankAddRequest): BankAddApiResponse

    @POST("wallet/bank-account/deactivate")
    suspend fun deactivateBankAccount(): Unit

    @POST("wallet/transfer-to-deposit")
    suspend fun transferToDeposit(@Body request: TransferRequest): TransferApiResponse
}

// ── API request bodies ──

@Serializable
data class WithdrawRequest(
    @SerialName("amount_paise") val amountPaise: Long,
    @SerialName("idempotency_key") val idempotencyKey: String,
)

@Serializable
data class TransferRequest(
    @SerialName("amount_paise") val amountPaise: Long,
    @SerialName("idempotency_key") val idempotencyKey: String,
)

// ── §1.1 wallet/home API response (SC nests cycle/eligibility inside wallet) ──

@Serializable
data class WalletHomeApiResponse(
    val wallet: WalletApiSummary = WalletApiSummary(),
    @SerialName("deposit_summary") val depositSummary: DepositSummaryApi = DepositSummaryApi(),
    @SerialName("bank_account_summary") val bankAccountSummary: BankAccountSummary = BankAccountSummary(),
    val ctas: WalletCtas = WalletCtas(),
)

@Serializable
data class WalletApiSummary(
    val state: WalletState = WalletState.ACTIVE,
    @SerialName("state_since") val stateSince: String = "",
    @SerialName("state_reason_key") val stateReasonKey: String = "",
    @SerialName("balance_display") val balanceDisplay: String = "",
    @SerialName("balance_paise") val balancePaise: Long = 0L,
    val liability: WalletApiLiability? = null,
    @SerialName("withdrawal_eligibility") val withdrawalEligibility: WithdrawalEligibility? = null,
    @SerialName("current_cycle_summary") val currentCycleSummary: CycleSummaryApi? = null,
    @SerialName("last_credit") val lastCredit: LastCreditApi? = null,
)

@Serializable
data class WalletApiLiability(
    @SerialName("balance_display") val balanceDisplay: String = "",
    @SerialName("balance_paise") val balancePaise: Long = 0L,
)

@Serializable
data class CycleSummaryApi(
    @SerialName("cycle_label_key") val cycleLabelKey: String = "",
    @SerialName("cycle_label_hindi") val cycleLabelHindi: String = "",
    @SerialName("cycle_start") val cycleStart: String = "",
    @SerialName("cycle_end") val cycleEnd: String = "",
    @SerialName("base_payout_total_display") val basePayoutTotalDisplay: String = "",
    @SerialName("base_payout_total_paise") val basePayoutTotalPaise: Long = 0L,
    @SerialName("base_payout_count") val basePayoutCount: Int = 0,
    @SerialName("bonus_total_display") val bonusTotalDisplay: String = "",
    @SerialName("bonus_total_paise") val bonusTotalPaise: Long = 0L,
    @SerialName("bonus_status") val bonusStatus: BonusStatus = BonusStatus.PROVISIONAL,
)

@Serializable
data class LastCreditApi(
    @SerialName("occurred_at") val occurredAt: String? = null,
    @SerialName("relative_time_hindi") val relativeTimeHindi: String? = null,
    @SerialName("relative_time_display") val relativeTimeDisplay: String? = null,
    @SerialName("amount_display") val amountDisplay: String = "",
    @SerialName("amount_paise") val amountPaise: Long = 0L,
    @SerialName("entry_type") val entryType: String = "",
    @SerialName("source_event_ref") val sourceEventRef: String? = null,
    @SerialName("reason_label_key") val reasonLabelKey: String? = null,
)

@Serializable
data class DepositSummaryApi(
    @SerialName("balance_display") val balanceDisplay: String = "",
    @SerialName("balance_paise") val balancePaise: Long = 0L,
    @SerialName("devices_under_custody") val devicesUnderCustody: Int = 0,
    @SerialName("pending_settlement_credit_display") val pendingSettlementCreditDisplay: String? = null,
    @SerialName("pending_settlement_credit_note_key") val pendingSettlementCreditNoteKey: String? = null,
)

// ── API response wrappers (match SC §1 JSON structure) ──

@Serializable
data class LedgerApiResponse(
    val ledger: List<LedgerApiEntry> = emptyList(),
    @SerialName("next_cursor") val nextCursor: String? = null,
    @SerialName("has_more") val hasMore: Boolean = false,
)

@Serializable
data class LedgerApiEntry(
    @SerialName("entry_sequence") val entrySequence: Long = 0L,
    @SerialName("entry_type") val entryType: String = "",
    val direction: String = "",
    @SerialName("amount_display") val amountDisplay: String = "",
    @SerialName("amount_paise") val amountPaise: Long = 0L,
    @SerialName("occurred_at") val occurredAt: String? = null,
    @SerialName("occurred_at_display") val occurredAtDisplay: String? = null,
    @SerialName("relative_time_display") val relativeTimeDisplay: String? = null,
    @SerialName("source_event_ref") val sourceEventRef: String? = null,
    @SerialName("reason_label_key") val reasonLabelKey: String? = null,
    @SerialName("wallet_balance_after_display") val walletBalanceAfterDisplay: String? = null,
    @SerialName("wallet_balance_after_paise") val walletBalanceAfterPaise: Long? = null,
    @SerialName("netbox_id") val netboxId: String? = null,
    @SerialName("withdrawal_id") val withdrawalId: String? = null,
    @SerialName("withdrawal_outcome") val withdrawalOutcome: String? = null,
    @SerialName("bank_account_id") val bankAccountId: String? = null,
    @SerialName("bank_account_display") val bankAccountDisplay: String? = null,
)

@Serializable
data class DepositApiResponse(
    val deposit: DepositApiDeposit? = null,
    @SerialName("device_summary") val deviceSummary: DepositApiDeviceSummary? = null,
    val ledger: List<DepositApiEntry> = emptyList(),
    @SerialName("next_cursor") val nextCursor: String? = null,
    @SerialName("has_more") val hasMore: Boolean = false,
)

@Serializable
data class DepositApiEntry(
    @SerialName("entry_sequence") val entrySequence: Long = 0L,
    @SerialName("entry_type") val entryType: String = "",
    val direction: String = "",
    @SerialName("amount_display") val amountDisplay: String = "",
    @SerialName("amount_paise") val amountPaise: Long = 0L,
    @SerialName("cash_status") val cashStatus: String = "",
    @SerialName("cash_status_label_key") val cashStatusLabelKey: String? = null,
    @SerialName("netbox_id") val netboxId: String? = null,
    @SerialName("occurred_at") val occurredAt: String? = null,
    @SerialName("reason_label_key") val reasonLabelKey: String? = null,
    @SerialName("current_ledger_balance_display") val currentLedgerBalanceDisplay: String? = null,
)

@Serializable
data class DepositApiDeposit(
    @SerialName("balance_display") val balanceDisplay: String = "",
    @SerialName("balance_paise") val balancePaise: Long = 0L,
    @SerialName("explainer_key") val explainerKey: String = "",
)

@Serializable
data class DepositApiDeviceSummary(
    @SerialName("devices_issued") val devicesIssued: Int = 0,
    @SerialName("devices_returned_pending_settlement") val devicesReturnedPendingSettlement: Int = 0,
)

@Serializable
data class BankAccountApiResponse(
    @SerialName("bank_account") val bankAccount: BankAccountApiDetail? = null,
)

@Serializable
data class BankAccountApiDetail(
    val exists: Boolean = false,
    @SerialName("bank_account_id") val bankAccountId: String? = null,
    @SerialName("bank_name") val bankName: String? = null,
    @SerialName("account_number_masked") val accountNumberMasked: String? = null,
    @SerialName("account_holder_name") val accountHolderName: String? = null,
    @SerialName("ifsc_code") val ifscCode: String? = null,
    val state: String? = null,
    val verified: Boolean? = null,
    @SerialName("created_at_display") val createdAtDisplay: String? = null,
)

@Serializable
data class WithdrawApiResponse(
    val withdrawal: WithdrawApiWithdrawal? = null,
)

@Serializable
data class WithdrawApiWithdrawal(
    @SerialName("withdrawal_id") val withdrawalId: String? = null,
    val outcome: String = "",
    @SerialName("amount_display") val amountDisplay: String = "",
    @SerialName("amount_paise") val amountPaise: Long = 0L,
    @SerialName("wallet_balance_after_display") val walletBalanceAfterDisplay: String = "",
    @SerialName("wallet_balance_after_paise") val walletBalanceAfterPaise: Long = 0L,
    @SerialName("bank_account_id") val bankAccountId: String? = null,
    @SerialName("bank_account_display") val bankAccountDisplay: String = "",
    @SerialName("failure_reason") val failureReason: String? = null,
    @SerialName("retry_guidance_key") val retryGuidanceKey: String? = null,
)

@Serializable
data class BankAddApiResponse(
    @SerialName("bank_account") val bankAccount: BankAddApiBankAccount? = null,
    @SerialName("previous_account_action") val previousAccountAction: BankAddApiPreviousAction? = null,
)

@Serializable
data class BankAddApiBankAccount(
    @SerialName("bank_account_id") val bankAccountId: String? = null,
    @SerialName("bank_name") val bankName: String = "",
    @SerialName("account_number_masked") val accountNumberMasked: String = "",
    @SerialName("account_holder_name") val accountHolderName: String? = null,
    @SerialName("ifsc_code") val ifscCode: String? = null,
    val state: String? = null,
    val verified: Boolean? = null,
)

@Serializable
data class BankAddApiPreviousAction(
    val occurred: Boolean = false,
    @SerialName("previous_bank_account_id") val previousBankAccountId: String? = null,
    @SerialName("deactivation_reason") val deactivationReason: String? = null,
)

@Serializable
data class TransferApiResponse(
    val transfer: TransferApiTransfer? = null,
)

@Serializable
data class TransferApiTransfer(
    @SerialName("correlation_id") val correlationId: String? = null,
    @SerialName("amount_display") val amountDisplay: String = "",
    @SerialName("amount_paise") val amountPaise: Long = 0L,
    @SerialName("wallet_entry") val walletEntry: TransferApiEntry? = null,
    @SerialName("deposit_entry") val depositEntry: TransferApiEntry? = null,
)

@Serializable
data class TransferApiEntry(
    @SerialName("entry_sequence") val entrySequence: Long = 0L,
    @SerialName("entry_type") val entryType: String = "",
    val direction: String = "",
    @SerialName("wallet_balance_after_display") val walletBalanceAfterDisplay: String? = null,
    @SerialName("wallet_balance_after_paise") val walletBalanceAfterPaise: Long? = null,
    @SerialName("deposit_balance_after_display") val depositBalanceAfterDisplay: String? = null,
    @SerialName("deposit_balance_after_paise") val depositBalanceAfterPaise: Long? = null,
)
