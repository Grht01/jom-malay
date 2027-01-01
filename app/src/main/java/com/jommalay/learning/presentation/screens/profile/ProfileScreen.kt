package com.jommalay.learning.presentation.screens.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.jommalay.learning.AppContainer
import com.jommalay.learning.R
import com.jommalay.learning.domain.models.ThemeMode
import com.jommalay.learning.presentation.components.ChoiceRow
import com.jommalay.learning.presentation.components.ScreenColumn
import com.jommalay.learning.presentation.components.SectionHeader
import com.jommalay.learning.presentation.navigation.TopLevelDestination
import com.jommalay.learning.presentation.theme.Spacing

@Composable
fun ProfileScreen(container: AppContainer) {
    val viewModel: ProfileViewModel = viewModel(factory = ProfileViewModel.factory(container.settingsStore))
    val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()

    ScreenColumn(Modifier.testTag(TopLevelDestination.PROFILE.screenTag)) {
        SectionHeader(
            title = stringResource(R.string.tab_profile),
            malayTitle = stringResource(R.string.profile_title_ms),
            body = stringResource(R.string.profile_body),
        )
        AppearanceCard(selected = themeMode, onSelect = viewModel::chooseTheme)
    }
}

@Composable
private fun AppearanceCard(selected: ThemeMode?, onSelect: (ThemeMode) -> Unit) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.large,
        shadowElevation = Spacing.xs / 2,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(Spacing.lg),
            verticalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            Text(stringResource(R.string.appearance_title), style = MaterialTheme.typography.titleLarge)
            ChoiceRow(
                options = ThemeMode.entries,
                selected = selected,
                label = { mode ->
                    stringResource(
                        when (mode) {
                            ThemeMode.SYSTEM -> R.string.theme_system
                            ThemeMode.LIGHT -> R.string.theme_light
                            ThemeMode.DARK -> R.string.theme_dark
                        },
                    )
                },
                tag = { mode -> "theme_${mode.name.lowercase()}" },
                onSelect = onSelect,
            )
        }
    }
}
