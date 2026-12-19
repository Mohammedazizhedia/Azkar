package ai.bfb.azkar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
internal fun DailyPlanV2TaskCompletionControl(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Checkbox(
        checked = checked,
        modifier = Modifier.semantics {
            contentDescription = if (checked) "إلغاء إتمام: $title" else "إتمام: $title"
        },
        onCheckedChange = onCheckedChange
    )
}

@Composable
internal fun DailyPlanV2UnitProgressControl(
    completed: Int,
    target: Int,
    label: String,
    labelColor: Color,
    accentColor: Color,
    onChange: (Int) -> Unit
) {
    val safeTarget = target.coerceAtLeast(0)
    val safeCompleted = completed.coerceIn(0, safeTarget)
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text("$label: $safeCompleted / $safeTarget", color = labelColor, fontSize = 9.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
            TextButton(
                enabled = safeCompleted > 0,
                onClick = { onChange(safeCompleted - 1) }
            ) { Text("−", fontSize = 14.sp, color = accentColor) }
            TextButton(
                enabled = safeCompleted < safeTarget,
                onClick = { onChange(safeCompleted + 1) }
            ) { Text("+", fontSize = 14.sp, color = accentColor) }
        }
    }
}
