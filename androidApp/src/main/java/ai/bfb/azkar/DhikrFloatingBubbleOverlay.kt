package ai.bfb.azkar

import ai.bfb.azkar.domain.experience.BubbleMotion
import ai.bfb.azkar.domain.experience.BubblePalette
import ai.bfb.azkar.domain.experience.DhikrBubblePreferences
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.view.SoundEffectConstants
import kotlinx.coroutines.delay
import kotlin.math.roundToInt
import kotlin.math.cos
import kotlin.math.sin

/** In-app floating bubble. External Android overlay is deliberately implemented separately. */
@Composable
internal fun DhikrFloatingBubbleOverlay(
    preferences: DhikrBubblePreferences,
    dhikrText: String,
    onDismiss: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    var bursting by remember { mutableStateOf(false) }
    var offset by remember { mutableStateOf(Offset.Zero) }
    var dockedLeft by remember { mutableStateOf(false) }
    val haptics = LocalHapticFeedback.current
    val view = LocalView.current
    val popScale by animateFloatAsState(if (bursting) 1.34f else 1f, animationSpec = tween(190), label = "bubble-pop-scale")
    val popAlpha by animateFloatAsState(if (bursting) 0f else preferences.opacityPercent / 100f, animationSpec = tween(390), label = "bubble-pop-alpha")
    val burstProgress by animateFloatAsState(if (bursting) 1f else 0f, animationSpec = tween(360), label = "bubble-glass-burst")
    val drift = rememberInfiniteTransition(label = "bubble-wind")
    val driftY by drift.animateFloat(
        initialValue = -2.5f,
        targetValue = 2.5f,
        animationSpec = infiniteRepeatable(tween(2600), RepeatMode.Reverse),
        label = "bubble-wind-y"
    )
    val colors = when (preferences.palette) {
        BubblePalette.PEARL -> listOf(Color(0xFFF5F8FB), Color(0xFFBFD9E7), Color(0xFFDCCEF0), Color(0xFFE9F1EE))
        BubblePalette.OCEAN -> listOf(Color(0xFF7AD4E8), Color(0xFF80E1D0), Color(0xFF779FE1), Color(0xFFB8E8ED))
        BubblePalette.LAVENDER -> listOf(Color(0xFFE0C9F5), Color(0xFFAEB9F4), Color(0xFFF0D8EC), Color(0xFFB7E5E3))
        else -> listOf(Color(0xFF91E6D1), Color(0xFFA8A7F0), Color(0xFFF0D8E9), Color(0xFFB6E6E4))
    }
    LaunchedEffect(bursting) {
        if (bursting) {
            delay(410)
            onDismiss()
        }
    }

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val dragWidthPx = with(LocalDensity.current) { maxWidth.toPx() }
        val dragHeightPx = with(LocalDensity.current) { maxHeight.toPx() }
        AnimatedVisibility(
            visible = expanded && !bursting,
            enter = fadeIn(tween(160)),
            exit = fadeOut(tween(120)),
            modifier = Modifier
                .align(if (dockedLeft) Alignment.BottomStart else Alignment.BottomEnd)
                .padding(
                    start = if (dockedLeft) 18.dp else 0.dp,
                    end = if (dockedLeft) 0.dp else 18.dp,
                    bottom = (preferences.sizeDp + 36).dp
                )
        ) {
            Surface(
                modifier = Modifier.widthIn(max = 270.dp),
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = .94f),
                shadowElevation = 12.dp,
                border = androidx.compose.foundation.BorderStroke(1.dp, colors[1].copy(alpha = .65f))
            ) {
                Column(Modifier.padding(horizontal = 16.dp, vertical = 13.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Text("ذكر وتذكير", color = MaterialTheme.colorScheme.primary, fontSize = 12.sp)
                    Text(dhikrText, color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.bodyMedium)
                    Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                        TextButton(onClick = { expanded = false }) { Text("طي الفقاعة") }
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .align(if (dockedLeft) Alignment.BottomStart else Alignment.BottomEnd)
                .padding(
                    start = if (dockedLeft) 14.dp else 0.dp,
                    end = if (dockedLeft) 0.dp else 14.dp,
                    bottom = 18.dp
                )
                .graphicsLayer {
                    translationX = offset.x
                    translationY = offset.y + if (preferences.motionEnabled && preferences.motion != BubbleMotion.STILL) driftY else 0f
                    scaleX = popScale
                    scaleY = popScale
                    alpha = popAlpha
                }
                .size(preferences.sizeDp.dp)
                .shadow(16.dp, CircleShape)
                .clip(CircleShape)
                .background(Brush.linearGradient(colors))
                .border(1.2.dp, Brush.linearGradient(listOf(Color.White.copy(alpha = .9f), colors[2].copy(alpha = .75f), Color.White.copy(alpha = .45f))), CircleShape)
                .pointerInput(preferences.sizeDp, dragWidthPx, dragHeightPx) {
                    val dragWidth = dragWidthPx
                    val dragHeight = dragHeightPx
                    detectDragGestures(
                        onDragEnd = {
                            if (offset.x < -dragWidth * .35f) {
                                dockedLeft = true
                                offset = Offset.Zero
                            } else if (offset.x > dragWidth * .25f) {
                                dockedLeft = false
                                offset = Offset.Zero
                            }
                        },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            offset = Offset(
                                (offset.x + dragAmount.x).coerceIn(-dragWidth * .8f, dragWidth * .25f),
                                (offset.y + dragAmount.y).coerceIn(-dragHeight * .75f, dragHeight * .15f)
                            )
                        }
                    )
                }
                .pointerInput(preferences.hapticsEnabled, preferences.soundEnabled) {
                    detectTapGestures(
                        onTap = {
                            expanded = !expanded
                            if (preferences.hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            if (preferences.soundEnabled) view.playSoundEffect(SoundEffectConstants.CLICK)
                        },
                        onLongPress = {
                            bursting = true
                            expanded = false
                            if (preferences.hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            if (preferences.soundEnabled) view.playSoundEffect(SoundEffectConstants.CLICK)
                        }
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            Box(
                Modifier
                    .fillMaxSize(.76f)
                    .clip(CircleShape)
                    .background(Brush.radialGradient(listOf(Color.White.copy(alpha = .78f), Color.White.copy(alpha = .12f), Color.Transparent))),
                contentAlignment = Alignment.Center
            ) {
                Text(if (expanded) "ذِكر" else "ذ", color = Color.White.copy(alpha = .96f), style = MaterialTheme.typography.titleMedium)
            }
            if (bursting) {
                Canvas(Modifier.fillMaxSize()) {
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val radius = size.minDimension * .105f
                    val shardCount = 12
                    repeat(shardCount) { index ->
                        val angle = index * (2f * Math.PI.toFloat() / shardCount) - (Math.PI.toFloat() / 2f)
                        val travel = size.minDimension * (.42f + (index % 4) * .11f) * burstProgress
                        val shardCenter = Offset(
                            center.x + cos(angle.toDouble()).toFloat() * travel,
                            center.y + sin(angle.toDouble()).toFloat() * travel
                        )
                        val spin = angle + burstProgress * (if (index % 2 == 0) 1.25f else -1.05f)
                        val half = radius * (1f - burstProgress * .42f)
                        val path = Path().apply {
                            moveTo(
                                shardCenter.x + cos(spin.toDouble()).toFloat() * half,
                                shardCenter.y + sin(spin.toDouble()).toFloat() * half
                            )
                            lineTo(
                                shardCenter.x + cos((spin + 2.35f).toDouble()).toFloat() * half * .72f,
                                shardCenter.y + sin((spin + 2.35f).toDouble()).toFloat() * half * .72f
                            )
                            lineTo(
                                shardCenter.x + cos((spin + 4.55f).toDouble()).toFloat() * half * .58f,
                                shardCenter.y + sin((spin + 4.55f).toDouble()).toFloat() * half * .58f
                            )
                            close()
                        }
                        val shardAlpha = ((1f - burstProgress) * .88f).coerceIn(0f, 1f)
                        drawPath(path, colors[index % colors.size].copy(alpha = shardAlpha))
                        drawPath(
                            path,
                            Color.White.copy(alpha = shardAlpha * .9f),
                            style = Stroke(width = 1.15.dp.toPx())
                        )
                    }
                }
            }
        }
    }
}
