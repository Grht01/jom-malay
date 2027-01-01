package com.jommalay.learning.presentation.quiz

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.jommalay.learning.LocalContainer
import com.jommalay.learning.domain.models.Question
import com.jommalay.learning.presentation.LocalSettings
import com.jommalay.learning.presentation.components.Translation
import com.jommalay.learning.presentation.theme.Spacing
import com.jommalay.learning.services.sound.SoundEffect
import kotlinx.coroutines.delay

private const val WRONG_PAIR_MS = 600L

/** Malay on the left, meanings on the right. Finishes when every pair has been found. */
@Composable
fun MatchQuestion(question: Question, answered: Answered?, onAnswer: (Given) -> Unit) {
    val pairs = question.choices
    val right = remember { pairs.indices.shuffled() }
    val found = remember { mutableStateListOf<Int>() }
    var malay by remember { mutableStateOf<Int?>(null) }
    var meaning by remember { mutableStateOf<Int?>(null) }
    var mistakes by remember { mutableIntStateOf(0) }
    val mode = LocalSettings.current.translation
    val soundOn = LocalSettings.current.soundEffects
    val sounds = LocalContainer.current.sounds

    LaunchedEffect(malay, meaning) {
        val first = malay ?: return@LaunchedEffect
        val second = meaning ?: return@LaunchedEffect
        if (first == second) {
            found.add(first)
            if (soundOn && found.size < pairs.size) sounds.play(SoundEffect.RIGHT)
        } else {
            mistakes++
            if (soundOn) sounds.play(SoundEffect.WRONG)
            delay(WRONG_PAIR_MS)
        }
        malay = null
        meaning = null
        if (found.size == pairs.size) {
            val points = (pairs.size - mistakes).coerceAtLeast(0)
            onAnswer(Given("", right = mistakes <= 1, earned = points, possible = pairs.size))
        }
    }

    fun state(index: Int, selected: Int?): OptionState = when {
        index in found || answered != null -> OptionState.RIGHT
        index == selected && malay != null && meaning != null && malay != meaning -> OptionState.WRONG
        index == selected -> OptionState.SELECTED
        else -> OptionState.OPEN
    }

    Column(verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
        pairs.indices.forEach { row ->
            // Both cells in a row are as tall as the taller one.
            Row(
                Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(Spacing.md),
            ) {
                AnswerOption(
                    state = state(row, malay),
                    onClick = { if (malay == null || meaning == null) malay = row },
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .testTag("left_$row"),
                ) { Text(pairs[row].malay, style = MaterialTheme.typography.titleMedium) }
                val index = right[row]
                AnswerOption(
                    state = state(index, meaning),
                    onClick = { if (malay == null || meaning == null) meaning = index },
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .testTag("right_$index"),
                ) {
                    Translation(pairs[index].english, pairs[index].bengali, mode, color = LocalContentColor.current)
                }
            }
        }
    }
}
