package com.jommalay.learning.presentation.screens.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jommalay.learning.AppContainer
import com.jommalay.learning.domain.models.Achievement
import com.jommalay.learning.domain.models.Avatar
import com.jommalay.learning.domain.models.Level
import com.jommalay.learning.domain.models.Stats
import com.jommalay.learning.domain.models.UserProfile
import com.jommalay.learning.domain.usecases.LessonUnlocker
import com.jommalay.learning.domain.models.LessonStatus
import com.jommalay.learning.presentation.WhileVisible
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ProfileUiState(
    val profile: UserProfile,
    val stats: Stats,
    val earned: Set<Achievement>,
    val courseLevel: Level,
)

class ProfileViewModel(private val container: AppContainer) : ViewModel() {
    val state: StateFlow<ProfileUiState?> = combine(
        container.progress.profile,
        container.progress.stats,
        container.progress.achievements,
        container.content.lessons,
        container.progress.passedLessons,
    ) { profile, stats, earned, lessons, passed ->
        val statuses = LessonUnlocker.statuses(lessons, passed)
        // The level of the next lesson, or the last level once everything is passed.
        val level = lessons.firstOrNull { statuses[it.id] == LessonStatus.CURRENT }?.level ?: Level.entries.last()
        ProfileUiState(profile, stats, earned, level)
    }.stateIn(viewModelScope, WhileVisible, null)

    fun save(name: String, avatar: Avatar) {
        viewModelScope.launch { container.progress.saveProfile(name, avatar.name) }
    }

    fun setGoal(xp: Int) {
        viewModelScope.launch { container.settingsStore.setDailyGoal(xp) }
    }
}
