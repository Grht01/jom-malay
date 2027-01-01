package com.jommalay.learning.presentation.screens.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.border
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jommalay.learning.R
import com.jommalay.learning.domain.models.Achievement
import com.jommalay.learning.domain.models.Avatar
import com.jommalay.learning.domain.models.UserProfile
import com.jommalay.learning.presentation.appViewModel
import com.jommalay.learning.presentation.components.AvatarImage
import com.jommalay.learning.presentation.components.BackBar
import com.jommalay.learning.presentation.components.IconBadge
import com.jommalay.learning.presentation.components.JomCard
import com.jommalay.learning.presentation.components.JomDialog
import com.jommalay.learning.presentation.components.JomProgressBar
import com.jommalay.learning.presentation.components.ScreenColumn
import com.jommalay.learning.presentation.components.icon
import com.jommalay.learning.presentation.theme.Spacing

private const val MAX_NAME = 24

@Composable
fun AchievementsScreen(onBack: () -> Unit) {
    val viewModel = appViewModel { ProfileViewModel(it) }
    val state by viewModel.state.collectAsStateWithLifecycle()
    val earned = state?.earned.orEmpty()
    Column(
        Modifier
            .fillMaxSize()
            .testTag("achievements"),
    ) {
        BackBar("Achievements", onBack)
        ScreenColumn {
            JomCard {
                Text("${earned.size} of ${Achievement.entries.size} badges", style = MaterialTheme.typography.titleLarge)
                JomProgressBar(earned.size / Achievement.entries.size.toFloat(), color = MaterialTheme.colorScheme.tertiary)
            }
            Achievement.entries.chunked(2).forEach { pair ->
                Row(Modifier.height(IntrinsicSize.Min), Arrangement.spacedBy(Spacing.md)) {
                    pair.forEach { BadgeTile(it, it in earned, Modifier.weight(1f).fillMaxHeight(), showRule = true) }
                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

/** A badge. Locked badges are gray and say so, so color is not the only sign. */
@Composable
fun BadgeTile(achievement: Achievement, earned: Boolean, modifier: Modifier = Modifier, showRule: Boolean = false) {
    val scheme = MaterialTheme.colorScheme
    JomCard(modifier.semantics(mergeDescendants = true) {}, color = if (earned) scheme.tertiaryContainer else scheme.surface) {
        Column(
            Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Spacing.sm),
        ) {
            IconBadge(
                if (earned) achievement.icon else R.drawable.ic_lock,
                size = 56.dp,
                background = if (earned) scheme.tertiary else scheme.surfaceVariant,
                tint = if (earned) scheme.onTertiary else scheme.onSurfaceVariant,
            )
            val text = if (earned) scheme.onTertiaryContainer else scheme.onSurface
            Text(achievement.title, style = MaterialTheme.typography.titleSmall, color = text, textAlign = TextAlign.Center)
            if (showRule) {
                Text(
                    if (earned) "Earned" else achievement.rule,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (earned) text else scheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EditProfileDialog(profile: UserProfile, onSave: (String, Avatar) -> Unit, onDismiss: () -> Unit) {
    var name by rememberSaveable { mutableStateOf(profile.name) }
    var avatar by rememberSaveable { mutableStateOf(Avatar.entries.firstOrNull { it.name == profile.avatar } ?: Avatar.TAPIR) }
    JomDialog("Your profile", "Save", { onSave(name, avatar) }, onDismiss, dismiss = "Cancel") {
        OutlinedTextField(
            value = name,
            onValueChange = { name = it.take(MAX_NAME) },
            label = { Text("Name") },
            singleLine = true,
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("name"),
        )
        Text("Picture", style = MaterialTheme.typography.titleMedium)
        FlowRow(
            maxItemsInEachRow = 3,
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(Spacing.sm),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Avatar.entries.forEach { option ->
                AvatarImage(
                    option.name,
                    size = 76.dp,
                    modifier = Modifier
                        .clip(CircleShape)
                        .selectable(option == avatar, role = Role.RadioButton) { avatar = option }
                        .border(4.dp, if (option == avatar) MaterialTheme.colorScheme.primary else Color.Transparent, CircleShape)
                        .padding(6.dp)
                        .testTag("avatar_${option.name}"),
                )
            }
        }
    }
}
