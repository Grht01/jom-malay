package com.jommalay.learning.presentation.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.jommalay.learning.R

/** English and Malay. Bundled, so it works offline. */
val Nunito = FontFamily(
    Font(R.font.nunito_regular, FontWeight.Normal),
    Font(R.font.nunito_semibold, FontWeight.SemiBold),
    Font(R.font.nunito_bold, FontWeight.Bold),
    Font(R.font.nunito_extrabold, FontWeight.ExtraBold),
)

/** Bengali. Nunito has no Bengali letters, so Bengali text must use this family. */
val HindSiliguri = FontFamily(
    Font(R.font.hind_siliguri_regular, FontWeight.Normal),
    Font(R.font.hind_siliguri_semibold, FontWeight.SemiBold),
)

private fun nunito(size: Int, lineHeight: Int, weight: FontWeight) = TextStyle(
    fontFamily = Nunito,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = lineHeight.sp,
)

internal val JomTypography = Typography(
    displayLarge = nunito(32, 40, FontWeight.ExtraBold),
    displayMedium = nunito(32, 40, FontWeight.ExtraBold),
    displaySmall = nunito(32, 40, FontWeight.ExtraBold),
    headlineLarge = nunito(32, 40, FontWeight.ExtraBold),
    headlineMedium = nunito(24, 32, FontWeight.ExtraBold),
    headlineSmall = nunito(24, 32, FontWeight.Bold),
    titleLarge = nunito(20, 28, FontWeight.Bold),
    titleMedium = nunito(16, 24, FontWeight.Bold),
    titleSmall = nunito(14, 20, FontWeight.Bold),
    bodyLarge = nunito(16, 24, FontWeight.Normal),
    bodyMedium = nunito(14, 20, FontWeight.Normal),
    bodySmall = nunito(12, 18, FontWeight.Normal),
    labelLarge = nunito(16, 24, FontWeight.Bold),
    labelMedium = nunito(12, 16, FontWeight.Bold),
    labelSmall = nunito(12, 16, FontWeight.SemiBold),
)

/** Turns any text style into its Bengali version: slightly larger, with room for vowel signs. */
fun TextStyle.bengali(): TextStyle = copy(
    fontFamily = HindSiliguri,
    fontSize = fontSize * 1.08f,
    lineHeight = lineHeight * 1.18f,
)
