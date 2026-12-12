package ai.bfb.azkar

import ai.bfb.azkar.domain.widget.PrayerDashboardPreferences
import ai.bfb.azkar.domain.widget.PrayerName
import ai.bfb.azkar.domain.widget.PrayerTimeSource
import ai.bfb.azkar.domain.widget.PrayerTimesDay
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.format.DateTimeFormatter

@Composable
internal fun PrayerSettingsSection(
    palette: Palette,
    prayerSettings: PrayerDashboardPreferences?,
    prayerToday: Result<PrayerTimesDay>,
    prayerSettingsError: String?,
    timeFormatter: DateTimeFormatter,
    onRefreshPrayerTimes: () -> Unit,
    onOpenWidgetStudio: () -> Unit,
    onOpenPrayerDashboard: () -> Unit,
    onOpenQuranReader: () -> Unit
) {
    Column(
        Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(palette.background.copy(alpha = .48f))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(9.dp)
    ) {
        Text("مواقيت الصلاة المحفوظة", color = palette.accent, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        if (prayerSettings == null || prayerToday.isFailure) {
            Text(
                prayerSettingsError ?: prayerToday.exceptionOrNull()?.message ?: "لم يتم إعداد جدول مواقيت الصلاة بعد.",
                color = palette.muted, fontSize = 11.sp, lineHeight = 16.sp
            )
        } else {
            val config = prayerSettings
            val day = prayerToday.getOrThrow()
            Text(
                "${config.locationLabel} • ${day.date} • " +
                    if (config.source == PrayerTimeSource.CALCULATED) "حساب تقديري" else "جدول يدوي",
                color = palette.muted, fontSize = 10.sp
            )
            listOf(
                PrayerName.FAJR to day.fajr,
                PrayerName.SUNRISE to day.sunrise,
                PrayerName.DHUHR to day.dhuhr,
                PrayerName.ASR to day.asr,
                PrayerName.MAGHRIB to day.maghrib,
                PrayerName.ISHA to day.isha
            ).chunked(3).forEach { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    row.forEach { (name, time) ->
                        Column(
                            Modifier.weight(1f).clip(RoundedCornerShape(10.dp))
                                .background(palette.surface).padding(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(name.arabicLabel, color = palette.muted, fontSize = 10.sp)
                            Text(time.format(timeFormatter), color = palette.text, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            if (config.source == PrayerTimeSource.CALCULATED) {
                Text("المواقيت محسوبة وليست نشرة رسمية؛ راجع الجهة المحلية.", color = palette.muted, fontSize = 10.sp)
            }
        }
        OutlinedButton(onClick = onRefreshPrayerTimes, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Default.Refresh, contentDescription = null)
            Spacer(Modifier.padding(horizontal = 3.dp))
            Text("تحديث عرض المواقيت")
        }
        OutlinedButton(onClick = onOpenWidgetStudio, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Default.Mosque, contentDescription = null)
            Spacer(Modifier.padding(horizontal = 4.dp))
            Text("إعدادات أوقات الصلاة والموقع", color = palette.text)
        }
        OutlinedButton(onClick = onOpenPrayerDashboard, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Default.NotificationsActive, contentDescription = null)
            Spacer(Modifier.padding(horizontal = 4.dp))
            Text("تنبيهات الصلاة والصامت الذكي", color = palette.text)
        }
        HorizontalDivider(color = palette.accent.copy(alpha = .14f))
        Text("أدوات التطبيق", color = palette.accent, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        OutlinedButton(onClick = onOpenWidgetStudio, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Default.Widgets, contentDescription = null)
            Spacer(Modifier.padding(horizontal = 4.dp))
            Text("استوديو الودجات", color = palette.text)
        }
        OutlinedButton(onClick = onOpenQuranReader, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Default.Book, contentDescription = null)
            Spacer(Modifier.padding(horizontal = 4.dp))
            Text("المصحف الشريف والتفسير", color = palette.text)
        }
    }
}
