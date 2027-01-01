package com.jommalay.learning.data

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.jommalay.learning.data.database.JomMalayDatabase
import com.jommalay.learning.data.repository.ContentRepository
import com.jommalay.learning.data.repository.ProgressRepository
import com.jommalay.learning.data.repository.SessionResult
import com.jommalay.learning.data.seed.ContentSeeder
import com.jommalay.learning.domain.models.Achievement
import com.jommalay.learning.domain.models.PracticeMode
import com.jommalay.learning.domain.models.QuestionType
import java.time.Clock
import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/** Tests the real database, the real lessons and both repositories together. */
@RunWith(AndroidJUnit4::class)
class DatabaseTest {

    /** A clock the tests can move forward. */
    private class TestClock(var time: Instant) : Clock() {
        override fun getZone(): ZoneId = ZoneId.of("Asia/Dhaka")
        override fun withZone(zone: ZoneId?): Clock = this
        override fun instant(): Instant = time
    }

    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val clock = TestClock(Instant.parse("2027-01-01T06:00:00Z"))
    private lateinit var database: JomMalayDatabase
    private lateinit var content: ContentRepository
    private lateinit var progress: ProgressRepository

    private val readAsset = { path: String -> context.assets.open(path).bufferedReader().use { it.readText() } }

    @Before
    fun open() = runBlocking {
        database = JomMalayDatabase.inMemory(context)
        content = ContentRepository(database.contentDao(), database.progressDao())
        progress = ProgressRepository(database, clock)
        ContentSeeder(database, readAsset).seedIfNeeded()
        progress.createUserIfNeeded()
    }

    @After
    fun close() = database.close()

    private fun nextDay() {
        clock.time += Duration.ofDays(1)
        progress.refreshToday()
    }

    private fun result(right: Int, total: Int = 5, words: Set<String> = emptySet()) =
        SessionResult(right, total, words, clock.millis())

    @Test
    fun lessonsAreLoadedFromTheFiles() = runBlocking {
        val lessons = content.lessons.first()
        assertTrue(lessons.size >= 30)
        val detail = content.lessonDetail(lessons.first().id, hasVoice = true)!!
        assertEquals(5, detail.assessment.size)
        assertEquals(4, detail.exercises.size)
        assertEquals(6, detail.words.size)
        assertTrue(detail.exercises.any { it.type == QuestionType.LISTEN_WORD })
    }

    @Test
    fun everyLessonWorksWithoutAVoice() = runBlocking {
        content.lessons.first().forEach { lesson ->
            val detail = content.lessonDetail(lesson.id, hasVoice = false)!!
            val questions = detail.exercises + detail.assessment
            assertTrue(lesson.id, questions.none { it.type.needsVoice })
            assertEquals(lesson.id, 9, questions.size)
        }
    }

    @Test
    fun aContentUpdateKeepsProgress() = runBlocking {
        val lesson = content.lessons.first().first()
        progress.finishLesson(lesson.id, emptyList(), result(5))
        progress.setFavorite("w-saya", true)
        // A new version number makes the app load everything again.
        val updated = { path: String -> if (path == "content.json") "{\"version\": 1}" else readAsset(path) }
        ContentSeeder(database, updated).seedIfNeeded()
        assertEquals(setOf(lesson.id), progress.passedLessons.first())
        assertTrue(content.words.first().first { it.word.id == "w-saya" }.favorite)
        assertEquals(content.lessons.first().size, content.lessons.first().map { it.id }.toSet().size)
    }

    @Test
    fun lessonXpIsGivenOnlyOnce() = runBlocking {
        val first = progress.finishLesson("b01-l1", emptyList(), result(5))
        assertEquals(25, first.xp)
        assertTrue(Achievement.FIRST_LESSON in first.achievements)
        assertEquals(1, first.newStreak)
        val second = progress.finishLesson("b01-l1", emptyList(), result(5))
        assertEquals(0, second.xp)
        assertEquals(2, progress.lessonAnswerRight("b01-l1-a1"))
        assertEquals(0, progress.lessonAnswerRight("b01-l1-a1"))
        assertEquals(27, progress.stats.first().totalXp)
    }

