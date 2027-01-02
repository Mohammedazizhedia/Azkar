package ai.bfb.azkar.quran.standalone

import androidx.compose.material3.MaterialTheme
import ai.bfb.azkar.domain.quran.QuranDailyPlanEntry
import ai.bfb.azkar.domain.quran.QuranDailyState
import ai.bfb.azkar.domain.quran.QuranPlanKind
import ai.bfb.azkar.domain.quran.QuranPlanStatus
import ai.bfb.azkar.domain.quran.QuranStudyCenterCoordinator
import ai.bfb.azkar.domain.quran.QuranStudyCenterEngine
import ai.bfb.azkar.domain.quran.QuranStudyPlan
import ai.bfb.azkar.domain.quran.QuranTargetUnit
import ai.bfb.azkar.quran.ui.QuranPlanCardState
import ai.bfb.azkar.quran.ui.QuranPlanEditorDialog
import ai.bfb.azkar.quran.ui.QuranWirdCenterScreen
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.Instant
import java.time.ZoneOffset

@Composable
fun QuranStandalonePlansScreen(
    host: QuranStandaloneHostServices,
    kind: QuranPlanKind,
    onBack: () -> Unit,
    onOpenDownloads: () -> Unit,
    onOpenCalendar: (() -> Unit)? = null
) {
    val scope = rememberCoroutineScope()
    var plans by remember { mutableStateOf<List<QuranStudyPlan>>(emptyList()) }
    var entriesByPlan by remember { mutableStateOf<Map<String, List<QuranDailyPlanEntry>>>(emptyMap()) }
    var coordinator by remember { mutableStateOf<QuranStudyCenterCoordinator?>(null) }
    var editorOpen by remember { mutableStateOf(false) }
    var editorPlan by remember { mutableStateOf<QuranStudyPlan?>(null) }
    var selectedPlan by remember { mutableStateOf<QuranStudyPlan?>(null) }
    var calendarOpen by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    suspend fun refresh() {
        try {
            val packageData = withContext(Dispatchers.IO) { host.offlineQuranPackageRepository.load() }
            val engine = packageData?.let {
                QuranStudyCenterCoordinator(host.studyRepository, host.calendarTime, it.ayahs)
            }
            coordinator = engine
            val loadedPlans = withContext(Dispatchers.IO) { host.studyRepository.plans() }
            val today = host.calendarTime.operationalDate(System.currentTimeMillis())
            val through = today.plusDays(30)
            if (engine != null) {
                loadedPlans.filter { it.status == QuranPlanStatus.ACTIVE }.forEach { plan ->
                    withContext(Dispatchers.IO) {
                        engine.markMissedEntries(plan.id, today.minusDays(1))
                        engine.materializeSchedule(plan.id, today, through)
                    }
                }
            }
            plans = loadedPlans
            entriesByPlan = withContext(Dispatchers.IO) {
                loadedPlans.associate { plan ->
                    plan.id to host.studyRepository.dailyEntries(plan.id, minOf(plan.schedule.startDate, today), through)
                }
            }
            error = null
        } catch (failure: Exception) {
            error = failure.message ?: "تعذر تحميل خطط القرآن وتقويمها."
        }
    }

    LaunchedEffect(host, kind) { refresh() }

    val visiblePlans = plans.filter { it.kind == kind }
    val cardStates = visiblePlans.map { plan ->
        val entries = entriesByPlan[plan.id].orEmpty()
        val targetCount = entries.sumOf { it.targetEndOrdinal.value - it.targetStartOrdinal.value + 1 }
        val completedCount = entries.sumOf { it.completedOrdinals.size }
        val progress = if (targetCount == 0) 0 else ((completedCount * 100L) / targetCount).toInt().coerceIn(0, 100)
        QuranPlanCardState(
            id = plan.id,
            title = plan.title,
            kindLabel = when (plan.kind) {
                QuranPlanKind.KHATMAH -> "ختمة"
                QuranPlanKind.WIRD -> "ورد"
                QuranPlanKind.HIFZ -> "حفظ"
                QuranPlanKind.MURAJAAH -> "مراجعة"
            },
            targetLabel = targetLabel(plan.target.unit, plan.target.start, plan.target.endInclusive),
            scheduleLabel = scheduleLabel(plan),
            progressPercent = progress,
            completedLabel = if (targetCount == 0) "لم يُنشأ جدول بعد" else "$completedCount من $targetCount آية",
            isPaused = plan.status == QuranPlanStatus.PAUSED
        )
    }

    if (selectedPlan != null) {
        val plan = requireNotNull(selectedPlan)
        QuranStandalonePlanDetailScreen(
            plan = plan,
            entries = entriesByPlan[plan.id].orEmpty(),
            today = host.calendarTime.operationalDate(System.currentTimeMillis()),
            onBack = { selectedPlan = null },
            onEdit = { editorPlan = plan; editorOpen = true; selectedPlan = null },
            onReschedule = { entry, newDate ->
                scope.launch {
                    try {
                        val activeCoordinator = coordinator
                        if (activeCoordinator != null) {
                            withContext(Dispatchers.IO) { activeCoordinator.rescheduleEntry(plan.id, entry.date, newDate) }
                        } else {
                            error = "ثبّت حزمة نص القرآن لتفعيل إعادة الجدولة."
                        }
                        refresh()
                        selectedPlan = plans.firstOrNull { it.id == plan.id }
                    } catch (failure: Exception) {
                        error = failure.message ?: "تعذرت إعادة جدولة الورد."
                    }
                }
            },
            onDelete = {
                scope.launch {
                    try {
                        host.calendarTime.cancelReminder(StandaloneQuranCalendarTimeHost.reminderWorkName(plan.id))
                        entriesByPlan[plan.id].orEmpty().mapNotNull { it.reminderId }
                            .distinct().forEach { host.calendarTime.cancelReminder(it) }
                        withContext(Dispatchers.IO) { host.studyRepository.deletePlan(plan.id) }
                        selectedPlan = null
                        refresh()
                    } catch (failure: Exception) {
                        error = failure.message ?: "تعذر حذف الخطة."
                    }
                }
            }
        )
    } else {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Column(Modifier.fillMaxSize().padding(horizontal = 10.dp, vertical = 6.dp)) {
                ai.bfb.azkar.quran.ui.QuranBackAction(onClick = onBack, tint = MaterialTheme.colorScheme.secondary)
                if (coordinator == null) {
                    Text("يمكن حفظ الخطة الآن، لكن إنشاء الجدول والتنبيهات يحتاج حزمة نص القرآن المثبتة.",
                        color = MaterialTheme.colorScheme.onSurface, fontSize = 11.sp, modifier = Modifier.padding(8.dp))
                    TextButton(onClick = onOpenDownloads) { Text("فتح مركز التنزيل", color = MaterialTheme.colorScheme.secondary) }
                }
                error?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 11.sp, modifier = Modifier.padding(8.dp)) }
                QuranWirdCenterScreen(
                    plans = cardStates,
                    onCreate = { editorOpen = true },
                    onOpenPlan = { id -> selectedPlan = plans.firstOrNull { it.id == id } },
                    onTogglePause = { id ->
                        scope.launch {
                            try {
                                val plan = plans.firstOrNull { it.id == id } ?: return@launch
                                val status = if (plan.status == QuranPlanStatus.PAUSED) QuranPlanStatus.ACTIVE else QuranPlanStatus.PAUSED
                                val now = System.currentTimeMillis()
                                val through = host.calendarTime.operationalDate(now).plusDays(30)
                                val activeCoordinator = coordinator
                                if (activeCoordinator != null) {
                                    withContext(Dispatchers.IO) { activeCoordinator.setPlanStatus(id, status, now, through) }
                                } else {
                                    withContext(Dispatchers.IO) { host.studyRepository.updatePlanStatus(id, status, now) }
                                    if (status == QuranPlanStatus.PAUSED) {
                                        host.calendarTime.cancelReminder(StandaloneQuranCalendarTimeHost.reminderWorkName(id))
                                    } else {
                                        val nextDate = QuranStudyCenterEngine.scheduledDates(plan.copy(status = status), host.calendarTime.operationalDate(now), through).firstOrNull()
                                        if (nextDate != null) host.calendarTime.scheduleReminder(plan.copy(status = status), nextDate)
                                    }
                                }
                                refresh()
                            } catch (failure: Exception) {
                                error = failure.message ?: "تعذر تحديث حالة الخطة."
                            }
                        }
                    },
                    onOpenCalendar = { onOpenCalendar?.invoke() ?: run { calendarOpen = true } },
                    createLabel = when (kind) {
                        QuranPlanKind.KHATMAH -> "إنشاء ختمة"
                        QuranPlanKind.WIRD -> "إنشاء ورد"
                        QuranPlanKind.HIFZ -> "إنشاء خطة حفظ"
                        QuranPlanKind.MURAJAAH -> "إنشاء خطة مراجعة"
                    },
                    title = when (kind) {
                        QuranPlanKind.KHATMAH -> "مركز الختمات"
                        QuranPlanKind.WIRD -> "مركز الأوراد"
                        QuranPlanKind.HIFZ -> "خطط الحفظ"
                        QuranPlanKind.MURAJAAH -> "خطط المراجعة"
                    },
                    subtitle = "خطط مستقلة ومتوازية، وتقدم محسوب من القراءة الفعلية",
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }

    if (editorOpen) {
        val now = System.currentTimeMillis()
        QuranPlanEditorDialog(
            kind = kind,
            today = host.calendarTime.operationalDate(now),
            nowEpochMillis = now,
            initialPlan = editorPlan,
            onDismiss = { editorOpen = false },
            onSave = { plan ->
                scope.launch {
                    try {
                        val today = host.calendarTime.operationalDate(System.currentTimeMillis())
                        val through = maxOf(today.plusDays(30), plan.schedule.startDate)
                        val activeCoordinator = coordinator
                        val existing = editorPlan
                        if (existing != null) {
                            host.calendarTime.cancelReminder(StandaloneQuranCalendarTimeHost.reminderWorkName(plan.id))
                            if (activeCoordinator != null) {
                                withContext(Dispatchers.IO) { activeCoordinator.updatePlan(plan, today, through) }
                            } else {
                                val removed = withContext(Dispatchers.IO) { host.studyRepository.removePlannedDailyEntries(plan.id, today) }
                                removed.mapNotNull { it.reminderId }.distinct().forEach { host.calendarTime.cancelReminder(it) }
                                withContext(Dispatchers.IO) { host.studyRepository.savePlan(plan) }
                                if (plan.schedule.reminderEnabled) {
                                    QuranStudyCenterEngine.scheduledDates(plan, today, through).firstOrNull()?.let { host.calendarTime.scheduleReminder(plan, it) }
                                }
                            }
                        } else if (activeCoordinator != null) {
                            withContext(Dispatchers.IO) { activeCoordinator.createPlan(plan, through) }
                        } else {
                            withContext(Dispatchers.IO) { host.studyRepository.savePlan(plan) }
                            if (plan.schedule.reminderEnabled) {
                                val nextDate = QuranStudyCenterEngine.scheduledDates(plan, today, through).firstOrNull()
                                if (nextDate != null) host.calendarTime.scheduleReminder(plan, nextDate)
                            }
                        }
                        editorOpen = false
                        editorPlan = null
                        refresh()
                    } catch (failure: Exception) {
                        error = failure.message ?: "تعذر حفظ الخطة."
                    }
                }
            }
        )
    }

    if (calendarOpen) {
        val days = entriesByPlan.flatMap { (planId, entries) ->
            val title = plans.firstOrNull { it.id == planId && it.kind == kind }?.title ?: return@flatMap emptyList()
            entries.map { title to it }
        }.sortedBy { it.second.date }
        AlertDialog(
            onDismissRequest = { calendarOpen = false },
            title = { Text("تقويم الأوراد والختمات") },
            text = {
                LazyColumn(modifier = Modifier.heightIn(max = 360.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(days, key = { it.second.planId + it.second.date.toString() }) { (title, entry) ->
                        Column(Modifier.fillMaxWidth()) {
                            Text("$title • ${entry.date}", color = MaterialTheme.colorScheme.onSurface)
                            Text("${entry.targetStartOrdinal.value}–${entry.targetEndOrdinal.value} • ${dailyStateLabel(entry.state)}",
                                color = MaterialTheme.colorScheme.secondary, fontSize = 11.sp)
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { calendarOpen = false }) { Text("إغلاق") } }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun QuranStandalonePlanDetailScreen(
    plan: QuranStudyPlan,
    onEdit: () -> Unit,
    entries: List<QuranDailyPlanEntry>,
    today: LocalDate,
    onBack: () -> Unit,
    onReschedule: (QuranDailyPlanEntry, LocalDate) -> Unit,
    onDelete: () -> Unit
) {
    var selectedEntry by remember(plan.id) { mutableStateOf<QuranDailyPlanEntry?>(null) }
    var newDate by remember(plan.id) { mutableStateOf(today.plusDays(1).toString()) }
    var showDatePicker by remember(plan.id) { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = today.plusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
    )
    var showDelete by remember(plan.id) { mutableStateOf(false) }
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(Modifier.fillMaxSize().padding(16.dp)) {
            ai.bfb.azkar.quran.ui.QuranBackAction(onClick = onBack, tint = MaterialTheme.colorScheme.secondary)
            Text(plan.title, color = MaterialTheme.colorScheme.onSurface, fontSize = 22.sp)
            TextButton(onClick = onEdit) { Text("تعديل الخطة", color = MaterialTheme.colorScheme.secondary) }
            Text(scheduleLabel(plan), color = MaterialTheme.colorScheme.secondary, fontSize = 11.sp)
            LazyColumn(Modifier.weight(1f)) {
                items(entries, key = { it.planId + it.date.toString() }) { entry ->
                    Column(Modifier.fillMaxWidth().padding(vertical = 7.dp)) {
                        Text("${entry.date} • ${dailyStateLabel(entry.state)}", color = MaterialTheme.colorScheme.onSurface)
                        Text("الهدف: ${entry.targetStartOrdinal.value}–${entry.targetEndOrdinal.value} • المنجز: ${entry.completedOrdinals.size}",
                            color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                        if (entry.state != QuranDailyState.COMPLETED && entry.state != QuranDailyState.RESCHEDULED) {
                            TextButton(onClick = { selectedEntry = entry }) { Text("إعادة جدولة", color = MaterialTheme.colorScheme.secondary) }
                        }
                    }
                }
            }
            TextButton(onClick = { showDelete = true }) { Text("حذف الخطة", color = MaterialTheme.colorScheme.error) }
        }
    }
    selectedEntry?.let { entry ->
        AlertDialog(
            onDismissRequest = { selectedEntry = null },
            title = { Text("إعادة جدولة الورد") },
            text = {
                TextButton(onClick = { showDatePicker = true }) {
                    Text("التاريخ الجديد • $newDate", color = MaterialTheme.colorScheme.secondary)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    runCatching { LocalDate.parse(newDate) }.onSuccess { date ->
                        onReschedule(entry, date)
                        selectedEntry = null
                    }
                }) { Text("حفظ") }
            },
            dismissButton = { TextButton(onClick = { selectedEntry = null }) { Text("إلغاء") } }
        )
    }
    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let {
                        newDate = Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate().toString()
                    }
                    showDatePicker = false
                }) { Text("اختيار") }
            },
            dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("إلغاء") } }
        ) { DatePicker(state = datePickerState) }
    }
    if (showDelete) {
        AlertDialog(
            onDismissRequest = { showDelete = false },
            title = { Text("حذف الخطة؟") },
            text = { Text("سيتم حذف سجلات هذه الخطة وأهدافها اليومية، مع الاحتفاظ بسجل القراءة العام.") },
            confirmButton = { TextButton(onClick = { showDelete = false; onDelete() }) { Text("حذف") } },
            dismissButton = { TextButton(onClick = { showDelete = false }) { Text("إلغاء") } }
        )
    }
}

