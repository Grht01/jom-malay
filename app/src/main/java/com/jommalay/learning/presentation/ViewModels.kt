package com.jommalay.learning.presentation

import androidx.compose.runtime.Composable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.jommalay.learning.AppContainer
import com.jommalay.learning.LocalContainer
import com.jommalay.learning.services.tts.VoiceStatus
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeoutOrNull

/** Creates a ViewModel that gets its data from the app container. */
@Composable
inline fun <reified VM : ViewModel> appViewModel(key: String? = null, crossinline create: (AppContainer) -> VM): VM {
    val container = LocalContainer.current
    return viewModel(key = key, factory = viewModelFactory { initializer { create(container) } })
}

/** Keeps screen data alive for a short while, so turning the phone does not reload it. */
val WhileVisible: SharingStarted = SharingStarted.WhileSubscribed(stopTimeoutMillis = 5_000)

private const val VOICE_WAIT_MS = 3_000L

/** The speech engine needs a moment to start. If it takes too long, the app goes on without it. */
suspend fun AppContainer.voiceReady(): Boolean {
    withTimeoutOrNull(VOICE_WAIT_MS) { speaker.status.first { it != VoiceStatus.CHECKING } }
    return hasVoice
}
