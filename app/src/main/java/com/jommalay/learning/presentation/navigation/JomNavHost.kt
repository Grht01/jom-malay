package com.jommalay.learning.presentation.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.toRoute
import com.jommalay.learning.domain.models.Category
import com.jommalay.learning.domain.models.Challenge
import com.jommalay.learning.domain.models.ChallengeType
import com.jommalay.learning.domain.models.PracticeMode
import com.jommalay.learning.presentation.screens.category.CategoryScreen
import com.jommalay.learning.presentation.screens.conversation.ConversationScreen
import com.jommalay.learning.presentation.screens.home.HomeActions
import com.jommalay.learning.presentation.screens.home.HomeScreen
import com.jommalay.learning.presentation.screens.learn.LearnScreen
import com.jommalay.learning.presentation.screens.lesson.LessonScreen
import com.jommalay.learning.presentation.screens.practice.FlashcardsScreen
import com.jommalay.learning.presentation.screens.practice.FlashcardsViewModel
import com.jommalay.learning.presentation.screens.practice.PracticeScreen
import com.jommalay.learning.presentation.screens.practice.PracticeSessionScreen
import com.jommalay.learning.presentation.screens.profile.AchievementsScreen
import com.jommalay.learning.presentation.screens.profile.ProfileScreen
import com.jommalay.learning.presentation.screens.settings.AboutScreen
import com.jommalay.learning.presentation.screens.settings.SettingsScreen
import com.jommalay.learning.presentation.screens.vocabulary.VocabularyScreen
import com.jommalay.learning.presentation.screens.vocabulary.WordFilter
import com.jommalay.learning.presentation.screens.vocabulary.WordList
import com.jommalay.learning.presentation.screens.vocabulary.WordScreen

private const val SCREEN_CHANGE_MS = 250

@Composable
fun JomNavHost(navController: NavHostController, modifier: Modifier = Modifier) {
    NavHost(
        navController = navController,
        startDestination = HomeGraph,
        modifier = modifier,
        // Tabs fade. Screens that open on top slide in from the right and leave the same way.
        enterTransition = { if (targetState.isTab()) fadeIn(tween(SCREEN_CHANGE_MS)) else slideInHorizontally(tween(SCREEN_CHANGE_MS)) { it / 3 } + fadeIn(tween(SCREEN_CHANGE_MS)) },
        exitTransition = { fadeOut(tween(SCREEN_CHANGE_MS)) },
        popEnterTransition = { fadeIn(tween(SCREEN_CHANGE_MS)) },
        popExitTransition = { if (initialState.isTab()) fadeOut(tween(SCREEN_CHANGE_MS)) else slideOutHorizontally(tween(SCREEN_CHANGE_MS)) { it / 3 } + fadeOut(tween(SCREEN_CHANGE_MS)) },
    ) {
        tabs(navController)
        details(navController)
    }
}

private fun NavBackStackEntry.isTab(): Boolean =
    TopLevelDestination.entries.any { tab -> destination.hierarchy.any { it.hasRoute(tab.graph::class) } }

private fun NavGraphBuilder.tabs(nav: NavHostController) {
    navigation<HomeGraph>(startDestination = HomeRoute) {
        composable<HomeRoute> {
            HomeScreen(
                HomeActions(
                    openLesson = { nav.navigate(LessonRoute(it)) },
                    openCourse = { nav.openTab(TopLevelDestination.LEARN) },
                    openProfile = { nav.openTab(TopLevelDestination.PROFILE) },
                    openCategory = { nav.navigate(CategoryRoute(it.id)) },
                    startChallenge = nav::openChallenge,
                ),
            )
        }
    }
    navigation<LearnGraph>(startDestination = LearnRoute) {
        composable<LearnRoute> { LearnScreen({ nav.navigate(LessonRoute(it)) }, { nav.navigate(ConversationRoute(it)) }) }
    }
    navigation<PracticeGraph>(startDestination = PracticeRoute) {
        composable<PracticeRoute> {
            PracticeScreen(
                onStart = { mode, topic, timed -> nav.navigate(PracticeSessionRoute(mode.name, topic?.id, timed)) },
                onFlashcards = { topic -> nav.navigate(FlashcardsRoute(WordList.ALL.name, topic?.id)) },
            )
        }
    }
    navigation<VocabularyGraph>(startDestination = VocabularyRoute) {
        composable<VocabularyRoute> {
            VocabularyScreen({ nav.navigate(WordRoute(it)) }, { filter -> nav.navigate(filter.toFlashcards()) })
        }
    }
    navigation<ProfileGraph>(startDestination = ProfileRoute) {
        composable<ProfileRoute> { ProfileScreen({ nav.navigate(SettingsRoute) }, { nav.navigate(AchievementsRoute) }) }
    }
}

private fun NavGraphBuilder.details(nav: NavHostController) {
    val back: () -> Unit = { nav.popBackStack() }
    composable<LessonRoute> { entry ->
        LessonScreen(
            entry.toRoute<LessonRoute>().id,
            onClose = back,
            // The next lesson takes the place of this one, so Back leads to where the user came from.
            onOpenLesson = { id -> nav.navigate(LessonRoute(id)) { popUpTo<LessonRoute> { inclusive = true } } },
        )
    }
    composable<ConversationRoute> { ConversationScreen(it.toRoute<ConversationRoute>().id, back) }
    composable<WordRoute> { WordScreen(it.toRoute<WordRoute>().id, back) }
    composable<CategoryRoute> {
        CategoryScreen(
            Category.of(it.toRoute<CategoryRoute>().id),
            onBack = back,
            onOpenLesson = { id -> nav.navigate(LessonRoute(id)) },
            onOpenWord = { id -> nav.navigate(WordRoute(id)) },
            onOpenConversation = { id -> nav.navigate(ConversationRoute(id)) },
            onPractice = { mode, topic -> nav.navigate(PracticeSessionRoute(mode.name, topic.id)) },
        )
    }
    composable<PracticeSessionRoute> {
        val route = it.toRoute<PracticeSessionRoute>()
        PracticeSessionScreen(PracticeMode.valueOf(route.mode), route.topic?.let(Category::of), route.timed, back)
    }
    composable<FlashcardsRoute> {
        val route = it.toRoute<FlashcardsRoute>()
        FlashcardsScreen(FlashcardsViewModel.filter(route.list, route.topic, route.level), back)
    }
    composable<AchievementsRoute> { AchievementsScreen(back) }
    composable<SettingsRoute> { SettingsScreen(back) { nav.navigate(AboutRoute) } }
    composable<AboutRoute> { AboutScreen(back) }
}

private fun WordFilter.toFlashcards() = FlashcardsRoute(list.name, category?.id, level?.number)

/** Opens the exercise that finishes the challenge. */
private fun NavHostController.openChallenge(challenge: Challenge) {
    when (challenge.type) {
        ChallengeType.NEW_WORDS -> navigate(FlashcardsRoute(WordList.ALL.name))
        ChallengeType.QUIZ -> navigate(PracticeSessionRoute(PracticeMode.QUIZ.name))
        ChallengeType.TOPIC -> navigate(PracticeSessionRoute(PracticeMode.QUIZ.name, challenge.category?.id))
        ChallengeType.LISTENING -> navigate(PracticeSessionRoute(PracticeMode.LISTENING.name))
    }
}
