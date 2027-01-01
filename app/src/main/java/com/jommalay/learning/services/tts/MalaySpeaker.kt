package com.jommalay.learning.services.tts

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import java.util.Locale
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class VoiceStatus { CHECKING, READY, MISSING }

/** Reads Malay aloud. An interface, so tests can run with and without a voice. */
interface Speaker {
    val status: StateFlow<VoiceStatus>

    /** The text being spoken right now, or null. */
    val speaking: StateFlow<String?>

    fun speak(text: String, rate: Float)
    fun stop()

    /** Looks for a Malay voice again, for example after the user installed one. */
    fun refresh()
}

/**
 * Uses the phone's own text-to-speech. Only a real Malay voice that works offline is accepted:
 * an English or Indonesian voice would teach the wrong sounds. Nothing here may crash the app,
 * because some phones have a broken speech engine or none at all.
 */
class MalaySpeaker(private val context: Context) : Speaker {

    private val _status = MutableStateFlow(VoiceStatus.CHECKING)
    override val status: StateFlow<VoiceStatus> = _status.asStateFlow()

    private val _speaking = MutableStateFlow<String?>(null)
    override val speaking: StateFlow<String?> = _speaking.asStateFlow()

    private var engine: TextToSpeech? = null

    init {
        start()
    }

    private fun start() {
        engine = runCatching { TextToSpeech(context.applicationContext, ::onReady) }.getOrNull()
        if (engine == null) _status.value = VoiceStatus.MISSING
    }

    private fun onReady(result: Int) {
        val ready = result == TextToSpeech.SUCCESS && runCatching { chooseVoice() }.getOrDefault(false)
        if (ready) engine?.setOnUtteranceProgressListener(Listener())
        _status.value = if (ready) VoiceStatus.READY else VoiceStatus.MISSING
    }

    private fun chooseVoice(): Boolean {
        val tts = engine ?: return false
        val voices = tts.voices.orEmpty().filter { it.isMalay() }
        val offline = voices.filter { it.isInstalled() && !it.isNetworkConnectionRequired }
        val best = offline.maxWithOrNull(compareBy({ it.locale.country in MALAYSIA }, { it.quality }))
        if (best != null) return tts.setVoice(best) == TextToSpeech.SUCCESS
        // Some older engines support Malay but do not list their voices.
        return voices.isEmpty() && tts.setLanguage(MALAY) >= TextToSpeech.LANG_COUNTRY_AVAILABLE
    }

    private fun Voice.isMalay() = locale.language in setOf("ms", "msa", "may")

    private fun Voice.isInstalled() = TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED !in features.orEmpty()

    override fun speak(text: String, rate: Float) {
        if (_status.value != VoiceStatus.READY) return
        runCatching {
            engine?.setSpeechRate(rate)
            engine?.speak(text, TextToSpeech.QUEUE_FLUSH, Bundle(), text)
        }
    }

    override fun stop() {
        runCatching { engine?.stop() }
        _speaking.value = null
    }

    override fun refresh() {
        if (_status.value == VoiceStatus.READY) return
        runCatching { engine?.shutdown() }
        start()
    }

    private inner class Listener : UtteranceProgressListener() {
        override fun onStart(utteranceId: String?) {
            _speaking.value = utteranceId
        }

        override fun onDone(utteranceId: String?) = finished(utteranceId)

        override fun onStop(utteranceId: String?, interrupted: Boolean) = finished(utteranceId)

        @Deprecated("Android still calls this on some engines")
        override fun onError(utteranceId: String?) = finished(utteranceId)

        override fun onError(utteranceId: String?, errorCode: Int) = finished(utteranceId)

        private fun finished(utteranceId: String?) {
            if (_speaking.value == utteranceId) _speaking.value = null
        }
    }

    companion object {
        private val MALAY = Locale.forLanguageTag("ms-MY")
        private val MALAYSIA = setOf("MY", "MYS")

        /** Opens the phone's text-to-speech settings, or its main settings if there is no such page. */
        fun openVoiceSettings(context: Context) {
            val pages = listOf(Intent("com.android.settings.TTS_SETTINGS"), Intent(Settings.ACTION_SETTINGS))
            pages.firstOrNull { page ->
                runCatching { context.startActivity(page.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }.isSuccess
            }
        }
    }
}
