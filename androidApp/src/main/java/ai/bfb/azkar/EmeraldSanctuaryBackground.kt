package ai.bfb.azkar

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.foundation.background
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.unit.dp

/**
 * Subtle, static Islamic geometric texture for the Emerald Sanctuary home canvas.
 * The ornament is a presentation-only layer and never touches Quran content.
 */
internal fun isEmeraldSanctuaryBackground(background: Color): Boolean =
    background == Color(0xFF0A100E) || background == Color(0xFFF3F1E9)

internal fun Modifier.emeraldSanctuaryBackground(
    background: Color,
    ornament: Color
): Modifier = this
     .background(
        when (background) {
            Color(0xFF0A100E) -> Brush.linearGradient(listOf(Color(0xFF0A100E), Color(0xFF111B17)))
            Color(0xFFF3F1E9) -> Brush.linearGradient(listOf(Color(0xFFF3F1E9), Color(0xFFFBFAF5)))
            else -> SolidColor(background)
        }
    )
    .drawBehind {
        val step = 32.dp.toPx()
        val half = step * 0.47f
        val innerHalf = step * 0.28f
        val line = ornament.copy(alpha = 0.07f)
        var y = -step
        while (y < size.height + step) {
            var x = -step
            while (x < size.width + step) {
                val center = Offset(x + step / 2f, y + step / 2f)
                val top = Offset(center.x, center.y - half)
                val right = Offset(center.x + half, center.y)
                val bottom = Offset(center.x, center.y + half)
                val left = Offset(center.x - half, center.y)
                val innerTop = Offset(center.x, center.y - innerHalf)
                val innerRight = Offset(center.x + innerHalf, center.y)
                val innerBottom = Offset(center.x, center.y + innerHalf)
                val innerLeft = Offset(center.x - innerHalf, center.y)
                drawLine(line, top, right, strokeWidth = 0.8f)
                drawLine(line, right, bottom, strokeWidth = 0.8f)
                drawLine(line, bottom, left, strokeWidth = 0.8f)
                drawLine(line, left, top, strokeWidth = 0.8f)
                drawLine(line, innerTop, innerRight, strokeWidth = 0.7f)
                drawLine(line, innerRight, innerBottom, strokeWidth = 0.7f)
                drawLine(line, innerBottom, innerLeft, strokeWidth = 0.7f)
                drawLine(line, innerLeft, innerTop, strokeWidth = 0.7f)
                x += step
            }
            y += step
        }
    }
