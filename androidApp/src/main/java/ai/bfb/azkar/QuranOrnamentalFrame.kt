package ai.bfb.azkar

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.min

/**
 * Renders the approved Emerald Sanctuary artwork for the default selection.
 * Alternate palettes/styles retain the existing native vector renderer. The
 * Quran page remains inset beneath the transparent ornament center.
 */
@Composable
internal fun QuranOrnamentalFrame(
    modifier: Modifier = Modifier,
    styleIndex: Int,
    colorIndex: Int,
    thickness: Float,
    density: Float,
    opacity: Float,
    enabled: Boolean = true,
    backgroundColor: Color = Color.White,
    content: @Composable BoxScope.() -> Unit
) {
    val palette = when (colorIndex.coerceIn(0, 4)) {
        1 -> Color(0xFFB88B3D) to Color(0xFFE1C47F)
        2 -> Color(0xFF167C72) to Color(0xFFB7D8C9)
        3 -> Color(0xFF315B86) to Color(0xFFD6B779)
        4 -> Color(0xFF7A3546) to Color(0xFFE0B9A0)
        else -> Color(0xFF123D32) to Color(0xFFB99A5B)
    }
    val primary = palette.first.copy(alpha = opacity.coerceIn(0.2f, 1f))
    val gold = palette.second.copy(alpha = opacity.coerceIn(0.2f, 1f))
    val strokeScale = thickness.coerceIn(0.65f, 1.8f)
    val detailScale = density.coerceIn(0.65f, 1.6f)

    BoxWithConstraints(modifier = modifier.background(backgroundColor)) {
        // Keep the page, reader metadata and page-number footer inside one frame.
        // Disabling the frame removes its inset as well as its ornament.
        val shortSide = min(maxWidth.value, maxHeight.value)
        val safeInset = (shortSide * 0.075f).coerceIn(18f, 34f).dp
        Box(
            if (enabled) Modifier.fillMaxSize().padding(safeInset) else Modifier.fillMaxSize(),
            content = content
        )
        // Restore the exact approved artwork already present in drawable-nodpi.
        // It was previously replaced by a generic Canvas approximation.
        if (enabled && styleIndex == 0 && colorIndex == 0) {
            Image(
                painter = painterResource(id = R.drawable.quran_ornamental_frame_approved),
                contentDescription = "الإطار الزخرفي المعتمد للمصحف",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.FillBounds,
                alpha = opacity.coerceIn(0.2f, 1f)
            )
        }
        if (enabled && !(styleIndex == 0 && colorIndex == 0)) Canvas(Modifier.fillMaxSize()) {
            val short = size.minDimension
            val edge = short * 0.025f
            val inner = short * 0.052f
            val outerStroke = (short * 0.0022f * strokeScale).coerceIn(1.1.dp.toPx(), 3.2.dp.toPx())
            val innerStroke = (outerStroke * 0.58f).coerceAtLeast(0.8.dp.toPx())
            val corner = short * 0.045f

            // Fine double-line silhouette: ornamental layer never enters the Quran text area.
            drawRoundRect(
                color = primary,
                topLeft = Offset(edge, edge),
                size = androidx.compose.ui.geometry.Size(size.width - edge * 2f, size.height - edge * 2f),
                cornerRadius = CornerRadius(corner, corner),
                style = Stroke(outerStroke)
            )
            drawRoundRect(
                color = gold,
                topLeft = Offset(inner, inner),
                size = androidx.compose.ui.geometry.Size(size.width - inner * 2f, size.height - inner * 2f),
                cornerRadius = CornerRadius(corner * 0.72f, corner * 0.72f),
                style = Stroke(innerStroke)
            )

            // Sparse geometric diamonds echo Andalusian tile work without competing with the page.
            val motifCount = (3f + detailScale * 2f).toInt().coerceIn(4, 6)
            val motifRadius = (short * 0.0065f * detailScale).coerceAtLeast(1.6.dp.toPx())
            for (index in 1..motifCount) {
                val fraction = index.toFloat() / (motifCount + 1f)
                val x = size.width * fraction
                val yTop = inner
                val yBottom = size.height - inner
                val topDiamond = Path().apply {
                    moveTo(x, yTop - motifRadius)
                    lineTo(x + motifRadius, yTop)
                    lineTo(x, yTop + motifRadius)
                    lineTo(x - motifRadius, yTop)
                    close()
                }
                val bottomDiamond = Path().apply {
                    moveTo(x, yBottom - motifRadius)
                    lineTo(x + motifRadius, yBottom)
                    lineTo(x, yBottom + motifRadius)
                    lineTo(x - motifRadius, yBottom)
                    close()
                }
                drawPath(topDiamond, gold, style = Stroke(innerStroke))
                drawPath(bottomDiamond, gold, style = Stroke(innerStroke))
            }

            val arm = short * 0.105f * detailScale
            val pad = short * 0.075f
            val corners = listOf(
                Offset(pad, pad) to 0f,
                Offset(size.width - pad, pad) to 90f,
                Offset(size.width - pad, size.height - pad) to 180f,
                Offset(pad, size.height - pad) to 270f
            )
            corners.forEach { (origin, angle) ->
                rotate(angle, pivot = origin) {
                    val flourish = Path().apply {
                        moveTo(origin.x, origin.y + arm)
                        cubicTo(origin.x + arm * 0.05f, origin.y + arm * 0.35f,
                            origin.x + arm * 0.35f, origin.y + arm * 0.05f,
                            origin.x + arm, origin.y)
                        cubicTo(origin.x + arm * 0.68f, origin.y + arm * 0.08f,
                            origin.x + arm * 0.45f, origin.y + arm * 0.28f,
                            origin.x + arm * 0.32f, origin.y + arm * 0.52f)
                    }
                    drawPath(flourish, gold, style = Stroke(outerStroke, cap = androidx.compose.ui.graphics.StrokeCap.Round))

                    // Eight-petal rosette, the defining detail of the selected Andalusian treatment.
                    if (styleIndex.coerceIn(0, 3) != 3) {
                        val rosetteCenter = Offset(origin.x + arm * 0.58f, origin.y + arm * 0.58f)
                        val petal = Path().apply {
                            moveTo(rosetteCenter.x, rosetteCenter.y - arm * 0.34f)
                            quadraticTo(rosetteCenter.x - arm * 0.16f, rosetteCenter.y - arm * 0.16f,
                                rosetteCenter.x, rosetteCenter.y)
                            quadraticTo(rosetteCenter.x + arm * 0.16f, rosetteCenter.y - arm * 0.16f,
                                rosetteCenter.x, rosetteCenter.y - arm * 0.34f)
                            close()
                        }
                        repeat(if (styleIndex == 1) 12 else 8) { index ->
                            rotate(index * (if (styleIndex == 1) 30f else 45f), pivot = rosetteCenter) {
                                drawPath(petal, primary, style = Stroke(innerStroke))
                            }
                        }
                        drawCircle(gold, radius = arm * 0.055f, center = rosetteCenter)
                    }
                    if (styleIndex == 2) {
                        drawCircle(gold, radius = short * 0.009f * detailScale,
                            center = Offset(origin.x + arm * 0.82f, origin.y + arm * 0.82f))
                    }
                }
            }

            if (styleIndex == 1 || styleIndex == 2) {
                val spacing = (short * 0.055f / detailScale).coerceAtLeast(12.dp.toPx())
                var x = size.width * 0.28f
                while (x < size.width * 0.72f) {
                    drawCircle(gold, radius = innerStroke * 1.25f, center = Offset(x, inner))
                    drawCircle(gold, radius = innerStroke * 1.25f, center = Offset(x, size.height - inner))
                    x += spacing
                }
            }
        }
    }
}

