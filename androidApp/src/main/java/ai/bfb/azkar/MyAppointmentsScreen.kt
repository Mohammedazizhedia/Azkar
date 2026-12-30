package ai.bfb.azkar

import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ai.bfb.azkar.domain.dailyplan.PlanItem
import ai.bfb.azkar.domain.dailyplan.PlanPlacement
import ai.bfb.azkar.domain.dailyplan.PlanRecurrence
import ai.bfb.azkar.domain.dailyplan.PlanRuleOrigin
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private enum class MyAppointmentsFilter { ALL, TODAY, OTHER_DAYS, PAUSED }

internal data class MyAppointmentEntry(
    val ruleId: String,
    val item: PlanItem,
    val placement: PlanPlacement,
    val recurrence: PlanRecurrence,
    val origin: PlanRuleOrigin,
    val enabled: Boolean,
    val occursToday: Boolean,
    val activeFrom: LocalDate? = null,
    val activeUntil: LocalDate? = null
)

@Composable
internal fun MyAppointmentsScreen(
    entries: List<MyAppointmentEntry>,
    selectedDate: LocalDate,
    palette: Palette,
    onBack: () -> Unit,
    onAdd: () -> Unit,
    onEdit: (MyAppointmentEntry) -> Unit,
    onToggle: (MyAppointmentEntry, Boolean) -> Unit,
    onDelete: (MyAppointmentEntry) -> Unit
) {
    var pendingDelete by remember { mutableStateOf<MyAppointmentEntry?>(null) }
    var selectedFilter by remember { mutableStateOf(MyAppointmentsFilter.ALL) }
    val activeCount = entries.count { it.enabled }
    val todayCount = entries.count { it.enabled && it.occursToday }
    val otherDaysCount = entries.count { it.enabled && !it.occursToday }
    val pausedCount = entries.count { !it.enabled }
    val darkGoldRelief = palette.background.red + palette.background.green + palette.background.blue < 1.5f &&
        palette.accent.isMatteGoldAccent()
    val goldRelief = matteGold3D(palette.accent, darkGoldRelief)
    val appointmentBorder = if (darkGoldRelief) goldRelief.brush() else SolidColor(palette.accent.copy(alpha = .24f))
    val visibleEntries = entries.filter { entry ->
        when (selectedFilter) {
            MyAppointmentsFilter.ALL -> true
            MyAppointmentsFilter.TODAY -> entry.enabled && entry.occursToday
            MyAppointmentsFilter.OTHER_DAYS -> entry.enabled && !entry.occursToday
            MyAppointmentsFilter.PAUSED -> !entry.enabled
        }
    }

    Dialog(onDismissRequest = onBack, properties = DialogProperties(usePlatformDefaultWidth = false)) {
    Column(
        modifier = Modifier.fillMaxSize()
            .then(if (isEmeraldSanctuaryBackground(palette.background)) Modifier.emeraldSanctuaryBackground(palette.background, palette.surface, palette.accent) else Modifier.background(palette.background))
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp))
                .background(palette.surface)
                .border(BorderStroke(0.9.dp, appointmentBorder), RoundedCornerShape(20.dp))
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "رجوع", tint = palette.text)
            }
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("مواعيدي", color = palette.text, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                Text("جدول ظهور الأذكار وتكرارها", color = palette.muted, fontSize = 11.sp)
            }
            IconButton(onClick = onAdd) {
                Icon(Icons.Default.Add, contentDescription = "إضافة موعد", tint = palette.accent)
            }
        }

        Text("جدول الأذكار", color = palette.text, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Text("المواعيد المتكررة والقادمة · " + selectedDate.format(DateTimeFormatter.ofPattern("d MMMM yyyy", Locale("ar"))),
            color = palette.muted, fontSize = 11.sp)

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            AppointmentCountTile("مواعيد نشطة", activeCount, palette, Modifier.weight(1f))
            AppointmentCountTile("مواعيد اليوم", todayCount, palette, Modifier.weight(1f))
            AppointmentCountTile("مواعيد متوقفة", pausedCount, palette, Modifier.weight(1f))
        }

        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            listOf(
                MyAppointmentsFilter.ALL to "الكل (${entries.size})",
                MyAppointmentsFilter.TODAY to "اليوم ($todayCount)",
                MyAppointmentsFilter.OTHER_DAYS to "مواعيد أخرى ($otherDaysCount)",
                MyAppointmentsFilter.PAUSED to "متوقفة ($pausedCount)"
            ).forEach { (filter, label) ->
                FilterChip(
                    selected = selectedFilter == filter,
                    onClick = { selectedFilter = filter },
                    label = { Text(label, fontSize = 11.sp) }
                )
            }
        }
        if (visibleEntries.isEmpty()) {
            Surface(color = palette.surface, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(if (entries.isEmpty()) "لا توجد مواعيد أذكار محفوظة بعد" else "لا توجد مواعيد ضمن هذا التصنيف", color = palette.text, fontWeight = FontWeight.Bold)
                    Text(if (entries.isEmpty()) "أضف ذكرًا أو مجموعة وحدد موعد ظهورها وتكرارها." else "جرّب تصنيفًا آخر أو أضف موعدًا جديدًا.", color = palette.muted, fontSize = 12.sp, textAlign = TextAlign.Center)
                    if (entries.isEmpty()) TextButton(onClick = onAdd) { Text("إضافة موعد جديد", color = palette.accent) }
                }
            }
        } else {
            visibleEntries.forEach { entry ->
                Surface(
                    color = palette.surface,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth().border(
                        BorderStroke(0.8.dp, if (darkGoldRelief) goldRelief.brush() else SolidColor(palette.accent.copy(alpha = .16f))),
                        RoundedCornerShape(18.dp)
                    )
                ) {
                    Column(Modifier.padding(13.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(entry.item.title, color = palette.text, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                Text(
                                    appointmentPlacementLabel(entry.placement) + " · " + appointmentRecurrenceLabel(entry.recurrence),
                                    color = palette.muted, fontSize = 11.sp
                                )
                                if (entry.recurrence is PlanRecurrence.Once) {
                                    Text(
                                        "موعد الظهور: " + entry.recurrence.date.format(DateTimeFormatter.ofPattern("d MMMM yyyy", Locale("ar"))),
                                        color = palette.muted, fontSize = 10.sp
                                    )
                                }
                                if (entry.activeFrom != null || entry.activeUntil != null) {
                                    val start = entry.activeFrom?.format(DateTimeFormatter.ofPattern("d MMM yyyy", Locale("ar"))) ?: "بلا بداية محددة"
                                    val end = entry.activeUntil?.format(DateTimeFormatter.ofPattern("d MMM yyyy", Locale("ar"))) ?: "مفتوح"
                                    Text("الفترة: $start – $end", color = palette.muted, fontSize = 10.sp)
                                }
                                Text(
                                    entry.item.scheduledAt?.let(::appointmentTimeLabel) ?: "بدون وقت محدد",
                                    color = palette.accent, fontSize = 11.sp, fontWeight = FontWeight.SemiBold
                                )
                                if (entry.enabled && !entry.occursToday && entry.recurrence !is PlanRecurrence.Once) {
                                    Text("نشط · لا يتكرر اليوم", color = palette.muted, fontSize = 10.sp)
                                }
                            }
                            Surface(
                                color = if (entry.enabled) palette.successContainer else palette.muted.copy(alpha = .12f),
                                shape = RoundedCornerShape(30.dp)
                            ) {
                                Text(if (entry.enabled) "نشط" else "متوقف",
                                    color = if (entry.enabled) palette.success else palette.muted,
                                    fontSize = 10.sp, modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp))
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextButton(onClick = { onEdit(entry) }) {
                                Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(15.dp), tint = palette.accent)
                                Text("تعديل", color = palette.accent, fontSize = 11.sp)
                            }
                            TextButton(onClick = { onToggle(entry, !entry.enabled) }) {
                                Icon(if (entry.enabled) Icons.Default.Pause else Icons.Default.PlayArrow,
                                    contentDescription = null, modifier = Modifier.size(15.dp), tint = palette.text)
                                Text(if (entry.enabled) "إيقاف مؤقت" else "استئناف", color = palette.text, fontSize = 11.sp)
                            }
                            Spacer(Modifier.weight(1f))
                            IconButton(onClick = { pendingDelete = entry }) {
                                Icon(Icons.Default.DeleteOutline, contentDescription = "حذف الموعد", tint = palette.muted)
                            }
                        }
                    }
                }
            }
        }

        TextButton(onClick = onAdd, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Default.Add, contentDescription = null, tint = palette.accent)
            Text("إضافة موعد جديد", color = palette.accent, fontWeight = FontWeight.Bold)
        }
    }
    }

    pendingDelete?.let { entry ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("حذف الموعد؟") },
            text = { Text("سيُحذف هذا الموعد من الجدول فقط. لن يُحذف الذكر أو المجموعة من المكتبة.") },
            confirmButton = {
                TextButton(onClick = { onDelete(entry); pendingDelete = null }) {
                    Text("حذف الموعد", color = palette.accent)
                }
            },
            dismissButton = { TextButton(onClick = { pendingDelete = null }) { Text("إلغاء") } }
        )
    }
}

