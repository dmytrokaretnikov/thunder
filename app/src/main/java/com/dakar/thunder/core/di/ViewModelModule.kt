package com.dakar.thunder.core.di

import com.dakar.thunder.core.theme.AppThemeViewModel
import com.dakar.thunder.feature.tasklist.presentation.list.TaskListViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val viewModelModule =
    module {
        viewModel { TaskListViewModel(get(), get()) }
        viewModel { AppThemeViewModel(get()) }
    }
