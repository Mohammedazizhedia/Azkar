package ai.bfb.azkar

import android.Manifest
import android.app.DatePickerDialog
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.time.YearMonth
import java.time.LocalDateTime
import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.delay
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale
import java.util.UUID
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.Launch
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
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import ai.bfb.azkar.domain.quran.QuranWirdScheduleConfig
import ai.bfb.azkar.domain.quran.QuranWirdPlanGenerator
import ai.bfb.azkar.domain.quran.QuranWirdTargetKind
import ai.bfb.azkar.domain.prayer.FardPrayer
import ai.bfb.azkar.domain.prayer.PrayerOutcome
import ai.bfb.azkar.domain.widget.prayerTimesFor
import ai.bfb.azkar.data.dailyplan.DailyPlanClosureStore
import ai.bfb.azkar.data.dailyplan.DailyPlanDashboardSource
import ai.bfb.azkar.data.dailyplan.DailyPlanDashboardSourceResolver
import ai.bfb.azkar.data.dailyplan.DailyPlanProjectionCoordinator
import ai.bfb.azkar.data.dailyplan.DailyPlanRuleStore
import ai.bfb.azkar.data.dailyplan.DailyPlanVerifiedMigrationReader
import ai.bfb.azkar.data.dailyplan.DailyPlanDhikrProgressStore
import ai.bfb.azkar.data.dailyplan.DailyPlanOperationalDayPreferences
import ai.bfb.azkar.data.dailyplan.DailyPlanOperationalDayPreferencesStore
import ai.bfb.azkar.domain.dailyplan.PlanDayKind
import ai.bfb.azkar.domain.dailyplan.ProjectedPlanItem
import ai.bfb.azkar.domain.dailyplan.CalendarDaySource
import ai.bfb.azkar.domain.dailyplan.OperationalDayMode
import ai.bfb.azkar.domain.dailyplan.OperationalDayResolver
import ai.bfb.azkar.domain.calendar.IslamicCalendarEngine
import ai.bfb.azkar.domain.calendar.IslamicCalendarEvent
import ai.bfb.azkar.data.calendar.IslamicCalendarPreferencesStore
import ai.bfb.azkar.data.prayer.SharedPreferencesPrayerAccountabilityRepository
import ai.bfb.azkar.data.widget.SharedPreferencesPrayerDashboardRepository
import ai.bfb.azkar.domain.prayer.*
import ai.bfb.azkar.domain.widget.PrayerTimesDay
import ai.bfb.azkar.domain.settings.FontFamilyChoice
import ai.bfb.azkar.domain.settings.TimeFormatPreference

internal fun currentDailyPlanOperationalDate(
    context: Context,
    instant: Instant = Instant.now()
): LocalDate {
    val preferences = DailyPlanOperationalDayPreferencesStore(context.applicationContext).load()
    val prayerConfig = SharedPreferencesPrayerDashboardRepository(context.applicationContext).load()
    val zone = prayerConfig?.let { ZoneId.of(it.timeZoneId) } ?: ZoneId.systemDefault()
    if (preferences.mode == OperationalDayMode.MIDNIGHT_TO_MIDNIGHT) {
        return instant.atZone(zone).toLocalDate()
    }
    val config = requireNotNull(prayerConfig) {
        "اضبط مواقيت الصلاة أولاً لاستخدام حد الفجر أو المغرب."
    }
    return resolveDailyPlanOperationalDate(instant, preferences.mode, zone) { date ->
        prayerTimesFor(config, date)
    }
}

internal fun resolveDailyPlanOperationalDate(
    instant: Instant,
    mode: OperationalDayMode,
    zone: ZoneId,
    prayerTimesForDate: (LocalDate) -> PrayerTimesDay
): LocalDate = OperationalDayResolver.operationalDateAt(
    instant = instant,
    mode = mode,
    zone = zone,
    fajrAt = { date -> ZonedDateTime.of(date, prayerTimesForDate(date).fajr, zone).toInstant() },
    maghribAt = { date -> ZonedDateTime.of(date, prayerTimesForDate(date).maghrib, zone).toInstant() }
)

internal enum class DailyTaskKind(val label: String) {
    MORNING("أذكار الصباح"), EVENING("أذكار المساء"), COLLECTION("مجموعة أذكار"),
    FREE_DHIKR("ذكر حر"), QURAN_SURAH("سورة"), QURAN_JUZ("جزء"), QURAN_HIZB("حزب"), QURAN_PAGES("نطاق صفحات"),
    PRAYER_FARD("الصلاة المفروضة"), PRAYER_ADHAN_RESPONSE("إجابة الأذان"), PRAYER_WASILA_DUA("دعاء الوسيلة"),
    PRAYER_FIRST_JAMAAH("الجماعة الأولى"), PRAYER_RAWATIB_BEFORE("السنن القبلية"),
    PRAYER_RAWATIB_AFTER("السنن البعدية"), PRAYER_POST_ADHKAR("أذكار ما بعد الصلاة"),
    PRAYER_QIYAM("قيام الليل"), PRAYER_SHAF_WITR("الشفع والوتر")
}

internal data class DailyPlanTask(
    val id: String,
    val kind: DailyTaskKind,
    val title: String,
    val detail: String,
    val target: Int,
    val completed: Boolean,
    val dhikrId: String? = null,
    val scheduledTime: String? = null,
    val reminderMinutes: Int = 10,
    val benefit: String? = null,
    val source: String? = null,
    val priority: Boolean = false,
    val prayerName: String? = null,
    val prayerSubtask: String? = null,
    val dhikrIds: List<String> = emptyList(),
    val completedDhikrIds: Set<String> = emptySet(),
    val scheduleDayOffset: Int = 0
)


