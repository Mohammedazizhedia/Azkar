package ai.bfb.azkar

import ai.bfb.azkar.domain.calendar.HijriOccasionMatcher
import ai.bfb.azkar.domain.calendar.IslamicCalendarDay
import ai.bfb.azkar.domain.calendar.IslamicCalendarEngine
import ai.bfb.azkar.domain.calendar.IslamicCalendarEvent
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class OccasionDayPresentation(
    val day: IslamicCalendarDay,
    val linkedAdhkar: List<Dhikr>
)

@Composable
internal fun HijriOccasionsScreen(
    adhkar: List<Dhikr>,
    offsetDays: Int,
    onOffsetDaysChange: (Int) -> Unit,
    onBack: () -> Unit,
    preferenceError: String? = null
) {
    val today = LocalDate.now()
    val todayInfo = remember(today, offsetDays) {
        IslamicCalendarEngine.dayFor(today, offsetDays)
    }
    val occasionLinkedAdhkar = remember(adhkar) {
        adhkar.filter { it.occasionTriggers.isNotEmpty() }
    }
    val upcoming = remember(occasionLinkedAdhkar, today, offsetDays) {
        (0 until 90).mapNotNull { index ->
            val day = IslamicCalendarEngine.dayFor(today.plusDays(index.toLong()), offsetDays)
            val linked = occasionLinkedAdhkar.filter { item ->
                item.occasionTriggers.any { trigger -> HijriOccasionMatcher.matches(trigger, day) }
            }
            if (day.event != IslamicCalendarEvent.NONE || linked.isNotEmpty()) {
                OccasionDayPresentation(day, linked)
            } else null
        }
    }
    val arabicDateFormatter = remember {
        DateTimeFormatter.ofPattern("EEEE، d MMMM yyyy", Locale("ar"))
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "رجوع")
            }
            Column(Modifier.weight(1f)) {
                Text("مركز المناسبات الهجرية", fontSize = 19.sp, fontWeight = FontWeight.Bold)
                Text("التقويم والأذكار المرتبطة بالمناسبات", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
            }
            Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(25.dp))
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("اليوم", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Text(
                    IslamicCalendarEngine.hijriDateLabel(today, offsetDays),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(today.format(arabicDateFormatter), color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                if (todayInfo.event != IslamicCalendarEvent.NONE) {
                    Text(todayInfo.event.arabicLabel, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                }
                HorizontalDivider()
                Text("ضبط التاريخ الهجري", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    IconButton(
                        onClick = { onOffsetDaysChange((offsetDays - 1).coerceAtLeast(-2)) },
                        enabled = offsetDays > -2
                    ) { Icon(Icons.Default.Remove, contentDescription = "تقليل يوم") }
                    Text(
                        when (offsetDays) {
                            -2 -> "متأخر يومان"
                            -1 -> "متأخر يوم"
                            0 -> "دون تعديل"
                            1 -> "متقدم يوم"
                            else -> "متقدم يومان"
                        },
                        modifier = Modifier.weight(1f),
                        fontWeight = FontWeight.Medium
                    )
                    IconButton(
                        onClick = { onOffsetDaysChange((offsetDays + 1).coerceAtMost(2)) },
                        enabled = offsetDays < 2
                    ) { Icon(Icons.Default.Add, contentDescription = "زيادة يوم") }
                }
                Text(
                    "طريقة العرض: تقويم حسابي مع تصحيح محلي من يومين قبلًا إلى يومين بعدًا؛ لا يؤكد رؤية الهلال.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 10.sp
                )
                preferenceError?.let {
                    Text(
                        "تعذر قراءة إعداد التصحيح الهجري السابق: $it. غيّر التصحيح لحفظ قيمة سليمة.",
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 10.sp
                    )
                }
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Event, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Text("المناسبات والأذكار القادمة", fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 8.dp))
            Spacer(Modifier.weight(1f))
            Text("90 يومًا", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
        }

        if (upcoming.isEmpty()) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Text(
                    "لا توجد مناسبات أو أذكار مرتبطة بقواعد تقويمية صريحة خلال الفترة القادمة.",
                    modifier = Modifier.padding(16.dp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 12.sp
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                items(upcoming, key = { it.day.gregorianDate.toString() }) { item ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(15.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(Modifier.fillMaxWidth().padding(13.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                item.day.event.arabicLabel.ifBlank { item.day.gregorianDate.format(arabicDateFormatter) },
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                "${IslamicCalendarEngine.hijriDateLabel(item.day.gregorianDate, offsetDays)} • ${item.day.gregorianDate}",
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (item.linkedAdhkar.isEmpty()) {
                                Text(
                                    "لم تُربط أذكار محددة بهذه المناسبة في بيانات الموسوعة حتى الآن.",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            } else {
                                HorizontalDivider()
                                item.linkedAdhkar.forEach { dhikr ->
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(dhikr.title, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                                        Text(dhikr.categoryLabel, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
                                        Text(dhikr.source, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
