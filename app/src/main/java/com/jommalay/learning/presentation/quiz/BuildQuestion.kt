package com.jommalay.learning.presentation.quiz

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.jommalay.learning.domain.models.Question
import com.jommalay.learning.domain.usecases.QuizScorer
import com.jommalay.learning.presentation.LocalSettings
import com.jommalay.learning.presentation.components.JomButton
import com.jommalay.learning.presentation.components.JomCard
import com.jommalay.learning.presentation.components.Translation
import com.jommalay.learning.presentation.theme.JomTheme
import com.jommalay.learning.presentation.theme.Sizes
import com.jommalay.learning.presentation.theme.Spacing

/** Scrambled words. Tap a word to place it, tap it again to take it back. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BuildQuestion(question: Question, answered: Answered?, onAnswer: (Given) -> Unit) {
    val words = question.choices.map { it.malay }
    val placed = remember { mutableStateListOf<Int>() }

    JomCard {
        Translation(
            question.english,
            question.bengali,
            LocalSettings.current.translation,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
    val edge = when (answered?.right) {
        true -> JomTheme.colors.correct
        false -> JomTheme.colors.wrong
        null -> MaterialTheme.colorScheme.outline
    }
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(if (answered == null) 1.dp else 2.dp, edge),
        modifier = Modifier
            .fillMaxWidth()
            .semantics { contentDescription = "Your sentence: " + placed.joinToString(" ") { words[it] } },
    ) {
        FlowRow(
            modifier = Modifier
                .heightIn(min = 76.dp)
                .padding(Spacing.md),
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
            verticalArrangement = Arrangement.spacedBy(Spacing.sm),
        ) {
            if (placed.isEmpty()) {
                Text(
                    "Tap the words in the right order",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(Spacing.sm),
                )
            }
            placed.forEach { index -> WordTile(words[index], enabled = answered == null) { placed.remove(index) } }
        }
    }
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(Spacing.sm, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(Spacing.sm),
    ) {
        words.forEachIndexed { index, word ->
            if (index in placed) {
                // Keeps the place of a used word, so the other words do not jump around.
                Box(
                    Modifier
                        .clip(MaterialTheme.shapes.small)
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                ) { WordTile(word, enabled = false, modifier = Modifier.alpha(0f)) {} }
            } else {
                WordTile(word, enabled = answered == null, modifier = Modifier.testTag("tile_$word")) { placed.add(index) }
            }
        }
    }
    if (answered == null) {
        JomButton(
            text = "Check",
            enabled = placed.size == words.size,
            onClick = {
                val sentence = placed.joinToString(" ") { words[it] }
                onAnswer(Given(sentence, QuizScorer.isRight(question, sentence)))
            },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("check"),
        )
    }
}

@Composable
private fun WordTile(word: String, enabled: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        shadowElevation = 1.dp,
        modifier = modifier,
    ) {
        Box(Modifier.heightIn(min = Sizes.touchTarget).padding(horizontal = Spacing.lg), contentAlignment = Alignment.Center) {
            Text(word, style = MaterialTheme.typography.titleMedium)
        }
    }
}
