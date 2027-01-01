package com.jommalay.learning.presentation.screens.lesson

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jommalay.learning.R
import com.jommalay.learning.domain.models.LessonDetail
import com.jommalay.learning.domain.models.Word
import com.jommalay.learning.presentation.LocalSettings
import com.jommalay.learning.presentation.appViewModel
import com.jommalay.learning.presentation.components.AutoSpeak
import com.jommalay.learning.presentation.components.JomButton
import com.jommalay.learning.presentation.components.JomCard
import com.jommalay.learning.presentation.components.Pill
import com.jommalay.learning.presentation.components.ResultScreen
import com.jommalay.learning.presentation.components.SentenceBlock
import com.jommalay.learning.presentation.components.SpeakButtons
import com.jommalay.learning.presentation.components.Translation
import com.jommalay.learning.presentation.quiz.AnswerFeedback
import com.jommalay.learning.presentation.quiz.QuestionView
import com.jommalay.learning.presentation.quiz.SessionFrame
import com.jommalay.learning.presentation.theme.Spacing

@Composable
fun LessonScreen(lessonId: String, onClose: () -> Unit, onOpenLesson: (String) -> Unit) {
    val viewModel = appViewModel(key = lessonId) { LessonViewModel(lessonId, it) }
    val loaded by viewModel.state.collectAsStateWithLifecycle()
    val state = loaded
    if (state == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        return
    }
    val result = state.result
    if (result != null) {
        val nextLesson = state.nextLessonId
        ResultScreen(
            summary = result,
            mainButton = when {
                !result.success -> "Try the questions again"
                nextLesson != null -> "Next lesson"
                else -> "Done"
            },
            onMain = {
                when {
                    !result.success -> viewModel.retry(fromStart = false)
                    nextLesson != null -> onOpenLesson(nextLesson)
                    else -> onClose()
                }
            },
            secondButton = if (result.success && nextLesson != null) "Back to the course" else if (!result.success) "Review the lesson" else null,
            onSecond = { if (result.success) onClose() else viewModel.retry(fromStart = true) },
        )
        return
    }

    val quiz = state.quiz
    SessionFrame(
        progress = state.progress,
        leaveText = if (state.part == LessonPart.Assessment) {
            "The assessment starts again from its first question next time. XP you already earned is safe."
        } else {
            "Your place in this lesson is saved. You can go on from here later."
        },
        onLeave = onClose,
        scrollKey = state.step,
        bottom = {
            val question = quiz?.current
            if (question != null) {
                AnswerFeedback(question, quiz.answered, viewModel::next)
            } else {
                TeachingButtons(
                    canGoBack = state.step > 0,
                    label = when (state.part) {
                        LessonPart.Intro -> "Start"
                        LessonPart.Sentences -> "Start the exercises"
                        else -> "Continue"
                    },
                    onBack = viewModel::back,
                    onNext = viewModel::next,
                )
            }
        },
    ) {
        AnimatedContent(
            targetState = state.step,
            transitionSpec = {
                val direction = if (targetState > initialState) 1 else -1
                (slideInHorizontally { it / 4 * direction } + fadeIn()) togetherWith
                    (slideOutHorizontally { -it / 4 * direction } + fadeOut())
            },
            label = "lesson step",
        ) { step ->
            // While a step slides out, it must keep showing its own content.
            val shown = if (step == state.step) state else state.copy(step = step)
            when (val part = shown.part) {
                LessonPart.Intro -> IntroPart(state.detail)
                is LessonPart.NewWord -> WordPart(state.detail.words[part.index], part.index + 1, state.detail.words.size)
                LessonPart.Sentences -> SentencesPart(state.detail)
                LessonPart.Exercises, LessonPart.Assessment -> {
                    val current = quiz?.current
                    if (step == state.step && current != null) {
                        Column(verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
                            Pill(
                                if (part == LessonPart.Assessment) {
                                    "Assessment ${quiz.index + 1} of ${quiz.questions.size}"
                                } else {
                                    "Practice ${quiz.index + 1} of ${quiz.questions.size}"
                                },
                            )
                            QuestionView(current, quiz.answered, viewModel::answer)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TeachingButtons(canGoBack: Boolean, label: String, onBack: () -> Unit, onNext: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(Spacing.lg),
        horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (canGoBack) TextButton(onBack) { Text("Back", style = MaterialTheme.typography.labelLarge) }
        JomButton(
            label,
            onNext,
            Modifier
                .weight(1f)
                .testTag("next"),
        )
    }
}

@Composable
private fun IntroPart(detail: LessonDetail) {
    val lesson = detail.lesson
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.lg)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                Text("${lesson.level.title} · Lesson ${lesson.position}", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                Text(lesson.title, style = MaterialTheme.typography.headlineLarge, modifier = Modifier.semantics { heading() })
            }
            Image(painterResource(R.drawable.art_tapi_happy), contentDescription = null, modifier = Modifier.size(110.dp))
        }
        Text(lesson.intro, style = MaterialTheme.typography.bodyLarge)
        JomCard {
            Text("In this lesson", style = MaterialTheme.typography.titleMedium)
            listOf(
                R.drawable.ic_nav_vocabulary to "${detail.words.size} new words",
                R.drawable.ic_cat_conversation to "Example sentences and a tip",
                R.drawable.ic_nav_practice to "${detail.exercises.size} exercises and ${detail.assessment.size} questions",
                R.drawable.ic_schedule to "About ${lesson.minutes} minutes",
            ).forEach { (icon, text) ->
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
                    Icon(painterResource(icon), null, Modifier.size(22.dp), tint = MaterialTheme.colorScheme.primary)
                    Text(text, style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
    }
}

@Composable
private fun WordPart(word: Word, number: Int, total: Int) {
    val mode = LocalSettings.current.translation
    AutoSpeak(word.malay)
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.lg)) {
        Pill("New word $number of $total")
        JomCard {
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(vertical = Spacing.lg),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(Spacing.md),
            ) {
                Text(word.malay, style = MaterialTheme.typography.headlineLarge, textAlign = TextAlign.Center)
                Text(word.pronunciation, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary, textAlign = TextAlign.Center)
                SpeakButtons(word.malay)
                Translation(
                    word.english,
                    word.bengali,
                    mode,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                )
            }
        }
        LessonExample(word)
    }
}

@Composable
private fun SentencesPart(detail: LessonDetail) {
    val mode = LocalSettings.current.translation
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.lg)) {
        Text("See it in sentences", style = MaterialTheme.typography.headlineMedium, modifier = Modifier.semantics { heading() })
        JomCard(color = MaterialTheme.colorScheme.tertiaryContainer) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                Icon(painterResource(R.drawable.ic_lightbulb), null, tint = MaterialTheme.colorScheme.onTertiaryContainer)
                Text(detail.lesson.noteTitle, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onTertiaryContainer)
            }
            Text(detail.lesson.note, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onTertiaryContainer)
        }
        JomCard {
            detail.sentences.forEachIndexed { index, sentence ->
                if (index > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                SentenceBlock(sentence, mode)
            }
        }
    }
}
