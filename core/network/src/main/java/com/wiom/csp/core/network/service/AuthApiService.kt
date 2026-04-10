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
    @SerialName("phoneNumber") val phoneNumber: String,
)

@Serializable
data class VerifyOtpRequest(
    @SerialName("phoneNumber") val phoneNumber: String,
    @SerialName("otp") val otp: String,
)

@Serializable
data class LoginWithIdRequest(
    @SerialName("userId") val userId: String,
    @SerialName("password") val password: String,
)

@Serializable
data class VerifyOtpResponse(
    @SerialName("token") val token: String? = null,
    @SerialName("cspId") val cspId: String? = null,
    @SerialName("name") val name: String? = null,
)