internal fun applyDailyPlanDhikrCompletionUpdates(
    tasks: List<DailyPlanTask>,
    completionByDhikrId: Map<String, Boolean>
): List<DailyPlanTask> {
    if (completionByDhikrId.isEmpty()) return tasks
    return tasks.map { task ->
        when {
            task.dhikrId != null && task.dhikrId in completionByDhikrId ->
                task.copy(completed = completionByDhikrId.getValue(task.dhikrId))
            task.dhikrIds.any { it in completionByDhikrId } -> {
                val completedIds = task.completedDhikrIds.toMutableSet()
                task.dhikrIds.forEach { id ->
                    completionByDhikrId[id]?.let { completed ->
                        if (completed) completedIds += id else completedIds -= id
                    }
                }
                val normalized = completedIds.intersect(task.dhikrIds.toSet())
                task.copy(
                    completedDhikrIds = normalized,
                    completed = normalized.containsAll(task.dhikrIds)
                )
            }
            else -> task
        }
    }
}

/**
 * Resolves a date's planned Dhikr membership to canonical catalogue order.
 * Unknown/retired IDs are ignored; overlapping task memberships are deduplicated.
 */
internal fun resolveDailyPlanDhikrSessionIds(
    tasks: List<DailyPlanTask>,
    canonicalDhikrIds: List<String>
): List<String> {
    val allowed = canonicalDhikrIds.toSet()
    if (tasks.size == 1 && tasks.first().dhikrIds.isNotEmpty()) {
        return tasks.first().dhikrIds.distinct().filter { it in allowed }
    }
    val selectedIds = tasks.flatMap { it.dhikrIds + listOfNotNull(it.dhikrId) }.toSet()
    return canonicalDhikrIds.distinct().filter { it in selectedIds }
}


internal data class DailyPlanSchedulePreferences(
    val morningTime: String = "06:00",
    val eveningTime: String = "16:00",
    val sleepTime: String = "00:00",
    val reminderLeadMinutes: Int = 10
) {
}

internal class DailyPlanSchedulePreferencesStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("azkar_daily_plan_schedule", Context.MODE_PRIVATE)
    fun load(): DailyPlanSchedulePreferences {
        val value = DailyPlanSchedulePreferences(
            morningTime = prefs.getString("morning_time", "06:00") ?: "06:00",
            eveningTime = prefs.getString("evening_time", "16:00") ?: "16:00",
            sleepTime = prefs.getString("sleep_time", "00:00") ?: "00:00",
            reminderLeadMinutes = prefs.getInt("reminder_lead_minutes", 10).coerceIn(0, 60)
        )
        require(listOf(value.morningTime, value.eveningTime, value.sleepTime).all {
            it.matches(Regex("(?:[01]\\d|2[0-3]):[0-5]\\d"))
        })
        return value
    }
    fun save(value: DailyPlanSchedulePreferences) {
        require(listOf(value.morningTime, value.eveningTime, value.sleepTime).all {
            it.matches(Regex("(?:[01]\\d|2[0-3]):[0-5]\\d"))
        })
        require(value.reminderLeadMinutes in 0..60)
        check(prefs.edit()
            .putString("morning_time", value.morningTime)
            .putString("evening_time", value.eveningTime)
            .putString("sleep_time", value.sleepTime)
            .putInt("reminder_lead_minutes", value.reminderLeadMinutes)
            .commit()) { "تعذر حفظ مواعيد الخطة اليومية" }
    }
}

/**
 * Reconcile a freshly generated default group with the user's persisted completion
 * selections. Keep only completions whose stable placement IDs still belong to the
 * regenerated group; if an older record marked the whole group complete without
 * member IDs, preserve that meaning for the members that still exist.
 */
internal fun mergeGeneratedDailyPlanDhikrTask(
    generated: DailyPlanTask,
    previous: DailyPlanTask?
): DailyPlanTask {
    if (previous == null) return generated
    val currentIds = generated.dhikrIds.toSet()
    val previouslyCompleted = when {
        previous.completed -> previous.dhikrIds.toSet()
        previous.completedDhikrIds.isNotEmpty() -> previous.completedDhikrIds
        else -> emptySet()
    }
    val completedIds = previouslyCompleted.intersect(currentIds)
    return generated.copy(
        completedDhikrIds = completedIds,
        completed = currentIds.isNotEmpty() && completedIds.containsAll(currentIds),
        priority = previous.priority
    )
}

internal fun createDefaultDailyPlanDhikrTasks(
    date: LocalDate,
    adhkarOptions: List<Dhikr>,
    counterProgress: Map<String, Int>,
    counterTargets: Map<String, Int>,
    preferences: DailyPlanSchedulePreferences,
    excludedCanonicalIds: Set<String> = emptySet(),
    dailyDhikrProgress: Map<String, Int> = emptyMap(),
    dailyDhikrProgressAvailable: Boolean = false
): List<DailyPlanTask> {
    fun createGroup(
        period: String,
        kind: DailyTaskKind,
        title: String,
        categoryOrder: List<String>,
        time: String,
        dayOffset: Int = 0,
        reminderMinutes: Int = preferences.reminderLeadMinutes
    ): DailyPlanTask? {
        val members = categoryOrder.flatMap { label -> adhkarOptions.filter { it.categoryLabel == label } }
            .distinctBy { it.canonicalDhikrId }
            .filterNot { it.canonicalDhikrId in excludedCanonicalIds }
        val ids = members.map { it.id }.distinct()
        if (ids.isEmpty()) return null
        // Projection creates fresh day tasks only. Daily completion is read from the ledger at runtime.
        return DailyPlanTask(
            id = "default_${date}_${period}",
            kind = kind,
            title = title,
            detail = when (period) {
                "MORNING" -> "أذكار الصباح ← الأوراد اليومية ← الأحزاب الكبرى"
                "EVENING" -> "أذكار المساء ← الأوراد اليومية ← الأحزاب الكبرى"
                else -> "قبل النوم"
            },
            target = ids.size,
            completed = false,
            scheduledTime = time,
            reminderMinutes = reminderMinutes,
            dhikrIds = ids,
            completedDhikrIds = emptySet(),
            scheduleDayOffset = dayOffset
        )
    }
    return listOfNotNull(
        createGroup("MORNING", DailyTaskKind.MORNING, "أذكار الصباح", listOf("أذكار الصباح", "الأوراد اليومية", "الأحزاب الكبرى"), preferences.morningTime),
        createGroup("EVENING", DailyTaskKind.EVENING, "أذكار المساء", listOf("أذكار المساء", "الأوراد اليومية", "الأحزاب الكبرى"), preferences.eveningTime),
        createGroup("SLEEP", DailyTaskKind.COLLECTION, "أذكار النوم", listOf("أذكار النوم"), preferences.sleepTime, dayOffset = 1, reminderMinutes = 0)
    )
}

