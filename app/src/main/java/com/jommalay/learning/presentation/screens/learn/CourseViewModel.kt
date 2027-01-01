package com.jommalay.learning.presentation.screens.learn

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jommalay.learning.AppContainer
import com.jommalay.learning.domain.models.Conversation
import com.jommalay.learning.domain.models.Lesson
import com.jommalay.learning.domain.models.LessonStatus
import com.jommalay.learning.domain.models.Module
import com.jommalay.learning.domain.usecases.LessonUnlocker
import com.jommalay.learning.presentation.WhileVisible
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

/** The whole course with the state of every lesson. Used by the learning path and the topic pages. */
data class Course(
    val modules: List<Module>,
    val lessons: List<Lesson>,
    val status: Map<String, LessonStatus>,
    val conversations: List<Conversation>,
) {
    val current: Lesson? get() = lessons.firstOrNull { status[it.id] == LessonStatus.CURRENT }

    fun lessonsOf(module: Module): List<Lesson> = lessons.filter { it.moduleId == module.id }

    fun passedIn(list: List<Lesson>): Int = list.count { status[it.id] == LessonStatus.PASSED }
}

class CourseViewModel(container: AppContainer) : ViewModel() {
    val course: StateFlow<Course?> = combine(
        container.content.modules,
        container.content.lessons,
        container.progress.passedLessons,
        container.content.conversations,
    ) { modules, lessons, passed, conversations ->
        Course(modules, lessons, LessonUnlocker.statuses(lessons, passed), conversations)
    }.stateIn(viewModelScope, WhileVisible, null)
}
