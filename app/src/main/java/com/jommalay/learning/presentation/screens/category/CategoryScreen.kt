package com.jommalay.learning.presentation.screens.category

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jommalay.learning.domain.models.Category
import com.jommalay.learning.domain.models.Lesson
import com.jommalay.learning.domain.models.LessonStatus
import com.jommalay.learning.domain.models.PracticeMode
import com.jommalay.learning.presentation.appViewModel
import com.jommalay.learning.presentation.components.BackBar
import com.jommalay.learning.presentation.components.ConversationRow
import com.jommalay.learning.presentation.components.IconBadge
import com.jommalay.learning.presentation.components.JomButton
import com.jommalay.learning.presentation.components.LessonRow
import com.jommalay.learning.presentation.components.LockedLessonDialog
import com.jommalay.learning.presentation.components.ScreenColumn
import com.jommalay.learning.presentation.components.SectionTitle
import com.jommalay.learning.presentation.components.WordRow
import com.jommalay.learning.presentation.components.icon
import com.jommalay.learning.presentation.screens.learn.CourseViewModel
import com.jommalay.learning.presentation.screens.vocabulary.VocabularyViewModel
import com.jommalay.learning.presentation.theme.Spacing

private const val PREVIEW_WORDS = 6

/** One topic: its words and conversations are always open, its lessons unlock in course order. */
@Composable
fun CategoryScreen(
    category: Category,
    onBack: () -> Unit,
    onOpenLesson: (String) -> Unit,
    onOpenWord: (String) -> Unit,
    onOpenConversation: (String) -> Unit,
    onPractice: (PracticeMode, Category) -> Unit,
) {
    val courseModel = appViewModel { CourseViewModel(it) }
    val wordsModel = appViewModel { VocabularyViewModel(it) }
    val course by courseModel.course.collectAsStateWithLifecycle()
    val allWords by wordsModel.words.collectAsStateWithLifecycle()
    var showAll by rememberSaveable { mutableStateOf(false) }
    var locked by remember { mutableStateOf<Lesson?>(null) }

    Column(
        Modifier
            .fillMaxSize()
            .testTag("category_page"),
    ) {
        BackBar(category.title, onBack)
        ScreenColumn {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.lg)) {
                IconBadge(category.icon, size = 64.dp)
                Column {
                    Text(category.malayTitle, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary)
                    Text(category.about, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            JomButton("Practice this topic", { onPractice(PracticeMode.QUIZ, category) }, Modifier.fillMaxWidth())
            val words = allWords.orEmpty().filter { it.word.category == category }
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                SectionTitle("Words (${words.size})") {
                    if (words.size > PREVIEW_WORDS) {
                        TextButton({ showAll = !showAll }) { Text(if (showAll) "Show fewer" else "Show all") }
                    }
                }
                (if (showAll) words else words.take(PREVIEW_WORDS)).forEach { item ->
                    WordRow(item, { onOpenWord(item.word.id) }, { wordsModel.toggleFavorite(item) })
                }
            }
            val shown = course ?: return@ScreenColumn
            val talks = shown.conversations.filter { it.category == category }
            if (talks.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    SectionTitle("Conversations")
                    talks.forEach { ConversationRow(it, { onOpenConversation(it.id) }) }
                }
            }
            val lessons = shown.lessons.filter { it.category == category }
            if (lessons.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    SectionTitle("Lessons")
                    lessons.forEach { lesson ->
                        val status = shown.status.getValue(lesson.id)
                        LessonRow(lesson, status) { if (status == LessonStatus.LOCKED) locked = lesson else onOpenLesson(lesson.id) }
                    }
                }
            }
        }
    }
    locked?.let { lesson ->
        LockedLessonDialog(
            lesson,
            course?.current,
            onOpenCurrent = {
                locked = null
                course?.current?.let { onOpenLesson(it.id) }
            },
            onDismiss = { locked = null },
        )
    }
}

private val Category.about: String
    get() = when (this) {
        Category.BASICS -> "The first words, sounds and greetings"
        Category.CONVERSATION -> "Talk about yourself and your day"
        Category.NUMBERS -> "Count, and say days, dates and times"
        Category.FOOD -> "Order, taste and enjoy"
        Category.TRAVEL -> "Get around and find your way"
        Category.SHOPPING -> "Ask for prices and sizes"
        Category.FAMILY -> "Family, friends and describing people"
        Category.WORK -> "Useful at the office and in class"
        Category.GRAMMAR -> "How Malay sentences work"
        Category.EXPRESSIONS -> "Say it the way Malaysians do"
    }
