package com.dakar.thunder

import com.dakar.thunder.core.di.databaseModule
import com.dakar.thunder.core.di.networkModule
import com.dakar.thunder.core.di.preferencesModule
import com.dakar.thunder.core.di.repositoryModule
import com.dakar.thunder.core.di.taskListViewModelModule

val appModules =
    listOf(
        preferencesModule,
        networkModule,
        databaseModule,
        repositoryModule,
        taskListViewModelModule,
    )
