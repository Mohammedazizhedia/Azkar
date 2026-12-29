// CI runner and emulator recovery are centralized in .github/workflows/build-android.yml.
package ai.bfb.azkar.data.dailyplan

import android.content.Context
import ai.bfb.azkar.domain.dailyplan.*
import ai.bfb.azkar.domain.prayer.FardPrayer
import ai.bfb.azkar.domain.prayer.PrayerAccountabilityDay
import ai.bfb.azkar.domain.prayer.PrayerOutcome
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.time.ZoneId

/**
 * Creates the V2 close snapshot while holding the process-wide mutation lock across
 * rule projection, all date-ledger reads, scoring, and the atomic archive write.
 * This lock scope is the closure consistency boundary; do not move any ledger read outside it.
 */
class DailyPlanV2ClosureCoordinator(
    context: Context,
    private val ruleStore: DailyPlanRuleStore = DailyPlanRuleStore(context.applicationContext),
    private val closureStore: DailyPlanClosureStore = DailyPlanClosureStore(context.applicationContext),
    private val dateProgressStore: DailyPlanDateProgressStore =
        DailyPlanDateProgressStore(context.applicationContext, closureStore = closureStore),
    private val dhikrProgressStore: DailyPlanDhikrProgressStore =
        DailyPlanDhikrProgressStore(context.applicationContext, closureStore = closureStore),
    private val prayerProgressStore: DailyPlanV2PrayerProgressStore =
        DailyPlanV2PrayerProgressStore(context.applicationContext, closureStore = closureStore),
    private val archiveStore: DailyPlanV2ClosureArchiveStore =
        DailyPlanV2ClosureArchiveStore(context.applicationContext, closureStore),
    private val resolveAdhkarTarget: (placementId: String, groupId: String?, currentTarget: Int) -> Int =
        { _, _, currentTarget -> currentTarget }
) {
    /** Preview is read-only and valid only while the selected date remains open. */
    fun preview(date: LocalDate, timezoneId: String): DailyPlanV2ClosureSnapshot =
        DailyPlanMutationLock.withLock {
            check(!closureStore.isClosed(date)) { "لا يمكن إنشاء معاينة حية ليوم مغلق." }
            buildSnapshot(date, timezoneId, System.currentTimeMillis())
        }

    /** Immutable close. An identical retry returns the original stored snapshot. */
    fun close(
        date: LocalDate,
        timezoneId: String,
        closedAtEpochMillis: Long = System.currentTimeMillis()
    ): DailyPlanV2ClosureSnapshot = DailyPlanMutationLock.withLock {
        archiveStore.load(date)?.let { return@withLock it }
        check(!closureStore.isClosed(date)) {
            "هذا اليوم مغلق في سجل سابق؛ لا يمكن إنشاء أرشيف بديل."
        }
        archiveStore.close(buildSnapshot(date, timezoneId, closedAtEpochMillis))
    }

    fun loadClosed(date: LocalDate): DailyPlanV2ClosureSnapshot? = archiveStore.load(date)

    private fun buildSnapshot(
        date: LocalDate,
        timezoneId: String,
        closedAtEpochMillis: Long
    ): DailyPlanV2ClosureSnapshot {
        require(runCatching { ZoneId.of(timezoneId) }.isSuccess) { "Invalid timezone ID." }
        val rules = ruleStore.load()
        val override = rules.dateOverrides.singleOrNull { it.date == date }
        val baseProjection = DailyPlanProjectionEngine.project(
            date = date,
            routines = rules.routines,
            scheduledRules = rules.scheduledRules,
            override = override
        )
        val projection = baseProjection.copy(
            items = baseProjection.items.map { projected ->
                val item = projected.item
                if (item.axis == PlanAxis.ADHKAR) {
                    val placementId = item.sourcePlacementId ?: item.canonicalContentId
                    val target = placementId?.let {
                        resolveAdhkarTarget(it, item.adhkarGroupId, item.target)
                    } ?: item.target
                    projected.copy(item = item.copy(target = target.coerceAtLeast(1)))
                } else projected
            }
        )
        val progress = dateProgressStore.loadForArchive(date)
        val dhikr = dhikrProgressStore.load(date)
        val prayer = prayerProgressStore.load(date)

        val axisTotals = PlanAxis.entries.associateWith { axis ->
            projection.items.filter { it.item.axis == axis }.fold(0 to 0) { total, projected ->
                val (completed, target) = itemProgress(projected, progress, dhikr, prayer)
                (total.first + completed) to (total.second + target)
            }
        }
        val normalized = PlanWeights().normalized()
        val axisWeights = mapOf(
            PlanAxis.PRAYER to normalized.prayer,
            PlanAxis.ADHKAR to normalized.adhkar,
            PlanAxis.QURAN to normalized.quran
        )
        val axes = PlanAxis.entries.map { axis ->
            val (completed, target) = axisTotals.getValue(axis)
            JSONObject()
                .put("axis", axis.name)
                .put("completedUnits", completed)
                .put("targetUnits", target)
                .put("score", if (target == 0) 0.0 else completed.toDouble() / target)
        }
        val activeWeight = PlanAxis.entries.filter { axisTotals.getValue(it).second > 0 }
            .sumOf { axisWeights.getValue(it) }
        val overall = if (activeWeight == 0.0) 0.0 else PlanAxis.entries
            .filter { axisTotals.getValue(it).second > 0 }
            .sumOf { axis ->
                val (completed, target) = axisTotals.getValue(axis)
                (completed.toDouble() / target) * axisWeights.getValue(axis)
            } / activeWeight

        val perItemProgress = projection.items.map { item ->
            val (completed, target) = itemProgress(item, progress, dhikr, prayer)
            completed to target
        }
        val recorded = perItemProgress.count { it.first > 0 }
        val total = projection.items.size
        val projectionJson = encodeProjection(projection)
        val progressJson = JSONObject()
            .put("schemaVersion", 1)
            .put("dhikrLedgerSchemaVersion", 3)
            .put("dateProgress", JSONObject(dateProgressStore.archiveJson(date)))
            .put("dhikrCounts", JSONObject().apply {
                dhikr.totalCounts.toSortedMap().forEach { (id, count) -> put(id, count) }
            })
            .put("dhikrContextualCounts", JSONObject().apply {
                dhikr.contextualTotals.toSortedMap().forEach { (id, count) -> put(id, count) }
            })
            .put("dhikrActiveCounts", JSONObject().apply {
                dhikr.counts.toSortedMap().forEach { (id, count) -> put(id, count) }
            })
            .put("dhikrActiveContextualCounts", JSONObject().apply {
                dhikr.contextualCounts.toSortedMap().forEach { (id, count) -> put(id, count) }
            })
            .put("dhikrAppliedEventIds", JSONArray().apply {
                dhikr.appliedEventIds.sorted().forEach { put(it) }
            })
            .toString()

        return DailyPlanV2ClosureSnapshot(
            date = date,
            timezoneId = timezoneId,
            closedAtEpochMillis = closedAtEpochMillis,
            projectionJson = projectionJson,
            progressJson = progressJson,
            prayerAccountabilityJson = prayerProgressStore.archiveJson(date),
            axisScoresJson = JSONArray(axes).toString(),
            overallScore = overall.coerceIn(0.0, 1.0),
            recordedItemCount = recorded,
            totalItemCount = total,
            scoringAlgorithmVersion = SCORING_ALGORITHM_VERSION
        )
    }

    private fun itemProgress(
        projected: ProjectedPlanItem,
        progress: DailyPlanStagedProgressSnapshot,
        dhikr: DailyPlanDhikrProgress,
        prayerDay: PrayerAccountabilityDay
    ): Pair<Int, Int> {
        val item = projected.item
        return when (item.axis) {
            PlanAxis.ADHKAR -> {
                val target = item.target
                val id = item.canonicalContentId ?: item.id
                val count = dhikr.totalCount(id, item.adhkarProgressContextId)
                val task = progress.taskProgress[projected.projectionId]
                val memberIds = item.legacyPayload?.dhikrIds.orEmpty()
                // A checkbox completes the selected canonical occurrence, not one
                // repetition. This matters when its source/override target is > 1.
                val memberCompletion = when {
                    memberIds.size == 1 && memberIds.single() in task?.completedDhikrIds.orEmpty() -> target
                    memberIds.size > 1 -> memberIds.count { it in task?.completedDhikrIds.orEmpty() }
                    else -> task?.completedDhikrIds?.size ?: 0
                }
                val fallback = maxOf(
                    task?.completedUnits ?: 0,
                    memberCompletion,
                    if (task?.taskCompleted == true) target else 0
                )
                maxOf(count, fallback).coerceIn(0, target) to target
            }
            PlanAxis.QURAN -> {
                val projectedPages = progress.projectedQuranPageProgress[projected.projectionId]
                if (projectedPages != null) {
                    projectedPages.visitedPages.size.coerceAtMost(projectedPages.lastPage - projectedPages.firstPage + 1) to
                        (projectedPages.lastPage - projectedPages.firstPage + 1)
                } else {
                    val legacy = progress.quranPageProgress.singleOrNull { it.taskId == item.id }
                    if (legacy != null) {
                        legacy.visitedPages.size.coerceAtMost(legacy.lastPage - legacy.firstPage + 1) to
                            (legacy.lastPage - legacy.firstPage + 1)
                    } else {
                        val task = progress.taskProgress[projected.projectionId]
                        val target = item.target
                        (task?.completedUnits ?: if (task?.taskCompleted == true) target else 0)
                            .coerceIn(0, target) to target
                    }
                }
            }
            PlanAxis.PRAYER -> prayerItemProgress(item, projected.projectionId, progress, prayerDay)

        }
    }

    private fun prayerItemProgress(
        item: PlanItem,
        projectionId: String,
        progress: DailyPlanStagedProgressSnapshot,
        prayerDay: PrayerAccountabilityDay
    ): Pair<Int, Int> {
        val task = progress.taskProgress[projectionId]
        val id = item.id
        val prayerName = when {
            id.startsWith("prayer-default-fard-") -> id.removePrefix("prayer-default-fard-")
            id.startsWith("prayer-default-rawatib-before-") -> id.removePrefix("prayer-default-rawatib-before-")
            id.startsWith("prayer-default-rawatib-after-") -> id.removePrefix("prayer-default-rawatib-after-")
            id.startsWith("prayer-default-adhan-response-") -> id.removePrefix("prayer-default-adhan-response-")
            id.startsWith("prayer-default-adhan-dua-") -> id.removePrefix("prayer-default-adhan-dua-")
            id.startsWith("prayer-default-post-adhkar-") -> id.removePrefix("prayer-default-post-adhkar-")
            else -> null
        }?.uppercase()?.let { runCatching { FardPrayer.valueOf(it) }.getOrNull() }

        if (prayerName != null) {
            val record = prayerDay.record(prayerName)
            val taskUnits = maxOf(task?.completedUnits ?: 0, if (task?.taskCompleted == true) item.target else 0)
            val typedCompleted = when {
                id.startsWith("prayer-default-fard-") ->
                    if (record.outcome == PrayerOutcome.ON_TIME || record.outcome == PrayerOutcome.IN_JAMAAH) 1 else 0
                id.startsWith("prayer-default-rawatib-before-") -> record.rawatibBeforeCompleted
                id.startsWith("prayer-default-rawatib-after-") -> record.rawatibAfterCompleted
                id.startsWith("prayer-default-adhan-response-") -> if (record.adhanResponseCompleted) 1 else 0
                id.startsWith("prayer-default-adhan-dua-") -> if (record.duaAfterAdhanCompleted) 1 else 0
                else -> if (record.postPrayerAdhkarCompleted) 1 else 0
            }
            val typedHasValue = record != PrayerAccountabilityDay.empty(prayerDay.date).record(prayerName)
            val completed = when {
                id.startsWith("prayer-default-fard-") &&
                    typedHasValue && record.outcome == PrayerOutcome.MISSED -> 0
                id.startsWith("prayer-default-fard-") &&
                    typedHasValue && record.outcome == PrayerOutcome.NOT_YET -> 0
                id.startsWith("prayer-default-fard-") &&
                    typedHasValue && (record.outcome == PrayerOutcome.ON_TIME || record.outcome == PrayerOutcome.IN_JAMAAH) -> 1
                typedHasValue -> maxOf(typedCompleted, taskUnits)
                else -> taskUnits
            }
            return completed.coerceIn(0, item.target) to item.target
        }

        val typedNightUnits = when (id) {
            "prayer-default-qiyam" -> prayerDay.night.qiyamRakaat
            "prayer-default-shaf-witr" -> prayerDay.night.shafAndWitrRakaat
            else -> null
        }
        if (typedNightUnits != null) {
            val taskUnits = maxOf(task?.completedUnits ?: 0, if (task?.taskCompleted == true) item.target else 0)
            val typedHasValue = if (id == "prayer-default-qiyam") {
                prayerDay.night.qiyamRakaat > 0
            } else {
                prayerDay.night.shafAndWitrRakaat > 0
            }
            val completed = if (typedHasValue) maxOf(if (typedNightUnits > 0) item.target else 0, taskUnits)
                else taskUnits
            return completed.coerceIn(0, item.target) to item.target
        }

        val target = item.prayerGoal?.rakaatTarget ?: item.target
        val completed = task?.completedUnits ?: if (task?.taskCompleted == true) target else 0
        return completed.coerceIn(0, target) to target
    }

    private fun encodeProjection(projection: DailyPlanProjection): String =
        JSONArray().apply {
            projection.items.forEach { projected ->
                val item = projected.item
                put(JSONObject().apply {
                    put("projectionId", projected.projectionId)
                    put("placement", projected.placement.name)
                    put("origin", projected.origin.name)
                    put("sourceRuleId", projected.sourceRuleId)
                    put("item", JSONObject().apply {
                        put("id", item.id)
                        put("axis", item.axis.name)
                        put("title", item.title)
                        put("canonicalContentId", item.canonicalContentId)
                        put("sourcePlacementId", item.sourcePlacementId)
                        put("target", item.target)
                        put("scheduledAt", item.scheduledAt)
                        put("sourceTemplateId", item.sourceTemplateId)
                        item.quranTarget?.let { target ->
                            put("quranTarget", JSONObject()
                                .put("kind", target.kind.name)
                                .put("reference", target.reference))
                        }
                        item.prayerGoal?.let { goal ->
                            put("prayerGoal", JSONObject()
                                .put("type", goal.type.name)
                                .put("rakaatTarget", goal.rakaatTarget)
                                .put("associatedPrayer", goal.associatedPrayer?.name)
                                .put("quranPassage", goal.quranPassage?.let { passage ->
                                    JSONObject()
                                        .put("surahNumber", passage.surahNumber)
                                        .put("startAyah", passage.startAyah ?: JSONObject.NULL)
                                        .put("endAyah", passage.endAyah ?: JSONObject.NULL)
                                } ?: JSONObject.NULL)
                                .put("executionTime", goal.executionTime?.toString())
                                .put("notes", goal.notes))
                        }
                        put("legacyPayload", item.legacyPayload?.let { legacy ->
                            JSONObject()
                                .put("legacyKind", legacy.legacyKind)
                                .put("detail", legacy.detail)
                                .put("dhikrId", legacy.dhikrId)
                                .put("dhikrIds", JSONArray(legacy.dhikrIds))
                                .put("reminderMinutes", legacy.reminderMinutes)
                                .put("benefit", legacy.benefit)
                                .put("source", legacy.source)
                                .put("priority", legacy.priority)
                                .put("prayerName", legacy.prayerName)
                                .put("prayerSubtask", legacy.prayerSubtask)
                                .put("scheduleDayOffset", legacy.scheduleDayOffset)
                                .put("legacyTaskTarget", legacy.legacyTaskTarget)
                                .put("quranTargetKind", legacy.quranTargetKind)
                                .put("quranTargetReference", legacy.quranTargetReference)
                        } ?: JSONObject.NULL)
                        put("completed", 0)
                    })
                })
            }
        }.toString()

    private companion object {
        const val SCORING_ALGORITHM_VERSION = 1
    }
}

