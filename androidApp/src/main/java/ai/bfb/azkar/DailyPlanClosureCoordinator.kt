package ai.bfb.azkar

import ai.bfb.azkar.data.dailyplan.DailyPlanClosureSnapshot
import ai.bfb.azkar.data.dailyplan.DailyPlanClosureStore
import ai.bfb.azkar.data.dailyplan.DailyPlanMutationLock
import ai.bfb.azkar.data.dailyplan.DailyPlanDhikrProgressStore
import ai.bfb.azkar.data.dailyplan.ClosedPlanAxisScore
import ai.bfb.azkar.domain.dailyplan.AccountabilitySummary
import ai.bfb.azkar.domain.dailyplan.DailyPlan
import ai.bfb.azkar.domain.dailyplan.DailyPlanEngine
import ai.bfb.azkar.domain.dailyplan.PlanAxis
import ai.bfb.azkar.domain.dailyplan.PlanItem
import ai.bfb.azkar.domain.dailyplan.PlanWeights
import ai.bfb.azkar.domain.dailyplan.PlanDayKind
import ai.bfb.azkar.domain.prayer.PrayerAccountabilityDay
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.time.ZoneId
import kotlin.math.roundToInt

/** Bridges existing DailyPlanTask and prayer/Quran progress sources into the closure archive. */
internal object DailyPlanClosureCoordinator {
    fun createSnapshot(
        date: LocalDate,
        today: LocalDate,
        tasks: List<DailyPlanTask>,
        rawPlanJson: String?,
        counterProgress: Map<String, Int>,
        counterTargets: Map<String, Int>,
        quranProgress: Map<String, QuranTaskPageProgress>,
        prayerDay: PrayerAccountabilityDay?,
        weights: PlanWeights = PlanWeights(),
        eidDates: Map<LocalDate, PlanDayKind> = emptyMap(),
        timezoneId: String = ZoneId.systemDefault().id,
        closedAtEpochMillis: Long = System.currentTimeMillis(),
        dailyDhikrProgress: Map<String, Int> = emptyMap(),
        dailyDhikrProgressAvailable: Boolean = false
    ): DailyPlanClosureSnapshot {
        val hasDailyLedger = dailyDhikrProgressAvailable || date == today
        val seenDhikrIds = mutableSetOf<String>()
        val items = tasks.flatMap { task ->
            val memberIds = task.dhikrIds.ifEmpty { listOfNotNull(task.dhikrId) }
            if (memberIds.isNotEmpty()) {
                memberIds.distinct().filter { seenDhikrIds.add(it) }.map { dhikrId ->
                    val target = if (hasDailyLedger) {
                        (counterTargets[dhikrId] ?: if (task.dhikrId == dhikrId) task.target else 1).coerceAtLeast(1)
                    } else 1
                    val count = if (hasDailyLedger) {
                        (dailyDhikrProgress[dhikrId] ?: 0).coerceAtLeast(0)
                    } else if (
                        dhikrId in task.completedDhikrIds ||
                        (task.dhikrIds.isNotEmpty() && task.completed) ||
                        (task.dhikrId == dhikrId && task.completed)
                    ) 1 else 0
                    PlanItem(
                        id = "${task.id}::${dhikrId}",
                        axis = task.kind.toPlanAxis(),
                        title = task.title,
                        canonicalContentId = dhikrId,
                        target = target,
                        completed = count.coerceAtMost(target),
                        scheduledAt = task.scheduledTime,
                        sourceTemplateId = task.source
                    )
                }
            } else {
                val progress = dailyPlanDateScopedTaskProgress(
                    task, date, today, counterProgress, counterTargets, quranProgress, prayerDay,
                    dailyDhikrProgress, hasDailyLedger
                )
                listOf(PlanItem(
                    id = task.id,
                    axis = task.kind.toPlanAxis(),
                    title = task.title,
                    target = task.target.coerceAtLeast(1),
                    completed = (progress.coerceIn(0f, 1f) * task.target.coerceAtLeast(1)).roundToInt(),
                    scheduledAt = task.scheduledTime,
                    sourceTemplateId = task.source
                ))
            }
        }.toMutableList()

        // Match the dashboard's implicit-prayer behavior when no explicit prayer
        // subtasks were selected. Existing prayer records remain the source of truth.
        if (tasks.none { it.prayerName != null } && prayerDay != null) {
            prayerDailyPlanProgressValues(prayerDay).forEachIndexed { index, progress ->
                items += PlanItem(
                    id = "implicit_prayer_${date}_$index",
                    axis = PlanAxis.PRAYER,
                    title = "متابعة الصلاة",
                    target = 1,
                    completed = if (progress >= 1f) 1 else 0
                )
            }
        }

        val plan = DailyPlan(
            date = date,
            dayKind = DailyPlanEngine.dayKind(date, eidDates),
            items = items,
            isCustomized = tasks.isNotEmpty(),
            templateRevision = 0
        )
        val summary: AccountabilitySummary = DailyPlanEngine.summarize(plan, weights, isClosed = true)
        return DailyPlanClosureSnapshot(
            date = date,
            timezoneId = timezoneId,
            closedAtEpochMillis = closedAtEpochMillis,
            planJson = rawPlanJson ?: "[]",
            axisScores = summary.axes.map { axis ->
                ClosedPlanAxisScore(axis.axis, axis.completedUnits, axis.targetUnits, axis.score)
            },
            overallScore = summary.overallScore,
            recordedItemCount = summary.recordedItemCount,
            totalItemCount = summary.totalItemCount,
            progressSnapshotJson = createProgressSnapshotJson(
                date, today, tasks, counterProgress, counterTargets, quranProgress, prayerDay,
                dailyDhikrProgress, dailyDhikrProgressAvailable || date == today
            ),
            dayKind = DailyPlanEngine.dayKind(date, eidDates)
        )
    }

