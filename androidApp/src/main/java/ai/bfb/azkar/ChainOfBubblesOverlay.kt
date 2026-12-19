package ai.bfb.azkar

import ai.bfb.azkar.domain.experience.BubbleDhikrCandidate
import ai.bfb.azkar.domain.experience.BubbleDhikrSelector
import ai.bfb.azkar.domain.experience.DhikrBubblePreferences
import ai.bfb.azkar.domain.experience.BubblePalette
import ai.bfb.azkar.domain.experience.BubbleMotion
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalView
import android.view.SoundEffectConstants
import kotlinx.coroutines.delay

private data class RisingDhikrBubble(
    val instanceId: Int,
    val candidate: BubbleDhikrCandidate,
    val horizontalFraction: Float
)

/**
 * First in-app Chain of Bubbles renderer. Scheduling is bounded by the saved
 * user preferences; each bubble receives a source-backed candidate and keeps
 * the exact text while rising. The outside-app chain remains a separate gate.
 */
@Composable
internal fun ChainOfBubblesOverlay(
    preferences: DhikrBubblePreferences,
    candidates: List<BubbleDhikrCandidate>,
    modifier: Modifier = Modifier
) {
    val active = remember { mutableStateListOf<RisingDhikrBubble>() }
    val lifecycleOwner = LocalLifecycleOwner.current
    val hostView = LocalView.current
    var appStarted by remember(lifecycleOwner) {
        mutableStateOf(lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED))
    }
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                androidx.lifecycle.Lifecycle.Event.ON_START -> appStarted = true
                androidx.lifecycle.Lifecycle.Event.ON_STOP -> appStarted = false
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(
        appStarted,
        preferences.chainEnabled,
        preferences.chainIntervalSeconds,
        preferences.bubblesPerChain,
        preferences.maxConcurrentBubbles,
        preferences.chainCount,
        preferences.chainBubbleSizeDp,
        preferences.chainRiseDurationSeconds,
        preferences.soundEnabled,
        candidates
    ) {
        active.clear()
        if (!appStarted || !preferences.enabled || !preferences.showInApp || !preferences.chainEnabled || candidates.isEmpty()) {
            return@LaunchedEffect
        }

        var emittedChains = 0
        var serial = 0
        var previousId: String? = null
        val spacingMs = (preferences.chainIntervalSeconds * 1_000L /
            preferences.bubblesPerChain).coerceAtLeast(700L)

        while (preferences.chainCount == 0 || emittedChains < preferences.chainCount) {
            repeat(preferences.bubblesPerChain) {
                while (active.size >= preferences.maxConcurrentBubbles) delay(160L)
                val candidate = BubbleDhikrSelector.next(previousId, candidates) ?: return@repeat
                previousId = candidate.id
                val slot = serial % 5
                val fraction = when (slot) {
                    0 -> .18f
                    1 -> .38f
                    2 -> .62f
                    3 -> .82f
                    else -> .50f
                }
                active.add(RisingDhikrBubble(serial++, candidate, fraction))
                if (preferences.soundEnabled) hostView.playSoundEffect(SoundEffectConstants.CLICK)
                delay(spacingMs)
            }
            emittedChains++
            if (preferences.chainCount == 0 || emittedChains < preferences.chainCount) {
                delay(preferences.chainIntervalSeconds * 1_000L)
            }
        }
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        active.toList().forEach { bubble ->
            key(bubble.instanceId) {
                RisingBubbleItem(
                    bubble = bubble,
                    screenWidth = maxWidth,
                    screenHeight = maxHeight,
                    size = preferences.chainBubbleSizeDp.dp,
                    riseDurationMs = preferences.chainRiseDurationSeconds * 1_000,
                    palette = preferences.palette,
                    opacityPercent = preferences.opacityPercent,
                    motion = preferences.motion,
                    motionEnabled = preferences.motionEnabled,
                    onExpired = { active.removeAll { it.instanceId == bubble.instanceId } }
                )
            }
        }
    }
}

