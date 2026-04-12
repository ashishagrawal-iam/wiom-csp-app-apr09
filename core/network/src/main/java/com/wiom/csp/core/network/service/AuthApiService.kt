package com.wiom.csp.core.network.service

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import okhttp3.ResponseBody
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApiService {

    @POST("api/auth/send-otp")
    suspend fun sendOtp(@Body request: SendOtpRequest): ResponseBody

    @POST("api/auth/verify-otp")
    suspend fun verifyOtp(@Body request: VerifyOtpRequest): VerifyOtpResponse

    @POST("api/auth/login")
    suspend fun loginWithId(@Body request: LoginWithIdRequest): VerifyOtpResponse
}

@Serializable
data class SendOtpRequest(
    @SerialName("phone_number") val phoneNumber: String,
)

@Serializable
data class VerifyOtpRequest(
    @SerialName("phone_number") val phoneNumber: String,
    @SerialName("otp") val otp: String,
)

@Serializable
data class LoginWithIdRequest(
    @SerialName("user_id") val userId: String,
    @SerialName("password") val password: String,
)

@Serializable
data class VerifyOtpResponse(
    @SerialName("access_token") val accessToken: String,
    @SerialName("expires_in") val expiresIn: Int? = null,
    @SerialName("token_type") val tokenType: String? = null,
    @SerialName("user") val user: AuthUserResponse,
)

@Serializable
data class AuthUserResponse(
    @SerialName("id") val id: Long,
    @SerialName("phone_number") val phoneNumber: String? = null,
    @SerialName("first_name") val firstName: String? = null,
    @SerialName("last_name") val lastName: String? = null,
)
