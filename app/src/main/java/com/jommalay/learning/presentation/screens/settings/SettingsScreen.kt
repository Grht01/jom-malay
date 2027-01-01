package com.jommalay.learning.presentation.screens.settings

import android.Manifest
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimeInput
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.selection.toggleable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.jommalay.learning.AppContainer
import com.jommalay.learning.LocalContainer
import com.jommalay.learning.R
import com.jommalay.learning.domain.models.AppSettings
import com.jommalay.learning.domain.models.SpeechSpeed
import com.jommalay.learning.domain.models.ThemeMode
import com.jommalay.learning.domain.models.TranslationMode
import com.jommalay.learning.presentation.LocalSettings
import com.jommalay.learning.presentation.appViewModel
import com.jommalay.learning.presentation.components.BackBar
import com.jommalay.learning.presentation.components.ChoiceRow
import com.jommalay.learning.presentation.components.JomButton
import com.jommalay.learning.presentation.components.JomCard
import com.jommalay.learning.presentation.components.JomDialog
import com.jommalay.learning.presentation.components.ScreenColumn
import com.jommalay.learning.presentation.components.SpeakButton
import com.jommalay.learning.presentation.components.VoiceHelpDialog
import com.jommalay.learning.presentation.theme.Spacing
import com.jommalay.learning.services.reminders.Reminders
import com.jommalay.learning.services.tts.VoiceStatus
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class SettingsViewModel(private val container: AppContainer) : ViewModel() {
    private val store = container.settingsStore

    private fun run(action: suspend () -> Unit) {
        viewModelScope.launch { action() }
    }

    fun setTheme(mode: ThemeMode) = run { store.setThemeMode(mode) }
    fun setTranslation(mode: TranslationMode) = run { store.setTranslation(mode) }
    fun setSpeed(speed: SpeechSpeed) = run { store.setSpeechSpeed(speed) }
    fun setSoundEffects(on: Boolean) = run { store.setSoundEffects(on) }
    fun setAutoPlay(on: Boolean) = run { store.setAutoPlay(on) }
    fun reset() = run {
        container.progress.reset()
        container.progress.prepareChallenge(container.hasVoice)
    }

    fun setReminder(context: android.content.Context, on: Boolean, hour: Int, minute: Int) = run {
        store.setReminder(on, hour, minute)
        Reminders.schedule(context.applicationContext, store.settings.first())
    }
}

