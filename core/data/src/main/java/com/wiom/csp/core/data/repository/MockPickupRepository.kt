package com.wiom.csp.core.data.repository

import com.wiom.csp.core.model.pickup.PickupComment
import com.wiom.csp.core.model.pickup.PickupScore
import com.wiom.csp.core.model.pickup.PickupTicket
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MockPickupRepository @Inject constructor() : PickupRepository {

    private val ticketFlow = MutableStateFlow(buildMockTicket())

    override fun getPickupTicket(ticketId: String): Flow<Result<PickupTicket>> {
        Timber.d("[Mock] getPickupTicket: ticketId=$ticketId")
        return ticketFlow.map { Result.success(it) }
    }

    override suspend fun submitPickup(
        ticketId: String,
        frontPhotoUri: String,
        backPhotoUri: String,
    ): Result<Unit> {
        Timber.d("[Mock] submitPickup: ticketId=$ticketId")
        delay(2000)
        return Result.success(Unit)
    }

    override suspend fun retryVerification(ticketId: String): Result<String> {
        Timber.d("[Mock] retryVerification: ticketId=$ticketId")
        delay(1500)
        ticketFlow.value = ticketFlow.value.copy(verificationStatus = "APPROVED", attempts = 0)
        return Result.success("APPROVED")
    }

    override suspend fun addComment(ticketId: String, comment: String): Result<Unit> {
        Timber.d("[Mock] addComment: ticketId=$ticketId comment=$comment")
        val current = ticketFlow.value
        val newComment = PickupComment(
            author = "You",
            text = comment,
            timestamp = "Just now",
            isMe = true,
        )
        ticketFlow.value = current.copy(comments = current.comments + newComment)
        return Result.success(Unit)
    }

    override suspend fun submitCancellationReason(ticketId: String, reason: String): Result<Unit> {
        Timber.d("[Mock] submitCancellationReason: ticketId=$ticketId reason=$reason")
        delay(500)
        return Result.success(Unit)
    }

    override suspend fun getScore(ticketId: String): Result<PickupScore> {
        Timber.d("[Mock] getScore: ticketId=$ticketId")
        return Result.success(PickupScore(balls = 12, runs = 10, strikeRate = 83))
    }

    private fun buildMockTicket(): PickupTicket = PickupTicket(
        id = "PKP-4501",
        status = "IN_PROGRESS",
        verificationStatus = null,
        rejectionReason = null,
        attempts = 0,
        customerName = "Rajesh Kumar",
        customerMobile = "99XX XXX 789",
        customerAddress = "H.No. 45, Sector 3, Gurugram, Haryana 122001",
        deviceId = "WM-RTR-78432",
        createdAt = "14 Apr, 10:30 AM",
        dueDate = "15 Apr, 6:00 PM",
        assigneeName = "Amit Singh",
        assigneeMobile = "98XX XXX 456",
        comments = listOf(
            PickupComment(
                author = "Wiom System",
                text = "Router pickup ticket created. Please collect the device from the customer.",
                timestamp = "14 Apr 10:30 AM",
                isMe = false,
            ),
            PickupComment(
                author = "Rajesh Kumar",
                text = "I will be available after 2 PM today.",
                timestamp = "14 Apr 11:15 AM",
                isMe = false,
            ),
        ),
        frontPhotoUrl = null,
        backPhotoUrl = null,
    )
}
