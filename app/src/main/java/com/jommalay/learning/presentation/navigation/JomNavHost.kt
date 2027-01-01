package com.jommalay.learning.presentation.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import com.jommalay.learning.AppContainer
import com.jommalay.learning.presentation.screens.home.HomeScreen
import com.jommalay.learning.presentation.screens.learn.LearnScreen
import com.jommalay.learning.presentation.screens.practice.PracticeScreen
import com.jommalay.learning.presentation.screens.profile.ProfileScreen
import com.jommalay.learning.presentation.screens.vocabulary.VocabularyScreen

private const val SCREEN_CHANGE_MS = 250

@Composable
fun JomNavHost(navController: NavHostController, container: AppContainer, modifier: Modifier = Modifier) {
    NavHost(
        navController = navController,
        startDestination = HomeGraph,
        modifier = modifier,
        enterTransition = { fadeIn(tween(SCREEN_CHANGE_MS)) },
        exitTransition = { fadeOut(tween(SCREEN_CHANGE_MS)) },
    ) {
        navigation<HomeGraph>(startDestination = HomeRoute) {
            composable<HomeRoute> {
                HomeScreen(onStartLearning = { navController.openTab(TopLevelDestination.LEARN) })
            }
        }
        navigation<LearnGraph>(startDestination = LearnRoute) {
            composable<LearnRoute> { LearnScreen() }
        }
        navigation<PracticeGraph>(startDestination = PracticeRoute) {
            composable<PracticeRoute> { PracticeScreen() }
        }
        navigation<VocabularyGraph>(startDestination = VocabularyRoute) {
            composable<VocabularyRoute> { VocabularyScreen() }
        }
        navigation<ProfileGraph>(startDestination = ProfileRoute) {
            composable<ProfileRoute> { ProfileScreen(container) }
        }
    }
}
