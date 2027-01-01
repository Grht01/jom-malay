package com.jommalay.learning.presentation.screens.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jommalay.learning.R
import com.jommalay.learning.domain.models.Achievement
import com.jommalay.learning.domain.models.AppSettings
import com.jommalay.learning.domain.models.Stats
import com.jommalay.learning.domain.usecases.XpRules
import com.jommalay.learning.presentation.LocalSettings
import com.jommalay.learning.presentation.appViewModel
import com.jommalay.learning.presentation.components.AvatarImage
import com.jommalay.learning.presentation.components.ChoiceRow
import com.jommalay.learning.presentation.components.JomCard
import com.jommalay.learning.presentation.components.JomProgressBar
import com.jommalay.learning.presentation.components.Pill
import com.jommalay.learning.presentation.components.ScreenColumn
import com.jommalay.learning.presentation.components.SectionHeader
import com.jommalay.learning.presentation.components.SectionTitle
import com.jommalay.learning.presentation.components.StatTile
import com.jommalay.learning.presentation.components.WeekChart
import com.jommalay.learning.presentation.navigation.TopLevelDestination
import com.jommalay.learning.presentation.theme.Spacing

private const val BADGES_SHOWN = 3

@Composable
fun ProfileScreen(onSettings: () -> Unit, onAchievements: () -> Unit) {
    val viewModel = appViewModel { ProfileViewModel(it) }
    val loaded by viewModel.state.collectAsStateWithLifecycle()
    var editing by rememberSaveable { mutableStateOf(false) }

    ScreenColumn(Modifier.testTag(TopLevelDestination.PROFILE.screenTag)) {
        Row(verticalAlignment = Alignment.Top) {
            Box(Modifier.weight(1f)) { SectionHeader("Profile", "Profil", "Your progress, badges and daily goal.") }
            IconButton(onSettings, Modifier.testTag("settings")) {
                Icon(painterResource(R.drawable.ic_settings), contentDescription = "Settings")
            }
        }
        val state = loaded ?: return@ScreenColumn
        IdentityCard(state) { editing = true }
        StatsGrid(state.stats)
        JomCard {
            Text("XP in the last 7 days", style = MaterialTheme.typography.titleMedium)
            if (state.stats.week.all { it.xp == 0 }) {
                Text(
                    "No XP this week yet. Finish a lesson and your first bar appears here.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            WeekChart(state.stats.week)
        }
        Badges(state.earned, onAchievements)
        JomCard {
            Text("Daily goal", style = MaterialTheme.typography.titleMedium)
            ChoiceRow(
                options = AppSettings.DAILY_GOALS,
                selected = LocalSettings.current.dailyGoal,
                label = { "$it XP" },
                tag = { "goal_$it" },
                onSelect = viewModel::setGoal,
            )
            Text(
                "20 XP is less than one new lesson. 80 XP is a busy day.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (editing) {
            EditProfileDialog(
                state.profile,
                onSave = { name, avatar ->
                    viewModel.save(name, avatar)
                    editing = false
                },
                onDismiss = { editing = false },
            )
        }
    }
}

@Composable
private fun IdentityCard(state: ProfileUiState, onEdit: () -> Unit) {
    val xp = state.stats.totalXp
    val level = XpRules.levelFor(xp)
    JomCard {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.lg)) {
            AvatarImage(state.profile.avatar, size = 84.dp)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                Text(state.profile.name.ifBlank { "Malay learner" }, style = MaterialTheme.typography.headlineSmall)
                Pill("${state.courseLevel.title} · Level $level")
            }
            IconButton(onEdit, Modifier.testTag("edit_profile")) {
                Icon(painterResource(R.drawable.ic_edit), contentDescription = "Edit name and picture")
            }
        }
        JomProgressBar(XpRules.levelProgress(xp))
        Text(
            "${XpRules.xpForLevel(level + 1) - xp} XP to level ${level + 1}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun StatsGrid(stats: Stats) {
    val tiles = listOf(
        Triple(R.drawable.ic_bolt, "${stats.totalXp}", "Total XP"),
        Triple(R.drawable.ic_nav_learn_filled, "${stats.lessonsPassed}", "Lessons passed"),
        Triple(R.drawable.ic_nav_vocabulary_filled, "${stats.wordsLearned}", "Words learned"),
        Triple(R.drawable.ic_check, stats.accuracyPercent?.let { "$it%" } ?: "–", "Quiz accuracy"),
        Triple(R.drawable.ic_fire, "${stats.currentStreak}", "Current streak"),
        Triple(R.drawable.ic_trophy, "${stats.longestStreak}", "Longest streak"),
    )
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
        SectionTitle("Statistics")
        tiles.chunked(2).forEach { pair ->
            Row(Modifier.height(IntrinsicSize.Min), Arrangement.spacedBy(Spacing.md)) {
                pair.forEach { (icon, value, label) -> StatTile(icon, value, label, Modifier.weight(1f).fillMaxHeight()) }
            }
        }
        Text(
            if (stats.sessions == 1) "1 learning session so far" else "${stats.sessions} learning sessions so far",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun Badges(earned: Set<Achievement>, onAll: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
        SectionTitle("Achievements") {
            TextButton(onAll, Modifier.testTag("all_achievements")) { Text("See all") }
        }
        val first = Achievement.entries.sortedByDescending { it in earned }.take(BADGES_SHOWN)
        Row(Modifier.height(IntrinsicSize.Min), Arrangement.spacedBy(Spacing.md)) {
            first.forEach { BadgeTile(it, it in earned, Modifier.weight(1f).fillMaxHeight()) }
        }
    }
}
