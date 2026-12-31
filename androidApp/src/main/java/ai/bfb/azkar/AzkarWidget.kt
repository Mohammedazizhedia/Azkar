package ai.bfb.azkar

import android.content.Context
import android.os.BatteryManager
import android.content.res.Configuration
import ai.bfb.azkar.data.prayer.SharedPreferencesPrayerAccountabilityRepository
import ai.bfb.azkar.domain.prayer.PrayerAccountabilityEngine
import ai.bfb.azkar.data.widget.SharedPreferencesDashboardWidgetConfigRepository
import ai.bfb.azkar.data.widget.SharedPreferencesPrayerDashboardRepository
import ai.bfb.azkar.data.widget.SharedPreferencesWidgetContentLibrary
import ai.bfb.azkar.data.quran.QuranOfflinePackageRepository
import ai.bfb.azkar.data.weather.MetNoWeatherRepository
import ai.bfb.azkar.domain.quran.QuranOfflinePackage
import ai.bfb.azkar.data.settings.SharedPreferencesSettingsRepository
import ai.bfb.azkar.data.counter.SharedPreferencesCounterProgressRepository
import ai.bfb.azkar.data.counter.OperationalDayCounterAggregateRepository
import ai.bfb.azkar.data.analytics.SharedPreferencesCounterActivityRepository
import ai.bfb.azkar.domain.CounterProgress
import ai.bfb.azkar.domain.analytics.CounterActivityEvent
import ai.bfb.azkar.domain.content.LocalContentRepository
import ai.bfb.azkar.domain.content.ContentPackageJsonCodec
import ai.bfb.azkar.domain.settings.AppearanceMode
import ai.bfb.azkar.domain.settings.ThemeId
import ai.bfb.azkar.domain.widget.ArabicDashboardDate
import ai.bfb.azkar.domain.calendar.IslamicCalendarEngine
import ai.bfb.azkar.domain.widget.DashboardWidgetConfig
import ai.bfb.azkar.domain.widget.toCanvasComposition
import ai.bfb.azkar.domain.widget.DashboardWidgetBackground
import ai.bfb.azkar.domain.widget.DashboardWidgetElement
import ai.bfb.azkar.domain.widget.DashboardWidgetLayout
import ai.bfb.azkar.domain.widget.DashboardWidgetTheme
import ai.bfb.azkar.domain.widget.WidgetCanvasElement
import ai.bfb.azkar.domain.widget.WidgetCanvasElementKind
import ai.bfb.azkar.domain.widget.WidgetCanvasLayoutEngine
import ai.bfb.azkar.domain.widget.distinctWidgetDhikrItemsByCanonicalId
import ai.bfb.azkar.domain.widget.widgetDhikrPlacementIdsByCanvasElement
import ai.bfb.azkar.domain.widget.WidgetContentRotation
import ai.bfb.azkar.domain.widget.WidgetContentKind
import ai.bfb.azkar.domain.widget.PrayerCountdownCalculator
import ai.bfb.azkar.domain.widget.PrayerDashboardPreferences
import ai.bfb.azkar.domain.widget.PrayerTimeSource
import ai.bfb.azkar.domain.widget.PrayerTimesDay
import ai.bfb.azkar.domain.widget.PrayerTimeCalculator
import ai.bfb.azkar.domain.widget.PrayerMinuteAdjustments
import ai.bfb.azkar.domain.widget.PrayerCoordinates
import ai.bfb.azkar.domain.widget.QiblaBearingCalculator
import ai.bfb.azkar.domain.widget.PrayerName
import java.io.File
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.glance.GlanceId
import androidx.glance.ImageProvider
import androidx.glance.Image
import androidx.glance.LocalContext
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.action.clickable
import androidx.glance.GlanceModifier
import androidx.glance.LocalSize
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.ContentScale
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.padding
import androidx.glance.layout.height
import androidx.glance.layout.width
import androidx.glance.text.Text as GlanceText
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private object WidgetQuranPackageCache {
    @Volatile private var cachedModified = -1L
    @Volatile private var cachedLength = -1L
    @Volatile private var cachedPackage: QuranOfflinePackage? = null

    @Synchronized
    fun load(context: Context): QuranOfflinePackage? {
        val file = File(context.filesDir, "quran/offline-hafs-package.zip")
        if (!file.isFile) {
            cachedModified = -1L
            cachedLength = -1L
            cachedPackage = null
            return null
        }
        val modified = file.lastModified()
        val length = file.length()
        if (cachedPackage != null && cachedModified == modified && cachedLength == length) return cachedPackage
        val loaded = runCatching { QuranOfflinePackageRepository(context.applicationContext).load() }.getOrNull()
        cachedModified = modified
        cachedLength = length
        cachedPackage = loaded
        return loaded
    }
}

private fun resolveWidgetQuranAyah(packageData: QuranOfflinePackage?, reference: String?): ai.bfb.azkar.domain.quran.QuranAyah? {
    if (packageData == null || reference == null || !reference.startsWith("quran:")) return null
    val parts = reference.removePrefix("quran:").split(':')
    if (parts.size != 2) return null
    val surah = parts[0].toIntOrNull()?.takeIf { it in 1..114 } ?: return null
    val ayah = parts[1].toIntOrNull()?.takeIf { it > 0 } ?: return null
    return packageData.ayahs.firstOrNull { it.surahNumber == surah && it.ayahNumber == ayah }
}

private data class WidgetFontSelection(val arabic: String?, val latin: String?)
private val LocalWidgetFontSelection = compositionLocalOf { WidgetFontSelection(null, null) }
private val LocalWidgetTextWidth = compositionLocalOf { 240.dp }

@Composable
private fun Text(text: String, modifier: GlanceModifier = GlanceModifier, style: TextStyle = TextStyle()) {
    val selection = LocalWidgetFontSelection.current
    val isArabic = text.any { char ->
        char.code in 0x0600..0x06FF || char.code in 0x0750..0x077F ||
            char.code in 0x08A0..0x08FF || char.code in 0xFB50..0xFDFF || char.code in 0xFE70..0xFEFF
    }
    val selectedPreset = if (isArabic) selection.arabic else selection.latin
    val context = LocalContext.current
    val customTypeface = if (text.length > 2) runCatching { AzkarFonts.widgetTypeface(context, selectedPreset) }.getOrNull() else null
    if (customTypeface != null) {
        val density = context.resources.displayMetrics.density
        val scaledDensity = context.resources.displayMetrics.scaledDensity
        val widthDp = LocalWidgetTextWidth.current
        val widthPx = (widthDp.value * density).toInt().coerceIn(48, 1600)
        val sizePx = ((style.fontSize?.value ?: 14f) * scaledDensity).toInt().coerceIn(10, 192)
        val color = runCatching { style.color.getColor(context).toArgb() }.getOrDefault(android.graphics.Color.WHITE)
        val bitmap = runCatching {
            WidgetBitmapTextRenderer.render(text, widthPx, sizePx, color, customTypeface)
        }.getOrNull()
        if (bitmap != null) {
            Image(
                provider = ImageProvider(bitmap),
                contentDescription = text,
                modifier = modifier.width(widthDp).height((bitmap.height / density).coerceAtLeast(1f).dp),
                contentScale = ContentScale.Fit
            )
        } else {
            GlanceText(text = text, modifier = modifier, style = style.copy(fontFamily = widgetGlanceFontFamily(selectedPreset, isArabic)))
        }
    } else {
        GlanceText(text = text, modifier = modifier, style = style.copy(fontFamily = widgetGlanceFontFamily(selectedPreset, isArabic)))
    }
}

