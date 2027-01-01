package com.jommalay.learning.presentation.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf

private val LocalJomColors = staticCompositionLocalOf { LightJomColors }

@Composable
fun JomMalayTheme(darkTheme: Boolean, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalJomColors provides if (darkTheme) DarkJomColors else LightJomColors) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColors else LightColors,
            typography = JomTypography,
            shapes = JomShapes,
            content = content,
        )
    }
}

/** Access to the app's own colors, next to MaterialTheme. */
object JomTheme {
    val colors: JomColors
        @Composable
        @ReadOnlyComposable
        get() = LocalJomColors.current
}
