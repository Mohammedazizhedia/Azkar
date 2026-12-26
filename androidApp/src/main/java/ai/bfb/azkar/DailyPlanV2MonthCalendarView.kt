package ai.bfb.azkar

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ai.bfb.azkar.domain.dailyplan.CalendarDaySource
import ai.bfb.azkar.domain.dailyplan.DailyPlanCalendarDay
import ai.bfb.azkar.domain.dailyplan.DailyPlanMonthCalendar
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
internal fun DailyPlanV2MonthCalendarView(
    calendar: DailyPlanMonthCalendar,
    palette: Palette,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onSelectDate: (java.time.LocalDate) -> Unit,
    onClose: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth().border(1.dp, palette.accent.copy(alpha = .22f), RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp), color = palette.surface, shadowElevation = 0.dp
    ) {
        Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                IconButton(onClick = onPreviousMonth) {
                    Icon(Icons.Default.ChevronRight, contentDescription = "الشهر السابق", tint = palette.text)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        calendar.month.atDay(1).format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale("ar", "EG"))),
                        color = palette.text, fontSize = 13.sp, fontWeight = FontWeight.Bold
                    )
                    Text("هجري تقديري • ${calendar.zoneId}", color = palette.muted, fontSize = 8.sp)
                    Text("اختر أي يوم لعرض المطلوب أسفل التقويم", color = palette.muted, fontSize = 8.sp)
                }
                IconButton(onClick = onNextMonth) {
                    Icon(Icons.Default.ChevronLeft, contentDescription = "الشهر التالي", tint = palette.text)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                listOf("اثن", "ثلا", "أرب", "خمي", "جمع", "سبت", "أحد").forEach { label ->
                    Text(label, modifier = Modifier.weight(1f), color = palette.muted, fontSize = 9.sp, textAlign = TextAlign.Center)
                }
            }
            val leading = calendar.month.atDay(1).dayOfWeek.value - 1
            val cells = buildList<DailyPlanCalendarDay?> {
                repeat(leading) { add(null) }
                addAll(calendar.days)
                while (size % 7 != 0) add(null)
            }
            cells.chunked(7).forEach { week ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    week.forEach { day ->
                        if (day == null) Spacer(Modifier.weight(1f).height(68.dp))
                        else CalendarDayCell(day, palette, onSelectDate)
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("المكتمل / المخطط • الأيام غير المتاحة لا تعرض إنجازًا", color = palette.muted, fontSize = 8.sp)
                TextButton(onClick = onClose) { Text("إغلاق", color = palette.accent, fontSize = 10.sp) }
            }
        }
    }
}

@Composable
private fun RowScope.CalendarDayCell(day: DailyPlanCalendarDay, palette: Palette, onSelectDate: (java.time.LocalDate) -> Unit) {
    val selected = day.isSelected
    val today = day.isOperationalToday
    val sourceColor = when (day.source) {
        CalendarDaySource.TODAY_LIVE, CalendarDaySource.HISTORICAL_CLOSED -> palette.accent
        CalendarDaySource.FUTURE_PLANNED -> palette.text
        CalendarDaySource.TODAY_UNAVAILABLE, CalendarDaySource.HISTORICAL_UNAVAILABLE,
        CalendarDaySource.FUTURE_UNAVAILABLE -> palette.muted
    }
    val metric = when (day.source) {
        CalendarDaySource.TODAY_LIVE, CalendarDaySource.HISTORICAL_CLOSED ->
            "${day.recordedItemCount}/${day.plannedItemCount}"
        CalendarDaySource.FUTURE_PLANNED -> "${day.plannedItemCount} مخطط"
        CalendarDaySource.TODAY_UNAVAILABLE, CalendarDaySource.HISTORICAL_UNAVAILABLE,
        CalendarDaySource.FUTURE_UNAVAILABLE -> "غير متاح"
    }
    Column(
        modifier = Modifier.weight(1f).padding(1.dp).clip(RoundedCornerShape(9.dp))
            .background(if (selected) palette.accent.copy(alpha = .16f) else palette.background.copy(alpha = .42f))
            .border(
                width = if (selected || today) 1.dp else .5.dp,
                color = if (selected || today) palette.accent.copy(alpha = .72f) else palette.muted.copy(alpha = .18f),
                shape = RoundedCornerShape(9.dp)
            )
            .semantics {
                contentDescription = "اختيار اليوم ${day.date}؛ الأذكار ${day.adhkarItemCount}؛ القرآن ${day.quranItemCount}؛ الصلاة ${day.prayerItemCount}"
            }
            .clickable { onSelectDate(day.date) }
            .padding(vertical = 5.dp, horizontal = 1.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(1.dp)
    ) {
        Text(day.gregorianDay.toString(), color = palette.text, fontSize = 11.sp, fontWeight = if (selected || today) FontWeight.Bold else FontWeight.Medium)
        Text(day.hijriDay.toString(), color = palette.muted, fontSize = 8.sp)
        Text(metric, color = sourceColor, fontSize = 7.sp, maxLines = 1)
        Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
            if (day.adhkarItemCount > 0) Text("ذ${day.adhkarItemCount}", color = palette.accent, fontSize = 7.sp, fontWeight = FontWeight.Bold)
            if (day.quranItemCount > 0) Text("ق${day.quranItemCount}", color = palette.text, fontSize = 7.sp, fontWeight = FontWeight.Bold)
            if (day.prayerItemCount > 0) Text("ص${day.prayerItemCount}", color = palette.muted, fontSize = 7.sp, fontWeight = FontWeight.Bold)
        }
    }
}
