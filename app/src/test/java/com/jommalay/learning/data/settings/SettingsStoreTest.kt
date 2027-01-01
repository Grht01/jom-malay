package com.jommalay.learning.data.settings

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.jommalay.learning.domain.models.ThemeMode
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class SettingsStoreTest {

    @get:Rule
    val folder = TemporaryFolder()

    @Test
    fun `a new install follows the system theme`() = withStore { store ->
        assertEquals(ThemeMode.SYSTEM, store.themeMode.first())
    }

    @Test
    fun `the chosen theme is still there after the app restarts`() {
        withStore { it.setThemeMode(ThemeMode.DARK) }
        // A second store on the same file stands in for a restarted app.
        withStore { assertEquals(ThemeMode.DARK, it.themeMode.first()) }
    }

    private fun withStore(block: suspend (SettingsStore) -> Unit) = runBlocking {
        val job = Job()
        val dataStore = PreferenceDataStoreFactory.create(scope = CoroutineScope(Dispatchers.IO + job)) {
            File(folder.root, "settings.preferences_pb")
        }
        block(SettingsStore(dataStore))
        job.cancelAndJoin()
    }
}