    @Test
    fun aFailedLessonStaysOpenButIsNotPassed() = runBlocking {
        val rewards = progress.finishLesson("b01-l1", emptyList(), result(3))
        assertEquals(0, rewards.xp)
        assertEquals(emptySet<String>(), progress.passedLessons.first())
    }

    @Test
    fun streaksGrowAndEnd() = runBlocking {
        progress.finishLesson("b01-l1", emptyList(), result(4))
        nextDay()
        val second = progress.finishPractice(PracticeMode.QUIZ, null, result(5, 10))
        assertEquals(2, second.newStreak)
        nextDay()
        assertEquals(2, progress.stats.first().currentStreak)
        nextDay()
        val stats = progress.stats.first()
        assertEquals(0, stats.currentStreak)
        assertEquals(2, stats.longestStreak)
    }

    @Test
    fun openingTheAppAloneIsNotAStudyDay() = runBlocking {
        progress.prepareChallenge(hasVoice = false)
        assertFalse(progress.studiedToday())
        assertEquals(0, progress.stats.first().currentStreak)
    }

    @Test
    fun aWordIsLearnedAfterThreeSessions() = runBlocking {
        val words = setOf("w-saya")
        repeat(2) { progress.finishPractice(PracticeMode.QUIZ, null, result(5, 5, words)) }
        assertEquals(0, progress.stats.first().wordsLearned)
        progress.finishPractice(PracticeMode.QUIZ, null, result(5, 5, words))
        assertEquals(1, progress.stats.first().wordsLearned)
    }

    @Test
    fun markingAWordTwiceGivesXpOnce() = runBlocking {
        assertEquals(3, progress.setLearned("w-saya", true).xp)
        progress.setLearned("w-saya", false)
        assertEquals(0, progress.stats.first().wordsLearned)
        assertEquals(0, progress.setLearned("w-saya", true).xp)
        assertEquals(1, progress.stats.first().wordsLearned)
    }

    @Test
    fun theDailyChallengeCanBeFinished() = runBlocking {
        progress.prepareChallenge(hasVoice = false)
        val challenge = progress.challenge.first()!!.challenge
        repeat(challenge.target) { index ->
            progress.setLearned(content.words.first()[index].word.id, true)
        }
        progress.finishPractice(PracticeMode.QUIZ, challenge.category, result(5))
        assertTrue(progress.challenge.first()!!.done)
        assertTrue(progress.studiedToday())
    }

    @Test
    fun accuracyAndSessionsComeFromRealAnswers() = runBlocking {
        progress.finishPractice(PracticeMode.FILLING, null, result(3, 5))
        progress.finishLesson("b01-l1", emptyList(), result(5))
        val stats = progress.stats.first()
        assertEquals(80, stats.accuracyPercent)
        assertEquals(2, stats.sessions)
    }

    @Test
    fun resetClearsProgressButKeepsTheName() = runBlocking {
        progress.saveProfile("Rahat", "CAT")
        progress.finishLesson("b01-l1", listOf("w-saya"), result(5))
        progress.setFavorite("w-saya", true)
        progress.reset()
        val stats = progress.stats.first()
        assertEquals(0, stats.totalXp + stats.lessonsPassed + stats.wordsLearned + stats.longestStreak + stats.sessions)
        assertTrue(content.words.first().none { it.favorite })
        assertEquals("Rahat", progress.profile.first().name)
        assertTrue(content.lessons.first().isNotEmpty())
    }

    @Test
    fun progressIsStillThereAfterTheDatabaseIsReopened() = runBlocking {
        val name = "jom-malay.db"
        val firstRun = JomMalayDatabase.open(context)
        val saved = ProgressRepository(firstRun, clock)
        saved.reset()
        saved.setLearned("w-saya", true)
        firstRun.close()
        val secondRun = JomMalayDatabase.open(context)
        assertEquals(1, ProgressRepository(secondRun, clock).stats.first().wordsLearned)
        secondRun.close()
        assertTrue(context.getDatabasePath(name).exists())
    }
}
