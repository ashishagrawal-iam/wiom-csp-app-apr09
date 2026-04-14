package com.wiom.csp.core.model.recharge

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Domain models for the Recharge ISP feature (standard flow).
 * These are clean domain models — when API contracts arrive,
 * DTOs will be mapped to these in the data layer.
 */

// ── Recharge Customer ──

data class RechargeCustomer(
    val accountId: Int = 0,
    val installerUserId: Int = 0,
    val lcoAccountId: Int = 0,
    val nasId: Int = 0,
    val fdmId: Int = 0,
    val deviceId: String = "",
    val firmware: String = "",
    val customerName: String = "",
    val customerPhone: String = "",
    val address: String = "",
    val identifier: String = "",
    val wanType: String = "",
    val lcoName: String = "",
    val phase: String = "",
    val routerState: String = "",
    val wgStatus: Int = 0,
    val speedLimit: Int = 0,
    val timePlanMonths: Int = 0,
    val addedTime: String = "",
    val modifiedTime: String = "",
    val lastPingTime: String = "",
    val rechargeTicketId: Int = 0,
    val rechargeRequestId: Int = 0,
    val customerId: Int = 0,
    val status: RechargeStatus = RechargeStatus.UNKNOWN,
    val fixedIncentive: Double = 0.0,
    val rechargeProofImageUrl: String = "",
    val isMigratedFrom50To100: Boolean = false,
    val newSpeedLimit: Int = 0,
    val executionId: Long = 0L,
    val isChecked: Boolean = false,
)

@Serializable
enum class RechargeStatus(val value: String) {
    @SerialName("PENDING") PENDING("PENDING"),
    @SerialName("IN_PROGRESS") IN_PROGRESS("IN_PROGRESS"),
    @SerialName("FAILED") FAILED("FAILED"),
    @SerialName("SUCCESS") SUCCESS("SUCCESS"),
    @SerialName("UNKNOWN") UNKNOWN("UNKNOWN");

    companion object {
        fun fromString(value: String): RechargeStatus =
            entries.firstOrNull { it.value == value } ?: UNKNOWN
    }
}

// ── Recharge Config (proof settings from server) ──

data class RechargeConfig(
    val rechargeProofDate: String? = null,
    val rechargeProofEnabled: Boolean = false,
    val rechargeProofVideoUrl: String? = null,
)

// ── Pending Claims Response ──

data class PendingClaimsResponse(
    val customers: List<RechargeCustomer> = emptyList(),
    val config: RechargeConfig = RechargeConfig(),
)

// ── Commission Models ──

data class CalculateCommissionResult(
    val amount: Double = 0.0,
    val status: Int = -1,
    val message: String = "",
) {
    val isSuccess: Boolean get() = status == 0
}

data class ReleaseCommissionResult(
    val amount: Double = 0.0,
    val status: Int = -1,
    val message: String = "",
) {
    val isSuccess: Boolean get() = status == 0
}

// ── Commission Request Item ──

data class RechargeCommissionItem(
    val nasId: Int,
    val fdmId: Int,
    val rechargeTicketId: Int,
)
