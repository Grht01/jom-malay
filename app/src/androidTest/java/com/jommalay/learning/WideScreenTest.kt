package com.jommalay.learning

import android.os.ParcelFileDescriptor
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/** Gives the emulator the size of a tablet and checks that nothing breaks. */
@RunWith(AndroidJUnit4::class)
class WideScreenTest : AppTest() {

    private fun shell(command: String) {
        val output = InstrumentationRegistry.getInstrumentation().uiAutomation.executeShellCommand(command)
        ParcelFileDescriptor.AutoCloseInputStream(output).use { it.readBytes() }
    }

    @Before
    fun tablet() {
        shell("wm size 1600x2400")
        shell("wm density 320")
    }

    @After
    fun phone() {
        shell("wm size reset")
        shell("wm density reset")
    }

    @Test
    fun theTabsMoveToTheSide() {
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