private fun targetLabel(unit: QuranTargetUnit, start: Int, end: Int): String {
    val name = when (unit) {
        QuranTargetUnit.AYAH -> "آية"
        QuranTargetUnit.PAGE -> "صفحة"
        QuranTargetUnit.SURAH -> "سورة"
        QuranTargetUnit.JUZ -> "جزء"
        QuranTargetUnit.HIZB -> "حزب"
    }
    return if (start == end) "$name $start" else "$name $start–$end"
}

private fun scheduleLabel(plan: QuranStudyPlan): String {
    val recurrence = when (plan.schedule.recurrence) {
        ai.bfb.azkar.domain.quran.QuranRecurrence.ONCE -> "مرة واحدة"
        ai.bfb.azkar.domain.quran.QuranRecurrence.DAILY -> "يومي"
        ai.bfb.azkar.domain.quran.QuranRecurrence.WEEKLY -> "أسبوعي"
        ai.bfb.azkar.domain.quran.QuranRecurrence.MONTHLY -> "شهري"
        ai.bfb.azkar.domain.quran.QuranRecurrence.YEARLY -> "سنوي"
        ai.bfb.azkar.domain.quran.QuranRecurrence.CUSTOM_DAYS -> "أيام مخصصة"
    }
    val selectedDates = when (plan.schedule.recurrence) {
        ai.bfb.azkar.domain.quran.QuranRecurrence.MONTHLY -> plan.schedule.monthDays.takeIf { it.isNotEmpty() }?.sorted()?.joinToString("، ")?.let { " • أيام $it" }.orEmpty()
        ai.bfb.azkar.domain.quran.QuranRecurrence.YEARLY -> plan.schedule.yearlyDates.takeIf { it.isNotEmpty() }?.sorted()?.joinToString("، ")?.let { " • تواريخ $it" }.orEmpty()
        else -> ""
    }
    return "$recurrence • ${plan.schedule.startDate}" + selectedDates +
        (plan.schedule.endDate?.let { " إلى $it" } ?: "") +
        (plan.schedule.preferredTime?.let { " • $it" } ?: "")
}

private fun dailyStateLabel(state: QuranDailyState): String = when (state) {
    QuranDailyState.PLANNED -> "مجدول"
    QuranDailyState.PARTIAL -> "منجز جزئيًا"
    QuranDailyState.COMPLETED -> "مكتمل"
    QuranDailyState.MISSED -> "فائت"
    QuranDailyState.RESCHEDULED -> "أُعيدت جدولته"
    QuranDailyState.REST -> "راحة"
}
