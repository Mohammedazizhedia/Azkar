package ai.bfb.azkar

import android.content.Context
import ai.bfb.azkar.data.widget.SharedPreferencesDashboardWidgetConfigRepository
import ai.bfb.azkar.data.widget.SharedPreferencesPrayerDashboardRepository
import ai.bfb.azkar.data.widget.SharedPreferencesWidgetContentLibrary
import ai.bfb.azkar.data.settings.SharedPreferencesSettingsRepository
import ai.bfb.azkar.domain.settings.AppearanceMode
import ai.bfb.azkar.domain.settings.ThemeId
import ai.bfb.azkar.domain.widget.ArabicDashboardDate
import ai.bfb.azkar.domain.widget.DashboardWidgetConfig
import ai.bfb.azkar.domain.widget.DashboardWidgetElement
import ai.bfb.azkar.domain.widget.DashboardWidgetLayout
import ai.bfb.azkar.domain.widget.DashboardWidgetTheme
import ai.bfb.azkar.domain.widget.PrayerCountdownCalculator
import ai.bfb.azkar.domain.widget.PrayerDashboardPreferences
import ai.bfb.azkar.domain.widget.PrayerTimeSource
import ai.bfb.azkar.domain.widget.PrayerTimesDay
import ai.bfb.azkar.domain.widget.PrayerTimeCalculator
import ai.bfb.azkar.domain.widget.PrayerCoordinates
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

private fun ThemeId.toDashboardTheme(): DashboardWidgetTheme = when (this) {
    ThemeId.EMERALD_SANCTUARY -> DashboardWidgetTheme.EMERALD_SANCTUARY
    ThemeId.MOONLIT_INDIGO -> DashboardWidgetTheme.MOONLIT_INDIGO
    ThemeId.DAWN_SANDSTONE -> DashboardWidgetTheme.DAWN_SANDSTONE
    ThemeId.JADE_HORIZON -> DashboardWidgetTheme.JADE_HORIZON
    ThemeId.OBSIDIAN_HALO -> DashboardWidgetTheme.OBSIDIAN_HALO
    ThemeId.PEARL_AND_SAGE -> DashboardWidgetTheme.PEARL_SAGE
    ThemeId.TWILIGHT_PLUM -> DashboardWidgetTheme.TWILIGHT_PLUM
    ThemeId.DESERT_NIGHT -> DashboardWidgetTheme.DESERT_NIGHT
    ThemeId.SAGE_HARMONY -> DashboardWidgetTheme.SAGE_HARMONY
    ThemeId.EVENING_ROSE -> DashboardWidgetTheme.EVENING_ROSE
    ThemeId.SERENE_GRAY -> DashboardWidgetTheme.SERENE_GRAY
    ThemeId.SOFT_BEIGE -> DashboardWidgetTheme.SOFT_BEIGE
    ThemeId.TWILIGHT_LAVENDER -> DashboardWidgetTheme.TWILIGHT_LAVENDER
    ThemeId.DUSTY_ROSE -> DashboardWidgetTheme.DUSTY_ROSE
    ThemeId.DUNE_WARMTH -> DashboardWidgetTheme.DUNE_WARMTH
    ThemeId.MIST_AQUA -> DashboardWidgetTheme.MIST_AQUA
}

