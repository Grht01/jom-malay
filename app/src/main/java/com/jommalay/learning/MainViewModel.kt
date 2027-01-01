package com.jommalay.learning

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.jommalay.learning.domain.models.AppSettings
import com.jommalay.learning.presentation.voiceReady
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** Prepares the app, and keeps the settings while the activity is recreated. */
class MainViewModel(private val container: AppContainer) : ViewModel() {

    private val _settings = MutableStateFlow<AppSettings?>(null)

    /** Null until the lessons are in the database and the settings have been read. */
    val settings: StateFlow<AppSettings?> = _settings.asStateFlow()

    init {
        viewModelScope.launch {
            container.prepare()
            container.settingsStore.settings.collect { _settings.value = it }
        }
    }

    /** The user may come back on a new day, or after installing a Malay voice. */
    fun resumed() {
        container.progress.refreshToday()
        container.speaker.refresh()
        viewModelScope.launch {
            container.prepare()
            container.progress.prepareChallenge(container.voiceReady())
        }
    }

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory = viewModelFactory {
            initializer { MainViewModel(container) }
        }
    }
}
