package com.wiom.csp.core.data.repository

import com.wiom.csp.core.model.wallet.BankAccountDetail
import com.wiom.csp.core.model.wallet.BankAccountResponse
import com.wiom.csp.core.model.wallet.BankAccountSummary
import com.wiom.csp.core.model.wallet.BankAddRequest
import com.wiom.csp.core.model.wallet.BankAddResponse
import com.wiom.csp.core.model.wallet.BlockedReason
import com.wiom.csp.core.model.wallet.BonusStatus
import com.wiom.csp.core.model.wallet.CashStatus
import com.wiom.csp.core.model.wallet.CtaState
import com.wiom.csp.core.model.wallet.CycleSummary
import com.wiom.csp.core.model.wallet.DepositEntry
import com.wiom.csp.core.model.wallet.DepositEntryType
import com.wiom.csp.core.model.wallet.DepositResponse
import com.wiom.csp.core.model.wallet.DepositSummary
import com.wiom.csp.core.model.wallet.LedgerEntry
import com.wiom.csp.core.model.wallet.LedgerResponse
import com.wiom.csp.core.model.wallet.PreviousAccountAction
import com.wiom.csp.core.model.wallet.ResponseMeta
import com.wiom.csp.core.model.wallet.TransactionDirection
import com.wiom.csp.core.model.wallet.TransferResponse
import com.wiom.csp.core.model.wallet.WalletCtas
import com.wiom.csp.core.model.wallet.WalletEntryType
import com.wiom.csp.core.model.wallet.WalletHomeResponse
import com.wiom.csp.core.model.wallet.WalletState
import com.wiom.csp.core.model.wallet.WalletSummary
import com.wiom.csp.core.model.wallet.WithdrawalEligibility
import com.wiom.csp.core.model.wallet.WithdrawResponse
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Mock implementation of WalletRepository.
 * Returns hardcoded data simulating server responses (Hindi strings = server-sent).
 * Will be replaced by RealWalletRepository when backend is ready.
 */
@Singleton
class MockWalletRepository @Inject constructor() : WalletRepository {

    override fun getWalletHome(): Flow<Result<WalletHomeResponse>> = flow {
        delay(300) // Simulate network
        emit(Result.success(mockWalletHome()))
    }

    override fun getLedger(filter: String, cursor: String?): Flow<Result<LedgerResponse>> = flow {
        delay(200)
        emit(Result.success(mockLedger(filter)))
    }

    override fun getDeposit(): Flow<Result<DepositResponse>> = flow {
        delay(200)
        emit(Result.success(mockDeposit()))
    }

    override fun getBankAccount(): Flow<Result<BankAccountResponse>> = flow {
        delay(200)
        emit(Result.success(mockBankAccount()))
    }

    override suspend fun withdraw(amountPaise: Long): Result<WithdrawResponse> {
        delay(500)
        val balanceAfterPaise = 1264000L - amountPaise
        return Result.success(
            WithdrawResponse(
                outcome = "COMPLETED",
                amountDisplay = formatPaise(amountPaise),
                bankAccountDisplay = "HDFC **** 6411",
                bankHolderName = "Annu Kumar",
                walletBalanceAfterDisplay = formatPaise(balanceAfterPaise),
                failureReason = null,
                failureReasonKey = null,
            )
        )
    }

    override suspend fun addBankAccount(request: BankAddRequest): Result<BankAddResponse> {
        delay(500)
        return Result.success(
            BankAddResponse(
                outcome = "SUCCESS",
                bankName = request.bankName,
                accountNumberMasked = "**** **** **** ${request.accountNumber.takeLast(4)}",
                previousAccountAction = PreviousAccountAction(occurred = false, deactivationReason = null),
            )
        )
    }

    override suspend fun deactivateBankAccount(): Result<Unit> {
        delay(500)
        return Result.success(Unit)
    }

    override suspend fun transferToDeposit(amountPaise: Long): Result<TransferResponse> {
        delay(500)
        val walletAfter = 1264000L - amountPaise
        val depositAfter = 1500000L + amountPaise
        return Result.success(
            TransferResponse(
                outcome = "SUCCESS",
                amountDisplay = formatPaise(amountPaise),
                walletBalanceAfterDisplay = formatPaise(walletAfter),
                depositBalanceAfterDisplay = formatPaise(depositAfter),
            )
        )
    }

    // ── Mock data builders ──

