package com.dakar.thunder

import com.dakar.thunder.core.di.preferencesModule
import com.dakar.thunder.core.di.useCaseModule
import com.dakar.thunder.feature.tasklist.di.databaseModule
import com.dakar.thunder.feature.tasklist.di.networkModule
import com.dakar.thunder.feature.tasklist.di.repositoryModule
import com.dakar.thunder.feature.tasklist.di.taskListViewModelModule

val appModules =
    listOf(
        preferencesModule,
        networkModule,
        databaseModule,
        repositoryModule,
        useCaseModule,
        taskListViewModelModule,
    )
