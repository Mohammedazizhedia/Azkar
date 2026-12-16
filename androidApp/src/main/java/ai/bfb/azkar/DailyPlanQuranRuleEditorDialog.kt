package ai.bfb.azkar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ai.bfb.azkar.domain.dailyplan.QuranPlanTargetKind

/**
 * First V2-native authoring step: a one-time Quran target for the selected open date.
 * The reference is range-checked here and resolved against the installed corpus before reader launch.
 */
@Composable
internal fun DailyPlanQuranRuleEditorDialog(
    onDismiss: () -> Unit,
    onSave: (title: String, kind: QuranPlanTargetKind, reference: String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var kind by remember { mutableStateOf(QuranPlanTargetKind.SURAH) }
    var reference by remember { mutableStateOf("") }
    val numericReference = reference.toIntOrNull()
    val range = when (kind) {
        QuranPlanTargetKind.SURAH -> 1..114
        QuranPlanTargetKind.JUZ -> 1..30
        QuranPlanTargetKind.HIZB -> 1..60
        QuranPlanTargetKind.PAGES -> 1..604
    }
    val valid = title.isNotBlank() && numericReference != null && numericReference in range

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        title = { Text("إضافة ورد قرآني", color = MaterialTheme.colorScheme.onSurface) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    "حدد نوع الورد وموضعه. سنراجع الموضع مع نسخة المصحف المثبتة قبل فتح القراءة.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("اسم الورد") },
                    placeholder = { Text("مثال: سورة الكهف") }
                )
                Text("نوع الهدف", style = MaterialTheme.typography.labelLarge)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        targetChip("سورة", QuranPlanTargetKind.SURAH, kind) { kind = it }
                        targetChip("جزء", QuranPlanTargetKind.JUZ, kind) { kind = it }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        targetChip("حزب", QuranPlanTargetKind.HIZB, kind) { kind = it }
                        targetChip("صفحات", QuranPlanTargetKind.PAGES, kind) { kind = it }
                    }
                }
                OutlinedTextField(
                    value = reference,
                    onValueChange = { value -> reference = value.filter(Char::isDigit).take(3) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = {
                        Text(
                            when (kind) {
                                QuranPlanTargetKind.SURAH -> "رقم السورة (1–114)"
                                QuranPlanTargetKind.JUZ -> "رقم الجزء (1–30)"
                                QuranPlanTargetKind.HIZB -> "رقم الحزب (1–60)"
                                QuranPlanTargetKind.PAGES -> "رقم الصفحة (1–604)"
                            }
                        )
                    },
                    isError = reference.isNotBlank() && !valid
                )
                Text(
                    "الجدولة الآن: مرة واحدة في التاريخ المحدد من الخطة.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (reference.isNotBlank() && !valid) {
                    Text(
                        "أدخل رقمًا داخل النطاق الصحيح.",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            TextButton(enabled = valid, onClick = {
                onSave(title.trim(), kind, requireNotNull(numericReference).toString())
            }) { Text("حفظ الورد") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إلغاء") } }
    )
}

@Composable
private fun targetChip(
    label: String,
    value: QuranPlanTargetKind,
    selected: QuranPlanTargetKind,
    onSelect: (QuranPlanTargetKind) -> Unit
) {
    FilterChip(
        selected = selected == value,
        onClick = { onSelect(value) },
        label = { Text(label) }
    )
}
