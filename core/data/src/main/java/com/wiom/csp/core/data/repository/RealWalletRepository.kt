package com.wiom.csp.core.data.repository

import com.wiom.csp.core.model.wallet.BankAccountDetail
import com.wiom.csp.core.model.wallet.BankAccountResponse
import com.wiom.csp.core.model.wallet.BankAddRequest
import com.wiom.csp.core.model.wallet.BankAddResponse
import com.wiom.csp.core.model.wallet.CashStatus
import com.wiom.csp.core.model.wallet.CycleSummary
import com.wiom.csp.core.model.wallet.DepositEntry
import com.wiom.csp.core.model.wallet.DepositEntryType
import com.wiom.csp.core.model.wallet.DepositResponse
import com.wiom.csp.core.model.wallet.DepositSummary
import com.wiom.csp.core.model.wallet.LedgerEntry
import com.wiom.csp.core.model.wallet.LedgerResponse
import com.wiom.csp.core.model.wallet.PreviousAccountAction
import com.wiom.csp.core.model.wallet.TransactionDirection
import com.wiom.csp.core.model.wallet.TransferResponse
import com.wiom.csp.core.model.wallet.WalletCtas
import com.wiom.csp.core.model.wallet.WalletEntryType
import com.wiom.csp.core.model.wallet.WalletHomeResponse
import com.wiom.csp.core.model.wallet.WalletSummary
import com.wiom.csp.core.model.wallet.WithdrawResponse
import com.wiom.csp.core.network.service.DepositApiEntry
import com.wiom.csp.core.network.service.LedgerApiEntry
import com.wiom.csp.core.network.service.TransferRequest
import com.wiom.csp.core.network.service.WalletApiService
import com.wiom.csp.core.network.service.WalletHomeApiResponse
import com.wiom.csp.core.network.service.WithdrawRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import timber.log.Timber
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Real implementation of WalletRepository — calls backend via WalletApiService.
 * Maps API DTOs to existing WalletModels.kt types that the ViewModel already uses.
 */
