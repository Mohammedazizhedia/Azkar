package ai.bfb.azkar.domain.dailyplan

import java.time.Instant
import java.time.LocalDate
import java.time.MonthDay
import java.time.YearMonth
import java.time.ZoneId
import java.time.temporal.ChronoUnit

/** Where an item belongs inside the operational day. Placement is part of deduplication identity. */
enum class PlanPlacement { MORNING, EVENING, THROUGHOUT_DAY, QURAN, PRAYER, UNSPECIFIED }

enum class PlanRuleOrigin { ROUTINE, SCHEDULED, DATE_OVERRIDE }

/** Recurrence is evaluated against the selected calendar date, not the device's current date. */
sealed interface PlanRecurrence {
    fun occursOn(date: LocalDate): Boolean

    /** Every calendar date on/after the rule's active start. */
    data object Daily : PlanRecurrence {
        override fun occursOn(date: LocalDate): Boolean = true
    }

    data class Once(val date: LocalDate) : PlanRecurrence {
        override fun occursOn(date: LocalDate): Boolean = date == this.date
    }

    data class Weekly(
        val anchorDate: LocalDate,
        val daysOfWeek: Set<java.time.DayOfWeek>,
        val intervalWeeks: Int = 1
    ) : PlanRecurrence {
        init {
            require(daysOfWeek.isNotEmpty()) { "اختر يومًا واحدًا على الأقل للتكرار الأسبوعي." }
            require(intervalWeeks >= 1) { "الفاصل الأسبوعي يجب أن يكون واحدًا أو أكثر." }
        }

        override fun occursOn(date: LocalDate): Boolean {
            if (date < anchorDate || date.dayOfWeek !in daysOfWeek) return false
            val anchorWeek = anchorDate.with(java.time.DayOfWeek.MONDAY)
            val targetWeek = date.with(java.time.DayOfWeek.MONDAY)
            val elapsedWeeks = ChronoUnit.WEEKS.between(anchorWeek, targetWeek)
            return elapsedWeeks % intervalWeeks == 0L
        }
    }

    data class Monthly(
        val anchorDate: LocalDate,
        val dayOfMonth: Int,
        val intervalMonths: Int = 1
    ) : PlanRecurrence {
        init {
            require(dayOfMonth in 1..31)
            require(intervalMonths >= 1)
        }

        override fun occursOn(date: LocalDate): Boolean {
            if (date < anchorDate || date.dayOfMonth != dayOfMonth) return false
            val elapsedMonths = ChronoUnit.MONTHS.between(
                YearMonth.from(anchorDate),
                YearMonth.from(date)
            )
            return elapsedMonths >= 0 && elapsedMonths % intervalMonths == 0L
        }
    }

    /**
     * Repeats on the selected month/day every N years from anchorDate.
     * Dates such as 29 February simply do not occur in non-leap years.
     */
    /** Repeats on one or more selected calendar days in each applicable month. */
    data class MonthlyDays(
        val anchorDate: LocalDate,
        val daysOfMonth: Set<Int>,
        val intervalMonths: Int = 1
    ) : PlanRecurrence {
        init {
            require(daysOfMonth.isNotEmpty()) { "اختر يومًا واحدًا على الأقل من الشهر." }
            require(daysOfMonth.all { it in 1..31 }) { "أيام الشهر يجب أن تكون بين 1 و31." }
            require(intervalMonths >= 1)
        }

        override fun occursOn(date: LocalDate): Boolean {
            if (date < anchorDate || date.dayOfMonth !in daysOfMonth) return false
            val elapsedMonths = ChronoUnit.MONTHS.between(
                YearMonth.from(anchorDate),
                YearMonth.from(date)
            )
            return elapsedMonths >= 0 && elapsedMonths % intervalMonths == 0L
        }
    }

    data class Yearly(
        val anchorDate: LocalDate,
        val month: Int,
        val dayOfMonth: Int,
        val intervalYears: Int = 1
    ) : PlanRecurrence {
        init {
            require(month in 1..12)
            require(dayOfMonth in 1..31)
            require(intervalYears >= 1)
        }

        override fun occursOn(date: LocalDate): Boolean {
            if (date < anchorDate || date.monthValue != month || date.dayOfMonth != dayOfMonth) return false
            val elapsedYears = date.year - anchorDate.year
            return elapsedYears >= 0 && elapsedYears % intervalYears == 0
        }
    }

