package ai.bfb.azkar

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

private fun Color.isMatteGoldAccent(): Boolean =
    red > green && green > blue && red - blue > 0.12f

private fun matteGoldBorder(accent: Color, darkSurface: Boolean): Brush =
    if (accent.isMatteGoldAccent()) {
        val gold = if (darkSurface) Color(0xFFC5A15C) else accent
        Brush.linearGradient(
            listOf(
                if (darkSurface) Color(0xFFE7D09A) else Color(0xFFD9BD82),
                gold.copy(red = (gold.red + 0.08f).coerceAtMost(1f)),
                gold,
                if (darkSurface) Color(0xFF49351B) else Color(0xFF76582D)
            )
        )
    } else {
        Brush.linearGradient(listOf(Color.White.copy(alpha = 0.30f), accent.copy(alpha = 0.42f)))
    }

/**
 * Shared surface primitive. Opacity/glow preferences are translated into subtle opaque
 * color and border adjustments; no translucent haze or automatic drop shadow is painted.
 */
@androidx.compose.runtime.Composable
internal fun AzkarGlassSurface(
    modifier: Modifier = Modifier,
    tint: Color,
    accent: Color,
    opacity: Float,
    glow: Float,
    cornerRadius: Dp = 20.dp,
    borderWidth: Dp = 0.6.dp,
    shadowElevation: Dp = 0.dp,
    content: @androidx.compose.runtime.Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val safeOpacity = opacity.coerceIn(0f, 1f)
    val safeGlow = glow.coerceIn(0f, 1f)
    val glassActive = safeOpacity < 0.999f || safeGlow > 0f
    val opaqueTint = androidx.compose.ui.graphics.lerp(
        tint,
        androidx.compose.ui.graphics.lerp(tint, Color.White, 0.18f),
        1f - safeOpacity
    )
    val resolvedTint = androidx.compose.ui.graphics.lerp(opaqueTint, accent, safeGlow * 0.04f)
    Box(
        modifier = modifier
            .shadow(shadowElevation.coerceAtLeast(0.dp), shape)
            .clip(shape)
            .background(
                SolidColor(resolvedTint.copy(alpha = 1f))
            )
            .then(
                if (borderWidth > 0.dp) Modifier.border(
                    BorderStroke(
                        borderWidth.coerceIn(0.dp, 1.dp),
                        when {
                            accent.isMatteGoldAccent() ->
                                matteGoldBorder(accent, tint.red + tint.green + tint.blue < 1.5f)
                            glassActive -> matteGoldBorder(accent, tint.red + tint.green + tint.blue < 1.5f)
                            else -> SolidColor(accent.copy(alpha = 0.10f))
                        }
                    ),
                    shape
                ) else Modifier
            ),
        contentAlignment = Alignment.TopStart,
        content = content
    )
}

/** A compact glass tile for the app's semantic icon family. */
@androidx.compose.runtime.Composable
internal fun AzkarGlassIconTile(
    modifier: Modifier = Modifier,
    accent: Color,
    surface: Color,
    glow: Float,
    selected: Boolean = false,
    enabled: Boolean = true,
    borderWidth: Dp = 0.5.dp,
    shadowElevation: Dp = 0.dp,
    content: @androidx.compose.runtime.Composable BoxScope.() -> Unit
) {
    val safeGlow = glow.coerceIn(0f, 1f)
    val shape = RoundedCornerShape(14.dp)
    Box(
        modifier = modifier
            .shadow(shadowElevation.coerceAtLeast(0.dp), shape)
            .clip(shape)
            .background(
                if (enabled && accent.isMatteGoldAccent()) {
                    val darkSurface = surface.red + surface.green + surface.blue < 1.5f
                    val gold = if (darkSurface) Color(0xFFC5A15C) else accent
                    Brush.linearGradient(
                        listOf(
                            surface,
                            androidx.compose.ui.graphics.lerp(surface, gold, if (selected) 0.24f else 0.10f),
                            androidx.compose.ui.graphics.lerp(surface, Color(0xFF49351B), 0.08f),
                            surface
                        )
                    )
                } else {
                    SolidColor(
                        androidx.compose.ui.graphics.lerp(
                            surface,
                            accent,
                            if (!enabled) 0.08f else if (selected) 0.18f else 0.10f
                        ).copy(alpha = 1f)
                    )
                }
            )
            .border(
                BorderStroke(
                    borderWidth.coerceIn(0.dp, 1.dp),
                    if (enabled) matteGoldBorder(accent, surface.red + surface.green + surface.blue < 1.5f)
                    else SolidColor(accent.copy(alpha = 0.16f))
                ),
                shape
            ),
        contentAlignment = Alignment.Center,
        content = content
    )
}


