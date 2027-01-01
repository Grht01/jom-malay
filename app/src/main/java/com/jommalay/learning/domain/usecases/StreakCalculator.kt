package com.jommalay.learning.domain.usecases

/** Works out streaks from the days on which the user studied. Days are local epoch days. */
object StreakCalculator {

    /** Yesterday's streak still counts today. It ends only after a full day without study. */
    fun current(studyDays: Collection<Long>, today: Long): Int {
        val days = studyDays.toSet()
        var day = if (today in days) today else today - 1
        var streak = 0
        while (day in days) {
            streak++
            day--
        }
        return streak
    }

    fun longest(studyDays: Collection<Long>): Int {
        var best = 0
        var run = 0
        var previous: Long? = null
        studyDays.toSortedSet().forEach { day ->
            run = if (previous != null && day == previous!! + 1) run + 1 else 1
            best = maxOf(best, run)
            previous = day
        }
        return best
    }
}
