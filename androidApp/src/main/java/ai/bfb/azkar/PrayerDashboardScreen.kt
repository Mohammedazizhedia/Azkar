package ai.bfb.azkar

import ai.bfb.azkar.data.widget.SharedPreferencesPrayerDashboardRepository
import ai.bfb.azkar.domain.widget.*
import java.time.LocalDate
import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.delay
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext

@Composable
internal fun PrayerDashboardScreen(
    background: Color, surface: Color, accent: Color, text: Color, muted: Color,
    onBack: () -> Unit, onOpenSetup: () -> Unit, cardCornerRadius: Float
) {
    val context = LocalContext.current
    val repository = remember(context) { SharedPreferencesPrayerDashboardRepository(context.applicationContext) }
    val settingsResult = remember(repository) { runCatching { repository.load() } }
    val settings = settingsResult.getOrNull()
    val settingsError = settingsResult.exceptionOrNull()?.message
    var clock by remember { mutableLongStateOf(System.currentTimeMillis()) }
    BackHandler(onBack = onBack)
    LaunchedEffect(Unit) {
        while (true) {
            clock = System.currentTimeMillis()
            delay(1_000)
        }
    }
    val now = remember(settings, clock) {
        settings?.let {
            // Prayer calculations follow the device time zone, including DST and travel changes.
            runCatching { Instant.ofEpochMilli(clock).atZone(ZoneId.systemDefault()) }.getOrNull()
        }
    }
    val scheduleResult = remember(settings, now?.toLocalDate()) {
        runCatching {
            val config = requireNotNull(settings) { "لم يتم إعداد مواقيت الصلاة بعد." }
            val date = requireNotNull(now?.toLocalDate())
            val today = prayerTimesFor(config, date)
            val tomorrow = prayerTimesFor(config, date.plusDays(1))
            today to tomorrow
        }
    }
    val current = if (now != null && scheduleResult.isSuccess) {
        val (today, tomorrow) = scheduleResult.getOrThrow()
        Triple(now, today, PrayerCountdownCalculator.nextPrayer(now, today, tomorrow))
    } else null
    val formatter = DateTimeFormatter.ofPattern(
        if (settings?.use24HourClock == false) "hh:mm a" else "HH:mm", Locale("ar", "EG")
    )
    Column(Modifier.fillMaxSize().background(background).padding(horizontal = AzkarDesignTokens.SCREEN_HORIZONTAL_PADDING_DP.dp)) {
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "رجوع", tint = text) }
            Column(Modifier.weight(1f)) {
                Text("الصلاة والقبلة", color = text, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                Text("لوحة يومية مستقلة لمواقيت الصلاة", color = muted, fontSize = 12.sp)
            }
        }
        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(bottom = 28.dp)) {
            if (settings == null || current == null) {
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = surface), shape = RoundedCornerShape(cardCornerRadius.coerceIn(8f, 30f).dp)) {
                        Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("ابدأ بإعداد مواقيت الصلاة", color = text, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                            Text(settingsError ?: scheduleResult.exceptionOrNull()?.message ?: "اختر جدولًا يدويًا أو أدخل إحداثيات الموقع وطريقة الحساب.", color = muted, fontSize = 13.sp)
                            Button(onClick = onOpenSetup, modifier = Modifier.fillMaxWidth()) { Text("فتح إعدادات المواقيت") }
                        }
                    }
                }
            } else {
                val now = current.first
                val today = current.second
                val next = current.third
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = surface), shape = RoundedCornerShape(AzkarDesignTokens.STANDARD_CARD_RADIUS_DP.dp)) {
                        Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(settings?.locationLabel.orEmpty(), color = muted, fontSize = 12.sp)
                            Text("التوقيت المحلي للجهاز: " + now.zone.id, color = muted, fontSize = 11.sp)
                            Text(ArabicDashboardDate.weekday(now.toLocalDate()), color = text, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                            Text(ArabicDashboardDate.gregorian(now.toLocalDate()), color = text, fontSize = 16.sp)
                            Text("هـ " + ArabicDashboardDate.hijriUmmAlQura(now.toLocalDate()), color = muted, fontSize = 13.sp)
                            HorizontalDivider(color = muted.copy(alpha = .22f))
                            Text("الصلاة القادمة", color = muted, fontSize = 12.sp)
                            Text(next.name.arabicLabel, color = accent, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                            Text(next.at.format(formatter), color = text, fontSize = 30.sp, fontWeight = FontWeight.Bold)
                            val seconds = next.remaining.seconds.coerceAtLeast(0)
                            val remaining = (seconds / 3600).toString() + " ساعة و" + ((seconds % 3600) / 60) + " دقيقة و" + (seconds % 60) + " ثانية"
                            Text("متبقي " + remaining, color = muted, fontSize = 13.sp)
                        }
                    }
                }
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = surface), shape = RoundedCornerShape(AzkarDesignTokens.STANDARD_CARD_RADIUS_DP.dp)) {
                        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("مواقيت اليوم", color = text, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                            PrayerName.values().forEach { prayer ->
                                Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(prayer.arabicLabel, color = text, fontSize = 15.sp)
                                    Text(today.prayerTime(prayer).format(formatter), color = accent, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                                }
                                if (prayer != PrayerName.ISHA) HorizontalDivider(color = muted.copy(alpha = .16f))
                            }
                        }
                    }
                }
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = surface), shape = RoundedCornerShape(AzkarDesignTokens.STANDARD_CARD_RADIUS_DP.dp)) {
                        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("اتجاه القبلة", color = text, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                            val config = settings
                            val coords = if (config?.latitude != null && config.longitude != null) PrayerCoordinates(config.latitude, config.longitude) else null
                            if (coords == null) Text("أضف إحداثيات موقعك يدويًا من إعدادات المواقيت لحساب اتجاه القبلة.", color = muted, fontSize = 13.sp)
                            else QiblaCompass(
                                qiblaBearing = QiblaBearingCalculator.bearingFrom(coords),
                                coordinates = coords,
                                accent = accent,
                                text = text,
                                muted = muted
                            )
                        }
                    }
                }
                item {
                    Text(
                        if (settings?.source == PrayerTimeSource.CALCULATED)
                            "المواقيت محسوبة دون اتصال، وهي تقديرية ويجب مطابقتها مع الجهة الرسمية المحلية. " + today.sourceLabel
                        else "المواقيت من الجدول اليدوي الذي أدخلته. راجعها دوريًا مع الجهة الرسمية المحلية.",
                        color = muted, fontSize = 11.sp
                    )
                    OutlinedButton(onClick = onOpenSetup, modifier = Modifier.fillMaxWidth()) { Text("تعديل الموقع وطريقة الحساب والمواقيت") }
                }
            }
        }
    }
}

private fun prayerTimesFor(config: PrayerDashboardPreferences, date: LocalDate): PrayerTimesDay {
    if (config.source == PrayerTimeSource.CALCULATED) {
        return PrayerTimeCalculator.calculate(
            date, ZoneId.of(config.timeZoneId),
            PrayerCoordinates(requireNotNull(config.latitude), requireNotNull(config.longitude)),
            config.calculationMethod, config.asrMethod, config.highLatitudeRule, config.minuteAdjustments
        )
    }
    return PrayerTimesDay(
        date, LocalTime.parse(requireNotNull(config.manualFajr)),
        LocalTime.parse(requireNotNull(config.manualSunrise)), LocalTime.parse(requireNotNull(config.manualDhuhr)),
        LocalTime.parse(requireNotNull(config.manualAsr)), LocalTime.parse(requireNotNull(config.manualMaghrib)),
        LocalTime.parse(requireNotNull(config.manualIsha)), "جدول يدوي • " + config.locationLabel
    )
}
