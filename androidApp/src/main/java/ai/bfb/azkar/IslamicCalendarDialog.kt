package ai.bfb.azkar

import ai.bfb.azkar.data.widget.SharedPreferencesPrayerDashboardRepository
import ai.bfb.azkar.domain.calendar.IslamicCalendarDay
import ai.bfb.azkar.domain.calendar.IslamicCalendarEngine
import ai.bfb.azkar.domain.calendar.IslamicCalendarEvent
import ai.bfb.azkar.domain.widget.PrayerCoordinates
import ai.bfb.azkar.domain.widget.PrayerName
import ai.bfb.azkar.domain.widget.PrayerTimeCalculator
import ai.bfb.azkar.domain.widget.PrayerTimeSource
import ai.bfb.azkar.domain.widget.PrayerTimesDay
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.platform.LocalContext
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
internal fun IslamicCalendarDialog(
    palette: Palette,
    initialDate: LocalDate,
    initialOffsetDays: Int,
    onOffsetChanged: (Int) -> Unit,
    onDismiss: () -> Unit,
    onUseDate: (LocalDate) -> Unit
) {
    val context = LocalContext.current
    val prayerRepository = remember(context) {
        SharedPreferencesPrayerDashboardRepository(context.applicationContext)
    }
    val prayerSettingsResult = remember(prayerRepository) {
        runCatching { prayerRepository.load() }
    }
    val prayerSettings = prayerSettingsResult.getOrNull()
    var selectedDate by remember(initialDate) { mutableStateOf(initialDate) }
    var offsetDays by remember(initialOffsetDays) { mutableIntStateOf(initialOffsetDays) }
    var visibleMonth by remember(initialDate, initialOffsetDays) {
        mutableStateOf(IslamicCalendarEngine.monthFor(initialDate, initialOffsetDays))
    }
    val month = remember(visibleMonth, offsetDays) {
        IslamicCalendarEngine.month(visibleMonth.first, visibleMonth.second, offsetDays)
    }
    val prayerTimes = remember(selectedDate, prayerSettings, prayerSettingsResult.exceptionOrNull()) {
        runCatching {
            val config = requireNotNull(prayerSettings) {
                "اضبط موقع وطريقة مواقيت الصلاة أولاً من شاشة الصلاة."
            }
            val zone = ZoneId.of(config.timeZoneId)
            if (config.source == PrayerTimeSource.CALCULATED) {
                PrayerTimeCalculator.calculate(
                    selectedDate,
                    zone,
                    PrayerCoordinates(requireNotNull(config.latitude), requireNotNull(config.longitude)),
                    config.calculationMethod,
                    config.asrMethod,
                    config.highLatitudeRule,
                    config.minuteAdjustments
                )
            } else {
                require(selectedDate == LocalDate.now(zone)) {
                    "الجدول اليدوي المحفوظ لا يحتوي على مواقيت تاريخية أو مستقبلية. اختر طريقة الحساب من إعدادات الصلاة لعرض مواقيت أي يوم."
                }
                PrayerTimesDay(
                    selectedDate,
                    java.time.LocalTime.parse(requireNotNull(config.manualFajr)),
                    java.time.LocalTime.parse(requireNotNull(config.manualSunrise)),
                    java.time.LocalTime.parse(requireNotNull(config.manualDhuhr)),
                    java.time.LocalTime.parse(requireNotNull(config.manualAsr)),
                    java.time.LocalTime.parse(requireNotNull(config.manualMaghrib)),
                    java.time.LocalTime.parse(requireNotNull(config.manualIsha)),
                    "جدول يدوي • ${config.locationLabel}"
                )
            }
        }
    }
    val event = IslamicCalendarEngine.eventFor(selectedDate, offsetDays)
    val hijriLabel = IslamicCalendarEngine.hijriDateLabel(selectedDate, offsetDays)
    val gregorianLabel = selectedDate.format(DateTimeFormatter.ofPattern("EEEE d MMMM yyyy", Locale("ar", "EG")))
    val weekdays = listOf("السبت", "الأحد", "الاثنين", "الثلاثاء", "الأربعاء", "الخميس", "الجمعة")
    val today = runCatching {
        val zone = prayerSettings?.let { ZoneId.of(it.timeZoneId) } ?: ZoneId.systemDefault()
        LocalDate.now(zone)
    }.getOrDefault(LocalDate.now())

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(.98f).fillMaxHeight(.96f),
            shape = RoundedCornerShape(24.dp),
            color = palette.background,
            border = BorderStroke(1.dp, palette.accent.copy(alpha = .28f))
        ) {
            Column(
                modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("التقويم الهجري", color = palette.text, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                        Text("تقويم محلي قابل للتصحيح حسب رؤية الهلال", color = palette.muted, fontSize = 10.sp)
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "إغلاق", tint = palette.text)
                    }
                }

                Surface(shape = RoundedCornerShape(18.dp), color = palette.surface) {
                    Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = {
                                visibleMonth = IslamicCalendarEngine.shiftMonth(visibleMonth.first, visibleMonth.second, -1)
                            }) { Icon(Icons.Default.ArrowForward, contentDescription = "الشهر السابق", tint = palette.text) }
                            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    "${IslamicCalendarEngine.monthNames[month.hijriMonth - 1]} ${month.hijriYear} هـ",
                                    color = palette.text,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                val first = month.days.first().gregorianDate
                                val last = month.days.last().gregorianDate
                                Text(
                                    "${first.format(DateTimeFormatter.ofPattern("d MMM", Locale("ar", "EG")))} – ${last.format(DateTimeFormatter.ofPattern("d MMM yyyy", Locale("ar", "EG")))}",
                                    color = palette.muted,
                                    fontSize = 9.sp
                                )
                            }
                            IconButton(onClick = {
                                visibleMonth = IslamicCalendarEngine.shiftMonth(visibleMonth.first, visibleMonth.second, 1)
                            }) { Icon(Icons.Default.ArrowBack, contentDescription = "الشهر التالي", tint = palette.text) }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("تصحيح بداية الشهر", color = palette.muted, fontSize = 10.sp, modifier = Modifier.weight(1f))
                            IconButton(
                                enabled = offsetDays > -2,
                                onClick = {
                                    offsetDays -= 1
                                    onOffsetChanged(offsetDays)
                                    visibleMonth = IslamicCalendarEngine.monthFor(selectedDate, offsetDays)
                                }
                            ) { Icon(Icons.Default.Remove, contentDescription = "إنقاص يوم", tint = palette.text) }
                            Text("${if (offsetDays > 0) "+" else ""}${offsetDays} يوم", color = palette.accent, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            IconButton(
                                enabled = offsetDays < 2,
                                onClick = {
                                    offsetDays += 1
                                    onOffsetChanged(offsetDays)
                                    visibleMonth = IslamicCalendarEngine.monthFor(selectedDate, offsetDays)
                                }
                            ) { Icon(Icons.Default.Add, contentDescription = "زيادة يوم", tint = palette.text) }
                            TextButton(onClick = {
                                selectedDate = today
                                visibleMonth = IslamicCalendarEngine.monthFor(today, offsetDays)
                            }) {
                                Icon(Icons.Default.Today, contentDescription = null, modifier = Modifier.size(14.dp))
                                Text("اليوم", fontSize = 10.sp)
                            }
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                            weekdays.forEach { label ->
                                Text(label, modifier = Modifier.weight(1f), color = palette.muted, textAlign = TextAlign.Center, fontSize = 8.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                        val cells: List<IslamicCalendarDay?> =
                            List(month.leadingEmptyCells) { null } + month.days
                        val weeks = cells.chunked(7).map { week ->
                            week + List(7 - week.size) { null }
                        }
                        weeks.forEach { week ->
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                week.forEach { day ->
                                    if (day == null) {
                                        Spacer(Modifier.weight(1f).height(51.dp))
                                    } else {
                                        val isSelected = day.gregorianDate == selectedDate
                                        val isEid = day.event == IslamicCalendarEvent.EID_FITR ||
                                            day.event == IslamicCalendarEvent.EID_ADHA
                                        val tint = when {
                                            isSelected -> palette.accent
                                            isEid -> palette.accent.copy(alpha = .18f)
                                            day.event != IslamicCalendarEvent.NONE -> palette.accent.copy(alpha = .10f)
                                            day.isFriday -> palette.accent.copy(alpha = .16f)
                                            day.isMondayOrThursday -> palette.muted.copy(alpha = .12f)
                                            else -> palette.surface
                                        }
                                        Column(
                                            modifier = Modifier.weight(1f).height(51.dp)
                                                .clip(RoundedCornerShape(9.dp))
                                                .background(tint)
                                                .border(
                                                    if (isSelected) 1.5.dp else .5.dp,
                                                    if (isSelected) palette.accent else palette.muted.copy(alpha = .16f),
                                                    RoundedCornerShape(9.dp)
                                                )
                                                .clickable {
                                                    selectedDate = day.gregorianDate
                                                }.padding(vertical = 3.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Center
                                        ) {
                                            Text(
                                                day.hijriDay.toString(),
                                                color = if (isSelected) palette.onAccent else palette.text,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                day.gregorianDate.dayOfMonth.toString(),
                                                color = if (isSelected) palette.onAccent.copy(alpha = .8f) else palette.muted,
                                                fontSize = 8.sp
                                            )
                                            val marker = when {
                                                isEid -> "عيد"
                                                day.event == IslamicCalendarEvent.ARAFAH -> "عرفة"
                                                day.event == IslamicCalendarEvent.TASHREEQ -> "تشريق"
                                                day.isFriday -> "جمعة"
                                                day.isMondayOrThursday -> "صوم"
                                                day.event == IslamicCalendarEvent.FIRST_TEN_DHUL_HIJJAH -> "عشر"
                                                day.event == IslamicCalendarEvent.RAMADAN -> "رمضان"
                                                day.event == IslamicCalendarEvent.ASHURA -> "عاشوراء"
                                                else -> ""
                                            }
                                            if (marker.isNotEmpty()) {
                                                Text(marker, color = if (isSelected) palette.onAccent else palette.accent, fontSize = 7.sp, maxLines = 1)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        Text(
                            "الرقم الكبير: هجري • الرقم الصغير: ميلادي. الجمعة والاثنين والخميس مميزة تلقائياً.",
                            color = palette.muted,
                            fontSize = 9.sp
                        )
                    }
                }

                Surface(shape = RoundedCornerShape(18.dp), color = palette.surface) {
                    Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        Text(hijriLabel, color = palette.accent, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        Text(gregorianLabel, color = palette.text, fontSize = 11.sp)
                        if (event != IslamicCalendarEvent.NONE) {
                            Text(event.arabicLabel, color = palette.accent, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        }
                        if (selectedDate.dayOfWeek == java.time.DayOfWeek.FRIDAY) {
                            Text("يوم الجمعة", color = palette.accent, fontSize = 10.sp)
                        } else if (selectedDate.dayOfWeek == java.time.DayOfWeek.MONDAY ||
                            selectedDate.dayOfWeek == java.time.DayOfWeek.THURSDAY) {
                            Text("من أيام صيام الاثنين والخميس", color = palette.accent, fontSize = 10.sp)
                        }
                        HorizontalDivider(color = palette.muted.copy(alpha = .2f))
                        Text("مواقيت الصلاة لهذا اليوم", color = palette.text, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        when {
                            prayerSettingsResult.isFailure -> Text(
                                "تعذر قراءة إعدادات الصلاة: ${prayerSettingsResult.exceptionOrNull()?.message}",
                                color = MaterialTheme.colorScheme.error,
                                fontSize = 10.sp
                            )
                            prayerTimes.isSuccess -> {
                                val times = prayerTimes.getOrThrow()
                                val formatter = DateTimeFormatter.ofPattern(
                                    if (prayerSettings?.use24HourClock == false) "h:mm a" else "HH:mm",
                                    Locale("ar", "EG")
                                )
                                listOf(
                                    PrayerName.FAJR, PrayerName.SUNRISE, PrayerName.DHUHR,
                                    PrayerName.ASR, PrayerName.MAGHRIB, PrayerName.ISHA
                                ).forEach { prayer ->
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(prayer.arabicLabel, color = palette.text, fontSize = 11.sp, modifier = Modifier.weight(1f))
                                        Text(times.prayerTime(prayer).format(formatter), color = palette.accent, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                                Text(
                                    "${prayerSettings?.locationLabel.orEmpty()} • ${times.sourceLabel}",
                                    color = palette.muted,
                                    fontSize = 9.sp
                                )
                                if (prayerSettings?.source == PrayerTimeSource.CALCULATED) {
                                    Text("الحساب تقديري وفق طريقة الحساب المضبوطة؛ راجع الجهة الرسمية المحلية.", color = palette.muted, fontSize = 9.sp)
                                }
                            }
                            else -> Text(
                                prayerTimes.exceptionOrNull()?.message ?: "لا تتوفر مواقيت لهذا التاريخ.",
                                color = palette.muted,
                                fontSize = 10.sp
                            )
                        }
                    }
                }

                Button(
                    onClick = { onUseDate(selectedDate) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = palette.accent)
                ) {
                    Text("استخدام هذا التاريخ في خطة اليوم", color = palette.onAccent)
                }
            }
        }
    }
}
