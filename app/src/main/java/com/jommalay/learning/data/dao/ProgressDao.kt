package com.jommalay.learning.data.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Upsert
import com.jommalay.learning.data.entities.AchievementEntity
import com.jommalay.learning.data.entities.DailyActivityEntity
import com.jommalay.learning.data.entities.FavoriteWordEntity
import com.jommalay.learning.data.entities.LearningSessionEntity
import com.jommalay.learning.data.entities.LessonProgressEntity
import com.jommalay.learning.data.entities.QuizResultEntity
import com.jommalay.learning.data.entities.UserProgressEntity
import com.jommalay.learning.data.entities.WordProgressEntity
import com.jommalay.learning.data.entities.XpEventEntity
import kotlinx.coroutines.flow.Flow

data class DayTotal(val epochDay: Long, val xp: Int)

data class AnswerTotals(val rightAnswers: Int, val total: Int)

@Dao
interface ProgressDao {

    // User

    @Query("SELECT * FROM user_progress WHERE id = 1")
    fun user(): Flow<UserProgressEntity?>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun createUser(user: UserProgressEntity): Long

    @Query("UPDATE user_progress SET displayName = :name, avatar = :avatar WHERE id = 1")
    suspend fun updateUser(name: String, avatar: String)

    // Lessons

    @Query("SELECT lessonId FROM lesson_progress WHERE firstPassedAt IS NOT NULL")
    fun passedLessonIds(): Flow<List<String>>

    @Query("SELECT * FROM lesson_progress WHERE lessonId = :lessonId")
    suspend fun lessonProgress(lessonId: String): LessonProgressEntity?

    @Upsert
    suspend fun saveLessonProgress(progress: LessonProgressEntity)

    @Query("SELECT COUNT(*) FROM lesson_progress WHERE firstPassedAt IS NOT NULL")
    suspend fun passedLessonCount(): Int

    /** Levels in which every lesson has been passed. */
    @Query(
        "SELECT l.level FROM lessons l LEFT JOIN lesson_progress p " +
            "ON p.lessonId = l.id AND p.firstPassedAt IS NOT NULL " +
            "WHERE l.retired = 0 GROUP BY l.level HAVING COUNT(*) = COUNT(p.lessonId)",
    )
    suspend fun finishedLevels(): List<Int>

    // Words

    @Query("SELECT * FROM word_progress")
    fun wordProgress(): Flow<List<WordProgressEntity>>

    @Query("SELECT * FROM word_progress WHERE wordId = :wordId")
    suspend fun wordProgress(wordId: String): WordProgressEntity?

    @Upsert
    suspend fun saveWordProgress(progress: WordProgressEntity)

    @Query("SELECT COUNT(*) FROM word_progress WHERE learned = 1")
    fun learnedCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM word_progress WHERE learned = 1")
    suspend fun learnedCountNow(): Int

    @Query("SELECT * FROM favorite_words")
    fun favorites(): Flow<List<FavoriteWordEntity>>

    @Upsert
    suspend fun addFavorite(favorite: FavoriteWordEntity)

    @Query("DELETE FROM favorite_words WHERE wordId = :wordId")
    suspend fun removeFavorite(wordId: String)

    // Quizzes and sessions

    @Insert
    suspend fun addQuizResult(result: QuizResultEntity): Long

    @Query("SELECT COALESCE(SUM(rightAnswers), 0) AS rightAnswers, COALESCE(SUM(total), 0) AS total FROM quiz_results")
    fun answerTotals(): Flow<AnswerTotals>

    /** Full scores on quizzes of five or more questions. Repeating one lesson counts once. */
    @Query(
        "SELECT COUNT(DISTINCT CASE WHEN kind = 'LESSON' THEN reference ELSE 'practice ' || id END) " +
            "FROM quiz_results WHERE rightAnswers = total AND total >= 5",
    )
    suspend fun perfectQuizCount(): Int

    @Query("SELECT COUNT(*) FROM quiz_results WHERE epochDay = :day AND kind = :kind")
    fun quizzesOnDay(day: Long, kind: String): Flow<Int>

    @Query("SELECT COUNT(*) FROM quiz_results WHERE epochDay = :day AND kind != 'LESSON' AND reference = :topic")
    fun topicPracticeOnDay(day: Long, topic: String): Flow<Int>

    @Insert
    suspend fun addSession(session: LearningSessionEntity)

    @Query("SELECT COUNT(*) FROM learning_sessions")
    fun sessionCount(): Flow<Int>

    // XP

    /** Returns -1 if this award was already given. */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun addXp(event: XpEventEntity): Long

    @Query("SELECT COALESCE(SUM(amount), 0) FROM xp_events")
    fun totalXp(): Flow<Int>

    @Query("SELECT epochDay, SUM(amount) AS xp FROM xp_events WHERE epochDay >= :from GROUP BY epochDay")
    fun xpByDay(from: Long): Flow<List<DayTotal>>

    @Query("SELECT COALESCE(SUM(amount), 0) FROM xp_events WHERE epochDay = :day AND reason = :reason")
    suspend fun xpOnDay(day: Long, reason: String): Int

    @Query("SELECT COUNT(*) FROM xp_events WHERE epochDay = :day AND reason = :reason")
    fun xpEventsOnDay(day: Long, reason: String): Flow<Int>

    // Days

    @Query("SELECT epochDay FROM daily_activity WHERE studied = 1")
    fun studyDays(): Flow<List<Long>>

    @Query("SELECT epochDay FROM daily_activity WHERE studied = 1")
    suspend fun studyDaysNow(): List<Long>

    @Query("SELECT * FROM daily_activity WHERE epochDay = :day")
    fun day(day: Long): Flow<DailyActivityEntity?>

    @Query("SELECT * FROM daily_activity WHERE epochDay = :day")
    suspend fun dayNow(day: Long): DailyActivityEntity?

    @Upsert
    suspend fun saveDay(day: DailyActivityEntity)

    // Achievements

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun addAchievement(achievement: AchievementEntity): Long

    @Query("SELECT * FROM achievements")
    fun achievements(): Flow<List<AchievementEntity>>

    // Reset. The user's name and avatar stay.

    @Query("DELETE FROM lesson_progress")
    suspend fun clearLessons()

    @Query("DELETE FROM word_progress")
    suspend fun clearWords()

    @Query("DELETE FROM favorite_words")
    suspend fun clearFavorites()

    @Query("DELETE FROM quiz_results")
    suspend fun clearQuizResults()

    @Query("DELETE FROM learning_sessions")
    suspend fun clearSessions()

    @Query("DELETE FROM daily_activity")
    suspend fun clearDays()

    @Query("DELETE FROM xp_events")
    suspend fun clearXp()

    @Query("DELETE FROM achievements")
    suspend fun clearAchievements()
}
