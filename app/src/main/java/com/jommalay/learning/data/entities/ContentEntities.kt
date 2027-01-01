package com.jommalay.learning.data.entities

import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey

// Learning content. These tables are filled from the JSON files in the app and can be updated at
// any time. They never hold anything about the user. Old rows that progress may still point to
// are marked as retired instead of being deleted.

@Entity(tableName = "modules")
data class ModuleEntity(
    @PrimaryKey val id: String,
    val level: Int,
    val position: Int,
    val title: String,
    val malayTitle: String,
)

@Entity(
    tableName = "lessons",
    foreignKeys = [ForeignKey(ModuleEntity::class, parentColumns = ["id"], childColumns = ["moduleId"])],
    indices = [Index("moduleId")],
)
data class LessonEntity(
    @PrimaryKey val id: String,
    val moduleId: String,
    val level: Int,
    val category: String,
    val position: Int,
    val title: String,
    val intro: String,
    val noteTitle: String,
    val note: String,
    val minutes: Int,
    val retired: Boolean = false,
)

@Entity(tableName = "vocabulary", indices = [Index("category")])
data class VocabularyEntity(
    @PrimaryKey val id: String,
    val malay: String,
    val english: String,
    val bengali: String,
    val pronunciation: String,
    val category: String,
    val level: Int,
    val position: Int,
    val retired: Boolean = false,
)

/** An example for a word, or an extra sentence that a lesson teaches. */
@Entity(tableName = "example_sentences", indices = [Index("wordId"), Index("lessonId")])
data class ExampleSentenceEntity(
    @PrimaryKey val id: String,
    val wordId: String?,
    val lessonId: String,
    val position: Int,
    val malay: String,
    val english: String,
    val bengali: String,
)

@Entity(
    tableName = "lesson_vocabulary",
    primaryKeys = ["lessonId", "wordId"],
    foreignKeys = [
        ForeignKey(LessonEntity::class, parentColumns = ["id"], childColumns = ["lessonId"]),
        ForeignKey(VocabularyEntity::class, parentColumns = ["id"], childColumns = ["wordId"]),
    ],
    indices = [Index("wordId")],
)
data class LessonVocabularyEntity(val lessonId: String, val wordId: String, val position: Int)

@Entity(
    tableName = "questions",
    foreignKeys = [ForeignKey(LessonEntity::class, parentColumns = ["id"], childColumns = ["lessonId"])],
    indices = [Index("lessonId")],
)
data class QuizEntity(
    @PrimaryKey val id: String,
    val lessonId: String,
    val part: String,
    val position: Int,
    val type: String,
    val wordId: String?,
    val malay: String,
    val english: String,
    val bengali: String,
    /** JSON list. Word questions hold word IDs, sentence questions hold Malay text. */
    val options: String,
    val optionsAreWords: Boolean,
    /** JSON list of accepted Malay answers. */
    val answers: String,
    val explanation: String,
    /** Set on the written question that replaces a listening question when there is no voice. */
    val replaces: String?,
)

@Entity(
    tableName = "conversations",
    foreignKeys = [ForeignKey(LessonEntity::class, parentColumns = ["id"], childColumns = ["lessonId"])],
    indices = [Index("lessonId")],
)
data class ConversationEntity(
    @PrimaryKey val id: String,
    val lessonId: String,
    val level: Int,
    val category: String,
    val position: Int,
    val title: String,
    val setting: String,
    val formal: Boolean,
)

@Entity(
    tableName = "conversation_lines",
    primaryKeys = ["conversationId", "position"],
    foreignKeys = [
        ForeignKey(ConversationEntity::class, parentColumns = ["id"], childColumns = ["conversationId"]),
    ],
)
data class ConversationLineEntity(
    val conversationId: String,
    val position: Int,
    val speaker: String,
    val malay: String,
    val english: String,
    val bengali: String,
)

/** One row that says which content version is loaded. */
@Entity(tableName = "content_info")
data class ContentInfoEntity(@PrimaryKey val id: Int = 1, val version: Int)
