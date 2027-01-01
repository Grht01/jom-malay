package com.jommalay.learning.presentation.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jommalay.learning.AppContainer
import com.jommalay.learning.domain.models.ChallengeState
import com.jommalay.learning.domain.models.Lesson
import com.jommalay.learning.domain.models.LessonStatus
import com.jommalay.learning.domain.models.Stats
import com.jommalay.learning.domain.models.UserProfile
import com.jommalay.learning.domain.usecases.LessonUnlocker
import com.jommalay.learning.presentation.WhileVisible
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class HomeUiState(
    val profile: UserProfile,
    val stats: Stats,
    /** The next lesson, or null when the whole course is done. */
    val nextLesson: Lesson?,
    val challenge: ChallengeState?,
)

class HomeViewModel(container: AppContainer) : ViewModel() {
    val state: StateFlow<HomeUiState?> = combine(
        container.progress.profile,
        container.progress.stats,
        container.content.lessons,
        container.progress.passedLessons,
        container.progress.challenge,
    ) { profile, stats, lessons, passed, challenge ->
        val statuses = LessonUnlocker.statuses(lessons, passed)
        HomeUiState(profile, stats, lessons.firstOrNull { statuses[it.id] == LessonStatus.CURRENT }, challenge)
    }.stateIn(viewModelScope, WhileVisible, null)
}
