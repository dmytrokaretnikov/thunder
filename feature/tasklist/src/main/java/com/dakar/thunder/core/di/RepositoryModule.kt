package com.dakar.thunder.core.di

import com.dakar.thunder.feature.tasklist.data.TaskRepositoryImpl
import com.dakar.thunder.feature.tasklist.domain.repository.TaskRepository
import org.koin.dsl.module

val repositoryModule =
    module {
        single<TaskRepository> { TaskRepositoryImpl(get(), get(), get()) }
    }
