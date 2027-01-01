package com.jommalay.learning.domain.models

import org.junit.Assert.assertEquals
import org.junit.Test

class ThemeModeTest {

    @Test
    fun `every mode can be saved and read back`() {
        ThemeMode.entries.forEach { mode -> assertEquals(mode, ThemeMode.fromSaved(mode.name)) }
    }

    @Test
    fun `missing or unknown values follow the system`() {
        assertEquals(ThemeMode.SYSTEM, ThemeMode.fromSaved(null))
        assertEquals(ThemeMode.SYSTEM, ThemeMode.fromSaved("SEPIA"))
    }

    @Test
    fun `only the system mode depends on the phone`() {
        listOf(true, false).forEach { phoneIsDark ->
            assertEquals(phoneIsDark, ThemeMode.SYSTEM.isDark(phoneIsDark))
            assertEquals(false, ThemeMode.LIGHT.isDark(phoneIsDark))
            assertEquals(true, ThemeMode.DARK.isDark(phoneIsDark))
        }
    }
}