    fun closeDay(
        store: DailyPlanClosureStore,
        date: LocalDate,
        today: LocalDate,
        tasks: List<DailyPlanTask>,
        rawPlanJson: String?,
        counterProgress: Map<String, Int>,
        counterTargets: Map<String, Int>,
        quranProgress: Map<String, QuranTaskPageProgress>,
        prayerDay: PrayerAccountabilityDay?,
        weights: PlanWeights = PlanWeights(),
        eidDates: Map<LocalDate, PlanDayKind> = emptyMap(),
        dailyDhikrProgress: Map<String, Int> = emptyMap(),
        dailyDhikrProgressAvailable: Boolean = false,
        dailyDhikrProgressStore: DailyPlanDhikrProgressStore? = null
    ): DailyPlanClosureSnapshot {
        DailyPlanMutationLock.withLock {
        // Repeated close requests return the immutable archived record.
        store.load(date)?.let { return it }
        // Lock counter writes while the ledger is read and the closure is committed.
        return store.withOpenDate(date) {
            val storedLedger = dailyDhikrProgressStore?.load(date)
            val frozenDailyProgress = storedLedger?.counts ?: dailyDhikrProgress
            val hasDailyLedger = dailyDhikrProgressAvailable || date == today || storedLedger != null
            store.close(
                createSnapshot(
                    date, today, tasks, rawPlanJson, counterProgress, counterTargets,
                    quranProgress, prayerDay, weights, eidDates,
                    dailyDhikrProgress = frozenDailyProgress,
                    dailyDhikrProgressAvailable = hasDailyLedger
                )
            )
        }
    
        }
    }


    fun closedTaskProgress(progressSnapshotJson: String, taskId: String): Float? = runCatching {
        val items = JSONObject(progressSnapshotJson).getJSONArray("items")
        (0 until items.length()).firstNotNullOfOrNull { index ->
            val item = items.getJSONObject(index)
            if (item.getString("taskId") == taskId) item.getDouble("progress").toFloat().coerceIn(0f, 1f)
            else null
        }
    }.getOrNull()

    fun closedDhikrCounterMap(progressSnapshotJson: String): Map<String, Int> = runCatching {
        val counters = JSONObject(progressSnapshotJson).getJSONArray("dhikrCounters")
        buildMap {
            for (index in 0 until counters.length()) {
                val item = counters.getJSONObject(index)
                put(item.getString("contentId"), item.getInt("count").coerceAtLeast(0))
            }
        }
    }.getOrDefault(emptyMap())

