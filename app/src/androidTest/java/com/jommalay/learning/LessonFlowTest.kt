package com.jommalay.learning

import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isEnabled
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.jommalay.learning.domain.models.LessonDetail
import com.jommalay.learning.domain.models.PracticeMode
import com.jommalay.learning.domain.models.QuestionType
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/** Goes through real lessons and exercises the way a user would. */
@RunWith(AndroidJUnit4::class)
class LessonFlowTest : AppTest() {

    private fun detail(id: String, voice: Boolean): LessonDetail =
        runBlocking { app.container.content.lessonDetail(id, voice)!! }

    /** Taps through the introduction, the words and the sentences. */
    private fun teachingPart(lesson: LessonDetail, pictures: String? = null) {
        waitForText(lesson.lesson.title)
        pictures?.let { save("${it}_intro") }
        tap("next")
        lesson.words.forEachIndexed { index, word ->
            waitForText("New word ${index + 1} of")
            waitForText(word.malay)
            if (index == 0) pictures?.let { save("${it}_word") }
            tap("next")
        }
        waitForText("See it in sentences")
        pictures?.let { save("${it}_sentences") }
        tap("next")
    }

    private fun wholeLesson(voice: Boolean, pictures: String) {
        start(voice)
        val lesson = detail("b01-l1", voice)
        tap("continue_learning")
        teachingPart(lesson, pictures)
        (lesson.exercises + lesson.assessment).forEachIndexed { index, question ->
            val picture = if (index < lesson.exercises.size || question.type == QuestionType.TRANSLATE) "${pictures}_q$index" else null
            answer(question, pictureName = picture)
        }
        waitFor("result")
        waitForText("Perfect!")
        waitForText("First Lesson")
        save("${pictures}_result")
        runBlocking {
            val stats = app.container.progress.stats.first()
            assertEquals(1, stats.lessonsPassed)
            assertEquals(1, stats.currentStreak)
            // 20 for passing, 5 for a perfect score and 2 for each of the nine questions.
            assertTrue("XP: ${stats.totalXp}", stats.totalXp >= 43)
        }
    }

    @Test
    fun aLessonCanBeFinishedWithAVoice() {
        wholeLesson(voice = true, pictures = "lesson_voice")
        assertTrue(speaker.spoken.contains("saya"))
    }

    @Test
    fun aLessonCanBeFinishedWithoutAVoice() {
        wholeLesson(voice = false, pictures = "lesson_silent")
        compose.onNodeWithText("Next lesson").performClick()
        waitForText("This, that and there is")
    }

    @Test
    fun aFailedLessonCanBeTriedAgain() {
        start()
        val lesson = detail("b01-l1", voice = false)
        tap("continue_learning")
        teachingPart(lesson)
        lesson.exercises.forEach { answer(it) }
        lesson.assessment.forEachIndexed { index, question ->
            answer(question, right = index > 2, pictureName = if (index == 0) "lesson_wrong" else null)
        }
        waitFor("result")
        waitForText("Almost there")
        save("lesson_failed")
        runBlocking { assertTrue(app.container.progress.passedLessons.first().isEmpty()) }
        compose.onNodeWithText("Try the questions again").performClick()
        waitForText("Assessment 1 of 5")
    }

    @Test
    fun anUnfinishedLessonOpensWhereItStopped() {
        start()
        tap("continue_learning")
        repeat(3) { tap("next") }
        waitForText("New word 3 of")
        tap("close")
        waitForText("Leave now?")
        compose.onNodeWithText("Leave").performClick()
        tap("continue_learning")
        waitForText("New word 3 of")
    }

    @Test
    fun aLessonSurvivesRecreation() {
        start()
        tap("continue_learning")
        repeat(2) { tap("next") }
        waitForText("New word 2 of")
        scenario.recreate()
        waitForText("New word 2 of")
    }

