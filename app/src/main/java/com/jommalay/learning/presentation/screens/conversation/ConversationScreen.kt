package com.jommalay.learning.presentation.screens.conversation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.jommalay.learning.LocalContainer
import com.jommalay.learning.R
import com.jommalay.learning.domain.models.Conversation
import com.jommalay.learning.domain.models.ConversationLine
import com.jommalay.learning.presentation.LocalSettings
import com.jommalay.learning.presentation.components.BackBar
import com.jommalay.learning.presentation.components.Pill
import com.jommalay.learning.presentation.components.ScreenColumn
import com.jommalay.learning.presentation.components.SpeakButton
import com.jommalay.learning.presentation.components.Translation
import com.jommalay.learning.presentation.theme.Spacing

@Composable
fun ConversationScreen(id: String, onBack: () -> Unit) {
    val content = LocalContainer.current.content
    val loaded by produceState<Pair<Conversation, List<ConversationLine>>?>(null, id) { value = content.conversation(id) }
    var showTranslation by rememberSaveable { mutableStateOf(true) }
    Column(
        Modifier
            .fillMaxSize()
            .testTag("conversation"),
    ) {
        BackBar(loaded?.first?.title.orEmpty(), onBack) {
            IconButton({ showTranslation = !showTranslation }) {
                Icon(
                    painterResource(if (showTranslation) R.drawable.ic_visibility else R.drawable.ic_visibility_off),
                    contentDescription = if (showTranslation) "Hide translations" else "Show translations",
                )
            }
        }
        val (talk, lines) = loaded ?: return@Column
        ScreenColumn {
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                Text(talk.setting, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Pill(if (talk.formal) "Formal Malay" else "Everyday Malay")
            }
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
                val first = lines.first().speaker
                lines.forEach { line -> Bubble(line, onLeft = line.speaker == first, showTranslation) }
            }
        }
    }
}

@Composable
private fun Bubble(line: ConversationLine, onLeft: Boolean, showTranslation: Boolean) {
    val scheme = MaterialTheme.colorScheme
    Column(Modifier.fillMaxWidth(), horizontalAlignment = if (onLeft) Alignment.Start else Alignment.End) {
        Text(
            line.speaker,
            style = MaterialTheme.typography.labelMedium,
            color = scheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = Spacing.sm, vertical = Spacing.xs),
        )
        Surface(
            color = if (onLeft) scheme.surface else scheme.primaryContainer,
            contentColor = if (onLeft) scheme.onSurface else scheme.onPrimaryContainer,
            shape = RoundedCornerShape(20.dp, 20.dp, if (onLeft) 20.dp else 6.dp, if (onLeft) 6.dp else 20.dp),
            border = if (onLeft) BorderStroke(1.dp, scheme.outlineVariant) else null,
            modifier = Modifier.fillMaxWidth(0.88f),
        ) {
            Row(Modifier.padding(Spacing.md), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                Column(Modifier.weight(1f)) {
                    Text(line.text.malay, style = MaterialTheme.typography.titleMedium)
                    if (showTranslation) {
                        Translation(
                            line.text.english,
                            line.text.bengali,
                            LocalSettings.current.translation,
                            color = if (onLeft) scheme.onSurfaceVariant else scheme.onPrimaryContainer,
                        )
                    }
                }
                SpeakButton(line.text.malay, size = 44.dp)
            }
        }
    }
}
