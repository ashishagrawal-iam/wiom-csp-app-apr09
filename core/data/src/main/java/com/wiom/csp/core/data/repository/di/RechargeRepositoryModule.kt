package com.wiom.csp.core.data.repository.di

import com.wiom.csp.core.data.repository.MockRechargeRepository
import com.wiom.csp.core.data.repository.RechargeRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RechargeRepositoryModule {

    @Provides
    @Singleton
    fun provideRechargeRepository(
        mock: MockRechargeRepository,
        @Named("isMock") isMock: Boolean,
    ): RechargeRepository = if (isMock) mock else mock // TODO: replace second mock with RealRechargeRepository when API contracts arrive
}
