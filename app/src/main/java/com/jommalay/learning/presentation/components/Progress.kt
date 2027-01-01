package com.jommalay.learning.presentation.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.jommalay.learning.domain.models.DayXp
import com.jommalay.learning.presentation.theme.JomTheme
import com.jommalay.learning.presentation.theme.Spacing
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

private const val PROGRESS_MS = 600

@Composable
fun JomProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    height: Dp = 12.dp,
    color: Color = JomTheme.colors.highlight,
    track: Color = MaterialTheme.colorScheme.surfaceVariant,
) {
    val shown by animateFloatAsState(progress.coerceIn(0f, 1f), tween(PROGRESS_MS), label = "progress bar")
    Box(
        modifier
            .fillMaxWidth()
            .height(height)
            .clip(CircleShape)
            .background(track)
            .semantics { progressBarRangeInfo = ProgressBarRangeInfo(progress.coerceIn(0f, 1f), 0f..1f) },
    ) {
        Box(
            Modifier
                .fillMaxHeight()
                .fillMaxWidth(shown)
                .clip(CircleShape)
                .background(color),
        )
    }
}

@Composable
fun ProgressRing(
    progress: Float,
    modifier: Modifier = Modifier,
    size: Dp = 84.dp,
    stroke: Dp = 10.dp,
    color: Color = JomTheme.colors.highlight,
    track: Color = MaterialTheme.colorScheme.surfaceVariant,
    content: @Composable () -> Unit,
) {
    val shown by animateFloatAsState(progress.coerceIn(0f, 1f), tween(PROGRESS_MS), label = "progress ring")
    Box(modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val width = stroke.toPx()
            val area = Size(this.size.width - width, this.size.height - width)
            val start = Offset(width / 2, width / 2)
            drawArc(track, 0f, 360f, false, start, area, style = Stroke(width))
            if (shown > 0f) drawArc(color, -90f, 360f * shown, false, start, area, style = Stroke(width, cap = StrokeCap.Round))
        }
        content()
    }
}

/** XP for the last seven days. The tallest bar is the best day, and today has the strong color. */
@Composable
fun WeekChart(days: List<DayXp>, modifier: Modifier = Modifier) {
    val best = days.maxOfOrNull { it.xp }?.coerceAtLeast(1) ?: 1
    Row(
        modifier
            .fillMaxWidth()
            .height(150.dp),
        horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
    ) {
        days.forEachIndexed { index, day ->
            val today = index == days.lastIndex
            val weekday = LocalDate.ofEpochDay(day.epochDay).dayOfWeek
            val height by animateFloatAsState(day.xp.toFloat() / best, tween(PROGRESS_MS), label = "bar")
            Column(
                Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .semantics(mergeDescendants = true) {
                        contentDescription = "${weekday.getDisplayName(TextStyle.FULL, Locale.ENGLISH)}: ${day.xp} XP"
                    },
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(if (day.xp > 0) "${day.xp}" else "", style = MaterialTheme.typography.labelSmall)
                Box(
                    Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(vertical = Spacing.xs),
                    contentAlignment = Alignment.BottomCenter,
                ) {
                    Box(
                        Modifier
                            .fillMaxWidth(0.72f)
                            .fillMaxHeight(height.coerceAtLeast(0.04f))
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                when {
                                    day.xp == 0 -> MaterialTheme.colorScheme.surfaceVariant
                                    today -> JomTheme.colors.highlight
                                    else -> JomTheme.colors.highlight.copy(alpha = 0.45f)
                                },
                            ),
                    )
                }
                Text(
                    weekday.getDisplayName(TextStyle.SHORT, Locale.ENGLISH),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (today) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
