package com.teoryul.vevroiline

import android.app.Application
import com.teoryul.vevroiline.util.AppUtils.isRelease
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