package com.wiom.csp.core.data.repository

import com.wiom.csp.core.model.recharge.CalculateCommissionResult
import com.wiom.csp.core.model.recharge.PendingClaimsResponse
import com.wiom.csp.core.model.recharge.RechargeCommissionItem
import com.wiom.csp.core.model.recharge.ReleaseCommissionResult
import kotlinx.coroutines.flow.Flow

/**
 * Recharge repository interface — data operations for the Recharge ISP module.
 * MockRechargeRepository provides hardcoded data now.
 * RealRechargeRepository will call actual endpoints later — ViewModel and UI stay unchanged.
 */
interface RechargeRepository {
    fun getPendingClaims(flowType: String = ""): Flow<Result<PendingClaimsResponse>>
    suspend fun calculateCommission(items: List<RechargeCommissionItem>): Result<CalculateCommissionResult>
    suspend fun releaseCommission(items: List<RechargeCommissionItem>): Result<ReleaseCommissionResult>
}
