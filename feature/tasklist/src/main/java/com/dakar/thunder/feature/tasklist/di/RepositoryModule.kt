package com.dakar.thunder.feature.tasklist.di

import com.dakar.thunder.core.domain.repository.TaskRepository
import com.dakar.thunder.feature.tasklist.data.TaskRepositoryImpl
import org.koin.dsl.module

val repositoryModule =
    module {
        single<TaskRepository> { TaskRepositoryImpl(get(), get(), get()) }
    }
