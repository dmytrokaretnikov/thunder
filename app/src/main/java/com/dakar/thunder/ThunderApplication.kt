package com.dakar.thunder

import android.app.Application
import com.dakar.thunder.core.di.appModules
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin

class ThunderApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidLogger()
            androidContext(this@ThunderApplication)
            modules(appModules)
        }
    }
}
