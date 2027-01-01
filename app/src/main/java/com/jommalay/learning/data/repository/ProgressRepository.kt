package com.jommalay.learning.data.repository

import androidx.room3.withWriteTransaction
import com.jommalay.learning.data.database.JomMalayDatabase
import com.jommalay.learning.data.entities.AchievementEntity
import com.jommalay.learning.data.entities.DailyActivityEntity
import com.jommalay.learning.data.entities.FavoriteWordEntity
import com.jommalay.learning.data.entities.LearningSessionEntity
import com.jommalay.learning.data.entities.LessonProgressEntity
import com.jommalay.learning.data.entities.QuizResultEntity
import com.jommalay.learning.data.entities.UserProgressEntity
import com.jommalay.learning.data.entities.WordProgressEntity
import com.jommalay.learning.data.entities.XpEventEntity
import com.jommalay.learning.domain.models.Achievement
import com.jommalay.learning.domain.models.Avatar
import com.jommalay.learning.domain.models.Category
import com.jommalay.learning.domain.models.Challenge
import com.jommalay.learning.domain.models.ChallengeState
import com.jommalay.learning.domain.models.ChallengeType
import com.jommalay.learning.domain.models.DayXp
import com.jommalay.learning.domain.models.Level
import com.jommalay.learning.domain.models.PracticeMode
import com.jommalay.learning.domain.models.Rewards
import com.jommalay.learning.domain.models.Stats
import com.jommalay.learning.domain.models.UserProfile
import com.jommalay.learning.domain.usecases.AchievementRules
import com.jommalay.learning.domain.usecases.ChallengePicker
import com.jommalay.learning.domain.usecases.QuizScorer
import com.jommalay.learning.domain.usecases.StreakCalculator
import com.jommalay.learning.domain.usecases.WordRules
import com.jommalay.learning.domain.usecases.XpRules
import java.time.Clock
import java.time.LocalDate
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

private const val LESSON = "LESSON"
private const val MIN_QUIZ_LENGTH = 5
private const val DAYS_IN_CHART = 7

/** Reasons for an XP award, as saved in the database. */
private object Reason {
    const val LESSON = "LESSON"
    const val ANSWER = "ANSWER"
    const val PRACTICE = "PRACTICE"
    const val WORD = "WORD"
    const val CHALLENGE = "CHALLENGE"
    const val STREAK = "STREAK"
}

/** What happened in a finished quiz or lesson. */
data class SessionResult(
    val right: Int,
    val total: Int,
    /** Words answered right at least once and never wrong in this session. */
    val wordsRight: Set<String>,
    val startedAt: Long,
)

/** Saves everything the user does, and decides what it earns. */
@OptIn(ExperimentalCoroutinesApi::class)
class ProgressRepository(private val database: JomMalayDatabase, private val clock: Clock) {

    private val dao = database.progressDao()
    private val contentDao = database.contentDao()

    /** The local date. It moves on when the app is opened on a new day. */
    private val today = MutableStateFlow(epochDay())

    fun refreshToday() {
        today.value = epochDay()
    }

    val profile: Flow<UserProfile> = dao.user().map { user ->
        if (user == null) UserProfile() else UserProfile(user.displayName, user.avatar)
    }

    val passedLessons: Flow<Set<String>> = dao.passedLessonIds().map { it.toSet() }

    val achievements: Flow<Set<Achievement>> = dao.achievements().map { rows ->
        rows.mapNotNullTo(HashSet()) { row -> Achievement.entries.firstOrNull { it.name == row.id } }
    }

    val stats: Flow<Stats> = today.flatMapLatest { day ->
        val from = day - DAYS_IN_CHART + 1
        val xp = combine(dao.totalXp(), dao.xpByDay(from)) { total, days ->
            val byDay = days.associate { it.epochDay to it.xp }
            total to (from..day).map { DayXp(it, byDay[it] ?: 0) }
        }
        val course = combine(contentDao.lessons(), contentDao.words(), dao.passedLessonIds()) { lessons, words, passed ->
            Triple(lessons.size, words.size, lessons.count { it.id in passed })
        }
        combine(xp, course, dao.learnedCount(), dao.answerTotals(), combine(dao.studyDays(), dao.sessionCount(), ::Pair)) {
                (totalXp, week), (lessonsTotal, wordsTotal, passed), learned, answers, (days, sessions) ->
            Stats(
                totalXp = totalXp,
                todayXp = week.last().xp,
                lessonsPassed = passed,
                lessonsTotal = lessonsTotal,
                wordsLearned = learned,
                wordsTotal = wordsTotal,
                answersRight = answers.rightAnswers,
                answersTotal = answers.total,
                sessions = sessions,
                currentStreak = StreakCalculator.current(days, day),
                longestStreak = StreakCalculator.longest(days),
                studiedToday = day in days,
                week = week,
            )
        }
    }

    val challenge: Flow<ChallengeState?> = today.flatMapLatest { day ->
        dao.day(day).flatMapLatest { row ->
            val challenge = row?.challenge() ?: return@flatMapLatest flowOf(null)
            progressOf(challenge, day).map { ChallengeState(challenge, it.coerceAtMost(challenge.target), row.challengeDone) }
        }
    }

