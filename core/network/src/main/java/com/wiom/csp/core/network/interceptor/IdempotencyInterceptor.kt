package com.wiom.csp.core.network.interceptor

import okhttp3.Interceptor
import okhttp3.Response
import java.util.UUID

/**
 * Automatically injects a unique X-Idempotency-Key UUID on every POST request.
 *
 * The backend requires this header on all mutating wallet endpoints (withdraw,
 * bank-account, transfer, deactivate) to prevent duplicate submissions.
 * Generating a fresh UUID per call is correct here — each tap is a new operation.
 */
class IdempotencyInterceptor : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        if (request.method != "POST") return chain.proceed(request)

        val idempotencyKey = UUID.randomUUID().toString()
        val newRequest = request.newBuilder()
            .addHeader("X-Idempotency-Key", idempotencyKey)
            .build()
        return chain.proceed(newRequest)
    }
}
