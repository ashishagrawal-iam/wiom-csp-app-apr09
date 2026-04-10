package com.wiom.csp.core.data.repository

import com.wiom.csp.core.data.session.SessionManager
import com.wiom.csp.core.network.service.AuthApiService
import com.wiom.csp.core.network.service.LoginWithIdRequest
import com.wiom.csp.core.network.service.SendOtpRequest
import com.wiom.csp.core.network.service.VerifyOtpRequest
import javax.inject.Inject
import javax.inject.Singleton

interface AuthRepository {
    suspend fun sendOtp(phoneNumber: String): Result<Unit>
    suspend fun verifyOtp(phoneNumber: String, otp: String): Result<Unit>
    suspend fun loginWithId(userId: String, password: String): Result<Unit>
    fun isLoggedIn(): Boolean
    fun logout()
}

@Singleton
class RealAuthRepository @Inject constructor(
    private val authApiService: AuthApiService,
    private val sessionManager: SessionManager,
) : AuthRepository {

    override suspend fun sendOtp(phoneNumber: String): Result<Unit> = runCatching {
        authApiService.sendOtp(SendOtpRequest(phoneNumber = phoneNumber)).close()
    }

    override suspend fun verifyOtp(phoneNumber: String, otp: String): Result<Unit> = runCatching {
        val response = authApiService.verifyOtp(
            VerifyOtpRequest(phoneNumber = phoneNumber, otp = otp)
        )
        sessionManager.authToken = response.accessToken
        sessionManager.accountId = response.user.id
        val fullName = listOfNotNull(response.user.firstName, response.user.lastName)
            .joinToString(" ")
            .ifBlank { null }
        if (fullName != null) sessionManager.cspName = fullName
    }

    override suspend fun loginWithId(userId: String, password: String): Result<Unit> = runCatching {
        val response = authApiService.loginWithId(LoginWithIdRequest(userId = userId, password = password))
        sessionManager.authToken = response.accessToken
        sessionManager.accountId = response.user.id
        val fullName = listOfNotNull(response.user.firstName, response.user.lastName)
            .joinToString(" ")
            .ifBlank { null }
        if (fullName != null) sessionManager.cspName = fullName
    }

    override fun isLoggedIn(): Boolean = sessionManager.authToken != null

    override fun logout() = sessionManager.clearSession()
}
