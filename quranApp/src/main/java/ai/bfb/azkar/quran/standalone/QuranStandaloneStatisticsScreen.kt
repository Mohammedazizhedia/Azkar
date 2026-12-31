package ai.bfb.azkar.quran.standalone

import androidx.compose.material3.MaterialTheme
import ai.bfb.azkar.domain.quran.QuranDailyState
import ai.bfb.azkar.domain.quran.QuranPlanStatus
import ai.bfb.azkar.domain.quran.QuranStudyCenterRepository
import ai.bfb.azkar.domain.quran.QuranCalendarTimeHost
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.Instant
import java.time.temporal.ChronoUnit

private data class QuranStatistic(
    val label: String,
    val value: String,
    val detail: String
)

@Composable
fun QuranStandaloneStatisticsScreen(
    repository: QuranStudyCenterRepository,
    calendarTime: QuranCalendarTimeHost,
    onBack: () -> Unit
) {
    var statistics by remember { mutableStateOf<List<QuranStatistic>>(emptyList()) }
    var error by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(true) }

    LaunchedEffect(repository, calendarTime) {
        loading = true
        try {
            statistics = withContext(Dispatchers.IO) {
                val now = System.currentTimeMillis()
                val today = calendarTime.operationalDate(now)
                val fromDate = today.minusDays(29)
                val events = repository.readingEvents(
                    fromEpochMillis = Instant.ofEpochMilli(now).minus(30, ChronoUnit.DAYS).toEpochMilli(),
                    throughEpochMillis = now
                )
                val readOrdinals = HashSet<Int>()
                events.forEach { event ->
                    for (ordinal in event.firstOrdinal.value..event.lastOrdinal.value) readOrdinals.add(ordinal)
                }
                val plans = repository.plans(includeArchived = true)
                val entries = plans.flatMap { plan -> repository.dailyEntries(plan.id, fromDate, today) }
                val mastery = repository.mastery()
                val tasmeeAttemptCount = repository.tasmeeAttemptCount()
                val topics = repository.topics()
                val activePlans = plans.count { it.status == QuranPlanStatus.ACTIVE }
                val completedEntries = entries.count { it.state == QuranDailyState.COMPLETED }
                val missedEntries = entries.count { it.state == QuranDailyState.MISSED }
                val averageMastery = if (mastery.isEmpty()) 0 else mastery.sumOf { it.masteryPercent } / mastery.size
                val activeDays = events.map {
                    calendarTime.operationalDate(it.completedAtEpochMillis)
                }.distinct().size
                listOf(
                    QuranStatistic("آيات تمت قراءتها", readOrdinals.size.toString(), "مواضع فريدة خلال آخر 30 يومًا"),
                    QuranStatistic("أيام القراءة", activeDays.toString(), "أيام لها جلسة قراءة مسجلة"),
                    QuranStatistic("الخطط النشطة", activePlans.toString(), "أوراد وختمات وحفظ ومراجعة"),
                    QuranStatistic("الأهداف اليومية المكتملة", completedEntries.toString(), "خلال آخر 30 يومًا"),
                    QuranStatistic("الأهداف الفائتة", missedEntries.toString(), "تظهر لإعادة الجدولة"),
                    QuranStatistic("إتقان الحفظ", "$averageMastery%", "متوسط سجل الإتقان الحالي"),
                    QuranStatistic("محاولات التسميع", tasmeeAttemptCount.toString(), "إجمالي المحاولات المحفوظة على الجهاز"),
                    QuranStatistic("الموضوعات", topics.size.toString(), "موضوعات قرآنية محفوظة")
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
            if (loading) Text("جارٍ حساب الإحصاءات…", color = MaterialTheme.colorScheme.onSurface)
            error?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 11.sp) }
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(statistics, key = { it.label }) { stat ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Row(Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(Modifier.weight(1f)) {
                                Text(stat.label, color = MaterialTheme.colorScheme.onSurface, fontSize = 13.sp)
                                Text(stat.detail, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
                            }
                            Text(stat.value, color = MaterialTheme.colorScheme.secondary, fontSize = 20.sp)
                        }
                    }
                }
            }
        }
    }
}
