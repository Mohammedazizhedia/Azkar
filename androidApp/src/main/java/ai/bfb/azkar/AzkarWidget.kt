package ai.bfb.azkar

import android.content.Context
import ai.bfb.azkar.data.widget.SharedPreferencesDashboardWidgetConfigRepository
import ai.bfb.azkar.data.widget.SharedPreferencesPrayerDashboardRepository
import ai.bfb.azkar.data.widget.SharedPreferencesWidgetContentLibrary
import ai.bfb.azkar.domain.widget.ArabicDashboardDate
import ai.bfb.azkar.domain.widget.DashboardWidgetConfig
import ai.bfb.azkar.domain.widget.DashboardWidgetElement
import ai.bfb.azkar.domain.widget.DashboardWidgetLayout
import ai.bfb.azkar.domain.widget.DashboardWidgetTheme
import ai.bfb.azkar.domain.widget.PrayerCountdownCalculator
import ai.bfb.azkar.domain.widget.PrayerDashboardPreferences
import ai.bfb.azkar.domain.widget.PrayerTimeSource
import ai.bfb.azkar.domain.widget.PrayerTimesDay
import ai.bfb.azkar.domain.widget.PrayerName
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.defaultWeight
import androidx.glance.layout.padding
import androidx.glance.layout.height
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class WidgetPalette(val background: Color, val foreground: Color, val accent: Color, val muted: Color)

private fun DashboardWidgetTheme.toWidgetPalette(): WidgetPalette = when (this) {
    DashboardWidgetTheme.LIGHT, DashboardWidgetTheme.PEARL_SAGE,
    DashboardWidgetTheme.SERENE_GRAY, DashboardWidgetTheme.SOFT_BEIGE,
    DashboardWidgetTheme.SAGE_HARMONY, DashboardWidgetTheme.MIST_AQUA,
    DashboardWidgetTheme.DAWN_SANDSTONE, DashboardWidgetTheme.DUNE_WARMTH -> WidgetPalette(
        Color(0xFFF7F4EC), Color(0xFF18211F), Color(0xFF52665E), Color(0xFF59665F)
    )
    DashboardWidgetTheme.MOONLIT_INDIGO, DashboardWidgetTheme.DESERT_NIGHT,
    DashboardWidgetTheme.OBSIDIAN_HALO, DashboardWidgetTheme.TWILIGHT_PLUM,
    DashboardWidgetTheme.TWILIGHT_LAVENDER -> WidgetPalette(
        Color(0xFF171C2A), Color(0xFFF4F1F7), Color(0xFFB8A1D1), Color(0xFFC5C5D0)
    )
    DashboardWidgetTheme.EVENING_ROSE, DashboardWidgetTheme.DUSTY_ROSE -> WidgetPalette(
        Color(0xFF2B2025), Color(0xFFFFF2F1), Color(0xFFE5A9AE), Color(0xFFD5C1C4)
    )
    DashboardWidgetTheme.JADE_HORIZON, DashboardWidgetTheme.EMERALD_SANCTUARY -> WidgetPalette(
        Color(0xFF102A27), Color(0xFFF7F4EC), Color(0xFFD6B779), Color(0xFFB8C8BF)
    )
    DashboardWidgetTheme.FOLLOW_APP, DashboardWidgetTheme.DARK -> WidgetPalette(
        Color(0xFF102A27), Color(0xFFF7F4EC), Color(0xFFD6B779), Color(0xFFB8C8BF)
    )
}

private fun PrayerDashboardPreferences.toSchedule(date: LocalDate): PrayerTimesDay? {
    if (source != PrayerTimeSource.MANUAL) return null
    return runCatching {
        PrayerTimesDay(
            date = date,
            fajr = LocalTime.parse(requireNotNull(manualFajr)),
            sunrise = LocalTime.parse(requireNotNull(manualSunrise)),
            dhuhr = LocalTime.parse(requireNotNull(manualDhuhr)),
            asr = LocalTime.parse(requireNotNull(manualAsr)),
            maghrib = LocalTime.parse(requireNotNull(manualMaghrib)),
            isha = LocalTime.parse(requireNotNull(manualIsha)),
            sourceLabel = "جدول يدوي"
        )
    }.getOrNull()
}

class AzkarWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val appWidgetId = runCatching { GlanceAppWidgetManager(context).getAppWidgetId(id) }.getOrNull()
        val config = appWidgetId?.let {
            runCatching { SharedPreferencesDashboardWidgetConfigRepository(context).load(it) }.getOrNull()
        } ?: appWidgetId?.let { DashboardWidgetConfig(appWidgetId = it) }
        val contentItems = runCatching { SharedPreferencesWidgetContentLibrary(context).loadAll() }
            .getOrDefault(emptyList())
        val prayerSettings = runCatching { SharedPreferencesPrayerDashboardRepository(context).load() }.getOrNull()
        val zone = runCatching { ZoneId.of(prayerSettings?.timeZoneId ?: ZoneId.systemDefault().id) }
            .getOrDefault(ZoneId.systemDefault())
        val now = ZonedDateTime.now(zone)
        val today = now.toLocalDate()
        val todaySchedule = prayerSettings?.toSchedule(today)
        val tomorrowSchedule = prayerSettings?.toSchedule(today.plusDays(1))
        val nextPrayer = if (todaySchedule != null && tomorrowSchedule != null) {
            runCatching { PrayerCountdownCalculator.nextPrayer(now, todaySchedule, tomorrowSchedule) }.getOrNull()
        } else null
        val palette = (config?.theme ?: DashboardWidgetTheme.FOLLOW_APP).toWidgetPalette()
        val elements = config?.elements ?: listOf(
            DashboardWidgetElement.ARABIC_WEEKDAY,
            DashboardWidgetElement.CLOCK,
            DashboardWidgetElement.GREGORIAN_DATE
        )
        val fontSize = when (config?.layout ?: DashboardWidgetLayout.STANDARD) {
            DashboardWidgetLayout.COMPACT -> 10
            DashboardWidgetLayout.STANDARD -> 12
            DashboardWidgetLayout.EXPANDED -> 14
        }
        val clockPattern = when {
            config?.showSeconds == true && prayerSettings?.use24HourClock != false -> "HH:mm:ss"
            config?.showSeconds == true -> "h:mm:ss a"
            prayerSettings?.use24HourClock == false -> "h:mm a"
            else -> "HH:mm"
        }
        val clockFormatter = DateTimeFormatter.ofPattern(clockPattern, Locale("ar", "EG"))
        val selectedTexts = config?.selectedContentIds.orEmpty()
            .mapNotNull { selectedId -> contentItems.firstOrNull { it.id == selectedId } }

        provideContent {
            Column(
                modifier = GlanceModifier.fillMaxSize()
                    .background(ColorProvider(palette.background))
                    .padding(if (config?.layout == DashboardWidgetLayout.COMPACT) 9.dp else 13.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                elements.forEach { element ->
                    when (element) {
                        DashboardWidgetElement.ARABIC_WEEKDAY -> Text(
                            ArabicDashboardDate.weekday(today),
                            style = TextStyle(color = ColorProvider(palette.accent), fontSize = (fontSize + 1).sp)
                        )
                        DashboardWidgetElement.CLOCK -> Text(
                            clockFormatter.format(now),
                            style = TextStyle(color = ColorProvider(palette.foreground), fontSize = (fontSize + 7).sp)
                        )
                        DashboardWidgetElement.GREGORIAN_DATE -> Text(
                            ArabicDashboardDate.gregorian(today, config?.useArabicDigits ?: true),
                            style = TextStyle(color = ColorProvider(palette.muted), fontSize = fontSize.sp)
                        )
                        DashboardWidgetElement.HIJRI_DATE -> Text(
                            runCatching {
                                ArabicDashboardDate.hijriUmmAlQura(today, config?.hijriAdjustmentDays ?: 0)
                            }.getOrDefault("التاريخ الهجري غير متاح"),
                            style = TextStyle(color = ColorProvider(palette.muted), fontSize = fontSize.sp)
                        )
                        DashboardWidgetElement.PRAYER_TIMES -> {
                            if (todaySchedule == null) {
                                Text("أضف جدول الصلاة اليدوي من استوديو الويدجت", style = TextStyle(color = ColorProvider(palette.muted), fontSize = fontSize.sp))
                            } else {
                                listOf(
                                    PrayerName.FAJR, PrayerName.SUNRISE, PrayerName.DHUHR,
                                    PrayerName.ASR, PrayerName.MAGHRIB, PrayerName.ISHA
                                ).chunked(3).forEach { group ->
                                    Row(modifier = GlanceModifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                                        group.forEach { name ->
                                            Text(
                                                "${name.arabicLabel} ${todaySchedule.prayerTime(name).format(DateTimeFormatter.ofPattern("HH:mm"))}",
                                                modifier = GlanceModifier.defaultWeight().padding(horizontal = 2.dp),
                                                style = TextStyle(color = ColorProvider(palette.foreground), fontSize = (fontSize - 1).coerceAtLeast(8).sp)
                                            )
                                        }
                                    }
                                }
                                Text(todaySchedule.sourceLabel, style = TextStyle(color = ColorProvider(palette.muted), fontSize = 8.sp))
                            }
                        }
                        DashboardWidgetElement.NEXT_PRAYER -> Text(
                            nextPrayer?.let { "الصلاة القادمة: ${it.name.arabicLabel}" } ?: "الصلاة القادمة: أكمل إعداد الجدول",
                            style = TextStyle(color = ColorProvider(palette.accent), fontSize = fontSize.sp)
                        )
                        DashboardWidgetElement.COUNTDOWN -> Text(
                            nextPrayer?.let {
                                val totalMinutes = it.remaining.toMinutes().coerceAtLeast(0)
                                "المتبقي: ${totalMinutes / 60} س ${totalMinutes % 60} د"
                            } ?: "العدّ التنازلي غير متاح",
                            style = TextStyle(color = ColorProvider(palette.foreground), fontSize = fontSize.sp)
                        )
                        DashboardWidgetElement.SELECTED_TEXT -> {
                            if (selectedTexts.isEmpty()) {
                                Text("اختر نصًا من استوديو الويدجت", style = TextStyle(color = ColorProvider(palette.muted), fontSize = fontSize.sp))
                            } else {
                                selectedTexts.forEach { item ->
                                    Spacer(GlanceModifier.height(3.dp))
                                    if (item.title.isNotBlank()) Text(
                                        item.title,
                                        style = TextStyle(color = ColorProvider(palette.accent), fontSize = (fontSize - 1).coerceAtLeast(8).sp)
                                    )
                                    Text(
                                        item.body,
                                        style = TextStyle(color = ColorProvider(palette.foreground), fontSize = fontSize.sp)
                                    )
                                    item.sourceOrReference?.let {
                                        Text(it, style = TextStyle(color = ColorProvider(palette.muted), fontSize = 8.sp))
                                    }
                                }
                            }
                        }
                    }
                    Spacer(GlanceModifier.height(4.dp))
                }
                if (config == null) {
                    Text("افتح استوديو الويدجت لتخصيص هذه اللوحة", style = TextStyle(color = ColorProvider(palette.muted), fontSize = 9.sp))
                }
            }
        }
    }
}
