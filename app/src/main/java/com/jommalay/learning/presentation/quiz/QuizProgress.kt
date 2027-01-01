package com.jommalay.learning.presentation.quiz

import com.jommalay.learning.domain.models.Question

/** The user's answer to the current question. */
data class Answered(val given: String, val right: Boolean, val xp: Int = 0)

/**
 * Where the user is in a list of questions. Every change returns a new copy, so it is easy to
 * test and to show. Matching games count one point for each pair, other questions count one.
 */
data class QuizProgress(
    val questions: List<Question>,
    val index: Int = 0,
    val answered: Answered? = null,
    val points: Int = 0,
    val pointsPossible: Int = 0,
    private val wordsSeenRight: Set<String> = emptySet(),
    private val wordsSeenWrong: Set<String> = emptySet(),
) {
    val current: Question? get() = questions.getOrNull(index)
    val finished: Boolean get() = index >= questions.size
    val progress: Float get() = if (questions.isEmpty()) 1f else (index + if (answered != null) 1 else 0) / questions.size.toFloat()

    /** Words that were answered right and never wrong. */
    val wordsRight: Set<String> get() = wordsSeenRight - wordsSeenWrong

    fun answer(given: String, right: Boolean, xp: Int = 0, earned: Int = if (right) 1 else 0, possible: Int = 1): QuizProgress {
        // A double tap must not count twice.
        if (answered != null || finished) return this
        val word = setOfNotNull(current?.wordId)
        return copy(
            answered = Answered(given, right, xp),
            points = points + earned,
            pointsPossible = pointsPossible + possible,
            wordsSeenRight = if (right) wordsSeenRight + word else wordsSeenRight,
            wordsSeenWrong = if (right) wordsSeenWrong else wordsSeenWrong + word,
        )
    }

    fun next(): QuizProgress = if (answered == null) this else copy(index = index + 1, answered = null)
}
