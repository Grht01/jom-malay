package com.jommalay.learning.presentation.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/** The only spacing steps used in the app. */
object Spacing {
    val xs = 4.dp
    val sm = 8.dp
    val md = 12.dp
    val lg = 16.dp
    val xl = 24.dp
    val xxl = 32.dp
}

object Sizes {
    /** Smallest comfortable height for anything that can be tapped. */
    val touchTarget = 48.dp

    /** Content stops growing here, so lines stay readable on tablets. */
    val contentMaxWidth = 640.dp

    /** From this window width the bottom bar becomes a side rail. */
    val railBreakpoint = 600.dp
}

internal val JomShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp),
)
