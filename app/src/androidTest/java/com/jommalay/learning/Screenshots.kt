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

    fun save(name: String) {
        val folder = InstrumentationRegistry.getArguments().getString("additionalTestOutputDir") ?: return
        val bitmap = InstrumentationRegistry.getInstrumentation().uiAutomation.takeScreenshot() ?: return
        val target = File(folder, "api${Build.VERSION.SDK_INT}_$name.png")
        target.parentFile?.mkdirs()
        target.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }
}
