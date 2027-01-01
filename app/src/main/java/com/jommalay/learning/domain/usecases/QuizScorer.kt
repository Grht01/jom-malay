package com.jommalay.learning.domain.usecases

import com.jommalay.learning.domain.models.Question

object QuizScorer {
    private const val PASS_PERCENT = 70

    /** The fewest right answers that pass: 70 percent, rounded up. That is 4 of 5. */
    fun neededToPass(total: Int): Int = (total * PASS_PERCENT + 99) / 100

    fun passed(right: Int, total: Int): Boolean = total > 0 && right >= neededToPass(total)

    /** Ignores capital letters, punctuation and extra spaces, so only the words and their order count. */
    fun isRight(question: Question, given: String): Boolean =
        question.answers.any { normalize(it) == normalize(given) }

    fun normalize(text: String): String = text.lowercase()
        .replace(Regex("[^\\p{L}\\p{Nd}\\s-]"), "")
        .trim()
        .replace(Regex("\\s+"), " ")

    /** The words of a sentence as tiles, without end punctuation. */
    fun tiles(sentence: String): List<String> =
        sentence.split(" ").map { it.trim('.', ',', '?', '!') }.filter { it.isNotEmpty() }
}
