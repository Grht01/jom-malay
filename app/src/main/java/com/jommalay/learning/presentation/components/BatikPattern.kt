package com.jommalay.learning.presentation.components

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp

private const val PETALS = 6
private const val FILL_ALPHA = 0.10f
private const val LINE_ALPHA = 0.18f

/**
 * An original batik-style flower pattern for large colored cards. It is drawn behind the content
 * in the right half of the card, faint enough that text on top stays readable.
 */
fun Modifier.batikPattern(color: Color): Modifier = drawWithCache {
    val large = 92.dp.toPx()
    val small = 46.dp.toPx()
    onDrawBehind {
        flower(Offset(size.width - large * 0.45f, large * 0.35f), large, color)
        flower(Offset(size.width - large * 1.5f, size.height - small * 0.1f), small, color)
        flower(Offset(size.width - small * 0.3f, size.height - small * 0.6f), small, color)
    }
}

private fun DrawScope.flower(center: Offset, radius: Float, color: Color) {
    val petal = Size(radius * 0.42f, radius * 0.86f)
    repeat(PETALS) { index ->
        rotate(degrees = index * 360f / PETALS, pivot = center) {
            val topLeft = Offset(center.x - petal.width / 2, center.y - radius)
            drawOval(color.copy(alpha = FILL_ALPHA), topLeft, petal)
            drawOval(color.copy(alpha = LINE_ALPHA), topLeft, petal, style = Stroke(1.5.dp.toPx()))
        }
    }
    drawCircle(color.copy(alpha = LINE_ALPHA), radius * 0.12f, center)
}
