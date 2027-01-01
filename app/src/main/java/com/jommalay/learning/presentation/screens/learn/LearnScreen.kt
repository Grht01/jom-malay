package com.jommalay.learning.presentation.screens.learn

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jommalay.learning.R
import com.jommalay.learning.domain.models.Lesson
import com.jommalay.learning.domain.models.LessonStatus
import com.jommalay.learning.domain.models.Level
import com.jommalay.learning.domain.models.Module
import com.jommalay.learning.presentation.appViewModel
import com.jommalay.learning.presentation.components.ConversationRow
import com.jommalay.learning.presentation.components.JomProgressBar
import com.jommalay.learning.presentation.components.LockedLessonDialog
import com.jommalay.learning.presentation.components.SectionHeader
import com.jommalay.learning.presentation.components.animationsAllowed
import com.jommalay.learning.presentation.components.batikPattern
import com.jommalay.learning.presentation.components.icon
import com.jommalay.learning.presentation.navigation.TopLevelDestination
import com.jommalay.learning.presentation.theme.JomTheme
import com.jommalay.learning.presentation.theme.Sizes
import com.jommalay.learning.presentation.theme.Spacing
import kotlin.math.sin

@Composable
fun LearnScreen(onOpenLesson: (String) -> Unit, onOpenConversation: (String) -> Unit) {
    val viewModel = appViewModel { CourseViewModel(it) }
    val loaded by viewModel.course.collectAsStateWithLifecycle()
    var locked by remember { mutableStateOf<Lesson?>(null) }
    val list = rememberLazyListState()
    var placed by rememberSaveable { mutableStateOf(false) }

    Box(
        Modifier
            .fillMaxSize()
            .testTag(TopLevelDestination.LEARN.screenTag),
        contentAlignment = Alignment.TopCenter,
    ) {
        val course = loaded ?: return@Box
        // Opens the path at the user's own lesson the first time.
        LaunchedEffect(Unit) {
            if (!placed) {
                placed = true
                val target = course.indexOfCurrent()
                if (target > FIRST_ITEMS) list.scrollToItem(target - 2)
            }
        }
        LazyColumn(
            state = list,
            modifier = Modifier
                .widthIn(max = Sizes.contentMaxWidth)
                .fillMaxSize()
                .testTag("path"),
            contentPadding = PaddingValues(Spacing.lg),
        ) {
            item(key = "header") {
                SectionHeader("Learn", "Belajar", "One short lesson at a time, from your first greeting to long conversations.")
            }
            Level.entries.forEach { level ->
                val modules = course.modules.filter { it.level == level }
                item(key = "level_${level.number}") { LevelBanner(level, course, modules) }
                modules.forEach { module ->
                    item(key = module.id) { ModuleTitle(module) }
                    lessonNodes(course.lessonsOf(module), course) { lesson ->
                        if (course.status[lesson.id] == LessonStatus.LOCKED) locked = lesson else onOpenLesson(lesson.id)
                    }
                    val lessonIds = course.lessonsOf(module).map { it.id }
                    course.conversations.filter { it.lessonId in lessonIds }.forEach { talk ->
                        item(key = talk.id) {
                            ConversationRow(talk, { onOpenConversation(talk.id) }, Modifier.padding(vertical = Spacing.xs))
                        }
                    }
                }
            }
        }
        locked?.let { lesson ->
            LockedLessonDialog(
                lesson,
                course.current,
                onOpenCurrent = {
                    locked = null
                    course.current?.let { onOpenLesson(it.id) }
                },
                onDismiss = { locked = null },
            )
        }
    }
}

private const val FIRST_ITEMS = 4

/** The place of the current lesson in the list. Must follow the same order as the list above. */
private fun Course.indexOfCurrent(): Int {
    val goal = current?.id ?: return 0
    var index = 1
    Level.entries.forEach { level ->
        index++
        modules.filter { it.level == level }.forEach { module ->
            index++
            val inModule = lessonsOf(module)
            inModule.forEach { if (it.id == goal) return index else index++ }
            index += conversations.count { talk -> inModule.any { it.id == talk.lessonId } }
        }
    }
    return 0
}

