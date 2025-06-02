package com.teoryul.levro.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.preferencesDataStore

class PreferencesDataStore(private val context: Context) {

    private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = PREFS_DATA_STORE_NAME)

    val ROI_SLIDER_KEY = floatPreferencesKey(PREFS_KEY_ROI_SLIDER)

    operator fun invoke(): DataStore<Preferences> = context.dataStore

    companion object {
        const val PREFS_DATA_STORE_NAME = "user_prefs"
        const val PREFS_KEY_ROI_SLIDER = "roi_slider_scale"
    }
}