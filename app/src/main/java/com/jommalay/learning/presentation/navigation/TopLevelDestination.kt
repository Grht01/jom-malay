package com.jommalay.learning.presentation.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.jommalay.learning.R

/** The five main sections, in the order they appear in the navigation bar. */
enum class TopLevelDestination(
    val graph: Any,
    @param:StringRes val label: Int,
    @param:DrawableRes val icon: Int,
    @param:DrawableRes val selectedIcon: Int,
) {
    HOME(HomeGraph, R.string.tab_home, R.drawable.ic_nav_home, R.drawable.ic_nav_home_filled),
    LEARN(LearnGraph, R.string.tab_learn, R.drawable.ic_nav_learn, R.drawable.ic_nav_learn_filled),
    PRACTICE(PracticeGraph, R.string.tab_practice, R.drawable.ic_nav_practice, R.drawable.ic_nav_practice_filled),
    VOCABULARY(
        VocabularyGraph,
        R.string.tab_vocabulary,
        R.drawable.ic_nav_vocabulary,
        R.drawable.ic_nav_vocabulary_filled,
    ),
    PROFILE(ProfileGraph, R.string.tab_profile, R.drawable.ic_nav_profile, R.drawable.ic_nav_profile_filled);

    /** Used by UI tests to find the tab and its screen. */
    val tabTag: String get() = "tab_${name.lowercase()}"
    val screenTag: String get() = "screen_${name.lowercase()}"
}
