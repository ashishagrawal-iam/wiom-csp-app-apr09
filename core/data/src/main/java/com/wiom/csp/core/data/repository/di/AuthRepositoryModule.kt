package com.wiom.csp.core.data.repository.di

import com.wiom.csp.core.data.repository.AuthRepository
import com.wiom.csp.core.data.repository.RealAuthRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class AuthRepositoryModule {
    @Binds
    abstract fun bindAuthRepository(impl: RealAuthRepository): AuthRepository
}
