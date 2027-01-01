package com.jommalay.learning.presentation.navigation

import kotlinx.serialization.Serializable

// Every tab is a small graph of its own, so it can remember its place while another tab is open.

@Serializable
data object HomeGraph

@Serializable
data object HomeRoute

@Serializable
data object LearnGraph

@Serializable
data object LearnRoute

@Serializable
data object PracticeGraph

@Serializable
data object PracticeRoute

@Serializable
data object VocabularyGraph

@Serializable
data object VocabularyRoute

@Serializable
data object ProfileGraph

@Serializable
data object ProfileRoute

// Screens that open on top of the tabs. The tab bar is hidden there.

@Serializable
data class LessonRoute(val id: String)

@Serializable
data class ConversationRoute(val id: String)

@Serializable
data class WordRoute(val id: String)

@Serializable
data class CategoryRoute(val id: String)

@Serializable
data class PracticeSessionRoute(val mode: String, val topic: String? = null, val timed: Boolean = false)

@Serializable
data class FlashcardsRoute(val list: String, val topic: String? = null, val level: Int? = null)

@Serializable
data object AchievementsRoute

@Serializable
data object SettingsRoute

@Serializable
data object AboutRoute