internal fun copyDailyPlanCustomTasksToNextDate(
    sourceTasks: List<DailyPlanTask>,
    targetAutomaticTasks: List<DailyPlanTask>,
    sourceDate: LocalDate,
    canonicalByPlacement: Map<String, String>,
    idFactory: (DailyPlanTask) -> String = { UUID.randomUUID().toString() }
): List<DailyPlanTask> {
    val customCopies = sourceTasks
        .filterNot { it.id.startsWith("default_${sourceDate}_") || it.kind.name.startsWith("QURAN_") }
        .map { task ->
            task.copy(
                id = idFactory(task),
                completed = false,
                completedDhikrIds = emptySet()
            )
        }
    return mergeDailyPlanTasksByDhikrId(targetAutomaticTasks, customCopies, canonicalByPlacement)
}

internal fun mergeDailyPlanTasksByDhikrId(
    existing: List<DailyPlanTask>,
    incoming: List<DailyPlanTask>,
    canonicalByPlacement: Map<String, String> = emptyMap()
): List<DailyPlanTask> {
    fun canonical(id: String): String = canonicalByPlacement[id] ?: id
    val seenDhikrIds = mutableSetOf<String>()
    val seenPrayerTasks = mutableSetOf<String>()
    val result = mutableListOf<DailyPlanTask>()

    fun append(task: DailyPlanTask) {
        when {
            // Morning/evening/sleep templates intentionally share daily awrad members.
            // Preserve each date-scoped default card while marking its canonical members seen.
            task.id.startsWith("default_") -> {
                result += task
                (task.dhikrIds + listOfNotNull(task.dhikrId)).map(::canonical).forEach(seenDhikrIds::add)
            }
            task.dhikrIds.isNotEmpty() -> {
                val uniqueIds = task.dhikrIds.distinctBy(::canonical).filter { seenDhikrIds.add(canonical(it)) }
                if (uniqueIds.isNotEmpty()) {
                    val completedIds = task.completedDhikrIds.intersect(uniqueIds.toSet())
                    result += task.copy(
                        dhikrIds = uniqueIds,
                        completedDhikrIds = completedIds,
                        target = uniqueIds.size,
                        completed = completedIds.containsAll(uniqueIds)
                    )
                }
            }
            task.dhikrId != null -> if (seenDhikrIds.add(canonical(task.dhikrId))) result += task
            task.prayerName != null && task.prayerSubtask != null -> {
                if (seenPrayerTasks.add("${task.prayerName}:${task.prayerSubtask}")) result += task
            }
            else -> result += task
        }
    }

    existing.forEach(::append)
    incoming.forEach(::append)
    return result
}

/**
 * Builds the date classification window used by the close action. Explicit local Eid
 * dates always win; inferred dates are added only where no manual classification exists.
 */
internal fun mergeDailyPlanEidDates(
    selectedDate: LocalDate,
    manualDates: Map<LocalDate, PlanDayKind>,
    hijriOffsetDays: Int,
    searchRadiusDays: Long = 370L
): Map<LocalDate, PlanDayKind> {
    require(hijriOffsetDays in -2..2) { "Hijri date adjustment must be between -2 and +2 days." }
    require(searchRadiusDays in 0L..400L)
    return buildMap {
        putAll(manualDates)
        for (offset in -searchRadiusDays..searchRadiusDays) {
            val date = selectedDate.plusDays(offset)
            if (date !in manualDates) {
                when (runCatching { IslamicCalendarEngine.eventFor(date, hijriOffsetDays) }.getOrNull()) {
                    IslamicCalendarEvent.EID_FITR -> put(date, PlanDayKind.EID_FITR)
                    IslamicCalendarEvent.EID_ADHA -> put(date, PlanDayKind.EID_ADHA)
                    else -> Unit
                }
            }
        }
    }
}

