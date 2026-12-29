package ai.bfb.azkar.quran.ui

import ai.bfb.azkar.domain.quran.QuranAllocationMode
import ai.bfb.azkar.domain.quran.QuranPlanKind
import ai.bfb.azkar.domain.quran.QuranRecurrence
import ai.bfb.azkar.domain.quran.QuranScheduleRule
import ai.bfb.azkar.domain.quran.QuranStudyPlan
import ai.bfb.azkar.domain.quran.QuranTargetRange
import ai.bfb.azkar.domain.quran.QuranTargetUnit
import java.time.LocalDate
import java.time.LocalTime
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun QuranStudyPlanEditor(
    kind: QuranPlanKind,
    nowEpochMillis: Long,
    onSave: (QuranStudyPlan) -> Unit,
    onDismiss: () -> Unit
) {
    var title by remember { mutableStateOf(if (kind == QuranPlanKind.KHATMAH) "ختمة جديدة" else "ورد جديد") }
    var unit by remember { mutableStateOf(if (kind == QuranPlanKind.KHATMAH) QuranTargetUnit.PAGE else QuranTargetUnit.PAGE) }
    var start by remember { mutableStateOf("1") }
    var end by remember { mutableStateOf(if (kind == QuranPlanKind.KHATMAH) "604" else "1") }
    var recurrence by remember { mutableStateOf(QuranRecurrence.DAILY) }
    var startDate by remember { mutableStateOf(LocalDate.now().toString()) }
    var endDate by remember { mutableStateOf("") }
    var time by remember { mutableStateOf("07:00") }
    var weekdays by remember { mutableStateOf(setOf(1, 3, 5)) }
    var reminderEnabled by remember { mutableStateOf(false) }
    var expandedUnit by remember { mutableStateOf(false) }
    var expandedRecurrence by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (kind == QuranPlanKind.KHATMAH) "إنشاء ختمة" else "إنشاء ورد") },
        text = {
            Column(
                Modifier.fillMaxWidth().heightIn(max = 520.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("اسم الخطة") }, singleLine = true)
                Text("نوع الهدف", fontSize = 12.sp)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = { expandedUnit = true }) { Text(unit.arabicLabel()) }
                    DropdownMenu(expanded = expandedUnit, onDismissRequest = { expandedUnit = false }) {
                        QuranTargetUnit.entries.forEach { value ->
                            DropdownMenuItem(text = { Text(value.arabicLabel()) }, onClick = { unit = value; expandedUnit = false })
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = start, onValueChange = { start = it.filter(Char::isDigit) }, label = { Text("من") }, modifier = Modifier.weight(1f), singleLine = true)
                    OutlinedTextField(value = end, onValueChange = { end = it.filter(Char::isDigit) }, label = { Text("إلى") }, modifier = Modifier.weight(1f), singleLine = true)
                }
                Text("التكرار", fontSize = 12.sp)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = { expandedRecurrence = true }) { Text(recurrence.arabicLabel()) }
                    DropdownMenu(expanded = expandedRecurrence, onDismissRequest = { expandedRecurrence = false }) {
                        QuranRecurrence.entries.forEach { value ->
                            DropdownMenuItem(text = { Text(value.arabicLabel()) }, onClick = { recurrence = value; expandedRecurrence = false })
                        }
                    }
                }
                OutlinedTextField(value = startDate, onValueChange = { startDate = it }, label = { Text("تاريخ البداية YYYY-MM-DD") }, singleLine = true)
                OutlinedTextField(value = endDate, onValueChange = { endDate = it }, label = { Text("تاريخ النهاية (اختياري)") }, singleLine = true)
                if (recurrence == QuranRecurrence.WEEKLY || recurrence == QuranRecurrence.CUSTOM_DAYS) {
                    Text("أيام التكرار", fontSize = 12.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        listOf(1 to "ن", 2 to "ث", 3 to "ر", 4 to "خ", 5 to "ج", 6 to "س", 7 to "ح").forEach { (day, label) ->
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Checkbox(checked = day in weekdays, onCheckedChange = { checked ->
                                    weekdays = if (checked) weekdays + day else weekdays - day
                                })
                                Text(label, fontSize = 10.sp)
                            }
                        }
                    }
                }
                OutlinedTextField(value = time, onValueChange = { time = it }, label = { Text("وقت التذكير HH:MM") }, singleLine = true)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = reminderEnabled, onCheckedChange = { reminderEnabled = it })
                    Text("تفعيل التذكير", fontSize = 12.sp)
                }
                error?.let { Text(it, color = Color(0xFFB3261E), fontSize = 11.sp) }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                runCatching {
                    require(title.isNotBlank()) { "اكتب اسم الخطة." }
                    val first = start.toInt()
                    val last = end.toInt()
                    val target = QuranTargetRange(unit, first, last)
                    val begins = LocalDate.parse(startDate)
                    val ends = endDate.takeIf { it.isNotBlank() }?.let(LocalDate::parse)
                    val preferredTime = if (reminderEnabled) LocalTime.parse(time) else null
                    QuranStudyPlan(
                        title = title.trim(),
                        kind = kind,
                        target = target,
                        schedule = QuranScheduleRule(
                            recurrence = recurrence,
                            startDate = begins,
                            endDate = ends,
                            weekdays = weekdays,
                            preferredTime = preferredTime,
                            reminderEnabled = reminderEnabled
                        ),
                        allocationMode = if (kind == QuranPlanKind.KHATMAH) QuranAllocationMode.SEQUENTIAL else QuranAllocationMode.FIXED_RANGE,
                        createdAtEpochMillis = nowEpochMillis
                    )
                }.onSuccess(onSave).onFailure { error = it.message ?: "راجع بيانات الخطة." }
            }) { Text("حفظ") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إلغاء") } }
    )
}

private fun QuranTargetUnit.arabicLabel(): String = when (this) {
    QuranTargetUnit.AYAH -> "الآيات"
    QuranTargetUnit.PAGE -> "الصفحات"
    QuranTargetUnit.SURAH -> "السور"
    QuranTargetUnit.JUZ -> "الأجزاء"
    QuranTargetUnit.HIZB -> "الأحزاب"
}

private fun QuranRecurrence.arabicLabel(): String = when (this) {
    QuranRecurrence.ONCE -> "مرة واحدة"
    QuranRecurrence.DAILY -> "يومي"
    QuranRecurrence.WEEKLY -> "أسبوعي"
    QuranRecurrence.MONTHLY -> "شهري"
    QuranRecurrence.YEARLY -> "سنوي"
    QuranRecurrence.CUSTOM_DAYS -> "أيام محددة"
}
