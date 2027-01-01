package com.jommalay.learning.presentation.screens.practice

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jommalay.learning.AppContainer
import com.jommalay.learning.data.repository.SessionResult
import com.jommalay.learning.domain.models.Category
import com.jommalay.learning.domain.models.Choice
import com.jommalay.learning.domain.models.Lesson
import com.jommalay.learning.domain.models.PracticeMode
import com.jommalay.learning.domain.models.Question
import com.jommalay.learning.domain.models.QuestionPart
import com.jommalay.learning.domain.models.QuestionType
import com.jommalay.learning.domain.models.Word
import com.jommalay.learning.domain.usecases.QuizScorer
import com.jommalay.learning.presentation.components.ResultSummary
import com.jommalay.learning.presentation.quiz.Given
import com.jommalay.learning.presentation.quiz.QuizProgress
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val QUESTIONS = 10
private const val ENOUGH_QUESTIONS = 6
private const val WIDER_LESSONS = 8
private const val MATCH_ROUNDS = 3
private const val PAIRS = 4
private const val TIMER_SECONDS = 60
private const val FIRST_LESSONS = 2

data class PracticeUiState(
    val quiz: QuizProgress,
    /** Seconds left in a timed matching game, or null without a timer. */
    val secondsLeft: Int? = null,
    val result: ResultSummary? = null,
)

/** Chooses what to practice. Kept apart from the ViewModel so it can be tested. */
object PracticePicker {

    /**
     * Lessons to take questions from: passed ones, or the first two for a new user. If the user
     * picked a topic, its first lessons are used even before they are unlocked.
     */
    fun lessons(all: List<Lesson>, passed: Set<String>, topic: Category?): List<Lesson> {
        val open = all.filter { it.id in passed }
        if (topic == null) return open.ifEmpty { all.take(FIRST_LESSONS) }
        val inTopic = all.filter { it.category == topic }
        return open.filter { it.category == topic }.let { if (it.size >= FIRST_LESSONS) it else inTopic.take(FIRST_LESSONS) }
    }

    /** Matching rounds. Inside one round every meaning is different, so each pair is clear. */
    fun matchRounds(words: List<Word>): List<Question> {
        val left = words.shuffled().toMutableList()
        return (1..MATCH_ROUNDS).mapNotNull { round ->
            val picked = mutableListOf<Word>()
            left.forEach { word ->
                val clear = picked.none { it.english == word.english || it.bengali == word.bengali }
                if (picked.size < PAIRS && clear) picked += word
            }
            left -= picked.toSet()
            if (picked.size < PAIRS) null else matchQuestion(round, picked)
        }
    }

    private fun matchQuestion(round: Int, words: List<Word>) = Question(
        id = "match-$round",
        lessonId = "",
        part = QuestionPart.EXERCISE,
        type = QuestionType.MATCH,
        wordId = null,
        malay = "",
        english = "",
        bengali = "",
        choices = words.map { Choice(it.malay, it.english, it.bengali) },
        answers = emptyList(),
        explanation = "Each Malay word now sits next to its meaning.",
    )
}

class PracticeViewModel(
    private val mode: PracticeMode,
    private val topic: Category?,
    private val timed: Boolean,
    private val container: AppContainer,
) : ViewModel() {

    private val progress = container.progress
    private val _state = MutableStateFlow<PracticeUiState?>(null)
    val state: StateFlow<PracticeUiState?> = _state.asStateFlow()
    private var startedAt = progress.now()

    init {
        start()
    }

    fun start() {
        _state.value = null
        startedAt = progress.now()
        viewModelScope.launch {
            _state.value = PracticeUiState(QuizProgress(questions()), if (timed) TIMER_SECONDS else null)
            if (timed) runTimer()
        }
    }

    private suspend fun questions(): List<Question> {
        val lessons = PracticePicker.lessons(container.content.lessons.first(), progress.passedLessons.first(), topic)
        if (mode != PracticeMode.MATCHING) {
            val all = container.content.lessons.first()
            // Short topics get questions from more lessons, so a session is never too small to count.
            val wider = listOf(lessons, all.filter { it.category == topic }, all.take(WIDER_LESSONS))
            var found = emptyList<Question>()
            for (source in wider) {
                found = (found + container.content.practiceQuestions(source.map { it.id }, mode.types).shuffled())
                    .distinctBy { it.type to it.malay }
                if (found.size >= ENOUGH_QUESTIONS) break
            }
            return found.take(QUESTIONS)
        }
        val words = lessons.flatMap { container.content.lessonDetail(it.id, hasVoice = false)?.words.orEmpty() }
        return PracticePicker.matchRounds(words)
    }

    private suspend fun runTimer() {
        while (true) {
            delay(1_000)
            val now = _state.value ?: return
            if (now.result != null) return
            val left = (now.secondsLeft ?: return) - 1
            _state.update { it?.copy(secondsLeft = left) }
            if (left <= 0) return finish(now.quiz)
        }
    }

    fun answer(given: Given) {
        _state.update { now ->
            now?.copy(quiz = now.quiz.answer(given.text, given.right, earned = given.earned, possible = given.possible))
        }
    }

    fun next() {
        val now = _state.value ?: return
        if (now.result != null || now.quiz.answered == null) return
        val quiz = now.quiz.next()
        if (quiz.finished) finish(quiz) else _state.value = now.copy(quiz = quiz)
    }

    private fun finish(quiz: QuizProgress) {
        viewModelScope.launch {
            if (_state.value?.result != null) return@launch
            // When time runs out, the pairs that were not reached count as missed.
            val total = if (mode == PracticeMode.MATCHING) quiz.questions.size * PAIRS else quiz.pointsPossible
            val rewards = progress.finishPractice(mode, topic, SessionResult(quiz.points, total, quiz.wordsRight, startedAt))
            val good = QuizScorer.passed(quiz.points, total)
            _state.update {
                it?.copy(
                    quiz = quiz,
                    result = ResultSummary(
                        success = good,
                        title = when {
                            quiz.points == total -> "Hebat! All right"
                            good -> "Bagus! Well done"
                            it.secondsLeft != null && it.secondsLeft <= 0 -> "Time is up"
                            else -> "Good practice"
                        },
                        body = if (good) {
                            "Words you get right in three separate sessions count as learned."
                        } else {
                            "Mistakes are part of learning. A second round usually goes better."
                        },
                        right = quiz.points,
                        total = total,
                        rewards = rewards,
                    ),
                )
            }
        }
    }

    override fun onCleared() = container.speaker.stop()
}
