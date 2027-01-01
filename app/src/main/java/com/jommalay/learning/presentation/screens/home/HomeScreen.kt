package com.jommalay.learning.presentation.screens.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jommalay.learning.R
import com.jommalay.learning.domain.models.Category
import com.jommalay.learning.domain.models.Challenge
import com.jommalay.learning.domain.models.ChallengeState
import com.jommalay.learning.domain.models.ChallengeType
import com.jommalay.learning.domain.models.Lesson
import com.jommalay.learning.domain.models.Stats
import com.jommalay.learning.domain.models.UserProfile
import com.jommalay.learning.domain.usecases.XpRules
import com.jommalay.learning.presentation.LocalSettings
import com.jommalay.learning.presentation.appViewModel
import com.jommalay.learning.presentation.components.AvatarImage
import com.jommalay.learning.presentation.components.IconBadge
import com.jommalay.learning.presentation.components.JomButton
import com.jommalay.learning.presentation.components.JomCard
import com.jommalay.learning.presentation.components.JomProgressBar
import com.jommalay.learning.presentation.components.Pill
import com.jommalay.learning.presentation.components.ProgressRing
import com.jommalay.learning.presentation.components.ScreenColumn
import com.jommalay.learning.presentation.components.SectionTitle
import com.jommalay.learning.presentation.components.StatTile
import com.jommalay.learning.presentation.components.Translation
import com.jommalay.learning.presentation.components.batikPattern
import com.jommalay.learning.presentation.components.icon
import com.jommalay.learning.presentation.navigation.TopLevelDestination
import com.jommalay.learning.presentation.theme.JomTheme
import com.jommalay.learning.presentation.theme.Spacing

/** Everything the home screen can open. */
data class HomeActions(
    val openLesson: (String) -> Unit,
    val openCourse: () -> Unit,
    val openProfile: () -> Unit,
    val openCategory: (Category) -> Unit,
    val startChallenge: (Challenge) -> Unit,
)

@Composable
fun HomeScreen(actions: HomeActions) {
    val viewModel = appViewModel { HomeViewModel(it) }
    val loaded by viewModel.state.collectAsStateWithLifecycle()
    ScreenColumn(Modifier.testTag(TopLevelDestination.HOME.screenTag)) {
        val state = loaded ?: return@ScreenColumn
        Welcome(state.profile, state.stats, actions.openProfile)
        ContinueCard(state.nextLesson, state.stats, actions)
        TodayCard(state.stats)
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
            Row(Modifier.height(IntrinsicSize.Min), Arrangement.spacedBy(Spacing.md)) {
                val cell = Modifier.weight(1f).fillMaxHeight()
                StatTile(R.drawable.ic_bolt, "${state.stats.totalXp}", "Total XP", cell)
                StatTile(R.drawable.ic_nav_learn_filled, "${state.stats.lessonsPassed}", "Lessons", cell)
                StatTile(R.drawable.ic_nav_vocabulary_filled, "${state.stats.wordsLearned}", "Words", cell)
            }
            CourseProgress(state.stats)
        }
        state.challenge?.let { ChallengeCard(it, actions.startChallenge) }
        Categories(actions.openCategory)
    }
}

@Composable
private fun Welcome(profile: UserProfile, stats: Stats, onProfile: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
        Column(Modifier.weight(1f)) {
            Text(
                if (profile.name.isBlank()) "Selamat datang!" else "Selamat datang, ${profile.name}!",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.semantics { heading() },
            )
            Translation("Ready to learn Malay today?", "আজ মালয় শিখতে প্রস্তুত?", LocalSettings.current.translation, style = MaterialTheme.typography.bodyLarge)
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
            AvatarImage(
                profile.avatar,
                size = 60.dp,
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable(onClickLabel = "Open profile", onClick = onProfile),
            )
            Pill("Level ${XpRules.levelFor(stats.totalXp)}")
        }
    }
}

@Composable
private fun ContinueCard(lesson: Lesson?, stats: Stats, actions: HomeActions) {
    val onFeature = JomTheme.colors.onFeature
    Surface(
        color = JomTheme.colors.feature,
        contentColor = onFeature,
        shape = MaterialTheme.shapes.large,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            Modifier
                .batikPattern(MaterialTheme.colorScheme.tertiary)
                .padding(Spacing.xl),
            verticalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                    Text(
                        if (lesson == null) "Course finished" else "${lesson.level.title} · Lesson ${lesson.position}",
                        style = MaterialTheme.typography.titleSmall,
                    )
                    Text(lesson?.title ?: "You passed every lesson. Tahniah!", style = MaterialTheme.typography.headlineMedium)
                    if (lesson != null) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                            Icon(painterResource(R.drawable.ic_schedule), null, Modifier.size(18.dp))
                            Text("${lesson.minutes} minutes", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
                Image(painterResource(R.drawable.art_tapi_happy), contentDescription = null, modifier = Modifier.size(108.dp))
            }
            JomButton(
                text = when {
                    lesson == null -> "Review the course"
                    stats.lessonsPassed == 0 && stats.sessions == 0 -> "Start learning"
                    else -> "Continue learning"
                },
                onClick = { if (lesson == null) actions.openCourse() else actions.openLesson(lesson.id) },
                containerColor = MaterialTheme.colorScheme.tertiary,
                contentColor = MaterialTheme.colorScheme.onTertiary,
                trailingIcon = R.drawable.ic_arrow_forward,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("continue_learning"),
            )
        }
    }
}

