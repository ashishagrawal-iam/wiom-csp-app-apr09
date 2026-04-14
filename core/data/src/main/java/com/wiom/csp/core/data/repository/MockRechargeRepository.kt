package com.wiom.csp.core.data.repository

import com.wiom.csp.core.model.recharge.CalculateCommissionResult
import com.wiom.csp.core.model.recharge.PendingClaimsResponse
import com.wiom.csp.core.model.recharge.RechargeCommissionItem
import com.wiom.csp.core.model.recharge.RechargeConfig
import com.wiom.csp.core.model.recharge.RechargeCustomer
import com.wiom.csp.core.model.recharge.RechargeStatus
import com.wiom.csp.core.model.recharge.ReleaseCommissionResult
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Mock implementation of RechargeRepository.
 * Returns hardcoded data simulating pending recharge claims.
 * Will be replaced by RealRechargeRepository when API contracts arrive.
 */
@Singleton
class MockRechargeRepository @Inject constructor() : RechargeRepository {

    override fun getPendingClaims(flowType: String): Flow<Result<PendingClaimsResponse>> = flow {
        delay(400)
        emit(Result.success(mockPendingClaims()))
    }

    override suspend fun calculateCommission(items: List<RechargeCommissionItem>): Result<CalculateCommissionResult> {
        delay(300)
        val totalIncentive = items.size * 25.0
        return Result.success(
            CalculateCommissionResult(
                amount = totalIncentive,
                status = 0,
                message = "Commission calculated successfully",
            )
        )
    }

    override suspend fun releaseCommission(items: List<RechargeCommissionItem>): Result<ReleaseCommissionResult> {
        delay(500)
        val totalIncentive = items.size * 25.0
        return Result.success(
            ReleaseCommissionResult(
                amount = totalIncentive,
                status = 0,
                message = "Commission released successfully",
            )
        )
    }

    private fun mockPendingClaims(): PendingClaimsResponse {
        return PendingClaimsResponse(
            customers = listOf(
                RechargeCustomer(
                    accountId = 1001,
                    nasId = 501,
                    fdmId = 201,
                    deviceId = "WM-D-78901",
                    customerName = "Rajesh Kumar",
                    customerPhone = "9876543210",
                    address = "45, MG Road, Sector 12, Noida",
                    identifier = "WIOM-1001",
                    lcoName = "Shree Net Services",
                    phase = "Phase 2",
                    routerState = "ONLINE",
                    speedLimit = 100,
                    timePlanMonths = 1,
                    addedTime = "2026-04-10T10:30:00Z",
                    rechargeTicketId = 3001,
                    rechargeRequestId = 4001,
                    customerId = 5001,
                    status = RechargeStatus.PENDING,
                    fixedIncentive = 25.0,
                ),
                RechargeCustomer(
                    accountId = 1002,
                    nasId = 502,
                    fdmId = 202,
                    deviceId = "WM-D-78902",
                    customerName = "Sunil Sharma",
                    customerPhone = "9876543211",
                    address = "12, Gandhi Nagar, Ghaziabad",
                    identifier = "WIOM-1002",
                    lcoName = "Fast Connect",
                    phase = "Phase 1",
                    routerState = "ONLINE",
                    speedLimit = 50,
                    timePlanMonths = 3,
                    addedTime = "2026-04-09T14:15:00Z",
                    rechargeTicketId = 3002,
                    rechargeRequestId = 4002,
                    customerId = 5002,
                    status = RechargeStatus.PENDING,
                    fixedIncentive = 25.0,
                ),
                RechargeCustomer(
                    accountId = 1003,
                    nasId = 503,
                    fdmId = 203,
                    deviceId = "WM-D-78903",
                    customerName = "Priya Verma",
                    customerPhone = "9876543212",
                    address = "78, Lal Bagh, Greater Noida",
                    identifier = "WIOM-1003",
                    lcoName = "Shree Net Services",
                    phase = "Phase 3",
                    routerState = "OFFLINE",
                    speedLimit = 100,
                    timePlanMonths = 1,
                    addedTime = "2026-04-08T09:00:00Z",
                    modifiedTime = "2026-04-12T18:00:00Z",
                    rechargeTicketId = 3003,
                    rechargeRequestId = 4003,
                    customerId = 5003,
                    status = RechargeStatus.PENDING,
                    fixedIncentive = 25.0,
                    isMigratedFrom50To100 = true,
                    newSpeedLimit = 100,
                ),
                RechargeCustomer(
                    accountId = 1004,
                    nasId = 504,
                    fdmId = 204,
                    deviceId = "WM-D-78904",
                    customerName = "Amit Yadav",
                    customerPhone = "9876543213",
                    address = "34, Nehru Place, Delhi",
                    identifier = "WIOM-1004",
                    lcoName = "City Broadband",
                    phase = "Phase 2",
                    routerState = "ONLINE",
                    speedLimit = 100,
                    timePlanMonths = 6,
                    addedTime = "2026-04-11T11:45:00Z",
                    rechargeTicketId = 3004,
                    rechargeRequestId = 4004,
                    customerId = 5004,
                    status = RechargeStatus.PENDING,
                    fixedIncentive = 25.0,
                ),
            ),
            config = RechargeConfig(
                rechargeProofDate = "2026-05-01",
                rechargeProofEnabled = true,
                rechargeProofVideoUrl = "https://www.youtube.com/watch?v=example",
            ),
        )
    }
}
