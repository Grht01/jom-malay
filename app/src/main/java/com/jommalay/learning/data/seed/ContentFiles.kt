package com.jommalay.learning.data.seed

import com.jommalay.learning.domain.models.Category
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

// The shape of the JSON files in assets. scripts/build_content.py writes them.

@Serializable
data class VersionFile(val version: Int)

@Serializable
data class TextJson(val ms: String, val en: String, val bn: String)

@Serializable
data class LessonsFile(val level: Int, val modules: List<ModuleJson>)

@Serializable
data class ModuleJson(
    val id: String,
    val position: Int,
    val title: String,
    val malayTitle: String,
    val lessons: List<LessonJson>,
)

@Serializable
data class LessonJson(
    val id: String,
    val category: String,
    val position: Int,
    val title: String,
    val intro: String,
    val noteTitle: String,
    val note: String,
    val minutes: Int,
    val words: List<String>,
    val sentences: List<TextJson>,
)

@Serializable
data class VocabularyFile(val category: String, val words: List<WordJson>)

@Serializable
data class WordJson(
    val id: String,
    val ms: String,
    val en: String,
    val bn: String,
    val say: String,
    val level: Int,
    val position: Int,
    val lesson: String,
    val example: TextJson,
)

@Serializable
data class QuizzesFile(val questions: List<QuestionJson>)

@Serializable
data class QuestionJson(
    val id: String,
    val lesson: String,
    val part: String,
    val position: Int,
    val type: String,
    val word: String? = null,
    val ms: String,
    val en: String,
    val bn: String,
    val options: List<String> = emptyList(),
    val optionsAreWords: Boolean = false,
    val answers: List<String> = emptyList(),
    val why: String,
    val replaces: String? = null,
)

@Serializable
data class ConversationsFile(val conversations: List<ConversationJson>)

@Serializable
data class ConversationJson(
    val id: String,
    val lesson: String,
    val level: Int,
    val category: String,
    val position: Int,
    val title: String,
    val setting: String,
    val formal: Boolean,
    val lines: List<LineJson>,
)

@Serializable
data class LineJson(val who: String, val ms: String, val en: String, val bn: String)

/** Everything the app ships with, read from the JSON files. */
class ContentFiles(
    val version: Int,
    val lessons: List<LessonsFile>,
    val words: List<VocabularyFile>,
    val questions: List<QuestionJson>,
    val conversations: List<ConversationJson>,
) {
    companion object {
        private val LEVEL_FILES = listOf("beginner", "elementary", "intermediate")
        private val json = Json { ignoreUnknownKeys = true }

        fun readVersion(read: (String) -> String): Int = json.decodeFromString<VersionFile>(read("content.json")).version

        /** [read] returns the text of one file, such as "lessons/beginner.json". */
        fun load(read: (String) -> String) = ContentFiles(
            version = readVersion(read),
            lessons = LEVEL_FILES.map { json.decodeFromString<LessonsFile>(read("lessons/$it.json")) },
            words = Category.entries.map { json.decodeFromString<VocabularyFile>(read("vocabulary/${it.id}.json")) },
            questions = LEVEL_FILES.flatMap { json.decodeFromString<QuizzesFile>(read("quizzes/$it.json")).questions },
            conversations = LEVEL_FILES.flatMap {
                json.decodeFromString<ConversationsFile>(read("conversations/$it.json")).conversations
            },
        )
    }
}