@Composable
private fun TodayCard(stats: Stats) {
    val goal = LocalSettings.current.dailyGoal
    val reached = stats.todayXp >= goal
    JomCard {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.lg)) {
            ProgressRing(stats.todayXp / goal.toFloat(), color = if (reached) MaterialTheme.colorScheme.tertiary else JomTheme.colors.highlight) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("${stats.todayXp}", style = MaterialTheme.typography.titleLarge)
                    Text("of $goal XP", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                Text(if (reached) "Daily goal reached!" else "Today's goal", style = MaterialTheme.typography.titleMedium)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                    Icon(
                        painterResource(R.drawable.ic_fire),
                        contentDescription = null,
                        tint = if (stats.studiedToday) Color(0xFFF97316) else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(28.dp),
                    )
                    Text(
                        if (stats.currentStreak == 1) "1 day streak" else "${stats.currentStreak} day streak",
                        style = MaterialTheme.typography.titleLarge,
                    )
                }
                Text(
                    when {
                        stats.studiedToday -> "Nice work. Come back tomorrow to keep it."
                        stats.currentStreak > 0 -> "Finish a lesson or quiz today to keep your streak."
                        else -> "Finish a lesson or quiz to start a streak."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun CourseProgress(stats: Stats) {
    val share = if (stats.lessonsTotal == 0) 0f else stats.lessonsPassed / stats.lessonsTotal.toFloat()
    JomCard {
        Row {
            Text("Course progress", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
            Text("${(share * 100).toInt()}%", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
        }
        JomProgressBar(share)
        Text(
            "${stats.lessonsPassed} of ${stats.lessonsTotal} lessons, ${stats.wordsLearned} of ${stats.wordsTotal} words",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun ChallengeCard(state: ChallengeState, onStart: (Challenge) -> Unit) {
    val challenge = state.challenge
    val scheme = MaterialTheme.colorScheme
    JomCard(Modifier.testTag("challenge"), color = scheme.tertiaryContainer, border = null) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
            IconBadge(if (state.done) R.drawable.ic_check else R.drawable.ic_flag, background = scheme.tertiary, tint = scheme.onTertiary)
            Column(Modifier.weight(1f)) {
                Text("Daily challenge · ${XpRules.CHALLENGE} XP", style = MaterialTheme.typography.titleSmall, color = scheme.onTertiaryContainer)
                Text(
                    when (challenge.type) {
                        ChallengeType.NEW_WORDS -> "Learn ${challenge.target} new words"
                        ChallengeType.QUIZ -> "Complete one multiple choice quiz"
                        ChallengeType.TOPIC -> "Practice ${challenge.category?.title}"
                        ChallengeType.LISTENING -> "Complete a listening exercise"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    color = scheme.onTertiaryContainer,
                )
            }
        }
        if (challenge.target > 1) {
            JomProgressBar(state.progress / challenge.target.toFloat(), color = scheme.tertiary, track = scheme.surface)
            Text("${state.progress} of ${challenge.target}", style = MaterialTheme.typography.bodyMedium, color = scheme.onTertiaryContainer)
        }
        if (state.done) {
            Text("Done for today. Syabas!", style = MaterialTheme.typography.titleMedium, color = scheme.onTertiaryContainer)
        } else {
            JomButton(
                "Start the challenge",
                onClick = { onStart(challenge) },
                containerColor = scheme.onTertiaryContainer,
                contentColor = scheme.tertiaryContainer,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun Categories(onOpen: (Category) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
        SectionTitle("Explore topics")
        Category.entries.chunked(2).forEach { pair ->
            Row(Modifier.height(IntrinsicSize.Min), Arrangement.spacedBy(Spacing.md)) {
                pair.forEach { category ->
                    JomCard(
                        onClick = { onOpen(category) },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .testTag("category_${category.id}"),
                    ) {
                        IconBadge(category.icon)
                        Text(category.title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.heightIn(min = 48.dp))
                        Text(category.malayTitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                    }
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}