    /** Repeats on any of several selected month/day pairs every N years. */
    data class YearlyDays(
        val anchorDate: LocalDate,
        val days: Set<MonthDay>,
        val intervalYears: Int = 1
    ) : PlanRecurrence {
        init {
            require(days.isNotEmpty()) { "اختر تاريخًا سنويًا واحدًا على الأقل." }
            require(intervalYears >= 1)
        }

        override fun occursOn(date: LocalDate): Boolean {
            if (date < anchorDate || MonthDay.from(date) !in days) return false
            val elapsedYears = date.year - anchorDate.year
            return elapsedYears >= 0 && elapsedYears % intervalYears == 0
        }
    }
}

data class RoutineTemplateRule(
    val id: String,
    val revision: Int,
    val placement: PlanPlacement,
    val items: List<PlanItem>,
    val activeFrom: LocalDate? = null,
    val activeUntil: LocalDate? = null,
    val enabled: Boolean = true,
    /** Routine recurrence is continuous; legacy rules default to every day. */
    val recurrence: PlanRecurrence = PlanRecurrence.Daily
) {
    init {
        require(id.isNotBlank())
        require(revision >= 0)
        require(items.map { it.id }.distinct().size == items.size)
        require(activeFrom == null || activeUntil == null || activeFrom <= activeUntil)
        require(recurrence !is PlanRecurrence.Once) { "Routine rules cannot use one-time recurrence." }
    }

    fun appliesOn(date: LocalDate): Boolean =
        enabled && (activeFrom == null || date >= activeFrom) &&
            (activeUntil == null || date <= activeUntil) && recurrence.occursOn(date)
}

data class ScheduledPlanRule(
    val id: String,
    val placement: PlanPlacement,
    val items: List<PlanItem>,
    val recurrence: PlanRecurrence,
    val activeFrom: LocalDate? = null,
    val activeUntil: LocalDate? = null,
    val enabled: Boolean = true
) {
    init {
        require(id.isNotBlank())
        require(items.map { it.id }.distinct().size == items.size)
        require(activeFrom == null || activeUntil == null || activeFrom <= activeUntil)
    }

    fun appliesOn(date: LocalDate): Boolean =
        enabled && (activeFrom == null || date >= activeFrom) &&
            (activeUntil == null || date <= activeUntil) && recurrence.occursOn(date)
}

/** A date override is additive/removal-only; it never mutates a source rule or a closed snapshot. */
data class PlanDateOverride(
    val date: LocalDate,
    val disabledRuleIds: Set<String> = emptySet(),
    val removedItemIds: Set<String> = emptySet(),
    val additions: List<PlanItem> = emptyList()
) {
    init {
        require(additions.map { it.id }.distinct().size == additions.size)
    }
}

data class ProjectedPlanItem(
    val projectionId: String,
    val item: PlanItem,
    val placement: PlanPlacement,
    val origin: PlanRuleOrigin,
    val sourceRuleId: String?
)

data class DailyPlanProjection(
    val date: LocalDate,
    val items: List<ProjectedPlanItem>,
    val routineRuleIds: List<String>,
    val scheduledRuleIds: List<String>
) {
    init {
        require(items.map { it.projectionId }.distinct().size == items.size)
    }
}

/**
 * Read-only composition of persistent routines, due scheduled rules and one date override.
 * The returned projection is ephemeral; callers persist only user-authored rules and overrides.
 */