    fun closedDhikrCounterValues(progressSnapshotJson: String, contentId: String): Pair<Int, Int>? = runCatching {
        val counters = JSONObject(progressSnapshotJson).getJSONArray("dhikrCounters")
        (0 until counters.length()).firstNotNullOfOrNull { index ->
            val counter = counters.getJSONObject(index)
            if (counter.getString("contentId") == contentId) {
                counter.getInt("count") to counter.getInt("target")
            } else null
        }
    }.getOrNull()

    fun closedQuranVisitedPageCount(progressSnapshotJson: String, taskId: String): Int? = runCatching {
        val tasks = JSONObject(progressSnapshotJson).getJSONArray("quranPageProgress")
        (0 until tasks.length()).firstNotNullOfOrNull { index ->
            val item = tasks.getJSONObject(index)
            if (item.getString("taskId") == taskId) item.getJSONArray("visitedPages").length()
            else null
        }
    }.getOrNull()

    fun closedDhikrGroupCompletedCount(
        progressSnapshotJson: String,
        groupTasks: List<DailyPlanTask>
    ): Int {
        val completedIds = runCatching {
            val counters = JSONObject(progressSnapshotJson).getJSONArray("dhikrCounters")
            buildSet {
                for (index in 0 until counters.length()) {
                    val counter = counters.getJSONObject(index)
                    if (counter.getInt("count") >= counter.getInt("target")) {
                        add(counter.getString("contentId"))
                    }
                }
            }
        }.getOrDefault(emptySet())
        return groupTasks.count { task ->
            when {
                task.dhikrIds.isNotEmpty() -> task.dhikrIds.all { it in completedIds } ||
                    ((closedTaskProgress(progressSnapshotJson, task.id) ?: 0f) >= 1f)
                task.dhikrId != null -> task.dhikrId in completedIds
                else -> (closedTaskProgress(progressSnapshotJson, task.id) ?: 0f) >= 1f
            }
        }
    }