internal fun createPrayerDailyPlanTasks(
    date: LocalDate,
    selectedPrayers: Set<FardPrayer>,
    selectedSubtasks: Set<DailyTaskKind>,
    schedule: PrayerTimesDay?
): List<DailyPlanTask> {
    val prayerKinds = setOf(
        DailyTaskKind.PRAYER_FARD,
        DailyTaskKind.PRAYER_ADHAN_RESPONSE,
        DailyTaskKind.PRAYER_WASILA_DUA,
        DailyTaskKind.PRAYER_FIRST_JAMAAH,
        DailyTaskKind.PRAYER_RAWATIB_BEFORE,
        DailyTaskKind.PRAYER_RAWATIB_AFTER,
        DailyTaskKind.PRAYER_POST_ADHKAR
    )
    val tasks = mutableListOf<DailyPlanTask>()
    FardPrayer.entries.filter { it in selectedPrayers }.forEach { prayer ->
        prayerKinds.filter { it in selectedSubtasks }.forEach kindLoop@ { kind ->
            val target = when (kind) {
                DailyTaskKind.PRAYER_RAWATIB_BEFORE -> prayer.rawatibBeforeRequired
                DailyTaskKind.PRAYER_RAWATIB_AFTER -> prayer.rawatibAfterRequired
                else -> 1
            }
            if (target <= 0) return@kindLoop
            val time = if (kind == DailyTaskKind.PRAYER_FARD) {
                schedule?.prayerTime(prayer.prayerName)?.format(DateTimeFormatter.ofPattern("HH:mm"))
            } else null
            val prefix = when (kind) {
                DailyTaskKind.PRAYER_FARD -> "صلاة"
                DailyTaskKind.PRAYER_ADHAN_RESPONSE -> "إجابة الأذان"
                DailyTaskKind.PRAYER_WASILA_DUA -> "دعاء الوسيلة"
                DailyTaskKind.PRAYER_FIRST_JAMAAH -> "الجماعة الأولى"
                DailyTaskKind.PRAYER_RAWATIB_BEFORE -> "السنن القبلية"
                DailyTaskKind.PRAYER_RAWATIB_AFTER -> "السنن البعدية"
                DailyTaskKind.PRAYER_POST_ADHKAR -> "أذكار ما بعد الصلاة"
                else -> kind.label
            }
            tasks += DailyPlanTask(
                id = "prayer_${date}_${prayer.name}_${kind.name}",
                kind = kind,
                title = "$prefix — ${prayer.arabicLabel}",
                detail = prayer.arabicLabel,
                target = target,
                completed = false,
                scheduledTime = time,
                reminderMinutes = 10,
                prayerName = prayer.name,
                prayerSubtask = kind.name
            )
        }
    }
    listOf(DailyTaskKind.PRAYER_QIYAM, DailyTaskKind.PRAYER_SHAF_WITR)
        .filter { it in selectedSubtasks }
        .forEach { kind ->
            val title = if (kind == DailyTaskKind.PRAYER_QIYAM) "قيام الليل" else "الشفع والوتر"
            tasks += DailyPlanTask(
                id = "prayer_${date}_NIGHT_${kind.name}",
                kind = kind,
                title = title,
                detail = "قيام الليل",
                target = 1,
                completed = false,
                prayerName = "NIGHT",
                prayerSubtask = kind.name
            )
        }
    return tasks
}

internal fun renameDailyPlanGroup(
    tasks: List<DailyPlanTask>,
    currentName: String,
    newName: String
): List<DailyPlanTask> {
    val normalizedName = newName.trim()
    if (normalizedName.isBlank() || normalizedName == currentName) return tasks
    if (tasks.any { it.dhikrId != null && it.detail == normalizedName && it.detail != currentName }) return tasks
    return tasks.map { task ->
        if (task.dhikrId != null && task.detail == currentName) task.copy(detail = normalizedName) else task
    }
}

internal fun moveDailyPlanGroup(
    tasks: List<DailyPlanTask>,
    groupName: String,
    direction: Int
): List<DailyPlanTask> {
    if (direction == 0) return tasks
    val dhikrTasks = tasks.filter { it.dhikrId != null }
    val groupOrder = dhikrTasks.map { it.detail }.distinct().toMutableList()
    val currentIndex = groupOrder.indexOf(groupName)
    val targetIndex = currentIndex + direction.compareTo(0)
    if (currentIndex < 0 || targetIndex !in groupOrder.indices) return tasks
    val movedName = groupOrder.removeAt(currentIndex)
    groupOrder.add(targetIndex, movedName)
    val reorderedDhikr = groupOrder.flatMap { name -> dhikrTasks.filter { it.detail == name } }
    var nextDhikrIndex = 0
    return tasks.map { task ->
        if (task.dhikrId != null) reorderedDhikr[nextDhikrIndex++] else task
    }
}

internal fun setDailyPlanTaskPriority(
    tasks: List<DailyPlanTask>,
    taskId: String,
    enabled: Boolean,
    maxPriorityTasks: Int = 2
): Pair<List<DailyPlanTask>, Boolean> {
    require(maxPriorityTasks >= 0)
    val current = tasks.firstOrNull { it.id == taskId } ?: return tasks to false
    if (enabled && !current.priority && tasks.count { it.priority } >= maxPriorityTasks) return tasks to false
    return tasks.map { task -> if (task.id == taskId) task.copy(priority = enabled) else task } to true
}

internal fun updateDailyPlanTaskDetails(
    tasks: List<DailyPlanTask>,
    taskId: String,
    title: String,
    scheduledTime: String?,
    reminderMinutes: Int
): List<DailyPlanTask> {
    val normalizedTitle = title.trim()
    if (normalizedTitle.isBlank() || reminderMinutes !in 0..60) return tasks
    return tasks.map { task ->
        if (task.id == taskId) task.copy(title = normalizedTitle, scheduledTime = scheduledTime, reminderMinutes = reminderMinutes) else task
    }
}

internal fun moveDailyPlanTaskWithinGroup(tasks: List<DailyPlanTask>, taskId: String, direction: Int): List<DailyPlanTask> {
    if (direction == 0) return tasks
    val index = tasks.indexOfFirst { it.id == taskId }
    if (index < 0) return tasks
    val groupName = tasks[index].detail
    val groupIndices = tasks.indices.filter { tasks[it].dhikrId != null && tasks[it].detail == groupName }
    val position = groupIndices.indexOf(index)
    val targetPosition = position + direction.compareTo(0)
    if (position < 0 || targetPosition !in groupIndices.indices) return tasks
    val targetIndex = groupIndices[targetPosition]
    return tasks.toMutableList().also { mutable ->
        val current = mutable[index]
        mutable[index] = mutable[targetIndex]
        mutable[targetIndex] = current
    }
}

