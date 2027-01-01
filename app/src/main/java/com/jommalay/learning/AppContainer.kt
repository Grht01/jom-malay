package com.jommalay.learning

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import com.jommalay.learning.data.settings.SettingsStore

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

/**
 * Connects the app's objects by hand, so no dependency injection library is needed.
 * New repositories and services are added here as properties.
 */
class AppContainer(context: Context) {
    val settingsStore = SettingsStore(context.applicationContext.settingsDataStore)
}