@Composable
fun SettingsScreen(onBack: () -> Unit, onAbout: () -> Unit) {
    val viewModel = appViewModel { SettingsViewModel(it) }
    val settings = LocalSettings.current
    var askReset by rememberSaveable { mutableStateOf(false) }
    var resetDone by rememberSaveable { mutableStateOf(false) }
    Column(
        Modifier
            .fillMaxSize()
            .testTag("settings_page"),
    ) {
        BackBar("Settings", onBack)
        ScreenColumn {
            JomCard {
                CardTitle("Translations")
                ChoiceRow(TranslationMode.entries, settings.translation, { it.title }, { "translation_${it.name}" }, viewModel::setTranslation)
            }
            JomCard {
                CardTitle("Appearance")
                ChoiceRow(
                    options = ThemeMode.entries,
                    selected = settings.themeMode,
                    label = {
                        when (it) {
                            ThemeMode.SYSTEM -> "System"
                            ThemeMode.LIGHT -> "Light"
                            ThemeMode.DARK -> "Dark"
                        }
                    },
                    tag = { "theme_${it.name.lowercase()}" },
                    onSelect = viewModel::setTheme,
                )
            }
            SoundCard(settings, viewModel)
            ReminderCard(settings, viewModel)
            JomCard {
                CardTitle("Your data")
                Text(
                    "Everything is stored only on this phone. Resetting deletes your XP, streaks, lessons, badges and favorites. " +
                        "Your name and settings stay.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (resetDone) Text("Progress was reset.", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                JomButton(
                    "Reset learning progress",
                    { askReset = true },
                    Modifier
                        .fillMaxWidth()
                        .testTag("reset"),
                    containerColor = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.onErrorContainer,
                )
            }
            JomCard(onClick = onAbout) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
                    Icon(painterResource(R.drawable.ic_info), null, tint = MaterialTheme.colorScheme.primary)
                    Text("About Jom Malay", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                    Icon(painterResource(R.drawable.ic_arrow_forward), null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
    if (askReset) {
        JomDialog(
            title = "Reset all progress?",
            confirm = "Delete my progress",
            onConfirm = {
                viewModel.reset()
                askReset = false
                resetDone = true
            },
            dismiss = "Keep my progress",
            onDismiss = { askReset = false },
            confirmColor = MaterialTheme.colorScheme.error,
            onConfirmColor = MaterialTheme.colorScheme.onError,
        ) { Text("This cannot be undone.", style = MaterialTheme.typography.bodyLarge) }
    }
}

@Composable
private fun CardTitle(text: String) = Text(text, style = MaterialTheme.typography.titleMedium)

@Composable
private fun SwitchRow(title: String, body: String, on: Boolean, tag: String, onChange: (Boolean) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .toggleable(on, role = Role.Switch, onValueChange = onChange)
            .padding(vertical = Spacing.sm)
            .testTag(tag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.md),
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(on, onCheckedChange = null)
    }
}

@Composable
private fun SoundCard(settings: AppSettings, viewModel: SettingsViewModel) {
    val status by LocalContainer.current.speaker.status.collectAsStateWithLifecycle()
    var showHelp by rememberSaveable { mutableStateOf(false) }
    JomCard {
        CardTitle("Sound and pronunciation")
        SwitchRow("Sound effects", "Short sounds for right and wrong answers", settings.soundEffects, "sound_effects", viewModel::setSoundEffects)
        SwitchRow("Play new words", "Say each new word as soon as it appears", settings.autoPlay, "auto_play", viewModel::setAutoPlay)
        Text("Speech speed", style = MaterialTheme.typography.titleSmall)
        ChoiceRow(SpeechSpeed.entries, settings.speechSpeed, { it.title }, { "speed_${it.name}" }, viewModel::setSpeed)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
            Column(Modifier.weight(1f)) {
                Text("Malay voice", style = MaterialTheme.typography.titleSmall)
                Text(
                    when (status) {
                        VoiceStatus.READY -> "Installed and works offline"
                        VoiceStatus.CHECKING -> "Checking your phone"
                        VoiceStatus.MISSING -> "Not installed on this phone"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (status == VoiceStatus.READY) SpeakButton("Selamat datang ke Malaysia") else TextButton({ showHelp = true }) { Text("Add voice") }
        }
    }
    if (showHelp) VoiceHelpDialog { showHelp = false }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReminderCard(settings: AppSettings, viewModel: SettingsViewModel) {
    val context = LocalContext.current
    var refused by rememberSaveable { mutableStateOf(false) }
    var pickTime by rememberSaveable { mutableStateOf(false) }
    fun save(on: Boolean, hour: Int = settings.reminderHour, minute: Int = settings.reminderMinute) =
        viewModel.setReminder(context, on, hour, minute)

    // Android 13 and newer ask the user. This happens only when the switch is turned on.
    val askPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { allowed ->
        refused = !allowed
        if (allowed) save(on = true)
    }
    JomCard {
        CardTitle("Daily reminder")
        SwitchRow("Remind me to study", "Comes from your phone, not the internet", settings.reminderOn, "reminder") { on ->
            when {
                !on -> save(on = false)
                Reminders.hasPermission(context) -> save(on = true)
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU -> askPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
        if (refused && !settings.reminderOn) {
            Text(
                "Notifications are turned off for this app. Everything else keeps working.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            TextButton({
                context.startActivity(
                    Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName),
                )
            }) { Text("Open notification settings") }
        }
        if (settings.reminderOn) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Time: %02d:%02d".format(settings.reminderHour, settings.reminderMinute),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f),
                )
                TextButton({ pickTime = true }) { Text("Change") }
            }
        }
    }
    if (pickTime) {
        val time = rememberTimePickerState(settings.reminderHour, settings.reminderMinute, is24Hour = true)
        JomDialog(
            title = "Reminder time",
            confirm = "Save",
            onConfirm = {
                save(on = true, hour = time.hour, minute = time.minute)
                pickTime = false
            },
            dismiss = "Cancel",
            onDismiss = { pickTime = false },
        ) { TimeInput(time, Modifier.align(Alignment.CenterHorizontally)) }
    }
}
