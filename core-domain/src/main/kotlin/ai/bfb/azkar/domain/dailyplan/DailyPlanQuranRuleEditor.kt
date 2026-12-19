package ai.bfb.azkar.domain.dailyplan

import java.time.LocalDate

/**
 * Immutable editing operations for Quran items in V2 rule definitions.
 *
 * This layer never converts to V1 DailyPlanTask and never stores progress in a rule.
 * Persistence and closed-day policy remain the responsibility of the app data layer.
 */
object DailyPlanQuranRuleEditor {
    fun createOneTimeRule(
        ruleId: String,
        date: LocalDate,
        item: PlanItem
    ): ScheduledPlanRule {
        require(ruleId.isNotBlank()) { "معرّف قاعدة القرآن مطلوب." }
        requireQuranItem(item)
        return ScheduledPlanRule(
            id = ruleId,
            placement = PlanPlacement.QURAN,
            items = listOf(item.copy(completed = 0)),
            recurrence = PlanRecurrence.Once(date)
        )
    }

    fun createRoutineRule(
        ruleId: String,
        activeFrom: LocalDate,
        item: PlanItem,
        recurrence: PlanRecurrence,
        activeUntil: LocalDate? = null
    ): RoutineTemplateRule {
        require(ruleId.isNotBlank()) { "معرّف قاعدة القرآن مطلوب." }
        requireQuranItem(item)
        require(recurrence !is PlanRecurrence.Once) { "الورد الروتيني لا يقبل موعدًا لمرة واحدة." }
        require(activeUntil == null || activeUntil >= activeFrom) {
            "تاريخ نهاية الورد يجب ألا يسبق تاريخ بدايته."
        }
        return RoutineTemplateRule(
            id = ruleId,
            revision = 1,
            placement = PlanPlacement.QURAN,
            items = listOf(item.copy(completed = 0)),
            activeFrom = activeFrom,
            activeUntil = activeUntil,
            recurrence = recurrence
        )
    }

    fun addItem(rule: RoutineTemplateRule, item: PlanItem): RoutineTemplateRule {
        requireQuranRule(rule.placement)
        requireQuranItem(item)
        require(rule.items.none { it.id == item.id }) { "معرّف عنصر القرآن مستخدم بالفعل." }
        return rule.copy(items = rule.items + item.copy(completed = 0))
    }

    fun addItem(rule: ScheduledPlanRule, item: PlanItem): ScheduledPlanRule {
        requireQuranRule(rule.placement)
        requireQuranItem(item)
        require(rule.items.none { it.id == item.id }) { "معرّف عنصر القرآن مستخدم بالفعل." }
        return rule.copy(items = rule.items + item.copy(completed = 0))
    }

    fun updateItem(rule: RoutineTemplateRule, itemId: String, replacement: PlanItem): RoutineTemplateRule {
        requireQuranRule(rule.placement)
        return rule.copy(items = update(rule.items, itemId, replacement))
    }

    fun updateItem(rule: ScheduledPlanRule, itemId: String, replacement: PlanItem): ScheduledPlanRule {
        requireQuranRule(rule.placement)
        return rule.copy(items = update(rule.items, itemId, replacement))
    }

    fun removeItem(rule: RoutineTemplateRule, itemId: String): RoutineTemplateRule {
        requireQuranRule(rule.placement)
        require(rule.items.any { it.id == itemId }) { "عنصر القرآن المطلوب غير موجود." }
        return rule.copy(items = rule.items.filterNot { it.id == itemId })
    }

    fun removeItem(rule: ScheduledPlanRule, itemId: String): ScheduledPlanRule {
        requireQuranRule(rule.placement)
        require(rule.items.any { it.id == itemId }) { "عنصر القرآن المطلوب غير موجود." }
        return rule.copy(items = rule.items.filterNot { it.id == itemId })
    }

    fun reorderItems(rule: RoutineTemplateRule, orderedIds: List<String>): RoutineTemplateRule {
        requireQuranRule(rule.placement)
        return rule.copy(items = reorder(rule.items, orderedIds))
    }

    fun reorderItems(rule: ScheduledPlanRule, orderedIds: List<String>): ScheduledPlanRule {
        requireQuranRule(rule.placement)
        return rule.copy(items = reorder(rule.items, orderedIds))
    }

    private fun update(items: List<PlanItem>, itemId: String, replacement: PlanItem): List<PlanItem> {
        requireQuranItem(replacement)
        require(replacement.id == itemId) { "تعديل العنصر لا يغيّر هويته الثابتة." }
        require(items.any { it.id == itemId }) { "عنصر القرآن المطلوب غير موجود." }
        return items.map { if (it.id == itemId) replacement.copy(completed = 0) else it }
    }

    private fun reorder(items: List<PlanItem>, orderedIds: List<String>): List<PlanItem> {
        require(orderedIds.size == items.size && orderedIds.toSet().size == orderedIds.size) {
            "الترتيب الجديد يجب أن يحتوي كل العناصر مرة واحدة."
        }
        val byId = items.associateBy { it.id }
        require(orderedIds.all { it in byId }) { "الترتيب يحتوي معرّف عنصر غير موجود." }
        return orderedIds.map { byId.getValue(it) }
    }

    private fun requireQuranRule(placement: PlanPlacement) {
        require(placement == PlanPlacement.QURAN) { "محرر القرآن لا يعدّل قاعدة في موضع آخر." }
    }

    private fun requireQuranItem(item: PlanItem) {
        require(item.axis == PlanAxis.QURAN && item.quranTarget != null) {
            "عنصر القرآن يحتاج محور القرآن وهدفًا موثوقًا من النوع والمرجع."
        }
    }
}
