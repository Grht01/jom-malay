package com.jommalay.learning.data.settings

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.jommalay.learning.domain.models.AppSettings
import com.jommalay.learning.domain.models.SpeechSpeed
import com.jommalay.learning.domain.models.ThemeMode
import com.jommalay.learning.domain.models.TranslationMode
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

/** Lightweight settings. Learning progress never goes here, it belongs in the database. */
class SettingsStore(private val dataStore: DataStore<Preferences>) {

    val settings: Flow<AppSettings> = dataStore.data
        // If the file cannot be read, use the defaults instead of crashing.
        .catch { error -> if (error is IOException) emit(emptyPreferences()) else throw error }
        .map { saved ->
            val defaults = AppSettings()
            AppSettings(
                themeMode = ThemeMode.fromSaved(saved[THEME_MODE]),
                translation = TranslationMode.fromSaved(saved[TRANSLATION]),
                speechSpeed = SpeechSpeed.fromSaved(saved[SPEECH_SPEED]),
                soundEffects = saved[SOUND_EFFECTS] ?: defaults.soundEffects,
                autoPlay = saved[AUTO_PLAY] ?: defaults.autoPlay,
                dailyGoal = saved[DAILY_GOAL]?.takeIf { it in AppSettings.DAILY_GOALS } ?: defaults.dailyGoal,
                reminderOn = saved[REMINDER_ON] ?: defaults.reminderOn,
                reminderHour = saved[REMINDER_HOUR] ?: defaults.reminderHour,
                reminderMinute = saved[REMINDER_MINUTE] ?: defaults.reminderMinute,
            )
        }
        .distinctUntilChanged()

    suspend fun setThemeMode(mode: ThemeMode) = save { it[THEME_MODE] = mode.name }

    suspend fun setTranslation(mode: TranslationMode) = save { it[TRANSLATION] = mode.name }

    suspend fun setSpeechSpeed(speed: SpeechSpeed) = save { it[SPEECH_SPEED] = speed.name }

    suspend fun setSoundEffects(on: Boolean) = save { it[SOUND_EFFECTS] = on }

    suspend fun setAutoPlay(on: Boolean) = save { it[AUTO_PLAY] = on }

    suspend fun setDailyGoal(xp: Int) = save { it[DAILY_GOAL] = xp }

    suspend fun setReminder(on: Boolean, hour: Int, minute: Int) = save {
        it[REMINDER_ON] = on
        it[REMINDER_HOUR] = hour
        it[REMINDER_MINUTE] = minute
    }

    private suspend fun save(change: (androidx.datastore.preferences.core.MutablePreferences) -> Unit) {
        dataStore.edit { change(it) }
    }

    private companion object {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val TRANSLATION = stringPreferencesKey("translation")
        val SPEECH_SPEED = stringPreferencesKey("speech_speed")
        val SOUND_EFFECTS = booleanPreferencesKey("sound_effects")
        val AUTO_PLAY = booleanPreferencesKey("auto_play")
        val DAILY_GOAL = intPreferencesKey("daily_goal")
        val REMINDER_ON = booleanPreferencesKey("reminder_on")
        val REMINDER_HOUR = intPreferencesKey("reminder_hour")
        val REMINDER_MINUTE = intPreferencesKey("reminder_minute")
    }
}
