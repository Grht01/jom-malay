package com.jommalay.learning.presentation.screens.learn

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import com.jommalay.learning.R
import com.jommalay.learning.presentation.components.ScreenColumn
import com.jommalay.learning.presentation.components.SectionHeader
import com.jommalay.learning.presentation.navigation.TopLevelDestination

@Composable
fun LearnScreen() {
    ScreenColumn(Modifier.testTag(TopLevelDestination.LEARN.screenTag)) {
        SectionHeader(
            title = stringResource(R.string.tab_learn),
            malayTitle = stringResource(R.string.learn_title_ms),
            body = stringResource(R.string.learn_body),
        )
    }
}
