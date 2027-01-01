package com.jommalay.learning.data.seed

import androidx.room3.withWriteTransaction
import com.jommalay.learning.data.database.JomMalayDatabase
import com.jommalay.learning.data.entities.ContentInfoEntity
import com.jommalay.learning.data.entities.ConversationEntity
import com.jommalay.learning.data.entities.ConversationLineEntity
import com.jommalay.learning.data.entities.ExampleSentenceEntity
import com.jommalay.learning.data.entities.LessonEntity
import com.jommalay.learning.data.entities.LessonVocabularyEntity
import com.jommalay.learning.data.entities.ModuleEntity
import com.jommalay.learning.data.entities.QuizEntity
import com.jommalay.learning.data.entities.VocabularyEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

/**
 * Copies the lessons from the app's JSON files into the database, on the first start and after
 * every content update. It writes only to the content tables, so progress is always safe.
 */
class ContentSeeder(private val database: JomMalayDatabase, private val readAsset: (String) -> String) {

    suspend fun seedIfNeeded() = withContext(Dispatchers.IO) {
        if (database.contentDao().version() == ContentFiles.readVersion(readAsset)) return@withContext
        val files = ContentFiles.load(readAsset)
        // One transaction: if anything goes wrong, the old content stays complete.
        database.withWriteTransaction { write(files) }
    }

    private suspend fun write(files: ContentFiles) {
        val dao = database.contentDao()
        dao.clearConversationLines()
        dao.clearConversations()
        dao.clearQuestions()
        dao.clearSentences()
        dao.clearLessonWords()
        dao.retireLessons()
        dao.retireWords()

        val modules = files.lessons.flatMap { file ->
            file.modules.map { ModuleEntity(it.id, file.level, it.position, it.title, it.malayTitle) }
        }
        val lessons = files.lessons.flatMap { file ->
            file.modules.flatMap { module -> module.lessons.map { it.toEntity(module.id, file.level) } }
        }
        val words = files.words.flatMap { file -> file.words.map { it.toEntity(file.category) } }
        dao.saveModules(modules)
        dao.saveLessons(lessons)
        dao.saveWords(words)

        val lessonFiles = files.lessons.flatMap { file -> file.modules.flatMap { it.lessons } }
        dao.addLessonWords(
            lessonFiles.flatMap { lesson ->
                lesson.words.mapIndexed { index, wordId -> LessonVocabularyEntity(lesson.id, wordId, index) }
            },
        )
        dao.addSentences(
            lessonFiles.flatMap { lesson ->
                lesson.sentences.mapIndexed { index, text ->
                    ExampleSentenceEntity("${lesson.id}-s$index", null, lesson.id, index, text.ms, text.en, text.bn)
                }
            } + files.words.flatMap { file ->
                file.words.map { word ->
                    val text = word.example
                    ExampleSentenceEntity("${word.id}-ex", word.id, word.lesson, -1, text.ms, text.en, text.bn)
                }
            },
        )
        dao.addQuestions(files.questions.map { it.toEntity() })
        dao.addConversations(files.conversations.map { it.toEntity() })
        dao.addConversationLines(
            files.conversations.flatMap { talk ->
                talk.lines.mapIndexed { index, line ->
                    ConversationLineEntity(talk.id, index, line.who, line.ms, line.en, line.bn)
                }
            },
        )
        dao.saveVersion(ContentInfoEntity(version = files.version))
    }

    private fun LessonJson.toEntity(moduleId: String, level: Int) = LessonEntity(
        id, moduleId, level, category, position, title, intro, noteTitle, note, minutes,
    )

    private fun WordJson.toEntity(category: String) = VocabularyEntity(
        id, ms, en, bn, say, category, level, position,
    )

    private fun QuestionJson.toEntity() = QuizEntity(
        id = id,
        lessonId = lesson,
        part = part,
        position = position,
        type = type,
        wordId = word,
        malay = ms,
        english = en,
        bengali = bn,
        options = Json.encodeToString(options),
        optionsAreWords = optionsAreWords,
        answers = Json.encodeToString(answers),
        explanation = why,
        replaces = replaces,
    )

    private fun ConversationJson.toEntity() =
        ConversationEntity(id, lesson, level, category, position, title, setting, formal)
}