    suspend fun createUserIfNeeded() {
        dao.createUser(UserProgressEntity(displayName = "", avatar = Avatar.TAPIR.name, startedOn = epochDay()))
    }

    suspend fun saveProfile(name: String, avatar: String) = dao.updateUser(name.trim(), avatar)

    /** Chooses today's challenge. A listening challenge is replaced if the voice has gone missing. */
    suspend fun prepareChallenge(hasVoice: Boolean) = database.withWriteTransaction {
        val day = epochDay()
        val row = dao.dayNow(day) ?: DailyActivityEntity(day)
        val current = row.challenge()
        val stillPossible = current != null && (hasVoice || current.type != ChallengeType.LISTENING)
        if (row.challengeDone || stillPossible) return@withWriteTransaction
        val pick = ChallengePicker.pick(
            epochDay = day,
            hasVoice = hasVoice,
            wordsLeft = contentDao.wordCount() - dao.learnedCountNow(),
            topics = openTopics(),
        )
        dao.saveDay(
            row.copy(
                challengeType = pick.type.name,
                challengeTarget = pick.target,
                challengeTopic = pick.category?.id,
            ),
        )
    }

    /** Topics of lessons the user has passed, plus the first lesson, so there is always something to practice. */
    private suspend fun openTopics(): List<Category> {
        val passed = dao.passedLessonIds().first().toSet()
        return contentDao.lessons().first()
            .filter { it.id in passed || it.position == 1 }
            .map { Category.of(it.category) }
            .distinct()
    }

    // Lessons

    suspend fun lessonStep(lessonId: String): Int = dao.lessonProgress(lessonId)?.step ?: 0

    suspend fun saveLessonStep(lessonId: String, step: Int) = database.withWriteTransaction {
        val saved = dao.lessonProgress(lessonId) ?: LessonProgressEntity(lessonId)
        dao.saveLessonProgress(saved.copy(step = step))
    }

    /** Gives XP the first time a lesson question is answered right. */
    suspend fun lessonAnswerRight(questionId: String): Int =
        award("question:$questionId", XpRules.LESSON_ANSWER, Reason.ANSWER)

    suspend fun finishLesson(lessonId: String, wordIds: List<String>, result: SessionResult): Rewards =
        database.withWriteTransaction {
            val now = clock.millis()
            val passed = QuizScorer.passed(result.right, result.total)
            val saved = dao.lessonProgress(lessonId) ?: LessonProgressEntity(lessonId)
            val better = result.right * saved.bestTotal >= saved.bestRight * result.total
            dao.saveLessonProgress(
                saved.copy(
                    step = 0,
                    bestRight = if (better) result.right else saved.bestRight,
                    bestTotal = if (better) result.total else saved.bestTotal,
                    firstPassedAt = saved.firstPassedAt ?: now.takeIf { passed },
                    timesPassed = saved.timesPassed + if (passed) 1 else 0,
                ),
            )
            saveResult(LESSON, lessonId, result, now)

            var rewards = Rewards()
            if (passed) {
                rewards += Rewards(award("lesson:$lessonId", XpRules.LESSON_PASSED, Reason.LESSON))
                if (result.right == result.total) {
                    rewards += Rewards(award("perfect:$lessonId", XpRules.PERFECT_LESSON, Reason.LESSON))
                }
            }
            rewards += studyWords(wordIds, result.wordsRight, now)
            // A failed lesson was still a finished quiz, so it counts as a day of study.
            rewards + afterStudy(countsAsStudy = result.total >= MIN_QUIZ_LENGTH || passed)
        }

    // Practice

    suspend fun finishPractice(mode: PracticeMode, topic: Category?, result: SessionResult): Rewards =
        database.withWriteTransaction {
            val now = clock.millis()
            val resultId = saveResult(mode.name, topic?.id, result, now)
            val already = dao.xpOnDay(epochDay(), Reason.PRACTICE)
            val xp = XpRules.practiceXp(result.right, already)
            val rewards = Rewards(if (xp > 0) award("practice:$resultId", xp, Reason.PRACTICE) else 0)
            rewards + studyWords(result.wordsRight.toList(), result.wordsRight, now) +
                afterStudy(countsAsStudy = result.total >= MIN_QUIZ_LENGTH)
        }

    /** Flashcards have no score. They are saved as a session, and the words as recently studied. */
    suspend fun finishFlashcards(wordIds: List<String>, startedAt: Long) = database.withWriteTransaction {
        val now = clock.millis()
        studyWords(wordIds, emptySet(), now)
        dao.addSession(LearningSessionEntity(0, PracticeMode.FLASHCARDS.name, startedAt, now, wordIds.size))
    }

    // Words

