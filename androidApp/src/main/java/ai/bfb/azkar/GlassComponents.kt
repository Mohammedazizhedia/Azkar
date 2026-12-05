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

/**
 * Shared glass material primitive. It deliberately uses translucent layered fills
 * rather than claiming platform blur/refraction that is not available on every device.
 */
@androidx.compose.runtime.Composable
internal fun AzkarGlassSurface(
    modifier: Modifier = Modifier,
    tint: Color,
    accent: Color,
    opacity: Float,
    glow: Float,
    cornerRadius: Dp = 20.dp,
    content: @androidx.compose.runtime.Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val safeOpacity = opacity.coerceIn(0f, 1f)
    val safeGlow = glow.coerceIn(0f, 1f)
    val glassActive = safeOpacity < 0.999f || safeGlow > 0f
    Box(
        modifier = modifier
            .shadow(if (glassActive) (1f + safeGlow * 5f).dp else 0.dp, shape)
            .clip(shape)
            .background(
                if (glassActive) Brush.linearGradient(
                    listOf(
                        Color.White.copy(alpha = (0.10f + safeGlow * 0.12f).coerceIn(0.10f, 0.22f)),
                        tint.copy(alpha = safeOpacity),
                        accent.copy(alpha = (0.035f + safeGlow * 0.07f).coerceIn(0.035f, 0.105f))
                    )
                ) else SolidColor(tint.copy(alpha = 1f))
            )
            .border(
                BorderStroke(
                    if (glassActive) (0.8f + safeGlow * 0.7f).dp else 0.5.dp,
                    if (glassActive) Brush.linearGradient(
                        listOf(
                            Color.White.copy(alpha = (0.24f + safeGlow * 0.32f).coerceIn(0.24f, 0.56f)),
                            accent.copy(alpha = (0.12f + safeGlow * 0.28f).coerceIn(0.12f, 0.40f))
                        )
                    ) else Brush.solidColor(accent.copy(alpha = 0.10f))
                ),
                shape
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
    glow: Float,
    selected: Boolean = false,
    enabled: Boolean = true,
    content: @androidx.compose.runtime.Composable BoxScope.() -> Unit
) {
    val safeGlow = glow.coerceIn(0f, 1f)
    val shape = RoundedCornerShape(14.dp)
    Box(
        modifier = modifier
            .shadow(if (enabled) (1f + safeGlow * 3f + if (selected) 2f else 0f).dp else 0.dp, shape)
            .clip(shape)
            .background(
                if (enabled) Brush.linearGradient(
                    listOf(
                        Color.White.copy(alpha = if (selected) 0.24f else 0.14f),
                        accent.copy(alpha = if (selected) 0.26f else 0.12f),
                        Color.White.copy(alpha = 0.035f)
                    )
                ) else Brush.solidColor(accent.copy(alpha = 0.08f))
            )
            .border(
                BorderStroke(
                    1.dp,
                    if (enabled) Brush.linearGradient(
                        listOf(Color.White.copy(alpha = 0.58f), accent.copy(alpha = 0.44f))
                    ) else Brush.solidColor(accent.copy(alpha = 0.16f))
                ),
                shape
            ),
        contentAlignment = Alignment.Center,
        content = content
    )
}
