package ai.bfb.azkar.domain.quran

import java.time.LocalDate

/**
 * Coordinates the complete plan lifecycle while delegating persistence and time to the host.
 * It never treats opening a page as progress; callers submit only verified read-session events.
 */
class QuranStudyCenterCoordinator(
    private val repository: QuranStudyCenterRepository,
    private val calendarTime: QuranCalendarTimeHost,
    private val canonicalAyahs: List<QuranAyah>
) {
    init {
        require(canonicalAyahs.size == 6_236) { "يجب تحميل فهرس المصحف الكامل قبل تشغيل مراكز القرآن." }
    }

    suspend fun createPlan(plan: QuranStudyPlan, throughDate: LocalDate): List<QuranDailyPlanEntry> {
        require(plan.status == QuranPlanStatus.ACTIVE)
        require(repository.plans(includeArchived = true).none { it.id == plan.id }) {
            "معرّف خطة القرآن مستخدم بالفعل."
        }
        repository.savePlan(plan)
        return materializeSchedule(plan.id, plan.schedule.startDate, throughDate)
    }

    /** Updates an existing plan and replaces only unstarted future entries. */
    suspend fun updatePlan(plan: QuranStudyPlan, fromDate: LocalDate, throughDate: LocalDate): List<QuranDailyPlanEntry> {
        require(plan.id.isNotBlank() && !throughDate.isBefore(fromDate))
        val previous = requireNotNull(repository.plans(includeArchived = true).firstOrNull { it.id == plan.id }) {
            "خطة القرآن غير موجودة."
        }
        require(plan.createdAtEpochMillis == previous.createdAtEpochMillis) { "لا يمكن تغيير تاريخ إنشاء الخطة." }
        val removed = repository.removePlannedDailyEntries(plan.id, fromDate)
        removed.mapNotNull { it.reminderId }.forEach { calendarTime.cancelReminder(it) }
        repository.savePlan(plan.copy(updatedAtEpochMillis = maxOf(plan.updatedAtEpochMillis, System.currentTimeMillis())))
        if (plan.status != QuranPlanStatus.ACTIVE) return emptyList()
        return materializeSchedule(plan.id, fromDate, throughDate)
    }

    /** Marks existing unfinished entries before today as missed without erasing their progress. */
    suspend fun markMissedEntries(planId: String, throughDate: LocalDate): Int {
        val entries = repository.dailyEntries(planId, LocalDate.MIN, throughDate)
        var changed = 0
        entries.filter { it.state == QuranDailyState.PLANNED || it.state == QuranDailyState.PARTIAL }.forEach { entry ->
            entry.reminderId?.let { calendarTime.cancelReminder(it) }
            repository.saveDailyEntry(entry.copy(state = QuranDailyState.MISSED, reminderId = null))
            changed++
        }
        return changed
    }

    /** Adds only missing future entries; existing history and partial progress are never overwritten. */
    suspend fun materializeSchedule(
        planId: String,
        from: LocalDate,
        through: LocalDate
    ): List<QuranDailyPlanEntry> {
        require(!through.isBefore(from))
        val plan = requireNotNull(repository.plans(includeArchived = true).firstOrNull { it.id == planId }) {
            "خطة القرآن غير موجودة."
        }
        if (plan.status != QuranPlanStatus.ACTIVE) return emptyList()
        val dates = QuranStudyCenterEngine.scheduledDates(plan, from, through)
        if (dates.isEmpty()) return emptyList()
        val target = QuranStudyCenterEngine.resolveTargetOrdinals(plan.target, canonicalAyahs)
        val sequential = plan.kind == QuranPlanKind.KHATMAH ||
            plan.allocationMode == QuranAllocationMode.SEQUENTIAL
        val allocations = if (sequential) {
            QuranStudyCenterEngine.allocateSequentialRanges(target, dates)
        } else {
            dates.associateWith { target }
        }
        val created = mutableListOf<QuranDailyPlanEntry>()
        allocations.forEach { (date, range) ->
            if (repository.dailyEntries(planId, date, date).isNotEmpty()) return@forEach
            val reminderId = if (plan.schedule.reminderEnabled) {
                calendarTime.scheduleReminder(plan, date)
            } else null
            val entry = QuranDailyPlanEntry(
                planId = planId,
                date = date,
                targetStartOrdinal = QuranOrdinal(range.first),
                targetEndOrdinal = QuranOrdinal(range.last),
                reminderId = reminderId
            )
            repository.saveDailyEntry(entry)
            created += entry
        }
        return created
    }

    /**
     * Idempotently records verified reading and recomputes that date's assigned plan progress.
     * Replaying the same event ID repairs a partially completed persistence operation safely.
     */
    suspend fun recordVerifiedReading(event: QuranReadingEvent): Boolean {
        if (!event.verifiedRead) return false
        val inserted = repository.appendReadingEvent(event)
        if (event.assignedPlanIds.isEmpty()) return inserted

        val plans = repository.plans(includeArchived = true).associateBy { it.id }
        val eventDate = calendarTime.operationalDate(event.completedAtEpochMillis)
        event.assignedPlanIds.forEach { planId ->
            val plan = plans[planId] ?: return@forEach
            if (plan.status != QuranPlanStatus.ACTIVE) return@forEach
            val entry = repository.dailyEntries(planId, eventDate, eventDate).firstOrNull()
                ?: return@forEach
            val sameDayEvents = repository.readingEvents(0L, event.completedAtEpochMillis)
                .filter { it.verifiedRead && planId in it.assignedPlanIds }
                .filter { calendarTime.operationalDate(it.completedAtEpochMillis) == eventDate }
            val completed = sameDayEvents.flatMap { read ->
                val first = maxOf(entry.targetStartOrdinal.value, read.firstOrdinal.value)
                val last = minOf(entry.targetEndOrdinal.value, read.lastOrdinal.value)
                if (first <= last) (first..last).toList() else emptyList()
            }.toSet()
            val targetCount = entry.targetEndOrdinal.value - entry.targetStartOrdinal.value + 1
            val state = when {
                completed.size >= targetCount -> QuranDailyState.COMPLETED
                completed.isNotEmpty() -> QuranDailyState.PARTIAL
                else -> QuranDailyState.PLANNED
            }
            repository.saveDailyEntry(
                entry.copy(
                    completedOrdinals = completed,
                    state = state,
                    reminderId = if (state == QuranDailyState.COMPLETED) null else entry.reminderId
                )
            )
        }
        return inserted
    }

    /** Moves an incomplete item without erasing its original date or completed portion. */
    suspend fun rescheduleEntry(planId: String, from: LocalDate, to: LocalDate): QuranDailyPlanEntry {
        require(planId.isNotBlank() && from != to)
        val source = repository.dailyEntries(planId, from, from).firstOrNull()
            ?: error("لا يوجد ورد في التاريخ المحدد.")
        require(source.state != QuranDailyState.COMPLETED && source.state != QuranDailyState.RESCHEDULED) {
            "لا يمكن إعادة جدولة هذا الورد."
        }
        require(repository.dailyEntries(planId, to, to).isEmpty()) {
            "يوجد ورد آخر في التاريخ الجديد؛ اختر يومًا آخر حتى لا تختلط الأهداف."
        }
        source.reminderId?.let { calendarTime.cancelReminder(it) }
        val plan = requireNotNull(repository.plans(includeArchived = true).firstOrNull { it.id == planId })
        val moved = source.copy(
            date = to,
            state = if (source.completedOrdinals.isEmpty()) QuranDailyState.PLANNED else QuranDailyState.PARTIAL,
            reminderId = if (plan.schedule.reminderEnabled) calendarTime.scheduleReminder(plan, to) else null,
            rescheduledTo = null
        )
        repository.saveDailyEntry(source.copy(state = QuranDailyState.RESCHEDULED, reminderId = null, rescheduledTo = to))
        repository.saveDailyEntry(moved)
        return moved
    }

    suspend fun setPlanStatus(planId: String, status: QuranPlanStatus, updatedAtEpochMillis: Long, throughDate: LocalDate) {
        val plan = requireNotNull(repository.plans(includeArchived = true).firstOrNull { it.id == planId }) {
            "خطة القرآن غير موجودة."
        }
        val until = if (throughDate.isBefore(plan.schedule.startDate)) plan.schedule.startDate else throughDate
        val entries = repository.dailyEntries(planId, plan.schedule.startDate, until)
        if (status != QuranPlanStatus.ACTIVE) {
            entries.mapNotNull { it.reminderId }.forEach { reminderId -> calendarTime.cancelReminder(reminderId) }
        }
        repository.updatePlanStatus(planId, status, updatedAtEpochMillis)
        if (status == QuranPlanStatus.ACTIVE) {
            val today = calendarTime.operationalDate(updatedAtEpochMillis)
            if (!throughDate.isBefore(today)) {
                materializeSchedule(planId, today, throughDate)
                if (plan.schedule.reminderEnabled) {
                    val nextDate = scheduledDatesFrom(plan, today, throughDate).firstOrNull()
                    if (nextDate != null) calendarTime.scheduleReminder(plan, nextDate)
                }
            }
        }
    }


    private fun scheduledDatesFrom(plan: QuranStudyPlan, from: LocalDate, through: LocalDate): List<LocalDate> =
        QuranStudyCenterEngine.scheduledDates(plan, from, through)

    suspend fun deletePlan(planId: String, throughDate: LocalDate) {
        val plan = repository.plans(includeArchived = true).firstOrNull { it.id == planId } ?: return
        val until = if (throughDate.isBefore(plan.schedule.startDate)) plan.schedule.startDate else throughDate
        repository.dailyEntries(planId, plan.schedule.startDate, until)
            .mapNotNull { it.reminderId }
            .forEach { reminderId -> calendarTime.cancelReminder(reminderId) }
        repository.deletePlan(planId)
    }
}
