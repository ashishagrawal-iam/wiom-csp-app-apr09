package com.wiom.csp.core.data.repository.di

import com.wiom.csp.core.data.repository.InstallationRepository
import com.wiom.csp.core.data.repository.MockInstallationRepository
import com.wiom.csp.core.data.repository.RealInstallationRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object InstallationRepositoryModule {

    @Provides
    @Singleton
    fun provideInstallationRepository(
        real: RealInstallationRepository,
        mock: MockInstallationRepository,
        @Named("isMock") isMock: Boolean,
    ): InstallationRepository = if (isMock) mock else real
}
