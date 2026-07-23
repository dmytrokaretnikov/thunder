package com.dakar.thunder.feature.tasklist.di

import com.dakar.thunder.feature.tasklist.presentation.list.TaskListViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val taskListViewModelModule =
    module {
        viewModel { TaskListViewModel(get(), get()) }
    }