internal data class QuranTaskPageProgress(val firstPage: Int, val lastPage: Int, val visitedPages: Set<Int>) {
    init { require(firstPage in 1..604 && lastPage in firstPage..604) }
    val visitedInRange: Set<Int> get() = visitedPages.filter { it in firstPage..lastPage }.toSet()
    val fraction: Float get() = (visitedInRange.size.toFloat() / (lastPage - firstPage + 1)).coerceIn(0f, 1f)
    val isComplete: Boolean get() = visitedInRange.size == lastPage - firstPage + 1
    fun record(page: Int): QuranTaskPageProgress =
        if (page !in firstPage..lastPage) this else copy(visitedPages = visitedPages + page)
}

internal fun dailyPlanTaskProgress(
    task: DailyPlanTask,
    counterProgress: Map<String, Int>,
    counterTargets: Map<String, Int> = emptyMap(),
    quranProgress: Map<String, QuranTaskPageProgress> = emptyMap(),
    prayerDay: PrayerAccountabilityDay? = null
): Float {
    if (task.dhikrIds.isNotEmpty()) {
        return task.dhikrIds.map { id ->
            val target = (counterTargets[id] ?: task.target).coerceAtLeast(1)
            ((counterProgress[id] ?: 0).coerceAtLeast(0).toFloat() / target).coerceIn(0f, 1f)
        }.average().toFloat().coerceIn(0f, 1f)
    }
    if (task.prayerName != null && task.prayerSubtask != null) {
        return dailyPrayerTaskProgress(task, prayerDay)
    }
    val dhikrId = task.dhikrId
    if (dhikrId == null) {
        if (task.kind.name.startsWith("QURAN_")) return quranProgress[task.id]?.fraction ?: 0f
        return if (task.completed) 1f else 0f
    }
    val target = (counterTargets[dhikrId] ?: task.target).coerceAtLeast(1)
    return ((counterProgress[dhikrId] ?: 0).coerceAtLeast(0).toFloat() / target).coerceIn(0f, 1f)
}

internal fun dailyPrayerTaskProgress(task: DailyPlanTask, day: PrayerAccountabilityDay?): Float {
    if (day == null) return if (task.completed) 1f else 0f
    val kind = runCatching { DailyTaskKind.valueOf(task.prayerSubtask.orEmpty()) }.getOrNull() ?: return 0f
    if (task.prayerName == "NIGHT") {
        return when (kind) {
            DailyTaskKind.PRAYER_QIYAM -> if (day.night.qiyamRakaat > 0) 1f else 0f
            DailyTaskKind.PRAYER_SHAF_WITR -> if (day.night.shafAndWitrRakaat > 0) 1f else 0f
            else -> if (task.completed) 1f else 0f
        }
    }
    val prayer = runCatching { FardPrayer.valueOf(task.prayerName.orEmpty()) }.getOrNull() ?: return 0f
    val record = day.record(prayer)
    return when (kind) {
        DailyTaskKind.PRAYER_FARD -> when (record.outcome) {
            PrayerOutcome.IN_JAMAAH, PrayerOutcome.ON_TIME -> 1f
            PrayerOutcome.NOT_RECORDED, PrayerOutcome.NOT_YET, PrayerOutcome.MISSED -> 0f
        }
        DailyTaskKind.PRAYER_FIRST_JAMAAH -> if (record.firstJamaahCompleted) 1f else 0f
        DailyTaskKind.PRAYER_RAWATIB_BEFORE ->
            (record.rawatibBeforeCompleted.toFloat() / task.target.coerceAtLeast(1)).coerceIn(0f, 1f)
        DailyTaskKind.PRAYER_RAWATIB_AFTER ->
            (record.rawatibAfterCompleted.toFloat() / task.target.coerceAtLeast(1)).coerceIn(0f, 1f)
        DailyTaskKind.PRAYER_POST_ADHKAR -> if (record.postPrayerAdhkarCompleted) 1f else 0f
        DailyTaskKind.PRAYER_ADHAN_RESPONSE -> if (record.adhanResponseCompleted) 1f else 0f
        DailyTaskKind.PRAYER_WASILA_DUA -> if (record.duaAfterAdhanCompleted) 1f else 0f
        else -> if (task.completed) 1f else 0f
    }
}

internal data class DailyPlanProgressSummary(
    val completed: Int,
    val partial: Int,
    val notStarted: Int,
    val missed: Int,
    val percent: Int
)

internal fun dailyPlanDateScopedTaskProgress(
    task: DailyPlanTask,
    date: LocalDate,
    today: LocalDate,
    counterProgress: Map<String, Int>,
    counterTargets: Map<String, Int>,
    quranProgress: Map<String, QuranTaskPageProgress>,
    prayerDay: PrayerAccountabilityDay? = null,
    dailyDhikrProgress: Map<String, Int> = emptyMap(),
    dailyDhikrProgressAvailable: Boolean = false
): Float {
    if (task.dhikrIds.isNotEmpty()) {
        if (date.isBefore(today) && !dailyDhikrProgressAvailable) {
            val completed = task.dhikrIds.count { id -> id in task.completedDhikrIds || task.completed }
            return (completed.toFloat() / task.dhikrIds.size).coerceIn(0f, 1f)
        }
        return task.dhikrIds.map { id ->
            val target = (counterTargets[id] ?: 1).coerceAtLeast(1)
            ((dailyDhikrProgress[id] ?: 0).coerceAtLeast(0).toFloat() / target).coerceIn(0f, 1f)
        }.average().toFloat().coerceIn(0f, 1f)
    }
    if (task.dhikrId != null) {
        if (date.isBefore(today) && !dailyDhikrProgressAvailable) return if (task.completed) 1f else 0f
        val target = (counterTargets[task.dhikrId] ?: task.target).coerceAtLeast(1)
        return ((dailyDhikrProgress[task.dhikrId] ?: 0).coerceAtLeast(0).toFloat() / target).coerceIn(0f, 1f)
    }
    return dailyPlanTaskProgress(task, counterProgress, counterTargets, quranProgress, prayerDay)
}

