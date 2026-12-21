package ai.bfb.azkar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.padding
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
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ai.bfb.azkar.data.dailyplan.DailyPlanAdhkarRuleRepository
import ai.bfb.azkar.data.dailyplan.DailyPlanDashboardSource
import ai.bfb.azkar.data.dailyplan.DailyPlanDashboardSourceResolver
import ai.bfb.azkar.data.dailyplan.DailyPlanProjectionCoordinator
import ai.bfb.azkar.data.dailyplan.DailyPlanVerifiedMigrationReader
import ai.bfb.azkar.data.dailyplan.DailyPlanDashboardV2Presentation
import ai.bfb.azkar.data.dailyplan.DailyPlanDateProgressStore
import ai.bfb.azkar.data.dailyplan.DailyPlanDhikrProgressStore
import ai.bfb.azkar.data.dailyplan.DailyPlanV2PrayerProgressStore
import ai.bfb.azkar.data.dailyplan.DailyPlanQuranRuleRepository
import ai.bfb.azkar.data.dailyplan.DailyPlanPrayerGoalRuleRepository
import ai.bfb.azkar.data.dailyplan.DailyPlanRuleAuthoringRepository
import ai.bfb.azkar.data.dailyplan.DailyPlanRuleDraft
import ai.bfb.azkar.data.dailyplan.AdhkarPlanItemFactory
import ai.bfb.azkar.data.quran.QuranOfflinePackageRepository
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


/**
 * Standalone V2 destination. It owns its date and projection lifecycle and is
 * deliberately not embedded in the legacy V1 dashboard.
 */
@Composable
internal fun DailyPlanDashboardV2Screen(
    palette: Palette,
    contentRevision: Int,
    onBack: () -> Unit,
    onOpenQuran: (ProjectedPlanItem, LocalDate) -> Unit
) {
    val context = LocalContext.current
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
    var selectedDate by remember { mutableStateOf(operationalToday) }
    var refreshToken by remember { mutableIntStateOf(0) }
    var showMonthCalendar by remember { mutableStateOf(false) }
    var calendarMonth by remember { mutableStateOf(YearMonth.from(operationalToday)) }
    var calendarFocusDate by remember { mutableStateOf(operationalToday) }
    var monthCalendar by remember { mutableStateOf<DailyPlanMonthCalendar?>(null) }
    var monthCalendarError by remember { mutableStateOf<String?>(null) }
    val monthCalendarSource = remember(context, resolver, closureStore) {
        DailyPlanV2MonthCalendarDataSource(
            resolver = resolver,
            closureCoordinator = DailyPlanV2ClosureCoordinator(
                context.applicationContext,
                closureStore = closureStore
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
    LaunchedEffect(selectedDate, refreshToken) {
        loading = true
        source = withContext(Dispatchers.IO) { resolver.resolve(selectedDate) }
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
    Column(
        modifier = Modifier.fillMaxSize().then(if (isEmeraldSanctuaryBackground(palette.background)) Modifier.emeraldSanctuaryBackground(palette.background, palette.accent) else Modifier.background(palette.background)).verticalScroll(rememberScrollState()).padding(horizontal = 14.dp, vertical = 12.dp).wrapContentWidth(Alignment.CenterHorizontally).widthIn(max = 1080.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "رجوع", tint = palette.text)
            }
            Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("الخطة اليومية V2", color = palette.text, fontSize = 16.sp, fontWeight = FontWeight.Bold)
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
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = { selectedDate = selectedDate.minusDays(1) }) {
                Icon(Icons.Default.ChevronRight, contentDescription = null, tint = palette.text)
                Text("اليوم السابق", color = palette.text, fontSize = 11.sp)
            }
            TextButton(onClick = {
                selectedDate = runCatching { currentDailyPlanOperationalDate(context) }.getOrDefault(LocalDate.now())
                calendarFocusDate = selectedDate
                calendarMonth = YearMonth.from(selectedDate)
            }) { Text("العودة لليوم", color = palette.accent, fontSize = 11.sp) }
            TextButton(onClick = { selectedDate = selectedDate.plusDays(1) }) {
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
        }) { Text(if (showMonthCalendar) "إخفاء التقويم" else "فتح التقويم الشهري", color = palette.accent) }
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
                        selectedDate = date
                        calendarFocusDate = date
                        calendarMonth = YearMonth.from(date)
                        showMonthCalendar = false
                    },
                    onClose = { showMonthCalendar = false }
                )
                monthCalendarError != null -> Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("تعذر تحميل تقويم V2 من بياناته المعتمدة. لم نستخدم بيانات V1.", color = palette.muted, fontSize = 10.sp)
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
            operationalToday = operationalToday,
            onOpenQuran = onOpenQuran,
            onQuranRuleChanged = {
                refreshToken++
                runCatching { DailyPlanAlarmScheduler.scheduleUpcoming(context.applicationContext) }
            }
        )
    }
}

private enum class DailyPlanV2Workspace { CREATE, VIEW, ACHIEVEMENT }

/**
 * V2 workspace content. Mutations go only to the date-scoped V2 progress
 * ledger; the legacy V1 plan store is never written from this screen.
 */
