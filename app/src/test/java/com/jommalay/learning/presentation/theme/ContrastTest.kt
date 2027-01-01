package com.jommalay.learning.presentation.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import org.junit.Assert.assertTrue
import org.junit.Test

private const val MINIMUM_CONTRAST = 4.5f

/** Keeps every text color readable on its background, in both themes. */
class ContrastTest {

    @Test
    fun `light theme text is readable`() = check(LightColors, LightJomColors)

    @Test
    fun `dark theme text is readable`() = check(DarkColors, DarkJomColors)

    private fun check(material: ColorScheme, jom: JomColors) {
        val pairs = mapOf(
            "main button" to (material.onPrimary to material.primary),
            "selected item" to (material.onPrimaryContainer to material.primaryContainer),
            "secondary button" to (material.onSecondary to material.secondary),
            "secondary container" to (material.onSecondaryContainer to material.secondaryContainer),
            "accent button" to (material.onTertiary to material.tertiary),
            "accent container" to (material.onTertiaryContainer to material.tertiaryContainer),
            "text on page" to (material.onBackground to material.background),
            "text on card" to (material.onSurface to material.surface),
            "quiet text on page" to (material.onSurfaceVariant to material.background),
            "quiet text on card" to (material.onSurfaceVariant to material.surface),
            "quiet text on tint" to (material.onSurfaceVariant to material.surfaceVariant),
            "green text on page" to (material.primary to material.background),
            "green text on card" to (material.primary to material.surface),
            "error" to (material.onErrorContainer to material.errorContainer),
            "feature card" to (jom.onFeature to jom.feature),
            "correct answer" to (jom.onCorrectContainer to jom.correctContainer),
            "wrong answer" to (jom.onWrongContainer to jom.wrongContainer),
        )
        pairs.forEach { (name, colors) ->
            val ratio = contrast(colors.first, colors.second)
            assertTrue("$name has a contrast of only $ratio", ratio >= MINIMUM_CONTRAST)
        }
    }

    private fun contrast(a: Color, b: Color): Float {
        val (darker, lighter) = listOf(a.luminance(), b.luminance()).sorted()
        return (lighter + 0.05f) / (darker + 0.05f)
    }
}