internal fun shouldSeedDailyPlanDate(planDate: LocalDate, today: LocalDate): Boolean =
    !planDate.isBefore(today)

internal fun dailyPlanTaskDueDate(planDate: LocalDate, dayOffset: Int): LocalDate =
    planDate.plusDays(dayOffset.coerceIn(0, 1).toLong())

internal fun findMissedDailyPlanTasks(
    tasks: List<DailyPlanTask>,
    counterProgress: Map<String, Int>,
    counterTargets: Map<String, Int>,
    quranProgress: Map<String, QuranTaskPageProgress>,
    planDate: LocalDate,
    today: LocalDate,
    now: LocalDateTime,
    prayerDay: PrayerAccountabilityDay? = null,
    dailyDhikrProgress: Map<String, Int> = emptyMap(),
    dailyDhikrProgressAvailable: Boolean = false
): List<DailyPlanTask> = tasks.mapNotNull { task ->
    val time = task.scheduledTime?.let { runCatching { LocalTime.parse(it) }.getOrNull() } ?: return@mapNotNull null
    val due = LocalDateTime.of(dailyPlanTaskDueDate(planDate, task.scheduleDayOffset), time)
    val progress = dailyPlanDateScopedTaskProgress(task, planDate, today, counterProgress, counterTargets, quranProgress, prayerDay, dailyDhikrProgress, dailyDhikrProgressAvailable)
    task.takeIf { progress < 1f && !due.isAfter(now) }?.let { due to it }
}.sortedBy { it.first }.map { it.second }

internal fun summarizeDailyPlanProgress(
    tasks: List<DailyPlanTask>,
    counterProgress: Map<String, Int>,
    counterTargets: Map<String, Int>,
    quranProgress: Map<String, QuranTaskPageProgress>,
    planDate: LocalDate,
    today: LocalDate,
    now: LocalDateTime,
    prayerDay: PrayerAccountabilityDay? = null,
    dailyDhikrProgress: Map<String, Int> = emptyMap(),
    dailyDhikrProgressAvailable: Boolean = false
): DailyPlanProgressSummary {
    if (tasks.isEmpty()) return DailyPlanProgressSummary(0, 0, 0, 0, 0)
    val progress = tasks.map { dailyPlanDateScopedTaskProgress(it, planDate, today, counterProgress, counterTargets, quranProgress, prayerDay, dailyDhikrProgress, dailyDhikrProgressAvailable) }
    val completed = progress.count { it >= 1f }
    val partial = progress.count { it > 0f && it < 1f }
    val notStarted = progress.count { it <= 0f }
    val missed = findMissedDailyPlanTasks(tasks, counterProgress, counterTargets, quranProgress, planDate, today, now, prayerDay, dailyDhikrProgress, dailyDhikrProgressAvailable).size
    val percent = (progress.average() * 100).toInt()
    return DailyPlanProgressSummary(completed, partial, notStarted, missed, percent)
}

internal data class DailyPlanAdhkarAchievement(
    val completedCards: Int,
    val totalCards: Int,
    val completedRepetitions: Int?,
    val targetRepetitions: Int?
) {
    val hasRepetitionHistory: Boolean
        get() = completedRepetitions != null && targetRepetitions != null
}

/**
 * Counts distinct Dhikr cards from the selected date's own completion flags.
 * Global counter preferences and closure counter copies are not date-scoped and
 * therefore must never be presented as that day's repetition totals.
 * Repetition values remain unavailable until the date-scoped progress ledger exists.
 */
internal fun summarizeDailyPlanAdhkarAchievement(
    tasks: List<DailyPlanTask>,
    date: LocalDate? = null,
    today: LocalDate? = null,
    dailyDhikrProgress: Map<String, Int> = emptyMap(),
    counterTargets: Map<String, Int> = emptyMap(),
    repetitionHistoryAvailable: Boolean = false
): DailyPlanAdhkarAchievement {
    val adhkarKinds = setOf(
        DailyTaskKind.MORNING, DailyTaskKind.EVENING,
        DailyTaskKind.COLLECTION, DailyTaskKind.FREE_DHIKR
    )
    val owners = linkedMapOf<String, MutableList<DailyPlanTask>>()
    tasks.filter { it.kind in adhkarKinds }.forEach { task ->
        (task.dhikrIds + listOfNotNull(task.dhikrId)).forEach { id ->
            if (id.isNotBlank()) owners.getOrPut(id) { mutableListOf() }.add(task)
        }
    }
    val ids = owners.keys.toList()
    val useDailyLedger = repetitionHistoryAvailable || (date != null && today != null && !date.isBefore(today))
    val completedCards = ids.count { id ->
        if (useDailyLedger) {
            (dailyDhikrProgress[id] ?: 0) >= (counterTargets[id] ?: 1).coerceAtLeast(1)
        } else {
            owners.getValue(id).any { task ->
                id in task.completedDhikrIds ||
                    (task.dhikrId == id && task.completed) ||
                    (task.dhikrIds.isNotEmpty() && task.completed)
            }
        }
    }
    val completedRepetitions = if (repetitionHistoryAvailable) ids.sumOf { (dailyDhikrProgress[it] ?: 0).coerceAtLeast(0) } else null
    val targetRepetitions = if (repetitionHistoryAvailable) ids.sumOf { id ->
        (counterTargets[id] ?: owners.getValue(id).first().target).coerceAtLeast(1)
    } else null
    return DailyPlanAdhkarAchievement(
        completedCards = completedCards,
        totalCards = ids.size,
        completedRepetitions = completedRepetitions,
        targetRepetitions = targetRepetitions
    )
}

