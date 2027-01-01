package com.jommalay.learning.domain.models

/** How the user wants the app to look. SYSTEM follows the phone's own setting. */
enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK;

    fun isDark(phoneIsDark: Boolean): Boolean = when (this) {
        SYSTEM -> phoneIsDark
        LIGHT -> false
        DARK -> true
    }

    companion object {
        /** Reads a saved value. Anything missing or unknown falls back to SYSTEM. */
        fun fromSaved(value: String?): ThemeMode = entries.firstOrNull { it.name == value } ?: SYSTEM
    }
}
