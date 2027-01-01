package com.jommalay.learning.presentation.quiz

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.jommalay.learning.R
import com.jommalay.learning.presentation.theme.JomTheme
import com.jommalay.learning.presentation.theme.Spacing

enum class OptionState { OPEN, SELECTED, RIGHT, WRONG, DIMMED }

/** One answer button. Right and wrong are shown with an icon as well as a color. */
@Composable
fun AnswerOption(
    state: OptionState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val jom = JomTheme.colors
    val scheme = MaterialTheme.colorScheme
    val background by animateColorAsState(
        when (state) {
            OptionState.RIGHT -> jom.correctContainer
            OptionState.WRONG -> jom.wrongContainer
            OptionState.SELECTED -> scheme.primaryContainer
            else -> scheme.surface
        },
        label = "option background",
    )
    val edge by animateColorAsState(
        when (state) {
            OptionState.RIGHT -> jom.correct
            OptionState.WRONG -> jom.wrong
            OptionState.SELECTED -> scheme.primary
            else -> scheme.outline
        },
        label = "option border",
    )
    val visible by animateFloatAsState(if (state == OptionState.DIMMED) 0.55f else 1f, label = "option alpha")
    Surface(
        onClick = onClick,
        enabled = state == OptionState.OPEN || state == OptionState.SELECTED,
        shape = MaterialTheme.shapes.medium,
        color = background,
        contentColor = when (state) {
            OptionState.RIGHT -> jom.onCorrectContainer
            OptionState.WRONG -> jom.onWrongContainer
            OptionState.SELECTED -> scheme.onPrimaryContainer
            else -> scheme.onSurface
        },
        border = BorderStroke(if (state == OptionState.OPEN || state == OptionState.DIMMED) 1.dp else 2.dp, edge),
        modifier = modifier
            .fillMaxWidth()
            .alpha(visible)
            .semantics {
                if (state == OptionState.RIGHT) stateDescription = "Right answer"
                if (state == OptionState.WRONG) stateDescription = "Wrong answer"
            },
    ) {
        Row(
            Modifier
                .heightIn(min = 56.dp)
                .padding(horizontal = Spacing.lg, vertical = Spacing.sm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
        ) {
            Box(Modifier.weight(1f)) { content() }
            when (state) {
                OptionState.RIGHT -> Icon(painterResource(R.drawable.ic_check), null, Modifier.size(24.dp))
                OptionState.WRONG -> Icon(painterResource(R.drawable.ic_close), null, Modifier.size(24.dp))
                else -> Unit
            }
        }
    }
}
