package com.wiom.csp.core.data.repository

import com.wiom.csp.core.model.pickup.PickupTicket
import com.wiom.csp.core.model.pickup.PickupScore
import kotlinx.coroutines.flow.Flow

/**
 * Data contract for the router pickup module.
 * Each method returns [Result] for uniform success/failure handling.
 */
interface PickupRepository {
    fun getPickupTicket(ticketId: String): Flow<Result<PickupTicket>>
    suspend fun submitPickup(ticketId: String, frontPhotoUri: String, backPhotoUri: String): Result<Unit>
    suspend fun retryVerification(ticketId: String): Result<String>
    suspend fun addComment(ticketId: String, comment: String): Result<Unit>
    suspend fun submitCancellationReason(ticketId: String, reason: String): Result<Unit>
    suspend fun getScore(ticketId: String): Result<PickupScore>
}
