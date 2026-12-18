package ai.bfb.azkar.data.dailyplan

import ai.bfb.azkar.domain.dailyplan.DailyPlanQuranRuleEditor
import ai.bfb.azkar.domain.dailyplan.PlanItem
import java.time.LocalDate
import java.time.LocalTime

/**
 * Persistence boundary for Quran-only V2 rule edits.
 * Every operation is serialized against day closure; V1 stores are never read or written.
 */
class DailyPlanQuranRuleRepository(
    private val ruleStore: DailyPlanRuleStore,
    private val closureStore: DailyPlanClosureStore
) {
    fun addOneTimeRule(ruleId: String, date: LocalDate, item: PlanItem): ai.bfb.azkar.domain.dailyplan.ScheduledPlanRule = run {
        requireValidScheduledTime(item)
        mutateOpenDate(date) { bundle ->
            val rule = DailyPlanQuranRuleEditor.createOneTimeRule(ruleId, date, item)
            bundle.copy(scheduledRules = bundle.scheduledRules + rule) to rule
        }

    }
    fun createRoutineRule(
        date: LocalDate,
        ruleId: String,
        item: PlanItem,
        recurrence: ai.bfb.azkar.domain.dailyplan.PlanRecurrence,
        activeUntil: LocalDate? = null
    ): ai.bfb.azkar.domain.dailyplan.RoutineTemplateRule = run {
        requireValidScheduledTime(item)
        mutateOpenDate(date) { bundle ->
            require(bundle.routines.none { it.id == ruleId }) { "معرّف قاعدة ورد القرآن مستخدم بالفعل." }
            val rule = DailyPlanQuranRuleEditor.createRoutineRule(
                ruleId = ruleId,
                activeFrom = date,
                item = item,
                recurrence = recurrence,
                activeUntil = activeUntil
            )
            bundle.copy(routines = bundle.routines + rule) to rule
        }

    }
    fun addToRoutine(date: LocalDate, ruleId: String, item: PlanItem): ai.bfb.azkar.domain.dailyplan.RoutineTemplateRule = run {
        requireValidScheduledTime(item)
        mutateOpenDate(date) { bundle ->
            val index = bundle.routines.indexOfFirst { it.id == ruleId }
            require(index >= 0) { "قاعدة ورد القرآن غير موجودة." }
            val updated = DailyPlanQuranRuleEditor.addItem(bundle.routines[index], item)
            bundle.copy(routines = bundle.routines.toMutableList().also { it[index] = updated }) to updated
        }

    }
    fun addToScheduledRule(date: LocalDate, ruleId: String, item: PlanItem): ai.bfb.azkar.domain.dailyplan.ScheduledPlanRule = run {
        requireValidScheduledTime(item)
        mutateOpenDate(date) { bundle ->
            val index = bundle.scheduledRules.indexOfFirst { it.id == ruleId }
            require(index >= 0) { "قاعدة القرآن المجدولة غير موجودة." }
            val updated = DailyPlanQuranRuleEditor.addItem(bundle.scheduledRules[index], item)
            bundle.copy(scheduledRules = bundle.scheduledRules.toMutableList().also { it[index] = updated }) to updated
        }

    }
    fun updateRoutineItem(date: LocalDate, ruleId: String, itemId: String, replacement: PlanItem): ai.bfb.azkar.domain.dailyplan.RoutineTemplateRule = run {
        requireValidScheduledTime(replacement)
        mutateOpenDate(date) { bundle ->
            val index = bundle.routines.indexOfFirst { it.id == ruleId }
            require(index >= 0) { "قاعدة ورد القرآن غير موجودة." }
            val updated = DailyPlanQuranRuleEditor.updateItem(bundle.routines[index], itemId, replacement)
            bundle.copy(routines = bundle.routines.toMutableList().also { it[index] = updated }) to updated
        }

    }
    fun updateScheduledItem(date: LocalDate, ruleId: String, itemId: String, replacement: PlanItem): ai.bfb.azkar.domain.dailyplan.ScheduledPlanRule = run {
        requireValidScheduledTime(replacement)
        mutateOpenDate(date) { bundle ->
            val index = bundle.scheduledRules.indexOfFirst { it.id == ruleId }
            require(index >= 0) { "قاعدة القرآن المجدولة غير موجودة." }
            val updated = DailyPlanQuranRuleEditor.updateItem(bundle.scheduledRules[index], itemId, replacement)
            bundle.copy(scheduledRules = bundle.scheduledRules.toMutableList().also { it[index] = updated }) to updated
        }

    }
    fun removeRoutineItem(date: LocalDate, ruleId: String, itemId: String): ai.bfb.azkar.domain.dailyplan.RoutineTemplateRule =
        mutateOpenDate(date) { bundle ->
            val index = bundle.routines.indexOfFirst { it.id == ruleId }
            require(index >= 0) { "قاعدة ورد القرآن غير موجودة." }
            val updated = DailyPlanQuranRuleEditor.removeItem(bundle.routines[index], itemId)
            bundle.copy(routines = bundle.routines.toMutableList().also { it[index] = updated }) to updated
        }

    fun removeScheduledItem(date: LocalDate, ruleId: String, itemId: String): ai.bfb.azkar.domain.dailyplan.ScheduledPlanRule =
        mutateOpenDate(date) { bundle ->
            val index = bundle.scheduledRules.indexOfFirst { it.id == ruleId }
            require(index >= 0) { "قاعدة القرآن المجدولة غير موجودة." }
            val updated = DailyPlanQuranRuleEditor.removeItem(bundle.scheduledRules[index], itemId)
            bundle.copy(scheduledRules = bundle.scheduledRules.toMutableList().also { it[index] = updated }) to updated
        }

    fun reorderRoutineItems(date: LocalDate, ruleId: String, orderedIds: List<String>): ai.bfb.azkar.domain.dailyplan.RoutineTemplateRule =
        mutateOpenDate(date) { bundle ->
            val index = bundle.routines.indexOfFirst { it.id == ruleId }
            require(index >= 0) { "قاعدة ورد القرآن غير موجودة." }
            val updated = DailyPlanQuranRuleEditor.reorderItems(bundle.routines[index], orderedIds)
            bundle.copy(routines = bundle.routines.toMutableList().also { it[index] = updated }) to updated
        }

    fun reorderScheduledItems(date: LocalDate, ruleId: String, orderedIds: List<String>): ai.bfb.azkar.domain.dailyplan.ScheduledPlanRule =
        mutateOpenDate(date) { bundle ->
            val index = bundle.scheduledRules.indexOfFirst { it.id == ruleId }
            require(index >= 0) { "قاعدة القرآن المجدولة غير موجودة." }
            val updated = DailyPlanQuranRuleEditor.reorderItems(bundle.scheduledRules[index], orderedIds)
            bundle.copy(scheduledRules = bundle.scheduledRules.toMutableList().also { it[index] = updated }) to updated
        }

    private fun requireValidScheduledTime(item: PlanItem) {
        require(item.scheduledAt == null || runCatching { LocalTime.parse(item.scheduledAt) }.isSuccess) {
            "وقت تنفيذ الورد القرآني غير صالح؛ استخدم صيغة HH:mm بنظام 24 ساعة."
        }
    }

    private fun <T> mutateOpenDate(date: LocalDate, operation: (DailyPlanRuleBundle) -> Pair<DailyPlanRuleBundle, T>): T =
        closureStore.withOpenDate(date) {
            val (updatedBundle, result) = operation(ruleStore.load())
            ruleStore.save(updatedBundle)
            result
        }

}
