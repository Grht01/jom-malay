package com.jommalay.learning

import android.content.Context
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import com.jommalay.learning.data.database.JomMalayDatabase
import com.jommalay.learning.data.repository.ContentRepository
import com.jommalay.learning.data.repository.ProgressRepository
import com.jommalay.learning.data.seed.ContentSeeder
import com.jommalay.learning.data.settings.SettingsStore
import com.jommalay.learning.services.sound.SoundEffects
import com.jommalay.learning.services.tts.MalaySpeaker
import com.jommalay.learning.services.tts.Speaker
import com.jommalay.learning.services.tts.VoiceStatus
import java.time.Clock
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

/**
 * Connects the app's objects by hand, so no dependency injection library is needed.
 * New repositories and services are added here as properties.
 */
class AppContainer(
    context: Context,
    database: JomMalayDatabase = JomMalayDatabase.open(context),
    clock: Clock = Clock.systemDefaultZone(),
) {
    private val seeder = ContentSeeder(database) { path ->
        context.assets.open(path).bufferedReader().use { it.readText() }
    }

    val settingsStore = SettingsStore(context.applicationContext.settingsDataStore)
    val content = ContentRepository(database.contentDao(), database.progressDao())
    val progress = ProgressRepository(database, clock)
    val sounds by lazy { SoundEffects(context) }

    /** Tests replace this to act as a phone with or without a Malay voice. */
    var speaker: Speaker = MalaySpeaker(context)

    val hasVoice: Boolean get() = speaker.status.value == VoiceStatus.READY

    private val preparing = Mutex()

    /** Must finish before the first screen is shown. Very fast when nothing has changed. */
    suspend fun prepare() = preparing.withLock {
        progress.createUserIfNeeded()
        seeder.seedIfNeeded()
    }
}

/** Gives screens access to the container without passing it through every function. */
val LocalContainer = staticCompositionLocalOf<AppContainer> { error("No AppContainer was provided") }
