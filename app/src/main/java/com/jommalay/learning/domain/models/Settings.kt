package com.jommalay.learning.domain.models

/** Which translations are shown next to the Malay text. */
enum class TranslationMode(val title: String) {
    BOTH("Both"),
    ENGLISH("English"),
    BENGALI("বাংলা");

    val showsEnglish: Boolean get() = this != BENGALI
    val showsBengali: Boolean get() = this != ENGLISH

    companion object {
        fun fromSaved(value: String?) = entries.firstOrNull { it.name == value } ?: BOTH
    }
}

enum class SpeechSpeed(val title: String, val rate: Float) {
    SLOW("Slow", 0.6f),
    NORMAL("Normal", 0.9f),
    FAST("Fast", 1.15f);

    companion object {
        fun fromSaved(value: String?) = entries.firstOrNull { it.name == value } ?: NORMAL
    }
}

data class AppSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val translation: TranslationMode = TranslationMode.BOTH,
    val speechSpeed: SpeechSpeed = SpeechSpeed.NORMAL,
    val soundEffects: Boolean = true,
    /** Say new words aloud as soon as they appear. */
    val autoPlay: Boolean = true,
    val dailyGoal: Int = DAILY_GOALS.first(),
    val reminderOn: Boolean = false,
    val reminderHour: Int = 19,
    val reminderMinute: Int = 0,
) {
    companion object {
        val DAILY_GOALS = listOf(20, 50, 80)
    }
}
