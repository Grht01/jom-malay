package com.jommalay.learning

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jommalay.learning.presentation.LocalSettings
import com.jommalay.learning.presentation.navigation.JomMalayRoot
import com.jommalay.learning.presentation.theme.JomMalayTheme

class MainActivity : ComponentActivity() {

    private val container by lazy { (application as JomMalayApp).container }
    private val viewModel: MainViewModel by viewModels { MainViewModel.factory(container) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // After a recreation the theme is already known, so the bars start with the right icons.
        viewModel.settings.value?.let { styleSystemBars(it.themeMode.isDark(isPhoneDark())) } ?: enableEdgeToEdge()

        setContent {
            // Null for a moment while settings and lessons are loaded. Drawing nothing until then
            // avoids a flash of the wrong theme or an empty screen.
            val saved by viewModel.settings.collectAsStateWithLifecycle()
            val settings = saved ?: return@setContent
            val dark = settings.themeMode.isDark(phoneIsDark = isSystemInDarkTheme())

            // The clock and battery icons must follow the app's theme, not only the phone's.
            DisposableEffect(dark) {
                styleSystemBars(dark)
                onDispose {}
            }

            CompositionLocalProvider(LocalContainer provides container, LocalSettings provides settings) {
                JomMalayTheme(darkTheme = dark) {
                    JomMalayRoot()
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.resumed()
    }

    private fun styleSystemBars(dark: Boolean) {
        val style = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { dark }
        enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
    }

    private fun isPhoneDark(): Boolean = resources.configuration.isNightModeActive
}
