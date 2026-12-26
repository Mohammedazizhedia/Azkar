package ai.bfb.azkar

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.material3.Switch
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ai.bfb.azkar.domain.dailyplan.PlanItem
import ai.bfb.azkar.domain.dailyplan.PlanRecurrence
import ai.bfb.azkar.domain.dailyplan.QuranPlanTargetKind
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Single authoring flow for routine and one-time Quran items in Daily Plan V2. */
private enum class QuranScheduleKind { DAILY, WEEKLY, MONTHLY, YEARLY }

@Composable
internal fun DailyPlanQuranRuleEditorDialog(
    activeDate: LocalDate,
    initialRoutine: Boolean = false,
    surahNames: Map<Int, String>,
    juzLabels: Map<Int, String> = emptyMap(),
    hizbLabels: Map<Int, String> = emptyMap(),
    existingItems: List<Pair<PlanItem, String>> = emptyList(),
    onDismiss: () -> Unit,
    onSave: (title: String, kind: QuranPlanTargetKind, reference: String, scheduledAt: String?, recurrence: PlanRecurrence?, activeUntil: LocalDate?) -> Unit,
    initialItem: PlanItem? = null,
    isRoutineEdit: Boolean = false
) {
    var title by remember(initialItem?.id) { mutableStateOf(initialItem?.title.orEmpty()) }
    var kind by remember(initialItem?.id) { mutableStateOf(initialItem?.quranTarget?.kind ?: QuranPlanTargetKind.SURAH) }
    var reference by remember(initialItem?.id) { mutableStateOf(initialItem?.quranTarget?.reference?.substringBefore('-').orEmpty()) }
    var pageEndReference by remember(initialItem?.id) { mutableStateOf(initialItem?.quranTarget?.reference?.substringAfter('-', "").orEmpty()) }
    var targetMenuExpanded by remember(initialItem?.id) { mutableStateOf(false) }
    var surahSearchQuery by remember(initialItem?.id) { mutableStateOf("") }
    var routine by remember(initialItem?.id, initialRoutine) { mutableStateOf(initialRoutine) }
    var scheduleKind by remember { mutableStateOf(QuranScheduleKind.WEEKLY) }
    var weekdays by remember { mutableStateOf(setOf(DayOfWeek.FRIDAY)) }
    var monthDays by remember { mutableStateOf(activeDate.dayOfMonth.toString()) }
    var yearlyDate by remember { mutableStateOf(activeDate) }
    var activeUntilText by remember { mutableStateOf("") }
    var scheduledAtText by remember(initialItem?.id) { mutableStateOf(initialItem?.scheduledAt.orEmpty()) }
    var existingItemsExpanded by remember(initialItem?.id) { mutableStateOf(true) }
    var existingItemDetailsVisibility by remember { mutableStateOf<Map<String, Boolean>>(emptyMap()) }
    val context = androidx.compose.ui.platform.LocalContext.current

    // Keep selected surahs in canonical Mushaf order while preserving the positions
    // of non-surah Quran targets in the mixed list.
    val orderedExistingItems = remember(existingItems) {
        val sortedSurahs = existingItems
            .filter { it.first.quranTarget?.kind == QuranPlanTargetKind.SURAH }
            .sortedBy { it.first.quranTarget?.reference?.toIntOrNull() ?: Int.MAX_VALUE }
        var nextSurah = 0
        existingItems.map { entry ->
            if (entry.first.quranTarget?.kind == QuranPlanTargetKind.SURAH) {
                sortedSurahs[nextSurah++]
            } else {
                entry
            }
        }
    }

    val numericReference = reference.toIntOrNull()
    val range = when (kind) {
        QuranPlanTargetKind.SURAH -> 1..114
        QuranPlanTargetKind.JUZ -> 1..30
        QuranPlanTargetKind.HIZB -> 1..60
        QuranPlanTargetKind.PAGES -> 1..604
    }
    val numericPageEnd = pageEndReference.toIntOrNull()
    val validTarget = title.isNotBlank() && when (kind) {
        QuranPlanTargetKind.PAGES -> numericReference != null && numericPageEnd != null &&
            numericReference in 1..604 && numericPageEnd in numericReference..604
        else -> numericReference != null && numericReference in range
    }
    val monthTokens = monthDays.split(',', '،', ' ')
    val parsedMonthDays = monthTokens.mapNotNull { it.trim().toIntOrNull() }.toSet()
    val validSchedule = !routine || when (scheduleKind) {
        QuranScheduleKind.DAILY, QuranScheduleKind.WEEKLY, QuranScheduleKind.YEARLY -> true
        QuranScheduleKind.MONTHLY -> parsedMonthDays.isNotEmpty() &&
            parsedMonthDays.all { it in 1..31 } &&
            monthTokens.all { it.isBlank() || it.trim().toIntOrNull() != null }
    }
    val scheduledAt = scheduledAtText.trim().takeIf { it.isNotEmpty() }
    val scheduledAtValid = scheduledAt == null || runCatching { LocalTime.parse(scheduledAt) }.isSuccess
    val activeUntil = activeUntilText.trim().takeIf { it.isNotEmpty() }?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
    val activeUntilValid = !routine || activeUntilText.isBlank() || (activeUntil != null && activeUntil >= activeDate)
    val recurrence = if (!routine) null else when (scheduleKind) {
        QuranScheduleKind.DAILY -> PlanRecurrence.Daily
        QuranScheduleKind.WEEKLY -> if (weekdays.isNotEmpty()) PlanRecurrence.Weekly(activeDate, weekdays) else null
        QuranScheduleKind.MONTHLY -> if (validSchedule) PlanRecurrence.MonthlyDays(activeDate, parsedMonthDays) else null
        QuranScheduleKind.YEARLY -> PlanRecurrence.Yearly(activeDate, yearlyDate.monthValue, yearlyDate.dayOfMonth)
    }
    val valid = validTarget && validSchedule && scheduledAtValid && activeUntilValid &&
        (!routine || recurrence != null)

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        title = { Text(if (initialItem == null) "إضافة ورد قرآني" else "تعديل الورد القرآني", color = MaterialTheme.colorScheme.onSurface) },
        text = {
            Column(modifier = Modifier.heightIn(max = 520.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("حدد الهدف وطريقة إضافته. سيُراجع موضع المصحف المثبت قبل فتح القراءة.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (isRoutineEdit) Text("هذا ورد متكرر؛ تعديل القاعدة ينعكس على مرات ظهورها في الأيام المفتوحة. السجلات المغلقة لا تتغير.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                OutlinedTextField(value = title, onValueChange = { title = it }, modifier = Modifier.fillMaxWidth(), singleLine = true, label = { Text("اسم الورد") }, placeholder = { Text("مثال: سورة الكهف") })
                Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                    Text(
                        "السور والأوراد المضافة في الخطة (${existingItems.size})",
                        modifier = Modifier.weight(1f),
                        color = MaterialTheme.colorScheme.onSurface,
                        style = MaterialTheme.typography.labelLarge
                    )
                    TextButton(onClick = { existingItemsExpanded = !existingItemsExpanded }) {
                        Text(if (existingItemsExpanded) "إخفاء القائمة" else "إظهار القائمة")
                    }
                }
                if (existingItemsExpanded) {
                    Column(
                        modifier = Modifier.fillMaxWidth().heightIn(max = 170.dp).verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (existingItems.isEmpty()) {
                            Text("السور والأوراد التي تضيفها ستظهر هنا.", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                        } else {
                            orderedExistingItems.forEach { (item, originLabel) ->
                                val targetLabel = when (item.quranTarget?.kind) {
                                    QuranPlanTargetKind.SURAH -> {
                                        val number = item.quranTarget?.reference?.toIntOrNull()
                                        val name = number?.let(surahNames::get)
                                        if (name != null) "سورة $name" else "السورة ${item.quranTarget?.reference.orEmpty()}"
                                    }
                                    QuranPlanTargetKind.JUZ -> {
                                        val number = item.quranTarget?.reference?.toIntOrNull()
                                        number?.let(juzLabels::get) ?: "الجزء ${item.quranTarget?.reference.orEmpty()}"
                                    }
                                    QuranPlanTargetKind.HIZB -> {
                                        val number = item.quranTarget?.reference?.toIntOrNull()
                                        number?.let(hizbLabels::get) ?: "الحزب ${item.quranTarget?.reference.orEmpty()}"
                                    }
                                    QuranPlanTargetKind.PAGES -> "الصفحات ${item.quranTarget?.reference.orEmpty()}"
                                    null -> "موضع قرآني"
                                }
                                val showDetails = existingItemDetailsVisibility[item.id] ?: true
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 4.dp),
                                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                                ) {
                                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                        Text(item.title, color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.bodySmall, maxLines = 1)
                                        if (showDetails) {
                                            Text(targetLabel, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelSmall, maxLines = 1)
                                            Text(originLabel, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelSmall)
                                        }
                                    }
                                    Column(horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally) {
                                        Switch(
                                            checked = showDetails,
                                            onCheckedChange = { visible ->
                                                existingItemDetailsVisibility = existingItemDetailsVisibility + (item.id to visible)
                                            }
                                        )
                                        Text(if (showDetails) "إخفاء" else "إظهار", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                    }
                }
                Text("نوع الهدف", style = MaterialTheme.typography.labelLarge)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        targetChip("سورة", QuranPlanTargetKind.SURAH, kind) { kind = it; targetMenuExpanded = false; surahSearchQuery = "" }
                        targetChip("جزء", QuranPlanTargetKind.JUZ, kind) { kind = it; targetMenuExpanded = false; surahSearchQuery = "" }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        targetChip("حزب", QuranPlanTargetKind.HIZB, kind) { kind = it; targetMenuExpanded = false; surahSearchQuery = "" }
                        targetChip("صفحات", QuranPlanTargetKind.PAGES, kind) { kind = it; targetMenuExpanded = false; surahSearchQuery = "" }
                    }
                }
                if (kind == QuranPlanTargetKind.SURAH) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(
                            value = numericReference?.let { surahNames[it] ?: "السورة $it" }.orEmpty(),
                            onValueChange = {},
                            modifier = Modifier.fillMaxWidth().clickable { targetMenuExpanded = true },
                            readOnly = true,
                            singleLine = true,
                            label = { Text("السورة المحددة") },
                            placeholder = { Text("اختر من قائمة السور الـ114") },
                            trailingIcon = {
                                TextButton(onClick = {
                                    targetMenuExpanded = !targetMenuExpanded
                                    surahSearchQuery = ""
                                }) { Text(if (targetMenuExpanded) "إغلاق القائمة" else "اختيار السورة") }
                            }
                        )
                        if (targetMenuExpanded) {
                            OutlinedTextField(
                                value = surahSearchQuery,
                                onValueChange = { surahSearchQuery = it.take(50) },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                label = { Text("ابحث باسم السورة أو رقمها") }
                            )
                            Column(
                                modifier = Modifier.fillMaxWidth().heightIn(max = 250.dp)
                                    .verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                val query = surahSearchQuery.trim()
                                val matchingSurahs = (1..114).filter { number ->
                                    val name = surahNames[number] ?: "السورة $number"
                                    query.isBlank() || number.toString().contains(query) || name.contains(query, ignoreCase = true)
                                }
                                matchingSurahs.forEach { number ->
                                    val name = surahNames[number] ?: "السورة $number"
                                    Row(
                                        modifier = Modifier.fillMaxWidth()
                                            .clickable {
                                                reference = number.toString()
                                                if (title.isBlank()) title = name
                                                targetMenuExpanded = false
                                                surahSearchQuery = ""
                                            }
                                            .padding(horizontal = 10.dp, vertical = 9.dp)
                                    ) {
                                        Text("$number. $name", color = MaterialTheme.colorScheme.onSurface)
                                    }
                                }
                                if (matchingSurahs.isEmpty()) {
                                    Text("لا توجد سورة مطابقة للبحث.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                } else if (kind == QuranPlanTargetKind.JUZ || kind == QuranPlanTargetKind.HIZB) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(
                            value = numericReference?.let { number ->
                                if (kind == QuranPlanTargetKind.JUZ) juzLabels[number] ?: "الجزء $number"
                                else hizbLabels[number] ?: "الحزب $number"
                            }.orEmpty(),
                            onValueChange = {},
                            modifier = Modifier.fillMaxWidth().clickable { targetMenuExpanded = true },
                            readOnly = true,
                            singleLine = true,
                            label = { Text(if (kind == QuranPlanTargetKind.JUZ) "اختر الجزء" else "اختر الحزب") },
                            placeholder = { Text(if (kind == QuranPlanTargetKind.JUZ) "30 جزءًا" else "60 حزبًا") },
                            trailingIcon = {
                                TextButton(onClick = { targetMenuExpanded = !targetMenuExpanded }) {
                                    Text(if (targetMenuExpanded) "إغلاق" else "اختيار")
                                }
                            }
                        )
                        if (targetMenuExpanded) {
                            Column(
                                modifier = Modifier.fillMaxWidth().heightIn(max = 250.dp)
                                    .verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                val count = if (kind == QuranPlanTargetKind.JUZ) 30 else 60
                                (1..count).forEach { number ->
                                    val label = if (kind == QuranPlanTargetKind.JUZ) {
                                        juzLabels[number] ?: "الجزء $number"
                                    } else {
                                        hizbLabels[number] ?: "الحزب $number"
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth()
                                            .clickable {
                                                reference = number.toString()
                                                if (title.isBlank()) title = label
                                                targetMenuExpanded = false
                                            }
                                            .padding(horizontal = 10.dp, vertical = 9.dp)
                                    ) { Text(label, color = MaterialTheme.colorScheme.onSurface) }
                                }
                            }
                        }
                    }
                } else {
                    OutlinedTextField(
                        value = reference,
                        onValueChange = { reference = it.filter(Char::isDigit).take(3) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        label = { Text(if (kind == QuranPlanTargetKind.SURAH) "رقم السورة (1–114) — ثبّت المصحف لعرض الأسماء" else "صفحة البداية (1–604)") },
                        isError = reference.isNotBlank() && (numericReference == null || numericReference !in range)
                    )
                }
                if (kind == QuranPlanTargetKind.PAGES) {
                    OutlinedTextField(
                        value = pageEndReference,
                        onValueChange = { pageEndReference = it.filter(Char::isDigit).take(3) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        label = { Text("صفحة النهاية (لا تقل عن البداية)") },
                        isError = pageEndReference.isNotBlank() &&
                            (numericPageEnd == null || numericReference == null ||
                                numericPageEnd !in numericReference..604)
                    )
                }
                OutlinedTextField(
                    value = runCatching {
                        LocalTime.parse(scheduledAtText).format(DateTimeFormatter.ofPattern("hh:mm a", Locale.US))
                    }.getOrDefault(scheduledAtText),
                    onValueChange = {},
                    readOnly = true,
                    modifier = Modifier.fillMaxWidth(),
                    trailingIcon = {
                        TextButton(onClick = {
                            val initial = runCatching { LocalTime.parse(scheduledAtText) }.getOrDefault(LocalTime.of(20, 0))
                            android.app.TimePickerDialog(
                                context,
                                { _, hour, minute -> scheduledAtText = "%02d:%02d".format(Locale.US, hour, minute) },
                                initial.hour,
                                initial.minute,
                                false
                            ).show()
                        }) { Text("اختيار الساعة") }
                    },
                    singleLine = true,
                    label = { Text("موعد قراءة الورد") },
                    placeholder = { Text("اختر الساعة أو اتركها فارغة") },
                    isError = scheduledAtText.isNotBlank() && !scheduledAtValid
                )
                Text("الوقت يظهر بنظام AM / PM ويُحفظ داخليًا بصيغة 24 ساعة.", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                Text("الوقت اختياري؛ اتركه فارغًا إذا لم تكن تريد موعدًا محددًا.", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                if (!scheduledAtValid) Text("الوقت المحفوظ غير صالح؛ اختره من الساعة مرة أخرى.", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                if (initialItem == null) {
                    Text("طريقة الإضافة", style = MaterialTheme.typography.labelLarge)
                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            FilterChip(selected = !routine, onClick = { routine = false }, label = { Text("مرة واحدة") })
                            FilterChip(selected = routine && scheduleKind == QuranScheduleKind.DAILY, onClick = { routine = true; scheduleKind = QuranScheduleKind.DAILY }, label = { Text("يومي") })
                            FilterChip(selected = routine && scheduleKind == QuranScheduleKind.WEEKLY, onClick = { routine = true; scheduleKind = QuranScheduleKind.WEEKLY }, label = { Text("أسبوعي") })
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            FilterChip(selected = routine && scheduleKind == QuranScheduleKind.MONTHLY, onClick = { routine = true; scheduleKind = QuranScheduleKind.MONTHLY }, label = { Text("شهري") })
                            FilterChip(selected = routine && scheduleKind == QuranScheduleKind.YEARLY, onClick = { routine = true; scheduleKind = QuranScheduleKind.YEARLY }, label = { Text("سنوي") })
                        }
                    }
                    if (routine) {
                        OutlinedTextField(
                            value = activeUntilText,
                            onValueChange = {},
                            readOnly = true,
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            label = { Text("تاريخ نهاية الجدول (اختياري، YYYY-MM-DD)") },
                            placeholder = { Text("اضغط لاختيار التاريخ من التقويم") },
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
                        if (!activeUntilValid) Text("تاريخ النهاية يجب أن يكون صحيحًا ولا يسبق تاريخ البداية.", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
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
                            QuranScheduleKind.YEARLY -> {
                                Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                                    Text("موعد التكرار السنوي: %02d/%02d".format(Locale.US, yearlyDate.dayOfMonth, yearlyDate.monthValue))
                                    TextButton(onClick = {
                                        android.app.DatePickerDialog(
                                            context,
                                            { _, year, month, day -> yearlyDate = LocalDate.of(year, month + 1, day) },
                                            yearlyDate.year, yearlyDate.monthValue - 1, yearlyDate.dayOfMonth
                                        ).show()
                                    }) { Text("اختيار اليوم والشهر") }
                                }
                                Text("29 فبراير يتكرر في السنوات الكبيسة فقط.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Text("تاريخ البداية: $activeDate. الأيام غير الموجودة في الشهر يتم تخطيها دون نقلها.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        Text("يُضاف لهذا التاريخ فقط، دون تكرار تلقائي.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
    
                }
                if ((reference.isNotBlank() || pageEndReference.isNotBlank()) && !validTarget) {
                    Text(
                        if (kind == QuranPlanTargetKind.PAGES) "أدخل نطاق صفحات صحيحًا من 1 إلى 604، واجعل النهاية مساوية للبداية أو بعدها."
                        else "أدخل رقمًا داخل النطاق الصحيح.",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            TextButton(enabled = valid && (!routine || recurrence != null) && activeUntilValid, onClick = {
                val savedReference = if (kind == QuranPlanTargetKind.PAGES) {
                    "${requireNotNull(numericReference)}-${requireNotNull(numericPageEnd)}"
                } else requireNotNull(numericReference).toString()
                onSave(title.trim(), kind, savedReference, scheduledAt, if (initialItem == null) recurrence else null, if (initialItem == null) activeUntil else null)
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
