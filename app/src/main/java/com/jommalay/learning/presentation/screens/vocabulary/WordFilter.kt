package com.jommalay.learning.presentation.screens.vocabulary

import com.jommalay.learning.domain.models.Category
import com.jommalay.learning.domain.models.Level
import com.jommalay.learning.domain.models.WordItem

enum class WordList(val title: String) { ALL("All words"), FAVORITES("Favorites"), LEARNED("Learned"), RECENT("Recent") }

/** What the vocabulary screen shows. Searching looks at Malay, English and Bangla at once. */
data class WordFilter(
    val list: WordList = WordList.ALL,
    val category: Category? = null,
    val level: Level? = null,
    val query: String = "",
) {
    fun apply(words: List<WordItem>): List<WordItem> {
        val search = query.trim().lowercase()
        val found = words.filter { item ->
            val inList = when (list) {
                WordList.ALL -> true
                WordList.FAVORITES -> item.favorite
                WordList.LEARNED -> item.learned
                WordList.RECENT -> item.lastStudiedAt != null
            }
            inList && (category == null || item.word.category == category) &&
                (level == null || item.word.level == level) && (search.isEmpty() || item.matches(search))
        }
        return when {
            // Words that start with the search text are the most likely match.
            search.isNotEmpty() -> found.sortedBy { rank(it, search) }
            list == WordList.RECENT -> found.sortedByDescending { it.lastStudiedAt }.take(RECENT_WORDS)
            else -> found
        }
    }

    private fun WordItem.matches(search: String) =
        listOf(word.malay, word.english, word.bengali).any { it.lowercase().contains(search) }

    private fun rank(item: WordItem, search: String): Int {
        val texts = listOf(item.word.malay.lowercase(), item.word.english.lowercase().removePrefix("to "), item.word.bengali)
        return when {
            texts.any { it == search } -> 0
            texts.any { it.startsWith(search) } -> 1
            else -> 2
        }
    }

    private companion object {
        const val RECENT_WORDS = 30
    }
}
