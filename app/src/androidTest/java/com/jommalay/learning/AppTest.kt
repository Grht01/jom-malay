package com.jommalay.learning

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isEnabled
import androidx.compose.ui.test.isSelected
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ActivityScenario
import androidx.test.platform.app.InstrumentationRegistry
import com.jommalay.learning.domain.models.Question
import com.jommalay.learning.domain.models.QuestionType
import com.jommalay.learning.domain.models.ThemeMode
import com.jommalay.learning.domain.usecases.QuizScorer
import com.jommalay.learning.services.tts.Speaker
import com.jommalay.learning.services.tts.VoiceStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Rule

/** Acts as a phone with or without a Malay voice. */
class FakeSpeaker(ready: Boolean) : Speaker {
    override val status = MutableStateFlow(if (ready) VoiceStatus.READY else VoiceStatus.MISSING)
    override val speaking = MutableStateFlow<String?>(null)
    val spoken = mutableListOf<String>()

    override fun speak(text: String, rate: Float) {
        spoken += text
    }

    override fun stop() = Unit
    override fun refresh() = Unit
}

/** Starts the real app with empty progress, and has the steps that several tests share. */
abstract class AppTest {

    @get:Rule
    val compose = createEmptyComposeRule()

    protected val app = InstrumentationRegistry.getInstrumentation().targetContext.applicationContext as JomMalayApp
    protected lateinit var scenario: ActivityScenario<MainActivity>
    protected lateinit var speaker: FakeSpeaker

    protected fun start(voice: Boolean = false, theme: ThemeMode = ThemeMode.LIGHT, prepare: suspend (AppContainer) -> Unit = {}) {
        speaker = FakeSpeaker(voice)
        app.container.speaker = speaker
        runBlocking {
            app.container.prepare()
            app.container.progress.reset()
            app.container.progress.saveProfile("", "TAPIR")
            app.container.settingsStore.setThemeMode(theme)
            prepare(app.container)
        }
        scenario = ActivityScenario.launch(MainActivity::class.java)
        waitFor("continue_learning")
    }

    @After
    fun closeApp() {
        if (::scenario.isInitialized) scenario.close()
    }

    protected fun exists(tag: String) = compose.onAllNodes(hasTestTag(tag)).fetchSemanticsNodes().isNotEmpty()

    @OptIn(ExperimentalTestApi::class)
    protected fun waitFor(tag: String) = compose.waitUntil(TIMEOUT_MS) { exists(tag) }

    protected fun waitForText(text: String) = compose.waitUntil(TIMEOUT_MS) {
        compose.onAllNodes(hasText(text, substring = true)).fetchSemanticsNodes().isNotEmpty()
    }

    /** Settings are saved in the background, which Compose tests do not wait for by themselves. */
    protected fun waitUntilSelected(tag: String) = compose.waitUntil(TIMEOUT_MS) {
        compose.onAllNodes(hasTestTag(tag) and isSelected()).fetchSemanticsNodes().isNotEmpty()
    }

    protected fun tag(tag: String): SemanticsNodeInteraction = compose.onAllNodes(hasTestTag(tag)).onFirst()

    protected fun tap(tag: String) {
        waitFor(tag)
        tag(tag).performClick()
    }

    /** For things that may be below the visible part of a scrolling page. */
    protected fun scrollAndTap(tag: String) {
        waitFor(tag)
        tag(tag).performScrollTo().performClick()
    }

    protected fun save(name: String) {
        compose.waitForIdle()
        Screenshots.save(name)
    }

    /** Answers the question on the screen, right or wrong, and goes on to the next one. */
    protected fun answer(question: Question, right: Boolean = true, pictureName: String? = null) {
        waitFor("question_${question.type.name}")
        if (pictureName != null) save(pictureName)
        when (question.type) {
            QuestionType.MATCH -> question.choices.indices.forEach { index ->
                scrollAndTap("left_$index")
                scrollAndTap("right_$index")
                compose.waitUntil(TIMEOUT_MS) {
                    compose.onAllNodes(hasTestTag("left_$index") and isEnabled()).fetchSemanticsNodes().isEmpty()
                }
            }
            QuestionType.BUILD -> {
                val words = QuizScorer.tiles(question.answers.first())
                (if (right) words else words.reversed()).forEach { word ->
                    val tile = question.choices.first { it.malay.equals(word, ignoreCase = true) }.malay
                    scrollAndTap("tile_$tile")
                }
                scrollAndTap("check")
            }
            else -> {
                val wrong = (0..3).map { "option_wrong_$it" }.first(::exists)
                scrollAndTap(if (right) "option_right" else wrong)
            }
        }
        waitFor("continue")
        if (pictureName != null) save("${pictureName}_answered")
        tap("continue")
    }

    protected companion object {
        const val TIMEOUT_MS = 15_000L
    }
}