/** Matching ayah-number medallion for text-rendered Quran cards. */
@Composable
internal fun QuranAyahVerseMedallion(
    number: Int,
    styleIndex: Int,
    colorIndex: Int,
    opacity: Float = 1f,
    markerColor: Color? = null
) {
    val palette = when (colorIndex.coerceIn(0, 4)) {
        1 -> listOf(Color(0xFFB88B3D), Color(0xFFE1C47F))
        2 -> listOf(Color(0xFF167C72), Color(0xFFB7D8C9))
        3 -> listOf(Color(0xFF315B86), Color(0xFFD6B779))
        4 -> listOf(Color(0xFF7A3546), Color(0xFFE0B9A0))
        else -> listOf(Color(0xFF123D32), Color(0xFFB99A5B))
    }
    val primary = (markerColor ?: palette[0]).copy(alpha = opacity.coerceIn(0.2f, 1f))
    val secondary = (markerColor?.copy(alpha = 0.58f) ?: palette[1]).copy(alpha = opacity.coerceIn(0.2f, 1f))
    Box(Modifier.size(38.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val radius = size.minDimension * 0.42f
            drawCircle(primary, radius = radius, center = center, style = Stroke(1.25.dp.toPx()))
            drawCircle(secondary, radius = radius * 0.78f, center = center, style = Stroke(0.8.dp.toPx()))
            val petalLength = radius * if (styleIndex == 2 || styleIndex == 3) 0.88f else 0.72f
            val petalWidth = radius * 0.24f
            val petal = Path().apply {
                moveTo(center.x, center.y - radius * 0.12f)
                quadraticTo(center.x - petalWidth, center.y - petalLength * 0.58f,
                    center.x, center.y - petalLength)
                quadraticTo(center.x + petalWidth, center.y - petalLength * 0.58f,
                    center.x, center.y - radius * 0.12f)
                close()
            }
            repeat(8) { index ->
                rotate(index * 45f, pivot = center) {
                    drawPath(petal, secondary, style = Stroke(0.8.dp.toPx()))
                }
            }
            drawCircle(secondary, radius = radius * 0.18f, center = center)
            drawCircle(primary, radius = radius * 0.075f, center = center)
        }
        Text(number.toString(), color = primary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
    }
}