    /** Opens each exercise type, answers every question and finishes. */
    @Test
    fun everyPracticeModeCanBeFinished() {
        start(voice = true)
        val modes = PracticeMode.entries - PracticeMode.FLASHCARDS - PracticeMode.MATCHING
        modes.forEach { mode ->
            tap("tab_practice")
            scrollAndTap("mode_${mode.name}")
            finishPractice(mode)
            waitFor("result")
            compose.onNodeWithText("Done").performClick()
            waitFor("screen_practice")
        }
        runBlocking { assertEquals(modes.size, app.container.progress.stats.first().sessions) }
    }

    private fun finishPractice(mode: PracticeMode) {
        val questions = runBlocking {
            app.container.content.practiceQuestions(app.container.content.lessons.first().map { it.id }, mode.types)
        }
        var first = true
        while (true) {
            compose.waitUntil(TIMEOUT_MS) { exists("result") || mode.types.any { exists("question_${it.name}") } }
            if (exists("result")) return
            if (first) save("practice_${mode.name.lowercase()}")
            first = false
            if (mode == PracticeMode.BUILDING) {
                // The tiles on the screen show which sentence this is.
                fun shown() = questions.firstOrNull { candidate ->
                    candidate.choices.all { exists("tile_${it.malay}") } &&
                        compose.onAllNodes(hasText(candidate.english)).fetchSemanticsNodes().isNotEmpty()
                }
                // The next sentence or the result needs a moment to appear.
                compose.waitUntil(TIMEOUT_MS) { exists("result") || shown() != null }
                answer(shown() ?: return)
            } else {
                compose.waitUntil(TIMEOUT_MS) {
                    compose.onAllNodes(hasTestTag("option_right") and isEnabled()).fetchSemanticsNodes().isNotEmpty()
                }
                scrollAndTap("option_right")
                tap("continue")
                compose.waitUntil(TIMEOUT_MS) { !exists("continue") || exists("result") }
            }
        }
    }

    @Test
    fun theMatchingGameCanBeFinished() {
        start()
        tap("tab_practice")
        scrollAndTap("mode_${PracticeMode.MATCHING.name}")
        repeat(3) { round ->
            waitFor("question_MATCH")
            if (round == 0) save("practice_matching")
            (0..3).forEach { index ->
                scrollAndTap("left_$index")
                scrollAndTap("right_$index")
                compose.waitUntil(TIMEOUT_MS) {
                    compose.onAllNodes(hasTestTag("left_$index") and isEnabled())
                        .fetchSemanticsNodes().isEmpty()
                }
            }
            tap("continue")
            compose.waitForIdle()
        }
        waitFor("result")
        waitForText("12 of 12")
    }

    @Test
    fun theMatchingTimerEndsTheGame() {
        start()
        tap("tab_practice")
        scrollAndTap("timer")
        scrollAndTap("mode_${PracticeMode.MATCHING.name}")
        waitFor("question_MATCH")
        compose.waitUntil(75_000) { exists("result") }
        waitForText("Time is up")
        waitForText("0 of 12")
    }

    @Test
    fun flashcardsFlipAndMarkWords() {
        start(voice = true)
        tap("tab_practice")
        scrollAndTap("mode_${PracticeMode.FLASHCARDS.name}")
        waitFor("flashcard")
        save("flashcard_front")
        tap("flashcard")
        // The hint is only on the front, so it must be gone after the turn.
        compose.waitUntil(TIMEOUT_MS) {
            compose.onAllNodes(hasText("Tap the card", substring = true)).fetchSemanticsNodes().isEmpty()
        }
        save("flashcard_back")
        scrollAndTap("learned")
        waitForText("Learned")
        repeat(15) { scrollAndTap("next_card") }
        waitFor("result")
        waitForText("1 of 15 learned")
        runBlocking { assertEquals(1, app.container.progress.stats.first().wordsLearned) }
    }

    @Test
    fun theDailyChallengeOpensAnExercise() {
        start()
        waitFor("challenge")
        compose.onNodeWithText("Start the challenge").performScrollTo().performClick()
        compose.waitUntil(TIMEOUT_MS) {
            exists("flashcard") || QuestionType.entries.any { exists("question_${it.name}") }
        }
        if (exists("flashcard")) compose.onAllNodes(hasContentDescription("Back")).onFirst().performClick()
    }
}
