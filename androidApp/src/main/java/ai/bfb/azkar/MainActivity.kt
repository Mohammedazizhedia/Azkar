package ai.bfb.azkar

import ai.bfb.azkar.domain.CounterProgress
import ai.bfb.azkar.domain.content.*
import ai.bfb.azkar.data.counter.SharedPreferencesCounterProgressRepository
import ai.bfb.azkar.data.calendar.IslamicCalendarPreferencesStore
import ai.bfb.azkar.data.dailyplan.DailyPlanDhikrProgressStore
import ai.bfb.azkar.data.dailyplan.DailyPlanDateProgressStore
import ai.bfb.azkar.data.dailyplan.DailyPlanMutationLock
import ai.bfb.azkar.data.session.SharedPreferencesFocusSessionRepository
import ai.bfb.azkar.data.user.SharedPreferencesFavoritesRepository
import ai.bfb.azkar.data.user.SharedPreferencesNotesRepository
import ai.bfb.azkar.data.user.SharedPreferencesDhikrPersonalizationRepository
import ai.bfb.azkar.data.user.SharedPreferencesIjtihadiCountRulesRepository
import ai.bfb.azkar.data.user.PersonalDhikrLibraryStore
import ai.bfb.azkar.domain.personal.PersonalDhikrLibrary
import ai.bfb.azkar.domain.personal.PersonalDhikrRecord
import ai.bfb.azkar.domain.personal.PersonalDhikrSourceKind
import ai.bfb.azkar.domain.personal.PersonalDhikrQuranSource
import ai.bfb.azkar.data.settings.SharedPreferencesSettingsRepository
import ai.bfb.azkar.data.settings.OperationalDaySettingsRepository
import ai.bfb.azkar.domain.dailyplan.OperationalDayMode
import ai.bfb.azkar.data.experience.SharedPreferencesAdhkarExperiencePreferencesRepository
import ai.bfb.azkar.domain.experience.AdhkarCurtainPreferences
import ai.bfb.azkar.domain.experience.DrawerPresentation
import ai.bfb.azkar.domain.experience.CurtainOrder
import ai.bfb.azkar.domain.experience.HiddenAdhkarRestorationPreferences
import ai.bfb.azkar.domain.experience.HiddenAdhkarRestorationPolicy
import ai.bfb.azkar.domain.experience.BubbleDhikrCandidate
import ai.bfb.azkar.domain.experience.BubbleDhikrSelector
import ai.bfb.azkar.domain.settings.AppSettings
import ai.bfb.azkar.settings.SettingsFlowPolicy
import ai.bfb.azkar.domain.settings.AccessibilitySettings
import ai.bfb.azkar.domain.settings.AppearanceMode
import ai.bfb.azkar.domain.settings.IconStyleOption
import ai.bfb.azkar.icons.AzkarIconTokens
import ai.bfb.azkar.icons.resolveAzkarIconDrawable
import ai.bfb.azkar.domain.settings.CompletionBehavior
import ai.bfb.azkar.domain.settings.TimeFormatPreference
import ai.bfb.azkar.domain.settings.ThemeId
import ai.bfb.azkar.domain.settings.ThemePaletteColors
import ai.bfb.azkar.domain.settings.ThemePaletteCustomization
import ai.bfb.azkar.domain.settings.FontFamilyChoice
import ai.bfb.azkar.domain.settings.AdhkarCardDesign
import ai.bfb.azkar.domain.settings.GlassMaterial
import ai.bfb.azkar.domain.settings.HomeCardStyle
import ai.bfb.azkar.domain.settings.HomeIconFamily
import ai.bfb.azkar.domain.settings.HomeDensity
import ai.bfb.azkar.domain.settings.HomeThemeMode
import ai.bfb.azkar.domain.settings.HomeBackgroundFit
import ai.bfb.azkar.domain.settings.HomeCardOverride
import ai.bfb.azkar.domain.session.FocusSessionState
import ai.bfb.azkar.domain.export.DhikrExportFormat
import ai.bfb.azkar.domain.export.DhikrExportRecord
import ai.bfb.azkar.domain.export.DhikrExporter
import ai.bfb.azkar.data.analytics.SharedPreferencesCounterActivityRepository
import ai.bfb.azkar.domain.analytics.CounterActivityEvent
import ai.bfb.azkar.domain.suggestions.SmartDhikrCandidate
import ai.bfb.azkar.domain.suggestions.SmartDhikrSuggestionEngine
import ai.bfb.azkar.data.trash.SharedPreferencesDhikrTrashRepository
import ai.bfb.azkar.data.visibility.SharedPreferencesDhikrVisibilityHistoryRepository
import ai.bfb.azkar.domain.visibility.DhikrVisibilityHistory
import ai.bfb.azkar.domain.visibility.DhikrVisibilityOperation
import ai.bfb.azkar.domain.visibility.DhikrVisibilityOperationKind
import ai.bfb.azkar.domain.trash.TrashEntry
import ai.bfb.azkar.data.widget.SharedPreferencesPrayerDashboardRepository
import ai.bfb.azkar.data.weather.MetNoWeatherRepository
import ai.bfb.azkar.data.weather.MetNoWeatherSnapshot
import ai.bfb.azkar.data.prayer.SharedPreferencesPrayerAccountabilityRepository
import ai.bfb.azkar.data.quran.QuranOfflinePackageRepository
import ai.bfb.azkar.data.quranws.QuranWsPageStore
import ai.bfb.azkar.data.quranws.QuranWsTajweedSchemeStore
import ai.bfb.azkar.data.quran.SharedPreferencesQuranReadingSettingsRepository
import ai.bfb.azkar.domain.quran.QuranReadingPreferences
import ai.bfb.azkar.domain.quran.MushafPaperTheme
import ai.bfb.azkar.domain.quran.QuranWirdTargetKind
import ai.bfb.azkar.domain.quran.QuranWirdTargetResolver
import ai.bfb.azkar.domain.dailyplan.ProjectedPlanItem
import ai.bfb.azkar.domain.dailyplan.QuranPlanSessionContext
import ai.bfb.azkar.domain.navigation.AdhkarCounterMode
import ai.bfb.azkar.domain.navigation.AdhkarLaunchOrigin
import ai.bfb.azkar.domain.navigation.AdhkarLaunchRequest
import ai.bfb.azkar.domain.navigation.AdhkarReturnDestination
import ai.bfb.azkar.domain.navigation.AdhkarReturnToken
import ai.bfb.azkar.domain.widget.PrayerDashboardPreferences
import ai.bfb.azkar.domain.widget.prayerTimesFor
import ai.bfb.azkar.domain.widget.PrayerTimeSource
import ai.bfb.azkar.domain.widget.PrayerTimeCalculator
import ai.bfb.azkar.domain.widget.PrayerCoordinates
import ai.bfb.azkar.domain.widget.PrayerTimesDay
import ai.bfb.azkar.domain.widget.PrayerName
import ai.bfb.azkar.domain.widget.PrayerCountdownCalculator
import ai.bfb.azkar.domain.widget.ArabicDashboardDate
import java.util.UUID
import java.security.MessageDigest

import android.content.Context
import android.net.Uri
import android.graphics.BitmapFactory
import android.content.Intent
import android.provider.OpenableColumns
import android.view.HapticFeedbackConstants
import android.view.SoundEffectConstants
import android.os.Bundle
import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.io.File
import java.io.FileOutputStream
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.util.Locale
import java.time.ZoneId
import androidx.activity.ComponentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.ProcessLifecycleOwner
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.setContent
import androidx.compose.ui.window.Dialog
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.gestures.awaitHorizontalTouchSlopOrCancellation
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.horizontalDrag
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import ai.bfb.azkar.ui.reorder.unifiedAdhkarDragHandle
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.foundation.Canvas
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.em
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.platform.LocalView
import androidx.compose.foundation.isSystemInDarkTheme
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

internal data class Dhikr(
    val id: String,
    val title: String,
    val text: String,
    val virtue: String,
    val source: String,
    val initialTarget: Int,
    val ijtihadiTarget: Int? = null,
    val targetOptions: List<Int> = emptyList(),
    val categoryId: String = "sample",
    val collectionId: String = categoryId,
    val categoryLabel: String = "أذكار",
    val subgroupId: String? = null,
    val subgroupLabel: String? = null,
    val subgroupIds: List<String> = subgroupId?.let(::listOf).orEmpty(),
    val subgroupLabels: List<String> = subgroupLabel?.let(::listOf).orEmpty(),
    val repetitionDescription: String? = null,
    val repetitionNeedsReview: Boolean = false,
    val editorialStatus: ai.bfb.azkar.domain.content.EditorialStatus = ai.bfb.azkar.domain.content.EditorialStatus.USER_SUBMITTED_UNVERIFIED,
    val canonicalDhikrId: String = id,
    val sourceDefaultCount: Int? = initialTarget,
    val timingNoteAr: String? = null,
    val occasionTriggers: List<HijriOccasionTrigger> = emptyList()
)

internal fun Dhikr.belongsToSubgroup(id: String): Boolean = id == subgroupId || id in subgroupIds

internal fun Dhikr.belongsToCollection(id: String): Boolean = categoryId == id || collectionId == id

internal fun Dhikr.subgroupMemberships(): List<Pair<String, String>> =
    subgroupIds.mapIndexedNotNull { index, id ->
        val label = subgroupLabels.getOrNull(index) ?: if (id == subgroupId) subgroupLabel else null
        label?.takeIf { it.isNotBlank() }?.let { id to it }
    }.distinctBy { it.first }

internal fun ContentPackage.toDisplayAdhkar(): List<Dhikr> {
    val byId = dhikr.associateBy { it.id }
    return placements.sortedWith(compareBy<DhikrPlacement>({ it.collection.ordinal }, { it.position }))
        .mapNotNull { placement ->
            val item = byId[placement.dhikrId] ?: return@mapNotNull null
            Dhikr(
                id = placement.id,
                title = item.titleAr,
                text = item.bodyAr,
                virtue = item.virtueAr.orEmpty(),
                source = item.referenceText ?: "لم يُدرج مصدر لهذا الذكر في الحزمة.",
                initialTarget = placement.repetition.defaultCount
                    ?: placement.repetition.options.firstOrNull() ?: 1,
                sourceDefaultCount = placement.repetition.defaultCount,
                timingNoteAr = placement.timingNoteAr,
                ijtihadiTarget = placement.repetition.ijtihadiCount,
                targetOptions = if (placement.repetition.selectionPolicy == CountSelectionPolicy.USER_SELECTABLE) {
                    placement.repetition.options.distinct()
                } else emptyList(),
                collectionId = when (placement.collection) {
                    DhikrCollection.MORNING -> "morning"
                    DhikrCollection.EVENING -> "evening"
                    DhikrCollection.AFTER_PRAYER -> "after_prayer"
                    DhikrCollection.GENERAL -> "general"
                },
                categoryId = placement.sectionId ?: when (placement.collection) {
                    DhikrCollection.MORNING -> "morning"
                    DhikrCollection.EVENING -> "evening"
                    DhikrCollection.AFTER_PRAYER -> "after_prayer"
                    DhikrCollection.GENERAL -> "general"
                },
                categoryLabel = placement.sectionTitleAr ?: collectionLabel(when (placement.collection) {
                    DhikrCollection.MORNING -> "morning"
                    DhikrCollection.EVENING -> "evening"
                    DhikrCollection.AFTER_PRAYER -> "after_prayer"
                    DhikrCollection.GENERAL -> "general"
                }),
                subgroupId = placement.subgroupId,
                subgroupLabel = placement.subgroupTitleAr,
                subgroupIds = placement.subgroupIds,
                subgroupLabels = placement.subgroupTitlesAr,
                repetitionDescription = placement.repetition.sourceTextAr ?: placement.repetition.noteAr,
                repetitionNeedsReview = placement.repetition.selectionPolicy == CountSelectionPolicy.EDITORIAL_REVIEW_REQUIRED,
                editorialStatus = item.editorialStatus,
                canonicalDhikrId = item.id,
                occasionTriggers = placement.occasionTriggers
            )
        }
}

internal fun editorialStatusColor(status: ai.bfb.azkar.domain.content.EditorialStatus): Color = when (status) {
    ai.bfb.azkar.domain.content.EditorialStatus.VERIFIED -> Color(0xFF27865A)
    ai.bfb.azkar.domain.content.EditorialStatus.IJTIHAD -> Color(0xFF8067B8)
    ai.bfb.azkar.domain.content.EditorialStatus.USER_SUBMITTED_UNVERIFIED -> Color(0xFFB87524)
    ai.bfb.azkar.domain.content.EditorialStatus.UNDER_REVIEW -> Color(0xFF3976B8)
    ai.bfb.azkar.domain.content.EditorialStatus.REJECTED -> Color(0xFFB94C52)
}

private fun colorLuminance(color: Color): Double {
    fun linear(channel: Float): Double {
        val value = channel.toDouble()
        return if (value <= 0.04045) value / 12.92 else Math.pow((value + 0.055) / 1.055, 2.4)
    }
    return 0.2126 * linear(color.red) + 0.7152 * linear(color.green) + 0.0722 * linear(color.blue)
}

private fun contrastRatio(first: Color, second: Color): Double {
    val a = colorLuminance(first)
    val b = colorLuminance(second)
    return (maxOf(a, b) + 0.05) / (minOf(a, b) + 0.05)
}

/** Adjusts a foreground only as far as needed to meet WCAG AA on every supplied surface. */
private fun compositeTextColor(foreground: Color, background: Color): Color {
    val alpha = foreground.alpha
    return Color(
        red = foreground.red * alpha + background.red * (1f - alpha),
        green = foreground.green * alpha + background.green * (1f - alpha),
        blue = foreground.blue * alpha + background.blue * (1f - alpha),
        alpha = 1f
    )
}

private fun compositeSurfaceOver(surface: Color, backdrop: Color): Color {
    val alpha = surface.alpha
    return Color(
        red = surface.red * alpha + backdrop.red * (1f - alpha),
        green = surface.green * alpha + backdrop.green * (1f - alpha),
        blue = surface.blue * alpha + backdrop.blue * (1f - alpha),
        alpha = 1f
    )
}

private fun renderedSurfaceCandidates(surface: Color): List<Color> =
    if (surface.alpha >= 0.999f) listOf(surface.copy(alpha = 1f))
    else listOf(
        compositeSurfaceOver(surface, Color.Black),
        compositeSurfaceOver(surface, Color.White)
    )

private fun contrastAgainst(foreground: Color, background: Color): Double =
    contrastRatio(compositeTextColor(foreground, background), background)

/**
 * Resolves one opaque foreground that is readable on every supplied rendered surface.
 * Candidate colors are evaluated against alpha-composited backgrounds; when a requested
 * contrast is mathematically impossible across all surfaces (for example pure black and
 * pure white simultaneously), the resolver returns the candidate with the strongest
 * worst-case contrast instead of falsely claiming that either black or white is safe.
 */
private fun Color.toHexRgb(): String = String.format(Locale.US, "#%02X%02X%02X", (red * 255f).toInt().coerceIn(0, 255), (green * 255f).toInt().coerceIn(0, 255), (blue * 255f).toInt().coerceIn(0, 255))

internal fun ensureContrast(foreground: Color, backgrounds: List<Color>, minimum: Double = 4.5): Color {
    val surfaces = backgrounds.ifEmpty { listOf(Color.White) }
    val base = foreground.copy(alpha = 1f)
    val renderedSurfaces = surfaces.flatMap(::renderedSurfaceCandidates)
    fun worstCase(candidate: Color): Double =
        renderedSurfaces.minOf { background -> contrastAgainst(candidate, background) }

    if (worstCase(foreground) >= minimum) return foreground
    val candidates = buildList {
        add(base)
        for (step in 1..100) {
            val fraction = step / 100f
            add(androidx.compose.ui.graphics.lerp(base, Color.White, fraction))
            add(androidx.compose.ui.graphics.lerp(base, Color.Black, fraction))
        }
        add(Color.White)
        add(Color.Black)
    }
    val passing = candidates.filter { worstCase(it) >= minimum }
    val selected = if (passing.isNotEmpty()) {
        passing.minBy { candidate ->
            kotlin.math.abs(candidate.red - base.red) +
                kotlin.math.abs(candidate.green - base.green) +
                kotlin.math.abs(candidate.blue - base.blue)
        }
    } else {
        candidates.maxBy { worstCase(it) }
    }
    return selected.copy(alpha = 1f)
}

private fun bestOnColor(background: Color): Color =
    if (contrastRatio(Color.White, background) >= contrastRatio(Color.Black, background)) Color.White else Color.Black

private fun isColorDark(color: Color): Boolean {
    val luminance = 0.2126 * color.red + 0.7152 * color.green + 0.0722 * color.blue
    return luminance < 0.48
}

class MainActivity : ComponentActivity() {
    override fun onStart() {
        super.onStart()
        OutsideAppDhikrBubbleService.setAppForeground(this, true)
    }

    override fun onStop() {
        // A configuration change (for example tablet rotation) immediately recreates the
        // activity; it is not a real app-background transition and must not flash the overlay.
        if (!isChangingConfigurations) {
            OutsideAppDhikrBubbleService.setAppForeground(this, false)
        }
        super.onStop()
    }

    override fun onResume() {
        super.onResume()
        // A daily-plan alarm may have been consumed while notification permission
        // was denied. Rebuild the upcoming window whenever the user returns after
        // changing notification permission in system settings.
        runCatching { DailyPlanAlarmScheduler.deliverPendingIfPermitted(this) }
        runCatching { PrayerAlarmScheduler.deliverPendingPostPrayerFollowUpsIfPermitted(this) }
        runCatching { DailyPlanAlarmScheduler.scheduleUpcoming(this) }
        // Reconcile prayer follow-ups on launch/resume, including the first run
        // when the default 30-minute post-prayer reminders have no saved preference yet.
        runCatching { PrayerAlarmScheduler.scheduleUpcoming(this) }
        // A DND restoration alarm may have fired while policy access was revoked.
        // Reconcile it when returning from system settings or reopening the app.
        restorePrayerQuietModeIfExpired(this)
        val bubblePreferences = runCatching {
            SharedPreferencesAdhkarExperiencePreferencesRepository(applicationContext).loadBubble()
        }.getOrDefault(ai.bfb.azkar.domain.experience.DhikrBubblePreferences())
        OutsideAppDhikrBubbleService.sync(
            applicationContext,
            bubblePreferences,
            null,
            appForeground = true
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            androidx.compose.runtime.CompositionLocalProvider(
                androidx.compose.ui.platform.LocalLayoutDirection provides androidx.compose.ui.unit.LayoutDirection.Rtl,
                androidx.compose.material3.LocalTextStyle provides androidx.compose.ui.text.TextStyle(
                    fontFamily = AzkarFonts.ibmPlexSansArabic(this@MainActivity),
                    fontFeatureSettings = "tnum"
                )
            ) {
                AzkarApp(
                    openDailyPlan = intent?.getBooleanExtra("open_daily_plan", false) == true,
                    openPrayerAccountability = intent?.getBooleanExtra("open_prayer_accountability", false) == true,
                    initialPrayerName = intent?.getStringExtra("open_prayer_name"),
                    initialPlanDhikrId = intent?.getStringExtra("open_plan_task_dhikr_id"),
                    initialPlanTaskId = intent?.getStringExtra("open_plan_task_id"),
                    initialPlanDate = intent?.getStringExtra("open_plan_task_date")
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AzkarApp(
    openDailyPlan: Boolean = false,
    openPrayerAccountability: Boolean = false,
    initialPrayerName: String? = null,
    initialPlanDhikrId: String? = null,
    initialPlanTaskId: String? = null,
    initialPlanDate: String? = null
) {
    val context = LocalContext.current
    val view = LocalView.current
    val activityWindow = (view.context as? ComponentActivity)?.window
    val activity = view.context as? ComponentActivity
    val originalRequestedOrientation = remember(activity) {
        activity?.requestedOrientation ?: android.content.pm.ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
    }
    val prefs = remember { context.getSharedPreferences("azkar_preferences", Context.MODE_PRIVATE) }
    val ijtihadiCountRulesRepository = remember(context) {
        SharedPreferencesIjtihadiCountRulesRepository(context.applicationContext)
    }
    val initialIjtihadiCountStorage = remember(ijtihadiCountRulesRepository) {
        runCatching {
            ijtihadiCountRulesRepository.loadRules() to ijtihadiCountRulesRepository.loadPlacementOverrides()
        }
    }
    var ijtihadiCountRules by remember(ijtihadiCountRulesRepository) {
        mutableStateOf(initialIjtihadiCountStorage.getOrNull()?.first.orEmpty())
    }
    var ijtihadiPlacementOverrides by remember(ijtihadiCountRulesRepository) {
        mutableStateOf(initialIjtihadiCountStorage.getOrNull()?.second.orEmpty())
    }
    var ijtihadiRuleStorageError by remember(ijtihadiCountRulesRepository) {
        mutableStateOf(initialIjtihadiCountStorage.exceptionOrNull()?.message)
    }
    val quranReadingSettingsRepository = remember(context) {
        SharedPreferencesQuranReadingSettingsRepository(context.applicationContext)
    }
    var quranReadingPreferences by remember(quranReadingSettingsRepository) {
        mutableStateOf(runCatching { quranReadingSettingsRepository.loadReading() }.getOrDefault(QuranReadingPreferences()))
    }
    val settingsRepository = remember(context) {
        SharedPreferencesSettingsRepository(context.applicationContext)
    }
    // Serialize settings writes and keep synchronous SharedPreferences.commit() off the UI thread.
    val settingsSaveScope = rememberCoroutineScope()
    val settingsSaveMutex = remember { Mutex() }
    val operationalDaySettingsRepository = remember(context) {
        OperationalDaySettingsRepository(context.applicationContext)
    }
    var operationalDayMode by remember(operationalDaySettingsRepository) {
        mutableStateOf(OperationalDayMode.MIDNIGHT_TO_MIDNIGHT)
    }
    var operationalDaySettingsError by remember(operationalDaySettingsRepository) { mutableStateOf<String?>(null) }
    var operationalDaySettingsLoaded by remember(operationalDaySettingsRepository) { mutableStateOf(false) }
    LaunchedEffect(operationalDaySettingsRepository) {
        val result = withContext(Dispatchers.IO) { runCatching { operationalDaySettingsRepository.loadMode() } }
        result.onSuccess { operationalDayMode = it; operationalDaySettingsError = null }
            .onFailure { operationalDaySettingsError = it.message ?: "تعذر قراءة إعداد بداية اليوم" }
        operationalDaySettingsLoaded = true
    }
    fun saveOperationalDayMode(mode: OperationalDayMode) {
        if (!operationalDaySettingsLoaded || operationalDaySettingsError != null) {
            android.widget.Toast.makeText(context, operationalDaySettingsError ?: "جارٍ تحميل إعداد بداية اليوم", android.widget.Toast.LENGTH_LONG).show()
            return
        }
        settingsSaveScope.launch {
            runCatching { withContext(Dispatchers.IO) { operationalDaySettingsRepository.saveMode(mode) } }
                .onSuccess { operationalDayMode = mode; operationalDaySettingsError = null }
                .onFailure { failure ->
                    operationalDaySettingsError = failure.message ?: "تعذر حفظ بداية اليوم"
                    android.widget.Toast.makeText(context, operationalDaySettingsError, android.widget.Toast.LENGTH_LONG).show()
                }
        }
    }
    val experiencePreferencesRepository = remember(context) {
        SharedPreferencesAdhkarExperiencePreferencesRepository(context.applicationContext)
    }
    var restorationPreferences by remember(experiencePreferencesRepository) {
        mutableStateOf(runCatching { experiencePreferencesRepository.loadRestoration() }.getOrDefault(HiddenAdhkarRestorationPreferences()))
    }
    val counterProgressRepository = remember(context) {
        SharedPreferencesCounterProgressRepository(context.applicationContext)
    }
    val globalAdhkarSessionGateway = remember(counterProgressRepository) {
        GlobalPlacementAdhkarSessionGateway(counterProgressRepository)
    }
    var lifetimeTotalRevision by remember(counterProgressRepository) { mutableIntStateOf(0) }
    var appWideLifetimeTotal by remember { mutableLongStateOf(0L) }
    fun saveGlobalPlacementCount(placementId: String, count: Int, eventId: String = UUID.randomUUID().toString()): Int =
        globalAdhkarSessionGateway.apply(
            placementId = placementId,
            eventId = eventId,
            action = AdhkarCounterAction.SET,
            requestedCount = count.coerceAtLeast(0)
        )
    val dailyPlanDhikrProgressStore = remember(context) {
        DailyPlanDhikrProgressStore(context.applicationContext)
    }
    val counterActivityRepository = remember(context) {
        SharedPreferencesCounterActivityRepository(context.applicationContext)
    }
    val dailyCounterAggregateRepository = remember(context) {
        ai.bfb.azkar.data.counter.OperationalDayCounterAggregateRepository(context.applicationContext)
    }
    var operationalDayTotal by remember(dailyCounterAggregateRepository) { mutableIntStateOf(0) }
    var operationalDayHistory by remember(dailyCounterAggregateRepository) {
        mutableStateOf<Map<String, Int>>(emptyMap())
    }
    LaunchedEffect(dailyCounterAggregateRepository, operationalDaySettingsLoaded, operationalDayMode) {
        if (operationalDaySettingsLoaded) {
            while (true) {
                val totals = withContext(Dispatchers.IO) {
                    val date = runCatching {
                        resolveOperationalDateForMode(context, operationalDayMode, Instant.now())
                    }.getOrNull()
                    val daily = date?.let { dailyCounterAggregateRepository.loadDailyTotal(it.toString()) } ?: 0
                    val history = date?.let {
                        dailyCounterAggregateRepository.loadDailyTotals(it.minusDays(365).toString(), it.toString())
                    }.orEmpty()
                    Triple(daily, dailyCounterAggregateRepository.loadAppWideLifetimeTotal(), history)
                }
                operationalDayTotal = totals.first
                appWideLifetimeTotal = totals.second
                operationalDayHistory = totals.third
                kotlinx.coroutines.delay(60_000)
            }
        }
    }
    val focusSessionRepository = remember(context) {
        SharedPreferencesFocusSessionRepository(context.applicationContext)
    }
    val favoritesRepository = remember(context) {
        SharedPreferencesFavoritesRepository(context.applicationContext)
    }
    val notesRepository = remember(context) {
        SharedPreferencesNotesRepository(context.applicationContext)
    }
    val initialFocusStorageLoad = remember(focusSessionRepository) {
        runCatching { focusSessionRepository.loadActive() to focusSessionRepository.history() }
    }
    var focusSession by remember(focusSessionRepository) {
        mutableStateOf(initialFocusStorageLoad.getOrNull()?.first)
    }
    var sessionHistory by remember(focusSessionRepository) {
        mutableStateOf(initialFocusStorageLoad.getOrNull()?.second.orEmpty())
    }
    var showFocusMode by remember { mutableStateOf(false) }
    var focusSessionStorageError by remember(focusSessionRepository) {
        mutableStateOf(initialFocusStorageLoad.exceptionOrNull()?.let { it.message ?: "تعذر قراءة جلسة التركيز المحفوظة" })
    }
    fun reloadFocusSessionStorage() {
        runCatching { focusSessionRepository.loadActive() to focusSessionRepository.history() }
            .onSuccess { (active, history) ->
                focusSession = active
                sessionHistory = history
                focusSessionStorageError = null
            }
            .onFailure {
                focusSessionStorageError = it.message ?: "تعذر قراءة جلسة التركيز المحفوظة"
            }
    }
    fun persistFocusSession(session: FocusSessionState) {
        runCatching { focusSessionRepository.saveActive(session) }
            .onSuccess {
                focusSession = session
                focusSessionStorageError = null
            }
            .onFailure {
                focusSessionStorageError = it.message ?: "تعذر حفظ جلسة التركيز"
                showFocusMode = false
            }
    }
    val initialAppSettingsLoad = remember(settingsRepository) { runCatching { settingsRepository.load() } }
    var appSettings by remember(settingsRepository) {
        mutableStateOf(initialAppSettingsLoad.getOrDefault(AppSettings()))
    }
    var appSettingsLoadError by remember(settingsRepository) {
        mutableStateOf(initialAppSettingsLoad.exceptionOrNull()?.let { it.message ?: "تعذر قراءة إعدادات التطبيق" })
    }
    // A failed older write must never roll back a newer in-flight settings edit.
    var appSettingsSaveGeneration by remember(settingsRepository) { mutableIntStateOf(0) }
    fun reloadAppSettings() {
        runCatching { settingsRepository.load() }
            .onSuccess {
                appSettings = it
                appSettingsLoadError = null
            }
            .onFailure {
                appSettingsLoadError = it.message ?: "تعذر قراءة إعدادات التطبيق"
            }
    }
    fun persistAppSettings(
        settings: AppSettings,
        refreshWidgets: Boolean = false,
        onSuccess: (() -> Unit)? = null
    ) {
        // Block writes only while the initial settings snapshot is unavailable. A transient
        // save failure must not permanently disable subsequent retry attempts.
        if (initialAppSettingsLoad.isFailure && appSettingsLoadError != null) return
        // Capture the immutable settings snapshot now; the mutex preserves request order.
        appSettingsSaveGeneration += 1
        val saveGeneration = appSettingsSaveGeneration
        settingsSaveScope.launch {
            settingsSaveMutex.withLock {
                runCatching {
                    withContext(Dispatchers.IO) {
                        settingsRepository.save(settings)
                    }
                }.onSuccess {
                    // Keep the newest optimistic UI snapshot visible while older writes drain.
                    if (SettingsFlowPolicy.shouldApplySettingsSaveEffects(
                            saveGeneration,
                            appSettingsSaveGeneration
                        )
                    ) {
                        appSettings = settings
                        appSettingsLoadError = null
                        onSuccess?.invoke()
                        if (refreshWidgets) WidgetRefreshWorker.requestRefresh(context)
                    }
                }.onFailure { failure ->
                    // UI callbacks optimistically update appSettings. If the latest write
                    // fails, restore the last durable snapshot; never overwrite a newer edit.
                    if (saveGeneration == appSettingsSaveGeneration) {
                        runCatching {
                            withContext(Dispatchers.IO) { settingsRepository.load() }
                        }.onSuccess { persistedSettings ->
                            // Re-check after the suspendable reload: a newer edit may have
                            // arrived while the durable snapshot was being read.
                            if (SettingsFlowPolicy.shouldApplySettingsRecovery(
                                    saveGeneration,
                                    appSettingsSaveGeneration
                                )
                            ) {
                                appSettings = persistedSettings
                                appSettingsLoadError = failure.message ?: "تعذر حفظ إعدادات التطبيق"
                                if (refreshWidgets) WidgetRefreshWorker.requestRefresh(context)
                            }
                        }.onFailure { reloadFailure ->
                            if (SettingsFlowPolicy.shouldApplySettingsRecovery(
                                    saveGeneration,
                                    appSettingsSaveGeneration
                                )
                            ) {
                                appSettingsLoadError = "${failure.message ?: "تعذر حفظ إعدادات التطبيق"}؛ وتعذرت استعادة الإعدادات المحفوظة: ${reloadFailure.message ?: "خطأ غير معروف"}"
                            }
                        }
                    }
                }
            }
        }
    }
    DisposableEffect(view, showFocusMode, appSettings.keepScreenOnInFocusMode) {
        view.keepScreenOn = showFocusMode && appSettings.keepScreenOnInFocusMode
        onDispose { view.keepScreenOn = false }
    }
    var fontScale by remember(appSettings.accessibility.fontScale) {
        mutableFloatStateOf(appSettings.accessibility.fontScale)
    }
    var showUnverifiedContentWarning by remember { mutableStateOf(prefs.getBoolean("show_unverified_content_warning", true)) }
    var showVerificationColors by remember { mutableStateOf(prefs.getBoolean("show_verification_colors", true)) }
    var verificationColorStyle by remember { mutableStateOf((prefs.getString("verification_color_style", "SIDE_BAR") ?: "SIDE_BAR").takeIf { it in setOf("SIDE_BAR", "CORNER", "BORDER") } ?: "SIDE_BAR") }
    var showCompletedDhikr by remember { mutableStateOf(prefs.getBoolean("show_completed_dhikr", false)) }
    var dailyPlanRemindersEnabled by remember { mutableStateOf(prefs.getBoolean("daily_plan_reminders_enabled", true)) }
    var missedDhikrRemindersEnabled by remember { mutableStateOf(prefs.getBoolean("missed_dhikr_reminders_enabled", false)) }
    var showSettings by remember { mutableStateOf(false) }
    var homeAppearanceDraft by remember(showSettings) { mutableStateOf(appSettings.homeAppearance) }
    var homeImageImportStatus by remember { mutableStateOf<String?>(null) }
    var homeImageImportGeneration by remember { mutableIntStateOf(0) }
    var homePendingImportedImages by remember { mutableStateOf<Set<String>>(emptySet()) }
    val homeImageImportScope = rememberCoroutineScope()
    val homeImagePickerLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
        if (uris.isNotEmpty()) {
            val requestGeneration = homeImageImportGeneration
            homeImageImportScope.launch {
                val imported = withContext(Dispatchers.IO) { uris.mapNotNull { importHomeBackgroundImage(context.applicationContext, it) } }
                if (!SettingsFlowPolicy.shouldAcceptHomeImageImport(requestGeneration, homeImageImportGeneration, showSettings)) {
                    imported.forEach { deleteHomeBackgroundImage(context, it) }
                    return@launch
                }
                if (imported.isNotEmpty()) {
                    val importPlan = SettingsFlowPolicy.planHomeImageImport(homeAppearanceDraft.backgroundImageUris, imported)
                    importPlan.rejectedImportedUris.forEach { deleteHomeBackgroundImage(context, it) }
                    homePendingImportedImages = homePendingImportedImages + imported.filter { it in importPlan.retainedUris }
                    homeAppearanceDraft = homeAppearanceDraft.copy(
                        backgroundImageUris = importPlan.retainedUris,
                        selectedBackgroundImageUri = importPlan.selectedUri.orEmpty()
                    )
                    homeImageImportStatus = if (imported.size < uris.size) "تمت إضافة الصور المتاحة؛ تعذر استيراد بعض الصور أو تجاوزت الحد." else "أصبحت المكتبة تحتوي على ${importPlan.retainedUris.size} صور."
                } else homeImageImportStatus = "تعذر استيراد الصور. جرّب صورًا أصغر من 20 ميجابايت."
            }
        }
    }
    fun discardPendingHomeAppearanceDraft() {
        homeImageImportGeneration += 1
        homePendingImportedImages.forEach { deleteHomeBackgroundImage(context, it) }
        homePendingImportedImages = emptySet()
        homeAppearanceDraft = appSettings.homeAppearance
    }
    var settingsInitialSection by remember { mutableStateOf("general") }
    val openPlanFromNotification = openDailyPlan
    var showDailyPlanV2 by remember { mutableStateOf(openPlanFromNotification) }
    var dailyPlanV2ReturnDate by remember { mutableStateOf<LocalDate?>(null) }
    var returnToV2PlanAfterQuran by remember { mutableStateOf(false) }
    var showTrashDialog by remember { mutableStateOf(false) }
    var showContentManagement by remember { mutableStateOf(false) }
    var returnToSettingsAfterContentManagement by remember { mutableStateOf(false) }
    var showDailyEncyclopediaManager by remember { mutableStateOf(false) }
    var showAzkarManagementCenter by remember { mutableStateOf(false) }
    var showHijriOccasions by remember { mutableStateOf(false) }
    var showIjtihadiCountRules by remember { mutableStateOf(false) }
    var returnToManagementCenterAfterSettings by remember { mutableStateOf(false) }
    val islamicCalendarPreferencesStore = remember(context) {
        IslamicCalendarPreferencesStore(context.applicationContext)
    }
    val hijriOffsetInitialState = remember(islamicCalendarPreferencesStore) {
        val legacyOffset = prefs.getInt("hijri_date_offset_days", 0)
        val loadedOffset = runCatching { islamicCalendarPreferencesStore.loadOffsetDays(legacyOffset) }
        if (loadedOffset.isSuccess) prefs.edit().remove("hijri_date_offset_days").apply()
        loadedOffset.fold(
            onSuccess = { it to null },
            onFailure = { legacyOffset to (it.message ?: "تعذر قراءة تصحيح التقويم الهجري.") }
        )
    }
    var hijriCalendarPreferenceError by remember(islamicCalendarPreferencesStore) {
        mutableStateOf(hijriOffsetInitialState.second)
    }
    var hijriDateOffsetDays by remember(islamicCalendarPreferencesStore) {
        mutableIntStateOf(hijriOffsetInitialState.first)
    }
    var contentRevision by remember { mutableIntStateOf(0) }
    var showWidgetStudio by remember { mutableStateOf(false) }
    var returnToPrayerAfterWidgetStudio by remember { mutableStateOf(false) }
    var returnToSettingsAfterWidgetStudio by remember { mutableStateOf(false) }
    var returnToSettingsAfterPrayerDashboard by remember { mutableStateOf(false) }
    var returnToDailyPlanAfterPrayerDashboard by remember { mutableStateOf(false) }
    var showPrayerDashboard by remember { mutableStateOf(openPrayerAccountability) }
    var openPrayerAccountabilityPanel by remember { mutableStateOf(openPrayerAccountability) }
    var selectedAccountabilityPrayerName by remember { mutableStateOf(initialPrayerName) }
    var showHomeDashboard by remember { mutableStateOf(!openPlanFromNotification && !openPrayerAccountability) }
    var showQuranReader by remember { mutableStateOf(false) }

    // Every entry point must clear competing full-screen routes before mounting the reader.
    fun openQuranReaderDestination() {
        showQuranReader = true
        showHomeDashboard = false
        showPrayerDashboard = false
        showDailyPlanV2 = false
        showContentManagement = false
        showDailyEncyclopediaManager = false
        showAzkarManagementCenter = false
        showHijriOccasions = false
        showIjtihadiCountRules = false
        showSettings = false
        showWidgetStudio = false
    }
    var isQuranImmersiveMode by remember { mutableStateOf(false) }
    var pendingQuranPage by remember { mutableStateOf<Int?>(null) }
    var activeQuranV2Session by remember { mutableStateOf<QuranPlanSessionContext?>(null) }
    var isResolvingQuranPlanTarget by remember { mutableStateOf(false) }
    var selectedDhikrIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var showGroupSelection by remember { mutableStateOf(false) }
    var selectedGroupsForBatch by remember { mutableStateOf<Set<String>>(emptySet()) }
    val batchSelectionCustomGroupsListState = rememberLazyListState()
    var activeBatchCustomGroupDropTargetId by remember { mutableStateOf<String?>(null) }
    var showExportFormats by remember { mutableStateOf(false) }
    var showShareFormats by remember { mutableStateOf(false) }
    var pendingExportText by remember { mutableStateOf<String?>(null) }
    var exportStatus by remember { mutableStateOf<String?>(null) }
    var includePersonalNotesInExport by remember { mutableStateOf(false) }
    val exportDocumentLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val uri = result.data?.data
        val content = pendingExportText
        if (result.resultCode == android.app.Activity.RESULT_OK && uri != null && content != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.bufferedWriter(Charsets.UTF_8)?.use { it.write(content) }
                    ?: error("تعذر فتح ملف التصدير")
            }.onSuccess { exportStatus = "تم حفظ ملف التصدير." }
                .onFailure { exportStatus = it.message ?: "تعذر حفظ ملف التصدير." }
        } else if (result.resultCode != android.app.Activity.RESULT_OK) {
            exportStatus = "تم إلغاء التصدير."
        }
        pendingExportText = null
    }
    var selectedCollection by remember { mutableStateOf("morning") }
    var selectedSubgroupId by remember { mutableStateOf<String?>(null) }
    var userGroupTreeRevision by remember { mutableIntStateOf(0) }
    val initialUserGroupTreeLoad = remember(context) {
        runCatching { ai.bfb.azkar.data.groups.SharedPreferencesUserDhikrGroupRepository(context.applicationContext).loadTree() }
    }
    var userDhikrGroupTree by remember(context) { mutableStateOf(initialUserGroupTreeLoad.getOrNull()) }
    var userGroupTreeError by remember(context) { mutableStateOf(initialUserGroupTreeLoad.exceptionOrNull()?.message) }
    LaunchedEffect(userGroupTreeRevision) {
        runCatching { ai.bfb.azkar.data.groups.SharedPreferencesUserDhikrGroupRepository(context.applicationContext).loadTree() }
            .onSuccess { userDhikrGroupTree = it; userGroupTreeError = null }
            .onFailure { userGroupTreeError = it.message ?: "تعذر تحديث مجموعات الأذكار" }
    }
    var adhkarBrowseLevel by remember { mutableIntStateOf(0) }
    var expandedCategoryIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var contentPackages by remember(context) { mutableStateOf<List<ContentPackage>>(emptyList()) }
    var adhkarGroupIcons by remember(context) { mutableStateOf<Map<String, String>>(emptyMap()) }
    var contentStorageError by remember { mutableStateOf<String?>(null) }
    var contentLoading by remember { mutableStateOf(true) }
    LaunchedEffect(context, contentRevision) {
        contentLoading = true
        val loadResult = withContext(Dispatchers.IO) {
            val repository = LocalContentRepository(context.applicationContext)
            var sourceGroupIcons = emptyMap<String, String>()
            val sourceResult = runCatching {
                val sourceJson = context.assets.open("content/azkar-encyclopedia-v13.source.json")
                    .bufferedReader(Charsets.UTF_8).use { reader -> reader.readText() }
                val root = org.json.JSONObject(sourceJson)
                val icons = linkedMapOf<String, String>()
                val groups = root.optJSONArray("group_catalog")
                if (groups != null) for (index in 0 until groups.length()) {
                    val group = groups.getJSONObject(index)
                    val icon = group.optString("icon").trim()
                    if (icon.isNotEmpty()) icons[group.optString("id")] = icon
                }
                val subgroupCatalog = root.optJSONArray("subgroup_catalog")
                if (subgroupCatalog != null) for (groupIndex in 0 until subgroupCatalog.length()) {
                    val subgroups = subgroupCatalog.getJSONObject(groupIndex).optJSONArray("subgroups") ?: continue
                    for (subgroupIndex in 0 until subgroups.length()) {
                        val subgroup = subgroups.getJSONObject(subgroupIndex)
                        val icon = subgroup.optString("icon").trim()
                        if (icon.isNotEmpty()) icons[subgroup.optString("id")] = icon
                    }
                }
                sourceGroupIcons = icons
                AzkarEncyclopediaJsonImporter.importDraft(sourceJson, stableEncyclopediaBatchId(sourceJson))
            }
            var storageError = sourceResult.exceptionOrNull()?.let {
                it.message ?: "تعذرت قراءة ملف الأذكار المعتمد azkar-encyclopedia-v13.source.json."
            }
            val authoritativePackage = sourceResult.getOrNull()
            val installedPackage = if (authoritativePackage != null) {
                runCatching { repository.installAuthoritativeDraft(authoritativePackage) }
                    .onFailure { failure ->
                        storageError = failure.message ?: "تعذر تثبيت ملف الأذكار المعتمد."
                    }.getOrNull()
            } else null
            // V13 is the only runtime encyclopedia; previous adhkar packages are not fallback sources.
            val storedPackage = installedPackage ?: runCatching { repository.current() }
                .onFailure { failure ->
                    if (storageError.isNullOrBlank()) {
                        storageError = failure.message ?: "تعذر قراءة حزمة الأذكار المحلية."
                    }
                }.getOrNull()
            val activePackage = storedPackage?.takeIf {
                it.contentVersion == "encyclopedia-v13"
            }
            if (activePackage == null && storageError.isNullOrBlank()) {
                storageError = "تعذر تحميل موسوعة V13 المعتمدة. تم الاحتفاظ بالنسخة المحلية القديمة في الأرشيف دون عرضها أو استخدامها."
            }
            Triple(listOfNotNull(activePackage), storageError, sourceGroupIcons)
        }
        contentPackages = loadResult.first
        contentStorageError = loadResult.second
        adhkarGroupIcons = loadResult.third
        contentLoading = false
    }
    val hasUnapprovedContent = contentPackages.any { it.batch.status != BatchStatus.APPROVED }
    val personalDhikrLibraryStore = remember(context) { PersonalDhikrLibraryStore(context.applicationContext) }
    val initialPersonalDhikrLoad = remember(personalDhikrLibraryStore) { runCatching { personalDhikrLibraryStore.load() } }
    var personalDhikrLibrary by remember(personalDhikrLibraryStore) { mutableStateOf(initialPersonalDhikrLoad.getOrNull() ?: PersonalDhikrLibrary(emptyList())) }
    var personalDhikrStorageError by remember(personalDhikrLibraryStore) { mutableStateOf(initialPersonalDhikrLoad.exceptionOrNull()?.message) }
    val userDhikrGroupRepository = remember(context) {
        ai.bfb.azkar.data.groups.SharedPreferencesUserDhikrGroupRepository(context.applicationContext)
    }
    var showQuranExportDestinationDialog by remember { mutableStateOf(false) }
    var pendingQuranExportRecord by remember { mutableStateOf<PersonalDhikrRecord?>(null) }
    var quranExportDestinationGroups by remember { mutableStateOf<List<ai.bfb.azkar.domain.groups.UserDhikrGroup>>(emptyList()) }
    var selectedQuranExportGroupId by remember { mutableStateOf<String?>(null) }
    var quranExportGroupLoadError by remember { mutableStateOf<String?>(null) }
    val personalizationRepository = remember(context) { SharedPreferencesDhikrPersonalizationRepository(context.applicationContext) }
    var personalizationRevision by remember { mutableIntStateOf(0) }
    val allAdhkar = remember(contentPackages, personalizationRevision, personalDhikrLibrary) {
        val packaged = contentPackages.flatMap { it.toDisplayAdhkar() }
        val personal = personalDhikrLibrary.records.map { record ->
            Dhikr(
                id = record.id,
                title = record.title ?: "ذكر شخصي",
                text = record.text,
                virtue = record.benefitOrNotes.orEmpty(),
                source = when (record.sourceKind) {
                    PersonalDhikrSourceKind.QURAN -> (record.quranSource?.sourceName ?: "القرآن الكريم") + " • " + record.sourceLocator.orEmpty()
                    PersonalDhikrSourceKind.EXTERNAL -> record.sourceLabel ?: "مصدر خارجي أضافه المستخدم"
                    PersonalDhikrSourceKind.MANUAL -> record.sourceLabel ?: "ذكر أضافه المستخدم"
                },
                initialTarget = record.defaultRepetitionCount,
                categoryId = "personal",
                categoryLabel = "أذكاري",
                editorialStatus = ai.bfb.azkar.domain.content.EditorialStatus.USER_SUBMITTED_UNVERIFIED,
                canonicalDhikrId = record.id
            )
        }
        val personalRecordIds = personalDhikrLibrary.records.map { it.id }.toSet()
        (packaged + personal).distinctBy { it.id }.map { item ->
            if (item.id in personalRecordIds) item else personalizationRepository.apply(item)
        }
    }
    val legacyLifetimeTotalsForMigration = remember(allAdhkar, counterProgressRepository) {
        val placementBaselines = allAdhkar.groupBy { it.canonicalDhikrId }.mapValues { (_, placements) ->
            placements.sumOf { item -> counterProgressRepository.load(item.id) }
        }
        val storedTotals = counterProgressRepository.loadAllLifetimeTotals()
        (storedTotals.keys + placementBaselines.keys).associateWith { canonicalId ->
            maxOf(storedTotals[canonicalId] ?: 0, placementBaselines[canonicalId] ?: 0)
        }
    }
    LaunchedEffect(dailyCounterAggregateRepository, legacyLifetimeTotalsForMigration, allAdhkar.isNotEmpty()) {
        if (allAdhkar.isNotEmpty()) {
            val appTotal = withContext(Dispatchers.IO) {
                dailyCounterAggregateRepository.migrateLegacyLifetimeTotals(legacyLifetimeTotalsForMigration).appWideLifetimeTotal
            }
            appWideLifetimeTotal = appTotal
        }
    }
    var adhkarCategoryOrder by remember(context) {
        mutableStateOf(prefs.getString("adhkar_category_order", null)?.split("|")?.filter { it.isNotBlank() }.orEmpty())
    }
    var subgroupOrderRevision by remember { mutableIntStateOf(0) }
    val drawerItemCenters = remember { mutableStateMapOf<String, Float>() }
    val drawerScrollState = rememberScrollState()
    val drawerViewportBounds = remember { mutableStateOf(0f to 0f) }
    var activeDrawerDropTargetId by remember { mutableStateOf<String?>(null) }
    var categoryAliasRevision by remember { mutableIntStateOf(0) }
    val drawerCategories = remember(allAdhkar, adhkarCategoryOrder, categoryAliasRevision) {
        val categories = allAdhkar.map { it.categoryId to it.categoryLabel }.distinctBy { it.first } + ("favorites" to "المفضلة")
        val withAliases = categories.map { (id, sourceLabel) ->
            val alias = prefs.getString("adhkar_category_alias_$id", null)?.trim().orEmpty()
            id to alias.ifBlank { sourceLabel }
        }
        val rank = adhkarCategoryOrder.withIndex().associate { it.value to it.index }
        withAliases.sortedBy { pair -> rank[pair.first] ?: Int.MAX_VALUE }
    }
    val latestDrawerCategories by rememberUpdatedState(drawerCategories)
    fun moveDrawerCategory(categoryId: String, delta: Int) {
        val order = latestDrawerCategories.map { it.first }.toMutableList()
        val fromIndex = order.indexOf(categoryId)
        val toIndex = fromIndex + delta
        if (fromIndex < 0 || toIndex !in order.indices) return
        val moving = order.removeAt(fromIndex)
        order.add(toIndex, moving)
        adhkarCategoryOrder = order
        prefs.edit().putString("adhkar_category_order", order.joinToString("|")).apply()
    }
    fun moveDrawerCategoryTo(categoryId: String, targetId: String) {
        if (categoryId == targetId) return
        val currentOrder = latestDrawerCategories.map { it.first }
        val order = ai.bfb.azkar.domain.groups.UnifiedAdhkarReorderPolicy.moveWithinScope(currentOrder, categoryId, targetId)
        adhkarCategoryOrder = order
        prefs.edit().putString("adhkar_category_order", order.joinToString("|")).apply()
    }
    fun moveSubgroupTo(collectionId: String, subgroupId: String, targetId: String) {
        if (subgroupId == targetId) return
        val key = "adhkar_subgroup_order_$collectionId"
        val current = prefs.getString(key, null)?.split("|")?.filter { it.isNotBlank() }.orEmpty()
        val known = allAdhkar.filter { it.belongsToCollection(collectionId) }
            .flatMap { it.subgroupMemberships().map { membership -> membership.first } }.distinct()
        val currentOrder = current.filter { it in known } + known.filterNot { it in current }
        val order = ai.bfb.azkar.domain.groups.UnifiedAdhkarReorderPolicy.moveWithinScope(currentOrder, subgroupId, targetId)
        prefs.edit().putString(key, order.joinToString("|")).apply()
        subgroupOrderRevision++
    }
    fun moveCurtainDhikrTo(collectionId: String, subgroupId: String, dhikrId: String, targetId: String) {
        if (dhikrId == targetId) return
        val scopeId = dhikrOrderScopeId(collectionId, subgroupId)
        val scopedItems = allAdhkar.filter { it.belongsToCollection(collectionId) && it.belongsToSubgroup(subgroupId) }
        val currentOrder = personalizationRepository.ordered(scopeId, scopedItems).map { it.id }
        val order = ai.bfb.azkar.domain.groups.UnifiedAdhkarReorderPolicy.moveWithinScope(currentOrder, dhikrId, targetId)
        personalizationRepository.saveOrder(scopeId, order)
        personalizationRevision++
    }
    LaunchedEffect(contentPackages) {
        selectedSubgroupId = null
        adhkarBrowseLevel = 0
        expandedCategoryIds = emptySet()
    }
    var favoriteIds by remember(favoritesRepository) {
        mutableStateOf(favoritesRepository.loadAll())
    }
    val trashRepository = remember(context) { SharedPreferencesDhikrTrashRepository(context.applicationContext) }
    var trashEntries by remember(trashRepository) { mutableStateOf(runCatching { trashRepository.loadAll() }.getOrDefault(emptyList())) }
    var hiddenDhikrIds by remember(trashRepository) { mutableStateOf(runCatching { trashRepository.hiddenIds() }.getOrDefault(emptySet())) }
    LaunchedEffect(trashRepository) {
        runCatching {
            trashRepository.pruneExpired(System.currentTimeMillis())
            trashEntries = trashRepository.loadAll()
            hiddenDhikrIds = trashRepository.hiddenIds()
        }
    }
    var notes by remember(notesRepository) {
        mutableStateOf(notesRepository.loadAll())
    }
    val todayKey = runCatching { resolveOperationalDateForMode(context, operationalDayMode, Instant.now()).toString() }.getOrDefault(LocalDate.now().toString())
    val hiddenPreferenceKey = "hidden_completed_$todayKey"
    var hiddenCompletedIds by remember(todayKey) {
        mutableStateOf(prefs.getStringSet(hiddenPreferenceKey, emptySet()).orEmpty().toSet())
    }
    val dismissedPreferenceKey = "dismissed_completed_$todayKey"
    var dismissedCompletedIds by remember(todayKey) {
        mutableStateOf(prefs.getStringSet(dismissedPreferenceKey, emptySet()).orEmpty().toSet())
    }
    var completionUndoStack by remember { mutableStateOf<List<DhikrCompletionUndo>>(emptyList()) }
    val visibilityHistoryRepository = remember(context) {
        SharedPreferencesDhikrVisibilityHistoryRepository(context.applicationContext)
    }
    val initialVisibilityHistoryLoad = remember(visibilityHistoryRepository) {
        runCatching { visibilityHistoryRepository.load() }
    }
    var visibilityHistoryError by remember(visibilityHistoryRepository) {
        mutableStateOf(initialVisibilityHistoryLoad.exceptionOrNull()?.message)
    }
    var visibilityHistoryLoaded by remember(visibilityHistoryRepository) { mutableStateOf(true) }
    var visibilityHistory by remember(visibilityHistoryRepository) {
        mutableStateOf(initialVisibilityHistoryLoad.getOrDefault(emptyList()))
    }
    var completionVisibilityOperationIds by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    var showCollectionCounterResetDialog by remember { mutableStateOf(false) }
    var pendingGroupCounterReset by remember { mutableStateOf<Pair<String, String?>?>(null) }

    fun persistVisibilityOperation(
        kind: DhikrVisibilityOperationKind,
        placementIds: List<String>,
        collectionId: String = selectedCollection
    ): String? {
        if (!visibilityHistoryLoaded) {
            runCatching { visibilityHistoryRepository.load() }
                .onSuccess { visibilityHistory = it; visibilityHistoryLoaded = true }
                .onFailure { visibilityHistoryError = it.message ?: "تعذر قراءة سجل الإخفاء" }
        }
        if (visibilityHistoryError != null) return null
        val affected = placementIds.distinct()
        if (affected.isEmpty()) return null
        val operation = DhikrVisibilityOperation(
            kind = kind,
            collectionId = collectionId,
            placementIds = affected,
            scopeKey = todayKey,
            occurredAtEpochMillis = System.currentTimeMillis(),
            previouslyHiddenPlacementIds = hiddenCompletedIds.intersect(affected.toSet()).toList(),
            previouslyDismissedPlacementIds = dismissedCompletedIds.intersect(affected.toSet())
                .minus(hiddenCompletedIds).toList()
        )
        return runCatching {
            val updated = DhikrVisibilityHistory.append(visibilityHistory, operation)
            visibilityHistoryRepository.save(updated)
            visibilityHistory = updated
            visibilityHistoryError = null
            operation.id
        }.getOrElse {
            visibilityHistoryError = it.message ?: "تعذر حفظ سجل الإخفاء"
            null
        }
    }

    fun undoLatestVisibilityChange(expectedOperationId: String? = null): Boolean {
        if (!visibilityHistoryLoaded || visibilityHistoryError != null) return false
        val result = DhikrVisibilityHistory.undoLatest(
            history = visibilityHistory,
            nowEpochMillis = System.currentTimeMillis(),
            expectedOperationId = expectedOperationId
        ) ?: return false
        return runCatching {
            if (result.command.scopeKey.isBlank() || result.command.scopeKey == todayKey) {
                val affected = result.command.placementIds.toSet()
                val restoredHidden = (hiddenCompletedIds - affected) + result.command.restoreHiddenPlacementIds
                val restoredDismissed = (dismissedCompletedIds - affected) + result.command.restoreDismissedPlacementIds
                check(
                    prefs.edit().putStringSet(hiddenPreferenceKey, restoredHidden)
                        .putStringSet(dismissedPreferenceKey, restoredDismissed).commit()
                ) { "تعذر حفظ حالة ظهور الأذكار بعد التراجع" }
                hiddenCompletedIds = restoredHidden
                dismissedCompletedIds = restoredDismissed
            }
            visibilityHistoryRepository.save(result.history)
            visibilityHistory = result.history
            visibilityHistoryError = null
            true
        }.getOrElse {
            visibilityHistoryError = it.message ?: "تعذر التراجع عن آخر عملية"
            false
        }
    }

    var returnToDailyPlanV2AfterDhikr by remember { mutableStateOf(false) }
    var activeDailyPlanDhikrGroupTitle by remember { mutableStateOf<String?>(null) }
    var returnToPrayerDashboardAfterDhikr by remember { mutableStateOf(false) }
    var prayerSessionDhikrIds by remember { mutableStateOf<Set<String>?>(null) }
    var dailyPlanSessionDhikrIds by remember { mutableStateOf<List<String>?>(null) }
    var dailyPlanSessionTargetOverrides by remember { mutableStateOf<Map<String, Int>>(emptyMap()) }
    var dailyPlanSessionContextId by remember { mutableStateOf<String?>(null) }
    // Completion visibility and undo belong to the active plan date and member set, not global lists.
    var planSessionStateDate by remember { mutableStateOf<LocalDate?>(null) }
    var planSessionStateContextId by remember { mutableStateOf<String?>(null) }
    var planSessionMemberIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var planSessionHiddenIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var planSessionDismissedIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var planSessionCompletionUndoStack by remember { mutableStateOf<List<DhikrCompletionUndo>>(emptyList()) }
    var dailyPlanSessionProgress by remember { mutableStateOf<Map<String, Int>>(emptyMap()) }
    var dailyPlanSessionProgressError by remember { mutableStateOf<String?>(null) }
    // Typed launch survives the legacy reader route and becomes the sole handoff contract.
    var activeAdhkarLaunchRequest by remember { mutableStateOf<AdhkarLaunchRequest?>(null) }
    var activeAdhkarSessionGateway by remember { mutableStateOf<AdhkarSessionGateway?>(null) }
    var returnToAdhkarLandingAfterReader by remember { mutableStateOf(false) }
    var returnToHomeDashboardAfterReader by remember { mutableStateOf(false) }
    var pendingAdhkarReturnPosition by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    fun beginDailyPlanDhikrSession(date: LocalDate, memberIds: List<String>, contextId: String? = null) {
        val normalizedMembers = memberIds.toSet()
        if (planSessionStateDate != date || planSessionStateContextId != contextId || planSessionMemberIds != normalizedMembers) {
            planSessionCompletionUndoStack = emptyList()
        }
        val launchRequest = activeAdhkarLaunchRequest?.takeIf {
            it.counterMode == AdhkarCounterMode.DAILY_PLAN_DATE_CONTEXT &&
                it.planDate == date && it.progressContextId == contextId
        }
        activeAdhkarSessionGateway = launchRequest?.let {
            AdhkarSessionGatewayFactory.create(it, counterProgressRepository, dailyPlanDhikrProgressStore)
        }
        runCatching { dailyPlanDhikrProgressStore.load(date) }
            .onSuccess { snapshot ->
                val canonicalIds = memberIds.mapNotNull { memberId ->
                    allAdhkar.firstOrNull { it.id == memberId }?.canonicalDhikrId ?: memberId
                }.distinct()
                val placementByCanonicalId = launchRequest?.canonicalDhikrIdsByPlacementId
                    ?.entries?.associateBy({ it.value }, { it.key }).orEmpty()
                dailyPlanSessionProgress = canonicalIds.associateWith { canonicalId ->
                    val placementId = placementByCanonicalId[canonicalId]
                    if (placementId != null) activeAdhkarSessionGateway?.count(placementId)
                        ?: snapshot.count(canonicalId, contextId)
                    else snapshot.count(canonicalId, contextId)
                }
                dailyPlanSessionProgressError = null
            }
            .onFailure { failure ->
                dailyPlanSessionProgress = emptyMap()
                dailyPlanSessionProgressError = failure.message ?: "تعذر قراءة تقدم أذكار هذا اليوم"
            }
        planSessionStateDate = date
        planSessionStateContextId = contextId
        planSessionMemberIds = normalizedMembers
        dailyPlanSessionContextId = contextId
        // Reopening the same plan shows every member again without changing counters/history.
        planSessionHiddenIds = emptySet()
        planSessionDismissedIds = emptySet()
    }
    fun saveDailyPlanSessionCount(dhikrId: String, count: Int, adjustTotal: Boolean = true, eventId: String = UUID.randomUUID().toString()): Boolean {
        // Session writes must use the date captured when the session began.
        // Falling back to the dashboard date could redirect a late callback after session exit.
        val date = planSessionStateDate ?: return false
        if (dailyPlanSessionProgressError != null) return false
        return runCatching {
            val request = activeAdhkarLaunchRequest?.takeIf {
                it.planDate == date && it.progressContextId == dailyPlanSessionContextId
            }
            val placementId = request?.canonicalDhikrIdsByPlacementId
                ?.entries?.firstOrNull { it.value == dhikrId }?.key
            val gateway = activeAdhkarSessionGateway
            if (gateway != null && placementId != null) {
                gateway.apply(
                    placementId = placementId,
                    eventId = eventId,
                    action = AdhkarCounterAction.SET,
                    requestedCount = count.coerceAtLeast(0),
                    adjustTotal = adjustTotal
                )
            } else {
                dailyPlanDhikrProgressStore.apply(
                    date = date,
                    dhikrId = dhikrId,
                    eventId = eventId,
                    action = DailyPlanDhikrProgressStore.Action.SET,
                    requestedCount = count.coerceAtLeast(0),
                    contextId = dailyPlanSessionContextId,
                    adjustTotal = adjustTotal
                )
            }
        }.onSuccess { savedCount ->
            dailyPlanSessionProgress = dailyPlanSessionProgress + (dhikrId to savedCount)
        }.onFailure { failure ->
            dailyPlanSessionProgressError = failure.message ?: "تعذر حفظ تقدم أذكار هذا اليوم"
        }.isSuccess
    }

    fun isDailyPlanDhikrSessionComplete(
        updatedDhikrId: String? = null,
        updatedCount: Int? = null
    ): Boolean {
        val canonicalMembers = planSessionMemberIds.mapNotNull { memberId ->
            allAdhkar.firstOrNull { it.id == memberId }?.canonicalDhikrId ?: memberId
        }.distinct()
        return canonicalMembers.isNotEmpty() && canonicalMembers.all { canonicalId ->
            val memberTarget = dailyPlanSessionTargetOverrides[canonicalId]
                ?: allAdhkar.firstOrNull { it.canonicalDhikrId == canonicalId }?.initialTarget
                ?: 1
            val memberCount = if (canonicalId == updatedDhikrId && updatedCount != null) updatedCount
                else dailyPlanSessionProgress[canonicalId] ?: 0
            memberCount >= memberTarget.coerceAtLeast(1)
        }
    }

    fun completeDailyPlanDhikrSession(): Boolean {
        val date = planSessionStateDate ?: return false
        return runCatching {
            dailyPlanDhikrProgressStore.resetActiveSession(date, dailyPlanSessionContextId, dailyPlanSessionProgress.keys)
        }.onSuccess {
            dailyPlanSessionProgress = dailyPlanSessionProgress.mapValues { 0 }
            planSessionHiddenIds = emptySet()
            planSessionDismissedIds = emptySet()
            planSessionCompletionUndoStack = emptyList()
        }.onFailure { failure ->
            dailyPlanSessionProgressError = failure.message ?: "تعذر إنهاء جلسة الأذكار وحفظ إجماليها"
        }.isSuccess
    }
    fun exitDailyPlanDhikrSessionForBrowse() {
        activeAdhkarLaunchRequest = null
        activeAdhkarSessionGateway = null
        dailyPlanSessionDhikrIds = null
        dailyPlanSessionContextId = null
        returnToDailyPlanV2AfterDhikr = false
        activeDailyPlanDhikrGroupTitle = null
        planSessionStateDate = null
        planSessionStateContextId = null
        planSessionCompletionUndoStack = emptyList()
    }
    var initialPlanDeepLinkConsumed by remember { mutableStateOf(false) }
    // Assigned below, after progress/targets are available. The callback runs only from user navigation.
    var handleAdhkarCollectionChange: (String) -> Unit = {}
    fun restoreHiddenAdhkarWhenReturningHome() {
        completionUndoStack = emptyList()
        planSessionCompletionUndoStack = emptyList()
        planSessionStateDate = null
        planSessionStateContextId = null
    }
    val selectedUserGroupDhikrOrder = remember(userDhikrGroupTree, selectedCollection, allAdhkar) {
        if (selectedCollection.startsWith("usergroup:")) {
            val groupId = selectedCollection.removePrefix("usergroup:")
            userDhikrGroupTree?.let { tree ->
                val canonicalIds = ai.bfb.azkar.domain.groups.UserDhikrGroupTreeSelection.resolveDhikrIdsInDisplayOrder(
                    tree,
                    setOf(groupId),
                    canonicalIdFor = { memberId -> allAdhkar.firstOrNull { it.id == memberId }?.canonicalDhikrId ?: memberId }
                )
                // Group trees store canonical IDs; the reader still needs one display placement per record.
                canonicalIds.mapNotNull { canonicalId ->
                    allAdhkar.firstOrNull { it.canonicalDhikrId == canonicalId }?.id
                }.distinct()
            }.orEmpty()
        } else emptyList()
    }
    val selectedUserGroupDhikrIds = remember(selectedUserGroupDhikrOrder) { selectedUserGroupDhikrOrder.toSet() }
    fun persistCurrentDhikrOrder(orderedVisibleIds: List<String>) {
        val userGroupId = when {
            selectedCollection.startsWith("usergroup:") -> selectedCollection.removePrefix("usergroup:")
            dailyPlanSessionDhikrIds != null -> activeAdhkarLaunchRequest?.groupId
            else -> null
        }
        if (userGroupId != null) {
            runCatching {
                val tree = userDhikrGroupRepository.loadTree()
                val selectedGroup = tree.groups.singleOrNull { it.id == userGroupId }
                    ?: error("المجموعة لم تعد موجودة.")
                val selectedGroupIds = setOf(selectedGroup.id)
                val orderedGroups = ai.bfb.azkar.domain.groups.UserDhikrGroupTreeValidator.ordered(tree.groups)
                    .filter { it.id in selectedGroupIds }
                val placementToCanonical = allAdhkar.associate { it.id to it.canonicalDhikrId }
                val affectedGroupIds = orderedVisibleIds.mapNotNull { placementId ->
                    val canonicalId = placementToCanonical[placementId] ?: placementId
                    orderedGroups.firstOrNull { canonicalId in it.dhikrIds || placementId in it.dhikrIds }?.id
                }.toSet()
                val now = System.currentTimeMillis()
                val updatedGroups = tree.groups.map { group ->
                    if (group.id !in affectedGroupIds) group else {
                        val groupVisibleOrder = orderedVisibleIds.mapNotNull { placementId ->
                            val canonicalId = placementToCanonical[placementId] ?: placementId
                            when {
                                canonicalId in group.dhikrIds -> canonicalId
                                placementId in group.dhikrIds -> placementId
                                else -> null
                            }
                        }
                        val merged = ai.bfb.azkar.domain.groups.UnifiedAdhkarReorderPolicy
                            .mergeVisibleOrder(group.dhikrIds, groupVisibleOrder)
                        if (merged == group.dhikrIds) group else group.copy(
                            dhikrIds = merged,
                            updatedAtEpochMillis = maxOf(now, group.updatedAtEpochMillis)
                        )
                    }
                }
                userDhikrGroupRepository.saveTree(
                    ai.bfb.azkar.domain.groups.UserDhikrGroupTree(updatedGroups)
                )
            }.onSuccess {
                userGroupTreeRevision++
                dailyPlanSessionDhikrIds?.let { existing ->
                    dailyPlanSessionDhikrIds = ai.bfb.azkar.domain.groups.UnifiedAdhkarReorderPolicy
                        .mergeVisibleOrder(existing, orderedVisibleIds).toMutableList()
                }
            }.onFailure { userGroupTreeError = it.message ?: "تعذر حفظ ترتيب أذكار المجموعة." }
        } else {
            personalizationRepository.saveOrder(dhikrOrderScopeId(selectedCollection, selectedSubgroupId), orderedVisibleIds)
            personalizationRevision++
        }
    }
    fun sameCurrentUserGroup(sourceDhikrId: String, targetDhikrId: String): Boolean {
        val groupId = when {
            selectedCollection.startsWith("usergroup:") -> selectedCollection.removePrefix("usergroup:")
            dailyPlanSessionDhikrIds != null -> activeAdhkarLaunchRequest?.groupId
            else -> null
        } ?: return true
        val tree = runCatching { userDhikrGroupRepository.loadTree() }.getOrNull() ?: return false
        val selectedGroup = tree.groups.singleOrNull { it.id == groupId } ?: return false
        val selectedIds = setOf(selectedGroup.id)
        val orderedGroups = ai.bfb.azkar.domain.groups.UserDhikrGroupTreeValidator.ordered(tree.groups)
            .filter { it.id in selectedIds }
        fun ownerOf(placementId: String): String? {
            val canonicalId = allAdhkar.firstOrNull { it.id == placementId }?.canonicalDhikrId ?: placementId
            return orderedGroups.firstOrNull { canonicalId in it.dhikrIds || placementId in it.dhikrIds }?.id
        }
        val sourceOwner = ownerOf(sourceDhikrId)
        val targetOwner = ownerOf(targetDhikrId)
        return sourceOwner != null && sourceOwner == targetOwner
    }
    val visibleAdhkar = remember(allAdhkar, selectedCollection, selectedSubgroupId, selectedUserGroupDhikrIds, userDhikrGroupTree, favoriteIds, hiddenCompletedIds, dismissedCompletedIds, hiddenDhikrIds, showCompletedDhikr, appSettings.completionBehavior, personalizationRevision, prayerSessionDhikrIds, dailyPlanSessionDhikrIds, planSessionHiddenIds, planSessionDismissedIds) {
        val planSessionIds = dailyPlanSessionDhikrIds
        val selectedItems = if (planSessionIds != null) {
            val byId = allAdhkar.associateBy { it.id }
            planSessionIds.distinct().mapNotNull { byId[it] }
        } else if (selectedCollection == "favorites") {
            allAdhkar.filter { it.id in favoriteIds }
        } else if (selectedCollection.startsWith("usergroup:")) {
            val byId = allAdhkar.associateBy { it.id }
            selectedUserGroupDhikrOrder.mapNotNull { byId[it] }
        } else {
            allAdhkar.filter { it.belongsToCollection(selectedCollection) &&
                (selectedSubgroupId == null || it.belongsToSubgroup(selectedSubgroupId!!)) }
        }.let { items ->
            prayerSessionDhikrIds?.let { ids -> items.filter { it.id in ids } } ?: items
        }
        // Plan sessions preserve the explicit order saved by their task template;
        // they do not inherit category-local personalization or global catalogue order.
        val orderedItems = if (planSessionIds != null || selectedCollection.startsWith("usergroup:")) selectedItems else
            personalizationRepository.ordered(dhikrOrderScopeId(selectedCollection, selectedSubgroupId), selectedItems)
        val notTrashed = orderedItems.filterNot { it.id in hiddenDhikrIds }
        if (planSessionIds != null) {
            val visibleIds = visibleDhikrSessionIds(
                sessionIds = notTrashed.map { it.id },
                hiddenIds = planSessionHiddenIds,
                dismissedIds = planSessionDismissedIds,
                showCompleted = showCompletedDhikr
            ).toSet()
            notTrashed.filter { it.id in visibleIds }
        } else if (showCompletedDhikr) notTrashed else notTrashed.filterNot { item ->
            item.id in dismissedCompletedIds ||
                (appSettings.completionBehavior in setOf(CompletionBehavior.HIDE_WITH_UNDO, CompletionBehavior.HIDE_ON_SWIPE) && item.id in hiddenCompletedIds)
        }
    }
    val latestVisibleAdhkar by rememberUpdatedState(visibleAdhkar)
    val currentCollectionPlacementIds = remember(allAdhkar, selectedCollection, selectedSubgroupId, selectedUserGroupDhikrIds, userDhikrGroupTree, favoriteIds, dailyPlanSessionDhikrIds) {
        dailyPlanSessionDhikrIds?.toSet() ?: allAdhkar.filter { item ->
            when {
                selectedCollection == "favorites" -> item.id in favoriteIds
                selectedCollection.startsWith("usergroup:") -> item.id in selectedUserGroupDhikrIds
                else -> item.belongsToCollection(selectedCollection) &&
                    (selectedSubgroupId == null || item.belongsToSubgroup(selectedSubgroupId!!))
            }
        }.map { it.id }.toSet()
    }
    val hiddenInCurrentCollection = if (dailyPlanSessionDhikrIds != null) {
        (planSessionHiddenIds + planSessionDismissedIds).intersect(currentCollectionPlacementIds)
    } else (hiddenCompletedIds + dismissedCompletedIds).intersect(currentCollectionPlacementIds)


    var globalTarget by remember(appSettings.globalRepetitionDefault) { mutableIntStateOf(appSettings.globalRepetitionDefault) }
    var categoryTargets by remember {
        mutableStateOf(
            allAdhkar.map { it.categoryId }.distinct().mapNotNull { categoryId ->
                if (prefs.contains("category_target_$categoryId")) {
                    categoryId to prefs.getInt("category_target_$categoryId", globalTarget).coerceAtLeast(1)
                } else null
            }.toMap()
        )
    }
    // A subgroup override sits between its parent category and individual dhikr overrides.
    var subgroupTargets by remember {
        mutableStateOf(
            allAdhkar.flatMap { it.subgroupIds }.distinct().mapNotNull { subgroupId ->
                if (prefs.contains("subgroup_target_$subgroupId")) {
                    subgroupId to prefs.getInt("subgroup_target_$subgroupId", globalTarget).coerceAtLeast(1)
                } else null
            }.toMap()
        )
    }
    var ijtihadiGroupTargets by remember {
        mutableStateOf(prefs.all.entries.mapNotNull { (key, value) ->
            if (key.startsWith("ijtihadi_group_target_") && value is Int && value > 0) key.removePrefix("ijtihadi_group_target_") to value else null
        }.toMap())
    }
    fun normalDefaultTarget(item: Dhikr): Int =
        (item.subgroupIds.firstNotNullOfOrNull { subgroupTargets[it] } ?: categoryTargets[item.categoryId] ?: item.initialTarget).coerceAtLeast(1)
    fun ijtihadiDefaultTarget(item: Dhikr, userGroupId: String? = null): Int {
        val selectedUserGroup = userGroupId?.let { id -> userDhikrGroupTree?.groups?.firstOrNull { it.id == id } }
        val resolved = IjtihadiCountRuleEngine.resolve(
            sourceCount = item.sourceDefaultCount,
            groupId = item.categoryId,
            rules = ijtihadiCountRules,
            placementOverride = ijtihadiPlacementOverrides[item.id],
            sourceFileIjtihadiCount = item.ijtihadiTarget,
            placementGroupIds = setOf(item.categoryId) + item.subgroupIds + setOfNotNull(selectedUserGroup?.id),
            placementGroupDepths = buildMap {
                put(item.categoryId, 1)
                item.subgroupIds.forEach { put(it, 2) }
                selectedUserGroup?.let { put(it.id, 3) }
            }
        )
        val legacyGroupTarget = item.subgroupIds.firstNotNullOfOrNull { ijtihadiGroupTargets["subgroup:$it"] }
            ?: ijtihadiGroupTargets["section:" + item.categoryId]
        return when (resolved.origin) {
            DhikrCountOrigin.PLACEMENT_OVERRIDE, DhikrCountOrigin.IJTIHADI_RULE -> resolved.effectiveCount
            DhikrCountOrigin.SOURCE_FILE_IJTIHADI, DhikrCountOrigin.SOURCE -> legacyGroupTarget ?: resolved.effectiveCount
        }?.coerceAtLeast(1) ?: normalDefaultTarget(item)
    }
    fun effectiveDefaultTarget(item: Dhikr): Int =
        if (appSettings.useIjtihadiCounts) ijtihadiDefaultTarget(item) else normalDefaultTarget(item)
    var showGroupTargetDialog by remember { mutableStateOf(false) }
    var groupTargetInput by remember { mutableStateOf("") }
    var customTargets by remember {
        mutableStateOf(allAdhkar.associate { it.id to prefs.getBoolean("custom_${it.id}", prefs.contains("target_${it.id}")) })
    }
    var targets by remember {
        mutableStateOf(allAdhkar.associate { item ->
            item.id to if (customTargets[item.id] == true || prefs.contains("target_${item.id}")) {
                prefs.getInt("target_${item.id}", item.initialTarget).coerceAtLeast(1)
            } else {
                effectiveDefaultTarget(item)
            }
        })
    }
    fun resolveDailyPlanDhikrTarget(item: Dhikr, groupId: String? = null, fallback: Int = item.initialTarget): Int =
        if (customTargets[item.id] == true) {
            (targets[item.id] ?: fallback).coerceAtLeast(1)
        } else if (appSettings.useIjtihadiCounts) {
            ijtihadiDefaultTarget(item, groupId)
        } else {
            normalDefaultTarget(item)
        }.coerceAtLeast(1)
    var progress by remember(globalAdhkarSessionGateway, allAdhkar) {
        mutableStateOf(allAdhkar.associate { it.id to globalAdhkarSessionGateway.count(it.id) })
    }
    val collectionItemsForProgress = remember(allAdhkar, selectedCollection, selectedSubgroupId, selectedUserGroupDhikrIds, userDhikrGroupTree, favoriteIds, hiddenDhikrIds) {
        val selectedItems = when {
            selectedCollection == "favorites" -> allAdhkar.filter { it.id in favoriteIds }
            selectedCollection.startsWith("usergroup:") -> allAdhkar.filter { it.id in selectedUserGroupDhikrIds }
            else -> allAdhkar.filter { it.belongsToCollection(selectedCollection) &&
                (selectedSubgroupId == null || it.belongsToSubgroup(selectedSubgroupId!!)) }
        }
        selectedItems.filterNot { it.id in hiddenDhikrIds }
    }
    val completedDhikrCount = collectionItemsForProgress.count { item ->
        (progress[item.id] ?: 0) >= (targets[item.id] ?: item.initialTarget).coerceAtLeast(1)
    }
    val collectionProgress = if (collectionItemsForProgress.isEmpty()) 0f
        else completedDhikrCount.toFloat() / collectionItemsForProgress.size.toFloat()

    var collectionsLeftSinceLastVisit by remember { mutableStateOf<Set<String>>(emptySet()) }
    fun placementIdsForCollection(collectionId: String, subgroupId: String? = null): Set<String> {
        return when {
            collectionId == "favorites" -> allAdhkar.filter { it.id in favoriteIds }.map { it.id }.toSet()
            collectionId.startsWith("usergroup:") -> {
                val groupId = collectionId.removePrefix("usergroup:")
                userDhikrGroupTree?.let { tree ->
                    val canonicalIds = ai.bfb.azkar.domain.groups.UserDhikrGroupTreeSelection.resolveDhikrIdsInDisplayOrder(tree, setOf(groupId), canonicalIdFor = { memberId -> allAdhkar.firstOrNull { it.id == memberId }?.canonicalDhikrId ?: memberId }).toSet()
                    allAdhkar.filter { it.canonicalDhikrId in canonicalIds }.map { it.id }.toSet()
                }.orEmpty()
            }
            else -> allAdhkar.filter { it.belongsToCollection(collectionId) && (subgroupId == null || it.belongsToSubgroup(subgroupId)) }.map { it.id }.toSet()
        }
    }

    fun restoreHiddenForCollection(collectionId: String, subgroupId: String? = null) {
        val placementIds = placementIdsForCollection(collectionId, subgroupId)
        val affected = (hiddenCompletedIds + dismissedCompletedIds).intersect(placementIds)
        if (affected.isEmpty()) return
        if (persistVisibilityOperation(DhikrVisibilityOperationKind.RESTORE, affected.toList(), collectionId) == null) return
        val restoredHidden = hiddenCompletedIds - affected
        val restoredDismissed = dismissedCompletedIds - affected
        runCatching {
            check(prefs.edit().putStringSet(hiddenPreferenceKey, restoredHidden).putStringSet(dismissedPreferenceKey, restoredDismissed).commit()) { "تعذر حفظ استعادة أذكار المجموعة" }
            hiddenCompletedIds = restoredHidden
            dismissedCompletedIds = restoredDismissed
        }.onFailure { visibilityHistoryError = it.message ?: "تعذرت استعادة أذكار المجموعة" }
    }
    val completedListResetPendingPreferenceKey = "adhkar_completed_list_reset_pending_v1"
    fun completedListResetKey(collectionId: String, subgroupId: String? = null): String =
        if (subgroupId == null) "collection::$collectionId" else "subgroup::$collectionId::$subgroupId"

    fun queueCompletedListResetOnExit() {
        if (adhkarBrowseLevel != 2 || selectedCollection == "favorites") return

        val subgroupOnly = restorationPreferences.resetScope ==
            ai.bfb.azkar.domain.experience.AdhkarCompletedListResetScope.SUBGROUPS_ONLY
        val subgroupId = if (subgroupOnly) selectedSubgroupId else null
        if (subgroupOnly && subgroupId == null) return

        val memberIds = placementIdsForCollection(selectedCollection, subgroupId)
        val members = allAdhkar.filter { it.id in memberIds }
        // The repository is the source of truth here: progress state may be stale if the
        // process was backgrounded while another counter action was being persisted.
        val completedMemberCount = members.count { item ->
            counterProgressRepository.load(item.id) >=
                (targets[item.id] ?: effectiveDefaultTarget(item)).coerceAtLeast(1)
        }
        if (!HiddenAdhkarRestorationPolicy.shouldQueueCompletedListResetOnExit(
                preferences = restorationPreferences,
                isReaderOpen = adhkarBrowseLevel == 2,
                isSpecialSession = dailyPlanSessionDhikrIds != null || prayerSessionDhikrIds != null,
                memberCount = members.size,
                completedMemberCount = completedMemberCount
            )
        ) return

        val pending = prefs.getStringSet(completedListResetPendingPreferenceKey, emptySet()).orEmpty().toMutableSet()
        pending += completedListResetKey(selectedCollection, subgroupId)
        runCatching {
            check(prefs.edit().putStringSet(completedListResetPendingPreferenceKey, pending).commit()) {
                "تعذر حفظ إعادة ضبط القائمة المكتملة"
            }
        }.onFailure { failure ->
            android.util.Log.e("AzkarAdhkarReset", "Unable to queue completed list reset", failure)
        }
    }

    handleAdhkarCollectionChange = { nextCollectionId ->
        val leavingDailyPlanSession = dailyPlanSessionDhikrIds != null
        if (dailyPlanSessionDhikrIds != null) {
            planSessionStateDate = null
        }
        dailyPlanSessionDhikrIds = null
        dailyPlanSessionContextId = null
        val previousCollectionId = selectedCollection
        if (nextCollectionId != previousCollectionId) {
            if (!leavingDailyPlanSession) queueCompletedListResetOnExit()
            val previousItems = when {
                previousCollectionId == "favorites" -> allAdhkar.filter { it.id in favoriteIds }
                previousCollectionId.startsWith("usergroup:") -> allAdhkar.filter { it.id in selectedUserGroupDhikrIds }
                else -> allAdhkar.filter { it.categoryId == previousCollectionId }
            }.filterNot { it.id in hiddenDhikrIds }
            val previousCollectionComplete = previousItems.isNotEmpty() && previousItems.all { item ->
                (progress[item.id] ?: 0) >= (targets[item.id] ?: item.initialTarget).coerceAtLeast(1)
            }
            if (restorationPreferences.restoreWhenLeavingIncompleteCategory && !previousCollectionComplete) {
                restoreHiddenForCollection(previousCollectionId)
            }
            collectionsLeftSinceLastVisit = collectionsLeftSinceLastVisit + previousCollectionId
        }
        if (restorationPreferences.restoreWhenLeavingAndReturning && nextCollectionId in collectionsLeftSinceLastVisit) {
            restoreHiddenForCollection(nextCollectionId)
        }
        collectionsLeftSinceLastVisit = collectionsLeftSinceLastVisit - nextCollectionId
    }
    var counterEvents by remember(counterActivityRepository) {
        mutableStateOf(emptyList<CounterActivityEvent>())
    }
    // Analytics history can contain thousands of JSON events. Never parse or rewrite it
    // during composition or on the UI thread.
    LaunchedEffect(counterActivityRepository) {
        val loadedEvents = withContext(Dispatchers.IO) {
            runCatching {
                counterActivityRepository.prune(System.currentTimeMillis() - 365L * 24 * 60 * 60 * 1000)
                counterActivityRepository.loadAll()
            }
        }
        loadedEvents.onSuccess { counterEvents = it }
    }
    val isDarkAppearance = when (appSettings.appearanceMode) {
        AppearanceMode.LIGHT -> false
        AppearanceMode.DARK -> true
        AppearanceMode.SYSTEM -> isSystemInDarkTheme()
    }
    val basePalette = AzkarVisualTokens.paletteFor(appSettings.themeId, isDarkAppearance, appSettings.themePaletteCustomizations[appSettings.themeId])
    // The active palette is the only source for app surfaces; no legacy HEX branch remains.
    val customSurface = basePalette.surface
    val glassSettings = appSettings.accessibility
    val useGlassSurfaces = glassSettings.glassEnabled
    val opaqueGlassSurface = customSurface
    val materialOpacityFactor = when (glassSettings.glassMaterial) {
        GlassMaterial.FROSTED -> 1.0f
        GlassMaterial.CRYSTAL -> 0.90f
        GlassMaterial.LIQUID -> 0.95f
        GlassMaterial.CLEAR -> 0.72f
    }
    val effectiveGlassOpacity = if (useGlassSurfaces) (glassSettings.glassOpacity * materialOpacityFactor).coerceIn(0.35f, 0.95f) else 1f
    val glassSurface = if (useGlassSurfaces) opaqueGlassSurface.copy(alpha = effectiveGlassOpacity) else opaqueGlassSurface
    val effectiveGlassSurface = Color(
        red = basePalette.background.red * (1f - glassSurface.alpha) + glassSurface.red * glassSurface.alpha,
        green = basePalette.background.green * (1f - glassSurface.alpha) + glassSurface.green * glassSurface.alpha,
        blue = basePalette.background.blue * (1f - glassSurface.alpha) + glassSurface.blue * glassSurface.alpha
    )
    // One source of truth for all app colors. Legacy custom HEX values are retained
    // in storage for backward compatibility, but cannot fork the active visual system.
    val requestedPalette = basePalette.copy(
        accent = basePalette.accent,
        text = basePalette.text,
        muted = basePalette.muted,
        adhkarText = basePalette.adhkarText,
        background = basePalette.background,
        // Material preferences may adjust opacity, never the canonical color family.
        surface = effectiveGlassSurface
    )
    // Keep custom page/card surfaces in the same luminance family so one readable text role works on both.
    val palette = requestedPalette.copy(
        glassGlow = if (useGlassSurfaces) glassSettings.glassGlow else 0f,
        text = ensureContrast(requestedPalette.text, listOf(requestedPalette.background, effectiveGlassSurface)),
        accent = ensureContrast(requestedPalette.accent, listOf(requestedPalette.background, effectiveGlassSurface)),
        muted = ensureContrast(requestedPalette.muted, listOf(requestedPalette.background, effectiveGlassSurface)),
        adhkarText = ensureContrast(requestedPalette.adhkarText, listOf(requestedPalette.background, effectiveGlassSurface)),
        secondary = ensureContrast(requestedPalette.secondary, listOf(requestedPalette.background, effectiveGlassSurface), minimum = 3.0),
        tertiary = ensureContrast(requestedPalette.tertiary, listOf(requestedPalette.background, effectiveGlassSurface), minimum = 3.0)
    )
    val scope = rememberCoroutineScope()
    // Serialize plan reconciliation jobs so rapid settings changes cannot apply stale completion snapshots out of order.
    val dailyPlanSyncMutex = remember { Mutex() }
    // Alarm replacement parses saved plans and must not block Settings interactions.
    val dailyPlanAlarmSyncMutex = remember { Mutex() }
    // Serialize global target recalculations so rapid edits cannot apply stale target maps.
    val dhikrTargetUpdateMutex = remember { Mutex() }
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    var bubblePreferences by remember(experiencePreferencesRepository) {
        mutableStateOf(runCatching { experiencePreferencesRepository.loadBubble() }.getOrDefault(ai.bfb.azkar.domain.experience.DhikrBubblePreferences()))
    }
    var bubbleDismissed by remember { mutableStateOf(false) }
    var curtainPreferences by remember(experiencePreferencesRepository) {
        mutableStateOf(runCatching { experiencePreferencesRepository.loadCurtain() }.getOrDefault(AdhkarCurtainPreferences()))
    }
    LaunchedEffect(showSettings, experiencePreferencesRepository) {
        if (!showSettings) {
            runCatching { experiencePreferencesRepository.loadBubble() }
                .onSuccess { bubblePreferences = it; bubbleDismissed = false }
            runCatching { experiencePreferencesRepository.loadCurtain() }
                .onSuccess { curtainPreferences = it }
            runCatching { experiencePreferencesRepository.loadRestoration() }
                .onSuccess { restorationPreferences = it }
        }
    }
    val isAdhkarExperienceRoute = !showHomeDashboard && !showPrayerDashboard && !showQuranReader &&
        !showSettings && !showWidgetStudio && !showContentManagement && !showDailyEncyclopediaManager && !showAzkarManagementCenter && !showHijriOccasions && !showIjtihadiCountRules && !showDailyPlanV2 &&
        !showFocusMode
    LaunchedEffect(isAdhkarExperienceRoute, showHomeDashboard, showPrayerDashboard, showQuranReader, showAzkarManagementCenter, showHijriOccasions, showIjtihadiCountRules) {
        if (!isAdhkarExperienceRoute) {
            if (showSettings) drawerState.snapTo(DrawerValue.Closed) else drawerState.close()
        }
        if (!isAdhkarExperienceRoute && (showHomeDashboard || showPrayerDashboard || showQuranReader)) {
            queueCompletedListResetOnExit()
            val leavingItems = allAdhkar.filter { it.belongsToCollection(selectedCollection) && it.id !in hiddenDhikrIds }
            val leavingComplete = leavingItems.isNotEmpty() && leavingItems.all { item ->
                (progress[item.id] ?: 0) >= (targets[item.id] ?: item.initialTarget).coerceAtLeast(1)
            }
            if (restorationPreferences.restoreWhenLeavingIncompleteCategory && !leavingComplete) {
                restoreHiddenForCollection(selectedCollection)
            }
            collectionsLeftSinceLastVisit = collectionsLeftSinceLastVisit + selectedCollection
        }
    }
    var selectionMode by remember { mutableStateOf(false) }
    var focusMode by remember { mutableStateOf(false) }
    var isCoverMode by remember { mutableStateOf(false) }
    var adhkarChromeVisible by remember { mutableStateOf(true) }
    LaunchedEffect(isAdhkarExperienceRoute) {
        if (isAdhkarExperienceRoute) {
            adhkarChromeVisible = true
        } else {
            isCoverMode = false
            adhkarChromeVisible = true
        }
    }
    // Plan sessions open as an immersive reading surface on phones; a tap restores the chrome.
    LaunchedEffect(dailyPlanSessionDhikrIds) {
        adhkarChromeVisible = dailyPlanSessionDhikrIds == null
    }
    var showDhikrToolsMenu by remember { mutableStateOf(false) }
    var categoryOrderMenuId by remember { mutableStateOf<String?>(null) }
    var activeCategoryDropTargetId by remember { mutableStateOf<String?>(null) }
    var activeSubgroupDropTargetId by remember { mutableStateOf<String?>(null) }
    var categoryRenameTarget by remember { mutableStateOf<Pair<String, String>?>(null) }
    var categoryRenameText by remember { mutableStateOf("") }
    var expandedDrawerSubgroupIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var focusIndex by remember { mutableIntStateOf(0) }
    var pendingPlanDhikrId by remember { mutableStateOf(initialPlanDhikrId) }
    LaunchedEffect(selectedCollection, selectedSubgroupId, visibleAdhkar.size) { focusIndex = 0 }
    fun rescheduleDailyPlanAlarmsOffMainThread() {
        scope.launch {
            dailyPlanAlarmSyncMutex.withLock {
                runCatching {
                    withContext(Dispatchers.IO) {
                        DailyPlanAlarmScheduler.scheduleUpcoming(context.applicationContext)
                    }
                }.onFailure { failure ->
                    android.util.Log.e(
                        "AzkarDailyPlan",
                        "Unable to reschedule daily-plan reminders",
                        failure
                    )
                }
            }
        }
    }
    fun recordCounterEvent(dhikrId: String, canonicalDhikrId: String, delta: Int, resultingCount: Int, target: Int, eventId: String = UUID.randomUUID().toString()): String? {
        if (delta == 0) return null
        val event = CounterActivityEvent(
            id = eventId,
            dhikrId = dhikrId,
            delta = delta.coerceIn(-1, 1),
            resultingCount = resultingCount.coerceAtLeast(0),
            target = target.coerceAtLeast(1),
            occurredAtEpochMillis = System.currentTimeMillis()
        )
        counterEvents = (counterEvents + event).takeLast(SharedPreferencesCounterActivityRepository.MAX_EVENTS)
        scope.launch(Dispatchers.IO) {
            runCatching {
                val mode = if (operationalDaySettingsLoaded) operationalDayMode else operationalDaySettingsRepository.loadMode()
                val unresolvedDate = ai.bfb.azkar.data.counter.OperationalDayCounterAggregateRepository.UNRESOLVED_OPERATIONAL_DATE
                val eventDate = runCatching {
                    resolveOperationalDateForMode(context, mode, Instant.ofEpochMilli(event.occurredAtEpochMillis)).toString()
                }.getOrDefault(unresolvedDate)
                val snapshot = dailyCounterAggregateRepository.apply(
                    eventId = event.id, placementId = dhikrId, canonicalId = canonicalDhikrId,
                    operationalDate = eventDate, delta = event.delta, legacyLifetimeTotals = legacyLifetimeTotalsForMigration
                )
                val todayDate = runCatching {
                    resolveOperationalDateForMode(context, mode, Instant.now()).toString()
                }.getOrDefault(unresolvedDate)
                val todayTotal = if (todayDate == unresolvedDate) 0
                    else dailyCounterAggregateRepository.loadDailyTotal(todayDate)
                withContext(Dispatchers.Main) {
                    operationalDayTotal = todayTotal
                    appWideLifetimeTotal = snapshot.appWideLifetimeTotal
                    if (todayDate != unresolvedDate) {
                        operationalDayHistory = operationalDayHistory + (todayDate to todayTotal)
                    }
                    lifetimeTotalRevision++
                }
            }.onFailure { android.util.Log.e("AzkarCounter", "Unable to persist atomic counter aggregates", it) }
            runCatching { counterActivityRepository.record(event) }
                .onFailure { android.util.Log.e("AzkarCounter", "Unable to persist counter activity event", it) }
        }
        return event.id
    }
    var widgetRefreshJob by remember { mutableStateOf<kotlinx.coroutines.Job?>(null) }
    fun refreshLinkedWidgets() {
        // A tap should never wait for Glance to rebuild every installed widget.
        // Coalesce rapid taps into one background refresh.
        widgetRefreshJob?.cancel()
        widgetRefreshJob = scope.launch {
            kotlinx.coroutines.delay(400)
            withContext(Dispatchers.IO) {
                runCatching { updateAllAzkarWidgets(context) }
            }
        }
    }
    fun resetCollectionCounters(
        collectionId: String,
        subgroupId: String? = null,
        restoreHiddenItems: Boolean = false,
        clearQueuedSubgroupReset: Boolean = false
    ) {
        val ids = placementIdsForCollection(collectionId, subgroupId)
        if (ids.isEmpty()) return
        val affectedVisibility = if (restoreHiddenItems) (hiddenCompletedIds + dismissedCompletedIds).intersect(ids) else emptySet()
        val restoredHidden = hiddenCompletedIds - affectedVisibility
        val restoredDismissed = dismissedCompletedIds - affectedVisibility
        val pending = if (clearQueuedSubgroupReset && subgroupId != null) {
            prefs.getStringSet(completedListResetPendingPreferenceKey, emptySet()).orEmpty()
                .filterNot { it == completedListResetKey(collectionId, subgroupId) }.toSet()
        } else null
        runCatching {
            counterProgressRepository.saveAll(ids.associateWith { 0 })
            if (restoreHiddenItems || pending != null) {
                val editor = prefs.edit()
                if (restoreHiddenItems) editor.putStringSet(hiddenPreferenceKey, restoredHidden).putStringSet(dismissedPreferenceKey, restoredDismissed)
                if (pending != null) editor.putStringSet(completedListResetPendingPreferenceKey, pending)
                check(editor.commit()) { "تعذر حفظ إعادة ضبط المجموعة" }
            }
            if (affectedVisibility.isNotEmpty()) {
                persistVisibilityOperation(DhikrVisibilityOperationKind.RESTORE, affectedVisibility.toList(), collectionId)
            }
            progress = progress + ids.associateWith { 0 }
            if (restoreHiddenItems) {
                hiddenCompletedIds = restoredHidden
                dismissedCompletedIds = restoredDismissed
            }
            completionUndoStack = emptyList()
            refreshLinkedWidgets()
            android.widget.Toast.makeText(context, "تم تصفير عدادات المجموعة مع الحفاظ على الأهداف والمحتوى", android.widget.Toast.LENGTH_SHORT).show()
        }.onFailure { failure -> android.widget.Toast.makeText(context, failure.message ?: "تعذر تصفير عدادات المجموعة", android.widget.Toast.LENGTH_LONG).show() }
    }

    fun resetCurrentCollectionCounters() {
        if (dailyPlanSessionDhikrIds != null || prayerSessionDhikrIds != null) return
        resetCollectionCounters(selectedCollection, selectedSubgroupId)
    }

    fun applyPendingCompletedListResetOnEntry() {
        if (!restorationPreferences.resetCompletedListOnReentry ||
            dailyPlanSessionDhikrIds != null || prayerSessionDhikrIds != null ||
            selectedCollection == "favorites"
        ) return

        val pending = prefs.getStringSet(completedListResetPendingPreferenceKey, emptySet()).orEmpty()
        val collectionResetKey = completedListResetKey(selectedCollection)
        val subgroupResetKey = selectedSubgroupId?.let { completedListResetKey(selectedCollection, it) }
        val resetKey = when {
            collectionResetKey in pending -> collectionResetKey
            subgroupResetKey != null && subgroupResetKey in pending -> subgroupResetKey
            else -> return
        }
        // The pending key captures the scope that was active when the list was completed,
        // so changing settings before returning does not strand or broaden an existing reset.
        val subgroupId = if (resetKey == collectionResetKey) null else selectedSubgroupId

        val ids = placementIdsForCollection(selectedCollection, subgroupId)
        if (ids.isEmpty()) return
        val restoredHidden = hiddenCompletedIds - ids
        val restoredDismissed = dismissedCompletedIds - ids
        val remainingPending = pending.filterNot { key ->
            key == resetKey ||
                (resetKey == collectionResetKey && key.startsWith("subgroup::${selectedCollection}::"))
        }.toSet()

        runCatching {
            counterProgressRepository.saveAll(ids.associateWith { 0 })
            check(
                prefs.edit()
                    .putStringSet(hiddenPreferenceKey, restoredHidden)
                    .putStringSet(dismissedPreferenceKey, restoredDismissed)
                    .putStringSet(completedListResetPendingPreferenceKey, remainingPending)
                    .commit()
            ) { "تعذر حفظ إعادة ضبط القائمة" }
            val affectedVisibility = (hiddenCompletedIds + dismissedCompletedIds).intersect(ids)
            if (affectedVisibility.isNotEmpty()) {
                persistVisibilityOperation(
                    DhikrVisibilityOperationKind.RESTORE,
                    affectedVisibility.toList(),
                    selectedCollection
                )
            }
            progress = progress + ids.associateWith { 0 }
            hiddenCompletedIds = restoredHidden
            dismissedCompletedIds = restoredDismissed
            completionUndoStack = emptyList()
            collectionsLeftSinceLastVisit = collectionsLeftSinceLastVisit - selectedCollection
            refreshLinkedWidgets()
        }.onFailure { failure ->
            android.util.Log.e("AzkarAdhkarReset", "Unable to apply completed list reset", failure)
        }
    }

    fun resetAdhkarSubgroupProgress(categoryId: String, subgroupId: String) {
        resetCollectionCounters(
            collectionId = categoryId,
            subgroupId = subgroupId,
            restoreHiddenItems = true,
            clearQueuedSubgroupReset = true
        )
    }

    LaunchedEffect(
        isAdhkarExperienceRoute,
        adhkarBrowseLevel,
        selectedCollection,
        selectedSubgroupId,
        dailyPlanSessionDhikrIds,
        prayerSessionDhikrIds,
        restorationPreferences.resetCompletedListOnReentry,
        restorationPreferences.resetScope
    ) {
        // Re-entering the same collection from Home must trigger the queued reset too;
        // collection/subgroup keys alone do not change in that navigation path.
        if (isAdhkarExperienceRoute && adhkarBrowseLevel == 2) {
            applyPendingCompletedListResetOnEntry()
        }
    }

    // Process-level lifecycle closes the gap left by navigation-only reset hooks:
    // pressing Android Home/backgrounding the app must queue a completed reader too,
    // and returning to the foreground must apply that queued reset even if the route
    // and selected collection never changed while the process was stopped.
    val queueCompletedResetLatest by rememberUpdatedState(newValue = { queueCompletedListResetOnExit() })
    val applyCompletedResetLatest by rememberUpdatedState(newValue = {
        if (isAdhkarExperienceRoute && adhkarBrowseLevel == 2) applyPendingCompletedListResetOnEntry()
    })
    DisposableEffect(Unit) {
        val processLifecycle = ProcessLifecycleOwner.get().lifecycle
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_STOP -> queueCompletedResetLatest()
                Lifecycle.Event.ON_START -> applyCompletedResetLatest()
                else -> Unit
            }
        }
        processLifecycle.addObserver(observer)
        onDispose { processLifecycle.removeObserver(observer) }
    }

    fun undoLastDhikrCompletion(expectedEventId: String? = null): Boolean {
        val inPlanSession = dailyPlanSessionDhikrIds != null
        val sourceStack = if (inPlanSession) planSessionCompletionUndoStack else completionUndoStack
        val (entry, remainingHistory) = popDhikrCompletionUndo(sourceStack)
        val completedEntry = entry ?: return false
        if (expectedEventId != null && completedEntry.eventId != expectedEventId) return false
        val undoEventId = UUID.randomUUID().toString()
        if (inPlanSession && !saveDailyPlanSessionCount(completedEntry.dhikrId, completedEntry.previousCount, eventId = undoEventId)) return false
        if (inPlanSession) {
            planSessionCompletionUndoStack = remainingHistory
            val sessionPlacementIds = allAdhkar.asSequence()
                .filter { it.id in planSessionMemberIds && it.canonicalDhikrId == completedEntry.dhikrId }
                .map { it.id }
                .toSet()
            planSessionHiddenIds = planSessionHiddenIds - sessionPlacementIds
            planSessionDismissedIds = planSessionDismissedIds - sessionPlacementIds
        } else {
            completionUndoStack = remainingHistory
            val restoredHidden = hiddenCompletedIds - completedEntry.dhikrId
            val restoredDismissed = dismissedCompletedIds - completedEntry.dhikrId
            hiddenCompletedIds = restoredHidden
            dismissedCompletedIds = restoredDismissed
            prefs.edit()
                .putStringSet(hiddenPreferenceKey, restoredHidden)
                .putStringSet(dismissedPreferenceKey, restoredDismissed)
                .apply()
            completionVisibilityOperationIds[completedEntry.dhikrId]?.let { operationId ->
                undoLatestVisibilityChange(operationId)
                completionVisibilityOperationIds = completionVisibilityOperationIds - completedEntry.dhikrId
            }
        }
        if (!inPlanSession) {
            progress = progress + (completedEntry.dhikrId to completedEntry.previousCount)
            saveGlobalPlacementCount(completedEntry.dhikrId, completedEntry.previousCount, undoEventId)
            refreshLinkedWidgets()
        }
        val undoPlacementId = if (inPlanSession) allAdhkar.firstOrNull { it.id in planSessionMemberIds && it.canonicalDhikrId == completedEntry.dhikrId }?.id ?: completedEntry.dhikrId else completedEntry.dhikrId
        val canonicalDhikrId = allAdhkar.firstOrNull { it.id == completedEntry.dhikrId }?.canonicalDhikrId
            ?: completedEntry.dhikrId
        recordCounterEvent(undoPlacementId, canonicalDhikrId, -1, completedEntry.previousCount, completedEntry.target, undoEventId)
        return true
    }

    fun undoAllDhikrCompletions() {
        // Each successful call consumes exactly one stack entry; keep undoing until empty.
        while (undoLastDhikrCompletion()) Unit
    }

    val listState = rememberLazyListState()
    fun createGlobalAdhkarLaunch(
        origin: AdhkarLaunchOrigin,
        collectionId: String,
        subgroupId: String? = null,
        userGroupId: String? = null,
        returnDestination: AdhkarReturnDestination
    ): AdhkarLaunchRequest? {
        val requestedIds = when {
            collectionId == "favorites" -> allAdhkar.filter { it.id in favoriteIds }.map { it.id }
            userGroupId != null -> userDhikrGroupTree?.let { tree ->
                ai.bfb.azkar.domain.groups.UserDhikrGroupTreeSelection.resolveDhikrIdsInDisplayOrder(tree, setOf(userGroupId)) { memberId -> allAdhkar.firstOrNull { it.id == memberId }?.canonicalDhikrId ?: memberId }
            }.orEmpty()
            collectionId.startsWith("usergroup:") -> userDhikrGroupTree?.let { tree ->
                ai.bfb.azkar.domain.groups.UserDhikrGroupTreeSelection.resolveDhikrIdsInDisplayOrder(tree, setOf(collectionId.removePrefix("usergroup:"))) { memberId -> allAdhkar.firstOrNull { it.id == memberId }?.canonicalDhikrId ?: memberId }
            }.orEmpty()
            else -> {
                val members = allAdhkar.filter { it.belongsToCollection(collectionId) && (subgroupId == null || it.belongsToSubgroup(subgroupId)) }
                personalizationRepository.ordered(dhikrOrderScopeId(collectionId, subgroupId), members).map { it.id }
            }
        }.distinct()
        val requestedItems = requestedIds.mapNotNull { id -> allAdhkar.firstOrNull { it.id == id } ?: allAdhkar.firstOrNull { it.canonicalDhikrId == id } }.distinctBy { it.canonicalDhikrId }
        if (requestedItems.isEmpty()) return null
        val orderedIds = requestedItems.map { it.id }
        val groupId = userGroupId ?: collectionId.takeIf { it.startsWith("usergroup:") }?.removePrefix("usergroup:")
        return AdhkarLaunchRequest(
            origin = origin,
            orderedPlacementIds = orderedIds,
            canonicalDhikrIdsByPlacementId = requestedItems.associate { it.id to it.canonicalDhikrId },
            collectionId = collectionId,
            groupId = groupId,
            targetOverrides = requestedItems.associate { item -> item.id to (targets[item.id] ?: effectiveDefaultTarget(item)).coerceAtLeast(1) },
            counterMode = AdhkarCounterMode.GLOBAL_PLACEMENT,
            returnToken = AdhkarReturnToken(
                destination = returnDestination,
                groupId = groupId,
                scrollAnchorId = listState.firstVisibleItemIndex.toString(),
                scrollOffsetPx = listState.firstVisibleItemScrollOffset,
                focusedPlacementId = orderedIds.first()
            ),
            initialPlacementId = orderedIds.first()
        )
    }
    var activeReorderTargetId by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(pendingAdhkarReturnPosition, adhkarBrowseLevel) {
        val position = pendingAdhkarReturnPosition ?: return@LaunchedEffect
        if (adhkarBrowseLevel != 0) return@LaunchedEffect
        withFrameNanos { }
        val itemCount = listState.layoutInfo.totalItemsCount
        if (itemCount > 0) {
            listState.scrollToItem(position.first.coerceIn(0, itemCount - 1), position.second)
        }
        pendingAdhkarReturnPosition = null
    }
    LaunchedEffect(pendingPlanDhikrId, visibleAdhkar) {
        val targetId = pendingPlanDhikrId ?: return@LaunchedEffect
        val targetIndex = visibleAdhkar.indexOfFirst { it.id == targetId }
        if (targetIndex >= 0) {
            if (focusMode) {
                focusIndex = targetIndex
                listState.scrollToItem(0)
            } else {
                listState.animateScrollToItem(targetIndex)
            }
            pendingPlanDhikrId = null
        }
    }
    LaunchedEffect(initialPlanDhikrId, initialPlanTaskId, initialPlanDate, allAdhkar, initialPlanDeepLinkConsumed, operationalDaySettingsLoaded, operationalDayMode) {
        if (!operationalDaySettingsLoaded || initialPlanDeepLinkConsumed) return@LaunchedEffect
        val planDate = initialPlanDate?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
            ?: runCatching { resolveOperationalDateForMode(context, operationalDayMode, Instant.now()) }.getOrDefault(LocalDate.now())
        val projectedItem = initialPlanTaskId?.let { taskId ->
            runCatching {
                val closureStore = ai.bfb.azkar.data.dailyplan.DailyPlanClosureStore(context.applicationContext)
                val resolution = ai.bfb.azkar.data.dailyplan.DailyPlanProjectionCoordinator(
                    ai.bfb.azkar.data.dailyplan.DailyPlanRuleStore(context.applicationContext),
                    closureStore
                ).resolve(planDate) as? ai.bfb.azkar.data.dailyplan.DailyPlanDateResolution.Open
                    ?: return@runCatching null
                resolution.projection.items.firstOrNull { it.projectionId == taskId }?.item
            }.getOrNull()
        }
        val requestedDhikrIds = (
            projectedItem?.legacyPayload?.dhikrIds.orEmpty() +
                listOfNotNull(projectedItem?.canonicalContentId, initialPlanDhikrId?.takeIf { it.isNotBlank() })
            ).distinct()
        val selectedDhikrs = requestedDhikrIds.mapNotNull { requestedId ->
            allAdhkar.firstOrNull { it.id == requestedId }
                ?: allAdhkar.firstOrNull { it.canonicalDhikrId == requestedId }
        }.distinctBy { it.canonicalDhikrId }
        val sessionIds = selectedDhikrs.map { it.id }
        val targetId = sessionIds.firstOrNull() ?: return@LaunchedEffect
        val targetDhikr = selectedDhikrs.first()
        restoreHiddenAdhkarWhenReturningHome()
        val resolvedTargetsByPlacement = selectedDhikrs.associate { dhikr ->
            dhikr.id to (
                resolveDailyPlanDhikrTarget(dhikr, projectedItem?.adhkarGroupId)
            ).coerceAtLeast(1)
        }
        dailyPlanSessionTargetOverrides = selectedDhikrs.associate { dhikr ->
            dhikr.canonicalDhikrId to resolvedTargetsByPlacement.getValue(dhikr.id)
        }
        activeAdhkarLaunchRequest = AdhkarLaunchRequest(
            origin = AdhkarLaunchOrigin.NOTIFICATION,
            orderedPlacementIds = sessionIds,
            canonicalDhikrIdsByPlacementId = selectedDhikrs.associate { it.id to it.canonicalDhikrId },
            collectionId = targetDhikr.categoryId,
            groupId = projectedItem?.adhkarGroupId,
            progressContextId = projectedItem?.adhkarProgressContextId,
            targetOverrides = resolvedTargetsByPlacement,
            planDate = planDate,
            taskProjectionId = initialPlanTaskId?.takeIf { it.isNotBlank() },
            taskId = projectedItem?.id,
            counterMode = AdhkarCounterMode.DAILY_PLAN_DATE_CONTEXT,
            returnToken = AdhkarReturnToken(
                destination = AdhkarReturnDestination.DAILY_PLAN,
                planDate = planDate,
                taskId = projectedItem?.id ?: initialPlanTaskId?.takeIf { it.isNotBlank() },
                groupId = projectedItem?.adhkarGroupId,
                scrollAnchorId = initialPlanTaskId?.takeIf { it.isNotBlank() },
                focusedPlacementId = targetId
            ),
            initialPlacementId = targetId
        )
        beginDailyPlanDhikrSession(planDate, sessionIds, projectedItem?.adhkarProgressContextId)
        if (isDailyPlanDhikrSessionComplete()) completeDailyPlanDhikrSession()
        returnToDailyPlanV2AfterDhikr = true
        dailyPlanV2ReturnDate = planDate
        selectedCollection = targetDhikr.categoryId
        selectedSubgroupId = if (sessionIds.size == 1) targetDhikr.subgroupId else null
        dailyPlanSessionDhikrIds = activeAdhkarLaunchRequest?.orderedPlacementIds ?: sessionIds
        adhkarBrowseLevel = 2
        showHomeDashboard = false
        pendingPlanDhikrId = targetId
        initialPlanDeepLinkConsumed = true
    }
    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(dailyPlanSessionProgressError) {
        dailyPlanSessionProgressError?.let { snackbarHostState.showSnackbar(it) }
    }
    BackHandler(enabled = showContentManagement) {
        showContentManagement = false
        if (returnToSettingsAfterContentManagement) {
            returnToSettingsAfterContentManagement = false
            showSettings = true
        } else {
            showAzkarManagementCenter = true
        }
    }
    BackHandler(enabled = showDailyEncyclopediaManager) { showDailyEncyclopediaManager = false; showAzkarManagementCenter = true }
    BackHandler(enabled = showHijriOccasions) { showHijriOccasions = false; showAzkarManagementCenter = true }
    BackHandler(enabled = showIjtihadiCountRules) { showIjtihadiCountRules = false; showAzkarManagementCenter = true }
    BackHandler(enabled = showAzkarManagementCenter) { showAzkarManagementCenter = false; showHomeDashboard = true }
    BackHandler(enabled = showDailyPlanV2) {
        showDailyPlanV2 = false
        showHomeDashboard = true
    }
    BackHandler(enabled = !showHomeDashboard && !showQuranReader && !showPrayerDashboard && !showWidgetStudio && !showSettings && !showContentManagement && !showDailyEncyclopediaManager && !showAzkarManagementCenter && !showHijriOccasions && !showIjtihadiCountRules && !showDailyPlanV2) {
        selectionMode = false
        selectedDhikrIds = emptySet()
        val shouldReturnToDailyPlanV2 = returnToDailyPlanV2AfterDhikr
        val shouldReturnToPrayer = returnToPrayerDashboardAfterDhikr
        returnToDailyPlanV2AfterDhikr = false
        returnToPrayerDashboardAfterDhikr = false
        prayerSessionDhikrIds = null
        activeAdhkarLaunchRequest = null
        activeAdhkarSessionGateway = null
        dailyPlanSessionDhikrIds = null
        dailyPlanSessionContextId = null
        restoreHiddenAdhkarWhenReturningHome()
        if (shouldReturnToDailyPlanV2) {
            activeDailyPlanDhikrGroupTitle = null
            showDailyPlanV2 = true
            showHomeDashboard = false
        } else if (shouldReturnToPrayer) {
            showPrayerDashboard = true
            openPrayerAccountabilityPanel = false
            showHomeDashboard = false
        } else {
            showHomeDashboard = true
        }
    }

    // Keep Android system Back inside the Adhkar shelf hierarchy. The toolbar arrow already
    // moves between browse levels; hardware/gesture Back must do the same instead of leaving
    // the activity while a subgroup or a dhikr list is open.
    BackHandler(
        enabled = !showHomeDashboard && !showQuranReader && !showPrayerDashboard &&
            !showWidgetStudio && !showSettings && !showContentManagement &&
            !showDailyEncyclopediaManager && !showAzkarManagementCenter &&
            !showHijriOccasions && !showIjtihadiCountRules && !showDailyPlanV2 &&
            adhkarBrowseLevel > 0
    ) {
        selectionMode = false
        selectedDhikrIds = emptySet()
        when {
            dailyPlanSessionDhikrIds != null && returnToDailyPlanV2AfterDhikr -> {
                returnToDailyPlanV2AfterDhikr = false
                activeDailyPlanDhikrGroupTitle = null
                activeAdhkarLaunchRequest = null
                activeAdhkarSessionGateway = null
                dailyPlanSessionDhikrIds = null
                dailyPlanSessionContextId = null
                prayerSessionDhikrIds = null
                restoreHiddenAdhkarWhenReturningHome()
                showDailyPlanV2 = true
                showHomeDashboard = false
            }
            returnToPrayerDashboardAfterDhikr -> {
                returnToPrayerDashboardAfterDhikr = false
                prayerSessionDhikrIds = null
                dailyPlanSessionDhikrIds = null
                dailyPlanSessionContextId = null
                activeAdhkarLaunchRequest = null
                activeAdhkarSessionGateway = null
                restoreHiddenAdhkarWhenReturningHome()
                showPrayerDashboard = true
                openPrayerAccountabilityPanel = false
                showHomeDashboard = false
            }
            returnToAdhkarLandingAfterReader -> {
                queueCompletedListResetOnExit()
                returnToAdhkarLandingAfterReader = false
                pendingAdhkarReturnPosition = activeAdhkarLaunchRequest?.returnToken?.takeIf { it.destination == AdhkarReturnDestination.ADHKAR }?.let { token ->
                    token.scrollAnchorId?.toIntOrNull()?.let { index -> index to (token.scrollOffsetPx ?: 0) }
                }
                activeAdhkarLaunchRequest = null
                activeAdhkarSessionGateway = null
                adhkarBrowseLevel = 0
                selectedSubgroupId = null
                restoreHiddenAdhkarWhenReturningHome()
            }
            returnToHomeDashboardAfterReader -> {
                queueCompletedListResetOnExit()
                returnToHomeDashboardAfterReader = false
                activeAdhkarLaunchRequest = null
                activeAdhkarSessionGateway = null
                adhkarBrowseLevel = 0
                selectedSubgroupId = null
                restoreHiddenAdhkarWhenReturningHome()
                showHomeDashboard = true
            }
            adhkarBrowseLevel == 2 -> {
                queueCompletedListResetOnExit()
                if (restorationPreferences.restoreWhenLeavingAndReturning && selectedCollection in collectionsLeftSinceLastVisit) {
                    restoreHiddenForCollection(selectedCollection)
                    collectionsLeftSinceLastVisit = collectionsLeftSinceLastVisit - selectedCollection
                }
                adhkarBrowseLevel = 0
                selectedSubgroupId = null
            }
            else -> {
                if (restorationPreferences.restoreWhenLeavingAndReturning && selectedCollection in collectionsLeftSinceLastVisit) {
                    restoreHiddenForCollection(selectedCollection)
                    collectionsLeftSinceLastVisit = collectionsLeftSinceLastVisit - selectedCollection
                }
                adhkarBrowseLevel = 0
                selectedSubgroupId = null
            }
        }
    }
    BackHandler(enabled = isCoverMode) {
        isCoverMode = false
        adhkarChromeVisible = true
    }
    SideEffect {
        // Keep the Mushaf portrait without forcing every other app screen into portrait.
        activity?.requestedOrientation = if (showQuranReader) {
            android.content.pm.ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        } else {
            originalRequestedOrientation
        }
        activityWindow?.let { window ->
            window.statusBarColor = palette.background.toArgb()
            window.navigationBarColor = palette.background.toArgb()
            @Suppress("DEPRECATION")
            window.decorView.systemUiVisibility = if (isQuranImmersiveMode || isCoverMode) {
                android.view.View.SYSTEM_UI_FLAG_FULLSCREEN or
                    android.view.View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
                    android.view.View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
            } else if (isColorDark(palette.background)) 0 else {
                android.view.View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or
                    android.view.View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
            }
        }
    }
    MaterialTheme(
        colorScheme = if (isDarkAppearance) darkColorScheme(
            primary = palette.accent,
            secondary = palette.secondary,
            tertiary = palette.tertiary,
            background = palette.background,
            surface = palette.surface,
            surfaceVariant = palette.background,
            onPrimary = bestOnColor(palette.accent),
            onSecondary = bestOnColor(palette.secondary),
            onTertiary = bestOnColor(palette.tertiary),
            onSurface = palette.text,
            onSurfaceVariant = palette.muted,
            onBackground = palette.text,
            outline = palette.muted.copy(alpha = .55f)
        ) else lightColorScheme(
            primary = palette.accent,
            secondary = palette.secondary,
            tertiary = palette.tertiary,
            background = palette.background,
            surface = palette.surface,
            surfaceVariant = palette.background,
            onPrimary = bestOnColor(palette.accent),
            onSecondary = bestOnColor(palette.secondary),
            onTertiary = bestOnColor(palette.tertiary),
            onSurface = palette.text,
            onSurfaceVariant = palette.muted,
            onBackground = palette.text,
            outline = palette.muted.copy(alpha = .55f)
        )
    ) {
        // The curtain now has one canonical card presentation. Legacy saved LIST/COMPACT_LIST
        // values are intentionally ignored so an older preference cannot resurrect the old UI.
        val curtainPresentation = DrawerPresentation.GRID_CARDS
        ModalNavigationDrawer(
            drawerState = drawerState,
            // Edge-only gestures are handled by the content pointerInput below. Disable the
            // Material drawer's broad swipe recognizer so a swipe in the middle of a list
            // cannot open the curtain unexpectedly.
            gesturesEnabled = false,
            drawerContent = {
                ModalDrawerSheet(
                    modifier = Modifier
                        .fillMaxWidth(curtainPreferences.widthPercent.coerceIn(60, 84) / 100f)
                        .widthIn(max = 360.dp)
                        .pointerInput(drawerState) {
                            awaitEachGesture {
                                // RTL drawer: open from the enabled screen edge(s), then dismiss
                                // only with a rightward swipe from the drawer's inner/left edge.
                                // Keep vertical scrolling and item-reorder gestures unaffected.
                                val down = awaitFirstDown(requireUnconsumed = false)
                                if (down.position.x <= size.width * 0.10f) {
                                    var dragDistance = 0f
                                    val slop = awaitHorizontalTouchSlopOrCancellation(down.id) { change, overSlop ->
                                        dragDistance += overSlop
                                        change.consume()
                                    }
                                    if (slop != null) {
                                        val completed = horizontalDrag(slop.id) { change ->
                                            dragDistance += change.position.x - change.previousPosition.x
                                            change.consume()
                                        }
                                        if (completed && dragDistance >= size.width * 0.10f && drawerState.isOpen) {
                                            scope.launch { drawerState.close() }
                                        }
                                    }
                                }
                            }
                        },
                    drawerContainerColor = palette.surface,
                    drawerContentColor = palette.text
                ) {
                    Column(
                        Modifier.fillMaxWidth().weight(1f)
                            .onGloballyPositioned { coordinates ->
                                val top = coordinates.positionInRoot().y
                                drawerViewportBounds.value = top to (top + coordinates.size.height)
                            }
                            .verticalScroll(drawerScrollState)
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text("أذكار", color = palette.accent, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        Text("القوائم والأدوات", color = palette.muted, fontSize = 11.sp)
                        HorizontalDivider(color = palette.accent.copy(alpha = .2f))
                        Text("الأقسام", color = palette.accent, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        if (curtainPresentation == DrawerPresentation.GRID_CARDS) {
                            drawerCategories.chunked(2).forEach { categoryRow ->
                                Row(
                                    Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    categoryRow.forEach { (id, label) ->
                                        Box(
                                            Modifier.weight(1f).onGloballyPositioned {
                                                drawerItemCenters["category:$id"] = it.positionInRoot().y + it.size.height / 2f
                                            }
                                        ) {
                                            Surface(
                                                modifier = Modifier.fillMaxWidth()
                                                    .drawWithContent {
                                                        drawContent()
                                                        if (activeDrawerDropTargetId == "category:$id") {
                                                            drawLine(palette.accent, androidx.compose.ui.geometry.Offset(0f, 0f), androidx.compose.ui.geometry.Offset(size.width, 0f), strokeWidth = 3.dp.toPx())
                                                        }
                                                    }
                                                    .clickable {
                                                    handleAdhkarCollectionChange(id)
                                                    selectedCollection = id
                                                    selectedSubgroupId = null
                                                    val hasSubgroups = id != "favorites" && allAdhkar.any { it.categoryId == id && it.subgroupIds.isNotEmpty() }
                                                    adhkarBrowseLevel = 2
                                                    scope.launch { drawerState.close() }
                                                },
                                                shape = RoundedCornerShape(20.dp),
                                                color = if (selectedCollection == id) palette.accent.copy(alpha = .18f) else palette.surface,
                                                border = BorderStroke(
                                                    if (selectedCollection == id) 1.5.dp else 1.dp,
                                                    if (selectedCollection == id) palette.accent.copy(alpha = .68f) else palette.muted.copy(alpha = .22f)
                                                ),
                                                shadowElevation = if (selectedCollection == id) 6.dp else 2.dp
                                            ) {
                                                Column(
                                                    Modifier.fillMaxWidth().heightIn(min = 92.dp).padding(horizontal = 9.dp, vertical = 13.dp),
                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    if (curtainPreferences.showIcons) {
                                                        Box(
                                                            Modifier.size(40.dp).clip(RoundedCornerShape(14.dp))
                                                                .background(palette.accent.copy(alpha = if (selectedCollection == id) .22f else .12f))
                                                                .border(1.dp, palette.accent.copy(alpha = .24f), RoundedCornerShape(14.dp)),
                                                            contentAlignment = Alignment.Center
                                                        ) {
                                                            val sourceIcon = adhkarGroupIcons[id]?.takeIf { it.isNotBlank() }
                                                            if (sourceIcon != null) {
                                                                Text(
                                                                    text = sourceIcon,
                                                                    fontSize = curtainPreferences.iconSizeDp.coerceIn(18, 24).sp,
                                                                    textAlign = TextAlign.Center,
                                                                    maxLines = 1
                                                                )
                                                            } else {
                                                                Icon(
                                                                    adhkarCategoryIcon(id),
                                                                    contentDescription = null,
                                                                    tint = if (selectedCollection == id) palette.accent else palette.muted,
                                                                    modifier = Modifier.size(curtainPreferences.iconSizeDp.coerceIn(18, 24).dp)
                                                                )
                                                            }
                                                        }
                                                    }
                                                    if (curtainPreferences.showLabels) {
                                                        Text(
                                                            label,
                                                            color = if (selectedCollection == id) palette.accent else palette.text,
                                                            fontSize = 13.sp,
                                                            fontWeight = if (selectedCollection == id) FontWeight.Bold else FontWeight.SemiBold,
                                                            maxLines = 2,
                                                            textAlign = TextAlign.Center
                                                        )
                                                    }
                                                }
                                            }
                                            Icon(
                                                Icons.Default.DragHandle,
                                                contentDescription = "اسحب لإعادة ترتيب الفئة",
                                                tint = palette.muted,
                                                modifier = Modifier.align(Alignment.TopStart).size(30.dp)
                                                    .onGloballyPositioned { drawerItemCenters["category_handle:$id"] = it.positionInRoot().y + it.size.height / 2f }
                                                    .drawerFreeReorderDragHandle(
                                                        itemId = "category:$id",
                                                        itemOrder = drawerCategories.map { "category:${it.first}" },
                                                        itemCenters = drawerItemCenters,
                                                        handleCenterKey = "category_handle:$id",
                                                        scrollState = drawerScrollState,
                                                        viewportBounds = drawerViewportBounds,
                                                        onTargetChanged = { activeDrawerDropTargetId = it },
                                                        onDrop = { target -> moveDrawerCategoryTo(id, target.removePrefix("category:")) }
                                                    )
                                            )
                                            Box(Modifier.align(Alignment.TopEnd)) {
                                                IconButton(
                                                    onClick = { categoryOrderMenuId = id },
                                                    modifier = Modifier.size(30.dp)
                                                ) {
                                                    Icon(Icons.Default.MoreVert, contentDescription = "خيارات $label", tint = palette.muted, modifier = Modifier.size(17.dp))
                                                }
                                                DropdownMenu(
                                                    expanded = categoryOrderMenuId == id,
                                                    onDismissRequest = { categoryOrderMenuId = null }
                                                ) {
                                                    DropdownMenuItem(
                                                        text = { Text("تعديل اسم الفئة") },
                                                        leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null) },
                                                        onClick = {
                                                            categoryOrderMenuId = null
                                                            categoryRenameTarget = id to label
                                                            categoryRenameText = label
                                                        }
                                                    )

                                                }
                                            }
                                        }
                                    }
                                    if (categoryRow.size == 1) Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                        val drawerUserGroups = userDhikrGroupTree?.let { ai.bfb.azkar.domain.groups.UserDhikrGroupTreeValidator.ordered(it.groups) }.orEmpty()
                        if (drawerUserGroups.isNotEmpty() || userGroupTreeError != null) {
                            HorizontalDivider(color = palette.accent.copy(alpha = .2f))
                            Text("مجموعاتي", color = palette.accent, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            if (userGroupTreeError != null) {
                                Text("تعذر تحديث المجموعات الشخصية. احتفظنا بالبيانات الحالية.", color = MaterialTheme.colorScheme.error, fontSize = 10.sp)
                            }
                            drawerUserGroups.forEach { group ->
                                val groupKey = "usergroup:${group.id}"
                                Row(
                                    Modifier.fillMaxWidth()
                                        .onGloballyPositioned {
                                            drawerItemCenters[groupKey] = it.positionInRoot().y + it.size.height / 2f
                                        },
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(Modifier.weight(1f)) {
                                        CurtainActionCard(
                                            title = group.name,
                                            icon = Icons.Default.Folder,
                                            accent = palette.accent,
                                            textColor = palette.text,
                                            muted = palette.muted,
                                            surface = palette.surface,
                                            selected = selectedCollection == groupKey,
                                            showIcon = curtainPreferences.showIcons,
                                            showLabel = curtainPreferences.showLabels
                                        ) {
                                            handleAdhkarCollectionChange(groupKey)
                                            selectedCollection = groupKey
                                            selectedSubgroupId = null
                                            adhkarBrowseLevel = 2
                                            scope.launch { drawerState.close() }
                                        }
                                    }
                                    Icon(
                                        Icons.Default.DragHandle,
                                        contentDescription = "اسحب لإعادة ترتيب المجموعة الشخصية",
                                        tint = palette.muted,
                                        modifier = Modifier.size(28.dp)
                                            .onGloballyPositioned {
                                                drawerItemCenters["usergroup_handle:${group.id}"] = it.positionInRoot().y + it.size.height / 2f
                                            }
                                            .drawerFreeReorderDragHandle(
                                                itemId = groupKey,
                                                itemOrder = drawerUserGroups.map { "usergroup:${it.id}" },
                                                itemCenters = drawerItemCenters,
                                                handleCenterKey = "usergroup_handle:${group.id}",
                                                scrollState = drawerScrollState,
                                                viewportBounds = drawerViewportBounds,
                                                onTargetChanged = { activeDrawerDropTargetId = it },
                                                onDrop = { target ->
                                                    val tree = runCatching { userDhikrGroupRepository.loadTree() }.getOrNull()
                                                    if (tree != null) {
                                                        val orderedIds = tree.groups.sortedBy { it.position }.map { it.id }
                                                        val reordered = ai.bfb.azkar.domain.groups.UnifiedAdhkarReorderPolicy.moveWithinScope(
                                                            orderedIds, group.id, target.removePrefix("usergroup:")
                                                        )
                                                        if (reordered != null) runCatching {
                                                            userDhikrGroupRepository.saveTree(
                                                                ai.bfb.azkar.domain.groups.UserDhikrGroupOperations.reorder(tree, reordered)
                                                            )
                                                        }.onSuccess { userGroupTreeRevision++ }
                                                    }
                                                }
                                            )
                                    )
                                }
                            }
                        }
                        val drawerSubgroups = remember(allAdhkar, selectedCollection, subgroupOrderRevision) {
                            val savedOrder = prefs.getString("adhkar_subgroup_order_$selectedCollection", null)
                                ?.split("|")?.filter { it.isNotBlank() }.orEmpty()
                            val savedRank = savedOrder.withIndex().associate { it.value to it.index }
                            allAdhkar.filter { it.belongsToCollection(selectedCollection) }
                                .flatMap { it.subgroupMemberships() }
                                .distinctBy { it.first }
                                .sortedWith(compareBy<Pair<String, String>> { savedRank[it.first] ?: Int.MAX_VALUE }.thenBy { it.second })
                        }
                        if (drawerSubgroups.isNotEmpty()) {
                            Text("التصنيفات الفرعية", color = palette.accent, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            CurtainActionCard(
                                title = "كل التصنيفات",
                                icon = Icons.Default.FolderOpen,
                                accent = palette.accent,
                                textColor = palette.text,
                                muted = palette.muted,
                                surface = palette.surface,
                                selected = selectedSubgroupId == null && adhkarBrowseLevel == 0,
                                showIcon = curtainPreferences.showIcons,
                                showLabel = curtainPreferences.showLabels
                            ) { selectedSubgroupId = null; adhkarBrowseLevel = 0; scope.launch { drawerState.close() } }
                            drawerSubgroups.forEach { sub ->
                                val subgroupId = sub.first
                                val subgroupEntries = allAdhkar.filter { it.belongsToCollection(selectedCollection) && it.belongsToSubgroup(subgroupId) }
                                Column {
                                    Row(
                                        Modifier.fillMaxWidth()
                                            .onGloballyPositioned { drawerItemCenters["subgroup:$subgroupId"] = it.positionInRoot().y + it.size.height / 2f }
                                            .drawWithContent { drawContent(); if (activeDrawerDropTargetId == "subgroup:$subgroupId") drawLine(palette.accent, androidx.compose.ui.geometry.Offset(0f, 0f), androidx.compose.ui.geometry.Offset(size.width, 0f), strokeWidth = 3.dp.toPx()) },
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        val subgroupSelected = selectedSubgroupId == subgroupId && adhkarBrowseLevel == 2
                                        Row(
                                            Modifier.weight(1f)
                                                .heightIn(min = 62.dp)
                                                .clip(RoundedCornerShape(19.dp))
                                                .background(if (subgroupSelected) palette.accent.copy(alpha = .16f) else palette.surface.copy(alpha = .96f))
                                                .border(
                                                    if (subgroupSelected) 1.4.dp else 1.dp,
                                                    if (subgroupSelected) palette.accent.copy(alpha = .62f) else palette.muted.copy(alpha = .20f),
                                                    RoundedCornerShape(19.dp)
                                                )
                                                .clickable {
                                                    selectedSubgroupId = subgroupId
                                                    adhkarBrowseLevel = 2
                                                    scope.launch { drawerState.close() }
                                                }
                                                .padding(horizontal = 9.dp, vertical = 5.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            if (curtainPreferences.showIcons) {
                                                Box(Modifier.size(29.dp).clip(RoundedCornerShape(9.dp)).background(palette.accent.copy(alpha = .10f)), contentAlignment = Alignment.Center) {
                                                    val subgroupSourceIcon = adhkarGroupIcons[subgroupId]?.takeIf { it.isNotBlank() }
                                                    if (subgroupSourceIcon != null) {
                                                        Text(
                                                            text = subgroupSourceIcon,
                                                            fontSize = curtainPreferences.iconSizeDp.coerceIn(16, 21).sp,
                                                            textAlign = TextAlign.Center,
                                                            maxLines = 1
                                                        )
                                                    } else {
                                                        Icon(Icons.Default.FolderOpen, contentDescription = null,
                                                            tint = if (subgroupSelected) palette.accent else palette.muted,
                                                            modifier = Modifier.size(curtainPreferences.iconSizeDp.coerceIn(16, 21).dp))
                                                    }
                                                }
                                            }
                                            if (curtainPreferences.showLabels) {
                                                Text(sub.second, fontSize = 13.sp,
                                                    color = if (subgroupSelected) palette.accent else palette.text,
                                                    fontWeight = if (subgroupSelected) FontWeight.SemiBold else FontWeight.Medium,
                                                    maxLines = 2, modifier = Modifier.weight(1f))
                                            }
                                            Text("${subgroupEntries.size}", color = palette.muted, fontSize = 10.sp)
                                        }
                                        Icon(
                                            Icons.Default.DragHandle,
                                            contentDescription = "اسحب لإعادة ترتيب المجموعة الفرعية",
                                            tint = palette.muted,
                                            modifier = Modifier.size(22.dp)
                                                .onGloballyPositioned { drawerItemCenters["subgroup_handle:$subgroupId"] = it.positionInRoot().y + it.size.height / 2f }
                                                .drawerFreeReorderDragHandle(
                                                    itemId = "subgroup:$subgroupId",
                                                    itemOrder = drawerSubgroups.map { "subgroup:${it.first}" },
                                                    itemCenters = drawerItemCenters,
                                                    handleCenterKey = "subgroup_handle:$subgroupId",
                                                    scrollState = drawerScrollState,
                                                    viewportBounds = drawerViewportBounds,
                                                    onTargetChanged = { activeDrawerDropTargetId = it },
                                                    onDrop = { target -> moveSubgroupTo(selectedCollection, subgroupId, target.removePrefix("subgroup:")) }
                                                )
                                        )
                                        IconButton(
                                            onClick = {
                                                expandedDrawerSubgroupIds = if (subgroupId in expandedDrawerSubgroupIds) {
                                                    expandedDrawerSubgroupIds - subgroupId
                                                } else {
                                                    expandedDrawerSubgroupIds + subgroupId
                                                }
                                            },
                                            modifier = Modifier.size(34.dp)
                                        ) {
                                            Icon(
                                                if (subgroupId in expandedDrawerSubgroupIds) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                                contentDescription = if (subgroupId in expandedDrawerSubgroupIds) "طي الأذكار الفرعية" else "عرض الأذكار الفرعية",
                                                tint = palette.accent
                                            )
                                        }
                                    }
                                    if (subgroupId in expandedDrawerSubgroupIds) {
                                        val subgroupOrderedEntries = remember(allAdhkar, personalizationRevision, selectedCollection, subgroupId) {
                                            personalizationRepository.ordered(
                                                dhikrOrderScopeId(selectedCollection, subgroupId),
                                                subgroupEntries
                                            )
                                        }
                                        Column(Modifier.padding(start = 12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                            subgroupOrderedEntries.forEach { entry ->
                                                Row(
                                                    Modifier.fillMaxWidth()
                                                        .padding(vertical = 2.dp)
                                                        .clip(RoundedCornerShape(10.dp))
                                                        .background(palette.surface)
                                                        .border(1.dp, if (activeDrawerDropTargetId == "dhikr:${entry.id}") palette.accent else palette.muted.copy(alpha = .12f), RoundedCornerShape(10.dp))
                                                        .onGloballyPositioned { drawerItemCenters["dhikr:${entry.id}"] = it.positionInRoot().y + it.size.height / 2f },
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Row(
                                                        Modifier.weight(1f).clickable {
                                                            selectedSubgroupId = subgroupId
                                                            adhkarBrowseLevel = 2
                                                            pendingPlanDhikrId = entry.id
                                                            scope.launch { drawerState.close() }
                                                        }.padding(start = 9.dp, end = 5.dp, top = 7.dp, bottom = 7.dp),
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                    ) {
                                                        if (curtainPreferences.showIcons) {
                                                            Icon(Icons.Default.MenuBook, contentDescription = null,
                                                                tint = palette.accent.copy(alpha = .85f), modifier = Modifier.size(16.dp))
                                                        }
                                                        if (curtainPreferences.showLabels) {
                                                            Text(entry.title, fontSize = 11.sp, color = palette.text,
                                                                maxLines = 2, modifier = Modifier.weight(1f))
                                                        }
                                                    }
                                                    Icon(Icons.Default.DragHandle, contentDescription = "اسحب لإعادة ترتيب الذكر",
                                                        tint = palette.muted,
                                                        modifier = Modifier.size(30.dp).onGloballyPositioned {
                                                            drawerItemCenters["dhikr_handle:${entry.id}"] = it.positionInRoot().y + it.size.height / 2f
                                                        }.drawerFreeReorderDragHandle(
                                                            itemId = "dhikr:${entry.id}",
                                                            itemOrder = subgroupOrderedEntries.map { "dhikr:${it.id}" },
                                                            itemCenters = drawerItemCenters,
                                                            handleCenterKey = "dhikr_handle:${entry.id}",
                                                            scrollState = drawerScrollState,
                                                            viewportBounds = drawerViewportBounds,
                                                            onTargetChanged = { activeDrawerDropTargetId = it },
                                                            onDrop = { target -> moveCurtainDhikrTo(selectedCollection, subgroupId, entry.id, target.removePrefix("dhikr:")) }
                                                        )
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        HorizontalDivider(color = palette.accent.copy(alpha = .2f))
                        Text("إدارة الأذكار", color = palette.accent, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        CurtainActionCard(
                            title = if (selectionMode) "إنهاء التحديد" else "تحديد الأذكار",
                            icon = Icons.Default.Checklist,
                            accent = palette.accent, textColor = palette.text, muted = palette.muted,
                            surface = palette.surface, selected = selectionMode,
                            showIcon = curtainPreferences.showIcons, showLabel = curtainPreferences.showLabels
                        ) { selectionMode = !selectionMode; if (!selectionMode) selectedDhikrIds = emptySet(); scope.launch { drawerState.close() } }
                        if (selectionMode) {
                            CurtainActionCard("تحديد الكل في القائمة", Icons.Default.SelectAll, palette.accent, palette.text, palette.muted, palette.surface, showIcon = curtainPreferences.showIcons, showLabel = curtainPreferences.showLabels) { selectedDhikrIds = selectedDhikrIds + visibleAdhkar.map { it.id }; scope.launch { drawerState.close() } }
                            CurtainActionCard("مسح التحديد", Icons.Default.Deselect, palette.accent, palette.text, palette.muted, palette.surface, showIcon = curtainPreferences.showIcons, showLabel = curtainPreferences.showLabels) { selectedDhikrIds = emptySet(); scope.launch { drawerState.close() } }
                            CurtainActionCard("حفظ كمجموعة", Icons.Default.CreateNewFolder, palette.accent, palette.text, palette.muted, palette.surface, enabled = selectedDhikrIds.isNotEmpty(), showIcon = curtainPreferences.showIcons, showLabel = curtainPreferences.showLabels) { if (selectedDhikrIds.isNotEmpty()) { showSettings = true }; scope.launch { drawerState.close() } }
                            CurtainActionCard("تصدير المحدد", Icons.Default.FileDownload, palette.accent, palette.text, palette.muted, palette.surface, enabled = selectedDhikrIds.isNotEmpty(), showIcon = curtainPreferences.showIcons, showLabel = curtainPreferences.showLabels) { if (selectedDhikrIds.isNotEmpty()) showExportFormats = true; scope.launch { drawerState.close() } }
                            CurtainActionCard("مشاركة المحدد", Icons.Default.Share, palette.accent, palette.text, palette.muted, palette.surface, enabled = selectedDhikrIds.isNotEmpty(), showIcon = curtainPreferences.showIcons, showLabel = curtainPreferences.showLabels) { if (selectedDhikrIds.isNotEmpty()) showShareFormats = true; scope.launch { drawerState.close() } }
                        }
                        CurtainActionCard("مركز إدارة الأذكار", Icons.Default.FolderOpen, palette.accent, palette.text, palette.muted, palette.surface, showIcon = curtainPreferences.showIcons, showLabel = curtainPreferences.showLabels) { showHomeDashboard = false; showAzkarManagementCenter = true; scope.launch { drawerState.close() } }
                        CurtainActionCard("إدارة مجموعاتي", Icons.Default.FolderSpecial, palette.accent, palette.text, palette.muted, palette.surface, showIcon = curtainPreferences.showIcons, showLabel = curtainPreferences.showLabels) { settingsInitialSection = "groups"; showSettings = true; scope.launch { drawerState.close() } }
                        HorizontalDivider(color = palette.accent.copy(alpha = .2f))
                        Text("أدوات الأذكار", color = palette.accent, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        CurtainActionCard("سلة المحذوفات", Icons.Default.DeleteOutline, palette.accent, palette.text, palette.muted, palette.surface, showIcon = curtainPreferences.showIcons, showLabel = curtainPreferences.showLabels) { showTrashDialog = true; scope.launch { drawerState.close() } }
                        CurtainActionCard(
                            title = if (focusSessionStorageError != null) "جلسة التركيز غير متاحة" else if (focusSession == null) "بدء جلسة تركيز" else "استئناف جلسة التركيز",
                            icon = Icons.Default.PlayCircleOutline,
                            accent = palette.accent, textColor = palette.text, muted = palette.muted, surface = palette.surface,
                            enabled = focusSessionStorageError == null,
                            showIcon = curtainPreferences.showIcons, showLabel = curtainPreferences.showLabels
                        ) {
                            if (focusSessionStorageError == null) {
                                val saved = focusSession?.takeIf { session -> allAdhkar.any { it.id == session.activePlacementId && (session.collectionId == "favorites" && it.id in favoriteIds || it.categoryId == session.collectionId) } }
                                if (saved != null) { selectedCollection = saved.collectionId; focusSession = saved; showFocusMode = true }
                                else visibleAdhkar.firstOrNull()?.let { first ->
                                    val now = System.currentTimeMillis()
                                    persistFocusSession(FocusSessionState(selectedCollection, first.id, now, now))
                                    if (focusSessionStorageError == null) showFocusMode = true
                                }
                            }
                            scope.launch { drawerState.close() }
                        }
                        Text("الإصدار ${BuildConfig.APP_VERSION}\nرقم البناء ${BuildConfig.APP_BUILD_NUMBER}\n${BuildConfig.APPLICATION_ID}", color = palette.text, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 8.dp))
                    }
                }
            }
        ) {
        Box(
            Modifier.fillMaxSize().background(palette.background)
                .then(if (isCoverMode) Modifier else Modifier.statusBarsPadding().navigationBarsPadding())
        ) {
            AzkarAppearanceProvider(
                fontScale = appSettings.accessibility.fontScale,
                fontFamilyChoice = appSettings.accessibility.fontFamily
            ) {
                if (!showSettings) {
                Column(
                    Modifier.fillMaxSize().padding(horizontal = if (adhkarBrowseLevel == 2) 0.dp else 12.dp)
                        .pointerInput(isAdhkarExperienceRoute, curtainPreferences) {
                            if (isAdhkarExperienceRoute && curtainPreferences.enabled &&
                                (curtainPreferences.openFromLeftEdge || curtainPreferences.openFromRightEdge)) {
                                awaitEachGesture {
                                    // Ignore gestures that do not begin at an enabled physical edge.
                                    // This leaves horizontal gestures on adhkar cards available to
                                    // their own swipe/dismiss handlers.
                                    val down = awaitFirstDown(requireUnconsumed = true)
                                    val beganAtLeftEdge = down.position.x <= size.width * 0.07f
                                    val beganAtRightEdge = down.position.x >= size.width * 0.93f
                                    val allowedEdge = (curtainPreferences.openFromLeftEdge && beganAtLeftEdge) ||
                                        (curtainPreferences.openFromRightEdge && beganAtRightEdge)
                                    if (allowedEdge) {
                                        var dragDistance = 0f
                                        val slopChange = awaitHorizontalTouchSlopOrCancellation(down.id) { change, overSlop ->
                                            dragDistance += overSlop
                                            change.consume()
                                        }
                                        if (slopChange != null) {
                                            val completed = horizontalDrag(slopChange.id) { change ->
                                                dragDistance += change.position.x - change.previousPosition.x
                                                change.consume()
                                            }
                                            val openedFromLeft = curtainPreferences.openFromLeftEdge &&
                                                beganAtLeftEdge && dragDistance >= size.width * 0.10f
                                            val openedFromRight = curtainPreferences.openFromRightEdge &&
                                                beganAtRightEdge && dragDistance <= -size.width * 0.10f
                                            if (completed && (openedFromLeft || openedFromRight) && drawerState.isClosed) {
                                                scope.launch { drawerState.open() }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                ) {
                if (adhkarChromeVisible) {
                Row(
                    Modifier.fillMaxWidth().height(56.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // The curtain is intentionally edge-swipe only; no hamburger trigger.
                    Spacer(Modifier.size(48.dp))
                    if (adhkarBrowseLevel > 0) {
                        IconButton(onClick = {
                            if (dailyPlanSessionDhikrIds != null && returnToDailyPlanV2AfterDhikr) {
                                returnToDailyPlanV2AfterDhikr = false
                                activeDailyPlanDhikrGroupTitle = null
                                activeAdhkarLaunchRequest = null
                                activeAdhkarSessionGateway = null
                                dailyPlanSessionDhikrIds = null
                                dailyPlanSessionContextId = null
                                restoreHiddenAdhkarWhenReturningHome()
                                showDailyPlanV2 = true
                                showHomeDashboard = false
                            } else if (returnToPrayerDashboardAfterDhikr) {
                                returnToPrayerDashboardAfterDhikr = false
                                prayerSessionDhikrIds = null
                                activeAdhkarLaunchRequest = null
                                activeAdhkarSessionGateway = null
                                restoreHiddenAdhkarWhenReturningHome()
                                showPrayerDashboard = true
                                openPrayerAccountabilityPanel = false
                                showHomeDashboard = false
                            } else if (returnToAdhkarLandingAfterReader) {
                                queueCompletedListResetOnExit()
                                returnToAdhkarLandingAfterReader = false
                                pendingAdhkarReturnPosition = activeAdhkarLaunchRequest?.returnToken?.takeIf { it.destination == AdhkarReturnDestination.ADHKAR }?.let { token ->
                    token.scrollAnchorId?.toIntOrNull()?.let { index -> index to (token.scrollOffsetPx ?: 0) }
                }
                                activeAdhkarLaunchRequest = null
                                activeAdhkarSessionGateway = null
                                adhkarBrowseLevel = 0
                                selectedSubgroupId = null
                                restoreHiddenAdhkarWhenReturningHome()
                            } else if (returnToHomeDashboardAfterReader) {
                                queueCompletedListResetOnExit()
                                returnToHomeDashboardAfterReader = false
                                activeAdhkarLaunchRequest = null
                                activeAdhkarSessionGateway = null
                                adhkarBrowseLevel = 0
                                selectedSubgroupId = null
                                restoreHiddenAdhkarWhenReturningHome()
                                showHomeDashboard = true
                            } else if (adhkarBrowseLevel == 2) {
                                queueCompletedListResetOnExit()
                                if (restorationPreferences.restoreWhenLeavingAndReturning && selectedCollection in collectionsLeftSinceLastVisit) {
                                    restoreHiddenForCollection(selectedCollection)
                                    collectionsLeftSinceLastVisit = collectionsLeftSinceLastVisit - selectedCollection
                                }
                                adhkarBrowseLevel = 0
                                selectedSubgroupId = null
                            } else {
                                if (restorationPreferences.restoreWhenLeavingAndReturning && selectedCollection in collectionsLeftSinceLastVisit) {
                                    restoreHiddenForCollection(selectedCollection)
                                    collectionsLeftSinceLastVisit = collectionsLeftSinceLastVisit - selectedCollection
                                }
                                adhkarBrowseLevel = 0
                                selectedSubgroupId = null
                            }
                        }) {
                            Icon(Icons.Default.ArrowForwardIos, contentDescription = "رجوع للمستوى السابق", tint = palette.accent)
                        }
                    }
                    Column(Modifier.weight(1f)) {
                        Text(
                            when {
                                dailyPlanSessionDhikrIds != null -> activeDailyPlanDhikrGroupTitle ?: "جلسة أذكار الخطة"
                                adhkarBrowseLevel == 0 -> "الأذكار"
                                selectedCollection == "favorites" -> "الأذكار المفضلة"
                                selectedCollection.startsWith("usergroup:") -> userDhikrGroupTree?.groups?.firstOrNull { it.id == selectedCollection.removePrefix("usergroup:") }?.name ?: "مجموعة شخصية"
                                else -> allAdhkar.firstOrNull { it.belongsToCollection(selectedCollection) }?.let { item -> prefs.getString("adhkar_category_alias_${item.categoryId}", null)?.trim()?.takeIf { it.isNotEmpty() } ?: item.categoryLabel } ?: "الأذكار"
                            },
                            color = palette.text, fontSize = 18.sp, fontWeight = FontWeight.Bold
                        )
                        Text(
                            when {
                                dailyPlanSessionDhikrIds != null -> "${visibleAdhkar.size} ذكر من خطة هذا اليوم"
                                adhkarBrowseLevel == 0 -> "${allAdhkar.map { it.categoryId }.distinct().size} مجموعات رئيسية"
                                selectedCollection.startsWith("usergroup:") -> "${visibleAdhkar.size} ذكر داخل المجموعة"
                                else -> "${visibleAdhkar.size} ذكر"
                            },
                            color = palette.muted,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    if (adhkarBrowseLevel == 2 &&
                        dailyPlanSessionDhikrIds == null &&
                        prayerSessionDhikrIds == null &&
                        selectedCollection != "favorites"
                    ) {
                        AdhkarGroupHeaderActions(
                            hiddenCount = hiddenInCurrentCollection.size,
                            accentColor = palette.accent,
                            onRestore = { restoreHiddenForCollection(selectedCollection, selectedSubgroupId) },
                            onReset = {
                                pendingGroupCounterReset = selectedCollection to selectedSubgroupId
                                showCollectionCounterResetDialog = true
                            }
                        )
                    }
                    Box {
                        Surface(
                            modifier = Modifier.size(38.dp),
                            shape = CircleShape,
                            color = palette.accent.copy(alpha = .10f),
                            border = androidx.compose.foundation.BorderStroke(1.dp, palette.accent.copy(alpha = .20f))
                        ) {
                            IconButton(onClick = { showDhikrToolsMenu = true }, modifier = Modifier.fillMaxSize()) {
                                Icon(Icons.Default.MoreVert, contentDescription = "أدوات الأذكار", tint = palette.accent, modifier = Modifier.size(21.dp))
                            }
                        }
                        DropdownMenu(
                            expanded = showDhikrToolsMenu,
                            onDismissRequest = { showDhikrToolsMenu = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text(if (selectionMode) "إنهاء تحديد الأذكار" else "تحديد الأذكار") },
                                leadingIcon = { Icon(Icons.Default.Checklist, contentDescription = null) },
                                enabled = adhkarBrowseLevel == 2,
                                onClick = {
                                    showDhikrToolsMenu = false
                                    selectionMode = !selectionMode
                                    if (!selectionMode) selectedDhikrIds = emptySet()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("تعديل عدد المجموعة") },
                                leadingIcon = { Icon(Icons.Default.Tune, contentDescription = null) },
                                enabled = adhkarBrowseLevel == 2 && selectedCollection != "favorites" && visibleAdhkar.isNotEmpty(),
                                onClick = {
                                    showDhikrToolsMenu = false
                                    groupTargetInput = ""
                                    showGroupTargetDialog = true
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("تخصيص المظهر") },
                                leadingIcon = { Icon(Icons.Default.Palette, contentDescription = null) },
                                onClick = {
                                    showDhikrToolsMenu = false
                                    settingsInitialSection = "appearance"
                                    homeAppearanceDraft = appSettings.homeAppearance
                                    showSettings = true
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(if (focusMode) "إنهاء وضع التركيز" else "وضع التركيز") },
                                leadingIcon = { Icon(Icons.Default.CenterFocusStrong, contentDescription = null) },
                                enabled = adhkarBrowseLevel == 2,
                                onClick = {
                                    showDhikrToolsMenu = false
                                    val enteringFocusMode = !focusMode
                                    focusMode = enteringFocusMode
                                    if (enteringFocusMode) isCoverMode = false
                                    adhkarChromeVisible = true
                                    focusIndex = 0
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(if (isCoverMode) "إنهاء وضع الغلاف" else "وضع الغلاف") },
                                leadingIcon = { Icon(Icons.Default.Book, contentDescription = null) },
                                enabled = adhkarBrowseLevel == 2 && (isCoverMode || !focusMode),
                                onClick = {
                                    showDhikrToolsMenu = false
                                    if (isCoverMode) {
                                        isCoverMode = false
                                        adhkarChromeVisible = true
                                    } else {
                                        focusMode = false
                                        isCoverMode = true
                                        adhkarChromeVisible = false
                                    }
                                }
                            )
                        }
                    }
                }
                // In a daily-plan reading session, keep only the adhkar reader visible.
                // A tap on the reading surface restores these controls; normal browsing is unchanged.
                if (adhkarChromeVisible || dailyPlanSessionDhikrIds == null) {
                if (visibilityHistoryError != null) {
                    Text(
                        "تعذر تحديث سجل الإخفاء: " + visibilityHistoryError.orEmpty(),
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 10.sp,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp)
                    )
                }
                val activeCompletionUndoStack = if (dailyPlanSessionDhikrIds != null) planSessionCompletionUndoStack else completionUndoStack
                if (activeCompletionUndoStack.isNotEmpty()) {
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.End
                    ) {
                        Box(
                            modifier = Modifier.combinedClickable(
                                role = Role.Button,
                                onClick = { undoLastDhikrCompletion() },
                                onLongClick = { undoAllDhikrCompletions() }
                            ).padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Undo, contentDescription = null, tint = palette.accent)
                                Spacer(Modifier.width(5.dp))
                                Text("تراجع (${activeCompletionUndoStack.size})", color = palette.accent, fontSize = 12.sp)
                            }
                        }
                        Text("ضغطة: خطوة · مطول: الكل", color = palette.muted, fontSize = 9.sp)
                    }
                }
                Surface(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = palette.accent.copy(alpha = if (isDarkAppearance) .12f else .07f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, palette.accent.copy(alpha = .16f)),
                    shadowElevation = 0.dp
                ) {
                    Column(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 9.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = palette.accent, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(7.dp))
                            Text("تقدم وردك", color = palette.text, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.weight(1f))
                            Text(
                                if (collectionItemsForProgress.isEmpty()) "لا توجد أذكار"
                                else "${completedDhikrCount} من ${collectionItemsForProgress.size} مكتمل",
                                color = palette.muted, fontSize = 10.sp, fontWeight = FontWeight.Medium
                            )
                        }
                        Spacer(Modifier.height(7.dp))
                        LinearProgressIndicator(
                            progress = { collectionProgress },
                            modifier = Modifier.fillMaxWidth().height(5.dp).clip(CircleShape),
                            color = palette.accent,
                            trackColor = palette.accent.copy(alpha = .16f)
                        )
                    }
                }
                if (appSettingsLoadError != null) {
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.error.copy(alpha = .08f))
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text("تعذر قراءة إعدادات التطبيق المحفوظة", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            Text("لن نكتب الإعدادات الافتراضية فوق بياناتك. أعد المحاولة لاسترجاع القيم المحفوظة.", color = palette.muted, fontSize = 10.sp, lineHeight = 15.sp)
                        }
                        IconButton(onClick = { reloadAppSettings() }) {
                            Icon(Icons.Default.Refresh, contentDescription = "إعادة قراءة الإعدادات", tint = palette.accent)
                        }
                    }
                }
                if (focusSessionStorageError != null) {
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.error.copy(alpha = .08f))
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text("جلسة التركيز المحفوظة تحتاج إلى مراجعة", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            Text("لم نحذف بيانات الجلسة أو سجلها، وتم إيقاف بدء جلسة جديدة حتى نتمكن من قراءتها بأمان.", color = palette.muted, fontSize = 10.sp, lineHeight = 15.sp)
                        }
                        IconButton(onClick = { reloadFocusSessionStorage() }) {
                            Icon(Icons.Default.Refresh, contentDescription = "إعادة قراءة جلسة التركيز", tint = palette.accent)
                        }
                    }
                }
                if (contentStorageError != null) {
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.error.copy(alpha = .08f))
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text("مشكلة في سلامة ملفات الأذكار", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            Text(
                                "لم نستبدل الملف المتعذر قراءته. قد نعرض نسخة مدمجة مؤقتًا، لكن لن نحفظ فوق البيانات المتضررة. ${contentStorageError.orEmpty()}",
                                color = palette.muted, fontSize = 10.sp, lineHeight = 15.sp
                            )
                        }
                        IconButton(onClick = { contentRevision++ }) {
                            Icon(Icons.Default.Refresh, contentDescription = "إعادة قراءة ملفات الأذكار", tint = palette.accent)
                        }
                    }
                }
                if (hasUnapprovedContent && showUnverifiedContentWarning) {
                    Text(
                        "تنبيه: توجد أذكار ومسودات غير معتمدة دينيًا؛ راجع النصوص والفضائل والتخريجات قبل اعتمادها.",
                        modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp).clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF8A5A16).copy(alpha = .18f)).padding(10.dp),
                        color = palette.text, fontSize = 10.sp, lineHeight = 15.sp
                    )
                }
                if (selectionMode) {
                    Surface(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 7.dp),
                        shape = RoundedCornerShape(16.dp),
                        color = palette.accent.copy(alpha = if (isDarkAppearance) .14f else .07f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, palette.accent.copy(alpha = .20f)),
                        shadowElevation = 0.dp
                    ) {
                        Column(Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                            Row(
                                Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("تم تحديد ${selectedDhikrIds.size} ذكر", color = palette.accent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    TextButton(onClick = { selectedDhikrIds = selectedDhikrIds + visibleAdhkar.map { it.id } }) {
                                        Text("تحديد الكل", fontSize = 11.sp)
                                    }
                                    TextButton(onClick = { selectedDhikrIds = emptySet() }) {
                                        Text("مسح", fontSize = 11.sp)
                                    }
                                }
                            }
                            Row(
                                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedButton(
                                    enabled = selectedDhikrIds.isNotEmpty(),
                                    onClick = { showSettings = true },
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 3.dp)
                                ) {
                                    Icon(Icons.Default.CreateNewFolder, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(5.dp))
                                    Text("حفظ كمجموعة", fontSize = 11.sp)
                                }
                                OutlinedButton(
                                    enabled = selectedDhikrIds.isNotEmpty(),
                                    onClick = { showExportFormats = true },
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 3.dp)
                                ) {
                                    Icon(Icons.Default.FileDownload, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(5.dp))
                                    Text("تصدير", fontSize = 11.sp)
                                }
                                OutlinedButton(
                                    enabled = selectedDhikrIds.isNotEmpty(),
                                    onClick = { showShareFormats = true },
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 3.dp)
                                ) {
                                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(5.dp))
                                    Text("مشاركة", fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
                }
                }
                val renderedAdhkar = if (focusMode) visibleAdhkar.getOrNull(focusIndex)?.let(::listOf).orEmpty() else visibleAdhkar
                val rootCategories = remember(allAdhkar, adhkarCategoryOrder, subgroupOrderRevision) {
                    // A collection remains discoverable even when all its entries are hidden/completed.
                    // Visibility affects the reader contents, never the collection navigation itself.
                    allAdhkar.groupBy { it.categoryId }
                        .map { (id, entries) -> Triple(id, entries.first().categoryLabel, entries.size) }
                        .sortedBy { category -> adhkarCategoryOrder.indexOf(category.first).let { if (it < 0) Int.MAX_VALUE else it } }
                }
                LazyColumn(
                    state = listState,
                    modifier = Modifier.weight(1f)
                        .padding(bottom = if (adhkarChromeVisible) 76.dp else 0.dp)
                        .pointerInput(isCoverMode, focusMode, adhkarBrowseLevel, visibleAdhkar.size, dailyPlanSessionDhikrIds) {
                            awaitEachGesture {
                                val down = awaitFirstDown(requireUnconsumed = false)
                                if (dailyPlanSessionDhikrIds != null) {
                                    // Daily Plan sessions retain their existing tap-to-reveal behavior.
                                    val up = waitForUpOrCancellation()
                                    if (up != null && !down.isConsumed && !up.isConsumed) {
                                        adhkarChromeVisible = !adhkarChromeVisible
                                    }
                                } else {
                                var previousSpan = 0f
                                var accumulatedScale = 1f
                                var transitioned = false
                                do {
                                    val event = awaitPointerEvent()
                                    val pressed = event.changes.filter { it.pressed }
                                    if (pressed.size >= 2) {
                                        val centerX = pressed.sumOf { it.position.x.toDouble() } / pressed.size
                                        val centerY = pressed.sumOf { it.position.y.toDouble() } / pressed.size
                                        val span = pressed.map { change ->
                                            val dx = change.position.x - centerX
                                            val dy = change.position.y - centerY
                                            kotlin.math.sqrt(dx * dx + dy * dy)
                                        }.average().toFloat()
                                        if (previousSpan > 0f && span > 0f) {
                                            accumulatedScale *= span / previousSpan
                                            if (!transitioned && adhkarBrowseLevel == 2 && visibleAdhkar.isNotEmpty()) {
                                                when {
                                                    accumulatedScale >= 1.14f -> {
                                                        transitioned = true
                                                        if (isCoverMode) {
                                                            // Second zoom-out stage: Cover -> Focus.
                                                            isCoverMode = false
                                                            focusMode = true
                                                            adhkarChromeVisible = true
                                                        } else if (!focusMode) {
                                                            // First zoom-out stage: Normal -> Cover.
                                                            isCoverMode = true
                                                            adhkarChromeVisible = false
                                                        }
                                                    }
                                                    accumulatedScale <= 0.88f -> {
                                                        transitioned = true
                                                        if (focusMode) {
                                                            // First zoom-in stage: Focus -> Cover.
                                                            focusMode = false
                                                            isCoverMode = true
                                                            adhkarChromeVisible = false
                                                        } else if (isCoverMode) {
                                                            // Second zoom-in stage: Cover -> Normal.
                                                            isCoverMode = false
                                                            adhkarChromeVisible = true
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                        previousSpan = span
                                        // A two-finger gesture belongs to mode navigation, not list scrolling.
                                        event.changes.forEach { it.consume() }
                                    } else {
                                        previousSpan = 0f
                                    }
                                } while (event.changes.any { it.pressed })
                                }
                            }
                        }
                        .pointerInput(focusMode, focusIndex, visibleAdhkar.size) {
                        if (focusMode) {
                            var drag = 0f
                            detectHorizontalDragGestures(
                                onHorizontalDrag = { _, amount -> drag += amount },
                                onDragEnd = {
                                    if (drag > 52f) focusIndex = (focusIndex - 1).coerceAtLeast(0)
                                    else if (drag < -52f) focusIndex = (focusIndex + 1).coerceAtMost((visibleAdhkar.size - 1).coerceAtLeast(0))
                                    drag = 0f
                                }
                            )
                        }
                    },
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    if (adhkarBrowseLevel == 2 && visibleAdhkar.isEmpty()) {
                        item {
                            Surface(
                                modifier = Modifier.fillMaxWidth().padding(top = 18.dp),
                                shape = RoundedCornerShape(22.dp),
                                color = palette.surface,
                                border = androidx.compose.foundation.BorderStroke(1.dp, palette.accent.copy(alpha = .14f))
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 22.dp, vertical = 28.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(9.dp)
                                ) {
                                    Icon(
                                        if (selectedCollection == "favorites") Icons.Default.FavoriteBorder else Icons.Default.AutoStories,
                                        contentDescription = null,
                                        tint = palette.accent,
                                        modifier = Modifier.size(34.dp)
                                    )
                                    Text(
                                        if (selectedCollection == "favorites") "لم تضف أذكارًا للمفضلة بعد" else "لا توجد أذكار للعرض حاليًا",
                                        color = palette.text, fontSize = 14.sp, fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        if (selectedCollection == "favorites") "استخدم علامة القلب على أي ذكر ليظهر هنا." else "اختر قسمًا آخر من قائمة الأذكار.",
                                        color = palette.muted, fontSize = 11.sp
                                    )

                                }
                            }
                        }
                    }
                    if (adhkarBrowseLevel == 0) {
                        item(key = "adhkar-redesigned-landing") {
val hiddenPlacementIds = hiddenCompletedIds + dismissedCompletedIds
                            val landingCollections = rootCategories.map { (categoryId, categoryLabel, count) ->
                                val subgroups = allAdhkar.filter { it.categoryId == categoryId }
                                    .flatMap { it.subgroupMemberships() }
                                    .groupBy { it.first }
                                    .map { (id, memberships) ->
                                        AdhkarLandingSubgroup(id, memberships.first().second, memberships.size, adhkarGroupIcons[id] ?: "📿", hiddenPlacementIds.intersect(allAdhkar.filter { it.categoryId == categoryId && it.belongsToSubgroup(id) }.map { it.id }.toSet()).size)
                                    }
                                    .let { values ->
                                        val saved = prefs.getString("adhkar_subgroup_order_$categoryId", null)
                                            ?.split("|")?.filter { it.isNotBlank() }.orEmpty()
                                        val rank = saved.withIndex().associate { it.value to it.index }
                                        values.sortedBy { subgroup -> rank[subgroup.id] ?: Int.MAX_VALUE }
                                    }
                                AdhkarLandingCollection(categoryId, categoryLabel, count, adhkarGroupIcons[categoryId] ?: "📿", subgroups, hiddenPlacementIds.intersect(allAdhkar.filter { it.categoryId == categoryId }.map { it.id }.toSet()).size)
                            }
                            AdhkarLandingScreen(
                                collections = landingCollections,
                                userGroups = userDhikrGroupTree?.let { tree ->
                                    ai.bfb.azkar.domain.groups.UserDhikrGroupTreeValidator.ordered(tree.groups).map { group ->
                                        AdhkarLandingUserGroup(
                                            id = group.id,
                                            title = group.name,
                                            count = ai.bfb.azkar.domain.groups.UserDhikrGroupTreeSelection.resolveDhikrIdsInDisplayOrder(tree, setOf(group.id)) { memberId -> allAdhkar.firstOrNull { it.id == memberId }?.canonicalDhikrId ?: memberId }.size,
                                            hiddenCount = hiddenPlacementIds.intersect(placementIdsForCollection("usergroup:" + group.id)).size,
                                        )
                                    }
                                }.orEmpty(),
                                expandedIds = expandedCategoryIds,
                                activeDropTargetId = activeCategoryDropTargetId,
                                surfaceColor = palette.surface,
                                accentColor = palette.accent,
                                textColor = palette.text,
                                mutedColor = palette.muted,
                                favoriteCount = favoriteIds.size,
                                onOpenCollection = { categoryId ->
                                    handleAdhkarCollectionChange(categoryId)
                                    selectedCollection = categoryId
                                    selectedSubgroupId = null
                                    activeAdhkarLaunchRequest = createGlobalAdhkarLaunch(
                                        AdhkarLaunchOrigin.ADHKAR_LANDING,
                                        categoryId,
                                        returnDestination = AdhkarReturnDestination.ADHKAR
                                    )
                                    returnToAdhkarLandingAfterReader = true
                                    returnToHomeDashboardAfterReader = false
                                    adhkarBrowseLevel = 2
                                },
                                onOpenFavorites = {
                                    handleAdhkarCollectionChange("favorites")
                                    selectedCollection = "favorites"
                                    selectedSubgroupId = null
                                    activeAdhkarLaunchRequest = createGlobalAdhkarLaunch(AdhkarLaunchOrigin.ADHKAR_LANDING, "favorites", returnDestination = AdhkarReturnDestination.ADHKAR)
                                    returnToAdhkarLandingAfterReader = true
                                    returnToHomeDashboardAfterReader = false
                                    adhkarBrowseLevel = 2
                                },
                                onOpenUserGroup = { groupId ->
                                    handleAdhkarCollectionChange("usergroup:$groupId")
                                    selectedCollection = "usergroup:$groupId"
                                    selectedSubgroupId = null
                                    activeAdhkarLaunchRequest = createGlobalAdhkarLaunch(AdhkarLaunchOrigin.ADHKAR_LANDING, "usergroup:$groupId", userGroupId = groupId, returnDestination = AdhkarReturnDestination.ADHKAR)
                                    returnToAdhkarLandingAfterReader = true
                                    returnToHomeDashboardAfterReader = false
                                    adhkarBrowseLevel = 2
                                },
                                onToggleExpanded = { categoryId ->
                                    expandedCategoryIds = if (categoryId in expandedCategoryIds) expandedCategoryIds - categoryId else expandedCategoryIds + categoryId
                                },
                                onOpenSubgroup = { categoryId, subgroupId ->
                                    handleAdhkarCollectionChange(categoryId)
                                    selectedCollection = categoryId
                                    selectedSubgroupId = subgroupId
                                    activeAdhkarLaunchRequest = createGlobalAdhkarLaunch(AdhkarLaunchOrigin.ADHKAR_LANDING, categoryId, subgroupId, returnDestination = AdhkarReturnDestination.ADHKAR)
                                    returnToAdhkarLandingAfterReader = true
                                    returnToHomeDashboardAfterReader = false
                                    adhkarBrowseLevel = 2
                                },
                                                                onReorder = { draggedId, targetId ->
                                    when {
                                        draggedId.startsWith("subgroup:") && targetId.startsWith("subgroup:") -> {
                                            val draggedParts = draggedId.removePrefix("subgroup:").split(":", limit = 2)
                                            val targetParts = targetId.removePrefix("subgroup:").split(":", limit = 2)
                                            if (draggedParts.size == 2 && targetParts.size == 2 && draggedParts[0] == targetParts[0]) {
                                                moveSubgroupTo(draggedParts[0], draggedParts[1], targetParts[1])
                                            }
                                        }
                                        draggedId.startsWith("usergroup:") && targetId.startsWith("usergroup:") -> {
                                            val draggedGroupId = draggedId.removePrefix("usergroup:")
                                            val targetGroupId = targetId.removePrefix("usergroup:")
                                            val tree = runCatching { userDhikrGroupRepository.loadTree() }.getOrNull()
                                            val draggedGroup = tree?.groups?.firstOrNull { it.id == draggedGroupId }
                                            val targetGroup = tree?.groups?.firstOrNull { it.id == targetGroupId }
                                            if (tree != null && draggedGroup != null && targetGroup != null) {
                                                val orderedIds = tree.groups.sortedBy { it.position }.map { it.id }
                                                val reordered = ai.bfb.azkar.domain.groups.UnifiedAdhkarReorderPolicy.moveWithinScope(orderedIds, draggedGroupId, targetGroupId)
                                                if (reordered != null) runCatching {
                                                    userDhikrGroupRepository.saveTree(
                                                        ai.bfb.azkar.domain.groups.UserDhikrGroupOperations.reorder(tree, reordered)
                                                    )
                                                }.onSuccess { userGroupTreeRevision++ }
                                            }
                                        }
                                        else -> moveDrawerCategoryTo(draggedId, targetId)
                                    }
                                }
                            )
                        }
                    } else {
                        item(key = "adhkar-redesigned-reader-overview") {
                            val readerIsPlanSession = dailyPlanSessionDhikrIds != null
                            val readerTargetRepetitions = renderedAdhkar.sumOf { item ->
                                (if (readerIsPlanSession) dailyPlanSessionTargetOverrides[item.canonicalDhikrId] ?: effectiveDefaultTarget(item)
                                else targets[item.id] ?: item.initialTarget).coerceAtLeast(1)
                            }
                            val readerCompletedRepetitions = renderedAdhkar.sumOf { item ->
                                (if (readerIsPlanSession) dailyPlanSessionProgress[item.canonicalDhikrId] ?: 0
                                else progress[item.id] ?: 0).coerceAtLeast(0)
                            }
                            val readerCompletedItems = renderedAdhkar.count { item ->
                                val targetValue = if (readerIsPlanSession) dailyPlanSessionTargetOverrides[item.canonicalDhikrId] ?: item.initialTarget
                                    else targets[item.id] ?: item.initialTarget
                                val countValue = if (readerIsPlanSession) dailyPlanSessionProgress[item.canonicalDhikrId] ?: 0
                                    else progress[item.id] ?: 0
                                countValue >= targetValue.coerceAtLeast(1)
                            }
                            AdhkarReaderScreen(
                                itemCount = renderedAdhkar.size,
                                completedItems = readerCompletedItems,
                                completedRepetitions = readerCompletedRepetitions,
                                targetRepetitions = readerTargetRepetitions,
                                accentColor = palette.accent,
                                surfaceColor = palette.surface,
                                textColor = palette.text,
                                mutedColor = palette.muted
                            )
                        }
                        itemsIndexed(renderedAdhkar, key = { _, item -> item.id }) { index, dhikr ->
                        val inPlanSession = dailyPlanSessionDhikrIds != null
                        val sessionProgressId = dhikr.canonicalDhikrId
                        val target = if (inPlanSession) {
                            dailyPlanSessionTargetOverrides[sessionProgressId] ?: effectiveDefaultTarget(dhikr)
                        } else {
                            targets[dhikr.id] ?: dhikr.initialTarget
                        }
                        val count = if (inPlanSession) {
                            dailyPlanSessionProgress[sessionProgressId] ?: 0
                        } else {
                            progress[dhikr.id] ?: 0
                        }
                        val legacyPlacementBaseline = allAdhkar.asSequence()
                            .filter { it.canonicalDhikrId == dhikr.canonicalDhikrId }
                            .sumOf { (progress[it.id] ?: 0).coerceAtLeast(0) }
                        var lifetimeTotal by remember(dhikr.canonicalDhikrId) { mutableIntStateOf(legacyPlacementBaseline) }
                        LaunchedEffect(dhikr.canonicalDhikrId, lifetimeTotalRevision, legacyPlacementBaseline) {
                            val snapshot = withContext(Dispatchers.IO) {
                                dailyCounterAggregateRepository.ensureCanonicalTotalAtLeast(
                                    dhikr.canonicalDhikrId, legacyPlacementBaseline, legacyLifetimeTotalsForMigration
                                )
                            }
                            lifetimeTotal = snapshot.canonicalLifetimeTotal
                            appWideLifetimeTotal = snapshot.appWideLifetimeTotal
                        }
                        Column(
                            Modifier.fillMaxWidth()
                                .then(if (dhikr.id in selectedDhikrIds) Modifier.border(2.dp, palette.accent, RoundedCornerShape(24.dp)) else Modifier)
                                .then(if (selectionMode) Modifier.clickable { selectedDhikrIds = if (dhikr.id in selectedDhikrIds) selectedDhikrIds - dhikr.id else selectedDhikrIds + dhikr.id } else Modifier)
                        ) {
                        AdhkarReadingCard(
                            dhikr = dhikr,
                            sequenceNumber = index + 1,
                            showVerificationColors = showVerificationColors,
                            verificationColorStyle = verificationColorStyle,
                            onEditDhikr = { edited -> personalizationRepository.save(edited); personalizationRevision++ },
                            onDismissCompleted = {
                                if (count >= target) {
                                    if (dailyPlanSessionDhikrIds != null) {
                                        planSessionDismissedIds = planSessionDismissedIds + dhikr.id
                                        scope.launch {
                                            snackbarHostState.showSnackbar(
                                                "تم إخفاء الذكر من الجلسة",
                                                duration = SnackbarDuration.Short
                                            )
                                        }
                                    } else {
                                        persistVisibilityOperation(DhikrVisibilityOperationKind.HIDE, listOf(dhikr.id))
                                        val nextHidden = dismissedCompletedIds + dhikr.id
                                        prefs.edit().putStringSet(dismissedPreferenceKey, nextHidden).apply()
                                        dismissedCompletedIds = nextHidden
                                        scope.launch {
                                            snackbarHostState.showSnackbar(
                                                "تم إخفاء الذكر المكتمل؛ يمكنك استرجاعه من زر استرجاع المخفي بالمجموعة",
                                                duration = SnackbarDuration.Short
                                            )
                                        }
                                    }
                                }
                            },
                            isReorderTarget = activeReorderTargetId == dhikr.id,
                            onReorderTargetChanged = { activeReorderTargetId = it },
                            onReorderDrop = { targetId ->
                                val reordered = latestVisibleAdhkar.toMutableList()
                                val fromIndex = reordered.indexOfFirst { it.id == dhikr.id }
                                val toIndex = reordered.indexOfFirst { it.id == targetId }
                                if (fromIndex >= 0 && toIndex >= 0 && fromIndex != toIndex && sameCurrentUserGroup(dhikr.id, targetId)) {
                                    val nextOrder = ai.bfb.azkar.domain.groups.UnifiedAdhkarReorderPolicy
                                        .moveWithinScope(reordered.map { it.id }, dhikr.id, targetId)
                                    persistCurrentDhikrOrder(nextOrder)
                                }
                            },
                            reorderListState = listState,
                            reorderVisibleIds = renderedAdhkar.map { it.id },
                            target = target,
                            count = count,
                            totalCount = lifetimeTotal,
                            targetOptions = if (dailyPlanSessionDhikrIds != null) emptyList() else dhikr.targetOptions,
                            isFavorite = dhikr.id in favoriteIds,
                            note = notes[dhikr.id].orEmpty(),
                            onMoveToTrash = {
                                val now = System.currentTimeMillis()
                                trashRepository.moveToTrash(dhikr.id, now)
                                trashEntries = trashRepository.loadAll()
                                hiddenDhikrIds = trashRepository.hiddenIds()
                                selectedDhikrIds = selectedDhikrIds - dhikr.id
                                scope.launch {
                                    val result = snackbarHostState.showSnackbar(
                                        message = "تم نقل الذكر إلى سلة المحذوفات لمدة 30 يومًا",
                                        actionLabel = "تراجع",
                                        withDismissAction = true,
                                        duration = SnackbarDuration.Long
                                    )
                                    if (result == SnackbarResult.ActionPerformed) {
                                        trashRepository.restore(dhikr.id)
                                        trashEntries = trashRepository.loadAll()
                                        hiddenDhikrIds = trashRepository.hiddenIds()
                                    }
                                }
                            },
                            onSaveNote = { note ->
                                notesRepository.save(dhikr.id, note)
                                notes = notesRepository.loadAll()
                            },
                            onToggleFavorite = {
                                val nextFavorite = dhikr.id !in favoriteIds
                                favoritesRepository.setFavorite(dhikr.id, nextFavorite)
                                favoriteIds = if (nextFavorite) favoriteIds + dhikr.id else favoriteIds - dhikr.id
                            },
                            onLongPressSelect = {
                                selectionMode = true
                                selectedDhikrIds = selectedDhikrIds + dhikr.id
                            },
                            fontScale = fontScale,
                            fontFamilyChoice = appSettings.accessibility.adhkarFontFamily,
                            letterSpacing = appSettings.accessibility.adhkarLetterSpacing,
                            focusMode = focusMode,
                            lineSpacing = appSettings.accessibility.lineSpacing,
                            cardCornerRadius = appSettings.accessibility.cardCornerRadius,
                            reduceMotion = appSettings.accessibility.reduceMotion,
                            palette = palette,
                            onIncrement = {
                                if (appSettings.accessibility.hapticsEnabled) view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                                if (appSettings.accessibility.soundEnabled) view.playSoundEffect(SoundEffectConstants.CLICK)
                                val inPlanSession = dailyPlanSessionDhikrIds != null
                                val progressId = if (inPlanSession) dhikr.canonicalDhikrId else dhikr.id
                                val counterEventId = UUID.randomUUID().toString()
                                val proposed = if (inPlanSession) (count + 1).coerceAtMost(target.coerceAtLeast(1)) else
                                    CounterProgress(count.coerceAtLeast(0), target.coerceAtLeast(1)).increment().completed
                                val next = if (inPlanSession) {
                                    if (saveDailyPlanSessionCount(progressId, proposed, eventId = counterEventId)) proposed else count
                                } else if (proposed > count) {
                                    saveGlobalPlacementCount(dhikr.id, proposed, counterEventId).also {
                                        progress = progress + (dhikr.id to it)
                                        refreshLinkedWidgets()
                                    }
                                } else proposed
                                recordCounterEvent(dhikr.id, dhikr.canonicalDhikrId, if (next > count) 1 else 0, next, target, counterEventId)
                                val completedPlanSession = inPlanSession && next > count &&
                                    isDailyPlanDhikrSessionComplete(progressId, next) &&
                                    completeDailyPlanDhikrSession()
                                if (completedPlanSession) {
                                    scope.launch {
                                        snackbarHostState.showSnackbar(
                                            "اكتملت الجلسة؛ صُفّر عرض العدادات وحُفظ إجمالي التكرارات.",
                                            duration = SnackbarDuration.Short
                                        )
                                    }
                                }
                                if (!completedPlanSession && next > count && next >= target) {
                                    val undoEntry = DhikrCompletionUndo(
                                        dhikrId = progressId,
                                        previousCount = count.coerceAtLeast(0),
                                        target = target.coerceAtLeast(1),
                                        eventId = counterEventId
                                    )
                                    if (dailyPlanSessionDhikrIds != null) {
                                        planSessionCompletionUndoStack = pushDhikrCompletionUndo(planSessionCompletionUndoStack, undoEntry)
                                    } else {
                                        completionUndoStack = pushDhikrCompletionUndo(completionUndoStack, undoEntry)
                                    }
                                    when (appSettings.completionBehavior) {
                                        CompletionBehavior.KEEP_VISIBLE -> Unit
                                        CompletionBehavior.HIDE_ON_SWIPE -> Unit
                                        CompletionBehavior.HIDE_WITH_UNDO -> {
                                            if (dailyPlanSessionDhikrIds != null) {
                                                planSessionHiddenIds = planSessionHiddenIds + dhikr.id
                                            } else {
                                                val visibilityOperationId = persistVisibilityOperation(
                                                    DhikrVisibilityOperationKind.HIDE,
                                                    listOf(dhikr.id)
                                                )
                                                if (visibilityOperationId != null) {
                                                    completionVisibilityOperationIds = completionVisibilityOperationIds + (dhikr.id to visibilityOperationId)
                                                }
                                                val hidden = prefs.getStringSet(hiddenPreferenceKey, emptySet())
                                                    .orEmpty().toMutableSet().apply { add(dhikr.id) }
                                                prefs.edit().putStringSet(hiddenPreferenceKey, hidden).apply()
                                                hiddenCompletedIds = hidden
                                            }
                                            // Undo is centralized in the persistent group-level button.
                                            // Do not interrupt every completion with an undo snackbar.
                                        }
                                        CompletionBehavior.ADVANCE_WITH_UNDO -> {
                                            val currentIndex = visibleAdhkar.indexOfFirst { it.id == dhikr.id }
                                            scope.launch {
                                                if (currentIndex >= 0 && currentIndex + 1 < visibleAdhkar.size) {
                                                    listState.animateScrollToItem(currentIndex + 1)
                                                }
                                            }
                                        }
                                    }
                                }
                            },
                            onDecrement = {
                                if (appSettings.accessibility.hapticsEnabled) view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                                if (appSettings.accessibility.soundEnabled) view.playSoundEffect(SoundEffectConstants.CLICK)
                                val inPlanSession = dailyPlanSessionDhikrIds != null
                                val progressId = if (inPlanSession) dhikr.canonicalDhikrId else dhikr.id
                                val counterEventId = UUID.randomUUID().toString()
                                val proposed = if (inPlanSession) (count - 1).coerceAtLeast(0) else
                                    CounterProgress(count.coerceAtLeast(0), target.coerceAtLeast(1)).decrement().completed
                                val next = if (inPlanSession) {
                                    if (saveDailyPlanSessionCount(progressId, proposed, eventId = counterEventId)) proposed else count
                                } else if (proposed < count) {
                                    saveGlobalPlacementCount(dhikr.id, proposed, counterEventId).also {
                                        progress = progress + (dhikr.id to it)
                                        refreshLinkedWidgets()
                                    }
                                } else proposed
                                recordCounterEvent(dhikr.id, dhikr.canonicalDhikrId, if (next < count) -1 else 0, next, target, counterEventId)
                            },
                            onResetCounter = {
                                if (count > 0) {
                                    val inPlanSession = dailyPlanSessionDhikrIds != null
                                    val progressId = if (inPlanSession) dhikr.canonicalDhikrId else dhikr.id
                                    val resetSaved = !inPlanSession || saveDailyPlanSessionCount(progressId, 0, adjustTotal = false)
                                    if (resetSaved) {
                                        if (!inPlanSession) {
                                            progress = progress + (dhikr.id to saveGlobalPlacementCount(dhikr.id, 0))
                                            refreshLinkedWidgets()
                                        }
                                        // Reset clears the active counter only; lifetime repetitions remain unchanged.
                                    }
                                    if (resetSaved && dailyPlanSessionDhikrIds != null) {
                                        planSessionHiddenIds = planSessionHiddenIds - dhikr.id
                                        planSessionDismissedIds = planSessionDismissedIds - dhikr.id
                                    } else if (resetSaved) {
                                        val restoredAutoHidden = hiddenCompletedIds - dhikr.id
                                        prefs.edit().putStringSet(hiddenPreferenceKey, restoredAutoHidden).apply()
                                        hiddenCompletedIds = restoredAutoHidden
                                        val restoredSwiped = dismissedCompletedIds - dhikr.id
                                        prefs.edit().putStringSet(dismissedPreferenceKey, restoredSwiped).apply()
                                        dismissedCompletedIds = restoredSwiped
                                    }
                                }
                            },
                            onSetTarget = { newTarget ->
                                val updated = CounterProgress(count.coerceAtLeast(0), target.coerceAtLeast(1))
                                    .changeTarget(newTarget.coerceAtLeast(1))
                                val safeTarget = updated.target
                                val saved = prefs.edit()
                                    .putInt("target_${dhikr.id}", safeTarget)
                                    .putBoolean("custom_${dhikr.id}", true)
                                    .commit()
                                if (saved) {
                                    targets = targets + (dhikr.id to safeTarget)
                                    // Target edits preserve the active counter without mutating the other counter scope.
                                    if (dailyPlanSessionDhikrIds == null) {
                                        progress = progress + (dhikr.id to saveGlobalPlacementCount(dhikr.id, count))
                                        refreshLinkedWidgets()
                                    }
                                    customTargets = customTargets + (dhikr.id to true)
                                } else {
                                    android.widget.Toast.makeText(context, "تعذر حفظ العدد المستهدف", android.widget.Toast.LENGTH_LONG).show()
                                }
                            },
                            onCompleteTarget = when {
                                inPlanSession -> {
                                    {
                                        val progressId = dhikr.canonicalDhikrId
                                        val previousCount = count.coerceAtLeast(0)
                                        val requestedTarget = target.coerceAtLeast(1)
                                        val completionEventId = UUID.randomUUID().toString()
                                        if (requestedTarget > previousCount &&
                                            saveDailyPlanSessionCount(progressId, requestedTarget, eventId = completionEventId)
                                        ) {
                                            recordCounterEvent(
                                                dhikr.id,
                                                dhikr.canonicalDhikrId,
                                                requestedTarget - previousCount,
                                                requestedTarget,
                                                target,
                                                completionEventId
                                            )
                                            val completedPlanSession = isDailyPlanDhikrSessionComplete(
                                                progressId,
                                                requestedTarget
                                            ) && completeDailyPlanDhikrSession()
                                            if (completedPlanSession) {
                                                scope.launch {
                                                    snackbarHostState.showSnackbar(
                                                        "اكتملت الجلسة؛ صُفّر عرض العدادات وحُفظ إجمالي التكرارات.",
                                                        duration = SnackbarDuration.Short
                                                    )
                                                }
                                            } else {
                                                val undoEntry = DhikrCompletionUndo(
                                                    dhikrId = progressId,
                                                    previousCount = previousCount,
                                                    target = requestedTarget,
                                                    eventId = completionEventId
                                                )
                                                planSessionCompletionUndoStack = pushDhikrCompletionUndo(
                                                    planSessionCompletionUndoStack,
                                                    undoEntry
                                                )
                                                when (appSettings.completionBehavior) {
                                                    CompletionBehavior.KEEP_VISIBLE,
                                                    CompletionBehavior.HIDE_ON_SWIPE -> Unit
                                                    CompletionBehavior.HIDE_WITH_UNDO -> {
                                                        planSessionHiddenIds = planSessionHiddenIds + dhikr.id
                                                    }
                                                    CompletionBehavior.ADVANCE_WITH_UNDO -> {
                                                        val currentIndex = visibleAdhkar.indexOfFirst { it.id == dhikr.id }
                                                        scope.launch {
                                                            if (currentIndex >= 0 && currentIndex + 1 < visibleAdhkar.size) {
                                                                listState.animateScrollToItem(currentIndex + 1)
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                                target >= 100 && count < target -> {
                                    {
                                        val previousCount = count.coerceAtLeast(0)
                                        val requestedTarget = target.coerceAtLeast(1)
                                        val completionEventId = UUID.randomUUID().toString()
                                        if (requestedTarget > previousCount) {
                                            val next = saveGlobalPlacementCount(
                                                dhikr.id,
                                                requestedTarget,
                                                completionEventId
                                            )
                                            if (next > previousCount) {
                                                progress = progress + (dhikr.id to next)
                                                refreshLinkedWidgets()
                                                recordCounterEvent(
                                                    dhikr.id,
                                                    dhikr.canonicalDhikrId,
                                                    next - previousCount,
                                                    next,
                                                    target,
                                                    completionEventId
                                                )
                                                val undoEntry = DhikrCompletionUndo(
                                                    dhikrId = dhikr.id,
                                                    previousCount = previousCount,
                                                    target = requestedTarget,
                                                    eventId = completionEventId
                                                )
                                                completionUndoStack = pushDhikrCompletionUndo(
                                                    completionUndoStack,
                                                    undoEntry
                                                )
                                                when (appSettings.completionBehavior) {
                                                    CompletionBehavior.KEEP_VISIBLE,
                                                    CompletionBehavior.HIDE_ON_SWIPE -> Unit
                                                    CompletionBehavior.HIDE_WITH_UNDO -> {
                                                        val visibilityOperationId = persistVisibilityOperation(
                                                            DhikrVisibilityOperationKind.HIDE,
                                                            listOf(dhikr.id)
                                                        )
                                                        if (visibilityOperationId != null) {
                                                            completionVisibilityOperationIds =
                                                                completionVisibilityOperationIds + (dhikr.id to visibilityOperationId)
                                                        }
                                                        val hidden = prefs.getStringSet(hiddenPreferenceKey, emptySet())
                                                            .orEmpty().toMutableSet().apply { add(dhikr.id) }
                                                        prefs.edit().putStringSet(hiddenPreferenceKey, hidden).apply()
                                                        hiddenCompletedIds = hidden
                                                    }
                                                    CompletionBehavior.ADVANCE_WITH_UNDO -> {
                                                        val currentIndex = visibleAdhkar.indexOfFirst { it.id == dhikr.id }
                                                        scope.launch {
                                                            if (currentIndex >= 0 && currentIndex + 1 < visibleAdhkar.size) {
                                                                listState.animateScrollToItem(currentIndex + 1)
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                                else -> null
                            },
                            showManagementActions = dailyPlanSessionDhikrIds == null,
                            showReorderHandle = dailyPlanSessionDhikrIds == null || activeAdhkarLaunchRequest?.groupId != null,
                            dailyPlanPresentation = inPlanSession,
                            cardDesign = appSettings.accessibility.adhkarCardDesign
                        )
                        }
                    }
                    }
                }
                if (focusMode && adhkarChromeVisible && visibleAdhkar.isNotEmpty()) {
                    Row(
                        Modifier.fillMaxWidth().padding(vertical = 5.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("${focusIndex + 1} / ${visibleAdhkar.size}", color = palette.muted, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.width(12.dp))
                        val firstDot = (focusIndex - 3).coerceAtLeast(0)
                        val lastDot = (focusIndex + 3).coerceAtMost(visibleAdhkar.lastIndex)
                        (firstDot..lastDot).forEach { index ->
                            Box(
                                Modifier.padding(horizontal = 3.dp).size(if (index == focusIndex) 9.dp else 6.dp)
                                    .clip(CircleShape).background(if (index == focusIndex) palette.accent else palette.muted.copy(alpha = .45f))
                            )
                        }
                    }
                }
                }
            }
            if (showHomeDashboard) {
                // Home is a presentation of the global theme, not a second theme system.
                // Reuse the already resolved app palette; Home must never resolve a parallel theme source.
                val homePalette = palette
                AzkarAppearanceProvider(
                    fontScale = if (appSettings.homeAppearance.followGlobalTypography) appSettings.accessibility.fontScale else appSettings.homeAppearance.fontScale,
                    fontFamilyChoice = if (appSettings.homeAppearance.followGlobalTypography) appSettings.accessibility.fontFamily else appSettings.homeAppearance.fontFamily
                ) {
                    HomeDashboardScreen(
                    homeBackgroundImageUri = appSettings.homeAppearance.selectedBackgroundImageUri,
                    homeBackgroundFit = appSettings.homeAppearance.backgroundFit,
                    homeBackgroundPositionX = appSettings.homeAppearance.backgroundPositionX,
                    homeBackgroundPositionY = appSettings.homeAppearance.backgroundPositionY,
                    homeOverlayHex = "#080909",
                    homeOverlayOpacity = appSettings.homeAppearance.overlayOpacity,
                    homeThemeMode = HomeThemeMode.FOLLOW_GLOBAL,
                    homeTextHex = "",
                    homeMutedHex = "",
                    homeFontWeight = appSettings.homeAppearance.fontWeight,
                    homeLineHeightMultiplier = appSettings.homeAppearance.lineHeightMultiplier,
                    homeLetterSpacingEm = appSettings.homeAppearance.letterSpacingEm,
                    homeCardOverrides = appSettings.homeAppearance.cardOverrides,
                    timeFormatPreference = appSettings.timeFormatPreference,
                    background = homePalette.background,
                    surface = homePalette.surface.copy(alpha = when (appSettings.homeAppearance.cardStyle) {
                        HomeCardStyle.GLASS -> appSettings.homeAppearance.cardOpacity
                        HomeCardStyle.OUTLINED -> 0.18f
                        HomeCardStyle.SOLID, HomeCardStyle.ELEVATED -> 1f
                    }),
                    accent = homePalette.accent,
                    secondary = homePalette.secondary,
                    tertiary = homePalette.tertiary,
                    text = homePalette.text,
                    muted = homePalette.muted,
                    glassIconScale = appSettings.homeAppearance.iconScale,
                    homeCardCornerRadius = appSettings.homeAppearance.cardCornerRadius,
                    homeCardPadding = appSettings.homeAppearance.cardPaddingDp,
                    homeSectionSpacing = appSettings.homeAppearance.sectionSpacingDp,
                    homeDensity = appSettings.homeAppearance.density,
                    homeCardStyle = appSettings.homeAppearance.cardStyle,
                    homeCardOpacity = appSettings.homeAppearance.cardOpacity,
                    homeIconFamily = appSettings.homeAppearance.iconFamily,
                    isDarkAppearance = isDarkAppearance,
                    iconStyle = appSettings.iconStyle,
                    counterEvents = counterEvents,
                    operationalDayMode = operationalDayMode,
                    allTimeAdhkarTotal = appWideLifetimeTotal,
                    todayAdhkarTotal = operationalDayTotal,
                    operationalDayHistory = operationalDayHistory,
                    counterProgress = progress,
                    counterTargets = targets,
                    allAdhkar = allAdhkar,
                    morningProgress = allAdhkar.filter { it.belongsToCollection("morning") }.let { items -> if (items.isEmpty()) 0f else items.count { (progress[it.id] ?: 0) >= (targets[it.id] ?: it.initialTarget) }.toFloat() / items.size },
                    eveningProgress = allAdhkar.filter { it.belongsToCollection("evening") }.let { items -> if (items.isEmpty()) 0f else items.count { (progress[it.id] ?: 0) >= (targets[it.id] ?: it.initialTarget) }.toFloat() / items.size },
                    onOpenMorning = {
                        restoreHiddenAdhkarWhenReturningHome(); handleAdhkarCollectionChange("morning")
                        showHomeDashboard = false; selectedCollection = "morning"; selectedSubgroupId = null
                        activeAdhkarLaunchRequest = createGlobalAdhkarLaunch(AdhkarLaunchOrigin.HOME_SHORTCUT, "morning", returnDestination = AdhkarReturnDestination.HOME)
                        returnToHomeDashboardAfterReader = true; returnToAdhkarLandingAfterReader = false
                        adhkarBrowseLevel = 2
                    },
                    onOpenEvening = {
                        restoreHiddenAdhkarWhenReturningHome(); handleAdhkarCollectionChange("evening")
                        showHomeDashboard = false; selectedCollection = "evening"; selectedSubgroupId = null
                        activeAdhkarLaunchRequest = createGlobalAdhkarLaunch(AdhkarLaunchOrigin.HOME_SHORTCUT, "evening", returnDestination = AdhkarReturnDestination.HOME)
                        returnToHomeDashboardAfterReader = true; returnToAdhkarLandingAfterReader = false
                        adhkarBrowseLevel = 2
                    },
                    onOpenAfterPrayer = {
                        restoreHiddenAdhkarWhenReturningHome(); handleAdhkarCollectionChange("after_prayer")
                        showHomeDashboard = false; selectedCollection = "after_prayer"; selectedSubgroupId = null
                        activeAdhkarLaunchRequest = createGlobalAdhkarLaunch(AdhkarLaunchOrigin.HOME_SHORTCUT, "after_prayer", returnDestination = AdhkarReturnDestination.HOME)
                        returnToHomeDashboardAfterReader = true; returnToAdhkarLandingAfterReader = false
                        adhkarBrowseLevel = 2
                    },
                    onOpenFavorites = {
                        restoreHiddenAdhkarWhenReturningHome(); handleAdhkarCollectionChange("favorites")
                        showHomeDashboard = false; selectedCollection = "favorites"; selectedSubgroupId = null
                        activeAdhkarLaunchRequest = createGlobalAdhkarLaunch(AdhkarLaunchOrigin.HOME_SHORTCUT, "favorites", returnDestination = AdhkarReturnDestination.HOME)
                        returnToHomeDashboardAfterReader = true; returnToAdhkarLandingAfterReader = false
                        adhkarBrowseLevel = 2
                    },
                    onOpenQuran = {
                        // Always leave competing destinations before mounting the reader.
                        showHomeDashboard = false
                        showPrayerDashboard = false
                        showContentManagement = false
                        showWidgetStudio = false
                        openQuranReaderDestination()
                    },
                    onOpenPrayer = { returnToDailyPlanAfterPrayerDashboard = false; showHomeDashboard = false; showPrayerDashboard = true },
                    onOpenWidgets = { returnToPrayerAfterWidgetStudio = false; showHomeDashboard = false; showWidgetStudio = true },
                    onOpenNotifications = { settingsInitialSection = "prayer"; showSettings = true },
                    onOpenSettings = { settingsInitialSection = "general"; showSettings = true },
                    onOpenDailyPlan = { showDailyPlanV2 = true; showHomeDashboard = false },
                    )
                }
            }
            if (showAzkarManagementCenter || showDailyEncyclopediaManager || showHijriOccasions || showIjtihadiCountRules || showContentManagement) {
                // Management routes are full-screen destinations. Keep the previous Adhkar
                // reader mounted for navigation state, but never let it show through.
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
                ) {
            if (showAzkarManagementCenter) {
                AzkarAppearanceProvider(
                    fontScale = appSettings.accessibility.fontScale,
                    fontFamilyChoice = appSettings.accessibility.fontFamily
                ) {
                    AzkarManagementCenterScreen(
                        activeContent = contentPackages.firstOrNull(),
                        onBack = { showAzkarManagementCenter = false; showHomeDashboard = true },
                        onOpenDailyManager = { showAzkarManagementCenter = false; showDailyEncyclopediaManager = true },
                        onOpenEncyclopedia = { showAzkarManagementCenter = false; showContentManagement = true },
                        onOpenOccasions = { showAzkarManagementCenter = false; showHijriOccasions = true },
                        onOpenCountRules = { showAzkarManagementCenter = false; showIjtihadiCountRules = true },
                        onOpenSettings = { showAzkarManagementCenter = false; returnToManagementCenterAfterSettings = true; settingsInitialSection = "groups"; showSettings = true }
                    )
                }
            }
            if (showDailyEncyclopediaManager) {
                AzkarAppearanceProvider(
                    fontScale = appSettings.accessibility.fontScale,
                    fontFamilyChoice = appSettings.accessibility.fontFamily
                ) {
                    DailyEncyclopediaManagerScreen(
                        adhkar = allAdhkar,
                        onBack = { showDailyEncyclopediaManager = false; showAzkarManagementCenter = true },
                        onSavePersonalEdit = { updated ->
                            runCatching { personalizationRepository.save(updated) }
                                .onSuccess { personalizationRevision++ }
                                .onFailure { failure -> android.widget.Toast.makeText(context, failure.message ?: "تعذر حفظ التعديل الشخصي.", android.widget.Toast.LENGTH_LONG).show() }
                        }
                    )
                }
            }
            if (showHijriOccasions) {
                AzkarAppearanceProvider(
                    fontScale = appSettings.accessibility.fontScale,
                    fontFamilyChoice = appSettings.accessibility.fontFamily
                ) {
                    HijriOccasionsScreen(
                        adhkar = allAdhkar,
                        offsetDays = hijriDateOffsetDays,
                        preferenceError = hijriCalendarPreferenceError,
                        onOffsetDaysChange = { value ->
                            hijriDateOffsetDays = value.coerceIn(-2, 2)
                            runCatching { islamicCalendarPreferencesStore.saveOffsetDays(hijriDateOffsetDays) }
                                .onSuccess {
                                    prefs.edit().remove("hijri_date_offset_days").apply()
                                    hijriCalendarPreferenceError = null
                                }
                                .onFailure { failure ->
                                    hijriCalendarPreferenceError = failure.message ?: "تعذر حفظ تصحيح التقويم الهجري."
                                }
                        },
                        onBack = { showHijriOccasions = false; showAzkarManagementCenter = true }
                    )
                }
            }
            if (showIjtihadiCountRules) {
                AzkarAppearanceProvider(
                    fontScale = appSettings.accessibility.fontScale,
                    fontFamilyChoice = appSettings.accessibility.fontFamily
                ) {
                    IjtihadiCountRulesScreen(
                        adhkar = allAdhkar,
                        userGroups = userDhikrGroupTree?.let { tree ->
                            ai.bfb.azkar.domain.groups.UserDhikrGroupTreeValidator.ordered(tree.groups)
                        }.orEmpty(),
                        useIjtihadiCounts = appSettings.useIjtihadiCounts,
                        groupTargets = ijtihadiGroupTargets,
                        placementOverrides = ijtihadiPlacementOverrides,
                        storageError = ijtihadiRuleStorageError,
                        onSetUseIjtihadiCounts = { enabled ->
                            appSettings = appSettings.copy(useIjtihadiCounts = enabled)
                            persistAppSettings(appSettings)
                            allAdhkar.filter { customTargets[it.id] != true }.forEach { item ->
                                targets = targets + (item.id to if (enabled) ijtihadiDefaultTarget(item) else normalDefaultTarget(item))
                            }
                        },
                        onSetGroupCount = { groupKey, value ->
                            runCatching {
                                val updated = ijtihadiGroupTargets.toMutableMap()
                                val editor = prefs.edit()
                                if (value == null) {
                                    updated.remove(groupKey)
                                    editor.remove("ijtihadi_group_target_$groupKey")
                                } else {
                                    updated[groupKey] = value
                                    editor.putInt("ijtihadi_group_target_$groupKey", value)
                                }
                                check(editor.commit()) { "تعذر حفظ العدد الاجتهادي للمجموعة." }
                                check(if (value == null) !prefs.contains("ijtihadi_group_target_$groupKey")
                                    else prefs.getInt("ijtihadi_group_target_$groupKey", -1) == value) {
                                    "لم يتطابق العدد المحفوظ مع القيمة المطلوبة."
                                }
                                ijtihadiGroupTargets = updated
                                if (appSettings.useIjtihadiCounts) {
                                    allAdhkar.filter { item ->
                                        customTargets[item.id] != true && when {
                                            groupKey.startsWith("subgroup:") -> item.belongsToSubgroup(groupKey.removePrefix("subgroup:"))
                                            else -> item.categoryId == groupKey.removePrefix("section:") &&
                                                (item.subgroupIds.isEmpty() || item.subgroupIds.all { updated["subgroup:$it"] == null })
                                        }
                                    }.forEach { item -> targets = targets + (item.id to ijtihadiDefaultTarget(item)) }
                                }
                            }.fold({ null }, { it.message ?: "تعذر حفظ العدد الاجتهادي للمجموعة." })
                        },
                        onSetPlacementOverride = { placementId, value ->
                            runCatching {
                                ijtihadiCountRulesRepository.savePlacementOverride(placementId, value)
                                ijtihadiPlacementOverrides = ijtihadiCountRulesRepository.loadPlacementOverrides()
                                ijtihadiRuleStorageError = null
                                allAdhkar.firstOrNull { it.id == placementId }?.let { item ->
                                    if (customTargets[item.id] != true) targets = targets + (item.id to effectiveDefaultTarget(item))
                                }
                            }.fold({ null }, { it.message ?: "تعذر حفظ تخصيص العدد لهذا الموضع." })
                        },
                        onSaveRules = { rules ->
                            runCatching {
                                ijtihadiCountRulesRepository.saveRules(rules)
                                ijtihadiCountRules = ijtihadiCountRulesRepository.loadRules()
                                ijtihadiRuleStorageError = null
                                allAdhkar.filter { customTargets[it.id] != true }.forEach { item ->
                                    targets = targets + (item.id to effectiveDefaultTarget(item))
                                }
                            }.fold({ null }, { it.message ?: "تعذر حفظ القواعد الشرطية." })
                        },
                        onRulesChanged = {
                            runCatching { ijtihadiCountRulesRepository.loadRules() to ijtihadiCountRulesRepository.loadPlacementOverrides() }
                                .onSuccess { (rules, overrides) ->
                                    ijtihadiCountRules = rules
                                    ijtihadiPlacementOverrides = overrides
                                    ijtihadiRuleStorageError = null
                                }
                                .onFailure { ijtihadiRuleStorageError = it.message ?: "تعذر قراءة إعدادات الأعداد." }
                            allAdhkar.filter { customTargets[it.id] != true }.forEach { item ->
                                targets = targets + (item.id to effectiveDefaultTarget(item))
                            }
                        },
                        onBack = { showIjtihadiCountRules = false; showAzkarManagementCenter = true }
                    )
                }
            }
            if (showContentManagement) {
                AzkarAppearanceProvider(
                    fontScale = appSettings.accessibility.fontScale,
                    fontFamilyChoice = appSettings.accessibility.fontFamily
                ) {
                    ContentManagementScreen(
                        palette = palette,
                        activeTargets = targets,
                        onBack = {
                            showContentManagement = false
                            if (returnToSettingsAfterContentManagement) {
                                returnToSettingsAfterContentManagement = false
                                showSettings = true
                            } else {
                                showAzkarManagementCenter = true
                            }
                        },
                        onContentChanged = { contentRevision++ }
                    )
                }
            }
                }
            }
            if (showGroupSelection) {
                val sectionGroups = allAdhkar.map { it.categoryId to it.categoryLabel }.distinctBy { it.first }
                val subgroupGroups = allAdhkar.flatMap { item -> item.subgroupMemberships().map { (id, label) -> "subgroup:$id" to ("↳ $label") } }.distinctBy { it.first }
                val availableGroups = sectionGroups + subgroupGroups + ("favorites" to "المفضلة")
                val userGroupTreeResult = remember(context) { runCatching {
                    ai.bfb.azkar.data.groups.SharedPreferencesUserDhikrGroupRepository(context.applicationContext).loadTree()
                } }
                val userGroupTree = userGroupTreeResult.getOrNull()
                AlertDialog(
                    onDismissRequest = { showGroupSelection = false },
                    title = { Text("اختيار عدة مجموعات") },
                    text = {
                        Column(Modifier.heightIn(max = 440.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            availableGroups.forEach { (id, label) ->
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Checkbox(checked = id in selectedGroupsForBatch, onCheckedChange = { checked ->
                                        selectedGroupsForBatch = if (checked) selectedGroupsForBatch + id else selectedGroupsForBatch - id
                                    })
                                    Text(label)
                                }
                            }
                            HorizontalDivider()
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("مجموعاتي", modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold)
                                TextButton(onClick = { showGroupSelection = false; settingsInitialSection = "groups"; showSettings = true }) { Text("إدارة المجموعات") }
                            }
                            if (userGroupTreeResult.isFailure) {
                                Text("تعذر قراءة مجموعاتي. لم يتم تعديل بياناتها.", color = MaterialTheme.colorScheme.error, fontSize = 11.sp)
                            } else if (userGroupTree?.groups.isNullOrEmpty()) {
                                Text("لا توجد مجموعات بعد.", color = palette.muted, fontSize = 11.sp)
                            } else {
                                userGroupTree!!.groups.sortedBy { it.position }.forEach { group ->
                                    val groupKey = "usergroup:${group.id}"
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Checkbox(checked = groupKey in selectedGroupsForBatch, onCheckedChange = { checked ->
                                            selectedGroupsForBatch = if (checked) selectedGroupsForBatch + groupKey else selectedGroupsForBatch - groupKey
                                        })
                                        Text(group.name, modifier = Modifier.weight(1f), color = palette.text)
                                        Text("${group.dhikrIds.size}", color = palette.muted, fontSize = 10.sp)
                                    }
                                }
                            }
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = {
                            val selectedUserGroupIds = selectedGroupsForBatch.filter { it.startsWith("usergroup:") }.map { it.removePrefix("usergroup:") }.toSet()
                            val selectedCustomDhikrIds = userGroupTree?.let {
                                ai.bfb.azkar.domain.groups.UserDhikrGroupTreeSelection.resolveDhikrIds(it, selectedUserGroupIds)
                            }.orEmpty()
                            val ids = allAdhkar.filter { item -> item.id in selectedCustomDhikrIds || selectedGroupsForBatch.any { group ->
                                when {
                                    group == "favorites" -> item.id in favoriteIds
                                    group.startsWith("usergroup:") -> false
                                    group.startsWith("subgroup:") -> item.belongsToSubgroup(group.removePrefix("subgroup:"))
                                    else -> item.categoryId == group
                                }
                            } }.map { it.id }.toSet()
                            selectedDhikrIds = selectedDhikrIds + ids
                            showGroupSelection = false
                        }) { Text("إضافة المحدد") }
                    },
                    dismissButton = { TextButton(onClick = { showGroupSelection = false }) { Text("إلغاء") } }
                )
            }
            if (showShareFormats) {
                AlertDialog(
                    onDismissRequest = { showShareFormats = false },
                    title = { Text("اختيار صيغة المشاركة") },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            DhikrExportFormat.values().forEach { format ->
                                OutlinedButton(onClick = {
                                    val records = allAdhkar.filter { it.id in selectedDhikrIds }.map { item ->
                                        DhikrExportRecord(
                                            item.id, item.subgroupLabel?.let { collectionLabel(item.categoryId) + " / " + it } ?: collectionLabel(item.categoryId), item.title, item.text,
                                            item.source, item.virtue, targets[item.id] ?: item.initialTarget,
                                            if (includePersonalNotesInExport && format != DhikrExportFormat.JSON) notes[item.id].orEmpty() else ""
                                        )
                                    }
                                    val shareText = DhikrExporter.export(records, format)
                                    showShareFormats = false
                                    runCatching {
                                        val send = Intent(Intent.ACTION_SEND).apply {
                                            type = format.mimeType
                                            putExtra(Intent.EXTRA_SUBJECT, "أذكاري")
                                            putExtra(Intent.EXTRA_TEXT, shareText)
                                        }
                                        context.startActivity(Intent.createChooser(send, "مشاركة الأذكار المحددة"))
                                        exportStatus = "تم فتح خيارات المشاركة بصيغة ${format.labelAr}."
                                    }.onFailure { exportStatus = it.message ?: "تعذرت المشاركة." }
                                }, modifier = Modifier.fillMaxWidth()) {
                                    Text(format.labelAr + " (." + format.extension + ")")
                                }
                            }
                        }
                    },
                    confirmButton = { TextButton(onClick = { showShareFormats = false }) { Text("إغلاق") } }
                )
            }
            if (showExportFormats) {
                AlertDialog(
                    onDismissRequest = { showExportFormats = false },
                    title = { Text("تصدير الأذكار المحددة") },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            DhikrExportFormat.values().forEach { format ->
                                OutlinedButton(onClick = {
                                    val records = allAdhkar.filter { it.id in selectedDhikrIds }.map { item ->
                                        DhikrExportRecord(item.id, collectionLabel(item.categoryId), item.title, item.text, item.source, item.virtue, targets[item.id] ?: item.initialTarget, if (includePersonalNotesInExport) notes[item.id].orEmpty() else "")
                                    }
                                    pendingExportText = DhikrExporter.export(records, format)
                                    val intent = Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
                                        addCategory(Intent.CATEGORY_OPENABLE)
                                        type = format.mimeType
                                        putExtra(Intent.EXTRA_TITLE, "Azkar_selected.${format.extension}")
                                    }
                                    showExportFormats = false
                                    exportDocumentLauncher.launch(intent)
                                }, modifier = Modifier.fillMaxWidth()) { Text(format.labelAr + " (." + format.extension + ")") }
                            }
                        }
                    },
                    confirmButton = { TextButton(onClick = { showExportFormats = false }) { Text("إغلاق") } }
                )
            }
            if (showPrayerDashboard && !showContentManagement && !showQuranReader) {
                AzkarAppearanceProvider(
                    fontScale = appSettings.accessibility.fontScale,
                    fontFamilyChoice = appSettings.accessibility.fontFamily
                ) {
                    PrayerDashboardScreen(
                        background = palette.background,
                        surface = palette.surface,
                        accent = palette.accent,
                        text = palette.text,
                        muted = palette.muted,
                        onBack = {
                            openPrayerAccountabilityPanel = false
                            showPrayerDashboard = false
                            when {
                                returnToSettingsAfterPrayerDashboard -> {
                                    returnToSettingsAfterPrayerDashboard = false
                                    showSettings = true
                                }
                                returnToDailyPlanAfterPrayerDashboard -> {
                                    returnToDailyPlanAfterPrayerDashboard = false
                                    showDailyPlanV2 = true
                                    showHomeDashboard = false
                                }
                                else -> showHomeDashboard = true
                            }
                        },
                        cardCornerRadius = appSettings.accessibility.cardCornerRadius,
                        glassOpacity = palette.surface.alpha,
                        glassGlow = palette.glassGlow,
                        isDarkAppearance = isDarkAppearance,
                        openAccountabilityInitially = openPrayerAccountabilityPanel,
                        initialAccountabilityPrayer = selectedAccountabilityPrayerName?.let { runCatching { ai.bfb.azkar.domain.prayer.FardPrayer.valueOf(it) }.getOrNull() },
                        onOpenPrayerDhikr = { canonicalIds ->
                            val matched = allAdhkar.filter { it.id in canonicalIds }
                            if (matched.isNotEmpty()) {
                                val orderedIds = matched.map { it.id }.distinct()
                                activeAdhkarLaunchRequest = AdhkarLaunchRequest(
                                    origin = AdhkarLaunchOrigin.PRAYER_POST_PRAYER,
                                    orderedPlacementIds = orderedIds,
                                    canonicalDhikrIdsByPlacementId = matched.associate { it.id to it.canonicalDhikrId },
                                    collectionId = matched.first().categoryId,
                                    targetOverrides = matched.associate { dhikr ->
                                        dhikr.id to (targets[dhikr.id] ?: normalDefaultTarget(dhikr)).coerceAtLeast(1)
                                    },
                                    counterMode = AdhkarCounterMode.GLOBAL_PLACEMENT,
                                    returnToken = AdhkarReturnToken(
                                        destination = AdhkarReturnDestination.PRAYER,
                                        focusedPlacementId = orderedIds.first()
                                    ),
                                    initialPlacementId = orderedIds.first()
                                )
                                restoreHiddenAdhkarWhenReturningHome()
                                prayerSessionDhikrIds = orderedIds.toSet()
                                selectedCollection = matched.first().categoryId
                                selectedSubgroupId = null
                                adhkarBrowseLevel = 2
                                pendingPlanDhikrId = orderedIds.first()
                                returnToPrayerDashboardAfterDhikr = true
                                showPrayerDashboard = false
                                showHomeDashboard = false
                                showQuranReader = false
                                showSettings = false
                            } else {
                                scope.launch { snackbarHostState.showSnackbar("لم أجد عناصر هذه المجموعة في حزمة الأذكار الحالية.") }
                            }
                        },
                        timeFormatPreference = appSettings.timeFormatPreference
                    )
                }
            }
            if (showQuranReader && !showContentManagement && !showPrayerDashboard) {
                val quranColors = when (quranReadingPreferences.paperTheme) {
                    MushafPaperTheme.FOLLOW_AZKAR -> listOf(Color.White, Color.White, Color(0xFF121417), Color(0xFF555B61))
                    MushafPaperTheme.MUSHAF_CREAM -> listOf(Color(0xFFFBF6E9), Color(0xFFFFFCF4), Color(0xFF1E1B16), Color(0xFF5C5346))
                    MushafPaperTheme.PURE_WHITE -> listOf(Color.White, Color.White, Color(0xFF121417), Color(0xFF555B61))
                    MushafPaperTheme.SOFT_SEPIA -> listOf(Color(0xFFF3E7D3), Color(0xFFF8EEDC), Color(0xFF2A2118), Color(0xFF665746))
                    MushafPaperTheme.NIGHT_DARK -> listOf(Color.White, Color.White, Color(0xFF121417), Color(0xFF555B61))
                }
                AzkarAppearanceProvider(
                    fontScale = appSettings.accessibility.fontScale,
                    fontFamilyChoice = appSettings.accessibility.fontFamily
                ) {
                    QuranReaderScreen(
                        onExportSelectedAyahs = { selectedKeys ->
                            runCatching {
                                val installed = requireNotNull(QuranOfflinePackageRepository(context.applicationContext).load()) {
                                    "ثبّت حزمة نص المصحف المعتمدة أولًا حتى نصدر الآيات بالنص والتوثيق الصحيحين."
                                }
                                val source = PersonalDhikrQuranSource.fromVerifiedPackage(
                                    installed.manifest, installed.surahArabicNames, installed.ayahs, selectedKeys
                                )
                                val now = System.currentTimeMillis()
                                val first = source.ayahs.first()
                                val record = PersonalDhikrRecord.fromQuranSelection(
                                    id = "personal:quran:" + UUID.randomUUID().toString(),
                                    title = "آيات مختارة • " + first.surahArabicName,
                                    source = source,
                                    defaultRepetitionCount = 1,
                                    createdAtEpochMillis = now
                                )
                                val nextLibrary = PersonalDhikrLibrary(personalDhikrLibrary.records + record)
                                personalDhikrLibraryStore.save(nextLibrary)
                                personalDhikrLibrary = nextLibrary
                                personalDhikrStorageError = null
                                targets = targets + (record.id to 1)
                                customTargets = customTargets + (record.id to true)
                                prefs.edit().putInt("target_" + record.id, 1).putBoolean("custom_" + record.id, true).apply()
                                if (progress[record.id] == null) progress = progress + (record.id to 0)
                                val groupLoad = runCatching { userDhikrGroupRepository.loadTree().groups }
                                quranExportDestinationGroups = groupLoad.getOrDefault(emptyList())
                                quranExportGroupLoadError = groupLoad.exceptionOrNull()?.message
                                selectedQuranExportGroupId = null
                                pendingQuranExportRecord = record
                                showQuranExportDestinationDialog = true
                            }.onFailure { failure ->
                                personalDhikrStorageError = failure.message ?: "تعذر تصدير الآيات إلى الأذكار."
                                android.widget.Toast.makeText(context, personalDhikrStorageError, android.widget.Toast.LENGTH_LONG).show()
                            }
                        },
                        background = quranColors[0],
                        onImmersiveModeChange = { immersive ->
                            isQuranImmersiveMode = immersive
                            activity?.requestedOrientation = if (immersive) {
                                // The Mushaf is a portrait-first reading surface. Do not let a
                                // persisted landscape preference rotate the page or its frame.
                                android.content.pm.ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                            } else {
                                originalRequestedOrientation
                            }
                        },
                        surface = quranColors[1],
                        accent = palette.accent,
                        text = quranColors[2],
                        muted = quranColors[3],
                        iconStyle = appSettings.iconStyle,
                        onBack = {
                            // A reader opened from a Daily Plan task must return to that
                            // plan so its persisted page progress is visible immediately.
                            // A reader opened from Home still returns to Home as before.
                            val returnToDailyPlan = activeQuranV2Session != null
                            val returnToV2Plan = returnToV2PlanAfterQuran
                            returnToV2PlanAfterQuran = false
                            pendingQuranPage = null
                            activeQuranV2Session = null
                            showQuranReader = false
                            showDailyPlanV2 = returnToDailyPlan || returnToV2Plan
                            showHomeDashboard = !returnToDailyPlan
                        },
                        initialPage = pendingQuranPage,
                        activeQuranTaskId = activeQuranV2Session?.projectionId,
                        onQuranPageViewed = { page ->
                            val v2Session = activeQuranV2Session
                            if (v2Session != null) {
                                // Progress persistence touches the date ledger and closure lock.
                                // Keep that disk work off the reader's UI thread during page changes.
                                scope.launch(Dispatchers.IO) {
                                    runCatching {
                                        v2Session.requirePageInRange(page)
                                        DailyPlanDateProgressStore(context.applicationContext).recordProjectedQuranPage(
                                            date = v2Session.date,
                                            projectionId = v2Session.projectionId,
                                            sourceItemId = v2Session.sourceItemId,
                                            page = page,
                                            firstPage = v2Session.firstPage,
                                            lastPage = v2Session.lastPage
                                        )
                                    }.onFailure { error ->
                                        withContext(Dispatchers.Main) {
                                            android.widget.Toast.makeText(
                                                context,
                                                error.message ?: "تعذر حفظ تقدم القرآن في V2.",
                                                android.widget.Toast.LENGTH_LONG
                                            ).show()
                                        }
                                    }
                                }
                            }
                        },
                        cardCornerRadius = appSettings.accessibility.cardCornerRadius,
                        lineSpacing = appSettings.accessibility.lineSpacing,
                        quranFontScale = appSettings.accessibility.quranFontScale,
                        tajweedEnabled = quranReadingPreferences.tajweedEnabled,
                        highlightDifficultWords = quranReadingPreferences.highlightDifficultWords,
                        difficultWordColorIndex = quranReadingPreferences.difficultWordColorIndex,
                        selectedTafsirId = quranReadingPreferences.selectedTafsirId,
                        onDifficultWordColorIndexChange = { index ->
                            val updated = quranReadingPreferences.copy(difficultWordColorIndex = index)
                            runCatching { quranReadingSettingsRepository.saveReading(updated) }
                                .onSuccess { quranReadingPreferences = updated }
                        },
                        glassOpacity = palette.surface.alpha,
                        glassGlow = palette.glassGlow,
                        isDarkAppearance = isDarkAppearance,
                        paperColorArgb = android.graphics.Color.argb((quranColors[0].alpha * 255).toInt(), (quranColors[0].red * 255).toInt(), (quranColors[0].green * 255).toInt(), (quranColors[0].blue * 255).toInt())
                    )
                }
            }
            if (showWidgetStudio && !showContentManagement && !showQuranReader && !showPrayerDashboard) {
                AzkarAppearanceProvider(
                    fontScale = appSettings.accessibility.fontScale,
                    fontFamilyChoice = appSettings.accessibility.fontFamily
                ) {
                    WidgetStudioScreen(
                        adhkarOptions = allAdhkar,
                        background = palette.background,
                        surface = palette.surface,
                        accent = palette.accent,
                        text = palette.text,
                        muted = palette.muted,
                        themePalette = palette,
                        onBack = { showWidgetStudio = false; when { returnToPrayerAfterWidgetStudio -> { returnToPrayerAfterWidgetStudio = false; showPrayerDashboard = true }; returnToSettingsAfterWidgetStudio -> { returnToSettingsAfterWidgetStudio = false; showSettings = true }; else -> showHomeDashboard = true } },
                        isDarkAppearance = isDarkAppearance
                    )
                }
            }
            if (isCoverMode && !adhkarChromeVisible) {
                Surface(
                    modifier = Modifier.align(Alignment.TopEnd).padding(10.dp).size(42.dp),
                    shape = CircleShape,
                    color = palette.surface.copy(alpha = .88f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, palette.accent.copy(alpha = .38f)),
                    shadowElevation = 4.dp
                ) {
                    IconButton(
                        onClick = { isCoverMode = false; adhkarChromeVisible = true },
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "إنهاء وضع الغلاف", tint = palette.accent)
                    }
                }
            }
            if (!isQuranImmersiveMode && (!isAdhkarExperienceRoute || adhkarChromeVisible)) {
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 84.dp)
                )
            }
            if (!isQuranImmersiveMode && (!isAdhkarExperienceRoute || adhkarChromeVisible) && !showSettings && !showWidgetStudio && !showContentManagement && !showDailyEncyclopediaManager && !showAzkarManagementCenter && !showHijriOccasions && !showIjtihadiCountRules && !showDailyPlanV2) {
                AzkarAppearanceProvider(
                    fontScale = appSettings.accessibility.fontScale,
                    fontFamilyChoice = appSettings.accessibility.fontFamily
                ) {
                AzkarBottomNavigation(
                    selected = when {
                        showHomeDashboard -> AzkarNavDestination.HOME
                        showPrayerDashboard -> AzkarNavDestination.PRAYER
                        showQuranReader -> AzkarNavDestination.QURAN
                        else -> AzkarNavDestination.ADHKAR
                    },
                    palette = palette,
                    iconStyle = appSettings.iconStyle,
                    modifier = Modifier.align(Alignment.BottomCenter),
                    onHome = {
                        dailyPlanSessionDhikrIds = null
                        dailyPlanSessionContextId = null
                        prayerSessionDhikrIds = null
                        returnToDailyPlanAfterPrayerDashboard = false
                                                pendingQuranPage = null
                        restoreHiddenAdhkarWhenReturningHome()
                        showHomeDashboard = true
                        showPrayerDashboard = false
                        showQuranReader = false
                        focusMode = false
                    },
                    onAdhkar = {
                                                returnToPrayerDashboardAfterDhikr = false
                        prayerSessionDhikrIds = null
                        dailyPlanSessionDhikrIds = null
                        dailyPlanSessionContextId = null
                        restoreHiddenAdhkarWhenReturningHome()
                        pendingQuranPage = null
                        showHomeDashboard = false
                        showPrayerDashboard = false
                        showQuranReader = false
                        showSettings = false
                    },
                    onPrayer = {
                        returnToDailyPlanAfterPrayerDashboard = false
                        pendingQuranPage = null
                        showHomeDashboard = false
                        showPrayerDashboard = true
                        showQuranReader = false
                    },
                    onQuran = {
                        pendingQuranPage = null
                        showHomeDashboard = false
                        openQuranReaderDestination()
                        showPrayerDashboard = false
                    },
                    onSettings = {
                        // Settings is an overlay on the current destination; do not route through
                        // the adhkar list or discard the current Home/Prayer/Quran screen.
                        showSettings = true
                    }
                )
                }
            }
        }

        val renderAppearanceStudio: @Composable (Boolean) -> Unit = { embedded ->
            AzkarAppearanceProvider(
                fontScale = appSettings.accessibility.fontScale,
                fontFamilyChoice = appSettings.accessibility.fontFamily
            ) {
            AppearanceSheet(
                palette = palette,
                fontScale = fontScale,
                quranFontScale = appSettings.accessibility.quranFontScale,
                fontFamily = appSettings.accessibility.fontFamily,
                adhkarFontFamily = appSettings.accessibility.adhkarFontFamily,
                adhkarLetterSpacing = appSettings.accessibility.adhkarLetterSpacing,
                lineSpacing = appSettings.accessibility.lineSpacing,
                cardCornerRadius = appSettings.accessibility.cardCornerRadius,
                adhkarCardDesign = appSettings.accessibility.adhkarCardDesign,
                appearanceMode = appSettings.appearanceMode,
                iconStyle = appSettings.iconStyle,
                themeId = appSettings.themeId,
                reduceMotion = appSettings.accessibility.reduceMotion,
                hapticsEnabled = appSettings.accessibility.hapticsEnabled,
                soundEnabled = appSettings.accessibility.soundEnabled,
                glassEnabled = appSettings.accessibility.glassEnabled,
                glassOpacity = appSettings.accessibility.glassOpacity,
                glassGlow = appSettings.accessibility.glassGlow,
                glassIconScale = appSettings.accessibility.glassIconScale,
                glassMaterial = appSettings.accessibility.glassMaterial,
                homeAppearance = homeAppearanceDraft,
                homeImageImportStatus = homeImageImportStatus,
                onHomePatch = { homeAppearanceDraft = it },
                onHomeSelectImage = { uri -> homeAppearanceDraft = homeAppearanceDraft.copy(selectedBackgroundImageUri = uri, backgroundPositionX = 0.5f, backgroundPositionY = 0.5f) },
                onHomeRemoveImage = { uri ->
                    val remaining = homeAppearanceDraft.backgroundImageUris - uri
                    homeAppearanceDraft = homeAppearanceDraft.copy(backgroundImageUris = remaining, selectedBackgroundImageUri = if (homeAppearanceDraft.selectedBackgroundImageUri == uri) remaining.firstOrNull().orEmpty() else homeAppearanceDraft.selectedBackgroundImageUri, backgroundPositionX = if (homeAppearanceDraft.selectedBackgroundImageUri == uri) 0.5f else homeAppearanceDraft.backgroundPositionX, backgroundPositionY = if (homeAppearanceDraft.selectedBackgroundImageUri == uri) 0.5f else homeAppearanceDraft.backgroundPositionY)
                },
                onHomePickImages = { homeImageImportStatus = null; homeImageImportGeneration += 1; homeImagePickerLauncher.launch(arrayOf("image/*")) },
                onHomeApply = {
                    val previousUris = appSettings.homeAppearance.backgroundImageUris.toSet()
                    val nextSettings = appSettings.copy(homeAppearance = homeAppearanceDraft)
                    val nextUris = homeAppearanceDraft.backgroundImageUris.toSet()
                    val pendingUris = homePendingImportedImages
                    persistAppSettings(nextSettings, refreshWidgets = true) {
                        SettingsFlowPolicy.homeImageUrisToDeleteAfterApply(
                            previousUris = previousUris,
                            nextUris = nextUris + homeAppearanceDraft.backgroundImageUris,
                            pendingUris = pendingUris
                        ).forEach { deleteHomeBackgroundImage(context, it) }
                        homePendingImportedImages = homePendingImportedImages - pendingUris
                        homeImageImportGeneration += 1
                    }
                },
                onHomeCancel = { discardPendingHomeAppearanceDraft() },
                onHomeCardStyle = { value -> homeAppearanceDraft = homeAppearanceDraft.copy(cardStyle = value) },
                onHomeCardOpacity = { value -> homeAppearanceDraft = homeAppearanceDraft.copy(cardOpacity = value) },
                onHomeCardRadius = { value -> homeAppearanceDraft = homeAppearanceDraft.copy(cardCornerRadius = value) },
                onHomeCardPadding = { value -> homeAppearanceDraft = homeAppearanceDraft.copy(cardPaddingDp = value) },
                onHomeSectionSpacing = { value -> homeAppearanceDraft = homeAppearanceDraft.copy(sectionSpacingDp = value) },
                onHomeDensity = { value -> homeAppearanceDraft = homeAppearanceDraft.copy(density = value) },
                onHomeIconFamily = { value -> homeAppearanceDraft = homeAppearanceDraft.copy(iconFamily = value) },
                onHomeIconScale = { value -> homeAppearanceDraft = homeAppearanceDraft.copy(iconScale = value) },
                onHomeFollowGlobalTypography = { value -> homeAppearanceDraft = homeAppearanceDraft.copy(followGlobalTypography = value) },
                onHomeFontScale = { value -> homeAppearanceDraft = homeAppearanceDraft.copy(fontScale = value) },
                onHomeFontFamily = { value -> homeAppearanceDraft = homeAppearanceDraft.copy(fontFamily = value) },
                onGlassEnabled = { enabled ->
                    appSettings = appSettings.copy(accessibility = appSettings.accessibility.copy(glassEnabled = enabled))
                    persistAppSettings(appSettings, refreshWidgets = true)
                },
                onGlassOpacity = { value ->
                    appSettings = appSettings.copy(accessibility = appSettings.accessibility.copy(glassOpacity = value))
                    persistAppSettings(appSettings, refreshWidgets = true)
                },
                onGlassGlow = { value ->
                    appSettings = appSettings.copy(accessibility = appSettings.accessibility.copy(glassGlow = value))
                    persistAppSettings(appSettings, refreshWidgets = true)
                },
                onGlassIconScale = { value ->
                    appSettings = appSettings.copy(accessibility = appSettings.accessibility.copy(glassIconScale = value))
                    persistAppSettings(appSettings, refreshWidgets = true)
                },
                onGlassMaterial = { value ->
                    appSettings = appSettings.copy(accessibility = appSettings.accessibility.copy(glassMaterial = value))
                    persistAppSettings(appSettings, refreshWidgets = true)
                },
                onReduceMotion = { enabled ->
                    appSettings = appSettings.copy(accessibility = appSettings.accessibility.copy(reduceMotion = enabled))
                    persistAppSettings(appSettings, refreshWidgets = true)
                },
                onHaptics = { enabled ->
                    appSettings = appSettings.copy(accessibility = appSettings.accessibility.copy(hapticsEnabled = enabled))
                    persistAppSettings(appSettings, refreshWidgets = true)
                },
                onSound = { enabled ->
                    appSettings = appSettings.copy(accessibility = appSettings.accessibility.copy(soundEnabled = enabled))
                    persistAppSettings(appSettings, refreshWidgets = true)
                },
                onIconStyle = { style ->
                    appSettings = appSettings.copy(iconStyle = style)
                    persistAppSettings(appSettings, refreshWidgets = true)
                },
                onAppearanceMode = { mode ->
                    appSettings = appSettings.copy(appearanceMode = mode)
                    persistAppSettings(appSettings, refreshWidgets = true)
                },
                onThemeId = { theme ->
                    appSettings = appSettings.copy(themeId = theme)
                    persistAppSettings(appSettings, refreshWidgets = true)
                },
                isDarkAppearance = isDarkAppearance,
                themePaletteCustomizations = appSettings.themePaletteCustomizations,
                onThemePaletteCustomization = { theme, customization ->
                    val updated = appSettings.themePaletteCustomizations.toMutableMap().apply {
                        if (customization == null) remove(theme) else put(theme, customization)
                    }
                    appSettings = appSettings.copy(themePaletteCustomizations = updated)
                    persistAppSettings(appSettings, refreshWidgets = true)
                },
                onQuranFont = { value ->
                    appSettings = appSettings.copy(accessibility = appSettings.accessibility.copy(quranFontScale = value))
                    persistAppSettings(appSettings, refreshWidgets = true)
                },
                onFontFamily = { choice ->
                    appSettings = appSettings.copy(accessibility = appSettings.accessibility.copy(fontFamily = choice))
                    persistAppSettings(appSettings, refreshWidgets = true)
                },
                onAdhkarFontFamily = { choice ->
                    appSettings = appSettings.copy(accessibility = appSettings.accessibility.copy(adhkarFontFamily = choice))
                    persistAppSettings(appSettings, refreshWidgets = true)
                },
                onAdhkarLetterSpacing = { value ->
                    appSettings = appSettings.copy(accessibility = appSettings.accessibility.copy(adhkarLetterSpacing = value))
                    persistAppSettings(appSettings, refreshWidgets = true)
                },
                onLineSpacing = { value ->
                    appSettings = appSettings.copy(accessibility = appSettings.accessibility.copy(lineSpacing = value))
                    persistAppSettings(appSettings, refreshWidgets = true)
                },
                onCardCornerRadius = { value ->
                    appSettings = appSettings.copy(accessibility = appSettings.accessibility.copy(cardCornerRadius = value))
                    persistAppSettings(appSettings, refreshWidgets = true)
                },
                onAdhkarCardDesign = { value ->
                    appSettings = appSettings.copy(accessibility = appSettings.accessibility.copy(adhkarCardDesign = value))
                    persistAppSettings(appSettings, refreshWidgets = true)
                },
                onFont = {
                    fontScale = it
                    appSettings = appSettings.copy(
                        accessibility = appSettings.accessibility.copy(fontScale = it)
                    )
                    persistAppSettings(appSettings, refreshWidgets = true)
                },
                onResetAppearance = {
                    fontScale = AccessibilitySettings().fontScale
                    appSettings = appSettings.copy(
                        appearanceMode = AppearanceMode.SYSTEM,
                        themeId = ThemeId.EMERALD_SANCTUARY,
                        themePaletteCustomizations = emptyMap(),
                        accessibility = AccessibilitySettings()
                    )
                    persistAppSettings(appSettings, refreshWidgets = true)
                },
                onDismiss = { discardPendingHomeAppearanceDraft() },
                embedded = embedded
            )
            }
        }
        if (showFocusMode && focusSession != null && !showContentManagement && !showWidgetStudio) {
            val session = focusSession!!
            val sessionItems = if (session.collectionId == "favorites") {
                allAdhkar.filter { it.id in favoriteIds }
            } else {
                allAdhkar.filter { it.categoryId == session.collectionId }
            }
            val currentIndex = sessionItems.indexOfFirst { it.id == session.activePlacementId }
            val currentDhikr = sessionItems.getOrNull(currentIndex)
            if (currentDhikr != null) {
                FocusModeDialog(
                    palette = palette,
                    fontScale = appSettings.accessibility.fontScale,
                    fontFamilyChoice = appSettings.accessibility.adhkarFontFamily,
                    dhikr = currentDhikr,
                    target = targets[currentDhikr.id] ?: currentDhikr.initialTarget,
                    count = progress[currentDhikr.id] ?: 0,
                    position = currentIndex + 1,
                    totalItems = sessionItems.size,
                    totalIncrements = session.totalIncrements,
                    onIncrement = {
                        val target = targets[currentDhikr.id] ?: currentDhikr.initialTarget
                        val current = progress[currentDhikr.id] ?: 0
                        val counterEventId = UUID.randomUUID().toString()
                        val next = saveGlobalPlacementCount(
                            currentDhikr.id,
                            CounterProgress(current.coerceAtLeast(0), target.coerceAtLeast(1)).increment().completed,
                            counterEventId
                        )
                        val updatedProgress = progress.toMutableMap()
                        updatedProgress[currentDhikr.id] = next
                        progress = updatedProgress
                        refreshLinkedWidgets()
                        recordCounterEvent(currentDhikr.id, currentDhikr.canonicalDhikrId, if (next > current) 1 else 0, next, target, counterEventId)
                        val now = System.currentTimeMillis()
                        persistFocusSession(session.copy(
                            lastActivityAtEpochMillis = now,
                            totalIncrements = session.totalIncrements + if (next > current) 1 else 0
                        ))
                    },
                    onDecrement = {
                        val target = targets[currentDhikr.id] ?: currentDhikr.initialTarget
                        val current = progress[currentDhikr.id] ?: 0
                        val counterEventId = UUID.randomUUID().toString()
                        val next = saveGlobalPlacementCount(
                            currentDhikr.id,
                            CounterProgress(current.coerceAtLeast(0), target.coerceAtLeast(1)).decrement().completed,
                            counterEventId
                        )
                        progress = progress + (currentDhikr.id to next)
                        refreshLinkedWidgets()
                        recordCounterEvent(currentDhikr.id, currentDhikr.canonicalDhikrId, if (next < current) -1 else 0, next, target, counterEventId)
                        persistFocusSession(session.copy(lastActivityAtEpochMillis = System.currentTimeMillis()))
                    },
                    onResetCounter = {
                        val next = saveGlobalPlacementCount(currentDhikr.id, 0)
                        progress = progress + (currentDhikr.id to next)
                        refreshLinkedWidgets()
                        persistFocusSession(session.copy(lastActivityAtEpochMillis = System.currentTimeMillis()))
                    },
                    onSetTarget = { newTarget ->
                        val currentTarget = (targets[currentDhikr.id] ?: currentDhikr.initialTarget).coerceAtLeast(1)
                        val currentCount = (progress[currentDhikr.id] ?: 0).coerceAtLeast(0)
                        val safeTarget = CounterProgress(currentCount, currentTarget).changeTarget(newTarget.coerceAtLeast(1)).target
                        val saved = prefs.edit()
                            .putInt("target_${currentDhikr.id}", safeTarget)
                            .putBoolean("custom_${currentDhikr.id}", true)
                            .commit()
                        if (saved) {
                            targets = targets + (currentDhikr.id to safeTarget)
                            customTargets = customTargets + (currentDhikr.id to true)
                            val preservedCount = saveGlobalPlacementCount(currentDhikr.id, currentCount)
                            progress = progress + (currentDhikr.id to preservedCount)
                            refreshLinkedWidgets()
                            persistFocusSession(session.copy(lastActivityAtEpochMillis = System.currentTimeMillis()))
                            true
                        } else {
                            android.widget.Toast.makeText(context, "تعذر حفظ العدد المستهدف", android.widget.Toast.LENGTH_LONG).show()
                            false
                        }
                    },
                    onPrevious = {
                        val previous = sessionItems.getOrNull((currentIndex - 1).coerceAtLeast(0))
                        if (previous != null) {
                            persistFocusSession(session.copy(
                                activePlacementId = previous.id,
                                lastActivityAtEpochMillis = System.currentTimeMillis()
                            ))
                        }
                    },
                    onNext = {
                        val next = sessionItems.getOrNull((currentIndex + 1).coerceAtMost(sessionItems.lastIndex))
                        if (next != null) {
                            persistFocusSession(session.copy(
                                activePlacementId = next.id,
                                lastActivityAtEpochMillis = System.currentTimeMillis()
                            ))
                        }
                    },
                    onDismiss = { showFocusMode = false },
                    onFinish = {
                        runCatching {
                            focusSessionRepository.finishActive(System.currentTimeMillis())
                            sessionHistory = focusSessionRepository.history()
                            focusSession = null
                            showFocusMode = false
                            focusSessionStorageError = null
                        }.onFailure {
                            focusSessionStorageError = it.message ?: "تعذر إنهاء جلسة التركيز وحفظ سجلها"
                            showFocusMode = false
                        }
                    }
                )
            } else {
                runCatching { focusSessionRepository.clearActive() }
                    .onSuccess { focusSession = null; showFocusMode = false; focusSessionStorageError = null }
                    .onFailure {
                        focusSessionStorageError = it.message ?: "تعذر تحديث جلسة التركيز"
                        showFocusMode = false
                    }
            }
        }

        if (categoryRenameTarget != null) {
            val target = requireNotNull(categoryRenameTarget)
            AlertDialog(
                onDismissRequest = { categoryRenameTarget = null },
                title = { Text("تعديل اسم الفئة") },
                text = {
                    OutlinedTextField(
                        value = categoryRenameText,
                        onValueChange = { categoryRenameText = it.take(60) },
                        label = { Text("اسم الفئة") },
                        singleLine = true
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            val alias = categoryRenameText.trim()
                            if (alias.isNotEmpty()) {
                                prefs.edit().putString("adhkar_category_alias_${target.first}", alias).apply()
                                categoryAliasRevision++
                            }
                            categoryRenameTarget = null
                        },
                        enabled = categoryRenameText.isNotBlank()
                    ) { Text("حفظ") }
                },
                dismissButton = {
                    Row {
                        TextButton(onClick = {
                            prefs.edit().remove("adhkar_category_alias_${target.first}").apply()
                            categoryAliasRevision++
                            categoryRenameTarget = null
                        }) { Text("استعادة الاسم الأصلي") }
                        TextButton(onClick = { categoryRenameTarget = null }) { Text("إلغاء") }
                    }
                }
            )
        }

        if (showCollectionCounterResetDialog) {
            AlertDialog(
                onDismissRequest = { showCollectionCounterResetDialog = false; pendingGroupCounterReset = null },
                title = { Text("تصفير عدادات المجموعة") },
                text = { Text("سيتم جعل عداد كل ذكر في المجموعة صفرًا. ستظل الأهداف والنصوص والترتيب وحالات الإخفاء كما هي.") },
                confirmButton = {
                    TextButton(onClick = {
                        showCollectionCounterResetDialog = false
                        val requestedScope = pendingGroupCounterReset
                        pendingGroupCounterReset = null
                        if (requestedScope == null) resetCurrentCollectionCounters()
                        else resetCollectionCounters(requestedScope.first, requestedScope.second)
                    }) { Text("تصفير") }
                },
                dismissButton = {
                    TextButton(onClick = { showCollectionCounterResetDialog = false }) { Text("إلغاء") }
                }
            )
        }
        if (showTrashDialog && !showContentManagement && !showWidgetStudio) {
            TrashDialog(
                palette = palette,
                entries = trashEntries,
                adhkar = allAdhkar,
                onRestore = { id ->
                    trashRepository.restore(id)
                    trashEntries = trashRepository.loadAll()
                    hiddenDhikrIds = trashRepository.hiddenIds()
                },
                onDismiss = { showTrashDialog = false }
            )
        }

        if (showDailyPlanV2 && !showContentManagement && !showWidgetStudio && !showQuranReader && !showPrayerDashboard) {
            DailyPlanDashboardV2Screen(
                palette = palette,
                contentRevision = contentRevision,
                userGroupTreeRevision = userGroupTreeRevision,
                adhkarOptions = allAdhkar,
                officialSourcePackage = contentPackages.firstOrNull(),
                contentLoadError = contentStorageError,
                resolveAdhkarTarget = { placementId, groupId, currentTarget ->
                    val item = allAdhkar.firstOrNull { it.id == placementId || it.canonicalDhikrId == placementId }
                    item?.let { resolveDailyPlanDhikrTarget(it, groupId, currentTarget) }
                        ?: currentTarget.coerceAtLeast(1)
                },
                adhkarFontScale = fontScale,
                adhkarFontFamily = appSettings.accessibility.adhkarFontFamily,
                adhkarLetterSpacing = appSettings.accessibility.adhkarLetterSpacing,
                adhkarLineSpacing = appSettings.accessibility.lineSpacing,
                adhkarCardCornerRadius = appSettings.accessibility.cardCornerRadius,
                reduceAdhkarMotion = appSettings.accessibility.reduceMotion,
                showVerificationColors = showVerificationColors,
                verificationColorStyle = verificationColorStyle,
                initialSelectedDate = dailyPlanV2ReturnDate,
                onBack = {
                    dailyPlanV2ReturnDate = null
                    showDailyPlanV2 = false
                    showHomeDashboard = true
                },
                onOpenAdhkar = { memberIds, targetOverrides, taskDate, groupTitle, groupId, progressContextId, taskIds ->
                    val requestedIds = memberIds.distinct()
                    // V2 passes placement IDs; legacy callers may still supply canonical IDs.
                    // Resolve in the supplied order, then deduplicate canonical content.
                    val selectedDhikrs = requestedIds.mapNotNull { requestedId ->
                        allAdhkar.firstOrNull { it.id == requestedId }
                            ?: allAdhkar.firstOrNull { it.canonicalDhikrId == requestedId }
                    }.distinctBy { it.canonicalDhikrId }
                    val validIds = selectedDhikrs.map { it.id }.distinct()
                    if (validIds.isNotEmpty()) {
                        dailyPlanV2ReturnDate = taskDate
                        val resolvedTargetsByPlacement = selectedDhikrs.associate { dhikr ->
                            dhikr.id to (
                                targetOverrides[dhikr.id] ?: targetOverrides[dhikr.canonicalDhikrId] ?: effectiveDefaultTarget(dhikr)
                            ).coerceAtLeast(1)
                        }
                        dailyPlanSessionTargetOverrides = selectedDhikrs.associate { dhikr ->
                            dhikr.canonicalDhikrId to resolvedTargetsByPlacement.getValue(dhikr.id)
                        }
                        activeAdhkarLaunchRequest = AdhkarLaunchRequest(
                            origin = AdhkarLaunchOrigin.DAILY_PLAN_TASK,
                            orderedPlacementIds = validIds,
                            canonicalDhikrIdsByPlacementId = selectedDhikrs.associate { it.id to it.canonicalDhikrId },
                            collectionId = selectedDhikrs.first().categoryId,
                            groupId = groupId,
                            progressContextId = progressContextId,
                            targetOverrides = resolvedTargetsByPlacement,
                            planDate = taskDate,
                            taskId = taskIds.singleOrNull(),
                            taskIds = taskIds,
                            counterMode = AdhkarCounterMode.DAILY_PLAN_DATE_CONTEXT,
                            returnToken = AdhkarReturnToken(
                                destination = AdhkarReturnDestination.DAILY_PLAN,
                                planDate = taskDate,
                                taskId = taskIds.singleOrNull(),
                                groupId = groupId,
                                scrollAnchorId = taskIds.firstOrNull(),
                                focusedPlacementId = validIds.firstOrNull()
                            ),
                            initialPlacementId = validIds.firstOrNull()
                        )
                        beginDailyPlanDhikrSession(taskDate, validIds, progressContextId)
                        if (isDailyPlanDhikrSessionComplete()) completeDailyPlanDhikrSession()
                        activeDailyPlanDhikrGroupTitle = groupTitle
                        returnToDailyPlanV2AfterDhikr = true
                        dailyPlanSessionDhikrIds = activeAdhkarLaunchRequest?.orderedPlacementIds ?: validIds
                        prayerSessionDhikrIds = null
                        selectedCollection = selectedDhikrs.firstOrNull()?.categoryId ?: "morning"
                        selectedSubgroupId = null
                        adhkarBrowseLevel = 2
                        selectionMode = false
                        selectedDhikrIds = emptySet()
                        showDailyPlanV2 = false
                        showHomeDashboard = false
                    } else {
                        android.widget.Toast.makeText(context, "لا توجد أذكار متاحة للعرض في هذه المجموعة.", android.widget.Toast.LENGTH_SHORT).show()
                    }
                },
                onOpenQuran = { projected, taskDate ->
                    dailyPlanV2ReturnDate = taskDate
                    if (!isResolvingQuranPlanTarget) {
                        isResolvingQuranPlanTarget = true
                        scope.launch {
                            try {
                                val resolvedRange = withContext(Dispatchers.IO) {
                                    runCatching {
                                        val payload = projected.item.legacyPayload
                                        val nativeTarget = projected.item.quranTarget
                                        val targetKindName = nativeTarget?.kind?.name ?: payload?.quranTargetKind
                                        val targetReference = nativeTarget?.reference ?: payload?.quranTargetReference
                                        val targetKind = when (targetKindName) {
                                            "SURAH" -> QuranWirdTargetKind.SURAH
                                            "JUZ" -> QuranWirdTargetKind.JUZ
                                            "HIZB" -> QuranWirdTargetKind.HIZB
                                            "PAGES" -> QuranWirdTargetKind.PAGES
                                            else -> null
                                        }
                                        requireNotNull(targetReference) { "عنصر القرآن لا يحمل بيانات هدف موثوقة." }
                                        requireNotNull(targetKind) { "نوع هدف القرآن غير مدعوم في هذا العنصر." }
                                        val installed = requireNotNull(QuranOfflinePackageRepository(context.applicationContext).load()) {
                                            "ثبّت حزمة المصحف دون إنترنت أولاً حتى نفتح موضع الورد الصحيح."
                                        }
                                        QuranWirdTargetResolver.resolvePageRange(
                                            corpus = installed.ayahs,
                                            surahArabicNames = installed.surahArabicNames,
                                            kind = targetKind,
                                            title = targetReference,
                                            detail = targetReference
                                        )
                                    }
                                }
                                resolvedRange.onSuccess { range ->
                                    runCatching {
                                        val session = QuranPlanSessionContext.fromProjection(
                                            date = taskDate,
                                            projected = projected,
                                            firstPage = range.firstPage,
                                            lastPage = range.lastPage
                                        )
                                        activeQuranV2Session = session
                                        pendingQuranPage = range.firstPage
                                        returnToV2PlanAfterQuran = true
                                        showDailyPlanV2 = false
                                        showHomeDashboard = false
                                        openQuranReaderDestination()
                                    }.onFailure { error ->
                                        activeQuranV2Session = null
                                        pendingQuranPage = null
                                        returnToV2PlanAfterQuran = false
                                        showDailyPlanV2 = true
                                        showHomeDashboard = false
                                        android.util.Log.e("AzkarDailyPlanQuran", "Failed to open Quran from Daily Plan V2", error)
                                        android.widget.Toast.makeText(
                                            context,
                                            error.message ?: "تعذر فتح موضع الورد في المصحف. بقيت الخطة اليومية مفتوحة.",
                                            android.widget.Toast.LENGTH_LONG
                                        ).show()
                                    }
                                }.onFailure { error ->
                                    android.widget.Toast.makeText(
                                        context,
                                        error.message ?: "تعذر تحديد موضع الورد في المصحف المثبت.",
                                        android.widget.Toast.LENGTH_LONG
                                    ).show()
                                }
                            } finally {
                                isResolvingQuranPlanTarget = false
                            }
                        }
                    }
                },
            )
        }

        if (showQuranExportDestinationDialog) {
            val exportedRecord = pendingQuranExportRecord
            AlertDialog(
                onDismissRequest = {
                    showQuranExportDestinationDialog = false
                    pendingQuranExportRecord = null
                },
                title = { Text("إضافة الآيات إلى مجموعة") },
                text = {
                    Column(
                        Modifier.fillMaxWidth().heightIn(max = 360.dp).verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Text(
                            "تم حفظ الآيات في مكتبة أذكاري. اختر المجموعة التي تريد وضعها فيها، أو اتركها في المكتبة العامة.",
                            color = palette.muted,
                            fontSize = 11.sp,
                            lineHeight = 17.sp
                        )
                        if (quranExportGroupLoadError != null) {
                            Text(
                                "تعذر تحميل المجموعات: " + quranExportGroupLoadError + ". يمكنك الاحتفاظ بالذكر في المكتبة العامة.",
                                color = palette.muted,
                                fontSize = 10.sp
                            )
                        }
                        Row(
                            Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).clickable { selectedQuranExportGroupId = null }.padding(7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = selectedQuranExportGroupId == null, onClick = { selectedQuranExportGroupId = null })
                            Text("مكتبتي العامة — بدون مجموعة", color = palette.text, fontSize = 12.sp)
                        }
                        ai.bfb.azkar.domain.groups.UserDhikrGroupTreeValidator.ordered(quranExportDestinationGroups).forEach { group ->
                            Row(
                                Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp))
                                    .clickable { selectedQuranExportGroupId = group.id }.padding(horizontal = 7.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(selected = selectedQuranExportGroupId == group.id, onClick = { selectedQuranExportGroupId = group.id })
                                Text("▣ " + group.name, color = palette.text, fontSize = 12.sp)
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        val record = exportedRecord
                        val groupId = selectedQuranExportGroupId
                        if (record != null && groupId != null) {
                            runCatching {
                                val tree = userDhikrGroupRepository.loadTree()
                                val updated = ai.bfb.azkar.domain.groups.UserDhikrGroupOperations.addDhikr(
                                    tree, groupId, record.id, System.currentTimeMillis()
                                )
                                userDhikrGroupRepository.saveTree(updated)
                            }.onSuccess {
                                userGroupTreeRevision++
                                android.widget.Toast.makeText(context, "تمت إضافة الذكر إلى المجموعة المختارة.", android.widget.Toast.LENGTH_LONG).show()
                            }.onFailure { failure ->
                                android.widget.Toast.makeText(context, failure.message ?: "تم حفظ الذكر في المكتبة العامة، لكن تعذرت إضافته للمجموعة.", android.widget.Toast.LENGTH_LONG).show()
                            }
                        } else if (record != null) {
                            android.widget.Toast.makeText(context, "تم حفظ الذكر في مكتبة أذكاري العامة.", android.widget.Toast.LENGTH_LONG).show()
                        }
                        showQuranExportDestinationDialog = false
                        pendingQuranExportRecord = null
                    }) { Text("تأكيد") }
                },
                dismissButton = {
                    TextButton(onClick = {
                        showQuranExportDestinationDialog = false
                        pendingQuranExportRecord = null
                    }) { Text("لاحقًا") }
                },
                containerColor = palette.surface
            )
        }

        if (showSettings && !showContentManagement && !showDailyEncyclopediaManager && !showAzkarManagementCenter && !showHijriOccasions && !showIjtihadiCountRules && !showWidgetStudio) {
            AzkarAppearanceProvider(
                fontScale = appSettings.accessibility.fontScale,
                fontFamilyChoice = appSettings.accessibility.fontFamily
            ) {
            CompositionLocalProvider(
                androidx.compose.ui.platform.LocalLayoutDirection provides androidx.compose.ui.unit.LayoutDirection.Rtl
            ) {
            SettingsDialog(
                palette = palette,
                iconStyle = appSettings.iconStyle,
                sourceGroups = remember(contentPackages) {
                    contentPackages.firstOrNull()?.toAdhkarSourceGroupOptions().orEmpty()
                },
                fontScale = fontScale,
                operationalDayMode = operationalDayMode,
                operationalDaySettingsLoaded = operationalDaySettingsLoaded,
                operationalDaySettingsError = operationalDaySettingsError,
                onSetOperationalDayMode = ::saveOperationalDayMode,
                timeFormatPreference = appSettings.timeFormatPreference,
                onSetTimeFormatPreference = { preference ->
                    appSettings = appSettings.copy(timeFormatPreference = preference)
                    persistAppSettings(appSettings)
                },
                keepScreenOnInFocusMode = appSettings.keepScreenOnInFocusMode,
                onSetKeepScreenOnInFocusMode = { enabled ->
                    appSettings = appSettings.copy(keepScreenOnInFocusMode = enabled)
                    persistAppSettings(appSettings)
                },
                showUnverifiedContentWarning = showUnverifiedContentWarning,
                onSetUnverifiedContentWarning = { enabled ->
                    showUnverifiedContentWarning = enabled
                    prefs.edit().putBoolean("show_unverified_content_warning", enabled).apply()
                },
                showVerificationColors = showVerificationColors,
                onSetShowVerificationColors = { enabled ->
                    showVerificationColors = enabled
                    prefs.edit().putBoolean("show_verification_colors", enabled).apply()
                },
                verificationColorStyle = verificationColorStyle,
                onSetVerificationColorStyle = { style ->
                    verificationColorStyle = style
                    prefs.edit().putString("verification_color_style", style).apply()
                },
                targets = targets,
                customTargets = customTargets,
                globalTarget = globalTarget,
                categoryTargets = categoryTargets,
                completionBehavior = appSettings.completionBehavior,
                onSetCompletionBehavior = { behavior ->
                    appSettings = appSettings.copy(completionBehavior = behavior)
                    persistAppSettings(appSettings)
                },
                showCompletedDhikr = showCompletedDhikr,
                onSetShowCompletedDhikr = { enabled ->
                    showCompletedDhikr = enabled
                    prefs.edit().putBoolean("show_completed_dhikr", enabled).apply()
                },
                dailyPlanRemindersEnabled = dailyPlanRemindersEnabled,
                onSetDailyPlanRemindersEnabled = { enabled ->
                    dailyPlanRemindersEnabled = enabled
                    prefs.edit().putBoolean("daily_plan_reminders_enabled", enabled).apply()
                    rescheduleDailyPlanAlarmsOffMainThread()
                },
                missedDhikrRemindersEnabled = missedDhikrRemindersEnabled,
                onSetMissedDhikrRemindersEnabled = { enabled ->
                    missedDhikrRemindersEnabled = enabled
                    prefs.edit().putBoolean("missed_dhikr_reminders_enabled", enabled).apply()
                    rescheduleDailyPlanAlarmsOffMainThread()
                },
                onSetGlobal = { newValue ->
                    globalTarget = newValue
                    val nextSettings = appSettings.copy(globalRepetitionDefault = newValue)
                    appSettings = nextSettings
                    persistAppSettings(nextSettings)

                    // Snapshot the inputs now; filter/map work for a large adhkar library
                    // is performed on Default, not in the Settings button callback.
                    val adhkarSnapshot = allAdhkar
                    val categoryTargetsSnapshot = categoryTargets
                    val subgroupTargetsSnapshot = subgroupTargets
                    val ijtihadiGroupTargetsSnapshot = ijtihadiGroupTargets
                    val resolvedIjtihadiTargetsSnapshot = adhkarSnapshot.associate { item ->
                        item.id to ijtihadiDefaultTarget(item)
                    }
                    val customTargetsSnapshot = customTargets
                    val useIjtihadiCounts = nextSettings.useIjtihadiCounts
                    scope.launch {
                        dhikrTargetUpdateMutex.withLock {
                            val updatedTargets = withContext(Dispatchers.Default) {
                                GlobalDhikrTargetPlanner.buildTargetUpdates(
                                    adhkar = adhkarSnapshot,
                                    globalTarget = newValue,
                                    categoryTargets = categoryTargetsSnapshot,
                                    subgroupTargets = subgroupTargetsSnapshot,
                                    ijtihadiGroupTargets = ijtihadiGroupTargetsSnapshot,
                                    customTargets = customTargetsSnapshot,
                                    resolvedIjtihadiTargets = resolvedIjtihadiTargetsSnapshot,
                                    useIjtihadiCounts = useIjtihadiCounts
                                )
                            }
                            targets = targets + updatedTargets
                        }
                    }
                },
                onSetCategory = { categoryId, value ->
                    val updated = categoryTargets.toMutableMap()
                    if (value == null) {
                        updated.remove(categoryId)
                        prefs.edit().remove("category_target_$categoryId").apply()
                    } else {
                        updated[categoryId] = value
                        prefs.edit().putInt("category_target_$categoryId", value).apply()
                    }
                    categoryTargets = updated
                    val adhkarSnapshot = allAdhkar
                    val categoryTargetsSnapshot = updated.toMap()
                    val subgroupTargetsSnapshot = subgroupTargets
                    val ijtihadiGroupTargetsSnapshot = ijtihadiGroupTargets
                    val resolvedIjtihadiTargetsSnapshot = adhkarSnapshot.associate { item ->
                        item.id to ijtihadiDefaultTarget(item)
                    }
                    val customTargetsSnapshot = customTargets
                    val useIjtihadiCounts = appSettings.useIjtihadiCounts
                    scope.launch {
                        dhikrTargetUpdateMutex.withLock {
                            val updatedTargets = withContext(Dispatchers.Default) {
                                GlobalDhikrTargetPlanner.buildCategoryTargetUpdates(
                                    adhkar = adhkarSnapshot,
                                    categoryId = categoryId,
                                    categoryTargets = categoryTargetsSnapshot,
                                    subgroupTargets = subgroupTargetsSnapshot,
                                    ijtihadiGroupTargets = ijtihadiGroupTargetsSnapshot,
                                    customTargets = customTargetsSnapshot,
                                    resolvedIjtihadiTargets = resolvedIjtihadiTargetsSnapshot,
                                    useIjtihadiCounts = useIjtihadiCounts
                                )
                            }
                            targets = targets + updatedTargets
                        }
                    }
                },
                onSetItem = { id, value ->
                    val saved = prefs.edit().putInt("target_${id}", value).putBoolean("custom_${id}", true).commit()
                    if (saved) {
                        targets = targets + (id to value)
                        customTargets = customTargets + (id to true)
                    } else {
                        android.widget.Toast.makeText(context, "تعذر حفظ العدد المستهدف", android.widget.Toast.LENGTH_LONG).show()
                    }
                },
                onResetItem = { id ->
                    val item = allAdhkar.first { it.id == id }
                    val inherited = if (appSettings.useIjtihadiCounts) ijtihadiDefaultTarget(item) else normalDefaultTarget(item)
                    val saved = prefs.edit().remove("target_${id}").putBoolean("custom_${id}", false).commit()
                    if (saved) {
                        targets = targets + (id to inherited)
                        customTargets = customTargets + (id to false)
                    } else {
                        android.widget.Toast.makeText(context, "تعذر استعادة العدد الافتراضي", android.widget.Toast.LENGTH_LONG).show()
                    }
                },
                adhkar = allAdhkar,
                onResetAdhkarSubgroup = { categoryId, subgroupId ->
                    resetAdhkarSubgroupProgress(categoryId, subgroupId)
                },
                personalDhikrRecords = personalDhikrLibrary.records,
                hiddenDhikrIds = hiddenDhikrIds,
                personalDhikrStorageError = personalDhikrStorageError,
                onSavePersonalDhikr = { record ->
                    val nextLibrary = PersonalDhikrLibrary(personalDhikrLibrary.records.filterNot { it.id == record.id } + record)
                    runCatching { personalDhikrLibraryStore.save(nextLibrary) }
                        .map {
                            personalDhikrLibrary = nextLibrary
                            personalDhikrStorageError = null
                            targets = targets + (record.id to record.defaultRepetitionCount)
                            customTargets = customTargets + (record.id to true)
                            prefs.edit().putInt("target_" + record.id, record.defaultRepetitionCount).putBoolean("custom_" + record.id, true).apply()
                            if (progress[record.id] == null) progress = progress + (record.id to counterProgressRepository.load(record.id))
                            true
                        }.getOrElse { failure ->
                            personalDhikrStorageError = failure.message ?: "تعذر حفظ مكتبة الأذكار الشخصية."
                            android.widget.Toast.makeText(context, personalDhikrStorageError, android.widget.Toast.LENGTH_LONG).show()
                            false
                        }
                },
                onMovePersonalDhikrToTrash = { id ->
                    runCatching {
                        trashRepository.moveToTrash(id, System.currentTimeMillis())
                        trashEntries = trashRepository.loadAll()
                        hiddenDhikrIds = trashRepository.hiddenIds()
                        true
                    }.getOrElse { failure ->
                        android.widget.Toast.makeText(context, failure.message ?: "تعذر نقل الذكر إلى السلة.", android.widget.Toast.LENGTH_LONG).show()
                        false
                    }
                },
                onReorderPersonalDhikr = { orderedVisibleIds ->
                    val movingIds = orderedVisibleIds.toSet()
                    val byId = personalDhikrLibrary.records.associateBy { it.id }
                    val iterator = orderedVisibleIds.iterator()
                    val reordered = personalDhikrLibrary.records.map { record ->
                        if (record.id in movingIds && iterator.hasNext()) byId[iterator.next()] ?: record else record
                    }
                    val nextLibrary = PersonalDhikrLibrary(reordered)
                    runCatching { personalDhikrLibraryStore.save(nextLibrary) }
                        .onSuccess {
                            personalDhikrLibrary = nextLibrary
                            personalDhikrStorageError = null
                        }
                        .onFailure { failure ->
                            personalDhikrStorageError = failure.message ?: "تعذر حفظ ترتيب الأذكار الشخصية."
                            android.widget.Toast.makeText(context, personalDhikrStorageError, android.widget.Toast.LENGTH_LONG).show()
                        }
                },
                userDhikrGroups = userDhikrGroupTree?.let {
                    ai.bfb.azkar.domain.groups.UserDhikrGroupTreeValidator.ordered(it.groups)
                }.orEmpty(),
                onUserGroupTreeChanged = { userGroupTreeRevision++ },
                appearanceContent = { renderAppearanceStudio(true) },
                onOpenDailyEncyclopediaManager = {
                    returnToManagementCenterAfterSettings = false
                    discardPendingHomeAppearanceDraft()
                    showSettings = false
                    showAzkarManagementCenter = true
                },
                onOpenContentManagement = {
                    returnToManagementCenterAfterSettings = false
                    returnToSettingsAfterContentManagement = true
                    discardPendingHomeAppearanceDraft()
                    showSettings = false
                    showHomeDashboard = false
                    showContentManagement = true
                },
                onOpenAzkarManagementCenter = {
                    returnToManagementCenterAfterSettings = false
                    discardPendingHomeAppearanceDraft()
                    showSettings = false
                    showHomeDashboard = false
                    showAzkarManagementCenter = true
                },
                onOpenWidgetStudio = {
                    returnToManagementCenterAfterSettings = false
                    discardPendingHomeAppearanceDraft()
                    showSettings = false
                    returnToPrayerAfterWidgetStudio = false
                    returnToSettingsAfterWidgetStudio = true
                    showWidgetStudio = true
                },
                onOpenPrayerDashboard = {
                    returnToDailyPlanAfterPrayerDashboard = false
                    returnToManagementCenterAfterSettings = false
                    discardPendingHomeAppearanceDraft()
                    showSettings = false
                    returnToSettingsAfterPrayerDashboard = true
                    showPrayerDashboard = true
                },
                onOpenQuranReader = {
                    returnToManagementCenterAfterSettings = false
                    discardPendingHomeAppearanceDraft()
                    showSettings = false
                    showHomeDashboard = false
                    showPrayerDashboard = false
                    showContentManagement = false
                    showWidgetStudio = false
                    openQuranReaderDestination()
                },
                quranReadingPreferences = quranReadingPreferences,
                onUpdateQuranReadingPreferences = { value ->
                    runCatching { quranReadingSettingsRepository.saveReading(value) }
                        .onSuccess { quranReadingPreferences = value }
                        .onFailure { android.widget.Toast.makeText(context, it.message ?: "تعذر حفظ إعدادات المصحف", android.widget.Toast.LENGTH_SHORT).show() }
                },
                initialSection = settingsInitialSection,
                onDismiss = {
                    discardPendingHomeAppearanceDraft()
                    showSettings = false
                    settingsInitialSection = "general"
                    if (returnToManagementCenterAfterSettings) {
                        returnToManagementCenterAfterSettings = false
                        showAzkarManagementCenter = true
                    }
                }
            )
            }
            }
        }
                
            val bubbleDhikrCandidates = remember(visibleAdhkar, bubblePreferences.longTextDisplayEnabled) {
                val sourceCandidates = visibleAdhkar.map { BubbleDhikrCandidate(id = it.id, text = it.text) }
                BubbleDhikrSelector.filterForDisplay(sourceCandidates, bubblePreferences.longTextDisplayEnabled)
            }
            var bubbleDhikrId by remember(bubbleDhikrCandidates) {
                mutableStateOf(bubbleDhikrCandidates.firstOrNull()?.id)
            }
            val bubbleDhikr = bubbleDhikrCandidates.firstOrNull { it.id == bubbleDhikrId }
                ?: bubbleDhikrCandidates.firstOrNull()
            val bubbleDhikrText = bubbleDhikr?.text.orEmpty()
            val overlayContext = LocalContext.current
            LaunchedEffect(bubblePreferences, bubbleDhikrText) {
                OutsideAppDhikrBubbleService.sync(
                    overlayContext,
                    bubblePreferences,
                    bubbleDhikrText,
                    appForeground = true
                )
            }

            if (bubblePreferences.enabled && bubblePreferences.showInApp && bubblePreferences.chainEnabled) {
                ChainOfBubblesOverlay(
                    preferences = bubblePreferences,
                    candidates = bubbleDhikrCandidates
                )
            }

            if (bubblePreferences.enabled && bubblePreferences.showInApp && !bubbleDismissed && bubbleDhikrText.isNotBlank()) {
                DhikrFloatingBubbleOverlay(
                    preferences = bubblePreferences,
                    dhikrText = bubbleDhikrText,
                    onRequestNextDhikr = {
                        BubbleDhikrSelector.next(bubbleDhikrId, bubbleDhikrCandidates)?.let { next ->
                            bubbleDhikrId = next.id
                        }
                    },
                    onDismiss = { bubbleDismissed = true }
                )
            }
}
        }
    }
}

@Composable
internal fun DailyPlanAdhkarReadingCard(
    dhikr: Dhikr,
    target: Int,
    count: Int,
    palette: Palette,
    fontScale: Float,
    fontFamilyChoice: FontFamilyChoice,
    letterSpacing: Float,
    lineSpacing: Float,
    cardCornerRadius: Float,
    reduceMotion: Boolean,
    showVerificationColors: Boolean,
    verificationColorStyle: String,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    onResetCounter: () -> Unit
) {
    val reorderState = rememberLazyListState()
    AdhkarReadingCard(
        dhikr = dhikr,
        showVerificationColors = showVerificationColors,
        verificationColorStyle = verificationColorStyle,
        onEditDhikr = {},
        onDismissCompleted = {},
        onReorderDrop = {},
        isReorderTarget = false,
        onReorderTargetChanged = {},
        reorderListState = reorderState,
        reorderVisibleIds = listOf(dhikr.id),
        target = target.coerceAtLeast(1),
        count = count.coerceAtLeast(0),
        targetOptions = emptyList(),
        isFavorite = false,
        onToggleFavorite = {},
        note = "",
        onSaveNote = {},
        onMoveToTrash = {},
        fontScale = fontScale,
        fontFamilyChoice = fontFamilyChoice,
        letterSpacing = letterSpacing,
        lineSpacing = lineSpacing,
        cardCornerRadius = cardCornerRadius,
        reduceMotion = reduceMotion,
        palette = palette,
        onLongPressSelect = {},
        onIncrement = onIncrement,
        onDecrement = onDecrement,
        onResetCounter = onResetCounter,
        onSetTarget = {},
        showManagementActions = false
    )
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AppearanceSheet(
    fontFamily: FontFamilyChoice,
    adhkarFontFamily: FontFamilyChoice,
    adhkarLetterSpacing: Float,
    lineSpacing: Float,
    cardCornerRadius: Float,
    adhkarCardDesign: AdhkarCardDesign,
    palette: Palette,
    fontScale: Float,
    quranFontScale: Float,
    onDismiss: () -> Unit,
    onFont: (Float) -> Unit,
    onQuranFont: (Float) -> Unit,
    onFontFamily: (FontFamilyChoice) -> Unit,
    onAdhkarFontFamily: (FontFamilyChoice) -> Unit,
    onAdhkarLetterSpacing: (Float) -> Unit,
    onLineSpacing: (Float) -> Unit,
    onCardCornerRadius: (Float) -> Unit,
    onAdhkarCardDesign: (AdhkarCardDesign) -> Unit,
    onResetAppearance: () -> Unit,
    appearanceMode: AppearanceMode,
    iconStyle: IconStyleOption,
    onIconStyle: (IconStyleOption) -> Unit,
    themeId: ThemeId,
    reduceMotion: Boolean,
    hapticsEnabled: Boolean,
    soundEnabled: Boolean,
    glassEnabled: Boolean,
    glassOpacity: Float,
    glassGlow: Float,
    glassIconScale: Float,
    glassMaterial: GlassMaterial,
    homeAppearance: ai.bfb.azkar.domain.settings.HomeAppearanceSettings,
    homeImageImportStatus: String?,
    onHomePickImages: () -> Unit,
    onHomeApply: () -> Unit,
    onHomeCancel: () -> Unit,
    onHomePatch: (ai.bfb.azkar.domain.settings.HomeAppearanceSettings) -> Unit,
    onHomeSelectImage: (String) -> Unit,
    onHomeRemoveImage: (String) -> Unit,
    onHomeCardStyle: (HomeCardStyle) -> Unit,
    onHomeCardOpacity: (Float) -> Unit,
    onHomeCardRadius: (Float) -> Unit,
    onHomeCardPadding: (Float) -> Unit,
    onHomeSectionSpacing: (Float) -> Unit,
    onHomeDensity: (HomeDensity) -> Unit,
    onHomeIconFamily: (HomeIconFamily) -> Unit,
    onHomeIconScale: (Float) -> Unit,
    onHomeFollowGlobalTypography: (Boolean) -> Unit,
    onHomeFontScale: (Float) -> Unit,
    onHomeFontFamily: (FontFamilyChoice) -> Unit,
    onGlassEnabled: (Boolean) -> Unit,
    onGlassOpacity: (Float) -> Unit,
    onGlassGlow: (Float) -> Unit,
    onGlassIconScale: (Float) -> Unit,
    onGlassMaterial: (GlassMaterial) -> Unit,
    onReduceMotion: (Boolean) -> Unit,
    onHaptics: (Boolean) -> Unit,
    onSound: (Boolean) -> Unit,
    onAppearanceMode: (AppearanceMode) -> Unit,
    onThemeId: (ThemeId) -> Unit,
    isDarkAppearance: Boolean,
    themePaletteCustomizations: Map<ThemeId, ThemePaletteCustomization>,
    onThemePaletteCustomization: (ThemeId, ThemePaletteCustomization?) -> Unit,
    embedded: Boolean = false,
) {
    val previewContext = LocalContext.current
    var showResetConfirmation by remember { mutableStateOf(false) }
    val studioContent: @Composable () -> Unit = {
        Column(Modifier.fillMaxWidth().then(if (embedded) Modifier else Modifier.verticalScroll(rememberScrollState())).padding(horizontal = 22.dp).padding(bottom = 30.dp)) {
            Text("استوديو المظهر", color = palette.text, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text("تحكم في وضع العرض والخطوط وتنسيق البطاقات وإمكانية الاستخدام.", color = palette.muted, fontSize = 13.sp)
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(15.dp)).background(palette.surface)
                    .border(1.dp, palette.accent.copy(alpha = .18f), RoundedCornerShape(15.dp)).padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("أسلوب الأيقونات", color = palette.text, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                Text("يُطبّق على الأيقونات المدعومة في الرئيسية ومراكز التطبيق.", color = palette.muted, fontSize = 10.sp)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(IconStyleOption.REFINED_LINE to "خطي", IconStyleOption.FILLED to "ممتلئ", IconStyleOption.SUBTLE_3D to "ثلاثي هادئ").forEach { (style, label) ->
                        FilterChip(
                            selected = iconStyle == style,
                            onClick = { onIconStyle(style) },
                            label = { Text(label, fontSize = 10.sp) },
                            leadingIcon = {
                                resolveAzkarIconDrawable(AzkarIconTokens.ADHKAR_MORNING, style)?.let { iconRes ->
                                    Icon(painter = painterResource(iconRes), contentDescription = null,
                                        tint = if (style == IconStyleOption.SUBTLE_3D) Color.Unspecified else palette.accent,
                                        modifier = Modifier.size(16.dp))
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
            var expandedStudioSections by remember { mutableStateOf(setOf("theme")) }
            fun toggleStudioSection(key: String) {
                expandedStudioSections = if (key in expandedStudioSections) expandedStudioSections - key else expandedStudioSections + key
            }
            Spacer(Modifier.height(12.dp))
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(17.dp)).background(palette.surface).border(1.dp, palette.accent.copy(alpha = .16f), RoundedCornerShape(17.dp)).padding(12.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Row(Modifier.fillMaxWidth().clickable { toggleStudioSection("theme") }, verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Palette, contentDescription = null, tint = palette.accent, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text("الثيم والألوان", color = palette.text, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("12 ثيمًا موحدًا، لكل منها وضع فاتح وداكن متناسقان", color = palette.muted, fontSize = 10.sp)
                    }
                    Icon(if ("theme" in expandedStudioSections) Icons.Default.ExpandLess else Icons.Default.ExpandMore, contentDescription = null, tint = palette.accent)
                }
                if ("theme" in expandedStudioSections) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Brightness6, contentDescription = null, tint = palette.accent, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(7.dp))
                        Text("وضع العرض", color = palette.text, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(selected = appearanceMode == AppearanceMode.SYSTEM, onClick = { onAppearanceMode(AppearanceMode.SYSTEM) }, label = { Text("حسب الجهاز") })
                        FilterChip(selected = appearanceMode == AppearanceMode.LIGHT, onClick = { onAppearanceMode(AppearanceMode.LIGHT) }, label = { Text("فاتح") })
                        FilterChip(selected = appearanceMode == AppearanceMode.DARK, onClick = { onAppearanceMode(AppearanceMode.DARK) }, label = { Text("داكن") })
                    }
                    var showAllThemes by remember { mutableStateOf(false) }
                    val visibleThemeOptions = if (showAllThemes) AzkarVisualTokens.selectableThemes else AzkarVisualTokens.selectableThemes.take(8)
                    Text("هويات أذكار — 8 ثيمات أساسية", color = palette.text, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                    Text("اختر الهوية من معاينة ألوان حقيقية، وسيُطبّق الاختيار على التطبيق والويدجت.", color = palette.muted, fontSize = 10.sp)
                    visibleThemeOptions.chunked(2).forEach { themeRow ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            themeRow.forEach { option ->
                                val themePreview = AzkarVisualTokens.paletteFor(option, isDarkAppearance, themePaletteCustomizations[option])
                                val selectedTheme = themeId == option
                                Surface(
                                    onClick = { onThemeId(option) },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(14.dp),
                                    color = themePreview.background,
                                    border = BorderStroke(if (selectedTheme) 2.dp else 1.dp,
                                        if (selectedTheme) themePreview.accent else themePreview.muted.copy(alpha = .28f))
                                ) {
                                    Column(Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                            Box(Modifier.weight(1f).height(24.dp).clip(RoundedCornerShape(6.dp)).background(themePreview.surface))
                                            Box(Modifier.weight(1f).height(24.dp).clip(RoundedCornerShape(6.dp)).background(themePreview.accent))
                                            Box(Modifier.weight(1f).height(24.dp).clip(RoundedCornerShape(6.dp)).background(themePreview.secondary))
                                        }
                                        Text(AzkarVisualTokens.themeLabel(option), color = themePreview.text, fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                                        Text(if (selectedTheme) "الهوية الحالية" else "معاينة الهوية", color = themePreview.muted, fontSize = 9.sp)
                                    }
                                }
                            }
                            if (themeRow.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                    if (AzkarVisualTokens.selectableThemes.size > 8) {
                        TextButton(onClick = { showAllThemes = !showAllThemes }, modifier = Modifier.align(Alignment.End)) {
                            Text(if (showAllThemes) "عرض الثيمات الأساسية فقط" else "عرض كل الثيمات (${AzkarVisualTokens.selectableThemes.size})", color = palette.accent, fontSize = 11.sp)
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        val lightPreview = AzkarVisualTokens.paletteFor(themeId, false, themePaletteCustomizations[themeId])
                        val darkPreview = AzkarVisualTokens.paletteFor(themeId, true, themePaletteCustomizations[themeId])
                        listOf("فاتح" to lightPreview, "داكن" to darkPreview).forEach { (label, preview) ->
                            Column(
                                Modifier.weight(1f).clip(RoundedCornerShape(13.dp))
                                    .background(preview.background)
                                    .border(1.dp, preview.accent.copy(alpha = 0.55f), RoundedCornerShape(13.dp))
                                    .padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(label, color = preview.text, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                Box(Modifier.fillMaxWidth().height(24.dp).clip(RoundedCornerShape(7.dp)).background(preview.surface).border(1.dp, preview.accent.copy(alpha = 0.5f), RoundedCornerShape(7.dp)))
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                    Box(Modifier.size(12.dp).clip(CircleShape).background(preview.accent))
                                    Text(AzkarVisualTokens.themeLabel(themeId), color = preview.text, fontSize = 9.sp)
                                }
                            }
                        }
                    }
                    val themeBase = AzkarVisualTokens.paletteFor(themeId, isDarkAppearance, themePaletteCustomizations[themeId])
                    val activeThemeColors = themePaletteCustomizations[themeId]?.let { if (isDarkAppearance) it.dark else it.light }
                    var draftBackground by remember(themeId, isDarkAppearance, themePaletteCustomizations) { mutableStateOf(activeThemeColors?.background ?: themeBase.background.toHexRgb()) }
                    var draftSurface by remember(themeId, isDarkAppearance, themePaletteCustomizations) { mutableStateOf(activeThemeColors?.surface ?: themeBase.surface.toHexRgb()) }
                    var draftAccent by remember(themeId, isDarkAppearance, themePaletteCustomizations) { mutableStateOf(activeThemeColors?.accent ?: themeBase.accent.toHexRgb()) }
                    var draftText by remember(themeId, isDarkAppearance, themePaletteCustomizations) { mutableStateOf(activeThemeColors?.text ?: themeBase.text.toHexRgb()) }
                    var draftMuted by remember(themeId, isDarkAppearance, themePaletteCustomizations) { mutableStateOf(activeThemeColors?.muted ?: themeBase.muted.toHexRgb()) }
                    var draftSecondary by remember(themeId, isDarkAppearance, themePaletteCustomizations) { mutableStateOf(activeThemeColors?.secondary ?: themeBase.secondary.toHexRgb()) }
                    var draftTertiary by remember(themeId, isDarkAppearance, themePaletteCustomizations) { mutableStateOf(activeThemeColors?.tertiary ?: themeBase.tertiary.toHexRgb()) }
                    val draftColorsValid = listOf(draftBackground, draftSurface, draftAccent, draftText, draftMuted, draftSecondary, draftTertiary).all { it.matches(Regex("^#[0-9A-Fa-f]{6}$")) }
                    Text("تعديل ألوان الثيم المحدد — ${if (isDarkAppearance) "الوضع الداكن" else "الوضع الفاتح"}", color = palette.text, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                    Text("صيغة HEX مثل #F6F4EF. التعديل محفوظ لهذا الثيم ولهذا الوضع فقط.", color = palette.muted, fontSize = 10.sp)
                    OutlinedTextField(value = draftBackground, onValueChange = { draftBackground = it.uppercase(Locale.US).take(7) }, label = { Text("الخلفية") }, singleLine = true, isError = draftBackground.isNotEmpty() && !draftBackground.matches(Regex("^#[0-9A-Fa-f]{6}$")), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = draftSurface, onValueChange = { draftSurface = it.uppercase(Locale.US).take(7) }, label = { Text("سطح البطاقة") }, singleLine = true, isError = draftSurface.isNotEmpty() && !draftSurface.matches(Regex("^#[0-9A-Fa-f]{6}$")), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = draftAccent, onValueChange = { draftAccent = it.uppercase(Locale.US).take(7) }, label = { Text("اللون البارز") }, singleLine = true, isError = draftAccent.isNotEmpty() && !draftAccent.matches(Regex("^#[0-9A-Fa-f]{6}$")), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = draftText, onValueChange = { draftText = it.uppercase(Locale.US).take(7) }, label = { Text("النص الأساسي") }, singleLine = true, isError = draftText.isNotEmpty() && !draftText.matches(Regex("^#[0-9A-Fa-f]{6}$")), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = draftMuted, onValueChange = { draftMuted = it.uppercase(Locale.US).take(7) }, label = { Text("النص الثانوي") }, singleLine = true, isError = draftMuted.isNotEmpty() && !draftMuted.matches(Regex("^#[0-9A-Fa-f]{6}$")), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = draftSecondary, onValueChange = { draftSecondary = it.uppercase(Locale.US).take(7) }, label = { Text("الزمردي العميق") }, singleLine = true, isError = draftSecondary.isNotEmpty() && !draftSecondary.matches(Regex("^#[0-9A-Fa-f]{6}$")), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = draftTertiary, onValueChange = { draftTertiary = it.uppercase(Locale.US).take(7) }, label = { Text("الزمردي المتوسط") }, singleLine = true, isError = draftTertiary.isNotEmpty() && !draftTertiary.matches(Regex("^#[0-9A-Fa-f]{6}$")), modifier = Modifier.fillMaxWidth())
                    val draftPalette = if (draftColorsValid) {
                        val edited = ThemePaletteColors(draftBackground, draftSurface, draftAccent, draftText, draftMuted, draftSecondary, draftTertiary)
                        val existing = themePaletteCustomizations[themeId]
                        val draftCustomization = if (isDarkAppearance) {
                            (existing ?: ThemePaletteCustomization(dark = edited)).copy(dark = edited)
                        } else {
                            (existing ?: ThemePaletteCustomization(light = edited)).copy(light = edited)
                        }
                        AzkarVisualTokens.paletteFor(themeId, isDarkAppearance, draftCustomization)
                    } else themeBase
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Button(onClick = {
                            val edited = ThemePaletteColors(draftBackground, draftSurface, draftAccent, draftText, draftMuted, draftSecondary, draftTertiary)
                            val existing = themePaletteCustomizations[themeId]
                            val next = if (isDarkAppearance) {
                                if (existing == null) ThemePaletteCustomization(dark = edited) else existing.copy(dark = edited)
                            } else {
                                if (existing == null) ThemePaletteCustomization(light = edited) else existing.copy(light = edited)
                            }
                            onThemePaletteCustomization(themeId, next)
                        }, enabled = draftColorsValid, modifier = Modifier.weight(1f)) { Text("حفظ ألوان الثيم") }
                        OutlinedButton(onClick = {
                            val existing = themePaletteCustomizations[themeId]
                            val remaining = existing?.let {
                                if (isDarkAppearance) it.light?.let { light -> ThemePaletteCustomization(light = light) }
                                else it.dark?.let { dark -> ThemePaletteCustomization(dark = dark) }
                            }
                            onThemePaletteCustomization(themeId, remaining)
                        }, enabled = activeThemeColors != null, modifier = Modifier.weight(1f)) { Text("استعادة ألوان الوضع الحالي") }
                    }
                    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(draftPalette.background).padding(10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Column(Modifier.weight(1f)) {
                            Text("عنوان البطاقة", color = draftPalette.text, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text("نص ثانوي • عداد ٣٣ / ١٠٠", color = draftPalette.muted, fontSize = 10.sp)
                        }
                        Box(Modifier.size(13.dp).clip(CircleShape).background(draftPalette.accent))
                        Surface(color = draftPalette.accent, shape = RoundedCornerShape(8.dp)) {
                            Text("زر", color = bestOnColor(draftPalette.accent), fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
                        }
                    }
                    Text("يُطبّق الاختيار على شاشات التطبيق مع الاحتفاظ بوضع الفاتح والداكن.", color = palette.muted, fontSize = 10.sp)
                }
            }
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(17.dp)).background(palette.surface).border(1.dp, palette.accent.copy(alpha = .16f), RoundedCornerShape(17.dp)).padding(12.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Row(Modifier.fillMaxWidth().clickable { toggleStudioSection("glass") }, verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Layers, contentDescription = null, tint = palette.accent, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text("الأسطح الزجاجية", color = palette.text, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("الخامة والشفافية والإضاءة", color = palette.muted, fontSize = 10.sp)
                    }
                    Icon(if ("glass" in expandedStudioSections) Icons.Default.ExpandLess else Icons.Default.ExpandMore, contentDescription = null, tint = palette.accent)
                }
                if ("glass" in expandedStudioSections) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("تفعيل الأسطح الزجاجية", color = palette.text, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            Text("شفافية البطاقات والأسطح المشتركة", color = palette.muted, fontSize = 10.sp)
                        }
                        Switch(checked = glassEnabled, onCheckedChange = onGlassEnabled)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.BlurOn, contentDescription = null, tint = palette.accent, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(7.dp))
                        Text("خامة الزجاج", color = palette.text, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        listOf(GlassMaterial.FROSTED to "ضبابي", GlassMaterial.CRYSTAL to "بلوري", GlassMaterial.LIQUID to "سائل", GlassMaterial.CLEAR to "شفاف").forEach { (kind, label) ->
                            FilterChip(selected = glassMaterial == kind, onClick = { onGlassMaterial(kind) }, label = { Text(label, fontSize = 10.sp) }, enabled = glassEnabled)
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Opacity, contentDescription = null, tint = palette.accent, modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(7.dp))
                        Text("شفافية بطاقات الشاشة الرئيسية ${(glassOpacity * 100).toInt()}%", color = palette.text, fontSize = 11.sp)
                    }
                    Slider(value = glassOpacity, onValueChange = onGlassOpacity, valueRange = 0.35f..0.95f, enabled = glassEnabled)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.WbSunny, contentDescription = null, tint = palette.accent, modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(7.dp))
                        Text("الإضاءة ${(glassGlow * 100).toInt()}%", color = palette.text, fontSize = 11.sp)
                    }
                    Slider(value = glassGlow, onValueChange = onGlassGlow, valueRange = 0f..1f, enabled = glassEnabled)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.PhotoSizeSelectLarge, contentDescription = null, tint = palette.accent, modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(7.dp))
                        Text("حجم الأيقونات ${(glassIconScale * 100).toInt()}%", color = palette.text, fontSize = 11.sp)
                    }
                    Slider(value = glassIconScale, onValueChange = onGlassIconScale, valueRange = .8f..1.4f, enabled = glassEnabled)
                }
            }
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(17.dp)).background(palette.surface).border(1.dp, palette.accent.copy(alpha = .16f), RoundedCornerShape(17.dp)).padding(12.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Row(Modifier.fillMaxWidth().clickable { toggleStudioSection("typography") }, verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.TextFields, contentDescription = null, tint = palette.accent, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text("الخط والقراءة", color = palette.text, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("نوع الخط والحجم وتباعد السطور", color = palette.muted, fontSize = 10.sp)
                    }
                    Icon(if ("typography" in expandedStudioSections) Icons.Default.ExpandLess else Icons.Default.ExpandMore, contentDescription = null, tint = palette.accent)
                }
                if ("typography" in expandedStudioSections) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.FontDownload, contentDescription = null, tint = palette.accent, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(7.dp))
                        Text("عائلة الخط", color = palette.text, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                    }
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        listOf(
                            FontFamilyChoice.SYSTEM to "IBM Plex • افتراضي",
                            FontFamilyChoice.SANS to "Readex",
                            FontFamilyChoice.IBM_PLEX_ARABIC to "IBM Plex",
                            FontFamilyChoice.NOTO_KUFI_ARABIC to "كوفي",
                            FontFamilyChoice.SERIF to "نسخي",
                            FontFamilyChoice.MONOSPACE to "ثابت"
                        ).forEach { (choice, label) ->
                            FilterChip(selected = fontFamily == choice, onClick = { onFontFamily(choice) }, label = { Text(label, fontSize = 10.sp) })
                        }
                    }
                    Text("تباعد حروف الذكر ${(adhkarLetterSpacing * 100).toInt()}%", color = palette.text, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                    Slider(value = adhkarLetterSpacing, onValueChange = onAdhkarLetterSpacing, valueRange = 0f..2f)
                    Text("خط الأذكار بشكل مستقل", color = palette.text, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                    Text("يغيّر نصوص الأذكار فقط دون تغيير خط القوائم والإعدادات.", color = palette.muted, fontSize = 10.sp)
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        listOf(
                            FontFamilyChoice.SYSTEM to "IBM Plex • افتراضي",
                            FontFamilyChoice.SANS to "Readex",
                            FontFamilyChoice.IBM_PLEX_ARABIC to "IBM Plex",
                            FontFamilyChoice.NOTO_NASKH_ARABIC to "نسخ واضح",
                            FontFamilyChoice.NOTO_KUFI_ARABIC to "كوفي",
                            FontFamilyChoice.AMIRI_QURAN to "أميري قرآن",
                            FontFamilyChoice.SERIF to "نسخي"
                        ).forEach { (choice, label) ->
                            FilterChip(selected = adhkarFontFamily == choice, onClick = { onAdhkarFontFamily(choice) }, label = { Text(label, fontSize = 10.sp) })
                        }
                    }
                    Text("أنماط قراءة الأذكار", color = palette.text, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                    Text("تضبط حجم نص الذكر وتباعد السطور فقط. حجم القرآن مستقل ويمكن ضبطه في القسم التالي.", color = palette.muted, fontSize = 10.sp, lineHeight = 15.sp)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(
                            Triple("متوازن", 1.0f, 1.0f),
                            Triple("مريح", 1.2f, 1.12f),
                            Triple("مكبّر", 1.5f, 1.2f)
                        ).forEach { preset ->
                            Surface(
                                modifier = Modifier.weight(1f).clip(RoundedCornerShape(10.dp)).clickable {
                                    onFont(preset.second)
                                    onLineSpacing(preset.third)
                                    onFontFamily(if (preset.first == "متوازن") FontFamilyChoice.SYSTEM else FontFamilyChoice.SERIF)
                                },
                                color = if (kotlin.math.abs(fontScale - preset.second) < .025f &&
                                    kotlin.math.abs(lineSpacing - preset.third) < .025f) palette.accent.copy(alpha = .18f) else palette.surface,
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Column(Modifier.padding(vertical = 9.dp, horizontal = 5.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(preset.first, color = palette.text, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    Text("${(preset.second * 100).toInt()}%", color = palette.muted, fontSize = 9.sp)
                                }
                            }
                        }
                    }
                    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(13.dp)).background(palette.surface).padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("معاينة مباشرة", color = palette.muted, fontSize = 10.sp, modifier = Modifier.weight(1f))
                            Text("${(fontScale * 100).toInt()}%", color = palette.accent, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }
                        Text("سُبْحَانَ اللَّهِ وَبِحَمْدِهِ", color = palette.text, fontSize = (18 * fontScale).sp, lineHeight = (31 * fontScale * lineSpacing).sp, fontFamily = AzkarFonts.forChoice(previewContext, fontFamily), fontWeight = if (fontFamily == FontFamilyChoice.AMIRI_QURAN) FontWeight.Bold else FontWeight.Medium, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                        Text("ذكر تجريبي لمعاينة وضوح القراءة.", color = palette.muted, fontSize = (10 * fontScale).sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                        Text("معاينة خط الأذكار", color = palette.muted, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                        Text(
                            "الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ",
                            color = palette.text,
                            fontSize = (19 * fontScale).sp,
                            lineHeight = (34 * fontScale * lineSpacing).sp,
                            fontFamily = AzkarFonts.forChoice(previewContext, adhkarFontFamily),
                            fontWeight = if (adhkarFontFamily == FontFamilyChoice.AMIRI_QURAN) FontWeight.Bold else FontWeight.Medium,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.FormatSize, contentDescription = null, tint = palette.accent, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(7.dp))
                        Text("حجم الخط", color = palette.text, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("أ", color = palette.text, fontSize = 13.sp)
                        Slider(value = fontScale, onValueChange = onFont, valueRange = .8f..2.0f, modifier = Modifier.weight(1f))
                        Text("أ", color = palette.text, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        listOf(.8f, 1f, 1.2f, 1.5f, 1.75f, 2f).forEach { preset ->
                            val active = kotlin.math.abs(fontScale - preset) < .025f
                            Surface(Modifier.weight(1f).clip(RoundedCornerShape(9.dp)).clickable { onFont(preset) }, color = if (active) palette.accent.copy(alpha = .18f) else palette.surface, shape = RoundedCornerShape(9.dp)) {
                                Text("${(preset * 100).toInt()}", modifier = Modifier.padding(vertical = 8.dp), color = if (active) palette.accent else palette.muted, fontSize = 9.sp, fontWeight = if (active) FontWeight.Bold else FontWeight.Medium, textAlign = TextAlign.Center, maxLines = 1)
                            }
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.FormatLineSpacing, contentDescription = null, tint = palette.accent, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(7.dp))
                        Text("تباعد السطور ${(lineSpacing * 100).toInt()}%", color = palette.text, fontSize = 11.sp)
                    }
                    Slider(value = lineSpacing, onValueChange = onLineSpacing, valueRange = .85f..1.6f)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        listOf(
                            "مضغوط" to .9f,
                            "متوازن" to 1.0f,
                            "مريح" to 1.2f,
                            "واسع" to 1.4f
                        ).forEach { (label, value) ->
                            val active = kotlin.math.abs(lineSpacing - value) < .025f
                            Surface(
                                Modifier.weight(1f).clip(RoundedCornerShape(9.dp)).clickable { onLineSpacing(value) },
                                color = if (active) palette.accent.copy(alpha = .18f) else palette.surface,
                                shape = RoundedCornerShape(9.dp)
                            ) {
                                Text(
                                    label,
                                    modifier = Modifier.padding(vertical = 8.dp, horizontal = 2.dp),
                                    color = if (active) palette.accent else palette.muted,
                                    fontSize = 9.sp,
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                    Text("تصميم كروت الأذكار", color = palette.text, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                    Text("تطبيق موحد على القراءة والخطة والجلسات، مع الاحتفاظ بالتصميم السابق للرجوع إليه.", color = palette.muted, fontSize = 10.sp, lineHeight = 15.sp)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(selected = adhkarCardDesign == AdhkarCardDesign.NEW, onClick = { onAdhkarCardDesign(AdhkarCardDesign.NEW) }, label = { Text("التصميم الجديد") })
                        FilterChip(selected = adhkarCardDesign == AdhkarCardDesign.CLASSIC, onClick = { onAdhkarCardDesign(AdhkarCardDesign.CLASSIC) }, label = { Text("التصميم القديم") })
                    }
                    HorizontalDivider(color = palette.accent.copy(alpha = .14f))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Book, contentDescription = null, tint = palette.accent, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(7.dp))
                        Text("حجم خط القرآن بشكل مستقل", color = palette.text, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                        Spacer(Modifier.weight(1f))
                        Text("${(quranFontScale * 100).toInt()}%", color = palette.accent, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                    Text("هذا التحكم يغيّر حجم نص المصحف فقط، دون التأثير على الأذكار أو بقية الواجهة.", color = palette.muted, fontSize = 10.sp)
                    Slider(value = quranFontScale, onValueChange = onQuranFont, valueRange = .8f..2.0f)
                    Column(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                            .background(palette.surface).padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text("معاينة خط المصحف", color = palette.muted, fontSize = 10.sp)
                        Text(
                            "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                            color = palette.text,
                            fontFamily = AzkarFonts.amiriQuran(LocalContext.current),
                            fontSize = (20 * quranFontScale).sp,
                            lineHeight = (40 * quranFontScale).sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text("المعاينة توضح الحجم فقط؛ النص القرآني الفعلي لا يتغير.", color = palette.muted, fontSize = 9.sp)
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        listOf(.8f, 1f, 1.2f, 1.5f, 1.75f, 2f).forEach { preset ->
                            val active = kotlin.math.abs(quranFontScale - preset) < .025f
                            Surface(Modifier.weight(1f).clip(RoundedCornerShape(9.dp)).clickable { onQuranFont(preset) }, color = if (active) palette.accent.copy(alpha = .18f) else palette.surface, shape = RoundedCornerShape(9.dp)) {
                                Text("${(preset * 100).toInt()}", modifier = Modifier.padding(vertical = 8.dp), color = if (active) palette.accent else palette.muted, fontSize = 9.sp, fontWeight = if (active) FontWeight.Bold else FontWeight.Medium, textAlign = TextAlign.Center, maxLines = 1)
                            }
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.RoundedCorner, contentDescription = null, tint = palette.accent, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(7.dp))
                        Text("استدارة البطاقات ${cardCornerRadius.toInt()}", color = palette.text, fontSize = 11.sp)
                    }
                    Slider(value = cardCornerRadius, onValueChange = onCardCornerRadius, valueRange = 8f..30f)
                }
            }
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(17.dp)).background(palette.surface).border(1.dp, palette.accent.copy(alpha = .16f), RoundedCornerShape(17.dp)).padding(12.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Row(Modifier.fillMaxWidth().clickable { toggleStudioSection("home") }, verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.DashboardCustomize, contentDescription = null, tint = palette.accent, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text("تنسيق الصفحة الرئيسية", color = palette.text, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("خلفية وصور وتنسيق الكروت والأيقونات", color = palette.muted, fontSize = 10.sp)
                    }
                    Icon(if ("home" in expandedStudioSections) Icons.Default.ExpandLess else Icons.Default.ExpandMore, contentDescription = null, tint = palette.accent)
                }
                if ("home" in expandedStudioSections) {
                    var selectedHomeCardKey by remember { mutableStateOf("today_plan") }
                    val homeCardChoices = listOf("next_prayer" to "الصلاة القادمة", "today_plan" to "خطة اليوم", "morning" to "أذكار الصباح", "evening" to "أذكار المساء", "weekly" to "النشاط الأسبوعي", "quran" to "القرآن", "after_prayer" to "أذكار الصلاة", "favorites" to "المفضلة", "widgets" to "الودجات", "settings" to "الإعدادات")
                    val selectedCardOverride = homeAppearance.cardOverrides[selectedHomeCardKey] ?: HomeCardOverride()
                    Text("خلفية الصور", color = palette.text, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text("تُحفظ الصور داخل التطبيق • حتى 12 صورة • 20 ميجابايت للصورة", color = palette.muted, fontSize = 10.sp)
                    OutlinedButton(onClick = onHomePickImages, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Default.AddPhotoAlternate, contentDescription = null); Spacer(Modifier.width(7.dp)); Text("إضافة صور من الجهاز (حتى 12 صورة)") }
                    homeImageImportStatus?.let { Text(it, color = palette.muted, fontSize = 10.sp) }
                    if (homeAppearance.backgroundImageUris.isNotEmpty()) {
                        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            homeAppearance.backgroundImageUris.forEachIndexed { index, uri ->
                                HomeImageLibraryItem(
                                    uri = uri,
                                    label = "صورة " + (index + 1),
                                    selected = homeAppearance.selectedBackgroundImageUri == uri,
                                    onSelect = { onHomeSelectImage(uri) },
                                    onRemove = { onHomeRemoveImage(uri) }
                                )
                            }
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("ملاءمة الصورة", color = palette.text, fontSize = 11.sp, modifier = Modifier.weight(1f))
                        listOf(HomeBackgroundFit.CROP to "قص", HomeBackgroundFit.FIT to "احتواء", HomeBackgroundFit.FILL_BOUNDS to "ملء").forEach { (fit, label) -> FilterChip(selected = homeAppearance.backgroundFit == fit, onClick = { onHomePatch(homeAppearance.copy(backgroundFit = fit)) }, label = { Text(label, fontSize = 9.sp) }) }
                    }
                    Text("طبقة حماية النصوص " + (homeAppearance.overlayOpacity * 100).toInt() + "%", color = palette.text, fontSize = 11.sp)
                    Slider(value = homeAppearance.overlayOpacity.coerceIn(0.25f, 0.85f), onValueChange = { onHomePatch(homeAppearance.copy(overlayOpacity = it)) }, valueRange = 0.25f..0.85f)
                    Text("موضع الصورة أفقيًا ${((homeAppearance.backgroundPositionX * 100).toInt())}%", color = palette.text, fontSize = 11.sp)
                    Slider(value = homeAppearance.backgroundPositionX, onValueChange = { onHomePatch(homeAppearance.copy(backgroundPositionX = it)) }, valueRange = 0f..1f)
                    Text("موضع الصورة رأسيًا ${((homeAppearance.backgroundPositionY * 100).toInt())}%", color = palette.text, fontSize = 11.sp)
                    Slider(value = homeAppearance.backgroundPositionY, onValueChange = { onHomePatch(homeAppearance.copy(backgroundPositionY = it)) }, valueRange = 0f..1f)
                    Text("ألوان الرئيسية تتبع ثيم التطبيق الموحد تلقائيًا؛ لا توجد لوحة ألوان مستقلة للرئيسية.", color = palette.muted, fontSize = 11.sp)
                    Text("نمط الكروت", color = palette.text, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        listOf(HomeCardStyle.SOLID to "صلب", HomeCardStyle.GLASS to "زجاجي", HomeCardStyle.OUTLINED to "محدد", HomeCardStyle.ELEVATED to "بارز").forEach { (style, label) ->
                            FilterChip(selected = homeAppearance.cardStyle == style, onClick = { onHomeCardStyle(style) }, label = { Text(label, fontSize = 10.sp) })
                        }
                    }
                    if (homeAppearance.cardStyle == HomeCardStyle.GLASS) {
                        Text("شفافية الكروت ${(homeAppearance.cardOpacity * 100).toInt()}%", color = palette.text, fontSize = 11.sp)
                        Slider(value = homeAppearance.cardOpacity, onValueChange = onHomeCardOpacity, valueRange = 0.35f..1f)
                    }
                    Text("استدارة الكروت ${homeAppearance.cardCornerRadius.toInt()} dp", color = palette.text, fontSize = 11.sp)
                    Slider(value = homeAppearance.cardCornerRadius, onValueChange = onHomeCardRadius, valueRange = 10f..32f)
                    Text("الحشو الداخلي للكروت ${homeAppearance.cardPaddingDp.toInt()} dp", color = palette.text, fontSize = 11.sp)
                    Slider(value = homeAppearance.cardPaddingDp, onValueChange = onHomeCardPadding, valueRange = 8f..24f)
                    Text("المسافة بين الأقسام ${homeAppearance.sectionSpacingDp.toInt()} dp", color = palette.text, fontSize = 11.sp)
                    Slider(value = homeAppearance.sectionSpacingDp, onValueChange = onHomeSectionSpacing, valueRange = 6f..24f)
                    Text("كثافة الصفحة", color = palette.text, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        listOf(HomeDensity.COMPACT to "مضغوط", HomeDensity.COMFORTABLE to "متوازن", HomeDensity.SPACIOUS to "واسع").forEach { (density, label) ->
                            FilterChip(selected = homeAppearance.density == density, onClick = { onHomeDensity(density) }, label = { Text(label, fontSize = 10.sp) })
                        }
                    }
                    HorizontalDivider(color = palette.accent.copy(alpha = .16f))
                    Text("تخصيص كل كارت", color = palette.text, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(5.dp)) { homeCardChoices.forEach { (key, label) -> FilterChip(selected = selectedHomeCardKey == key, onClick = { selectedHomeCardKey = key }, label = { Text(label, fontSize = 9.sp) }) } }
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) { listOf(HomeCardStyle.SOLID to "صلب", HomeCardStyle.GLASS to "زجاجي", HomeCardStyle.OUTLINED to "محدد", HomeCardStyle.ELEVATED to "بارز").forEach { (style, label) -> FilterChip(selected = (selectedCardOverride.style ?: homeAppearance.cardStyle) == style, onClick = { onHomePatch(homeAppearance.copy(cardOverrides = homeAppearance.cardOverrides + (selectedHomeCardKey to selectedCardOverride.copy(style = style)))) }, label = { Text(label, fontSize = 8.sp) }) } }
                    Text("شفافية الكارت", color = palette.text, fontSize = 10.sp)
                    Slider(value = selectedCardOverride.opacity ?: homeAppearance.cardOpacity, onValueChange = { onHomePatch(homeAppearance.copy(cardOverrides = homeAppearance.cardOverrides + (selectedHomeCardKey to selectedCardOverride.copy(opacity = it)))) }, valueRange = 0.35f..1f)
                    Text("استدارة الكارت", color = palette.text, fontSize = 10.sp)
                    Slider(value = selectedCardOverride.cornerRadius ?: homeAppearance.cardCornerRadius, onValueChange = { onHomePatch(homeAppearance.copy(cardOverrides = homeAppearance.cardOverrides + (selectedHomeCardKey to selectedCardOverride.copy(cornerRadius = it)))) }, valueRange = 10f..32f)
                    Text("حجم خط هذا الكارت", color = palette.text, fontSize = 10.sp)
                    Slider(value = selectedCardOverride.fontScale ?: 1f, onValueChange = { onHomePatch(homeAppearance.copy(cardOverrides = homeAppearance.cardOverrides + (selectedHomeCardKey to selectedCardOverride.copy(fontScale = it)))) }, valueRange = .8f..1.5f)
                    Text("حجم أيقونة هذا الكارت", color = palette.text, fontSize = 10.sp)
                    Slider(value = selectedCardOverride.iconScale ?: 1f, onValueChange = { onHomePatch(homeAppearance.copy(cardOverrides = homeAppearance.cardOverrides + (selectedHomeCardKey to selectedCardOverride.copy(iconScale = it)))) }, valueRange = .75f..1.6f)
                    Text("الحشو الداخلي للكارت", color = palette.text, fontSize = 10.sp)
                    Slider(value = selectedCardOverride.paddingDp ?: homeAppearance.cardPaddingDp, onValueChange = { onHomePatch(homeAppearance.copy(cardOverrides = homeAppearance.cardOverrides + (selectedHomeCardKey to selectedCardOverride.copy(paddingDp = it)))) }, valueRange = 8f..24f)
                    Text("المسافة داخل الكارت", color = palette.text, fontSize = 10.sp)
                    Slider(value = selectedCardOverride.sectionSpacingDp ?: homeAppearance.sectionSpacingDp, onValueChange = { onHomePatch(homeAppearance.copy(cardOverrides = homeAppearance.cardOverrides + (selectedHomeCardKey to selectedCardOverride.copy(sectionSpacingDp = it)))) }, valueRange = 6f..24f)
                    Text("ألوان الكارت تتبع النظام الموحد؛ يمكنك تخصيص الشكل والحجم فقط.", color = palette.muted, fontSize = 10.sp)
                    Text("حجم نصوص الكارت ${((selectedCardOverride.fontScale ?: 1f) * 100).toInt()}%", color = palette.text, fontSize = 10.sp)
                    Slider(value = selectedCardOverride.fontScale ?: 1f, onValueChange = { value -> onHomePatch(homeAppearance.copy(cardOverrides = homeAppearance.cardOverrides + (selectedHomeCardKey to selectedCardOverride.copy(fontScale = value)))) }, valueRange = .8f..1.5f)
                    Text("حجم أيقونة الكارت ${((selectedCardOverride.iconScale ?: 1f) * 100).toInt()}%", color = palette.text, fontSize = 10.sp)
                    Slider(value = selectedCardOverride.iconScale ?: 1f, onValueChange = { value -> onHomePatch(homeAppearance.copy(cardOverrides = homeAppearance.cardOverrides + (selectedHomeCardKey to selectedCardOverride.copy(iconScale = value)))) }, valueRange = .75f..1.6f)
                    TextButton(onClick = { onHomePatch(homeAppearance.copy(cardOverrides = homeAppearance.cardOverrides - selectedHomeCardKey)) }, enabled = selectedHomeCardKey in homeAppearance.cardOverrides) { Icon(Icons.Default.Restore, contentDescription = null); Spacer(Modifier.width(5.dp)); Text("إرجاع الكارت للإعدادات العامة") }
                    Text("مجموعة الأيقونات", color = palette.text, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        listOf(HomeIconFamily.SEMANTIC to "أساسية", HomeIconFamily.ROUNDED to "مستديرة", HomeIconFamily.DUOTONE to "ثنائية", HomeIconFamily.ISLAMIC_GEOMETRIC to "هندسية", HomeIconFamily.SOFT_FILLED to "ممتلئة", HomeIconFamily.ILLUSTRATED to "رسومات أصلية").forEach { (family, label) ->
                            FilterChip(selected = homeAppearance.iconFamily == family, onClick = { onHomeIconFamily(family) }, label = { Text(label, fontSize = 10.sp) })
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("اتباع خط التطبيق العام", color = palette.text, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            Text("أوقفه لتخصيص خط وحجم الصفحة الرئيسية فقط", color = palette.muted, fontSize = 10.sp)
                        }
                        Switch(checked = homeAppearance.followGlobalTypography, onCheckedChange = onHomeFollowGlobalTypography)
                    }
                    if (!homeAppearance.followGlobalTypography) {
                        Text("خط الصفحة الرئيسية", color = palette.text, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        listOf(
                            FontFamilyChoice.SYSTEM to "IBM Plex • افتراضي",
                            FontFamilyChoice.IBM_PLEX_ARABIC to "IBM Plex Arabic",
                            FontFamilyChoice.NOTO_NASKH_ARABIC to "نسخ",
                            FontFamilyChoice.NOTO_KUFI_ARABIC to "كوفي",
                            FontFamilyChoice.SANS to "Sans",
                            FontFamilyChoice.SERIF to "نسخي"
                        ).chunked(3).forEach { row ->
                            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                row.forEach { (choice, label) ->
                                    FilterChip(selected = homeAppearance.fontFamily == choice, onClick = { onHomeFontFamily(choice) }, label = { Text(label, fontSize = 9.sp) })
                                }
                            }
                        }
                        Text("حجم خط الرئيسية ${(homeAppearance.fontScale * 100).toInt()}%", color = palette.text, fontSize = 11.sp)
                        Slider(value = homeAppearance.fontScale, onValueChange = onHomeFontScale, valueRange = .8f..2f)
                        Text("وزن الخط " + homeAppearance.fontWeight, color = palette.text, fontSize = 11.sp)
                        Slider(value = homeAppearance.fontWeight.toFloat(), onValueChange = { onHomePatch(homeAppearance.copy(fontWeight = (it / 100).toInt() * 100)) }, valueRange = 400f..900f, steps = 4)
                        Text("ارتفاع السطر " + (homeAppearance.lineHeightMultiplier * 100).toInt() + "%", color = palette.text, fontSize = 11.sp)
                        Slider(value = homeAppearance.lineHeightMultiplier, onValueChange = { onHomePatch(homeAppearance.copy(lineHeightMultiplier = it)) }, valueRange = .9f..1.6f)
                        Text("تباعد الحروف " + (homeAppearance.letterSpacingEm * 100).toInt() + "%", color = palette.text, fontSize = 11.sp)
                        Slider(value = homeAppearance.letterSpacingEm, onValueChange = { onHomePatch(homeAppearance.copy(letterSpacingEm = it)) }, valueRange = -.02f..0.12f)
                    }
                    Text("حجم أيقونات الرئيسية ${(homeAppearance.iconScale * 100).toInt()}%", color = palette.text, fontSize = 11.sp)
                    Slider(value = homeAppearance.iconScale, onValueChange = onHomeIconScale, valueRange = .75f..1.6f)
                    var previewImage by remember(homeAppearance.selectedBackgroundImageUri) { mutableStateOf<androidx.compose.ui.graphics.ImageBitmap?>(null) }
                    LaunchedEffect(homeAppearance.selectedBackgroundImageUri) {
                        previewImage = if (homeAppearance.selectedBackgroundImageUri.isBlank()) null else withContext(Dispatchers.IO) {
                            loadHomeBackgroundImage(previewContext, homeAppearance.selectedBackgroundImageUri, maxDimension = 900)
                        }
                    }
                    val previewHomeText = palette.text
                    val previewHomeMuted = palette.muted
                    val previewCardStyle = selectedCardOverride.style ?: homeAppearance.cardStyle
                    val previewCardSurface = palette.surface
                    val previewCardOpacity = selectedCardOverride.opacity ?: when (previewCardStyle) {
                        HomeCardStyle.GLASS -> homeAppearance.cardOpacity
                        HomeCardStyle.OUTLINED -> .18f
                        HomeCardStyle.SOLID, HomeCardStyle.ELEVATED -> 1f
                    }
                    val previewOverlay = Color(0xFF080909)
                    val previewSolidBackground = palette.background
                    val previewBase = if (previewImage != null) previewOverlay.copy(alpha = homeAppearance.overlayOpacity) else previewSolidBackground
                    val previewComposite = Color(
                        red = previewCardSurface.red * previewCardOpacity + previewBase.red * (1f - previewCardOpacity),
                        green = previewCardSurface.green * previewCardOpacity + previewBase.green * (1f - previewCardOpacity),
                        blue = previewCardSurface.blue * previewCardOpacity + previewBase.blue * (1f - previewCardOpacity)
                    )
                    val previewText = ensureContrast(previewHomeText, listOf(previewComposite))
                    val previewMuted = ensureContrast(previewHomeMuted, listOf(previewComposite))
                    val previewAccent = ensureContrast(palette.accent, listOf(previewComposite), minimum = 3.0)
                    val previewGlobalFontScale = if (homeAppearance.followGlobalTypography) fontScale else homeAppearance.fontScale
                    val previewFontScale = (previewGlobalFontScale * (selectedCardOverride.fontScale ?: 1f)).coerceIn(.6f, 2.5f)
                    val previewFontFamily = if (homeAppearance.followGlobalTypography) LocalTextStyle.current.fontFamily
                        else AzkarFonts.forChoice(previewContext, homeAppearance.fontFamily)
                    Surface(
                        shape = RoundedCornerShape((selectedCardOverride.cornerRadius ?: homeAppearance.cardCornerRadius).dp),
                        color = previewCardSurface.copy(alpha = previewCardOpacity),
                        border = androidx.compose.foundation.BorderStroke(1.dp, previewAccent.copy(alpha = .3f)),
                        shadowElevation = 0.dp
                    ) {
                        Box {
                            previewImage?.let { Image(bitmap = it, contentDescription = "معاينة خلفية الصفحة الرئيسية", modifier = Modifier.matchParentSize(), contentScale = when (homeAppearance.backgroundFit) { HomeBackgroundFit.CROP -> ContentScale.Crop; HomeBackgroundFit.FIT -> ContentScale.Fit; HomeBackgroundFit.FILL_BOUNDS -> ContentScale.FillBounds }, alignment = androidx.compose.ui.BiasAlignment(homeAppearance.backgroundPositionX * 2f - 1f, homeAppearance.backgroundPositionY * 2f - 1f)) }
                            if (previewImage != null) Box(Modifier.matchParentSize().background(previewOverlay.copy(alpha = homeAppearance.overlayOpacity.coerceIn(0.25f, 0.85f))))
                            Row(Modifier.fillMaxWidth().padding((selectedCardOverride.paddingDp ?: homeAppearance.cardPaddingDp).dp), verticalAlignment = Alignment.CenterVertically) {
                                HomeDashboardSemanticIcon(AzkarIconKind.MORNING, previewAccent, homeAppearance.iconFamily, homeAppearance.iconScale * (selectedCardOverride.iconScale ?: 1f), iconStyle)
                                Spacer(Modifier.width(9.dp))
                                Column {
                                    Text("معاينة: ${homeCardChoices.firstOrNull { it.first == selectedHomeCardKey }?.second ?: "الكارت"}", color = previewText, fontWeight = FontWeight(homeAppearance.fontWeight), fontSize = (12f * previewFontScale).sp, lineHeight = (16f * homeAppearance.lineHeightMultiplier).sp, letterSpacing = homeAppearance.letterSpacingEm.em, fontFamily = previewFontFamily)
                                    Text("الخلفية والأيقونات والكروت تتغير هنا بشكل مستقل", color = previewMuted, fontSize = (10f * previewFontScale).sp, lineHeight = (14f * homeAppearance.lineHeightMultiplier).sp, letterSpacing = homeAppearance.letterSpacingEm.em, fontFamily = previewFontFamily)
                                }
                            }
                        }
                    }
                    TextButton(onClick = { onHomePatch(ai.bfb.azkar.domain.settings.HomeAppearanceSettings()) }) {
                        Icon(Icons.Default.RestartAlt, contentDescription = null)
                        Spacer(Modifier.width(5.dp))
                        Text("إعادة ضبط الصفحة الرئيسية فقط")
                    }
                }
            }
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(17.dp)).background(palette.surface).border(1.dp, palette.accent.copy(alpha = .16f), RoundedCornerShape(17.dp)).padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(Modifier.fillMaxWidth().clickable { toggleStudioSection("accessibility") }, verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.AccessibilityNew, contentDescription = null, tint = palette.accent, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text("سهولة الاستخدام", color = palette.text, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("الحركة والاهتزاز والصوت", color = palette.muted, fontSize = 10.sp)
                    }
                    Icon(if ("accessibility" in expandedStudioSections) Icons.Default.ExpandLess else Icons.Default.ExpandMore, contentDescription = null, tint = palette.accent)
                }
                if ("accessibility" in expandedStudioSections) {
                    Text("نظام الألوان موحّد على الأسود والذهب المطفي في الوضعين الفاتح والداكن. تم إيقاف لوحات الألوان المخصصة والألوان المستقلة للكروت حتى لا تنشئ ثيمًا موازيًا.", color = palette.muted, fontSize = 11.sp)
                    HorizontalDivider(color = palette.accent.copy(alpha = .14f))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.MotionPhotosOff, contentDescription = null, tint = palette.accent, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Checkbox(checked = reduceMotion, onCheckedChange = onReduceMotion)
                        Text("تقليل الحركة والانتقالات", color = palette.text, fontSize = 12.sp)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Vibration, contentDescription = null, tint = palette.accent, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Checkbox(checked = hapticsEnabled, onCheckedChange = onHaptics)
                        Text("الاهتزاز عند الضغط على العداد", color = palette.text, fontSize = 12.sp)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.VolumeUp, contentDescription = null, tint = palette.accent, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Checkbox(checked = soundEnabled, onCheckedChange = onSound)
                        Text("صوت خفيف عند الضغط على العداد", color = palette.text, fontSize = 12.sp)
                    }
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onHomeCancel, modifier = Modifier.weight(1f)) { Text("إلغاء دون حفظ") }
                Button(onClick = onHomeApply, modifier = Modifier.weight(1f)) { Icon(Icons.Default.Check, contentDescription = null); Spacer(Modifier.width(5.dp)); Text("تطبيق الرئيسية") }
            }
            Spacer(Modifier.height(12.dp))
            OutlinedButton(onClick = { showResetConfirmation = true }, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.Refresh, contentDescription = null)
                Spacer(Modifier.width(7.dp))
                Text("استعادة جميع إعدادات المظهر الافتراضية")
            }
        }
    }
    if (embedded) studioContent() else ModalBottomSheet(onDismissRequest = onDismiss, containerColor = palette.surface) { studioContent() }
    if (showResetConfirmation) {
        AlertDialog(
            onDismissRequest = { showResetConfirmation = false },
            title = { Text("استعادة المظهر الافتراضي؟", color = palette.text) },
            text = { Text("سيتم إعادة الثيم ووضع العرض والخطوط والألوان والشفافية وحواف البطاقات إلى القيم الافتراضية. لن تتغير الأذكار أو العدادات أو إعدادات الصلاة.", color = palette.muted) },
            confirmButton = {
                TextButton(onClick = { onResetAppearance(); showResetConfirmation = false }) {
                    Text("استعادة")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirmation = false }) { Text("إلغاء") }
            },
            containerColor = palette.surface
        )
    }
}

@Composable
private fun FocusModeDialog(
    palette: Palette,
    fontScale: Float,
    fontFamilyChoice: FontFamilyChoice,
    dhikr: Dhikr,
    target: Int,
    count: Int,
    position: Int,
    totalItems: Int,
    totalIncrements: Int,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    onResetCounter: () -> Unit,
    onSetTarget: (Int) -> Boolean,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onDismiss: () -> Unit,
    onFinish: () -> Unit
) {
    val context = LocalContext.current
    val focusFont = remember(context, fontFamilyChoice) { AzkarFonts.forChoice(context, fontFamilyChoice) }
    val readingScrollState = rememberScrollState()
    LaunchedEffect(dhikr.id) { readingScrollState.scrollTo(0) }
    val fraction = if (target > 0) (count.toFloat() / target).coerceIn(0f, 1f) else 0f
    val counterInteractionSource = remember(dhikr.id) { MutableInteractionSource() }
    val counterTextColor = ensureContrast(Color.White, listOf(palette.accent), minimum = 4.5)
    var chromeVisible by remember(dhikr.id) { mutableStateOf(false) }
    var showResetConfirmation by remember(dhikr.id) { mutableStateOf(false) }
    var showTargetDialog by remember(dhikr.id) { mutableStateOf(false) }
    var targetInput by remember(dhikr.id, target) { mutableStateOf(target.toString()) }
    var targetInputError by remember(dhikr.id) { mutableStateOf<String?>(null) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = palette.background,
            shape = RoundedCornerShape(0.dp)
        ) {
            Box(
                modifier = Modifier.fillMaxSize().pointerInput(chromeVisible) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        val up = waitForUpOrCancellation()
                        if (up != null && !down.isConsumed && !up.isConsumed) {
                            chromeVisible = !chromeVisible
                        }
                    }
                }
            ) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 22.dp, vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    if (chromeVisible) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = onDismiss) {
                                Icon(Icons.Default.Close, contentDescription = "إخفاء مؤقتًا", tint = palette.accent)
                            }
                            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("وضع التركيز", color = palette.text, fontWeight = FontWeight.Bold)
                                Text(dhikr.title, color = palette.accent, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                                Text("الذكر $position من $totalItems • إجمالي التسبيحات: $totalIncrements", color = palette.muted, fontSize = 10.sp, maxLines = 1)
                            }
                            IconButton(onClick = onFinish) {
                                Icon(Icons.Default.Check, contentDescription = "إنهاء الجلسة", tint = palette.accent)
                            }
                        }
                    }

                    Column(
                        modifier = Modifier.widthIn(max = 760.dp).fillMaxWidth().weight(1f)
                            .verticalScroll(readingScrollState)
                            .pointerInput(Unit) {
                                var dragDistance = 0f
                                detectHorizontalDragGestures(
                                    onHorizontalDrag = { _, amount -> dragDistance += amount },
                                    onDragEnd = {
                                        if (dragDistance > 52f) onPrevious() else if (dragDistance < -52f) onNext()
                                        dragDistance = 0f
                                    },
                                    onDragCancel = { dragDistance = 0f }
                                )
                            },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(dhikr.title, color = palette.accent, fontWeight = FontWeight.Bold, fontSize = 18.sp, textAlign = TextAlign.Center)
                        Spacer(Modifier.height(18.dp))
                        Text(
                            dhikr.text,
                            color = palette.text,
                            fontFamily = focusFont,
                            fontSize = (25 * fontScale).sp,
                            lineHeight = (42 * fontScale).sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp)
                        )
                        Spacer(Modifier.height(18.dp))
                        Box(
                            Modifier.size(220.dp).clip(CircleShape).clickable(
                                enabled = count < target,
                                interactionSource = counterInteractionSource,
                                indication = null,
                                role = Role.Button,
                                onClick = onIncrement
                            ),
                            contentAlignment = Alignment.Center
                        ) {
                            androidx.compose.foundation.Canvas(Modifier.fillMaxSize()) {
                                val stroke = 11.dp.toPx()
                                drawArc(
                                    color = palette.accent.copy(alpha = .18f),
                                    startAngle = -90f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = stroke)
                                )
                                drawArc(
                                    color = palette.accent,
                                    startAngle = -90f,
                                    sweepAngle = 360f * fraction,
                                    useCenter = false,
                                    style = androidx.compose.ui.graphics.drawscope.Stroke(
                                        width = stroke,
                                        cap = androidx.compose.ui.graphics.StrokeCap.Round
                                    )
                                )
                            }
                            Box(
                                Modifier.fillMaxSize().padding(13.dp).clip(CircleShape)
                                    .background(palette.accent),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                    Text(count.toString(), color = counterTextColor, fontSize = 42.sp, fontWeight = FontWeight.ExtraBold)
                                    Text("من $target", color = counterTextColor.copy(alpha = .9f), fontSize = 14.sp)
                                    Text(if (count >= target) "مكتمل" else "اضغط للتسبيح", color = counterTextColor, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }

                    if (chromeVisible) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                TextButton(onClick = onPrevious, enabled = position > 1) { Text("السابق") }
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    IconButton(onClick = onDecrement) {
                                        Icon(Icons.Default.RemoveCircleOutline, contentDescription = "إنقاص", tint = palette.accent)
                                    }
                                    Text("${(fraction * 100).toInt()}٪", color = palette.muted, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                    IconButton(onClick = onIncrement) {
                                        Icon(Icons.Default.AddCircle, contentDescription = "زيادة", tint = palette.accent)
                                    }
                                }
                                TextButton(onClick = onNext, enabled = position < totalItems) { Text("التالي") }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedButton(
                                    onClick = { showResetConfirmation = true },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(5.dp))
                                    Text("تصفير")
                                }
                                OutlinedButton(
                                    onClick = {
                                        targetInput = target.toString()
                                        targetInputError = null
                                        showTargetDialog = true
                                    },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(5.dp))
                                    Text("المستهدف: $target", maxLines = 1)
                                }
                            }
                            Button(
                                onClick = onFinish,
                                modifier = Modifier.fillMaxWidth().matteGoldReliefButton(palette),
                                colors = matteGoldPrimaryButtonColors(palette)
                            ) { Text("إنهاء الجلسة") }
                            TextButton(onClick = onDismiss) { Text("إخفاء مؤقتًا") }
                        }
                    }
                }
            }
        }
    }

    if (showResetConfirmation) {
        AlertDialog(
            onDismissRequest = { showResetConfirmation = false },
            title = { Text("تصفير عداد هذا الذكر؟", color = palette.text) },
            text = {
                Text(
                    "سيعود العداد الحالي إلى صفر فقط. لن يتغير المستهدف أو إجمالي التسبيحات التراكمي أو سجل الجلسة.",
                    color = palette.muted
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onResetCounter()
                    showResetConfirmation = false
                }) { Text("تصفير العداد") }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirmation = false }) { Text("إلغاء") }
            },
            containerColor = palette.surface
        )
    }

    if (showTargetDialog) {
        AlertDialog(
            onDismissRequest = { showTargetDialog = false },
            title = { Text("تعديل العدد المستهدف", color = palette.text) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = targetInput,
                        onValueChange = {
                            targetInput = it.filter { char -> char.isDigit() }.take(10)
                            targetInputError = null
                        },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        label = { Text("العدد المستهدف") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        isError = targetInputError != null
                    )
                    targetInputError?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp) }
                    Text("تعديل المستهدف لا يمسح العدد المنجز الحالي.", color = palette.muted, fontSize = 11.sp)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val normalizedTarget = targetInput.map { char ->
                        when (char) {
                            in '٠'..'٩' -> '0' + (char - '٠')
                            in '۰'..'۹' -> '0' + (char - '۰')
                            else -> char
                        }
                    }.joinToString("")
                    val parsed = normalizedTarget.toIntOrNull()
                    if (parsed == null || parsed !in 1..1_000_000_000) {
                        targetInputError = "أدخل عددًا صحيحًا أكبر من صفر."
                    } else if (onSetTarget(parsed)) {
                        showTargetDialog = false
                    } else {
                        targetInputError = "تعذر حفظ المستهدف. حاول مرة أخرى."
                    }
                }) { Text("حفظ المستهدف") }
            },
            dismissButton = {
                TextButton(onClick = { showTargetDialog = false }) { Text("إلغاء") }
            },
            containerColor = palette.surface
        )
    }
}

@Composable
private fun SettingsDialog(
    palette: Palette,
    iconStyle: IconStyleOption,
    sourceGroups: List<AdhkarSourceGroupOption>,
    fontScale: Float,
    operationalDayMode: OperationalDayMode,
    operationalDaySettingsLoaded: Boolean,
    operationalDaySettingsError: String?,
    onSetOperationalDayMode: (OperationalDayMode) -> Unit,
    timeFormatPreference: TimeFormatPreference,
    onSetTimeFormatPreference: (TimeFormatPreference) -> Unit,
    completionBehavior: CompletionBehavior,
    onSetCompletionBehavior: (CompletionBehavior) -> Unit,
    showCompletedDhikr: Boolean,
    onSetShowCompletedDhikr: (Boolean) -> Unit,
    dailyPlanRemindersEnabled: Boolean,
    onSetDailyPlanRemindersEnabled: (Boolean) -> Unit,
    missedDhikrRemindersEnabled: Boolean,
    onSetMissedDhikrRemindersEnabled: (Boolean) -> Unit,
    keepScreenOnInFocusMode: Boolean,
    onSetKeepScreenOnInFocusMode: (Boolean) -> Unit,
    showUnverifiedContentWarning: Boolean,
    onSetUnverifiedContentWarning: (Boolean) -> Unit,
    showVerificationColors: Boolean,
    onSetShowVerificationColors: (Boolean) -> Unit,
    verificationColorStyle: String,
    onSetVerificationColorStyle: (String) -> Unit,
    targets: Map<String, Int>,
    customTargets: Map<String, Boolean>,
    globalTarget: Int, categoryTargets: Map<String, Int>,
    onSetGlobal: (Int) -> Unit,
    onSetCategory: (String, Int?) -> Unit,
    onSetItem: (String, Int) -> Unit,
    onResetItem: (String) -> Unit,
    adhkar: List<Dhikr>,
    personalDhikrRecords: List<PersonalDhikrRecord>,
    hiddenDhikrIds: Set<String>,
    personalDhikrStorageError: String?,
    onSavePersonalDhikr: (PersonalDhikrRecord) -> Boolean,
    onMovePersonalDhikrToTrash: (String) -> Boolean,
    onReorderPersonalDhikr: (List<String>) -> Unit,
    onResetAdhkarSubgroup: (String, String) -> Unit,
    userDhikrGroups: List<ai.bfb.azkar.domain.groups.UserDhikrGroup>,
    onUserGroupTreeChanged: () -> Unit,
    appearanceContent: @Composable () -> Unit,
    onOpenDailyEncyclopediaManager: () -> Unit,
    onOpenContentManagement: () -> Unit,
    onOpenAzkarManagementCenter: () -> Unit,
    onOpenWidgetStudio: () -> Unit,
    onOpenPrayerDashboard: () -> Unit,
    onOpenQuranReader: () -> Unit,
    quranReadingPreferences: QuranReadingPreferences,
    onUpdateQuranReadingPreferences: (QuranReadingPreferences) -> Unit,
    initialSection: String = "general",
    onDismiss: () -> Unit
) {
    var globalText by remember(globalTarget) { mutableStateOf(globalTarget.toString()) }
    var selectedSection by remember(initialSection) { mutableStateOf(SettingsFlowPolicy.normalizeDestination(initialSection)) }
    var dashboardGroupOrderMenuId by remember { mutableStateOf<String?>(null) }
    var itemSearch by remember { mutableStateOf("") }
    val context = LocalContext.current
    var hasTajweedMetadata by remember(context) { mutableStateOf(false) }
    var installedTafsirEdition by remember(context) { mutableStateOf<String?>(null) }
    LaunchedEffect(context) {
        val quranStatus = withContext(Dispatchers.IO) {
            val pageDirectory = File(context.filesDir, "quran-ws/madinah-pages-data-v0.7.0")
            val hasLetterLayers = runCatching {
                val pageStore = QuranWsPageStore(pageDirectory)
                pageStore.readLetterLayerBytes(1).isNotEmpty() && pageStore.readLetterLayerBytes(604).isNotEmpty()
            }.getOrDefault(false)
            val hasScheme = runCatching {
                QuranWsTajweedSchemeStore(context.applicationContext).isInstalled()
            }.getOrDefault(false)
            val tafsir = runCatching {
                ai.bfb.azkar.data.quran.TafsirOfflinePackageStore(context.applicationContext).load()
            }.getOrNull()
            (hasLetterLayers && hasScheme) to tafsir?.manifest?.edition?.name
        }
        hasTajweedMetadata = quranStatus.first
        installedTafsirEdition = quranStatus.second
    }
    val prayerState = rememberPrayerSettingsUiState(context)
    val settingsSections = listOf("general" to "عام", "appearance" to "استوديو المظهر", "day" to "بداية اليوم", "quran" to "المصحف", "experience" to "الفقاعة والستارة", "prayer" to "الصلاة", "sources" to "المصادر", "groups" to "المجموعات", "items" to "كل ذكر")
    AlertDialog(
        modifier = Modifier.fillMaxWidth().widthIn(max = AzkarVisualTokens.CONTENT_MAX_WIDTH_DP.dp)
            .fillMaxHeight(0.94f),
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false),
        onDismissRequest = onDismiss,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text("الإعدادات", color = palette.text, fontWeight = FontWeight.Bold)
                Text("تحكم مستقل في تجربة القراءة والمظهر والمحتوى", color = palette.muted, fontSize = 11.sp)
            }
        },
        text = {
            Column(
                Modifier.fillMaxWidth().heightIn(min = 340.dp, max = 780.dp)
                    // Keep the settings surface dimension-stable: content-size animation was
                    // causing the full-width dialog to shift while its sections were measured.
                    // Gesture handling stays on the actual controls, never on this parent.
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(17.dp),
                    color = palette.accent.copy(alpha = 0.12f),
                    border = palette.matteGoldBorderStroke(0.9f, 0.48f)
                ) {
                    Column(Modifier.fillMaxWidth().padding(horizontal = 15.dp, vertical = 13.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            if (palette.name == "ملاذ الزمرد") "Emerald Sanctuary" else palette.name,
                            color = palette.accent,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                        Text("أسود مطفي • زمردي عميق • ذهبي هادئ", color = palette.text, fontSize = 11.sp)
                        Text("مظهر مستقل للرئيسية والمصحف والستارة والفقاعة", color = palette.muted, fontSize = 10.sp)
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    Surface(
                        onClick = { selectedSection = "appearance" },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(13.dp),
                        color = palette.surface,
                        border = palette.matteGoldBorderStroke()
                    ) {
                        Column(Modifier.padding(horizontal = 10.dp, vertical = 11.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text("استوديو المظهر", color = palette.text, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            Text("لون وخلفية وبطاقات مستقلة", color = palette.muted, fontSize = 9.sp, lineHeight = 13.sp)
                        }
                    }
                    Surface(
                        onClick = { selectedSection = "quran" },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(13.dp),
                        color = palette.surface,
                        border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.28f))
                    ) {
                        Column(Modifier.padding(horizontal = 10.dp, vertical = 11.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text("قارئ المصحف", color = palette.text, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            Text("ورق أبيض • خط • تباعد • إطار", color = palette.muted, fontSize = 9.sp, lineHeight = 13.sp)
                        }
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    Surface(
                        onClick = { selectedSection = "experience" },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(AzkarVisualTokens.CARD_RADIUS_DP.dp),
                        color = palette.surface,
                        border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.28f))
                    ) {
                        Column(Modifier.fillMaxWidth().padding(horizontal = 11.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(Icons.Default.Tune, contentDescription = null, tint = palette.accent)
                            Text("الستارة الجانبية", color = palette.text, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            Text("العرض • الترتيب • التثبيت", color = palette.muted, fontSize = 9.sp)
                        }
                    }
                    Surface(
                        onClick = { selectedSection = "experience" },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(AzkarVisualTokens.CARD_RADIUS_DP.dp),
                        color = palette.surface,
                        border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.28f))
                    ) {
                        Column(Modifier.fillMaxWidth().padding(horizontal = 11.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(Icons.Default.BubbleChart, contentDescription = null, tint = palette.accent)
                            Text("الفقاعة العائمة", color = palette.text, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            Text("الحجم • الشفافية • السلسلة", color = palette.muted, fontSize = 9.sp)
                        }
                    }
                }
                Surface(
                    onClick = { selectedSection = "appearance" },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(13.dp),
                    color = palette.surface,
                    border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.28f))
                ) {
                    Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("الألوان المحفوظة", color = palette.text, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            Text("احفظ ألوان التمييز المفضلة واستعد استخدامها", color = palette.muted, fontSize = 9.sp)
                        }
                        Icon(Icons.Default.Palette, contentDescription = null, tint = palette.accent)
                    }
                }
                Surface(
                    onClick = onOpenContentManagement,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(13.dp),
                    color = palette.surface,
                    border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.28f))
                ) {
                    Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("النسخ المحلية للمحتوى", color = palette.text, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            Text("سجل النسخ المعتمدة • فحص السلامة • استعادة إصدار", color = palette.muted, fontSize = 9.sp)
                        }
                        Icon(Icons.Default.FolderOpen, contentDescription = null, tint = palette.accent)
                    }
                }
                Column(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp))
                        .background(palette.surface.copy(alpha = .72f))
                        .border(1.dp, palette.accent.copy(alpha = .16f), RoundedCornerShape(18.dp))
                        .padding(8.dp),
                    verticalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    settingsSections.chunked(4).forEach { sectionRow ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                            sectionRow.forEach { (key, label) ->
                                val selected = selectedSection == key
                                val sectionIconId = when (key) {
                                    "general" -> AzkarIconTokens.SETTINGS_GENERAL
                                    "appearance" -> AzkarIconTokens.SETTINGS_APPEARANCE
                                    "day" -> AzkarIconTokens.DAILY_PLAN
                                    "quran" -> AzkarIconTokens.QURAN_MUSHAF
                                    "experience" -> AzkarIconTokens.SETTINGS_ACCESSIBILITY
                                    "prayer" -> AzkarIconTokens.PRAYER_TIMES
                                    "sources" -> AzkarIconTokens.SETTINGS_PRIVACY
                                    "groups" -> AzkarIconTokens.ADHKAR_DAILY_AWRAAD
                                    else -> AzkarIconTokens.ADHKAR_MORNING
                                }
                                val iconRes = resolveAzkarIconDrawable(sectionIconId, iconStyle)
                                Surface(
                                    onClick = { selectedSection = key },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(13.dp),
                                    color = if (selected) palette.accent.copy(alpha = .16f) else Color.Transparent,
                                    border = BorderStroke(
                                        if (selected) 1.4.dp else 1.dp,
                                        if (selected) palette.accent.copy(alpha = .58f) else palette.muted.copy(alpha = .16f)
                                    )
                                ) {
                                    Column(
                                        Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 9.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        if (iconRes != null) {
                                            Icon(
                                                painter = painterResource(iconRes),
                                                contentDescription = null,
                                                tint = if (selected) palette.accent else palette.muted,
                                                modifier = Modifier.size(19.dp)
                                            )
                                        }
                                        Text(
                                            label,
                                            color = if (selected) palette.accent else palette.text,
                                            fontSize = 9.sp,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            textAlign = TextAlign.Center,
                                            maxLines = 2,
                                            lineHeight = 12.sp
                                        )
                                    }
                                }
                            }
                            repeat(4 - sectionRow.size) { Spacer(Modifier.weight(1f)) }
                        }
                    }
                }
                val adhkarByCategory = remember(adhkar) { adhkar.groupBy { it.categoryId } }
                val adhkarBySubgroup = remember(adhkar) { adhkar.flatMap { item -> item.subgroupIds.map { it to item } }.groupBy({ it.first }, { it.second }) }
                val adhkarSourceReferences = remember(adhkar) {
                    adhkar.mapNotNull { it.source.trim().takeIf(String::isNotBlank) }.distinct().sorted()
                }
                if (selectedSection == "appearance") {
                    appearanceContent()
                }
                if (selectedSection == "sources") {
                    Column(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
                            .background(palette.surface)
                            .border(1.dp, palette.accent.copy(alpha = .16f), RoundedCornerShape(16.dp))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("مصادر المحتوى والتوثيق", color = palette.text, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("مكان واحد لمراجعة أصول المحتوى وإصداراته بدل تكرار بيانات المصدر داخل صفحات القراءة.", color = palette.muted, fontSize = 11.sp, lineHeight = 16.sp)
                        HorizontalDivider(color = palette.accent.copy(alpha = .18f))
                        Text("موسوعة الأذكار", color = palette.accent, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text("ملف المصدر الأساسي المعتمد داخل التطبيق: azkar-encyclopedia-v13.source.json (V13 — الإصدار 13.0.0، المراجعة 15). المراجع النصية الواردة في السجلات مجمعة أدناه.", color = palette.text, fontSize = 11.sp, lineHeight = 16.sp)
                        Text("نص القرآن – حفص عن عاصم", color = palette.accent, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text("quran-ws/quran-text • الإصدار 0.1.0. النص مبني على حزمة مجمع الملك فهد UthmanicHafs-v-3.0.", color = palette.text, fontSize = 11.sp, lineHeight = 16.sp)
                        Text("صفحات المصحف", color = palette.accent, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text("quran-ws/quran-engine • بيانات data-v0.7.0. الأصل: مصحف المدينة النبوية، مجمع الملك فهد، الإصدار الرابع.", color = palette.text, fontSize = 11.sp, lineHeight = 16.sp)
                        Text("ألوان التجويد", color = palette.accent, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text("Quran.ws Tajweed • QTD1 v0.3.0 • مخطط دار المعرفة، مرتبط ببصمة طبعة حفص المحددة.", color = palette.text, fontSize = 11.sp, lineHeight = 16.sp)
                        Text("التفسير ومعاني الكلمات", color = palette.accent, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text("Quranpedia.net: حزم التفسير ومعاني الكلمات المعتمدة.", color = palette.text, fontSize = 11.sp, lineHeight = 16.sp)
                        Text("التفسير الميسر", color = palette.accent, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text("QuranEnc.com • التفسير الميسر • الإصدار 1.0.1.", color = palette.text, fontSize = 11.sp, lineHeight = 16.sp)
                        Text("حالة الحزم", color = palette.accent, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text("Quranpedia.net. حالة التجويد: " + (if (hasTajweedMetadata) "مثبت" else "غير مثبت أو غير متاح") + "؛ التفسير المحلي: " + (installedTafsirEdition ?: "لا توجد حزمة تفسير محلية مثبتة") + ".", color = palette.text, fontSize = 11.sp, lineHeight = 16.sp)
                        HorizontalDivider(color = palette.accent.copy(alpha = .18f))
                        Text("مراجع الأذكار المسجلة", color = palette.accent, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        if (adhkarSourceReferences.isEmpty()) {
                            Text("لا توجد مراجع نصية مسجلة في النسخة المحملة.", color = palette.muted, fontSize = 11.sp)
                        } else {
                            adhkarSourceReferences.forEachIndexed { index, reference ->
                                Text("${index + 1}. $reference", color = palette.text, fontSize = 10.sp, lineHeight = 15.sp)
                            }
                        }
                    }
                }
                if (selectedSection == "day") {
                    Column(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
                            .background(palette.surface)
                            .border(1.dp, palette.accent.copy(alpha = .16f), RoundedCornerShape(16.dp))
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("بداية اليوم الموحدة", color = palette.accent, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(
                            "يُطبّق الاختيار على التطبيق كله. الفجر والمغرب يُحسبان من مواقيت الصلاة المحفوظة والمنطقة الزمنية المحددة لها.",
                            color = palette.muted, fontSize = 11.sp, lineHeight = 16.sp
                        )
                        listOf(
                            OperationalDayMode.MIDNIGHT_TO_MIDNIGHT to "منتصف الليل — 12:00 AM",
                            OperationalDayMode.FAJR_TO_FAJR to "من الفجر إلى الفجر التالي",
                            OperationalDayMode.MAGHRIB_TO_MAGHRIB to "من المغرب إلى المغرب التالي"
                        ).forEach { (mode, label) ->
                            val prayerBoundaryNeedsSchedule = mode != OperationalDayMode.MIDNIGHT_TO_MIDNIGHT
                            val canSelectMode = operationalDaySettingsLoaded && operationalDaySettingsError == null &&
                                (!prayerBoundaryNeedsSchedule || prayerState.settings != null)
                            Row(
                                Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp))
                                    .clickable(enabled = canSelectMode) { onSetOperationalDayMode(mode) }
                                    .padding(vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = operationalDayMode == mode,
                                    onClick = { onSetOperationalDayMode(mode) },
                                    enabled = canSelectMode
                                )
                                Text(label, color = palette.text, fontSize = 12.sp)
                            }
                        }
                        if (prayerState.settings == null) {
                            Text(
                                "اضبط مواقيت الصلاة أولًا لتفعيل بداية اليوم من الفجر أو المغرب.",
                                color = palette.muted, fontSize = 10.sp, lineHeight = 15.sp
                            )
                        }
                        if (operationalDaySettingsError != null) {
                            Text(
                                "تعذر تحميل الإعداد المحفوظ؛ أوقفنا التغيير لحماية القيمة القديمة. " + operationalDaySettingsError,
                                color = MaterialTheme.colorScheme.error, fontSize = 10.sp, lineHeight = 15.sp
                            )
                        }
                    }
                }
                if (selectedSection == "experience") {
                    AdhkarExperienceSettingsSection(adhkar = adhkar, onResetSubgroup = onResetAdhkarSubgroup)
                }
                if (selectedSection == "general") {
                    Column(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
                            .background(palette.surface)
                            .border(1.dp, palette.accent.copy(alpha = .16f), RoundedCornerShape(16.dp))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(38.dp).clip(RoundedCornerShape(12.dp)).background(palette.accent.copy(alpha = .14f)), contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.Tune, contentDescription = null, tint = palette.accent)
                            }
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text("استوديو المظهر والقراءة", color = palette.text, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text("الألوان، الثيمات، الخطوط، وحجم النص", color = palette.muted, fontSize = 10.sp)
                            }
                            Icon(Icons.Default.ChevronLeft, contentDescription = null, tint = palette.accent)
                        }
                        OutlinedButton(onClick = { selectedSection = "appearance" }, modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Default.Palette, contentDescription = null)
                            Spacer(Modifier.width(7.dp))
                            Text("فتح استوديو المظهر")
                        }
                        OutlinedButton(onClick = onOpenAzkarManagementCenter, modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Default.FolderOpen, contentDescription = null)
                            Spacer(Modifier.width(7.dp))
                            Text("فتح سجل المحتوى والمراجعات")
                        }
                    }
                    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(palette.surface).padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("تنسيق الساعة داخل التطبيق", color = palette.accent, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text("يُطبّق على مواقيت الصلاة والخطة اليومية والوقت الظاهر في الرئيسية.", color = palette.muted, fontSize = 10.sp, lineHeight = 15.sp)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(
                                TimeFormatPreference.SYSTEM to "حسب الجهاز",
                                TimeFormatPreference.HOUR_12 to "12 ساعة",
                                TimeFormatPreference.HOUR_24 to "24 ساعة"
                            ).forEach { (preference, label) ->
                                FilterChip(
                                    selected = timeFormatPreference == preference,
                                    onClick = { onSetTimeFormatPreference(preference) },
                                    label = { Text(label, fontSize = 10.sp) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(palette.surface).padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("إعدادات العدّ الافتراضية", color = palette.accent, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text("يُطبّق العدد على الأذكار التي لا تملك تخصيصًا مستقلًا.", color = palette.muted, fontSize = 11.sp)
                        OutlinedTextField(value = globalText, onValueChange = { globalText = it.filter(Char::isDigit).take(5) }, modifier = Modifier.fillMaxWidth(), label = { Text("العدد الافتراضي") }, singleLine = true)
                    }
                    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(palette.surface).padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("تجربة الاستخدام", color = palette.accent, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("إظهار تنبيه المحتوى غير المراجع", color = palette.text, fontSize = 12.sp)
                                Text("إخفاء التنبيه لا يغيّر حالة المراجعة أو اعتماد المحتوى.", color = palette.muted, fontSize = 10.sp)
                            }
                            Switch(checked = showUnverifiedContentWarning, onCheckedChange = onSetUnverifiedContentWarning)
                        }
                        HorizontalDivider(color = palette.accent.copy(alpha = .15f))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("تمييز حالة التوثيق على بطاقات الأذكار", color = palette.text, fontSize = 12.sp)
                                Text("أخضر للموثّق، كهرماني لغير الموثّق، بنفسجي للاجتهاد، أزرق للمراجعة، وأحمر للمرفوض. يمكنك اختيار الموضع أو إيقاف التمييز.", color = palette.muted, fontSize = 10.sp, lineHeight = 15.sp)
                            }
                            Switch(checked = showVerificationColors, onCheckedChange = onSetShowVerificationColors)
                        }
                        if (showVerificationColors) {
                            Text("أسلوب التمييز", color = palette.text, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf("SIDE_BAR" to "شريط جانبي", "CORNER" to "علامة ركن", "BORDER" to "إطار ملوّن").forEach { (style, label) ->
                                    val selected = verificationColorStyle == style
                                    OutlinedButton(onClick = { onSetVerificationColorStyle(style) }, modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 4.dp, vertical = 7.dp), colors = ButtonDefaults.outlinedButtonColors(containerColor = if (selected) palette.accent.copy(alpha = .14f) else Color.Transparent)) {
                                        Text(label, fontSize = 10.sp, color = if (selected) palette.accent else palette.text, textAlign = TextAlign.Center)
                                    }
                                }
                            }
                        }
                        HorizontalDivider(color = palette.accent.copy(alpha = .15f))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) { Text("إبقاء الشاشة مضاءة في وضع التركيز", color = palette.text, fontSize = 12.sp); Text("يمنع إطفاء الشاشة أثناء جلسة التركيز فقط.", color = palette.muted, fontSize = 10.sp) }
                            Switch(checked = keepScreenOnInFocusMode, onCheckedChange = onSetKeepScreenOnInFocusMode)
                        }
                        HorizontalDivider(color = palette.accent.copy(alpha = .15f))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("إظهار الأذكار المكتملة", color = palette.text, fontSize = 12.sp)
                                Text("يمكنك الرجوع للأذكار التي انتهيت منها وإظهارها مرة أخرى.", color = palette.muted, fontSize = 10.sp)
                            }
                            Switch(checked = showCompletedDhikr, onCheckedChange = onSetShowCompletedDhikr)
                        }
                        HorizontalDivider(color = palette.accent.copy(alpha = .15f))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("تنبيهات الخطة اليومية", color = palette.text, fontSize = 12.sp)
                                Text("تحكم في تذكيرات مهام الخطة ضمن نافذة الأيام التشغيلية القادمة.", color = palette.muted, fontSize = 10.sp)
                            }
                            Switch(checked = dailyPlanRemindersEnabled, onCheckedChange = onSetDailyPlanRemindersEnabled)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("تنبيه الأذكار المهمة الفائتة", color = palette.text, fontSize = 12.sp)
                                Text("تنبيه إضافي بعد الموعد للأذكار التي تحددها كأولوية، ويمكن إيقافه هنا.", color = palette.muted, fontSize = 10.sp)
                            }
                            Switch(
                                checked = missedDhikrRemindersEnabled,
                                enabled = dailyPlanRemindersEnabled,
                                onCheckedChange = onSetMissedDhikrRemindersEnabled
                            )
                        }
                        HorizontalDivider(color = palette.accent.copy(alpha = .15f))
                        Text("طريقة التعامل مع الذكر المكتمل", color = palette.text, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                        listOf(
                            CompletionBehavior.KEEP_VISIBLE to "إبقاؤه ظاهرًا",
                            CompletionBehavior.HIDE_WITH_UNDO to "إخفاؤه تلقائيًا عند اكتمال العدد",
                            CompletionBehavior.HIDE_ON_SWIPE to "إخفاؤه بالسحب بعد اكتماله",
                            CompletionBehavior.ADVANCE_WITH_UNDO to "الانتقال للتالي مع إمكانية التراجع"
                        ).forEach { (behavior, label) ->
                            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(9.dp)).clickable { onSetCompletionBehavior(behavior) }.padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = completionBehavior == behavior, onClick = { onSetCompletionBehavior(behavior) }); Text(label, color = palette.text, fontSize = 11.sp)
                            }
                        }
                        Text("يؤثر الإخفاء أو الانتقال على القائمة فقط؛ جلسة التركيز لا تنتقل تلقائيًا.", color = palette.muted, fontSize = 10.sp, lineHeight = 15.sp)
                    }
                }
                if (selectedSection == "prayer") {
                    PrayerSettingsSection(
                        palette = palette,
                        iconStyle = iconStyle,
                        prayerSettings = prayerState.settings,
                        prayerToday = prayerState.today,
                        prayerSettingsError = prayerState.error,
                        timeFormatter = clockFormatter(timeFormatPreference, context),
                        onRefreshPrayerTimes = prayerState::refresh,
                        onOpenWidgetStudio = onOpenWidgetStudio,
                        onOpenPrayerDashboard = onOpenPrayerDashboard,
                        onOpenQuranReader = onOpenQuranReader
                    )
                }
                if (selectedSection == "quran") {
                    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(palette.surface).border(1.dp, palette.accent.copy(alpha = .16f), RoundedCornerShape(16.dp)).padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("تجربة المصحف", color = palette.accent, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("لون صفحات القراءة", color = palette.text, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                            MushafPaperTheme.values().filter { it != MushafPaperTheme.FOLLOW_AZKAR && it != MushafPaperTheme.NIGHT_DARK }.forEach { paper ->
                                val selected = quranReadingPreferences.paperTheme == paper
                                val paperColor = paper.backgroundHex.takeIf { it.isNotBlank() }
                                    ?.let { runCatching { Color(android.graphics.Color.parseColor(it)) }.getOrNull() }
                                    ?: palette.background
                                val inkColor = paper.inkHex.takeIf { it.isNotBlank() }
                                    ?.let { runCatching { Color(android.graphics.Color.parseColor(it)) }.getOrNull() }
                                    ?: palette.text
                                Column(
                                    Modifier.width(78.dp).clickable {
                                        onUpdateQuranReadingPreferences(quranReadingPreferences.copy(paperTheme = paper))
                                    },
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Surface(
                                        modifier = Modifier.fillMaxWidth().height(34.dp),
                                        shape = RoundedCornerShape(9.dp),
                                        color = paperColor,
                                        border = androidx.compose.foundation.BorderStroke(
                                            if (selected) 2.dp else 1.dp,
                                            if (selected) palette.accent else palette.muted.copy(alpha = .45f)
                                        )
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text("بِسْمِ اللَّهِ", color = inkColor, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                                        }
                                    }
                                    Text(paper.labelAr, color = if (selected) palette.accent else palette.muted, fontSize = 9.sp, textAlign = TextAlign.Center)
                                }
                            }
                        }
                        HorizontalDivider(color = palette.accent.copy(alpha = .14f))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("اتجاه المصحف", color = palette.text, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                Text(
                                    "المصحف يفتح بالوضع الرأسي لضمان وضوح الصفحة والإطار وعدم ضغط النص.",
                                    color = palette.muted, fontSize = 10.sp, lineHeight = 15.sp
                                )
                            }
                            Switch(
                                checked = false,
                                enabled = false,
                                onCheckedChange = { }
                            )
                        }
                        HorizontalDivider(color = palette.accent.copy(alpha = .14f))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("إظهار ألوان التجويد", color = palette.text, fontSize = 12.sp)
                                Text(
                                    if (hasTajweedMetadata) "بيانات الحروف ومخطط ألوان دار المعرفة مثبتان وجاهزان."
                                    else "يتطلب صفحات المصحف ذات طبقة الحروف وحزمة ألوان التجويد. نزّل الاثنين من مركز التنزيلات لتفعيل الألوان.",
                                    color = palette.muted, fontSize = 10.sp, lineHeight = 15.sp
                                )
                            }
                            Switch(
                                checked = quranReadingPreferences.tajweedEnabled && hasTajweedMetadata,
                                enabled = hasTajweedMetadata,
                                onCheckedChange = { onUpdateQuranReadingPreferences(quranReadingPreferences.copy(tajweedEnabled = it)) }
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) { Text("تمييز الكلمات الصعبة", color = palette.text, fontSize = 12.sp); Text("يتطلب حزمة معاني كلمات موثقة.", color = palette.muted, fontSize = 10.sp) }
                            Switch(checked = quranReadingPreferences.highlightDifficultWords, onCheckedChange = { onUpdateQuranReadingPreferences(quranReadingPreferences.copy(highlightDifficultWords = it)) })
                        }
                        if (quranReadingPreferences.highlightDifficultWords) {
                            Text("لون تمييز الكلمة", color = palette.text, fontSize = 11.sp)
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                                listOf("#FFE1A3", "#B8E5DD", "#F4C7D0", "#DCCCF4", "#C9DFF7", "#CDE8C8").forEachIndexed { index, hex ->
                                    val color = Color(android.graphics.Color.parseColor(hex))
                                    Surface(modifier = Modifier.size(if (quranReadingPreferences.difficultWordColorIndex == index) 34.dp else 28.dp).clip(CircleShape).clickable { onUpdateQuranReadingPreferences(quranReadingPreferences.copy(difficultWordColorIndex = index)) }, color = color, shape = CircleShape, border = if (quranReadingPreferences.difficultWordColorIndex == index) androidx.compose.foundation.BorderStroke(2.dp, palette.accent) else null) {}
                                }
                            }
                        }
                        HorizontalDivider(color = palette.accent.copy(alpha = .14f))
                        Text("التفسير الافتراضي", color = palette.text, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        var tafsirMenuExpanded by remember { mutableStateOf(false) }
                        Box {
                            OutlinedButton(onClick = { tafsirMenuExpanded = true }, modifier = Modifier.fillMaxWidth()) {
                                Text(when (quranReadingPreferences.selectedTafsirId) { "ar.ibn-kathir" -> "ابن كثير — دار الكتب العلمية"; "ar.tabari" -> "تفسير الطبري"; "ar.saddi" -> "تفسير السعدي"; "ar.baghawi" -> "تفسير البغوي"; else -> "التفسير الميسر" })
                            }
                            DropdownMenu(expanded = tafsirMenuExpanded, onDismissRequest = { tafsirMenuExpanded = false }) {
                                listOf("ar.ibn-kathir" to "ابن كثير — دار الكتب العلمية", "ar.tabari" to "تفسير الطبري", "ar.saddi" to "تفسير السعدي", "ar.baghawi" to "تفسير البغوي", "ar.muyassar" to "التفسير الميسر").forEach { (id, label) ->
                                    DropdownMenuItem(text = { Text(label) }, onClick = { onUpdateQuranReadingPreferences(quranReadingPreferences.copy(selectedTafsirId = id)); tafsirMenuExpanded = false })
                                }
                            }
                        }
                        Text(
                            when (installedTafsirEdition) {
                                null -> "المثبت دون اتصال: لا يوجد تفسير إضافي حاليًا. التفسير الميسر متاح للتنزيل من قسم التفاسير في مركز التنزيلات."
                                else -> "المثبت دون اتصال: $installedTafsirEdition. التفاسير الأخرى لا تظهر كمثبتة إلا بعد اكتمال تنزيلها والتحقق منها."
                            },
                            color = palette.muted, fontSize = 10.sp, lineHeight = 15.sp
                        )
                        Text("ابن كثير والطبري والسعدي مصادر منفصلة؛ اختيارها هنا يحدد التفضيل ولا يعني أنها نُزّلت.", color = palette.muted, fontSize = 10.sp, lineHeight = 15.sp)
                        Text("بطاقات فضل السورة: مؤجلة حتى تتوفر قاعدة فضائل موثقة بمصادر وتراخيص واضحة؛ لن نعرض نصوصًا مولدة.", color = palette.muted, fontSize = 10.sp, lineHeight = 15.sp)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) { Text("إكمال الورد تلقائيًا عند قراءة نطاقه كاملًا", color = palette.text, fontSize = 12.sp); Text("يتقدم موضع الورد المتغير بعد اكتمال جميع وحداته في خطة ذلك اليوم.", color = palette.muted, fontSize = 10.sp, lineHeight = 15.sp) }
                            Switch(checked = quranReadingPreferences.autoCompleteWirdOnReachEnd, onCheckedChange = { onUpdateQuranReadingPreferences(quranReadingPreferences.copy(autoCompleteWirdOnReachEnd = it)) })
                        }
                        OutlinedButton(onClick = onOpenQuranReader, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Default.Book, contentDescription = null); Spacer(Modifier.width(7.dp)); Text("فتح المصحف") }
                    }
                }
                // Quran scheduling is authored only through Daily Plan V2 to avoid a duplicate rule engine.
                if (selectedSection == "groups") {
                    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        ai.bfb.azkar.ui.user.PersonalDhikrLibraryPanel(
                            records = personalDhikrRecords,
                            storageError = personalDhikrStorageError,
                            onSaveRecord = onSavePersonalDhikr,
                            onReorderRecords = onReorderPersonalDhikr,
                            hiddenIds = hiddenDhikrIds,
                            onMoveToTrash = onMovePersonalDhikrToTrash,
                            modifier = Modifier.fillMaxWidth()
                        )
                        HorizontalDivider(color = palette.accent.copy(alpha = .16f))
                        ai.bfb.azkar.ui.groups.UserDhikrGroupManagementPanel(
                            dhikrOptions = remember(adhkar, hiddenDhikrIds) {
                                // Group management must browse the complete V13/library catalog;
                                // hidden reader items remain selectable here and are not deleted.
                                adhkar.distinctBy { it.canonicalDhikrId }.map { item ->
                                    AdhkarGroupMemberOption(
                                        id = item.canonicalDhikrId,
                                        title = item.title,
                                        body = item.text,
                                        sectionTitle = "المكتبة الموحدة",
                                        subgroupTitle = "كل الأذكار"
                                    )
                                }
                            },
                            sourceGroups = sourceGroups,
                            onTreeChanged = onUserGroupTreeChanged,
                                        modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
                if (selectedSection == "items") {
                    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(palette.surface).padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("تخصيص ذكر بعينه", color = palette.accent, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text("ابحث باسم الذكر لعرضه وتغيير عدده بدل تحميل القائمة كاملة.", color = palette.muted, fontSize = 11.sp)
                        OutlinedTextField(value = itemSearch, onValueChange = { itemSearch = it.take(80) }, modifier = Modifier.fillMaxWidth(), singleLine = true, label = { Text("ابحث عن ذكر") }, leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) }, trailingIcon = { if (itemSearch.isNotBlank()) IconButton(onClick = { itemSearch = "" }) { Icon(Icons.Default.Close, contentDescription = "مسح البحث") } })
                        val matches = remember(adhkar, itemSearch) { if (itemSearch.isBlank()) emptyList() else adhkar.filter { it.title.contains(itemSearch.trim(), ignoreCase = true) || it.text.contains(itemSearch.trim(), ignoreCase = true) }.take(60) }
                        if (itemSearch.isBlank()) Text("اكتب كلمة من عنوان الذكر أو نصه لعرض النتائج.", color = palette.muted, fontSize = 11.sp)
                        else if (matches.isEmpty()) Text("لا توجد نتائج مطابقة.", color = palette.muted, fontSize = 11.sp)
                        else {
                            Text("عدد النتائج المعروضة: " + matches.size, color = palette.muted, fontSize = 10.sp)
                            matches.forEach { item ->
                                var value by remember(item.id, targets[item.id]) { mutableStateOf((targets[item.id] ?: item.initialTarget).toString()) }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) { Text(item.title, color = palette.text, fontSize = 12.sp); Text(when { customTargets[item.id] == true -> "عدد مخصص للذكر"; categoryTargets[item.categoryId] != null -> "يتبع المجموعة"; else -> "العدد الأصلي في المحتوى" }, color = palette.muted, fontSize = 10.sp) }
                                    OutlinedTextField(value, { value = it.filter(Char::isDigit).take(5) }, modifier = Modifier.width(72.dp), singleLine = true)
                                    IconButton(onClick = { value.toIntOrNull()?.takeIf { it > 0 }?.let { onSetItem(item.id, it) } }) { Icon(Icons.Default.Check, contentDescription = "حفظ العدد", tint = palette.accent) }
                                    IconButton(onClick = { onResetItem(item.id) }, enabled = customTargets[item.id] == true) { Icon(Icons.Default.Refresh, contentDescription = "إلغاء تخصيص الذكر", tint = palette.muted) }
                                }
                                HorizontalDivider(color = palette.accent.copy(alpha = .1f))
                            }
                        }
                    }
                }

            }
        },
        confirmButton = { TextButton(onClick = { globalText.toIntOrNull()?.takeIf { it > 0 }?.let(onSetGlobal); onDismiss() }) { Text("حفظ وإغلاق") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إغلاق") } },
        containerColor = palette.surface
    )
}



private fun stableEncyclopediaBatchId(sourceJson: String): String {
    val digest = MessageDigest.getInstance("SHA-256").digest(sourceJson.toByteArray(Charsets.UTF_8))
    val suffix = digest.take(8).joinToString("") { byte -> "%02x".format(byte.toInt() and 0xff) }
    return "azkar-encyclopedia-$suffix"
}

private fun readBytesLimited(input: InputStream, maxBytes: Int): ByteArray {
    val output = ByteArrayOutputStream()
    val buffer = ByteArray(8 * 1024)
    var total = 0
    while (true) {
        val count = input.read(buffer)
        if (count < 0) break
        total += count
        require(total <= maxBytes) { "حجم الملف يتجاوز الحد المسموح (10 ميجابايت)." }
        output.write(buffer, 0, count)
    }
    return output.toByteArray()
}


private data class ContentMatrixGroupOption(
    val key: String,
    val sectionId: String?,
    val sectionTitle: String,
    val subgroupId: String?,
    val subgroupTitle: String?,
    val collection: DhikrCollection
)

@Composable
private fun ContentManagementScreen(
    palette: Palette,
    activeTargets: Map<String, Int>,
    onBack: () -> Unit,
    onContentChanged: () -> Unit
) {
    val context = LocalContext.current
    val repository = remember(context) { LocalContentRepository(context.applicationContext) }
    val screenPrefs = remember(context) { context.getSharedPreferences("azkar_content_ui", Context.MODE_PRIVATE) }
    var storageError by remember { mutableStateOf<String?>(null) }
    var current by remember {
        mutableStateOf(runCatching {
            val stored = repository.current()
            stored?.takeIf { it.contentVersion == "encyclopedia-v13" }.also {
                if (stored != null && it == null) {
                    storageError = "الحزمة المحلية ليست V13؛ لن تُعرض كمحتوى نشط."
                }
            }
        }.getOrElse {
            storageError = it.message ?: "تعذرت قراءة الإصدار المعتمد."
            null
        })
    }
    var staged by remember(repository) {
        mutableStateOf(runCatching {
            val revisions = repository.stagedRevisions().filter { it.contentVersion == "encyclopedia-v13" || it.contentVersion == "encyclopedia-v11" }
            revisions.lastOrNull {
                it.contentVersion == "encyclopedia-v13" || it.contentVersion == "encyclopedia-v13-draft"
            } ?: screenPrefs.getString("staged_batch_id", null)?.let { batchId ->
                    val revision = screenPrefs.getInt("staged_revision", -1)
                    if (revision > 0) repository.staged(batchId, revision)?.takeIf { it.contentVersion == "encyclopedia-v13" || it.contentVersion == "encyclopedia-v11" } else null
                } ?: revisions.lastOrNull()
        }.getOrElse {
            storageError = it.message ?: "تعذرت قراءة المسودة المحفوظة."
            null
        })
    }
    var stagedRevisions by remember(repository) {
        mutableStateOf(runCatching { repository.stagedRevisions().filter { it.contentVersion == "encyclopedia-v13" || it.contentVersion == "encyclopedia-v11" } }.getOrElse {
            storageError = it.message ?: "تعذرت قراءة سجل المسودات."
            emptyList()
        })
    }
    var approvedRevisions by remember(repository) {
        mutableStateOf(runCatching { repository.approvedRevisions().filter { it.contentVersion == "encyclopedia-v13" } }.getOrElse {
            storageError = it.message ?: "تعذرت قراءة سجل الإصدارات المعتمدة."
            emptyList()
        })
    }
    var rollbackCandidate by remember { mutableStateOf<ContentPackage?>(null) }
    var preview by remember { mutableStateOf<ContentPackageDiff?>(null) }
    var showImportDialog by remember { mutableStateOf(false) }
    var showRecordReview by remember { mutableStateOf(false) }
    var showMembershipMatrix by remember { mutableStateOf(false) }
    var reviewCheckedIds by remember(staged?.batch?.id, staged?.batch?.revision) {
        mutableStateOf(staged?.dhikr?.filter { it.editorialStatus == EditorialStatus.VERIFIED }?.map { it.id }?.toSet().orEmpty())
    }
    var packageJson by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var infoMessage by remember { mutableStateOf<String?>(null) }
    var isImportingFile by remember { mutableStateOf(false) }
    val importScope = rememberCoroutineScope()
    var isStorageBusy by remember { mutableStateOf(false) }
    fun launchStorageAction(failureMessage: String, action: suspend () -> Unit) {
        if (isStorageBusy) return
        importScope.launch {
            isStorageBusy = true
            try {
                action()
            } catch (cancelled: kotlinx.coroutines.CancellationException) {
                throw cancelled
            } catch (failure: Exception) {
                errorMessage = failure.message ?: failureMessage
            } finally {
                isStorageBusy = false
            }
        }
    }

    fun refreshRevisionHistory() {
        runCatching {
            val storedCurrent = repository.current()
            val refreshedCurrent = storedCurrent?.takeIf { it.contentVersion == "encyclopedia-v13" }
            val refreshedStaged = repository.stagedRevisions().filter { it.contentVersion == "encyclopedia-v13" || it.contentVersion == "encyclopedia-v11" }
            val refreshedApproved = repository.approvedRevisions().filter { it.contentVersion == "encyclopedia-v13" }
            Triple(refreshedCurrent, refreshedStaged, refreshedApproved)
        }.onSuccess { refreshed ->
            current = refreshed.first
            stagedRevisions = refreshed.second
            approvedRevisions = refreshed.third
            storageError = null
        }.onFailure { failure ->
            storageError = failure.message ?: "تعذرت قراءة سجل حزم المحتوى؛ لم نغيّر الملفات."
        }
    }

    suspend fun stagePackageJson(rawJson: String) {
        check(storageError == null) {
            "توجد مشكلة في ملفات المحتوى المحفوظة. أصلح القراءة أو أعد المحاولة قبل استيراد أي حزمة جديدة."
        }
        require(rawJson.toByteArray(Charsets.UTF_8).size <= 10 * 1024 * 1024) {
            "حجم الملف بعد التحويل يتجاوز الحد المسموح (10 ميجابايت)."
        }
        val result = withContext(Dispatchers.IO) {
            val decoded = if (AzkarEncyclopediaJsonImporter.isSourceFormat(rawJson)) {
                AzkarEncyclopediaJsonImporter.importDraft(rawJson, stableEncyclopediaBatchId(rawJson))
            } else {
                ContentPackageJsonCodec.decode(rawJson)
            }
            require(decoded.contentVersion == "encyclopedia-v13" || decoded.contentVersion == "encyclopedia-v11") {
                "مصدر الموسوعة غير مدعوم. استورد تحديثًا بصيغة V13 أو مسودة V11."
            }
            require(decoded.batch.status == BatchStatus.DRAFT) {
                "يجب استيراد الحزمة بحالة draft حتى تبدأ دورة المراجعة من البداية."
            }
            repository.stage(decoded)
            Triple(
                repository.staged(decoded.batch.id, decoded.batch.revision),
                repository.stagedRevisions().filter { it.contentVersion == "encyclopedia-v13" || it.contentVersion == "encyclopedia-v11" },
                repository.approvedRevisions().filter { it.contentVersion == "encyclopedia-v13" }
            )
        }
        staged = result.first
        stagedRevisions = result.second
        approvedRevisions = result.third
        screenPrefs.edit()
            .putString("staged_batch_id", result.first?.batch?.id)
            .putInt("staged_revision", result.first?.batch?.revision ?: -1)
            .apply()
        preview = null
        infoMessage = "تم التحقق من الحزمة وحفظها كمسودة. لم يتغير المحتوى المعتمد."
        errorMessage = null
        showImportDialog = false
        packageJson = ""
    }

    val jsonFilePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            importScope.launch {
                isImportingFile = true
                errorMessage = null
                infoMessage = "جارٍ قراءة الملف والتحقق منه..."
                try {
                    val packageJson = withContext(Dispatchers.IO) {
                        val input = requireNotNull(context.contentResolver.openInputStream(uri)) {
                            "تعذر فتح الملف المحدد من مزود الملفات."
                        }
                        val bytes = input.use { readBytesLimited(it, 10 * 1024 * 1024) }
                        require(bytes.isNotEmpty()) { "الملف المحدد فارغ." }
                        val mime = context.contentResolver.getType(uri).orEmpty()
                        val displayName = context.contentResolver.query(
                            uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null
                        )?.use { cursor ->
                            if (cursor.moveToFirst()) cursor.getString(0).orEmpty() else ""
                        }.orEmpty().ifBlank { uri.lastPathSegment.orEmpty().substringAfterLast('/') }
                        val batchId = "file-import-${System.currentTimeMillis()}"
                        when (ContentImportFormat.detect(displayName, mime, bytes)) {
                            ContentImportFormat.LEGACY_XLS ->
                                error("ملفات Excel القديمة بصيغة .xls غير مدعومة. افتح الملف واحفظ نسخة بصيغة .xlsx ثم أعد الاستيراد.")
                            ContentImportFormat.XLSX ->
                                ContentPackageJsonCodec.encode(AdhkarXlsxImporter.importDraft(bytes, batchId))
                            ContentImportFormat.CSV ->
                                ContentPackageJsonCodec.encode(AdhkarCsvImporter.importDraft(StrictUtf8.decode(bytes).removePrefix("\uFEFF"), batchId))
                            ContentImportFormat.JSON -> {
                                val jsonText = StrictUtf8.decode(bytes).removePrefix("\uFEFF")
                                if (AzkarEncyclopediaJsonImporter.isSourceFormat(jsonText)) {
                                    ContentPackageJsonCodec.encode(
                                        AzkarEncyclopediaJsonImporter.importDraft(jsonText, stableEncyclopediaBatchId(jsonText))
                                    )
                                } else jsonText
                            }
                            ContentImportFormat.UNKNOWN ->
                                error("تعذر تحديد نوع الملف. اختر ملف XLSX أو CSV أو JSON غير مشفر.")
                        }
                    }
                    stagePackageJson(packageJson)
                } catch (failure: Exception) {
                    errorMessage = failure.message ?: "تعذر استيراد الملف المحدد."
                    infoMessage = null
                } finally {
                    isImportingFile = false
                }
            }
        }
    }

    Box(
        Modifier.fillMaxSize()
            .background(palette.background)
    ) {
        Column(Modifier.fillMaxSize().padding(horizontal = 18.dp)) {
            Spacer(Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "رجوع", tint = palette.text)
                }
                Column(Modifier.weight(1f)) {
                    Text("إدارة المحتوى", color = palette.text, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                    Text("استيراد ومراجعة إصدارات الأذكار قبل اعتمادها", color = palette.muted, fontSize = 11.sp)
                }
            }
            Spacer(Modifier.height(12.dp))
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                if (storageError != null) {
                    item {
                        Row(
                            Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
                                .background(MaterialTheme.colorScheme.error.copy(alpha = .08f))
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text("تعذر التحقق من سلامة ملفات المحتوى", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                Text(
                                    "لم نستبدل الملفات التالفة، وتم إيقاف الاستيراد مؤقتًا لحماية الإصدارات المحفوظة. ${storageError.orEmpty()}",
                                    color = palette.muted, fontSize = 11.sp, lineHeight = 17.sp
                                )
                            }
                            IconButton(onClick = { refreshRevisionHistory() }) {
                                Icon(Icons.Default.Refresh, contentDescription = "إعادة فحص ملفات المحتوى", tint = palette.accent)
                            }
                        }
                    }
                }
                item {
                    ContentStatusCard(
                        title = "الإصدار المعتمد حالياً",
                        packageValue = current,
                        emptyText = "لا توجد حزمة محتوى معتمدة بعد. بيانات الشاشة الرئيسية ما زالت تجريبية.",
                        palette = palette
                    )
                }
                if (current != null) {
                    item {
                        ContentIntegrityCard(
                            title = "مؤشرات سلامة الإصدار المعتمد",
                            report = ContentIntegrityReport.from(current!!),
                            palette = palette
                        )
                    }
                }
                if (staged != null) {
                    item {
                        ContentIntegrityCard(
                            title = "مؤشرات المسودة قبل المراجعة",
                            report = ContentIntegrityReport.from(staged!!),
                            palette = palette
                        )
                    }
                }
                item {
                    Column(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp))
                            .background(palette.surface)
                            .border(palette.matteGoldBorderStroke(0.9f, .24f), RoundedCornerShape(20.dp))
                            .padding(16.dp)
                    ) {
                        Text("إضافة حزمة محتوى", color = palette.text, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "يمكنك لصق حزمة التطبيق أو ملف موسوعة الأذكار الأصلي JSON. ستُفحص البيانات وتُحفظ كمسودة دون استبدال المحتوى المعتمد.",
                            color = palette.muted, fontSize = 12.sp, lineHeight = 19.sp
                        )
                        Spacer(Modifier.height(12.dp))
                        Button(
                            enabled = storageError == null,
                            onClick = { errorMessage = null; infoMessage = null; showImportDialog = true },
                            modifier = Modifier.fillMaxWidth().matteGoldPrimaryButton(palette, enabled = storageError == null),
                            colors = matteGoldPrimaryButtonColors(palette)
                        ) {
                            Icon(Icons.Default.FileOpen, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("لصق حزمة JSON")
                        }
                        Spacer(Modifier.height(8.dp))
                        OutlinedButton(
                            enabled = !isImportingFile && storageError == null,
                            onClick = {
                                errorMessage = null
                                infoMessage = null
                                jsonFilePicker.launch(
                                    arrayOf(
                                        "application/json",
                                        "text/csv",
                                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                                        "application/octet-stream",
                                        "*/*"
                                    )
                                )
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.FolderOpen, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("اختيار ملف JSON أو CSV أو XLSX من Excel", color = palette.text)
                        }
                    }
                }
                if (staged != null) {
                    item {
                        val unverifiedCount = staged!!.dhikr.count { it.editorialStatus != EditorialStatus.VERIFIED }
                        Column(
                            Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp))
                                .background(palette.surface)
                                .border(1.dp, palette.accent.copy(alpha = .24f), RoundedCornerShape(20.dp))
                                .padding(16.dp)
                        ) {
                            Text("الحزمة قيد المراجعة", color = palette.text, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                            Text(
                                "المعرّف: ${staged!!.batch.id}  •  المراجعة: ${staged!!.batch.revision}",
                                color = palette.muted, fontSize = 11.sp
                            )
                            Text(
                                "السجلات: ${staged!!.dhikr.size}  •  مواضع العرض: ${staged!!.placements.size}",
                                color = palette.muted, fontSize = 11.sp
                            )
                            Spacer(Modifier.height(8.dp))
                            OutlinedButton(
                                onClick = { showMembershipMatrix = true },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.GridView, contentDescription = null)
                                Spacer(Modifier.width(7.dp))
                                Text("مصفوفة توزيع الأذكار والمجموعات", color = palette.text)
                            }
                            Spacer(Modifier.height(10.dp))
                            Button(
                                onClick = {
                                    runCatching {
                                        require(staged!!.contentVersion == "encyclopedia-v13") {
                                            "لا يمكن تفعيل أي نسخة غير V13؛ تظل النسخ الأخرى محفوظة كمسودات فقط."
                                        }
                                        current = repository.activateDraftForPersonalUse(staged!!.batch.id, staged!!.batch.revision)
                                        onContentChanged()
                                        infoMessage = "تم تطبيق النسخة على هذا الجهاز كمسودة. النصوص ما زالت غير مراجعة، ويمكنك متابعة المراجعة أو الرجوع لنسخة معتمدة."
                                        errorMessage = null
                                    }.onFailure { errorMessage = it.message ?: "تعذر تطبيق النسخة على الجهاز." }
                                },
                                modifier = Modifier.fillMaxWidth().matteGoldPrimaryButton(palette, enabled = staged!!.contentVersion == "encyclopedia-v13"),
                                colors = matteGoldPrimaryButtonColors(palette),
                                enabled = staged!!.contentVersion == "encyclopedia-v13"
                            ) { Text("تطبيق هذه النسخة على الجهاز (مسودة)") }
                            Text(
                                "سيظهر المحتوى فورًا على جهازك مع بقاء حالته غير معتمدة؛ هذا لا يعني التحقق من صحة النصوص أو التخريج.",
                                color = palette.muted, fontSize = 10.sp, lineHeight = 15.sp
                            )
                            Spacer(Modifier.height(8.dp))
                            OutlinedButton(
                                onClick = {
                                    reviewCheckedIds = staged!!.dhikr
                                        .filter { it.editorialStatus == EditorialStatus.VERIFIED }
                                        .map { it.id }.toSet()
                                    showRecordReview = true
                                },
                                modifier = Modifier.fillMaxWidth(),
                                enabled = staged!!.contentVersion == "encyclopedia-v13"
                            ) { Text("فتح مراجعة السجلات (" + staged!!.dhikr.size + ")", color = palette.text) }
                            Spacer(Modifier.height(8.dp))
                            when (staged!!.batch.status) {
                                BatchStatus.DRAFT -> Button(
                                    onClick = {
                                        runCatching {
                                            staged = repository.submitForReview(staged!!.batch.id, staged!!.batch.revision)
                                            refreshRevisionHistory()
                                            preview = null
                                            infoMessage = "تم نقل المسودة إلى مرحلة المراجعة."
                                            errorMessage = null
                                        }.onFailure { errorMessage = it.message ?: "تعذر إرسال المسودة للمراجعة." }
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.buttonColors(containerColor = palette.accent, contentColor = palette.background),
                                    enabled = staged!!.contentVersion == "encyclopedia-v13"
                                ) { Text("إرسال للمراجعة") }
                                BatchStatus.REVIEW -> {
                                    OutlinedButton(
                                        onClick = {
                                            runCatching {
                                                preview = repository.previewDiff(staged!!.batch.id, staged!!.batch.revision)
                                                errorMessage = null
                                            }.onFailure { errorMessage = it.message ?: "تعذر إنشاء المقارنة." }
                                        },
                                        modifier = Modifier.fillMaxWidth()
                                    ) { Text("معاينة الفروقات", color = palette.text) }
                                    if (preview != null) {
                                        Spacer(Modifier.height(8.dp))
                                        ContentDiffSummary(preview!!, palette)
                                        Spacer(Modifier.height(8.dp))
                                        Button(
                                            onClick = {
                                                runCatching {
                                                    require(staged!!.contentVersion == "encyclopedia-v13") {
                                                        "اعتماد وتفعيل الموسوعة متاحان لـ V13 فقط."
                                                    }
                                                    current = repository.approve(
                                                        staged!!.batch.id,
                                                        staged!!.batch.revision,
                                                        preview!!.fingerprint
                                                    )
                                                    onContentChanged()
                                                    staged = null
                                                    refreshRevisionHistory()
                                                    screenPrefs.edit().remove("staged_batch_id").remove("staged_revision").apply()
                                                    preview = null
                                                    infoMessage = "تم اعتماد الحزمة وحفظ نسختها."
                                                    errorMessage = null
                                                }.onFailure { errorMessage = it.message ?: "تعذر اعتماد الحزمة. أعد معاينة الفروقات." }
                                            },
                                            modifier = Modifier.fillMaxWidth().matteGoldPrimaryButton(palette, enabled = unverifiedCount == 0),
                                            colors = matteGoldPrimaryButtonColors(palette),
                                            enabled = unverifiedCount == 0
                                        ) { Text("اعتماد هذه النسخة") }
                                        if (unverifiedCount > 0) {
                                            Text(
                                                "لا يمكن اعتماد الحزمة قبل مراجعة كل سجل وتغيير حالته إلى VERIFIED. المتبقي: $unverifiedCount.",
                                                color = MaterialTheme.colorScheme.error,
                                                fontSize = 11.sp,
                                                lineHeight = 17.sp
                                            )
                                        }
                                    }
                                }
                                else -> Text("هذه الحزمة ليست في حالة تسمح بالمراجعة.", color = palette.muted, fontSize = 12.sp)
                            }
                        }
                    }
                }
                if (stagedRevisions.isNotEmpty()) {
                    item {
                        Column(
                            Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp))
                                .background(palette.surface)
                                .border(1.dp, palette.accent.copy(alpha = .24f), RoundedCornerShape(20.dp))
                                .padding(16.dp)
                        ) {
                            Text("المسودات والمراجعات المحفوظة", color = palette.text, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(8.dp))
                            stagedRevisions.forEach { revision ->
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Text("${revision.batch.id} • مراجعة ${revision.batch.revision}", color = palette.text, fontSize = 12.sp)
                                        Text(
                                            if (revision.contentVersion == "encyclopedia-v13" || revision.contentVersion == "encyclopedia-v13-draft") {
                                                "V13 • مسودة مرجعية • ${revision.dhikr.size} ذكرًا"
                                            } else {
                                                "نسخة تاريخية محفوظة • ${revision.batch.status} • ${revision.dhikr.size} ذكرًا"
                                            },
                                            color = palette.muted, fontSize = 10.sp
                                        )
                                    }
                                    TextButton(onClick = {
                                        staged = revision
                                        preview = null
                                        screenPrefs.edit()
                                            .putString("staged_batch_id", revision.batch.id)
                                            .putInt("staged_revision", revision.batch.revision)
                                            .apply()
                                        infoMessage = "تم فتح النسخة المحفوظة."
                                        errorMessage = null
                                    }) { Text("فتح") }
                                }
                            }
                        }
                    }
                }
                if (approvedRevisions.isNotEmpty()) {
                    item {
                        Column(
                            Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp))
                                .background(palette.surface)
                                .border(1.dp, palette.accent.copy(alpha = .24f), RoundedCornerShape(20.dp))
                                .padding(16.dp)
                        ) {
                            Text("سجل النسخ المعتمدة", color = palette.text, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(8.dp))
                            approvedRevisions.asReversed().forEach { revision ->
                                val isCurrent = current?.batch?.id == revision.batch.id &&
                                    current?.batch?.revision == revision.batch.revision
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Text("${revision.batch.id} • مراجعة ${revision.batch.revision}", color = palette.text, fontSize = 12.sp)
                                        Text(if (isCurrent) "الإصدار النشط" else "${revision.dhikr.size} أذكار • نسخة محفوظة", color = palette.muted, fontSize = 10.sp)
                                    }
                                    TextButton(onClick = { rollbackCandidate = revision }, enabled = !isCurrent) {
                                        Text("استعادة")
                                    }
                                }
                            }
                        }
                    }
                }
                if (infoMessage != null) {
                    item { Text(infoMessage!!, color = palette.accent, fontSize = 12.sp) }
                }
                if (errorMessage != null) {
                    item {
                        Text(
                            errorMessage!!,
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 12.sp,
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.error.copy(alpha = .08f)).padding(12.dp)
                        )
                    }
                }
                item {
                    Text(
                        "ملاحظة: يدعم الاستيراد ملفات XLSX متعددة الأوراق بعناوين عربية، بما فيها العدد الافتراضي والاجتهادي ومجموعات الأوراق الفرعية، إضافة إلى JSON وCSV. تُحفظ البيانات المستوردة كمسودة للمراجعة والاعتماد، ولا تستبدل المحتوى الحالي أو تقدم العدّ المحفوظ تلقائيًا.",
                        color = palette.muted, fontSize = 11.sp, lineHeight = 17.sp
                    )
                }
            }
        }
    }

    if (rollbackCandidate != null) {
        AlertDialog(
            onDismissRequest = { rollbackCandidate = null },
            title = { Text("استعادة نسخة معتمدة") },
            text = {
                Text(
                    "سيتم جعل ${rollbackCandidate!!.batch.id} — المراجعة ${rollbackCandidate!!.batch.revision} هي النسخة الحالية. لن يتم حذف النسخ الأحدث أو تعديل العدادات والتخصيصات.",
                    color = palette.text
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    runCatching {
                        current = repository.rollbackTo(
                            rollbackCandidate!!.batch.id,
                            rollbackCandidate!!.batch.revision
                        )
                        onContentChanged()
                        infoMessage = "تم استعادة النسخة المعتمدة المطلوبة."
                        errorMessage = null
                        rollbackCandidate = null
                    }.onFailure {
                        errorMessage = it.message ?: "تعذرت استعادة النسخة."
                        rollbackCandidate = null
                    }
                }) { Text("تأكيد الاستعادة") }
            },
            dismissButton = { TextButton(onClick = { rollbackCandidate = null }) { Text("إلغاء") } },
            containerColor = palette.surface
        )
    }

    if (showRecordReview && staged != null) {
        val reviewPackage = staged!!
        val placementsByDhikrId = reviewPackage.placements.associateBy { it.dhikrId }
        AlertDialog(
            onDismissRequest = { showRecordReview = false },
            title = { Text("مراجعة سجلات المحتوى • " + reviewPackage.dhikr.size, color = palette.text) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "ضع علامة VERIFIED فقط بعد مطابقة النص والعدد والفضيلة والتخريج مع مصدر مستقل. وجود مرجع مكتوب في الملف لا يعني أنه تم التحقق منه.",
                        color = palette.muted,
                        fontSize = 11.sp,
                        lineHeight = 17.sp
                    )
                    Text("تم التحقق: " + reviewCheckedIds.size + " / " + reviewPackage.dhikr.size, color = palette.accent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    LazyColumn(
                        Modifier.fillMaxWidth().heightIn(max = 320.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(reviewPackage.dhikr, key = { it.id }) { record ->
                            val placement = placementsByDhikrId[record.id]
                            Column(
                                Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                                    .background(palette.surface)
                                    .padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Checkbox(
                                        checked = record.id in reviewCheckedIds,
                                        onCheckedChange = { checked ->
                                            reviewCheckedIds = if (checked) reviewCheckedIds + record.id else reviewCheckedIds - record.id
                                        }
                                    )
                                    Column(Modifier.weight(1f)) {
                                        Text(record.titleAr, color = palette.text, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                        Text((placement?.sectionTitleAr ?: "") + " • " + (placement?.subgroupTitleAr ?: ""), color = palette.muted, fontSize = 10.sp)
                                    }
                                    Text(
                                        when {
                                            record.id in reviewCheckedIds -> "موثوق بعد المراجعة"
                                            record.editorialStatus == EditorialStatus.IJTIHAD -> "اجتهاد"
                                            else -> "غير موثق"
                                        },
                                        color = when {
                                            record.id in reviewCheckedIds -> palette.accent
                                            record.editorialStatus == EditorialStatus.IJTIHAD -> Color(0xFFB7791F)
                                            else -> MaterialTheme.colorScheme.error
                                        },
                                        fontSize = 9.sp
                                    )
                                }
                                Text(record.bodyAr, color = palette.text, fontSize = 15.sp, lineHeight = 25.sp)
                                Text("التكرار: " + (placement?.repetition?.sourceTextAr ?: ""), color = palette.muted, fontSize = 10.sp)
                                Text("الفضيلة: " + (record.virtueAr ?: ""), color = palette.muted, fontSize = 10.sp, lineHeight = 15.sp)
                                Text("المصدر: " + (record.referenceText ?: ""), color = palette.muted, fontSize = 10.sp, lineHeight = 15.sp)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    runCatching {
                        val updated = reviewPackage.dhikr.map { record ->
                            val nextStatus = when {
                                record.id in reviewCheckedIds -> EditorialStatus.VERIFIED
                                record.editorialStatus == EditorialStatus.VERIFIED -> EditorialStatus.USER_SUBMITTED_UNVERIFIED
                                else -> record.editorialStatus
                            }
                            record.copy(editorialStatus = nextStatus)
                        }
                        if (updated == reviewPackage.dhikr) {
                            infoMessage = "لا توجد تغييرات في حالات المراجعة."
                        } else {
                            val revised = repository.reviseStaged(reviewPackage.batch.id, reviewPackage.batch.revision, updated)
                            staged = revised
                            screenPrefs.edit().putString("staged_batch_id", revised.batch.id).putInt("staged_revision", revised.batch.revision).apply()
                            refreshRevisionHistory()
                            preview = null
                            infoMessage = "حُفظت حالات المراجعة في مراجعة جديدة. أرسلها للمراجعة ثم عاين الفروقات قبل الاعتماد."
                        }
                        errorMessage = null
                        showRecordReview = false
                    }.onFailure {
                        errorMessage = it.message ?: "تعذر حفظ حالات المراجعة."
                        showRecordReview = false
                    }
                }) { Text("حفظ حالات المراجعة") }
            },
            dismissButton = { TextButton(onClick = { showRecordReview = false }) { Text("إغلاق") } },
            containerColor = palette.surface
        )
    }

    if (showMembershipMatrix && staged != null) {
        val matrixPackage = staged!!
        val matrixPlacementsBySection = remember(matrixPackage.batch.id, matrixPackage.batch.revision) {
            matrixPackage.placements.filter { it.sectionId != null }.groupBy { it.sectionId!! }
        }
        val matrixPlacementsByScope = remember(matrixPackage.batch.id, matrixPackage.batch.revision) {
            matrixPackage.placements.groupBy { it.sectionId to it.subgroupId }
        }
        val matrixPlacementsByDhikr = remember(matrixPackage.batch.id, matrixPackage.batch.revision) {
            matrixPackage.placements.groupBy { it.dhikrId }.mapValues { (_, placements) ->
                placements.sortedWith(compareBy({ it.sectionTitleAr.orEmpty() }, { it.subgroupTitleAr.orEmpty() }, { it.position }))
            }
        }
        val matrixPlacementById = remember(matrixPackage.batch.id, matrixPackage.batch.revision) {
            matrixPackage.placements.associateBy { it.id }
        }
        val baseMatrixGroups = remember(matrixPackage.batch.id, matrixPackage.batch.revision) {
            val sections = matrixPackage.placements
                .filter { it.sectionId != null && !it.sectionTitleAr.isNullOrBlank() }
                .distinctBy { it.sectionId }
            val groups = buildList {
                sections.forEach { section ->
                    val sectionId = section.sectionId!!
                    add(sectionId to null)
                    matrixPlacementsBySection[sectionId].orEmpty()
                        .filter { it.subgroupId != null }
                        .map { it.subgroupId to it.subgroupTitleAr }
                        .distinctBy { it.first }
                        .forEach { (subgroupId, _) -> add(sectionId to subgroupId) }
                }
            }
            groups.mapNotNull { (sectionId, subgroupId) ->
                val scopedPlacements = matrixPlacementsByScope[sectionId to subgroupId].orEmpty()
                // Keep a parent group visible even when every existing dhikr is assigned to subgroups.
                val first = (if (subgroupId == null) {
                    sections.firstOrNull { it.sectionId == sectionId }
                } else {
                    scopedPlacements.firstOrNull()
                }) ?: return@mapNotNull null
                val subgroupTitle = if (subgroupId == null) null else scopedPlacements.firstOrNull()?.subgroupTitleAr
                ContentMatrixGroupOption(
                    key = if (subgroupId == null) "section:$sectionId" else "subgroup:$sectionId:$subgroupId",
                    sectionId = sectionId,
                    sectionTitle = first.sectionTitleAr.orEmpty(),
                    subgroupId = subgroupId,
                    subgroupTitle = subgroupTitle,
                    collection = first.collection
                )
            }.distinctBy { it.key } + // Preserve the first-seen source order when no saved groupOrder exists.
                matrixPackage.placements.asSequence()
                    .filter { it.sectionId == null && it.collection != DhikrCollection.GENERAL }
                    .map { it.collection }
                    .distinct()
                    .map { collection ->
                        ContentMatrixGroupOption(
                            key = "collection:${collection.name.lowercase()}",
                            sectionId = null,
                            sectionTitle = when (collection) {
                                DhikrCollection.MORNING -> "أذكار الصباح"
                                DhikrCollection.EVENING -> "أذكار المساء"
                                DhikrCollection.AFTER_PRAYER -> "أذكار الصلاة"
                                DhikrCollection.GENERAL -> "المجموعة العامة"
                            },
                            subgroupId = null,
                            subgroupTitle = null,
                            collection = collection
                        )
                    }.toList() +
                ContentMatrixGroupOption(
                    key = "collection:general",
                    sectionId = null,
                    sectionTitle = "المجموعة العامة",
                    subgroupId = null,
                    subgroupTitle = null,
                    collection = DhikrCollection.GENERAL
                )
        }
        var additionalMatrixGroups by remember(matrixPackage.batch.id, matrixPackage.batch.revision) {
            mutableStateOf(emptyList<ContentMatrixGroupOption>())
        }
        var matrixGroupOrder by remember(matrixPackage.batch.id, matrixPackage.batch.revision) {
            val savedOrder = matrixPackage.groupOrder
            mutableStateOf(
                (savedOrder.filter { key -> baseMatrixGroups.any { it.key == key } } +
                    baseMatrixGroups.map { it.key }.filterNot { it in savedOrder }).distinct()
            )
        }
        val matrixGroupOrderRank = remember(matrixGroupOrder) {
            matrixGroupOrder.withIndex().associate { it.value to it.index }
        }
        val matrixGroups = remember(baseMatrixGroups, additionalMatrixGroups, matrixGroupOrderRank) {
            (baseMatrixGroups + additionalMatrixGroups).sortedBy { group ->
                matrixGroupOrderRank[group.key] ?: Int.MAX_VALUE
            }
        }
        val matrixGroupByScope = remember(matrixGroups) {
            matrixGroups.filter { it.sectionId != null }.associateBy { it.sectionId to it.subgroupId }
        }
        var showAddMatrixGroup by remember { mutableStateOf(false) }
        var showRenameMatrixGroup by remember { mutableStateOf(false) }
        var editingMatrixGroup by remember { mutableStateOf<ContentMatrixGroupOption?>(null) }
        var editingMatrixGroupTitle by remember { mutableStateOf("") }
        var matrixGroupTitleOverrides by remember(matrixPackage.batch.id, matrixPackage.batch.revision) {
            mutableStateOf(emptyMap<String, String>())
        }
        var newMatrixGroupTitle by remember { mutableStateOf("") }
        var newMatrixGroupCollection by remember { mutableStateOf(DhikrCollection.GENERAL) }
        var createMatrixSubgroup by remember { mutableStateOf(false) }
        var newMatrixParentSectionId by remember { mutableStateOf<String?>(null) }
        var showMatrixParentMenu by remember { mutableStateOf(false) }
        var showMatrixCollectionMenu by remember { mutableStateOf(false) }
        var matrixMembership by remember(matrixPackage.batch.id, matrixPackage.batch.revision) {
            mutableStateOf(matrixGroups.associate { group ->
                group.key to matrixPlacementsByScope[group.sectionId to group.subgroupId]
                    .orEmpty().filter { group.sectionId != null || it.collection == group.collection }
                    .map { it.dhikrId }.toSet()
            })
        }
        var matrixOrderByGroup by remember(matrixPackage.batch.id, matrixPackage.batch.revision) {
            mutableStateOf(matrixGroups.associate { group ->
                group.key to matrixPlacementsByScope[group.sectionId to group.subgroupId]
                    .orEmpty().filter { group.sectionId != null || it.collection == group.collection }
                    .sortedBy { it.position }.map { it.dhikrId }
            })
        }
        var matrixGroupCenters by remember { mutableStateOf(emptyMap<String, Float>()) }
        fun reorderMatrixGroup(sourceKey: String, targetKey: String) {
            if (sourceKey == targetKey) return
            val source = matrixGroups.firstOrNull { it.key == sourceKey } ?: return
            val target = matrixGroups.firstOrNull { it.key == targetKey } ?: return
            val movingBlock = when {
                source.sectionId == null && target.sectionId == null -> listOf(sourceKey)
                source.sectionId != null && target.sectionId != null &&
                    source.subgroupId == null && target.subgroupId == null ->
                    matrixGroups.filter { it.sectionId == source.sectionId }.map { it.key }
                source.subgroupId != null && target.subgroupId != null &&
                    source.sectionId == target.sectionId -> listOf(sourceKey)
                else -> return
            }
            if (movingBlock.isEmpty() || targetKey in movingBlock) return
            matrixGroupOrder = ai.bfb.azkar.domain.groups.UnifiedAdhkarReorderPolicy
                .moveBlockBefore(matrixGroups.map { it.key }, movingBlock, targetKey)
        }
        fun moveMatrixMemberTo(groupKey: String, dhikrId: String, targetDhikrId: String) {
            if (dhikrId == targetDhikrId) return
            val members = matrixMembership[groupKey].orEmpty()
            if (dhikrId !in members || targetDhikrId !in members) return
            val currentOrder = matrixOrderByGroup[groupKey].orEmpty().filter { it in members }
            if (dhikrId !in currentOrder || targetDhikrId !in currentOrder) return
            val nextOrder = ai.bfb.azkar.domain.groups.UnifiedAdhkarReorderPolicy
                .moveWithinScope(currentOrder, dhikrId, targetDhikrId)
            matrixOrderByGroup = matrixOrderByGroup + (groupKey to nextOrder)
        }
        var matrixQuery by remember(matrixPackage.batch.id, matrixPackage.batch.revision) { mutableStateOf("") }
        var matrixCountSourceByDhikr by remember(matrixPackage.batch.id, matrixPackage.batch.revision) {
            mutableStateOf(matrixPackage.dhikr.associate { record ->
                record.id to (matrixPlacementsByDhikr[record.id].orEmpty()
                    .minByOrNull { it.position }?.id.orEmpty())
            })
        }
        val matrixHorizontalScroll = rememberScrollState()
        val matrixListState = rememberLazyListState()
        val countRulesRepository = remember(context) {
            ai.bfb.azkar.data.user.SharedPreferencesIjtihadiCountRulesRepository(context.applicationContext)
        }
        fun resolvePlacementEffectiveCount(placement: DhikrPlacement): Int? =
            activeTargets[placement.id] ?: countRulesRepository.resolve(
                sourceCount = placement.repetition.defaultCount,
                placementGroupIds = setOfNotNull(placement.sectionId, placement.subgroupId),
                placementId = placement.id,
                sourceFileIjtihadiCount = placement.repetition.ijtihadiCount,
                placementGroupDepths = buildMap {
                    placement.sectionId?.let { put(it, 1) }
                    placement.subgroupId?.let { put(it, 2) }
                }
            ).effectiveCount
        val filteredRecords = remember(matrixPackage.dhikr, matrixQuery) {
            matrixPackage.dhikr.filter { record ->
                matrixQuery.isBlank() || record.titleAr.contains(matrixQuery, ignoreCase = true) ||
                    record.bodyAr.contains(matrixQuery, ignoreCase = true)
            }
        }
        AlertDialog(
            onDismissRequest = { showMembershipMatrix = false },
            title = { Text("مصفوفة توزيع الأذكار", color = palette.text, fontWeight = FontWeight.Bold) },
            text = {
                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "اسحب مقبض المجموعة لتغيير ترتيب الأعمدة؛ واسحب مقبض الذكر داخل عمود المجموعة لترتيب ظهوره فيها بشكل مستقل. للنسخ اترك المجموعة الأصلية محددة وأضف الوجهة؛ وللنقل أزل عضوية المصدر مع تحديد الوجهة، فيبقى معرّف الموضع وتقدمه محفوظين. اختر مصدر العدد قبل الحفظ ليُحفظ العدد الفعلي للنسخة الجديدة.",
                        color = palette.muted, fontSize = 11.sp, lineHeight = 17.sp
                    )
                    OutlinedTextField(
                        value = matrixQuery,
                        onValueChange = { matrixQuery = it },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        label = { Text("ابحث عن ذكر") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) }
                    )
                    Text(
                        "${matrixPackage.dhikr.size} ذكرًا • ${matrixGroups.size} موضع مجموعة • ${matrixPackage.placements.size} عضوية",
                        color = palette.accent, fontSize = 10.sp, fontWeight = FontWeight.Bold
                    )
                    OutlinedButton(
                        onClick = { showAddMatrixGroup = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.CreateNewFolder, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("إضافة مجموعة جديدة", color = palette.text)
                    }
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text("الذكر / مصدر العدد", Modifier.width(148.dp), color = palette.text, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                        Row(Modifier.weight(1f).horizontalScroll(matrixHorizontalScroll)) {
                            matrixGroups.forEach { group ->
                                Box(
                                    Modifier.width(112.dp).padding(4.dp).onGloballyPositioned { coordinates ->
                                        matrixGroupCenters = matrixGroupCenters + (
                                            group.key to (coordinates.positionInRoot().x + coordinates.size.width / 2f)
                                        )
                                    },
                                    contentAlignment = Alignment.Center
                                ) {
                                    val originalTitle = if (group.subgroupTitle.isNullOrBlank()) group.sectionTitle else group.subgroupTitle
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                                        Icon(
                                            Icons.Default.DragHandle,
                                            contentDescription = "اسحب لإعادة ترتيب المجموعة",
                                            modifier = Modifier.size(44.dp).matrixGroupReorderDragHandle(
                                                groupKey = group.key,
                                                groupOrder = matrixGroups.map { it.key },
                                                itemCenters = matrixGroupCenters,
                                                onDrop = { targetKey -> reorderMatrixGroup(group.key, targetKey) }
                                            ),
                                            tint = palette.accent
                                        )
                                        if (group.sectionId == null) {
                                            Text(
                                                originalTitle.orEmpty(),
                                                color = palette.text, fontSize = 9.sp, textAlign = TextAlign.Center, lineHeight = 13.sp
                                            )
                                        } else {
                                            TextButton(
                                                onClick = {
                                                    editingMatrixGroup = group
                                                    editingMatrixGroupTitle = matrixGroupTitleOverrides[group.key] ?: originalTitle.orEmpty()
                                                    showRenameMatrixGroup = true
                                                },
                                                contentPadding = PaddingValues(horizontal = 2.dp, vertical = 0.dp)
                                            ) {
                                                Text(
                                                    (if (group.subgroupTitle.isNullOrBlank()) "↳ " else "") +
                                                        (matrixGroupTitleOverrides[group.key] ?: originalTitle.orEmpty()),
                                                    color = palette.text, fontSize = 9.sp, textAlign = TextAlign.Center, lineHeight = 13.sp
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    HorizontalDivider(color = palette.accent.copy(alpha = .3f))
                    LazyColumn(
                        state = matrixListState,
                        modifier = Modifier.fillMaxWidth().heightIn(max = 390.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        items(filteredRecords, key = { it.id }) { record ->
                            val sourceChoices = matrixPlacementsByDhikr[record.id].orEmpty()
                            var sourceMenuExpanded by remember(record.id) { mutableStateOf(false) }
                            val selectedSource = sourceChoices.firstOrNull { it.id == matrixCountSourceByDhikr[record.id] }
                                ?: sourceChoices.firstOrNull()
                            Row(Modifier.fillMaxWidth().heightIn(min = 58.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.width(148.dp).padding(end = 6.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        if (record.titleAr == "ذكر") "ذكر رقم ${selectedSource?.position ?: "—"}" else record.titleAr,
                                        color = palette.text, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, maxLines = 2
                                    )
                                    Text(record.bodyAr, color = palette.muted, fontSize = 8.sp, maxLines = 2, lineHeight = 11.sp)
                                    if (sourceChoices.isNotEmpty()) {
                                        Box {
                                            TextButton(
                                                onClick = { sourceMenuExpanded = true },
                                                contentPadding = PaddingValues(horizontal = 2.dp, vertical = 0.dp)
                                            ) {
                                                Text(
                                                    "مصدر العدد: ${selectedSource?.let { it.sectionTitleAr ?: collectionLabel(it.collection.name.lowercase()) } ?: "غير محدد"}${selectedSource?.subgroupTitleAr?.let { " / $it" }.orEmpty()} • ${selectedSource?.let { resolvePlacementEffectiveCount(it)?.toString() } ?: "غير محدد"}",
                                                    color = palette.accent, fontSize = 8.sp, maxLines = 2
                                                )
                                            }
                                            DropdownMenu(
                                                expanded = sourceMenuExpanded,
                                                onDismissRequest = { sourceMenuExpanded = false }
                                            ) {
                                                sourceChoices.forEach { choice ->
                                                    DropdownMenuItem(
                                                        text = {
                                                            Text(
                                                                "${choice.sectionTitleAr ?: collectionLabel(choice.collection.name.lowercase())}${choice.subgroupTitleAr?.let { " / $it" }.orEmpty()} • العدد الحالي: ${resolvePlacementEffectiveCount(choice)?.toString() ?: "غير محدد"}",
                                                                fontSize = 10.sp
                                                            )
                                                        },
                                                        onClick = {
                                                            matrixCountSourceByDhikr = matrixCountSourceByDhikr + (record.id to choice.id)
                                                            sourceMenuExpanded = false
                                                        }
                                                    )
                                                }
                                            }
                                        }
                                    } else {
                                        Text("لا يوجد موضع مصدر؛ سيستخدم العدد الافتراضي إن توفر.", color = palette.muted, fontSize = 8.sp)
                                    }
                                }
                                Row(Modifier.weight(1f).horizontalScroll(matrixHorizontalScroll), verticalAlignment = Alignment.CenterVertically) {
                                    matrixGroups.forEach { group ->
                                        val checked = record.id in matrixMembership[group.key].orEmpty()
                                        Box(Modifier.width(112.dp), contentAlignment = Alignment.Center) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Checkbox(
                                                    checked = checked,
                                                    onCheckedChange = { nextChecked ->
                                                        matrixMembership = matrixMembership.toMutableMap().also { updated ->
                                                            val members = updated[group.key].orEmpty()
                                                            updated[group.key] = if (nextChecked) members + record.id else members - record.id
                                                        }
                                                        val currentOrder = matrixOrderByGroup[group.key].orEmpty()
                                                        matrixOrderByGroup = matrixOrderByGroup + (
                                                            group.key to if (nextChecked) {
                                                                if (record.id in currentOrder) currentOrder else currentOrder + record.id
                                                            } else currentOrder - record.id
                                                        )
                                                    }
                                                )
                                                if (checked) {
                                                    Icon(
                                                        Icons.Default.DragHandle,
                                                        contentDescription = "اسحب لإعادة ترتيب الذكر داخل المجموعة",
                                                        modifier = Modifier.size(44.dp).dhikrReorderDragHandle(
                                                            dhikrId = record.id,
                                                            listState = matrixListState,
                                                            visibleIds = filteredRecords
                                                                .filter { it.id in matrixMembership[group.key].orEmpty() }
                                                                .map { it.id },
                                                            onDrop = { targetId -> moveMatrixMemberTo(group.key, record.id, targetId) },
                                                            onTargetChanged = { }
                                                        ),
                                                        tint = palette.accent
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            HorizontalDivider(color = palette.muted.copy(alpha = .12f))
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(enabled = !isStorageBusy, onClick = {
                    val emptyNewGroups = additionalMatrixGroups.filter { group ->
                        val hasDirectMembers = matrixMembership[group.key].orEmpty().isNotEmpty()
                        val hasPopulatedChild = group.subgroupId == null && additionalMatrixGroups.any { child ->
                            child.subgroupId != null && child.sectionId == group.sectionId &&
                                matrixMembership[child.key].orEmpty().isNotEmpty()
                        }
                        !hasDirectMembers && !hasPopulatedChild
                    }
                    if (emptyNewGroups.isNotEmpty()) {
                        errorMessage = "لا يمكن حفظ مجموعة جديدة فارغة. أضف ذكرًا إليها أو أنشئ مجموعة فرعية تحتوي على أذكار."
                    } else {
                    launchStorageAction("تعذر حفظ مصفوفة المجموعات.") {
                        // Snapshot Compose state on Main before moving CPU/storage work off-thread.
                        val membershipSnapshot = matrixMembership.mapValues { (_, ids) -> ids.toSet() }
                        val orderSnapshot = matrixOrderByGroup.mapValues { (_, ids) -> ids.toList() }
                        val groupTitleOverridesSnapshot = matrixGroupTitleOverrides.toMap()
                        val groupOrderSnapshot = matrixGroupOrder.toList()
                        val revised = withContext(Dispatchers.IO) {
                                        val pendingCountSnapshots = mutableListOf<Pair<String, Int>>()
                                        fun groupKeyForPlacement(placement: DhikrPlacement): String? = when {
                                            placement.sectionId == null -> "collection:${placement.collection.name.lowercase()}"
                                            placement.subgroupId == null -> "section:${placement.sectionId}"
                                            else -> "subgroup:${placement.sectionId}:${placement.subgroupId}"
                                        }
                                        // A checked destination plus an unchecked source is a move:
                                        // transfer the original placement ID so progress/favorites/notes stay attached.
                                        val removedPlacementsByDhikr = matrixPackage.placements
                                            .filter { placement ->
                                                val key = groupKeyForPlacement(placement)
                                                key != null && key in membershipSnapshot &&
                                                    placement.dhikrId !in membershipSnapshot[key].orEmpty()
                                            }
                                            .groupBy { it.dhikrId }
                                            .mapValues { (_, values) -> values.toMutableList() }
                                            .toMutableMap()
                                        val updatedPlacements = buildList {
                                            matrixGroups.forEach { group ->
                                                val members = membershipSnapshot[group.key].orEmpty()
                                                val existing = matrixPlacementsByScope[group.sectionId to group.subgroupId]
                                                    .orEmpty()
                                                    .filter { it.dhikrId in members && (group.sectionId != null || it.collection == group.collection) }
                                                val existingByDhikrId = existing.associateBy { it.dhikrId }
                                                val requestedOrder = orderSnapshot[group.key].orEmpty()
                                                    .filter { it in members }.distinct()
                                                val missingFromOrder = (members - requestedOrder.toSet()).sortedBy { dhikrId ->
                                                    matrixPlacementById[matrixCountSourceByDhikr[dhikrId]]?.position
                                                        ?: Int.MAX_VALUE
                                                }
                                                val combined = (requestedOrder + missingFromOrder).mapNotNull { dhikrId ->
                                                    existingByDhikrId[dhikrId] ?: run {
                                                        val moved = removedPlacementsByDhikr[dhikrId]?.let { candidates -> if (candidates.isNotEmpty()) candidates.removeAt(0) else null }
                                                        if (moved != null) {
                                                            moved.copy(
                                                                collection = group.collection,
                                                                sectionId = group.sectionId,
                                                                sectionTitleAr = group.sectionId?.let { group.sectionTitle },
                                                                subgroupId = group.subgroupId,
                                                                subgroupTitleAr = group.subgroupTitle
                                                            )
                                                        } else {
                                                            val source = matrixPlacementById[matrixCountSourceByDhikr[dhikrId]]
                                                                ?.takeIf { it.dhikrId == dhikrId }
                                                                ?: matrixPlacementsByDhikr[dhikrId]?.firstOrNull()
                                                            source?.let {
                                                                val newId = "placement-copy-${java.util.UUID.randomUUID()}"
                                                                val copied = it.copy(
                                                                    id = newId,
                                                                    collection = group.collection,
                                                                    sectionId = group.sectionId,
                                                                    sectionTitleAr = group.sectionId?.let { group.sectionTitle },
                                                                    subgroupId = group.subgroupId,
                                                                    subgroupTitleAr = group.subgroupTitle
                                                                )
                                                                val effectiveCount = resolvePlacementEffectiveCount(it)
                                                                if (effectiveCount != null) pendingCountSnapshots += newId to effectiveCount
                                                                copied
                                                            }
                                                        }
                                                    }
                                                }
                                                combined.forEachIndexed { index, placement ->
                                                    val sectionGroup = matrixGroupByScope[placement.sectionId to null]
                                                    val subgroupGroup = placement.subgroupId?.let {
                                                        matrixGroupByScope[placement.sectionId to it]
                                                    }
                                                    add(
                                                        placement.copy(
                                                            position = index + 1,
                                                            sectionTitleAr = sectionGroup?.let {
                                                                groupTitleOverridesSnapshot[it.key] ?: it.sectionTitle
                                                            } ?: placement.sectionTitleAr,
                                                            subgroupTitleAr = subgroupGroup?.let {
                                                                groupTitleOverridesSnapshot[it.key] ?: it.subgroupTitle
                                                            } ?: placement.subgroupTitleAr
                                                        )
                                                    )
                                                }
                                            }
                                            matrixPackage.dhikr.forEach { record ->
                                                val hasMembership = matrixGroups.any { group ->
                                                    record.id in membershipSnapshot[group.key].orEmpty()
                                                }
                                                if (!hasMembership) {
                                                    val fallback = matrixPackage.placements.firstOrNull { it.dhikrId == record.id }
                                                        ?: error("لا يوجد موضع مصدر محفوظ للذكر: ${record.id}")
                                                    add(
                                                        fallback.copy(
                                                            id = fallback.id,
                                                            collection = DhikrCollection.GENERAL,
                                                            position = 1,
                                                            sectionId = null,
                                                            sectionTitleAr = null,
                                                            subgroupId = null,
                                                            subgroupTitleAr = null
                                                        )
                                                    )
                                                }
                                            }
                                        }
                                        try {
                                            pendingCountSnapshots.forEach { (placementId, count) ->
                                                countRulesRepository.initializeCopiedPlacementOverride(placementId, count)
                                            }
                                            repository.reviseStagedPlacements(
                                                matrixPackage.batch.id,
                                                matrixPackage.batch.revision,
                                                updatedPlacements,
                                                groupOrderSnapshot
                                            )
                                        } catch (failure: Exception) {
                                            pendingCountSnapshots.forEach { (placementId, _) ->
                                                runCatching { countRulesRepository.savePlacementOverride(placementId, null) }
                                            }
                                            throw failure
                                        }
                        }
                        staged = revised
                        screenPrefs.edit()
                            .putString("staged_batch_id", revised.batch.id)
                            .putInt("staged_revision", revised.batch.revision)
                            .apply()
                        // Saving the matrix is an explicit user request to apply the new
                        // membership/order to this device. Keep the revision DRAFT; never
                        // imply that its religious text has been reviewed or approved.
                        require(revised.contentVersion == "encyclopedia-v13") {
                            "تطبيق مصفوفة المجموعات على الإصدار النشط متاح لـ V13 فقط."
                        }
                        val applied = withContext(Dispatchers.IO) {
                            repository.activateDraftForPersonalUse(revised.batch.id, revised.batch.revision)
                        }
                        require(applied.batch.id == revised.batch.id &&
                            applied.batch.revision == revised.batch.revision &&
                            applied.placements == revised.placements &&
                            applied.dhikr == revised.dhikr
                        ) { "تم حفظ المراجعة لكن تعذر التحقق من تطبيقها على الإصدار النشط." }
                        current = applied
                        onContentChanged()
                        refreshRevisionHistory()
                        preview = null
                        infoMessage = "تم حفظ التوزيع وتطبيقه على هذا الجهاز فورًا كمسودة. لم تُعتمد النصوص دينيًا؛ النقل يحافظ على معرّف الموضع والتقدم، والنسخ ينشئ موضعًا مستقلًا."
                        errorMessage = null
                        showMembershipMatrix = false
                    }
                    }
                }) { Text("حفظ التوزيع والأعداد" ) }
            },
            dismissButton = { TextButton(onClick = { showMembershipMatrix = false }) { Text("إغلاق") } },
            containerColor = palette.surface
        )
        if (showAddMatrixGroup) {
            AlertDialog(
                onDismissRequest = { showAddMatrixGroup = false },
                title = { Text("إضافة مجموعة إلى الموسوعة", color = palette.text) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = newMatrixGroupTitle,
                            onValueChange = { newMatrixGroupTitle = it.take(80) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            label = { Text("اسم المجموعة أو المجموعة الفرعية") }
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = createMatrixSubgroup,
                                onCheckedChange = { createMatrixSubgroup = it }
                            )
                            Text("إنشاء مجموعة فرعية داخل مجموعة رئيسية", color = palette.text, fontSize = 10.sp)
                        }
                        if (createMatrixSubgroup) {
                            Box {
                                OutlinedButton(onClick = { showMatrixParentMenu = true }) {
                                    Text(
                                        matrixGroups.firstOrNull { it.subgroupId == null && it.sectionId == newMatrixParentSectionId }?.sectionTitle
                                            ?: "اختر المجموعة الرئيسية"
                                    )
                                }
                                DropdownMenu(
                                    expanded = showMatrixParentMenu,
                                    onDismissRequest = { showMatrixParentMenu = false }
                                ) {
                                    matrixGroups.filter { it.subgroupId == null && it.sectionId != null }.forEach { parent ->
                                        DropdownMenuItem(
                                            text = { Text(parent.sectionTitle) },
                                            onClick = {
                                                newMatrixParentSectionId = parent.sectionId
                                                newMatrixGroupCollection = parent.collection
                                                showMatrixParentMenu = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                        if (!createMatrixSubgroup) Box {
                            OutlinedButton(onClick = { showMatrixCollectionMenu = true }) {
                                Text(
                                    when (newMatrixGroupCollection) {
                                        DhikrCollection.MORNING -> "أذكار الصباح"
                                        DhikrCollection.EVENING -> "أذكار المساء"
                                        DhikrCollection.AFTER_PRAYER -> "أذكار الصلاة"
                                        DhikrCollection.GENERAL -> "مجموعة عامة"
                                    }
                                )
                            }
                            DropdownMenu(
                                expanded = showMatrixCollectionMenu,
                                onDismissRequest = { showMatrixCollectionMenu = false }
                            ) {
                                listOf(
                                    DhikrCollection.MORNING,
                                    DhikrCollection.EVENING,
                                    DhikrCollection.AFTER_PRAYER,
                                    DhikrCollection.GENERAL
                                ).forEach { collection ->
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                when (collection) {
                                                    DhikrCollection.MORNING -> "أذكار الصباح"
                                                    DhikrCollection.EVENING -> "أذكار المساء"
                                                    DhikrCollection.AFTER_PRAYER -> "أذكار الصلاة"
                                                    DhikrCollection.GENERAL -> "مجموعة عامة"
                                                }
                                            )
                                        },
                                        onClick = {
                                            newMatrixGroupCollection = collection
                                            showMatrixCollectionMenu = false
                                        }
                                    )
                                }
                            }
                        }
                        Text(
                            "ستظهر المجموعة كعمود جديد. اختر الأذكار التي تريد إضافتها إليها، ولن تُحفظ المجموعة فارغة.",
                            color = palette.muted, fontSize = 10.sp, lineHeight = 15.sp
                        )
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        val title = newMatrixGroupTitle.trim()
                        val parent = matrixGroups.firstOrNull {
                            it.subgroupId == null && it.sectionId == newMatrixParentSectionId && it.sectionId != null
                        }
                        val duplicate = if (createMatrixSubgroup) {
                            parent == null || matrixGroups.any {
                                it.sectionId == parent.sectionId && it.subgroupTitle.equals(title, ignoreCase = true)
                            }
                        } else {
                            matrixGroups.any { it.subgroupId == null && it.sectionTitle.equals(title, ignoreCase = true) }
                        }
                        if (title.isNotEmpty() && !duplicate) {
                            val id = "custom-${if (createMatrixSubgroup) "subgroup" else "section"}-${java.util.UUID.randomUUID()}"
                            val group = if (createMatrixSubgroup) {
                                ContentMatrixGroupOption(
                                    key = "subgroup:${parent!!.sectionId}:$id",
                                    sectionId = parent.sectionId,
                                    sectionTitle = parent.sectionTitle,
                                    subgroupId = id,
                                    subgroupTitle = title,
                                    collection = parent.collection
                                )
                            } else {
                                ContentMatrixGroupOption(
                                    key = "section:$id",
                                    sectionId = id,
                                    sectionTitle = title,
                                    subgroupId = null,
                                    subgroupTitle = null,
                                    collection = newMatrixGroupCollection
                                )
                            }
                            additionalMatrixGroups = additionalMatrixGroups + group
                            matrixGroupOrder = matrixGroupOrder + group.key
                            matrixMembership = matrixMembership + (group.key to emptySet())
                            matrixOrderByGroup = matrixOrderByGroup + (group.key to emptyList())
                            newMatrixGroupTitle = ""
                            createMatrixSubgroup = false
                            newMatrixParentSectionId = null
                            showAddMatrixGroup = false
                        } else {
                            errorMessage = when {
                                title.isEmpty() -> "اكتب اسم المجموعة أولًا."
                                createMatrixSubgroup && parent == null -> "اختر المجموعة الرئيسية أولًا."
                                else -> "اسم المجموعة موجود بالفعل."
                            }
                        }
                    }) { Text("إضافة") }
                },
                dismissButton = {
                    TextButton(onClick = { showAddMatrixGroup = false }) { Text("إلغاء") }
                },
                containerColor = palette.surface
            )
        }

    if (showRenameMatrixGroup && editingMatrixGroup != null) {
        val groupBeingRenamed = editingMatrixGroup!!
        val isSubgroup = groupBeingRenamed.subgroupId != null
        AlertDialog(
            onDismissRequest = {
                showRenameMatrixGroup = false
                editingMatrixGroup = null
            },
            title = { Text(if (isSubgroup) "إعادة تسمية المجموعة الفرعية" else "إعادة تسمية المجموعة الرئيسية") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = editingMatrixGroupTitle,
                        onValueChange = { editingMatrixGroupTitle = it.take(80) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        label = { Text("الاسم الجديد") }
                    )
                    Text(
                        "سيُحفظ الاسم مع توزيع العضويات عند الضغط على «حفظ التوزيع والأعداد» في المصفوفة. لن تتغير معرّفات المجموعات أو الأذكار أو أعدادها أو تقدمها.",
                        color = palette.muted, fontSize = 10.sp, lineHeight = 15.sp
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val title = editingMatrixGroupTitle.trim()
                    val duplicate = matrixGroups.any { other ->
                        other.key != groupBeingRenamed.key && (
                            if (isSubgroup) {
                                other.sectionId == groupBeingRenamed.sectionId &&
                                    other.subgroupId != null &&
                                    (matrixGroupTitleOverrides[other.key] ?: other.subgroupTitle.orEmpty())
                                        .equals(title, ignoreCase = true)
                            } else {
                                other.subgroupId == null &&
                                    (matrixGroupTitleOverrides[other.key] ?: other.sectionTitle)
                                        .equals(title, ignoreCase = true)
                            }
                        )
                    }
                    when {
                        title.isBlank() -> errorMessage = "اكتب اسمًا للمجموعة."
                        duplicate -> errorMessage = "يوجد بالفعل اسم مطابق في المستوى نفسه."
                        else -> {
                            matrixGroupTitleOverrides = matrixGroupTitleOverrides + (groupBeingRenamed.key to title)
                            errorMessage = null
                            showRenameMatrixGroup = false
                            editingMatrixGroup = null
                        }
                    }
                }) { Text("حفظ الاسم") }
            },
            dismissButton = {
                TextButton(onClick = {
                    showRenameMatrixGroup = false
                    editingMatrixGroup = null
                }) { Text("إلغاء") }
            },
            containerColor = palette.surface
        )
    }
    }

    if (showImportDialog) {
        AlertDialog(
            onDismissRequest = { showImportDialog = false },
            title = { Text("استيراد حزمة JSON") },
            text = {
                Column {
                    Text("الصق حزمة التطبيق schemaVersion = 1 أو ملف موسوعة الأذكار الأصلي JSON. سيتم التحقق من البنية وحفظ البيانات كمسودة غير معتمدة.", color = palette.muted, fontSize = 12.sp)
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = packageJson,
                        onValueChange = { packageJson = it },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 180.dp, max = 360.dp),
                        label = { Text("محتوى JSON") },
                        placeholder = { Text("{ ... }") },
                        minLines = 7,
                        maxLines = 14
                    )
                    if (errorMessage != null) {
                        Spacer(Modifier.height(6.dp))
                        Text(errorMessage!!, color = MaterialTheme.colorScheme.error, fontSize = 11.sp)
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !isImportingFile,
                    onClick = {
                        importScope.launch {
                            isImportingFile = true
                            try {
                                stagePackageJson(packageJson)
                            } catch (failure: Exception) {
                                errorMessage = failure.message ?: "الحزمة غير صالحة أو تعذر حفظها."
                            } finally {
                                isImportingFile = false
                            }
                        }
                    }
                ) { Text(if (isImportingFile) "جارٍ التحقق..." else "تحقق واحفظ كمسودة") }
            },
            dismissButton = { TextButton(onClick = { showImportDialog = false }) { Text("إلغاء") } },
            containerColor = palette.surface
        )
    }
}

@Composable
private fun ContentStatusCard(
    title: String,
    packageValue: ContentPackage?,
    emptyText: String,
    palette: Palette
) {
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp))
            .background(palette.surface)
            .border(1.dp, palette.accent.copy(alpha = .24f), RoundedCornerShape(20.dp))
            .padding(16.dp)
    ) {
        Text(title, color = palette.text, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(7.dp))
        if (packageValue == null) {
            Text(emptyText, color = palette.muted, fontSize = 12.sp, lineHeight = 19.sp)
        } else {
            Text("الحزمة: ${packageValue.batch.id}", color = palette.text, fontSize = 13.sp)
            Text("الإصدار: ${packageValue.batch.revision}  •  الحالة: ${packageValue.batch.status}", color = palette.muted, fontSize = 11.sp)
            Text("الأذكار: ${packageValue.dhikr.size}  •  مواضع العرض: ${packageValue.placements.size}", color = palette.muted, fontSize = 11.sp)
        }
    }
}

@Composable
private fun ContentDiffSummary(diff: ContentPackageDiff, palette: Palette) {
    val changes = diff.canonicalChanges + diff.placementChanges
    val added = changes.count { it.kind == ContentChangeKind.ADDED }
    val modified = changes.count { it.kind == ContentChangeKind.MODIFIED }
    val removed = changes.count { it.kind == ContentChangeKind.REMOVED }
    val unchanged = changes.count { it.kind == ContentChangeKind.UNCHANGED }
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
            .background(palette.surface).padding(12.dp)
    ) {
        Text("ملخص الفروقات", color = palette.text, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        Text("جديد: $added  •  معدل: $modified  •  محذوف: $removed  •  دون تغيير: $unchanged", color = palette.muted, fontSize = 11.sp)
        if (diff.groupOrderChanged) {
            Text("تغيّر ترتيب المجموعات؛ راجع ترتيب الأعمدة قبل اعتماد النسخة.", color = palette.accent, fontSize = 10.sp)
        }
        if (diff.removedPlacementIds.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            Text(
                "تنبيه لحماية بياناتك: ${diff.removedPlacementIds.size} موضع ذكر سيُزال من الإصدار الجديد. التقدم والمفضلة والملاحظات والتعديلات المرتبطة بمعرّف الموضع القديم لا تُحذف من الجهاز، لكنها لا تنتقل تلقائيًا إلى معرّف بديل. حافظ على معرّفات المواضع أو راجع هذه التغييرات قبل الاعتماد.",
                color = MaterialTheme.colorScheme.error, fontSize = 11.sp, lineHeight = 17.sp
            )
        }
        Spacer(Modifier.height(8.dp))
        (diff.canonicalChanges.map { "ذكر ${it.recordId}: ${it.kind}" } +
            diff.placementChanges.map { "موضع ${it.recordId}: ${it.kind}" })
            .take(12).forEach { line ->
                Text(line, color = palette.text, fontSize = 10.sp)
            }
        if (changes.size > 12) {
            Text("و${changes.size - 12} تغييرات أخرى…", color = palette.muted, fontSize = 10.sp)
        }
        Text("بصمة المراجعة: ${diff.fingerprint.take(16)}…", color = palette.muted, fontSize = 9.sp)
    }
}



// Matrix group headers use the same shared gesture engine on the horizontal axis.
private fun Modifier.matrixGroupReorderDragHandle(
    groupKey: String,
    groupOrder: List<String>,
    itemCenters: Map<String, Float>,
    onDrop: (String) -> Unit
): Modifier = unifiedAdhkarDragHandle(
    itemId = groupKey,
    handleCenter = itemCenters[groupKey] ?: 0f,
    targetIds = groupOrder,
    resolveTarget = { draggedPosition ->
        groupOrder.asSequence()
            .filter { itemCenters.containsKey(it) }
            .minByOrNull { key -> kotlin.math.abs((itemCenters[key] ?: Float.MAX_VALUE) - draggedPosition) }
    },
    onDrop = onDrop,
    onTargetChanged = {},
    axis = ai.bfb.azkar.ui.reorder.UnifiedAdhkarDragAxis.HORIZONTAL
)

internal fun Modifier.dhikrReorderDragHandle(
    dhikrId: String,
    listState: LazyListState,
    visibleIds: List<String>,
    onDrop: (String) -> Unit,
    onTargetChanged: (String?) -> Unit
): Modifier {
    val sourceCenter = listState.layoutInfo.visibleItemsInfo
        .firstOrNull { it.key == dhikrId }
        ?.let { it.offset + it.size / 2f } ?: 0f
    return unifiedAdhkarDragHandle(
        itemId = dhikrId,
        handleCenter = sourceCenter,
        targetIds = visibleIds,
        resolveTarget = { draggedCenterY ->
            listState.layoutInfo.visibleItemsInfo.asSequence()
                .filter { item -> item.key is String && item.key in visibleIds }
                .minByOrNull { item -> kotlin.math.abs((item.offset + item.size / 2f) - draggedCenterY) }
                ?.key as? String
        },
        onDrop = onDrop,
        onTargetChanged = onTargetChanged,
        onAutoScroll = { draggedCenterY ->
            val layout = listState.layoutInfo
            val edge = 72f
            val direction = when {
                draggedCenterY < layout.viewportStartOffset + edge -> -1
                draggedCenterY > layout.viewportEndOffset - edge -> 1
                else -> 0
            }
            if (direction != 0) listState.scrollBy(direction * 18f)
        }
    )
}
private fun Modifier.drawerFreeReorderDragHandle(
    itemId: String,
    itemOrder: List<String>,
    itemCenters: Map<String, Float>,
    handleCenterKey: String,
    scrollState: androidx.compose.foundation.ScrollState,
    viewportBounds: androidx.compose.runtime.State<Pair<Float, Float>>,
    onTargetChanged: (String?) -> Unit,
    onDrop: (String) -> Unit
): Modifier = unifiedAdhkarDragHandle(
    itemId = itemId,
    handleCenter = itemCenters[handleCenterKey] ?: 0f,
    targetIds = itemOrder,
    resolveTarget = { draggedCenterY ->
        itemOrder.asSequence()
            .filter { itemCenters.containsKey(it) }
            .minByOrNull { kotlin.math.abs((itemCenters[it] ?: Float.MAX_VALUE) - draggedCenterY) }
    },
    onTargetChanged = onTargetChanged,
    onDrop = onDrop,
    onAutoScroll = { draggedCenterY ->
        val (viewportTop, viewportBottom) = viewportBounds.value
        val edgeZone = 56f
        val direction = when {
            draggedCenterY < viewportTop + edgeZone -> -1
            draggedCenterY > viewportBottom - edgeZone -> 1
            else -> 0
        }
        if (direction != 0) scrollState.scrollBy(direction * 8f)
    }
)

private fun Modifier.matteGoldPrimaryButton(palette: Palette, enabled: Boolean = true): Modifier =
    matteGoldReliefButton(palette, enabled = enabled)

private fun Palette.matteGoldBorderStroke(widthDp: Float = 0.9f, fallbackAlpha: Float = 0.28f): BorderStroke {
    val darkGold = background.red + background.green + background.blue < 1.5f && accent.isMatteGoldAccent()
    val edge = accent.copy(alpha = fallbackAlpha)
    return BorderStroke(
        widthDp.dp,
        if (darkGold) matteGold3D(accent, true).brush() else Brush.linearGradient(listOf(edge, edge))
    )
}

@Composable
private fun matteGoldPrimaryButtonColors(palette: Palette) =
    ButtonDefaults.buttonColors(
        containerColor = if (
            palette.background.red + palette.background.green + palette.background.blue < 1.5f &&
            palette.accent.isMatteGoldAccent()
        ) Color.Transparent else palette.accent,
        contentColor = palette.onAccent
    )

@Composable
private fun CurtainActionCard(
    title: String,
    icon: ImageVector,
    accent: Color,
    textColor: Color,
    muted: Color,
    surface: Color,
    selected: Boolean = false,
    enabled: Boolean = true,
    showIcon: Boolean = true,
    showLabel: Boolean = true,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(19.dp)
    val darkSurface = surface.red + surface.green + surface.blue < 1.5f
    val goldAccent = accent.isMatteGoldAccent() && darkSurface
    val cardBase = if (selected) androidx.compose.ui.graphics.lerp(surface, accent, 0.13f) else surface.copy(alpha = .98f)
    val cardBrush = if (goldAccent) {
        matteGold3D(accent, darkSurface).surfaceBrush(cardBase, if (selected) 0.19f else 0.065f)
    } else Brush.linearGradient(listOf(cardBase, cardBase))
    val cardBorder = if (goldAccent) matteGold3D(accent, darkSurface).brush()
        else Brush.linearGradient(
            listOf(
                if (selected) accent.copy(alpha = .62f) else muted.copy(alpha = .20f),
                if (selected) accent.copy(alpha = .62f) else muted.copy(alpha = .20f)
            )
        )
    Row(
        Modifier.fillMaxWidth().heightIn(min = 62.dp).padding(vertical = 3.dp)
            .clip(shape)
            .background(cardBrush)
            .border(
                BorderStroke(if (selected) 1.4.dp else 0.8.dp, cardBorder),
                shape
            )
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 13.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(11.dp)
    ) {
        if (showIcon) {
            Box(
                Modifier.size(39.dp).clip(RoundedCornerShape(13.dp))
                    .background(
                        if (goldAccent && enabled) matteGold3D(accent, darkSurface).surfaceBrush(surface, 0.16f)
                        else Brush.linearGradient(
                            listOf(
                                accent.copy(alpha = if (enabled) .16f else .06f),
                                accent.copy(alpha = if (enabled) .16f else .06f)
                            )
                        )
                    )
                    .border(
                        BorderStroke(
                            0.7.dp,
                            if (goldAccent && enabled) matteGold3D(accent, darkSurface).brush()
                            else Brush.linearGradient(listOf(
                                accent.copy(alpha = if (enabled) .28f else .08f),
                                accent.copy(alpha = if (enabled) .28f else .08f)
                            ))
                        ),
                        RoundedCornerShape(13.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = if (enabled) accent else muted.copy(alpha = .5f), modifier = Modifier.size(21.dp))
            }
        }
        if (showLabel) {
            Text(
                title, color = if (enabled) textColor else muted, fontSize = 13.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                maxLines = 2, modifier = Modifier.weight(1f)
            )
            Icon(Icons.Default.ChevronLeft, contentDescription = null,
                tint = if (enabled) accent.copy(alpha = .72f) else muted.copy(alpha = .35f),
                modifier = Modifier.size(18.dp))
        }
    }
}

private fun dhikrOrderScopeId(collectionId: String, subgroupId: String?): String =
    subgroupId?.let { "${collectionId}::subgroup::${it}" } ?: collectionId

private fun adhkarCategoryIcon(id: String): ImageVector = when (id) {
    "morning" -> Icons.Default.WbSunny
    "evening" -> Icons.Default.Nightlight
    "after_prayer" -> Icons.Default.Mosque
    "sleep" -> Icons.Default.Bedtime
    "occasions" -> Icons.Default.Event
    "ruqyah" -> Icons.Default.Shield
    "daily_awrad" -> Icons.Default.AutoAwesome
    "hijab_verses" -> Icons.Default.Book
    "favorites" -> Icons.Default.Favorite
    else -> Icons.Default.LibraryBooks
}

private fun collectionLabel(id: String): String = when (id) {
    "morning" -> "أذكار الصباح"
    "evening" -> "أذكار المساء"
    "after_prayer" -> "أذكار الصلاة"
    "sleep" -> "أذكار النوم"
    "occasions" -> "أذكار الأحوال والمناسبات"
    "ruqyah" -> "رقية العين والحسد والسحر"
    "daily_awrad" -> "الأوراد اليومية"
    "hijab_verses" -> "أذكار وآيات الحجب"
    "general" -> "أذكار عامة"
    "favorites" -> "المفضلة"
    else -> "أذكار"
}

@Composable
private fun TrashDialog(
    palette: Palette,
    entries: List<TrashEntry>,
    adhkar: List<Dhikr>,
    onRestore: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val byId = adhkar.associateBy { it.id }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("سلة المحذوفات • 30 يومًا", color = palette.text) },
        text = {
            Column(Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState())) {
                if (entries.isEmpty()) {
                    Text("لا توجد أذكار في سلة المحذوفات.", color = palette.muted)
                } else {
                    entries.forEach { entry ->
                        val item = byId[entry.dhikrId]
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(item?.title ?: entry.dhikrId, color = palette.text, fontWeight = FontWeight.SemiBold)
                                Text(
                                    "الحذف: " + java.time.Instant.ofEpochMilli(entry.deletedAtEpochMillis)
                                        .atZone(ZoneId.systemDefault()).toLocalDate().toString(),
                                    color = palette.muted, fontSize = 10.sp
                                )
                            }
                            TextButton(onClick = { onRestore(entry.dhikrId) }, enabled = item != null) { Text("استعادة") }
                        }
                        HorizontalDivider(color = palette.accent.copy(alpha = .15f))
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text("بعد 30 يومًا تُزال إمكانية الاستعادة، ويظل الذكر مخفيًا عن القوائم.", color = palette.muted, fontSize = 10.sp)
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("إغلاق") } },
        containerColor = palette.surface
    )
}

@Composable
private fun ContentIntegrityCard(
    title: String,
    report: ContentIntegrityReport,
    palette: Palette
) {
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp))
            .background(palette.surface)
            .border(palette.matteGoldBorderStroke(0.9f, .22f), RoundedCornerShape(18.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(title, color = palette.text, fontWeight = FontWeight.Bold)
        Text(
            "هذه مؤشرات تقنية لا تثبت صحة النص أو صحة نسبته دينيًا.",
            color = palette.muted, fontSize = 10.sp
        )
        Text("حالة الحزمة: ${when (report.packageStatus) {
            BatchStatus.DRAFT -> "مسودة"
            BatchStatus.REVIEW -> "قيد المراجعة"
            BatchStatus.APPROVED -> "معتمدة إداريًا"
            BatchStatus.SUPERSEDED -> "مستبدلة"
        }}", color = palette.accent, fontSize = 11.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            IntegrityMetric("السجلات", report.totalRecords.toString(), palette)
            IntegrityMetric("غير موثقة", report.unverifiedRecords.toString(), palette)
            IntegrityMetric("مراجع ناقصة", report.missingReferences.toString(), palette)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            IntegrityMetric("فضائل ناقصة", report.missingVirtues.toString(), palette)
            IntegrityMetric("نصوص مكررة", report.duplicateBodyGroups.toString(), palette)
            IntegrityMetric("روابط مفقودة", report.unlinkedPlacements.toString(), palette)
        }
        Text("قد يتكرر الذكر في أكثر من قسم لسياق مختلف؛ لا يُحذف التكرار تلقائيًا.", color = palette.muted, fontSize = 10.sp, lineHeight = 15.sp)
    }
}

@Composable
private fun IntegrityMetric(label: String, value: String, palette: Palette) {
    Column(
        Modifier.width(88.dp).clip(RoundedCornerShape(10.dp))
            .background(palette.surface).padding(8.dp)
    ) {
        Text(value, color = palette.text, fontWeight = FontWeight.Bold, fontSize = 15.sp)
        Text(label, color = palette.muted, fontSize = 9.sp)
    }
}

private fun importHomeBackgroundImage(context: Context, source: Uri): String? {
    val directory = File(context.filesDir, "home-backgrounds")
    if (!directory.exists() && !directory.mkdirs()) return null
    val destination = File(directory, UUID.randomUUID().toString() + ".image")
    return try {
        val input = context.contentResolver.openInputStream(source) ?: throw IllegalStateException("تعذر فتح الصورة")
        input.use { sourceStream ->
            FileOutputStream(destination).use { output ->
                val buffer = ByteArray(32 * 1024)
                var total = 0L
                while (true) {
                    val count = sourceStream.read(buffer)
                    if (count < 0) break
                    total += count
                    require(total <= 20L * 1024L * 1024L) { "حجم الصورة أكبر من 20 ميجابايت" }
                    output.write(buffer, 0, count)
                }
            }
        }
        "azkar-home://" + destination.name
    } catch (_: Exception) {
        destination.delete()
        null
    }
}

private fun deleteHomeBackgroundImage(context: Context, reference: String) {
    if (reference.startsWith("azkar-home://")) {
        val name = reference.removePrefix("azkar-home://")
        if (name.matches(Regex("^[A-Za-z0-9-]+\\.image$"))) {
            File(File(context.filesDir, "home-backgrounds"), name).delete()
        }
    } else if (reference.startsWith("content://")) {
        runCatching { context.contentResolver.releasePersistableUriPermission(Uri.parse(reference), Intent.FLAG_GRANT_READ_URI_PERMISSION) }
    }
}

private fun loadHomeBackgroundImage(context: Context, rawUri: String, maxDimension: Int = 1800): androidx.compose.ui.graphics.ImageBitmap? = runCatching {
    val appOwnedFile = rawUri.takeIf { it.startsWith("azkar-home://") }?.removePrefix("azkar-home://")
        ?.let { name -> File(File(context.filesDir, "home-backgrounds"), name).takeIf { it.isFile && it.parentFile == File(context.filesDir, "home-backgrounds") } }
    val uri = rawUri.takeIf { it.startsWith("content://") }?.let(Uri::parse)
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    if (appOwnedFile != null) BitmapFactory.decodeFile(appOwnedFile.absolutePath, bounds)
    else if (uri != null) context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return@runCatching null
    var sample = 1
    while (bounds.outWidth / sample > maxDimension || bounds.outHeight / sample > maxDimension) sample *= 2
    val options = BitmapFactory.Options().apply { inSampleSize = sample.coerceAtLeast(1) }
    if (appOwnedFile != null) BitmapFactory.decodeFile(appOwnedFile.absolutePath, options)?.asImageBitmap()
    else uri?.let { context.contentResolver.openInputStream(it)?.use { stream -> BitmapFactory.decodeStream(stream, null, options)?.asImageBitmap() } }
}.getOrNull()

@Composable
private fun HomeImageLibraryItem(
    uri: String,
    label: String,
    selected: Boolean,
    onSelect: () -> Unit,
    onRemove: () -> Unit
) {
    val context = LocalContext.current
    var image by remember(uri) { mutableStateOf<androidx.compose.ui.graphics.ImageBitmap?>(null) }
    LaunchedEffect(uri) {
        image = withContext(Dispatchers.IO) { loadHomeBackgroundImage(context.applicationContext, uri, maxDimension = 240) }
    }
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Surface(
            onClick = onSelect,
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surface,
            border = androidx.compose.foundation.BorderStroke(if (selected) 2.dp else 1.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.size(76.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                if (image != null) Image(bitmap = image!!, contentDescription = label, modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(10.dp)), contentScale = ContentScale.Crop)
                else Icon(Icons.Default.BrokenImage, contentDescription = "تعذر تحميل $label", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                if (selected) Icon(Icons.Default.CheckCircle, contentDescription = "الصورة المختارة", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.align(Alignment.TopEnd).padding(3.dp).size(18.dp))
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(label, fontSize = 9.sp)
            IconButton(onClick = onRemove, modifier = Modifier.size(30.dp)) {
                Icon(Icons.Default.DeleteOutline, contentDescription = "حذف $label", modifier = Modifier.size(15.dp))
            }
        }
    }
}

@Composable
private fun HomeDashboardScreen(
    homeBackgroundImageUri: String,
    timeFormatPreference: TimeFormatPreference,
    homeBackgroundFit: HomeBackgroundFit,
    homeBackgroundPositionX: Float,
    homeBackgroundPositionY: Float,
    homeOverlayHex: String,
    homeOverlayOpacity: Float,
    homeThemeMode: HomeThemeMode,
    homeTextHex: String,
    homeMutedHex: String,
    homeFontWeight: Int,
    homeLineHeightMultiplier: Float,
    homeLetterSpacingEm: Float,
    homeCardOverrides: Map<String, HomeCardOverride>,
    background: Color,
    surface: Color,
    accent: Color,
    secondary: Color,
    tertiary: Color,
    text: Color,
    muted: Color,
    glassIconScale: Float,
    homeCardCornerRadius: Float,
    homeCardPadding: Float,
    homeSectionSpacing: Float,
    homeDensity: HomeDensity,
    homeCardStyle: HomeCardStyle,
    homeCardOpacity: Float,
    homeIconFamily: HomeIconFamily,
    isDarkAppearance: Boolean,
    iconStyle: IconStyleOption = IconStyleOption.SUBTLE_3D,
    counterEvents: List<CounterActivityEvent>,
    operationalDayMode: OperationalDayMode,
    allTimeAdhkarTotal: Long,
    todayAdhkarTotal: Int,
    operationalDayHistory: Map<String, Int>,
    counterProgress: Map<String, Int>,
    counterTargets: Map<String, Int>,
    allAdhkar: List<Dhikr>,
    morningProgress: Float,
    eveningProgress: Float,
    onOpenMorning: () -> Unit,
    onOpenEvening: () -> Unit,
    onOpenAfterPrayer: () -> Unit,
    onOpenFavorites: () -> Unit,
    onOpenQuran: () -> Unit,
    onOpenPrayer: () -> Unit,
    onOpenWidgets: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenDailyPlan: () -> Unit
) {
    val compactFactor = when (homeDensity) { HomeDensity.COMPACT -> 0.88f; HomeDensity.COMFORTABLE -> 1f; HomeDensity.SPACIOUS -> 1.12f }
    val effectiveCardPadding = (homeCardPadding * compactFactor).coerceIn(7f, 26f)
    val effectiveSectionSpacing = (homeSectionSpacing * compactFactor).coerceIn(5f, 27f)
    fun cardOverride(key: String) = homeCardOverrides[key] ?: HomeCardOverride()
    fun cardStyleFor(key: String) = cardOverride(key).style ?: homeCardStyle
    fun cardRadiusFor(key: String) = cardOverride(key).cornerRadius ?: homeCardCornerRadius
    fun cardPaddingFor(key: String) = cardOverride(key).paddingDp ?: effectiveCardPadding
    fun cardSpacingFor(key: String) = cardOverride(key).sectionSpacingDp ?: effectiveSectionSpacing
    fun cardFontScaleFor(key: String) = cardOverride(key).fontScale ?: 1f
    fun cardIconScaleFor(key: String) = cardOverride(key).iconScale ?: 1f
    fun cardSurfaceFor(key: String): Color {
        val override = cardOverride(key)
        val base = surface
        val opacity = override.opacity ?: homeCardOverrides[key]?.opacity ?: when (cardStyleFor(key)) {
            HomeCardStyle.GLASS -> homeCardOpacity
            HomeCardStyle.OUTLINED -> .18f
            HomeCardStyle.SOLID, HomeCardStyle.ELEVATED -> 1f
        }
        return base.copy(alpha = opacity)
    }
    val context = LocalContext.current
    var homeBackgroundImage by remember(homeBackgroundImageUri) { mutableStateOf<androidx.compose.ui.graphics.ImageBitmap?>(null) }
    LaunchedEffect(homeBackgroundImageUri) {
        homeBackgroundImage = if (homeBackgroundImageUri.isBlank()) null else withContext(Dispatchers.IO) {
            loadHomeBackgroundImage(context.applicationContext, homeBackgroundImageUri)
        }
    }
    val imageOverlayColor = Color(0xFF080909)
    val imageContentScale = when (homeBackgroundFit) {
        HomeBackgroundFit.CROP -> ContentScale.Crop
        HomeBackgroundFit.FIT -> ContentScale.Fit
        HomeBackgroundFit.FILL_BOUNDS -> ContentScale.FillBounds
    }
    val effectiveHomeSurface = Color(
        red = background.red * (1f - surface.alpha) + surface.red * surface.alpha,
        green = background.green * (1f - surface.alpha) + surface.green * surface.alpha,
        blue = background.blue * (1f - surface.alpha) + surface.blue * surface.alpha
    )
    val imageProtectedSurface = imageOverlayColor.copy(alpha = homeOverlayOpacity.coerceIn(0f, 1f))
    val textSurfaces = if (homeBackgroundImage != null) listOf(imageProtectedSurface) else listOf(background, effectiveHomeSurface)
    val readableHomeText = ensureContrast(text, textSurfaces)
    val readableHomeMuted = ensureContrast(muted, textSurfaces)
    val readableHomeAccent = ensureContrast(accent, textSurfaces, minimum = 3.0)
    val homeLineAlpha = when (homeCardStyle) {
        HomeCardStyle.OUTLINED -> 0.62f
        HomeCardStyle.ELEVATED -> 0.34f
        HomeCardStyle.SOLID, HomeCardStyle.GLASS -> 0.20f
    }
    val tokens = AzkarVisualTokens.Colors(
        background = if (homeBackgroundImage != null) imageProtectedSurface else background,
        surface = surface,
        surface2 = surface,
        line = readableHomeAccent.copy(alpha = homeLineAlpha),
        text = readableHomeText,
        muted = readableHomeMuted,
        primary = readableHomeAccent,
        secondary = ensureContrast(secondary, textSurfaces, minimum = 3.0),
        gold = readableHomeAccent
    )
    fun cardTextFor(key: String): Color {
        val card = cardSurfaceFor(key)
        val opacity = card.alpha
        val base = if (homeBackgroundImage != null) imageProtectedSurface else background
        val composite = Color(
            red = card.red * opacity + base.red * (1f - opacity),
            green = card.green * opacity + base.green * (1f - opacity),
            blue = card.blue * opacity + base.blue * (1f - opacity)
        )
        return ensureContrast(readableHomeText, listOf(composite))
    }
    fun cardMutedFor(key: String): Color {
        val card = cardSurfaceFor(key)
        val opacity = card.alpha
        val base = if (homeBackgroundImage != null) imageProtectedSurface else background
        val composite = Color(
            red = card.red * opacity + base.red * (1f - opacity),
            green = card.green * opacity + base.green * (1f - opacity),
            blue = card.blue * opacity + base.blue * (1f - opacity)
        )
        return ensureContrast(readableHomeMuted, listOf(composite))
    }
    fun cardAccentFor(key: String): Color {
        val card = cardSurfaceFor(key)
        val opacity = card.alpha
        val base = if (homeBackgroundImage != null) imageProtectedSurface else background
        val composite = Color(
            red = card.red * opacity + base.red * (1f - opacity),
            green = card.green * opacity + base.green * (1f - opacity),
            blue = card.blue * opacity + base.blue * (1f - opacity)
        )
        return ensureContrast(readableHomeAccent, listOf(composite), minimum = 3.0)
    }

    val prayerRepository = remember(context) { SharedPreferencesPrayerDashboardRepository(context.applicationContext) }
    val prayerSettings = remember(prayerRepository) { runCatching { prayerRepository.load() }.getOrNull() }
    var weatherSnapshot by remember(prayerSettings?.latitude, prayerSettings?.longitude) {
        mutableStateOf<MetNoWeatherSnapshot?>(null)
    }
    var weatherLoading by remember(prayerSettings?.latitude, prayerSettings?.longitude) {
        mutableStateOf(false)
    }
    LaunchedEffect(prayerSettings?.latitude, prayerSettings?.longitude, prayerSettings?.locationLabel) {
        val latitude = prayerSettings?.latitude
        val longitude = prayerSettings?.longitude
        if (latitude == null || longitude == null) {
            weatherSnapshot = null
            weatherLoading = false
        } else {
            weatherLoading = true
            try {
                weatherSnapshot = withContext(Dispatchers.IO) {
                    MetNoWeatherRepository.load(context.applicationContext, latitude, longitude)
                }
                withContext(Dispatchers.IO) {
                    MetNoWeatherRepository.refreshIfStale(
                        context.applicationContext,
                        latitude,
                        longitude,
                        prayerSettings?.locationLabel.orEmpty()
                    )
                }
                weatherSnapshot = withContext(Dispatchers.IO) {
                    MetNoWeatherRepository.load(context.applicationContext, latitude, longitude)
                }
            } finally {
                weatherLoading = false
            }
        }
    }
    var clock by remember { mutableLongStateOf(System.currentTimeMillis()) }
    fun operationalDateAt(instant: Instant): LocalDate? = runCatching {
        val zone = prayerSettings?.let { ZoneId.of(it.timeZoneId) } ?: ZoneId.systemDefault()
        if (operationalDayMode == OperationalDayMode.MIDNIGHT_TO_MIDNIGHT) {
            instant.atZone(zone).toLocalDate()
        } else {
            val config = requireNotNull(prayerSettings) { "Prayer times must be configured for Fajr/Maghrib day boundaries." }
            resolveDailyPlanOperationalDate(instant, operationalDayMode, zone) { date -> prayerTimesFor(config, date) }
        }
    }.getOrNull()
    val operationalDateResult = remember(operationalDayMode, prayerSettings, clock / 60_000L) {
        operationalDateAt(Instant.ofEpochMilli(clock))
    }
    val operationalDateError = if (operationalDateResult == null) {
        "تعذر تحديد اليوم التشغيلي. اضبط مواقيت الصلاة والمنطقة الزمنية من إعدادات الصلاة."
    } else null
    // This fallback keeps composition type-stable only; date-scoped data is withheld on error.
    val operationalDate = operationalDateResult ?: LocalDate.now()
    val totalsByOperationalDate = remember(operationalDayHistory, operationalDateError) {
        if (operationalDateError != null) emptyMap()
        else operationalDayHistory.mapNotNull { (dateText, total) ->
            runCatching { LocalDate.parse(dateText) }.getOrNull()?.let { it to total }
        }.toMap()
    }
    val weeklyActivity = remember(totalsByOperationalDate, operationalDate, operationalDateError) {
        if (operationalDateError != null) List(7) { 0 }
        else (6 downTo 0).map { offset -> totalsByOperationalDate[operationalDate.minusDays(offset.toLong())] ?: 0 }
    }
    val activeOperationalDates = remember(totalsByOperationalDate) {
        totalsByOperationalDate.filterValues { it > 0 }.keys.filterNotNull().toSet()
    }
    val streakDays = remember(activeOperationalDates, operationalDate, operationalDateError) {
        if (operationalDateError != null) 0 else {
            var day = if (operationalDate in activeOperationalDates) operationalDate else operationalDate.minusDays(1)
            var streak = 0
            while (day in activeOperationalDates && streak < 365) { streak++; day = day.minusDays(1) }
            streak
        }
    }
    val todayPlanSource = remember(context, operationalDate, operationalDateError, clock / 60_000L) {
        if (operationalDateError != null) null else runCatching {
            val closureStore = ai.bfb.azkar.data.dailyplan.DailyPlanClosureStore(context.applicationContext)
            ai.bfb.azkar.data.dailyplan.DailyPlanDashboardSourceResolver(
                ai.bfb.azkar.data.dailyplan.DailyPlanProjectionCoordinator(
                    ruleStore = ai.bfb.azkar.data.dailyplan.DailyPlanRuleStore(context.applicationContext),
                    closureStore = closureStore,
                    verifiedMigrationReader = ai.bfb.azkar.data.dailyplan.DailyPlanVerifiedMigrationReader(context.applicationContext)
                )
            ).resolve(operationalDate)
        }.getOrNull()
    }
    val todayPlanItems = (todayPlanSource as? ai.bfb.azkar.data.dailyplan.DailyPlanDashboardSource.OpenV2)
        ?.projection?.items.orEmpty()
    val todayPlanClosed = todayPlanSource is ai.bfb.azkar.data.dailyplan.DailyPlanDashboardSource.Closed ||
        todayPlanSource is ai.bfb.azkar.data.dailyplan.DailyPlanDashboardSource.ClosedV2
    val todayPlanUnavailable = operationalDateError != null || todayPlanSource == null ||
        todayPlanSource is ai.bfb.azkar.data.dailyplan.DailyPlanDashboardSource.LegacyFallback
    val todayPlanEmptyLabel = when {
        operationalDateError != null -> operationalDateError
        todayPlanClosed -> "هذا اليوم محفوظ في سجل الإنجاز."
        todayPlanUnavailable -> "تعذر تحميل بيانات هذا اليوم في مساحة الخطة الحالية."
        else -> "لا توجد مهام بعد."
    }
    val dailyPlanDhikrProgress = remember(context, operationalDate, operationalDateError, clock / 60_000L) {
        if (operationalDateError != null) emptyMap()
        else runCatching { DailyPlanDhikrProgressStore(context).load(operationalDate).counts }.getOrDefault(emptyMap())
    }
    val todayPlanCompletionById = remember(context, operationalDate, clock / 60_000L, todayPlanItems, dailyPlanDhikrProgress) {
        val closureStore = ai.bfb.azkar.data.dailyplan.DailyPlanClosureStore(context.applicationContext)
        val dateProgressStore = ai.bfb.azkar.data.dailyplan.DailyPlanDateProgressStore(context.applicationContext, closureStore = closureStore)
        val dhikrProgressStore = DailyPlanDhikrProgressStore(context.applicationContext, closureStore = closureStore)
        todayPlanItems.associate { projected ->
            projected.projectionId to DailyPlanAlarmScheduler.isV2ReminderItemCompleted(
                operationalDate, projected, dateProgressStore, dhikrProgressStore
            )
        }
    }
    val planCompleted = todayPlanCompletionById.values.count { it }
    val planPercent = if (todayPlanItems.isEmpty()) 0 else
        (planCompleted * 100 / todayPlanItems.size).coerceIn(0, 100)
    LaunchedEffect(Unit) {
        while (true) {
            clock = System.currentTimeMillis()
            delay(1_000)
        }
    }
    val now = remember(prayerSettings, clock) {
        prayerSettings?.let { runCatching { Instant.ofEpochMilli(clock).atZone(ZoneId.of(it.timeZoneId)) }.getOrNull() }
    }
    val nextPrayer = remember(prayerSettings, now) {
        runCatching {
            val settings = requireNotNull(prayerSettings)
            val current = requireNotNull(now)
            val today = prayerTimesFor(settings, current.toLocalDate())
            val tomorrow = prayerTimesFor(settings, current.toLocalDate().plusDays(1))
            PrayerCountdownCalculator.nextPrayer(current, today, tomorrow)
        }.getOrNull()
    }
    val formatter = remember(timeFormatPreference, context) { clockFormatter(timeFormatPreference, context) }
    val date = now?.toLocalDate() ?: LocalDate.now()
    // Read the saved page on each dashboard recomposition so returning from the reader refreshes the resume card.
    val lastReadPage = context.getSharedPreferences("azkar_quran_reader", Context.MODE_PRIVATE)
        .getInt("last_read_page", 1).coerceIn(1, 604)
    val remainingSeconds = nextPrayer?.remaining?.seconds?.coerceAtLeast(0) ?: 0
    val remainingHours = remainingSeconds / 3600
    val remainingMinutes = (remainingSeconds % 3600) / 60
    val prayerPreview = remember(prayerSettings, now?.toLocalDate(), nextPrayer, formatter) {
        val settings = prayerSettings
        val anchorDate = nextPrayer?.at?.toLocalDate() ?: now?.toLocalDate()
        if (settings == null || anchorDate == null) emptyList()
        else runCatching {
            val schedule = prayerTimesFor(settings, anchorDate)
            listOf(PrayerName.FAJR, PrayerName.DHUHR, PrayerName.ASR, PrayerName.MAGHRIB, PrayerName.ISHA)
                .map { name -> name to schedule.prayerTime(name) }
                .filter { (_, time) -> anchorDate != now?.toLocalDate() || now == null || time > now.toLocalTime() }
                .take(3)
                .map { (name, time) -> name.arabicLabel to time.format(formatter) }
        }.getOrDefault(emptyList())
    }

    Box(Modifier.fillMaxSize().background(background)) {
        homeBackgroundImage?.let { image ->
            Image(bitmap = image, contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = imageContentScale, alignment = androidx.compose.ui.BiasAlignment(homeBackgroundPositionX * 2f - 1f, homeBackgroundPositionY * 2f - 1f))
            Box(Modifier.fillMaxSize().background(imageOverlayColor.copy(alpha = homeOverlayOpacity.coerceIn(0f, 1f))))
        }
        CompositionLocalProvider(LocalTextStyle provides LocalTextStyle.current.copy(
            fontWeight = FontWeight(homeFontWeight),
            lineHeight = (16f * homeLineHeightMultiplier).sp,
            letterSpacing = homeLetterSpacingEm.em
        )) {
        Column(
        Modifier.fillMaxSize()
            .then(if (homeBackgroundImage != null) Modifier.background(Color.Transparent) else Modifier.background(background))
            .verticalScroll(rememberScrollState())
            .testTag("home.dashboard.root")
            .padding(horizontal = AzkarVisualTokens.SCREEN_HORIZONTAL_PADDING_DP.dp, vertical = 16.dp)
            .padding(bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(effectiveSectionSpacing.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            Modifier.fillMaxWidth().widthIn(max = AzkarVisualTokens.CONTENT_MAX_WIDTH_DP.dp),
            verticalArrangement = Arrangement.spacedBy(AzkarVisualTokens.SECTION_GAP_DP.dp)
        ) {
            // Header
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("أذكار", color = tokens.text, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
                    Text("رفيقك اليومي للذكر والقرآن", color = tokens.muted, fontSize = 12.sp)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        onClick = onOpenNotifications,
                        modifier = Modifier.size(44.dp),
                        shape = CircleShape,
                        color = tokens.surface,
                        border = androidx.compose.foundation.BorderStroke(1.dp, tokens.line)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Outlined.Notifications, contentDescription = "الصلاة والتنبيهات", tint = tokens.primary, modifier = Modifier.size(21.dp))
                        }
                    }
                    Surface(
                        onClick = onOpenSettings,
                        modifier = Modifier.size(44.dp),
                        shape = CircleShape,
                        color = tokens.surface,
                        border = androidx.compose.foundation.BorderStroke(1.dp, tokens.line)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Outlined.Settings, contentDescription = "الإعدادات", tint = tokens.primary, modifier = Modifier.size(21.dp))
                        }
                    }
                }
            }

            // Full Hijri and Gregorian date in its own quiet pill.
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = tokens.surface,
                border = androidx.compose.foundation.BorderStroke(1.dp, tokens.line),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Outlined.CalendarMonth, contentDescription = null, tint = tokens.primary, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        ArabicDashboardDate.weekday(date) + " • " + ArabicDashboardDate.gregorian(date) + " • " + ArabicDashboardDate.hijriUmmAlQura(date) + " هـ",
                        color = tokens.text,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // Wide prayer hero.
            val prayerHeroStart = secondary
            val prayerHeroEnd = tertiary
            val prayerHeroText = ensureContrast(Color.White, listOf(prayerHeroStart, prayerHeroEnd))
            val prayerHeroGold = ensureContrast(tokens.gold, listOf(prayerHeroStart, prayerHeroEnd), minimum = 3.0)
            Surface(
                onClick = onOpenPrayer,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = Color.Transparent
            ) {
                Box(
                    Modifier.fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(Brush.linearGradient(listOf(prayerHeroStart, prayerHeroEnd)))
                ) {
                    Canvas(Modifier.matchParentSize()) {
                        val step = 42.dp.toPx()
                        val half = step / 3f
                        var y = step / 2f
                        while (y < size.height + step) {
                            var x = step / 2f
                            while (x < size.width + step) {
                                val diamond = Path().apply {
                                    moveTo(x, y - half)
                                    lineTo(x + half, y)
                                    lineTo(x, y + half)
                                    lineTo(x - half, y)
                                    close()
                                }
                                drawPath(diamond, prayerHeroText.copy(alpha = .055f), style = Stroke(width = 1.dp.toPx()))
                                x += step
                            }
                            y += step
                        }
                    }
                    Column(
                        Modifier.fillMaxWidth().padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("الصلاة القادمة", color = prayerHeroText.copy(alpha = .82f), fontSize = 12.sp)
                                Text(nextPrayer?.name?.arabicLabel ?: "مواقيت الصلاة", color = prayerHeroText, fontSize = 27.sp, fontWeight = FontWeight.ExtraBold)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Outlined.LocationOn, contentDescription = null, tint = prayerHeroGold, modifier = Modifier.size(15.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(prayerSettings?.locationLabel ?: "اضبط موقعك", color = prayerHeroText.copy(alpha = .88f), fontSize = 11.sp)
                                }
                            }
                            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Text(nextPrayer?.at?.format(formatter) ?: "—:—", color = prayerHeroText, fontSize = 29.sp, fontWeight = FontWeight.Bold)
                                Text(
                                    if (nextPrayer == null) "اضغط لإعداد مواقيت الصلاة" else "متبقي ${remainingHours} س و ${remainingMinutes} د",
                                    color = prayerHeroText.copy(alpha = .9f),
                                    fontSize = 11.sp
                                )
                            }
                        }
                        LinearProgressIndicator(
                            progress = { if (nextPrayer == null) 0f else (1f - remainingSeconds / 43_200f).coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
                            color = prayerHeroGold,
                            trackColor = prayerHeroText.copy(alpha = .2f)
                        )
                        if (prayerPreview.isNotEmpty()) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                                prayerPreview.forEach { (label, time) ->
                                    Surface(
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(11.dp),
                                        color = prayerHeroText.copy(alpha = .10f)
                                    ) {
                                        Column(Modifier.padding(horizontal = 7.dp, vertical = 6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(label, color = prayerHeroText.copy(alpha = .9f), fontSize = 9.sp)
                                            Text(time, color = prayerHeroText, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Shared MET Norway source: the app and native widgets read the same cached forecast.
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = tokens.surface,
                border = androidx.compose.foundation.BorderStroke(1.dp, tokens.line),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    Modifier.fillMaxWidth().padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("الطقس", color = tokens.text, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            Text(
                                weatherSnapshot?.locationLabel ?: prayerSettings?.locationLabel ?: "موقع غير محدد",
                                color = tokens.muted,
                                fontSize = 10.sp
                            )
                        }
                        Text(
                            weatherSnapshot?.let { "تحديث ${MetNoWeatherRepository.updatedLabel(it.fetchedAtEpochMillis)}" }
                                ?: if (weatherLoading) "جار التحديث" else "MET Norway",
                            color = tokens.muted,
                            fontSize = 9.sp
                        )
                    }
                    val currentWeather = weatherSnapshot?.current
                    if (currentWeather != null) {
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("🌤️", fontSize = 30.sp)
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    MetNoWeatherRepository.temperatureLabel(currentWeather.temperatureC),
                                    color = tokens.text,
                                    fontSize = 27.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    MetNoWeatherRepository.conditionArabic(currentWeather.symbolCode),
                                    color = tokens.muted,
                                    fontSize = 11.sp
                                )
                            }
                            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    "الرطوبة ${currentWeather.humidityPercent?.toInt()?.let { "$it%" } ?: "—"}",
                                    color = tokens.muted,
                                    fontSize = 10.sp
                                )
                                Text(
                                    "الرياح ${MetNoWeatherRepository.windKmhLabel(currentWeather.windSpeedMps)}",
                                    color = tokens.muted,
                                    fontSize = 10.sp
                                )
                            }
                        }
                        weatherSnapshot?.nextDays?.firstOrNull()?.let { day ->
                            Text(
                                "اليوم: ${day.minimumC.toInt()}° / ${day.maximumC.toInt()}°  •  توقعات وليست قراءة محطة مباشرة",
                                color = tokens.muted,
                                fontSize = 9.sp
                            )
                        }
                    } else {
                        Text(
                            when {
                                prayerSettings?.latitude == null || prayerSettings?.longitude == null ->
                                    "اضبط موقع مواقيت الصلاة بإحداثياته لعرض حالة الطقس."
                                weatherLoading -> "جار تحميل حالة الطقس من المصدر المشترك…"
                                else -> "الطقس غير متاح حاليًا؛ سيُعاد التحديث عند فتح التطبيق مع توفر الاتصال."
                            },
                            color = tokens.muted,
                            fontSize = 10.sp
                        )
                    }
                    Text("المصدر: MET Norway • تُحفظ آخر نشرة ناجحة للاستخدام دون اتصال", color = tokens.muted, fontSize = 8.sp)
                }
            }

            // Wide Quran resume card.
            Surface(
                onClick = onOpenQuran,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = tokens.surface,
                border = androidx.compose.foundation.BorderStroke(1.dp, tokens.line)
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(shape = RoundedCornerShape(14.dp), color = tokens.primary.copy(alpha = .10f)) {
                        Box(Modifier.size(46.dp), contentAlignment = Alignment.Center) {
                            Icon(Icons.Outlined.MenuBook, contentDescription = null, tint = tokens.primary, modifier = Modifier.size(23.dp))
                        }
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("القرآن الكريم", color = tokens.text, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text("أكمل من حيث توقفت • صفحة $lastReadPage", color = tokens.muted, fontSize = 11.sp)
                    }
                    Surface(shape = RoundedCornerShape(11.dp), color = tokens.primary.copy(alpha = .10f)) {
                        Text("متابعة القراءة ←", color = tokens.primary, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp))
                    }
                }
            }

            // Balanced morning and evening cards.
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                DeepObsidianHomeProgressCard(
                    modifier = Modifier.weight(1f),
                    title = "أذكار الصباح",
                    subtitle = "ورد الصباح",
                    progress = morningProgress,
                    icon = AzkarIconKind.MORNING,
                    onClick = onOpenMorning,
                    colors = tokens,
                    cardCornerRadius = 18f,
                    cardPadding = effectiveCardPadding,
                    sectionSpacing = effectiveSectionSpacing,
                    iconFamily = homeIconFamily,
                    iconScale = glassIconScale,
                    cardStyle = homeCardStyle,
                    globalCardOpacity = homeCardOpacity,
                    homeFontWeight = homeFontWeight,
                    cardOverride = homeCardOverrides["morning"], iconStyle = iconStyle
                )
                DeepObsidianHomeProgressCard(
                    modifier = Modifier.weight(1f),
                    title = "أذكار المساء",
                    subtitle = "ورد المساء",
                    progress = eveningProgress,
                    icon = AzkarIconKind.EVENING,
                    onClick = onOpenEvening,
                    colors = tokens,
                    cardCornerRadius = 18f,
                    cardPadding = effectiveCardPadding,
                    sectionSpacing = effectiveSectionSpacing,
                    iconFamily = homeIconFamily,
                    iconScale = glassIconScale,
                    cardStyle = homeCardStyle,
                    globalCardOpacity = homeCardOpacity,
                    homeFontWeight = homeFontWeight,
                    cardOverride = homeCardOverrides["evening"], iconStyle = iconStyle
                )
            }

            // Seven-day activity.
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = cardSurfaceFor("weekly"),
                border = androidx.compose.foundation.BorderStroke(1.dp, cardAccentFor("weekly").copy(alpha = .22f))
            ) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text("نشاط آخر 7 أيام", color = cardTextFor("weekly"), fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            Text("مواظبتك الحالية: $streakDays يوم", color = cardAccentFor("weekly"), fontSize = 11.sp)
                        }
                        Text("اليوم: $todayAdhkarTotal", color = cardMutedFor("weekly"), fontSize = 11.sp)
                    }
                    val maxActivity = weeklyActivity.maxOrNull()?.coerceAtLeast(1) ?: 1
                    Row(Modifier.fillMaxWidth().height(74.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Bottom) {
                        weeklyActivity.forEachIndexed { index, value ->
                            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.BottomCenter) {
                                    Box(Modifier.fillMaxWidth(.62f).fillMaxHeight().clip(RoundedCornerShape(5.dp)).background(tokens.surface2))
                                    Box(Modifier.fillMaxWidth(.62f).fillMaxHeight((value.toFloat() / maxActivity).coerceIn(.04f, 1f)).clip(RoundedCornerShape(5.dp)).background(if (index == 6) cardAccentFor("weekly") else tokens.primary.copy(alpha = .72f)))
                                }
                                Text(operationalDate.minusDays((6 - index).toLong()).dayOfWeek.getDisplayName(java.time.format.TextStyle.SHORT, Locale("ar", "EG")), color = cardMutedFor("weekly"), fontSize = 9.sp)
                            }
                        }
                    }
                    Text("إجمالي اليوم: $todayAdhkarTotal • الإجمالي العام: $allTimeAdhkarTotal", color = cardTextFor("weekly"), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }
            }

            // Daily plan with real projected tasks and completion state.
            Surface(
                onClick = onOpenDailyPlan,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = cardSurfaceFor("today_plan"),
                border = androidx.compose.foundation.BorderStroke(1.dp, cardAccentFor("today_plan").copy(alpha = .22f))
            ) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(shape = RoundedCornerShape(12.dp), color = cardAccentFor("today_plan").copy(alpha = .12f)) {
                            Box(Modifier.size(38.dp), contentAlignment = Alignment.Center) {
                                HomeDashboardSemanticIcon(AzkarIconKind.PLAN, cardAccentFor("today_plan"), homeIconFamily, glassIconScale, iconStyle)
                            }
                        }
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text("الخطة اليومية", color = cardTextFor("today_plan"), fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            Text("مواعيدك • تنبيهاتك • إنجازك", color = cardMutedFor("today_plan"), fontSize = 10.sp)
                        }
                        Text("$planCompleted من ${todayPlanItems.size} مهام مكتملة", color = cardAccentFor("today_plan"), fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                    }
                    LinearProgressIndicator(
                        progress = { planPercent / 100f },
                        modifier = Modifier.fillMaxWidth().height(5.dp).clip(CircleShape),
                        color = cardAccentFor("today_plan"),
                        trackColor = tokens.surface2
                    )
                    if (todayPlanItems.isEmpty()) {
                        Text(todayPlanEmptyLabel, color = cardMutedFor("today_plan"), fontSize = 11.sp)
                    } else {
                        todayPlanItems.sortedBy { it.item.scheduledAt ?: "99:99" }.take(3).forEach { projected ->
                            val item = projected.item
                            val completed = todayPlanCompletionById[projected.projectionId] == true
                            val dhikrId = item.canonicalContentId
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Icon(if (completed) Icons.Default.CheckCircle else Icons.Outlined.Schedule, contentDescription = null, tint = if (completed) cardAccentFor("today_plan") else cardMutedFor("today_plan"), modifier = Modifier.size(17.dp))
                                Spacer(Modifier.width(8.dp))
                                val linkedDhikrText = dhikrId?.let { id -> allAdhkar.firstOrNull { it.canonicalDhikrId == id || it.id == id }?.text }
                                Text(linkedDhikrText ?: item.title, color = cardTextFor("today_plan"), fontSize = 11.sp, modifier = Modifier.weight(1f), maxLines = 2)
                                Text(item.scheduledAt ?: "بدون موعد", color = cardMutedFor("today_plan"), fontSize = 10.sp)
                            }
                        }
                    }
                    Text("فتح الخطة ←", color = cardAccentFor("today_plan"), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }

            Text("مكتبتك وأدواتك", color = tokens.text, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                DeepObsidianHomeActionCard("أذكار الصلاة", "ما بعد الصلاة", AzkarIconKind.PRAYER, Modifier.weight(1f), onOpenAfterPrayer, tokens, 18f, effectiveCardPadding, effectiveSectionSpacing, homeIconFamily, glassIconScale, homeCardStyle, homeCardOpacity, homeFontWeight, homeCardOverrides["after_prayer"], iconStyle)
                DeepObsidianHomeActionCard("المفضلة", "أذكارك المختارة", AzkarIconKind.FAVORITES, Modifier.weight(1f), onOpenFavorites, tokens, 18f, effectiveCardPadding, effectiveSectionSpacing, homeIconFamily, glassIconScale, homeCardStyle, homeCardOpacity, homeFontWeight, homeCardOverrides["favorites"], iconStyle)
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                DeepObsidianHomeActionCard("استوديو الودجات", "صمم شاشتك", AzkarIconKind.WIDGETS, Modifier.weight(1f), onOpenWidgets, tokens, 18f, effectiveCardPadding, effectiveSectionSpacing, homeIconFamily, glassIconScale, homeCardStyle, homeCardOpacity, homeFontWeight, homeCardOverrides["widgets"], iconStyle)
                DeepObsidianHomeActionCard("الإعدادات", "خصص تجربتك", AzkarIconKind.SETTINGS, Modifier.weight(1f), onOpenSettings, tokens, 18f, effectiveCardPadding, effectiveSectionSpacing, homeIconFamily, glassIconScale, homeCardStyle, homeCardOpacity, homeFontWeight, homeCardOverrides["settings"], iconStyle)
            }
        }
        }
        }
    }
}

@Composable
private fun HomeDashboardSemanticIcon(icon: AzkarIconKind, tint: Color, family: HomeIconFamily, scale: Float, iconStyle: IconStyleOption = IconStyleOption.SUBTLE_3D) {
    val glyphSize = (24f * scale).dp
    val catalogId = when (icon) {
        AzkarIconKind.MORNING -> AzkarIconTokens.ADHKAR_MORNING
        AzkarIconKind.EVENING -> AzkarIconTokens.ADHKAR_EVENING
        AzkarIconKind.PRAYER, AzkarIconKind.TIMES -> AzkarIconTokens.PRAYER_TIMES
        AzkarIconKind.WIDGETS -> AzkarIconTokens.WIDGETS_GALLERY
        AzkarIconKind.PLAN -> AzkarIconTokens.DAILY_PLAN
        AzkarIconKind.QURAN -> AzkarIconTokens.QURAN_MUSHAF
        AzkarIconKind.SETTINGS -> AzkarIconTokens.SETTINGS_GENERAL
        AzkarIconKind.COLLECTIONS -> AzkarIconTokens.ADHKAR_DAILY_AWRAAD
        AzkarIconKind.FAVORITES -> AzkarIconTokens.ADHKAR_FAVORITES
        AzkarIconKind.TASBIH -> AzkarIconTokens.ADHKAR_TASBIH
        AzkarIconKind.QIBLA -> AzkarIconTokens.PRAYER_QIBLA
        else -> null
    }
    val catalogDrawable = catalogId?.let { resolveAzkarIconDrawable(it, iconStyle) }
    val vector = when (icon) {
        AzkarIconKind.MORNING -> Icons.Outlined.WbSunny
        AzkarIconKind.EVENING -> Icons.Outlined.NightsStay
        AzkarIconKind.PRAYER -> Icons.Outlined.AccountBalance
        AzkarIconKind.FAVORITES -> Icons.Outlined.FavoriteBorder
        AzkarIconKind.WIDGETS -> Icons.Outlined.Widgets
        AzkarIconKind.SETTINGS -> Icons.Outlined.Settings
        AzkarIconKind.QURAN -> Icons.Outlined.MenuBook
        AzkarIconKind.TIMES -> Icons.Outlined.AccessTime
        AzkarIconKind.TASBIH -> Icons.Outlined.Fingerprint
        AzkarIconKind.QIBLA -> Icons.Outlined.Explore
        AzkarIconKind.PLAN -> Icons.Outlined.EventNote
        AzkarIconKind.COLLECTIONS -> Icons.Outlined.FolderOpen
    }
    @Composable
    fun IconGlyph(modifier: Modifier) {
        if (catalogDrawable != null) {
            Icon(painter = painterResource(catalogDrawable), contentDescription = null,
                tint = if (iconStyle == IconStyleOption.SUBTLE_3D) Color.Unspecified else tint, modifier = modifier)
        } else Icon(vector, contentDescription = null, tint = tint, modifier = modifier)
    }
    when (family) {
        HomeIconFamily.SEMANTIC -> if (catalogDrawable != null) IconGlyph(Modifier.size(glyphSize)) else AzkarSemanticIcon(icon, tint = tint, modifier = Modifier.size(glyphSize))
        HomeIconFamily.ROUNDED -> Surface(shape = RoundedCornerShape(14.dp), color = tint.copy(alpha = .12f)) {
            Box(Modifier.size((glyphSize.value + 18f).dp), contentAlignment = Alignment.Center) {
                Icon(vector, contentDescription = null, tint = tint, modifier = Modifier.size(glyphSize))
            }
        }
        HomeIconFamily.DUOTONE -> Surface(shape = CircleShape, color = tint.copy(alpha = .16f)) {
            Box(Modifier.size((glyphSize.value + 18f).dp), contentAlignment = Alignment.Center) {
                Icon(vector, contentDescription = null, tint = tint, modifier = Modifier.size(glyphSize))
                Box(Modifier.align(Alignment.BottomEnd).padding(7.dp).size(6.dp).clip(CircleShape).background(tint.copy(alpha = .65f)))
            }
        }
        HomeIconFamily.ISLAMIC_GEOMETRIC -> Box(Modifier.size((glyphSize.value + 22f).dp), contentAlignment = Alignment.Center) {
            Canvas(Modifier.fillMaxSize().padding(2.dp)) {
                val s = size.minDimension
                val cx = size.width / 2f
                val cy = size.height / 2f
                val star = Path().apply {
                    moveTo(cx, 0f); lineTo(cx + s * .16f, cy - s * .16f)
                    lineTo(size.width, cy); lineTo(cx + s * .16f, cy + s * .16f)
                    lineTo(cx, size.height); lineTo(cx - s * .16f, cy + s * .16f)
                    lineTo(0f, cy); lineTo(cx - s * .16f, cy - s * .16f); close()
                }
                drawPath(star, tint.copy(alpha = .18f))
                drawCircle(tint.copy(alpha = .72f), radius = s * .39f, style = Stroke(width = s * .045f))
                drawCircle(tint.copy(alpha = .35f), radius = s * .27f, style = Stroke(width = s * .025f))
            }
            Icon(vector, contentDescription = null, tint = tint, modifier = Modifier.size(glyphSize * .82f))
        }
        HomeIconFamily.SOFT_FILLED -> Surface(shape = RoundedCornerShape(16.dp), color = tint.copy(alpha = .14f)) {
            Box(Modifier.size((glyphSize.value + 18f).dp), contentAlignment = Alignment.Center) {
                val filled = when (icon) {
                    AzkarIconKind.MORNING -> Icons.Default.WbSunny
                    AzkarIconKind.EVENING -> Icons.Default.NightsStay
                    AzkarIconKind.PRAYER -> Icons.Default.Mosque
                    AzkarIconKind.FAVORITES -> Icons.Default.Favorite
                    AzkarIconKind.WIDGETS -> Icons.Default.Widgets
                    AzkarIconKind.SETTINGS -> Icons.Default.Settings
                    AzkarIconKind.QURAN -> Icons.Default.Book
                    AzkarIconKind.TIMES -> Icons.Default.AccessTime
                    AzkarIconKind.TASBIH -> Icons.Default.Fingerprint
                    AzkarIconKind.QIBLA -> Icons.Default.Explore
                    AzkarIconKind.PLAN -> Icons.Default.EventNote
                    AzkarIconKind.COLLECTIONS -> Icons.Default.FolderOpen
                }
                if (catalogDrawable != null) IconGlyph(Modifier.size(glyphSize)) else Icon(filled, contentDescription = null, tint = tint, modifier = Modifier.size(glyphSize))
            }
        }
        HomeIconFamily.ILLUSTRATED -> Surface(shape = RoundedCornerShape(16.dp), color = tint.copy(alpha = .10f)) {
            HomeIllustratedIcon(icon, tint, Modifier.size((glyphSize.value + 18f).dp).padding(7.dp))
        }
    }
}

@Composable
private fun HomeIllustratedIcon(icon: AzkarIconKind, tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val unit = size.minDimension
        val stroke = unit * .075f
        fun point(x: Float, y: Float) = androidx.compose.ui.geometry.Offset(w * x, h * y)
        fun line(x1: Float, y1: Float, x2: Float, y2: Float, alpha: Float = 1f, width: Float = stroke) {
            drawLine(tint.copy(alpha = alpha), point(x1, y1), point(x2, y2), strokeWidth = width)
        }
        when (icon) {
            AzkarIconKind.MORNING -> {
                drawCircle(tint.copy(alpha = .16f), unit * .23f, point(.5f, .52f))
                drawCircle(tint, unit * .17f, point(.5f, .52f))
                for (i in 0 until 12) {
                    val angle = Math.toRadians(i * 30.0)
                    val x1 = .5f + kotlin.math.cos(angle).toFloat() * .27f
                    val y1 = .52f + kotlin.math.sin(angle).toFloat() * .27f
                    val x2 = .5f + kotlin.math.cos(angle).toFloat() * .42f
                    val y2 = .52f + kotlin.math.sin(angle).toFloat() * .42f
                    line(x1, y1, x2, y2)
                }
            }
            AzkarIconKind.EVENING -> {
                val crescent = Path().apply {
                    moveTo(w * .68f, h * .12f)
                    cubicTo(w * .24f, h * .08f, w * .08f, h * .60f, w * .40f, h * .84f)
                    cubicTo(w * .17f, h * .78f, w * .16f, h * .24f, w * .68f, h * .12f)
                    close()
                }
                drawPath(crescent, tint)
                drawCircle(tint.copy(alpha = .78f), unit * .045f, point(.77f, .28f))
                drawCircle(tint.copy(alpha = .55f), unit * .028f, point(.82f, .48f))
            }
            AzkarIconKind.PRAYER -> {
                val dome = Path().apply {
                    moveTo(w * .24f, h * .55f); cubicTo(w * .24f, h * .18f, w * .76f, h * .18f, w * .76f, h * .55f); close()
                }
                drawPath(dome, tint.copy(alpha = .22f))
                line(.24f, .55f, .76f, .55f)
                line(.19f, .88f, .81f, .88f)
                line(.28f, .55f, .28f, .88f)
                line(.72f, .55f, .72f, .88f)
                line(.17f, .36f, .17f, .88f, width = stroke * .8f)
                line(.13f, .36f, .21f, .36f, width = stroke * .8f)
                line(.83f, .28f, .83f, .88f, width = stroke * .8f)
                line(.79f, .28f, .87f, .28f, width = stroke * .8f)
                line(.5f, .16f, .5f, .07f, width = stroke * .7f)
            }
            AzkarIconKind.FAVORITES -> {
                val heart = Path().apply {
                    moveTo(w * .5f, h * .84f)
                    cubicTo(w * .38f, h * .72f, w * .12f, h * .53f, w * .18f, h * .32f)
                    cubicTo(w * .23f, h * .12f, w * .43f, h * .18f, w * .5f, h * .34f)
                    cubicTo(w * .57f, h * .18f, w * .77f, h * .12f, w * .82f, h * .32f)
                    cubicTo(w * .88f, h * .53f, w * .62f, h * .72f, w * .5f, h * .84f)
                    close()
                }
                drawPath(heart, tint.copy(alpha = .2f))
                drawPath(heart, tint, style = Stroke(width = stroke))
            }
            AzkarIconKind.WIDGETS -> {
                val cells = listOf(.12f to .12f, .56f to .12f, .12f to .56f, .56f to .56f)
                cells.forEachIndexed { index, (x, y) ->
                    drawRoundRect(tint.copy(alpha = if (index == 0) .9f else .28f), point(x, y), androidx.compose.ui.geometry.Size(w * .32f, h * .32f), androidx.compose.ui.geometry.CornerRadius(unit * .06f))
                }
            }
            AzkarIconKind.SETTINGS -> {
                drawCircle(tint.copy(alpha = .18f), unit * .34f, point(.5f, .5f))
                drawCircle(tint, unit * .27f, point(.5f, .5f), style = Stroke(width = stroke))
                drawCircle(tint, unit * .10f, point(.5f, .5f), style = Stroke(width = stroke))
                for (i in 0 until 8) {
                    val angle = Math.toRadians(i * 45.0)
                    line(.5f + kotlin.math.cos(angle).toFloat() * .31f, .5f + kotlin.math.sin(angle).toFloat() * .31f,
                        .5f + kotlin.math.cos(angle).toFloat() * .44f, .5f + kotlin.math.sin(angle).toFloat() * .44f, width = stroke * 1.25f)
                }
            }
            AzkarIconKind.QURAN -> {
                val left = Path().apply { moveTo(w * .48f, h * .24f); cubicTo(w * .34f, h * .13f, w * .18f, h * .18f, w * .12f, h * .28f); lineTo(w * .12f, h * .78f); cubicTo(w * .28f, h * .68f, w * .40f, h * .72f, w * .48f, h * .82f); close() }
                val right = Path().apply { moveTo(w * .52f, h * .24f); cubicTo(w * .66f, h * .13f, w * .82f, h * .18f, w * .88f, h * .28f); lineTo(w * .88f, h * .78f); cubicTo(w * .72f, h * .68f, w * .60f, h * .72f, w * .52f, h * .82f); close() }
                drawPath(left, tint.copy(alpha = .16f)); drawPath(right, tint.copy(alpha = .16f))
                drawPath(left, tint, style = Stroke(width = stroke)); drawPath(right, tint, style = Stroke(width = stroke))
                line(.5f, .24f, .5f, .84f)
            }
            AzkarIconKind.TIMES -> {
                drawCircle(tint.copy(alpha = .12f), unit * .40f, point(.5f, .5f))
                drawCircle(tint, unit * .40f, point(.5f, .5f), style = Stroke(width = stroke))
                line(.5f, .5f, .5f, .25f, width = stroke * 1.2f)
                line(.5f, .5f, .72f, .61f, width = stroke * 1.2f)
                drawCircle(tint, unit * .045f, point(.5f, .5f))
            }
            AzkarIconKind.TASBIH -> {
                for (i in 0 until 12) {
                    val angle = Math.toRadians(i * 30.0)
                    drawCircle(tint, unit * .055f, point(.5f + kotlin.math.cos(angle).toFloat() * .34f, .5f + kotlin.math.sin(angle).toFloat() * .34f))
                }
                drawCircle(tint.copy(alpha = .18f), unit * .12f, point(.5f, .5f))
                drawCircle(tint, unit * .12f, point(.5f, .5f), style = Stroke(width = stroke))
            }
            AzkarIconKind.QIBLA -> {
                drawCircle(tint, unit * .40f, point(.5f, .5f), style = Stroke(width = stroke))
                val needle = Path().apply { moveTo(w * .5f, h * .08f); lineTo(w * .64f, h * .55f); lineTo(w * .5f, h * .46f); lineTo(w * .36f, h * .55f); close() }
                drawPath(needle, tint)
                line(.5f, .54f, .5f, .91f, alpha = .55f, width = stroke * .8f)
            }
            AzkarIconKind.PLAN -> {
                drawRoundRect(tint.copy(alpha = .12f), point(.15f, .20f), androidx.compose.ui.geometry.Size(w * .70f, h * .68f), androidx.compose.ui.geometry.CornerRadius(unit * .07f))
                line(.15f, .38f, .85f, .38f)
                line(.32f, .12f, .32f, .28f)
                line(.68f, .12f, .68f, .28f)
                line(.30f, .60f, .43f, .72f)
                line(.43f, .72f, .70f, .49f)
            }
            AzkarIconKind.COLLECTIONS -> {
                val folder = Path().apply {
                    moveTo(w * .10f, h * .30f); lineTo(w * .42f, h * .30f); lineTo(w * .51f, h * .40f)
                    lineTo(w * .90f, h * .40f); lineTo(w * .84f, h * .82f); lineTo(w * .15f, h * .82f); close()
                }
                drawPath(folder, tint.copy(alpha = .18f))
                drawPath(folder, tint, style = Stroke(width = stroke))
                line(.12f, .30f, .12f, .20f); line(.12f, .20f, .38f, .20f)
            }
        }
    }
}

@Composable
private fun DeepObsidianHomeProgressCard(
    modifier: Modifier,
    title: String,
    subtitle: String,
    progress: Float,
    icon: AzkarIconKind,
    onClick: () -> Unit,
    colors: AzkarVisualTokens.Colors,
    cardCornerRadius: Float,
    cardPadding: Float,
    sectionSpacing: Float,
    iconFamily: HomeIconFamily,
    iconScale: Float,
    cardStyle: HomeCardStyle,
    globalCardOpacity: Float,
    homeFontWeight: Int,
    cardOverride: HomeCardOverride? = null,
    iconStyle: IconStyleOption = IconStyleOption.SUBTLE_3D
) {
    val override = cardOverride ?: HomeCardOverride()
    val resolvedFontScale = override.fontScale ?: 1f
    val resolvedIconScale = iconScale * (override.iconScale ?: 1f)
    val resolvedStyle = override.style ?: cardStyle
    val resolvedSurface = colors.surface
    val resolvedOpacity = override.opacity ?: if (resolvedStyle == HomeCardStyle.GLASS) globalCardOpacity else if (resolvedStyle == HomeCardStyle.OUTLINED) .18f else 1f
    val composedSurface = Color(
        red = resolvedSurface.red * resolvedOpacity + colors.background.red * (1f - resolvedOpacity),
        green = resolvedSurface.green * resolvedOpacity + colors.background.green * (1f - resolvedOpacity),
        blue = resolvedSurface.blue * resolvedOpacity + colors.background.blue * (1f - resolvedOpacity)
    )
    val resolvedText = ensureContrast(colors.text, listOf(composedSurface))
    val resolvedMuted = ensureContrast(colors.muted, listOf(composedSurface))
    val resolvedAccent = ensureContrast(colors.primary, listOf(composedSurface), minimum = 3.0)
    Surface(
        onClick = onClick,
        modifier = modifier.heightIn(min = 144.dp),
        shape = RoundedCornerShape((override.cornerRadius ?: cardCornerRadius).dp),
        color = resolvedSurface.copy(alpha = resolvedOpacity),
        border = androidx.compose.foundation.BorderStroke(
            if (resolvedStyle == HomeCardStyle.OUTLINED) 1.5.dp else 0.9.dp,
            if (resolvedAccent.isMatteGoldAccent() && colors.background.red + colors.background.green + colors.background.blue < 1.5f) {
                matteGold3D(resolvedAccent, true).brush()
            } else Brush.linearGradient(listOf(resolvedAccent.copy(alpha = .34f), resolvedAccent.copy(alpha = .34f)))
        ),
        shadowElevation = 2.dp
    ) {
        Column(Modifier.fillMaxWidth().padding((override.paddingDp ?: cardPadding).dp), verticalArrangement = Arrangement.spacedBy((override.sectionSpacingDp ?: sectionSpacing).dp)) {
            HomeDashboardSemanticIcon(icon, resolvedAccent, iconFamily, resolvedIconScale, iconStyle)
            Text(title, color = resolvedText, fontSize = (13f * resolvedFontScale).sp, fontWeight = FontWeight(homeFontWeight))
            Text(subtitle, color = resolvedMuted, fontSize = (10f * resolvedFontScale).sp)
            LinearProgressIndicator(
                progress = { progress.coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth().height(5.dp).clip(CircleShape),
                color = resolvedAccent,
                trackColor = colors.surface2
            )
            Text("${(progress.coerceIn(0f, 1f) * 100).toInt()}%", color = resolvedAccent, fontSize = 11.sp * resolvedFontScale, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun DeepObsidianHomeActionCard(
    title: String,
    subtitle: String,
    icon: AzkarIconKind,
    modifier: Modifier,
    onClick: () -> Unit,
    colors: AzkarVisualTokens.Colors,
    cardCornerRadius: Float,
    cardPadding: Float,
    sectionSpacing: Float,
    iconFamily: HomeIconFamily,
    iconScale: Float,
    cardStyle: HomeCardStyle,
    globalCardOpacity: Float,
    homeFontWeight: Int,
    cardOverride: HomeCardOverride? = null,
    iconStyle: IconStyleOption = IconStyleOption.SUBTLE_3D
) {
    val override = cardOverride ?: HomeCardOverride()
    val resolvedStyle = override.style ?: cardStyle
    val resolvedSurface = colors.surface
    val resolvedOpacity = override.opacity ?: if (resolvedStyle == HomeCardStyle.GLASS) globalCardOpacity else if (resolvedStyle == HomeCardStyle.OUTLINED) .18f else 1f
    val resolvedFontScale = override.fontScale ?: 1f
    val resolvedIconScale = iconScale * (override.iconScale ?: 1f)
    val composedSurface = Color(
        red = resolvedSurface.red * resolvedOpacity + colors.background.red * (1f - resolvedOpacity),
        green = resolvedSurface.green * resolvedOpacity + colors.background.green * (1f - resolvedOpacity),
        blue = resolvedSurface.blue * resolvedOpacity + colors.background.blue * (1f - resolvedOpacity)
    )
    val resolvedText = ensureContrast(colors.text, listOf(composedSurface))
    val resolvedMuted = ensureContrast(colors.muted, listOf(composedSurface))
    val resolvedAccent = ensureContrast(colors.primary, listOf(composedSurface), minimum = 3.0)
    Surface(
        onClick = onClick,
        modifier = modifier.heightIn(min = 92.dp),
        shape = RoundedCornerShape((override.cornerRadius ?: cardCornerRadius).dp),
        color = resolvedSurface.copy(alpha = resolvedOpacity),
        border = androidx.compose.foundation.BorderStroke(
            if (resolvedStyle == HomeCardStyle.OUTLINED) 1.5.dp else 0.9.dp,
            if (colors.primary.isMatteGoldAccent() && colors.background.red + colors.background.green + colors.background.blue < 1.5f) {
                matteGold3D(colors.primary, true).brush()
            } else {
                val edge = colors.primary.copy(alpha = .28f)
                Brush.linearGradient(listOf(edge, edge))
            }
        ),
        shadowElevation = 0.dp
    ) {
        Column(Modifier.fillMaxWidth().padding((override.paddingDp ?: cardPadding).dp), verticalArrangement = Arrangement.spacedBy((override.sectionSpacingDp ?: sectionSpacing).dp)) {
            HomeDashboardSemanticIcon(icon, resolvedAccent, iconFamily, resolvedIconScale, iconStyle)
            Text(title, color = resolvedText, fontSize = (13f * resolvedFontScale).sp, fontWeight = FontWeight(homeFontWeight))
            Text(subtitle, color = resolvedMuted, fontSize = (10f * resolvedFontScale).sp)
        }
    }
}

