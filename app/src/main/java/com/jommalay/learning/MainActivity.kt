package com.jommalay.learning

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jommalay.learning.domain.models.ThemeMode
import com.jommalay.learning.presentation.navigation.JomMalayRoot
import com.jommalay.learning.presentation.theme.JomMalayTheme

class MainActivity : ComponentActivity() {

    private val container by lazy { (application as JomMalayApp).container }
    private val viewModel: MainViewModel by viewModels { MainViewModel.factory(container.settingsStore) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            // Null for a few milliseconds while the saved theme is read. Drawing nothing until
            // then avoids a flash of the wrong theme.
            val savedMode by viewModel.themeMode.collectAsStateWithLifecycle()
            val themeMode = savedMode ?: return@setContent
            val dark = when (themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }

            // The clock and battery icons must follow the app's theme, not only the phone's.
            LaunchedEffect(dark) {
                val style = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { dark }
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
            }

            JomMalayTheme(darkTheme = dark) {
                JomMalayRoot(container)
            }
        }
    }
}
