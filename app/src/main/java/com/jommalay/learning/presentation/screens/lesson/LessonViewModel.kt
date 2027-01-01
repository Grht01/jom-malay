package com.jommalay.learning.presentation.screens.lesson

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jommalay.learning.AppContainer
import com.jommalay.learning.data.repository.SessionResult
import com.jommalay.learning.domain.models.LessonDetail
import com.jommalay.learning.domain.models.Rewards
import com.jommalay.learning.domain.usecases.QuizScorer
import com.jommalay.learning.presentation.components.ResultSummary
import com.jommalay.learning.presentation.quiz.Given
import com.jommalay.learning.presentation.quiz.QuizProgress
import com.jommalay.learning.presentation.voiceReady
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** The parts of a lesson, in order. */
sealed interface LessonPart {
    data object Intro : LessonPart
    data class NewWord(val index: Int) : LessonPart
    data object Sentences : LessonPart
    data object Exercises : LessonPart
    data object Assessment : LessonPart
}

data class LessonUiState(
    val detail: LessonDetail,
    val step: Int,
    val exercises: QuizProgress,
    val assessment: QuizProgress,
    val result: ResultSummary? = null,
    val nextLessonId: String? = null,
) {
    private val sentencesStep = detail.words.size + 1
    private val exercisesStep = sentencesStep + 1
    val assessmentStep = exercisesStep + detail.exercises.size
    private val lastStep = assessmentStep + detail.assessment.size

    val part: LessonPart
        get() = when {
            step == 0 -> LessonPart.Intro
            step < sentencesStep -> LessonPart.NewWord(step - 1)
            step == sentencesStep -> LessonPart.Sentences
            step < assessmentStep -> LessonPart.Exercises
            else -> LessonPart.Assessment
        }
    val quiz: QuizProgress? get() = when (part) {
        LessonPart.Exercises -> exercises
        LessonPart.Assessment -> assessment
        else -> null
    }
    val progress: Float get() = step / lastStep.toFloat()

    companion object {
        /** Opens a lesson at a saved step. An unfinished assessment always starts again from its first question. */
        fun at(detail: LessonDetail, savedStep: Int): LessonUiState {
            val start = LessonUiState(detail, 0, QuizProgress(detail.exercises), QuizProgress(detail.assessment))
            val step = savedStep.coerceIn(0, start.assessmentStep)
            val done = (step - start.exercisesStep).coerceIn(0, detail.exercises.size)
            return start.copy(step = step, exercises = QuizProgress(detail.exercises, index = done))
        }
    }
}

class LessonViewModel(private val lessonId: String, private val container: AppContainer) : ViewModel() {

    private val progress = container.progress
    private val _state = MutableStateFlow<LessonUiState?>(null)

    /** Null while the lesson is loading. */
    val state: StateFlow<LessonUiState?> = _state.asStateFlow()

    private var startedAt = progress.now()
    private var answerXp = 0

    init {
        viewModelScope.launch {
            val detail = container.content.lessonDetail(lessonId, container.voiceReady()) ?: return@launch
            _state.value = LessonUiState.at(detail, progress.lessonStep(lessonId))
        }
    }

    /** Goes one step forward. After the last question it saves the result. */
    fun next() {
        val now = _state.value ?: return
        if (now.result != null) return
        val quiz = now.quiz
        if (quiz != null && quiz.answered == null) return
        val moved = when (now.part) {
            LessonPart.Exercises -> now.copy(step = now.step + 1, exercises = now.exercises.next())
            LessonPart.Assessment -> now.copy(step = now.step + 1, assessment = now.assessment.next())
            else -> now.copy(step = now.step + 1)
        }
        if (moved.assessment.finished) {
            finish(moved)
        } else {
            _state.value = moved
            viewModelScope.launch { progress.saveLessonStep(lessonId, moved.step.coerceAtMost(moved.assessmentStep)) }
        }
    }

    fun back() {
        val now = _state.value ?: return
        // Answers cannot be taken back, so this works only in the teaching part.
        if (now.quiz == null && now.step > 0) _state.value = now.copy(step = now.step - 1)
    }

    fun answer(given: Given) {
        val now = _state.value ?: return
        val question = now.quiz?.current ?: return
        if (now.quiz?.answered != null) return
        viewModelScope.launch {
            val xp = if (given.right) progress.lessonAnswerRight(question.id) else 0
            _state.update { state ->
                if (state == null || state.quiz?.answered != null) return@update state
                answerXp += xp
                fun QuizProgress.answered() = answer(given.text, given.right, xp)
                if (state.part == LessonPart.Exercises) {
                    state.copy(exercises = state.exercises.answered())
                } else {
                    state.copy(assessment = state.assessment.answered())
                }
            }
        }
    }

    private fun finish(done: LessonUiState) {
        viewModelScope.launch {
            val quiz = done.assessment
            val wordIds = done.detail.words.map { it.id }
            val rewards = Rewards(answerXp) + progress.finishLesson(
                lessonId,
                wordIds,
                SessionResult(quiz.points, quiz.pointsPossible, quiz.wordsRight, startedAt),
            )
            answerXp = 0
            val passed = QuizScorer.passed(quiz.points, quiz.pointsPossible)
            val next = container.content.lessons.first().firstOrNull { it.position == done.detail.lesson.position + 1 }
            _state.value = done.copy(
                result = summary(passed, quiz, rewards),
                nextLessonId = next?.id.takeIf { passed },
            )
        }
    }

    private fun summary(passed: Boolean, quiz: QuizProgress, rewards: Rewards): ResultSummary {
        val needed = QuizScorer.neededToPass(quiz.pointsPossible)
        return ResultSummary(
            success = passed,
            title = when {
                quiz.points == quiz.pointsPossible -> "Cemerlang! Perfect!"
                passed -> "Syabas! Lesson passed"
                else -> "Almost there"
            },
            body = if (passed) {
                "You finished “${_state.value?.detail?.lesson?.title.orEmpty()}”. You can come back and review it at any time."
            } else {
                "You need $needed right answers to pass. Look at the words again or try the questions once more. You can try as often as you like."
            },
            right = quiz.points,
            total = quiz.pointsPossible,
            rewards = rewards,
        )
    }

    /** Starts the assessment again, or the whole lesson. */
    fun retry(fromStart: Boolean) {
        val now = _state.value ?: return
        startedAt = progress.now()
        answerXp = 0
        _state.value = LessonUiState.at(now.detail, if (fromStart) 0 else now.assessmentStep)
    }

    override fun onCleared() = container.speaker.stop()
}