    private fun mockWalletHome(): WalletHomeResponse {
        val state = debugWalletState ?: WalletState.ACTIVE
        val hasBank = debugHasBank ?: true
        val ctaMode = debugCtaMode ?: "ENABLED"
        // NO_BALANCE forces balance to 0; NO_BANK forces bank off
        val balPaise = when (ctaMode) {
            "NO_BALANCE" -> 0L
            else -> debugBalancePaise ?: 1264000L
        }
        val effectiveHasBank = when (ctaMode) {
            "NO_BANK" -> false
            else -> hasBank
        }

        val stateReasonKey = when (state) {
            WalletState.ACTIVE -> "wallet.reason.full"
            WalletState.HOLD -> "wallet.reason.financialHold"
            WalletState.FROZEN -> "wallet.reason.payoutFrozen"
            WalletState.SETTLING -> "wallet.reason.settling"
            WalletState.CLOSED -> "wallet.reason.closed"
        }

        val withdrawAvailable = state == WalletState.ACTIVE && ctaMode == "ENABLED"
        val withdrawBlockedReasons = when {
            state != WalletState.ACTIVE -> listOf(BlockedReason("WALLET_NOT_ACTIVE", "wallet.blocked.holdState"))
            ctaMode == "NO_BALANCE" -> listOf(BlockedReason("INSUFFICIENT_BALANCE", "wallet.blocked.noBalance"))
            ctaMode == "NO_BANK" -> listOf(BlockedReason("NO_BANK_ACCOUNT", "wallet.blocked.noBankAccount"))
            ctaMode == "WINDOW_CLOSED" -> listOf(BlockedReason("WITHDRAWAL_WINDOW_CLOSED", "wallet.blocked.notWithdrawalDay"))
            ctaMode == "LIMIT_REACHED" -> listOf(BlockedReason("WITHDRAWAL_DAILY_LIMIT_REACHED", "wallet.blocked.dailyLimitReached"))
            else -> emptyList()
        }

        val eligibilityKey = when {
            withdrawAvailable -> "wallet.eligibility.ok"
            ctaMode == "NO_BALANCE" -> "wallet.blocked.noBalance"
            ctaMode == "NO_BANK" -> "wallet.blocked.noBankAccount"
            ctaMode == "WINDOW_CLOSED" -> "wallet.blocked.notWithdrawalDay"
            ctaMode == "LIMIT_REACHED" -> "wallet.blocked.dailyLimitReached"
            else -> "wallet.blocked.noBalance"
        }

        val transferAvailable = state == WalletState.ACTIVE && balPaise > 0

        return WalletHomeResponse(
            wallet = WalletSummary(
                state = state,
                stateReasonKey = stateReasonKey,
                stateSince = "2026-03-15",
                balanceDisplay = formatPaise(balPaise),
                balancePaise = balPaise,
                liabilityBalanceDisplay = if (balPaise > 0) "-\u20B9450" else "",
                liabilityBalancePaise = if (balPaise > 0) 45000L else 0L,
                liabilityExplainerKey = "wallet.liability.autoAdjustExplainer",
                exitFinancialStatus = if (state == WalletState.CLOSED) "CLEAN" else null,
            ),
            depositSummary = DepositSummary(
                balanceDisplay = "\u20B915,000",
                devicesIssued = 75,
                returnPending = 2,
                explainerKey = "deposit.explainer.collateralOnly",
            ),
            recentActivity = mockRecentActivity(),
            currentCycleSummary = CycleSummary(
                cycleLabelHindi = "\u0907\u0938 \u092E\u0939\u0940\u0928\u0947 \u00B7 1\u201330 \u0905\u092A\u094D\u0930\u0948\u0932",
                basePayoutDisplay = "\u20B99,000",
                basePayoutCredits = 30,
                bonusDisplay = "\u20B91,500",
                bonusStatus = BonusStatus.PROVISIONAL,
            ),
            bankAccountSummary = BankAccountSummary(
                hasActiveAccount = effectiveHasBank,
                bankName = if (effectiveHasBank) "HDFC Bank" else "",
                accountNumberMasked = if (effectiveHasBank) "**** **** **** 6411" else "",
                accountHolderName = if (effectiveHasBank) "Annu Kumar" else "",
                stateKey = if (effectiveHasBank) "bank.state.active" else "",
            ),
            ctas = WalletCtas(
                withdraw = CtaState(
                    available = withdrawAvailable,
                    blockedReasons = withdrawBlockedReasons,
                ),
                bankAdd = CtaState(available = !effectiveHasBank),
                bankReplace = CtaState(available = effectiveHasBank && state != WalletState.SETTLING && state != WalletState.CLOSED),
                bankDeactivate = CtaState(available = effectiveHasBank && state != WalletState.SETTLING && state != WalletState.CLOSED),
                transferToDeposit = CtaState(available = transferAvailable),
            ),
            withdrawalEligibility = WithdrawalEligibility(
                isWithdrawalDay = ctaMode != "WINDOW_CLOSED",
                remainingCountToday = if (ctaMode == "LIMIT_REACHED") 0 else 1,
                dailyCap = 1,
                nextWithdrawalDayDisplay = if (ctaMode == "WINDOW_CLOSED") "बुधवार" else null,
                eligibilityLineKey = eligibilityKey,
            ),
            meta = ResponseMeta(
                refreshStrategy = "fresh",
                lastSyncTimeDisplay = null,
            ),
        )
    }

