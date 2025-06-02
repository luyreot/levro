package com.teoryul.levro

import android.app.Application
import com.teoryul.levro.di.dataKoinModule
import com.teoryul.levro.di.viewModelKoinModule
import com.teoryul.levro.util.AppUtils.isRelease
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin
import org.koin.core.logger.Level
import timber.log.Timber

class App : Application() {

    override fun onCreate() {
        super.onCreate()
        enableTimberLogging()
        startKoin()
    }

    private fun startKoin() {
        startKoin {
            androidLogger(if (isRelease()) Level.NONE else Level.ERROR)
            androidContext(this@App)

            modules(
                dataKoinModule,
                viewModelKoinModule
            )
        }
    }

    private fun enableTimberLogging() {
        if (isRelease()) return
        Timber.plant(Timber.DebugTree())
    }
}