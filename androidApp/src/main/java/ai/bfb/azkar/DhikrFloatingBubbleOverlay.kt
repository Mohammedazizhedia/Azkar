package ai.bfb.azkar

import ai.bfb.azkar.domain.experience.BubbleMotion
import ai.bfb.azkar.domain.experience.BubblePalette
import ai.bfb.azkar.domain.experience.DhikrBubblePreferences
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.view.SoundEffectConstants
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin

/**
 * In-app dhikr orb. The complete, unmodified dhikr string remains inside the same
 * spherical surface in both collapsed and expanded states; only its available
 * area and font size change. The Android WindowManager overlay remains separate.
 */
@Composable
internal fun DhikrFloatingBubbleOverlay(
    preferences: DhikrBubblePreferences,
    dhikrText: String,
    onDismiss: () -> Unit,
    onRequestNextDhikr: () -> Unit = {}
) {
    var expanded by remember { mutableStateOf(false) }
    var bursting by remember { mutableStateOf(false) }
    var dismissedBySwipe by remember { mutableStateOf(false) }
    var offset by remember { mutableStateOf(Offset.Zero) }
    var dragDelta by remember { mutableStateOf(Offset.Zero) }
    val haptics = LocalHapticFeedback.current
    val view = LocalView.current
    val density = LocalDensity.current

    val closedDiameter = preferences.sizeDp.dp
    val expandedDiameter by animateDpAsState(
        targetValue = if (expanded) 284.dp else closedDiameter,
        animationSpec = tween(if (expanded) 360 else 300),
        label = "dhikr-orb-diameter"
    )
    val popScale by animateFloatAsState(
        targetValue = if (bursting) 1.12f else 1f,
        animationSpec = tween(180),
        label = "dhikr-orb-pop"
    )
    val popAlpha by animateFloatAsState(
        targetValue = if (bursting || dismissedBySwipe) 0f else preferences.opacityPercent / 100f,
        animationSpec = tween(if (bursting) 420 else 240),
        label = "dhikr-orb-alpha"
    )
    val burstProgress by animateFloatAsState(
        targetValue = if (bursting) 1f else 0f,
        animationSpec = tween(460),
        label = "dhikr-orb-burst"
    )

    val drift = rememberInfiniteTransition(label = "dhikr-orb-drift")
    val driftY by drift.animateFloat(
        initialValue = -2.2f,
        targetValue = 2.2f,
        animationSpec = infiniteRepeatable(tween(2800), RepeatMode.Reverse),
        label = "dhikr-orb-drift-y"
    )
    val driftX by drift.animateFloat(
        initialValue = -1.2f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(tween(3400), RepeatMode.Reverse),
        label = "dhikr-orb-drift-x"
    )

    val palette = when (preferences.palette) {
        BubblePalette.PEARL -> listOf(Color(0xFFEAF5F7), Color(0xFFB9D6E4), Color(0xFFDCCCF0), Color(0xFFFFFFFF))
        BubblePalette.OCEAN -> listOf(Color(0xFF63CDE5), Color(0xFF6FE0CE), Color(0xFF799CE0), Color(0xFFE8FFFF))
        BubblePalette.LAVENDER -> listOf(Color(0xFFDCC5F4), Color(0xFF9DAFF0), Color(0xFFF0D7EC), Color(0xFFFFFFFF))
        else -> listOf(Color(0xFF83DCCB), Color(0xFF9EA8ED), Color(0xFFE9D1E8), Color(0xFFF7FFFF))
    }
    val reducedMotion = !preferences.motionEnabled || preferences.motion == BubbleMotion.STILL

    LaunchedEffect(bursting, dismissedBySwipe) {
        if (bursting || dismissedBySwipe) {
            delay(if (bursting) 470 else 250)
            onDismiss()
        }
    }

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val widthPx = with(density) { maxWidth.toPx() }
        val heightPx = with(density) { maxHeight.toPx() }
        val edgeThreshold = with(density) { 76.dp.toPx() }
        val currentDiameterPx = with(density) { (if (expanded) 284.dp else closedDiameter).toPx() }
        val maxX = (widthPx / 2f - currentDiameterPx / 2f).coerceAtLeast(0f)
        val maxY = (heightPx / 2f - currentDiameterPx / 2f).coerceAtLeast(0f)

        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .graphicsLayer {
                    translationX = offset.x + if (reducedMotion) 0f else driftX
                    translationY = offset.y + if (reducedMotion) 0f else driftY
                    scaleX = popScale
                    scaleY = popScale
                    alpha = popAlpha
                }
                .size(expandedDiameter)
                .shadow(22.dp, CircleShape, clip = false)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            Color.White.copy(alpha = .98f),
                            palette[0].copy(alpha = .86f),
                            palette[1].copy(alpha = .62f),
                            palette[2].copy(alpha = .54f),
                            palette[0].copy(alpha = .76f)
                        ),
                        center = Offset(.34f, .24f),
                        radius = with(density) { expandedDiameter.toPx() * .78f }
                    )
                )
                .border(
                    width = 1.35.dp,
                    brush = Brush.sweepGradient(
                        listOf(
                            Color.White.copy(alpha = .98f),
                            palette[2].copy(alpha = .82f),
                            Color.White.copy(alpha = .34f),
                            palette[1].copy(alpha = .88f),
                            Color.White.copy(alpha = .96f)
                        )
                    ),
                    shape = CircleShape
                )
                .pointerInput(widthPx, heightPx, preferences.sizeDp, expanded) {
                    detectDragGestures(
                        onDragStart = { dragDelta = Offset.Zero },
                        onDragEnd = {
                            if (kotlin.math.abs(dragDelta.x) >= edgeThreshold && kotlin.math.abs(dragDelta.x) > kotlin.math.abs(dragDelta.y)) {
                                dismissedBySwipe = true
                                if (preferences.hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            } else {
                                offset = Offset(
                                    offset.x.coerceIn(-maxX, maxX),
                                    offset.y.coerceIn(-maxY, maxY)
                                )
                            }
                        },
                        onDragCancel = {
                            offset = Offset(offset.x.coerceIn(-maxX, maxX), offset.y.coerceIn(-maxY, maxY))
                        },
                        onDrag = { change, amount ->
                            change.consume()
                            dragDelta += amount
                            offset = Offset(
                                (offset.x + amount.x).coerceIn(-widthPx * .72f, widthPx * .72f),
                                (offset.y + amount.y).coerceIn(-heightPx * .72f, heightPx * .72f)
                            )
                        }
                    )
                }
                .pointerInput(preferences.hapticsEnabled, preferences.soundEnabled, expanded, bursting) {
                    detectTapGestures(
                        onTap = {
                            if (!bursting) {
                                if (expanded) onRequestNextDhikr()
                                expanded = !expanded
                                if (preferences.hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                if (preferences.soundEnabled) view.playSoundEffect(SoundEffectConstants.CLICK)
                            }
                        },
                        onLongPress = {
                            if (!bursting) {
                                bursting = true
                                expanded = false
                                if (preferences.hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                if (preferences.soundEnabled) view.playSoundEffect(SoundEffectConstants.CLICK)
                            }
                        }
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            // Layered highlights create spherical volume; all layers share the same circular clip.
            Box(Modifier.fillMaxSize(.98f).clip(CircleShape)) {
                Canvas(Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color.White.copy(alpha = .92f), Color.White.copy(alpha = .22f), Color.Transparent),
                            center = Offset(w * .29f, h * .22f),
                            radius = w * .43f
                        ),
                        radius = w * .47f,
                        center = Offset(w * .48f, h * .49f)
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = .74f),
                        radius = w * .115f,
                        center = Offset(w * .29f, h * .19f)
                    )
                    drawOval(
                        brush = Brush.linearGradient(
                            listOf(Color.White.copy(alpha = .52f), Color.White.copy(alpha = .04f)),
                            start = Offset(w * .22f, h * .12f),
                            end = Offset(w * .48f, h * .42f)
                        ),
                        topLeft = Offset(w * .18f, h * .10f),
                        size = androidx.compose.ui.geometry.Size(w * .32f, h * .11f)
                    )
                    drawCircle(
                        color = palette[2].copy(alpha = .22f),
                        radius = w * .43f,
                        center = Offset(w * .77f, h * .79f),
                        style = Stroke(width = w * .018f)
                    )
                }

                Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .fillMaxSize(if (expanded) .70f else .76f)
                        .verticalScroll(rememberScrollState())
                        .padding(if (expanded) 18.dp else 8.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = dhikrText,
                        color = Color(0xFF173F3A).copy(alpha = .96f),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodyMedium,
                        fontSize = if (expanded) 17.sp else (preferences.sizeDp / 8f).coerceIn(10f, 16f).sp,
                        lineHeight = if (expanded) 27.sp else (preferences.sizeDp / 5f).coerceIn(14f, 20f).sp
                    )
                }
            }

            if (bursting) {
                Canvas(Modifier.fillMaxSize()) {
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val shardCount = 18
                    repeat(shardCount) { index ->
                        val angle = index * (2f * Math.PI.toFloat() / shardCount) - Math.PI.toFloat() / 2f
                        val travel = size.minDimension * (.18f + (index % 5) * .12f) * burstProgress
                        val shardCenter = Offset(
                            center.x + cos(angle.toDouble()).toFloat() * travel,
                            center.y + sin(angle.toDouble()).toFloat() * travel
                        )
                        val radius = size.minDimension * (.035f + (index % 3) * .012f) * (1f - burstProgress * .25f)
                        drawCircle(
                            color = palette[index % palette.size].copy(alpha = (1f - burstProgress) * .95f),
                            radius = radius,
                            center = shardCenter
                        )
                        drawCircle(
                            color = Color.White.copy(alpha = (1f - burstProgress) * .95f),
                            radius = radius,
                            center = shardCenter,
                            style = Stroke(width = 1.1.dp.toPx())
                        )
                    }
                    val rippleRadius = size.minDimension * (.12f + burstProgress * .48f)
                    drawCircle(
                        color = Color.White.copy(alpha = (1f - burstProgress) * .72f),
                        radius = rippleRadius,
                        center = center,
                        style = Stroke(width = 2.dp.toPx())
                    )
                }
            }
        }
    }
}
