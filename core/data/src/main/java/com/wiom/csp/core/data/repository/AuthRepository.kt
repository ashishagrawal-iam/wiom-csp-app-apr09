package com.wiom.csp.core.data.repository

import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.wiom.csp.core.data.analytics.AnalyticsTracker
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
    private val analyticsTracker: AnalyticsTracker,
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
        extractCspIdFromJwt(response.accessToken)?.let { sessionManager.cspId = it }
        val fullName = listOfNotNull(response.user.firstName, response.user.lastName)
            .joinToString(" ")
            .ifBlank { null }
        if (fullName != null) sessionManager.cspName = fullName

        setCrashlyticsUser(accountId = response.user.id, name = fullName)
        analyticsTracker.identifyUser(
            userId = response.user.id.toString(),
            name = fullName,
            phone = response.user.phoneNumber,
        )
    }

    override suspend fun loginWithId(userId: String, password: String): Result<Unit> = runCatching {
        val response = authApiService.loginWithId(LoginWithIdRequest(userId = userId, password = password))
        sessionManager.authToken = response.accessToken
        sessionManager.accountId = response.user.id
        extractCspIdFromJwt(response.accessToken)?.let { sessionManager.cspId = it }
        val fullName = listOfNotNull(response.user.firstName, response.user.lastName)
            .joinToString(" ")
            .ifBlank { null }
        if (fullName != null) sessionManager.cspName = fullName

        setCrashlyticsUser(accountId = response.user.id, name = fullName)
        analyticsTracker.identifyUser(
            userId = response.user.id.toString(),
            name = fullName,
            phone = null,
        )
    }

    override fun isLoggedIn(): Boolean = sessionManager.authToken != null

    override fun logout() {
        sessionManager.clearSession()
        clearCrashlyticsUser()
    }

    // ── Crashlytics helpers ──────────────────────────────────────────────────

    private fun setCrashlyticsUser(accountId: Long, name: String?) {
        try {
            val crashlytics = FirebaseCrashlytics.getInstance()
            crashlytics.setUserId(accountId.toString())
            if (name != null) crashlytics.setCustomKey("csp_name", name)
            crashlytics.log("AUTH: user $accountId logged in")
        } catch (_: Exception) {
            // Firebase not initialized on staging — silently skip
        }
    }

    private fun extractCspIdFromJwt(token: String): String? = try {
        val payload = token.split(".").getOrNull(1) ?: return null
        val decoded = android.util.Base64.decode(payload, android.util.Base64.URL_SAFE)
        org.json.JSONObject(String(decoded)).optString("cspId").ifEmpty { null }
    } catch (_: Exception) { null }

    private fun clearCrashlyticsUser() {
        try {
            val crashlytics = FirebaseCrashlytics.getInstance()
            crashlytics.setUserId("")
            crashlytics.log("AUTH: user logged out")
        } catch (_: Exception) {
            // Firebase not initialized on staging — silently skip
        }
    }
}
