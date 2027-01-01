package com.jommalay.learning.presentation

import com.jommalay.learning.domain.models.Category
import com.jommalay.learning.domain.models.Lesson
import com.jommalay.learning.domain.models.LessonDetail
import com.jommalay.learning.domain.models.Level
import com.jommalay.learning.domain.models.Question
import com.jommalay.learning.domain.models.QuestionPart
import com.jommalay.learning.domain.models.QuestionType
import com.jommalay.learning.domain.models.Word
import com.jommalay.learning.domain.models.WordItem
import com.jommalay.learning.presentation.quiz.QuizProgress
import com.jommalay.learning.presentation.screens.lesson.LessonPart
import com.jommalay.learning.presentation.screens.lesson.LessonUiState
import com.jommalay.learning.presentation.screens.practice.PracticePicker
import com.jommalay.learning.presentation.screens.vocabulary.WordFilter
import com.jommalay.learning.presentation.screens.vocabulary.WordList
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

private fun question(id: String, word: String? = null, part: QuestionPart = QuestionPart.ASSESSMENT) =
    Question(id, "l", part, QuestionType.CHOOSE_MEANING, word, "", "", "", emptyList(), listOf("a"), "")

private fun word(id: String, english: String = id, category: Category = Category.BASICS, level: Level = Level.BEGINNER) =
    Word(id, id, english, "বাংলা $id", "", category, level)

private fun lesson(number: Int, category: Category = Category.BASICS) =
    Lesson("l$number", "m", Level.BEGINNER, category, number, "", "", "", "", 5)

class QuizProgressTest {

    @Test
    fun `right answers are counted and the quiz ends after the last question`() {
        var quiz = QuizProgress(listOf(question("1", "w1"), question("2", "w2")))
        quiz = quiz.answer("a", right = true).next()
        assertFalse(quiz.finished)
        quiz = quiz.answer("b", right = false).next()
        assertTrue(quiz.finished)
        assertEquals(1, quiz.points)
        assertEquals(2, quiz.pointsPossible)
        assertEquals(setOf("w1"), quiz.wordsRight)
    }

    @Test
    fun `a double tap counts once`() {
        val quiz = QuizProgress(listOf(question("1"))).answer("a", true).answer("a", true)
        assertEquals(1, quiz.points)
        assertEquals(1, quiz.pointsPossible)
    }

    @Test
    fun `a question cannot be skipped`() = assertEquals(0, QuizProgress(listOf(question("1"))).next().index)

    @Test
    fun `a word that was once wrong is not counted as right`() {
        val quiz = QuizProgress(listOf(question("1", "w"), question("2", "w")))
            .answer("x", false).next().answer("a", true)
        assertEquals(emptySet<String>(), quiz.wordsRight)
    }
}

class LessonStateTest {
    private val detail = LessonDetail(
        lesson(1),
        listOf(word("a"), word("b"), word("c")),
        emptyList(),
        List(4) { question("x$it", part = QuestionPart.EXERCISE) },
        List(5) { question("a$it") },
    )

    @Test
    fun `a lesson goes from intro to words, sentences, exercises and assessment`() {
        val parts = (0..9).map { LessonUiState.at(detail, it).part }
        assertEquals(LessonPart.Intro, parts[0])
        assertEquals(LessonPart.NewWord(2), parts[3])
        assertEquals(LessonPart.Sentences, parts[4])
        assertEquals(LessonPart.Exercises, parts[5])
        assertEquals(LessonPart.Exercises, parts[8])
        assertEquals(LessonPart.Assessment, parts[9])
    }

    @Test
    fun `a saved exercise opens at the same question`() =
        assertEquals("x2", LessonUiState.at(detail, 7).quiz?.current?.id)

    @Test
    fun `an unfinished assessment starts at its first question`() {
        val state = LessonUiState.at(detail, savedStep = 99)
        assertEquals(LessonPart.Assessment, state.part)
        assertEquals("a0", state.quiz?.current?.id)
    }
}

class PracticePickerTest {
    private val lessons = (1..6).map { lesson(it, if (it > 4) Category.FOOD else Category.BASICS) }

    @Test
    fun `a new user practices the first lessons`() =
        assertEquals(listOf("l1", "l2"), PracticePicker.lessons(lessons, emptySet(), null).map { it.id })

    @Test
    fun `only passed lessons are practiced later`() =
        assertEquals(listOf("l1", "l3"), PracticePicker.lessons(lessons, setOf("l1", "l3"), null).map { it.id })

    @Test
    fun `a topic works before its lessons are unlocked`() =
        assertEquals(listOf("l5", "l6"), PracticePicker.lessons(lessons, setOf("l1"), Category.FOOD).map { it.id })

    @Test
    fun `matching rounds never have two equal meanings`() {
        val words = (1..14).map { word("w$it", english = if (it <= 3) "same" else "meaning $it") }
        repeat(50) {
            val rounds = PracticePicker.matchRounds(words)
            assertEquals(3, rounds.size)
            rounds.forEach { round -> assertEquals(4, round.choices.map { it.english }.toSet().size) }
        }
    }
}

class WordFilterTest {
    private fun item(word: Word, learned: Boolean = false, favorite: Boolean = false, studied: Long? = null) =
        WordItem(word, learned, favorite, 0, studied)

    private val words = listOf(
        item(word("makanan", "food", Category.GRAMMAR, Level.INTERMEDIATE), studied = 5),
        item(word("makan", "to eat", Category.FOOD), learned = true, studied = 9),
        item(word("minum", "to drink", Category.FOOD), favorite = true),
    )

    private fun ids(filter: WordFilter) = filter.apply(words).map { it.word.id }

    @Test
    fun `search puts the exact word first`() = assertEquals(listOf("makan", "makanan"), ids(WordFilter(query = " Makan ")))

    @Test
    fun `search works in English and Bangla`() {
        assertEquals(listOf("minum"), ids(WordFilter(query = "drink")))
        assertEquals(listOf("minum"), ids(WordFilter(query = "বাংলা min")))
    }

    @Test
    fun `lists, topics and levels can be combined`() {
        assertEquals(listOf("minum"), ids(WordFilter(WordList.FAVORITES)))
        assertEquals(listOf("makan"), ids(WordFilter(WordList.LEARNED, Category.FOOD)))
        assertEquals(listOf("makanan"), ids(WordFilter(level = Level.INTERMEDIATE)))
        assertEquals(emptyList<String>(), ids(WordFilter(WordList.FAVORITES, Category.GRAMMAR)))
    }

    @Test
    fun `recent words start with the newest`() = assertEquals(listOf("makan", "makanan"), ids(WordFilter(WordList.RECENT)))
}
