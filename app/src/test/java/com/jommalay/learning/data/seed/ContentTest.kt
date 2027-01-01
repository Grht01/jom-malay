package com.jommalay.learning.data.seed

import com.jommalay.learning.domain.models.Category
import com.jommalay.learning.domain.models.QuestionPart
import com.jommalay.learning.domain.models.QuestionType
import com.jommalay.learning.domain.usecases.QuizScorer
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Checks the lessons that ship with the app. A mistake in the content fails the build. */
class ContentTest {

    private val files = ContentFiles.load { File("src/main/assets/$it").readText() }
    private val lessons = files.lessons.flatMap { file -> file.modules.flatMap { it.lessons } }
    private val words = files.words.flatMap { it.words }
    private val wordById = words.associateBy { it.id }

    @Test
    fun `the course has the planned size`() {
        val perLevel = files.lessons.map { file -> file.modules.sumOf { it.lessons.size } }
        assertTrue("Lessons per level: $perLevel", perLevel[0] >= 30 && perLevel[1] >= 24 && perLevel[2] >= 20)
        assertEquals(listOf(12, 12, 10), files.lessons.map { it.modules.size })
        files.lessons.flatMap { it.modules }.forEach { assertTrue(it.id, it.lessons.size >= 2) }
        assertTrue("${words.size} words", words.size >= 300)
        assertTrue("${files.questions.size} questions", files.questions.size >= 370)
        assertTrue("${files.conversations.size} conversations", files.conversations.size >= 30)
    }

    @Test
    fun `every ID is used once`() {
        fun check(ids: List<String>) = assertEquals(ids.size, ids.toSet().size)
        check(lessons.map { it.id })
        check(words.map { it.id })
        check(words.map { it.ms.lowercase() })
        check(files.questions.map { it.id })
        check(files.conversations.map { it.id })
        assertEquals((1..lessons.size).toList(), lessons.map { it.position })
    }

    @Test
    fun `nothing is empty and Bangla is written in Bangla letters`() {
        val bengali = Regex("[\\u0980-\\u09FF]")
        val texts = words.flatMap { listOf(TextJson(it.ms, it.en, it.bn), it.example) } +
            lessons.flatMap { it.sentences } +
            files.conversations.flatMap { talk -> talk.lines.map { TextJson(it.ms, it.en, it.bn) } }
        texts.forEach { text ->
            assertTrue("Empty: $text", text.ms.isNotBlank() && text.en.isNotBlank())
            assertTrue("No Bangla: $text", bengali.containsMatchIn(text.bn))
            assertTrue("Bangla in the wrong place: $text", !bengali.containsMatchIn(text.ms + text.en))
        }
        words.forEach { assertTrue(it.id, it.say.matches(Regex("[a-z]+([- ][a-z]+)*"))) }
        lessons.forEach { assertTrue(it.id, it.intro.isNotBlank() && it.note.isNotBlank() && it.words.size >= 3) }
    }

    @Test
    fun `every lesson has enough questions, with and without a voice`() {
        val byLesson = files.questions.groupBy { it.lesson }
        lessons.forEach { lesson ->
            val all = byLesson.getValue(lesson.id)
            val withVoice = all.filter { it.replaces == null }
            val withoutVoice = all.filterNot { QuestionType.valueOf(it.type).needsVoice }
            listOf(withVoice, withoutVoice).forEach { set ->
                assertEquals(lesson.id, 5, set.count { it.part == QuestionPart.ASSESSMENT.name })
                assertEquals(lesson.id, 4, set.count { it.part == QuestionPart.EXERCISE.name })
            }
        }
    }

    @Test
    fun `every listening question has a written replacement`() {
        val listening = files.questions.filter { QuestionType.valueOf(it.type).needsVoice }.map { it.id }
        assertEquals(listening.toSet(), files.questions.mapNotNull { it.replaces }.toSet())
    }

    @Test
    fun `questions have exactly one right option`() {
        files.questions.forEach { question ->
            val type = QuestionType.valueOf(question.type)
            val shown = if (question.optionsAreWords) question.options.map { wordById.getValue(it).ms } else question.options
            when (type) {
                QuestionType.MATCH -> {
                    assertEquals(question.id, 4, shown.toSet().size)
                    val pairs = question.options.map { wordById.getValue(it) }
                    assertEquals(question.id, 4, pairs.map { it.en }.toSet().size)
                    assertEquals(question.id, 4, pairs.map { it.bn }.toSet().size)
                }
                QuestionType.BUILD -> question.answers.forEach { answer ->
                    val tiles = QuizScorer.tiles(answer).map(String::lowercase).sorted()
                    assertEquals(question.id, shown.map(String::lowercase).sorted(), tiles)
                }
                else -> {
                    assertEquals(question.id, 4, shown.map(String::lowercase).toSet().size)
                    val right = shown.count { option ->
                        question.answers.any { QuizScorer.normalize(it) == QuizScorer.normalize(option) }
                    }
                    assertEquals(question.id, 1, right)
                }
            }
            assertTrue(question.id, question.why.isNotBlank())
        }
    }

    @Test
    fun `links between files are correct`() {
        val lessonIds = lessons.map { it.id }.toSet()
        lessons.forEach { lesson -> lesson.words.forEach { assertTrue(it, it in wordById) } }
        words.forEach { assertTrue(it.id, it.lesson in lessonIds) }
        files.questions.forEach { assertTrue(it.id, it.lesson in lessonIds) }
        files.conversations.forEach { talk ->
            assertTrue(talk.id, talk.lesson in lessonIds && talk.lines.size >= 4)
            Category.of(talk.category)
        }
        Category.entries.forEach { category ->
            assertTrue("No words in ${category.id}", files.words.first { it.category == category.id }.words.isNotEmpty())
        }
    }

    @Test
    fun `is is never taught as adalah`() {
        words.filter { it.ms in setOf("adalah", "ialah") }.forEach {
            assertTrue("${it.ms} needs an explanation, not only a translation", it.en.contains("formal"))
        }
    }
}
