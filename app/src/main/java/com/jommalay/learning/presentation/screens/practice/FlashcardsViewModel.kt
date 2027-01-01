package com.jommalay.learning.presentation.screens.practice

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jommalay.learning.AppContainer
import com.jommalay.learning.domain.models.Category
import com.jommalay.learning.domain.models.Level
import com.jommalay.learning.domain.models.WordItem
import com.jommalay.learning.presentation.WhileVisible
import com.jommalay.learning.presentation.screens.vocabulary.WordFilter
import com.jommalay.learning.presentation.screens.vocabulary.WordList
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val DECK_SIZE = 15

data class FlashcardsUiState(val cards: List<WordItem>, val index: Int, val finished: Boolean = false) {
    val card: WordItem? get() = cards.getOrNull(index)
}

class FlashcardsViewModel(
    private val filter: WordFilter,
    private val container: AppContainer,
) : ViewModel() {

    private val deck = MutableStateFlow<List<String>?>(null)
    private val index = MutableStateFlow(0)
    private val finished = MutableStateFlow(false)
    private var startedAt = container.progress.now()

    /** The order of the cards stays the same, but each card shows its newest state. */
    val state: StateFlow<FlashcardsUiState?> =
        combine(deck, container.content.words, index, finished) { ids, words, at, done ->
            if (ids == null) return@combine null
            val byId = words.associateBy { it.word.id }
            FlashcardsUiState(ids.mapNotNull(byId::get), at, done)
        }.stateIn(viewModelScope, WhileVisible, null)

    init {
        deal()
    }

    /** Words that are not learned yet come first. */
    fun deal() {
        startedAt = container.progress.now()
        viewModelScope.launch {
            val words = filter.apply(container.content.words.first())
            val fresh = words.filterNot { it.learned }
            // New learners get the first words of the course, not random hard ones.
            val near = fresh.take(DECK_SIZE * 2).shuffled().take(DECK_SIZE)
            val rest = words.filter { it.learned }.shuffled()
            deck.value = (near + rest).take(DECK_SIZE).map { it.word.id }
            index.value = 0
            finished.value = false
        }
    }

    fun next() {
        val cards = deck.value ?: return
        if (index.value < cards.lastIndex) {
            index.value++
        } else if (!finished.value) {
            finished.value = true
            viewModelScope.launch { container.progress.finishFlashcards(cards, startedAt) }
        }
    }

    fun previous() {
        if (index.value > 0) index.value--
    }

    fun setLearned(item: WordItem) {
        viewModelScope.launch { container.progress.setLearned(item.word.id, !item.learned) }
    }

    fun setFavorite(item: WordItem) {
        viewModelScope.launch { container.progress.setFavorite(item.word.id, !item.favorite) }
    }

    override fun onCleared() = container.speaker.stop()

    companion object {
        fun filter(list: String, topic: String?, level: Int?) = WordFilter(
            list = WordList.valueOf(list),
            category = topic?.let(Category::of),
            level = level?.let(Level::of),
        )
    }
}
