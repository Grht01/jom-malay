package com.jommalay.learning.data.repository

import com.jommalay.learning.data.dao.ContentDao
import com.jommalay.learning.data.dao.ProgressDao
import com.jommalay.learning.data.entities.ConversationEntity
import com.jommalay.learning.data.entities.LessonEntity
import com.jommalay.learning.data.entities.QuizEntity
import com.jommalay.learning.data.entities.VocabularyEntity
import com.jommalay.learning.domain.models.Category
import com.jommalay.learning.domain.models.Choice
import com.jommalay.learning.domain.models.Conversation
import com.jommalay.learning.domain.models.ConversationLine
import com.jommalay.learning.domain.models.Lesson
import com.jommalay.learning.domain.models.LessonDetail
import com.jommalay.learning.domain.models.Level
import com.jommalay.learning.domain.models.Module
import com.jommalay.learning.domain.models.Question
import com.jommalay.learning.domain.models.QuestionPart
import com.jommalay.learning.domain.models.QuestionType
import com.jommalay.learning.domain.models.Sentence
import com.jommalay.learning.domain.models.Word
import com.jommalay.learning.domain.models.WordItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json

/** Reads lessons, words, questions and conversations. */
class ContentRepository(private val dao: ContentDao, progressDao: ProgressDao) {

    val modules: Flow<List<Module>> = dao.modules().map { rows ->
        rows.map { Module(it.id, Level.of(it.level), it.position, it.title, it.malayTitle) }
    }

    val lessons: Flow<List<Lesson>> = dao.lessons().map { rows -> rows.map { it.toModel() } }

    val conversations: Flow<List<Conversation>> = dao.conversations().map { rows -> rows.map { it.toModel() } }

    /** All words in course order, each with the user's progress on it. */
    val words: Flow<List<WordItem>> =
        combine(dao.words(), progressDao.wordProgress(), progressDao.favorites()) { words, progress, favorites ->
            val progressById = progress.associateBy { it.wordId }
            val favoriteIds = favorites.mapTo(HashSet()) { it.wordId }
            words.map { row ->
                val saved = progressById[row.id]
                WordItem(
                    word = row.toModel(),
                    learned = saved?.learned == true,
                    favorite = row.id in favoriteIds,
                    rightSessions = saved?.rightSessions ?: 0,
                    lastStudiedAt = saved?.lastStudiedAt,
                )
            }
        }

    suspend fun exampleOf(wordId: String): Sentence? =
        dao.sentencesOfWord(wordId).firstOrNull()?.let { Sentence(it.malay, it.english, it.bengali) }

    /** A whole lesson. Without a Malay voice, listening questions are swapped for written ones. */
    suspend fun lessonDetail(lessonId: String, hasVoice: Boolean): LessonDetail? {
        val lesson = dao.lesson(lessonId)?.toModel() ?: return null
        val words = dao.wordsOfLesson(lessonId).map { it.toModel() }
        val examples = dao.sentencesOfLesson(lessonId)
        // The lesson's own sentences first, then the examples of its words.
        val own = examples.filter { it.wordId == null }
        val ofWords = examples.filter { it.wordId != null }.sortedBy { row -> words.indexOfFirst { it.id == row.wordId } }
        val questions = usable(dao.questionsOfLesson(lessonId), hasVoice).toModels()
        return LessonDetail(
            lesson = lesson,
            words = words,
            sentences = (own + ofWords).map { Sentence(it.malay, it.english, it.bengali) },
            exercises = questions.filter { it.part == QuestionPart.EXERCISE },
            assessment = questions.filter { it.part == QuestionPart.ASSESSMENT },
        )
    }

    /** Questions for Practice, from the given lessons only. */
    suspend fun practiceQuestions(lessonIds: List<String>, types: List<QuestionType>): List<Question> =
        dao.questions(lessonIds, types.map { it.name }).toModels()

    suspend fun conversation(id: String): Pair<Conversation, List<ConversationLine>>? {
        val talk = dao.conversation(id)?.toModel() ?: return null
        val lines = dao.conversationLines(id)
            .map { ConversationLine(it.speaker, Sentence(it.malay, it.english, it.bengali)) }
        return talk to lines
    }

    private fun usable(rows: List<QuizEntity>, hasVoice: Boolean): List<QuizEntity> =
        if (hasVoice) rows.filter { it.replaces == null } else rows.filterNot { QuestionType.valueOf(it.type).needsVoice }

    private suspend fun List<QuizEntity>.toModels(): List<Question> {
        val optionsByQuestion = associate { it.id to Json.decodeFromString<List<String>>(it.options) }
        val wordIds = filter { it.optionsAreWords }.flatMap { optionsByQuestion.getValue(it.id) }.distinct()
        // SQLite allows a limited number of values in one query, so ask in groups.
        val words = wordIds.chunked(500).flatMap { dao.wordsById(it) }.associateBy { it.id }
        return sortedWith(compareBy({ it.part }, { it.position })).map { row ->
            val options = optionsByQuestion.getValue(row.id)
            Question(
                id = row.id,
                lessonId = row.lessonId,
                part = QuestionPart.valueOf(row.part),
                type = QuestionType.valueOf(row.type),
                wordId = row.wordId,
                malay = row.malay,
                english = row.english,
                bengali = row.bengali,
                choices = options.mapNotNull { option ->
                    if (!row.optionsAreWords) {
                        Choice(option)
                    } else {
                        words[option]?.let { Choice(it.malay, it.english, it.bengali) }
                    }
                },
                answers = Json.decodeFromString(row.answers),
                explanation = row.explanation,
            )
        }
    }
}

private fun LessonEntity.toModel() = Lesson(
    id, moduleId, Level.of(level), Category.of(category), position, title, intro, noteTitle, note, minutes,
)

private fun VocabularyEntity.toModel() =
    Word(id, malay, english, bengali, pronunciation, Category.of(category), Level.of(level))

private fun ConversationEntity.toModel() =
    Conversation(id, lessonId, title, setting, formal, Category.of(category), Level.of(level))
