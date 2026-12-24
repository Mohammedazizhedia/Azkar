package ai.bfb.azkar.data.dailyplan

import ai.bfb.azkar.domain.dailyplan.PlanAxis
import java.time.LocalDate

/**
 * Maintenance operations for user-authored Prayer goals in V2.
 * Default prayer routine rows are deliberately excluded from these operations.
 * Every mutation is serialized with closure and preserves the source rule/item IDs.
 */
class DailyPlanPrayerGoalRuleRepository(
    private val ruleStore: DailyPlanRuleStore,
    private val closureStore: DailyPlanClosureStore
) {
    fun updateItem(date: LocalDate, ruleId: String, itemId: String, replacement: ai.bfb.azkar.domain.dailyplan.PlanItem) =
        mutateOpenDate(date) { bundle ->
            require(replacement.axis == PlanAxis.PRAYER && replacement.prayerGoal != null) {
                "تعديل أهداف الصلاة يقبل أهداف الصلاة الخاصة فقط."
            }
            val index = bundle.routines.indexOfFirst { it.id == ruleId }
            if (index >= 0) {
                val rule = bundle.routines[index]
                require(rule.items.any { it.id == itemId && it.prayerGoal != null }) {
                    "هدف الصلاة غير موجود أو تابع للمهام الافتراضية."
                }
                val updated = rule.copy(items = rule.items.map { if (it.id == itemId) replacement.copy(id = itemId, completed = 0) else it })
                bundle.copy(routines = bundle.routines.toMutableList().also { it[index] = updated }) to Unit
            } else {
                val scheduledIndex = bundle.scheduledRules.indexOfFirst { it.id == ruleId }
                require(scheduledIndex >= 0) { "قاعدة هدف الصلاة غير موجودة." }
                val rule = bundle.scheduledRules[scheduledIndex]
                require(rule.items.any { it.id == itemId && it.prayerGoal != null }) {
                    "هدف الصلاة غير موجود أو تابع للمهام الافتراضية."
                }
                val updated = rule.copy(items = rule.items.map { if (it.id == itemId) replacement.copy(id = itemId, completed = 0) else it })
                bundle.copy(scheduledRules = bundle.scheduledRules.toMutableList().also { it[scheduledIndex] = updated }) to Unit
            }
        }

    fun removeItem(date: LocalDate, ruleId: String, itemId: String) = mutateOpenDate(date) { bundle ->
        val routineIndex = bundle.routines.indexOfFirst { it.id == ruleId }
        if (routineIndex >= 0) {
            val rule = bundle.routines[routineIndex]
            require(rule.items.any { it.id == itemId && it.prayerGoal != null }) {
                "لا يمكن حذف مهام الصلاة الافتراضية أو هدف غير موجود."
            }
            val items = rule.items.filterNot { it.id == itemId }
            val rules = bundle.routines.toMutableList()
            if (items.isEmpty()) rules.removeAt(routineIndex) else rules[routineIndex] = rule.copy(items = items)
            bundle.copy(routines = rules) to Unit
        } else {
            val index = bundle.scheduledRules.indexOfFirst { it.id == ruleId }
            require(index >= 0) { "قاعدة هدف الصلاة غير موجودة." }
            val rule = bundle.scheduledRules[index]
            require(rule.items.any { it.id == itemId && it.prayerGoal != null }) {
                "لا يمكن حذف مهام الصلاة الافتراضية أو هدف غير موجود."
            }
            val items = rule.items.filterNot { it.id == itemId }
            val rules = bundle.scheduledRules.toMutableList()
            if (items.isEmpty()) rules.removeAt(index) else rules[index] = rule.copy(items = items)
            bundle.copy(scheduledRules = rules) to Unit
        }
    }

    /** Reorders only user-authored prayer-goal peer rules; built-in prayer rows are never included. */
    fun reorderRoutineRules(date: LocalDate, orderedRuleIds: List<String>) = mutateOpenDate(date) { bundle ->
        val selected = bundle.routines.filter { rule ->
            rule.id in orderedRuleIds && rule.placement == bundle.routines.firstOrNull { it.id == orderedRuleIds.firstOrNull() }?.placement &&
                rule.items.isNotEmpty() && rule.items.all { it.axis == PlanAxis.PRAYER && it.prayerGoal != null }
        }
        require(orderedRuleIds.isNotEmpty() && selected.size == orderedRuleIds.size && orderedRuleIds.distinct().size == orderedRuleIds.size) {
            "قائمة أهداف الصلاة المراد ترتيبها غير صالحة."
        }
        val placement = selected.first().placement
        val peers = bundle.routines.filter { rule ->
            rule.placement == placement && rule.items.isNotEmpty() &&
                rule.items.all { it.axis == PlanAxis.PRAYER && it.prayerGoal != null }
        }
        require(peers.map { it.id }.toSet() == orderedRuleIds.toSet()) { "يجب ترتيب أهداف الصلاة من نفس المجموعة فقط." }
        val byId = peers.associateBy { it.id }
        var index = 0
        bundle.copy(routines = bundle.routines.map { if (it.id in orderedRuleIds) byId.getValue(orderedRuleIds[index++]) else it }) to Unit
    }

    fun reorderScheduledRules(date: LocalDate, orderedRuleIds: List<String>) = mutateOpenDate(date) { bundle ->
        val selected = bundle.scheduledRules.filter { rule ->
            rule.id in orderedRuleIds && rule.items.isNotEmpty() &&
                rule.items.all { it.axis == PlanAxis.PRAYER && it.prayerGoal != null }
        }
        require(orderedRuleIds.isNotEmpty() && selected.size == orderedRuleIds.size && orderedRuleIds.distinct().size == orderedRuleIds.size) {
            "قائمة أهداف الصلاة المجدولة المراد ترتيبها غير صالحة."
        }
        val placement = selected.first().placement
        val peers = bundle.scheduledRules.filter { rule ->
            rule.placement == placement && rule.items.isNotEmpty() &&
                rule.items.all { it.axis == PlanAxis.PRAYER && it.prayerGoal != null }
        }
        require(peers.map { it.id }.toSet() == orderedRuleIds.toSet()) { "يجب ترتيب أهداف الصلاة المجدولة من نفس المجموعة فقط." }
        val byId = peers.associateBy { it.id }
        var index = 0
        bundle.copy(scheduledRules = bundle.scheduledRules.map { if (it.id in orderedRuleIds) byId.getValue(orderedRuleIds[index++]) else it }) to Unit
    }

    /** Moves a user goal among prayer-goal peers only; built-in prayers keep their own order. */
    fun moveItem(date: LocalDate, ruleId: String, itemId: String, direction: Int) = mutateOpenDate(date) { bundle ->
        require(direction == -1 || direction == 1)
        val routinesIndex = bundle.routines.indexOfFirst { it.id == ruleId }
        if (routinesIndex >= 0) {
            val rule = bundle.routines[routinesIndex]
            require(rule.items.any { it.id == itemId && it.prayerGoal != null }) { "هدف الصلاة غير موجود." }
            val peers = bundle.routines.indices.filter { i ->
                i != routinesIndex && bundle.routines[i].placement == rule.placement &&
                    bundle.routines[i].items.isNotEmpty() && bundle.routines[i].items.all { it.prayerGoal != null }
            }
            val target = if (direction < 0) peers.lastOrNull { it < routinesIndex } else peers.firstOrNull { it > routinesIndex }
            if (target == null) bundle to Unit else {
                val next = bundle.routines.toMutableList()
                val moved = next.removeAt(routinesIndex)
                next.add(target, moved)
                bundle.copy(routines = next) to Unit
            }
        } else {
            val index = bundle.scheduledRules.indexOfFirst { it.id == ruleId }
            require(index >= 0) { "قاعدة هدف الصلاة غير موجودة." }
            val rule = bundle.scheduledRules[index]
            require(rule.items.any { it.id == itemId && it.prayerGoal != null }) { "هدف الصلاة غير موجود." }
            val peers = bundle.scheduledRules.indices.filter { i ->
                i != index && bundle.scheduledRules[i].placement == rule.placement &&
                    bundle.scheduledRules[i].items.isNotEmpty() && bundle.scheduledRules[i].items.all { it.prayerGoal != null }
            }
            val target = if (direction < 0) peers.lastOrNull { it < index } else peers.firstOrNull { it > index }
            if (target == null) bundle to Unit else {
                val next = bundle.scheduledRules.toMutableList()
                val moved = next.removeAt(index)
                next.add(target, moved)
                bundle.copy(scheduledRules = next) to Unit
            }
        }
    }

    private fun <T> mutateOpenDate(date: LocalDate, operation: (DailyPlanRuleBundle) -> Pair<DailyPlanRuleBundle, T>): T =
        closureStore.withOpenDate(date) {
            val original = ruleStore.load()
            val (updated, result) = operation(original)
            if (updated != original) ruleStore.save(updated)
            result
        }
}
