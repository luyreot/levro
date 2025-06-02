package com.teoryul.levro.di

import com.teoryul.levro.data.PreferencesDataStore
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val dataKoinModule = module {
    single { PreferencesDataStore(androidContext()) }
}