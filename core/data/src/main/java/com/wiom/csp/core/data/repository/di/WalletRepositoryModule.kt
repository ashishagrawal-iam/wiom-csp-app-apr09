package com.wiom.csp.core.data.repository.di

import com.wiom.csp.core.data.repository.RealWalletRepository
import com.wiom.csp.core.data.repository.WalletRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class WalletRepositoryModule {
    @Binds
    abstract fun bindWalletRepository(impl: RealWalletRepository): WalletRepository
}
