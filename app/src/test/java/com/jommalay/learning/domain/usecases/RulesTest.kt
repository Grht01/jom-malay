package com.jommalay.learning.domain.usecases

import com.jommalay.learning.domain.models.Achievement
import com.jommalay.learning.domain.models.Category
import com.jommalay.learning.domain.models.ChallengeType
import com.jommalay.learning.domain.models.Lesson
import com.jommalay.learning.domain.models.LessonStatus
import com.jommalay.learning.domain.models.Level
import com.jommalay.learning.domain.models.Question
import com.jommalay.learning.domain.models.QuestionPart
import com.jommalay.learning.domain.models.QuestionType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class XpRulesTest {

    @Test
    fun `levels start at the planned XP`() {
        assertEquals(listOf(0, 100, 300, 600, 1000), (1..5).map(XpRules::xpForLevel))
        assertEquals(4500, XpRules.xpForLevel(10))
    }

    @Test
    fun `a level begins exactly at its threshold`() {
        assertEquals(1, XpRules.levelFor(0))
        assertEquals(1, XpRules.levelFor(99))
        assertEquals(2, XpRules.levelFor(100))
        assertEquals(2, XpRules.levelFor(299))
        assertEquals(3, XpRules.levelFor(300))
    }

    @Test
    fun `level progress runs from zero to one`() {
        assertEquals(0f, XpRules.levelProgress(100), 0.001f)
        assertEquals(0.5f, XpRules.levelProgress(200), 0.001f)
        assertTrue(XpRules.levelProgress(299) < 1f)
    }

    @Test
    fun `practice XP stops at the daily limit`() {
        assertEquals(10, XpRules.practiceXp(rightAnswers = 10, alreadyToday = 0))
        assertEquals(5, XpRules.practiceXp(rightAnswers = 10, alreadyToday = 55))
        assertEquals(0, XpRules.practiceXp(rightAnswers = 10, alreadyToday = 60))
        assertEquals(0, XpRules.practiceXp(rightAnswers = 10, alreadyToday = 70))
    }

    @Test
    fun `streak XP starts on day two and grows every seventh day`() {
        assertEquals(0, XpRules.streakXp(1))
        assertEquals(5, XpRules.streakXp(2))
        assertEquals(30, XpRules.streakXp(7))
        assertEquals(5, XpRules.streakXp(8))
        assertEquals(30, XpRules.streakXp(14))
    }
}

class StreakCalculatorTest {

    @Test
    fun `no study means no streak`() {
        assertEquals(0, StreakCalculator.current(emptyList(), today = 100))
        assertEquals(0, StreakCalculator.longest(emptyList()))
    }

    @Test
    fun `days in a row are counted`() = assertEquals(3, StreakCalculator.current(listOf(98, 99, 100), today = 100))

    @Test
    fun `yesterday's streak is kept until today is over`() {
        assertEquals(2, StreakCalculator.current(listOf(98, 99), today = 100))
        assertEquals(0, StreakCalculator.current(listOf(97, 98), today = 100))
    }

    @Test
    fun `a gap ends the current streak but not the longest`() {
        val days = listOf<Long>(1, 2, 3, 4, 10, 11)
        assertEquals(2, StreakCalculator.current(days, today = 11))
        assertEquals(4, StreakCalculator.longest(days))
    }

    @Test
    fun `the same day twice counts once, in any order`() =
        assertEquals(3, StreakCalculator.longest(listOf(5, 3, 4, 4, 5)))
}

class QuizScorerTest {

    private fun question(vararg answers: String) = Question(
        "q", "l", QuestionPart.ASSESSMENT, QuestionType.BUILD, null, "", "", "", emptyList(), answers.toList(), "",
    )

    @Test
    fun `seventy percent passes, rounded up`() {
        assertEquals(4, QuizScorer.neededToPass(5))
        assertEquals(5, QuizScorer.neededToPass(6))
        assertEquals(7, QuizScorer.neededToPass(10))
        assertTrue(QuizScorer.passed(4, 5))
        assertFalse(QuizScorer.passed(3, 5))
        assertFalse(QuizScorer.passed(0, 0))
    }

    @Test
    fun `capital letters and punctuation do not matter`() {
        assertTrue(QuizScorer.isRight(question("Saya makan nasi"), "saya  makan nasi."))
        assertFalse(QuizScorer.isRight(question("Saya makan nasi"), "nasi makan saya"))
    }

    @Test
    fun `every correct word order is accepted`() {
        val both = question("Tandas di mana", "Di mana tandas")
        assertTrue(QuizScorer.isRight(both, "Di mana tandas?"))
        assertTrue(QuizScorer.isRight(both, "tandas di mana"))
    }

    @Test
    fun `hyphens stay part of a word`() = assertFalse(QuizScorer.isRight(question("sama-sama"), "sama sama"))
}

class CourseRulesTest {

    private fun lesson(number: Int) =
        Lesson("l$number", "m", Level.BEGINNER, Category.BASICS, number, "", "", "", "", 5)

    @Test
    fun `the first lesson is open and the rest are locked`() {
        val statuses = LessonUnlocker.statuses((1..3).map(::lesson), emptySet())
        assertEquals(listOf(LessonStatus.CURRENT, LessonStatus.LOCKED, LessonStatus.LOCKED), statuses.values.toList())
    }

    @Test
    fun `passing a lesson opens the next one and keeps the old one open`() {
        val statuses = LessonUnlocker.statuses((1..3).map(::lesson), setOf("l1"))
        assertEquals(listOf(LessonStatus.PASSED, LessonStatus.CURRENT, LessonStatus.LOCKED), statuses.values.toList())
    }

    @Test
    fun `achievements follow their rules`() {
        val facts = AchievementRules.Facts(1, 10, 5, 10, setOf(Level.BEGINNER))
        assertEquals(
            setOf(
                Achievement.FIRST_LESSON,
                Achievement.FIRST_10_WORDS,
                Achievement.STREAK_5,
                Achievement.QUIZ_CHAMPION,
                Achievement.BEGINNER_DONE,
            ),
            AchievementRules.earned(facts),
        )
        assertEquals(emptySet<Achievement>(), AchievementRules.earned(AchievementRules.Facts(0, 9, 4, 9, emptySet())))
    }

    @Test
    fun `listening is never the challenge without a voice`() {
        (0L..60L).forEach { day ->
            val pick = ChallengePicker.pick(day, hasVoice = false, wordsLeft = 100, topics = Category.entries)
            assertTrue(pick.type != ChallengeType.LISTENING)
        }
    }

    @Test
    fun `new words are not asked for when few are left`() {
        (0L..60L).forEach { day ->
            assertTrue(ChallengePicker.pick(day, true, wordsLeft = 4, topics = emptyList()).type != ChallengeType.NEW_WORDS)
        }
    }

    @Test
    fun `the same day always has the same challenge, and all kinds appear`() {
        fun pick(day: Long) = ChallengePicker.pick(day, true, 100, Category.entries)
        assertEquals(pick(20_000), pick(20_000))
        assertEquals(ChallengeType.entries.toSet(), (20_000L..20_010L).map { pick(it).type }.toSet())
    }
}
