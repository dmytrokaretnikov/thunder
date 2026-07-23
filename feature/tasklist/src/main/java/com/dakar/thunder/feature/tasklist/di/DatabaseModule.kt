package com.dakar.thunder.feature.tasklist.di

import androidx.room.Room
import com.dakar.thunder.feature.tasklist.data.local.MIGRATION_1_2
import com.dakar.thunder.feature.tasklist.data.local.ThunderDatabase
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val databaseModule =
    module {
        single {
            Room
                .databaseBuilder(androidContext(), ThunderDatabase::class.java, "thunder.db")
                .addMigrations(MIGRATION_1_2)
                .build()
        }
        single { get<ThunderDatabase>().taskDao() }
    }
