package ai.bfb.azkar

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
internal fun AdhkarReaderScreen(
    title: String,
    subtitle: String,
    itemCount: Int,
    completedItems: Int,
    completedRepetitions: Int,
    targetRepetitions: Int,
    accentColor: Color,
    surfaceColor: Color,
    textColor: Color,
    mutedColor: Color,
    focusMode: Boolean,
    onToggleFocusMode: () -> Unit
) {
    val fraction = if (targetRepetitions > 0) (completedRepetitions.toFloat() / targetRepetitions).coerceIn(0f, 1f) else 0f
    Column(
        Modifier.fillMaxWidth()
            .background(
                Brush.verticalGradient(listOf(surfaceColor, surfaceColor.copy(alpha = .98f), surfaceColor.copy(alpha = .94f))),
                RoundedCornerShape(22.dp)
            )
            .border(1.dp, accentColor.copy(alpha = .20f), RoundedCornerShape(22.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(9.dp)
    ) {
        Text(title, color = textColor, fontSize = 19.sp, fontWeight = FontWeight.Bold)
        Text(subtitle, color = mutedColor, fontSize = 11.sp)
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            if (maxWidth < 390.dp) {
                Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ReaderMetric(value = "$itemCount", label = "ذكر", accent = accentColor, text = textColor, muted = mutedColor, modifier = Modifier.weight(1f))
                        ReaderMetric(value = "$completedItems", label = "مكتمل", accent = accentColor, text = textColor, muted = mutedColor, modifier = Modifier.weight(1f))
                    }
                    ReaderMetric(
                        value = "$completedRepetitions / $targetRepetitions",
                        label = "التقدم",
                        accent = accentColor,
                        text = textColor,
                        muted = mutedColor,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            } else {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ReaderMetric(value = "$itemCount", label = "ذكر", accent = accentColor, text = textColor, muted = mutedColor, modifier = Modifier.weight(1f))
                    ReaderMetric(value = "$completedItems", label = "مكتمل", accent = accentColor, text = textColor, muted = mutedColor, modifier = Modifier.weight(1f))
                    ReaderMetric(value = "$completedRepetitions / $targetRepetitions", label = "التقدم", accent = accentColor, text = textColor, muted = mutedColor, modifier = Modifier.weight(1f))
                }
            }
        }
        LinearProgressIndicator(
            progress = { fraction },
            modifier = Modifier.fillMaxWidth(),
            color = accentColor,
            trackColor = accentColor.copy(alpha = .16f)
        )
        Button(
            onClick = onToggleFocusMode,
            colors = ButtonDefaults.buttonColors(
                containerColor = accentColor.copy(alpha = .14f),
                contentColor = textColor
            ),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(13.dp)
        ) {
            Text(if (focusMode) "إنهاء وضع التركيز" else "بدء القراءة المركزة", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun ReaderMetric(
    value: String,
    label: String,
    accent: Color,
    text: Color,
    muted: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier.background(accent.copy(alpha = .07f), RoundedCornerShape(13.dp)).padding(horizontal = 8.dp, vertical = 9.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Text(value, color = text, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1)
        Text(label, color = muted, fontSize = 10.sp)
    }
}