@Composable
internal fun DailyPlanDashboardV2Content(
    source: DailyPlanDashboardSource?,
    palette: Palette,
    loading: Boolean,
    contentRevision: Int,
    operationalToday: LocalDate,
    onOpenQuran: (ProjectedPlanItem, java.time.LocalDate) -> Unit = { _, _ -> },
    onQuranRuleChanged: () -> Unit = {}
) {
    val context = LocalContext.current
    var selectedWorkspace by remember { mutableStateOf(DailyPlanV2Workspace.CREATE) }
    var selectedViewAxis by remember { mutableStateOf<PlanAxis?>(null) }
    var achievementPeriod by remember { mutableStateOf(AchievementPeriod.DAY) }
    var achievementSummary by remember(source, achievementPeriod) { mutableStateOf<AchievementPeriodSummary?>(null) }
    val closureStore = remember(context) { DailyPlanClosureStore(context.applicationContext) }
    val archiveStore = remember(context) {
        DailyPlanV2ClosureArchiveStore(context.applicationContext, closureStore)
    }
    val closureCoordinator = remember(context) {
        DailyPlanV2ClosureCoordinator(context.applicationContext, closureStore = closureStore)
    }
    val achievementRepository = remember(context) {
        DailyPlanV2AchievementRepository(closureStore, closureCoordinator, archiveStore)
    }
    var installedSurahNames by remember(context) { mutableStateOf<Map<Int, String>>(emptyMap()) }
    var installedAyahCounts by remember(context) { mutableStateOf<Map<Int, Int>>(emptyMap()) }
    var v11ContentPackage by remember(context) { mutableStateOf<ContentPackage?>(null) }
    LaunchedEffect(context, contentRevision) {
        val installedQuran = withContext(Dispatchers.IO) {
            runCatching { QuranOfflinePackageRepository(context.applicationContext).load() }.getOrNull()
        }
        installedSurahNames = installedQuran?.surahArabicNames.orEmpty()
        installedAyahCounts = installedQuran?.ayahs?.groupingBy { it.surahNumber }?.eachCount().orEmpty()
        v11ContentPackage = withContext(Dispatchers.IO) {
            runCatching {
                val repository = LocalContentRepository(context.applicationContext)
                val current = repository.current()?.takeIf { it.contentVersion == "encyclopedia-matrix-draft" }
                current ?: repository.stagedRevisions()
                    .filter { it.contentVersion == "encyclopedia-matrix-draft" }
                    .maxByOrNull { it.batch.revision }
            }.getOrNull()
        }
    }
    val progressStore = remember(context) { DailyPlanDateProgressStore(context.applicationContext) }
    val dhikrProgressStore = remember(context) { DailyPlanDhikrProgressStore(context.applicationContext) }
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
    val openV2Date = if (loading) null else (source as? DailyPlanDashboardSource.OpenV2)?.date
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
    var quranInitialRoutine by remember { mutableStateOf(false) }
    var editingQuranItem by remember { mutableStateOf<ProjectedPlanItem?>(null) }
    var pendingDeleteQuranRule by remember { mutableStateOf<ProjectedPlanItem?>(null) }
    var showCloseConfirmation by remember { mutableStateOf(false) }
    val v2ClosureCoordinator = remember(context) { ai.bfb.azkar.data.dailyplan.DailyPlanV2ClosureCoordinator(context.applicationContext) }
    var showAdhkarEditor by remember { mutableStateOf(false) }
    var pendingDeleteAdhkar by remember { mutableStateOf<ProjectedPlanItem?>(null) }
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
            (source as? DailyPlanDashboardSource.OpenV2)?.date
                ?.let { runCatching { dhikrProgressStore.load(it).counts }.getOrDefault(emptyMap()) }
                ?: emptyMap()
        )
    }
    var prayerProgressDay by remember(source) {
        mutableStateOf(
            (source as? DailyPlanDashboardSource.OpenV2)?.date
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
        dailyDhikrCounts = dhikrProgressStore.load(date).counts
        prayerProgressDay = prayerProgressStore.load(date)
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        color = palette.background,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AzkarGlassIconTile(
                    modifier = Modifier.size(46.dp),
                    accent = palette.accent,
                    glow = 0.18f,
                    enabled = true
                ) {
                    AzkarSemanticIcon(AzkarIconKind.PLAN, tint = palette.accent, modifier = Modifier.size(27.dp))
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("مساحة خطتك اليومية", color = palette.text, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    Text("وردك • عبادتك • إنجازك", color = palette.accent, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                    Text("أنشئ خطتك وتابع تقدمك بهدوء لكل يوم.", color = palette.muted, fontSize = 10.sp)
                }
            }
            when {
                loading -> Text("جارٍ التحقق من بيانات التاريخ المحدد…", color = palette.muted, fontSize = 11.sp)
                source == null -> Text("لم تكتمل قراءة مصدر الخطة بعد.", color = palette.muted, fontSize = 11.sp)
                else -> when (val presentation = DailyPlanDashboardV2Presentation.from(source)) {
                    is DailyPlanDashboardV2Presentation.Open -> {
                        val itemCount = presentation.sections.sumOf { section ->
                            section.items.count { projected ->
                                val item = projected.item
                                item.axis != PlanAxis.PRAYER ||
                                    !item.id.startsWith("prayer-default-") ||
                                    item.id in visiblePrayerItemIds
                            }
                        }
                        Text(
                            "${presentation.date.format(DateTimeFormatter.ofPattern("EEEE d MMMM", Locale("ar", "EG")))} • $itemCount عنصر • ${presentation.routineRuleIds.size} قاعدة متكررة • ${presentation.scheduledRuleIds.size} قاعدة مجدولة",
                            color = palette.accent,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold
                        )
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
                                    onClick = { selectedWorkspace = workspace }
                                )
                            }
                        }
                        Surface(
                            modifier = Modifier.fillMaxWidth()
                                .border(1.dp, palette.accent.copy(alpha = 0.20f), RoundedCornerShape(22.dp)),
                            shape = RoundedCornerShape(22.dp),
                            color = palette.surface.copy(alpha = 0.42f),
                            tonalElevation = 0.dp,
                            shadowElevation = 0.dp
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                        if (selectedWorkspace == DailyPlanV2Workspace.CREATE) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Surface(
                                    modifier = Modifier.fillMaxWidth().border(1.dp, palette.accent.copy(alpha = 0.18f), RoundedCornerShape(18.dp)),
                                    shape = RoundedCornerShape(18.dp),
                                    color = palette.background.copy(alpha = 0.42f)
                                ) {
                                    Column(
                                        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                                            AzkarGlassIconTile(modifier = Modifier.size(34.dp), accent = palette.accent, glow = 0.12f, enabled = true) {
                                                AzkarSemanticIcon(AzkarIconKind.COLLECTIONS, tint = palette.accent, modifier = Modifier.size(20.dp))
                                            }
                                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                                Text("الأذكار", color = palette.text, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                                Text("اختيار مواضع موثقة من موسوعة V11", color = palette.muted, fontSize = 10.sp)
                                            }
                                        }
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            TextButton(modifier = Modifier.weight(1f), onClick = { adhkarInitialRoutine = true; showAdhkarEditor = true }) {
                                                Text("إضافة روتينية", color = palette.accent, fontSize = 11.sp)
                                            }
                                            TextButton(modifier = Modifier.weight(1f), onClick = { adhkarInitialRoutine = false; showAdhkarEditor = true }) {
                                                Text("إضافة غير روتينية", color = palette.muted, fontSize = 11.sp)
                                            }
                                        }
                                    }
                                }
                                Surface(
                                    modifier = Modifier.fillMaxWidth().border(1.dp, palette.accent.copy(alpha = 0.18f), RoundedCornerShape(18.dp)),
                                    shape = RoundedCornerShape(18.dp),
                                    color = palette.background.copy(alpha = 0.42f)
                                ) {
                                    Column(
                                        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                                            AzkarGlassIconTile(modifier = Modifier.size(34.dp), accent = palette.accent, glow = 0.12f, enabled = true) {
                                                AzkarSemanticIcon(AzkarIconKind.QURAN, tint = palette.accent, modifier = Modifier.size(20.dp))
                                            }
                                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                                Text("القرآن الكريم", color = palette.text, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                                Text("سورة أو جزء أو حزب أو نطاق صفحات", color = palette.muted, fontSize = 10.sp)
                                            }
                                        }
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            TextButton(modifier = Modifier.weight(1f), onClick = { quranInitialRoutine = true; showQuranEditor = true }) {
                                                Text("إضافة روتينية", color = palette.accent, fontSize = 11.sp)
                                            }
                                            TextButton(modifier = Modifier.weight(1f), onClick = { quranInitialRoutine = false; showQuranEditor = true }) {
                                                Text("إضافة غير روتينية", color = palette.muted, fontSize = 11.sp)
                                            }
                                        }
                                    }
                                }
                                Surface(
                                    modifier = Modifier.fillMaxWidth().border(1.dp, palette.accent.copy(alpha = 0.18f), RoundedCornerShape(18.dp)),
                                    shape = RoundedCornerShape(18.dp),
                                    color = palette.background.copy(alpha = 0.42f)
                                ) {
                                    Column(
                                        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                                            AzkarGlassIconTile(modifier = Modifier.size(34.dp), accent = palette.accent, glow = 0.12f, enabled = true) {
                                                AzkarSemanticIcon(AzkarIconKind.PRAYER, tint = palette.accent, modifier = Modifier.size(20.dp))
                                            }
                                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                                Text("الصلاة", color = palette.text, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                                Text("أهداف العبادة الخاصة مع إعداد الفروض والسنن", color = palette.muted, fontSize = 10.sp)
                                            }
                                        }
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            TextButton(modifier = Modifier.weight(1f), onClick = { prayerGoalInitialRoutine = true; showPrayerGoalEditor = true }) {
                                                Text("هدف روتيني", color = palette.accent, fontSize = 11.sp)
                                            }
                                            TextButton(modifier = Modifier.weight(1f), onClick = { prayerGoalInitialRoutine = false; showPrayerGoalEditor = true }) {
                                                Text("هدف غير روتيني", color = palette.muted, fontSize = 11.sp)
                                            }
                                        }
                                        TextButton(
                                            modifier = Modifier.fillMaxWidth(),
                                            enabled = prayerDefaultsReadyDate == presentation.date,
                                            onClick = { showPrayerSettings = true }
                                        ) {
                                            Text("إعداد الفروض والسنن", color = palette.accent, fontSize = 11.sp)
                                        }
                                    }
                                }
                            }
                        }
                        if (selectedWorkspace == DailyPlanV2Workspace.VIEW) {
                            if (itemCount == 0) {
                                Text("لا توجد قواعد V2 تنطبق على هذا التاريخ.", color = palette.muted, fontSize = 11.sp)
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
                                                onClick = { selectedViewAxis = axis }
                                            )
                                        }
                                }
                                val hasVisibleAxisItems = presentation.sections.any { section ->
                                    section.items.any { projected ->
                                        val item = projected.item
                                        (item.axis != PlanAxis.PRAYER ||
                                            !item.id.startsWith("prayer-default-") ||
                                            item.id in visiblePrayerItemIds) &&
                                            (selectedViewAxis == null || item.axis == selectedViewAxis)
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
                                val visibleSectionItems = section.items.filter { projected ->
                                    val item = projected.item
                                    (item.axis != PlanAxis.PRAYER ||
                                        !item.id.startsWith("prayer-default-") ||
                                        item.id in visiblePrayerItemIds) &&
                                        (selectedViewAxis == null || item.axis == selectedViewAxis)
                                }
                                if (visibleSectionItems.isNotEmpty()) {
                                    // Each plan placement is presented as a first-class group,
                                    // matching the visual hierarchy of ordinary adhkar groups.
                                    Column(
                                        modifier = Modifier.fillMaxWidth()
                                            .clip(RoundedCornerShape(18.dp))
                                            .background(palette.surface)
                                            .border(1.dp, palette.accent.copy(alpha = 0.18f), RoundedCornerShape(18.dp))
                                            .padding(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(7.dp)
                                    ) {
                                        // Collection-style group header: title, item count and
                                        // completion summary, matching the ordinary adhkar group hierarchy.
                                        val groupDhikrIds = visibleSectionItems.flatMap { projected ->
                                            val item = projected.item
                                            (item.legacyPayload?.dhikrIds.orEmpty() +
                                                listOfNotNull(item.legacyPayload?.dhikrId, item.canonicalContentId)).distinct()
                                        }.distinct()
                                        val groupCompletedCount = visibleSectionItems.sumOf { projected ->
                                            val item = projected.item
                                            val memberIds = (item.legacyPayload?.dhikrIds.orEmpty() +
                                                listOfNotNull(item.legacyPayload?.dhikrId, item.canonicalContentId)).distinct()
                                            val completedIds = progress?.taskProgress?.get(projected.projectionId)?.completedDhikrIds.orEmpty()
                                            memberIds.count { it in completedIds }
                                        }.coerceAtMost(groupDhikrIds.size)
                                        Row(
                                            modifier = Modifier.fillMaxWidth()
                                                .clip(RoundedCornerShape(13.dp))
                                                .background(palette.accent.copy(alpha = 0.09f))
                                                .border(1.dp, palette.accent.copy(alpha = 0.22f), RoundedCornerShape(13.dp))
                                                .padding(horizontal = 12.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                                Text(
                                                    placementLabel(section.placement),
                                                    color = palette.text,
                                                    fontSize = 15.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    "${groupDhikrIds.size} ذكر • ${groupCompletedCount} مكتمل",
                                                    color = palette.muted,
                                                    fontSize = 10.sp
                                                )
                                            }
                                            Text(
                                                if (groupDhikrIds.isEmpty()) "—" else "${(groupCompletedCount * 100 / groupDhikrIds.size).coerceIn(0, 100)}%",
                                                color = palette.accent,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        if (groupDhikrIds.isNotEmpty()) {
                                            androidx.compose.material3.LinearProgressIndicator(
                                                progress = { groupCompletedCount.toFloat() / groupDhikrIds.size.toFloat() },
                                                modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(4.dp)),
                                                color = palette.accent,
                                                trackColor = palette.accent.copy(alpha = 0.12f)
                                            )
                                        }
                                        visibleSectionItems.forEach { projected ->
                                            val item = projected.item
                                            val progressId = projected.projectionId
                                            val saved = progress?.taskProgress?.get(progressId)
                                            val memberIds = (item.legacyPayload?.dhikrIds.orEmpty() + listOfNotNull(item.legacyPayload?.dhikrId, item.canonicalContentId)).distinct()
                                            val prayerGoal = item.prayerGoal
                                            Column(
                                                modifier = Modifier.fillMaxWidth()
                                                    .clip(RoundedCornerShape(14.dp))
                                                    .background(palette.surface)
                                                    .border(1.dp, palette.accent.copy(alpha = 0.14f), RoundedCornerShape(14.dp))
                                                    .padding(10.dp),
                                                verticalArrangement = Arrangement.spacedBy(5.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Column(modifier = Modifier.fillMaxWidth(0.78f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                                        Text(item.title, color = palette.text, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                                                        if (item.axis == PlanAxis.QURAN) {
                                                            val targetKind = item.quranTarget?.kind?.name ?: item.legacyPayload?.quranTargetKind
                                                            val targetReference = item.quranTarget?.reference ?: item.legacyPayload?.quranTargetReference
                                                            val targetDescription = when (targetKind) {
                                                                "SURAH" -> {
                                                                    val number = targetReference?.toIntOrNull()
                                                                    val name = number?.let(installedSurahNames::get)
                                                                    if (name != null) "سورة $name" else "السورة ${targetReference.orEmpty()}"
                                                                }
                                                                "JUZ" -> "الجزء ${targetReference.orEmpty()}"
                                                                "HIZB" -> "الحزب ${targetReference.orEmpty()}"
                                                                "PAGES" -> "الصفحات ${targetReference.orEmpty().replace("-", "–")}"
                                                                else -> null
                                                            }
                                                            targetDescription?.let {
                                                                Text("موضع المصحف: $it", color = palette.accent, fontSize = 9.sp)
                                                            }
                                                        }
                                                        Text(
                                                            "${axisLabel(item.axis)} • ${originLabel(projected.origin)}",
                                                            color = palette.muted,
                                                            fontSize = 9.sp
                                                        )
                                                        (item.scheduledAt ?: prayerGoal?.executionTime?.toString())?.let { rawTime ->
                                                            runCatching { java.time.LocalTime.parse(rawTime) }.getOrNull()?.let { time ->
                                                                Text("وقت التنفيذ: ${time.format(DateTimeFormatter.ofPattern("HH:mm"))}", color = palette.accent, fontSize = 9.sp)
                                                            }
                                                        }
                                                    }
                                                    Text("الهدف ${item.target}", color = palette.accent, fontSize = 10.sp)
                                                }
                                                if (prayerGoal != null && projected.origin != PlanRuleOrigin.DATE_OVERRIDE && projected.sourceRuleId != null) {
                                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                                        TextButton(onClick = {
                                                            runCatching { prayerGoalRuleRepository.moveItem(presentation.date, requireNotNull(projected.sourceRuleId), item.id, -1) }
                                                                .onSuccess { mutationError = "تم تقديم هدف الصلاة."; onQuranRuleChanged() }
                                                                .onFailure { mutationError = it.message ?: "تعذر ترتيب هدف الصلاة." }
                                                        }) { Text("↑") }
                                                        TextButton(onClick = {
                                                            runCatching { prayerGoalRuleRepository.moveItem(presentation.date, requireNotNull(projected.sourceRuleId), item.id, 1) }
                                                                .onSuccess { mutationError = "تم تأخير هدف الصلاة."; onQuranRuleChanged() }
                                                                .onFailure { mutationError = it.message ?: "تعذر ترتيب هدف الصلاة." }
                                                        }) { Text("↓") }
                                                        TextButton(onClick = { editingPrayerGoal = projected }) { Text("تعديل") }
                                                        TextButton(onClick = { pendingDeletePrayerGoal = projected }) {
                                                            Text("حذف", color = androidx.compose.material3.MaterialTheme.colorScheme.error)
                                                        }
                                                    }
                                                }
                                                if (item.axis == PlanAxis.QURAN) {
                                                    val quranProgress = progress?.projectedQuranPageProgress?.get(progressId)
                                                    if (quranProgress != null) {
                                                        Text(
                                                            "الصفحات المقروءة ${quranProgress.visitedPages.size} من ${quranProgress.lastPage - quranProgress.firstPage + 1}",
                                                            color = palette.muted,
                                                            fontSize = 9.sp
                                                        )
                                                    }
                                                    val hasTrustedTarget = item.quranTarget != null ||
                                                        item.legacyPayload?.let { payload ->
                                                            payload.quranTargetKind in setOf("SURAH", "JUZ", "HIZB", "PAGES") &&
                                                                !payload.quranTargetReference.isNullOrBlank()
                                                        } == true
                                                    if (hasTrustedTarget) {
                                                        Row(
                                                            modifier = Modifier.fillMaxWidth(),
                                                            horizontalArrangement = Arrangement.End
                                                        ) {
                                                            TextButton(
                                                                onClick = { onOpenQuran(projected, presentation.date) }
                                                            ) {
                                                                Text("فتح المصحف", fontSize = 10.sp)
                                                            }
                                                        }
                                                        val sourceRuleId = projected.sourceRuleId
                                                        if (sourceRuleId != null && projected.origin != PlanRuleOrigin.DATE_OVERRIDE) {
                                                            Row(
                                                                modifier = Modifier.fillMaxWidth(),
                                                                horizontalArrangement = Arrangement.End
                                                            ) {
                                                                TextButton(onClick = {
                                                                    runCatching {
                                                                        if (projected.origin == PlanRuleOrigin.ROUTINE) {
                                                                            quranRuleRepository.moveRoutineItemOrRule(presentation.date, sourceRuleId, item.id, -1)
                                                                        } else {
                                                                            quranRuleRepository.moveScheduledItemOrRule(presentation.date, sourceRuleId, item.id, -1)
                                                                        }
                                                                    }.onSuccess {
                                                                        mutationError = "تم تقديم الورد في ترتيب المجموعة."
                                                                        onQuranRuleChanged()
                                                                    }.onFailure {
                                                                        mutationError = it.message ?: "تعذر تغيير ترتيب الورد."
                                                                    }
                                                                }) { Text("↑", fontSize = 12.sp) }
                                                                TextButton(onClick = {
                                                                    runCatching {
                                                                        if (projected.origin == PlanRuleOrigin.ROUTINE) {
                                                                            quranRuleRepository.moveRoutineItemOrRule(presentation.date, sourceRuleId, item.id, 1)
                                                                        } else {
                                                                            quranRuleRepository.moveScheduledItemOrRule(presentation.date, sourceRuleId, item.id, 1)
                                                                        }
                                                                    }.onSuccess {
                                                                        mutationError = "تم تأخير الورد في ترتيب المجموعة."
                                                                        onQuranRuleChanged()
                                                                    }.onFailure {
                                                                        mutationError = it.message ?: "تعذر تغيير ترتيب الورد."
                                                                    }
                                                                }) { Text("↓", fontSize = 12.sp) }
                                                                TextButton(onClick = {
                                                                    editingQuranItem = projected
                                                                    showQuranEditor = true
                                                                }) { Text("تعديل", fontSize = 10.sp) }
                                                                TextButton(onClick = { pendingDeleteQuranRule = projected }) {
                                                                    Text("حذف", color = androidx.compose.material3.MaterialTheme.colorScheme.error, fontSize = 10.sp)
                                                                }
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
                                                            modifier = Modifier.fillMaxWidth(),
                                                            horizontalArrangement = Arrangement.End
                                                        ) {
                                                            TextButton(onClick = {
                                                                runCatching {
                                                                    if (projected.origin == PlanRuleOrigin.ROUTINE) {
                                                                        adhkarRuleRepository.moveRoutineItemOrRule(presentation.date, adhkarRuleId, item.id, -1)
                                                                    } else {
                                                                        adhkarRuleRepository.moveScheduledItemOrRule(presentation.date, adhkarRuleId, item.id, -1)
                                                                    }
                                                                }.onSuccess {
                                                                    mutationError = "تم تقديم الذكر في ترتيب المجموعة."
                                                                    onQuranRuleChanged()
                                                                }.onFailure {
                                                                    mutationError = it.message ?: "تعذر تغيير ترتيب الذكر."
                                                                }
                                                            }) { Text("↑", fontSize = 12.sp) }
                                                            TextButton(onClick = {
                                                                runCatching {
                                                                    if (projected.origin == PlanRuleOrigin.ROUTINE) {
                                                                        adhkarRuleRepository.moveRoutineItemOrRule(presentation.date, adhkarRuleId, item.id, 1)
                                                                    } else {
                                                                        adhkarRuleRepository.moveScheduledItemOrRule(presentation.date, adhkarRuleId, item.id, 1)
                                                                    }
                                                                }.onSuccess {
                                                                    mutationError = "تم تأخير الذكر في ترتيب المجموعة."
                                                                    onQuranRuleChanged()
                                                                }.onFailure {
                                                                    mutationError = it.message ?: "تعذر تغيير ترتيب الذكر."
                                                                }
                                                            }) { Text("↓", fontSize = 12.sp) }
                                                            TextButton(onClick = {
                                                                val placementId = item.sourcePlacementId
                                                                val contentId = item.canonicalContentId
                                                                val placement = v11ContentPackage?.placements?.firstOrNull { it.id == placementId }
                                                                val content = v11ContentPackage?.dhikr?.firstOrNull { it.id == contentId }
                                                                if (placement != null && content != null) editingAdhkar = projected
                                                                else mutationError = "تعذر فتح التعديل: موضع V11 الأصلي غير متاح."
                                                            }) { Text("تعديل", fontSize = 10.sp) }
                                                            TextButton(onClick = { pendingDeleteAdhkar = projected }) {
                                                                Text("حذف", color = androidx.compose.material3.MaterialTheme.colorScheme.error, fontSize = 10.sp)
                                                            }
                                                        }
                                                    }
                                                    memberIds.forEach { dhikrId ->
                                                        val checked = dhikrId in saved?.completedDhikrIds.orEmpty()
                                                        val canonicalDhikr = v11ContentPackage?.dhikr?.firstOrNull { it.id == dhikrId }
                                                        val canonicalPlacement = v11ContentPackage?.placements?.firstOrNull { it.id == item.sourcePlacementId && it.dhikrId == dhikrId }
                                                            ?: v11ContentPackage?.placements?.firstOrNull { it.dhikrId == dhikrId }
                                                        Column(
                                                            modifier = Modifier.fillMaxWidth()
                                                                .clip(RoundedCornerShape(16.dp))
                                                                .background(palette.background.copy(alpha = 0.48f))
                                                                .border(1.dp, palette.accent.copy(alpha = 0.20f), RoundedCornerShape(16.dp))
                                                                .padding(horizontal = 12.dp, vertical = 12.dp),
                                                            verticalArrangement = Arrangement.spacedBy(9.dp)
                                                        ) {
                                                            Row(
                                                                modifier = Modifier.fillMaxWidth(),
                                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                                verticalAlignment = Alignment.CenterVertically
                                                            ) {
                                                                Column(modifier = Modifier.weight(1f)) {
                                                                    Text(
                                                                        canonicalDhikr?.titleAr ?: "ذكر غير متاح في نسخة الموسوعة المثبتة",
                                                                        color = palette.text,
                                                                        fontSize = 12.sp,
                                                                        fontWeight = FontWeight.SemiBold
                                                                    )
                                                                    Text(
                                                                        canonicalPlacement?.let { placement ->
                                                                            listOfNotNull(placement.sectionTitleAr, placement.subgroupTitleAr).joinToString(" • ")
                                                                        }?.ifBlank { null } ?: "موضع الموسوعة غير متاح",
                                                                        color = palette.muted,
                                                                        fontSize = 9.sp
                                                                    )
                                                                }
                                                                DailyPlanV2TaskCompletionControl(
                                                                    title = canonicalDhikr?.titleAr ?: dhikrId,
                                                                    checked = checked,
                                                                    onCheckedChange = { next ->
                                                                        runCatching {
                                                                            progressStore.setDhikrMemberCompleted(presentation.date, progressId, dhikrId, next)
                                                                            refreshProgress(presentation.date)
                                                                        }.onFailure { mutationError = it.message ?: "تعذر حفظ تقدم الذكر." }
                                                                    }
                                                                )
                                                            }
                                                            val repetitionCount = dailyDhikrCounts[dhikrId] ?: 0
                                                            Row(
                                                                modifier = Modifier.fillMaxWidth(),
                                                                horizontalArrangement = Arrangement.End,
                                                                verticalAlignment = Alignment.CenterVertically
                                                            ) {
                                                                Text(
                                                                    "التكرارات: $repetitionCount / ${item.target}",
                                                                    color = palette.muted,
                                                                    fontSize = 9.sp
                                                                )
                                                                TextButton(onClick = {
                                                                    runCatching {
                                                                        dhikrProgressStore.apply(
                                                                            presentation.date,
                                                                            dhikrId,
                                                                            UUID.randomUUID().toString(),
                                                                            DailyPlanDhikrProgressStore.Action.DECREMENT
                                                                        )
                                                                        refreshProgress(presentation.date)
                                                                    }.onFailure { mutationError = it.message ?: "تعذر تقليل تكرارات الذكر." }
                                                                }) { Text("−", fontSize = 14.sp) }
                                                                TextButton(onClick = {
                                                                    runCatching {
                                                                        dhikrProgressStore.apply(
                                                                            presentation.date,
                                                                            dhikrId,
                                                                            UUID.randomUUID().toString(),
                                                                            DailyPlanDhikrProgressStore.Action.INCREMENT
                                                                        )
                                                                        refreshProgress(presentation.date)
                                                                    }.onFailure { mutationError = it.message ?: "تعذر زيادة تكرارات الذكر." }
                                                                }) { Text("+", fontSize = 14.sp) }
                                                            }
                                                            val storedBody = item.legacyPayload?.detail?.let(::adhkarBodyFromStoredDetail).orEmpty()
                                                            val displayBody = canonicalDhikr?.bodyAr?.takeIf { it.isNotBlank() } ?: storedBody
                                                            if (displayBody.isNotBlank()) {
                                                                val textPresentation = remember(dhikrId, displayBody) { presentDhikrText(displayBody) }
                                                                if (textPresentation.leadingText.isNotBlank()) {
                                                                    Text(textPresentation.leadingText, color = palette.muted, fontSize = 12.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                                                                }
                                                                textPresentation.basmala?.let { basmala ->
                                                                    Text(basmala, color = palette.accent, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(top = 5.dp, bottom = 2.dp))
                                                                }
                                                                Text(
                                                                    textPresentation.displayContent,
                                                                    modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
                                                                    color = palette.text,
                                                                    fontSize = 25.sp,
                                                                    fontWeight = FontWeight.SemiBold,
                                                                    textAlign = TextAlign.Center,
                                                                    lineHeight = 41.sp
                                                                )
                                                                textPresentation.referenceLabel?.let { reference ->
                                                                    Text(reference, color = palette.accent, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                                                                }
                                                            } else {
                                                                Text("نص هذا الذكر غير محفوظ في بيانات العنصر. أعد مزامنة موسوعة V11 ثم افتح التعديل.", color = palette.muted, fontSize = 11.sp)
                                                            }
                                                            (canonicalDhikr?.virtueAr ?: item.legacyPayload?.benefit)?.takeIf { it.isNotBlank() }?.let { virtue ->
                                                                Text("الفائدة والفضل: $virtue", color = palette.muted, fontSize = 11.sp, textAlign = TextAlign.Start)
                                                            }
                                                            (canonicalDhikr?.referenceText ?: item.legacyPayload?.source)?.takeIf { it.isNotBlank() }?.let { reference ->
                                                                Text("المصدر: $reference", color = palette.muted, fontSize = 10.sp)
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
                                                    }
                                                } else if (prayerGoal != null) {
                                                            modifier = Modifier.fillMaxWidth()
                                                                .clip(RoundedCornerShape(16.dp))
                                                                .background(palette.background.copy(alpha = 0.48f))
                                                                .border(1.dp, palette.accent.copy(alpha = 0.20f), RoundedCornerShape(16.dp))
                                                                .padding(horizontal = 12.dp, vertical = 12.dp),
                                                            verticalArrangement = Arrangement.spacedBy(9.dp)
                                                        ) {
                                                            Row(
                                                                modifier = Modifier.fillMaxWidth(),
                                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                                verticalAlignment = Alignment.CenterVertically
                                                            ) {
                                                                Column(modifier = Modifier.weight(1f)) {
                                                                    Text(
                                                                        canonicalDhikr?.titleAr ?: "ذكر غير متاح في نسخة الموسوعة المثبتة",
                                                                        color = palette.text,
                                                                        fontSize = 12.sp,
                                                                        fontWeight = FontWeight.SemiBold
                                                                    )
                                                                    Text(
                                                                        canonicalPlacement?.let { placement ->
                                                                            listOfNotNull(placement.sectionTitleAr, placement.subgroupTitleAr).joinToString(" • ")
                                                                        }?.ifBlank { null } ?: "موضع الموسوعة غير متاح",
                                                                        color = palette.muted,
                                                                        fontSize = 9.sp
                                                                    )
                                                                }
                                                                DailyPlanV2TaskCompletionControl(
                                                                    title = canonicalDhikr?.titleAr ?: dhikrId,
                                                                    checked = checked,
                                                                    onCheckedChange = { next ->
                                                                        runCatching {
                                                                            progressStore.setDhikrMemberCompleted(presentation.date, progressId, dhikrId, next)
                                                                            refreshProgress(presentation.date)
                                                                        }.onFailure { mutationError = it.message ?: "تعذر حفظ تقدم الذكر." }
                                                                    }
                                                                )
                                                            }
                                                            val repetitionCount = dailyDhikrCounts[dhikrId] ?: 0
                                                            Row(
                                                                modifier = Modifier.fillMaxWidth(),
                                                                horizontalArrangement = Arrangement.End,
                                                                verticalAlignment = Alignment.CenterVertically
                                                            ) {
                                                                Text(
                                                                    "التكرارات: $repetitionCount / ${item.target}",
                                                                    color = palette.muted,
                                                                    fontSize = 9.sp
                                                                )
                                                                TextButton(onClick = {
                                                                    runCatching {
                                                                        dhikrProgressStore.apply(
                                                                            presentation.date,
                                                                            dhikrId,
                                                                            UUID.randomUUID().toString(),
                                                                            DailyPlanDhikrProgressStore.Action.DECREMENT
                                                                        )
                                                                        refreshProgress(presentation.date)
                                                                    }.onFailure { mutationError = it.message ?: "تعذر تقليل تكرارات الذكر." }
                                                                }) { Text("−", fontSize = 14.sp) }
                                                                TextButton(onClick = {
                                                                    runCatching {
                                                                        dhikrProgressStore.apply(
                                                                            presentation.date,
                                                                            dhikrId,
                                                                            UUID.randomUUID().toString(),
                                                                            DailyPlanDhikrProgressStore.Action.INCREMENT
                                                                        )
                                                                        refreshProgress(presentation.date)
                                                                    }.onFailure { mutationError = it.message ?: "تعذر زيادة تكرارات الذكر." }
                                                                }) { Text("+", fontSize = 14.sp) }
                                                            }
                                                            val storedBody = item.legacyPayload?.detail?.let(::adhkarBodyFromStoredDetail).orEmpty()
                                                            val displayBody = canonicalDhikr?.bodyAr?.takeIf { it.isNotBlank() } ?: storedBody
                                                            if (displayBody.isNotBlank()) {
                                                                val textPresentation = remember(dhikrId, displayBody) { presentDhikrText(displayBody) }
                                                                if (textPresentation.leadingText.isNotBlank()) {
                                                                    Text(textPresentation.leadingText, color = palette.muted, fontSize = 12.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                                                                }
                                                                textPresentation.basmala?.let { basmala ->
                                                                    Text(basmala, color = palette.accent, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(top = 5.dp, bottom = 2.dp))
                                                                }
                                                                Text(
                                                                    textPresentation.displayContent,
                                                                    modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
                                                                    color = palette.text,
                                                                    fontSize = 25.sp,
                                                                    fontWeight = FontWeight.SemiBold,
                                                                    textAlign = TextAlign.Center,
                                                                    lineHeight = 41.sp
                                                                )
                                                                textPresentation.referenceLabel?.let { reference ->
                                                                    Text(reference, color = palette.accent, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                                                                }
                                                            } else {
                                                                Text("نص هذا الذكر غير محفوظ في بيانات العنصر. أعد مزامنة موسوعة V11 ثم افتح التعديل.", color = palette.muted, fontSize = 11.sp)
                                                            }
                                                            (canonicalDhikr?.virtueAr ?: item.legacyPayload?.benefit)?.takeIf { it.isNotBlank() }?.let { virtue ->
                                                                Text("الفائدة والفضل: $virtue", color = palette.muted, fontSize = 11.sp, textAlign = TextAlign.Start)
                                                            }
                                                            (canonicalDhikr?.referenceText ?: item.legacyPayload?.source)?.takeIf { it.isNotBlank() }?.let { reference ->
                                                                Text("المصدر: $reference", color = palette.muted, fontSize = 10.sp)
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
                                                        accentColor = palette.accent,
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
                                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp))
                                        .background(palette.background.copy(alpha = 0.42f))
                                        .border(1.dp, palette.accent.copy(alpha = 0.18f), RoundedCornerShape(18.dp))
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
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(axisLabel(axis.axis), color = palette.text, fontSize = 10.sp)
                                            Text(
                                                "${axis.completedUnits} / ${axis.targetUnits}",
                                                color = palette.muted,
                                                fontSize = 10.sp
                                            )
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
                                            "تم حفظ هدف الصلاة ضمن الروتين المتكرر."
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
                        mutationError?.let {
                            Text(it, color = androidx.compose.material3.MaterialTheme.colorScheme.error, fontSize = 10.sp)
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
                            val alreadyInPlanSelections = remember(presentation, v11ContentPackage) {
                                presentation.sections.flatMap { it.items }.mapNotNull { projected ->
                                    val item = projected.item
                                    if (item.axis != PlanAxis.ADHKAR) return@mapNotNull null
                                    val placement = v11ContentPackage?.placements?.firstOrNull { it.id == item.sourcePlacementId }
                                        ?: return@mapNotNull null
                                    val content = v11ContentPackage.dhikr.firstOrNull { it.id == item.canonicalContentId }
                                        ?: return@mapNotNull null
                                    SelectedAdhkarPlacement(
                                        content, placement,
                                        item.target.takeIf { it != placement.repetition.defaultCount }
                                    )
                                }.distinctBy { it.placement.id }
                            }
                            val initialSelection = editing?.item?.let { item ->
                                val placement = v11ContentPackage?.placements?.firstOrNull { it.id == item.sourcePlacementId }
                                val content = v11ContentPackage?.dhikr?.firstOrNull { it.id == item.canonicalContentId }
                                if (placement != null && content != null) {
                                    listOf(SelectedAdhkarPlacement(content, placement, item.target.takeIf { it != placement.repetition.defaultCount }))
                                } else emptyList()
                            } ?: alreadyInPlanSelections
                            val existingPlacementIds = if (editing == null) alreadyInPlanSelections.map { it.placement.id }.toSet() else emptySet()
                            DailyPlanAdhkarRuleEditorDialog(
                                activeDate = presentation.date,
                                sourcePackage = v11ContentPackage,
                                initialRoutine = editing?.origin == PlanRuleOrigin.ROUTINE || (editing == null && adhkarInitialRoutine),
                                initialSelection = initialSelection,
                                existingPlacementIds = existingPlacementIds,
                                initialSchedulePlacement = editing?.let { projected ->
                                    when (projected.placement) {
                                        PlanPlacement.MORNING, PlanPlacement.EVENING, PlanPlacement.THROUGHOUT_DAY -> projected.placement
                                        else -> PlanPlacement.MORNING
                                    }
                                } ?: PlanPlacement.MORNING,
                                initialScheduledAt = editing?.item?.scheduledAt,
                                onDismiss = { showAdhkarEditor = false; editingAdhkar = null },
                                onSave = { selections, schedulePlacement, scheduledAt, recurrence, activeUntil ->
                                    runCatching {
                                        if (editing != null) {
                                            require(selections.size == 1) { "تعديل الموضع الحالي يقبل موضعًا واحدًا فقط." }
                                            val selection = selections.single()
                                            val replacement = AdhkarPlanItemFactory.fromCanonical(
                                                content = selection.content,
                                                placement = selection.placement,
                                                planItemId = editing.item.id,
                                                targetCountOverride = selection.targetCountOverride
                                            ).copy(id = editing.item.id, scheduledAt = scheduledAt)
                                            adhkarRuleRepository.updateItem(
                                                presentation.date,
                                                requireNotNull(editing.sourceRuleId),
                                                editing.item.id,
                                                replacement
                                            )
                                        } else {
                                            val newSelections = selections.filterNot { it.placement.id in existingPlacementIds }
                                            require(newSelections.isNotEmpty()) {
                                                "كل المواضع المحددة محفوظة بالفعل. العلامة ✓ تعني أنها موجودة في الخطة؛ اختر مواضع جديدة لإضافتها."
                                            }
                                            val drafts = newSelections.map { selection ->
                                                val item = AdhkarPlanItemFactory.fromCanonical(
                                                    content = selection.content,
                                                    placement = selection.placement,
                                                    planItemId = selection.placement.id,
                                                    targetCountOverride = selection.targetCountOverride
                                                ).copy(scheduledAt = scheduledAt)
                                                DailyPlanRuleDraft(
                                                    ruleId = "adhkar-" + UUID.randomUUID(),
                                                    placement = when (selection.placement.collection) {
                                                        ai.bfb.azkar.domain.content.DhikrCollection.MORNING -> PlanPlacement.MORNING
                                                        ai.bfb.azkar.domain.content.DhikrCollection.EVENING -> PlanPlacement.EVENING
                                                        ai.bfb.azkar.domain.content.DhikrCollection.AFTER_PRAYER -> PlanPlacement.THROUGHOUT_DAY
                                                        ai.bfb.azkar.domain.content.DhikrCollection.GENERAL -> schedulePlacement
                                                    },
                                                    item = item,
                                                    recurrence = recurrence,
                                                    activeUntil = activeUntil
                                                )
                                            }
                                            adhkarAuthoringRepository.addRules(presentation.date, drafts)
                                        }
                                    }.fold(
                                        onSuccess = {
                                            showAdhkarEditor = false
                                            editingAdhkar = null
                                            // After authoring, take the user directly to the saved projection.
                                            selectedWorkspace = DailyPlanV2Workspace.VIEW
                                            selectedViewAxis = PlanAxis.ADHKAR
                                            mutationError = if (editing != null) "تم تعديل الذكر مع الحفاظ على قاعدة التكرار." else "تمت إضافة " + (selections.size - existingPlacementIds.intersect(selections.map { it.placement.id }.toSet()).size) + " موضع جديد إلى الفترة نفسها، مع الاحتفاظ بالمحفوظ سابقًا."
                                            onQuranRuleChanged()
                                            null
                                        },
                                        onFailure = { failure ->
                                            failure.message ?: "تعذر حفظ الأذكار المحددة."
                                        }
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
                                        mutationError = if (editingQuranItem != null) {
                                            "تم تحديث الورد مع الحفاظ على هويته وتقدمه."
                                        } else if (recurrence == null) {
                                            "تم حفظ الورد المجدول في قواعد V2."
                                        } else {
                                            "تم حفظ الورد الروتيني في قواعد V2."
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
                        Text("لم يتم اجتياز بوابة التحقق لهذا التاريخ؛ أبقينا V1 كما هو.", color = palette.accent, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        Text(presentation.reason, color = palette.muted, fontSize = 10.sp)
                    }
                }
            }
        }
    }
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
        color = if (selected) palette.accent.copy(alpha = 0.16f) else palette.background.copy(alpha = 0.30f),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (selected) palette.accent.copy(alpha = 0.55f) else palette.accent.copy(alpha = 0.12f)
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
    PlanRuleOrigin.ROUTINE -> "روتين"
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
