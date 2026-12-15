package ai.bfb.azkar

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.material3.Text
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Scalable ornamental overlay for the verified Mushaf page surface.
 * The page remains an untouched source image; content is inset so the frame
 * never paints over Quran text.
 */
@Composable
internal fun QuranOrnamentalFrame(
    modifier: Modifier = Modifier,
    styleIndex: Int,
    colorIndex: Int,
    thickness: Float,
    density: Float,
    opacity: Float,
    content: @Composable BoxScope.() -> Unit
) {
    val palette = when (colorIndex.coerceIn(0, 4)) {
        1 -> listOf(Color(0xFFB88B3D), Color(0xFFE1C47F))
        2 -> listOf(Color(0xFF167C72), Color(0xFFB7D8C9))
        3 -> listOf(Color(0xFF315B86), Color(0xFFD6B779))
        4 -> listOf(Color(0xFF7A3546), Color(0xFFE0B9A0))
        else -> listOf(Color(0xFF0D5948), Color(0xFFD5B36A))
    }
    val alpha = opacity.coerceIn(0.2f, 1f)
    val primary = palette[0].copy(alpha = alpha)
    val secondary = palette[1].copy(alpha = alpha)
    val stroke = (1.35f * thickness.coerceIn(0.65f, 1.8f)).dp
    Box(modifier = modifier) {
        Canvas(Modifier.fillMaxSize()) {
            val inset = 5.dp.toPx()
            val inner = inset + 4.dp.toPx()
            val line = stroke.toPx()
            drawRect(primary, topLeft = androidx.compose.ui.geometry.Offset(inset, inset), size = androidx.compose.ui.geometry.Size(size.width - inset * 2, size.height - inset * 2), style = Stroke(line))
            drawRect(secondary, topLeft = androidx.compose.ui.geometry.Offset(inner, inner), size = androidx.compose.ui.geometry.Size(size.width - inner * 2, size.height - inner * 2), style = Stroke((line * 0.48f).coerceAtLeast(0.7f)))
            val corner = (15.dp.toPx() * density.coerceIn(0.65f, 1.6f)).coerceAtMost(size.minDimension * 0.12f)
            val centers = listOf(
                androidx.compose.ui.geometry.Offset(inset + corner, inset + corner),
                androidx.compose.ui.geometry.Offset(size.width - inset - corner, inset + corner),
                androidx.compose.ui.geometry.Offset(inset + corner, size.height - inset - corner),
                androidx.compose.ui.geometry.Offset(size.width - inset - corner, size.height - inset - corner)
            )
            centers.forEach { center ->
                drawCircle(primary, radius = corner * 0.34f, center = center, style = Stroke(line))
                val diamond = Path().apply {
                    moveTo(center.x, center.y - corner)
                    lineTo(center.x + corner, center.y)
                    lineTo(center.x, center.y + corner)
                    lineTo(center.x - corner, center.y)
                    close()
                }
                drawPath(diamond, secondary, style = Stroke(line * 0.72f))
                if (styleIndex == 1 || styleIndex == 3) {
                    drawCircle(secondary, radius = corner * 0.15f, center = center)
                    drawCircle(primary, radius = corner * 0.58f, center = center, style = Stroke((line * 0.55f).coerceAtLeast(0.7f)))
                }
            }
            val step = (30.dp.toPx() / density.coerceIn(0.65f, 1.6f)).coerceIn(18.dp.toPx(), 52.dp.toPx())
            var x = inset + corner * 1.8f
            while (x < size.width - inset - corner * 1.8f) {
                val yTop = inset + 2.dp.toPx()
                val yBottom = size.height - inset - 2.dp.toPx()
                val r = if (styleIndex == 2) 3.dp.toPx() else 2.2.dp.toPx()
                drawCircle(secondary, radius = r, center = androidx.compose.ui.geometry.Offset(x, yTop))
                drawCircle(secondary, radius = r, center = androidx.compose.ui.geometry.Offset(x, yBottom))
                if (styleIndex == 2 || styleIndex == 3) {
                    val topDiamond = Path().apply {
                        moveTo(x, yTop - r * 1.8f); lineTo(x + r * 1.8f, yTop)
                        lineTo(x, yTop + r * 1.8f); lineTo(x - r * 1.8f, yTop); close()
                    }
                    val bottomDiamond = Path().apply {
                        moveTo(x, yBottom - r * 1.8f); lineTo(x + r * 1.8f, yBottom)
                        lineTo(x, yBottom + r * 1.8f); lineTo(x - r * 1.8f, yBottom); close()
                    }
                    drawPath(topDiamond, primary, style = Stroke(line * 0.55f))
                    drawPath(bottomDiamond, primary, style = Stroke(line * 0.55f))
                }
                x += step
            }
            var y = inset + corner * 1.8f
            while (y < size.height - inset - corner * 1.8f) {
                val xLeft = inset + 2.dp.toPx()
                val xRight = size.width - inset - 2.dp.toPx()
                drawCircle(secondary, radius = 2.dp.toPx(), center = androidx.compose.ui.geometry.Offset(xLeft, y))
                drawCircle(secondary, radius = 2.dp.toPx(), center = androidx.compose.ui.geometry.Offset(xRight, y))
                y += step
            }
        }
        Box(Modifier.fillMaxSize().padding(18.dp), content = content)
    }
}


/** Matching ayah-number medallion for text-rendered Quran cards. */
@Composable
internal fun QuranAyahVerseMedallion(
    number: Int,
    styleIndex: Int,
    colorIndex: Int,
    opacity: Float = 1f
) {
    val palette = when (colorIndex.coerceIn(0, 4)) {
        1 -> listOf(Color(0xFFB88B3D), Color(0xFFE1C47F))
        2 -> listOf(Color(0xFF167C72), Color(0xFFB7D8C9))
        3 -> listOf(Color(0xFF315B86), Color(0xFFD6B779))
        4 -> listOf(Color(0xFF7A3546), Color(0xFFE0B9A0))
        else -> listOf(Color(0xFF0D5948), Color(0xFFD5B36A))
    }
    val primary = palette[0].copy(alpha = opacity.coerceIn(0.2f, 1f))
    val secondary = palette[1].copy(alpha = opacity.coerceIn(0.2f, 1f))
    Box(Modifier.size(38.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val center = androidx.compose.ui.geometry.Offset(size.width / 2f, size.height / 2f)
            val radius = size.minDimension * 0.42f
            drawCircle(primary, radius = radius, center = center, style = Stroke(1.25.dp.toPx()))
            drawCircle(secondary, radius = radius * 0.78f, center = center, style = Stroke(0.8.dp.toPx()))
            val r = radius * if (styleIndex == 2 || styleIndex == 3) 0.9f else 0.72f
            val diamond = Path().apply {
                moveTo(center.x, center.y - r)
                lineTo(center.x + r, center.y)
                lineTo(center.x, center.y + r)
                lineTo(center.x - r, center.y)
                close()
            }
            drawPath(diamond, secondary, style = Stroke(0.85.dp.toPx()))
            if (styleIndex == 1 || styleIndex == 3) {
                drawCircle(secondary, radius = radius * 0.16f, center = center)
            }
        }
        Text(number.toString(), color = primary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
    }
}
