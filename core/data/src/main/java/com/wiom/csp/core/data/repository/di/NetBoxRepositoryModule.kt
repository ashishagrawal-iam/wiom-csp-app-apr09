package com.wiom.csp.core.data.repository.di

import com.wiom.csp.core.data.repository.NetBoxRepository
import com.wiom.csp.core.data.repository.MockNetBoxRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class NetBoxRepositoryModule {
    @Binds
    abstract fun bindNetBoxRepository(impl: MockNetBoxRepository): NetBoxRepository
}
