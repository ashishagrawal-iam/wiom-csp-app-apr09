package com.wiom.csp.core.data.repository

import com.wiom.csp.core.model.wallet.BankAccountResponse
import com.wiom.csp.core.model.wallet.BankAddRequest
import com.wiom.csp.core.model.wallet.BankAddResponse
import com.wiom.csp.core.model.wallet.DepositResponse
import com.wiom.csp.core.model.wallet.LedgerResponse
import com.wiom.csp.core.model.wallet.TransferResponse
import com.wiom.csp.core.model.wallet.WalletHomeResponse
import com.wiom.csp.core.model.wallet.WithdrawResponse
import kotlinx.coroutines.flow.Flow

/**
 * Wallet repository interface — defines all data operations for the Wallet module.
 * MockWalletRepository provides hardcoded data now.
 * RealWalletRepository will call actual endpoints later — ViewModel and UI stay unchanged.
 */
interface WalletRepository {
    fun getWalletHome(): Flow<Result<WalletHomeResponse>>
    fun getLedger(filter: String, cursor: String?): Flow<Result<LedgerResponse>>
    fun getDeposit(): Flow<Result<DepositResponse>>
    fun getBankAccount(): Flow<Result<BankAccountResponse>>
    suspend fun withdraw(amountPaise: Long): Result<WithdrawResponse>
    suspend fun addBankAccount(request: BankAddRequest): Result<BankAddResponse>
    suspend fun deactivateBankAccount(): Result<Unit>
    suspend fun transferToDeposit(amountPaise: Long): Result<TransferResponse>
}