private fun DashboardWidgetTheme.toWidgetPalette(): WidgetPalette = when (this) {
    DashboardWidgetTheme.FOLLOW_APP, DashboardWidgetTheme.EMERALD_SANCTUARY -> WidgetPalette(
        Color(0xFF102A27), Color(0xFFF7F4EC), Color(0xFFD6B779), Color(0xFFB8C8BF)
    )
    DashboardWidgetTheme.LIGHT -> WidgetPalette(
        Color(0xFFFFFFFF), Color(0xFF18211F), Color(0xFF8C7040), Color(0xFF66736C)
    )
    DashboardWidgetTheme.DARK, DashboardWidgetTheme.OBSIDIAN_HALO -> WidgetPalette(
        Color(0xFF111418), Color(0xFFF3F5F4), Color(0xFFB9C5C0), Color(0xFFA5AFAB)
    )
    DashboardWidgetTheme.MOONLIT_INDIGO -> WidgetPalette(
        Color(0xFF101827), Color(0xFFF3F5FA), Color(0xFF9CC7D8), Color(0xFFB8C3D2)
    )
    DashboardWidgetTheme.DAWN_SANDSTONE -> WidgetPalette(
        Color(0xFFF7F1E6), Color(0xFF29291F), Color(0xFF9A7843), Color(0xFF777568)
    )
    DashboardWidgetTheme.JADE_HORIZON -> WidgetPalette(
        Color(0xFF123D36), Color(0xFFF1F8F3), Color(0xFF9DD3B8), Color(0xFFB8D0C3)
    )
    DashboardWidgetTheme.PEARL_SAGE -> WidgetPalette(
        Color(0xFFF6F7F1), Color(0xFF25342D), Color(0xFF78917D), Color(0xFF6F7C73)
    )
    DashboardWidgetTheme.TWILIGHT_PLUM -> WidgetPalette(
        Color(0xFF271D31), Color(0xFFF7F0FA), Color(0xFFD0A9D9), Color(0xFFC9B8D0)
    )
    DashboardWidgetTheme.DESERT_NIGHT -> WidgetPalette(
        Color(0xFF252016), Color(0xFFFFF5DF), Color(0xFFE0B96D), Color(0xFFD2C4A6)
    )
    DashboardWidgetTheme.SAGE_HARMONY -> WidgetPalette(
        Color(0xFFE7EFE5), Color(0xFF25362B), Color(0xFF66866B), Color(0xFF66776A)
    )
    DashboardWidgetTheme.EVENING_ROSE -> WidgetPalette(
        Color(0xFF2B2025), Color(0xFFFFF2F1), Color(0xFFE5A9AE), Color(0xFFD5C1C4)
    )
    DashboardWidgetTheme.SERENE_GRAY -> WidgetPalette(
        Color(0xFFE7E9EC), Color(0xFF20262C), Color(0xFF657C8B), Color(0xFF606B73)
    )
    DashboardWidgetTheme.SOFT_BEIGE -> WidgetPalette(
        Color(0xFFF4EBDD), Color(0xFF332D25), Color(0xFF9B7954), Color(0xFF786B5C)
    )
    DashboardWidgetTheme.TWILIGHT_LAVENDER -> WidgetPalette(
        Color(0xFF27213A), Color(0xFFF7F0FA), Color(0xFFD5B6E8), Color(0xFFC9B8D0)
    )
    DashboardWidgetTheme.DUSTY_ROSE -> WidgetPalette(
        Color(0xFFF4E4E4), Color(0xFF3B292D), Color(0xFFB87582), Color(0xFF806B70)
    )
    DashboardWidgetTheme.DUNE_WARMTH -> WidgetPalette(
        Color(0xFFF0E1C7), Color(0xFF382E20), Color(0xFFAA7B3E), Color(0xFF78664F)
    )
    DashboardWidgetTheme.MIST_AQUA -> WidgetPalette(
        Color(0xFFE4F2EF), Color(0xFF1D3836), Color(0xFF438F88), Color(0xFF55736F)
    )
}
private fun String.withArabicDigits(enabled: Boolean): String {
    if (!enabled) return this
    val arabic = "٠١٢٣٤٥٦٧٨٩"
    return map { character ->
        if (character in '0'..'9') arabic[character - '0'] else character
    }.joinToString("")
}

private fun PrayerDashboardPreferences.toSchedule(date: LocalDate): PrayerTimesDay? = runCatching {
    when (source) {
        PrayerTimeSource.MANUAL -> PrayerTimesDay(
            date = date,
            fajr = LocalTime.parse(requireNotNull(manualFajr)),
            sunrise = LocalTime.parse(requireNotNull(manualSunrise)),
            dhuhr = LocalTime.parse(requireNotNull(manualDhuhr)),
            asr = LocalTime.parse(requireNotNull(manualAsr)),
            maghrib = LocalTime.parse(requireNotNull(manualMaghrib)),
            isha = LocalTime.parse(requireNotNull(manualIsha)),
            sourceLabel = "جدول يدوي"
        )
        PrayerTimeSource.CALCULATED -> PrayerTimeCalculator.calculate(
            date = date,
            zone = ZoneId.of(timeZoneId),
            coordinates = PrayerCoordinates(requireNotNull(latitude), requireNotNull(longitude)),
            method = calculationMethod,
            asrMethod = asrMethod,
            highLatitudeRule = highLatitudeRule
        )
    }
}.getOrNull()

class AzkarWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        WidgetRefreshWorker.ensureScheduled(context)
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
        val appSettings = runCatching { SharedPreferencesSettingsRepository(context).load() }.getOrNull()
        val explicitTheme = config?.theme?.takeIf { it != DashboardWidgetTheme.FOLLOW_APP }
        val resolvedTheme = explicitTheme ?: when (appSettings?.appearanceMode) {
            AppearanceMode.LIGHT -> DashboardWidgetTheme.LIGHT
            AppearanceMode.DARK -> DashboardWidgetTheme.DARK
            else -> appSettings?.themeId?.toDashboardTheme() ?: DashboardWidgetTheme.EMERALD_SANCTUARY
        }
        val palette = resolvedTheme.toWidgetPalette()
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
        val prayerTimeFormatter = DateTimeFormatter.ofPattern(
            if (prayerSettings?.use24HourClock != false) "HH:mm" else "h:mm a",
            Locale("ar", "EG")
        )
        val useArabicDigits = config?.useArabicDigits ?: true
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
                            clockFormatter.format(now).withArabicDigits(useArabicDigits),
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
                                Text("أكمل إعداد أوقات الصلاة من استوديو الويدجت", style = TextStyle(color = ColorProvider(palette.muted), fontSize = fontSize.sp))
                            } else {
                                listOf(
                                    PrayerName.FAJR, PrayerName.SUNRISE, PrayerName.DHUHR,
                                    PrayerName.ASR, PrayerName.MAGHRIB, PrayerName.ISHA
                                ).chunked(3).forEach { group ->
                                    Row(modifier = GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                        group.forEach { name ->
                                            Text(
                                                "${name.arabicLabel} ${todaySchedule.prayerTime(name).format(prayerTimeFormatter).withArabicDigits(useArabicDigits)}",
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
                                "المتبقي: ${(totalMinutes / 60).toString().withArabicDigits(useArabicDigits)} س ${(totalMinutes % 60).toString().withArabicDigits(useArabicDigits)} د"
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
