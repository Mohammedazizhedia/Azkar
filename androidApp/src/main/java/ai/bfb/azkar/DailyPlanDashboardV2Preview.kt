package ai.bfb.azkar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ai.bfb.azkar.data.dailyplan.DailyPlanAdhkarRuleRepository
import ai.bfb.azkar.data.groups.SharedPreferencesUserDhikrGroupRepository
import ai.bfb.azkar.domain.groups.UserDhikrGroupManagementController
import ai.bfb.azkar.data.dailyplan.DailyPlanDashboardSource
import ai.bfb.azkar.data.dailyplan.DailyPlanDashboardSourceResolver
import ai.bfb.azkar.data.dailyplan.DailyPlanProjectionCoordinator
import ai.bfb.azkar.data.dailyplan.DailyPlanVerifiedMigrationReader
import ai.bfb.azkar.data.dailyplan.DailyPlanDashboardV2Presentation
import ai.bfb.azkar.data.dailyplan.DailyPlanDateProgressStore
import ai.bfb.azkar.data.dailyplan.DailyPlanDhikrProgressStore
import ai.bfb.azkar.data.dailyplan.AchievementUnitsTotal
import ai.bfb.azkar.data.dailyplan.DailyPlanDhikrProgress
import ai.bfb.azkar.data.dailyplan.DailyPlanV2PrayerProgressStore
import ai.bfb.azkar.data.dailyplan.DailyPlanQuranRuleRepository
import ai.bfb.azkar.data.dailyplan.DailyPlanPrayerGoalRuleRepository
import ai.bfb.azkar.data.dailyplan.DailyPlanRuleAuthoringRepository
import ai.bfb.azkar.data.dailyplan.DailyPlanRuleDraft
import ai.bfb.azkar.data.dailyplan.AdhkarPlanItemFactory
import ai.bfb.azkar.data.quran.QuranOfflinePackageRepository
import ai.bfb.azkar.domain.content.AzkarEncyclopediaJsonImporter
import ai.bfb.azkar.domain.content.ContentPackage
import ai.bfb.azkar.domain.content.LocalContentRepository
import ai.bfb.azkar.data.dailyplan.DailyPlanRuleStore
import ai.bfb.azkar.data.dailyplan.DailyPlanClosureStore
import ai.bfb.azkar.data.dailyplan.DailyPlanStagedProgressSnapshot
import ai.bfb.azkar.data.dailyplan.DailyPlanV2AchievementRepository
import ai.bfb.azkar.data.dailyplan.DailyPlanV2ClosureArchiveStore
import ai.bfb.azkar.data.dailyplan.DailyPlanV2ClosureCoordinator
import ai.bfb.azkar.data.dailyplan.DailyPlanV2MonthCalendarDataSource
import ai.bfb.azkar.domain.dailyplan.DailyPlanMonthCalendar
import java.time.YearMonth
import ai.bfb.azkar.data.prayer.DailyPlanPrayerRoutineRepository
import ai.bfb.azkar.data.prayer.SharedPreferencesPrayerRoutinePreferencesRepository
import ai.bfb.azkar.domain.prayer.PrayerRoutinePreferences
import ai.bfb.azkar.domain.settings.FontFamilyChoice
import ai.bfb.azkar.domain.dailyplan.DailyPlanLegacyPresentationAdapter
import ai.bfb.azkar.domain.dailyplan.PlanAxis
import ai.bfb.azkar.domain.dailyplan.AchievementPeriod
import ai.bfb.azkar.domain.dailyplan.AchievementPeriodSummary
import ai.bfb.azkar.domain.dailyplan.PlanRecurrence
import ai.bfb.azkar.domain.dailyplan.PlanItem
import ai.bfb.azkar.domain.dailyplan.QuranPlanTarget
import ai.bfb.azkar.domain.dailyplan.QuranPlanTargetKind
import ai.bfb.azkar.domain.dailyplan.ProjectedPlanItem
import ai.bfb.azkar.domain.dailyplan.PlanPlacement
import ai.bfb.azkar.domain.dailyplan.PlanRuleOrigin
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.distinctUntilChanged


/**
 * Owns its date and projection lifecycle and is the active daily-plan
 * experience.
 */
