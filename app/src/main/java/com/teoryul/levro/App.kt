package com.teoryul.levro

import android.app.Application
import com.teoryul.levro.util.AppUtils.isRelease
import timber.log.Timber

class App : Application() {

    override fun onCreate() {
        super.onCreate()
        enableTimberLogging()
    }

    private fun enableTimberLogging() {
        if (isRelease()) return
        Timber.plant(Timber.DebugTree())
    }
}