object DailyPlanProjectionEngine {
    fun project(
        date: LocalDate,
        routines: List<RoutineTemplateRule>,
        scheduledRules: List<ScheduledPlanRule>,
        override: PlanDateOverride? = null
    ): DailyPlanProjection {
        require(override == null || override.date == date) {
            "تاريخ الاستثناء لا يطابق تاريخ الخطة المطلوبة."
        }
        val disabled = override?.disabledRuleIds.orEmpty()
        val removedItems = override?.removedItemIds.orEmpty()
        // Resolve applicable rules once. The previous implementation repeated recurrence
        // checks and filtered both rule collections again while composing the result.
        val applicableRoutines = routines.filter { it.appliesOn(date) && it.id !in disabled }
        val applicableScheduledRules = scheduledRules.filter { it.appliesOn(date) && it.id !in disabled }
        val candidates = buildList {
            applicableRoutines.forEach { rule ->
                rule.items.forEach { item ->
                    if (item.id !in removedItems) {
                        add(ProjectedPlanItem("${rule.id}:${item.id}", item.copy(completed = 0), rule.placement, PlanRuleOrigin.ROUTINE, rule.id))
                    }
                }
            }
            applicableScheduledRules.forEach { rule ->
                rule.items.forEach { item ->
                    if (item.id !in removedItems) {
                        add(ProjectedPlanItem("${rule.id}:${item.id}", item.copy(completed = 0), rule.placement, PlanRuleOrigin.SCHEDULED, rule.id))
                    }
                }
            }
        }

        val withAdditions = candidates + override.orEmptyAdditions()
        val duplicateProjectionIds = withAdditions.groupBy { it.projectionId }
            .filterValues { it.size > 1 }.keys
        require(duplicateProjectionIds.isEmpty()) {
            "تعارض معرّفات عناصر الإسقاط: ${duplicateProjectionIds.sorted().joinToString()}."
        }

        val duplicateCanonicalPlacements = withAdditions
            .filter { it.item.axis == PlanAxis.ADHKAR && !it.item.canonicalContentId.isNullOrBlank() }
            .groupBy { "${it.item.axis}:${it.placement}:${it.item.canonicalContentId}:${it.item.sourcePlacementId ?: "canonical"}:${it.item.adhkarGroupId ?: "ungrouped"}" }
            .filterValues { it.size > 1 }.keys
        require(duplicateCanonicalPlacements.isEmpty()) {
            "تكرار محتوى ذكر موحّد داخل نفس موضع الخطة: ${duplicateCanonicalPlacements.sorted().joinToString()}."
        }

        val activeRuleIds = applicableRoutines.map { it.id } + applicableScheduledRules.map { it.id }
        val duplicateRuleIds = activeRuleIds.groupingBy { it }.eachCount().filterValues { it > 1 }.keys
        require(duplicateRuleIds.isEmpty()) {
            "تعارض معرّفات قواعد الخطة: ${duplicateRuleIds.sorted().joinToString()}."
        }

        val projected = withAdditions

        return DailyPlanProjection(
            date = date,
            items = projected,
            routineRuleIds = applicableRoutines.map { it.id },
            scheduledRuleIds = applicableScheduledRules.map { it.id }
        )
    }

    private fun PlanDateOverride?.orEmptyAdditions(): List<ProjectedPlanItem> {
        val overrideDate = this?.date ?: return emptyList()
        return additions.map { item ->
            ProjectedPlanItem("date:$overrideDate:${item.id}", item.copy(completed = 0), PlanPlacement.UNSPECIFIED, PlanRuleOrigin.DATE_OVERRIDE, null)
        }
    }
}

enum class OperationalDayMode { MIDNIGHT_TO_MIDNIGHT, FAJR_TO_FAJR, MAGHRIB_TO_MAGHRIB }

/** Half-open [start, end) interval in absolute time; keeps DST and timezone changes explicit. */
data class OperationalDayWindow(val date: LocalDate, val start: Instant, val endExclusive: Instant) {
    init {
        require(start < endExclusive)
    }

    fun contains(instant: Instant): Boolean = !instant.isBefore(start) && instant.isBefore(endExclusive)
}

object OperationalDayResolver {
    fun windowFor(
        date: LocalDate,
        mode: OperationalDayMode,
        zone: ZoneId,
        fajrAt: (LocalDate) -> Instant,
        maghribAt: (LocalDate) -> Instant
    ): OperationalDayWindow {
        val start: Instant
        val end: Instant
        when (mode) {
            OperationalDayMode.MIDNIGHT_TO_MIDNIGHT -> {
                start = date.atStartOfDay(zone).toInstant()
                end = date.plusDays(1).atStartOfDay(zone).toInstant()
            }
            OperationalDayMode.FAJR_TO_FAJR -> {
                start = fajrAt(date)
                end = fajrAt(date.plusDays(1))
            }
            OperationalDayMode.MAGHRIB_TO_MAGHRIB -> {
                start = maghribAt(date.minusDays(1))
                end = maghribAt(date)
            }
        }
        return OperationalDayWindow(date, start, end)
    }

    fun operationalDateAt(
        instant: Instant,
        mode: OperationalDayMode,
        zone: ZoneId,
        fajrAt: (LocalDate) -> Instant,
        maghribAt: (LocalDate) -> Instant
    ): LocalDate {
        val civilDate = instant.atZone(zone).toLocalDate()
        return when (mode) {
            OperationalDayMode.MIDNIGHT_TO_MIDNIGHT -> civilDate
            OperationalDayMode.FAJR_TO_FAJR ->
                if (instant >= fajrAt(civilDate)) civilDate else civilDate.minusDays(1)
            OperationalDayMode.MAGHRIB_TO_MAGHRIB ->
                if (instant >= maghribAt(civilDate)) civilDate.plusDays(1) else civilDate
        }
    }
}
