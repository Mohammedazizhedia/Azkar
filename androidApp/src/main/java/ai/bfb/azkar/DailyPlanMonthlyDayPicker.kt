package ai.bfb.azkar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

/** Shared month-day selector used by Adhkar, Quran and Prayer schedule editors. */
@Composable
internal fun DailyPlanMonthlyDayPicker(
    selectedDays: Set<Int>,
    onSelectionChange: (Set<Int>) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text("أيام التكرار الشهري", style = MaterialTheme.typography.labelLarge)
        (1..31).chunked(5).forEach { week ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                week.forEach { day ->
                    FilterChip(
                        selected = day in selectedDays,
                        onClick = {
                            onSelectionChange(
                                if (day in selectedDays) selectedDays - day else selectedDays + day
                            )
                        },
                        modifier = Modifier.weight(1f),
                        label = {
                            Text(day.toString(), modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
                        }
                    )
                }
                repeat(5 - week.size) { Spacer(Modifier.weight(1f)) }
            }
        }
        Text(
            "اختر يومًا أو أكثر، مثل 13 و14 و15. اليوم غير الموجود في شهر معيّن لن يُنفّذ فيه تكرار.",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodySmall
        )
    }
}
