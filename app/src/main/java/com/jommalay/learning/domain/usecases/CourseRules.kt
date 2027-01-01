package com.jommalay.learning.domain.usecases

import com.jommalay.learning.domain.models.Achievement
import com.jommalay.learning.domain.models.Category
import com.jommalay.learning.domain.models.Challenge
import com.jommalay.learning.domain.models.ChallengeType
import com.jommalay.learning.domain.models.Lesson
import com.jommalay.learning.domain.models.LessonStatus
import com.jommalay.learning.domain.models.Level

object LessonUnlocker {

    /** Passed lessons stay open, the first one not yet passed is current, and the rest are locked. */
    fun statuses(lessons: List<Lesson>, passed: Set<String>): Map<String, LessonStatus> {
        val current = lessons.sortedBy { it.position }.firstOrNull { it.id !in passed }?.id
        return lessons.associate { lesson ->
            lesson.id to when (lesson.id) {
                in passed -> LessonStatus.PASSED
                current -> LessonStatus.CURRENT
                else -> LessonStatus.LOCKED
            }
        }
    }
}

object WordRules {
    /** A word counts as learned after right answers in this many separate sessions. */
    const val SESSIONS_TO_LEARN = 3
}

object AchievementRules {
    private const val PERFECT_QUIZZES = 10

    data class Facts(
        val lessonsPassed: Int,
        val wordsLearned: Int,
        val longestStreak: Int,
        val perfectQuizzes: Int,
        val finishedLevels: Set<Level>,
    )

    fun earned(facts: Facts): Set<Achievement> = Achievement.entries.filter { achievement ->
        when (achievement) {
            Achievement.FIRST_LESSON -> facts.lessonsPassed >= 1
            Achievement.LESSONS_10 -> facts.lessonsPassed >= 10
            Achievement.FIRST_10_WORDS -> facts.wordsLearned >= 10
            Achievement.WORDS_100 -> facts.wordsLearned >= 100
            Achievement.WORDS_300 -> facts.wordsLearned >= 300
            Achievement.STREAK_5 -> facts.longestStreak >= 5
            Achievement.QUIZ_CHAMPION -> facts.perfectQuizzes >= PERFECT_QUIZZES
            Achievement.BEGINNER_DONE -> Level.BEGINNER in facts.finishedLevels
            Achievement.ELEMENTARY_DONE -> Level.ELEMENTARY in facts.finishedLevels
            Achievement.INTERMEDIATE_DONE -> Level.INTERMEDIATE in facts.finishedLevels
        }
    }.toSet()
}

object ChallengePicker {
    private const val NEW_WORDS = 5

    /**
     * Picks the challenge for a day. The same day always gives the same answer, and it never picks
     * something the user cannot do, such as listening on a phone without a Malay voice.
     */
    fun pick(epochDay: Long, hasVoice: Boolean, wordsLeft: Int, topics: List<Category>): Challenge {
        val possible = buildList {
            if (wordsLeft >= NEW_WORDS) add(ChallengeType.NEW_WORDS)
            add(ChallengeType.QUIZ)
            if (topics.isNotEmpty()) add(ChallengeType.TOPIC)
            if (hasVoice) add(ChallengeType.LISTENING)
        }
        val type = possible[Math.floorMod(epochDay, possible.size.toLong()).toInt()]
        return when (type) {
            ChallengeType.NEW_WORDS -> Challenge(type, NEW_WORDS)
            ChallengeType.TOPIC ->
                Challenge(type, 1, topics[Math.floorMod(epochDay / possible.size, topics.size.toLong()).toInt()])
            else -> Challenge(type, 1)
        }
    }
}
