package ai.bfb.azkar

import android.content.Context
import ai.bfb.azkar.data.dailyplan.DailyPlanClosureStore
import ai.bfb.azkar.data.dailyplan.DailyPlanDhikrProgressStore
import ai.bfb.azkar.data.dailyplan.DailyPlanFutureCalendarPlanProvider
import ai.bfb.azkar.data.dailyplan.DailyPlanLiveCalendarFactsProvider
import ai.bfb.azkar.data.dailyplan.DailyPlanMonthCalendarDataSource
import ai.bfb.azkar.data.prayer.SharedPreferencesPrayerAccountabilityRepository
import ai.bfb.azkar.domain.dailyplan.CalendarDayFacts
import ai.bfb.azkar.domain.dailyplan.CalendarDaySource
import ai.bfb.azkar.domain.quran.QuranWirdPlanGenerator
import ai.bfb.azkar.domain.quran.QuranWirdScheduleConfig
import ai.bfb.azkar.domain.quran.QuranWirdTargetKind
import java.time.LocalDate
import java.time.ZoneId

/**
 * Concrete V1 bridge for month-calendar facts.
 *
 * This is read-only: it never seeds or saves a plan, advances the Quran cursor,
 * writes a closure, or reads mutable progress for a future date.
 */
internal object DailyPlanV1CalendarProviders {
    fun create(
        context: Context,
        adhkarOptions: List<Dhikr>,
        counterProgress: Map<String, Int>,
        counterTargets: Map<String, Int>,
        operationalToday: LocalDate,
        quranWirdConfig: QuranWirdScheduleConfig,
        sessionDhikrProgress: Map<String, Int> = emptyMap(),
        sessionDhikrProgressDate: LocalDate? = null
    ): DailyPlanMonthCalendarDataSource {
        val appContext = context.applicationContext
        val plans = DailyPlanStore(appContext)
        val dhikrLedger = DailyPlanDhikrProgressStore(appContext)
        val prayerLedger = SharedPreferencesPrayerAccountabilityRepository(appContext)
        val schedule = DailyPlanSchedulePreferencesStore(appContext)
        val closures = DailyPlanClosureStore(appContext)

        val live = DailyPlanLiveCalendarFactsProvider { date ->
            require(date == operationalToday) { "Live V1 provider accepts operational today only." }
            val tasks = loadProjectedV1Tasks(
                appContext, plans, date, adhkarOptions, counterProgress, counterTargets, schedule
            )
            val storedDailyProgress = dhikrLedger.load(date).counts
            val dailyProgress = if (sessionDhikrProgressDate == date) {
                storedDailyProgress + sessionDhikrProgress
            } else storedDailyProgress
            val quranProgress = plans.loadQuranProgress(date)
            val prayerDay = prayerLedger.loadDay(date)
            val snapshot = DailyPlanClosureCoordinator.createSnapshot(
                date = date,
                today = operationalToday,
                tasks = tasks,
                rawPlanJson = plans.rawPlan(date),
                counterProgress = counterProgress,
                counterTargets = counterTargets,
                quranProgress = quranProgress,
                prayerDay = prayerDay,
                timezoneId = ZoneId.systemDefault().id,
                dailyDhikrProgress = dailyProgress,
                dailyDhikrProgressAvailable = true
            )
            CalendarDayFacts(
                source = CalendarDaySource.TODAY_LIVE,
                plannedItemCount = snapshot.totalItemCount,
                recordedItemCount = snapshot.recordedItemCount,
                achievementScore = snapshot.overallScore
            )
        }

        val future = DailyPlanFutureCalendarPlanProvider { date ->
            require(date > operationalToday) { "Future V1 provider accepts future dates only." }
            var tasks = loadProjectedV1Tasks(
                appContext, plans, date, adhkarOptions, counterProgress, counterTargets, schedule
            )

            // The legacy Quran cursor has an explicit two-day horizon. Project only
            // tomorrow's scheduled Quran tasks; farther dates need a recurrence model.
            if (quranWirdConfig.enabled && date == operationalToday.plusDays(1)) {
                val cursorAdvancedForToday = appContext
                    .getSharedPreferences("azkar_preferences", Context.MODE_PRIVATE)
                    .getBoolean("quran_wird_cursor_advanced_$operationalToday", false)
                val dayOffset = if (cursorAdvancedForToday) 0 else 1
                val existingIds = tasks.mapTo(mutableSetOf()) { it.id }
                val hasVariableWird = tasks.any { it.id.startsWith("quran_wird_var_${date}_") }
                val quranTasks = QuranWirdPlanGenerator.generateForDate(quranWirdConfig, date, dayOffset)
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
                tasks = tasks + quranTasks
            }

            countFuturePlannedItems(tasks)
        }

        return DailyPlanMonthCalendarDataSource(closures, live, future)
    }
    internal fun countFuturePlannedItems(tasks: List<DailyPlanTask>): Int {
        val seenDhikrIds = mutableSetOf<String>()
        return tasks.sumOf { task ->
            val memberIds = task.dhikrIds.ifEmpty { listOfNotNull(task.dhikrId) }
            if (memberIds.isEmpty()) 1
            else memberIds.count { seenDhikrIds.add(it) }
        }
    }

    private fun loadProjectedV1Tasks(
        context: Context,
        store: DailyPlanStore,
        date: LocalDate,
        adhkarOptions: List<Dhikr>,
        counterProgress: Map<String, Int>,
        counterTargets: Map<String, Int>,
        scheduleStore: DailyPlanSchedulePreferencesStore
    ): List<DailyPlanTask> {
        val existing = store.load(date)
        val markerPrefs = context.getSharedPreferences("azkar_daily_plan_defaults", Context.MODE_PRIVATE)
        val initialized = markerPrefs.getBoolean("initialized_${date}", false)
        val canonicalByPlacement = adhkarOptions.associate { it.id to it.canonicalDhikrId }
        val excludedCanonicalIds = if (initialized) emptySet() else existing
            .filterNot { it.id.startsWith("default_${date}_") }
            .flatMap { it.dhikrIds + listOfNotNull(it.dhikrId) }
            .mapNotNull { canonicalByPlacement[it] }
            .toSet()
        val generated = createDefaultDailyPlanDhikrTasks(
            date, adhkarOptions, counterProgress, counterTargets, scheduleStore.load(),
            excludedCanonicalIds
        )
        val existingDefaults = existing.filter { it.id.startsWith("default_${date}_") }.associateBy { it.id }
        val mergedDefaults = generated.map { generatedTask ->
            val previous = existingDefaults[generatedTask.id]
            if (previous == null) generatedTask else generatedTask.copy(priority = previous.priority)
        }
        return if (initialized) {
            val defaultsById = mergedDefaults.associateBy { it.id }
            existing.map { task -> defaultsById[task.id] ?: task }
        } else {
            mergedDefaults + existing.filterNot { it.id.startsWith("default_${date}_") }
        }
    }

}
