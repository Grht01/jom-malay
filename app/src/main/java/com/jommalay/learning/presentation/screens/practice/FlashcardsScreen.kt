package com.jommalay.learning.presentation.screens.practice

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jommalay.learning.R
import com.jommalay.learning.domain.models.Rewards
import com.jommalay.learning.domain.models.WordItem
import com.jommalay.learning.presentation.LocalSettings
import com.jommalay.learning.presentation.appViewModel
import com.jommalay.learning.presentation.components.AutoSpeak
import com.jommalay.learning.presentation.components.BackBar
import com.jommalay.learning.presentation.components.EmptyState
import com.jommalay.learning.presentation.components.FavoriteButton
import com.jommalay.learning.presentation.components.JomButton
import com.jommalay.learning.presentation.components.JomProgressBar
import com.jommalay.learning.presentation.components.ResultScreen
import com.jommalay.learning.presentation.components.ResultSummary
import com.jommalay.learning.presentation.components.SpeakButton
import com.jommalay.learning.presentation.components.Translation
import com.jommalay.learning.presentation.screens.vocabulary.WordFilter
import com.jommalay.learning.presentation.theme.Sizes
import com.jommalay.learning.presentation.theme.Spacing

private const val FLIP_MS = 400

@Composable
fun FlashcardsScreen(filter: WordFilter, onClose: () -> Unit) {
    val viewModel = appViewModel { FlashcardsViewModel(filter, it) }
    val loaded by viewModel.state.collectAsStateWithLifecycle()
    val state = loaded
    if (state == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        return
    }
    if (state.finished) {
        val learned = state.cards.count { it.learned }
        ResultScreen(
            ResultSummary(
                success = true,
                title = "Deck finished",
                body = "You went through ${state.cards.size} cards. $learned of them are marked as learned.",
                right = learned,
                total = state.cards.size,
                rewards = Rewards(),
                countLabel = "learned",
            ),
            mainButton = "New deck",
            onMain = viewModel::deal,
            secondButton = "Done",
            onSecond = onClose,
        )
        return
    }
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        BackBar("Flashcards", onClose)
        val card = state.card
        if (card == null) {
            EmptyState("No cards here yet", "Add favorites or learn some words first, or choose another list.") {
                JomButton("Go back", onClose)
            }
            return@Column
        }
        Column(
            Modifier
                .widthIn(max = Sizes.contentMaxWidth)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(Spacing.lg),
            verticalArrangement = Arrangement.spacedBy(Spacing.lg),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
                JomProgressBar((state.index + 1f) / state.cards.size, Modifier.weight(1f))
                Text("${state.index + 1} / ${state.cards.size}", style = MaterialTheme.typography.titleSmall)
            }
            key(card.word.id) { FlipCard(card, onFavorite = { viewModel.setFavorite(card) }) }
            LearnedButton(card) { viewModel.setLearned(card) }
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
                OutlinedButton(
                    onClick = viewModel::previous,
                    enabled = state.index > 0,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = Sizes.touchTarget),
                ) { Text("Previous", style = MaterialTheme.typography.labelLarge) }
                JomButton(
                    if (state.index == state.cards.lastIndex) "Finish" else "Next",
                    viewModel::next,
                    Modifier
                        .weight(1f)
                        .testTag("next_card"),
                )
            }
        }
    }
}

@Composable
fun LearnedButton(item: WordItem, onClick: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        color = if (item.learned) scheme.primaryContainer else scheme.surface,
        contentColor = if (item.learned) scheme.onPrimaryContainer else scheme.onSurface,
        border = BorderStroke(1.dp, if (item.learned) scheme.primary else scheme.outline),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("learned"),
    ) {
        Row(
            Modifier.heightIn(min = Sizes.touchTarget),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm, Alignment.CenterHorizontally),
        ) {
            if (item.learned) Icon(painterResource(R.drawable.ic_check), null)
            Text(if (item.learned) "Learned" else "Mark as learned", style = MaterialTheme.typography.labelLarge)
        }
    }
}

/** Malay on the front, meanings on the back. Tap to turn it over. */
@Composable
private fun FlipCard(item: WordItem, onFavorite: () -> Unit) {
    var flipped by remember { mutableStateOf(false) }
    val angle by animateFloatAsState(if (flipped) 180f else 0f, tween(FLIP_MS), label = "card flip")
    val showsBack = angle > 90f
    AutoSpeak(item.word.malay)
    Surface(
        onClick = { flipped = !flipped },
        shape = MaterialTheme.shapes.extraLarge,
        color = if (showsBack) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("flashcard")
            .graphicsLayer {
                rotationY = angle
                cameraDistance = 14f * density
            },
    ) {
        // The back is drawn mirrored, so it reads the right way round after the turn.
        Box(
            Modifier
                .heightIn(min = 330.dp)
                .graphicsLayer { if (showsBack) rotationY = 180f },
        ) {
            FavoriteButton(item.favorite, onFavorite, Modifier.align(Alignment.TopEnd).padding(Spacing.sm))
            // Near the edge, so a tap in the middle always turns the card.
            SpeakButton(item.word.malay, Modifier.align(Alignment.BottomCenter).padding(bottom = Spacing.lg), size = 56.dp)
            Column(
                Modifier
                    .align(Alignment.Center)
                    .fillMaxWidth()
                    .padding(horizontal = Spacing.xl, vertical = 84.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(Spacing.md),
            ) {
                if (showsBack) {
                    Translation(
                        item.word.english,
                        item.word.bengali,
                        LocalSettings.current.translation,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        textAlign = TextAlign.Center,
                    )
                } else {
                    Text(item.word.malay, style = MaterialTheme.typography.headlineLarge, textAlign = TextAlign.Center)
                    Text(item.word.pronunciation, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                    Text("Tap the card to see the meaning", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}
