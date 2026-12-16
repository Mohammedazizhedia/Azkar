package ai.bfb.azkar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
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
import ai.bfb.azkar.domain.dailyplan.PlanRecurrence
import ai.bfb.azkar.domain.dailyplan.QuranPlanTargetKind
import java.time.DayOfWeek
import java.time.LocalDate

private enum class QuranScheduleKind { DAILY, WEEKLY, MONTHLY, YEARLY }

@Composable
internal fun DailyPlanQuranRuleEditorDialog(
    activeDate: LocalDate,
    onDismiss: () -> Unit,
    onSave: (title: String, kind: QuranPlanTargetKind, reference: String, recurrence: PlanRecurrence?) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var kind by remember { mutableStateOf(QuranPlanTargetKind.SURAH) }
    var reference by remember { mutableStateOf("") }
    var routine by remember { mutableStateOf(false) }
    var scheduleKind by remember { mutableStateOf(QuranScheduleKind.WEEKLY) }
    var weekdays by remember { mutableStateOf(setOf(DayOfWeek.FRIDAY)) }
    var monthDays by remember { mutableStateOf(activeDate.dayOfMonth.toString()) }

    val numericReference = reference.toIntOrNull()
    val range = when (kind) {
        QuranPlanTargetKind.SURAH -> 1..114
        QuranPlanTargetKind.JUZ -> 1..30
        QuranPlanTargetKind.HIZB -> 1..60
        QuranPlanTargetKind.PAGES -> 1..604
    }
    val validTarget = title.isNotBlank() && numericReference != null && numericReference in range
    val monthTokens = monthDays.split(',', '،', ' ')
    val parsedMonthDays = monthTokens.mapNotNull { it.trim().toIntOrNull() }.toSet()
    val validSchedule = !routine || when (scheduleKind) {
        QuranScheduleKind.DAILY, QuranScheduleKind.WEEKLY, QuranScheduleKind.YEARLY -> true
        QuranScheduleKind.MONTHLY -> parsedMonthDays.isNotEmpty() &&
            parsedMonthDays.all { it in 1..31 } &&
            monthTokens.all { it.isBlank() || it.trim().toIntOrNull() != null }
    }
    val valid = validTarget && validSchedule
    val recurrence = if (!routine) null else when (scheduleKind) {
        QuranScheduleKind.DAILY -> PlanRecurrence.Daily
        QuranScheduleKind.WEEKLY -> if (weekdays.isNotEmpty()) PlanRecurrence.Weekly(activeDate, weekdays) else null
        QuranScheduleKind.MONTHLY -> if (validSchedule) PlanRecurrence.MonthlyDays(activeDate, parsedMonthDays) else null
        QuranScheduleKind.YEARLY -> PlanRecurrence.Yearly(activeDate, activeDate.monthValue, activeDate.dayOfMonth)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        title = { Text("إضافة ورد قرآني", color = MaterialTheme.colorScheme.onSurface) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("حدد الهدف وطريقة إضافته. سيُراجع موضع المصحف المثبت قبل فتح القراءة.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                OutlinedTextField(value = title, onValueChange = { title = it }, modifier = Modifier.fillMaxWidth(), singleLine = true, label = { Text("اسم الورد") }, placeholder = { Text("مثال: سورة الكهف") })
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
                    onValueChange = { reference = it.filter(Char::isDigit).take(3) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text(when (kind) {
                        QuranPlanTargetKind.SURAH -> "رقم السورة (1–114)"
                        QuranPlanTargetKind.JUZ -> "رقم الجزء (1–30)"
                        QuranPlanTargetKind.HIZB -> "رقم الحزب (1–60)"
                        QuranPlanTargetKind.PAGES -> "رقم الصفحة (1–604)"
                    }) },
                    isError = reference.isNotBlank() && (numericReference == null || numericReference !in range)
                )
                Text("طريقة الإضافة", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(selected = !routine, onClick = { routine = false }, label = { Text("غير روتيني") })
                    FilterChip(selected = routine, onClick = { routine = true }, label = { Text("روتيني") })
                }
                if (routine) {
                    Text("التكرار", style = MaterialTheme.typography.labelLarge)
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            scheduleChip("يومي", QuranScheduleKind.DAILY, scheduleKind) { scheduleKind = it }
                            scheduleChip("أسبوعي", QuranScheduleKind.WEEKLY, scheduleKind) { scheduleKind = it }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            scheduleChip("شهري", QuranScheduleKind.MONTHLY, scheduleKind) { scheduleKind = it }
                            scheduleChip("سنوي", QuranScheduleKind.YEARLY, scheduleKind) { scheduleKind = it }
                        }
                    }
                    when (scheduleKind) {
                        QuranScheduleKind.WEEKLY -> {
                            Text("الأيام المختارة تتكرر كل أسبوع", style = MaterialTheme.typography.bodySmall)
                            listOf(
                                listOf(DayOfWeek.SATURDAY, DayOfWeek.SUNDAY, DayOfWeek.MONDAY, DayOfWeek.TUESDAY),
                                listOf(DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY, DayOfWeek.FRIDAY)
                            ).forEach { days ->
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    days.forEach { day ->
                                        FilterChip(selected = day in weekdays, onClick = {
                                            weekdays = if (day in weekdays) weekdays - day else weekdays + day
                                        }, label = { Text(dayLabel(day)) })
                                    }
                                }
                            }
                            if (weekdays.isEmpty()) Text("اختر يومًا واحدًا على الأقل.", color = MaterialTheme.colorScheme.error)
                        }
                        QuranScheduleKind.MONTHLY -> OutlinedTextField(
                            value = monthDays,
                            onValueChange = { monthDays = it.filter { c -> c.isDigit() || c == ',' || c == '،' || c.isWhitespace() }.take(40) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            label = { Text("أيام الشهر (مثال: 1، 15، 30)") },
                            isError = monthDays.isNotBlank() && !validSchedule
                        )
                        QuranScheduleKind.DAILY -> Text("يتكرر كل يوم من تاريخ البداية.", style = MaterialTheme.typography.bodySmall)
                        QuranScheduleKind.YEARLY -> Text("يتكرر سنويًا في " + activeDate.dayOfMonth + "/" + activeDate.monthValue + ".", style = MaterialTheme.typography.bodySmall)
                    }
                    Text("تاريخ البداية: $activeDate. الأيام غير الموجودة في الشهر يتم تخطيها دون نقلها.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    Text("يُضاف لهذا التاريخ فقط، دون تكرار تلقائي.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (reference.isNotBlank() && !validTarget) Text("أدخل رقمًا داخل النطاق الصحيح.", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = {
            TextButton(enabled = valid && (!routine || recurrence != null), onClick = {
                onSave(title.trim(), kind, requireNotNull(numericReference).toString(), recurrence)
            }) { Text("حفظ الورد") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إلغاء") } }
    )
}

@Composable
private fun targetChip(label: String, value: QuranPlanTargetKind, selected: QuranPlanTargetKind, onSelect: (QuranPlanTargetKind) -> Unit) {
    FilterChip(selected = selected == value, onClick = { onSelect(value) }, label = { Text(label) })
}

@Composable
private fun scheduleChip(label: String, value: QuranScheduleKind, selected: QuranScheduleKind, onSelect: (QuranScheduleKind) -> Unit) {
    FilterChip(selected = selected == value, onClick = { onSelect(value) }, label = { Text(label) })
}

private fun dayLabel(day: DayOfWeek): String = when (day) {
    DayOfWeek.SATURDAY -> "سبت"
    DayOfWeek.SUNDAY -> "أحد"
    DayOfWeek.MONDAY -> "إثنين"
    DayOfWeek.TUESDAY -> "ثلاثاء"
    DayOfWeek.WEDNESDAY -> "أربعاء"
    DayOfWeek.THURSDAY -> "خميس"
    DayOfWeek.FRIDAY -> "جمعة"
}
