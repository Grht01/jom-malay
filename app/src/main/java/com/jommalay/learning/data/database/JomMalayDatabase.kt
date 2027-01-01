package com.jommalay.learning.data.database

import android.content.Context
import androidx.room3.Database
import androidx.room3.Room
import androidx.room3.RoomDatabase
import androidx.sqlite.driver.AndroidSQLiteDriver
import com.jommalay.learning.data.dao.ContentDao
import com.jommalay.learning.data.dao.ProgressDao
import com.jommalay.learning.data.entities.AchievementEntity
import com.jommalay.learning.data.entities.ContentInfoEntity
import com.jommalay.learning.data.entities.ConversationEntity
import com.jommalay.learning.data.entities.ConversationLineEntity
import com.jommalay.learning.data.entities.DailyActivityEntity
import com.jommalay.learning.data.entities.ExampleSentenceEntity
import com.jommalay.learning.data.entities.FavoriteWordEntity
import com.jommalay.learning.data.entities.LearningSessionEntity
import com.jommalay.learning.data.entities.LessonEntity
import com.jommalay.learning.data.entities.LessonProgressEntity
import com.jommalay.learning.data.entities.LessonVocabularyEntity
import com.jommalay.learning.data.entities.ModuleEntity
import com.jommalay.learning.data.entities.QuizEntity
import com.jommalay.learning.data.entities.QuizResultEntity
import com.jommalay.learning.data.entities.UserProgressEntity
import com.jommalay.learning.data.entities.VocabularyEntity
import com.jommalay.learning.data.entities.WordProgressEntity
import com.jommalay.learning.data.entities.XpEventEntity
import kotlinx.coroutines.Dispatchers

/**
 * Every schema version is saved in app/schemas. To change a table: raise the version, write a
 * Migration, and test it. Never use a destructive migration, because it deletes user progress.
 */
@Database(
    version = 1,
    exportSchema = true,
    entities = [
        ModuleEntity::class, LessonEntity::class, VocabularyEntity::class, ExampleSentenceEntity::class,
        LessonVocabularyEntity::class, QuizEntity::class, ConversationEntity::class,
        ConversationLineEntity::class, ContentInfoEntity::class,
        UserProgressEntity::class, LessonProgressEntity::class, WordProgressEntity::class,
        FavoriteWordEntity::class, QuizResultEntity::class, LearningSessionEntity::class,
        DailyActivityEntity::class, XpEventEntity::class, AchievementEntity::class,
    ],
)
abstract class JomMalayDatabase : RoomDatabase() {
    abstract fun contentDao(): ContentDao
    abstract fun progressDao(): ProgressDao

    companion object {
        fun open(context: Context): JomMalayDatabase =
            Room.databaseBuilder<JomMalayDatabase>(context, "jom-malay.db").ready()

        /** For tests. Everything is gone when it closes. */
        fun inMemory(context: Context): JomMalayDatabase =
            Room.inMemoryDatabaseBuilder<JomMalayDatabase>(context).ready()

        private fun RoomDatabase.Builder<JomMalayDatabase>.ready(): JomMalayDatabase =
            setDriver(AndroidSQLiteDriver())
                .setQueryCoroutineContext(Dispatchers.IO)
                .build()
    }
}