internal fun prayerDailyPlanProgressValues(day: PrayerAccountabilityDay): List<Float> {
    // Unrecorded and "not yet" fards are neutral: they do not lower the
    // plan percentage until the user records a final outcome.
    val fardProgress = FardPrayer.entries.mapNotNull { prayer ->
        when (day.record(prayer).outcome) {
            PrayerOutcome.IN_JAMAAH, PrayerOutcome.ON_TIME -> 1f
            PrayerOutcome.MISSED -> 0f
            PrayerOutcome.NOT_RECORDED, PrayerOutcome.NOT_YET -> null
        }
    }
    val rawatibRequired = day.prayers.sumOf { it.prayer.rawatibRequired }.coerceAtLeast(1)
    val rawatibCompleted = day.prayers.sumOf { it.rawatibCompleted }
    return fardProgress + (rawatibCompleted.toFloat() / rawatibRequired).coerceIn(0f, 1f)
}

internal fun summarizeDailyPlanProgressIncludingPrayer(
    tasks: List<DailyPlanTask>,
    counterProgress: Map<String, Int>,
    counterTargets: Map<String, Int>,
    quranProgress: Map<String, QuranTaskPageProgress>,
    planDate: LocalDate,
    today: LocalDate,
    now: LocalDateTime,
    prayerDay: PrayerAccountabilityDay?,
    dailyDhikrProgress: Map<String, Int> = emptyMap(),
    dailyDhikrProgressAvailable: Boolean = false
): DailyPlanProgressSummary {
    val base = summarizeDailyPlanProgress(tasks, counterProgress, counterTargets, quranProgress, planDate, today, now, prayerDay, dailyDhikrProgress, dailyDhikrProgressAvailable)
    if (prayerDay == null || tasks.any { it.prayerName != null }) return base
    val values = tasks.map { dailyPlanDateScopedTaskProgress(it, planDate, today, counterProgress, counterTargets, quranProgress, prayerDay, dailyDhikrProgress, dailyDhikrProgressAvailable) } +
        prayerDailyPlanProgressValues(prayerDay)
    if (values.isEmpty()) return base
    val missedFards = prayerDay.prayers.count { it.outcome == PrayerOutcome.MISSED }
    return DailyPlanProgressSummary(
        completed = values.count { it >= 1f },
        partial = values.count { it > 0f && it < 1f },
        notStarted = values.count { it <= 0f },
        missed = base.missed + missedFards,
        percent = (values.average() * 100).toInt()
    )
}

internal class DailyPlanStore(context: Context) {
    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences("azkar_daily_plans_v1", Context.MODE_PRIVATE)
    private val closureStore = DailyPlanClosureStore(appContext)

    fun load(date: LocalDate): List<DailyPlanTask> {
        val raw = try {
            prefs.getString(date.toString(), null)
        } catch (failure: Exception) {
            throw IllegalStateException("تعذر قراءة بيانات خطة $date؛ احتفظنا بالبيانات الأصلية ولم نغيّرها.", failure)
        } ?: return emptyList()
        return try {
            val array = JSONArray(raw)
            (0 until array.length()).map { index ->
                val item = array.getJSONObject(index)
                val id = item.getString("id")
                val title = item.getString("title")
                require(id.isNotBlank() && title.isNotBlank()) { "معرّف أو عنوان مهمة فارغ." }
                DailyPlanTask(
                    id = id,
                    kind = DailyTaskKind.valueOf(item.getString("kind")),
                    title = title,
                    detail = item.optString("detail"),
                    target = item.optInt("target", 1).coerceAtLeast(1),
                    completed = item.optBoolean("completed"),
                    dhikrId = item.optString("dhikrId").takeIf { it.isNotBlank() },
                    scheduledTime = item.optString("scheduledTime").takeIf { it.matches(Regex("\\d{2}:\\d{2}")) },
                    reminderMinutes = item.optInt("reminderMinutes", 10).coerceIn(0, 60),
                    benefit = item.optString("benefit").takeIf { it.isNotBlank() },
                    source = item.optString("source").takeIf { it.isNotBlank() },
                    priority = item.optBoolean("priority", false),
                    prayerName = item.optString("prayerName").takeIf { it.isNotBlank() },
                    prayerSubtask = item.optString("prayerSubtask").takeIf { it.isNotBlank() },
                    dhikrIds = item.optJSONArray("dhikrIds")?.let { array -> (0 until array.length()).map { array.getString(it) }.distinct() }.orEmpty(),
                    completedDhikrIds = item.optJSONArray("completedDhikrIds")?.let { array -> (0 until array.length()).map { array.getString(it) }.toSet() }.orEmpty(),
                    scheduleDayOffset = item.optInt("scheduleDayOffset", 0).coerceIn(0, 1)
                )
            }
        } catch (failure: Exception) {
            throw IllegalStateException(
                "تعذر قراءة خطة $date بسبب بيانات تالفة؛ لم يتم تحويلها إلى خطة فارغة أو استبدالها.",
                failure
            )
        }
    }

    fun loadQuranProgress(date: LocalDate): Map<String, QuranTaskPageProgress> {
        val raw = prefs.getString("quran_progress_$date", null) ?: return emptyMap()
        return try {
            val root = JSONObject(raw)
            buildMap {
                val keys = root.keys()
                while (keys.hasNext()) {
                    val taskId = keys.next()
                    require(taskId.isNotBlank()) { "معرّف مهمة قرآنية فارغ." }
                    val item = root.getJSONObject(taskId)
                    val first = item.getInt("first")
                    val last = item.getInt("last")
                    require(first in 1..604 && last in first..604) { "نطاق صفحات محفوظ غير صالح." }
                    val pages = item.getJSONArray("visited")
                    val visited = buildSet {
                        for (index in 0 until pages.length()) {
                            val page = pages.getInt(index)
                            require(page in first..last) { "صفحة محفوظة خارج نطاق الورد." }
                            add(page)
                        }
                    }
                    put(taskId, QuranTaskPageProgress(first, last, visited))
                }
            }
        } catch (failure: Exception) {
            // Never turn unreadable progress into an empty map: recordQuranPage
            // relies on this read before writing and must not overwrite damaged data.
            throw IllegalStateException("تعذر قراءة تقدم الورد القرآني المحفوظ؛ لم يتم استبدال البيانات.", failure)
        }
    }

