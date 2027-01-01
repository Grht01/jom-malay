package com.jommalay.learning.data.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import androidx.room3.Upsert
import com.jommalay.learning.data.entities.ContentInfoEntity
import com.jommalay.learning.data.entities.ConversationEntity
import com.jommalay.learning.data.entities.ConversationLineEntity
import com.jommalay.learning.data.entities.ExampleSentenceEntity
import com.jommalay.learning.data.entities.LessonEntity
import com.jommalay.learning.data.entities.LessonVocabularyEntity
import com.jommalay.learning.data.entities.ModuleEntity
import com.jommalay.learning.data.entities.QuizEntity
import com.jommalay.learning.data.entities.VocabularyEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ContentDao {

    @Query("SELECT * FROM modules ORDER BY level, position")
    fun modules(): Flow<List<ModuleEntity>>

    @Query("SELECT * FROM lessons WHERE retired = 0 ORDER BY position")
    fun lessons(): Flow<List<LessonEntity>>

    @Query("SELECT * FROM lessons WHERE id = :id")
    suspend fun lesson(id: String): LessonEntity?

    @Query("SELECT * FROM vocabulary WHERE retired = 0 ORDER BY position")
    fun words(): Flow<List<VocabularyEntity>>

    @Query("SELECT COUNT(*) FROM vocabulary WHERE retired = 0")
    suspend fun wordCount(): Int

    @Query(
        "SELECT v.* FROM vocabulary v JOIN lesson_vocabulary l ON l.wordId = v.id " +
            "WHERE l.lessonId = :lessonId ORDER BY l.position",
    )
    suspend fun wordsOfLesson(lessonId: String): List<VocabularyEntity>

    @Query("SELECT * FROM vocabulary WHERE id IN (:ids)")
    suspend fun wordsById(ids: List<String>): List<VocabularyEntity>

    @Query("SELECT * FROM example_sentences WHERE wordId = :wordId ORDER BY position")
    suspend fun sentencesOfWord(wordId: String): List<ExampleSentenceEntity>

    @Query("SELECT * FROM example_sentences WHERE lessonId = :lessonId ORDER BY position")
    suspend fun sentencesOfLesson(lessonId: String): List<ExampleSentenceEntity>

    @Query("SELECT * FROM questions WHERE lessonId = :lessonId ORDER BY part, position")
    suspend fun questionsOfLesson(lessonId: String): List<QuizEntity>

    @Query("SELECT * FROM questions WHERE lessonId IN (:lessonIds) AND type IN (:types)")
    suspend fun questions(lessonIds: List<String>, types: List<String>): List<QuizEntity>

    @Query("SELECT * FROM conversations ORDER BY position")
    fun conversations(): Flow<List<ConversationEntity>>

    @Query("SELECT * FROM conversations WHERE id = :id")
    suspend fun conversation(id: String): ConversationEntity?

    @Query("SELECT * FROM conversation_lines WHERE conversationId = :id ORDER BY position")
    suspend fun conversationLines(id: String): List<ConversationLineEntity>

    @Query("SELECT version FROM content_info WHERE id = 1")
    suspend fun version(): Int?

    // Writing. Only ContentSeeder uses these, inside one transaction.

    @Query("UPDATE lessons SET retired = 1")
    suspend fun retireLessons()

    @Query("UPDATE vocabulary SET retired = 1")
    suspend fun retireWords()

    @Query("DELETE FROM questions")
    suspend fun clearQuestions()

    @Query("DELETE FROM example_sentences")
    suspend fun clearSentences()

    @Query("DELETE FROM lesson_vocabulary")
    suspend fun clearLessonWords()

    @Query("DELETE FROM conversation_lines")
    suspend fun clearConversationLines()

    @Query("DELETE FROM conversations")
    suspend fun clearConversations()

    @Upsert
    suspend fun saveModules(items: List<ModuleEntity>)

    @Upsert
    suspend fun saveLessons(items: List<LessonEntity>)

    @Upsert
    suspend fun saveWords(items: List<VocabularyEntity>)

    @Insert
    suspend fun addLessonWords(items: List<LessonVocabularyEntity>)

    @Insert
    suspend fun addSentences(items: List<ExampleSentenceEntity>)

    @Insert
    suspend fun addQuestions(items: List<QuizEntity>)

    @Insert
    suspend fun addConversations(items: List<ConversationEntity>)

    @Insert
    suspend fun addConversationLines(items: List<ConversationLineEntity>)

    @Upsert
    suspend fun saveVersion(info: ContentInfoEntity)
}