    private fun createProgressSnapshotJson(
        date: LocalDate,
        today: LocalDate,
        tasks: List<DailyPlanTask>,
        counterProgress: Map<String, Int>,
        counterTargets: Map<String, Int>,
        quranProgress: Map<String, QuranTaskPageProgress>,
        prayerDay: PrayerAccountabilityDay?,
        dailyDhikrProgress: Map<String, Int>,
        dailyDhikrProgressAvailable: Boolean
    ): String {
        val itemSnapshots = JSONArray()
        val dhikrSnapshots = JSONArray()
        val seenDhikrIds = mutableSetOf<String>()
        tasks.forEach { task ->
            val hasDailyLedger = date == today || dailyDhikrProgressAvailable
            // Task-level snapshot progress is represented on a member-card count scale.
            // Axis scoring uses separate PlanItems with each member's real repetition target.
            val target = when {
                task.dhikrIds.isNotEmpty() -> task.dhikrIds.distinct().size.coerceAtLeast(1)
                hasDailyLedger -> (task.dhikrId?.let { counterTargets[it] } ?: task.target).coerceAtLeast(1)
                else -> task.target.coerceAtLeast(1)
            }
            val progress = dailyPlanDateScopedTaskProgress(
                task, date, today, counterProgress, counterTargets, quranProgress, prayerDay,
                dailyDhikrProgress, hasDailyLedger
            ).coerceIn(0f, 1f)
            val completedUnits = (progress * target).roundToInt().coerceIn(0, target)
            itemSnapshots.put(JSONObject()
                .put("taskId", task.id)
                .put("axis", task.kind.toPlanAxis().name)
                .put("targetUnits", target)
                .put("completedUnits", completedUnits)
                .put("progress", progress.toDouble())
                .put("canonicalContentId", task.dhikrId ?: JSONObject.NULL))

            val memberIds = task.dhikrIds.ifEmpty { listOfNotNull(task.dhikrId) }
            memberIds.forEach { dhikrId ->
                if (seenDhikrIds.add(dhikrId)) {
                    val memberTarget = if (hasDailyLedger) (counterTargets[dhikrId] ?: if (task.dhikrId == dhikrId) task.target else 1).coerceAtLeast(1) else 1
                    val count = if (hasDailyLedger) {
                        (dailyDhikrProgress[dhikrId] ?: 0).coerceAtLeast(0)
                    } else if (dhikrId in task.completedDhikrIds || (task.dhikrId == dhikrId && task.completed) || (task.dhikrIds.isNotEmpty() && task.completed)) memberTarget else 0
                    dhikrSnapshots.put(JSONObject()
                        .put("contentId", dhikrId)
                        .put("count", count)
                        .put("target", memberTarget))
                }
            }
        }

        val quranSnapshots = JSONArray()
        tasks.filter { it.kind.name.startsWith("QURAN_") }.forEach { task ->
            quranProgress[task.id]?.let { progress ->
                quranSnapshots.put(JSONObject()
                    .put("taskId", task.id)
                    .put("firstPage", progress.firstPage)
                    .put("lastPage", progress.lastPage)
                    .put("visitedPages", JSONArray().apply {
                        progress.visitedInRange.sorted().forEach { page -> put(page) }
                    }))
            }
        }

        val implicitPrayerSnapshots = JSONArray()
        if (tasks.none { it.prayerName != null } && prayerDay != null) {
            prayerDailyPlanProgressValues(prayerDay).forEachIndexed { index, progress ->
                implicitPrayerSnapshots.put(JSONObject()
                    .put("itemId", "implicit_prayer_${date}_$index")
                    .put("completed", progress >= 1f))
            }
        }

        val prayerSnapshot: Any = prayerDay?.let { day ->
            JSONObject().apply {
                put("date", day.date.toString())
                put("prayers", JSONArray().apply {
                    day.prayers.forEach { record ->
                        put(JSONObject()
                            .put("prayer", record.prayer.name)
                            .put("outcome", record.outcome.name)
                            .put("missedReason", record.missedReason?.name ?: JSONObject.NULL)
                            .put("makeupCompleted", record.makeupCompleted)
                            .put("rawatibBeforeCompleted", record.rawatibBeforeCompleted)
                            .put("rawatibAfterCompleted", record.rawatibAfterCompleted)
                            .put("additionalNawafilRakaat", record.additionalNawafilRakaat)
                            .put("adhanResponseCompleted", record.adhanResponseCompleted)
                            .put("duaAfterAdhanCompleted", record.duaAfterAdhanCompleted)
                            .put("firstJamaahCompleted", record.firstJamaahCompleted)
                            .put("postPrayerAdhkarCompleted", record.postPrayerAdhkarCompleted))
                    }
                })
                put("night", JSONObject()
                    .put("shafAndWitrRakaat", day.night.shafAndWitrRakaat)
                    .put("qiyamRakaat", day.night.qiyamRakaat))
            }
        } ?: JSONObject.NULL

        return JSONObject()
            .put("date", date.toString())
            .put("dhikrProgressSourceVersion", if (date == today || dailyDhikrProgressAvailable) 1 else 0)
            .put("items", itemSnapshots)
            .put("dhikrCounters", dhikrSnapshots)
            .put("quranPageProgress", quranSnapshots)
            .put("implicitPrayerProgress", implicitPrayerSnapshots)
            .put("prayerDay", prayerSnapshot)
            .toString()
    }

    private fun DailyTaskKind.toPlanAxis(): PlanAxis = when (this) {
        DailyTaskKind.MORNING,
        DailyTaskKind.EVENING,
        DailyTaskKind.COLLECTION,
        DailyTaskKind.FREE_DHIKR -> PlanAxis.ADHKAR

        DailyTaskKind.QURAN_SURAH,
        DailyTaskKind.QURAN_JUZ,
        DailyTaskKind.QURAN_HIZB,
        DailyTaskKind.QURAN_PAGES -> PlanAxis.QURAN

        else -> PlanAxis.PRAYER
    }
}