    fun recordQuranPage(date: LocalDate, taskId: String, page: Int, firstPage: Int, lastPage: Int) =
        closureStore.withOpenDate(date) {
            require(taskId.isNotBlank() && firstPage in 1..604 && lastPage in firstPage..604)
            if (page !in firstPage..lastPage) return@withOpenDate
            val progress = loadQuranProgress(date).toMutableMap()
            val current = progress[taskId]?.takeIf { it.firstPage == firstPage && it.lastPage == lastPage }
                ?: QuranTaskPageProgress(firstPage, lastPage, emptySet())
            val updated = current.record(page)
            if (updated == current) return@withOpenDate
            progress[taskId] = updated
            val root = JSONObject()
            progress.forEach { (id, value) ->
                root.put(id, JSONObject()
                    .put("first", value.firstPage)
                    .put("last", value.lastPage)
                    .put("visited", JSONArray().also { array -> value.visitedInRange.sorted().forEach(array::put) }))
            }
            check(prefs.edit().putString("quran_progress_$date", root.toString()).commit()) { "تعذر حفظ تقدم ورد القرآن" }
        }

    fun setDhikrCompleted(date: LocalDate, dhikrId: String, completed: Boolean) =
        setDhikrCompletions(date, mapOf(dhikrId to completed))

    fun setDhikrCompletions(date: LocalDate, completionByDhikrId: Map<String, Boolean>) {
        if (completionByDhikrId.isEmpty()) return
        closureStore.withOpenDate(date) {
            val current = load(date)
            val updated = applyDailyPlanDhikrCompletionUpdates(current, completionByDhikrId)
            if (updated != current) {
                save(date, updated)
                DailyPlanAlarmScheduler.scheduleUpcoming(appContext)
            }
        }
    }

    fun rawPlan(date: LocalDate): String? = prefs.getString(date.toString(), null)

    fun resetCorruptPlanAfterBackup(date: LocalDate, expectedRaw: String) =
        closureStore.withOpenDate(date) {
            val currentRaw = prefs.getString(date.toString(), null)
            check(currentRaw == expectedRaw) { "تغيرت بيانات الخطة منذ إنشاء النسخة الاحتياطية؛ لم يتم تعديلها." }
            check(prefs.edit().putString(date.toString(), "[]").commit()) { "تعذر تهيئة الخطة بعد النسخ الاحتياطي." }
        }

    fun save(date: LocalDate, tasks: List<DailyPlanTask>) = closureStore.withOpenDate(date) {
        // Validate the existing payload before writing. If it is corrupt, keep
        // the original raw value intact until the user explicitly recovers it.
        load(date)
        val array = JSONArray()
        tasks.forEach { task ->
            array.put(
                JSONObject()
                    .put("id", task.id)
                    .put("kind", task.kind.name)
                    .put("title", task.title)
                    .put("detail", task.detail)
                    .put("target", task.target)
                    .put("completed", task.completed)
                    .put("dhikrId", task.dhikrId)
                    .put("scheduledTime", task.scheduledTime)
                    .put("reminderMinutes", task.reminderMinutes)
                    .put("benefit", task.benefit)
                    .put("source", task.source)
                    .put("priority", task.priority)
                    .put("prayerName", task.prayerName)
                    .put("prayerSubtask", task.prayerSubtask)
                    .put("dhikrIds", JSONArray().also { array -> task.dhikrIds.forEach(array::put) })
                    .put("completedDhikrIds", JSONArray().also { array -> task.completedDhikrIds.forEach(array::put) })
                    .put("scheduleDayOffset", task.scheduleDayOffset)
            )
        }
        check(prefs.edit().putString(date.toString(), array.toString()).commit()) { "تعذر حفظ خطة اليوم" }
    }
}

/**
 * Expands grouped Daily Plan memberships into the same one-card-per-dhikr model used
 * by the morning/evening reader. Canonical IDs are de-duplicated across the whole day,
 * while the first scheduled group owns the visible card and its ordering.
 */
internal fun expandDailyPlanDhikrDisplayTasks(
    tasks: List<DailyPlanTask>,
    adhkarOptions: List<Dhikr>
): List<DailyPlanTask> {
    val dhikrById = adhkarOptions.associateBy { it.id }
    val seenCanonicalIds = mutableSetOf<String>()
    return buildList {
        tasks.forEach { sourceTask ->
            val memberIds = when {
                sourceTask.dhikrIds.isNotEmpty() -> sourceTask.dhikrIds
                sourceTask.dhikrId != null -> listOf(sourceTask.dhikrId)
                else -> emptyList()
            }
            if (memberIds.isEmpty()) {
                add(sourceTask)
            } else {
                memberIds.mapNotNull { memberId -> dhikrById[memberId]?.let { memberId to it } }
                    .forEach { (memberId, dhikr) ->
                        if (seenCanonicalIds.add(dhikr.canonicalDhikrId)) {
                            add(
                                sourceTask.copy(
                                    id = if (sourceTask.dhikrIds.isNotEmpty()) "${sourceTask.id}::plan_dhikr::${memberId}" else sourceTask.id,
                                    title = dhikr.title,
                                    detail = sourceTask.title,
                                    dhikrId = memberId,
                                    dhikrIds = emptyList(),
                                    completed = false,
                                    completedDhikrIds = emptySet(),
                                    benefit = dhikr.virtue,
                                    source = dhikr.source
                                )
                            )
                        }
                    }
            }
        }
    }
}

@Composable
