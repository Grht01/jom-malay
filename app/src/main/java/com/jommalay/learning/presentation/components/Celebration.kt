package com.jommalay.learning.presentation.components

import android.provider.Settings
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.jommalay.learning.LocalContainer
import com.jommalay.learning.R
import com.jommalay.learning.domain.models.Achievement
import com.jommalay.learning.domain.models.Rewards
import com.jommalay.learning.presentation.LocalSettings
import com.jommalay.learning.presentation.theme.JomTheme
import com.jommalay.learning.presentation.theme.Sizes
import com.jommalay.learning.presentation.theme.Spacing
import com.jommalay.learning.services.sound.SoundEffect
import kotlin.math.sin
import kotlin.random.Random

/** False if the user turned animations off in the phone's settings. */
@Composable
fun animationsAllowed(): Boolean {
    val resolver = LocalContext.current.contentResolver
    return remember { Settings.Global.getFloat(resolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) > 0f }
}

private class Paper(random: Random) {
    val x = random.nextFloat()
    val delay = random.nextFloat() * 0.35f
    val speed = 0.8f + random.nextFloat() * 0.6f
    val sway = 0.02f + random.nextFloat() * 0.05f
    val spin = random.nextFloat() * 720f - 360f
    val width = 6f + random.nextFloat() * 6f
    val color = random.nextInt(5)
}

/** One burst of falling paper. It plays once and then draws nothing. */
@Composable
fun Confetti(modifier: Modifier = Modifier) {
    if (!animationsAllowed()) return
    val papers = remember { List(90) { Paper(Random(it * 31 + 7)) } }
    val time = remember { Animatable(0f) }
    val colors = listOf(
        JomTheme.colors.highlight,
        MaterialTheme.colorScheme.tertiary,
        JomTheme.colors.wrong,
        androidx.compose.ui.graphics.Color(0xFF3B82F6),
        androidx.compose.ui.graphics.Color(0xFFF97316),
    )
    LaunchedEffect(Unit) { time.animateTo(1f, tween(3200, easing = LinearEasing)) }
    Canvas(modifier.fillMaxSize()) {
        if (time.value >= 1f) return@Canvas
        papers.forEach { paper ->
            val t = ((time.value - paper.delay) * paper.speed / 0.65f)
            if (t <= 0f || t > 1.1f) return@forEach
            val center = Offset(
                x = (paper.x + sin(t * 12f + paper.x * 10f) * paper.sway) * size.width,
                y = (t * 1.1f - 0.05f) * size.height,
            )
            val piece = Size(paper.width.dp.toPx(), paper.width.dp.toPx() * 0.6f)
            rotate(paper.spin * t, center) {
                drawRect(colors[paper.color], Offset(center.x - piece.width / 2, center.y - piece.height / 2), piece)
            }
        }
    }
}

/** What the result screen after a lesson or a practice session shows. */
data class ResultSummary(
    val success: Boolean,
    val title: String,
    val body: String,
    val right: Int,
    val total: Int,
    val rewards: Rewards,
    val countLabel: String = "right",
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ResultScreen(
    summary: ResultSummary,
    mainButton: String,
    onMain: () -> Unit,
    secondButton: String?,
    onSecond: () -> Unit,
) {
    val sounds = LocalContainer.current.sounds
    val soundOn = LocalSettings.current.soundEffects
    val pop = remember { Animatable(0.6f) }
    LaunchedEffect(Unit) {
        if (soundOn) sounds.play(if (summary.success) SoundEffect.FINISHED else SoundEffect.WRONG)
        pop.animateTo(1f, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessLow))
    }
    Box(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("result"),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .widthIn(max = Sizes.contentMaxWidth)
                    .verticalScroll(rememberScrollState())
                    .padding(Spacing.xl),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(Spacing.lg, Alignment.CenterVertically),
            ) {
                Image(
                    painterResource(if (summary.success) R.drawable.art_tapi_cheer else R.drawable.art_tapi_sad),
                    contentDescription = null,
                    modifier = Modifier
                        .size(190.dp)
                        .scale(pop.value),
                )
                Text(
                    summary.title,
                    style = MaterialTheme.typography.headlineLarge,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.semantics { heading() },
                )
                Text(
                    summary.body,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(Spacing.sm),
                ) {
                    Pill("${summary.right} of ${summary.total} ${summary.countLabel}", icon = R.drawable.ic_check)
                    if (summary.rewards.xp > 0) {
                        Pill(
                            "+${summary.rewards.xp} XP",
                            icon = R.drawable.ic_bolt,
                            background = MaterialTheme.colorScheme.tertiaryContainer,
                            tint = MaterialTheme.colorScheme.onTertiaryContainer,
                        )
                    }
                    summary.rewards.newStreak?.let {
                        Pill(if (it == 1) "1 day streak" else "$it day streak", icon = R.drawable.ic_fire)
                    }
                    if (summary.rewards.challengeDone) Pill("Daily challenge done", icon = R.drawable.ic_flag)
                }
                summary.rewards.achievements.forEach { AchievementUnlocked(it) }
            }
            Column(
                Modifier
                    .widthIn(max = Sizes.contentMaxWidth)
                    .fillMaxWidth()
                    .padding(horizontal = Spacing.xl, vertical = Spacing.lg),
            ) {
                JomButton(mainButton, onMain, Modifier.fillMaxWidth())
                if (secondButton != null) {
                    TextButton(onSecond, Modifier.fillMaxWidth()) {
                        Text(secondButton, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
        if (summary.success) Confetti()
    }
}

@Composable
private fun AchievementUnlocked(achievement: Achievement) {
    val pop = remember { Animatable(0f) }
    LaunchedEffect(Unit) { pop.animateTo(1f, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessVeryLow)) }
    JomCard(Modifier.scale(pop.value), color = MaterialTheme.colorScheme.tertiaryContainer) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
            IconBadge(
                achievement.icon,
                background = MaterialTheme.colorScheme.tertiary,
                tint = MaterialTheme.colorScheme.onTertiary,
            )
            Column {
                Text("New badge", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onTertiaryContainer)
                Text(achievement.title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onTertiaryContainer)
            }
        }
    }
}

val Achievement.icon: Int
    get() = when (this) {
        Achievement.FIRST_LESSON -> R.drawable.ic_flag
        Achievement.FIRST_10_WORDS, Achievement.WORDS_100, Achievement.WORDS_300 -> R.drawable.ic_nav_vocabulary_filled
        Achievement.STREAK_5 -> R.drawable.ic_fire
        Achievement.LESSONS_10 -> R.drawable.ic_star
        Achievement.QUIZ_CHAMPION -> R.drawable.ic_trophy
        Achievement.BEGINNER_DONE, Achievement.ELEMENTARY_DONE, Achievement.INTERMEDIATE_DONE -> R.drawable.ic_nav_learn_filled
    }
