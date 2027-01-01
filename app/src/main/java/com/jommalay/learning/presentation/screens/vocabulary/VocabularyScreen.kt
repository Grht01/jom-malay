package com.jommalay.learning.presentation.screens.vocabulary

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.jommalay.learning.AppContainer
import com.jommalay.learning.R
import com.jommalay.learning.domain.models.Category
import com.jommalay.learning.domain.models.Level
import com.jommalay.learning.domain.models.WordItem
import com.jommalay.learning.presentation.WhileVisible
import com.jommalay.learning.presentation.appViewModel
import com.jommalay.learning.presentation.components.EmptyState
import com.jommalay.learning.presentation.components.FilterPill
import com.jommalay.learning.presentation.components.JomButton
import com.jommalay.learning.presentation.components.SectionHeader
import com.jommalay.learning.presentation.components.WordRow
import com.jommalay.learning.presentation.navigation.TopLevelDestination
import com.jommalay.learning.presentation.theme.Sizes
import com.jommalay.learning.presentation.theme.Spacing
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class VocabularyViewModel(private val container: AppContainer) : ViewModel() {
    val filter = MutableStateFlow(WordFilter())

    /** Null while the words are loading. */
    val words = combine(container.content.words, filter) { all, chosen -> chosen.apply(all) }
        .stateIn(viewModelScope, WhileVisible, null)

    fun change(edit: (WordFilter) -> WordFilter) = filter.update(edit)

    fun toggleFavorite(item: WordItem) {
        viewModelScope.launch { container.progress.setFavorite(item.word.id, !item.favorite) }
    }
}

@Composable
fun VocabularyScreen(onOpenWord: (String) -> Unit, onFlashcards: (WordFilter) -> Unit) {
    val viewModel = appViewModel { VocabularyViewModel(it) }
    val filter by viewModel.filter.collectAsStateWithLifecycle()
    val words by viewModel.words.collectAsStateWithLifecycle()
    val list = rememberLazyListState()
    LaunchedEffect(filter) { list.scrollToItem(0) }

    Box(
        Modifier
            .fillMaxSize()
            .testTag(TopLevelDestination.VOCABULARY.screenTag),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            state = list,
            modifier = Modifier
                .widthIn(max = Sizes.contentMaxWidth)
                .fillMaxSize()
                .testTag("word_list"),
            contentPadding = PaddingValues(Spacing.lg, Spacing.lg, Spacing.lg, 96.dp),
            verticalArrangement = Arrangement.spacedBy(Spacing.sm),
        ) {
            item(key = "header") { SectionHeader("Vocabulary", "Kosa kata", "Every word in the course, with an example.") }
            item(key = "search") { SearchField(filter.query) { text -> viewModel.change { it.copy(query = text) } } }
            item(key = "filters") { Filters(filter, viewModel::change) }
            val shown = words
            if (shown != null) {
                item(key = "count") {
                    Text(
                        if (shown.size == 1) "1 word" else "${shown.size} words",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (shown.isEmpty()) {
                    item(key = "empty") {
                        EmptyState(filter.emptyTitle, filter.emptyBody) {
                            JomButton("Show all words", onClick = { viewModel.change { WordFilter() } })
                        }
                    }
                }
                items(shown, key = { it.word.id }) { item ->
                    WordRow(
                        item,
                        onOpen = { onOpenWord(item.word.id) },
                        onFavorite = { viewModel.toggleFavorite(item) },
                        modifier = Modifier.animateItem(),
                    )
                }
            }
        }
        if (!words.isNullOrEmpty()) {
            ExtendedFloatingActionButton(
                onClick = { onFlashcards(filter.copy(query = "")) },
                icon = { Icon(painterResource(R.drawable.ic_style), contentDescription = null) },
                text = { Text("Flashcards", style = MaterialTheme.typography.labelLarge) },
                containerColor = MaterialTheme.colorScheme.tertiary,
                contentColor = MaterialTheme.colorScheme.onTertiary,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(Spacing.lg),
            )
        }
    }
}

private val WordFilter.emptyTitle: String
    get() = when {
        query.isNotBlank() -> "No match for “${query.trim()}”"
        list == WordList.FAVORITES -> "No favorites yet"
        list == WordList.LEARNED -> "No learned words yet"
        list == WordList.RECENT -> "No recent words yet"
        else -> "No words here"
    }

private val WordFilter.emptyBody: String
    get() = when {
        query.isNotBlank() -> "Check the spelling, or search in English or Bangla."
        list == WordList.FAVORITES -> "Tap the heart next to a word to save it here."
        list == WordList.LEARNED -> "Mark words as learned, or get them right in three practice sessions."
        list == WordList.RECENT -> "Words you study in lessons and practice appear here."
        else -> "Try another topic or level."
    }

@Composable
private fun SearchField(query: String, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = query,
        onValueChange = onChange,
        placeholder = { Text("Search Malay, English or Bangla") },
        leadingIcon = { Icon(painterResource(R.drawable.ic_search), contentDescription = null) },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton({ onChange("") }) { Icon(painterResource(R.drawable.ic_close), contentDescription = "Clear search") }
            }
        },
        singleLine = true,
        shape = MaterialTheme.shapes.medium,
        textStyle = MaterialTheme.typography.bodyLarge,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("search"),
    )
}

@Composable
private fun Filters(filter: WordFilter, change: ((WordFilter) -> WordFilter) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        PillRow {
            WordList.entries.forEach { list ->
                FilterPill(list.title, filter.list == list, Modifier.testTag("list_${list.name}")) { change { it.copy(list = list) } }
            }
        }
        PillRow {
            FilterPill("All topics", filter.category == null) { change { it.copy(category = null) } }
            Category.entries.forEach { category ->
                FilterPill(category.title, filter.category == category) { change { it.copy(category = category) } }
            }
        }
        PillRow {
            FilterPill("All levels", filter.level == null) { change { it.copy(level = null) } }
            Level.entries.forEach { level ->
                FilterPill(level.title, filter.level == level) { change { it.copy(level = level) } }
            }
        }
    }
}

@Composable
private fun PillRow(content: @Composable RowScope.() -> Unit) {
    Row(Modifier.horizontalScroll(rememberScrollState()), Arrangement.spacedBy(Spacing.sm), content = content)
}