    suspend fun setLearned(wordId: String, learned: Boolean): Rewards = database.withWriteTransaction {
        val saved = dao.wordProgress(wordId) ?: WordProgressEntity(wordId)
        dao.saveWordProgress(saved.copy(learned = learned, lastStudiedAt = clock.millis()))
        if (!learned) return@withWriteTransaction Rewards()
        // The key is unique, so unmarking and marking again earns nothing.
        Rewards(award("word:$wordId", XpRules.WORD_LEARNED, Reason.WORD)) + afterStudy(countsAsStudy = false)
    }

    suspend fun markStudied(wordId: String) = database.withWriteTransaction {
        studyWords(listOf(wordId), emptySet(), clock.millis())
        Unit
    }

    suspend fun setFavorite(wordId: String, favorite: Boolean) {
        if (favorite) dao.addFavorite(FavoriteWordEntity(wordId, clock.millis())) else dao.removeFavorite(wordId)
    }

    suspend fun studiedToday(): Boolean = dao.dayNow(epochDay())?.studied == true

    suspend fun reset() = database.withWriteTransaction {
        dao.clearLessons()
        dao.clearWords()
        dao.clearFavorites()
        dao.clearQuizResults()
        dao.clearSessions()
        dao.clearDays()
        dao.clearXp()
        dao.clearAchievements()
    }

    fun now(): Long = clock.millis()

    // Helpers. All of them run inside the transaction of the action that calls them.

    private fun epochDay(): Long = LocalDate.now(clock).toEpochDay()

    private suspend fun award(key: String, amount: Int, reason: String): Int =
        if (dao.addXp(XpEventEntity(key, amount, reason, epochDay())) == -1L) 0 else amount

    private suspend fun saveResult(kind: String, reference: String?, result: SessionResult, now: Long): Long {
        dao.addSession(LearningSessionEntity(0, kind, result.startedAt, now, result.total))
        return dao.addQuizResult(QuizResultEntity(0, kind, reference, result.right, result.total, epochDay(), now))
    }

    private suspend fun studyWords(wordIds: List<String>, right: Set<String>, now: Long): Rewards {
        var xp = 0
        wordIds.distinct().forEach { wordId ->
            val saved = dao.wordProgress(wordId) ?: WordProgressEntity(wordId)
            val sessions = saved.rightSessions + if (wordId in right) 1 else 0
            val newlyLearned = wordId in right && !saved.learned && sessions >= WordRules.SESSIONS_TO_LEARN
            dao.saveWordProgress(
                saved.copy(rightSessions = sessions, learned = saved.learned || newlyLearned, lastStudiedAt = now),
            )
            if (newlyLearned) xp += award("word:$wordId", XpRules.WORD_LEARNED, Reason.WORD)
        }
        return Rewards(xp)
    }

    /** Runs after every action: daily challenge, then the streak, then achievements. */
    private suspend fun afterStudy(countsAsStudy: Boolean): Rewards {
        val day = epochDay()
        var row = dao.dayNow(day) ?: DailyActivityEntity(day)
        var rewards = Rewards()

        val challenge = row.challenge()
        val justDone = challenge != null && !row.challengeDone && progressOf(challenge, day).first() >= challenge.target
        if (justDone) {
            row = row.copy(challengeDone = true)
            rewards += Rewards(award("challenge:$day", XpRules.CHALLENGE, Reason.CHALLENGE), challengeDone = true)
        }
        if ((countsAsStudy || justDone) && !row.studied) {
            row = row.copy(studied = true)
            val streak = StreakCalculator.current(dao.studyDaysNow() + day, day)
            val xp = XpRules.streakXp(streak)
            rewards += Rewards(if (xp > 0) award("streak:$day", xp, Reason.STREAK) else 0, newStreak = streak)
        }
        dao.saveDay(row)
        return rewards + Rewards(achievements = newAchievements())
    }

    private suspend fun newAchievements(): List<Achievement> {
        val facts = AchievementRules.Facts(
            lessonsPassed = dao.passedLessonCount(),
            wordsLearned = dao.learnedCountNow(),
            longestStreak = StreakCalculator.longest(dao.studyDaysNow()),
            perfectQuizzes = dao.perfectQuizCount(),
            finishedLevels = dao.finishedLevels().mapTo(HashSet()) { Level.of(it) },
        )
        return AchievementRules.earned(facts)
            .filter { dao.addAchievement(AchievementEntity(it.name, clock.millis())) != -1L }
    }

    private fun DailyActivityEntity.challenge(): Challenge? = challengeType?.let { type ->
        Challenge(ChallengeType.valueOf(type), challengeTarget, challengeTopic?.let(Category::of))
    }

    private fun progressOf(challenge: Challenge, day: Long): Flow<Int> = when (challenge.type) {
        ChallengeType.NEW_WORDS -> dao.xpEventsOnDay(day, Reason.WORD)
        ChallengeType.QUIZ -> dao.quizzesOnDay(day, PracticeMode.QUIZ.name)
        ChallengeType.LISTENING -> dao.quizzesOnDay(day, PracticeMode.LISTENING.name)
        ChallengeType.TOPIC -> dao.topicPracticeOnDay(day, challenge.category?.id.orEmpty())
    }
}