    private fun mockRecentActivity() = listOf(
        LedgerEntry(
            id = "le_001",
            entryType = WalletEntryType.BASE_PAYOUT,
            typeLabel = "ledger.type.BASE_PAYOUT",
            amountDisplay = "+\u20B9300",
            amountPaise = 30000L,
            direction = TransactionDirection.CREDIT,
            occurredAtDisplay = "2 \u0918\u0902\u091F\u0947 \u092A\u0939\u0932\u0947",
            relativeTimeDisplay = "2 \u0918\u0902\u091F\u0947 \u092A\u0939\u0932\u0947",
            dateGroupLabel = null,
            referenceDisplay = "#91234",
            netboxId = null,
            withdrawalId = null,
            withdrawalOutcome = null,
            withdrawalOutcomeKey = null,
            bankAccountDisplay = null,
            sourceEventRef = "conn_91234",
            correctionRef = null,
            walletBalanceAfterDisplay = "\u20B912,640",
        ),
        LedgerEntry(
            id = "le_002",
            entryType = WalletEntryType.CARRY_FEE,
            typeLabel = "ledger.type.CARRY_FEE",
            amountDisplay = "-\u20B92",
            amountPaise = -200L,
            direction = TransactionDirection.DEBIT,
            occurredAtDisplay = "\u0906\u091C 02:00",
            relativeTimeDisplay = null,
            dateGroupLabel = null,
            referenceDisplay = "nb_xyz1234",
            netboxId = "nb_xyz1234",
            withdrawalId = null,
            withdrawalOutcome = null,
            withdrawalOutcomeKey = null,
            bankAccountDisplay = null,
            sourceEventRef = null,
            correctionRef = null,
            walletBalanceAfterDisplay = "\u20B912,340",
        ),
        LedgerEntry(
            id = "le_003",
            entryType = WalletEntryType.WITHDRAWAL,
            typeLabel = "ledger.type.WITHDRAWAL",
            amountDisplay = "-\u20B95,000",
            amountPaise = -500000L,
            direction = TransactionDirection.DEBIT,
            occurredAtDisplay = "5 \u0905\u092A\u094D\u0930\u0948\u0932",
            relativeTimeDisplay = null,
            dateGroupLabel = null,
            referenceDisplay = "HDFC **** 6411",
            netboxId = null,
            withdrawalId = "wd_003",
            withdrawalOutcome = "COMPLETED",
            withdrawalOutcomeKey = "withdrawal.outcome.completed",
            bankAccountDisplay = "HDFC **** 6411",
            sourceEventRef = null,
            correctionRef = null,
            walletBalanceAfterDisplay = "\u20B912,342",
        ),
    )

    private fun mockLedger(filter: String): LedgerResponse {
        val allEntries = mockRecentActivity() + listOf(
            LedgerEntry(
                id = "le_004",
                entryType = WalletEntryType.BONUS_CREDIT,
                typeLabel = "ledger.type.BONUS_CREDIT",
                amountDisplay = "+\u20B9500",
                amountPaise = 50000L,
                direction = TransactionDirection.CREDIT,
                occurredAtDisplay = "3 \u0905\u092A\u094D\u0930\u0948\u0932",
                relativeTimeDisplay = null,
                dateGroupLabel = "3 \u0926\u093F\u0928 \u092A\u0939\u0932\u0947",
                referenceDisplay = "cycle_apr",
                netboxId = null,
                withdrawalId = null,
                withdrawalOutcome = null,
                withdrawalOutcomeKey = null,
                bankAccountDisplay = null,
                sourceEventRef = "cycle_apr_2026",
                correctionRef = null,
                walletBalanceAfterDisplay = "\u20B917,342",
            ),
            LedgerEntry(
                id = "le_005",
                entryType = WalletEntryType.LIABILITY_AUTO_ADJUST,
                typeLabel = "ledger.type.LIABILITY_AUTO_ADJUST",
                amountDisplay = "-\u20B9150",
                amountPaise = -15000L,
                direction = TransactionDirection.DEBIT,
                occurredAtDisplay = "2 \u0905\u092A\u094D\u0930\u0948\u0932",
                relativeTimeDisplay = null,
                dateGroupLabel = "5 \u0926\u093F\u0928 \u092A\u0939\u0932\u0947",
                referenceDisplay = null,
                netboxId = null,
                withdrawalId = null,
                withdrawalOutcome = null,
                withdrawalOutcomeKey = null,
                bankAccountDisplay = null,
                sourceEventRef = null,
                correctionRef = null,
                walletBalanceAfterDisplay = "\u20B916,842",
            ),
        )

        val filtered = when (filter) {
            "credit" -> allEntries.filter { it.direction == TransactionDirection.CREDIT }
            "debit" -> allEntries.filter { it.direction == TransactionDirection.DEBIT }
            "withdraw" -> allEntries.filter { it.entryType == WalletEntryType.WITHDRAWAL }
            else -> allEntries
        }

        return LedgerResponse(
            entries = filtered,
            hasMore = false,
            nextCursor = null,
            totalCount = filtered.size,
        )
    }

