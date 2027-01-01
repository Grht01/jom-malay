package com.jommalay.learning.presentation.screens.practice

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import com.jommalay.learning.R
import com.jommalay.learning.presentation.components.ScreenColumn
import com.jommalay.learning.presentation.components.SectionHeader
import com.jommalay.learning.presentation.navigation.TopLevelDestination

@Composable
fun PracticeScreen() {
    ScreenColumn(Modifier.testTag(TopLevelDestination.PRACTICE.screenTag)) {
        SectionHeader(
            title = stringResource(R.string.tab_practice),
            malayTitle = stringResource(R.string.practice_title_ms),
            body = stringResource(R.string.practice_body),
        )
    }
}