@Composable
internal fun DailyPlanDashboardV2Screen(
    palette: Palette,
    contentRevision: Int,
    userGroupTreeRevision: Int,
    adhkarOptions: List<Dhikr>,
    officialSourcePackage: ContentPackage?,
    contentLoadError: String? = null,
    resolveAdhkarTarget: (placementId: String, groupId: String?, currentTarget: Int) -> Int,
    adhkarFontScale: Float,
    adhkarFontFamily: FontFamilyChoice,
    adhkarLetterSpacing: Float,
    adhkarLineSpacing: Float,
    adhkarCardCornerRadius: Float,
    reduceAdhkarMotion: Boolean,
    showVerificationColors: Boolean,
    verificationColorStyle: String,
    initialSelectedDate: LocalDate? = null,
    onBack: () -> Unit,
    onOpenAdhkar: (List<String>, Map<String, Int>, LocalDate, String, String?, String?, List<String>) -> Unit = { _, _, _, _, _, _, _ -> },
    onOpenQuran: (ProjectedPlanItem, LocalDate) -> Unit,
) {
    val context = LocalContext.current
    // A successful plan save may also create a user group. Refresh the group
    // snapshot with the same mutation token so the new link is rendered from
    // the canonical group repository immediately, not as an empty stale group.
    var refreshToken by remember { mutableIntStateOf(0) }
    val userDhikrGroupsById = remember(context, userGroupTreeRevision, refreshToken) {
        runCatching {
            UserDhikrGroupManagementController(
                SharedPreferencesUserDhikrGroupRepository(context.applicationContext)
            ).load().groups.associateBy { it.id }
        }.getOrDefault(emptyMap())
    }
    val planUiPreferences = remember(context) {
        context.applicationContext.getSharedPreferences("daily_plan_v2_ui_state", android.content.Context.MODE_PRIVATE)
    }
    val latestResolveAdhkarTarget = rememberUpdatedState(resolveAdhkarTarget)
    val resolveAdhkarTargetForClosure: (String, String?, Int) -> Int = { placementId, groupId, currentTarget ->
        latestResolveAdhkarTarget.value(placementId, groupId, currentTarget).coerceAtLeast(1)
    }
    val closureStore = remember(context) { DailyPlanClosureStore(context.applicationContext) }
    val resolver = remember(context, closureStore) {
        DailyPlanDashboardSourceResolver(
            DailyPlanProjectionCoordinator(
                ruleStore = DailyPlanRuleStore(context.applicationContext),
                closureStore = closureStore,
                verifiedMigrationReader = DailyPlanVerifiedMigrationReader(context.applicationContext)
            )
        )
    }
    var operationalToday by remember {
        mutableStateOf(runCatching { currentDailyPlanOperationalDate(context) }.getOrDefault(LocalDate.now()))
    }
    val storedPlanDate = remember(planUiPreferences) {
        planUiPreferences.getString("selected_date", null)?.let { raw ->
            runCatching { LocalDate.parse(raw) }.getOrNull()
        }
    }
    var selectedDate by remember { mutableStateOf(initialSelectedDate ?: storedPlanDate ?: operationalToday) }
    LaunchedEffect(selectedDate) {
        planUiPreferences.edit().putString("selected_date", selectedDate.toString()).apply()
    }
    var showMonthCalendar by remember { mutableStateOf(false) }
    var showAppointments by remember { mutableStateOf(false) }
    var calendarMonth by remember { mutableStateOf(YearMonth.from(operationalToday)) }
    var calendarFocusDate by remember { mutableStateOf(operationalToday) }
    var monthCalendar by remember { mutableStateOf<DailyPlanMonthCalendar?>(null) }
    var monthCalendarError by remember { mutableStateOf<String?>(null) }
    val monthCalendarSource = remember(context, resolver, closureStore) {
        DailyPlanV2MonthCalendarDataSource(
            resolver = resolver,
            closureCoordinator = DailyPlanV2ClosureCoordinator(
                context.applicationContext,
                closureStore = closureStore,
                resolveAdhkarTarget = resolveAdhkarTargetForClosure
            )
        )
    }
    LaunchedEffect(Unit) {
        while (true) {
            kotlinx.coroutines.delay(60_000L)
            val resolved = runCatching { currentDailyPlanOperationalDate(context) }.getOrDefault(LocalDate.now())
            if (resolved != operationalToday) {
                val previousOperationalToday = operationalToday
                operationalToday = resolved
                if (selectedDate == previousOperationalToday) {
                    // Changing selectedDate already triggers the projection reload.
                    selectedDate = resolved
                } else {
                    // The user is viewing another date; refresh its relative-day status once.
                    refreshToken++
                }
            }
        }
    }
    var source by remember { mutableStateOf<DailyPlanDashboardSource?>(null) }
    var loading by remember { mutableStateOf(true) }
    LaunchedEffect(selectedDate, refreshToken, contentRevision) {
        loading = true
        val resolved = withContext(Dispatchers.IO) { resolver.resolve(selectedDate) }
        source = when (resolved) {
            is DailyPlanDashboardSource.OpenV2 -> resolved.copy(
                projection = resolved.projection.copy(
                    items = resolved.projection.items.map { projected ->
                        val item = projected.item
                        if (item.axis == PlanAxis.ADHKAR) {
                            val placementId = item.sourcePlacementId ?: item.canonicalContentId
                            val effectiveTarget = placementId?.let {
                                latestResolveAdhkarTarget.value(it, item.adhkarGroupId, item.target)
                            } ?: item.target
                            projected.copy(item = item.copy(target = effectiveTarget.coerceAtLeast(1)))
                        } else projected
                    }
                )
            )
            else -> resolved
        }
        loading = false
    }
    LaunchedEffect(showMonthCalendar, calendarMonth, calendarFocusDate, operationalToday, refreshToken) {
        if (showMonthCalendar) {
            monthCalendar = null
            monthCalendarError = null
            runCatching {
                withContext(Dispatchers.IO) {
                    monthCalendarSource.project(
                        month = calendarMonth,
                        selectedDate = calendarFocusDate,
                        operationalToday = operationalToday,
                        zoneId = ZoneId.systemDefault()
                    )
                }
            }.onSuccess { monthCalendar = it }
                .onFailure { monthCalendarError = it.message ?: "تعذر قراءة بيانات التقويم." }
        }
    }
    BoxWithConstraints(
        // The daily plan follows the app-wide matte appearance; it must not
        // re-enable the retired Emerald/Aurora background treatment.
        modifier = Modifier.fillMaxSize().background(palette.background)
    ) {
        val contentWidth = maxWidth.coerceAtMost(1080.dp)
        val planScrollState = rememberScrollState(planUiPreferences.getInt("scroll_offset", 0))
        LaunchedEffect(planScrollState) {
            snapshotFlow { planScrollState.value }.distinctUntilChanged().collect { offset ->
                planUiPreferences.edit().putInt("scroll_offset", offset).apply()
            }
        }
        Column(
            modifier = Modifier.width(contentWidth).fillMaxHeight()
                .align(Alignment.TopCenter)
                .verticalScroll(planScrollState)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
        Row(
            modifier = Modifier.fillMaxWidth().shadow(0.dp, RoundedCornerShape(20.dp)).clip(RoundedCornerShape(20.dp))
                .background(palette.surface)
                .border(1.dp, palette.accent.copy(alpha = 0.24f), RoundedCornerShape(20.dp))
                .padding(horizontal = 7.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "رجوع", tint = palette.text)
            }
            Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("الخطة اليومية", color = palette.text, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                TextButton(onClick = { showAppointments = true }) { Text("مواعيدي", color = palette.accent, fontSize = 11.sp) }
                TextButton(onClick = {
                    calendarFocusDate = selectedDate
                    calendarMonth = YearMonth.from(selectedDate)
                    showMonthCalendar = true
                }) {
                    Text(
                        selectedDate.format(DateTimeFormatter.ofPattern("EEEE d MMMM yyyy", Locale("ar"))),
                        color = palette.muted,
                        fontSize = 11.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth().shadow(0.dp, RoundedCornerShape(16.dp)).clip(RoundedCornerShape(16.dp))
                .background(palette.surface)
                .border(1.dp, palette.accent.copy(alpha = 0.16f), RoundedCornerShape(16.dp))
                .padding(horizontal = 5.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = {
                val nextDate = selectedDate.minusDays(1)
                selectedDate = nextDate
                calendarFocusDate = nextDate
                calendarMonth = YearMonth.from(nextDate)
            }) {
                Icon(Icons.Default.ChevronRight, contentDescription = null, tint = palette.text)
                Text("اليوم السابق", color = palette.text, fontSize = 11.sp)
            }
            TextButton(onClick = {
                selectedDate = runCatching { currentDailyPlanOperationalDate(context) }.getOrDefault(LocalDate.now())
                calendarFocusDate = selectedDate
                calendarMonth = YearMonth.from(selectedDate)
            }) { Text("العودة لليوم", color = palette.accent, fontSize = 11.sp) }
            TextButton(onClick = {
                val nextDate = selectedDate.plusDays(1)
                selectedDate = nextDate
                calendarFocusDate = nextDate
                calendarMonth = YearMonth.from(nextDate)
            }) {
                Text("اليوم التالي", color = palette.text, fontSize = 11.sp)
                Icon(Icons.Default.ChevronLeft, contentDescription = null, tint = palette.text)
            }
        }
        TextButton(onClick = {
            if (!showMonthCalendar) {
                calendarFocusDate = selectedDate
                calendarMonth = YearMonth.from(selectedDate)
            }
            showMonthCalendar = !showMonthCalendar
        }) { Text(if (showMonthCalendar) "إخفاء التقويم" else "فتح التقويم الموحد", color = palette.accent) }
        if (showMonthCalendar) {
            when {
                monthCalendar != null -> DailyPlanV2MonthCalendarView(
                    calendar = requireNotNull(monthCalendar),
                    palette = palette,
                    onPreviousMonth = {
                        val next = calendarMonth.minusMonths(1)
                        calendarMonth = next
                        calendarFocusDate = next.atDay(minOf(calendarFocusDate.dayOfMonth, next.lengthOfMonth()))
                    },
                    onNextMonth = {
                        val next = calendarMonth.plusMonths(1)
                        calendarMonth = next
                        calendarFocusDate = next.atDay(minOf(calendarFocusDate.dayOfMonth, next.lengthOfMonth()))
                    },
                    onSelectDate = { date ->
                        // Keep the unified calendar visible while the selected date's
                        // full Adhkar, Quran and Prayer requirements refresh below it.
                        selectedDate = date
                        calendarFocusDate = date
                        calendarMonth = YearMonth.from(date)
                    },
                    onClose = { showMonthCalendar = false }
                )
                monthCalendarError != null -> Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("تعذر تحميل تقويم الخطة من بياناته المعتمدة.", color = palette.muted, fontSize = 10.sp)
                    TextButton(onClick = { refreshToken++ }) { Text("إعادة المحاولة", color = palette.accent) }
                }
                else -> Text("جارٍ تحميل الشهر من سجلات الخطة…", color = palette.muted, fontSize = 10.sp)
            }
        }
        DailyPlanDashboardV2Content(
            source = source,
            palette = palette,
            loading = loading,
            contentRevision = contentRevision,
            // Keep "group missing" distinct from a real empty membership.
            // Returning an empty list for an uncached/new group erased its
            // persisted plan members before the group snapshot could refresh.
            userDhikrGroupMemberIds = { groupId -> userDhikrGroupsById[groupId]?.dhikrIds },
            userDhikrGroupName = { groupId -> userDhikrGroupsById[groupId]?.name },
            operationalToday = operationalToday,
            showAppointments = showAppointments,
            onShowAppointmentsChange = { showAppointments = it },
            appointmentRevision = refreshToken,
            adhkarOptions = adhkarOptions,
            officialSourcePackage = officialSourcePackage,
            contentLoadError = contentLoadError,
            resolveAdhkarTarget = resolveAdhkarTarget,
            adhkarFontScale = adhkarFontScale,
            adhkarFontFamily = adhkarFontFamily,
            adhkarLetterSpacing = adhkarLetterSpacing,
            adhkarLineSpacing = adhkarLineSpacing,
            adhkarCardCornerRadius = adhkarCardCornerRadius,
            reduceAdhkarMotion = reduceAdhkarMotion,
            showVerificationColors = showVerificationColors,
            verificationColorStyle = verificationColorStyle,
            onOpenAdhkar = onOpenAdhkar,
            onOpenQuran = { projected, date ->
                planUiPreferences.edit()
                    .putInt("scroll_offset", planScrollState.value)
                    .putString("selected_date", date.toString())
                    .apply()
                onOpenQuran(projected, date)
            },
            onQuranRuleChanged = {
                refreshToken++
                runCatching { DailyPlanAlarmScheduler.scheduleUpcoming(context.applicationContext) }
            },
            onRetry = { refreshToken++ }
        )
        }
    }
}

private enum class DailyPlanV2Workspace { CREATE, VIEW, ACHIEVEMENT }

internal fun dailyPlanCreateUsesThreeColumns(availableWidthDp: Float): Boolean = availableWidthDp >= 660f

/**
 * V2 workspace content. Mutations go only to the date-scoped V2 progress
 * ledger; this screen uses the native plan data stores only.
 */
@Composable
internal fun DailyPlanDashboardV2Content(
    source: DailyPlanDashboardSource?,
    palette: Palette,
    loading: Boolean,
    contentRevision: Int,
    userDhikrGroupMemberIds: (String) -> List<String>?,
    userDhikrGroupName: (String) -> String?,
    operationalToday: LocalDate,
    showAppointments: Boolean,
    onShowAppointmentsChange: (Boolean) -> Unit,
    appointmentRevision: Int,
    adhkarOptions: List<Dhikr>,
    officialSourcePackage: ContentPackage?,
    contentLoadError: String? = null,
    resolveAdhkarTarget: (placementId: String, groupId: String?, currentTarget: Int) -> Int,
    adhkarFontScale: Float,
    adhkarFontFamily: FontFamilyChoice,
    adhkarLetterSpacing: Float,
    adhkarLineSpacing: Float,
    adhkarCardCornerRadius: Float,
    reduceAdhkarMotion: Boolean,
    showVerificationColors: Boolean,
    verificationColorStyle: String,
    onOpenAdhkar: (List<String>, Map<String, Int>, LocalDate, String, String?, String?, List<String>) -> Unit = { _, _, _, _, _, _, _ -> },
    onOpenQuran: (ProjectedPlanItem, java.time.LocalDate) -> Unit = { _, _ -> },
    onQuranRuleChanged: () -> Unit = {},
    onRetry: () -> Unit = {}
) {
    val context = LocalContext.current
    val planUiPreferences = remember(context) {
        context.applicationContext.getSharedPreferences("daily_plan_v2_ui_state", android.content.Context.MODE_PRIVATE)
    }
    val latestResolveAdhkarTarget = rememberUpdatedState(resolveAdhkarTarget)
    val resolveAdhkarTargetForClosure: (String, String?, Int) -> Int = { placementId, groupId, currentTarget ->
        latestResolveAdhkarTarget.value(placementId, groupId, currentTarget).coerceAtLeast(1)
    }
    var selectedWorkspace by remember {
        mutableStateOf(
            runCatching {
                DailyPlanV2Workspace.valueOf(planUiPreferences.getString("workspace", "CREATE") ?: "CREATE")
            }.getOrDefault(DailyPlanV2Workspace.CREATE)
        )
    }
    var selectedViewAxis by remember {
        mutableStateOf(
            planUiPreferences.getString("view_axis", null)?.let { raw ->
                runCatching { PlanAxis.valueOf(raw) }.getOrNull()
            }
        )
    }
    var lastOpenedQuranProjectionId by remember {
        mutableStateOf(planUiPreferences.getString("last_opened_quran_projection", null))
    }
    LaunchedEffect(selectedWorkspace, selectedViewAxis, lastOpenedQuranProjectionId) {
        planUiPreferences.edit()
            .putString("workspace", selectedWorkspace.name)
            .putString("view_axis", selectedViewAxis?.name)
            .putString("last_opened_quran_projection", lastOpenedQuranProjectionId)
            .apply()
    }
    var achievementPeriod by remember { mutableStateOf(AchievementPeriod.DAY) }
    var achievementSummary by remember(source, achievementPeriod) { mutableStateOf<AchievementPeriodSummary?>(null) }
    val closureStore = remember(context) { DailyPlanClosureStore(context.applicationContext) }
    val archiveStore = remember(context) {
        DailyPlanV2ClosureArchiveStore(context.applicationContext, closureStore)
    }
    val closureCoordinator = remember(context) {
        DailyPlanV2ClosureCoordinator(
            context.applicationContext,
            closureStore = closureStore,
            resolveAdhkarTarget = resolveAdhkarTargetForClosure
        )
    }
    val achievementRepository = remember(context) {
        DailyPlanV2AchievementRepository(closureStore, closureCoordinator, archiveStore)
    }
    var installedSurahNames by remember(context) { mutableStateOf<Map<Int, String>>(emptyMap()) }
    var installedJuzLabels by remember(context) { mutableStateOf<Map<Int, String>>(emptyMap()) }
    var installedHizbLabels by remember(context) { mutableStateOf<Map<Int, String>>(emptyMap()) }
    var installedAyahCounts by remember(context) { mutableStateOf<Map<Int, Int>>(emptyMap()) }
    var v11ContentPackage by remember(context) { mutableStateOf<ContentPackage?>(null) }
    LaunchedEffect(context, contentRevision) {
        val installedQuran = withContext(Dispatchers.IO) {
            runCatching { QuranOfflinePackageRepository(context.applicationContext).load() }.getOrNull()
        }
        installedSurahNames = (1..114).associateWith { number ->
            installedQuran?.surahArabicNames?.get(number)?.takeIf(String::isNotBlank) ?: madinahSurahNames[number]
        }
        installedJuzLabels = installedQuran?.let { pkg ->
            val firstAyahByJuz = pkg.ayahs
                .filter { it.juzNumber > 0 }
                .distinctBy { it.juzNumber }
                .associateBy { it.juzNumber }
            installedAyahCounts = pkg.ayahs.groupingBy { it.surahNumber }.eachCount()
            (1..30).mapNotNull { number ->
                firstAyahByJuz[number]?.let { ayah ->
                    number to "الجزء $number • ${pkg.surahArabicNames[ayah.surahNumber].orEmpty()} : ${ayah.ayahNumber}"
                }
            }.toMap()
        }.orEmpty()
        installedHizbLabels = installedQuran?.let { pkg ->
            val firstAyahByHizbQuarter = pkg.ayahs
                .filter { it.hizbQuarter > 0 }
                .distinctBy { it.hizbQuarter }
                .associateBy { it.hizbQuarter }
            (1..60).mapNotNull { number ->
                val firstQuarter = (number - 1) * 4 + 1
                firstAyahByHizbQuarter[firstQuarter]?.let { ayah ->
                    number to "الحزب $number • ${pkg.surahArabicNames[ayah.surahNumber].orEmpty()} : ${ayah.ayahNumber}"
                }
            }.toMap()
        }.orEmpty()
        if (installedQuran == null) installedAyahCounts = emptyMap()
        v11ContentPackage = withContext(Dispatchers.IO) {
            runCatching {
                val appContext = context.applicationContext
                val repository = LocalContentRepository(appContext)
                fun findInstalledV11(): ContentPackage? {
                    val current = repository.current()
                        ?.takeIf { it.contentVersion == "encyclopedia-matrix-draft" }
                    return current ?: repository.stagedRevisions()
                        .filter { it.contentVersion == "encyclopedia-matrix-draft" }
                        .maxByOrNull { it.batch.revision }
                }

                // The V11 JSON is bundled with the app, but a fresh install may not
                // yet have its converted ContentPackage in local storage. Import and
                // stage the authoritative asset on first use instead of showing
                // "V11 not found" in the Daily Plan editor.
                findInstalledV11() ?: run {
                    val sourceJson = appContext.assets.open("content/azkar-encyclopedia-v11.source.json")
                        .bufferedReader(Charsets.UTF_8)
                        .use { it.readText() }
                    val imported = AzkarEncyclopediaJsonImporter.importDraft(
                        sourceJson,
                        batchId = "v11-encyclopedia-source"
                    )
                    repository.installAuthoritativeDraft(imported)
                    findInstalledV11()
                }
            }.onFailure { error ->
                android.util.Log.e("DailyPlanV2", "Unable to load bundled V11 encyclopedia source", error)
            }.getOrNull()
        }
    }
    val progressStore = remember(context) { DailyPlanDateProgressStore(context.applicationContext) }
    val dhikrProgressStore = remember(context) { DailyPlanDhikrProgressStore(context.applicationContext) }
    // Index V11 content and display placements once. The plan can contain many
    // items; repeated firstOrNull scans during composition made scrolling costly.
    // V13 is the sole authoring source. V11 maps remain read-only compatibility
    // for already-saved plan entries whose placement IDs predate V12.
    val officialDhikrById = remember(officialSourcePackage) {
        officialSourcePackage?.dhikr?.associateBy { it.id }.orEmpty()
    }
    val officialPlacementById = remember(officialSourcePackage) {
        officialSourcePackage?.placements?.associateBy { it.id }.orEmpty()
    }
    val officialPrimaryPlacementByDhikrId = remember(officialSourcePackage) {
        officialSourcePackage?.placements
            ?.groupBy { it.dhikrId }
            ?.mapValues { (_, placements) -> placements.first() }
            .orEmpty()
    }
    val v11DhikrById = remember(v11ContentPackage) {
        v11ContentPackage?.dhikr?.associateBy { it.id }.orEmpty()
    }
    val v11PlacementById = remember(v11ContentPackage) {
        v11ContentPackage?.placements?.associateBy { it.id }.orEmpty()
    }
    val v11PrimaryPlacementByDhikrId = remember(v11ContentPackage) {
        v11ContentPackage?.placements
            ?.groupBy { it.dhikrId }
            ?.mapValues { (_, placements) -> placements.first() }
            .orEmpty()
    }
    val adhkarOptionsById = remember(adhkarOptions) { adhkarOptions.associateBy { it.id } }
    val adhkarOptionsByCanonicalId = remember(adhkarOptions) { adhkarOptions.associateBy { it.canonicalDhikrId } }
    val expandedPlanAdhkarGroups = remember { mutableStateMapOf<String, Boolean>() }
    var pendingAdhkarGroupReset by remember { mutableStateOf<Triple<LocalDate, String?, List<String>>?>(null) }
    LaunchedEffect(selectedWorkspace, source) {
        // Every entry into the View workspace and every source/date refresh starts with all adhkar groups collapsed.
        if (selectedWorkspace == DailyPlanV2Workspace.VIEW) expandedPlanAdhkarGroups.clear()
    }
    val adhkarRuleDragCenters = remember { mutableStateMapOf<String, Float>() }
    val quranDragCenters = remember { mutableStateMapOf<String, Float>() }
    val prayerGoalDragCenters = remember { mutableStateMapOf<String, Float>() }
    val prayerProgressStore = remember(context) { DailyPlanV2PrayerProgressStore(context.applicationContext) }
    val prayerPreferencesRepository = remember(context) {
        SharedPreferencesPrayerRoutinePreferencesRepository(context.applicationContext)
    }
    val prayerRoutineRepository = remember(context) {
        DailyPlanPrayerRoutineRepository(
            DailyPlanRuleStore(context.applicationContext),
            DailyPlanClosureStore(context.applicationContext),
            prayerPreferencesRepository
        )
    }
    var prayerPreferences by remember(context) {
        mutableStateOf(runCatching { prayerPreferencesRepository.load() }.getOrDefault(PrayerRoutinePreferences()))
    }
    var prayerDefaultsReadyDate by remember { mutableStateOf<LocalDate?>(null) }
    var showPrayerSettings by remember { mutableStateOf(false) }
    var showPrayerGoalEditor by remember { mutableStateOf(false) }
    var prayerGoalInitialRoutine by remember { mutableStateOf(false) }
    var pendingDeletePrayerGoal by remember { mutableStateOf<ProjectedPlanItem?>(null) }
    var editingPrayerGoal by remember { mutableStateOf<ProjectedPlanItem?>(null) }
    val prayerGoalRuleRepository = remember(context) {
        DailyPlanPrayerGoalRuleRepository(DailyPlanRuleStore(context.applicationContext), DailyPlanClosureStore(context.applicationContext))
    }
    var mutationError by remember(source) { mutableStateOf<String?>(null) }
    val openV2Date = if (loading) null else source?.date
    LaunchedEffect(openV2Date) {
        // Resolve/seed once per date. The one-time refresh below temporarily sets
        // openV2Date to null while the parent reloads the projection; do not clear
        // this guard during that loading gap or the effect will seed + refresh forever.
        if (openV2Date != null && prayerDefaultsReadyDate != openV2Date) {
            runCatching {
                withContext(Dispatchers.IO) { prayerRoutineRepository.ensureDefaults(openV2Date) }
            }.onSuccess {
                prayerPreferences = prayerPreferencesRepository.load()
                prayerDefaultsReadyDate = openV2Date
                onQuranRuleChanged()
            }.onFailure {
                mutationError = it.message ?: "تعذر تهيئة مهام الصلاة الافتراضية."
            }
        }
    }
    val visiblePrayerItemIds = remember(prayerPreferences) {
        prayerRoutineRepository.visibleDefaultItems(prayerPreferences).map { it.id }.toSet()
    }
    val quranRuleRepository = remember(context) {
        DailyPlanQuranRuleRepository(
            DailyPlanRuleStore(context.applicationContext),
            DailyPlanClosureStore(context.applicationContext)
        )
    }
    var showQuranEditor by remember { mutableStateOf(false) }
    val createdQuranItems = remember(source, contentRevision) {
        runCatching {
            val bundle = DailyPlanRuleStore(context.applicationContext).load()
            val routineItems = bundle.routines.flatMap { rule ->
                rule.items.filter { it.axis == PlanAxis.QURAN }.map { item -> item to "جدول متكرر" }
            }
            val scheduledItems = bundle.scheduledRules.flatMap { rule ->
                rule.items.filter { it.axis == PlanAxis.QURAN }.map { item -> item to "مرة واحدة" }
            }
            (routineItems + scheduledItems).distinctBy { it.first.id }
        }.getOrDefault(emptyList())
    }
    var quranInitialRoutine by remember { mutableStateOf(false) }
    var editingQuranItem by remember { mutableStateOf<ProjectedPlanItem?>(null) }
    var pendingDeleteQuranRule by remember { mutableStateOf<ProjectedPlanItem?>(null) }
    var showCloseConfirmation by remember { mutableStateOf(false) }
    val v2ClosureCoordinator = remember(context) {
        ai.bfb.azkar.data.dailyplan.DailyPlanV2ClosureCoordinator(
            context.applicationContext,
            resolveAdhkarTarget = resolveAdhkarTargetForClosure
        )
    }
    var showAdhkarEditor by remember { mutableStateOf(false) }
    var adhkarEditorSession by remember { mutableIntStateOf(0) }
    var pendingDeleteAdhkar by remember { mutableStateOf<ProjectedPlanItem?>(null) }
    var pendingDeleteLegacyAdhkarGroup by remember { mutableStateOf<List<ProjectedPlanItem>?>(null) }
    var editingAdhkar by remember { mutableStateOf<ProjectedPlanItem?>(null) }
    var adhkarInitialRoutine by remember { mutableStateOf(true) }
    val adhkarRuleRepository = remember(context) {
        DailyPlanAdhkarRuleRepository(DailyPlanRuleStore(context.applicationContext), DailyPlanClosureStore(context.applicationContext))
    }
    val adhkarAuthoringRepository = remember(context) {
        DailyPlanRuleAuthoringRepository(
            DailyPlanRuleStore(context.applicationContext),
            DailyPlanClosureStore(context.applicationContext)
        )
    }
    val appointmentRuleStore = remember(context) { DailyPlanRuleStore(context.applicationContext) }
    val appointmentBundle = remember(context, appointmentRevision, contentRevision) { appointmentRuleStore.load() }
    val appointmentEntries = remember(appointmentBundle, operationalToday) {
        buildList {
            appointmentBundle.routines.forEach { rule ->
                val activeUntil = rule.activeUntil
                if (activeUntil == null || activeUntil >= operationalToday) {
                    rule.items.filter { it.axis == PlanAxis.ADHKAR }.forEach { item ->
                        add(MyAppointmentEntry(
                            ruleId = rule.id,
                            item = item,
                            placement = rule.placement,
                            recurrence = rule.recurrence,
                            origin = PlanRuleOrigin.ROUTINE,
                            enabled = rule.enabled,
                            occursToday = rule.appliesOn(operationalToday),
                            activeFrom = rule.activeFrom,
                            activeUntil = rule.activeUntil
                        ))
                    }
                }
            }
            appointmentBundle.scheduledRules.forEach { rule ->
                val futureOrCurrent = when (val recurrence = rule.recurrence) {
                    is PlanRecurrence.Once -> recurrence.date >= operationalToday
                    else -> rule.activeUntil?.let { it >= operationalToday } ?: true
                }
                if (futureOrCurrent) {
                    rule.items.filter { it.axis == PlanAxis.ADHKAR }.forEach { item ->
                        add(MyAppointmentEntry(
                            ruleId = rule.id,
                            item = item,
                            placement = rule.placement,
                            recurrence = rule.recurrence,
                            origin = PlanRuleOrigin.SCHEDULED,
                            enabled = rule.enabled,
                            occursToday = rule.appliesOn(operationalToday),
                            activeFrom = rule.activeFrom,
                            activeUntil = rule.activeUntil
                        ))
                    }
                }
            }
        }.sortedWith(compareBy<MyAppointmentEntry>({ !it.enabled }, { it.item.scheduledAt ?: "99:99" }, { it.item.title }))
    }
    fun mutateAppointment(entry: MyAppointmentEntry, enabled: Boolean? = null, delete: Boolean = false) {
        runCatching {
            // One-time appointments may be in the future. Lock the appointment's own
            // effective date instead of today's date, and never filter edits by today's
            // active range; otherwise future entries cannot be paused or deleted.
            val mutationDate = (entry.recurrence as? PlanRecurrence.Once)?.date
                ?: entry.activeFrom?.takeIf { it.isAfter(operationalToday) }
                ?: operationalToday
            closureStore.withOpenDate(mutationDate) {
                val current = appointmentRuleStore.load()
                val routines = current.routines.mapNotNull { rule ->
                    if (rule.id != entry.ruleId || rule.items.none { it.id == entry.item.id }) rule
                    else if (delete) {
                        val remaining = rule.items.filterNot { it.id == entry.item.id }
                        if (remaining.isEmpty()) null else rule.copy(items = remaining)
                    } else rule.copy(enabled = enabled ?: rule.enabled)
                }
                val scheduled = current.scheduledRules.mapNotNull { rule ->
                    if (rule.id != entry.ruleId || rule.items.none { it.id == entry.item.id }) rule
                    else if (delete) {
                        val remaining = rule.items.filterNot { it.id == entry.item.id }
                        if (remaining.isEmpty()) null else rule.copy(items = remaining)
                    } else rule.copy(enabled = enabled ?: rule.enabled)
                }
                appointmentRuleStore.save(current.copy(routines = routines, scheduledRules = scheduled))
            }
        }.onSuccess {
            onRetry()
        }.onFailure { failure ->
            mutationError = failure.message ?: "تعذر تحديث الموعد."
        }
    }
    if (showAppointments) {
        MyAppointmentsScreen(
            entries = appointmentEntries,
            selectedDate = operationalToday,
            palette = palette,
            onBack = { onShowAppointmentsChange(false) },
            onAdd = {
                onShowAppointmentsChange(false)
                adhkarInitialRoutine = true
                editingAdhkar = null
                adhkarEditorSession++
                showAdhkarEditor = true
            },
            onEdit = { entry ->
                val origin = entry.origin
                editingAdhkar = ProjectedPlanItem(
                    projectionId = entry.ruleId + ":" + entry.item.id,
                    item = entry.item,
                    placement = entry.placement,
                    origin = origin,
                    sourceRuleId = entry.ruleId
                )
                adhkarInitialRoutine = origin == PlanRuleOrigin.ROUTINE
                onShowAppointmentsChange(false)
                showAdhkarEditor = true
            },
            onToggle = { entry, enabled -> mutateAppointment(entry, enabled = enabled) },
            onDelete = { entry -> mutateAppointment(entry, delete = true) }
        )
    }

    var progress by remember(source) {
        mutableStateOf((source as? DailyPlanDashboardSource.OpenV2)?.progress?.let { snapshot ->
            val date = (source as DailyPlanDashboardSource.OpenV2).date
            snapshot.copy(
                taskProgress = progressStore.loadTaskProgress(date),
                projectedQuranPageProgress = progressStore.loadProjectedQuranPageProgress(date)
            )
        })
    }
    var dailyDhikrCounts by remember(source) {
        mutableStateOf(
            source?.date
                ?.let { runCatching { dhikrProgressStore.load(it).counts }.getOrDefault(emptyMap()) }
                ?: emptyMap()
        )
    }
    var dailyDhikrContextCounts by remember(source) {
        mutableStateOf(
            source?.date
                ?.let { runCatching { dhikrProgressStore.load(it).contextualCounts }.getOrDefault(emptyMap()) }
                ?: emptyMap()
        )
    }
    var dailyDhikrTotals by remember(source) {
        mutableStateOf(
            source?.date
                ?.let { runCatching { dhikrProgressStore.load(it).totalCounts }.getOrDefault(emptyMap()) }
                ?: emptyMap()
        )
    }
    var dailyDhikrContextTotals by remember(source) {
        mutableStateOf(
            source?.date
                ?.let { runCatching { dhikrProgressStore.load(it).contextualTotals }.getOrDefault(emptyMap()) }
                ?: emptyMap()
        )
    }
    var allTimeAdhkarCumulativeTotal by remember { mutableStateOf(0L) }
    var selectedDateAdhkarTotals by remember { mutableStateOf(AchievementUnitsTotal(0L, 0L)) }
    var allTimeAdhkarTotals by remember { mutableStateOf(AchievementUnitsTotal(0L, 0L)) }
    var prayerProgressDay by remember(source) {
        mutableStateOf(
            source?.date
                ?.let { runCatching { prayerProgressStore.load(it) }.getOrDefault(
                    ai.bfb.azkar.domain.prayer.PrayerAccountabilityDay.empty(it)
                ) }
                ?: ai.bfb.azkar.domain.prayer.PrayerAccountabilityDay.empty(LocalDate.now())
        )
    }
    fun refreshProgress(date: java.time.LocalDate) {
        val previous = progress ?: DailyPlanStagedProgressSnapshot(emptyList(), emptyMap())
        progress = previous.copy(
            taskProgress = progressStore.loadTaskProgress(date),
            projectedQuranPageProgress = progressStore.loadProjectedQuranPageProgress(date)
        )
        val dhikrProgress = dhikrProgressStore.load(date)
        dailyDhikrCounts = dhikrProgress.counts
        dailyDhikrContextCounts = dhikrProgress.contextualCounts
        dailyDhikrTotals = dhikrProgress.totalCounts
        dailyDhikrContextTotals = dhikrProgress.contextualTotals
        prayerProgressDay = prayerProgressStore.load(date)
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        color = palette.surface,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth()
                    .shadow(0.dp, RoundedCornerShape(20.dp))
                    .clip(RoundedCornerShape(20.dp))
                    .background(palette.background)
                    .border(1.dp, palette.accent.copy(alpha = 0.18f), RoundedCornerShape(20.dp))
                    .padding(horizontal = 13.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AzkarGlassIconTile(
                    modifier = Modifier.size(52.dp),
                    accent = palette.accent,
                    surface = palette.surface,
                    glow = 0f,
                    enabled = true
                ) {
                    AzkarSemanticIcon(AzkarIconKind.PLAN, tint = palette.accent, modifier = Modifier.size(27.dp))
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("مساحة خطتك اليومية", color = palette.text, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
                    Text("وردك • عبادتك • إنجازك", color = palette.accent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text("أنشئ خطتك وتابع تقدمك بهدوء لكل يوم.", color = palette.muted, fontSize = 10.sp)
                }
            }
            when {
                loading -> Text("جارٍ التحقق من بيانات التاريخ المحدد…", color = palette.muted, fontSize = 11.sp)
                source == null -> Text("لم تكتمل قراءة مصدر الخطة بعد.", color = palette.muted, fontSize = 11.sp)
                else -> {
                    val presentation = remember(source) { DailyPlanDashboardV2Presentation.from(source) }
                    when (presentation) {
                    is DailyPlanDashboardV2Presentation.Open -> {
                        val itemCount = remember(presentation.sections, visiblePrayerItemIds) {
                            presentation.sections.sumOf { section ->
                                section.items.count { projected ->
                                    val item = projected.item
                                    item.axis != PlanAxis.PRAYER ||
                                        !item.id.startsWith("prayer-default-") ||
                                        item.id in visiblePrayerItemIds
                                }
                            }
                        }
                        Text(
                            "${presentation.date.format(DateTimeFormatter.ofPattern("EEEE d MMMM", Locale("ar", "EG")))} • $itemCount عنصر • ${presentation.routineRuleIds.size} قاعدة متكررة • ${presentation.scheduledRuleIds.size} قاعدة مجدولة",
                            color = palette.accent,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        val allAdhkarCumulativeTotal =
                            dailyPlanAllAdhkarCumulativeTotal(dailyDhikrTotals, dailyDhikrContextTotals)
                        LaunchedEffect(presentation.date, operationalToday, contentRevision) {
                            val totals = withContext(Dispatchers.IO) {
                                Triple(
                                    runCatching { dhikrProgressStore.allTimeCumulativeTotal(operationalToday) }.getOrDefault(0L),
                                    runCatching {
                                        achievementRepository.adhkarTotalsForDate(
                                            presentation.date, operationalToday, ZoneId.systemDefault().id
                                        )
                                    }.getOrDefault(AchievementUnitsTotal(0L, 0L)),
                                    runCatching {
                                        achievementRepository.allTimeAdhkarTotals(
                                            operationalToday, ZoneId.systemDefault().id
                                        )
                                    }.getOrDefault(AchievementUnitsTotal(0L, 0L))
                                )
                            }
                            allTimeAdhkarCumulativeTotal = totals.first
                            selectedDateAdhkarTotals = totals.second
                            allTimeAdhkarTotals = totals.third
                        }
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = androidx.compose.ui.graphics.lerp(palette.surface, palette.accent, 0.10f),
                            border = androidx.compose.foundation.BorderStroke(1.dp, palette.accent.copy(alpha = 0.38f)),
                            tonalElevation = 0.dp,
                            shadowElevation = 3.dp
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 11.dp),
                                verticalArrangement = Arrangement.spacedBy(9.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text("تكرارات التاريخ المحدد", color = palette.text, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        Text("الإجمالي التراكمي لكل الأيام", color = palette.muted, fontSize = 10.sp)
                                    }
                                    Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(allAdhkarCumulativeTotal.toString(), color = palette.accent, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
                                        Text(allTimeAdhkarCumulativeTotal.toString(), color = palette.accent, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
                                    }
                                }
                                Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(palette.accent.copy(alpha = 0.16f)))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text("المنجز / المستهدف", color = palette.text, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        Text("مجموع كل الأيام", color = palette.muted, fontSize = 10.sp)
                                    }
                                    Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            "${selectedDateAdhkarTotals.completedUnits} / ${selectedDateAdhkarTotals.targetUnits}",
                                            color = palette.accent, fontSize = 15.sp, fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            "${allTimeAdhkarTotals.completedUnits} / ${allTimeAdhkarTotals.targetUnits}",
                                            color = palette.accent, fontSize = 15.sp, fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                        presentation.legacyFallbackReason?.let { reason ->
                            Text(
                                "تنبيه: بيانات الخطة القديمة محفوظة ولم تُعرض بعد في V2 لعدم اكتمال التحقق من ترحيلها. $reason",
                                color = palette.muted,
                                fontSize = 10.sp
                            )
                        }
                        LaunchedEffect(presentation.date, selectedWorkspace, achievementPeriod) {
                            achievementSummary = if (selectedWorkspace == DailyPlanV2Workspace.ACHIEVEMENT) {
                                withContext(Dispatchers.IO) {
                                    runCatching {
                                        achievementRepository.aggregate(
                                            achievementPeriod,
                                            presentation.date,
                                            operationalToday,
                                            ZoneId.systemDefault().id
                                        )
                                    }.getOrNull()
                                }
                            } else null
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            listOf(
                                DailyPlanV2Workspace.CREATE to "إنشاء",
                                DailyPlanV2Workspace.VIEW to "عرض",
                                DailyPlanV2Workspace.ACHIEVEMENT to "إنجاز"
                            ).forEach { (workspace, label) ->
                                DailyPlanV2SegmentChoice(
                                    modifier = Modifier.weight(1f),
                                    label = label,
                                    selected = selectedWorkspace == workspace,
                                    palette = palette,
                                    onClick = {
                                        selectedWorkspace = workspace
                                        planUiPreferences.edit().putString("workspace", workspace.name).apply()
                                    }
                                )
                            }
                        }
                        Surface(
                            modifier = Modifier.fillMaxWidth()
                                .border(1.dp, palette.accent.copy(alpha = 0.16f), RoundedCornerShape(22.dp)),
                            shape = RoundedCornerShape(22.dp),
                            color = palette.background.copy(alpha = 0.16f),
                            tonalElevation = 0.dp,
                            shadowElevation = 0.dp
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                        if (selectedWorkspace == DailyPlanV2Workspace.CREATE) {
                            val adhkarAccent = dailyPlanAxisAccent(PlanAxis.ADHKAR, palette)
                            val quranAccent = dailyPlanAxisAccent(PlanAxis.QURAN, palette)
                            val prayerAccent = dailyPlanAxisAccent(PlanAxis.PRAYER, palette)
                            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                                if (dailyPlanCreateUsesThreeColumns(maxWidth.value)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        DailyPlanCreateAxisCard(
                                            modifier = Modifier.weight(1f),
                                            palette = palette,
                                            accent = adhkarAccent,
                                            icon = AzkarIconKind.COLLECTIONS,
                                            title = "الأذكار",
                                            description = "اختيار مواضع موثقة من موسوعة V13",
                                            singleActionLabel = "إنشاء مجموعة أذكار",
                                            onSingleAction = { adhkarInitialRoutine = true; editingAdhkar = null; adhkarEditorSession++; showAdhkarEditor = true },
                                            extraAction = {
                                                // Strict V13 source validation can leave the package unavailable;
                                                // surface the importer diagnostic instead of a silent empty selector.
                                                if (officialSourcePackage == null) {
                                                    Text(
                                                        "موسوعة V13 غير متاحة حاليًا؛ إنشاء مجموعات من الموسوعة متوقف. ${contentLoadError.orEmpty()}",
                                                        color = androidx.compose.material3.MaterialTheme.colorScheme.error,
                                                        fontSize = 9.sp
                                                    )
                                                }
                                            }
                                        )
                                        DailyPlanCreateAxisCard(
                                            modifier = Modifier.weight(1f),
                                            palette = palette,
                                            accent = quranAccent,
                                            icon = AzkarIconKind.QURAN,
                                            title = "القرآن الكريم",
                                            description = "سورة أو جزء أو حزب أو نطاق صفحات",
                                            singleActionLabel = "إنشاء مجموعة قرآن",
                                            onSingleAction = { quranInitialRoutine = false; showQuranEditor = true }
                                        )
                                        DailyPlanCreateAxisCard(
                                            modifier = Modifier.weight(1f),
                                            palette = palette,
                                            accent = prayerAccent,
                                            icon = AzkarIconKind.PRAYER,
                                            title = "الصلاة",
                                            description = "أهداف العبادة الخاصة مع إعداد الفروض والسنن",
                                            singleActionLabel = "إنشاء هدف صلاة",
                                            onSingleAction = { prayerGoalInitialRoutine = false; showPrayerGoalEditor = true },
                                            extraAction = {
                                                TextButton(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    enabled = prayerDefaultsReadyDate == presentation.date,
                                                    onClick = { showPrayerSettings = true }
                                                ) {
                                                    Text("إعداد الفروض والسنن", color = prayerAccent, fontSize = 11.sp)
                                                }
                                            }
                                        )
                                    }
                                } else {
                                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        DailyPlanCreateAxisCard(
                                            palette = palette,
                                            accent = adhkarAccent,
                                            icon = AzkarIconKind.COLLECTIONS,
                                            title = "الأذكار",
                                            description = "اختيار مواضع موثقة من موسوعة V13",
                                            singleActionLabel = "إنشاء مجموعة أذكار",
                                            onSingleAction = { adhkarInitialRoutine = true; editingAdhkar = null; adhkarEditorSession++; showAdhkarEditor = true },
                                            extraAction = {
                                                if (officialSourcePackage == null) {
                                                    Text(
                                                        "موسوعة V13 غير متاحة حاليًا؛ إنشاء مجموعات من الموسوعة متوقف. ${contentLoadError.orEmpty()}",
                                                        color = androidx.compose.material3.MaterialTheme.colorScheme.error,
                                                        fontSize = 9.sp
                                                    )
                                                }
                                            }
                                        )
                                        DailyPlanCreateAxisCard(
                                            palette = palette,
                                            accent = quranAccent,
                                            icon = AzkarIconKind.QURAN,
                                            title = "القرآن الكريم",
                                            description = "سورة أو جزء أو حزب أو نطاق صفحات",
                                            singleActionLabel = "إنشاء مجموعة قرآن",
                                            onSingleAction = { quranInitialRoutine = false; showQuranEditor = true }
                                        )
                                        DailyPlanCreateAxisCard(
                                            palette = palette,
                                            accent = prayerAccent,
                                            icon = AzkarIconKind.PRAYER,
                                            title = "الصلاة",
                                            description = "أهداف العبادة الخاصة مع إعداد الفروض والسنن",
                                            singleActionLabel = "إنشاء هدف صلاة",
                                            onSingleAction = { prayerGoalInitialRoutine = false; showPrayerGoalEditor = true },
                                            extraAction = {
                                                TextButton(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    enabled = prayerDefaultsReadyDate == presentation.date,
                                                    onClick = { showPrayerSettings = true }
                                                ) {
                                                    Text("إعداد الفروض والسنن", color = prayerAccent, fontSize = 11.sp)
                                                }
                                            }
                                        )
                                    }
                                }
                            }
                        }
                        if (selectedWorkspace == DailyPlanV2Workspace.VIEW) {
                            if (itemCount == 0) {
                                Text(
                                    "لا توجد قواعد تنطبق على هذا التاريخ. يمكنك إضافة عناصر من مساحة الإنشاء.",
                                    color = palette.muted,
                                    fontSize = 11.sp
                                )
                            } else {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally)
                                ) {
                                    listOf(null to "الكل", PlanAxis.ADHKAR to "الأذكار", PlanAxis.QURAN to "القرآن", PlanAxis.PRAYER to "الصلاة")
                                        .forEach { (axis, label) ->
                                            DailyPlanV2SegmentChoice(
                                                modifier = Modifier.weight(1f),
                                                label = label,
                                                selected = selectedViewAxis == axis,
                                                palette = palette,
                                                onClick = {
                                                     selectedViewAxis = axis
                                                     planUiPreferences.edit().putString("view_axis", axis?.name).apply()
                                                 }
                                            )
                                        }
                                }
                                val hasVisibleAxisItems = remember(presentation.sections, visiblePrayerItemIds, selectedViewAxis) {
                                    presentation.sections.any { section ->
                                        section.items.any { projected ->
                                            val item = projected.item
                                            (item.axis != PlanAxis.PRAYER ||
                                                !item.id.startsWith("prayer-default-") ||
                                                item.id in visiblePrayerItemIds) &&
                                                (selectedViewAxis == null || item.axis == selectedViewAxis)
                                        }
                                    }
                                }
                                if (!hasVisibleAxisItems) {
                                    val axisName = when (selectedViewAxis) {
                                        PlanAxis.ADHKAR -> "الأذكار"
                                        PlanAxis.QURAN -> "القرآن"
                                        PlanAxis.PRAYER -> "الصلاة"
                                        null -> "الخطة"
                                    }
                                    Text("لا توجد عناصر ظاهرة في محور $axisName لهذا التاريخ.", color = palette.muted, fontSize = 11.sp)
                                }
                                presentation.sections.forEach { section ->
                                val visibleSectionItems = remember(section.items, selectedViewAxis, visiblePrayerItemIds) {
                                    section.items.filter { projected ->
                                        val item = projected.item
                                        (item.axis != PlanAxis.PRAYER ||
                                            !item.id.startsWith("prayer-default-") ||
                                            item.id in visiblePrayerItemIds) &&
                                            (selectedViewAxis == null || item.axis == selectedViewAxis)
                                    }
                                }
                                // Pre-index section peers once; avoid repeated O(n) scans from every card.
                                 val prayerGoalPeersByKey = remember(visibleSectionItems) {
    visibleSectionItems
                                         .filter { it.item.axis == PlanAxis.PRAYER && it.item.prayerGoal != null &&
                                             it.sourceRuleId != null && it.origin != PlanRuleOrigin.DATE_OVERRIDE }
                                         .groupBy { it.origin to it.placement }
                                         .mapValues { (_, peers) -> peers.distinctBy { it.sourceRuleId } }
                                     
                                 }
                                 val firstPrayerGoalItemIdByRule = remember(visibleSectionItems) {
    visibleSectionItems
                                         .filter { it.item.prayerGoal != null && it.sourceRuleId != null }
                                         .groupBy { it.sourceRuleId }
                                         .mapValues { (_, items) -> items.first().item.id }
                                     
                                 }
                                 val quranSiblingsByRule = remember(visibleSectionItems) {
    visibleSectionItems
                                         .filter { it.item.axis == PlanAxis.QURAN && it.sourceRuleId != null }
                                         .groupBy { it.sourceRuleId to it.origin }
                                     
                                 }
                                 val quranPeerRulesByKey = remember(visibleSectionItems) {
    visibleSectionItems
                                         .filter { it.item.axis == PlanAxis.QURAN && it.sourceRuleId != null }
                                         .groupBy { it.origin to it.placement }
                                         .mapValues { (_, peers) -> peers.distinctBy { it.sourceRuleId } }
                                     
                                 }
                                 val firstQuranItemIdByRule = remember(visibleSectionItems) {
    quranSiblingsByRule.mapValues { (_, items) -> items.first().item.id }
                                     
                                 }
                                 val ungroupedAdhkarRuleSiblings = remember(visibleSectionItems) {
    visibleSectionItems
                                         .filter { it.item.axis == PlanAxis.ADHKAR && it.item.adhkarGroupId.isNullOrBlank() &&
                                             it.sourceRuleId != null && it.origin != PlanRuleOrigin.DATE_OVERRIDE }
                                         .map { "rule::${it.item.id}" }
                                     
                                 }
                                 val adhkarByRuleDragKey = remember(visibleSectionItems) {
    visibleSectionItems
                                         .filter { it.item.axis == PlanAxis.ADHKAR && it.sourceRuleId != null }
                                         .associateBy { "rule::${it.item.id}" }
                                     
                                 }
                                 if (visibleSectionItems.isNotEmpty()) {
                                    val sectionAxis = visibleSectionItems.firstOrNull()?.item?.axis
                                    val sectionAccent = dailyPlanAxisAccent(sectionAxis, palette)
                                    val sectionPalette = palette.copy(
                                        accent = sectionAccent,
                                        // Keep the user's persisted primary-text choice; axis tint is
                                        // reserved for accents, borders and status markers.
                                        text = ensureContrast(palette.text, listOf(palette.surface), minimum = 4.5)
                                    )
                                    // Each plan placement is presented as a first-class group,
                                    // matching the visual hierarchy of ordinary adhkar groups.
                                    Column(
                                        modifier = Modifier.fillMaxWidth()
                                            .shadow(0.dp, RoundedCornerShape(18.dp))
                                            .clip(RoundedCornerShape(18.dp))
                                            .background(palette.surface)
                                            .border(1.dp, sectionAccent.copy(alpha = 0.42f), RoundedCornerShape(18.dp))
                                            .padding(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(7.dp)
                                    ) {
                                        // Collection-style group header: title, item count and
                                        // completion summary, matching the ordinary adhkar group hierarchy.
                                        val adhkarGroupNames = remember(section.items, userDhikrGroupName, userDhikrGroupMemberIds) {
                                            section.items
                                                .filter { it.item.axis == PlanAxis.ADHKAR && !it.item.adhkarGroupId.isNullOrBlank() }
                                                .groupBy { it.item.adhkarGroupId!! }
                                                .mapValues { (groupId, members) ->
                                                    userDhikrGroupName(groupId)
                                                        ?: if (userDhikrGroupMemberIds(groupId).isNullOrEmpty()) "مجموعة محذوفة"
                                                        else members.first().item.adhkarGroupName ?: "مجموعة أذكار"
                                                }
                                        }
                                        val adhkarMemberIdsByGroup = remember(section.items) {
                                            section.items
                                                .filter { it.item.axis == PlanAxis.ADHKAR && !it.item.adhkarGroupId.isNullOrBlank() && !it.item.canonicalContentId.isNullOrBlank() }
                                                .groupBy { it.item.adhkarGroupId }
                                                .mapValues { (_, members) -> members.mapNotNull { it.item.canonicalContentId }.distinct() }
                                        }
                                        val adhkarGroupOrder = remember(section.items) {
                                            section.items.mapNotNull { it.item.adhkarGroupId }.distinct()
                                                .withIndex().associate { it.value to it.index }
                                        }
                                        val adhkarMembershipOrder = remember(adhkarMemberIdsByGroup) {
                                            adhkarMemberIdsByGroup.mapValues { (_, ids) -> ids.withIndex().associate { it.value to it.index } }
                                        }
                                        val adhkarItemsByPlanGroup = remember(visibleSectionItems, adhkarGroupOrder) {
                                            visibleSectionItems
                                                .filter { projected ->
                                                    projected.item.axis == PlanAxis.ADHKAR &&
                                                        !projected.item.adhkarGroupId.isNullOrBlank() &&
                                                        !projected.item.canonicalContentId.isNullOrBlank()
                                                }
                                                .groupBy { it.item.adhkarGroupId to it.item.adhkarProgressContextId }
                                                .toList()
                                                .sortedBy { (groupKey, _) -> adhkarGroupOrder[groupKey.first] ?: Int.MAX_VALUE }
                                        }
                                        if (adhkarItemsByPlanGroup.isNotEmpty() || visibleSectionItems.any { projected -> projected.item.axis == PlanAxis.ADHKAR && projected.item.adhkarGroupId.isNullOrBlank() && (projected.item.canonicalContentId != null || projected.item.sourcePlacementId != null) }) {
                                            Column(
                                                modifier = Modifier.fillMaxWidth(),
                                                verticalArrangement = Arrangement.spacedBy(4.dp),
                                                horizontalAlignment = Alignment.End
                                            ) {
                                                adhkarItemsByPlanGroup.forEachIndexed { groupIndex, (groupKey, unsortedGroupItems) ->
                                                    val planGroupId = groupKey.first
                                                    val progressContextId = groupKey.second
                                                    val persistedGroupItems = remember(unsortedGroupItems, adhkarMembershipOrder, planGroupId) {
                                                        unsortedGroupItems.sortedBy { projected ->
                                                            val canonicalId = projected.item.canonicalContentId
                                                            canonicalId?.let { adhkarMembershipOrder[planGroupId]?.get(it) } ?: Int.MAX_VALUE
                                                        }
                                                    }
                                                    val savedUserGroupMemberIds = planGroupId?.let(userDhikrGroupMemberIds)
                                                    // Resolve linked membership from the live central manager, not the
                                                    // stale member snapshot stored when this plan link was first created.
                                                    val groupItems = if (savedUserGroupMemberIds == null) {
                                                        persistedGroupItems
                                                    } else {
                                                        val managedGroupId = requireNotNull(planGroupId)
                                                        val persistedByCanonicalId = persistedGroupItems
                                                            .mapNotNull { item -> item.item.canonicalContentId?.let { it to item } }
                                                            .toMap()
                                                        val template = persistedGroupItems.firstOrNull()
                                                        savedUserGroupMemberIds.distinct().mapNotNull { canonicalId ->
                                                            persistedByCanonicalId[canonicalId] ?: run {
                                                                val base = template ?: return@mapNotNull null
                                                                val dhikr = adhkarOptionsByCanonicalId[canonicalId] ?: return@mapNotNull null
                                                                val placement = officialPrimaryPlacementByDhikrId[canonicalId]
                                                                    ?: v11PrimaryPlacementByDhikrId[canonicalId]
                                                                    ?: personalDhikrPlacement(dhikr, 1)
                                                                val target = resolveAdhkarTarget(
                                                                    placement.id, managedGroupId,
                                                                    placement.repetition.defaultCount ?: 1
                                                                ).coerceAtLeast(1)
                                                                val currentGroupName = userDhikrGroupName(managedGroupId)
                                                                    ?: base.item.adhkarGroupName ?: "مجموعة أذكار"
                                                                val dynamicItem = PlanItem(
                                                                    id = "managed-group-member:$planGroupId:$canonicalId",
                                                                    axis = PlanAxis.ADHKAR,
                                                                    title = dhikr.title.ifBlank { dhikr.text.take(80).ifBlank { "ذكر" } },
                                                                    canonicalContentId = canonicalId,
                                                                    target = target,
                                                                    scheduledAt = base.item.scheduledAt,
                                                                    sourcePlacementId = placement.id,
                                                                    adhkarGroupId = managedGroupId,
                                                                    adhkarProgressContextId = progressContextId ?: managedGroupId,
                                                                    adhkarGroupName = currentGroupName
                                                                )
                                                                base.copy(
                                                                    projectionId = "${base.projectionId}:current:$canonicalId",
                                                                    item = dynamicItem
                                                                )
                                                            }
                                                        }
                                                    }
                                                    val expandedGroupKey = (planGroupId.orEmpty() + "|" + (progressContextId ?: ""))
                                                    val groupMemberIdsForCard = groupItems
                                                        .mapNotNull { it.item.canonicalContentId }.distinct()
                                                    val savedTargetsByDhikrId = groupItems.mapNotNull { projected ->
                                                        projected.item.canonicalContentId?.let { it to projected.item.target.coerceAtLeast(1) }
                                                    }.toMap()
                                                    val groupTargetByDhikrId = groupMemberIdsForCard.associateWith { canonicalId ->
                                                        savedTargetsByDhikrId[canonicalId]
                                                            ?: officialPrimaryPlacementByDhikrId[canonicalId]?.repetition?.defaultCount
                                                            ?: v11PrimaryPlacementByDhikrId[canonicalId]?.repetition?.defaultCount
                                                            ?: 1
                                                    }
                                                    val groupCompletedForCard = groupMemberIdsForCard.count { dhikrId ->
                                                        val progressContext = progressContextId ?: planGroupId
                                                        val current = progressContext?.let { contextId ->
                                                            dailyDhikrContextCounts[DailyPlanDhikrProgress.contextKey(dhikrId, contextId)] ?: 0
                                                        } ?: (dailyDhikrCounts[dhikrId] ?: 0)
                                                        current >= (groupTargetByDhikrId[dhikrId] ?: 1)
                                                    }
                                                    val groupCumulativeTotal = groupMemberIdsForCard.sumOf { dhikrId ->
                                                        val contextId = progressContextId ?: planGroupId
                                                        contextId?.let { dailyDhikrContextTotals[DailyPlanDhikrProgress.contextKey(dhikrId, it)] ?: 0 }
                                                            ?: (dailyDhikrTotals[dhikrId] ?: 0)
                                                    }
                                                    val groupPercentForCard = if (groupMemberIdsForCard.isEmpty()) 0 else
                                                        (groupCompletedForCard * 100 / groupMemberIdsForCard.size).coerceIn(0, 100)
                                                    Surface(
                                                        color = androidx.compose.ui.graphics.lerp(palette.surface, sectionAccent, 0.11f),
                                                        shape = RoundedCornerShape(16.dp),
                                                        modifier = Modifier.fillMaxWidth()
                                                            .border(1.3.dp, sectionAccent.copy(alpha = 0.42f), RoundedCornerShape(16.dp)),
                                                        tonalElevation = 0.dp,
                                                        shadowElevation = 5.dp
                                                    ) {
                                                        Column(
                                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                                            verticalArrangement = Arrangement.spacedBy(5.dp)
                                                        ) {
                                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                                Column(
                                                                    modifier = Modifier.weight(1f),
                                                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                                                ) {
                                                                    Text(
                                                                        planGroupId?.let { adhkarGroupNames[it] ?: "مجموعة محفوظة" }
                                                                            ?: placementLabel(section.placement),
                                                                        color = sectionAccent,
                                                                        fontSize = 15.sp,
                                                                        fontWeight = FontWeight.Bold,
                                                                        maxLines = 2,
                                                                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                                                    )
                                                                    Text(
                                                                        "${groupMemberIdsForCard.size} ذكر • ${groupCompletedForCard} مكتمل • التراكمي ${groupCumulativeTotal}",
                                                                        color = palette.muted,
                                                                        fontSize = 10.sp
                                                                    )
                                                                }
                                                                Text(
                                                                    if (groupMemberIdsForCard.isEmpty()) "—" else "${groupPercentForCard}%",
                                                                    color = sectionAccent,
                                                                    fontSize = 12.sp,
                                                                    fontWeight = FontWeight.Bold
                                                                )

                                                            }
                                                            androidx.compose.material3.LinearProgressIndicator(
                                                                progress = { if (groupMemberIdsForCard.isEmpty()) 0f else groupCompletedForCard.toFloat() / groupMemberIdsForCard.size.toFloat() },
                                                                modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(4.dp)),
                                                                color = sectionAccent,
                                                                trackColor = sectionAccent.copy(alpha = 0.12f)
                                                            )
                                                            // Collapsed groups still expose each member's cumulative total without revealing its text.
                                                            Column(
                                                                modifier = Modifier.fillMaxWidth(),
                                                                verticalArrangement = Arrangement.spacedBy(2.dp)
                                                            ) {
                                                                if (expandedPlanAdhkarGroups[expandedGroupKey] == true) groupItems.forEach { member ->
                                                                    val memberId = member.item.canonicalContentId
                                                                    val memberContext = member.item.adhkarProgressContextId?.takeIf { it.isNotBlank() }
                                                                    val memberCumulative = if (!memberId.isNullOrBlank() && memberContext != null) {
                                                                        dailyDhikrContextTotals[DailyPlanDhikrProgress.contextKey(memberId, memberContext)] ?: 0
                                                                    } else if (!memberId.isNullOrBlank()) {
                                                                        dailyDhikrTotals[memberId] ?: 0
                                                                    } else 0
                                                                    val memberTitle = memberId?.let { adhkarOptionsByCanonicalId[it]?.title }
                                                                        ?.takeIf { it.isNotBlank() } ?: member.item.title
                                                                    Row(
                                                                        modifier = Modifier.fillMaxWidth(),
                                                                        verticalAlignment = Alignment.CenterVertically,
                                                                        horizontalArrangement = Arrangement.SpaceBetween
                                                                    ) {
                                                                        Text(
                                                                            memberTitle,
                                                                            modifier = Modifier.weight(1f),
                                                                            color = palette.text,
                                                                            fontSize = 10.sp,
                                                                            maxLines = 1,
                                                                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                                                        )
                                                                        Text(
                                                                            "التراكمي $memberCumulative",
                                                                            color = sectionAccent,
                                                                            fontSize = 10.sp,
                                                                            fontWeight = FontWeight.SemiBold
                                                                        )
                                                                    }
                                                                }
                                                            }
                                                            TextButton(onClick = { pendingAdhkarGroupReset = Triple(presentation.date, progressContextId, groupMemberIdsForCard) }, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)) { Text("تصفير المجموعة", fontSize = 10.sp, color = palette.muted) }
                                                            if (expandedPlanAdhkarGroups[expandedGroupKey] == true) {
                                                                Column(
                                                                    modifier = Modifier.fillMaxWidth(),
                                                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                                                ) {
                                                                    if (groupItems.isEmpty()) {
                                                                        Text(
                                                                            "المجموعة فارغة أو لم تعد موجودة. راجع مركز إدارة المجموعات والأذكار.",
                                                                            color = palette.muted,
                                                                            fontSize = 11.sp
                                                                        )
                                                                    } else groupItems.forEach { projected ->
                                                                        val canonicalId = projected.item.canonicalContentId
                                                                        val dhikr = canonicalId?.let { adhkarOptionsByCanonicalId[it] }
                                                                        Column(
                                                                            // Keep all member previews inside the one parent group card.
                                                                            modifier = Modifier.fillMaxWidth()
                                                                        ) {
                                                                            Column(
                                                                                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 9.dp),
                                                                                verticalArrangement = Arrangement.spacedBy(4.dp),
                                                                                horizontalAlignment = Alignment.End
                                                                            ) {
                                                                                Text(
                                                                                    dhikr?.title ?: projected.item.title,
                                                                                    color = palette.text,
                                                                                    fontSize = 13.sp,
                                                                                    fontWeight = FontWeight.SemiBold,
                                                                                    textAlign = TextAlign.End
                                                                                )
                                                                                if (!dhikr?.text.isNullOrBlank()) {
                                                                                    Text(
                                                                                        dhikr?.text.orEmpty(),
                                                                                        color = palette.adhkarText,
                                                                                        fontSize = 13.sp,
                                                                                        textAlign = TextAlign.End,
                                                                                        maxLines = 4,
                                                                                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                                                                    )
                                                                                }
                                                                                val target = projected.item.target.coerceAtLeast(1)
                                                                                val dhikrId = canonicalId
                                                                                val progressContext = projected.item.adhkarProgressContextId
                                                                                    ?.takeIf { it.isNotBlank() }
                                                                                val achieved = if (progressContext != null && !dhikrId.isNullOrBlank()) {
                                                                                    dailyDhikrContextCounts[
                                                                                        DailyPlanDhikrProgress.contextKey(dhikrId, progressContext)
                                                                                    ] ?: 0
                                                                                } else if (!dhikrId.isNullOrBlank()) {
                                                                                    dailyDhikrCounts[dhikrId] ?: 0
                                                                                } else 0
                                                                                val cumulative = if (progressContext != null && !dhikrId.isNullOrBlank()) {
                                                                                    dailyDhikrContextTotals[DailyPlanDhikrProgress.contextKey(dhikrId, progressContext)] ?: 0
                                                                                } else if (!dhikrId.isNullOrBlank()) dailyDhikrTotals[dhikrId] ?: 0 else 0
                                                                                Row(
                                                                                    modifier = Modifier.fillMaxWidth(),
                                                                                    verticalAlignment = Alignment.CenterVertically,
                                                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                                                ) {
                                                                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                                                                        if (target >= 100 && achieved < target && !dhikrId.isNullOrBlank()) {
                                                                                            TextButton(onClick = {
                                                                                                runCatching {
                                                                                                    dhikrProgressStore.apply(presentation.date, requireNotNull(dhikrId), UUID.randomUUID().toString(), DailyPlanDhikrProgressStore.Action.SET, requestedCount = target, contextId = progressContext)
                                                                                                    refreshProgress(presentation.date)
                                                                                                }.onFailure { mutationError = it.message ?: "تعذر إكمال هدف الذكر." }
                                                                                            }, contentPadding = PaddingValues(horizontal = 7.dp, vertical = 0.dp)) {
                                                                                                Text("إتمام", color = palette.accent, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                                                                            }
                                                                                        }
                                                                                        TextButton(
                                                                                            enabled = achieved > 0 && !dhikrId.isNullOrBlank(),
                                                                                            onClick = {
                                                                                                runCatching {
                                                                                                    dhikrProgressStore.apply(
                                                                                                        presentation.date,
                                                                                                        requireNotNull(dhikrId),
                                                                                                        UUID.randomUUID().toString(),
                                                                                                        DailyPlanDhikrProgressStore.Action.DECREMENT,
                                                                                                        contextId = progressContext
                                                                                                    )
                                                                                                    refreshProgress(presentation.date)
                                                                                                }.onFailure {
                                                                                                    mutationError = it.message ?: "تعذر تقليل تكرارات الذكر."
                                                                                                }
                                                                                            },
                                                                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                                                                                        ) {
                                                                                            Text("−", color = palette.accent, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                                                                        }
                                                                                        TextButton(
                                                                                            enabled = !dhikrId.isNullOrBlank() && achieved < target,
                                                                                            onClick = {
                                                                                                runCatching {
                                                                                                    dhikrProgressStore.apply(
                                                                                                        presentation.date,
                                                                                                        requireNotNull(dhikrId),
                                                                                                        UUID.randomUUID().toString(),
                                                                                                        DailyPlanDhikrProgressStore.Action.INCREMENT,
                                                                                                        contextId = progressContext
                                                                                                    )
                                                                                                    refreshProgress(presentation.date)
                                                                                                }.onFailure {
                                                                                                    mutationError = it.message ?: "تعذر زيادة تكرارات الذكر."
                                                                                                }
                                                                                            },
                                                                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                                                                                        ) {
                                                                                            Text("+", color = palette.accent, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                                                                        }
                                                                                    }
                                                                                    Text(
                                                                                        "الهدف $target • المنجز $achieved • التراكمي $cumulative",
                                                                                        color = if (achieved >= target) palette.success else palette.muted,
                                                                                        fontSize = 10.sp,
                                                                                        fontWeight = FontWeight.SemiBold
                                                                                    )
                                                                                }
                                                                            }
                                                                        }
                                                                    }
                                                                }
                                                            }
                                                            Row(
                                                                modifier = Modifier.fillMaxWidth(),
                                                                horizontalArrangement = Arrangement.End
                                                            ) {
                                                                TextButton(
                                                                    onClick = {
                                                                        expandedPlanAdhkarGroups[expandedGroupKey] =
                                                                            expandedPlanAdhkarGroups[expandedGroupKey] != true
                                                                    },
                                                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                                                                ) {
                                                                    Text(
                                                                        if (expandedPlanAdhkarGroups[expandedGroupKey] == true) "طي الأذكار" else "عرض الأذكار",
                                                                        fontSize = 10.sp,
                                                                        color = sectionAccent
                                                                    )
                                                                }
                                                                TextButton(
                                                                    onClick = {
                                                                        val placementIds = groupMemberIdsForCard
                                                                        val targetMap = groupTargetByDhikrId
                                                                        onOpenAdhkar(
                                                                            placementIds,
                                                                            targetMap,
                                                                            presentation.date,
                                                                            planGroupId?.let { adhkarGroupNames[it] ?: "مجموعة محفوظة" } ?: placementLabel(section.placement),
                                                                            planGroupId,
                                                                            progressContextId ?: planGroupId,
                                                                            groupItems.map { it.item.id }
                                                                        )
                                                                    },
                                                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                                                                ) {
                                                                    Text("فتح المجموعة", fontSize = 10.sp, color = sectionAccent)
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        } else {
                                            Text(
                                                "لا توجد مجموعات أذكار في الخطة بعد. أنشئ مجموعة جديدة من قسم الإنشاء.",
                                                color = palette.muted,
                                                fontSize = 10.sp,
                                                textAlign = TextAlign.End,
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                        }
                                        val directAdhkarItems = visibleSectionItems
                                            .filter { projected ->
                                                projected.item.axis == PlanAxis.ADHKAR &&
                                                    projected.item.adhkarGroupId.isNullOrBlank() &&
                                                    (projected.item.canonicalContentId != null || projected.item.sourcePlacementId != null)
                                            }

                                        if (directAdhkarItems.isNotEmpty()) {
                                            val directGroups = directAdhkarItems.groupBy {
                                                listOf(
                                                    it.placement.name,
                                                    it.item.adhkarProgressContextId.orEmpty(),
                                                    it.origin.name,
                                                    it.item.adhkarGroupId.orEmpty(),
                                                    it.item.adhkarGroupName.orEmpty().trim()
                                                ).joinToString("|")
                                            }
                                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                                directGroups.forEach { (legacyGroupIdentity, rawEntries) ->
                                                    val entries = rawEntries.distinctBy { projected ->
                                                        projected.item.canonicalContentId
                                                            ?: projected.item.sourcePlacementId?.let { placementId ->
                                                                (officialPlacementById[placementId] ?: v11PlacementById[placementId])?.dhikrId
                                                            }
                                                            ?: projected.item.id
                                                    }
                                                    val memberIds = entries.mapNotNull { projected ->
                                                        projected.item.canonicalContentId
                                                            ?: projected.item.sourcePlacementId?.let { placementId ->
                                                                (officialPlacementById[placementId] ?: v11PlacementById[placementId])?.dhikrId
                                                            }
                                                    }.distinct()
                                                    if (memberIds.isNotEmpty()) {
                                                        val first = entries.first()
                                                        val groupTitle = first.item.adhkarGroupName ?: placementLabel(first.placement)
                                                        val legacyGroupKey = "legacy|$legacyGroupIdentity"
                                                        val isExpanded = expandedPlanAdhkarGroups[legacyGroupKey] == true
                                                        val targetMap = entries.mapNotNull { projected ->
                                                            projected.item.canonicalContentId?.let { it to projected.item.target.coerceAtLeast(1) }
                                                        }.toMap()
                                                        val contextId = entries.mapNotNull { it.item.adhkarProgressContextId }
                                                            .distinct().singleOrNull() ?: first.item.adhkarGroupId
                                                        Surface(
                                                            color = androidx.compose.ui.graphics.lerp(palette.surface, sectionAccent, 0.11f),
                                                            shape = RoundedCornerShape(14.dp),
                                                            modifier = Modifier.fillMaxWidth()
                                                                .border(1.dp, sectionAccent.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                                                        ) {
                                                            Column(
                                                                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 9.dp),
                                                                verticalArrangement = Arrangement.spacedBy(5.dp)
                                                            ) {
                                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                                                        Text(groupTitle, color = sectionAccent, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                                                        Text("${memberIds.size} أذكار • ${if (isExpanded) "المحتوى ظاهر" else "المحتوى مطوي"}", color = palette.muted, fontSize = 10.sp)
                                                                    }
                                                                    TextButton(onClick = { pendingDeleteLegacyAdhkarGroup = entries }) {
                                                                        Text("حذف المجموعة القديمة", color = androidx.compose.material3.MaterialTheme.colorScheme.error, fontSize = 10.sp)
                                                                    }
                                                                    TextButton(onClick = {
                                                                        expandedPlanAdhkarGroups[legacyGroupKey] = !isExpanded
                                                                    }) { Text(if (isExpanded) "طي" else "عرض", color = sectionAccent, fontSize = 11.sp) }
                                                                    TextButton(onClick = {
                                                                        onOpenAdhkar(
                                                                            memberIds,
                                                                            targetMap,
                                                                            presentation.date,
                                                                            groupTitle,
                                                                            first.item.adhkarGroupId,
                                                                            contextId,
                                                                            entries.map { it.item.id }
                                                                        )
                                                                    }) { Text("فتح", color = sectionAccent, fontSize = 11.sp) }
                                                                }
                                                                if (isExpanded) {
                                                                    entries.forEach { entry ->
                                                                        Text(
                                                                            entry.item.title,
                                                                            color = palette.text,
                                                                            fontSize = 11.sp,
                                                                            modifier = Modifier.fillMaxWidth().padding(start = 8.dp)
                                                                        )
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                        visibleSectionItems
                                            .filterNot { projected -> projected.item.axis == PlanAxis.ADHKAR }
                                            .forEach { projected ->
                                            val item = projected.item
                                            val progressId = projected.projectionId
                                            val saved = progress?.taskProgress?.get(progressId)
                                            val legacyPresentation = DailyPlanLegacyPresentationAdapter.from(item)
                                            val memberIds = legacyPresentation.adhkarMemberIds
                                            val prayerGoal = item.prayerGoal
                                            val quranTarget = legacyPresentation.quranTarget
                                            val quranTargetKind = quranTarget?.kind?.name
                                            val quranTargetReference = quranTarget?.reference
                                            val quranTargetDescription = when (quranTargetKind) {
                                                "SURAH" -> {
                                                    val number = quranTargetReference?.toIntOrNull()
                                                    val name = number?.let(installedSurahNames::get)
                                                    if (name != null) "سورة $name" else "السورة ${quranTargetReference.orEmpty()}"
                                                }
                                                "JUZ" -> {
                                                    val number = quranTargetReference?.toIntOrNull()
                                                    number?.let(installedJuzLabels::get) ?: "الجزء ${quranTargetReference.orEmpty()}"
                                                }
                                                "HIZB" -> {
                                                    val number = quranTargetReference?.toIntOrNull()
                                                    number?.let(installedHizbLabels::get) ?: "الحزب ${quranTargetReference.orEmpty()}"
                                                }
                                                "PAGES" -> "الصفحات ${quranTargetReference.orEmpty().replace("-", "–")}"
                                                else -> null
                                            }
                                            val hasTrustedQuranTarget = quranTarget != null
                                            Column(
                                                modifier = Modifier.fillMaxWidth()
                                                    .then(
                                                        if (item.axis == PlanAxis.QURAN && hasTrustedQuranTarget) {
                                                            Modifier.clickable {
                                                                lastOpenedQuranProjectionId = progressId
                                                                planUiPreferences.edit().putString("last_opened_quran_projection", progressId).apply()
                                                                onOpenQuran(projected, presentation.date)
                                                            }
                                                        } else Modifier
                                                    )
                                                    .shadow(if (item.axis == PlanAxis.QURAN) 7.dp else 3.dp, RoundedCornerShape(18.dp))
                                                    .clip(RoundedCornerShape(18.dp))
                                                    .background(
                                                        androidx.compose.ui.graphics.lerp(
                                                            sectionPalette.surface,
                                                            sectionAccent,
                                                            if (item.axis == PlanAxis.QURAN) 0.15f else 0.085f
                                                        )
                                                    )
                                                    .border(
                                                        if (item.axis == PlanAxis.QURAN) 2.dp else 1.dp,
                                                        sectionAccent.copy(
                                                            alpha = if (item.axis == PlanAxis.QURAN && lastOpenedQuranProjectionId == progressId) 0.95f
                                                            else if (item.axis == PlanAxis.QURAN) 0.62f else 0.48f
                                                        ),
                                                        RoundedCornerShape(18.dp)
                                                    )
                                                    .padding(if (item.axis == PlanAxis.QURAN) 15.dp else 10.dp),
                                                verticalArrangement = Arrangement.spacedBy(5.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Column(modifier = Modifier.fillMaxWidth(0.78f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                                        Text(
                                                            if (item.axis == PlanAxis.QURAN) quranTargetDescription ?: item.title else item.title,
                                                            color = sectionPalette.text,
                                                            fontSize = if (item.axis == PlanAxis.QURAN) 18.sp else 11.sp,
                                                            fontWeight = if (item.axis == PlanAxis.QURAN) FontWeight.Bold else FontWeight.Medium
                                                        )
                                                        if (item.axis == PlanAxis.QURAN && quranTargetDescription != null && item.title != quranTargetDescription) {
                                                            Text(item.title, color = palette.muted, fontSize = 10.sp)
                                                        }
                                                        Text(
                                                            "${axisLabel(item.axis)} • ${originLabel(projected.origin)}",
                                                            color = palette.muted,
                                                            fontSize = 9.sp
                                                        )
                                                        item.adhkarGroupName?.let { groupName ->
                                                            Text("المجموعة: $groupName", color = sectionAccent, fontSize = 9.sp)
                                                        }
                                                        (item.scheduledAt ?: prayerGoal?.executionTime?.toString())?.let { rawTime ->
                                                            runCatching { java.time.LocalTime.parse(rawTime) }.getOrNull()?.let { time ->
                                                                Text("الساعة: ${time.format(DateTimeFormatter.ofPattern("hh:mm a", Locale.US))}", color = sectionAccent, fontSize = 9.sp)
                                                            }
                                                        }
                                                    }
                                                    Text("الهدف ${item.target}", color = sectionAccent, fontSize = 10.sp)
                                                }
                                                if (prayerGoal != null && projected.origin != PlanRuleOrigin.DATE_OVERRIDE && projected.sourceRuleId != null) {
                                                    val prayerGoalPeers = prayerGoalPeersByKey[projected.origin to projected.placement].orEmpty()
                                                    val firstGoalInRule = firstPrayerGoalItemIdByRule[projected.sourceRuleId] == item.id
                                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
                                                        if (prayerGoalPeers.size > 1 && firstGoalInRule) {
                                                            DailyPlanVerticalDragHandle(
                                                                itemId = "prayer-goal::${projected.sourceRuleId}",
                                                                siblingIds = prayerGoalPeers.map { "prayer-goal::${it.sourceRuleId}" },
                                                                rowCenters = prayerGoalDragCenters, accent = sectionAccent,
                                                                onDrop = { targetKey ->
                                                                    val targetRuleId = targetKey.substringAfter("prayer-goal::")
                                                                    runCatching {
                                                                        val ordered = prayerGoalPeers.mapNotNull { it.sourceRuleId }.toMutableList()
                                                                        val from = ordered.indexOf(projected.sourceRuleId); val to = ordered.indexOf(targetRuleId)
                                                                        require(from >= 0 && to >= 0 && from != to)
                                                                        val moving = ordered.removeAt(from); ordered.add(ordered.indexOf(targetRuleId), moving)
                                                                        if (projected.origin == PlanRuleOrigin.ROUTINE) prayerGoalRuleRepository.reorderRoutineRules(presentation.date, ordered)
                                                                        else prayerGoalRuleRepository.reorderScheduledRules(presentation.date, ordered)
                                                                    }.onSuccess { mutationError = "تم ترتيب أهداف الصلاة بالسحب."; onQuranRuleChanged() }
                                                                     .onFailure { mutationError = it.message ?: "تعذر ترتيب أهداف الصلاة." }
                                                                }
                                                            )
                                                        }
                                                        TextButton(onClick = { editingPrayerGoal = projected }) { Text("تعديل") }
                                                        TextButton(onClick = { pendingDeletePrayerGoal = projected }) {
                                                            Text("حذف", color = androidx.compose.material3.MaterialTheme.colorScheme.error)
                                                        }
                                                    }
                                                }
                                                if (item.axis == PlanAxis.QURAN) {
                                                    val quranProgress = progress?.projectedQuranPageProgress?.get(progressId)
                                                    if (quranProgress != null) {
                                                        val totalPages = (quranProgress.lastPage - quranProgress.firstPage + 1).coerceAtLeast(0)
                                                        val isQuranComplete = saved?.taskCompleted == true ||
                                                            (totalPages > 0 && quranProgress.visitedPages.size >= totalPages)
                                                        Row(
                                                            modifier = Modifier.fillMaxWidth(),
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                        ) {
                                                            Text(
                                                                "الصفحات المقروءة ${quranProgress.visitedPages.size} من $totalPages",
                                                                modifier = Modifier.weight(1f),
                                                                color = palette.muted,
                                                                fontSize = 11.sp
                                                            )
                                                            if (isQuranComplete) {
                                                                Surface(
                                                                    shape = RoundedCornerShape(50),
                                                                    color = sectionAccent.copy(alpha = 0.16f),
                                                                    modifier = Modifier.size(26.dp)
                                                                ) {
                                                                    Box(contentAlignment = Alignment.Center) {
                                                                        Text("✓", color = sectionAccent, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                                                    }
                                                                }
                                                                Text("اكتمل", color = sectionAccent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                            }
                                                        }
                                                    }
                                                    val hasTrustedTarget = hasTrustedQuranTarget
                                                    if (hasTrustedTarget) {
                                                        Row(
                                                            modifier = Modifier.fillMaxWidth(),
                                                            horizontalArrangement = Arrangement.End
                                                        ) {
                                                            TextButton(
                                                                onClick = {
                                                                    lastOpenedQuranProjectionId = progressId
                                                                    planUiPreferences.edit().putString("last_opened_quran_projection", progressId).apply()
                                                                    onOpenQuran(projected, presentation.date)
                                                                }
                                                            ) {
                                                                Text("فتح المصحف", fontSize = 10.sp)
                                                            }
                                                        }
                                                        val sourceRuleId = projected.sourceRuleId
                                                        if (sourceRuleId != null && projected.origin != PlanRuleOrigin.DATE_OVERRIDE) {
                                                            val quranSiblings = quranSiblingsByRule[sourceRuleId to projected.origin].orEmpty()
                                                            val quranPeerRules = quranPeerRulesByKey[projected.origin to projected.placement].orEmpty()
                                                            val isFirstItemInQuranRule = firstQuranItemIdByRule[sourceRuleId to projected.origin] == item.id
                                                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
                                                                if (quranPeerRules.size > 1 && isFirstItemInQuranRule) {
                                                                    DailyPlanVerticalDragHandle(
                                                                        itemId = "quran-rule::$sourceRuleId",
                                                                        siblingIds = quranPeerRules.map { "quran-rule::${it.sourceRuleId}" },
                                                                        rowCenters = quranDragCenters, accent = sectionAccent,
                                                                        onDrop = { targetKey ->
                                                                            val targetRuleId = targetKey.substringAfter("quran-rule::")
                                                                            runCatching {
                                                                                val ordered = quranPeerRules.mapNotNull { it.sourceRuleId }.toMutableList()
                                                                                val from = ordered.indexOf(sourceRuleId); val to = ordered.indexOf(targetRuleId)
                                                                                require(from >= 0 && to >= 0 && from != to)
                                                                                val moving = ordered.removeAt(from); ordered.add(ordered.indexOf(targetRuleId), moving)
                                                                                if (projected.origin == PlanRuleOrigin.ROUTINE) quranRuleRepository.reorderRoutineRules(presentation.date, ordered)
                                                                                else quranRuleRepository.reorderScheduledRules(presentation.date, ordered)
                                                                            }.onSuccess { mutationError = "تم ترتيب أوراد القرآن بالسحب."; onQuranRuleChanged() }
                                                                             .onFailure { mutationError = it.message ?: "تعذر ترتيب أوراد القرآن." }
                                                                        }
                                                                    )
                                                                }
                                                                if (quranSiblings.size > 1) {
                                                                    DailyPlanVerticalDragHandle(
                                                                        itemId = "quran::$sourceRuleId::${item.id}",
                                                                        siblingIds = quranSiblings.map { "quran::$sourceRuleId::${it.item.id}" },
                                                                        rowCenters = quranDragCenters, accent = sectionAccent,
                                                                        onDrop = { targetKey ->
                                                                            val targetItemId = targetKey.substringAfterLast("::")
                                                                            runCatching {
                                                                                val ordered = quranSiblings.map { it.item.id }.toMutableList()
                                                                                val from = ordered.indexOf(item.id); val to = ordered.indexOf(targetItemId)
                                                                                require(from >= 0 && to >= 0 && from != to)
                                                                                val moving = ordered.removeAt(from); ordered.add(ordered.indexOf(targetItemId), moving)
                                                                                if (projected.origin == PlanRuleOrigin.ROUTINE) quranRuleRepository.reorderRoutineItems(presentation.date, sourceRuleId, ordered)
                                                                                else quranRuleRepository.reorderScheduledItems(presentation.date, sourceRuleId, ordered)
                                                                            }.onSuccess { mutationError = "تم ترتيب أوراد القرآن بالسحب."; onQuranRuleChanged() }
                                                                             .onFailure { mutationError = it.message ?: "تعذر ترتيب أوراد القرآن." }
                                                                        }
                                                                    )
                                                                }
                                                                TextButton(onClick = { editingQuranItem = projected; showQuranEditor = true }) { Text("تعديل", fontSize = 10.sp) }
                                                                TextButton(onClick = { pendingDeleteQuranRule = projected }) { Text("حذف", color = androidx.compose.material3.MaterialTheme.colorScheme.error, fontSize = 10.sp) }
                                                            }
                                                        }
                                                    } else {
                                                        Text(
                                                            "بيانات موضع المصحف غير مكتملة لهذا العنصر.",
                                                            color = palette.muted,
                                                            fontSize = 9.sp
                                                        )
                                                    }
                                                } else if (memberIds.isNotEmpty()) {
                                                    val adhkarRuleId = projected.sourceRuleId
                                                    if (adhkarRuleId != null && projected.origin != PlanRuleOrigin.DATE_OVERRIDE) {
                                                        Row(
                                                            modifier = Modifier.fillMaxWidth().onGloballyPositioned { coordinates ->
                                                                adhkarRuleDragCenters["rule::${item.id}"] = coordinates.positionInRoot().y + coordinates.size.height / 2f
                                                            },
                                                            horizontalArrangement = Arrangement.End,
                                                            verticalAlignment = Alignment.CenterVertically
                                                        ) {
                                                            if (item.adhkarGroupId.isNullOrBlank()) {
                                                                val ruleSiblingIds = ungroupedAdhkarRuleSiblings
                                                                DailyPlanVerticalDragHandle(
                                                                    itemId = "rule::${item.id}",
                                                                    siblingIds = ruleSiblingIds,
                                                                    rowCenters = adhkarRuleDragCenters,
                                                                    accent = sectionAccent,
                                                                    onDrop = { targetKey ->
                                                                        val targetProjected = adhkarByRuleDragKey[targetKey]
                                                                        val targetRuleId = targetProjected?.sourceRuleId
                                                                        if (targetRuleId != null) {
                                                                            runCatching {
                                                                                if (projected.origin == PlanRuleOrigin.ROUTINE &&
                                                                                    targetProjected.origin == PlanRuleOrigin.ROUTINE) {
                                                                                    adhkarRuleRepository.reorderRoutineItemOrRule(
                                                                                        presentation.date, adhkarRuleId, item.id,
                                                                                        targetRuleId, targetProjected.item.id
                                                                                    )
                                                                                } else if (projected.origin != PlanRuleOrigin.ROUTINE &&
                                                                                    targetProjected.origin != PlanRuleOrigin.ROUTINE) {
                                                                                    adhkarRuleRepository.reorderScheduledItemOrRule(
                                                                                        presentation.date, adhkarRuleId, item.id,
                                                                                        targetRuleId, targetProjected.item.id
                                                                                    )
                                                                                } else error("لا يمكن إعادة الترتيب بين نوعي قاعدة مختلفين.")
                                                                            }.onSuccess { onQuranRuleChanged() }
                                                                                .onFailure { mutationError = it.message ?: "تعذر إعادة ترتيب الذكر." }
                                                                        }
                                                                    }
                                                                )
                                                            }
                                                            TextButton(onClick = {
                                                                val placementId = item.sourcePlacementId
                                                                val contentId = item.canonicalContentId
                                                                val placement = officialPlacementById[placementId] ?: v11PlacementById[placementId]
                                                                val content = officialDhikrById[contentId] ?: v11DhikrById[contentId]
                                                                if (placement != null && content != null) editingAdhkar = projected
                                                                else mutationError = "تعذر فتح التعديل: موضع المصدر الأصلي غير متاح."
                                                            }) { Text("تعديل", fontSize = 10.sp) }
                                                            TextButton(onClick = { pendingDeleteAdhkar = projected }) {
                                                                Text("حذف", color = androidx.compose.material3.MaterialTheme.colorScheme.error, fontSize = 10.sp)
                                                            }
                                                        }
                                                    }
                                                    memberIds.forEach { dhikrId ->
                                                        val canonicalDhikr = officialDhikrById[dhikrId] ?: v11DhikrById[dhikrId]
                                                        val canonicalPlacement = (officialPlacementById[item.sourcePlacementId] ?: v11PlacementById[item.sourcePlacementId])?.takeIf { it.dhikrId == dhikrId }
                                                            ?: officialPrimaryPlacementByDhikrId[dhikrId]
                                                            ?: v11PrimaryPlacementByDhikrId[dhikrId]
                                                        val displayDhikr = adhkarOptionsById[item.sourcePlacementId]
                                                            ?: canonicalDhikr?.let { content ->
                                                                Dhikr(
                                                                    id = item.sourcePlacementId ?: content.id,
                                                                    title = content.titleAr,
                                                                    text = content.bodyAr,
                                                                    virtue = content.virtueAr.orEmpty(),
                                                                    source = content.referenceText ?: "لم يُدرج مصدر لهذا الذكر في الحزمة.",
                                                                    initialTarget = item.target.coerceAtLeast(1),
                                                                    categoryId = canonicalPlacement?.sectionId ?: "daily-plan",
                                                                    categoryLabel = placementLabel(projected.placement),
                                                                    subgroupId = canonicalPlacement?.subgroupId,
                                                                    subgroupLabel = canonicalPlacement?.subgroupTitleAr,
                                                                    canonicalDhikrId = content.id,
                                                                    sourceDefaultCount = canonicalPlacement?.repetition?.defaultCount
                                                                )
                                                            } ?: legacyPresentation.adhkarSnapshot?.let { snapshot ->
                                                                val canonicalId = item.canonicalContentId ?: snapshot.dhikrId ?: item.sourcePlacementId ?: item.id
                                                                Dhikr(
                                                                    id = item.sourcePlacementId ?: canonicalId,
                                                                    title = item.title,
                                                                    text = adhkarBodyFromStoredDetail(snapshot.detail),
                                                                    virtue = snapshot.benefit.orEmpty(),
                                                                    source = snapshot.source.orEmpty(),
                                                                    initialTarget = item.target.coerceAtLeast(1),
                                                                    categoryId = canonicalPlacement?.sectionId ?: "daily-plan",
                                                                    categoryLabel = placementLabel(projected.placement),
                                                                    canonicalDhikrId = canonicalId,
                                                                    sourceDefaultCount = item.target.coerceAtLeast(1)
                                                                )
                                                            }
                                                        if (displayDhikr != null) {
                                                            val planGroupId = item.adhkarGroupId
                                                            val adhkarCount = item.adhkarProgressContextId?.takeIf { it.isNotBlank() }?.let { contextId ->
                                                                dailyDhikrContextCounts[DailyPlanDhikrProgress.contextKey(dhikrId, contextId)] ?: 0
                                                            } ?: (dailyDhikrCounts[dhikrId] ?: 0)
                                                            val groupSequence = planGroupId?.let { adhkarMemberIdsByGroup[it]?.indexOf(dhikrId) }
                                                                ?.takeIf { it >= 0 }?.plus(1)
                                                                ?: (memberIds.indexOf(dhikrId) + 1).coerceAtLeast(1)
                                                            val cardDhikr = displayDhikr.copy(
                                                                categoryLabel = item.adhkarGroupName ?: displayDhikr.subgroupLabel ?: displayDhikr.categoryLabel
                                                            )
                                                            DailyPlanAdhkarCard(
                                                                dhikr = cardDhikr,
                                                                sequenceNumber = groupSequence,
                                                                target = item.target,
                                                                count = adhkarCount,
                                                                totalCount = item.adhkarProgressContextId?.takeIf { it.isNotBlank() }?.let { contextId -> dailyDhikrContextTotals[DailyPlanDhikrProgress.contextKey(dhikrId, contextId)] ?: 0 } ?: (dailyDhikrTotals[dhikrId] ?: 0),
                                                                onCompleteTarget = {
                                                                    runCatching {
                                                                        dhikrProgressStore.apply(presentation.date, dhikrId, UUID.randomUUID().toString(), DailyPlanDhikrProgressStore.Action.SET, requestedCount = item.target.coerceAtLeast(1), contextId = item.adhkarProgressContextId)
                                                                        refreshProgress(presentation.date)
                                                                    }.onFailure { mutationError = it.message ?: "تعذر إكمال هدف الذكر." }
                                                                },
                                                                palette = sectionPalette,
                                                                fontScale = adhkarFontScale,
                                                                fontFamilyChoice = adhkarFontFamily,
                                                                letterSpacing = adhkarLetterSpacing,
                                                                lineSpacing = adhkarLineSpacing,
                                                                cardCornerRadius = adhkarCardCornerRadius,
                                                                reduceMotion = reduceAdhkarMotion,
                                                                showVerificationColors = showVerificationColors,
                                                                verificationColorStyle = verificationColorStyle,
                                                                onIncrement = {
                                                                    runCatching {
                                                                        dhikrProgressStore.apply(
                                                                            presentation.date, dhikrId, UUID.randomUUID().toString(),
                                                                            DailyPlanDhikrProgressStore.Action.INCREMENT,
                                                                            contextId = item.adhkarProgressContextId
                                                                        )
                                                                        refreshProgress(presentation.date)
                                                                    }.onFailure { mutationError = it.message ?: "تعذر زيادة تكرارات الذكر." }
                                                                },
                                                                onDecrement = {
                                                                    runCatching {
                                                                        dhikrProgressStore.apply(
                                                                            presentation.date, dhikrId, UUID.randomUUID().toString(),
                                                                            DailyPlanDhikrProgressStore.Action.DECREMENT,
                                                                            contextId = item.adhkarProgressContextId
                                                                        )
                                                                        refreshProgress(presentation.date)
                                                                    }.onFailure { mutationError = it.message ?: "تعذر تقليل تكرارات الذكر." }
                                                                },
                                                                onResetCounter = {
                                                                    runCatching {
                                                                        dhikrProgressStore.apply(
                                                                            presentation.date, dhikrId, UUID.randomUUID().toString(),
                                                                            DailyPlanDhikrProgressStore.Action.SET,
                                                                            requestedCount = 0,
                                                                            contextId = item.adhkarProgressContextId,
                                                                            adjustTotal = false
                                                                        )
                                                                        refreshProgress(presentation.date)
                                                                    }.onFailure { mutationError = it.message ?: "تعذر تصفير تكرارات الذكر." }
                                                                },
                                                                targetOptions = listOf(item.target),
                                                                isFavorite = false,
                                                                onToggleFavorite = {},
                                                                note = "",
                                                                onSaveNote = {},
                                                                onMoveToTrash = {},
                                                                onEditDhikr = {},
                                                                onDismissCompleted = {},
                                                                onReorderDrop = {},
                                                                isReorderTarget = false,
                                                                onReorderTargetChanged = {},
                                                                reorderListState = androidx.compose.foundation.lazy.rememberLazyListState(),
                                                                reorderVisibleIds = listOf(dhikrId),
                                                                onLongPressSelect = {},
                                                                onSetTarget = { newTarget ->
                                                                    runCatching {
                                                                        val ruleId = projected.sourceRuleId ?: error("لا يمكن تعديل هدف هذا الموضع لأنه ليس مرتبطًا بقاعدة قابلة للتعديل.")
                                                                        val replacement = item.copy(target = newTarget.coerceAtLeast(1))
                                                                        adhkarRuleRepository.updateItem(presentation.date, ruleId, item.id, replacement)
                                                                        onQuranRuleChanged()
                                                                    }.onFailure { mutationError = it.message ?: "تعذر تعديل العدد المستهدف." }
                                                                },
                                                                showManagementActions = false,
                                                                showReorderHandle = false,
                                                                threeDimensionalStyle = true,
                                                                targetFirstCounter = true,
                                                                stopAtTarget = true,
                                                                compactCompletionLabel = true,
                                                                allowTargetChange = true,
                                                                useCustomAdhkarTextColor = true
                                                            )
                                                        } else {
                                                            Text("نص هذا الذكر غير متاح في حزم المحتوى الحالية.", color = palette.muted, fontSize = 11.sp)
                                                        }
                                                        canonicalPlacement?.let { placement ->
                                                            val sourceCount = placement.repetition.sourceTextAr ?: placement.repetition.noteAr
                                                            if (!sourceCount.isNullOrBlank()) {
                                                                Text("العدد الوارد في المصدر: $sourceCount", color = palette.muted, fontSize = 10.sp)
                                                            }
                                                            placement.timingNoteAr?.takeIf { it.isNotBlank() }?.let { timing ->
                                                                Text("التوقيت: $timing", color = palette.muted, fontSize = 10.sp)
                                                            }
                                                        }
                                                    }
                                                } else if (prayerGoal != null) {
                                                    val goalTypeLabel = when (prayerGoal.type.name) {
                                                        "NAFL" -> "نافلة"
                                                        "QIYAM" -> "قيام الليل"
                                                        "WITR" -> "الوتر"
                                                        else -> "هدف مخصص"
                                                    }
                                                    Text("نوع العبادة: $goalTypeLabel", color = palette.muted, fontSize = 9.sp)
                                                    prayerGoal.associatedPrayer?.let { prayer ->
                                                        Text("مرتبط بصلاة ${prayer.arabicLabel}", color = palette.muted, fontSize = 9.sp)
                                                    }
                                                    prayerGoal.quranPassage?.let { passage ->
                                                        val surahLabel = installedSurahNames[passage.surahNumber]
                                                            ?: "السورة ${passage.surahNumber}"
                                                        val ayahRange = when {
                                                            passage.startAyah != null && passage.endAyah != null ->
                                                                " • الآيات ${passage.startAyah}–${passage.endAyah}"
                                                            passage.startAyah != null -> " • من الآية ${passage.startAyah}"
                                                            passage.endAyah != null -> " • حتى الآية ${passage.endAyah}"
                                                            else -> ""
                                                        }
                                                        Text("موضع القرآن: $surahLabel$ayahRange", color = palette.muted, fontSize = 9.sp)
                                                    }
                                                    prayerGoal.notes?.takeIf { it.isNotBlank() }?.let { notes ->
                                                        Text("ملاحظات: $notes", color = palette.muted, fontSize = 9.sp)
                                                    }
                                                    val targetRakats = prayerGoal.rakaatTarget
                                                    val completedRakats = (saved?.completedUnits ?: 0).coerceIn(0, targetRakats)
                                                    DailyPlanV2UnitProgressControl(
                                                        completed = completedRakats,
                                                        target = targetRakats,
                                                        label = "الركعات المنجزة",
                                                        labelColor = palette.muted,
                                                        accentColor = sectionAccent,
                                                        onChange = { next ->
                                                            runCatching {
                                                                progressStore.setTaskProgress(presentation.date, progressId, next, targetRakats)
                                                                refreshProgress(presentation.date)
                                                            }.onFailure { mutationError = it.message ?: "تعذر تحديث عدد الركعات." }
                                                        }
                                                    )
                                                } else {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.SpaceBetween
                                                    ) {
                                                        Text("إنجاز المهمة", color = palette.muted, fontSize = 9.sp, modifier = Modifier.padding(top = 10.dp))
                                                        val typedPrayerItem = item.axis == PlanAxis.PRAYER &&
                                                            item.id.startsWith("prayer-default-") &&
                                                            item.id != "prayer-default-duha"
                                                        DailyPlanV2TaskCompletionControl(
                                                            title = item.title,
                                                            checked = if (typedPrayerItem)
                                                                isV2DefaultPrayerCompleted(prayerProgressDay, item.id)
                                                            else saved?.taskCompleted == true,
                                                            onCheckedChange = { next ->
                                                                runCatching {
                                                                    if (typedPrayerItem) {
                                                                        prayerProgressStore.save(
                                                                            applyV2DefaultPrayerCompletion(
                                                                                prayerProgressStore.load(presentation.date),
                                                                                item.id, next, item.target
                                                                            )
                                                                        )
                                                                    } else {
                                                                        progressStore.setTaskCompleted(presentation.date, progressId, next)
                                                                    }
                                                                    refreshProgress(presentation.date)
                                                                }.onFailure { mutationError = it.message ?: "تعذر حفظ تقدم المهمة." }
                                                            }
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            }
                        }
                        if (selectedWorkspace == DailyPlanV2Workspace.ACHIEVEMENT) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterHorizontally)
                            ) {
                                listOf(
                                    AchievementPeriod.DAY to "يومي",
                                    AchievementPeriod.WEEK to "أسبوعي",
                                    AchievementPeriod.MONTH to "شهري",
                                    AchievementPeriod.YEAR to "سنوي"
                                ).forEach { (period, label) ->
                                    DailyPlanV2SegmentChoice(
                                        modifier = Modifier.weight(1f),
                                        label = label,
                                        selected = achievementPeriod == period,
                                        palette = palette,
                                        onClick = { achievementPeriod = period }
                                    )
                                }
                            }
                            val summary = achievementSummary
                            if (summary == null) {
                                Text("جارٍ تجهيز ملخص الإنجاز لهذا اليوم…", color = palette.muted, fontSize = 10.sp)
                            } else {
                                Column(
                                    modifier = Modifier.fillMaxWidth().shadow(0.dp, RoundedCornerShape(18.dp))
                                        .clip(RoundedCornerShape(18.dp))
                                        .background(palette.background)
                                        .border(1.dp, palette.accent.copy(alpha = 0.30f), RoundedCornerShape(18.dp))
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(7.dp)
                                ) {
                                    Text(
                                        when (summary.period) {
                                            AchievementPeriod.DAY -> "إنجاز اليوم"
                                            AchievementPeriod.WEEK -> "إنجاز الأسبوع"
                                            AchievementPeriod.MONTH -> "إنجاز الشهر"
                                            AchievementPeriod.YEAR -> "إنجاز السنة"
                                        },
                                        color = palette.text,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        "${summary.completedItems} من ${summary.totalItems} عنصر • ${(summary.overallScore * 100).toInt()}% إنجاز",
                                        color = palette.accent,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        "${summary.startDate.format(DateTimeFormatter.ofPattern("d MMM", Locale("ar", "EG")))} – ${summary.endDate.format(DateTimeFormatter.ofPattern("d MMM yyyy", Locale("ar", "EG")))} • ${summary.closedDays} يوم مغلق من ${summary.includedDays}",
                                        color = palette.muted,
                                        fontSize = 9.sp
                                    )
                                    LinearProgressIndicator(
                                        progress = { summary.overallScore.toFloat().coerceIn(0f, 1f) },
                                        modifier = Modifier.fillMaxWidth(),
                                        color = palette.accent
                                    )
                                    summary.axes.forEach { axis ->
                                        val axisAccent = dailyPlanAxisAccent(axis.axis, palette)
                                        val axisRatio = if (axis.targetUnits > 0) {
                                            (axis.completedUnits.toFloat() / axis.targetUnits.toFloat()).coerceIn(0f, 1f)
                                        } else 0f
                                        Surface(
                                            modifier = Modifier.fillMaxWidth()
                                                .border(1.dp, axisAccent.copy(alpha = 0.26f), RoundedCornerShape(13.dp)),
                                            shape = RoundedCornerShape(13.dp),
                                            color = axisAccent.copy(alpha = 0.07f),
                                            tonalElevation = 0.dp
                                        ) {
                                            Column(
                                                modifier = Modifier.fillMaxWidth().padding(horizontal = 11.dp, vertical = 9.dp),
                                                verticalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(axisLabel(axis.axis), color = axisAccent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                    Text(
                                                        "${axis.completedUnits} / ${axis.targetUnits}",
                                                        color = palette.text,
                                                        fontSize = 10.sp,
                                                        fontWeight = FontWeight.SemiBold
                                                    )
                                                }
                                                LinearProgressIndicator(
                                                    progress = { axisRatio },
                                                    modifier = Modifier.fillMaxWidth().height(5.dp),
                                                    color = axisAccent,
                                                    trackColor = axisAccent.copy(alpha = 0.13f)
                                                )
                                            }
                                        }
                                    }
                                    Text(
                                        "الملخص مباشر لليوم المفتوح، ويُقرأ من الأرشيف الثابت بعد إغلاق اليوم.",
                                        color = palette.muted,
                                        fontSize = 9.sp
                                    )
                                }
                            }
                        }
                            }
                        }
                        if (showPrayerGoalEditor) {
                            PrayerPlanGoalEditorDialog(
                                activeDate = presentation.date,
                                palette = palette,
                                surahNames = installedSurahNames,
                                ayahCounts = installedAyahCounts,
                                initialRoutine = prayerGoalInitialRoutine,
                                onDismiss = { showPrayerGoalEditor = false },
                                onSave = { title, goal, recurrence, activeUntil ->
                                    runCatching {
                                        val item = PlanItem(
                                            id = UUID.randomUUID().toString(),
                                            axis = PlanAxis.PRAYER,
                                            title = title,
                                            target = goal.rakaatTarget,
                                            scheduledAt = goal.executionTime?.toString(),
                                            prayerGoal = goal
                                        )
                                        adhkarAuthoringRepository.addRules(
                                            presentation.date,
                                            listOf(
                                                DailyPlanRuleDraft(
                                                    ruleId = "prayer-goal-${UUID.randomUUID()}",
                                                    placement = PlanPlacement.PRAYER,
                                                    item = item,
                                                    recurrence = recurrence,
                                                    activeUntil = activeUntil
                                                )
                                            )
                                        )
                                    }.onSuccess {
                                        showPrayerGoalEditor = false
                                        mutationError = if (recurrence == null) {
                                            "تم حفظ هدف الصلاة لهذا التاريخ فقط."
                                        } else {
                                            "تم حفظ هدف الصلاة ضمن الجدول المتكرر."
                                        }
                                        onQuranRuleChanged()
                                    }.onFailure {
                                        mutationError = it.message ?: "تعذر حفظ هدف الصلاة."
                                    }
                                }
                            )
                        }
                        editingPrayerGoal?.let { editing ->
                            val current = editing.item
                            val currentGoal = requireNotNull(current.prayerGoal)
                            var titleText by remember(editing.projectionId) { mutableStateOf(current.title) }
                            var rakaatText by remember(editing.projectionId) { mutableStateOf(currentGoal.rakaatTarget.toString()) }
                            val parsedRakaat = rakaatText.toIntOrNull()
                            AlertDialog(
                                onDismissRequest = { editingPrayerGoal = null },
                                title = { Text("تعديل هدف الصلاة") },
                                text = {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedTextField(value = titleText, onValueChange = { titleText = it }, label = { Text("اسم الهدف") }, singleLine = true)
                                        OutlinedTextField(
                                            value = rakaatText,
                                            onValueChange = { rakaatText = it.filter(Char::isDigit).take(3) },
                                            label = { Text("عدد الركعات (1–200)") },
                                            singleLine = true,
                                            isError = parsedRakaat == null || parsedRakaat !in 1..200
                                        )
                                        Text("باقي تفاصيل الهدف وموعده وتكراره محفوظة كما هي.", color = palette.muted, fontSize = 10.sp)
                                    }
                                },
                                confirmButton = {
                                    TextButton(
                                        enabled = titleText.isNotBlank() && parsedRakaat != null && parsedRakaat in 1..200,
                                        onClick = {
                                            val replacementGoal = currentGoal.copy(rakaatTarget = requireNotNull(parsedRakaat))
                                            val replacement = current.copy(
                                                title = titleText.trim(),
                                                target = replacementGoal.rakaatTarget,
                                                prayerGoal = replacementGoal
                                            )
                                            runCatching {
                                                prayerGoalRuleRepository.updateItem(
                                                    presentation.date,
                                                    requireNotNull(editing.sourceRuleId),
                                                    current.id,
                                                    replacement
                                                )
                                            }.onSuccess {
                                                editingPrayerGoal = null
                                                mutationError = "تم تعديل هدف الصلاة مع الحفاظ على التكرار والتقدم المؤرشف."
                                                onQuranRuleChanged()
                                            }.onFailure {
                                                mutationError = it.message ?: "تعذر تعديل هدف الصلاة."
                                            }
                                        }
                                    ) { Text("حفظ") }
                                },
                                dismissButton = { TextButton(onClick = { editingPrayerGoal = null }) { Text("إلغاء") } }
                            )
                        }
                        pendingDeletePrayerGoal?.let { pending ->
                            AlertDialog(
                                onDismissRequest = { pendingDeletePrayerGoal = null },
                                title = { Text("حذف هدف الصلاة؟") },
                                text = { Text("سيُحذف الهدف من القاعدة الحالية والأيام المفتوحة فقط. السجلات المغلقة وتقدمها يظلان محفوظين.") },
                                confirmButton = {
                                    TextButton(onClick = {
                                        runCatching {
                                            prayerGoalRuleRepository.removeItem(
                                                presentation.date,
                                                requireNotNull(pending.sourceRuleId),
                                                pending.item.id
                                            )
                                        }.onSuccess {
                                            pendingDeletePrayerGoal = null
                                            mutationError = "تم حذف هدف الصلاة."
                                            onQuranRuleChanged()
                                        }.onFailure {
                                            mutationError = it.message ?: "تعذر حذف هدف الصلاة."
                                        }
                                    }) { Text("حذف") }
                                },
                                dismissButton = { TextButton(onClick = { pendingDeletePrayerGoal = null }) { Text("إلغاء") } }
                            )
                        }
                        if (showPrayerSettings) {
                            PrayerRoutineSettingsDialog(
                                palette = palette,
                                initial = prayerPreferences,
                                onDismiss = { showPrayerSettings = false },
                                onSave = { updated ->
                                    runCatching {
                                        prayerRoutineRepository.updatePreferences(presentation.date, updated)
                                    }.onSuccess {
                                        prayerPreferences = updated
                                        showPrayerSettings = false
                                        mutationError = "تم حفظ إعدادات الصلاة من التاريخ المحدد فصاعدًا."
                                        onQuranRuleChanged()
                                    }.onFailure {
                                        mutationError = it.message ?: "تعذر حفظ إعدادات الصلاة."
                                    }
                                }
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            TextButton(
                                enabled = prayerDefaultsReadyDate == presentation.date,
                                onClick = { showCloseConfirmation = true }
                            ) {
                                Text("إنهاء اليوم وحفظ سجله", fontSize = 10.sp)
                            }
                        }
                        pendingAdhkarGroupReset?.let { resetRequest ->
                            AlertDialog(
                                onDismissRequest = { pendingAdhkarGroupReset = null },
                                title = { Text("تصفير عدادات المجموعة؟") },
                                text = { Text("سيتم تصفير العدادات الحالية لأذكار هذه المجموعة فقط، مع الاحتفاظ بالتراكمي وبقية المجموعات.") },
                                confirmButton = { TextButton(onClick = {
                                    runCatching { dhikrProgressStore.resetActiveSession(resetRequest.first, resetRequest.second, resetRequest.third.toSet()); refreshProgress(resetRequest.first) }
                                        .onFailure { mutationError = it.message ?: "تعذر تصفير المجموعة." }
                                    pendingAdhkarGroupReset = null
                                }) { Text("تصفير المجموعة") } },
                                dismissButton = { TextButton(onClick = { pendingAdhkarGroupReset = null }) { Text("إلغاء") } },
                                containerColor = palette.surface
                            )
                        }
                        mutationError?.let {
                            Text(it, color = androidx.compose.material3.MaterialTheme.colorScheme.error, fontSize = 10.sp)
                        }
                        pendingDeleteLegacyAdhkarGroup?.let { pendingEntries ->
                            AlertDialog(
                                onDismissRequest = { pendingDeleteLegacyAdhkarGroup = null },
                                title = { Text("حذف المجموعة القديمة من الخطة؟") },
                                text = { Text("سيتم حذف عناصر هذه المجموعة القديمة من قواعد الخطة المفتوحة فقط. لن تُحذف الأذكار من موسوعة V13 ولن تتغير السجلات المغلقة.") },
                                confirmButton = {
                                    TextButton(onClick = {
                                        runCatching {
                                            pendingEntries.forEach { entry ->
                                                val ruleId = requireNotNull(entry.sourceRuleId)
                                                if (entry.origin == PlanRuleOrigin.ROUTINE) {
                                                    adhkarRuleRepository.removeRoutineItem(presentation.date, ruleId, entry.item.id)
                                                } else {
                                                    adhkarRuleRepository.removeScheduledItem(presentation.date, ruleId, entry.item.id)
                                                }
                                            }
                                        }.onSuccess {
                                            pendingDeleteLegacyAdhkarGroup = null
                                            mutationError = "تم حذف المجموعة القديمة من الخطة فقط."
                                            onQuranRuleChanged()
                                        }.onFailure {
                                            mutationError = it.message ?: "تعذر حذف المجموعة القديمة بالكامل."
                                        }
                                    }) { Text("حذف المجموعة") }
                                },
                                dismissButton = { TextButton(onClick = { pendingDeleteLegacyAdhkarGroup = null }) { Text("إلغاء") } }
                            )
                        }
                        pendingDeleteAdhkar?.let { pending ->
                            AlertDialog(
                                onDismissRequest = { pendingDeleteAdhkar = null },
                                title = { Text("حذف الذكر من الخطة؟") },
                                text = {
                                    Text(if (pending.origin == PlanRuleOrigin.ROUTINE) "سيُحذف هذا الذكر من القاعدة المتكررة في الأيام المفتوحة، مع الحفاظ على السجلات المغلقة وتقدمها." else "سيُحذف هذا الذكر من الموعد المحدد فقط.")
                                },
                                confirmButton = {
                                    TextButton(onClick = {
                                        runCatching {
                                            val ruleId = requireNotNull(pending.sourceRuleId)
                                            if (pending.origin == PlanRuleOrigin.ROUTINE) {
                                                adhkarRuleRepository.removeRoutineItem(presentation.date, ruleId, pending.item.id)
                                            } else {
                                                adhkarRuleRepository.removeScheduledItem(presentation.date, ruleId, pending.item.id)
                                            }
                                        }.onSuccess {
                                            pendingDeleteAdhkar = null
                                            mutationError = "تم حذف الذكر من قواعد V2."
                                            onQuranRuleChanged()
                                        }.onFailure {
                                            mutationError = it.message ?: "تعذر حذف الذكر."
                                        }
                                    }) { Text("حذف") }
                                },
                                dismissButton = {
                                    TextButton(onClick = { pendingDeleteAdhkar = null }) { Text("إلغاء") }
                                }
                            )
                        }
                        pendingDeleteQuranRule?.let { pending ->
                            AlertDialog(
                                onDismissRequest = { pendingDeleteQuranRule = null },
                                title = { Text("حذف الورد القرآني؟") },
                                text = {
                                    Text(if (pending.origin == PlanRuleOrigin.ROUTINE) "سيُحذف هذا العنصر فقط من القاعدة المتكررة، بما يشمل مرات ظهوره في الأيام المفتوحة. بقية عناصر القاعدة والسجلات المغلقة تظل محفوظة." else "سيُحذف هذا العنصر فقط من قاعدة هذا التاريخ.")
                                },
                                confirmButton = {
                                    TextButton(onClick = {
                                        runCatching {
                                            val ruleId = requireNotNull(pending.sourceRuleId)
                                            if (pending.origin == PlanRuleOrigin.ROUTINE) {
                                                quranRuleRepository.removeRoutineItem(presentation.date, ruleId, pending.item.id)
                                            } else {
                                                quranRuleRepository.removeScheduledItem(presentation.date, ruleId, pending.item.id)
                                            }
                                        }.onSuccess {
                                            pendingDeleteQuranRule = null
                                            mutationError = "تم حذف الورد من قواعد V2."
                                            onQuranRuleChanged()
                                        }.onFailure {
                                            mutationError = it.message ?: "تعذر حذف الورد القرآني."
                                        }
                                    }) { Text("حذف") }
                                },
                                dismissButton = {
                                    TextButton(onClick = { pendingDeleteQuranRule = null }) { Text("إلغاء") }
                                }
                            )
                        }
                        if (showCloseConfirmation) {
                            AlertDialog(
                                onDismissRequest = { showCloseConfirmation = false },
                                title = { Text("تأكيد إغلاق اليوم") },
                                text = {
                                    Text("سيتم تثبيت عناصر اليوم وتقدم الأذكار والقرآن والصلاة في سجل غير قابل للتعديل. هل تريد المتابعة؟")
                                },
                                confirmButton = {
                                    TextButton(
                                        onClick = {
                                            runCatching {
                                                v2ClosureCoordinator.close(
                                                    presentation.date,
                                                    java.time.ZoneId.systemDefault().id
                                                )
                                            }.onSuccess {
                                                showCloseConfirmation = false
                                                mutationError = "تم حفظ سجل اليوم وإغلاقه. أصبح العرض للقراءة فقط."
                                                onQuranRuleChanged()
                                            }.onFailure {
                                                mutationError = it.message ?: "تعذر إغلاق اليوم؛ لم نغيّر السجل."
                                            }
                                        }
                                    ) { Text("تأكيد الإغلاق") }
                                },
                                dismissButton = {
                                    TextButton(onClick = { showCloseConfirmation = false }) {
                                        Text("رجوع")
                                    }
                                }
                            )
                        }
                        if (showAdhkarEditor || editingAdhkar != null) {
                            val editing = editingAdhkar
                            val editingSchedule = editing?.sourceRuleId?.let { ruleId ->
                                appointmentBundle.routines.firstOrNull { it.id == ruleId }
                                    ?.let { Triple(it.recurrence, it.activeUntil, it.activeFrom) }
                                    ?: appointmentBundle.scheduledRules.firstOrNull { it.id == ruleId }
                                        ?.let { Triple(it.recurrence, it.activeUntil, it.activeFrom) }
                            }
                            val editingDate = (editingSchedule?.first as? PlanRecurrence.Once)?.date
                                ?: editingSchedule?.third?.takeIf { it.isAfter(presentation.date) }
                                ?: presentation.date
                            val personalDhikrOptions = adhkarOptions.filter { it.id.startsWith("personal:") }
                            val initialSelection = editing?.item?.let { item ->
                                val personalItem = personalDhikrOptions.firstOrNull {
                                    it.canonicalDhikrId == item.canonicalContentId || it.id == item.canonicalContentId
                                }
                                val placement = officialPlacementById[item.sourcePlacementId] ?: v11PlacementById[item.sourcePlacementId]
                                    ?: personalItem?.let { personalDhikrPlacement(it, personalDhikrOptions.indexOf(it) + 1) }
                                val content = officialDhikrById[item.canonicalContentId] ?: v11DhikrById[item.canonicalContentId]
                                    ?: personalItem?.let(::personalDhikrContent)
                                if (placement != null && content != null) {
                                    listOf(SelectedAdhkarPlacement(content, placement, null, item.adhkarGroupId, item.adhkarGroupName))
                                } else emptyList()
                            }.orEmpty()
                            DailyPlanAdhkarRuleEditorDialog(
                                activeDate = editingDate,
                                sourcePackage = if (editing != null && editing.item.sourcePlacementId !in officialPlacementById) {
                                    v11ContentPackage
                                } else officialSourcePackage,
                                personalDhikrOptions = personalDhikrOptions,
                                libraryDhikrOptions = adhkarOptions,
                                selectionSession = adhkarEditorSession,
                                initialRoutine = editingSchedule?.first?.let { it !is PlanRecurrence.Once }
                                    ?: (editing?.origin == PlanRuleOrigin.ROUTINE || (editing == null && adhkarInitialRoutine)),
                                initialRecurrence = editingSchedule?.first,
                                initialActiveUntil = editingSchedule?.second,
                                initialSelection = initialSelection,
                                initialSchedulePlacement = editing?.let { projected ->
                                    when (projected.placement) {
                                        PlanPlacement.MORNING, PlanPlacement.EVENING, PlanPlacement.THROUGHOUT_DAY -> projected.placement
                                        else -> PlanPlacement.MORNING
                                    }
                                } ?: PlanPlacement.MORNING,
                                initialScheduledAt = editing?.item?.scheduledAt,
                                onDismiss = { showAdhkarEditor = false; editingAdhkar = null },
                                onSave = { selections, groupName, sourceSelections, directDhikrIds, schedulePlacement, scheduledAt, recurrence, activeUntil, linkedGroupId ->
                                    runCatching {
                                        if (editing != null) {
                                            require(selections.size == 1) { "تعديل الذكر يقبل ذكرًا واحدًا فقط." }
                                            val selection = selections.single()
                                            val replacement = AdhkarPlanItemFactory.fromCanonical(
                                                content = selection.content,
                                                placement = selection.placement,
                                                planItemId = editing.item.id,
                                                targetCountOverride = resolveAdhkarTarget(
                                                    selection.placement.id, selection.adhkarGroupId,
                                                    selection.targetCountOverride ?: selection.placement.repetition.defaultCount ?: 1
                                                ),
                                                adhkarGroupId = selection.adhkarGroupId,
                                                adhkarProgressContextId = selection.adhkarGroupId
                                            ).copy(
                                                id = editing.item.id,
                                                scheduledAt = scheduledAt,
                                                adhkarGroupName = selection.adhkarGroupName
                                            )
                                            adhkarRuleRepository.updateItem(
                                                editingDate, requireNotNull(editing.sourceRuleId), editing.item.id,
                                                replacement, schedulePlacement, recurrence, activeUntil, updateSchedule = true
                                            )
                                        } else {
                                            if (linkedGroupId == null) require(!groupName.isNullOrBlank()) { "اسم مجموعة الأذكار مطلوب." }
                                            val uniqueSelections = selections.distinctBy { it.content.id }
                                            require(uniqueSelections.isNotEmpty()) { "اختر مجموعة أو ذكرًا واحدًا على الأقل من شجرة V13." }
                                            require(!scheduledAt.isNullOrBlank()) { "اختيار وقت ظهور الأذكار إلزامي." }
                                            val groupController = UserDhikrGroupManagementController(
                                                SharedPreferencesUserDhikrGroupRepository(context.applicationContext)
                                            )
                                            val createdGroup = linkedGroupId == null
                                            val groupId = linkedGroupId ?: UUID.randomUUID().toString()
                                            try {
                                                val savedGroup = if (createdGroup) {
                                                    val canonicalAliases = adhkarOptions.associate { it.id to it.canonicalDhikrId } +
                                                        adhkarOptions.associate { it.canonicalDhikrId to it.canonicalDhikrId }
                                                    val normalizedDirectIds = directDhikrIds.map { canonicalAliases[it] ?: it }.distinct()
                                                    require(normalizedDirectIds.all { it in uniqueSelections.map { item -> item.content.id }.toSet() }) {
                                                        "توجد عضوية مباشرة خارج محتويات المجموعة المختارة."
                                                    }
                                                    groupController.saveGroup(
                                                        groupId = null,
                                                        newGroupId = groupId,
                                                        name = groupName!!.trim(),
                                                        description = "",
                                                        colorHex = "#2F8F78",
                                                        orderedDhikrIds = uniqueSelections.map { it.content.id },
                                                        directDhikrIds = normalizedDirectIds,
                                                        sourceSelections = sourceSelections,
                                                        nowEpochMillis = System.currentTimeMillis()
                                                    )
                                                    groupController.load().groups.singleOrNull { it.id == groupId }
                                                        ?: error("تم إرسال المجموعة للحفظ لكن تعذرت قراءتها بعد الحفظ.")
                                                } else {
                                                    groupController.load().groups.singleOrNull { it.id == groupId }
                                                        ?: error("المجموعة المحفوظة لم تعد موجودة؛ حدّث إدارة المجموعات ثم أعد المحاولة.")
                                                }
                                                val canonicalAliases = adhkarOptions.associate { it.id to it.canonicalDhikrId } +
                                                    adhkarOptions.associate { it.canonicalDhikrId to it.canonicalDhikrId }
                                                fun canonicalMemberId(id: String): String = canonicalAliases[id] ?: id
                                                val canonicalMemberIds = uniqueSelections.map { it.content.id }.toSet()
                                                val savedMemberIds = savedGroup.dhikrIds.map(::canonicalMemberId)
                                                check(savedMemberIds.distinct().toSet() == canonicalMemberIds) {
                                                    "محتويات المجموعة المحفوظة لا تطابق الأذكار المختارة؛ لم يتم إنشاء رابط ناقص."
                                                }
                                                val orderedSelections = uniqueSelections.sortedBy { selection ->
                                                    savedMemberIds.indexOf(selection.content.id).let { if (it < 0) Int.MAX_VALUE else it }
                                                }
                                                val planLinkId = UUID.randomUUID().toString()
                                                val ruleRecurrence = recurrence?.takeUnless { it is PlanRecurrence.Once }
                                                val drafts = orderedSelections.map { selection ->
                                                    val target = resolveAdhkarTarget(
                                                        selection.placement.id, groupId,
                                                        selection.placement.repetition.defaultCount ?: 1
                                                    )
                                                    val item = AdhkarPlanItemFactory.fromCanonical(
                                                        content = selection.content,
                                                        placement = selection.placement,
                                                        planItemId = selection.placement.id + "::group::" + groupId + "::link::" + planLinkId,
                                                        targetCountOverride = target,
                                                        adhkarGroupId = groupId,
                                                        adhkarProgressContextId = groupId
                                                    ).copy(
                                                        title = selection.content.titleAr,
                                                        scheduledAt = scheduledAt,
                                                        adhkarGroupName = savedGroup.name
                                                    )
                                                    DailyPlanRuleDraft(
                                                        ruleId = "adhkar-" + UUID.randomUUID(),
                                                        placement = schedulePlacement,
                                                        item = item,
                                                        recurrence = ruleRecurrence,
                                                        activeUntil = activeUntil
                                                    )
                                                }
                                                adhkarAuthoringRepository.addRulesAndVerify(presentation.date, drafts)
                                            } catch (failure: Throwable) {
                                                if (createdGroup) {
                                                    // A post-save verification failure must not delete a group
                                                    // that is already referenced by persisted plan rules.
                                                    val groupHasPersistedPlanLinks = runCatching {
                                                        val persisted = DailyPlanRuleStore(context.applicationContext).load()
                                                        (persisted.routines.flatMap { it.items } +
                                                            persisted.scheduledRules.flatMap { it.items })
                                                            .any { it.adhkarGroupId == groupId }
                                                    }.getOrDefault(true)
                                                    if (!groupHasPersistedPlanLinks) {
                                                        runCatching { groupController.delete(groupId) }
                                                    }
                                                }
                                                throw failure
                                            }
                                        }
                                    }.fold(
                                        onSuccess = {
                                            showAdhkarEditor = false
                                            editingAdhkar = null
                                            selectedWorkspace = DailyPlanV2Workspace.VIEW
                                            selectedViewAxis = PlanAxis.ADHKAR
                                            mutationError = if (editing != null) "تم تعديل الذكر." else if (linkedGroupId != null) "تم ربط المجموعة المحفوظة بالخطة دون نسخ محتوياتها." else "تم إنشاء مجموعة $groupName وربطها بالخطة."
                                            onQuranRuleChanged()
                                            null
                                        },
                                        onFailure = { failure -> failure.message ?: "تعذر حفظ وربط مجموعة الأذكار بالخطة." }
                                    )
                                }
                            )
                        }
                        if (showQuranEditor) {
                            DailyPlanQuranRuleEditorDialog(
                                activeDate = presentation.date,
                                initialItem = editingQuranItem?.item,
                                initialRoutine = quranInitialRoutine,
                                isRoutineEdit = editingQuranItem?.origin == PlanRuleOrigin.ROUTINE,
                                surahNames = installedSurahNames,
                                juzLabels = installedJuzLabels,
                                hizbLabels = installedHizbLabels,
                                existingItems = createdQuranItems,
                                onDismiss = { showQuranEditor = false; editingQuranItem = null },
                                onSave = { title, kind, reference, scheduledAt, recurrence, activeUntil ->
                                    runCatching {
                                        val editing = editingQuranItem
                                        if (editing != null) {
                                            val ruleId = requireNotNull(editing.sourceRuleId)
                                            val replacement = editing.item.copy(
                                                title = title,
                                                scheduledAt = scheduledAt,
                                                quranTarget = QuranPlanTarget(kind, reference)
                                            )
                                            val hasReadingProgress = progress?.projectedQuranPageProgress
                                                ?.get(editing.projectionId)?.visitedPages?.isNotEmpty() == true
                                            require(!hasReadingProgress || editing.item.quranTarget == replacement.quranTarget) {
                                                "لا يمكن تغيير موضع المصحف بعد بدء تسجيل القراءة؛ يمكنك تعديل الاسم والوقت فقط."
                                            }
                                            if (editing.origin == PlanRuleOrigin.ROUTINE) {
                                                quranRuleRepository.updateRoutineItem(presentation.date, ruleId, editing.item.id, replacement)
                                            } else {
                                                quranRuleRepository.updateScheduledItem(presentation.date, ruleId, editing.item.id, replacement)
                                            }
                                        } else {
                                            val item = PlanItem(
                                                id = UUID.randomUUID().toString(),
                                                axis = PlanAxis.QURAN,
                                                title = title,
                                                scheduledAt = scheduledAt,
                                                quranTarget = QuranPlanTarget(kind, reference)
                                            )
                                            if (recurrence == null) {
                                                quranRuleRepository.addOneTimeRule(
                                                    ruleId = "quran-once-${UUID.randomUUID()}",
                                                    date = presentation.date,
                                                    item = item
                                                )
                                            } else {
                                                quranRuleRepository.createRoutineRule(
                                                    date = presentation.date,
                                                    ruleId = "quran-routine-${UUID.randomUUID()}",
                                                    item = item,
                                                    recurrence = recurrence,
                                                    activeUntil = activeUntil
                                                )
                                            }
                                        }
                                    }.onSuccess {
                                        showQuranEditor = false
                                        selectedWorkspace = DailyPlanV2Workspace.VIEW
                                        selectedViewAxis = PlanAxis.QURAN
                                        mutationError = if (editingQuranItem != null) {
                                            "تم تحديث الورد مع الحفاظ على هويته وتقدمه."
                                        } else if (recurrence == null) {
                                            "تم حفظ الورد المجدول في قواعد V2."
                                        } else {
                                            "تم حفظ الورد ضمن الجدول المتكرر في قواعد V2."
                                        }
                                        editingQuranItem = null
                                        onQuranRuleChanged()
                                    }.onFailure {
                                        mutationError = it.message ?: "تعذر حفظ الورد القرآني."
                                    }
                                }
                            )
                        }
                    }
                    is DailyPlanDashboardV2Presentation.Closed -> {
                        Text("اليوم مغلق — سجل ثابت لا يُعاد احتسابه ولا يقبل التعديل.", color = palette.accent, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        Text(
                            "${presentation.snapshot.recordedItemCount} من ${presentation.snapshot.totalItemCount} عنصر مسجل • ${(presentation.snapshot.overallScore * 100).toInt()}% إنجاز",
                            color = palette.text,
                            fontSize = 11.sp
                        )
                        LinearProgressIndicator(
                            progress = { presentation.snapshot.overallScore.toFloat().coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth(),
                            color = palette.accent
                        )
                    }
                    is DailyPlanDashboardV2Presentation.ClosedV2 -> {
                        Text("اليوم مغلق في أرشيف V2 — سجل ثابت لا يُعاد احتسابه ولا يقبل التعديل.", color = palette.accent, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        Text(
                            "${presentation.snapshot.recordedItemCount} من ${presentation.snapshot.totalItemCount} عنصر مسجل • ${(presentation.snapshot.overallScore * 100).toInt()}% إنجاز",
                            color = palette.text,
                            fontSize = 11.sp
                        )
                        LinearProgressIndicator(
                            progress = { presentation.snapshot.overallScore.toFloat().coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth(),
                            color = palette.accent
                        )
                        DailyPlanV2ClosedArchiveDetails(
                            snapshot = presentation.snapshot,
                            palette = palette,
                            surahNames = installedSurahNames
                        )
                    }
                    is DailyPlanDashboardV2Presentation.LegacyFallback -> {
                        Text("تعذر تحميل بيانات هذا التاريخ في مساحة الخطة الحالية.", color = palette.accent, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        Text("لم يتم عرض بيانات غير متحقق منها أو تغيير أي سجل محفوظ.", color = palette.muted, fontSize = 10.sp)
                        Text("سبب التعذر: ${presentation.reason}", color = palette.muted, fontSize = 10.sp)
                        TextButton(onClick = onRetry) { Text("إعادة المحاولة", color = palette.accent) }
                    }
                }
                    }
                }
            }
        }
    }

@Composable
private fun DailyPlanCreateAxisCard(
    modifier: Modifier = Modifier,
    palette: Palette,
    accent: Color,
    icon: AzkarIconKind,
    title: String,
    description: String,
    singleActionLabel: String,
    onSingleAction: () -> Unit,
    extraAction: (@Composable () -> Unit)? = null
) {
    Surface(
        modifier = modifier.fillMaxWidth()
            .border(1.2.dp, accent.copy(alpha = 0.34f), RoundedCornerShape(AzkarVisualTokens.DAILY_PLAN_CARD_RADIUS_DP.dp)),
        shape = RoundedCornerShape(AzkarVisualTokens.DAILY_PLAN_CARD_RADIUS_DP.dp),
        color = androidx.compose.ui.graphics.lerp(palette.surface, accent, 0.075f),
        tonalElevation = 0.dp,
        shadowElevation = 6.dp
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Box(
                modifier = Modifier.fillMaxWidth().height(AzkarVisualTokens.DAILY_PLAN_ACCENT_BAR_HEIGHT_DP.dp)
                    .background(accent)
            )
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 13.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    AzkarGlassIconTile(
                        modifier = Modifier.size(38.dp),
                        accent = accent,
                        surface = palette.surface,
                        glow = 0f,
                        enabled = true
                    ) {
                        AzkarSemanticIcon(icon, tint = accent, modifier = Modifier.size(21.dp))
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(title, color = palette.text, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Text(description, color = ensureContrast(palette.muted, listOf(palette.surface), minimum = 4.5), fontSize = 10.sp)
                    }
                }
                TextButton(
                    modifier = Modifier.fillMaxWidth()
                        .border(1.dp, accent.copy(alpha = 0.30f), RoundedCornerShape(12.dp)),
                    onClick = onSingleAction
                ) {
                    Text(singleActionLabel, color = accent, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }
                extraAction?.invoke()
            }
        }
    }
}

private fun dailyPlanAxisAccent(axis: PlanAxis?, palette: Palette): Color {
    // Keep the whole workspace within the current matte accent system.
    // Axis identity is carried by its icon and label, not unrelated legacy hues.
    val tonalAccent = when (axis) {
        PlanAxis.ADHKAR -> palette.accent
        PlanAxis.QURAN -> palette.accent.copy(alpha = 0.92f)
        PlanAxis.PRAYER -> palette.accent.copy(alpha = 0.84f)
        null -> palette.accent
    }
    return ensureContrast(tonalAccent, listOf(palette.background, palette.surface), minimum = 4.5)
}

private fun placementLabel(value: PlanPlacement): String = when (value) {
    PlanPlacement.MORNING -> "أوراد الصباح"
    PlanPlacement.EVENING -> "أوراد المساء"
    PlanPlacement.THROUGHOUT_DAY -> "على مدار اليوم"
    PlanPlacement.QURAN -> "القرآن الكريم"
    PlanPlacement.PRAYER -> "الصلاة"
    PlanPlacement.UNSPECIFIED -> "أذكار بفترة حرة"
}



@Composable
private fun DailyPlanV2SegmentChoice(
    modifier: Modifier = Modifier,
    label: String,
    selected: Boolean,
    palette: Palette,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier.clip(RoundedCornerShape(14.dp)).clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = if (selected) palette.accent.copy(alpha = 0.22f) else palette.background.copy(alpha = 0.30f),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (selected) palette.accent.copy(alpha = 0.82f) else palette.accent.copy(alpha = 0.18f)
        )
    ) {
        Text(
            label,
            modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
            color = if (selected) palette.accent else palette.muted,
            fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            textAlign = TextAlign.Center
        )
    }
}

/** Recover the canonical body from the immutable text snapshot stored with a V2 plan item. */
private fun adhkarBodyFromStoredDetail(detail: String): String =
    detail.substringBefore("\n\nعدد التكرار كما ورد في المصدر:")
        .substringBefore("\n\nعدد التكرار المعتمد لهذه الخطة:")
        .substringBefore("\n\nالتوقيت كما ورد في المصدر:")
        .trim()

private fun axisLabel(value: PlanAxis): String = when (value) {
    PlanAxis.PRAYER -> "الصلاة"
    PlanAxis.ADHKAR -> "الأذكار"
    PlanAxis.QURAN -> "القرآن"
}

private fun originLabel(value: PlanRuleOrigin): String = when (value) {
    PlanRuleOrigin.ROUTINE -> "متكرر"
    PlanRuleOrigin.SCHEDULED -> "مجدول"
    PlanRuleOrigin.DATE_OVERRIDE -> "خاص بهذا اليوم"
}


private fun applyV2DefaultPrayerCompletion(
    day: ai.bfb.azkar.domain.prayer.PrayerAccountabilityDay,
    itemId: String,
    completed: Boolean,
    target: Int
): ai.bfb.azkar.domain.prayer.PrayerAccountabilityDay {
    val prayerName = itemId.substringAfterLast('-').uppercase()
    val prayer = ai.bfb.azkar.domain.prayer.FardPrayer.entries
        .firstOrNull { it.name == prayerName }
    if (itemId == "prayer-default-qiyam") {
        return day.copy(night = day.night.copy(qiyamRakaat = if (completed) maxOf(1, target) else 0))
    }
    if (itemId == "prayer-default-shaf-witr") {
        return day.copy(night = day.night.copy(shafAndWitrRakaat = if (completed) maxOf(1, target).coerceAtMost(11) else 0))
    }
    if (prayer == null) return day
    val current = day.record(prayer)
    val updated = when {
        itemId.startsWith("prayer-default-fard-") -> current.copy(
            outcome = if (!completed) ai.bfb.azkar.domain.prayer.PrayerOutcome.NOT_RECORDED
                else if (current.outcome == ai.bfb.azkar.domain.prayer.PrayerOutcome.IN_JAMAAH)
                    ai.bfb.azkar.domain.prayer.PrayerOutcome.IN_JAMAAH
                else ai.bfb.azkar.domain.prayer.PrayerOutcome.ON_TIME,
            missedReason = null,
            makeupCompleted = false,
            firstJamaahCompleted = completed && current.outcome == ai.bfb.azkar.domain.prayer.PrayerOutcome.IN_JAMAAH &&
                current.firstJamaahCompleted
        )
        itemId.startsWith("prayer-default-rawatib-before-") -> current.copy(
            rawatibBeforeCompleted = if (completed) prayer.rawatibBeforeRequired else 0
        )
        itemId.startsWith("prayer-default-rawatib-after-") -> current.copy(
            rawatibAfterCompleted = if (completed) prayer.rawatibAfterRequired else 0
        )
        itemId.startsWith("prayer-default-adhan-response-") -> current.copy(adhanResponseCompleted = completed)
        itemId.startsWith("prayer-default-adhan-dua-") -> current.copy(duaAfterAdhanCompleted = completed)
        itemId.startsWith("prayer-default-post-adhkar-") -> current.copy(postPrayerAdhkarCompleted = completed)
        else -> current
    }
    return day.replace(updated)
}


private fun isV2DefaultPrayerCompleted(
    day: ai.bfb.azkar.domain.prayer.PrayerAccountabilityDay,
    itemId: String
): Boolean {
    val prayerName = itemId.substringAfterLast('-').uppercase()
    val prayer = ai.bfb.azkar.domain.prayer.FardPrayer.entries.firstOrNull { it.name == prayerName }
    if (itemId == "prayer-default-qiyam") return day.night.qiyamRakaat > 0
    if (itemId == "prayer-default-shaf-witr") return day.night.shafAndWitrRakaat > 0
    if (prayer == null) return false
    val record = day.record(prayer)
    return when {
        itemId.startsWith("prayer-default-fard-") ->
            record.outcome == ai.bfb.azkar.domain.prayer.PrayerOutcome.ON_TIME ||
                record.outcome == ai.bfb.azkar.domain.prayer.PrayerOutcome.IN_JAMAAH
        itemId.startsWith("prayer-default-rawatib-before-") ->
            record.rawatibBeforeCompleted >= prayer.rawatibBeforeRequired
        itemId.startsWith("prayer-default-rawatib-after-") ->
            record.rawatibAfterCompleted >= prayer.rawatibAfterRequired
        itemId.startsWith("prayer-default-adhan-response-") -> record.adhanResponseCompleted
        itemId.startsWith("prayer-default-adhan-dua-") -> record.duaAfterAdhanCompleted
        itemId.startsWith("prayer-default-post-adhkar-") -> record.postPrayerAdhkarCompleted
        else -> false
    }
}


@Composable
private fun DailyPlanVerticalDragHandle(
    itemId: String,
    siblingIds: List<String>,
    rowCenters: MutableMap<String, Float>,
    accent: androidx.compose.ui.graphics.Color,
    onDrop: (String) -> Unit
) {
    var handleCenterY by remember(itemId) { mutableFloatStateOf(0f) }
    Box(
        modifier = Modifier.size(AzkarVisualTokens.DAILY_PLAN_MIN_TOUCH_TARGET_DP.dp)
            .onGloballyPositioned { coordinates ->
                handleCenterY = coordinates.positionInRoot().y + coordinates.size.height / 2f
                rowCenters[itemId] = handleCenterY
            }
            .pointerInput(itemId, siblingIds) {
                var draggedCenterY = 0f
                var targetId: String? = null
                detectDragGesturesAfterLongPress(
                    onDragStart = { touch ->
                        draggedCenterY = handleCenterY + touch.y - size.height / 2f
                        targetId = itemId
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        draggedCenterY += dragAmount.y
                        targetId = siblingIds.asSequence()
                            .filter { it != itemId && rowCenters.containsKey(it) }
                            .minByOrNull { kotlin.math.abs((rowCenters[it] ?: Float.MAX_VALUE) - draggedCenterY) }
                    },
                    onDragEnd = {
                        targetId?.takeIf { it != itemId }?.let(onDrop)
                        targetId = null
                    },
                    onDragCancel = { targetId = null }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            Icons.Default.DragHandle,
            contentDescription = "اضغط مطولًا واسحب لإعادة ترتيب الذكر",
            tint = accent,
            modifier = Modifier.size(24.dp)
        )
    }
}

internal fun dailyPlanAllAdhkarCumulativeTotal(
    unscopedTotals: Map<String, Int>,
    contextualTotals: Map<String, Int>
): Long = unscopedTotals.values.sumOf { it.toLong() } + contextualTotals.values.sumOf { it.toLong() }
