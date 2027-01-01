package com.jommalay.learning

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.test.espresso.Espresso
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.jommalay.learning.data.repository.SessionResult
import com.jommalay.learning.domain.models.Category
import com.jommalay.learning.domain.models.PracticeMode
import com.jommalay.learning.presentation.navigation.TopLevelDestination
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NavigationTest : AppTest() {

    private fun goBack() = compose.onAllNodes(hasContentDescription("Back")).onFirst().performClick()

    /** Some finished lessons and words, made through the same code the app uses. */
    private suspend fun study(container: AppContainer) {
        val progress = container.progress
        progress.saveProfile("Rahat", "TAPIR")
        container.content.lessons.first().take(4).forEach { lesson ->
            val words = container.content.lessonDetail(lesson.id, false)!!.words.map { it.id }
            progress.finishLesson(lesson.id, words, SessionResult(5, 5, words.toSet(), progress.now()))
            words.take(3).forEach { progress.setLearned(it, true) }
        }
        progress.setFavorite("w-saya", true)
    }

    @Test
    fun everyTabOpensItsOwnScreen() {
        start(prepare = ::study)
        TopLevelDestination.entries.forEach { tab ->
            tap(tab.tabTag)
            waitFor(tab.screenTag)
            waitUntilSelected(tab.tabTag)
            save("light_${tab.name.lowercase()}")
        }
    }

    @Test
    fun aNewUserSeesZerosAndTheFirstLesson() {
        start()
        compose.onNodeWithText("Selamat datang!").assertIsDisplayed()
        waitForText("Your first Malay words")
        waitForText("Start learning")
        save("new_home")
        tap("tab_profile")
        waitFor("screen_profile")
        waitForText("100 XP to level 2")
    }

    @Test
    fun backFromAnotherTabReturnsToHome() {
        start()
        tap(TopLevelDestination.VOCABULARY.tabTag)
        waitFor(TopLevelDestination.VOCABULARY.screenTag)
        Espresso.pressBack()
        waitFor(TopLevelDestination.HOME.screenTag)
    }

    @Test
    fun everyTopicCardOpensItsPage() {
        start()
        Category.entries.forEach { category ->
            scrollAndTap("category_${category.id}")
            waitFor("category_page")
            waitForText(category.title)
            if (category == Category.FOOD) save("light_category")
            goBack()
            waitFor("continue_learning")
        }
    }

    @Test
    fun aLockedLessonExplainsItself() {
        start()
        tap("tab_learn")
        waitFor("path")
        tag("path").performScrollToNode(hasTestTag("lesson_b01-l2"))
        tap("lesson_b01-l2")
        waitForText("This lesson is locked")
        save("light_locked")
        compose.onNodeWithText("Go to my lesson").performClick()
        waitForText("Your first Malay words")
        waitFor("next")
    }

    @Test
    fun searchFindsWordsInThreeLanguages() {
        start()
        tap("tab_vocabulary")
        waitFor("search")
        listOf("makan", "to eat", "খাওয়া").forEach { text ->
            tag("search").performTextInput(text)
            waitFor("word_w-makan")
            if (text == "makan") save("light_search")
            compose.onAllNodes(hasContentDescription("Clear search")).onFirst().performClick()
        }
        tag("search").performTextInput("zzzz")
        waitForText("No match for")
        save("light_no_match")
    }

    @Test
    fun aWordCanBeOpenedSavedAndLearned() {
        start()
        tap("tab_vocabulary")
        tag("search").performTextInput("makan")
        tap("word_w-makan")
        waitFor("word_page")
        waitForText("Saya mahu makan.")
        save("light_word")
        tap("favorite")
        scrollAndTap("learned")
        waitForText("You know this word")
        runBlocking {
            val item = app.container.content.words.first { words -> words.first { it.word.id == "w-makan" }.learned }
                .first { it.word.id == "w-makan" }
            assertTrue(item.favorite)
            assertEquals(3, app.container.progress.stats.first().totalXp)
        }
    }

    @Test
    fun aConversationCanBeRead() {
        start()
        scrollAndTap("category_food")
        waitFor("category_page")
        scrollAndTap("talk_c08")
        waitFor("conversation")
        waitForText("Dah makan?")
        save("light_conversation")
        compose.onAllNodes(hasContentDescription("Hide translations")).onFirst().performClick()
        compose.waitUntil(TIMEOUT_MS) { compose.onAllNodes(hasContentDescription("Show translations")).fetchSemanticsNodes().isNotEmpty() }
    }

    @Test
    fun darkThemeStaysAfterTheScreenIsRecreated() {
        start(prepare = ::study)
        tap("tab_profile")
        tap("settings")
        waitFor("settings_page")
        save("light_settings")
        scrollAndTap("theme_dark")
        waitUntilSelected("theme_dark")
        scenario.recreate()
        waitUntilSelected("theme_dark")
        save("dark_settings")
        goBack()
        waitFor("screen_profile")
        save("dark_profile")
        listOf("home", "learn", "practice", "vocabulary").forEach { name ->
            tap("tab_$name")
            waitFor("screen_$name")
            save("dark_$name")
        }
    }

    @Test
    fun theNameAndPictureCanBeChanged() {
        start()
        tap("tab_profile")
        tap("edit_profile")
        waitFor("name")
        tag("name").performTextInput("Rahat")
        scrollAndTap("avatar_CAT")
        save("light_edit_profile")
        compose.onNodeWithText("Save").performClick()
        waitForText("Rahat")
        tap("tab_home")
        waitForText("Selamat datang, Rahat!")
    }

    @Test
    fun resetAsksFirstAndThenClearsEverything() {
        start(prepare = ::study)
        tap("tab_profile")
        tap("settings")
        scrollAndTap("reset")
        waitForText("Reset all progress?")
        save("light_reset")
        compose.onNodeWithText("Keep my progress").performClick()
        runBlocking { assertEquals(4, app.container.progress.passedLessons.first().size) }
        scrollAndTap("reset")
        compose.onNodeWithText("Delete my progress").performClick()
        waitForText("Progress was reset.")
        runBlocking { assertEquals(0, app.container.progress.stats.first().totalXp) }
    }

    @Test
    fun achievementsAndAboutOpen() {
        start(prepare = ::study)
        tap("tab_profile")
        scrollAndTap("all_achievements")
        waitFor("achievements")
        waitForText("Earned")
        save("light_achievements")
        goBack()
        scrollAndTap("settings")
        waitFor("settings_page")
        compose.onNodeWithText("About Jom Malay").performScrollTo().performClick()
        waitFor("about")
        waitForText("Meet Tapi")
        save("light_about")
    }

    @Test
    fun theVoiceHelpOpensWithoutAVoice() {
        start(voice = false)
        tap("tab_practice")
        scrollAndTap("mode_${PracticeMode.LISTENING.name}")
        waitForText("Add a Malay voice")
        save("light_voice_help")
        compose.onNodeWithText("Not now").performClick()
    }
}