@Composable
private fun LevelBanner(level: Level, course: Course, modules: List<Module>) {
    val lessons = modules.flatMap(course::lessonsOf)
    val passed = course.passedIn(lessons)
    Surface(
        color = JomTheme.colors.feature,
        contentColor = JomTheme.colors.onFeature,
        shape = MaterialTheme.shapes.large,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = Spacing.xl, bottom = Spacing.sm),
    ) {
        Column(
            Modifier
                .batikPattern(MaterialTheme.colorScheme.tertiary)
                .padding(Spacing.xl),
            verticalArrangement = Arrangement.spacedBy(Spacing.sm),
        ) {
            Text("Level ${level.number} · ${level.malayTitle}", style = MaterialTheme.typography.titleSmall)
            Text(level.title, style = MaterialTheme.typography.headlineMedium)
            JomProgressBar(
                if (lessons.isEmpty()) 0f else passed / lessons.size.toFloat(),
                color = MaterialTheme.colorScheme.tertiary,
                track = JomTheme.colors.onFeature.copy(alpha = 0.25f),
            )
            Text("$passed of ${lessons.size} lessons passed", style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun ModuleTitle(module: Module) {
    Column(Modifier.padding(top = Spacing.xl, bottom = Spacing.sm)) {
        Text("${module.position}. ${module.title}", style = MaterialTheme.typography.titleLarge)
        Text(module.malayTitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
    }
}

private fun LazyListScope.lessonNodes(lessons: List<Lesson>, course: Course, onClick: (Lesson) -> Unit) {
    lessons.forEachIndexed { index, lesson ->
        item(key = lesson.id) {
            LessonNode(
                lesson = lesson,
                status = course.status.getValue(lesson.id),
                lineToNext = index < lessons.lastIndex,
                onClick = { onClick(lesson) },
            )
        }
    }
}

/** How far each stop is moved to the right. Gives the path its gentle curve. */
private fun curve(position: Int) = 28.dp + 28.dp * sin(position * 1.3f)

@Composable
private fun LessonNode(lesson: Lesson, status: LessonStatus, lineToNext: Boolean, onClick: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val jom = JomTheme.colors
    val lineColor = if (status == LessonStatus.PASSED) jom.highlight else scheme.outline
    val from = curve(lesson.position)
    val to = curve(lesson.position + 1)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(96.dp)
            .drawBehind {
                if (!lineToNext) return@drawBehind
                val middle = 36.dp.toPx()
                drawLine(
                    color = lineColor,
                    start = Offset(from.toPx() + middle, size.height / 2),
                    end = Offset(to.toPx() + middle, size.height * 1.5f),
                    strokeWidth = 6.dp.toPx(),
                    cap = StrokeCap.Round,
                    pathEffect = if (status == LessonStatus.PASSED) null else PathEffect.dashPathEffect(floatArrayOf(2f, 14.dp.toPx())),
                )
            },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            onClick = onClick,
            color = androidx.compose.ui.graphics.Color.Transparent,
            shape = MaterialTheme.shapes.large,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("lesson_${lesson.id}")
                .semantics {
                    contentDescription = "Lesson ${lesson.position}, ${lesson.title}, " + when (status) {
                        LessonStatus.PASSED -> "passed"
                        LessonStatus.CURRENT -> "ready to start"
                        LessonStatus.LOCKED -> "locked"
                    }
                },
        ) {
            Row(
                Modifier.offset { androidx.compose.ui.unit.IntOffset(from.roundToPx(), 0) },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Spacing.md),
            ) {
                NodeCircle(lesson, status)
                Column(
                    Modifier
                        .weight(1f)
                        .padding(end = from + Spacing.sm),
                ) {
                    Text(
                        lesson.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = if (status == LessonStatus.LOCKED) scheme.onSurfaceVariant else scheme.onBackground,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        when (status) {
                            LessonStatus.PASSED -> "Passed. Tap to review"
                            LessonStatus.CURRENT -> "Start · ${lesson.minutes} min"
                            LessonStatus.LOCKED -> "${lesson.minutes} min"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (status == LessonStatus.LOCKED) scheme.onSurfaceVariant else scheme.primary,
                    )
                }
            }
        }
    }
}

@Composable
private fun NodeCircle(lesson: Lesson, status: LessonStatus) {
    val scheme = MaterialTheme.colorScheme
    val current = status == LessonStatus.CURRENT
    val pulse = if (current && animationsAllowed()) {
        val loop = rememberInfiniteTransition(label = "current lesson")
        loop.animateFloat(1f, 1.07f, infiniteRepeatable(tween(900), RepeatMode.Reverse), label = "pulse").value
    } else {
        1f
    }
    Surface(
        shape = CircleShape,
        color = when (status) {
            LessonStatus.PASSED -> scheme.primary
            LessonStatus.CURRENT -> scheme.tertiary
            LessonStatus.LOCKED -> scheme.surfaceVariant
        },
        contentColor = when (status) {
            LessonStatus.PASSED -> scheme.onPrimary
            LessonStatus.CURRENT -> scheme.onTertiary
            LessonStatus.LOCKED -> scheme.onSurfaceVariant
        },
        border = BorderStroke(4.dp, if (current) scheme.tertiaryContainer else scheme.background),
        shadowElevation = if (status == LessonStatus.LOCKED) 0.dp else 3.dp,
        modifier = Modifier
            .size(72.dp)
            .scale(pulse),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                painterResource(
                    when (status) {
                        LessonStatus.PASSED -> R.drawable.ic_check
                        LessonStatus.CURRENT -> lesson.category.icon
                        LessonStatus.LOCKED -> R.drawable.ic_lock
                    },
                ),
                contentDescription = null,
                modifier = Modifier.size(30.dp),
            )
        }
    }
}
