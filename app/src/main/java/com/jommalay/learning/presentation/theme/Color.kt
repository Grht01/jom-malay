package com.jommalay.learning.presentation.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

private val White = Color(0xFFFFFFFF)
private val Charcoal = Color(0xFF1F2937)

internal val LightColors: ColorScheme = lightColorScheme(
    primary = Color(0xFF047857),
    onPrimary = White,
    primaryContainer = Color(0xFFD1FAE5),
    onPrimaryContainer = Color(0xFF065F46),
    secondary = Color(0xFF065F46),
    onSecondary = White,
    secondaryContainer = Color(0xFFE3F4EC),
    onSecondaryContainer = Color(0xFF065F46),
    tertiary = Color(0xFFFACC15),
    onTertiary = Charcoal,
    tertiaryContainer = Color(0xFFFEF3C7),
    onTertiaryContainer = Color(0xFF713F12),
    background = Color(0xFFFFFDF5),
    onBackground = Charcoal,
    surface = White,
    onSurface = Charcoal,
    surfaceVariant = Color(0xFFF3F6F2),
    onSurfaceVariant = Color(0xFF5B6B80),
    surfaceContainerLowest = White,
    surfaceContainerLow = White,
    surfaceContainer = White,
    surfaceContainerHigh = White,
    surfaceContainerHighest = Color(0xFFF3F6F2),
    surfaceTint = Color(0xFF047857),
    outline = Color(0xFFCBD5CF),
    outlineVariant = Color(0xFFE5EBE7),
    error = Color(0xFFB91C1C),
    onError = White,
    errorContainer = Color(0xFFFEE2E2),
    onErrorContainer = Color(0xFFB91C1C),
)

internal val DarkColors: ColorScheme = darkColorScheme(
    primary = Color(0xFF34D399),
    onPrimary = Color(0xFF06281D),
    primaryContainer = Color(0xFF0F4A37),
    onPrimaryContainer = Color(0xFFA7F3D0),
    secondary = Color(0xFF6EE7B7),
    onSecondary = Color(0xFF06281D),
    secondaryContainer = Color(0xFF1D3B30),
    onSecondaryContainer = Color(0xFFC6F0DD),
    tertiary = Color(0xFFFDE047),
    onTertiary = Charcoal,
    tertiaryContainer = Color(0xFF4A3B0A),
    onTertiaryContainer = Color(0xFFFEF08A),
    background = Color(0xFF0E1714),
    onBackground = Color(0xFFE7F0EC),
    surface = Color(0xFF17231F),
    onSurface = Color(0xFFE7F0EC),
    surfaceVariant = Color(0xFF21312B),
    onSurfaceVariant = Color(0xFFA3B5AD),
    surfaceContainerLowest = Color(0xFF0E1714),
    surfaceContainerLow = Color(0xFF17231F),
    surfaceContainer = Color(0xFF17231F),
    surfaceContainerHigh = Color(0xFF1C2B26),
    surfaceContainerHighest = Color(0xFF21312B),
    surfaceTint = Color(0xFF34D399),
    outline = Color(0xFF3D5048),
    outlineVariant = Color(0xFF293A33),
    error = Color(0xFFFCA5A5),
    onError = Color(0xFF3B1717),
    errorContainer = Color(0xFF3B1717),
    onErrorContainer = Color(0xFFFCA5A5),
)

/** Colors that Material 3 has no slot for. Read them through [JomTheme.colors]. */
@Immutable
data class JomColors(
    /** Progress bars, icons and highlights. Too light to sit behind white text. */
    val highlight: Color,
    /** Large header and feature cards. */
    val feature: Color,
    val onFeature: Color,
    val correct: Color,
    val correctContainer: Color,
    val onCorrectContainer: Color,
    val wrong: Color,
    val wrongContainer: Color,
    val onWrongContainer: Color,
)

internal val LightJomColors = JomColors(
    highlight = Color(0xFF10B981),
    feature = Color(0xFF065F46),
    onFeature = White,
    correct = Color(0xFF22C55E),
    correctContainer = Color(0xFFDCFCE7),
    onCorrectContainer = Color(0xFF15803D),
    wrong = Color(0xFFEF4444),
    wrongContainer = Color(0xFFFEE2E2),
    onWrongContainer = Color(0xFFB91C1C),
)

internal val DarkJomColors = JomColors(
    highlight = Color(0xFF34D399),
    feature = Color(0xFF0B3D2E),
    onFeature = Color(0xFFE7F0EC),
    correct = Color(0xFF4ADE80),
    correctContainer = Color(0xFF12331F),
    onCorrectContainer = Color(0xFF86EFAC),
    wrong = Color(0xFFF87171),
    wrongContainer = Color(0xFF3B1717),
    onWrongContainer = Color(0xFFFCA5A5),
)
