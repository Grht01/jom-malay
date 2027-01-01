package com.jommalay.learning.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import com.jommalay.learning.R
import com.jommalay.learning.domain.models.Conversation
import com.jommalay.learning.domain.models.Lesson
import com.jommalay.learning.domain.models.LessonStatus
import com.jommalay.learning.presentation.theme.JomTheme
import com.jommalay.learning.presentation.theme.Spacing

/** Explains why a lesson is locked and leads to the one that opens it. */
@Composable
fun LockedLessonDialog(lesson: Lesson, current: Lesson?, onOpenCurrent: () -> Unit, onDismiss: () -> Unit) {
    JomDialog(
        title = "This lesson is locked",
        confirm = "Go to my lesson",
        onConfirm = onOpenCurrent,
        dismiss = "Close",
        onDismiss = onDismiss,
    ) {
        Text("“${lesson.title}” opens after you pass the lessons before it.", style = MaterialTheme.typography.bodyLarge)
        if (current != null) {
            Text("Next for you: Lesson ${current.position}, “${current.title}”.", style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
fun LessonRow(lesson: Lesson, status: LessonStatus, onClick: () -> Unit) {
    JomCard(onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
            IconBadge(
                icon = when (status) {
                    LessonStatus.PASSED -> R.drawable.ic_check
                    LessonStatus.CURRENT -> R.drawable.ic_play
                    LessonStatus.LOCKED -> R.drawable.ic_lock
                },
                background = when (status) {
                    LessonStatus.PASSED -> JomTheme.colors.correctContainer
                    LessonStatus.CURRENT -> MaterialTheme.colorScheme.tertiary
                    LessonStatus.LOCKED -> MaterialTheme.colorScheme.surfaceVariant
                },
                tint = when (status) {
                    LessonStatus.PASSED -> JomTheme.colors.onCorrectContainer
                    LessonStatus.CURRENT -> MaterialTheme.colorScheme.onTertiary
                    LessonStatus.LOCKED -> MaterialTheme.colorScheme.onSurfaceVariant
                },
            )
            Column(Modifier.weight(1f)) {
                Text(lesson.title, style = MaterialTheme.typography.titleMedium)
                Text(
                    "${lesson.level.title} · Lesson ${lesson.position} · ${lesson.minutes} min",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
fun ConversationRow(talk: Conversation, onClick: () -> Unit, modifier: Modifier = Modifier) {
    JomCard(modifier.testTag("talk_${talk.id}"), onClick = onClick, color = MaterialTheme.colorScheme.secondaryContainer, border = null) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
            IconBadge(R.drawable.ic_cat_conversation, background = MaterialTheme.colorScheme.surface)
            Column(Modifier.weight(1f)) {
                Text(talk.title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSecondaryContainer)
                Text(
                    "Conversation · ${if (talk.formal) "formal" else "everyday"}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                )
            }
            Icon(painterResource(R.drawable.ic_arrow_forward), null, tint = MaterialTheme.colorScheme.onSecondaryContainer)
        }
    }
}
