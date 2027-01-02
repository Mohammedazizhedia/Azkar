package ai.bfb.azkar.quran.standalone

import androidx.compose.material3.MaterialTheme
import ai.bfb.azkar.domain.quran.QuranDailyState
import ai.bfb.azkar.domain.quran.QuranPlanStatus
import ai.bfb.azkar.domain.quran.QuranStudyCenterRepository
import ai.bfb.azkar.domain.quran.QuranCalendarTimeHost
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.ZoneId

private data class QuranStatistic(
    val label: String,
    val value: String,
    val detail: String,
    val breakdown: List<String>
)

@Composable
fun QuranStandaloneStatisticsScreen(
    repository: QuranStudyCenterRepository,
    calendarTime: QuranCalendarTimeHost,
    onBack: () -> Unit
) {
    var periodDays by remember { mutableStateOf(30) }
    var statistics by remember { mutableStateOf<List<QuranStatistic>>(emptyList()) }
    var selectedStatistic by remember { mutableStateOf<QuranStatistic?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(true) }

    LaunchedEffect(repository, calendarTime, periodDays) {
        loading = true
        try {
            statistics = withContext(Dispatchers.IO) {
                val now = System.currentTimeMillis()
                val today = calendarTime.operationalDate(now)
                val fromDate = today.minusDays((periodDays - 1).toLong())
                val zone = ZoneId.of(calendarTime.zoneId())
                // Statistics periods follow the same operational calendar as plans/reminders,
                // not a rolling 24-hour window that shifts the start of the first day.
                val fromEpoch = fromDate.atStartOfDay(zone).toInstant().toEpochMilli()
                val events = repository.readingEvents(fromEpoch, now).distinctBy { it.id }
                    .filter { it.verifiedRead }
                val readOrdinals = events.flatMap { event ->
                    (event.firstOrdinal.value..event.lastOrdinal.value).toList()
                }.toSet()
                val readingOccurrences = events.sumOf { event ->
                    event.lastOrdinal.value - event.firstOrdinal.value + 1
                }
                val activeDays = events.map {
                    calendarTime.operationalDate(it.completedAtEpochMillis)
                }.distinct().size
                val plans = repository.plans(includeArchived = true)
                val entries = plans.flatMap { plan -> repository.dailyEntries(plan.id, fromDate, today) }
                val mastery = repository.mastery()
                val tasmeeAttemptCount = repository.tasmeeAttemptCount()
                val topics = repository.topics()
                val activePlans = plans.count { it.status == QuranPlanStatus.ACTIVE }
                val completedEntries = entries.count { it.state == QuranDailyState.COMPLETED }
                val missedEntries = entries.count { it.state == QuranDailyState.MISSED }
                val partialEntries = entries.count { it.state == QuranDailyState.PARTIAL }
                val averageMastery = if (mastery.isEmpty()) 0 else mastery.sumOf { it.masteryPercent } / mastery.size
                val dueReviews = mastery.count { it.nextReviewAtEpochMillis?.let { due -> due <= now } == true }
                listOf(
                    QuranStatistic(
                        "آيات فريدة تمت قراءتها", readOrdinals.size.toString(),
                        "مواضع مختلفة خلال $periodDays يومًا",
                        listOf("الفترة: $fromDate إلى $today", "عدد مواضع الآيات الفريدة: ${readOrdinals.size}",
                            "التكرارات لا ترفع عدد الآيات الفريدة.")
                    ),
                    QuranStatistic(
                        "مرات قراءة الآيات", readingOccurrences.toString(),
                        "إجمالي مرات المرور المسجلة خلال الفترة",
                        listOf("عدد جلسات القراءة المسجلة: ${events.size}",
                            "مجموع مواضع الآيات عبر الجلسات: $readingOccurrences",
                            "قد تتكرر الآية في أكثر من جلسة، لذلك قد يكون الرقم أكبر من عدد الآيات الفريدة.")
                    ),
                    QuranStatistic(
                        "أيام القراءة", activeDays.toString(),
                        "أيام لها جلسة قراءة موثقة",
                        listOf("أيام تشغيلية مختلفة: $activeDays", "الفترة: $fromDate إلى $today")
                    ),
                    QuranStatistic(
                        "الخطط النشطة", activePlans.toString(),
                        "أوراد وختمات وحفظ ومراجعة",
                        listOf("خطط نشطة حاليًا: $activePlans",
                            "خطط مكتملة: ${plans.count { it.status == QuranPlanStatus.COMPLETED }}",
                            "الخطط المؤرشفة لا تدخل ضمن الخطط النشطة.")
                    ),
                    QuranStatistic(
                        "الأهداف اليومية", entries.size.toString(),
                        "تكرارات الخطط المجدولة خلال الفترة",
                        listOf("مكتملة: $completedEntries", "جزئية: $partialEntries",
                            "فائتة: $missedEntries", "إجمالي التكرارات اليومية: ${entries.size}")
                    ),
                    QuranStatistic(
                        "إتقان الحفظ", "$averageMastery%",
                        "متوسط سجلات الإتقان الحالية",
                        listOf("عدد مواضع الإتقان: ${mastery.size}", "متوسط الإتقان: $averageMastery%",
                            "المراجعات المستحقة الآن: $dueReviews")
                    ),
                    QuranStatistic(
                        "محاولات التسميع", tasmeeAttemptCount.toString(),
                        "إجمالي المحاولات المحفوظة على الجهاز",
                        listOf("العدد الكلي للمحاولات المحفوظة: $tasmeeAttemptCount",
                            "التسجيلات محلية وخاصة ولا تُرفع.")
                    ),
                    QuranStatistic(
                        "الموضوعات", topics.size.toString(),
                        "موضوعات قرآنية محفوظة",
                        listOf("عدد الموضوعات: ${topics.size}", "مصادر الموضوعات وروابط الآيات محفوظة في مركز الموضوعات.")
                    )
                )
            }
            error = null
        } catch (failure: Exception) {
            error = failure.message ?: "تعذر حساب إحصاءات القرآن."
        } finally {
            loading = false
        }
    }

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(Modifier.fillMaxSize().padding(12.dp)) {
            ai.bfb.azkar.quran.ui.QuranBackAction(onClick = onBack, tint = MaterialTheme.colorScheme.secondary)
            Text("إحصاءات التقدم", color = MaterialTheme.colorScheme.secondary, fontSize = 22.sp)
            Text("ملخص محلي من سجل القراءة والخطط والحفظ والتسميع.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(7, 30, 90).forEach { days ->
                    TextButton(onClick = { periodDays = days }) {
                        Text(
                            when (days) { 7 -> "٧ أيام"; 30 -> "٣٠ يومًا"; else -> "٩٠ يومًا" },
                            color = if (periodDays == days) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            if (loading) Text("جارٍ حساب الإحصاءات…", color = MaterialTheme.colorScheme.onSurface)
            error?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 11.sp) }
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(statistics, key = { it.label }) { stat ->
                    Card(
                        modifier = Modifier.fillMaxWidth().clickable { selectedStatistic = stat },
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Row(Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(Modifier.weight(1f)) {
                                Text(stat.label, color = MaterialTheme.colorScheme.onSurface, fontSize = 13.sp)
                                Text(stat.detail, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
                                Text("اضغط للتفاصيل", color = MaterialTheme.colorScheme.secondary, fontSize = 9.sp)
                            }
                            Text(stat.value, color = MaterialTheme.colorScheme.secondary, fontSize = 20.sp)
                        }
                    }
                }
            }
        }
    }

    selectedStatistic?.let { stat ->
        AlertDialog(
            onDismissRequest = { selectedStatistic = null },
            title = { Text(stat.label) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Text("القيمة: ${stat.value}", color = MaterialTheme.colorScheme.primary)
                    stat.breakdown.forEach { line ->
                        Text(line, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedStatistic = null }) { Text("إغلاق") }
            }
        )
    }
}
