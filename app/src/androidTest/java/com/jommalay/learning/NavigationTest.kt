package com.jommalay.learning

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.espresso.Espresso
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.jommalay.learning.domain.models.ThemeMode
import com.jommalay.learning.presentation.navigation.TopLevelDestination
import kotlinx.coroutines.runBlocking
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NavigationTest {

    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    @Before
    fun startInLightTheme() {
        val app = InstrumentationRegistry.getInstrumentation().targetContext.applicationContext as JomMalayApp
        runBlocking { app.container.settingsStore.setThemeMode(ThemeMode.LIGHT) }
        compose.waitForIdle()
    }

    @Test
    fun appOpensOnHome() {
        compose.onNodeWithText("Selamat datang!").assertIsDisplayed()
        compose.onNodeWithTag(TopLevelDestination.HOME.tabTag).assertIsSelected()
    }

    @Test
    fun everyTabOpensItsOwnScreen() {
        TopLevelDestination.entries.forEach { tab ->
            compose.onNodeWithTag(tab.tabTag).performClick()
            compose.onNodeWithTag(tab.screenTag).assertIsDisplayed()
            compose.onNodeWithTag(tab.tabTag).assertIsSelected()
            settleAndSave("light_${tab.name.lowercase()}")
        }
    }

    @Test
    fun startLearningOpensTheLearnTab() {
        compose.onNodeWithText("Start learning").performClick()
        compose.onNodeWithTag(TopLevelDestination.LEARN.screenTag).assertIsDisplayed()
        compose.onNodeWithTag(TopLevelDestination.HOME.tabTag).assertIsNotSelected()
    }

    @Test
    fun backFromAnotherTabReturnsToHome() {
        compose.onNodeWithTag(TopLevelDestination.VOCABULARY.tabTag).performClick()
        compose.onNodeWithTag(TopLevelDestination.VOCABULARY.screenTag).assertIsDisplayed()
        Espresso.pressBack()
        compose.onNodeWithTag(TopLevelDestination.HOME.screenTag).assertIsDisplayed()
    }

    @Test
    fun darkThemeStaysAfterTheScreenIsRecreated() {
        compose.onNodeWithTag(TopLevelDestination.PROFILE.tabTag).performClick()
        compose.onNodeWithTag("theme_dark").performClick()
        compose.onNodeWithTag("theme_dark").assertIsSelected()

        compose.activityRule.scenario.recreate()

        compose.onNodeWithTag("theme_dark").assertIsSelected()
        settleAndSave("dark_profile")
        compose.onNodeWithTag(TopLevelDestination.HOME.tabTag).performClick()
        compose.onNodeWithTag(TopLevelDestination.HOME.screenTag).assertIsDisplayed()
        settleAndSave("dark_home")
    }

    private fun settleAndSave(name: String) {
        compose.waitForIdle()
        Screenshots.save(name)
    }
}
