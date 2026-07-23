package com.dakar.thunder.core.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import com.dakar.thunder.core.theme.AppThemeViewModel
import com.dakar.thunder.core.theme.ThemePreferenceRepository
import com.dakar.thunder.core.token.UserTokenRepository
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "thunder_prefs")

val preferencesModule =
    module {
        single<DataStore<Preferences>> { androidContext().dataStore }
        single { UserTokenRepository(get()) }
        single { ThemePreferenceRepository(get()) }
        viewModel { AppThemeViewModel(get()) }
    }