data class AchievementUnitsTotal(
    val completedUnits: Long,
    val targetUnits: Long
) {
    init { require(completedUnits >= 0 && targetUnits >= completedUnits) }
}

/** V2 Achievement reads immutable V2 archives and the current open V2 projection only. */
class DailyPlanV2AchievementRepository(
    private val closureStore: DailyPlanClosureStore,
    private val closureCoordinator: DailyPlanV2ClosureCoordinator,
    private val archiveStore: DailyPlanV2ClosureArchiveStore
) {
    /** Adhkar achieved/target units for one selected plan date. */
    fun adhkarTotalsForDate(
        date: LocalDate,
        operationalToday: LocalDate,
        timezoneId: String
    ): AchievementUnitsTotal {
        archiveStore.load(date)?.let { return adhkarTotals(it) }
        closureStore.load(date)?.let { legacy ->
            val score = legacy.axisScores.singleOrNull { it.axis == PlanAxis.ADHKAR }
            return AchievementUnitsTotal(
                score?.completedUnits?.toLong() ?: 0L,
                score?.targetUnits?.toLong() ?: 0L
            )
        }
        if (date == operationalToday && !closureStore.isClosed(date)) {
            return adhkarTotals(closureCoordinator.preview(date, timezoneId))
        }
        return AchievementUnitsTotal(0L, 0L)
    }

    /** Lifetime totals sum immutable closed dates plus the current live operational day once. */
    fun allTimeAdhkarTotals(
        operationalToday: LocalDate,
        timezoneId: String
    ): AchievementUnitsTotal {
        var completed = 0L
        var target = 0L
        closureStore.allArchivedDates(operationalToday).forEach { date ->
            val totals = archiveStore.load(date)?.let(::adhkarTotals) ?: closureStore.load(date)?.let { legacy ->
                val score = legacy.axisScores.singleOrNull { it.axis == PlanAxis.ADHKAR }
                AchievementUnitsTotal(
                    score?.completedUnits?.toLong() ?: 0L,
                    score?.targetUnits?.toLong() ?: 0L
                )
            } ?: AchievementUnitsTotal(0L, 0L)
            completed = Math.addExact(completed, totals.completedUnits)
            target = Math.addExact(target, totals.targetUnits)
        }
        if (!closureStore.isClosed(operationalToday)) {
            val live = adhkarTotals(closureCoordinator.preview(operationalToday, timezoneId))
            completed = Math.addExact(completed, live.completedUnits)
            target = Math.addExact(target, live.targetUnits)
        }
        return AchievementUnitsTotal(completed, target)
    }

    private fun adhkarTotals(snapshot: DailyPlanV2ClosureSnapshot): AchievementUnitsTotal {
        val scores = JSONArray(snapshot.axisScoresJson)
        val score = (0 until scores.length())
            .map { scores.getJSONObject(it) }
            .singleOrNull { it.getString("axis") == PlanAxis.ADHKAR.name }
            ?: return AchievementUnitsTotal(0L, 0L)
        val completed = score.getLong("completedUnits")
        val target = score.getLong("targetUnits")
        require(completed >= 0 && target >= completed) { "Invalid archived Adhkar achievement totals." }
        return AchievementUnitsTotal(completed, target)
    }

    fun aggregate(
        period: AchievementPeriod,
        asOfDate: LocalDate,
        operationalToday: LocalDate,
        timezoneId: String,
        weights: PlanWeights = PlanWeights()
    ): AchievementPeriodSummary {
        val (start, _) = AchievementAggregationEngine.range(period, asOfDate)
        val summaries = buildList {
            var date = start
            while (date <= asOfDate) {
                val archived = archiveStore.load(date)
                when {
                    archived != null -> add(toSummary(archived, true))
                    date == asOfDate && asOfDate == operationalToday && !closureStore.isClosed(date) ->
                        add(toSummary(closureCoordinator.preview(date, timezoneId), false))
                }
                date = date.plusDays(1)
            }
        }
        return AchievementAggregationEngine.aggregate(period, asOfDate, summaries, weights)
    }

    private fun toSummary(snapshot: DailyPlanV2ClosureSnapshot, closed: Boolean): AccountabilitySummary {
        val scores = JSONArray(snapshot.axisScoresJson)
        require(scores.length() == PlanAxis.entries.size) {
            "V2 achievement archive must contain exactly one score for each plan axis."
        }
        val parsed = linkedMapOf<PlanAxis, AxisScore>()
        for (index in 0 until scores.length()) {
            val item = scores.getJSONObject(index)
            val axis = PlanAxis.valueOf(item.getString("axis"))
            val completed = item.getInt("completedUnits")
            val target = item.getInt("targetUnits")
            val score = item.getDouble("score")
            require(completed >= 0 && target >= 0 && completed <= target) {
                "V2 achievement archive contains invalid completed/target units."
            }
            val expectedScore = if (target == 0) 0.0 else completed.toDouble() / target
            require(score.isFinite() && kotlin.math.abs(score - expectedScore) <= 0.000000001) {
                "V2 achievement axis score does not match its archived units."
            }
            require(parsed.put(axis, AxisScore(axis, completed, target, score)) == null) {
                "V2 achievement archive contains a duplicate plan axis."
            }
        }
        require(parsed.keys == PlanAxis.entries.toSet()) {
            "V2 achievement archive is missing a plan axis."
        }
        val axes = PlanAxis.entries.map { parsed.getValue(it) }
        val normalized = PlanWeights().normalized()
        val axisWeights = mapOf(
            PlanAxis.PRAYER to normalized.prayer,
            PlanAxis.ADHKAR to normalized.adhkar,
            PlanAxis.QURAN to normalized.quran
        )
        val activeAxes = axes.filter { it.targetUnits > 0 }
        val activeWeight = activeAxes.sumOf { axisWeights.getValue(it.axis) }
        val expectedOverall = if (activeWeight == 0.0) 0.0 else
            activeAxes.sumOf { it.score * axisWeights.getValue(it.axis) } / activeWeight
        require(kotlin.math.abs(snapshot.overallScore - expectedOverall) <= 0.000000001) {
            "V2 achievement overall score does not match its archived axis scores."
        }
        return AccountabilitySummary(
            date = snapshot.date,
            axes = axes,
            overallScore = snapshot.overallScore,
            recordedItemCount = snapshot.recordedItemCount,
            totalItemCount = snapshot.totalItemCount,
            isClosed = closed
        )
    }
}
