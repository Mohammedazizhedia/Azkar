package ai.bfb.azkar.quran.standalone

import androidx.compose.material3.MaterialTheme
import ai.bfb.azkar.quran.ui.QuranIcons
import ai.bfb.azkar.quran.ui.QuranVectorIcon
import ai.bfb.azkar.domain.quran.QuranDailyPlanEntry
import ai.bfb.azkar.domain.quran.QuranDailyState
import ai.bfb.azkar.domain.quran.QuranPlanKind
import ai.bfb.azkar.domain.quran.QuranPlanStatus
import ai.bfb.azkar.domain.quran.QuranStudyCenterCoordinator
import ai.bfb.azkar.domain.quran.QuranStudyPlan
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private data class QuranCalendarDayItem(
    val planId: String,
    val planTitle: String,
    val kind: QuranPlanKind,
    val entry: QuranDailyPlanEntry
)

@Composable
fun QuranStandaloneCalendarScreen(
    host: QuranStandaloneHostServices,
    onBack: () -> Unit,
    onOpenPlanCenter: (QuranPlanKind) -> Unit
) {
    val today = host.calendarTime.operationalDate(System.currentTimeMillis())
    var month by remember { mutableStateOf(today.withDayOfMonth(1)) }
    var selectedDate by remember { mutableStateOf(today) }
    var plans by remember { mutableStateOf<List<QuranStudyPlan>>(emptyList()) }
    var dayItems by remember { mutableStateOf<Map<LocalDate, List<QuranCalendarDayItem>>>(emptyMap()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(month, host) {
        loading = true
        try {
            val from = month.withDayOfMonth(1)
            val through = month.withDayOfMonth(month.lengthOfMonth())
            val result = withContext(Dispatchers.IO) {
                val loadedPlans = host.studyRepository.plans(includeArchived = false)
                val packageData = host.offlineQuranPackageRepository.load()
                val coordinator = packageData?.let {
                    QuranStudyCenterCoordinator(host.studyRepository, host.calendarTime, it.ayahs)
                }
                val today = host.calendarTime.operationalDate(System.currentTimeMillis())
                val materializeFrom = maxOf(from, today)
                if (coordinator != null) {
                    loadedPlans.filter { it.status == QuranPlanStatus.ACTIVE }.forEach { plan ->
                        // Calendar and plan screens reconcile the same overdue entries before
                        // projecting daily states; opening either center must not change results.
                        coordinator.markMissedEntries(plan.id, today.minusDays(1))
                        if (!through.isBefore(materializeFrom)) {
                            coordinator.materializeSchedule(plan.id, materializeFrom, through)
                        }
                    }
                }
                val items = loadedPlans.flatMap { plan ->
                    host.studyRepository.dailyEntries(plan.id, from, through).map { entry ->
                        QuranCalendarDayItem(plan.id, plan.title, plan.kind, entry)
                    }
                }
                loadedPlans to items.groupBy { it.entry.date }
            }
            plans = result.first
            dayItems = result.second
            selectedDate = if (selectedDate.year == month.year && selectedDate.month == month.month) {
                selectedDate
            } else if (today.year == month.year && today.month == month.month) {
                today
            } else {
                from
            }
            error = null
        } catch (failure: Exception) {
            error = failure.message ?: "تعذر تحميل تقويم الخطط القرآنية."
            plans = emptyList()
            dayItems = emptyMap()
        } finally {
            loading = false
        }
    }

    val monthLabel = remember(month) {
        month.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale("ar")))
    }
    val firstOffset = month.dayOfWeek.value - 1
    val cells = buildList<LocalDate?> {
        repeat(firstOffset) { add(null) }
        repeat(month.lengthOfMonth()) { index -> add(month.plusDays(index.toLong())) }
        while (size % 7 != 0) add(null)
    }
    val selectedItems = dayItems[selectedDate].orEmpty()
    val completed = selectedItems.count { it.entry.state == QuranDailyState.COMPLETED }
    val weekDays = listOf("الإثنين", "الثلاثاء", "الأربعاء", "الخميس", "الجمعة", "السبت", "الأحد")

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        LazyColumn(
            Modifier.fillMaxSize().padding(horizontal = 14.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                ai.bfb.azkar.quran.ui.QuranBackAction(onClick = onBack, tint = MaterialTheme.colorScheme.secondary)
                Text("التقويم القرآني", color = MaterialTheme.colorScheme.secondary, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                Text("مواعيد الأوراد والختمات والحفظ والمراجعة من تقويم التطبيق المستقل.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
            }
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            TextButton(onClick = { month = month.minusMonths(1) }) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    QuranVectorIcon(QuranIcons.Back, tint = MaterialTheme.colorScheme.secondary, size = 16.dp)
                                    Text("السابق", color = MaterialTheme.colorScheme.secondary)
                                }
                            }
                            Text(monthLabel, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
                            TextButton(onClick = { month = month.plusMonths(1) }) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text("التالي", color = MaterialTheme.colorScheme.secondary)
                                    QuranVectorIcon(QuranIcons.Next, tint = MaterialTheme.colorScheme.secondary, size = 16.dp)
                                }
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                            weekDays.forEach { day ->
                                Text(day.take(2), color = MaterialTheme.colorScheme.secondary, fontSize = 9.sp,
                                    textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
                            }
                        }
                        cells.chunked(7).forEach { week ->
                            Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                week.forEach { date ->
                                    if (date == null) {
                                        Spacer(Modifier.weight(1f).size(36.dp))
                                    } else {
                                        val count = dayItems[date].orEmpty().size
                                        val isSelected = date == selectedDate
                                        val isToday = date == today
                                        Column(
                                            Modifier.weight(1f).heightIn(min = 42.dp)
                                                .background(
                                                    when {
                                                        isSelected -> MaterialTheme.colorScheme.primary
                                                        isToday -> MaterialTheme.colorScheme.surfaceVariant
                                                        else -> Color.Transparent
                                                    },
                                                    RoundedCornerShape(9.dp)
                                                )
                                                .clickable { selectedDate = date }
                                                .padding(vertical = 5.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Center
                                        ) {
                                            Text(date.dayOfMonth.toString(),
                                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                                fontSize = 12.sp)
                                            Text(if (count == 0) " " else "•".repeat(count.coerceAtMost(3)),
                                                color = MaterialTheme.colorScheme.secondary, fontSize = 8.sp, lineHeight = 8.sp)
                                        }
                                    }
                                }
                            }
                        }
                        if (loading) Text("جارٍ تحديث المواعيد…", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
                        error?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 10.sp) }
                    }
                }
            }
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(selectedDate.toString(), color = MaterialTheme.colorScheme.secondary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text("مواعيد اليوم • ${selectedItems.size} • مكتمل $completed",
                            color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
                    }
                    TextButton(onClick = { selectedDate = today; month = today.withDayOfMonth(1) }) {
                        Text("اليوم", color = MaterialTheme.colorScheme.secondary)
                    }
                }
            }
            if (selectedItems.isEmpty()) {
                item {
                    Column(Modifier.fillMaxWidth().padding(vertical = 22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("لا توجد أهداف مجدولة في هذا اليوم", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold)
                        Text("اختر يومًا آخر أو أنشئ خطة من مركز الأوراد أو الحفظ.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp, textAlign = TextAlign.Center)
                    }
                }
            } else {
                items(selectedItems, key = { it.planId + it.entry.date.toString() }) { item ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(Modifier.fillMaxWidth().padding(13.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(item.planTitle, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                            Text("${planKindLabel(item.kind)} • ${calendarStateLabel(item.entry.state)}",
                                color = MaterialTheme.colorScheme.secondary, fontSize = 10.sp)
                            Text("الهدف: ${item.entry.targetStartOrdinal.value}–${item.entry.targetEndOrdinal.value} • المنجز: ${item.entry.completedOrdinals.size}",
                                color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
                            val target = (item.entry.targetEndOrdinal.value - item.entry.targetStartOrdinal.value + 1).coerceAtLeast(1)
                            LinearProgressIndicator(
                                progress = { (item.entry.completedOrdinals.size.toFloat() / target).coerceIn(0f, 1f) },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Button(onClick = { onOpenPlanCenter(item.kind) }) { Text("فتح المركز") }
                        }
                    }
                }
            }
            item {
                Text("الخطط المسجلة: ${plans.size} • المواعيد تُحسب وفق التقويم المحلي المستقل للتطبيق.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 9.sp, modifier = Modifier.padding(vertical = 8.dp))
            }
        }
    }
}

private fun planKindLabel(kind: QuranPlanKind): String = when (kind) {
    QuranPlanKind.WIRD -> "ورد"
    QuranPlanKind.KHATMAH -> "ختمة"
    QuranPlanKind.HIFZ -> "حفظ"
    QuranPlanKind.MURAJAAH -> "مراجعة"
}

private fun calendarStateLabel(state: QuranDailyState): String = when (state) {
    QuranDailyState.PLANNED -> "مجدول"
    QuranDailyState.PARTIAL -> "منجز جزئيًا"
    QuranDailyState.COMPLETED -> "مكتمل"
    QuranDailyState.MISSED -> "فائت"
    QuranDailyState.RESCHEDULED -> "أعيدت جدولته"
    QuranDailyState.REST -> "يوم راحة"
}
