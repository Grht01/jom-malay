package com.jommalay.learning

import android.graphics.Bitmap
import android.os.Build
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File

/**
 * Saves a picture of the whole screen. Gradle copies the files to the computer after the tests,
 * and GitHub Actions uploads them so the design can be reviewed.
 */
object Screenshots {

    /** Android fades its own status bar icons, and tests cannot wait for that in another way. */
    private const val SYSTEM_BAR_FADE_MS = 600L

    fun save(name: String) {
        val folder = InstrumentationRegistry.getArguments().getString("additionalTestOutputDir") ?: return
        Thread.sleep(SYSTEM_BAR_FADE_MS)
        val bitmap = InstrumentationRegistry.getInstrumentation().uiAutomation.takeScreenshot() ?: return
        val target = File(folder, "api${Build.VERSION.SDK_INT}_$name.png")
        target.parentFile?.mkdirs()
        target.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }
}
