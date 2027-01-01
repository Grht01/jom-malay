package com.jommalay.learning.domain.models

enum class LessonStatus { PASSED, CURRENT, LOCKED }

/** Everything the dashboard and profile show. All of it is counted from saved activity. */
data class Stats(
    val totalXp: Int = 0,
    val todayXp: Int = 0,
    val lessonsPassed: Int = 0,
    val lessonsTotal: Int = 0,
    val wordsLearned: Int = 0,
    val wordsTotal: Int = 0,
    val answersRight: Int = 0,
    val answersTotal: Int = 0,
    val sessions: Int = 0,
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    val studiedToday: Boolean = false,
    /** XP for the last seven days, oldest first. The last entry is today. */
    val week: List<DayXp> = emptyList(),
) {
    val accuracyPercent: Int? get() = if (answersTotal == 0) null else answersRight * 100 / answersTotal
}

data class DayXp(val epochDay: Long, val xp: Int)

enum class Achievement(val title: String, val rule: String) {
    FIRST_LESSON("First Lesson", "Pass your first lesson"),
    FIRST_10_WORDS("First 10 Words", "Learn 10 words"),
    STREAK_5("5-Day Streak", "Study 5 days in a row"),
    LESSONS_10("10 Lessons Completed", "Pass 10 different lessons"),
    WORDS_100("100 Words Learned", "Learn 100 words"),
    QUIZ_CHAMPION("Quiz Champion", "Score 100% on 10 quizzes"),
    BEGINNER_DONE("Beginner Graduate", "Pass every Beginner lesson"),
    WORDS_300("Vocabulary Master", "Learn 300 words"),
    ELEMENTARY_DONE("Elementary Graduate", "Pass every Elementary lesson"),
    INTERMEDIATE_DONE("Intermediate Graduate", "Pass every Intermediate lesson"),
}

enum class ChallengeType { NEW_WORDS, QUIZ, TOPIC, LISTENING }

data class Challenge(val type: ChallengeType, val target: Int, val category: Category? = null)

data class ChallengeState(val challenge: Challenge, val progress: Int, val done: Boolean)

/** What one action earned. Actions can be added together to show a single summary. */
data class Rewards(
    val xp: Int = 0,
    val achievements: List<Achievement> = emptyList(),
    val challengeDone: Boolean = false,
    /** The new streak length, if this action was the first study of the day. */
    val newStreak: Int? = null,
) {
    operator fun plus(other: Rewards) = Rewards(
        xp = xp + other.xp,
        achievements = achievements + other.achievements,
        challengeDone = challengeDone || other.challengeDone,
        newStreak = other.newStreak ?: newStreak,
    )
}

data class UserProfile(val name: String = "", val avatar: String = Avatar.TAPIR.name)

/** The profile pictures a user can choose from. */
enum class Avatar { TAPIR, CAT, HORNBILL, HIBISCUS, KITE, DURIAN }

enum class PracticeMode(val title: String, val body: String, val types: List<QuestionType>) {
    FLASHCARDS("Flashcards", "Flip cards and mark words as learned", emptyList()),
    QUIZ("Multiple choice", "Pick the right meaning", listOf(QuestionType.CHOOSE_MEANING, QuestionType.CHOOSE_MALAY)),
    MATCHING("Word matching", "Pair Malay words with their meanings", emptyList()),
    BUILDING("Build a sentence", "Put the words in order", listOf(QuestionType.BUILD)),
    FILLING("Fill in the blank", "Find the missing word", listOf(QuestionType.FILL)),
    LISTENING("Listening", "Hear it, then choose it", listOf(QuestionType.LISTEN_WORD, QuestionType.LISTEN_SENTENCE)),
    TRANSLATION("Translation", "Say it in Malay", listOf(QuestionType.TRANSLATE)),
}