/** Bespoke semantic symbols used by the Azkar glass icon family. */
internal enum class AzkarIconKind {
    MORNING, EVENING, PRAYER, FAVORITES, QURAN, TIMES, WIDGETS, SETTINGS, TASBIH, QIBLA, PLAN, COLLECTIONS
}

@androidx.compose.runtime.Composable
internal fun AzkarSemanticIcon(
    kind: AzkarIconKind,
    tint: Color,
    modifier: Modifier = Modifier
) {
    androidx.compose.foundation.Canvas(modifier = modifier) {
        val s = size.minDimension / 48f
        val c = tint
        fun p(x: Float, y: Float) = androidx.compose.ui.geometry.Offset(x * s, y * s)
        val w = 2.5f * s
        when (kind) {
            AzkarIconKind.MORNING -> {
                drawCircle(c, 7f*s, p(24f,24f), style=androidx.compose.ui.graphics.drawscope.Stroke(w))
                for (a in 0..7) {
                    val angle = a * Math.PI / 4.0
                    drawLine(c, p((24+13*kotlin.math.cos(angle)).toFloat(), (24+13*kotlin.math.sin(angle)).toFloat()),
                        p((24+18*kotlin.math.cos(angle)).toFloat(), (24+18*kotlin.math.sin(angle)).toFloat()), w, cap=androidx.compose.ui.graphics.StrokeCap.Round)
                }
            }
            AzkarIconKind.EVENING -> {
                val crescent = androidx.compose.ui.graphics.Path().apply {
                    moveTo(31f*s, 8f*s)
                    cubicTo(12f*s, 10f*s, 8f*s, 35f*s, 24f*s, 40f*s)
                    cubicTo(12f*s, 31f*s, 16f*s, 13f*s, 31f*s, 8f*s)
                    close()
                }
                drawPath(crescent, c)
                drawCircle(c, 1.6f*s, p(34f,32f))
                drawCircle(c, 1.2f*s, p(13f,13f))
            }
            AzkarIconKind.PRAYER -> {
                drawLine(c,p(10f,39f),p(38f,39f),w)
                drawLine(c,p(14f,36f),p(14f,27f),w)
                drawLine(c,p(34f,36f),p(34f,27f),w)
                drawArc(c,180f,180f,false,topLeft=p(14f,12f),size=androidx.compose.ui.geometry.Size(20f*s,20f*s),style=androidx.compose.ui.graphics.drawscope.Stroke(w))
                drawLine(c,p(24f,12f),p(24f,7f),w)
                drawCircle(c,2f*s,p(24f,6f))
            }
            AzkarIconKind.FAVORITES -> {
                val path=androidx.compose.ui.graphics.Path().apply {
                    moveTo(24f*s,39f*s); cubicTo(20f*s,35f*s,8f*s,26f*s,8f*s,17f*s)
                    cubicTo(8f*s,7f*s,21f*s,5f*s,24f*s,16f*s)
                    cubicTo(29f*s,5f*s,40f*s,8f*s,40f*s,17f*s)
                    cubicTo(40f*s,26f*s,29f*s,35f*s,24f*s,39f*s); close()
                }
                drawPath(path,c,style=androidx.compose.ui.graphics.drawscope.Stroke(w))
            }
            AzkarIconKind.QURAN -> {
                drawLine(c,p(24f,12f),p(24f,39f),w)
                drawLine(c,p(22f,14f),p(10f,10f),w); drawLine(c,p(10f,10f),p(10f,35f),w)
                drawLine(c,p(10f,35f),p(22f,39f),w)
                drawLine(c,p(26f,14f),p(38f,10f),w); drawLine(c,p(38f,10f),p(38f,35f),w)
                drawLine(c,p(38f,35f),p(26f,39f),w)
                for(y in listOf(18f,24f,30f)){drawLine(c,p(13f,y),p(20f,y+2f),1.5f*s);drawLine(c,p(28f,y+2f),p(35f,y),1.5f*s)}
            }
            AzkarIconKind.TIMES -> {
                drawCircle(c,17f*s,p(24f,24f),style=androidx.compose.ui.graphics.drawscope.Stroke(w))
                drawLine(c,p(24f,13f),p(24f,24f),w,cap=androidx.compose.ui.graphics.StrokeCap.Round)
                drawLine(c,p(24f,24f),p(32f,29f),w,cap=androidx.compose.ui.graphics.StrokeCap.Round)
                drawCircle(c,2f*s,p(24f,24f))
            }
            AzkarIconKind.WIDGETS -> {
                for(x in listOf(10f,26f)) for(y in listOf(10f,26f))
                    drawRoundRect(c,topLeft=p(x,y),size=androidx.compose.ui.geometry.Size(12f*s,12f*s),cornerRadius=androidx.compose.ui.geometry.CornerRadius(3f*s),style=androidx.compose.ui.graphics.drawscope.Stroke(w))
            }
            AzkarIconKind.SETTINGS -> {
                drawCircle(c,13f*s,p(24f,24f),style=androidx.compose.ui.graphics.drawscope.Stroke(w))
                drawCircle(c,4f*s,p(24f,24f),style=androidx.compose.ui.graphics.drawscope.Stroke(w))
                for(a in 0..7){val ang=a*Math.PI/4.0; drawLine(c,p((24+15*kotlin.math.cos(ang)).toFloat(),(24+15*kotlin.math.sin(ang)).toFloat()),p((24+19*kotlin.math.cos(ang)).toFloat(),(24+19*kotlin.math.sin(ang)).toFloat()),w,cap=androidx.compose.ui.graphics.StrokeCap.Round)}
            }
            AzkarIconKind.TASBIH -> {
                drawCircle(c,15f*s,p(24f,24f),style=androidx.compose.ui.graphics.drawscope.Stroke(w))
                for(a in 0..11){val ang=a*Math.PI/6.0; drawCircle(c,2.1f*s,p((24+15*kotlin.math.cos(ang)).toFloat(),(24+15*kotlin.math.sin(ang)).toFloat()))}
                drawLine(c,p(24f,7f),p(24f,3f),w)
            }
            AzkarIconKind.QIBLA -> {
                drawCircle(c,18f*s,p(24f,24f),style=androidx.compose.ui.graphics.drawscope.Stroke(w))
                val needle=androidx.compose.ui.graphics.Path().apply { moveTo(24f*s,7f*s); lineTo(30f*s,27f*s); lineTo(24f*s,23f*s); lineTo(18f*s,27f*s); close() }
                drawPath(needle,c)
                drawCircle(c,2f*s,p(24f,27f))
            }
            AzkarIconKind.PLAN -> {
                drawRoundRect(c,topLeft=p(9f,11f),size=androidx.compose.ui.geometry.Size(30f*s,28f*s),cornerRadius=androidx.compose.ui.geometry.CornerRadius(4f*s),style=androidx.compose.ui.graphics.drawscope.Stroke(w))
                drawLine(c,p(9f,19f),p(39f,19f),w)
                drawLine(c,p(17f,7f),p(17f,14f),w); drawLine(c,p(31f,7f),p(31f,14f),w)
                for(x in listOf(17f,24f,31f)) drawCircle(c,1.6f*s,p(x,26f))
                drawCircle(c,1.6f*s,p(17f,33f)); drawCircle(c,1.6f*s,p(24f,33f))
            }
            AzkarIconKind.COLLECTIONS -> {
                drawRoundRect(c,topLeft=p(8f,13f),size=androidx.compose.ui.geometry.Size(32f*s,25f*s),cornerRadius=androidx.compose.ui.geometry.CornerRadius(4f*s),style=androidx.compose.ui.graphics.drawscope.Stroke(w))
                drawLine(c,p(8f,19f),p(40f,19f),w)
                drawLine(c,p(13f,13f),p(17f,8f),w); drawLine(c,p(17f,8f),p(29f,8f),w); drawLine(c,p(29f,8f),p(33f,13f),w)
            }
        }
    }
}
