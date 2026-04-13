package com.wiom.csp.di

import com.wiom.csp.BuildConfig
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Named

/**
 * Provides app-level config values (from build variants) to other modules via Hilt.
 * core:network reads BASE_URL from here instead of hardcoding.
 */
@Module
@InstallIn(SingletonComponent::class)
object AppConfigModule {

    @Provides
    @Named("baseUrl")
    fun provideBaseUrl(): String = BuildConfig.BASE_URL

    @Provides
    @Named("environment")
    fun provideEnvironment(): String = BuildConfig.ENVIRONMENT

    @Provides
    @Named("isMock")
    fun provideIsMock(): Boolean = BuildConfig.FLAVOR == "mock"
}
