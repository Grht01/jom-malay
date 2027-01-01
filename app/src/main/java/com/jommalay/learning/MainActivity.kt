package com.jommalay.learning

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jommalay.learning.presentation.navigation.JomMalayRoot
import com.jommalay.learning.presentation.theme.JomMalayTheme

class MainActivity : ComponentActivity() {

    private val container by lazy { (application as JomMalayApp).container }
    private val viewModel: MainViewModel by viewModels { MainViewModel.factory(container.settingsStore) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // After a recreation the theme is already known, so the bars start with the right icons.
        viewModel.themeMode.value?.let { mode -> styleSystemBars(mode.isDark(isPhoneDark())) } ?: enableEdgeToEdge()

        setContent {
            // Null for a few milliseconds while the saved theme is read. Drawing nothing until
            // then avoids a flash of the wrong theme.
            val savedMode by viewModel.themeMode.collectAsStateWithLifecycle()
            val themeMode = savedMode ?: return@setContent
            val dark = themeMode.isDark(phoneIsDark = isSystemInDarkTheme())

            // The clock and battery icons must follow the app's theme, not only the phone's.
            DisposableEffect(dark) {
                styleSystemBars(dark)
                onDispose {}
            }

            JomMalayTheme(darkTheme = dark) {
                JomMalayRoot(container)
            }
        }
    }

    private fun styleSystemBars(dark: Boolean) {
        val style = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { dark }
        enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
    }

    private fun isPhoneDark(): Boolean = resources.configuration.isNightModeActive
}
