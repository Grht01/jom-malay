package com.jommalay.learning.data.entities

import androidx.room3.Entity
import androidx.room3.Index
import androidx.room3.PrimaryKey

// What the user has done. Content updates never touch these tables, which is also why they have
// no foreign keys to the content tables. Totals are always counted from these rows.

@Entity(tableName = "user_progress")
data class UserProgressEntity(
    @PrimaryKey val id: Int = 1,
    val displayName: String,
    val avatar: String,
    val startedOn: Long,
)

@Entity(tableName = "lesson_progress")
data class LessonProgressEntity(
    @PrimaryKey val lessonId: String,
    /** Where the user stopped, so the lesson can go on from there. */
    val step: Int = 0,
    val bestRight: Int = 0,
    val bestTotal: Int = 0,
    val firstPassedAt: Long? = null,
    val timesPassed: Int = 0,
)

@Entity(tableName = "word_progress")
data class WordProgressEntity(
    @PrimaryKey val wordId: String,
    val rightSessions: Int = 0,
    val learned: Boolean = false,
    val lastStudiedAt: Long? = null,
)

@Entity(tableName = "favorite_words")
data class FavoriteWordEntity(@PrimaryKey val wordId: String, val addedAt: Long)

@Entity(tableName = "quiz_results", indices = [Index("epochDay")])
data class QuizResultEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    /** LESSON or the name of a practice mode. */
    val kind: String,
    /** The lesson ID, or the practice topic if one was chosen. */
    val reference: String?,
    val rightAnswers: Int,
    val total: Int,
    val epochDay: Long,
    val finishedAt: Long,
)

@Entity(tableName = "learning_sessions")
data class LearningSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val kind: String,
    val startedAt: Long,
    val endedAt: Long,
    val answered: Int,
)

@Entity(tableName = "daily_activity")
data class DailyActivityEntity(
    @PrimaryKey val epochDay: Long,
    val studied: Boolean = false,
    val challengeType: String? = null,
    val challengeTarget: Int = 0,
    val challengeTopic: String? = null,
    val challengeDone: Boolean = false,
)

/** One XP award. The unique key makes it impossible to earn the same award twice. */
@Entity(tableName = "xp_events", indices = [Index("epochDay")])
data class XpEventEntity(
    @PrimaryKey val key: String,
    val amount: Int,
    val reason: String,
    val epochDay: Long,
)

@Entity(tableName = "achievements")
data class AchievementEntity(@PrimaryKey val id: String, val earnedAt: Long)
