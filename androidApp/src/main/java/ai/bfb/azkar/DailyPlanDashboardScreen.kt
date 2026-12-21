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
internal fun DailyPlanDashboardScreen(
    palette: Palette,
    adhkarOptions: List<Dhikr>,
    counterProgress: Map<String, Int>,
    counterTargets: Map<String, Int>,
    onBack: () -> Unit,
    onOpenDhikrSession: (List<String>, LocalDate) -> Unit,
    onOpenQuran: (DailyPlanTask, LocalDate) -> Unit,
    onOpenQuranV2: (ProjectedPlanItem, LocalDate) -> Unit = { _, _ -> },
    onOpenPrayerAccountability: (String?) -> Unit = {},
    initialDate: LocalDate = LocalDate.now(),
    quranWirdConfig: QuranWirdScheduleConfig = QuranWirdScheduleConfig(),
    timeFormatPreference: TimeFormatPreference,
    sessionDhikrProgress: Map<String, Int> = emptyMap(),
    sessionDhikrProgressDate: LocalDate? = null,
    adhkarFontScale: Float = 1f,
    adhkarFontFamily: FontFamilyChoice = FontFamilyChoice.SYSTEM,
    adhkarLetterSpacing: Float = 0f,
    adhkarLineSpacing: Float = 1f,
    adhkarCardCornerRadius: Float = 18f,
    reduceAdhkarMotion: Boolean = false,
    showVerificationColors: Boolean = true,
    verificationColorStyle: String = "SIDE_BAR"
) {
    val context = LocalContext.current
    val store = remember(context) { DailyPlanStore(context) }
    val dailyDhikrProgressStore = remember(context) { DailyPlanDhikrProgressStore(context.applicationContext) }
    val operationalDayPreferencesStore = remember(context) { DailyPlanOperationalDayPreferencesStore(context.applicationContext) }
    var operationalDayPreferencesLoad by remember(operationalDayPreferencesStore) {
        mutableStateOf(runCatching { operationalDayPreferencesStore.load() })
    }
    var operationalDayPreferences by remember(operationalDayPreferencesStore) {
        mutableStateOf(operationalDayPreferencesLoad.getOrDefault(DailyPlanOperationalDayPreferences()))
    }
    val prayerDashboardRepository = remember(context) {
        SharedPreferencesPrayerDashboardRepository(context.applicationContext)
    }
    var operationalDayResolutionError by remember { mutableStateOf<String?>(null) }
    fun resolveCurrentOperationalDate(instant: Instant = Instant.now()): LocalDate =
        currentDailyPlanOperationalDate(context, instant)
    val schedulePreferencesStore = remember(context) { DailyPlanSchedulePreferencesStore(context) }
    var schedulePreferencesLoad by remember(schedulePreferencesStore) { mutableStateOf(runCatching { schedulePreferencesStore.load() }) }
    var schedulePreferences by remember(schedulePreferencesStore) { mutableStateOf(schedulePreferencesLoad.getOrDefault(DailyPlanSchedulePreferences())) }
    val closureStore = remember(context) { DailyPlanClosureStore(context) }
    val specialDateStore = remember(context) { DailyPlanSpecialDateStore(context.applicationContext) }
    var eidDatesLoad by remember(specialDateStore) { mutableStateOf(runCatching { specialDateStore.load() }) }
    val manualEidDates = eidDatesLoad.getOrDefault(emptyMap())
    val calendarPreferencesStore = remember(context) { IslamicCalendarPreferencesStore(context.applicationContext) }
    var hijriOffsetLoad by remember(calendarPreferencesStore) {
        mutableStateOf(runCatching { calendarPreferencesStore.loadOffsetDays() })
    }
    val hijriOffsetDays = hijriOffsetLoad.getOrDefault(0)
    var showIslamicCalendar by remember { mutableStateOf(false) }
    var pendingEidDate by remember { mutableStateOf<LocalDate?>(null) }
    var showEidKindDialog by remember { mutableStateOf(false) }
    var today by remember { mutableStateOf(runCatching { resolveCurrentOperationalDate() }.getOrDefault(LocalDate.now())) }
    var selectedDate by remember { mutableStateOf(initialDate) }
    val eidDates = remember(manualEidDates, selectedDate, hijriOffsetDays) {
        mergeDailyPlanEidDates(selectedDate, manualEidDates, hijriOffsetDays)
    }
    val lifecycleOwner = LocalLifecycleOwner.current
    val latestToday by rememberUpdatedState(today)
    val latestSelectedDate by rememberUpdatedState(selectedDate)
    var prayerReloadToken by remember(selectedDate) { mutableIntStateOf(0) }
    var dailyDhikrProgressReloadToken by remember(selectedDate) { mutableIntStateOf(0) }
    LaunchedEffect(operationalDayPreferences, operationalDayPreferencesLoad.isFailure) {
        runCatching { resolveCurrentOperationalDate() }
            .onSuccess { resolved ->
                val previous = today
                today = resolved
                if (selectedDate == previous || selectedDate == LocalDate.now()) selectedDate = resolved
                operationalDayResolutionError = null
            }
            .onFailure { operationalDayResolutionError = it.message ?: "تعذر تحديد اليوم التشغيلي" }
    }
    // Re-evaluate the configured boundary frequently; the next day may begin at Fajr or Maghrib.
    LaunchedEffect(Unit) {
        while (true) {
            delay(60_000L)
            runCatching { resolveCurrentOperationalDate() }
                .onSuccess { resolved ->
                    if (resolved != today) {
                        val previous = today
                        today = resolved
                        if (selectedDate == previous) selectedDate = resolved
                    }
                    operationalDayResolutionError = null
                }
                .onFailure { operationalDayResolutionError = it.message ?: "تعذر تحديد اليوم التشغيلي" }
        }
    }
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                prayerReloadToken += 1
                dailyDhikrProgressReloadToken += 1
                runCatching { resolveCurrentOperationalDate() }
                    .onSuccess { newToday ->
                        if (newToday != latestToday) {
                            val previousToday = latestToday
                            today = newToday
                            if (latestSelectedDate == previousToday) selectedDate = newToday
                        }
                        operationalDayResolutionError = null
                    }
                    .onFailure { operationalDayResolutionError = it.message ?: "تعذر تحديد اليوم التشغيلي" }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    var planReloadToken by remember(selectedDate) { mutableIntStateOf(0) }
    var closureReloadToken by remember(selectedDate) { mutableIntStateOf(0) }
    val selectedClosureLoad = remember(closureStore, selectedDate, closureReloadToken) {
        runCatching { closureStore.load(selectedDate) }
    }
    val selectedClosure = selectedClosureLoad.getOrNull()
    val selectedPlanLoad = remember(store, selectedDate, planReloadToken) { runCatching { store.load(selectedDate) } }
    // Reload generation is part of identity: otherwise Compose can retain the prior date's task list after storage refresh.
    var tasks by remember(selectedDate, planReloadToken) { mutableStateOf(selectedPlanLoad.getOrDefault(emptyList())) }
    val selectedPlanError = selectedPlanLoad.exceptionOrNull()?.message
    var showAdd by remember { mutableStateOf(false) }
    var showProgressOverview by remember { mutableStateOf(false) }
    var showMonthCalendar by remember { mutableStateOf(false) }
    var calendarMonth by remember { mutableStateOf(YearMonth.from(initialDate)) }
    var showScheduleSettings by remember { mutableStateOf(false) }
    var scheduleDraft by remember { mutableStateOf(schedulePreferences) }
    var showMissedDetails by remember(selectedDate) { mutableStateOf(false) }
    var showAddPrayerTasks by remember { mutableStateOf(false) }
    var showOperationalDaySettings by remember { mutableStateOf(false) }
    var operationalDayDraft by remember { mutableStateOf(operationalDayPreferences.mode) }
    var editingGroupName by remember { mutableStateOf<String?>(null) }
    var groupNameDraft by remember { mutableStateOf("") }
    var editingTask by remember { mutableStateOf<DailyPlanTask?>(null) }
    var taskTitleDraft by remember { mutableStateOf("") }
    var taskTimeDraft by remember { mutableStateOf("") }
    var taskReminderDraft by remember { mutableStateOf("10") }
    var taskPriorityDraft by remember { mutableStateOf(false) }
    var taskOrderMenuId by remember { mutableStateOf<String?>(null) }
    var notice by remember { mutableStateOf<String?>(null) }
    var backupRaw by remember(selectedDate) { mutableStateOf<String?>(null) }
    var showRecoveryConfirmation by remember { mutableStateOf(false) }
    val corruptPlanExportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            runCatching {
                val raw = store.rawPlan(selectedDate)
                    ?: throw IllegalStateException("لم تعد هناك بيانات تالفة لهذا التاريخ.")
                context.contentResolver.openOutputStream(uri)?.use { output ->
                    output.write(raw.toByteArray(Charsets.UTF_8))
                } ?: throw IllegalStateException("تعذر فتح ملف النسخة الاحتياطية للكتابة.")
                raw
            }.onSuccess { raw ->
                backupRaw = raw
                notice = "تم حفظ النسخة الأصلية للخطة التالفة"
            }.onFailure { failure ->
                backupRaw = null
                notice = failure.message ?: "تعذر تصدير النسخة الاحتياطية"
            }
        }
    }
    BackHandler(onBack = onBack)
    val notificationPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) DailyPlanAlarmScheduler.scheduleUpcoming(context)
    }
    LaunchedEffect(selectedDate) { DailyPlanAlarmScheduler.scheduleUpcoming(context) }
    fun save(next: List<DailyPlanTask>) {
        if (selectedClosureLoad.isFailure) {
            notice = "تعذر التحقق من سجل إغلاق هذا اليوم؛ أوقفنا التعديل حفاظاً على البيانات."
            return
        }
        if (selectedClosure != null) {
            notice = "هذا اليوم مغلق ومحفوظ في سجل المحاسبة؛ لا يمكن تعديل خطته."
            return
        }
        runCatching { store.save(selectedDate, next) }
            .onSuccess {
                tasks = next
                DailyPlanAlarmScheduler.scheduleUpcoming(context)
                notice = "تم حفظ خطة التاريخ المحدد"
            }
            .onFailure { notice = it.message ?: "تعذر حفظ الخطة" }
    }

    // Create the recurring morning/evening/sleep routine automatically once per date.
    // Existing custom tasks are preserved; canonical V11 IDs prevent cross-section duplicates.
    val dailyDhikrProgressLoad = remember(dailyDhikrProgressStore, selectedDate, dailyDhikrProgressReloadToken, sessionDhikrProgress, sessionDhikrProgressDate, selectedClosure) {
        val frozenVersion = selectedClosure?.progressSnapshotJson?.let {
            runCatching { JSONObject(it).optInt("dhikrProgressSourceVersion", 0) }.getOrDefault(0)
        } ?: 0
        when {
            selectedClosure != null && frozenVersion >= 1 ->
                runCatching { DailyPlanClosureCoordinator.closedDhikrCounterMap(selectedClosure.progressSnapshotJson) }
            sessionDhikrProgressDate == selectedDate ->
                runCatching { sessionDhikrProgress }
            else ->
                runCatching { dailyDhikrProgressStore.load(selectedDate).counts }
        }
    }
    val dailyDhikrProgress = dailyDhikrProgressLoad.getOrDefault(emptyMap())
    val dailyDhikrProgressAvailable = !selectedDate.isBefore(today) ||
        runCatching { dailyDhikrProgressStore.rawDate(selectedDate) != null }.getOrDefault(false) ||
        selectedClosure?.progressSnapshotJson?.let {
            runCatching { JSONObject(it).optInt("dhikrProgressSourceVersion", 0) >= 1 }.getOrDefault(false)
        } == true
    val dailyDhikrProgressError = dailyDhikrProgressLoad.exceptionOrNull()?.message

    LaunchedEffect(dailyDhikrProgressError) {
        dailyDhikrProgressError?.let { notice = it }
    }
    LaunchedEffect(selectedDate, today, adhkarOptions, counterProgress, counterTargets, schedulePreferences, planReloadToken, dailyDhikrProgressError) {
        if (dailyDhikrProgressError != null) return@LaunchedEffect
        if (!shouldSeedDailyPlanDate(selectedDate, today)) return@LaunchedEffect
        if (runCatching { closureStore.isClosed(selectedDate) }.getOrDefault(true)) return@LaunchedEffect
        if (schedulePreferencesLoad.isFailure) return@LaunchedEffect
        val markerPrefs = context.getSharedPreferences("azkar_daily_plan_defaults", Context.MODE_PRIVATE)
        val markerKey = "initialized_${selectedDate}"
        val initialized = markerPrefs.getBoolean(markerKey, false)
        val existing = runCatching { store.load(selectedDate) }.getOrNull() ?: return@LaunchedEffect
        val canonicalByPlacement = adhkarOptions.associate { it.id to it.canonicalDhikrId }
        val excludedCanonicalIds = if (initialized) emptySet() else existing
            .filterNot { it.id.startsWith("default_${selectedDate}_") }
            .flatMap { it.dhikrIds + listOfNotNull(it.dhikrId) }
            .mapNotNull { canonicalByPlacement[it] }
            .toSet()
        val generated = createDefaultDailyPlanDhikrTasks(
            selectedDate, adhkarOptions, counterProgress, counterTargets, schedulePreferences,
            excludedCanonicalIds
        )
        if (generated.isEmpty()) {
            if (adhkarOptions.any { it.categoryLabel in setOf("أذكار الصباح", "أذكار المساء", "الأوراد اليومية", "الأحزاب الكبرى", "أذكار النوم") }) {
                markerPrefs.edit().putBoolean(markerKey, true).apply()
            }
            return@LaunchedEffect
        }
        val existingDefaults = existing.filter { it.id.startsWith("default_${selectedDate}_") }.associateBy { it.id }
        val mergedDefaults = generated.map { generatedTask ->
            mergeGeneratedDailyPlanDhikrTask(generatedTask, existingDefaults[generatedTask.id])
        }
        val updated = if (initialized) {
            val defaultsById = mergedDefaults.associateBy { it.id }
            existing.map { task -> defaultsById[task.id] ?: task }
        } else {
            mergedDefaults + existing.filterNot { it.id.startsWith("default_${selectedDate}_") }
        }
        if (updated != existing) {
            runCatching { store.save(selectedDate, updated) }
                .onSuccess {
                    tasks = updated
                    DailyPlanAlarmScheduler.scheduleUpcoming(context)
                    markerPrefs.edit().putBoolean(markerKey, true).apply()
                    if (selectedDate == today) notice = "تم إعداد روتين اليوم تلقائيًا: الصباح والمساء والنوم."
                }
                .onFailure { notice = it.message ?: "تعذر إنشاء الروتين اليومي الافتراضي" }
        } else if (!initialized) {
            markerPrefs.edit().putBoolean(markerKey, true).apply()
        }
    }

    // Project a stable consecutive daily slice for any selected future date.
    // If today's completion already advanced the persisted cursor, tomorrow starts at that cursor.
    LaunchedEffect(selectedDate, today, quranWirdConfig, planReloadToken) {
        if (!quranWirdConfig.enabled || selectedDate < today) return@LaunchedEffect
        if (runCatching { closureStore.isClosed(selectedDate) }.getOrDefault(true)) return@LaunchedEffect
        val markerPrefs = context.getSharedPreferences("azkar_preferences", Context.MODE_PRIVATE)
        val daysFromToday = java.time.temporal.ChronoUnit.DAYS.between(today, selectedDate).toInt()
        val alreadyAdvancedDays = (0 until daysFromToday).count { offset ->
            markerPrefs.getBoolean("quran_wird_cursor_advanced_${today.plusDays(offset.toLong())}", false)
        }
        // The stored cursor already includes each completed day before the selected date.
        val dayOffset = (daysFromToday - alreadyAdvancedDays).coerceAtLeast(0)
        val existing = runCatching { store.load(selectedDate) }.getOrNull() ?: return@LaunchedEffect
        val existingIds = existing.mapTo(mutableSetOf()) { it.id }
        val hasVariableWird = existing.any { it.id.startsWith("quran_wird_var_${selectedDate}_") }
        val additions = QuranWirdPlanGenerator.generateForDate(quranWirdConfig, selectedDate, dayOffset)
            .filterNot { generated ->
                if (generated.isVariableSequential) hasVariableWird
                else generated.stableTaskId in existingIds
            }
            .map { generated ->
                val kind = when (generated.targetKind) {
                    QuranWirdTargetKind.SURAH -> DailyTaskKind.QURAN_SURAH
                    QuranWirdTargetKind.JUZ -> DailyTaskKind.QURAN_JUZ
                    QuranWirdTargetKind.HIZB -> DailyTaskKind.QURAN_HIZB
                    QuranWirdTargetKind.PAGES -> DailyTaskKind.QURAN_PAGES
                }
                DailyPlanTask(
                    id = generated.stableTaskId,
                    kind = kind,
                    title = generated.titleAr,
                    detail = if (kind == DailyTaskKind.QURAN_PAGES) {
                        "${generated.rangeStart} - ${generated.rangeEnd}"
                    } else generated.subtitleAr,
                    target = 1,
                    completed = false,
                    scheduledTime = generated.scheduledTimeHHmm,
                    reminderMinutes = 10
                )
            }
        if (additions.isNotEmpty()) {
            val updated = existing + additions
            runCatching { store.save(selectedDate, updated) }
                .onSuccess {
                    tasks = updated
                    DailyPlanAlarmScheduler.scheduleUpcoming(context)
                    notice = "أُضيف الورد القرآني المجدول إلى الخطة دون تكرار المهام الموجودة."
                }
                .onFailure { notice = it.message ?: "تعذر إضافة الورد القرآني إلى الخطة." }
        }
    }

    val quranProgressLoad = remember(store, selectedDate, tasks) {
        runCatching { store.loadQuranProgress(selectedDate) }
    }
    val quranProgress = quranProgressLoad.getOrDefault(emptyMap())
    val quranProgressError = quranProgressLoad.exceptionOrNull()?.message
    val prayerAccountabilityRepository = remember(context) {
        SharedPreferencesPrayerAccountabilityRepository(context.applicationContext)
    }
    val prayerDayLoad = remember(prayerAccountabilityRepository, selectedDate, prayerReloadToken) {
        runCatching { prayerAccountabilityRepository.loadDay(selectedDate) }
    }
    val prayerDay = prayerDayLoad.getOrNull()
    val prayerSchedule = remember(prayerDashboardRepository, selectedDate) {
        runCatching { prayerDashboardRepository.load()?.let { config -> prayerTimesFor(config, selectedDate) } }.getOrNull()
    }
    val progressSummary = summarizeDailyPlanProgressIncludingPrayer(
        tasks, counterProgress, counterTargets, quranProgress, selectedDate, today,
        LocalDateTime.now(), prayerDay, dailyDhikrProgress, dailyDhikrProgressAvailable
    )
    val missedTasks = findMissedDailyPlanTasks(
        tasks, counterProgress, counterTargets, quranProgress, selectedDate, today, LocalDateTime.now(), prayerDay,
        dailyDhikrProgress, dailyDhikrProgressAvailable
    )
    val completedCount = progressSummary.completed
    val percent = selectedClosure?.let { (it.overallScore * 100).toInt() } ?: progressSummary.percent
    val adhkarAchievement = summarizeDailyPlanAdhkarAchievement(
        tasks = tasks,
        date = selectedDate,
        today = today,
        dailyDhikrProgress = dailyDhikrProgress,
        counterTargets = counterTargets,
        repetitionHistoryAvailable = dailyDhikrProgressAvailable || selectedClosure?.progressSnapshotJson
            ?.let { runCatching { JSONObject(it).optInt("dhikrProgressSourceVersion", 0) >= 1 }.getOrDefault(false) } == true
    )
    val adhkarAchievementLabel = buildString {
        append("الأذكار: ${adhkarAchievement.completedCards}/${adhkarAchievement.totalCards} ذكر مكتمل")
        if (adhkarAchievement.hasRepetitionHistory) {
            append(" • التكرارات: ${adhkarAchievement.completedRepetitions}/${adhkarAchievement.targetRepetitions}")
        } else {
            append(" • تفاصيل التكرارات التاريخية غير محفوظة")
        }
    }
    val dateLabel = selectedDate.format(DateTimeFormatter.ofPattern("EEEE d MMMM", Locale("ar", "EG")))
    val selectedEidKindLabel = when (eidDates[selectedDate]) {
        PlanDayKind.EID_FITR -> "عيد الفطر"
        PlanDayKind.EID_ADHA -> "عيد الأضحى"
        else -> null
    }

    fun saveEidDate(date: LocalDate, kind: PlanDayKind?) {
        runCatching {
            if (kind == null) specialDateStore.remove(date) else specialDateStore.set(date, kind)
            specialDateStore.load()
        }.onSuccess { updated ->
            eidDatesLoad = Result.success(updated)
            notice = when (kind) {
                null -> "تم إزالة تصنيف العيد من $date"
                PlanDayKind.EID_FITR -> "تم حفظ $date كتاريخ عيد الفطر"
                PlanDayKind.EID_ADHA -> "تم حفظ $date كتاريخ عيد الأضحى"
                else -> "تم تحديث تصنيف اليوم $date"
            }
        }.onFailure { failure ->
            eidDatesLoad = Result.failure(failure)
            notice = failure.message ?: "تعذر حفظ تاريخ العيد"
        }
    }
    val weeklyPlans = remember(selectedDate, tasks, today, counterProgress, counterTargets, prayerAccountabilityRepository, closureReloadToken, dailyDhikrProgressStore, sessionDhikrProgress) {
        (6 downTo 0).map { offset ->
            val date = selectedDate.minusDays(offset.toLong())
            val closedDayLoad = runCatching { closureStore.load(date) }
            val closedDay = closedDayLoad.getOrNull()
            val dayTasks = runCatching { store.load(date) }
            val dayQuranProgress = runCatching { store.loadQuranProgress(date) }.getOrDefault(emptyMap())
            val dayPrayer = runCatching { prayerAccountabilityRepository.loadDay(date) }.getOrNull()
            val frozenLedger = closedDay?.takeIf {
                runCatching { JSONObject(it.progressSnapshotJson).optInt("dhikrProgressSourceVersion", 0) >= 1 }.getOrDefault(false)
            }?.let { DailyPlanClosureCoordinator.closedDhikrCounterMap(it.progressSnapshotJson) }
            val dayDhikrProgress = frozenLedger ?: runCatching { dailyDhikrProgressStore.load(date).counts }.getOrDefault(emptyMap())
            val dayHasLedger = date >= today || frozenLedger != null ||
                runCatching { dailyDhikrProgressStore.rawDate(date) != null }.getOrDefault(false)
            val loadedTasks = dayTasks.getOrDefault(emptyList())
            val values = if (loadedTasks.any { it.prayerName != null }) {
                loadedTasks.map { dailyPlanDateScopedTaskProgress(it, date, today, counterProgress, counterTargets, dayQuranProgress, dayPrayer, dayDhikrProgress, dayHasLedger) }
            } else {
                loadedTasks.map { dailyPlanDateScopedTaskProgress(it, date, today, counterProgress, counterTargets, dayQuranProgress, dayPrayer, dayDhikrProgress, dayHasLedger) } +
                    (dayPrayer?.let(::prayerDailyPlanProgressValues) ?: emptyList())
            }
            val ratio = if (values.isEmpty()) 0f else values.average().toFloat()
            val implicitPrayerItems = if (loadedTasks.any { it.prayerName != null }) 0 else (dayPrayer?.let { 6 } ?: 0)
            when {
                closedDayLoad.isFailure -> Triple(date, -1, 0f)
                closedDay != null -> Triple(date, closedDay.totalItemCount, closedDay.overallScore.toFloat())
                else -> Triple(date, if (dayTasks.isSuccess) loadedTasks.size + implicitPrayerItems else -1, ratio)
            }
        }
    }
    val dhikrById = remember(adhkarOptions) { adhkarOptions.associateBy { it.id } }
    val dailyPlanDisplayTasks = remember(tasks, adhkarOptions) {
        expandDailyPlanDhikrDisplayTasks(tasks, adhkarOptions)
    }
    val adhkarGroups = dailyPlanDisplayTasks.filter { it.dhikrId != null }
        .groupBy { it.detail.ifBlank { "أذكار أخرى" } }
    val adhkarGroupPositionByTaskId = remember(dailyPlanDisplayTasks) {
        val grouped = dailyPlanDisplayTasks.filter { it.dhikrId != null }.groupBy { it.detail }
        buildMap {
            grouped.values.forEach { group ->
                group.forEachIndexed { index, item -> put(item.id, index to group.lastIndex) }
            }
        }
    }

    Column(
        Modifier.fillMaxSize()
            .then(if (isEmeraldSanctuaryBackground(palette.background)) Modifier.emeraldSanctuaryBackground(palette.background, palette.accent) else Modifier.background(palette.background))
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp)
    ) {
        DailyPlanLaunchPanel(
            dateLabel = dateLabel,
            percent = percent,
            completedItems = completedCount,
            totalItems = completedCount + progressSummary.partial + progressSummary.notStarted,
            palette = palette,
            onSetup = { showAdd = true },
            onView = { notice = "مهام $dateLabel معروضة أسفل لوحة الخطة." },
            onProgress = { showProgressOverview = true },
            onCalendar = {
                calendarMonth = YearMonth.from(selectedDate)
                showMonthCalendar = true
            }
        )
        if (showMonthCalendar) {
            DailyPlanMonthCalendarDialog(
                context = context,
                month = calendarMonth,
                selectedDate = selectedDate,
                operationalToday = today,
                adhkarOptions = adhkarOptions,
                counterProgress = counterProgress,
                counterTargets = counterTargets,
                quranWirdConfig = quranWirdConfig,
                sessionDhikrProgress = sessionDhikrProgress,
                sessionDhikrProgressDate = sessionDhikrProgressDate,
                hijriOffsetDays = hijriOffsetDays,
                onMonthChange = { calendarMonth = it },
                onDateSelected = {
                    selectedDate = it
                    showMonthCalendar = false
                },
                onDismiss = { showMonthCalendar = false }
            )
        }
        if (showProgressOverview) {
            AlertDialog(
                onDismissRequest = { showProgressOverview = false },
                title = { Text("إنجاز $dateLabel", color = palette.text, fontWeight = FontWeight.Bold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("$percent% إنجاز الخطة", color = palette.accent, fontWeight = FontWeight.Bold)
                        LinearProgressIndicator(
                            progress = { (percent / 100f).coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth(),
                            color = palette.accent
                        )
                        Text("مكتمل: $completedCount • جزئي: ${progressSummary.partial} • لم يبدأ: ${progressSummary.notStarted}",
                            color = palette.text)
                        Text(adhkarAchievementLabel, color = palette.text)
                        Text("عدد المهام في الخطة: ${tasks.size}", color = palette.muted)
                        selectedClosure?.let {
                            Text("هذا اليوم مغلق؛ تُعرض لقطة الإنجاز المحفوظة دون تعديل.", color = palette.muted)
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showProgressOverview = false }) { Text("إغلاق") }
                },
                containerColor = palette.surface
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "رجوع", tint = palette.text) }
            Column(Modifier.weight(1f)) {
                Text("مهام اليوم", color = palette.text, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                Text(
                    selectedEidKindLabel ?: "تنظيم ومتابعة ورد التاريخ المحدد",
                    color = if (selectedEidKindLabel != null) palette.accent else palette.muted,
                    fontSize = 11.sp
                )
            }
            FilledTonalButton(
                onClick = { showIslamicCalendar = true },
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                modifier = Modifier.heightIn(min = 38.dp)
            ) {
                Icon(Icons.Default.DateRange, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(5.dp))
                Text("التقويم الهجري", fontSize = 10.sp, maxLines = 1)
            }
            TextButton(onClick = {
                DatePickerDialog(
                    context,
                    { _, year, month, day ->
                        pendingEidDate = LocalDate.of(year, month + 1, day)
                        showEidKindDialog = true
                    },
                    selectedDate.year,
                    selectedDate.monthValue - 1,
                    selectedDate.dayOfMonth
                ).show()
            }) { Text("تحديد العيد", fontSize = 11.sp) }
        }
        if (showIslamicCalendar) {
            IslamicCalendarDialog(
                palette = palette,
                initialDate = selectedDate,
                initialOffsetDays = hijriOffsetDays,
                onOffsetChanged = { value ->
                    runCatching { calendarPreferencesStore.saveOffsetDays(value) }
                        .onSuccess { hijriOffsetLoad = Result.success(value) }
                        .onFailure { failure -> hijriOffsetLoad = Result.failure(failure) }
                },
                onDismiss = { showIslamicCalendar = false },
                onUseDate = { date ->
                    selectedDate = date
                    showIslamicCalendar = false
                }
            )
        }
        if (hijriOffsetLoad.isFailure) {
            Text(
                "تعذر قراءة إعداد تصحيح التقويم الهجري؛ لن نستخدم تصنيفاً تلقائياً للأعياد حتى إصلاح الإعداد.",
                color = MaterialTheme.colorScheme.error,
                fontSize = 10.sp
            )
        }
        if (showEidKindDialog && pendingEidDate != null) {
            val targetDate = requireNotNull(pendingEidDate)
            val existingKind = eidDates[targetDate]
            val targetLabel = targetDate.format(DateTimeFormatter.ofPattern("d MMMM yyyy", Locale("ar", "EG")))
            AlertDialog(
                onDismissRequest = { showEidKindDialog = false },
                title = { Text("تصنيف يوم العيد") },
                text = { Text("اختر نوع المناسبة لتاريخ $targetLabel. سيُحفظ التصنيف مع محاسبة اليوم عند إغلاقه.") },
                confirmButton = {
                    Column(horizontalAlignment = Alignment.End) {
                        TextButton(onClick = {
                            saveEidDate(targetDate, PlanDayKind.EID_FITR)
                            showEidKindDialog = false
                        }) { Text("عيد الفطر") }
                        TextButton(onClick = {
                            saveEidDate(targetDate, PlanDayKind.EID_ADHA)
                            showEidKindDialog = false
                        }) { Text("عيد الأضحى") }
                        if (existingKind != null) {
                            TextButton(onClick = {
                                saveEidDate(targetDate, null)
                                showEidKindDialog = false
                            }) { Text("إزالة تصنيف العيد") }
                        }
                        TextButton(onClick = { showEidKindDialog = false }) { Text("إلغاء") }
                    }
                }
            )
        }
        selectedPlanError?.let { error ->
            Text(
                error,
                color = palette.accent,
                fontSize = 11.sp,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp)
            )
            OutlinedButton(
                onClick = {
                    corruptPlanExportLauncher.launch("azkar-daily-plan-$selectedDate-backup.json")
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.ContentCopy, contentDescription = null)
                Text("تصدير نسخة من البيانات الأصلية")
            }
            if (backupRaw != null) {
                Button(
                    onClick = { showRecoveryConfirmation = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.DeleteOutline, contentDescription = null)
                    Text("تهيئة الخطة بعد حفظ النسخة")
                }
            }
        }
        if (showRecoveryConfirmation) {
            AlertDialog(
                onDismissRequest = { showRecoveryConfirmation = false },
                title = { Text("تأكيد تهيئة الخطة") },
                text = { Text("سيتم استبدال بيانات هذا اليوم التالفة بخطة فارغة. النسخة الاحتياطية التي حفظتها ستظل خارج التطبيق. هل تريد المتابعة؟") },
                confirmButton = {
                    TextButton(onClick = {
                        val expected = backupRaw
                        if (selectedClosureLoad.isFailure || selectedClosure != null) {
                            notice = "تعذر التأكد من حالة سجل الإغلاق؛ لم نغيّر بيانات الخطة."
                        } else if (expected == null) {
                            notice = "احفظ النسخة الاحتياطية أولاً"
                        } else {
                            runCatching { store.resetCorruptPlanAfterBackup(selectedDate, expected) }
                                .onSuccess {
                                    tasks = emptyList()
                                    backupRaw = null
                                    planReloadToken += 1
                                    notice = "تمت تهيئة الخطة بعد حفظ النسخة الاحتياطية"
                                }
                                .onFailure { notice = it.message ?: "تعذرت تهيئة الخطة" }
                        }
                        showRecoveryConfirmation = false
                    }) { Text("تأكيد التهيئة") }
                },
                dismissButton = {
                    TextButton(onClick = { showRecoveryConfirmation = false }) { Text("إلغاء") }
                }
            )
        }
        quranProgressError?.let { error ->
            Text(
                error,
                color = palette.accent,
                fontSize = 11.sp,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }

        if (context.getSharedPreferences("azkar_preferences", Context.MODE_PRIVATE).getBoolean("daily_plan_reminders_enabled", true) &&
            Build.VERSION.SDK_INT >= 33 &&
            context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            OutlinedButton(
                onClick = { notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("تفعيل تنبيهات مواعيد الخطة")
            }
        }

        PrayerDailyPlanSummaryCard(
            date = selectedDate,
            today = today,
            day = prayerDay,
            loadError = prayerDayLoad.exceptionOrNull()?.message,
            schedule = prayerSchedule,
            palette = palette,
            onOpenAccountability = {
                if (selectedClosure == null && selectedClosureLoad.isSuccess) onOpenPrayerAccountability(null)
                else notice = "سجل هذا اليوم محفوظ؛ لا يمكن تعديل محاسبة الصلاة بعد إغلاقه."
            }
        )

        Spacer(Modifier.height(8.dp))
        Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), color = palette.surface) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        if (selectedClosure != null) "اليوم محفوظ في سجل المحاسبة" else "إغلاق اليوم وحفظ المحاسبة",
                        color = palette.text, fontWeight = FontWeight.SemiBold, fontSize = 12.sp
                    )
                    Text(
                        when {
                            selectedClosure != null -> "السجل ثابت ولا يتغير بتعديل القوالب أو العدادات لاحقاً."
                            selectedClosureLoad.isFailure -> "تعذر قراءة سجل الإغلاق؛ لن نكتب فوق بيانات غير مقروءة."
                            selectedDate > today -> "يمكن إغلاق اليوم بعد انتهائه."
                            else -> "احفظ نسخة ثابتة من الخطة ونتائج الصلاة والأذكار والقرآن."
                        },
                        color = palette.muted, fontSize = 9.sp, lineHeight = 13.sp
                    )
                }
                if (selectedClosure != null) {
                    AssistChip(onClick = {}, label = { Text("مغلق") }, enabled = false)
                } else {
                    Button(
                        enabled = selectedDate <= today && selectedClosureLoad.isSuccess &&
                            selectedPlanLoad.isSuccess && quranProgressError == null && dailyDhikrProgressError == null &&
                            prayerDayLoad.isSuccess && eidDatesLoad.isSuccess && hijriOffsetLoad.isSuccess,
                        onClick = {
                            runCatching {
                                DailyPlanClosureCoordinator.closeDay(
                                    store = closureStore,
                                    date = selectedDate,
                                    today = today,
                                    tasks = tasks,
                                    rawPlanJson = store.rawPlan(selectedDate),
                                    counterProgress = counterProgress,
                                    counterTargets = counterTargets,
                                    dailyDhikrProgress = dailyDhikrProgress,
                                    dailyDhikrProgressStore = dailyDhikrProgressStore,
                                    quranProgress = quranProgress,
                                    prayerDay = prayerDay,
                                    eidDates = eidDates
                                )
                            }.onSuccess {
                                closureReloadToken += 1
                                notice = "تم حفظ محاسبة اليوم كسجل ثابت."
                            }.onFailure { failure ->
                                notice = failure.message ?: "تعذر إغلاق اليوم؛ لم يتم تغيير الخطة."
                            }
                        },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 7.dp)
                    ) { Text("إغلاق اليوم", fontSize = 11.sp) }
                }
            }
        }

        Spacer(Modifier.height(8.dp))
        Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), color = palette.surface) {
            Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("إنجاز الخطة", color = palette.text, fontWeight = FontWeight.Bold, fontSize = 13.sp, modifier = Modifier.weight(1f))
                    Text("$percent%", color = palette.accent, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
                LinearProgressIndicator(
                    progress = { (percent / 100f).coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth().height(7.dp).clip(CircleShape),
                    color = palette.accent,
                    trackColor = palette.accent.copy(alpha = .12f)
                )
                Text(
                    if (selectedClosure != null) {
                        "السجل الثابت: ${selectedClosure.recordedItemCount} عنصرًا مسجلًا من ${selectedClosure.totalItemCount}."
                    } else {
                        "مكتمل: $completedCount • جزئي: ${progressSummary.partial} • لم يبدأ: ${progressSummary.notStarted} • فائت: ${progressSummary.missed}"
                    },
                    color = palette.muted, fontSize = 10.sp, lineHeight = 15.sp
                )
                Text(adhkarAchievementLabel, color = palette.text, fontSize = 10.sp, lineHeight = 15.sp)
                Text(
                    "يشمل المؤشر الفروض والرواتب المسجلة مع مهام الأذكار والورد القرآني. الشفع والوتر وقيام الليل يظهران كسجل ركعات دون افتراض هدف غير محدد.",
                    color = palette.muted, fontSize = 9.sp, lineHeight = 13.sp
                )
                if (missedTasks.isNotEmpty() && selectedClosure == null) {
                    TextButton(onClick = { showMissedDetails = !showMissedDetails }) {
                        Text(if (showMissedDetails) "إخفاء تفاصيل المهام الفائتة" else "عرض تفاصيل ${missedTasks.size} مهام فائتة")
                    }
                    if (showMissedDetails) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            missedTasks.forEach { missedTask ->
                                val fraction = dailyPlanDateScopedTaskProgress(
                                    missedTask, selectedDate, today, counterProgress, counterTargets, quranProgress, prayerDay,
                                    dailyDhikrProgress, dailyDhikrProgressAvailable
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp))
                                        .background(palette.background.copy(alpha = .55f)).padding(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(missedTask.title, color = palette.text, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                        Text(
                                            listOfNotNull(missedTask.detail.takeIf { it.isNotBlank() }, missedTask.scheduledTime).joinToString(" • "),
                                            color = palette.muted, fontSize = 9.sp
                                        )
                                    }
                                    Text("${(fraction * 100).toInt()}%", color = palette.accent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(8.dp))
        Surface(
            modifier = Modifier.fillMaxWidth().border(1.dp, palette.accent.copy(alpha = .22f), RoundedCornerShape(AzkarVisualTokens.CARD_RADIUS_DP.dp)),
            shape = RoundedCornerShape(AzkarVisualTokens.CARD_RADIUS_DP.dp),
            color = palette.surface
        ) {
            Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("تقويم الإنجاز", color = palette.text, fontWeight = FontWeight.Bold, fontSize = 13.sp, modifier = Modifier.weight(1f))
                    Text("آخر 7 أيام", color = palette.muted, fontSize = 9.sp)
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    weeklyPlans.forEach { (date, count, ratio) ->
                        val isSelected = date == selectedDate
                        Surface(
                            onClick = { selectedDate = date },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSelected) palette.accent.copy(alpha = .16f) else palette.background.copy(alpha = .42f),
                            border = BorderStroke(
                                if (isSelected) 1.2.dp else 0.6.dp,
                                if (isSelected) palette.accent.copy(alpha = .75f) else palette.muted.copy(alpha = .18f)
                            )
                        ) {
                            Column(
                                Modifier.padding(vertical = 7.dp, horizontal = 1.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(date.dayOfWeek.getDisplayName(java.time.format.TextStyle.SHORT, Locale("ar", "EG")), color = palette.muted, fontSize = 8.sp)
                                Text(date.dayOfMonth.toString(), color = palette.text, fontSize = 12.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium)
                                Text(
                                    if (count < 0) "—" else "${(ratio * 100).toInt()}٪",
                                    color = if (count < 0) palette.muted else palette.accent,
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
                Text("اضغط على أي يوم لعرض خطته وإنجازه.", color = palette.muted, fontSize = 9.sp)
            }
        }

        if (adhkarGroups.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            Text("إنجاز مجموعات الأذكار", color = palette.text, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            adhkarGroups.entries.forEachIndexed { groupIndex, (groupName, groupTasks) ->
                val groupDone = selectedClosure?.let {
                    DailyPlanClosureCoordinator.closedDhikrGroupCompletedCount(it.progressSnapshotJson, groupTasks)
                } ?: groupTasks.count {
                    dailyPlanDateScopedTaskProgress(it, selectedDate, today, counterProgress, counterTargets, quranProgress, prayerDay, dailyDhikrProgress, dailyDhikrProgressAvailable) >= 1f
                }
                Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(13.dp), color = palette.surface) {
                    Column(Modifier.padding(horizontal = 8.dp, vertical = 7.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(groupName.ifBlank { "مجموعة أذكار" }, color = palette.text, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, modifier = Modifier.weight(1f))
                            Text("$groupDone / ${groupTasks.size}", color = palette.accent, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            IconButton(onClick = { groupNameDraft = groupName; editingGroupName = groupName }, modifier = Modifier.size(34.dp)) {
                                Icon(Icons.Default.Edit, contentDescription = "تعديل اسم المجموعة", tint = palette.muted, modifier = Modifier.size(17.dp))
                            }
                            IconButton(onClick = { save(moveDailyPlanGroup(tasks, groupName, -1)) }, enabled = groupIndex > 0, modifier = Modifier.size(32.dp)) {
                                Icon(Icons.Default.ArrowUpward, contentDescription = "تحريك المجموعة لأعلى", tint = palette.muted, modifier = Modifier.size(16.dp))
                            }
                            IconButton(onClick = { save(moveDailyPlanGroup(tasks, groupName, 1)) }, enabled = groupIndex < adhkarGroups.size - 1, modifier = Modifier.size(32.dp)) {
                                Icon(Icons.Default.ArrowDownward, contentDescription = "تحريك المجموعة لأسفل", tint = palette.muted, modifier = Modifier.size(16.dp))
                            }
                        }
                        LinearProgressIndicator(
                            progress = { if (groupTasks.isEmpty()) 0f else groupDone.toFloat() / groupTasks.size },
                            modifier = Modifier.fillMaxWidth().height(5.dp).clip(CircleShape),
                            color = palette.accent,
                            trackColor = palette.accent.copy(alpha = .12f)
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(8.dp))
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val compact = maxWidth < 560.dp
            if (compact) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("عناصر الخطة", color = palette.text, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(modifier = Modifier.weight(1f), onClick = { scheduleDraft = schedulePreferences; showScheduleSettings = true }) { Text("المواعيد") }
                        TextButton(modifier = Modifier.weight(1f), onClick = { operationalDayDraft = operationalDayPreferences.mode; showOperationalDaySettings = true }) { Text("حد اليوم") }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(modifier = Modifier.weight(1f), onClick = { showAddPrayerTasks = true }) { Text("مهام الصلاة") }
                        FilledTonalButton(modifier = Modifier.weight(1f), onClick = { showAdd = true }) {
                            Icon(Icons.Default.Add, contentDescription = null)
                            Text("إضافة")
                        }
                    }
                }
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("عناصر الخطة", color = palette.text, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    OutlinedButton(onClick = { scheduleDraft = schedulePreferences; showScheduleSettings = true }) { Text("مواعيد الخطة") }
                    TextButton(onClick = { operationalDayDraft = operationalDayPreferences.mode; showOperationalDaySettings = true }) { Text("حد اليوم") }
                    OutlinedButton(onClick = { showAddPrayerTasks = true }) { Text("مهام الصلاة") }
                    FilledTonalButton(onClick = { showAdd = true }) { Icon(Icons.Default.Add, contentDescription = null); Text("إضافة") }
                }
            }
        }
        if (weeklyPlans.any { it.second < 0 }) {
            Text(
                "بعض بيانات الخطط السابقة غير قابلة للقراءة؛ لم تُحتسب ضمن الإحصاء الأسبوعي.",
                color = palette.accent,
                fontSize = 10.sp
            )
        }
        operationalDayResolutionError?.let {
            Text(it, color = MaterialTheme.colorScheme.error, fontSize = 10.sp)
        }
        operationalDayPreferencesLoad.exceptionOrNull()?.let {
            Text("تعذر قراءة إعداد حد اليوم؛ لم نغيّر الإعداد المحفوظ.", color = MaterialTheme.colorScheme.error, fontSize = 10.sp)
        }
        notice?.let { Text(it, color = palette.muted, fontSize = 10.sp) }

        if (dailyPlanDisplayTasks.isEmpty()) {
            Text(
                "لا توجد عناصر في الخطة بعد. أضف أذكارًا محددة أو وردًا من القرآن.",
                color = palette.muted, fontSize = 13.sp,
                modifier = Modifier.fillMaxWidth().padding(24.dp),
                textAlign = TextAlign.Center
            )
        } else {
            Column(
                Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                dailyPlanDisplayTasks.forEach { task ->
                    val (groupPosition, groupLastIndex) = adhkarGroupPositionByTaskId[task.id] ?: (-1 to -1)
                    val linkedPlanDhikr = task.dhikrId?.let(dhikrById::get)
                    if (task.dhikrId != null && linkedPlanDhikr != null) {
                        val dhikrId = task.dhikrId
                        val frozenCounter = selectedClosure?.let {
                            DailyPlanClosureCoordinator.closedDhikrCounterValues(it.progressSnapshotJson, dhikrId)
                        }
                        val currentCount = frozenCounter?.first ?: (dailyDhikrProgress[dhikrId] ?: 0)
                        val currentTarget = (frozenCounter?.second ?: (counterTargets[dhikrId] ?: task.target)).coerceAtLeast(1)
                        fun applyPlanCounterAction(action: DailyPlanDhikrProgressStore.Action) {
                            if (selectedClosure != null || selectedClosureLoad.isFailure) {
                                notice = "هذا اليوم محفوظ أو تعذر التحقق من سجله؛ العرض متاح دون تغيير التقدم."
                            } else {
                                runCatching {
                                    dailyDhikrProgressStore.apply(
                                        date = selectedDate,
                                        dhikrId = dhikrId,
                                        eventId = UUID.randomUUID().toString(),
                                        action = action
                                    )
                                }.onSuccess {
                                    dailyDhikrProgressReloadToken++
                                }.onFailure { failure ->
                                    notice = failure.message ?: "تعذر تحديث عداد الذكر في الخطة."
                                }
                            }
                        }
                        DailyPlanDhikrCard(
                            dhikr = linkedPlanDhikr,
                            target = currentTarget,
                            count = currentCount,
                            palette = palette,
                            fontScale = adhkarFontScale,
                            fontFamilyChoice = adhkarFontFamily,
                            letterSpacing = adhkarLetterSpacing,
                            lineSpacing = adhkarLineSpacing,
                            cardCornerRadius = adhkarCardCornerRadius,
                            reduceMotion = reduceAdhkarMotion,
                            showVerificationColors = showVerificationColors,
                            verificationColorStyle = verificationColorStyle,
                            onIncrement = { applyPlanCounterAction(DailyPlanDhikrProgressStore.Action.INCREMENT) },
                            onDecrement = { applyPlanCounterAction(DailyPlanDhikrProgressStore.Action.DECREMENT) },
                            onResetCounter = { applyPlanCounterAction(DailyPlanDhikrProgressStore.Action.RESET) }
                        )
                    } else {
                    Surface(
                        onClick = {
                            if (selectedClosure != null || selectedClosureLoad.isFailure) {
                                notice = "هذا اليوم محفوظ أو تعذر التحقق من سجله؛ العرض متاح دون تغيير التقدم."
                            } else {
                                when {
                                    task.dhikrId != null || task.dhikrIds.isNotEmpty() -> {
                                        onOpenDhikrSession(resolveDailyPlanDhikrSessionIds(listOf(task), adhkarOptions.map { it.id }), selectedDate)
                                    }
                                    task.kind.name.startsWith("QURAN_") -> onOpenQuran(task, selectedDate)
                                    task.prayerName != null -> onOpenPrayerAccountability(task.prayerName)
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(13.dp),
                        color = palette.surface
                    ) {
                        Row(
                            Modifier.fillMaxWidth().padding(horizontal = 9.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val isQuranTask = task.kind.name.startsWith("QURAN_")
                            val isPrayerTask = task.prayerName != null && task.prayerSubtask != null
                            val prayerRecordManaged = isPrayerTask
                            val readingProgress = quranProgress[task.id]
                            val taskProgressForCheckbox = selectedClosure?.let {
                                DailyPlanClosureCoordinator.closedTaskProgress(it.progressSnapshotJson, task.id) ?: 0f
                            } ?: dailyPlanDateScopedTaskProgress(
                                task, selectedDate, today, counterProgress, counterTargets, quranProgress, prayerDay,
                                dailyDhikrProgress, dailyDhikrProgressAvailable
                            )
                            Checkbox(
                                checked = when {
                                    isQuranTask -> taskProgressForCheckbox >= 1f
                                    prayerRecordManaged -> taskProgressForCheckbox >= 1f
                                    selectedClosure != null -> taskProgressForCheckbox >= 1f
                                    task.dhikrId != null -> taskProgressForCheckbox >= 1f
                                    else -> task.completed
                                },
                                enabled = !isQuranTask && !prayerRecordManaged && task.dhikrIds.isEmpty() &&
                                    !task.id.contains("::plan_dhikr::") && selectedClosure == null && selectedClosureLoad.isSuccess,
                                onCheckedChange = { checked ->
                                    save(tasks.map { if (it.id == task.id) it.copy(completed = checked) else it })
                                }
                            )
                            val linkedDhikr = task.dhikrId?.let { dhikrId -> adhkarOptions.firstOrNull { it.id == dhikrId } }
                            Column(Modifier.weight(1f)) {
                                Text(
                                    linkedDhikr?.text ?: task.title,
                                    color = palette.text, fontWeight = FontWeight.SemiBold, fontSize = 12.sp,
                                    lineHeight = 18.sp, maxLines = 3
                                )
                                Text(
                                    if (task.dhikrIds.isNotEmpty()) task.detail else
                                        task.kind.label + if (task.detail.isBlank()) "" else " • " + task.detail,
                                    color = palette.muted, fontSize = 9.sp
                                )
                                if (task.dhikrIds.isNotEmpty()) {
                                    Text(
                                        "${task.dhikrIds.size} ذكر • إنجاز المجموعة ${(taskProgressForCheckbox * 100).toInt()}%",
                                        color = palette.accent, fontSize = 9.sp, fontWeight = FontWeight.SemiBold
                                    )
                                }
                                if (task.priority) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Star, contentDescription = "ذكر مهم", tint = palette.accent, modifier = Modifier.size(12.dp))
                                        Text("أولوية", color = palette.accent, fontSize = 9.sp, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                                task.benefit?.takeIf { it.isNotBlank() }?.let { benefit ->
                                    Text("الفائدة المذكورة: $benefit", color = palette.muted, fontSize = 9.sp, maxLines = 2, lineHeight = 13.sp)
                                }
                                task.scheduledTime?.let { scheduled ->
                                    val displayTime = runCatching {
                                        LocalTime.parse(scheduled).format(clockFormatter(timeFormatPreference, context))
                                    }.getOrDefault(scheduled)
                                    Text(
                                        "الموعد $displayTime • تنبيه قبلها بـ ${task.reminderMinutes} دقيقة",
                                        color = palette.accent, fontSize = 9.sp, fontWeight = FontWeight.Medium
                                    )
                                }
                                val taskProgress = selectedClosure?.let {
                                    DailyPlanClosureCoordinator.closedTaskProgress(it.progressSnapshotJson, task.id) ?: 0f
                                } ?: dailyPlanDateScopedTaskProgress(task, selectedDate, today, counterProgress, counterTargets, quranProgress, prayerDay, dailyDhikrProgress, dailyDhikrProgressAvailable)
                                if (isPrayerTask) {
                                    Text(
                                        "مرتبطة بسجل الصلاة • ${(taskProgress * 100).toInt()}٪",
                                        color = palette.accent, fontSize = 10.sp, fontWeight = FontWeight.SemiBold
                                    )
                                    LinearProgressIndicator(
                                        progress = { taskProgress },
                                        modifier = Modifier.fillMaxWidth().height(4.dp).clip(CircleShape),
                                        color = palette.accent,
                                        trackColor = palette.accent.copy(alpha = .12f)
                                    )
                                } else if (isQuranTask) {
                                    val visited = selectedClosure?.let {
                                        DailyPlanClosureCoordinator.closedQuranVisitedPageCount(it.progressSnapshotJson, task.id) ?: 0
                                    } ?: (readingProgress?.visitedInRange?.size ?: 0)
                                    val total = if (selectedClosure != null) task.target
                                        else readingProgress?.let { it.lastPage - it.firstPage + 1 } ?: "—"
                                    Text("الصفحات التي فُتحت: $visited / $total", color = palette.accent, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                                    LinearProgressIndicator(
                                        progress = { taskProgress },
                                        modifier = Modifier.fillMaxWidth().height(4.dp).clip(CircleShape),
                                        color = palette.accent,
                                        trackColor = palette.accent.copy(alpha = .12f)
                                    )
                                } else if (task.dhikrId != null) {
                                    val frozenCounter = selectedClosure?.let {
                                        DailyPlanClosureCoordinator.closedDhikrCounterValues(it.progressSnapshotJson, task.dhikrId)
                                            ?: (0 to task.target)
                                    }
                                    val current = frozenCounter?.first ?: (dailyDhikrProgress[task.dhikrId] ?: 0).coerceAtLeast(0)
                                    val target = frozenCounter?.second ?: (counterTargets[task.dhikrId] ?: task.target)
                                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                        Text("الإنجاز $current / $target", color = palette.accent, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                                        Text("${(taskProgress * 100).toInt()}٪", color = palette.muted, fontSize = 9.sp)
                                    }
                                    LinearProgressIndicator(
                                        progress = { taskProgress },
                                        modifier = Modifier.fillMaxWidth().height(4.dp).clip(CircleShape),
                                        color = palette.accent,
                                        trackColor = palette.accent.copy(alpha = .12f)
                                    )
                                }
                                if (task.prayerName != null) {
                                    TextButton(onClick = { onOpenPrayerAccountability(task.prayerName) }, enabled = selectedClosure == null && selectedClosureLoad.isSuccess, contentPadding = PaddingValues(0.dp), modifier = Modifier.heightIn(min = 30.dp)) {
                                        Icon(Icons.Default.Launch, contentDescription = null, modifier = Modifier.size(13.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("فتح متابعة الصلاة", fontSize = 10.sp)
                                    }
                                } else if (task.kind.name.startsWith("QURAN_")) {
                                    TextButton(onClick = { onOpenQuran(task, selectedDate) }, enabled = selectedClosure == null && selectedClosureLoad.isSuccess, contentPadding = PaddingValues(0.dp), modifier = Modifier.heightIn(min = 30.dp)) {
                                        Icon(Icons.Default.Launch, contentDescription = null, modifier = Modifier.size(13.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("فتح المصحف", fontSize = 10.sp)
                                    }
                                } else if (task.dhikrId != null) {
                                    TextButton(onClick = { onOpenDhikrSession(resolveDailyPlanDhikrSessionIds(tasks, adhkarOptions.map { it.id }), selectedDate) }, enabled = selectedClosure == null && selectedClosureLoad.isSuccess, contentPadding = PaddingValues(0.dp), modifier = Modifier.heightIn(min = 30.dp)) {
                                        Icon(Icons.Default.Launch, contentDescription = null, modifier = Modifier.size(13.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("فتح جلسة الأذكار", fontSize = 10.sp)
                                    }
                                }
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                if (task.dhikrId != null) {
                                    Box {
                                        IconButton(onClick = { taskOrderMenuId = task.id }, modifier = Modifier.size(32.dp)) {
                                            Icon(Icons.Default.SwapVert, contentDescription = "خيارات ترتيب الذكر", tint = palette.muted, modifier = Modifier.size(17.dp))
                                        }
                                        DropdownMenu(expanded = taskOrderMenuId == task.id, onDismissRequest = { taskOrderMenuId = null }) {
                                            DropdownMenuItem(
                                                text = { Text("تحريك لأعلى") },
                                                enabled = groupPosition > 0,
                                                onClick = { taskOrderMenuId = null; save(moveDailyPlanTaskWithinGroup(tasks, task.id, -1)) }
                                            )
                                            DropdownMenuItem(
                                                text = { Text("تحريك لأسفل") },
                                                enabled = groupPosition in 0 until groupLastIndex,
                                                onClick = { taskOrderMenuId = null; save(moveDailyPlanTaskWithinGroup(tasks, task.id, 1)) }
                                            )
                                        }
                                    }
                                }
                                IconButton(onClick = {
                                    editingTask = task
                                    taskTitleDraft = task.title
                                    taskTimeDraft = task.scheduledTime.orEmpty()
                                    taskReminderDraft = task.reminderMinutes.toString()
                                    taskPriorityDraft = task.priority
                                }, modifier = Modifier.size(34.dp)) {
                                    Icon(Icons.Default.Edit, contentDescription = "تعديل المهمة", tint = palette.muted, modifier = Modifier.size(17.dp))
                                }
                                IconButton(onClick = { save(tasks.filterNot { it.id == task.id }) }, modifier = Modifier.size(34.dp)) {
                                    Icon(Icons.Default.DeleteOutline, contentDescription = "حذف العنصر", tint = palette.muted, modifier = Modifier.size(17.dp))
                                }
                            }
                        }
                    }
                    }
                }
            }
        }

        editingTask?.let { originalTask ->
            AlertDialog(
                onDismissRequest = { editingTask = null },
                title = { Text("تعديل المهمة", color = palette.text, fontWeight = FontWeight.Bold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                        OutlinedTextField(value = taskTitleDraft, onValueChange = { taskTitleDraft = it.take(100) }, singleLine = true, modifier = Modifier.fillMaxWidth(), label = { Text("اسم المهمة في الخطة") })
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = taskTimeDraft.ifBlank { "بدون موعد" },
                                onValueChange = {},
                                readOnly = true,
                                singleLine = true,
                                modifier = Modifier.weight(1f),
                                label = { Text("موعد المهمة") }
                            )
                            OutlinedButton(
                                onClick = {
                                    val initial = runCatching { LocalTime.parse(taskTimeDraft) }.getOrDefault(LocalTime.of(7, 30))
                                    android.app.TimePickerDialog(
                                        context,
                                        { _, hour, minute -> taskTimeDraft = "%02d:%02d".format(java.util.Locale.US, hour, minute) },
                                        initial.hour,
                                        initial.minute,
                                        true
                                    ).show()
                                },
                                modifier = Modifier.heightIn(min = 52.dp)
                            ) { Text("اختيار الساعة") }
                        }
                        OutlinedTextField(value = taskReminderDraft, onValueChange = { taskReminderDraft = it.filter(Char::isDigit).take(2) }, singleLine = true, modifier = Modifier.fillMaxWidth(), label = { Text("التنبيه قبل الموعد بالدقائق (0–60)") })
                        if (originalTask.dhikrId != null) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text("ذكر ذو أولوية", color = palette.text, fontSize = 12.sp)
                                    Text("يمكن اختيار ذكرين مهمين كحد أقصى لكل خطة.", color = palette.muted, fontSize = 10.sp)
                                }
                                Switch(checked = taskPriorityDraft, onCheckedChange = { taskPriorityDraft = it })
                            }
                        }
                        Text("التعديل يخص المهمة في هذه الخطة فقط، ولا يغيّر نص الذكر أو عداده الأصلي.", color = palette.muted, fontSize = 10.sp)
                    }
                },
                confirmButton = {
                    TextButton(enabled = taskTitleDraft.trim().isNotBlank() && (taskTimeDraft.isBlank() || taskTimeDraft.matches(Regex("(?:[01]\\d|2[0-3]):[0-5]\\d"))) && (taskReminderDraft.toIntOrNull() ?: -1) in 0..60, onClick = {
                        val (withPriority, priorityAccepted) = setDailyPlanTaskPriority(tasks, originalTask.id, taskPriorityDraft)
                        if (!priorityAccepted) {
                            notice = "يمكن اختيار ذكرين مهمين فقط في الخطة الواحدة."
                        } else {
                            val updated = updateDailyPlanTaskDetails(withPriority, originalTask.id, taskTitleDraft, taskTimeDraft.takeIf { it.isNotBlank() }, taskReminderDraft.toInt())
                            save(updated)
                            editingTask = null
                        }
                    }) { Text("حفظ") }
                },
                dismissButton = { TextButton(onClick = { editingTask = null }) { Text("إلغاء") } },
                containerColor = palette.surface
            )
        }

        editingGroupName?.let { currentName ->
            AlertDialog(
                onDismissRequest = { editingGroupName = null },
                title = { Text("تعديل اسم المجموعة", color = palette.text, fontWeight = FontWeight.Bold) },
                text = {
                    OutlinedTextField(
                        value = groupNameDraft,
                        onValueChange = { groupNameDraft = it.take(60) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("اسم المجموعة") }
                    )
                },
                confirmButton = {
                    TextButton(
                        enabled = groupNameDraft.trim().isNotBlank(),
                        onClick = {
                            val normalizedName = groupNameDraft.trim()
                            if (normalizedName != currentName) {
                                val renamed = renameDailyPlanGroup(tasks, currentName, normalizedName)
                                if (renamed == tasks) notice = "يوجد مجموعة أخرى بهذا الاسم؛ اختر اسمًا مختلفًا"
                                else save(renamed)
                            }
                            editingGroupName = null
                        }
                    ) { Text("حفظ") }
                },
                dismissButton = { TextButton(onClick = { editingGroupName = null }) { Text("إلغاء") } },
                containerColor = palette.surface
            )
        }

        if (showScheduleSettings) {
            AlertDialog(
                onDismissRequest = { showScheduleSettings = false },
                title = { Text("مواعيد الروتين اليومي", color = palette.text, fontWeight = FontWeight.Bold) },
                text = {
                    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("تُنشأ مجموعات الصباح والمساء والنوم تلقائيًا لكل يوم جديد. غيّر المواعيد دون إعادة ضبط الإنجاز.", color = palette.muted, fontSize = 11.sp)
                        DailyPlanScheduleTimePickerRow(
                            label = "موعد الصباح",
                            value = scheduleDraft.morningTime,
                            palette = palette,
                            onValueChange = { scheduleDraft = scheduleDraft.copy(morningTime = it) }
                        )
                        DailyPlanScheduleTimePickerRow(
                            label = "موعد المساء",
                            value = scheduleDraft.eveningTime,
                            palette = palette,
                            onValueChange = { scheduleDraft = scheduleDraft.copy(eveningTime = it) }
                        )
                        DailyPlanScheduleTimePickerRow(
                            label = "أذكار النوم",
                            value = scheduleDraft.sleepTime,
                            palette = palette,
                            onValueChange = { scheduleDraft = scheduleDraft.copy(sleepTime = it) }
                        )
                        OutlinedTextField(value = scheduleDraft.reminderLeadMinutes.toString(), onValueChange = { value -> scheduleDraft = scheduleDraft.copy(reminderLeadMinutes = value.filter(Char::isDigit).take(2).toIntOrNull()?.coerceIn(0, 60) ?: 0) }, label = { Text("التنبيه قبل الصباح والمساء بالدقائق (0–60)") }, singleLine = true)
                    }
                },
                confirmButton = {
                    TextButton(
                        enabled = listOf(scheduleDraft.morningTime, scheduleDraft.eveningTime, scheduleDraft.sleepTime).all { it.matches(Regex("(?:[01]\\d|2[0-3]):[0-5]\\d")) },
                        onClick = {
                            runCatching { schedulePreferencesStore.save(scheduleDraft) }
                                .onSuccess {
                                    schedulePreferences = scheduleDraft
                                    schedulePreferencesLoad = Result.success(scheduleDraft)
                                    showScheduleSettings = false
                                    notice = "تم حفظ المواعيد؛ ستُحدّث مواعيد القوالب دون المساس بالتقدم."
                                    DailyPlanAlarmScheduler.scheduleUpcoming(context)
                                }
                                .onFailure { notice = it.message ?: "تعذر حفظ مواعيد الخطة" }
                        }
                    ) { Text("حفظ المواعيد") }
                },
                dismissButton = { TextButton(onClick = { showScheduleSettings = false }) { Text("إلغاء") } },
                containerColor = palette.surface
            )
        }

        if (showOperationalDaySettings) {
            val hasPrayerSchedule = runCatching { prayerDashboardRepository.load() != null }.getOrDefault(false)
            AlertDialog(
                onDismissRequest = { showOperationalDaySettings = false },
                title = { Text("حد اليوم التشغيلي", color = palette.text, fontWeight = FontWeight.Bold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            "هذا الاختيار يحدد التاريخ الذي تُسند إليه مهام الخطة والإنجاز. حدود الفجر والمغرب تعتمد على جدول الصلاة المحفوظ.",
                            color = palette.muted, fontSize = 11.sp
                        )
                        listOf(
                            OperationalDayMode.MIDNIGHT_TO_MIDNIGHT to "منتصف الليل ← منتصف الليل",
                            OperationalDayMode.FAJR_TO_FAJR to "الفجر ← الفجر التالي",
                            OperationalDayMode.MAGHRIB_TO_MAGHRIB to "المغرب ← المغرب التالي"
                        ).forEach { (mode, label) ->
                            Row(
                                modifier = Modifier.fillMaxWidth().clickable {
                                    if (mode == OperationalDayMode.MIDNIGHT_TO_MIDNIGHT || hasPrayerSchedule) operationalDayDraft = mode
                                },
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = operationalDayDraft == mode,
                                    onClick = { operationalDayDraft = mode },
                                    enabled = mode == OperationalDayMode.MIDNIGHT_TO_MIDNIGHT || hasPrayerSchedule
                                )
                                Text(label, color = palette.text, fontSize = 12.sp)
                            }
                        }
                        if (!hasPrayerSchedule) {
                            Text("لتمكين الفجر أو المغرب، احفظ مواقيت الصلاة أولاً من لوحة الصلاة.", color = palette.accent, fontSize = 10.sp)
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        runCatching {
                            if (operationalDayDraft != OperationalDayMode.MIDNIGHT_TO_MIDNIGHT) {
                                requireNotNull(prayerDashboardRepository.load()) {
                                    "اضبط مواقيت الصلاة أولاً لاستخدام حد الفجر أو المغرب."
                                }
                            }
                            val updated = DailyPlanOperationalDayPreferences(operationalDayDraft)
                            operationalDayPreferencesStore.save(updated)
                            operationalDayPreferencesLoad = Result.success(updated)
                            operationalDayPreferences = updated
                            showOperationalDaySettings = false
                        }.onFailure { failure ->
                            notice = failure.message ?: "تعذر حفظ حد اليوم التشغيلي"
                        }
                    }) { Text("حفظ") }
                },
                dismissButton = {
                    TextButton(onClick = { showOperationalDaySettings = false }) { Text("إلغاء") }
                },
                containerColor = palette.surface
            )
        }

        if (showAddPrayerTasks) {
            AddPrayerDailyPlanTasksDialog(
                palette = palette,
                planDate = selectedDate,
                initialSchedule = prayerSchedule,
                onDismiss = { showAddPrayerTasks = false },
                onAdd = { incoming ->
                    val merged = mergeDailyPlanTasksByDhikrId(tasks, incoming, adhkarOptions.associate { it.id to it.canonicalDhikrId })
                    if (merged.size == tasks.size) notice = "المهام المحددة موجودة بالفعل في الخطة؛ لم يُضف تكرار."
                    else save(merged)
                    showAddPrayerTasks = false
                }
            )
        }

        if (showAdd) {
            AddDailyPlanTaskDialog(
                palette = palette,
                adhkarOptions = adhkarOptions,
                planDate = selectedDate,
                onDismiss = { showAdd = false },
                onAdd = { newTasks ->
                    save(mergeDailyPlanTasksByDhikrId(tasks, newTasks, adhkarOptions.associate { it.id to it.canonicalDhikrId }))
                    showAdd = false
                }
            )
        }
    }
}

@Composable
private fun AddDailyPlanTaskDialog(
    palette: Palette,
    adhkarOptions: List<Dhikr>,
    planDate: LocalDate,
    onDismiss: () -> Unit,
    onAdd: (List<DailyPlanTask>) -> Unit
) {
    val context = LocalContext.current
    var planType by remember { mutableStateOf("adhkar") }
    var expandedCategoryIds by remember(adhkarOptions) {
        mutableStateOf(setOf(adhkarOptions.firstOrNull { it.categoryId == "morning" }?.categoryId ?: adhkarOptions.firstOrNull()?.categoryId.orEmpty()))
    }
    var expandedSubgroupIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var quranMenuExpanded by remember { mutableStateOf(false) }
    var quranKind by remember { mutableStateOf(DailyTaskKind.QURAN_SURAH) }
    var quranTitle by remember { mutableStateOf("") }
    var quranDetail by remember { mutableStateOf("") }
    var quranTarget by remember { mutableStateOf("1") }
    var taskTime by remember { mutableStateOf("06:00") }
    var reminderText by remember { mutableStateOf("10") }
    // Selection identity is the stable content ID, never a visible list position.
    var selectedDhikrIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    val categories = remember(adhkarOptions) {
        adhkarOptions.filter { it.categoryId.isNotBlank() }
            .groupBy { it.categoryId }
            .map { (id, items) -> Triple(id, items.first().categoryLabel, items) }
            .sortedBy { it.first }
    }
    val allDhikrIds = remember(adhkarOptions) { adhkarOptions.map { it.id }.toSet() }
    fun toggleSelection(ids: Set<String>, checked: Boolean) {
        selectedDhikrIds = if (checked) selectedDhikrIds + ids else selectedDhikrIds - ids
    }
    fun isGroupSelected(ids: Set<String>): Boolean = ids.isNotEmpty() && ids.all { it in selectedDhikrIds }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("إضافة إلى خطة " + planDate.format(DateTimeFormatter.ofPattern("d MMMM", Locale("ar", "EG"))), color = palette.text, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                Modifier.fillMaxWidth().heightIn(max = 520.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    FilterChip(selected = planType == "adhkar", onClick = {
                        planType = "adhkar"
                        taskTime = "06:00"
                    }, label = { Text("مجموعة الأذكار") })
                    FilterChip(selected = planType == "quran", onClick = { planType = "quran"; taskTime = "20:00" }, label = { Text("مجموعة القرآن") })
                }

                if (planType == "adhkar") {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("اختر المجموعات والأذكار", color = palette.text, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text("يمكن تحديد مجموعات متعددة واستثناء أي ذكر منفرد", color = palette.muted, fontSize = 9.sp)
                        }
                        Text("${selectedDhikrIds.size} محدد", color = palette.accent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        TextButton(onClick = { selectedDhikrIds = allDhikrIds }) { Text("تحديد كل الأذكار", fontSize = 10.sp) }
                        TextButton(onClick = { selectedDhikrIds = emptySet() }) { Text("إلغاء الكل", fontSize = 10.sp) }
                    }
                    Column(
                        Modifier.fillMaxWidth().heightIn(max = 300.dp).clip(RoundedCornerShape(12.dp))
                            .background(palette.background.copy(alpha = .55f))
                            .verticalScroll(rememberScrollState()).padding(7.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        categories.forEach { (categoryId, categoryLabel, categoryItems) ->
                            val categoryIds = categoryItems.map { it.id }.toSet()
                            val categoryExpanded = categoryId in expandedCategoryIds
                            Surface(color = palette.surface, shape = RoundedCornerShape(10.dp)) {
                                Column(Modifier.fillMaxWidth().padding(horizontal = 7.dp, vertical = 4.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Checkbox(checked = isGroupSelected(categoryIds), onCheckedChange = { toggleSelection(categoryIds, it) })
                                        Text(categoryLabel, color = palette.text, fontWeight = FontWeight.SemiBold, fontSize = 11.sp, modifier = Modifier.weight(1f).clickable {
                                            expandedCategoryIds = if (categoryExpanded) expandedCategoryIds - categoryId else expandedCategoryIds + categoryId
                                        })
                                        TextButton(onClick = {
                                            expandedCategoryIds = if (categoryExpanded) expandedCategoryIds - categoryId else expandedCategoryIds + categoryId
                                        }) { Text(if (categoryExpanded) "طي" else "عرض", fontSize = 9.sp) }
                                    }
                                    if (categoryExpanded) {
                                        val subgroups = categoryItems.filter { !it.subgroupId.isNullOrBlank() }.groupBy { it.subgroupId!! }
                                        val noSubgroup = categoryItems.filter { it.subgroupId.isNullOrBlank() }
                                        subgroups.forEach { (subgroupId, subgroupItems) ->
                                            val subgroupIds = subgroupItems.map { it.id }.toSet()
                                            val subgroupExpanded = subgroupId in expandedSubgroupIds
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Spacer(Modifier.width(14.dp))
                                                Checkbox(checked = isGroupSelected(subgroupIds), onCheckedChange = { toggleSelection(subgroupIds, it) })
                                                Text(subgroupItems.first().subgroupLabel.orEmpty().ifBlank { "مجموعة فرعية" }, color = palette.text, fontSize = 10.sp, modifier = Modifier.weight(1f).clickable {
                                                    expandedSubgroupIds = if (subgroupExpanded) expandedSubgroupIds - subgroupId else expandedSubgroupIds + subgroupId
                                                })
                                                TextButton(onClick = {
                                                    expandedSubgroupIds = if (subgroupExpanded) expandedSubgroupIds - subgroupId else expandedSubgroupIds + subgroupId
                                                }) { Text(if (subgroupExpanded) "طي" else "عرض", fontSize = 9.sp) }
                                            }
                                            if (subgroupExpanded) {
                                                subgroupItems.forEach { item ->
                                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().clickable {
                                                        toggleSelection(setOf(item.id), item.id !in selectedDhikrIds)
                                                    }.padding(start = 34.dp, top = 1.dp, bottom = 1.dp)) {
                                                        Checkbox(checked = item.id in selectedDhikrIds, onCheckedChange = { toggleSelection(setOf(item.id), it) })
                                                        Text(item.text, color = palette.text, fontSize = 9.sp, lineHeight = 13.sp, maxLines = 2, modifier = Modifier.weight(1f))
                                                    }
                                                }
                                            }
                                        }
                                        noSubgroup.forEach { item ->
                                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().clickable {
                                                toggleSelection(setOf(item.id), item.id !in selectedDhikrIds)
                                            }.padding(start = 20.dp, top = 1.dp, bottom = 1.dp)) {
                                                Checkbox(checked = item.id in selectedDhikrIds, onCheckedChange = { toggleSelection(setOf(item.id), it) })
                                                Text(item.text, color = palette.text, fontSize = 9.sp, lineHeight = 13.sp, maxLines = 2, modifier = Modifier.weight(1f))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    Text("كل ذكر يُضاف كعنصر مستقل بمعرّفه الثابت؛ تغيير ترتيب القائمة لا يغيّر الذكر المرتبط بالمهمة.", color = palette.muted, fontSize = 10.sp, lineHeight = 15.sp)
                } else {
                    taskTime = taskTime.takeIf { it.isNotBlank() } ?: "20:00"
                    Box {
                        OutlinedButton(onClick = { quranMenuExpanded = true }, modifier = Modifier.fillMaxWidth()) {
                            Text(quranKind.label)
                        }
                        DropdownMenu(expanded = quranMenuExpanded, onDismissRequest = { quranMenuExpanded = false }) {
                            listOf(
                                DailyTaskKind.QURAN_SURAH,
                                DailyTaskKind.QURAN_JUZ,
                                DailyTaskKind.QURAN_HIZB,
                                DailyTaskKind.QURAN_PAGES
                            ).forEach { option ->
                                DropdownMenuItem(text = { Text(option.label) }, onClick = { quranKind = option; quranMenuExpanded = false })
                            }
                        }
                    }
                    OutlinedTextField(
                        value = quranTitle,
                        onValueChange = { quranTitle = it.take(100) },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text(when (quranKind) {
                            DailyTaskKind.QURAN_SURAH -> "اسم السورة"
                            DailyTaskKind.QURAN_JUZ -> "اسم أو رقم الجزء"
                            DailyTaskKind.QURAN_HIZB -> "اسم أو رقم الحزب"
                            else -> "عنوان الورد"
                        }) },
                        singleLine = true
                    )
                    if (quranKind == DailyTaskKind.QURAN_PAGES) {
                        OutlinedTextField(
                            value = quranDetail,
                            onValueChange = { quranDetail = it.take(60) },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("من صفحة إلى صفحة") },
                            singleLine = true
                        )
                    }
                    OutlinedTextField(
                        value = quranTarget,
                        onValueChange = { quranTarget = it.filter(Char::isDigit).take(4) },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("عدد الوحدات المستهدفة") },
                        singleLine = true
                    )
                    Text("سيظهر رابط «فتح المصحف» بجوار المهمة للانتقال إلى قارئ القرآن.", color = palette.muted, fontSize = 10.sp)
                }
                HorizontalDivider(color = palette.accent.copy(alpha = .15f))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = taskTime,
                        onValueChange = {},
                        readOnly = true,
                        modifier = Modifier.weight(1f),
                        label = { Text("موعد المهمة") },
                        singleLine = true
                    )
                    OutlinedButton(
                        onClick = {
                            val initial = runCatching { LocalTime.parse(taskTime) }
                                .getOrDefault(if (planType == "quran") LocalTime.of(20, 0) else LocalTime.of(6, 0))
                            android.app.TimePickerDialog(
                                context,
                                { _, hour, minute ->
                                    taskTime = "%02d:%02d".format(java.util.Locale.US, hour, minute)
                                },
                                initial.hour,
                                initial.minute,
                                true
                            ).show()
                        },
                        modifier = Modifier.heightIn(min = 52.dp)
                    ) {
                        Text("اختيار الساعة")
                    }
                }
                OutlinedTextField(
                    value = reminderText,
                    onValueChange = { reminderText = it.filter(Char::isDigit).take(2) },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("التنبيه قبل الموعد بدقائق (0 إلى 60)") },
                    singleLine = true
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (planType == "adhkar") {
                        val chosen = adhkarOptions.filter { it.id in selectedDhikrIds }
                        val tasks = chosen.map { item ->
                            val kind = when (item.categoryId) {
                                "morning" -> DailyTaskKind.MORNING
                                "evening" -> DailyTaskKind.EVENING
                                else -> DailyTaskKind.COLLECTION
                            }
                            DailyPlanTask(
                                id = UUID.randomUUID().toString(),
                                kind = kind,
                                title = item.title,
                                detail = item.categoryLabel,
                                target = item.initialTarget.coerceAtLeast(1),
                                completed = false,
                                dhikrId = item.id,
                                scheduledTime = taskTime.takeIf { it.matches(Regex("(?:[01]\\d|2[0-3]):[0-5]\\d")) },
                                reminderMinutes = reminderText.toIntOrNull()?.coerceIn(0, 60) ?: 10,
                                benefit = item.virtue,
                                source = item.source
                            )
                        }
                        if (tasks.isNotEmpty()) onAdd(tasks)
                    } else {
                        val title = quranTitle.trim()
                        val target = quranTarget.toIntOrNull()?.coerceAtLeast(1) ?: 1
                        if (title.isNotBlank()) {
                            onAdd(listOf(DailyPlanTask(UUID.randomUUID().toString(), quranKind, title, quranDetail, target, false,
                                scheduledTime = taskTime.takeIf { it.matches(Regex("(?:[01]\\d|2[0-3]):[0-5]\\d")) },
                                reminderMinutes = reminderText.toIntOrNull()?.coerceIn(0, 60) ?: 10)))
                        }
                    }
                },
                enabled = if (planType == "adhkar") selectedDhikrIds.any { id -> id in allDhikrIds } else quranTitle.isNotBlank()
            ) { Text("إضافة إلى الخطة") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إلغاء") } },
        containerColor = palette.surface
    )
}

@Composable
private fun DailyPlanScheduleTimePickerRow(
    label: String,
    value: String,
    palette: Palette,
    onValueChange: (String) -> Unit
) {
    val context = LocalContext.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedTextField(
            value = value,
            onValueChange = {},
            readOnly = true,
            singleLine = true,
            modifier = Modifier.weight(1f),
            label = { Text(label) }
        )
        OutlinedButton(
            onClick = {
                val initial = runCatching { LocalTime.parse(value) }.getOrDefault(LocalTime.of(6, 0))
                android.app.TimePickerDialog(
                    context,
                    { _, hour, minute -> onValueChange("%02d:%02d".format(Locale.US, hour, minute)) },
                    initial.hour,
                    initial.minute,
                    true
                ).show()
            },
            modifier = Modifier.heightIn(min = 52.dp)
        ) { Text("اختيار الساعة", color = palette.accent) }
    }
}

@Composable
private fun AddPrayerDailyPlanTasksDialog(
    palette: Palette,
    planDate: LocalDate,
    initialSchedule: PrayerTimesDay?,
    onDismiss: () -> Unit,
    onAdd: (List<DailyPlanTask>) -> Unit
) {
    var selectedPrayers by remember { mutableStateOf(FardPrayer.entries.toSet()) }
    val availableSubtasks = listOf(
        DailyTaskKind.PRAYER_FARD,
        DailyTaskKind.PRAYER_ADHAN_RESPONSE,
        DailyTaskKind.PRAYER_WASILA_DUA,
        DailyTaskKind.PRAYER_FIRST_JAMAAH,
        DailyTaskKind.PRAYER_RAWATIB_BEFORE,
        DailyTaskKind.PRAYER_RAWATIB_AFTER,
        DailyTaskKind.PRAYER_POST_ADHKAR,
        DailyTaskKind.PRAYER_QIYAM,
        DailyTaskKind.PRAYER_SHAF_WITR
    )
    var selectedSubtasks by remember { mutableStateOf(availableSubtasks.filterNot {
        it == DailyTaskKind.PRAYER_QIYAM || it == DailyTaskKind.PRAYER_SHAF_WITR
    }.toSet()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("إضافة مهام الصلاة إلى الخطة", color = palette.text, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                Modifier.fillMaxWidth().heightIn(max = 520.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text("اختر الصلوات", color = palette.text, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = { selectedPrayers = FardPrayer.entries.toSet() }) { Text("تحديد الكل") }
                    TextButton(onClick = { selectedPrayers = emptySet() }) { Text("إلغاء التحديد") }
                }
                FardPrayer.entries.forEach { prayer ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = prayer in selectedPrayers,
                            onCheckedChange = { checked ->
                                selectedPrayers = if (checked) selectedPrayers + prayer else selectedPrayers - prayer
                            }
                        )
                        Text(prayer.arabicLabel, color = palette.text, fontSize = 12.sp)
                        Spacer(Modifier.weight(1f))
                        Text(initialSchedule?.prayerTime(prayer.prayerName)?.format(DateTimeFormatter.ofPattern("HH:mm")) ?: "—", color = palette.muted, fontSize = 10.sp)
                    }
                }
                HorizontalDivider(color = palette.accent.copy(alpha = .2f))
                Text("المهام التي تريد إضافتها لكل صلاة محددة", color = palette.text, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                availableSubtasks.forEach { kind ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = kind in selectedSubtasks,
                            onCheckedChange = { checked ->
                                selectedSubtasks = if (checked) selectedSubtasks + kind else selectedSubtasks - kind
                            }
                        )
                        Column(Modifier.weight(1f)) {
                            Text(kind.label, color = palette.text, fontSize = 11.sp)
                            if (kind == DailyTaskKind.PRAYER_QIYAM || kind == DailyTaskKind.PRAYER_SHAF_WITR) {
                                Text("مهمة ليلية مستقلة، لا تتكرر لكل فرض", color = palette.muted, fontSize = 9.sp)
                            }
                        }
                    }
                }
                Text(
                    "حالة الفرض وإجابة الأذان ودعاء الوسيلة والرواتب والجماعة وأذكار ما بعد الصلاة تُقرأ من سجل متابعة الصلاة.",
                    color = palette.muted, fontSize = 10.sp, lineHeight = 15.sp
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = selectedSubtasks.isNotEmpty() &&
                    (selectedPrayers.isNotEmpty() || selectedSubtasks.any { it == DailyTaskKind.PRAYER_QIYAM || it == DailyTaskKind.PRAYER_SHAF_WITR }),
                onClick = {
                    onAdd(createPrayerDailyPlanTasks(planDate, selectedPrayers, selectedSubtasks, initialSchedule))
                }
            ) { Text("إضافة المحدد") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إلغاء") } },
        containerColor = palette.surface
    )
}

@Composable
private fun PrayerDailyPlanSummaryCard(
    date: LocalDate,
    today: LocalDate,
    day: ai.bfb.azkar.domain.prayer.PrayerAccountabilityDay?,
    loadError: String?,
    schedule: PrayerTimesDay?,
    palette: Palette,
    onOpenAccountability: () -> Unit
) {
    val dateLabel = if (date == today) "اليوم" else date.format(DateTimeFormatter.ofPattern("d MMMM", Locale("ar", "EG")))
    fun statusLabel(outcome: PrayerOutcome): String = when (outcome) {
        PrayerOutcome.IN_JAMAAH -> "جماعة"
        PrayerOutcome.ON_TIME -> "في الوقت"
        PrayerOutcome.MISSED -> "فاتت"
        PrayerOutcome.NOT_YET -> "لم أصل بعد"
        PrayerOutcome.NOT_RECORDED -> "لم يُسجل"
    }
    @Composable
    fun statusColor(outcome: PrayerOutcome): Color = when (outcome) {
        PrayerOutcome.IN_JAMAAH -> Color(0xFF27865A)
        PrayerOutcome.ON_TIME -> palette.accent
        PrayerOutcome.MISSED -> MaterialTheme.colorScheme.error
        PrayerOutcome.NOT_YET, PrayerOutcome.NOT_RECORDED -> palette.muted
    }
    Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), color = palette.surface) {
        Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("الصلاة والسنن", color = palette.text, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text("ملخص مستقل عن إنجاز الأذكار والورد القرآني • $dateLabel", color = palette.muted, fontSize = 9.sp)
                }
                TextButton(onClick = onOpenAccountability) { Text("تسجيل ومراجعة", fontSize = 10.sp) }
            }
            if (loadError != null) {
                Text("تعذرت قراءة سجل الصلاة: $loadError", color = MaterialTheme.colorScheme.error, fontSize = 10.sp)
            } else {
                FardPrayer.entries.forEach { prayer ->
                    val outcome = day?.record(prayer)?.outcome ?: PrayerOutcome.NOT_RECORDED
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(prayer.arabicLabel, color = palette.text, fontSize = 11.sp, modifier = Modifier.weight(1f))
                        Text(
                            schedule?.prayerTime(prayer.prayerName)?.format(DateTimeFormatter.ofPattern("HH:mm")) ?: "—",
                            color = palette.muted, fontSize = 9.sp
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(statusLabel(outcome), color = statusColor(outcome), fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
                HorizontalDivider(color = palette.accent.copy(alpha = .14f))
                val rawatibDone = day?.prayers?.sumOf { it.rawatibCompleted } ?: 0
                val rawatibRequired = day?.prayers?.sumOf { it.prayer.rawatibRequired } ?: FardPrayer.entries.sumOf { it.rawatibRequired }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("السنن الرواتب", color = palette.text, fontSize = 10.sp, modifier = Modifier.weight(1f))
                    Text("$rawatibDone / $rawatibRequired ركعة", color = palette.accent, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("قيام الليل", color = palette.text, fontSize = 10.sp, modifier = Modifier.weight(1f))
                    Text("${day?.night?.qiyamRakaat ?: 0} ركعة", color = palette.muted, fontSize = 10.sp)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("الشفع والوتر", color = palette.text, fontSize = 10.sp, modifier = Modifier.weight(1f))
                    Text("${day?.night?.shafAndWitrRakaat ?: 0} ركعة", color = palette.muted, fontSize = 10.sp)
                }
                Text("حالة الفريضة تُسجل من لوحة المحاسبة؛ عدم التسجيل لا يُحسب صلاة فائتة.", color = palette.muted, fontSize = 9.sp, lineHeight = 13.sp)
            }
        }
    }
}

@Composable
private fun DailyPlanMonthCalendarDialog(
    context: Context,
    month: YearMonth,
    selectedDate: LocalDate,
    operationalToday: LocalDate,
    adhkarOptions: List<Dhikr>,
    counterProgress: Map<String, Int>,
    counterTargets: Map<String, Int>,
    quranWirdConfig: QuranWirdScheduleConfig,
    sessionDhikrProgress: Map<String, Int>,
    sessionDhikrProgressDate: LocalDate?,
    hijriOffsetDays: Int,
    onMonthChange: (YearMonth) -> Unit,
    onDateSelected: (LocalDate) -> Unit,
    onDismiss: () -> Unit
) {
    val zoneId = remember(context) {
        runCatching {
            SharedPreferencesPrayerDashboardRepository(context.applicationContext).load()?.timeZoneId
                ?.let(ZoneId::of) ?: ZoneId.systemDefault()
        }.getOrDefault(ZoneId.systemDefault())
    }
    val projectionSelection = if (selectedDate.year == month.year && selectedDate.month == month.month) {
        selectedDate
    } else month.atDay(1)
    val projection = remember(
        context, month, projectionSelection, operationalToday, adhkarOptions,
        counterProgress, counterTargets, quranWirdConfig, sessionDhikrProgress,
        sessionDhikrProgressDate, hijriOffsetDays, zoneId
    ) {
        runCatching {
            DailyPlanV1CalendarProviders.create(
                context, adhkarOptions, counterProgress, counterTargets,
                operationalToday, quranWirdConfig,
                sessionDhikrProgress, sessionDhikrProgressDate
            ).project(
                month = month,
                selectedDate = projectionSelection,
                operationalToday = operationalToday,
                zoneId = zoneId,
                hijriOffsetDays = hijriOffsetDays
            )
        }
    }
    val days = projection.getOrNull()?.days.orEmpty()
    val leadingCells = month.atDay(1).dayOfWeek.value - 1
    val cells: List<ai.bfb.azkar.domain.dailyplan.DailyPlanCalendarDay?> =
        List(leadingCells) { null } + days + List((7 - ((leadingCells + days.size) % 7)) % 7) { null }
    val monthLabel = remember(month) {
        month.atDay(1).format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale("ar", "EG")))
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("تقويم الخطة اليومية", fontWeight = FontWeight.Bold)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = { onMonthChange(month.minusMonths(1)) }) { Text("‹") }
                    Text(monthLabel, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                    TextButton(onClick = { onMonthChange(month.plusMonths(1)) }) { Text("›") }
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Row {
                    listOf("الاثنين", "الثلاثاء", "الأربعاء", "الخميس", "الجمعة", "السبت", "الأحد").forEach {
                        Text(it.take(1), modifier = Modifier.weight(1f), textAlign = TextAlign.Center,
                            fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
                if (projection.isFailure) {
                    Text(
                        "تعذر تحميل بيانات التقويم: ${projection.exceptionOrNull()?.message ?: "خطأ غير معروف"}",
                        color = MaterialTheme.colorScheme.error
                    )
                } else {
                    cells.chunked(7).forEach { week ->
                        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            week.forEach { day ->
                                if (day == null) {
                                    Spacer(Modifier.weight(1f).height(54.dp))
                                } else {
                                    val isSelected = day.date == selectedDate
                                    val background = when {
                                        isSelected -> MaterialTheme.colorScheme.primaryContainer
                                        day.source == CalendarDaySource.TODAY_LIVE -> MaterialTheme.colorScheme.secondaryContainer
                                        day.source == CalendarDaySource.HISTORICAL_CLOSED -> MaterialTheme.colorScheme.tertiaryContainer
                                        else -> MaterialTheme.colorScheme.surfaceVariant
                                    }
                                    Column(
                                        modifier = Modifier.weight(1f).height(54.dp)
                                            .clip(RoundedCornerShape(9.dp))
                                            .background(background)
                                            .clickable { onDateSelected(day.date) }
                                            .padding(vertical = 3.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Text(day.gregorianDay.toString(), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        val metric = when (day.source) {
                                            CalendarDaySource.TODAY_LIVE,
                                            CalendarDaySource.HISTORICAL_CLOSED ->
                                                "${day.recordedItemCount}/${day.plannedItemCount} • ${((day.achievementScore ?: 0.0) * 100).toInt()}%"
                                            CalendarDaySource.HISTORICAL_UNAVAILABLE,
                                            CalendarDaySource.TODAY_UNAVAILABLE,
                                            CalendarDaySource.FUTURE_UNAVAILABLE -> "—"
                                            CalendarDaySource.FUTURE_PLANNED -> "${day.plannedItemCount} مخطط"
                                        }
                                        Text(metric, fontSize = 8.sp, maxLines = 1)
                                    }
                                }
                            }
                        }
                    }
                }
                Text(
                    "مكتمل: سجل محفوظ أو إنجاز اليوم • —: لا يوجد أرشيف • مخطط: مهام مستقبلية",
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onDateSelected(operationalToday) }) { Text("اليوم") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إغلاق") }
        }
    )
}

