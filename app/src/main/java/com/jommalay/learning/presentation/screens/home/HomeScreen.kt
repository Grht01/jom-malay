package com.jommalay.learning.presentation.screens.home

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.jommalay.learning.R
import com.jommalay.learning.presentation.components.JomButton
import com.jommalay.learning.presentation.components.ScreenColumn
import com.jommalay.learning.presentation.components.batikPattern
import com.jommalay.learning.presentation.navigation.TopLevelDestination
import com.jommalay.learning.presentation.theme.JomTheme
import com.jommalay.learning.presentation.theme.Spacing
import com.jommalay.learning.presentation.theme.bengali

@Composable
fun HomeScreen(onStartLearning: () -> Unit) {
    ScreenColumn(Modifier.testTag(TopLevelDestination.HOME.screenTag)) {
        WelcomeCard(onStartLearning)
    }
}

@Composable
private fun WelcomeCard(onStartLearning: () -> Unit) {
    Surface(
        color = JomTheme.colors.feature,
        contentColor = JomTheme.colors.onFeature,
        shape = MaterialTheme.shapes.large,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            Modifier
                .batikPattern(MaterialTheme.colorScheme.tertiary)
                .padding(Spacing.xl),
        ) {
            Text(
                text = stringResource(R.string.home_greeting),
                style = MaterialTheme.typography.headlineLarge,
                modifier = Modifier.semantics { heading() },
            )
            Text(
                text = stringResource(R.string.home_question),
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(top = Spacing.sm),
            )
            Text(
                text = stringResource(R.string.home_question_bn),
                style = MaterialTheme.typography.bodyLarge.bengali(),
            )
            JomButton(
                text = stringResource(R.string.home_start),
                onClick = onStartLearning,
                containerColor = MaterialTheme.colorScheme.tertiary,
                contentColor = MaterialTheme.colorScheme.onTertiary,
                trailingIcon = R.drawable.ic_arrow_forward,
                modifier = Modifier.padding(top = Spacing.xl),
            )
        }
    }
}
