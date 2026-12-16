package ai.bfb.azkar.data.dailyplan

import ai.bfb.azkar.domain.dailyplan.*
import java.time.LocalDate

/**
 * Shared V2 authoring boundary for Adhkar, Quran and Prayer.
 * All writes are serialized with closure and remain isolated from V1 stores.
 */
class DailyPlanRuleAuthoringRepository(
    private val ruleStore: DailyPlanRuleStore,
    private val closureStore: DailyPlanClosureStore
) {
    fun addOneTimeRule(
        date: LocalDate,
        ruleId: String,
        placement: PlanPlacement,
        item: PlanItem
    ): ScheduledPlanRule = mutateOpenDate(date) { bundle ->
        validate(ruleId, placement, item, bundle)
        val rule = ScheduledPlanRule(
            id = ruleId,
            placement = placement,
            items = listOf(item.copy(completed = 0)),
            recurrence = PlanRecurrence.Once(date)
        )
        bundle.copy(scheduledRules = bundle.scheduledRules + rule) to rule
    }

    fun createRoutineRule(
        date: LocalDate,
        ruleId: String,
        placement: PlanPlacement,
        item: PlanItem,
        recurrence: PlanRecurrence,
        activeUntil: LocalDate? = null
    ): RoutineTemplateRule = mutateOpenDate(date) { bundle ->
        validate(ruleId, placement, item, bundle)
        require(recurrence !is PlanRecurrence.Once) {
            "العنصر الروتيني يحتاج تكرارًا مستمرًا، وليس موعدًا لمرة واحدة."
        }
        require(activeUntil == null || activeUntil >= date) {
            "تاريخ نهاية القاعدة يجب ألا يسبق تاريخ بدايتها."
        }
        val rule = RoutineTemplateRule(
            id = ruleId,
            revision = 1,
            placement = placement,
            items = listOf(item.copy(completed = 0)),
            activeFrom = date,
            activeUntil = activeUntil,
            recurrence = recurrence
        )
        bundle.copy(routines = bundle.routines + rule) to rule
    }

    private fun validate(
        ruleId: String,
        placement: PlanPlacement,
        item: PlanItem,
        bundle: DailyPlanRuleBundle
    ) {
        require(ruleId.isNotBlank()) { "معرّف قاعدة الخطة مطلوب." }
        require((bundle.routines.map { it.id } + bundle.scheduledRules.map { it.id }).none { it == ruleId }) {
            "معرّف قاعدة الخطة مستخدم بالفعل."
        }
        when (item.axis) {
            PlanAxis.ADHKAR -> require(
                placement in setOf(
                    PlanPlacement.MORNING,
                    PlanPlacement.EVENING,
                    PlanPlacement.THROUGHOUT_DAY,
                    PlanPlacement.UNSPECIFIED
                )
            ) { "موضع الذكر يجب أن يكون صباحًا أو مساءً أو خلال اليوم أو حرًا." }
            PlanAxis.QURAN -> require(
                placement == PlanPlacement.QURAN && item.quranTarget != null
            ) { "عنصر القرآن يحتاج موضع القرآن وهدفًا موثوقًا." }
            PlanAxis.PRAYER -> require(placement == PlanPlacement.PRAYER) {
                "عنصر الصلاة يجب أن يُحفظ في موضع الصلاة."
            }
        }
    }

    private fun <T> mutateOpenDate(
        date: LocalDate,
        operation: (DailyPlanRuleBundle) -> Pair<DailyPlanRuleBundle, T>
    ): T = closureStore.withOpenDate(date) {
        val (updated, result) = operation(ruleStore.load())
        ruleStore.save(updated)
        result
    }
}
