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
