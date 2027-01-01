package com.jommalay.learning

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.jommalay.learning.data.settings.SettingsStore
import com.jommalay.learning.domain.models.ThemeMode
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/** Holds the theme while the activity is recreated, so the screen never goes blank in between. */
class MainViewModel(settings: SettingsStore) : ViewModel() {

    /** Null only during the first few milliseconds after the app starts. */
    val themeMode: StateFlow<ThemeMode?> = settings.settings
        .map { it.themeMode }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    companion object {
        fun factory(settings: SettingsStore): ViewModelProvider.Factory = viewModelFactory {
            initializer { MainViewModel(settings) }
        }
    }
}
