package com.dakar.thunder.core.di

import com.dakar.thunder.core.domain.usecase.CreateTaskUseCase
import com.dakar.thunder.core.domain.usecase.DeleteTaskUseCase
import com.dakar.thunder.core.domain.usecase.ObserveTasksUseCase
import com.dakar.thunder.core.domain.usecase.RefreshTasksUseCase
import com.dakar.thunder.core.domain.usecase.SetTaskDoneUseCase
import com.dakar.thunder.core.domain.usecase.TaskUseCases
import com.dakar.thunder.core.domain.usecase.UpdateTaskUseCase
import org.koin.dsl.module

val useCaseModule =
    module {
        factory { ObserveTasksUseCase(get()) }
        factory { RefreshTasksUseCase(get()) }
        factory { CreateTaskUseCase(get()) }
        factory { SetTaskDoneUseCase(get()) }
        factory { UpdateTaskUseCase(get()) }
        factory { DeleteTaskUseCase(get()) }
        factory { TaskUseCases(get(), get(), get(), get(), get(), get()) }
    }
