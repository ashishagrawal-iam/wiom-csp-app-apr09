package com.wiom.csp.core.logging

import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object WiomLogModule {

    @Provides
    @Singleton
    fun provideWiomLogConfig(): WiomLogConfig = WiomLogConfig()

    @Provides
    @Singleton
    fun provideWiomLogGate(): WiomLogGate = RcLogGate(FirebaseRemoteConfig.getInstance())
}