private fun widgetLuminance(color: Color): Double {
    fun linear(channel: Float): Double {
        val value = channel.toDouble()
        return if (value <= 0.04045) value / 12.92 else Math.pow((value + 0.055) / 1.055, 2.4)
    }
    return 0.2126 * linear(color.red) + 0.7152 * linear(color.green) + 0.0722 * linear(color.blue)
}

private fun widgetContrastRatio(first: Color, second: Color): Double {
    val a = widgetLuminance(first)
    val b = widgetLuminance(second)
    return (maxOf(a, b) + 0.05) / (minOf(a, b) + 0.05)
}

private fun widgetSafeForeground(foreground: Color, background: Color, minimum: Double = 4.5): Color {
    if (widgetContrastRatio(foreground, background) >= minimum) return foreground
    val towardWhite = widgetLuminance(background) < 0.5
    for (step in 1..50) {
        val amount = step / 50f
        val candidate = if (towardWhite) Color(
            foreground.red + (1f - foreground.red) * amount,
            foreground.green + (1f - foreground.green) * amount,
            foreground.blue + (1f - foreground.blue) * amount,
            foreground.alpha
        ) else Color(
            foreground.red * (1f - amount),
            foreground.green * (1f - amount),
            foreground.blue * (1f - amount),
            foreground.alpha
        )
        if (widgetContrastRatio(candidate, background) >= minimum) return candidate
    }
    return if (towardWhite) Color.White else Color.Black
}

private data class WidgetPalette(val background: Color, val foreground: Color, val accent: Color, val muted: Color)

private fun elementsSafe(config: DashboardWidgetConfig?): List<DashboardWidgetElement> = config?.elements.orEmpty()

private data class LinkedDhikrWidgetData(
    val placementId: String,
    val title: String,
    val text: String,
    val count: Int,
    val target: Int,
    val isUnverified: Boolean,
    val canonicalDhikrId: String
)

private data class WidgetCounterRow(
    val dhikr: LinkedDhikrWidgetData,
    val planDate: LocalDate? = null,
    val canonicalId: String? = null,
    val progressContextId: String? = null
)

private fun loadLinkedDhikrWidgetData(context: Context, placementId: String?): LinkedDhikrWidgetData? {
    if (placementId.isNullOrBlank()) return null
    val packageValue = runCatching { LocalContentRepository(context).current() }.getOrNull()
        ?: runCatching {
            context.assets.open("content/seed-batch-01.v1.json").bufferedReader(Charsets.UTF_8).use {
                ContentPackageJsonCodec.decode(it.readText())
            }
        }.getOrNull()
        ?: return null
    val placement = packageValue.placements.firstOrNull { it.id == placementId } ?: return null
    val content = packageValue.dhikr.firstOrNull { it.id == placement.dhikrId } ?: return null
    val categoryId = when (placement.collection.name) {
        "MORNING" -> "morning"
        "EVENING" -> "evening"
        "AFTER_PRAYER" -> "after_prayer"
        else -> "general"
    }
    val preferences = context.getSharedPreferences("azkar_preferences", Context.MODE_PRIVATE)
    val defaultTarget = placement.repetition.defaultCount ?: placement.repetition.options.firstOrNull() ?: 33
    val target = if (preferences.getBoolean("custom_$placementId", false)) {
        preferences.getInt("target_$placementId", defaultTarget)
    } else {
        preferences.getInt("category_target_$categoryId", defaultTarget)
    }.coerceAtLeast(1)
    val count = SharedPreferencesCounterProgressRepository(context).load(placementId)
    return LinkedDhikrWidgetData(placementId, content.titleAr, content.bodyAr, count, target, packageValue.batch.status.name != "APPROVED", content.id)
}

private val linkedPlacementKey = ActionParameters.Key<String>("placementId")
private val linkedTargetKey = ActionParameters.Key<Int>("target")
private val linkedPlanDateKey = ActionParameters.Key<String>("planDate")
private val linkedCanonicalIdKey = ActionParameters.Key<String>("canonicalId")
private val linkedPlanContextKey = ActionParameters.Key<String>("planContext")

/** Widget taps use the same event identity and persistent aggregates as in-app counters. */
private suspend fun recordLinkedWidgetCounterEvent(
    context: Context,
    placementId: String,
    canonicalDhikrId: String,
    delta: Int,
    resultingCount: Int,
    target: Int
) {
    val occurredAt = System.currentTimeMillis()
    val event = CounterActivityEvent(
        id = UUID.randomUUID().toString(),
        dhikrId = placementId,
        delta = delta,
        resultingCount = resultingCount.coerceAtLeast(0),
        target = target.coerceAtLeast(1),
        occurredAtEpochMillis = occurredAt
    )
    withContext(Dispatchers.IO) {
        runCatching { SharedPreferencesCounterActivityRepository(context).record(event) }
            .onFailure { android.util.Log.e("AzkarWidget", "Unable to persist widget counter event", it) }
        runCatching {
            val operationalDate = runCatching {
                currentDailyPlanOperationalDate(context, Instant.ofEpochMilli(occurredAt)).toString()
            }.getOrDefault(OperationalDayCounterAggregateRepository.UNRESOLVED_OPERATIONAL_DATE)
            val progressRepository = SharedPreferencesCounterProgressRepository(context)
            val aggregateRepository = OperationalDayCounterAggregateRepository(context)
            try {
                aggregateRepository.apply(
                    eventId = event.id,
                    placementId = placementId,
                    canonicalId = canonicalDhikrId,
                    operationalDate = operationalDate,
                    delta = delta,
                    legacyLifetimeTotals = progressRepository.loadAllLifetimeTotals()
                )
            } finally {
                aggregateRepository.close()
            }
        }.onFailure { android.util.Log.e("AzkarWidget", "Unable to persist atomic widget counter totals", it) }
    }
}

class IncrementLinkedWidgetCounterAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        val placementId = parameters[linkedPlacementKey] ?: return
        val target = parameters[linkedTargetKey] ?: 1
        val planDate = parameters[linkedPlanDateKey]?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
        if (planDate != null) {
            val canonicalId = parameters[linkedCanonicalIdKey] ?: return
            val contextId = parameters[linkedPlanContextKey]?.takeIf { it.isNotBlank() }
            val store = ai.bfb.azkar.data.dailyplan.DailyPlanDhikrProgressStore(context.applicationContext)
            val current = store.load(planDate).count(canonicalId, contextId)
            if (current < target.coerceAtLeast(1)) {
                store.apply(
                    date = planDate, dhikrId = canonicalId, eventId = UUID.randomUUID().toString(),
                    action = ai.bfb.azkar.data.dailyplan.DailyPlanDhikrProgressStore.Action.INCREMENT,
                    contextId = contextId
                )
            }
            updateAllAzkarWidgets(context)
            return
        }
        val repository = SharedPreferencesCounterProgressRepository(context)
        val current = repository.load(placementId)
        val next = CounterProgress(current, target.coerceAtLeast(1)).increment().completed
        if (next > current) {
            repository.save(placementId, next)
            val canonicalId = loadLinkedDhikrWidgetData(context, placementId)?.canonicalDhikrId ?: placementId
            recordLinkedWidgetCounterEvent(context, placementId, canonicalId, 1, next, target)
        }
        updateAllAzkarWidgets(context)
    }
}

class DecrementLinkedWidgetCounterAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        val placementId = parameters[linkedPlacementKey] ?: return
        val target = parameters[linkedTargetKey] ?: 1
        val planDate = parameters[linkedPlanDateKey]?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
        if (planDate != null) {
            val canonicalId = parameters[linkedCanonicalIdKey] ?: return
            val contextId = parameters[linkedPlanContextKey]?.takeIf { it.isNotBlank() }
            val store = ai.bfb.azkar.data.dailyplan.DailyPlanDhikrProgressStore(context.applicationContext)
            val current = store.load(planDate).count(canonicalId, contextId)
            if (current > 0) {
                store.apply(
                    date = planDate, dhikrId = canonicalId, eventId = UUID.randomUUID().toString(),
                    action = ai.bfb.azkar.data.dailyplan.DailyPlanDhikrProgressStore.Action.DECREMENT,
                    contextId = contextId
                )
            }
            updateAllAzkarWidgets(context)
            return
        }
        val repository = SharedPreferencesCounterProgressRepository(context)
        val current = repository.load(placementId)
        val next = CounterProgress(current, target.coerceAtLeast(1)).decrement().completed
        if (next < current) {
            repository.save(placementId, next)
            val canonicalId = loadLinkedDhikrWidgetData(context, placementId)?.canonicalDhikrId ?: placementId
            recordLinkedWidgetCounterEvent(context, placementId, canonicalId, -1, next, target)
        }
        updateAllAzkarWidgets(context)
    }
}

private fun String.withArabicDigits(enabled: Boolean): String {
    if (!enabled) return this
    val arabic = "٠١٢٣٤٥٦٧٨٩"
    return map { character ->
        if (character in '0'..'9') arabic[character - '0'] else character
    }.joinToString("")
}

private fun PrayerTimesDay.withAdjustments(adjustments: PrayerMinuteAdjustments): PrayerTimesDay = copy(
    fajr = fajr.plusMinutes(adjustments.fajr.toLong()),
    dhuhr = dhuhr.plusMinutes(adjustments.dhuhr.toLong()),
    asr = asr.plusMinutes(adjustments.asr.toLong()),
    maghrib = maghrib.plusMinutes(adjustments.maghrib.toLong()),
    isha = isha.plusMinutes(adjustments.isha.toLong())
)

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
        ).withAdjustments(minuteAdjustments)
        PrayerTimeSource.CALCULATED -> PrayerTimeCalculator.calculate(
            date = date,
            zone = ZoneId.of(timeZoneId),
            coordinates = PrayerCoordinates(requireNotNull(latitude), requireNotNull(longitude)),
            method = calculationMethod,
            asrMethod = asrMethod,
            highLatitudeRule = highLatitudeRule,
            adjustments = minuteAdjustments
        )
    }
}.getOrNull()

internal suspend fun updateAllAzkarWidgets(context: Context) {
    val manager = GlanceAppWidgetManager(context)
    val widget = AzkarWidget()
    manager.getGlanceIds(AzkarWidget::class.java).forEach { glanceId ->
        widget.update(context, glanceId)
    }
}

class AzkarWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        WidgetRefreshWorker.ensureScheduled(context)
        val appWidgetId = runCatching { GlanceAppWidgetManager(context).getAppWidgetId(id) }.getOrNull()
        val config = appWidgetId?.let {
            runCatching { SharedPreferencesDashboardWidgetConfigRepository(context).load(it) }.getOrNull()
        } ?: appWidgetId?.let { DashboardWidgetConfig(appWidgetId = it).toCanvasComposition() }
        val contentItems = runCatching { SharedPreferencesWidgetContentLibrary(context).loadAll() }
            .getOrDefault(emptyList())
        val prayerSettings = runCatching { SharedPreferencesPrayerDashboardRepository(context).load() }.getOrNull()
        val weatherLatitude = prayerSettings?.latitude
        val weatherLongitude = prayerSettings?.longitude
        val weatherSnapshot = if (weatherLatitude != null && weatherLongitude != null) {
            runCatching { MetNoWeatherRepository.load(context, weatherLatitude, weatherLongitude) }.getOrNull()
        } else null
        val weatherConfigured = config?.canvasElements?.any {
            it.visible && it.kind == WidgetCanvasElementKind.WEATHER
        } == true
        if (weatherConfigured && weatherLatitude != null && weatherLongitude != null &&
            (weatherSnapshot == null || System.currentTimeMillis() - weatherSnapshot.fetchedAtEpochMillis >= 6 * 60 * 60 * 1000L)
        ) {
            WidgetRefreshWorker.requestRefresh(context)
        }
        val zone = runCatching { ZoneId.of(prayerSettings?.timeZoneId ?: ZoneId.systemDefault().id) }
            .getOrDefault(ZoneId.systemDefault())
        val now = ZonedDateTime.now(zone)
        val today = now.toLocalDate()
        val accountabilitySummary = runCatching {
            val day = SharedPreferencesPrayerAccountabilityRepository(context).loadDay(today)
            PrayerAccountabilityEngine.summarize(listOf(day))
        }.getOrNull()
        val todaySchedule = prayerSettings?.toSchedule(today)
        val tomorrowSchedule = prayerSettings?.toSchedule(today.plusDays(1))
        val nextPrayer = if (todaySchedule != null && tomorrowSchedule != null) {
            runCatching { PrayerCountdownCalculator.nextPrayer(now, todaySchedule, tomorrowSchedule) }.getOrNull()
        } else null
        val appSettings = runCatching { SharedPreferencesSettingsRepository(context).load() }.getOrNull()
        val systemIsDark = (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
        val isDarkTheme = when (appSettings?.appearanceMode) {
            AppearanceMode.LIGHT -> false
            AppearanceMode.DARK -> true
            AppearanceMode.SYSTEM, null -> systemIsDark
        }
        val followsApp = config?.followAppTheme != false
        val configuredWidgetTheme = config?.theme ?: DashboardWidgetTheme.FOLLOW_APP
        val effectiveWidgetTheme = if (followsApp) DashboardWidgetTheme.FOLLOW_APP else configuredWidgetTheme
        val selectedThemeId = if (followsApp) appSettings?.themeId ?: ThemeId.OBSIDIAN_HALO else when (configuredWidgetTheme) {
            DashboardWidgetTheme.PEARL_SAGE -> ThemeId.PEARL_AND_SAGE
            DashboardWidgetTheme.FOLLOW_APP, DashboardWidgetTheme.LIGHT, DashboardWidgetTheme.DARK -> ThemeId.OBSIDIAN_HALO
            else -> runCatching { ThemeId.valueOf(configuredWidgetTheme.name) }.getOrDefault(ThemeId.OBSIDIAN_HALO)
        }
        val widgetIsDark = if (followsApp) {
            isDarkTheme
        } else {
            when (configuredWidgetTheme) {
                DashboardWidgetTheme.LIGHT -> false
                DashboardWidgetTheme.DARK -> true
                else -> isDarkTheme
            }
        }
        val appPalette = AzkarVisualTokens.paletteFor(
            selectedThemeId,
            isDarkTheme,
            appSettings?.themePaletteCustomizations?.get(selectedThemeId)
        )
        val widgetPalette = AzkarVisualTokens.paletteFor(selectedThemeId, widgetIsDark)
        val sharedPalette = if (followsApp) appPalette else widgetPalette
        val rawPalette = WidgetPalette(
            background = sharedPalette.background,
            foreground = sharedPalette.text,
            accent = sharedPalette.accent,
            muted = sharedPalette.muted
        )
        // Keep widget text contrast safe against the canonical app palette.
        val palette = rawPalette.copy(
            foreground = widgetSafeForeground(rawPalette.foreground, rawPalette.background),
            accent = widgetSafeForeground(rawPalette.accent, rawPalette.background),
            muted = widgetSafeForeground(rawPalette.muted, rawPalette.background)
        )
        val backgroundAlpha = when (config?.backgroundStyle ?: DashboardWidgetBackground.SOLID) {
            DashboardWidgetBackground.SOLID -> if (followsApp && appSettings?.accessibility?.glassEnabled == true) appSettings.accessibility.glassOpacity else 1f
            DashboardWidgetBackground.GLASS -> (config?.backgroundOpacityPercent ?: 78) / 100f
            DashboardWidgetBackground.TRANSPARENT -> 0f
        }
        val elements = config?.elements ?: listOf(
            DashboardWidgetElement.ARABIC_WEEKDAY,
            DashboardWidgetElement.CLOCK,
            DashboardWidgetElement.GREGORIAN_DATE
        )
        val widgetSizeDp = when (config?.layout ?: DashboardWidgetLayout.STANDARD) {
            DashboardWidgetLayout.COMPACT -> 112
            DashboardWidgetLayout.STANDARD -> 250
            DashboardWidgetLayout.EXPANDED -> 250
        }
        val widgetHeightDp = when (config?.layout ?: DashboardWidgetLayout.STANDARD) {
            DashboardWidgetLayout.COMPACT -> 112
            DashboardWidgetLayout.STANDARD -> 112
            DashboardWidgetLayout.EXPANDED -> 250
        }
        val widgetBackgroundBitmap = if (backgroundAlpha > 0f) {
            val density = context.resources.displayMetrics.density
            runCatching {
                WidgetTemplateCanvasRenderer.renderBackground(
                    effectiveWidgetTheme, widgetIsDark,
                    (widgetSizeDp * density).toInt(),
                    (widgetHeightDp * density).toInt(),
                    backgroundAlpha,
                    palette = sharedPalette
                )
            }.getOrNull()
        } else null
        val widgetFontScale = appSettings?.accessibility?.fontScale ?: 1f
        val fontSize = (when (config?.layout ?: DashboardWidgetLayout.STANDARD) {
            DashboardWidgetLayout.COMPACT -> 10
            DashboardWidgetLayout.STANDARD -> 12
            DashboardWidgetLayout.EXPANDED -> 14
        } * widgetFontScale).toInt().coerceAtLeast(8)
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
        val hasCanvasComposition = config?.canvasCompositionEnabled == true
        val canvasElements = config?.canvasElements.orEmpty().filter { it.visible }
        val quranPackage = if (canvasElements.any { it.kind == WidgetCanvasElementKind.QURAN_VERSE }) {
            withContext(Dispatchers.IO) { WidgetQuranPackageCache.load(context) }
        } else null
        val canvasLayoutRows = if (hasCanvasComposition) {
            WidgetCanvasLayoutEngine.arrange(
                canvasElements,
                config?.canvasLayoutMode ?: ai.bfb.azkar.domain.widget.WidgetCanvasLayoutMode.SMART_GRID
            )
        } else emptyList()
        val canvasCounterPlacementIdsByElementId = if (hasCanvasComposition) {
            widgetDhikrPlacementIdsByCanvasElement(
                canvasElements,
                config?.linkedDhikrPlacementId
            )
        } else emptyMap()
        val planDateForAdhkar = runCatching { currentDailyPlanOperationalDate(context, Instant.now()) }
            .getOrDefault(LocalDate.now(ZoneId.systemDefault()))
        val planAdhkarRows = if (canvasElements.any { it.kind == WidgetCanvasElementKind.DHIKR_COUNTER && it.useDailyPlanAdhkar }) {
            runCatching {
                val closureStore = ai.bfb.azkar.data.dailyplan.DailyPlanClosureStore(context.applicationContext)
                val resolver = ai.bfb.azkar.data.dailyplan.DailyPlanDashboardSourceResolver(
                    ai.bfb.azkar.data.dailyplan.DailyPlanProjectionCoordinator(
                        ai.bfb.azkar.data.dailyplan.DailyPlanRuleStore(context.applicationContext),
                        closureStore,
                        ai.bfb.azkar.data.dailyplan.DailyPlanVerifiedMigrationReader(context.applicationContext)
                    )
                )
                val source = resolver.resolve(planDateForAdhkar) as? ai.bfb.azkar.data.dailyplan.DailyPlanDashboardSource.OpenV2
                    ?: return@runCatching emptyList<WidgetCounterRow>()
                val progress = ai.bfb.azkar.data.dailyplan.DailyPlanDhikrProgressStore(
                    context.applicationContext, closureStore = closureStore
                ).load(planDateForAdhkar)
                adhkarWirdWidgetItems(source.projection.items).mapNotNull { planItem ->
                    val loaded = loadLinkedDhikrWidgetData(context, planItem.placementId) ?: return@mapNotNull null
                    if (loaded.canonicalDhikrId != planItem.canonicalDhikrId) return@mapNotNull null
                    WidgetCounterRow(
                        loaded.copy(
                            count = progress.count(planItem.canonicalDhikrId, planItem.progressContextId),
                            target = planItem.target
                        ),
                        planDateForAdhkar, planItem.canonicalDhikrId, planItem.progressContextId
                    )
                }
            }.getOrDefault(emptyList())
        } else emptyList()
        val canvasCounterDhikrsByElementId = canvasCounterPlacementIdsByElementId.mapValues { (elementId, placementIds) ->
            val element = canvasElements.firstOrNull { it.id == elementId }
            if (element?.useDailyPlanAdhkar == true) planAdhkarRows
            else distinctWidgetDhikrItemsByCanonicalId(
                placementIds.mapNotNull { loadLinkedDhikrWidgetData(context, it) }
            ) { it.canonicalDhikrId }.map { WidgetCounterRow(it) }
        }
        val linkedDhikrs = if (!hasCanvasComposition && DashboardWidgetElement.LINKED_COUNTER in elementsSafe(config)) {
            distinctWidgetDhikrItemsByCanonicalId(
                listOfNotNull(config?.linkedDhikrPlacementId)
                    .mapNotNull { loadLinkedDhikrWidgetData(context, it) }
            ) { it.canonicalDhikrId }.map { WidgetCounterRow(it) }
        } else emptyList()
        val renderItems: List<Pair<DashboardWidgetElement, WidgetCanvasElement?>> =
            if (hasCanvasComposition) canvasElements.map { canvas ->
                val legacy = when (canvas.kind) {
                    WidgetCanvasElementKind.CLOCK -> DashboardWidgetElement.CLOCK
                    WidgetCanvasElementKind.WEEKDAY -> DashboardWidgetElement.ARABIC_WEEKDAY
                    WidgetCanvasElementKind.GREGORIAN_DATE -> DashboardWidgetElement.GREGORIAN_DATE
                    WidgetCanvasElementKind.HIJRI_DATE -> DashboardWidgetElement.HIJRI_DATE
                    WidgetCanvasElementKind.PRAYER_TIMES -> DashboardWidgetElement.PRAYER_TIMES
                    WidgetCanvasElementKind.NEXT_PRAYER -> DashboardWidgetElement.NEXT_PRAYER
                    WidgetCanvasElementKind.COUNTDOWN -> DashboardWidgetElement.COUNTDOWN
                    WidgetCanvasElementKind.DHIKR_COUNTER -> DashboardWidgetElement.LINKED_COUNTER
                    WidgetCanvasElementKind.QURAN_PROGRESS -> DashboardWidgetElement.QURAN_WIRD_PROGRESS
                    WidgetCanvasElementKind.QIBLA -> DashboardWidgetElement.QIBLA_BEARING
                    WidgetCanvasElementKind.PRAYER_ACCOUNTABILITY -> DashboardWidgetElement.PRAYER_ACCOUNTABILITY
                    WidgetCanvasElementKind.SELECTED_CONTENT -> DashboardWidgetElement.SELECTED_TEXT
                    WidgetCanvasElementKind.BATTERY -> DashboardWidgetElement.SELECTED_TEXT
                    else -> DashboardWidgetElement.SELECTED_TEXT
                }
                legacy to canvas
            } else elements.map { it to null }
        // Quran wird progress is read from V2 projection identities and the V2 page-progress ledger.
        val quranWirdEnabled = if (hasCanvasComposition) canvasElements.any { it.kind == WidgetCanvasElementKind.QURAN_PROGRESS } else DashboardWidgetElement.QURAN_WIRD_PROGRESS in elements
        val quranWirdResult = if (quranWirdEnabled) {
            val planDate = runCatching { currentDailyPlanOperationalDate(context, Instant.now()) }
                .getOrDefault(LocalDate.now(ZoneId.systemDefault()))
            runCatching {
                val closureStore = ai.bfb.azkar.data.dailyplan.DailyPlanClosureStore(context.applicationContext)
                val resolver = ai.bfb.azkar.data.dailyplan.DailyPlanDashboardSourceResolver(
                    ai.bfb.azkar.data.dailyplan.DailyPlanProjectionCoordinator(
                        ai.bfb.azkar.data.dailyplan.DailyPlanRuleStore(context.applicationContext),
                        closureStore,
                        ai.bfb.azkar.data.dailyplan.DailyPlanVerifiedMigrationReader(context.applicationContext)
                    )
                )
                val source = resolver.resolve(planDate) as? ai.bfb.azkar.data.dailyplan.DailyPlanDashboardSource.OpenV2
                    ?: return@runCatching emptyList<QuranWirdWidgetItem>()
                val progress = ai.bfb.azkar.data.dailyplan.DailyPlanDateProgressStore(
                    context.applicationContext, closureStore = closureStore
                ).loadProjectedQuranPageProgress(planDate)
                quranWirdWidgetItems(source.projection.items, progress)
            }
        } else null
        val quranWirdLoadError = quranWirdResult?.exceptionOrNull()
        val quranWirdItems = quranWirdResult?.getOrDefault(emptyList()).orEmpty()
        val renderRows = if (hasCanvasComposition) {
            canvasLayoutRows.map { row ->
                row.elements.mapNotNull { canvas ->
                    renderItems.firstOrNull { it.second?.id == canvas.id }
                }
            }
        } else renderItems.map { listOf(it) }

        provideContent {
            CompositionLocalProvider(LocalWidgetFontSelection provides WidgetFontSelection(config?.arabicFontFamily, config?.latinFontFamily)) {
            val availableWidgetSize = LocalSize.current
            val outerWidgetPadding = if (config?.layout == DashboardWidgetLayout.COMPACT) 9.dp else 13.dp
            val innerWidgetWidth = (availableWidgetSize.width - outerWidgetPadding * 2).coerceAtLeast(1.dp)
            val innerWidgetHeight = (availableWidgetSize.height - outerWidgetPadding * 2).coerceAtLeast(1.dp)
            Column(
                modifier = if (widgetBackgroundBitmap != null) {
                    GlanceModifier.fillMaxSize()
                        .background(ImageProvider(widgetBackgroundBitmap), ContentScale.FillBounds)
                        .padding(outerWidgetPadding)
                } else {
                    GlanceModifier.fillMaxSize()
                        .background(ColorProvider(palette.background.copy(alpha = backgroundAlpha)))
                        .padding(outerWidgetPadding)
                },
                verticalAlignment = if (hasCanvasComposition) Alignment.Top else Alignment.CenterVertically,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                var previousCanvasRowBottom = 0
                renderRows.forEachIndexed { rowIndex, rowItems ->
                    val layoutRow = canvasLayoutRows.getOrNull(rowIndex)
                    if (layoutRow != null) {
                        val verticalGap = (layoutRow.top - previousCanvasRowBottom).coerceAtLeast(0)
                        if (verticalGap > 0) Spacer(GlanceModifier.height(innerWidgetHeight * (verticalGap / 100f)))
                        previousCanvasRowBottom = maxOf(previousCanvasRowBottom, layoutRow.top + layoutRow.height)
                    }
                    Box(
                        modifier = if (hasCanvasComposition) {
                            GlanceModifier.fillMaxWidth().height(
                                innerWidgetHeight * ((layoutRow?.height ?: 100).coerceIn(1, 100) / 100f)
                            )
                        } else GlanceModifier.fillMaxWidth(),
                        contentAlignment = Alignment.TopStart
                    ) {
                    val orderedRowItems = if (hasCanvasComposition) {
                        rowItems.sortedWith(
                            compareBy<Pair<DashboardWidgetElement, WidgetCanvasElement?>> { it.second?.zIndex ?: 0 }
                                .thenBy { it.second?.id.orEmpty() }
                        )
                    } else rowItems
                    orderedRowItems.forEach { (element, canvasElement) ->
                    val itemWidth = if (canvasElement != null) {
                        innerWidgetWidth * (canvasElement.width.coerceIn(1, 100) / 100f)
                    } else innerWidgetWidth
                    val itemModifier = if (canvasElement != null && layoutRow != null) {
                        GlanceModifier
                            .padding(
                                start = innerWidgetWidth * (canvasElement.x / 100f),
                                top = innerWidgetHeight * ((canvasElement.y - layoutRow.top).coerceAtLeast(0) / 100f)
                            )
                            .width(itemWidth)
                            .height(innerWidgetHeight * (canvasElement.height.coerceIn(1, 100) / 100f))
                    } else GlanceModifier.width(itemWidth)
                    val elementOpacity = (canvasElement?.opacityPercent ?: 100).coerceIn(0, 100) / 100f
                    val elementForeground = (canvasElement?.textColorArgb?.let { Color(it) } ?: palette.foreground).copy(alpha = elementOpacity)
                    val elementAccent = (canvasElement?.textColorArgb?.let { Color(it) } ?: palette.accent).copy(alpha = elementOpacity)
                    val elementMuted = (canvasElement?.textColorArgb?.let { Color(it) } ?: palette.muted).copy(alpha = elementOpacity)
                    val elementFontSize = canvasElement?.fontSizeSp?.coerceIn(8, 64) ?: fontSize
                    val elementBackground = canvasElement?.backgroundColorArgb?.let { Color(it).copy(alpha = elementOpacity) }
                        ?: palette.foreground.copy(alpha = 0.045f * elementOpacity)
                    CompositionLocalProvider(
                        LocalWidgetFontSelection provides WidgetFontSelection(canvasElement?.arabicFontFamily ?: config?.arabicFontFamily, canvasElement?.latinFontFamily ?: config?.latinFontFamily),
                        LocalWidgetTextWidth provides itemWidth
                    ) {
                    Column(
                        modifier = itemModifier
                            .background(ColorProvider(elementBackground))
                            .padding(
                                horizontal = if (config?.layout == DashboardWidgetLayout.COMPACT) 7.dp else 10.dp,
                                vertical = if (config?.layout == DashboardWidgetLayout.COMPACT) 5.dp else 8.dp
                            ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                    when (element) {
                        DashboardWidgetElement.ARABIC_WEEKDAY -> Text(
                            ArabicDashboardDate.weekday(today),
                            style = TextStyle(color = ColorProvider(elementAccent), fontSize = (elementFontSize + 1).sp)
                        )
                        DashboardWidgetElement.CLOCK -> Text(
                            clockFormatter.format(now).withArabicDigits(useArabicDigits),
                            style = TextStyle(color = ColorProvider(elementForeground), fontSize = (elementFontSize + 7).sp)
                        )
                        DashboardWidgetElement.GREGORIAN_DATE -> Text(
                            ArabicDashboardDate.gregorian(today, config?.useArabicDigits ?: true),
                            style = TextStyle(color = ColorProvider(elementMuted), fontSize = elementFontSize.sp)
                        )
                        DashboardWidgetElement.HIJRI_DATE -> Text(
                            runCatching {
                                ArabicDashboardDate.hijriUmmAlQura(today, config?.hijriAdjustmentDays ?: 0)
                            }.getOrDefault("التاريخ الهجري غير متاح"),
                            style = TextStyle(color = ColorProvider(elementMuted), fontSize = elementFontSize.sp)
                        )
                        DashboardWidgetElement.PRAYER_TIMES -> {
                            if (todaySchedule == null) {
                                Text("أكمل إعداد أوقات الصلاة من استوديو الويدجت", style = TextStyle(color = ColorProvider(elementMuted), fontSize = elementFontSize.sp))
                            } else {
                                listOf(
                                    PrayerName.FAJR, PrayerName.SUNRISE, PrayerName.DHUHR,
                                    PrayerName.ASR, PrayerName.MAGHRIB, PrayerName.ISHA
                                ).chunked(3).forEach { group ->
                                    Row(modifier = GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                        group.forEach { name ->
                                            Text(
                                                "${name.arabicLabel} ${todaySchedule.prayerTime(name).format(prayerTimeFormatter).withArabicDigits(useArabicDigits)}",
                                                modifier = GlanceModifier.padding(horizontal = 2.dp),
                                                style = TextStyle(color = ColorProvider(elementForeground), fontSize = (elementFontSize - 1).coerceAtLeast(8).sp)
                                            )
                                        }
                                    }
                                }
                                Text(todaySchedule.sourceLabel, style = TextStyle(color = ColorProvider(elementMuted), fontSize = 8.sp))
                            }
                        }
                        DashboardWidgetElement.NEXT_PRAYER -> Text(
                            nextPrayer?.let { "الصلاة القادمة: ${it.name.arabicLabel}" } ?: "الصلاة القادمة: أكمل إعداد الجدول",
                            style = TextStyle(color = ColorProvider(elementAccent), fontSize = elementFontSize.sp)
                        )
                        DashboardWidgetElement.COUNTDOWN -> Text(
                            nextPrayer?.let {
                                val totalMinutes = it.remaining.toMinutes().coerceAtLeast(0)
                                "المتبقي: ${(totalMinutes / 60).toString().withArabicDigits(useArabicDigits)} س ${(totalMinutes % 60).toString().withArabicDigits(useArabicDigits)} د"
                            } ?: "العدّ التنازلي غير متاح",
                            style = TextStyle(color = ColorProvider(elementForeground), fontSize = elementFontSize.sp)
                        )
                        DashboardWidgetElement.QURAN_WIRD_PROGRESS -> {
                            when {
                                quranWirdLoadError != null -> Text(
                                    "تعذر قراءة خطة ورد القرآن المحفوظة",
                                    style = TextStyle(color = ColorProvider(elementMuted), fontSize = elementFontSize.sp)
                                )
                                quranWirdItems.isEmpty() -> Text(
                                    "لا يوجد ورد قرآني محدد في خطة اليوم",
                                    style = TextStyle(color = ColorProvider(elementMuted), fontSize = elementFontSize.sp)
                                )
                                else -> {
                                    Text(
                                        "ورد القرآن اليوم",
                                        style = TextStyle(color = ColorProvider(elementAccent), fontSize = elementFontSize.sp)
                                    )
                                    quranWirdItems.take(3).forEach { item ->
                                        Text(
                                            item.title,
                                            style = TextStyle(color = ColorProvider(elementForeground), fontSize = (elementFontSize - 1).coerceAtLeast(8).sp)
                                        )
                                        val progressLabel = when {
                                            item.visitedPages != null && item.totalPages != null ->
                                                "${item.visitedPages} / ${item.totalPages} صفحة • ${item.percent}%"
                                            item.manuallyMarkedComplete -> "تم تعليم المهمة مكتملة"
                                            else -> "لم يبدأ تسجيل الصفحات"
                                        }
                                        Text(
                                            progressLabel.withArabicDigits(useArabicDigits),
                                            style = TextStyle(color = ColorProvider(elementMuted), fontSize = (elementFontSize - 2).coerceAtLeast(8).sp)
                                        )
                                    }
                                    if (quranWirdItems.size > 3) Text(
                                        "و ${(quranWirdItems.size - 3).toString().withArabicDigits(useArabicDigits)} مهام أخرى",
                                        style = TextStyle(color = ColorProvider(elementMuted), fontSize = 8.sp)
                                    )
                                }
                            }
                        }
                        DashboardWidgetElement.PRAYER_ACCOUNTABILITY -> {
                            if (accountabilitySummary == null) {
                                Text("ملخص المحاسبة غير متاح", style = TextStyle(color = ColorProvider(elementMuted), fontSize = elementFontSize.sp))
                            } else {
                                Text(
                                    "محاسبة اليوم • ${accountabilitySummary.recordedFards} / 5",
                                    style = TextStyle(color = ColorProvider(elementAccent), fontSize = elementFontSize.sp)
                                )
                                Text(
                                    "جماعة ${accountabilitySummary.jamaahCount} • في الوقت إجمالًا ${accountabilitySummary.onTimeCount} • لم أصل بعد ${accountabilitySummary.notYetCount} • فائت ${accountabilitySummary.missedCount}",
                                    style = TextStyle(color = ColorProvider(elementForeground), fontSize = (elementFontSize - 1).coerceAtLeast(8).sp)
                                )
                                Text(
                                    "رواتب ${accountabilitySummary.rawatibCompletedRakaat} / 12 ركعة",
                                    style = TextStyle(color = ColorProvider(elementMuted), fontSize = (elementFontSize - 1).coerceAtLeast(8).sp)
                                )
                            }
                        }
                        DashboardWidgetElement.QIBLA_BEARING -> {
                            val latitude = prayerSettings?.latitude
                            val longitude = prayerSettings?.longitude
                            if (latitude != null && longitude != null) {
                                val bearing = QiblaBearingCalculator.bearingFrom(PrayerCoordinates(latitude, longitude))
                                Text(
                                    "اتجاه القبلة: ${bearing.toInt()}° من الشمال الحقيقي",
                                    style = TextStyle(color = ColorProvider(elementForeground), fontSize = elementFontSize.sp)
                                )
                            } else {
                                Text(
                                    "أدخل إحداثيات الموقع في إعدادات الصلاة لعرض اتجاه القبلة",
                                    style = TextStyle(color = ColorProvider(elementMuted), fontSize = elementFontSize.sp)
                                )
                            }
                        }
                        DashboardWidgetElement.LINKED_COUNTER -> {
                            val counterItems = if (hasCanvasComposition) {
                                canvasElement?.id?.let(canvasCounterDhikrsByElementId::get).orEmpty()
                            } else linkedDhikrs
                            if (counterItems.isEmpty()) {
                                Text(
                                    if (canvasElement?.useDailyPlanAdhkar == true) "لا توجد أذكار مستحقة في الخطة اليومية لهذا اليوم"
                                    else "اختر مجموعة أو ذكرًا من إعدادات الويدجت",
                                    style = TextStyle(color = ColorProvider(elementMuted), fontSize = elementFontSize.sp)
                                )
                            } else {
                                counterItems.forEach { row ->
                                    val dhikr = row.dhikr
                                    Text(dhikr.title, style = TextStyle(color = ColorProvider(elementAccent), fontSize = elementFontSize.sp))
                                    Text(dhikr.text, style = TextStyle(color = ColorProvider(elementForeground), fontSize = (elementFontSize + 1).sp))
                                    if (dhikr.isUnverified) Text("محتوى غير معتمد — راجع المصدر", style = TextStyle(color = ColorProvider(elementMuted), fontSize = 8.sp))
                                    Text(
                                        "${dhikr.count} / ${dhikr.target}".withArabicDigits(useArabicDigits),
                                        style = TextStyle(color = ColorProvider(elementForeground), fontSize = (elementFontSize + 2).sp)
                                    )
                                    val params = if (row.planDate != null && row.canonicalId != null) {
                                        actionParametersOf(
                                            linkedPlacementKey to dhikr.placementId, linkedTargetKey to dhikr.target,
                                            linkedPlanDateKey to row.planDate.toString(),
                                            linkedCanonicalIdKey to row.canonicalId,
                                            linkedPlanContextKey to row.progressContextId.orEmpty()
                                        )
                                    } else actionParametersOf(linkedPlacementKey to dhikr.placementId, linkedTargetKey to dhikr.target)
                                    Row(modifier = GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                        Text("−", modifier = GlanceModifier.padding(horizontal = 12.dp).clickable(
                                            actionRunCallback<DecrementLinkedWidgetCounterAction>(params)
                                        ), style = TextStyle(color = ColorProvider(elementAccent), fontSize = (elementFontSize + 4).sp))
                                        Text("+", modifier = GlanceModifier.padding(horizontal = 12.dp).clickable(
                                            actionRunCallback<IncrementLinkedWidgetCounterAction>(params)
                                        ), style = TextStyle(color = ColorProvider(elementAccent), fontSize = (elementFontSize + 4).sp))
                                    }
                                }
                            }
                        }
                        DashboardWidgetElement.SELECTED_TEXT -> {
                            when (canvasElement?.kind) {
                                WidgetCanvasElementKind.DIVIDER -> Text(
                                    "━━━━━━━━━━━━━━━━",
                                    style = TextStyle(color = ColorProvider(elementAccent), fontSize = 9.sp)
                                )
                                WidgetCanvasElementKind.SPACER -> Spacer(GlanceModifier.fillMaxSize())
                                WidgetCanvasElementKind.CALENDAR_MONTH -> {
                                    val hijriMonthKey = runCatching {
                                        IslamicCalendarEngine.monthFor(today, config?.hijriAdjustmentDays ?: 0)
                                    }.getOrNull()
                                    val hijriMonth = hijriMonthKey?.let { (year, month) ->
                                        runCatching {
                                            IslamicCalendarEngine.month(year, month, config?.hijriAdjustmentDays ?: 0)
                                        }.getOrNull()
                                    }
                                    if (hijriMonth == null) {
                                        Text(
                                            "التقويم الهجري غير متاح",
                                            style = TextStyle(color = ColorProvider(elementMuted), fontSize = elementFontSize.sp)
                                        )
                                    } else {
                                        Text(
                                            "${IslamicCalendarEngine.monthNames[hijriMonth.hijriMonth - 1]} ${hijriMonth.hijriYear.toString().withArabicDigits(useArabicDigits)} هـ",
                                            style = TextStyle(color = ColorProvider(elementAccent), fontSize = (elementFontSize + 1).sp)
                                        )
                                        val weekdayHeaders = listOf("س", "ح", "ن", "ث", "ر", "خ", "ج")
                                        val cells = List<ai.bfb.azkar.domain.calendar.IslamicCalendarDay?>(hijriMonth.leadingEmptyCells) { null } +
                                            hijriMonth.days.map { it }
                                        val paddedCells = cells + List((7 - cells.size % 7) % 7) { null }
                                        val cellWidth = itemWidth / 7f
                                        Row(modifier = GlanceModifier.fillMaxWidth()) {
                                            weekdayHeaders.forEach { label ->
                                                CompositionLocalProvider(LocalWidgetTextWidth provides cellWidth) {
                                                    Text(
                                                        label,
                                                        modifier = GlanceModifier.width(cellWidth),
                                                        style = TextStyle(color = ColorProvider(elementMuted), fontSize = (elementFontSize - 2).coerceAtLeast(8).sp)
                                                    )
                                                }
                                            }
                                        }
                                        paddedCells.chunked(7).forEach { week ->
                                            Row(modifier = GlanceModifier.fillMaxWidth()) {
                                                week.forEach { day ->
                                                    if (day == null) {
                                                        Spacer(GlanceModifier.width(cellWidth).height(20.dp))
                                                    } else {
                                                        val isToday = day.gregorianDate == today
                                                        val dayColor = when {
                                                            isToday -> elementAccent
                                                            day.event != ai.bfb.azkar.domain.calendar.IslamicCalendarEvent.NONE -> elementAccent
                                                            day.isFriday -> elementAccent
                                                            else -> elementForeground
                                                        }
                                                        CompositionLocalProvider(LocalWidgetTextWidth provides cellWidth) {
                                                            Text(
                                                                day.hijriDay.toString().withArabicDigits(useArabicDigits),
                                                                modifier = GlanceModifier.width(cellWidth).padding(vertical = 2.dp),
                                                                style = TextStyle(color = ColorProvider(dayColor), fontSize = (elementFontSize - 2).coerceAtLeast(8).sp)
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                        val todayEvent = runCatching {
                                            IslamicCalendarEngine.dayFor(today, config?.hijriAdjustmentDays ?: 0).event
                                        }.getOrNull()
                                        if (todayEvent != null && todayEvent != ai.bfb.azkar.domain.calendar.IslamicCalendarEvent.NONE) {
                                            Text(
                                                todayEvent.arabicLabel,
                                                style = TextStyle(color = ColorProvider(elementAccent), fontSize = (elementFontSize - 2).coerceAtLeast(8).sp)
                                            )
                                        }
                                    }
                                }
                                WidgetCanvasElementKind.BATTERY -> {
                                    val manager = context.getSystemService(BatteryManager::class.java)
                                    val level = manager?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY) ?: -1
                                    val status = when {
                                        manager == null || level !in 0..100 -> "حالة البطارية غير متاحة"
                                        manager.isCharging -> "البطارية ${level}٪ • قيد الشحن"
                                        else -> "البطارية ${level}٪ • غير متصلة بالشاحن"
                                    }
                                    Text(
                                        status.withArabicDigits(useArabicDigits),
                                        style = TextStyle(color = ColorProvider(elementForeground), fontSize = elementFontSize.sp)
                                    )
                                }
                                WidgetCanvasElementKind.WEATHER -> {
                                    val weather = weatherSnapshot
                                    if (weather == null) {
                                        Text(
                                            "الطقس: حدّد موقع مواقيت الصلاة أولًا، ثم انتظر تحديث البيانات",
                                            style = TextStyle(color = ColorProvider(elementMuted), fontSize = elementFontSize.sp)
                                        )
                                    } else {
                                        Column {
                                            Text(
                                                weather.locationLabel,
                                                style = TextStyle(color = ColorProvider(elementAccent), fontSize = (elementFontSize - 1).coerceAtLeast(8).sp)
                                            )
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text(
                                                    MetNoWeatherRepository.temperatureLabel(weather.current.temperatureC),
                                                    style = TextStyle(color = ColorProvider(elementForeground), fontSize = (elementFontSize + 9).sp)
                                                )
                                                Text(
                                                    MetNoWeatherRepository.conditionArabic(weather.current.symbolCode),
                                                    style = TextStyle(color = ColorProvider(elementForeground), fontSize = elementFontSize.sp)
                                                )
                                            }
                                            Text(
                                                "الرطوبة ${weather.current.humidityPercent?.toInt()?.toString() ?: "—"}٪  •  الرياح ${MetNoWeatherRepository.windKmhLabel(weather.current.windSpeedMps)}",
                                                style = TextStyle(color = ColorProvider(elementMuted), fontSize = (elementFontSize - 2).coerceAtLeast(8).sp)
                                            )
                                            val hours = weather.nextHours.take(3).joinToString("  •  ") {
                                                "${java.time.Instant.ofEpochMilli(it.epochMillis).atZone(zone).format(DateTimeFormatter.ofPattern("HH:mm"))} ${MetNoWeatherRepository.temperatureLabel(it.temperatureC)}"
                                            }
                                            if (hours.isNotBlank()) Text(
                                                "الساعات القادمة: $hours",
                                                style = TextStyle(color = ColorProvider(elementForeground), fontSize = (elementFontSize - 2).coerceAtLeast(8).sp)
                                            )
                                            val days = weather.nextDays.take(3).joinToString("  •  ") {
                                                "${it.date.substringAfterLast('-')}  ${it.minimumC.toInt()}°/${it.maximumC.toInt()}°"
                                            }
                                            if (days.isNotBlank()) Text(
                                                "الأيام: $days",
                                                style = TextStyle(color = ColorProvider(elementForeground), fontSize = (elementFontSize - 2).coerceAtLeast(8).sp)
                                            )
                                            Text(
                                                "MET Norway (api.met.no) • CC BY 4.0 • آخر تحديث ${MetNoWeatherRepository.updatedLabel(weather.fetchedAtEpochMillis)}",
                                                style = TextStyle(color = ColorProvider(elementMuted), fontSize = (elementFontSize - 3).coerceAtLeast(7).sp)
                                            )
                                        }
                                    }
                                }
                                WidgetCanvasElementKind.FREE_TEXT,
                                WidgetCanvasElementKind.DHIKR_STATIC,
                                WidgetCanvasElementKind.DHIKR_ROTATING,
                                WidgetCanvasElementKind.QURAN_VERSE -> {
                                    val selectedContent = when (canvasElement.kind) {
                                        WidgetCanvasElementKind.DHIKR_ROTATING -> {
                                            val rotating = contentItems.filter { it.kind == WidgetContentKind.DHIKR }.sortedBy { it.sortOrder }
                                            if (rotating.isEmpty()) null else {
                                                val index = WidgetContentRotation.index(
                                                    itemCount = rotating.size,
                                                    epochSeconds = Instant.now().epochSecond,
                                                    intervalSeconds = canvasElement.rotationIntervalSeconds,
                                                    enabled = config?.motionEnabled != false
                                                )
                                                rotating[index]
                                            }
                                        }
                                        WidgetCanvasElementKind.DHIKR_STATIC -> canvasElement.contentId?.let { id ->
                                            contentItems.firstOrNull { it.id == id && it.kind == WidgetContentKind.DHIKR }
                                        }
                                        WidgetCanvasElementKind.QURAN_VERSE -> null
                                        else -> canvasElement.contentId?.let { id -> contentItems.firstOrNull { it.id == id } }
                                    }
                                    val quranAyah = if (canvasElement.kind == WidgetCanvasElementKind.QURAN_VERSE) resolveWidgetQuranAyah(quranPackage, canvasElement.contentId) else null
                                    val body = if (canvasElement.kind == WidgetCanvasElementKind.QURAN_VERSE) quranAyah?.text else selectedContent?.body ?: canvasElement.text
                                    if (!body.isNullOrBlank()) {
                                        val title = if (canvasElement.kind == WidgetCanvasElementKind.QURAN_VERSE && quranAyah != null) {
                                            quranPackage?.surahArabicNames?.get(quranAyah.surahNumber)?.let { "$it • آية ${quranAyah.ayahNumber}" }
                                        } else selectedContent?.title
                                        title?.takeIf { it.isNotBlank() }?.let {
                                            Text(it, style = TextStyle(color = ColorProvider(elementAccent), fontSize = (elementFontSize - 1).coerceAtLeast(8).sp))
                                        }
                                        Text(body, style = TextStyle(color = ColorProvider(elementForeground), fontSize = elementFontSize.sp))
                                        selectedContent?.sourceOrReference?.let {
                                            Text(it, style = TextStyle(color = ColorProvider(elementMuted), fontSize = 8.sp))
                                        }
                                    } else {
                                        val prompt = when (canvasElement.kind) {
                                            WidgetCanvasElementKind.DHIKR_STATIC -> "اختر ذكرًا محفوظًا من مكتبة المحتوى"
                                            WidgetCanvasElementKind.DHIKR_ROTATING -> "أضف أذكارًا إلى مكتبة المحتوى لتدويرها"
                                            WidgetCanvasElementKind.QURAN_VERSE -> if (quranPackage == null) "ثبّت حزمة المصحف من مركز التنزيلات" else "اختر السورة والآية من إعدادات الويدجت"
                                            else -> "اكتب النص في خصائص العنصر"
                                        }
                                        Text(prompt, style = TextStyle(color = ColorProvider(elementMuted), fontSize = elementFontSize.sp))
                                    }
                                }
                                else -> {
                                    if (selectedTexts.isEmpty()) {
                                        Text("اختر نصًا من استوديو الويدجت", style = TextStyle(color = ColorProvider(elementMuted), fontSize = elementFontSize.sp))
                                    } else {
                                        selectedTexts.forEach { item ->
                                            Spacer(GlanceModifier.height(3.dp))
                                            if (item.title.isNotBlank()) Text(
                                                item.title,
                                                style = TextStyle(color = ColorProvider(elementAccent), fontSize = (elementFontSize - 1).coerceAtLeast(8).sp)
                                            )
                                            Text(item.body, style = TextStyle(color = ColorProvider(elementForeground), fontSize = elementFontSize.sp))
                                            item.sourceOrReference?.let {
                                                Text(it, style = TextStyle(color = ColorProvider(elementMuted), fontSize = 8.sp))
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
                    Spacer(GlanceModifier.height(if (hasCanvasComposition) 0.dp else if (config?.layout == DashboardWidgetLayout.COMPACT) 3.dp else 6.dp))
                }
                if (hasCanvasComposition && previousCanvasRowBottom < 100) {
                    Spacer(GlanceModifier.height(innerWidgetHeight * ((100 - previousCanvasRowBottom) / 100f)))
                }
                if (config == null) {
                    Text("افتح استوديو الويدجت لتخصيص هذه اللوحة", style = TextStyle(color = ColorProvider(palette.muted), fontSize = 9.sp))
                }
            }
            }
        }
    }
}
}
