package ai.bfb.azkar

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Compact, supplemental group progress summary.
 * The screen toolbar owns the group title/member count and focus-mode action;
 * this surface intentionally shows progress only to avoid duplicate information/actions.
 */
@Composable
internal fun AdhkarReaderScreen(
    itemCount: Int,
    completedItems: Int,
    completedRepetitions: Int,
    targetRepetitions: Int,
    accentColor: Color,
    surfaceColor: Color,
    textColor: Color,
    mutedColor: Color
) {
    val fraction = if (targetRepetitions > 0) {
        (completedRepetitions.toFloat() / targetRepetitions).coerceIn(0f, 1f)
    } else 0f
    Column(
        Modifier.fillMaxWidth()
            .background(surfaceColor, RoundedCornerShape(18.dp))
            .border(1.dp, accentColor.copy(alpha = .18f), RoundedCornerShape(18.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ReaderMetric(
                value = "$completedItems / $itemCount",
                label = "الأذكار المكتملة",
                accent = accentColor,
                text = textColor,
                muted = mutedColor,
                modifier = Modifier.weight(1f)
            )
            ReaderMetric(
                value = "\u200E$completedRepetitions / $targetRepetitions\u200E",
                label = "التسبيحات المنجزة",
                accent = accentColor,
                text = textColor,
                muted = mutedColor,
                modifier = Modifier.weight(1f)
            )
        }
        LinearProgressIndicator(
            progress = { fraction },
            modifier = Modifier.fillMaxWidth(),
            color = accentColor,
            trackColor = accentColor.copy(alpha = .14f)
        )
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
        modifier.background(accent.copy(alpha = .06f), RoundedCornerShape(11.dp))
            .padding(horizontal = 9.dp, vertical = 7.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(value, color = text, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1)
        Text(label, color = muted, fontSize = 10.sp, maxLines = 1)
    }
}


@Composable
internal fun AdhkarGroupHeaderActions(
    hiddenCount: Int,
    accentColor: Color,
    onRestore: () -> Unit,
    onReset: () -> Unit
) {
    Row(horizontalArrangement = Arrangement.spacedBy(1.dp)) {
        IconButton(onClick = onRestore, enabled = hiddenCount > 0, modifier = Modifier.padding(0.dp)) {
            Icon(
                Icons.Default.Visibility,
                contentDescription = if (hiddenCount > 0) "استعادة المخفي ($hiddenCount)" else "استعادة المخفي",
                tint = accentColor
            )
        }
        IconButton(onClick = onReset, modifier = Modifier.padding(0.dp)) {
            Icon(Icons.Default.Refresh, contentDescription = "تصفير العدادات", tint = accentColor)
        }
    }
}
