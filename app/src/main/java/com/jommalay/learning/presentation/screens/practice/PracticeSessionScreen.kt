package com.jommalay.learning.presentation.screens.practice

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jommalay.learning.R
import com.jommalay.learning.domain.models.Category
import com.jommalay.learning.domain.models.PracticeMode
import com.jommalay.learning.presentation.appViewModel
import com.jommalay.learning.presentation.components.Pill
import com.jommalay.learning.presentation.components.ResultScreen
import com.jommalay.learning.presentation.quiz.AnswerFeedback
import com.jommalay.learning.presentation.quiz.QuestionView
import com.jommalay.learning.presentation.quiz.SessionFrame

private const val LOW_TIME_SECONDS = 10

@Composable
fun PracticeSessionScreen(mode: PracticeMode, topic: Category?, timed: Boolean, onClose: () -> Unit) {
    val viewModel = appViewModel { PracticeViewModel(mode, topic, timed, it) }
    val loaded by viewModel.state.collectAsStateWithLifecycle()
    val state = loaded
    if (state == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        return
    }
    val result = state.result
    if (result != null) {
        ResultScreen(result, "Practice again", viewModel::start, "Done", onClose)
        return
    }
    val question = state.quiz.current ?: return
    SessionFrame(
        progress = state.quiz.progress,
        leaveText = "This practice session will not be saved.",
        onLeave = onClose,
        scrollKey = state.quiz.index,
        top = {
            state.secondsLeft?.let { seconds ->
                val low = seconds <= LOW_TIME_SECONDS
                Pill(
                    "$seconds s",
                    icon = R.drawable.ic_timer,
                    background = if (low) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.secondaryContainer,
                    tint = if (low) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSecondaryContainer,
                )
            }
        },
        bottom = { AnswerFeedback(question, state.quiz.answered, viewModel::next) },
    ) {
        QuestionView(question, state.quiz.answered, viewModel::answer)
    }
}
