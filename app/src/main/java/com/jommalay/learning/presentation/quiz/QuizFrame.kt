package com.jommalay.learning.presentation.quiz

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.jommalay.learning.LocalContainer
import com.jommalay.learning.R
import com.jommalay.learning.domain.models.Question
import com.jommalay.learning.domain.models.QuestionType
import com.jommalay.learning.presentation.LocalSettings
import com.jommalay.learning.presentation.components.JomButton
import com.jommalay.learning.presentation.components.JomDialog
import com.jommalay.learning.presentation.components.JomProgressBar
import com.jommalay.learning.presentation.components.Translation
import com.jommalay.learning.presentation.theme.JomTheme
import com.jommalay.learning.presentation.theme.Sizes
import com.jommalay.learning.presentation.theme.Spacing
import com.jommalay.learning.services.sound.SoundEffect

/**
 * The frame of every lesson and practice session: a close button and progress bar on top, the
 * content in the middle and one main button or the answer feedback at the bottom.
 */
@Composable
fun SessionFrame(
    progress: Float,
    leaveText: String,
    onLeave: () -> Unit,
    top: @Composable () -> Unit = {},
    bottom: @Composable () -> Unit,
    scrollKey: Any?,
    content: @Composable () -> Unit,
) {
    var askToLeave by remember { mutableStateOf(false) }
    BackHandler { askToLeave = true }
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        Row(
            Modifier
                .widthIn(max = Sizes.contentMaxWidth)
                .fillMaxWidth()
                .padding(end = Spacing.lg),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
        ) {
            IconButton({ askToLeave = true }, Modifier.testTag("close")) {
                Icon(painterResource(R.drawable.ic_close), contentDescription = "Close")
            }
            JomProgressBar(progress, Modifier.weight(1f))
            top()
        }
        val scroll = rememberScrollState()
        LaunchedEffect(scrollKey) { scroll.scrollTo(0) }
        Box(
            Modifier
                .weight(1f)
                .widthIn(max = Sizes.contentMaxWidth)
                .fillMaxWidth()
                .verticalScroll(scroll)
                .padding(Spacing.lg),
        ) { content() }
        Box(Modifier.widthIn(max = Sizes.contentMaxWidth)) { bottom() }
    }
    if (askToLeave) {
        JomDialog(
            title = "Leave now?",
            confirm = "Keep going",
            onConfirm = { askToLeave = false },
            dismiss = "Leave",
            onDismiss = onLeave,
            onCancel = { askToLeave = false },
        ) { Text(leaveText, style = MaterialTheme.typography.bodyLarge) }
    }
}

/** Slides in after an answer: right or wrong, the right answer, and why. */
@Composable
fun AnswerFeedback(question: Question, answered: Answered?, onContinue: () -> Unit) {
    val sounds = LocalContainer.current.sounds
    val soundOn = LocalSettings.current.soundEffects
    LaunchedEffect(answered) {
        if (answered != null && soundOn) sounds.play(if (answered.right) SoundEffect.RIGHT else SoundEffect.WRONG)
    }
    AnimatedVisibility(answered != null, enter = slideInVertically { it }) {
        val result = answered ?: return@AnimatedVisibility
        val jom = JomTheme.colors
        val onColor = if (result.right) jom.onCorrectContainer else jom.onWrongContainer
        Surface(
            color = if (result.right) jom.correctContainer else jom.wrongContainer,
            contentColor = onColor,
            shape = MaterialTheme.shapes.large,
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.sm)
                .semantics { liveRegion = LiveRegionMode.Polite },
        ) {
            Column(Modifier.padding(Spacing.lg), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    Icon(painterResource(if (result.right) R.drawable.ic_check else R.drawable.ic_close), null, Modifier.size(28.dp))
                    Text(
                        if (result.right) "Betul! That is right" else "Not quite",
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.weight(1f),
                    )
                    if (result.xp > 0) Text("+${result.xp} XP", style = MaterialTheme.typography.titleMedium)
                }
                if (!result.right && question.type != QuestionType.MATCH) {
                    Text("Right answer", style = MaterialTheme.typography.titleSmall)
                    if (question.type == QuestionType.CHOOSE_MEANING) {
                        // The options were meanings, so the right answer is a meaning too.
                        Translation(
                            question.english,
                            question.bengali,
                            LocalSettings.current.translation,
                            style = MaterialTheme.typography.titleMedium,
                            color = onColor,
                        )
                    } else {
                        Text(question.answers.first(), style = MaterialTheme.typography.titleMedium)
                    }
                }
                Text(question.explanation, style = MaterialTheme.typography.bodyMedium)
                JomButton(
                    "Continue",
                    onContinue,
                    Modifier
                        .fillMaxWidth()
                        .testTag("continue"),
                )
            }
        }
    }
}
