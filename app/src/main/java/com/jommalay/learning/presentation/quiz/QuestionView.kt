package com.jommalay.learning.presentation.quiz

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.keyframes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import com.jommalay.learning.domain.models.Choice
import com.jommalay.learning.domain.models.Question
import com.jommalay.learning.domain.models.QuestionType
import com.jommalay.learning.domain.usecases.QuizScorer
import com.jommalay.learning.presentation.LocalSettings
import com.jommalay.learning.presentation.components.AutoSpeak
import com.jommalay.learning.presentation.components.JomCard
import com.jommalay.learning.presentation.components.SpeakButton
import com.jommalay.learning.presentation.components.SpeakButtons
import com.jommalay.learning.presentation.components.Translation
import com.jommalay.learning.presentation.components.animationsAllowed
import com.jommalay.learning.presentation.theme.Spacing

/** What the user did with a question. Only matching games use points other than 0 and 1. */
data class Given(val text: String, val right: Boolean, val earned: Int = if (right) 1 else 0, val possible: Int = 1)

/** Draws any kind of question. The screen around it shows the feedback and the Continue button. */
@Composable
fun QuestionView(question: Question, answered: Answered?, onAnswer: (Given) -> Unit, modifier: Modifier = Modifier) {
    val shake = remember { Animatable(0f) }
    val allowed = animationsAllowed()
    LaunchedEffect(answered) {
        if (answered?.right == false && allowed) {
            shake.animateTo(
                0f,
                keyframes {
                    durationMillis = 320
                    -14f at 50
                    12f at 110
                    -8f at 180
                    5f at 250
                },
            )
        }
    }
    Column(
        modifier
            .fillMaxWidth()
            .testTag("question_${question.type.name}")
            .graphicsLayer { translationX = shake.value * density },
        verticalArrangement = Arrangement.spacedBy(Spacing.xl),
    ) {
        Text(
            question.type.instruction,
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.semantics { heading() },
        )
        // A new question must start with fresh state, even if it has the same type.
        key(question.id) {
            when (question.type) {
                QuestionType.MATCH -> MatchQuestion(question, answered, onAnswer)
                QuestionType.BUILD -> BuildQuestion(question, answered, onAnswer)
                else -> ChoiceQuestion(question, answered, onAnswer)
            }
        }
    }
}

private val QuestionType.instruction: String
    get() = when (this) {
        QuestionType.CHOOSE_MEANING -> "What does this mean?"
        QuestionType.CHOOSE_MALAY -> "How do you say this in Malay?"
        QuestionType.MATCH -> "Match the pairs"
        QuestionType.BUILD -> "Build the sentence in Malay"
        QuestionType.FILL -> "Fill in the blank"
        QuestionType.LISTEN_WORD -> "What word do you hear?"
        QuestionType.LISTEN_SENTENCE -> "What sentence do you hear?"
        QuestionType.TRANSLATE -> "Choose the Malay sentence"
    }

@Composable
private fun ChoiceQuestion(question: Question, answered: Answered?, onAnswer: (Given) -> Unit) {
    val mode = LocalSettings.current.translation
    when (question.type) {
        QuestionType.CHOOSE_MEANING -> JomCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(question.malay, style = MaterialTheme.typography.headlineMedium, modifier = Modifier.weight(1f))
                SpeakButton(question.malay)
            }
            AutoSpeak(question.malay)
        }
        QuestionType.LISTEN_WORD, QuestionType.LISTEN_SENTENCE -> JomCard {
            SpeakButtons(question.malay, Modifier.align(Alignment.CenterHorizontally))
            AutoSpeak(question.malay, always = true)
        }
        QuestionType.FILL -> JomCard {
            // After the answer, the blank shows the right word.
            val sentence = if (answered == null) question.malay else question.malay.replace("_____", question.answers.first())
            Text(sentence, style = MaterialTheme.typography.headlineSmall)
            Translation(question.english, question.bengali, mode, style = MaterialTheme.typography.bodyLarge)
        }
        else -> JomCard {
            Translation(
                question.english,
                question.bengali,
                mode,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
    val order = remember { question.choices.shuffled() }
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
        order.forEachIndexed { index, choice ->
            val isRight = QuizScorer.isRight(question, choice.malay)
            AnswerOption(
                state = when {
                    answered == null -> OptionState.OPEN
                    isRight -> OptionState.RIGHT
                    answered.given == choice.malay -> OptionState.WRONG
                    else -> OptionState.DIMMED
                },
                onClick = { onAnswer(Given(choice.malay, isRight)) },
                modifier = Modifier.testTag(if (isRight) "option_right" else "option_wrong_$index"),
            ) {
                if (question.type == QuestionType.CHOOSE_MEANING) MeaningText(choice) else OptionText(choice.malay)
            }
        }
    }
}

@Composable
private fun MeaningText(choice: Choice) {
    Translation(
        choice.english,
        choice.bengali,
        LocalSettings.current.translation,
        style = MaterialTheme.typography.titleMedium,
        color = androidx.compose.material3.LocalContentColor.current,
    )
}

@Composable
private fun OptionText(text: String) =
    Text(text, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Start, modifier = Modifier.padding(vertical = Spacing.xs))