@Singleton
class RealWalletRepository @Inject constructor(
    private val api: WalletApiService,
) : WalletRepository {

    override fun getWalletHome(): Flow<Result<WalletHomeResponse>> = flow {
        try {
            val apiResponse = api.getWalletHome()
            emit(Result.success(apiResponse.toWalletHomeResponse()))
        } catch (e: Exception) {
            Timber.e(e, "Failed to fetch wallet home")
            emit(Result.failure(e))
        }
    }.flowOn(Dispatchers.IO)

    override fun getLedger(filter: String, cursor: String?): Flow<Result<LedgerResponse>> = flow {
        try {
            val apiResponse = api.getLedger(filter = filter, cursor = cursor)
            val entries = apiResponse.ledger.map { it.toLedgerEntry() }
            val ledgerResponse = LedgerResponse(
                entries = entries,
                hasMore = apiResponse.hasMore,
                nextCursor = apiResponse.nextCursor,
                totalCount = entries.size,
            )
            emit(Result.success(ledgerResponse))
        } catch (e: Exception) {
            Timber.e(e, "Failed to fetch ledger")
            emit(Result.failure(e))
        }
    }.flowOn(Dispatchers.IO)

    override fun getDeposit(): Flow<Result<DepositResponse>> = flow {
        try {
            val apiResponse = api.getDeposit()
            val depositResponse = DepositResponse(
                balanceDisplay = apiResponse.deposit?.balanceDisplay ?: "",
                devicesIssued = apiResponse.deviceSummary?.devicesIssued ?: 0,
                returnPending = apiResponse.deviceSummary?.devicesReturnedPendingSettlement ?: 0,
                explainerKey = apiResponse.deposit?.explainerKey ?: "",
                entries = apiResponse.ledger.map { it.toDepositEntry() },
            )
            emit(Result.success(depositResponse))
        } catch (e: Exception) {
            Timber.e(e, "Failed to fetch deposit")
            emit(Result.failure(e))
        }
    }.flowOn(Dispatchers.IO)

    override fun getBankAccount(): Flow<Result<BankAccountResponse>> = flow {
        try {
            val apiResponse = api.getBankAccount()
            val detail = apiResponse.bankAccount
            val bankAccountResponse = BankAccountResponse(
                hasActiveAccount = detail?.exists ?: false,
                bankAccount = if (detail?.exists == true) {
                    BankAccountDetail(
                        bankName = detail.bankName ?: "",
                        accountNumberMasked = detail.accountNumberMasked ?: "",
                        accountHolderName = detail.accountHolderName ?: "",
                        ifscCode = detail.ifscCode ?: "",
                        state = detail.state ?: "",
                        createdAtDisplay = detail.createdAtDisplay ?: "",
                    )
                } else {
                    null
                },
            )
            emit(Result.success(bankAccountResponse))
        } catch (e: Exception) {
            Timber.e(e, "Failed to fetch bank account")
            emit(Result.failure(e))
        }
    }.flowOn(Dispatchers.IO)

    override suspend fun withdraw(amountPaise: Long): Result<WithdrawResponse> = withContext(Dispatchers.IO) {
        try {
            val apiResponse = api.withdraw(WithdrawRequest(amountPaise = amountPaise, idempotencyKey = UUID.randomUUID().toString()))
            val w = apiResponse.withdrawal
            Result.success(
                WithdrawResponse(
                    outcome = w?.outcome ?: "",
                    amountDisplay = w?.amountDisplay ?: "",
                    bankAccountDisplay = w?.bankAccountDisplay ?: "",
                    bankHolderName = "",
                    walletBalanceAfterDisplay = w?.walletBalanceAfterDisplay ?: "",
                    failureReason = w?.failureReason,
                    failureReasonKey = w?.retryGuidanceKey,
                )
            )
        } catch (e: Exception) {
            Timber.e(e, "Failed to withdraw")
            Result.failure(e)
        }
    }

    override suspend fun addBankAccount(request: BankAddRequest): Result<BankAddResponse> = withContext(Dispatchers.IO) {
        try {
            val apiResponse = api.addBankAccount(request)
            val ba = apiResponse.bankAccount
            val pa = apiResponse.previousAccountAction
            Result.success(
                BankAddResponse(
                    outcome = "SUCCESS",
                    bankName = ba?.bankName ?: request.bankName,
                    accountNumberMasked = ba?.accountNumberMasked ?: "",
                    previousAccountAction = PreviousAccountAction(
                        occurred = pa?.occurred ?: false,
                        deactivationReason = pa?.deactivationReason,
                    ),
                )
            )
        } catch (e: Exception) {
            Timber.e(e, "Failed to add bank account")
            Result.failure(e)
        }
    }

    override suspend fun deactivateBankAccount(): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            api.deactivateBankAccount()
            Result.success(Unit)
        } catch (e: Exception) {
            Timber.e(e, "Failed to deactivate bank account")
            Result.failure(e)
        }
    }

    override suspend fun transferToDeposit(amountPaise: Long): Result<TransferResponse> = withContext(Dispatchers.IO) {
        try {
            val apiResponse = api.transferToDeposit(TransferRequest(amountPaise = amountPaise, idempotencyKey = UUID.randomUUID().toString()))
            val t = apiResponse.transfer
            Result.success(
                TransferResponse(
                    outcome = "SUCCESS",
                    amountDisplay = t?.amountDisplay ?: "",
                    walletBalanceAfterDisplay = t?.walletEntry?.walletBalanceAfterDisplay ?: "",
                    depositBalanceAfterDisplay = t?.depositEntry?.depositBalanceAfterDisplay ?: "",
                )
            )
        } catch (e: Exception) {
            Timber.e(e, "Failed to transfer to deposit")
            Result.failure(e)
        }
    }

    // ── API DTO → Model mappers ──

    private fun WalletHomeApiResponse.toWalletHomeResponse(): WalletHomeResponse {
        val w = wallet
        val lastCreditEntry = w.lastCredit?.let { lc ->
            LedgerEntry(
                id = lc.sourceEventRef ?: "",
                entryType = parseWalletEntryType(lc.entryType),
                // ENG-11 fix: store label KEY, not raw enum. UI resolves via WiomLabels.
                // If server sends unknown entryType, WiomLabels.get shows [ledger.type.X] in debug.
                typeLabel = "ledger.type.${lc.entryType}",
                amountDisplay = lc.amountDisplay,
                amountPaise = lc.amountPaise,
                direction = TransactionDirection.CREDIT,
                occurredAtDisplay = lc.occurredAt ?: "",
                relativeTimeDisplay = lc.relativeTimeHindi,
                sourceEventRef = lc.sourceEventRef,
            )
        }
        return WalletHomeResponse(
            wallet = WalletSummary(
                state = w.state,
                stateReasonKey = w.stateReasonKey,
                stateSince = w.stateSince,
                balanceDisplay = w.balanceDisplay,
                balancePaise = w.balancePaise,
                liabilityBalanceDisplay = w.liability?.balanceDisplay,
                liabilityBalancePaise = w.liability?.balancePaise ?: 0L,
            ),
            depositSummary = DepositSummary(
                balanceDisplay = depositSummary.balanceDisplay,
                devicesIssued = depositSummary.devicesUnderCustody,
                explainerKey = "deposit.explainer.collateralOnly",
            ),
            recentActivity = listOfNotNull(lastCreditEntry),
            currentCycleSummary = w.currentCycleSummary?.let { cs ->
                CycleSummary(
                    cycleLabelHindi = cs.cycleLabelHindi.ifEmpty { cs.cycleLabelKey },
                    basePayoutDisplay = cs.basePayoutTotalDisplay,
                    basePayoutCredits = cs.basePayoutCount,
                    bonusDisplay = cs.bonusTotalDisplay,
                    bonusStatus = cs.bonusStatus,
                )
            },
            bankAccountSummary = bankAccountSummary,
            ctas = ctas,
            withdrawalEligibility = w.withdrawalEligibility,
        )
    }

    private fun LedgerApiEntry.toLedgerEntry(): LedgerEntry = LedgerEntry(
        id = entrySequence.toString(),
        entryType = parseWalletEntryType(entryType),
        // ENG-11 fix: prefer server's reason_label_key if present, otherwise fall back
        // to enum-based key. UI resolves via WiomLabels.
        typeLabel = reasonLabelKey ?: "ledger.type.$entryType",
        amountDisplay = amountDisplay,
        amountPaise = amountPaise,
        direction = parseDirection(direction),
        occurredAtDisplay = occurredAtDisplay ?: occurredAt ?: "",
        relativeTimeDisplay = relativeTimeDisplay,
        netboxId = netboxId,
        withdrawalId = withdrawalId,
        withdrawalOutcome = withdrawalOutcome,
        bankAccountDisplay = bankAccountDisplay,
        sourceEventRef = sourceEventRef,
        walletBalanceAfterDisplay = walletBalanceAfterDisplay,
    )

    private fun DepositApiEntry.toDepositEntry(): DepositEntry = DepositEntry(
        id = entrySequence.toString(),
        entryType = parseDepositEntryType(entryType),
        // ENG-11 fix: prefer server key, fall back to enum-based key
        typeLabel = reasonLabelKey ?: "deposit.type.$entryType",
        amountDisplay = amountDisplay,
        direction = parseDirection(direction),
        occurredAtDisplay = occurredAt ?: "",
        netboxId = netboxId,
        cashStatus = parseCashStatus(cashStatus),
        cashStatusLabel = cashStatusLabelKey ?: when (cashStatus) {
            "PENDING_SETTLEMENT" -> "deposit.cashStatus.pendingSettlement"
            "SETTLED" -> "deposit.cashStatus.settled"
            else -> "deposit.cashStatus.pendingSettlement"
        },
    )

    private fun parseWalletEntryType(raw: String): WalletEntryType = try {
        WalletEntryType.valueOf(raw)
    } catch (_: Exception) {
        WalletEntryType.BASE_PAYOUT
    }

    private fun parseDepositEntryType(raw: String): DepositEntryType = try {
        DepositEntryType.valueOf(raw)
    } catch (_: Exception) {
        DepositEntryType.INITIAL_DEPOSIT
    }

    private fun parseDirection(raw: String): TransactionDirection = when (raw.lowercase()) {
        "credit" -> TransactionDirection.CREDIT
        "debit" -> TransactionDirection.DEBIT
        else -> TransactionDirection.CREDIT
    }

    private fun parseCashStatus(raw: String): CashStatus = try {
        CashStatus.valueOf(raw)
    } catch (_: Exception) {
        CashStatus.PENDING_SETTLEMENT
    }
}
