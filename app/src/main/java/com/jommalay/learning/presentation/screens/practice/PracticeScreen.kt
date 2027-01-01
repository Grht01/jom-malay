package com.jommalay.learning.presentation.screens.practice

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jommalay.learning.LocalContainer
import com.jommalay.learning.R
import com.jommalay.learning.domain.models.Category
import com.jommalay.learning.domain.models.PracticeMode
import com.jommalay.learning.presentation.components.FilterPill
import com.jommalay.learning.presentation.components.IconBadge
import com.jommalay.learning.presentation.components.JomCard
import com.jommalay.learning.presentation.components.ScreenColumn
import com.jommalay.learning.presentation.components.SectionHeader
import com.jommalay.learning.presentation.components.SectionTitle
import com.jommalay.learning.presentation.components.VoiceHelpDialog
import com.jommalay.learning.presentation.navigation.TopLevelDestination
import com.jommalay.learning.presentation.theme.Spacing
import com.jommalay.learning.services.tts.VoiceStatus

@Composable
fun PracticeScreen(onStart: (PracticeMode, Category?, Boolean) -> Unit, onFlashcards: (Category?) -> Unit) {
    var topicId by rememberSaveable { mutableStateOf<String?>(null) }
    var timed by rememberSaveable { mutableStateOf(false) }
    var showVoiceHelp by rememberSaveable { mutableStateOf(false) }
    val topic = topicId?.let(Category::of)
    val voice by LocalContainer.current.speaker.status.collectAsStateWithLifecycle()

    ScreenColumn(Modifier.testTag(TopLevelDestination.PRACTICE.screenTag)) {
        SectionHeader("Practice", "Latihan", "Go over what you have learned. Ten questions take about three minutes.")
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            SectionTitle("Topic")
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                FilterPill("All topics", topic == null) { topicId = null }
                Category.entries.forEach { FilterPill(it.title, topic == it) { topicId = it.id } }
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
            SectionTitle("Choose an exercise")
            PracticeMode.entries.forEach { mode ->
                val needsVoice = mode == PracticeMode.LISTENING && voice != VoiceStatus.READY
                ModeCard(mode, if (needsVoice) "Needs a Malay voice. Tap to see how to add one" else mode.body) {
                    when {
                        mode == PracticeMode.FLASHCARDS -> onFlashcards(topic)
                        needsVoice -> showVoiceHelp = true
                        else -> onStart(mode, topic, timed && mode == PracticeMode.MATCHING)
                    }
                }
                if (mode == PracticeMode.MATCHING) TimerRow(timed) { timed = it }
            }
        }
    }
    if (showVoiceHelp) VoiceHelpDialog(onDismiss = { showVoiceHelp = false })
}

@Composable
private fun ModeCard(mode: PracticeMode, body: String, onClick: () -> Unit) {
    JomCard(Modifier.testTag("mode_${mode.name}"), onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.lg)) {
            IconBadge(mode.icon)
            Column(Modifier.weight(1f)) {
                Text(mode.title, style = MaterialTheme.typography.titleMedium)
                Text(body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(painterResource(R.drawable.ic_arrow_forward), null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun TimerRow(on: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            "60-second timer for word matching",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )
        Switch(on, onChange, Modifier.testTag("timer").semantics { contentDescription = "60-second timer for word matching" })
    }
}

private val PracticeMode.icon: Int
    get() = when (this) {
        PracticeMode.FLASHCARDS -> R.drawable.ic_style
        PracticeMode.QUIZ -> R.drawable.ic_quiz
        PracticeMode.MATCHING -> R.drawable.ic_match
        PracticeMode.BUILDING -> R.drawable.ic_build
        PracticeMode.FILLING -> R.drawable.ic_fill
        PracticeMode.LISTENING -> R.drawable.ic_hearing
        PracticeMode.TRANSLATION -> R.drawable.ic_translate
    }
