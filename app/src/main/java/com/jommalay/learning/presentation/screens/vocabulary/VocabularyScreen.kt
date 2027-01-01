package com.jommalay.learning.presentation.screens.vocabulary

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import com.jommalay.learning.R
import com.jommalay.learning.presentation.components.ScreenColumn
import com.jommalay.learning.presentation.components.SectionHeader
import com.jommalay.learning.presentation.navigation.TopLevelDestination

@Composable
fun VocabularyScreen() {
    ScreenColumn(Modifier.testTag(TopLevelDestination.VOCABULARY.screenTag)) {
        SectionHeader(
            title = stringResource(R.string.tab_vocabulary),
            malayTitle = stringResource(R.string.vocabulary_title_ms),
            body = stringResource(R.string.vocabulary_body),
        )
    }
}
