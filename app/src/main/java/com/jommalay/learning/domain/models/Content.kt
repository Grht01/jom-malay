package com.jommalay.learning.domain.models

/** The three course levels. */
enum class Level(val number: Int, val title: String, val malayTitle: String) {
    BEGINNER(1, "Beginner", "Permulaan"),
    ELEMENTARY(2, "Elementary", "Asas"),
    INTERMEDIATE(3, "Intermediate", "Pertengahan");

    companion object {
        fun of(number: Int): Level = entries.first { it.number == number }
    }
}

/** The ten topics shown on the home screen. Words, lessons and conversations all belong to one. */
enum class Category(val id: String, val title: String, val malayTitle: String) {
    BASICS("basics", "Basic Malay", "Asas"),
    CONVERSATION("conversation", "Everyday Conversations", "Perbualan"),
    NUMBERS("numbers", "Numbers and Counting", "Nombor"),
    FOOD("food", "Food and Drinks", "Makanan"),
    TRAVEL("travel", "Travel and Transportation", "Perjalanan"),
    SHOPPING("shopping", "Shopping", "Membeli-belah"),
    FAMILY("family", "Family and Relationships", "Keluarga"),
    WORK("work", "Work and Education", "Kerja"),
    GRAMMAR("grammar", "Grammar", "Tatabahasa"),
    EXPRESSIONS("expressions", "Common Expressions", "Ungkapan");

    companion object {
        fun of(id: String): Category = entries.first { it.id == id }
    }
}

data class Module(val id: String, val level: Level, val position: Int, val title: String, val malayTitle: String)

data class Lesson(
    val id: String,
    val moduleId: String,
    val level: Level,
    val category: Category,
    /** Place in the whole course, starting at 1. Lessons unlock in this order. */
    val position: Int,
    val title: String,
    val intro: String,
    val noteTitle: String,
    val note: String,
    val minutes: Int,
)

data class Word(
    val id: String,
    val malay: String,
    val english: String,
    val bengali: String,
    val pronunciation: String,
    val category: Category,
    val level: Level,
)

/** A word together with what the user has done with it. */
data class WordItem(
    val word: Word,
    val learned: Boolean,
    val favorite: Boolean,
    val rightSessions: Int,
    val lastStudiedAt: Long?,
)

data class Sentence(val malay: String, val english: String, val bengali: String)

enum class QuestionType {
    CHOOSE_MEANING,
    CHOOSE_MALAY,
    MATCH,
    BUILD,
    FILL,
    LISTEN_WORD,
    LISTEN_SENTENCE,
    TRANSLATE;

    val needsVoice: Boolean get() = this == LISTEN_WORD || this == LISTEN_SENTENCE
}

enum class QuestionPart { EXERCISE, ASSESSMENT }

/** One possible answer. Sentence answers have only a [malay] text. */
data class Choice(val malay: String, val english: String = "", val bengali: String = "")

data class Question(
    val id: String,
    val lessonId: String,
    val part: QuestionPart,
    val type: QuestionType,
    /** The word this question trains, if there is one. */
    val wordId: String?,
    val malay: String,
    val english: String,
    val bengali: String,
    val choices: List<Choice>,
    /** Every accepted answer, in Malay. For MATCH this is empty because all pairs must be found. */
    val answers: List<String>,
    val explanation: String,
)

data class LessonDetail(
    val lesson: Lesson,
    val words: List<Word>,
    val sentences: List<Sentence>,
    val exercises: List<Question>,
    val assessment: List<Question>,
)

data class Conversation(
    val id: String,
    val lessonId: String,
    val title: String,
    val setting: String,
    val formal: Boolean,
    val category: Category,
    val level: Level,
)

data class ConversationLine(val speaker: String, val text: Sentence)
