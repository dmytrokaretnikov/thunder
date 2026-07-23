package com.dakar.thunder.di

import androidx.room.Room
import com.dakar.thunder.database.MIGRATION_1_2
import com.dakar.thunder.database.ThunderDatabase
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
