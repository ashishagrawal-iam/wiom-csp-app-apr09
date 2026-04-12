package com.wiom.csp.core.data.repository.di

import com.wiom.csp.core.data.repository.InstallationRepository
import com.wiom.csp.core.data.repository.RealInstallationRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class InstallationRepositoryModule {
    @Binds
    abstract fun bindInstallationRepository(impl: RealInstallationRepository): InstallationRepository
}
