package ai.bfb.azkar.data.dailyplan

import ai.bfb.azkar.domain.dailyplan.PlanAxis
import java.time.LocalDate

/**
 * V2 Adhkar rule maintenance. All edits are serialized with date closure.
 * Reordering is limited to peer Adhkar rules in the same placement; it never
 * changes canonical V11 content IDs or progress-ledger identities.
 */
class DailyPlanAdhkarRuleRepository(
    private val ruleStore: DailyPlanRuleStore,
    private val closureStore: DailyPlanClosureStore
) {
    fun updateItem(date: LocalDate, ruleId: String, itemId: String, replacement: ai.bfb.azkar.domain.dailyplan.PlanItem) =
        mutateOpenDate(date) { bundle ->
            require(replacement.axis == PlanAxis.ADHKAR && !replacement.canonicalContentId.isNullOrBlank() &&
                !replacement.sourcePlacementId.isNullOrBlank()) { "تعديل الذكر يحتاج سجل V11 وموضعًا أصليًا موثقًا." }
            val routineIndex = bundle.routines.indexOfFirst { it.id == ruleId }
            if (routineIndex >= 0) {
                val rule = bundle.routines[routineIndex]
                require(rule.items.any { it.id == itemId && it.axis == PlanAxis.ADHKAR }) { "موضع الذكر غير موجود." }
                val updated = rule.copy(items = rule.items.map {
                    if (it.id == itemId) replacement.copy(id = itemId, completed = 0) else it
                })
                bundle.copy(routines = bundle.routines.toMutableList().also { it[routineIndex] = updated }) to Unit
            } else {
                val index = bundle.scheduledRules.indexOfFirst { it.id == ruleId }
                require(index >= 0) { "قاعدة الذكر المجدولة غير موجودة." }
                val rule = bundle.scheduledRules[index]
                require(rule.items.any { it.id == itemId && it.axis == PlanAxis.ADHKAR }) { "موضع الذكر غير موجود." }
                val updated = rule.copy(items = rule.items.map {
                    if (it.id == itemId) replacement.copy(id = itemId, completed = 0) else it
                })
                bundle.copy(scheduledRules = bundle.scheduledRules.toMutableList().also { it[index] = updated }) to Unit
            }
        }

    fun moveRoutineItemOrRule(date: LocalDate, ruleId: String, itemId: String, direction: Int) =
        mutateOpenDate(date) { bundle ->
            require(direction == -1 || direction == 1)
            val index = bundle.routines.indexOfFirst { it.id == ruleId }
            require(index >= 0) { "قاعدة الذكر غير موجودة." }
            val current = bundle.routines[index]
            require(current.items.any { it.id == itemId }) { "عنصر الذكر غير موجود في القاعدة." }
            if (current.items.size > 1) {
                val itemIndex = current.items.indexOfFirst { it.id == itemId }
                val target = itemIndex + direction
                if (target !in current.items.indices) return@mutateOpenDate bundle to Unit
                val items = current.items.toMutableList()
                val moved = items.removeAt(itemIndex)
                items.add(target, moved)
                bundle.copy(routines = bundle.routines.toMutableList().also {
                    it[index] = current.copy(items = items)
                }) to Unit
            } else {
                val peers = bundle.routines.indices.filter { i ->
                    i != index && bundle.routines[i].placement == current.placement &&
                        bundle.routines[i].items.isNotEmpty() &&
                        bundle.routines[i].items.all { it.axis == PlanAxis.ADHKAR }
                }
                val target = peers.getOrNull(if (direction < 0) peers.indexOfLast { it < index } else peers.indexOfFirst { it > index })
                    ?: return@mutateOpenDate bundle to Unit
                val next = bundle.routines.toMutableList()
                val moved = next.removeAt(index)
                next.add(target, moved)
                bundle.copy(routines = next) to Unit
            }
        }

    fun moveScheduledItemOrRule(date: LocalDate, ruleId: String, itemId: String, direction: Int) =
        mutateOpenDate(date) { bundle ->
            require(direction == -1 || direction == 1)
            val index = bundle.scheduledRules.indexOfFirst { it.id == ruleId }
            require(index >= 0) { "قاعدة الذكر المجدولة غير موجودة." }
            val current = bundle.scheduledRules[index]
            require(current.items.any { it.id == itemId }) { "عنصر الذكر غير موجود في القاعدة." }
            if (current.items.size > 1) {
                val itemIndex = current.items.indexOfFirst { it.id == itemId }
                val target = itemIndex + direction
                if (target !in current.items.indices) return@mutateOpenDate bundle to Unit
                val items = current.items.toMutableList()
                val moved = items.removeAt(itemIndex)
                items.add(target, moved)
                bundle.copy(scheduledRules = bundle.scheduledRules.toMutableList().also {
                    it[index] = current.copy(items = items)
                }) to Unit
            } else {
                val peers = bundle.scheduledRules.indices.filter { i ->
                    i != index && bundle.scheduledRules[i].placement == current.placement &&
                        bundle.scheduledRules[i].items.isNotEmpty() &&
                        bundle.scheduledRules[i].items.all { it.axis == PlanAxis.ADHKAR }
                }
                val peerIndex = if (direction < 0) peers.indexOfFirst { it < index } else peers.indexOfFirst { it > index }
                val target = peers.getOrNull(peerIndex) ?: return@mutateOpenDate bundle to Unit
                val next = bundle.scheduledRules.toMutableList()
                val moved = next.removeAt(index)
                next.add(target, moved)
                bundle.copy(scheduledRules = next) to Unit
            }
        }

    fun removeRoutineItem(date: LocalDate, ruleId: String, itemId: String) =
        mutateOpenDate(date) { bundle ->
            val index = bundle.routines.indexOfFirst { it.id == ruleId }
            require(index >= 0) { "قاعدة الذكر غير موجودة." }
            val rule = bundle.routines[index]
            require(rule.items.any { it.id == itemId }) { "عنصر الذكر غير موجود في القاعدة." }
            val items = rule.items.filterNot { it.id == itemId }
            val next = bundle.routines.toMutableList()
            if (items.isEmpty()) next.removeAt(index) else next[index] = rule.copy(items = items)
            bundle.copy(routines = next) to Unit
        }

    fun removeScheduledItem(date: LocalDate, ruleId: String, itemId: String) =
        mutateOpenDate(date) { bundle ->
            val index = bundle.scheduledRules.indexOfFirst { it.id == ruleId }
            require(index >= 0) { "قاعدة الذكر المجدولة غير موجودة." }
            val rule = bundle.scheduledRules[index]
            require(rule.items.any { it.id == itemId }) { "عنصر الذكر غير موجود في القاعدة." }
            val items = rule.items.filterNot { it.id == itemId }
            val next = bundle.scheduledRules.toMutableList()
            if (items.isEmpty()) next.removeAt(index) else next[index] = rule.copy(items = items)
            bundle.copy(scheduledRules = next) to Unit
        }

    private fun <T> mutateOpenDate(
        date: LocalDate,
        operation: (DailyPlanRuleBundle) -> Pair<DailyPlanRuleBundle, T>
    ): T = closureStore.withOpenDate(date) {
        val original = ruleStore.load()
        val (updated, result) = operation(original)
        if (updated != original) ruleStore.save(updated)
        result
    }
}
