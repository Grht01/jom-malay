package com.jommalay.learning.domain.usecases

/** Every XP value and the level formula. Change the numbers here and nowhere else. */
object XpRules {
    const val LESSON_PASSED = 20
    const val PERFECT_LESSON = 5
    const val LESSON_ANSWER = 2
    const val PRACTICE_ANSWER = 1
    const val PRACTICE_DAILY_LIMIT = 60
    const val WORD_LEARNED = 3
    const val CHALLENGE = 15
    const val STREAK_DAY = 5
    const val STREAK_WEEK = 25
    private const val LEVEL_STEP = 50

    /** Total XP needed to reach [level]. Level 1 needs none, level 2 needs 100, level 3 needs 300. */
    fun xpForLevel(level: Int): Int = LEVEL_STEP * level * (level - 1)

    fun levelFor(xp: Int): Int {
        var level = 1
        while (xp >= xpForLevel(level + 1)) level++
        return level
    }

    /** How far the user is through the current level, from 0 to 1. */
    fun levelProgress(xp: Int): Float {
        val level = levelFor(xp)
        val start = xpForLevel(level)
        return (xp - start).toFloat() / (xpForLevel(level + 1) - start)
    }

    /** XP for a practice session, without going over the daily limit. */
    fun practiceXp(rightAnswers: Int, alreadyToday: Int): Int =
        (rightAnswers * PRACTICE_ANSWER).coerceAtMost(PRACTICE_DAILY_LIMIT - alreadyToday).coerceAtLeast(0)

    /** XP for the first study of a day that makes the streak [streak] days long. */
    fun streakXp(streak: Int): Int =
        (if (streak >= 2) STREAK_DAY else 0) + (if (streak > 0 && streak % 7 == 0) STREAK_WEEK else 0)
}