    private fun mockDeposit() = DepositResponse(
        balanceDisplay = "\u20B915,000",
        devicesIssued = 75,
        returnPending = 2,
        explainerKey = "deposit.explainer.collateralOnly",
        entries = listOf(
            DepositEntry(
                id = "de_001",
                entryType = DepositEntryType.DEVICE_RETURN_CREDIT,
                typeLabel = "deposit.type.DEVICE_RETURN_CREDIT",
                amountDisplay = "+\u20B9200",
                direction = TransactionDirection.CREDIT,
                occurredAtDisplay = "7 \u0905\u092A\u094D\u0930\u0948\u0932",
                netboxId = "nb_def4567",
                cashStatus = CashStatus.PENDING_SETTLEMENT,
                cashStatusLabel = "Exit pe milega",
                correlationId = null,
            ),
            DepositEntry(
                id = "de_002",
                entryType = DepositEntryType.DAMAGE_CLAIM,
                typeLabel = "deposit.type.DAMAGE_CLAIM",
                amountDisplay = "-\u20B9350",
                direction = TransactionDirection.DEBIT,
                occurredAtDisplay = "5 \u0905\u092A\u094D\u0930\u0948\u0932",
                netboxId = "nb_xyz9999",
                cashStatus = CashStatus.PENDING_SETTLEMENT,
                cashStatusLabel = "Exit pe milega",
                correlationId = null,
            ),
            DepositEntry(
                id = "de_003",
                entryType = DepositEntryType.INITIAL_DEPOSIT,
                typeLabel = "deposit.type.INITIAL_DEPOSIT",
                amountDisplay = "+\u20B915,000",
                direction = TransactionDirection.CREDIT,
                occurredAtDisplay = "15 \u091C\u0928\u0935\u0930\u0940 2026",
                netboxId = null,
                cashStatus = CashStatus.SETTLED,
                cashStatusLabel = "Mil gaya",
                correlationId = null,
            ),
        ),
    )

    private fun mockBankAccount() = BankAccountResponse(
        hasActiveAccount = true,
        bankAccount = BankAccountDetail(
            bankName = "HDFC Bank",
            accountNumberMasked = "**** **** **** 6411",
            accountHolderName = "Annu Kumar",
            ifscCode = "HDFC0001234",
            state = "ACTIVE",
            createdAtDisplay = "15 \u091C\u0928\u0935\u0930\u0940 2026 se",
        ),
    )

    private fun formatPaise(paise: Long): String {
        val rupees = paise / 100
        return "\u20B9${String.format("%,d", rupees)}"
    }

    // --- Debug panel support ---

    private var debugWalletState: WalletState? = null
    private var debugIsAdmin: Boolean? = null
    private var debugHasBank: Boolean? = null
    private var debugBalancePaise: Long? = null
    private var debugCtaMode: String? = null

    fun debugOverride(
        walletState: WalletState,
        isAdmin: Boolean,
        hasBank: Boolean,
        balancePaise: Long,
        ctaMode: String,
    ) {
        debugWalletState = walletState
        debugIsAdmin = isAdmin
        debugHasBank = hasBank
        debugBalancePaise = balancePaise
        debugCtaMode = ctaMode
    }

    fun triggerEvent(eventId: String) {
        when (eventId) {
            "posture_hold" -> debugWalletState = WalletState.HOLD
            "posture_frozen" -> debugWalletState = WalletState.FROZEN
            "posture_active" -> debugWalletState = WalletState.ACTIVE
            "settlement_started" -> debugWalletState = WalletState.SETTLING
            "exit_completed" -> debugWalletState = WalletState.CLOSED
            "bank_verification_failed" -> debugHasBank = false
        }
    }
}
