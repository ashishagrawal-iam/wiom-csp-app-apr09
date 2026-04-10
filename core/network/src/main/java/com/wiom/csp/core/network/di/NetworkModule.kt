package com.wiom.csp.core.network.di

import com.wiom.csp.core.network.BuildConfig
import com.wiom.csp.core.network.service.WalletApiService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    // Hardcoded QA token — will be replaced with SessionManager (see TODO.md #1)
    private const val AUTH_TOKEN =
        "eyJhbGciOiJSUzI1NiJ9.eyJzdWIiOiJyYWh1bC5uaWpoYXdhbkB3aW9tLmluIiwiY3NwSWQiOiJjNWEwMDAwMS0wMDAwLTAwMDAtMDAwMC0wMDAwMDAwMDAwMDEiLCJpZGVudGl0eSI6InJhaHVsLm5pamhhd2FuQHdpb20uaW4iLCJ0ZW5hbnQiOiJwYXJ0bmVyIiwidXNlcklkIjoicmFodWwubmlqaGF3YW5Ad2lvbS5pbiIsInJvbGVzIjpbIk9XTkVSIl0sInR5cGUiOiJVU0VSIiwiaXNzIjoiY3NwLWdhdGV3YXkiLCJleHAiOjE3NzgzMzMzMzUsImlhdCI6MTc3NTc0MTMzNX0.fwQWqQWsjqGAvvzw7MVw35aPi67AxCCmc59Uk0AWXpgWNc0OMa97avL77XajkEwuDXe_UoyyVe3IvsulxQMP89_leH0l7U_pYrvJvb7SE_itTGnaQDLy55HXcsn29SKSavs-iT4o2SctC4kAwJG81UG1xszRFoaE3U2OqmEIFa-MtxTGsWYJ3j_A2Z7QcJEI6PigsSEbPm1EQgW7Om13Ii3_vQI847B07kptTM4L_twK6DsTpPgyYZ5kNghKXbaOzsIivJK_VQxXS2u2DBDSQpDhiEMg7BRz7OrJ6-6A4qgt5hLjkdLDDxVcrLrivhWu2qO_hGdPakXX1f0A5mMi5A"

    @Provides
    @Singleton
    fun provideJson(): Json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
    }

    @Provides
    @Singleton
    fun provideAuthInterceptor(): Interceptor = Interceptor { chain ->
        val request = chain.request().newBuilder()
            .addHeader("Authorization", "Bearer $AUTH_TOKEN")
            .build()
        chain.proceed(request)
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(authInterceptor: Interceptor): OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .addInterceptor(authInterceptor)
        .apply {
            if (BuildConfig.DEBUG) {
                addInterceptor(
                    HttpLoggingInterceptor().apply {
                        level = HttpLoggingInterceptor.Level.BODY
                    }
                )
            }
        }
        .build()

    @Provides
    @Singleton
    fun provideRetrofit(
        client: OkHttpClient,
        json: Json,
        @Named("baseUrl") baseUrl: String,
    ): Retrofit = Retrofit.Builder()
        .baseUrl(baseUrl)
        .client(client)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()

    @Provides
    @Singleton
    fun provideWalletApiService(retrofit: Retrofit): WalletApiService =
        retrofit.create(WalletApiService::class.java)
}