@Composable
private fun RisingBubbleItem(
    bubble: RisingDhikrBubble,
    screenWidth: Dp,
    screenHeight: Dp,
    size: Dp,
    riseDurationMs: Int,
    palette: BubblePalette,
    opacityPercent: Int,
    motion: BubbleMotion,
    motionEnabled: Boolean,
    onExpired: () -> Unit
) {
    val progress = remember(bubble.instanceId) { Animatable(0f) }
    val lateralDrift = remember(bubble.instanceId) { Animatable(0f) }
    var expanded = remember(bubble.instanceId) { androidx.compose.runtime.mutableStateOf(false) }
    var bursting = remember(bubble.instanceId) { androidx.compose.runtime.mutableStateOf(false) }

    // Apply the same saved motion mode to the in-app chain as the standalone
    // and outside-app bubbles; expanded reading pauses motion.
    LaunchedEffect(bubble.instanceId, motion, motionEnabled, expanded.value, bursting.value) {
        if (!motionEnabled || motion == BubbleMotion.STILL || expanded.value || bursting.value) {
            lateralDrift.snapTo(0f)
            return@LaunchedEffect
        }
        val duration = if (motion == BubbleMotion.WIND_FLOAT) 1_800 else 3_200
        while (true) {
            lateralDrift.animateTo(1f, tween(duration))
            lateralDrift.animateTo(-1f, tween(duration))
        }
    }
    val burstScale by animateFloatAsState(if (bursting.value) 1.38f else 1f, tween(160), label = "chain-bubble-burst-scale")
    val burstAlpha by animateFloatAsState(if (bursting.value) 0f else 1f, tween(230), label = "chain-bubble-burst-alpha")

    // Opening a bubble cancels the current rise animation at its exact progress.
    // Collapsing it resumes from that point; the text never travels away while being read.
    LaunchedEffect(bubble.instanceId, expanded.value, bursting.value) {
        if (bursting.value) return@LaunchedEffect
        if (!expanded.value && progress.value < 1f) {
            progress.animateTo(1f, tween(riseDurationMs.coerceIn(15_000, 180_000)))
        }
        if (expanded.value) {
            while (expanded.value && !bursting.value) delay(120L)
        }
        if (!bursting.value) {
            delay(250L)
            onExpired()
        }
    }
    LaunchedEffect(bursting.value) {
        if (bursting.value) {
            delay(250L)
            onExpired()
        }
    }

    val paletteColors = when (palette) {
        BubblePalette.PEARL -> listOf(Color(0xFFEAF5F7), Color(0xFFB9D6E4), Color(0xFFDCCCF0), Color.White)
        BubblePalette.OCEAN -> listOf(Color(0xFF63CDE5), Color(0xFF6FE0CE), Color(0xFF799CE0), Color(0xFFE8FFFF))
        BubblePalette.LAVENDER -> listOf(Color(0xFFDCC5F4), Color(0xFF9DAFF0), Color(0xFFF0D7EC), Color.White)
        else -> listOf(Color(0xFF83DCCB), Color(0xFF9EA8ED), Color(0xFFE9D1E8), Color(0xFFF7FFFF))
    }
    val bubbleAlpha = opacityPercent.coerceIn(0, 100) / 100f
    val diameter = if (expanded.value) (size * 2.8f).coerceAtMost(220.dp) else size
    val baseX = screenWidth * bubble.horizontalFraction - diameter / 2
    val driftAmplitude = when {
        !motionEnabled || motion == BubbleMotion.STILL -> 0.dp
        motion == BubbleMotion.WIND_FLOAT -> 7.dp
        else -> 3.dp
    }
    val x = (baseX + driftAmplitude * lateralDrift.value)
        .coerceIn(0.dp, (screenWidth - diameter).coerceAtLeast(0.dp))
    val y = screenHeight * (1f - progress.value) - diameter * progress.value

    Box(
        modifier = Modifier
            .offset(x = x, y = y)
            .graphicsLayer { scaleX = burstScale; scaleY = burstScale; alpha = burstAlpha }
            .size(diameter)
            .shadow(14.dp * bubbleAlpha, CircleShape, clip = false)
            .clip(CircleShape)
            .background(
                Brush.radialGradient(
                    listOf(
                        Color.White.copy(alpha = .96f * bubbleAlpha),
                        paletteColors[0].copy(alpha = .86f * bubbleAlpha),
                        paletteColors[1].copy(alpha = .74f * bubbleAlpha),
                        paletteColors[2].copy(alpha = .72f * bubbleAlpha)
                    )
                )
            )
            .border(1.2.dp, Brush.sweepGradient(listOf(Color.White.copy(alpha = bubbleAlpha), paletteColors[1].copy(alpha = bubbleAlpha), paletteColors[2].copy(alpha = bubbleAlpha), Color.White.copy(alpha = bubbleAlpha))), CircleShape)
            .pointerInput(bubble.instanceId) {
                detectTapGestures(
                    onTap = { if (!bursting.value) expanded.value = !expanded.value },
                    onLongPress = { bursting.value = true }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = bubble.candidate.text,
            color = Color(0xFF173B3A),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodySmall,
            fontSize = if (expanded.value) 15.sp else (preferencesFontSize(size)).sp,
            lineHeight = if (expanded.value) 23.sp else 15.sp,
            modifier = Modifier
                .fillMaxSize(.78f)
                .verticalScroll(rememberScrollState())
                .padding(if (expanded.value) 12.dp else 5.dp)
        )
    }
}

private fun preferencesFontSize(size: Dp): Float = (size.value / 7f).coerceIn(8f, 13f)