@Composable
private fun AppointmentCountTile(label: String, count: Int, palette: Palette, modifier: Modifier = Modifier) {
    Surface(color = palette.surface, shape = RoundedCornerShape(15.dp), modifier = modifier) {
        Column(Modifier.padding(vertical = 12.dp, horizontal = 5.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(count.toString(), color = palette.accent, fontSize = 21.sp, fontWeight = FontWeight.Bold)
            Text(label, color = palette.muted, fontSize = 9.sp, textAlign = TextAlign.Center)
        }
    }
}

private fun appointmentPlacementLabel(value: PlanPlacement): String = when (value) {
    PlanPlacement.MORNING -> "الصباح"
    PlanPlacement.EVENING -> "المساء"
    PlanPlacement.THROUGHOUT_DAY -> "خلال اليوم"
    PlanPlacement.UNSPECIFIED -> "وقت مرن"
    else -> "الأذكار"
}

private fun appointmentRecurrenceLabel(value: PlanRecurrence): String = when (value) {
    PlanRecurrence.Daily -> "يوميًا"
    is PlanRecurrence.Once -> "مرة واحدة"
    is PlanRecurrence.Weekly -> "أسبوعيًا · " + value.daysOfWeek.sortedBy { it.value }.joinToString("،", transform = ::appointmentDayLabel)
    is PlanRecurrence.Monthly -> "شهريًا · يوم " + value.dayOfMonth
    is PlanRecurrence.MonthlyDays -> "شهريًا · أيام " + value.daysOfMonth.sorted().joinToString("،")
    is PlanRecurrence.Yearly -> "سنويًا · " + value.dayOfMonth + "/" + value.month
    is PlanRecurrence.YearlyDays -> "سنويًا · " + value.days.sortedWith(compareBy({ it.monthValue }, { it.dayOfMonth })).joinToString("،") { "${it.dayOfMonth}/${it.monthValue}" }
}

private fun appointmentDayLabel(value: DayOfWeek): String = when (value) {
    DayOfWeek.SATURDAY -> "السبت"
    DayOfWeek.SUNDAY -> "الأحد"
    DayOfWeek.MONDAY -> "الاثنين"
    DayOfWeek.TUESDAY -> "الثلاثاء"
    DayOfWeek.WEDNESDAY -> "الأربعاء"
    DayOfWeek.THURSDAY -> "الخميس"
    DayOfWeek.FRIDAY -> "الجمعة"
}

private fun appointmentTimeLabel(value: String): String = runCatching {
    java.time.LocalTime.parse(value).format(DateTimeFormatter.ofPattern("h:mm a", Locale.US))
}.getOrDefault(value)
