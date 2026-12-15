package ai.bfb.azkar

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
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
    // Exact approved emerald-and-gold manuscript artwork. The PNG/WebP has a
    // transparent page center, so the authentic Quran page remains untouched.
    // Settings are applied as layout/opacity controls without flattening the
    // two-tone gold filigree into a single tint.
    val inset = (2.5f / thickness.coerceIn(0.65f, 1.8f)).coerceIn(1.4f, 4.5f)
    val ornamentScale = density.coerceIn(0.65f, 1.6f)
    Box(modifier = modifier) {
        Box(
            Modifier.fillMaxSize().padding((inset * ornamentScale).dp),
            content = content
        )
        Image(
            painter = painterResource(id = ai.bfb.azkar.R.drawable.quran_ornamental_frame_approved),
            contentDescription = "إطار إسلامي زخرفي زمردي وذهبي",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.FillBounds,
            alpha = opacity.coerceIn(0.2f, 1f)
        )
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
            // Eight-petal rosette echoes the floral corner motifs of the
            // approved emerald/gold page frame (instead of the old plain diamond).
            val petalLength = radius * if (styleIndex == 2 || styleIndex == 3) 0.88f else 0.72f
            val petalWidth = radius * 0.24f
            val petal = Path().apply {
                moveTo(center.x, center.y - radius * 0.12f)
                quadraticTo(
                    center.x - petalWidth,
                    center.y - petalLength * 0.58f,
                    center.x,
                    center.y - petalLength
                )
                quadraticTo(
                    center.x + petalWidth,
                    center.y - petalLength * 0.58f,
                    center.x,
                    center.y - radius * 0.12f
                )
                close()
            }
            repeat(8) { index ->
                rotate(
                    degrees = index * 45f,
                    pivot = center
                ) {
                    drawPath(petal, secondary, style = Stroke(0.8.dp.toPx()))
                }
            }
            drawCircle(secondary, radius = radius * 0.18f, center = center)
            drawCircle(primary, radius = radius * 0.075f, center = center)
        }
        Text(number.toString(), color = primary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
    }
}
