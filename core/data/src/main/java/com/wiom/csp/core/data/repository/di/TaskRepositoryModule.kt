package com.wiom.csp.core.data.repository.di

import com.wiom.csp.core.data.repository.CachingTaskRepository
import com.wiom.csp.core.data.repository.TaskRepository
import com.wiom.csp.core.data.session.CspProfileSource
import com.wiom.csp.core.data.session.SessionManager
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class TaskRepositoryModule {
    @Binds
    abstract fun bindTaskRepository(impl: CachingTaskRepository): TaskRepository

    @Binds
    abstract fun bindCspProfileSource(impl: SessionManager): CspProfileSource
}
