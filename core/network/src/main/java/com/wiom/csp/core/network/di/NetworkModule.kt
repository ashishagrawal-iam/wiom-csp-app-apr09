package com.wiom.csp.core.network.di

import android.content.Context
import com.wiom.csp.core.network.BuildConfig
import com.wiom.csp.core.network.service.AuthApiService
import com.wiom.csp.core.network.service.HomeApiService
import com.wiom.csp.core.network.service.InstallationApiService
import com.wiom.csp.core.network.service.NetBoxApiService
import com.wiom.csp.core.network.service.RestoreApiService
import com.wiom.csp.core.network.service.WalletApiService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import com.chuckerteam.chucker.api.ChuckerInterceptor
import com.wiom.csp.core.network.interceptor.IdempotencyInterceptor

import android.content.SharedPreferences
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

    @Provides
    @Singleton
    fun provideJson(): Json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
    }

    @Provides
    @Singleton
    @Named("session")
    fun provideSessionPrefs(@ApplicationContext context: Context): SharedPreferences =
        context.getSharedPreferences("session", Context.MODE_PRIVATE)

    // Token is read fresh on every request so token rotation is picked up without restart.
    @Provides
    @Singleton
    fun provideAuthInterceptor(@Named("session") prefs: SharedPreferences): Interceptor = Interceptor { chain ->
        val token = prefs.getString("auth_token", null)
        val builder = chain.request().newBuilder()
        if (token != null) {
            builder.addHeader("Authorization", "Bearer $token")
        }
        chain.proceed(builder.build())
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(
        authInterceptor: Interceptor,
        @ApplicationContext context: Context,
    ): OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .addInterceptor(authInterceptor)
        .addInterceptor(IdempotencyInterceptor())
        .apply {
            if (BuildConfig.DEBUG) {
                addInterceptor(ChuckerInterceptor.Builder(context).build())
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

    @Provides
    @Singleton
    fun provideAuthApiService(retrofit: Retrofit): AuthApiService =
        retrofit.create(AuthApiService::class.java)

    @Provides
    @Singleton
    fun provideNetBoxApiService(retrofit: Retrofit): NetBoxApiService =
        retrofit.create(NetBoxApiService::class.java)

    @Provides
    @Singleton
    fun provideHomeApiService(retrofit: Retrofit): HomeApiService =
        retrofit.create(HomeApiService::class.java)

    @Provides
    @Singleton
    fun provideRestoreApiService(retrofit: Retrofit): RestoreApiService =
        retrofit.create(RestoreApiService::class.java)

    @Provides
    @Singleton
    fun provideInstallationApiService(retrofit: Retrofit): InstallationApiService =
        retrofit.create(InstallationApiService::class.java)
}
