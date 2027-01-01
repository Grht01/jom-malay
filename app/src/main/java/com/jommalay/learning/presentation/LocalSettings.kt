package com.jommalay.learning.presentation

import androidx.compose.runtime.staticCompositionLocalOf
import com.jommalay.learning.domain.models.AppSettings

/** The user's saved settings, for any screen or component that needs them. */
val LocalSettings = staticCompositionLocalOf { AppSettings() }
