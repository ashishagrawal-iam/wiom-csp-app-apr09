package com.wiom.csp.core.data.repository.di

import com.wiom.csp.core.data.repository.MockPickupRepository
import com.wiom.csp.core.data.repository.PickupRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object PickupRepositoryModule {

    @Provides
    @Singleton
    fun providePickupRepository(
        mock: MockPickupRepository,
        @Named("isMock") isMock: Boolean,
    ): PickupRepository = mock  // Always mock for now; swap when RealPickupRepository exists
}
