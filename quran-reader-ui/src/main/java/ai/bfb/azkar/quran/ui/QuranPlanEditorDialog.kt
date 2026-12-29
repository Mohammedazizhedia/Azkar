package ai.bfb.azkar.quran.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.unit.dp
import ai.bfb.azkar.domain.quran.QuranAllocationMode
import ai.bfb.azkar.domain.quran.QuranPlanKind
import ai.bfb.azkar.domain.quran.QuranPlanStatus
import ai.bfb.azkar.domain.quran.QuranRecurrence
import ai.bfb.azkar.domain.quran.QuranScheduleRule
import ai.bfb.azkar.domain.quran.QuranStudyPlan
import ai.bfb.azkar.domain.quran.QuranTargetRange
import ai.bfb.azkar.domain.quran.QuranTargetUnit
import java.time.LocalDate
import java.time.LocalTime

@Composable
fun QuranPlanEditorDialog(
    kind: QuranPlanKind,
    today: LocalDate,
    nowEpochMillis: Long,
    onDismiss: () -> Unit,
    onSave: (QuranStudyPlan) -> Unit
) {
    var title by remember(kind) { mutableStateOf("") }
    var unit by remember(kind) {
        mutableStateOf(if (kind == QuranPlanKind.KHATMAH) QuranTargetUnit.PAGE else QuranTargetUnit.AYAH)
    }
    var start by remember(kind) { mutableStateOf("1") }
    var end by remember(kind) { mutableStateOf(if (kind == QuranPlanKind.KHATMAH) "604" else "1") }
    var recurrence by remember(kind) { mutableStateOf(QuranRecurrence.DAILY) }
    var startDate by remember(kind) { mutableStateOf(today.toString()) }
    var endDate by remember(kind) { mutableStateOf("") }
    var hourText by remember(kind) { mutableStateOf("09") }
    var minuteText by remember(kind) { mutableStateOf("00") }
    var period by remember(kind) { mutableStateOf("AM") }
    var weekdays by remember(kind) { mutableStateOf(setOf(today.dayOfWeek.value)) }
    var reminderEnabled by remember(kind) { mutableStateOf(false) }
    var unitMenu by remember { mutableStateOf(false) }
    var recurrenceMenu by remember { mutableStateOf(false) }
    var error by remember(kind) { mutableStateOf<String?>(null) }

    val unitLabel = when (unit) {
        QuranTargetUnit.AYAH -> "آيات"
        QuranTargetUnit.PAGE -> "صفحات"
        QuranTargetUnit.SURAH -> "سور"
        QuranTargetUnit.JUZ -> "أجزاء"
        QuranTargetUnit.HIZB -> "أحزاب"
    }
    val recurrenceLabel = when (recurrence) {
        QuranRecurrence.ONCE -> "مرة واحدة"
        QuranRecurrence.DAILY -> "يومي"
        QuranRecurrence.WEEKLY -> "أسبوعي"
        QuranRecurrence.MONTHLY -> "شهري"
        QuranRecurrence.YEARLY -> "سنوي"
        QuranRecurrence.CUSTOM_DAYS -> "أيام مخصصة"
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(when (kind) {
            QuranPlanKind.WIRD -> "إنشاء ورد قرآني"
            QuranPlanKind.KHATMAH -> "إنشاء ختمة"
            QuranPlanKind.HIFZ -> "خطة حفظ جديد"
            QuranPlanKind.MURAJAAH -> "خطة مراجعة"
        }) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(title, { title = it; error = null }, label = { Text("اسم الخطة") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedButton(onClick = { unitMenu = true }) { Text(unitLabel) }
                    DropdownMenu(expanded = unitMenu, onDismissRequest = { unitMenu = false }) {
                        QuranTargetUnit.entries.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(when (option) {
                                    QuranTargetUnit.AYAH -> "آيات"
                                    QuranTargetUnit.PAGE -> "صفحات"
                                    QuranTargetUnit.SURAH -> "سور"
                                    QuranTargetUnit.JUZ -> "أجزاء"
                                    QuranTargetUnit.HIZB -> "أحزاب"
                                }) },
                                onClick = {
                                    unit = option
                                    if (kind == QuranPlanKind.KHATMAH && option == QuranTargetUnit.PAGE) end = "604"
                                    unitMenu = false
                                }
                            )
                        }
                    }
                    OutlinedTextField(start, { start = it; error = null }, label = { Text("من") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(end, { end = it; error = null }, label = { Text("إلى") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedButton(onClick = { recurrenceMenu = true }) { Text(recurrenceLabel) }
                    DropdownMenu(expanded = recurrenceMenu, onDismissRequest = { recurrenceMenu = false }) {
                        listOf(
                            QuranRecurrence.ONCE, QuranRecurrence.DAILY, QuranRecurrence.WEEKLY,
                            QuranRecurrence.MONTHLY, QuranRecurrence.YEARLY, QuranRecurrence.CUSTOM_DAYS
                        ).forEach { option ->
                            DropdownMenuItem(
                                text = { Text(when (option) {
                                    QuranRecurrence.ONCE -> "مرة واحدة"
                                    QuranRecurrence.DAILY -> "يومي"
                                    QuranRecurrence.WEEKLY -> "أسبوعي"
                                    QuranRecurrence.MONTHLY -> "شهري"
                                    QuranRecurrence.YEARLY -> "سنوي"
                                    QuranRecurrence.CUSTOM_DAYS -> "أيام مخصصة"
                                }) },
                                onClick = { recurrence = option; recurrenceMenu = false }
                            )
                        }
                    }
                }
                OutlinedTextField(startDate, { startDate = it; error = null },
                    label = { Text("تاريخ البداية (YYYY-MM-DD)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(endDate, { endDate = it; error = null },
                    label = { Text("تاريخ النهاية (اختياري)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                if (recurrence == QuranRecurrence.WEEKLY || recurrence == QuranRecurrence.CUSTOM_DAYS) {
                    Text("أيام التكرار")
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        listOf(1 to "الإثنين", 2 to "الثلاثاء", 3 to "الأربعاء", 4 to "الخميس", 5 to "الجمعة", 6 to "السبت", 7 to "الأحد").forEach { (day, label) ->
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Checkbox(checked = day in weekdays, onCheckedChange = { checked ->
                                    weekdays = if (checked) weekdays + day else weekdays - day
                                    error = null
                                })
                                Text(label.take(1))
                            }
                        }
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = reminderEnabled, onCheckedChange = { reminderEnabled = it })
                    Text("تفعيل التذكير")
                }
                if (reminderEnabled) {
                    Text("وقت التذكير")
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(hourText, { hourText = it.filter(Char::isDigit).take(2); error = null }, label = { Text("الساعة") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(minuteText, { minuteText = it.filter(Char::isDigit).take(2); error = null }, label = { Text("الدقيقة") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedButton(onClick = { period = if (period == "AM") "PM" else "AM" }) { Text(if (period == "AM") "ص" else "م") }
                    }
                }
                error?.let { Text(it, color = androidx.compose.material3.MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = {
            Button(onClick = {
                runCatching {
                    require(title.isNotBlank()) { "اكتب اسم الخطة." }
                    val first = start.trim().toInt()
                    val last = end.trim().toInt()
                    val parsedStart = LocalDate.parse(startDate.trim())
                    val parsedEnd = endDate.trim().takeIf(String::isNotBlank)?.let { LocalDate.parse(it) }
                    val time = if (reminderEnabled) {
                        val hour12 = hourText.toInt()
                        val minute = minuteText.toInt()
                        require(hour12 in 1..12 && minute in 0..59) { "وقت التذكير غير صحيح." }
                        LocalTime.of((hour12 % 12) + if (period == "PM") 12 else 0, minute)
                    } else null
                    val selectedDays = if (recurrence == QuranRecurrence.WEEKLY || recurrence == QuranRecurrence.CUSTOM_DAYS) weekdays else emptySet()
                    require(selectedDays.isNotEmpty() || recurrence !in setOf(QuranRecurrence.WEEKLY, QuranRecurrence.CUSTOM_DAYS)) { "اختر يومًا واحدًا على الأقل." }
                    QuranStudyPlan(
                        title = title.trim(),
                        kind = kind,
                        target = QuranTargetRange(unit, first, last),
                        schedule = QuranScheduleRule(
                            recurrence = recurrence,
                            startDate = parsedStart,
                            endDate = parsedEnd,
                            weekdays = selectedDays,
                            preferredTime = time,
                            reminderEnabled = reminderEnabled
                        ),
                        allocationMode = if (kind == QuranPlanKind.KHATMAH) QuranAllocationMode.SEQUENTIAL else QuranAllocationMode.FIXED_RANGE,
                        status = QuranPlanStatus.ACTIVE,
                        createdAtEpochMillis = nowEpochMillis
                    )
                }.onSuccess {
                    onSave(it)
                }.onFailure {
                    error = it.message ?: "راجع بيانات الخطة."
                }
            }) { Text("حفظ الخطة") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إلغاء") } }
    )
}
