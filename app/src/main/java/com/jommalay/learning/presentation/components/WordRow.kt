package com.jommalay.learning.presentation.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.jommalay.learning.R
import com.jommalay.learning.domain.models.WordItem
import com.jommalay.learning.presentation.LocalSettings
import com.jommalay.learning.presentation.theme.JomTheme
import com.jommalay.learning.presentation.theme.Spacing

/** One word in a list. The row opens the word, and the two buttons play it and save it. */
@Composable
fun WordRow(item: WordItem, onOpen: () -> Unit, onFavorite: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        onClick = onOpen,
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
            .fillMaxWidth()
            .testTag("word_${item.word.id}"),
    ) {
        Row(
            Modifier.padding(start = Spacing.lg, top = Spacing.sm, bottom = Spacing.sm, end = Spacing.xs),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                    Text(item.word.malay, style = MaterialTheme.typography.titleMedium)
                    if (item.learned) {
                        Icon(painterResource(R.drawable.ic_check), "Learned", Modifier.size(18.dp), tint = JomTheme.colors.highlight)
                    }
                }
                Translation(item.word.english, item.word.bengali, LocalSettings.current.translation)
            }
            SpeakButton(item.word.malay, size = 44.dp)
            FavoriteButton(item.favorite, onFavorite)
        }
    }
}

@Composable
fun FavoriteButton(on: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val scale by animateFloatAsState(if (on) 1.15f else 1f, spring(dampingRatio = 0.4f), label = "favorite")
    IconButton(onClick, modifier.testTag("favorite")) {
        Icon(
            painterResource(if (on) R.drawable.ic_favorite_filled else R.drawable.ic_favorite),
            contentDescription = if (on) "Remove from favorites" else "Add to favorites",
            tint = if (on) JomTheme.colors.wrong else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.scale(scale),
        )
    }
}
