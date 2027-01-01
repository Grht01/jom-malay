package com.jommalay.learning

import android.os.ParcelFileDescriptor
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Test
import org.junit.runner.RunWith

/** Gives the emulator the size of other devices and checks that nothing breaks. */
@RunWith(AndroidJUnit4::class)
class ScreenSizeTest : AppTest() {

    private fun shell(command: String) {
        val output = InstrumentationRegistry.getInstrumentation().uiAutomation.executeShellCommand(command)
        ParcelFileDescriptor.AutoCloseInputStream(output).use { it.readBytes() }
    }

    @After
    fun normalSize() {
        shell("wm size reset")
        shell("wm density reset")
        shell("settings put system font_scale 1.0")
    }

    /** A small phone whose owner uses large text. Every button must still be reachable. */
    @Test
    fun aSmallPhoneWithLargeTextWorks() {
        shell("wm size 720x1280")
        shell("wm density 320")
        shell("settings put system font_scale 1.3")
        start()
        save("small_home")
        val lesson = runBlocking { app.container.content.lessonDetail("b01-l1", hasVoice = false)!! }
        tap("continue_learning")
        save("small_lesson")
        repeat(lesson.words.size + 2) { tap("next") }
        lesson.exercises.forEachIndexed { index, question -> answer(question, pictureName = "small_q$index") }
        lesson.assessment.forEach { answer(it) }
        waitFor("result")
        save("small_result")
    }

    @Test
    fun theTabsMoveToTheSideOnATablet() {
        shell("wm size 1600x2400")
        shell("wm density 320")
        start()
        save("tablet_home")
        tap("tab_learn")
        waitFor("screen_learn")
        save("tablet_learn")
        tap("tab_profile")
        waitFor("screen_profile")
        save("tablet_profile")
    }
}
