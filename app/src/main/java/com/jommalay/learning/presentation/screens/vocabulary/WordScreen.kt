package com.jommalay.learning.presentation.screens.vocabulary

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.jommalay.learning.AppContainer
import com.jommalay.learning.domain.models.WordItem
import com.jommalay.learning.domain.usecases.WordRules
import com.jommalay.learning.presentation.LocalSettings
import com.jommalay.learning.presentation.WhileVisible
import com.jommalay.learning.presentation.appViewModel
import com.jommalay.learning.presentation.components.BackBar
import com.jommalay.learning.presentation.components.FavoriteButton
import com.jommalay.learning.presentation.components.JomCard
import com.jommalay.learning.presentation.components.JomProgressBar
import com.jommalay.learning.presentation.components.Pill
import com.jommalay.learning.presentation.components.ScreenColumn
import com.jommalay.learning.presentation.components.SpeakButtons
import com.jommalay.learning.presentation.components.Translation
import com.jommalay.learning.presentation.components.icon
import com.jommalay.learning.presentation.screens.lesson.LessonExample
import com.jommalay.learning.presentation.screens.practice.LearnedButton
import com.jommalay.learning.presentation.theme.Spacing
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class WordViewModel(private val wordId: String, private val container: AppContainer) : ViewModel() {
    val item = container.content.words.map { words -> words.firstOrNull { it.word.id == wordId } }
        .stateIn(viewModelScope, WhileVisible, null)

    fun opened() {
        viewModelScope.launch { container.progress.markStudied(wordId) }
    }

    fun toggleFavorite(item: WordItem) {
        viewModelScope.launch { container.progress.setFavorite(wordId, !item.favorite) }
    }

    fun toggleLearned(item: WordItem) {
        viewModelScope.launch { container.progress.setLearned(wordId, !item.learned) }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WordScreen(wordId: String, onBack: () -> Unit) {
    val viewModel = appViewModel(key = wordId) { WordViewModel(wordId, it) }
    val loaded by viewModel.item.collectAsStateWithLifecycle()
    LaunchedEffect(wordId) { viewModel.opened() }
    Column(
        Modifier
            .fillMaxSize()
            .testTag("word_page"),
    ) {
        BackBar("Word", onBack) { loaded?.let { FavoriteButton(it.favorite, { viewModel.toggleFavorite(it) }) } }
        val item = loaded ?: return@Column
        ScreenColumn {
            JomCard {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .padding(vertical = Spacing.md),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(Spacing.md),
                ) {
                    Text(item.word.malay, style = MaterialTheme.typography.headlineLarge, textAlign = TextAlign.Center)
                    Text(item.word.pronunciation, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                    SpeakButtons(item.word.malay)
                    Translation(
                        item.word.english,
                        item.word.bengali,
                        LocalSettings.current.translation,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(Spacing.sm), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                        Pill(item.word.category.title, icon = item.word.category.icon)
                        Pill(item.word.level.title)
                    }
                }
            }
            LessonExample(item.word)
            JomCard {
                Text(if (item.learned) "You know this word" else "Your progress", style = MaterialTheme.typography.titleMedium)
                if (!item.learned) {
                    JomProgressBar(item.rightSessions / WordRules.SESSIONS_TO_LEARN.toFloat())
                    Text(
                        "Right in ${item.rightSessions} of ${WordRules.SESSIONS_TO_LEARN} sessions. After the third, it counts as learned.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                LearnedButton(item) { viewModel.toggleLearned(item) }
            }
        }
    }
}
