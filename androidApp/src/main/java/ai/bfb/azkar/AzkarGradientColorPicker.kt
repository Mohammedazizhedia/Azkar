package ai.bfb.azkar

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import java.util.Locale

@Composable
internal fun AzkarGradientColorPicker(
    label: String,
    initialHex: String,
    onColorChange: (String) -> Unit
) {
    val initial = remember(initialHex) {
        runCatching { Color(android.graphics.Color.parseColor(initialHex)) }.getOrDefault(Color(0xFF168B78))
    }
    val initialHsv = remember(initialHex) {
        FloatArray(3).also { android.graphics.Color.colorToHSV(initial.toArgb(), it) }
    }
    var hue by remember(initialHex) { mutableFloatStateOf(initialHsv[0]) }
    var saturation by remember(initialHex) { mutableFloatStateOf(initialHsv[1]) }
    var value by remember(initialHex) { mutableFloatStateOf(initialHsv[2]) }
    val latestOnColorChange by rememberUpdatedState(onColorChange)
    val selected = Color.hsv(hue, saturation, value)
    val latestHue by rememberUpdatedState(hue)

    fun publish(nextHue: Float = hue, nextSaturation: Float = saturation, nextValue: Float = value) {
        val argb = Color.hsv(nextHue.coerceIn(0f, 360f), nextSaturation.coerceIn(0f, 1f), nextValue.coerceIn(0f, 1f)).toArgb()
        latestOnColorChange(String.format(Locale.US, "#%06X", 0xFFFFFF and argb))
    }

    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(label, modifier = Modifier.weight(1f), style = MaterialTheme.typography.labelLarge)
            Text(
                String.format(Locale.US, "#%06X", 0xFFFFFF and selected.toArgb()),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.labelSmall
            )
        }
        Canvas(
            Modifier.fillMaxWidth().height(112.dp).clip(RoundedCornerShape(12.dp))
                .pointerInput(latestHue) {
                    detectTapGestures { position ->
                        val nextSaturation = (position.x / size.width).coerceIn(0f, 1f)
                        val nextValue = (1f - position.y / size.height).coerceIn(0f, 1f)
                        saturation = nextSaturation
                        value = nextValue
                        publish(latestHue, nextSaturation, nextValue)
                    }
                }
                .pointerInput(latestHue) {
                    detectDragGestures(
                        onDrag = { change, _ ->
                            change.consume()
                            val nextSaturation = (change.position.x / size.width).coerceIn(0f, 1f)
                            val nextValue = (1f - change.position.y / size.height).coerceIn(0f, 1f)
                            saturation = nextSaturation
                            value = nextValue
                            publish(latestHue, nextSaturation, nextValue)
                        }
                    )
                }
        ) {
            drawRect(Brush.horizontalGradient(listOf(Color.White, Color.hsv(latestHue, 1f, 1f))))
            drawRect(Brush.verticalGradient(listOf(Color.Transparent, Color.Black)))
            val x = saturation * size.width
            val y = (1f - value) * size.height
            drawCircle(Color.White, radius = 8.dp.toPx(), center = androidx.compose.ui.geometry.Offset(x, y), style = Stroke(width = 2.dp.toPx()))
            drawCircle(Color.Black.copy(alpha = .65f), radius = 9.5.dp.toPx(), center = androidx.compose.ui.geometry.Offset(x, y), style = Stroke(width = 1.dp.toPx()))
        }
        Canvas(
            Modifier.fillMaxWidth().height(22.dp).clip(RoundedCornerShape(50))
                .pointerInput(Unit) {
                    detectTapGestures { position ->
                        val nextHue = (position.x / size.width * 360f).coerceIn(0f, 360f)
                        hue = nextHue
                        publish(nextHue)
                    }
                }
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDrag = { change, _ ->
                            change.consume()
                            val nextHue = (change.position.x / size.width * 360f).coerceIn(0f, 360f)
                            hue = nextHue
                            publish(nextHue)
                        }
                    )
                }
        ) {
            drawRect(
                Brush.horizontalGradient(
                    listOf(
                        Color.Red, Color.Yellow, Color.Green, Color.Cyan,
                        Color.Blue, Color.Magenta, Color.Red
                    )
                )
            )
            val x = (hue / 360f).coerceIn(0f, 1f) * size.width
            drawCircle(Color.White, radius = 7.dp.toPx(), center = androidx.compose.ui.geometry.Offset(x, size.height / 2f), style = Stroke(width = 2.dp.toPx()))
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("التشبع", modifier = Modifier.weight(1f), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("${(saturation * 100).toInt()}%", style = MaterialTheme.typography.labelSmall)
        }
        Slider(value = saturation, onValueChange = {
            saturation = it
            publish(nextSaturation = it)
        }, valueRange = 0f..1f)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("سطوع اللون", modifier = Modifier.weight(1f), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("${(value * 100).toInt()}%", style = MaterialTheme.typography.labelSmall)
        }
        Slider(value = value, onValueChange = {
            value = it
            publish(nextValue = it)
        }, valueRange = 0f..1f)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Canvas(Modifier.padding(end = 8.dp).height(22.dp).weight(1f).clip(RoundedCornerShape(6.dp)).background(selected)) {
                drawRect(selected)
            }
            Text("معاينة اللون المختار", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
