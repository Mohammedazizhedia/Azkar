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
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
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
import java.time.Instant
import java.time.ZoneOffset

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuranPlanEditorDialog(
    kind: QuranPlanKind,
    today: LocalDate,
    nowEpochMillis: Long,
    initialPlan: QuranStudyPlan? = null,
    onDismiss: () -> Unit,
    onSave: (QuranStudyPlan) -> Unit
) {
    var title by remember(kind, initialPlan?.id) { mutableStateOf(initialPlan?.title.orEmpty()) }
    var unit by remember(kind, initialPlan?.id) {
        mutableStateOf(initialPlan?.target?.unit ?: if (kind == QuranPlanKind.KHATMAH) QuranTargetUnit.PAGE else QuranTargetUnit.AYAH)
    }
    var start by remember(kind, initialPlan?.id) { mutableStateOf((initialPlan?.target?.start ?: 1).toString()) }
    var end by remember(kind, initialPlan?.id) { mutableStateOf((initialPlan?.target?.endInclusive ?: if (kind == QuranPlanKind.KHATMAH) 604 else 1).toString()) }
    var recurrence by remember(kind, initialPlan?.id) { mutableStateOf(initialPlan?.schedule?.recurrence ?: QuranRecurrence.DAILY) }
    var startDate by remember(kind, initialPlan?.id) { mutableStateOf((initialPlan?.schedule?.startDate ?: today).toString()) }
    var endDate by remember(kind, initialPlan?.id) { mutableStateOf(initialPlan?.schedule?.endDate?.toString().orEmpty()) }
    var startDatePickerOpen by remember(kind) { mutableStateOf(false) }
    var endDatePickerOpen by remember(kind) { mutableStateOf(false) }
    var timePickerOpen by remember(kind) { mutableStateOf(false) }
    val startDatePickerState = rememberDatePickerState(
        initialSelectedDateMillis = (initialPlan?.schedule?.startDate ?: today).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
    )
    val endDatePickerState = rememberDatePickerState(
        initialSelectedDateMillis = (initialPlan?.schedule?.endDate ?: today.plusDays(1)).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
    )
    val timePickerState = rememberTimePickerState(initialHour = initialPlan?.schedule?.preferredTime?.hour ?: 9, initialMinute = initialPlan?.schedule?.preferredTime?.minute ?: 0, is24Hour = false)
    var weekdays by remember(kind, initialPlan?.id) { mutableStateOf(initialPlan?.schedule?.weekdays?.ifEmpty { setOf(today.dayOfWeek.value) } ?: setOf(today.dayOfWeek.value)) }
    var monthDays by remember(kind, initialPlan?.id) { mutableStateOf(initialPlan?.schedule?.monthDays?.ifEmpty { setOf(today.dayOfMonth) } ?: setOf(today.dayOfMonth)) }
    var yearlyDates by remember(kind, initialPlan?.id) { mutableStateOf(initialPlan?.schedule?.yearlyDates?.ifEmpty { setOf("%02d-%02d".format(today.monthValue, today.dayOfMonth)) } ?: setOf("%02d-%02d".format(today.monthValue, today.dayOfMonth))) }
    var yearlyDatePickerOpen by remember(kind) { mutableStateOf(false) }
    val yearlyDatePickerState = rememberDatePickerState(initialSelectedDateMillis = today.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli())
    var reminderEnabled by remember(kind, initialPlan?.id) { mutableStateOf(initialPlan?.schedule?.reminderEnabled ?: false) }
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
        title = { Text(if (initialPlan != null) "تعديل الخطة" else when (kind) {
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
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedButton(onClick = { startDatePickerOpen = true }) {
                        Text("البداية • $startDate")
                    }
                    OutlinedButton(onClick = { endDatePickerOpen = true }) {
                        Text(if (endDate.isBlank()) "تاريخ النهاية" else "النهاية • $endDate")
                    }
                    if (endDate.isNotBlank()) {
                        TextButton(onClick = { endDate = ""; error = null }) { Text("مسح") }
                    }
                }
                if (recurrence == QuranRecurrence.MONTHLY) {
                    Text("أيام الشهر — اختر أكثر من يوم")
                    (1..31).toList().chunked(7).forEach { days ->
                        Row(horizontalArrangement = Arrangement.spacedBy(3.dp), verticalAlignment = Alignment.CenterVertically) {
                            days.forEach { day ->
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Checkbox(checked = day in monthDays, onCheckedChange = { checked ->
                                        monthDays = if (checked) monthDays + day else monthDays - day
                                        error = null
                                    })
                                    Text(day.toString())
                                }
                            }
                        }
                    }
                }
                if (recurrence == QuranRecurrence.YEARLY) {
                    Text("تواريخ سنوية — اختر أكثر من تاريخ")
                    OutlinedButton(onClick = { yearlyDatePickerOpen = true }) { Text("إضافة تاريخ") }
                    yearlyDates.sorted().forEach { value ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(value, modifier = Modifier.weight(1f))
                            TextButton(onClick = { yearlyDates = yearlyDates - value }) { Text("إزالة") }
                        }
                    }
                }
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
                    val timeHour = timePickerState.hour
                    val timePeriod = if (timeHour < 12) "ص" else "م"
                    val displayHour = (timeHour % 12).let { if (it == 0) 12 else it }
                    OutlinedButton(onClick = { timePickerOpen = true }) {
                        Text("اختيار الوقت • %02d:%02d %s".format(displayHour, timePickerState.minute, timePeriod))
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
                    val time = if (reminderEnabled) LocalTime.of(timePickerState.hour, timePickerState.minute) else null
                    val selectedDays = if (recurrence == QuranRecurrence.WEEKLY || recurrence == QuranRecurrence.CUSTOM_DAYS) weekdays else emptySet()
                    require(recurrence != QuranRecurrence.MONTHLY || monthDays.isNotEmpty()) { "اختر يومًا واحدًا على الأقل من الشهر." }
                    require(recurrence != QuranRecurrence.YEARLY || yearlyDates.isNotEmpty()) { "اختر تاريخًا سنويًا واحدًا على الأقل." }
                    require(selectedDays.isNotEmpty() || recurrence !in setOf(QuranRecurrence.WEEKLY, QuranRecurrence.CUSTOM_DAYS)) { "اختر يومًا واحدًا على الأقل." }
                    QuranStudyPlan(
                        id = initialPlan?.id ?: java.util.UUID.randomUUID().toString(),
                        title = title.trim(),
                        kind = kind,
                        target = QuranTargetRange(unit, first, last),
                        schedule = QuranScheduleRule(
                            recurrence = recurrence,
                            startDate = parsedStart,
                            endDate = parsedEnd,
                            weekdays = selectedDays,
                            preferredTime = time,
                            reminderEnabled = reminderEnabled,
                            monthDays = if (recurrence == QuranRecurrence.MONTHLY) monthDays else emptySet(),
                            yearlyDates = if (recurrence == QuranRecurrence.YEARLY) yearlyDates else emptySet()
                        ),
                        allocationMode = if (kind == QuranPlanKind.KHATMAH) QuranAllocationMode.SEQUENTIAL else QuranAllocationMode.FIXED_RANGE,
                        status = initialPlan?.status ?: QuranPlanStatus.ACTIVE,
                        createdAtEpochMillis = initialPlan?.createdAtEpochMillis ?: nowEpochMillis,
                        updatedAtEpochMillis = nowEpochMillis,
                        allowSharedReadingEvents = initialPlan?.allowSharedReadingEvents ?: false,
                        notes = initialPlan?.notes.orEmpty()
                    )
                }.onSuccess {
                    onSave(it)
                }.onFailure {
                    error = it.message ?: "راجع بيانات الخطة."
                }
            }) { Text(if (initialPlan != null) "حفظ التعديلات" else "حفظ الخطة") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إلغاء") } }
    )

    if (startDatePickerOpen) {
        DatePickerDialog(
            onDismissRequest = { startDatePickerOpen = false },
            confirmButton = {
                TextButton(onClick = {
                    startDatePickerState.selectedDateMillis?.let {
                        startDate = Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate().toString()
                        error = null
                    }
                    startDatePickerOpen = false
                }) { Text("اختيار") }
            },
            dismissButton = { TextButton(onClick = { startDatePickerOpen = false }) { Text("إلغاء") } }
        ) { DatePicker(state = startDatePickerState) }
    }
    if (yearlyDatePickerOpen) {
        DatePickerDialog(
            onDismissRequest = { yearlyDatePickerOpen = false },
            confirmButton = {
                TextButton(onClick = {
                    yearlyDatePickerState.selectedDateMillis?.let { millis ->
                        val date = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
                        yearlyDates = yearlyDates + "%02d-%02d".format(date.monthValue, date.dayOfMonth)
                        error = null
                    }
                    yearlyDatePickerOpen = false
                }) { Text("إضافة") }
            },
            dismissButton = { TextButton(onClick = { yearlyDatePickerOpen = false }) { Text("إلغاء") } }
        ) { DatePicker(state = yearlyDatePickerState) }
    }
    if (endDatePickerOpen) {
        DatePickerDialog(
            onDismissRequest = { endDatePickerOpen = false },
            confirmButton = {
                TextButton(onClick = {
                    endDatePickerState.selectedDateMillis?.let {
                        endDate = Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate().toString()
                        error = null
                    }
                    endDatePickerOpen = false
                }) { Text("اختيار") }
            },
            dismissButton = { TextButton(onClick = { endDatePickerOpen = false }) { Text("إلغاء") } }
        ) { DatePicker(state = endDatePickerState) }
    }
    if (timePickerOpen) {
        AlertDialog(
            onDismissRequest = { timePickerOpen = false },
            title = { Text("وقت التذكير") },
            text = { TimePicker(state = timePickerState) },
            confirmButton = { TextButton(onClick = { timePickerOpen = false }) { Text("تأكيد") } },
            dismissButton = { TextButton(onClick = { timePickerOpen = false }) { Text("إلغاء") } }
        )
    }
}
