package ai.bfb.azkar

import ai.bfb.azkar.domain.dailyplan.PlanRecurrence
import ai.bfb.azkar.domain.prayer.FardPrayer
import ai.bfb.azkar.domain.prayer.PrayerPlanGoal
import ai.bfb.azkar.domain.prayer.PrayerPlanGoalType
import ai.bfb.azkar.domain.prayer.PrayerPlanQuranPassage
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.width
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime

private enum class PrayerGoalScheduleKind { DAILY, WEEKLY, MONTHLY, YEARLY }

@Composable
internal fun PrayerPlanGoalEditorDialog(
    activeDate: LocalDate,
    palette: Palette,
    surahNames: Map<Int, String>,
    ayahCounts: Map<Int, Int>,
    initialRoutine: Boolean = false,
    onDismiss: () -> Unit,
    onSave: (title: String, goal: PrayerPlanGoal, recurrence: PlanRecurrence?, activeUntil: LocalDate?) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var goalType by remember { mutableStateOf(PrayerPlanGoalType.NAFL) }
    var associatedPrayer by remember { mutableStateOf<FardPrayer?>(null) }
    var prayerMenuExpanded by remember { mutableStateOf(false) }
    var rakaatText by remember { mutableStateOf("2") }
    var includeQuran by remember { mutableStateOf(false) }
    var surahNumber by remember { mutableStateOf("18") }
    var surahMenuExpanded by remember { mutableStateOf(false) }
    var startAyahText by remember { mutableStateOf("") }
    var endAyahText by remember { mutableStateOf("") }
    var executionTimeText by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var routine by remember(initialRoutine) { mutableStateOf(initialRoutine) }
    var scheduleKind by remember { mutableStateOf(PrayerGoalScheduleKind.WEEKLY) }
    var weekdays by remember { mutableStateOf(setOf(DayOfWeek.FRIDAY)) }
    var monthDays by remember { mutableStateOf(activeDate.dayOfMonth.toString()) }
    var yearlyDate by remember { mutableStateOf(activeDate) }
    var activeUntilText by remember { mutableStateOf("") }
    val context = androidx.compose.ui.platform.LocalContext.current

    val rakaat = rakaatText.toIntOrNull()
    val surah = surahNumber.toIntOrNull()
    val startAyah = startAyahText.toIntOrNull()
    val endAyah = endAyahText.toIntOrNull()
    val passageMaxAyah = surah?.let(ayahCounts::get)
    val passageValid = !includeQuran || (
        surah != null && surah in 1..114 &&
            ((startAyahText.isBlank() && endAyahText.isBlank()) ||
                (startAyah != null && endAyah != null && startAyah >= 1 &&
                    endAyah >= startAyah && endAyah <= 286 &&
                    (passageMaxAyah == null || endAyah <= passageMaxAyah)))
        )
    val time = if (executionTimeText.isBlank()) null else runCatching { LocalTime.parse(executionTimeText) }.getOrNull()
    val timeValid = executionTimeText.isBlank() || time != null
    val executionTimeDisplay = time?.format(java.time.format.DateTimeFormatter.ofPattern("hh:mm a", java.util.Locale.US)).orEmpty()
    val activeUntil = if (!routine || activeUntilText.isBlank()) null else runCatching { LocalDate.parse(activeUntilText) }.getOrNull()
    val activeUntilValid = !routine || activeUntilText.isBlank() || (activeUntil != null && activeUntil >= activeDate)
    val monthTokens = monthDays.split(',', '،', ' ')
    val parsedMonthDays = monthTokens.mapNotNull { it.trim().toIntOrNull() }.toSet()
    val scheduleValid = !routine || when (scheduleKind) {
        PrayerGoalScheduleKind.DAILY, PrayerGoalScheduleKind.WEEKLY, PrayerGoalScheduleKind.YEARLY -> true
        PrayerGoalScheduleKind.MONTHLY -> parsedMonthDays.isNotEmpty() &&
            parsedMonthDays.all { it in 1..31 } &&
            monthTokens.all { it.isBlank() || it.trim().toIntOrNull() != null }
    }
    val recurrence = if (!routine) null else when (scheduleKind) {
        PrayerGoalScheduleKind.DAILY -> PlanRecurrence.Daily
        PrayerGoalScheduleKind.WEEKLY -> if (weekdays.isNotEmpty()) PlanRecurrence.Weekly(activeDate, weekdays) else null
        PrayerGoalScheduleKind.MONTHLY -> if (scheduleValid) PlanRecurrence.MonthlyDays(activeDate, parsedMonthDays) else null
        PrayerGoalScheduleKind.YEARLY -> PlanRecurrence.Yearly(activeDate, yearlyDate.monthValue, yearlyDate.dayOfMonth)
    }
    val valid = title.isNotBlank() && rakaat != null && rakaat in 1..200 && passageValid && timeValid &&
        activeUntilValid && scheduleValid && (!routine || recurrence != null)

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        containerColor = palette.surface,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("إضافة هدف صلاة", color = palette.text, fontSize = 18.sp)
                Text("هدف خاص بك — مرة واحدة أو ضمن جدول متكرر", color = palette.muted, fontSize = 10.sp)
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().heightIn(max = 560.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("اسم الهدف") },
                    placeholder = { Text("مثال: ركعتا قيام وقراءة من الكهف") }
                )
                Text("نوع العبادة", color = palette.accent, fontSize = 12.sp)
                listOf(
                    PrayerPlanGoalType.NAFL,
                    PrayerPlanGoalType.QIYAM,
                    PrayerPlanGoalType.WITR,
                    PrayerPlanGoalType.CUSTOM
                ).chunked(2).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        row.forEach { type ->
                            FilterChip(
                                selected = goalType == type,
                                onClick = { goalType = type },
                                label = { Text(goalTypeLabel(type)) }
                            )
                        }
                    }
                }
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = associatedPrayer?.arabicLabel ?: "بدون ربط بصلاة محددة",
                        onValueChange = {},
                        modifier = Modifier.fillMaxWidth(),
                        readOnly = true,
                        singleLine = true,
                        label = { Text("الصلاة المرتبطة (اختياري)") },
                        trailingIcon = {
                            TextButton(onClick = { prayerMenuExpanded = true }) { Text("اختيار") }
                        }
                    )
                    DropdownMenu(expanded = prayerMenuExpanded, onDismissRequest = { prayerMenuExpanded = false }) {
                        DropdownMenuItem(
                            text = { Text("بدون ربط") },
                            onClick = { associatedPrayer = null; prayerMenuExpanded = false }
                        )
                        FardPrayer.entries.forEach { prayer ->
                            DropdownMenuItem(
                                text = { Text(prayer.arabicLabel) },
                                onClick = { associatedPrayer = prayer; prayerMenuExpanded = false }
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = rakaatText,
                    onValueChange = { rakaatText = it.filter(Char::isDigit).take(3) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("عدد الركعات (1–200)") },
                    isError = rakaatText.isNotBlank() && (rakaat == null || rakaat !in 1..200)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(
                        selected = includeQuran,
                        onClick = { includeQuran = !includeQuran },
                        label = { Text(if (includeQuran) "إرفاق موضع قرآني ✓" else "إرفاق موضع قرآني") }
                    )
                }
                if (includeQuran) {
                    if (surahNames.keys == (1..114).toSet()) {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(
                                value = surah?.let { surahNames[it] } ?: "",
                                onValueChange = {},
                                modifier = Modifier.fillMaxWidth(),
                                readOnly = true,
                                singleLine = true,
                                label = { Text("السورة من فهرس المصحف المثبت") },
                                trailingIcon = {
                                    TextButton(onClick = { surahMenuExpanded = true }) { Text("اختيار") }
                                }
                            )
                            DropdownMenu(
                                expanded = surahMenuExpanded,
                                onDismissRequest = { surahMenuExpanded = false },
                                modifier = Modifier.heightIn(max = 320.dp).verticalScroll(rememberScrollState())
                            ) {
                                (1..114).forEach { number ->
                                    DropdownMenuItem(
                                        text = { Text("$number. ${surahNames.getValue(number)}") },
                                        onClick = { surahNumber = number.toString(); surahMenuExpanded = false }
                                    )
                                }
                            }
                        }
                    } else {
                        OutlinedTextField(
                            value = surahNumber,
                            onValueChange = { surahNumber = it.filter(Char::isDigit).take(3) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            label = { Text("رقم السورة (1–114) — يلزم تثبيت المصحف قبل القراءة") },
                            isError = surah != null && surah !in 1..114
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = startAyahText,
                            onValueChange = { startAyahText = it.filter(Char::isDigit).take(3) },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            label = { Text("من آية (اختياري)") }
                        )
                        OutlinedTextField(
                            value = endAyahText,
                            onValueChange = { endAyahText = it.filter(Char::isDigit).take(3) },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            label = { Text("إلى آية") }
                        )
                    }
                    if (!passageValid) {
                        Text("راجع رقم السورة ونطاق الآيات؛ يجب تحديد البداية والنهاية معًا.", color = androidx.compose.material3.MaterialTheme.colorScheme.error, fontSize = 10.sp)
                    }
                    Text(if (passageMaxAyah != null) "عدد آيات السورة تم التحقق منه من حزمة المصحف المثبتة." else "سيُتحقق من عدد آيات السورة من حزمة المصحف المثبتة قبل فتح القراءة.", color = palette.muted, fontSize = 10.sp)
                }
                OutlinedTextField(
                    value = executionTimeDisplay,
                    onValueChange = {},
                    readOnly = true,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("موعد التنفيذ (اختياري)") },
                    placeholder = { Text("اضغط لاختيار الساعة بنظام AM / PM") },
                    trailingIcon = {
                        TextButton(onClick = {
                            val initial = runCatching { LocalTime.parse(executionTimeText) }.getOrDefault(LocalTime.of(20, 0))
                            android.app.TimePickerDialog(
                                context,
                                { _, hour, minute -> executionTimeText = "%02d:%02d".format(java.util.Locale.US, hour, minute) },
                                initial.hour,
                                initial.minute,
                                false
                            ).show()
                        }) { Text("الساعة") }
                    },
                    isError = executionTimeText.isNotBlank() && !timeValid
                )
                Text("الوقت اختياري، ويُحفظ داخليًا بصيغة 24 ساعة.", color = palette.muted, fontSize = 10.sp)
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it.take(2000) },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("ملاحظات (اختياري)") }
                )
                Text("طريقة الإضافة", color = palette.accent, fontSize = 12.sp)
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        FilterChip(selected = !routine, onClick = { routine = false }, label = { Text("مرة واحدة") })
                        FilterChip(selected = routine && scheduleKind == PrayerGoalScheduleKind.DAILY, onClick = { routine = true; scheduleKind = PrayerGoalScheduleKind.DAILY }, label = { Text("يومي") })
                        FilterChip(selected = routine && scheduleKind == PrayerGoalScheduleKind.WEEKLY, onClick = { routine = true; scheduleKind = PrayerGoalScheduleKind.WEEKLY }, label = { Text("أسبوعي") })
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        FilterChip(selected = routine && scheduleKind == PrayerGoalScheduleKind.MONTHLY, onClick = { routine = true; scheduleKind = PrayerGoalScheduleKind.MONTHLY }, label = { Text("شهري") })
                        FilterChip(selected = routine && scheduleKind == PrayerGoalScheduleKind.YEARLY, onClick = { routine = true; scheduleKind = PrayerGoalScheduleKind.YEARLY }, label = { Text("سنوي") })
                    }
                }
                if (routine) {
                    OutlinedTextField(
                        value = activeUntilText,
                        onValueChange = { activeUntilText = normalizeDailyPlanDateInput(it) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        label = { Text("نهاية التكرار (اختياري: YYYY-MM-DD)") },
                        placeholder = { Text("اكتب التاريخ أو اختره من التقويم") },
                        trailingIcon = {
                            TextButton(onClick = {
                                val initial = runCatching { LocalDate.parse(activeUntilText) }.getOrDefault(activeDate.plusDays(1))
                                android.app.DatePickerDialog(
                                    context,
                                    { _, year, month, day ->
                                        activeUntilText = "%04d-%02d-%02d".format(java.util.Locale.US, year, month + 1, day)
                                    },
                                    initial.year,
                                    initial.monthValue - 1,
                                    initial.dayOfMonth
                                ).show()
                            }) { Text("التقويم") }
                        },
                        isError = !activeUntilValid
                    )
                    Text("التكرار المستمر", color = palette.muted, fontSize = 11.sp)
                    listOf(
                        listOf(PrayerGoalScheduleKind.DAILY, PrayerGoalScheduleKind.WEEKLY),
                        listOf(PrayerGoalScheduleKind.MONTHLY, PrayerGoalScheduleKind.YEARLY)
                    ).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            row.forEach { kind ->
                                FilterChip(
                                    selected = scheduleKind == kind,
                                    onClick = { scheduleKind = kind },
                                    label = { Text(scheduleLabel(kind)) }
                                )
                            }
                        }
                    }
                    when (scheduleKind) {
                        PrayerGoalScheduleKind.DAILY -> Text("يتكرر يوميًا من تاريخ البداية.", color = palette.muted, fontSize = 10.sp)
                        PrayerGoalScheduleKind.WEEKLY -> {
                            Text("اختر الأيام التي يتكرر فيها الهدف كل أسبوع.", color = palette.muted, fontSize = 10.sp)
                            listOf(
                                listOf(DayOfWeek.SATURDAY, DayOfWeek.SUNDAY, DayOfWeek.MONDAY, DayOfWeek.TUESDAY),
                                listOf(DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY, DayOfWeek.FRIDAY)
                            ).forEach { days ->
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    days.forEach { day ->
                                        FilterChip(
                                            selected = day in weekdays,
                                            onClick = { weekdays = if (day in weekdays) weekdays - day else weekdays + day },
                                            label = { Text(dayLabel(day)) }
                                        )
                                    }
                                }
                            }
                            if (weekdays.isEmpty()) Text("اختر يومًا واحدًا على الأقل.", color = androidx.compose.material3.MaterialTheme.colorScheme.error, fontSize = 10.sp)
                        }
                        PrayerGoalScheduleKind.MONTHLY -> OutlinedTextField(
                            value = monthDays,
                            onValueChange = { monthDays = it.filter { char -> char.isDigit() || char == ',' || char == '،' || char.isWhitespace() }.take(40) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            label = { Text("أيام الشهر (مثال: 1، 15، 30)") },
                            isError = monthDays.isNotBlank() && !scheduleValid
                        )
                        PrayerGoalScheduleKind.YEARLY -> {
                            Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                                Text("موعد التكرار السنوي: %02d/%02d".format(java.util.Locale.US, yearlyDate.dayOfMonth, yearlyDate.monthValue), color = palette.text, fontSize = 11.sp)
                                TextButton(onClick = {
                                    android.app.DatePickerDialog(
                                        context,
                                        { _, year, month, day -> yearlyDate = LocalDate.of(year, month + 1, day) },
                                        yearlyDate.year, yearlyDate.monthValue - 1, yearlyDate.dayOfMonth
                                    ).show()
                                }) { Text("اختيار اليوم والشهر", color = palette.accent) }
                            }
                            Text("29 فبراير يتكرر في السنوات الكبيسة فقط.", color = palette.muted, fontSize = 10.sp)
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = valid,
                onClick = {
                    val goal = PrayerPlanGoal(
                        type = goalType,
                        rakaatTarget = requireNotNull(rakaat),
                        associatedPrayer = associatedPrayer,
                        quranPassage = if (includeQuran) {
                            PrayerPlanQuranPassage(
                                surahNumber = requireNotNull(surah),
                                startAyah = startAyah,
                                endAyah = endAyah
                            )
                        } else null,
                        executionTime = time,
                        notes = notes.ifBlank { null }
                    )
                    onSave(title.trim(), goal, recurrence, activeUntil)
                }
            ) { Text("حفظ الهدف", color = palette.accent) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إلغاء", color = palette.muted) }
        }
    )
}

private fun goalTypeLabel(value: PrayerPlanGoalType): String = when (value) {
    PrayerPlanGoalType.NAFL -> "نوافل"
    PrayerPlanGoalType.QIYAM -> "قيام"
    PrayerPlanGoalType.WITR -> "وتر"
    PrayerPlanGoalType.CUSTOM -> "مخصص"
}

private fun scheduleLabel(value: PrayerGoalScheduleKind): String = when (value) {
    PrayerGoalScheduleKind.DAILY -> "يومي"
    PrayerGoalScheduleKind.WEEKLY -> "أسبوعي"
    PrayerGoalScheduleKind.MONTHLY -> "شهري"
    PrayerGoalScheduleKind.YEARLY -> "سنوي"
}

private fun dayLabel(value: DayOfWeek): String = when (value) {
    DayOfWeek.SATURDAY -> "س"
    DayOfWeek.SUNDAY -> "ح"
    DayOfWeek.MONDAY -> "ن"
    DayOfWeek.TUESDAY -> "ث"
    DayOfWeek.WEDNESDAY -> "ر"
    DayOfWeek.THURSDAY -> "خ"
    DayOfWeek.FRIDAY -> "ج"
}
