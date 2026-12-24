package ai.bfb.azkar.data.dailyplan

import ai.bfb.azkar.domain.dailyplan.PlanAxis
import ai.bfb.azkar.domain.dailyplan.PlanPlacement
import ai.bfb.azkar.domain.dailyplan.PlanRecurrence
import java.time.LocalDate
import java.util.UUID

/**
 * V2 Adhkar rule maintenance. All edits are serialized with date closure.
 * Reordering is limited to peer Adhkar rules in the same placement; it never
 * changes canonical V11 content IDs or progress-ledger identities.
 */
class DailyPlanAdhkarRuleRepository(
    private val ruleStore: DailyPlanRuleStore,
    private val closureStore: DailyPlanClosureStore
) {
    fun updateItem(
        date: LocalDate,
        ruleId: String,
        itemId: String,
        replacement: ai.bfb.azkar.domain.dailyplan.PlanItem,
        newPlacement: PlanPlacement? = null,
        newRecurrence: PlanRecurrence? = null,
        newActiveUntil: LocalDate? = null,
        updateSchedule: Boolean = false
    ) = mutateOpenDate(date) { bundle ->
        require(replacement.axis == PlanAxis.ADHKAR && !replacement.canonicalContentId.isNullOrBlank() &&
            !replacement.sourcePlacementId.isNullOrBlank()) { "تعديل الذكر يحتاج سجل V11 وموضعًا أصليًا موثقًا." }

        fun validatePlacement(placement: PlanPlacement) {
            require(placement in setOf(
                PlanPlacement.MORNING,
                PlanPlacement.EVENING,
                PlanPlacement.THROUGHOUT_DAY,
                PlanPlacement.UNSPECIFIED
            )) { "موضع الذكر يجب أن يكون صباحًا أو مساءً أو خلال اليوم أو بدون فترة محددة." }
        }

        val routineIndex = bundle.routines.indexOfFirst { it.id == ruleId }
        if (routineIndex >= 0) {
            val rule = bundle.routines[routineIndex]
            val existingItem = rule.items.firstOrNull { it.id == itemId && it.axis == PlanAxis.ADHKAR }
                ?: error("موضع الذكر غير موجود.")
            val targetPlacement = newPlacement ?: rule.placement
            validatePlacement(targetPlacement)
            val updatedItem = replacement.copy(id = itemId, completed = existingItem.completed)
            val next = bundle.routines.toMutableList()
            if ((targetPlacement == rule.placement && !updateSchedule) || rule.items.size == 1) {
                next[routineIndex] = rule.copy(
                    placement = targetPlacement,
                    revision = rule.revision + 1,
                    recurrence = if (updateSchedule) newRecurrence ?: rule.recurrence else rule.recurrence,
                    activeUntil = if (updateSchedule) newActiveUntil else rule.activeUntil,
                    items = rule.items.map { if (it.id == itemId) updatedItem else it }
                )
            } else {
                val remainingItems = rule.items.filterNot { it.id == itemId }
                next[routineIndex] = rule.copy(revision = rule.revision + 1, items = remainingItems)
                next.add(
                    routineIndex + 1,
                    rule.copy(
                        id = UUID.randomUUID().toString(),
                        revision = 1,
                        placement = targetPlacement,
                        recurrence = if (updateSchedule) newRecurrence ?: rule.recurrence else rule.recurrence,
                        activeUntil = if (updateSchedule) newActiveUntil else rule.activeUntil,
                        items = listOf(updatedItem)
                    )
                )
            }
            bundle.copy(routines = next) to Unit
        } else {
            val index = bundle.scheduledRules.indexOfFirst { it.id == ruleId }
            require(index >= 0) { "قاعدة الذكر المجدولة غير موجودة." }
            val rule = bundle.scheduledRules[index]
            val existingItem = rule.items.firstOrNull { it.id == itemId && it.axis == PlanAxis.ADHKAR }
                ?: error("موضع الذكر غير موجود.")
            val targetPlacement = newPlacement ?: rule.placement
            validatePlacement(targetPlacement)
            val updatedItem = replacement.copy(id = itemId, completed = existingItem.completed)
            val next = bundle.scheduledRules.toMutableList()
            if ((targetPlacement == rule.placement && !updateSchedule) || rule.items.size == 1) {
                next[index] = rule.copy(
                    placement = targetPlacement,
                    recurrence = if (updateSchedule) newRecurrence ?: rule.recurrence else rule.recurrence,
                    activeUntil = if (updateSchedule) newActiveUntil else rule.activeUntil,
                    items = rule.items.map { if (it.id == itemId) updatedItem else it }
                )
            } else {
                val remainingItems = rule.items.filterNot { it.id == itemId }
                next[index] = rule.copy(items = remainingItems)
                next.add(
                    index + 1,
                    rule.copy(
                        id = UUID.randomUUID().toString(),
                        placement = targetPlacement,
                        recurrence = if (updateSchedule) newRecurrence ?: rule.recurrence else rule.recurrence,
                        activeUntil = if (updateSchedule) newActiveUntil else rule.activeUntil,
                        items = listOf(updatedItem)
                    )
                )
            }
            bundle.copy(scheduledRules = next) to Unit
        }
    }

    fun updateGroupLink(
        date: LocalDate,
        ruleId: String,
        itemId: String,
        replacement: ai.bfb.azkar.domain.dailyplan.PlanItem,
        newPlacement: PlanPlacement? = null,
        newRecurrence: PlanRecurrence? = null,
        newActiveUntil: LocalDate? = null,
        updateSchedule: Boolean = false
    ) = mutateOpenDate(date) { bundle ->
        require(replacement.axis == PlanAxis.ADHKAR &&
            !replacement.adhkarGroupId.isNullOrBlank() &&
            replacement.canonicalContentId == null &&
            replacement.sourcePlacementId == null
        ) { "رابط المجموعة يحتاج معرّف مجموعة فقط دون نسخ محتوياتها." }
        val routineIndex = bundle.routines.indexOfFirst { rule ->
            rule.id == ruleId && rule.items.any { it.id == itemId }
        }
        if (routineIndex >= 0) {
            val rule = bundle.routines[routineIndex]
            val existing = rule.items.single { it.id == itemId }
            val updated = replacement.copy(id = itemId, completed = existing.completed)
            val next = bundle.routines.toMutableList()
            val targetPlacement = newPlacement ?: rule.placement
            if ((targetPlacement == rule.placement && !updateSchedule) || rule.items.size == 1) {
                next[routineIndex] = rule.copy(
                    revision = rule.revision + 1,
                    placement = targetPlacement,
                    recurrence = if (updateSchedule) newRecurrence ?: rule.recurrence else rule.recurrence,
                    activeUntil = if (updateSchedule) newActiveUntil else rule.activeUntil,
                    items = rule.items.map { if (it.id == itemId) updated else it }
                )
            } else {
                next[routineIndex] = rule.copy(
                    revision = rule.revision + 1,
                    items = rule.items.filterNot { it.id == itemId }
                )
                next.add(routineIndex + 1, rule.copy(
                    id = UUID.randomUUID().toString(),
                    revision = 1,
                    placement = targetPlacement,
                    recurrence = if (updateSchedule) newRecurrence ?: rule.recurrence else rule.recurrence,
                    activeUntil = if (updateSchedule) newActiveUntil else rule.activeUntil,
                    items = listOf(updated)
                ))
            }
            bundle.copy(routines = next) to Unit
        } else {
            val scheduledIndex = bundle.scheduledRules.indexOfFirst { rule ->
                rule.id == ruleId && rule.items.any { it.id == itemId }
            }
            require(scheduledIndex >= 0) { "رابط المجموعة غير موجود في قاعدة الخطة." }
            val rule = bundle.scheduledRules[scheduledIndex]
            val existing = rule.items.single { it.id == itemId }
            val updated = replacement.copy(id = itemId, completed = existing.completed)
            val next = bundle.scheduledRules.toMutableList()
            val targetPlacement = newPlacement ?: rule.placement
            if ((targetPlacement == rule.placement && !updateSchedule) || rule.items.size == 1) {
                next[scheduledIndex] = rule.copy(
                    placement = targetPlacement,
                    recurrence = if (updateSchedule) newRecurrence ?: rule.recurrence else rule.recurrence,
                    activeUntil = if (updateSchedule) newActiveUntil else rule.activeUntil,
                    items = rule.items.map { if (it.id == itemId) updated else it }
                )
            } else {
                next[scheduledIndex] = rule.copy(items = rule.items.filterNot { it.id == itemId })
                next.add(scheduledIndex + 1, rule.copy(
                    id = UUID.randomUUID().toString(),
                    placement = targetPlacement,
                    recurrence = if (updateSchedule) newRecurrence ?: rule.recurrence else rule.recurrence,
                    activeUntil = if (updateSchedule) newActiveUntil else rule.activeUntil,
                    items = listOf(updated)
                ))
            }
            bundle.copy(scheduledRules = next) to Unit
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

    fun reorderRoutineItemOrRule(
        date: LocalDate,
        sourceRuleId: String,
        sourceItemId: String,
        targetRuleId: String,
        targetItemId: String
    ) = mutateOpenDate(date) { bundle ->
        if (sourceRuleId == targetRuleId && sourceItemId == targetItemId) return@mutateOpenDate bundle to Unit
        val sourceIndex = bundle.routines.indexOfFirst { it.id == sourceRuleId }
        val targetIndex = bundle.routines.indexOfFirst { it.id == targetRuleId }
        require(sourceIndex >= 0 && targetIndex >= 0) { "قاعدة الذكر المصدر أو الهدف غير موجودة." }
        val source = bundle.routines[sourceIndex]
        val target = bundle.routines[targetIndex]
        require(source.placement == target.placement) { "لا يمكن إعادة الترتيب بين فترتين مختلفتين." }
        require(source.items.isNotEmpty() && source.items.all { it.axis == PlanAxis.ADHKAR }) { "المصدر ليس مجموعة أذكار قابلة للترتيب." }
        require(target.items.isNotEmpty() && target.items.all { it.axis == PlanAxis.ADHKAR }) { "الهدف ليس مجموعة أذكار قابلة للترتيب." }
        require(source.items.any { it.id == sourceItemId } && target.items.any { it.id == targetItemId }) {
            "عنصر الذكر المصدر أو الهدف غير موجود."
        }
        if (sourceRuleId == targetRuleId) {
            val items = source.items.toMutableList()
            val from = items.indexOfFirst { it.id == sourceItemId }
            val moving = items.removeAt(from)
            val targetAfterRemoval = items.indexOfFirst { it.id == targetItemId }
            require(targetAfterRemoval >= 0) { "عنصر الهدف غير موجود بعد بدء إعادة الترتيب." }
            items.add(targetAfterRemoval, moving)
            bundle.copy(routines = bundle.routines.toMutableList().also {
                it[sourceIndex] = source.copy(items = items)
            }) to Unit
        } else {
            require(source.items.size == 1 && target.items.size == 1) {
                "لا يمكن فصل عنصر من قاعدة متعددة العناصر أثناء إعادة الترتيب."
            }
            val next = bundle.routines.toMutableList()
            val moving = next.removeAt(sourceIndex)
            val targetAfterRemoval = next.indexOfFirst { it.id == targetRuleId }
            require(targetAfterRemoval >= 0)
            next.add(targetAfterRemoval, moving)
            bundle.copy(routines = next) to Unit
        }
    }

    fun reorderScheduledItemOrRule(
        date: LocalDate,
        sourceRuleId: String,
        sourceItemId: String,
        targetRuleId: String,
        targetItemId: String
    ) = mutateOpenDate(date) { bundle ->
        if (sourceRuleId == targetRuleId && sourceItemId == targetItemId) return@mutateOpenDate bundle to Unit
        val sourceIndex = bundle.scheduledRules.indexOfFirst { it.id == sourceRuleId }
        val targetIndex = bundle.scheduledRules.indexOfFirst { it.id == targetRuleId }
        require(sourceIndex >= 0 && targetIndex >= 0) { "قاعدة الذكر المصدر أو الهدف غير موجودة." }
        val source = bundle.scheduledRules[sourceIndex]
        val target = bundle.scheduledRules[targetIndex]
        require(source.placement == target.placement) { "لا يمكن إعادة الترتيب بين فترتين مختلفتين." }
        require(source.items.isNotEmpty() && source.items.all { it.axis == PlanAxis.ADHKAR }) { "المصدر ليس مجموعة أذكار قابلة للترتيب." }
        require(target.items.isNotEmpty() && target.items.all { it.axis == PlanAxis.ADHKAR }) { "الهدف ليس مجموعة أذكار قابلة للترتيب." }
        require(source.items.any { it.id == sourceItemId } && target.items.any { it.id == targetItemId }) {
            "عنصر الذكر المصدر أو الهدف غير موجود."
        }
        if (sourceRuleId == targetRuleId) {
            val items = source.items.toMutableList()
            val from = items.indexOfFirst { it.id == sourceItemId }
            val moving = items.removeAt(from)
            val targetAfterRemoval = items.indexOfFirst { it.id == targetItemId }
            require(targetAfterRemoval >= 0) { "عنصر الهدف غير موجود بعد بدء إعادة الترتيب." }
            items.add(targetAfterRemoval, moving)
            bundle.copy(scheduledRules = bundle.scheduledRules.toMutableList().also {
                it[sourceIndex] = source.copy(items = items)
            }) to Unit
        } else {
            require(source.items.size == 1 && target.items.size == 1) {
                "لا يمكن فصل عنصر من قاعدة متعددة العناصر أثناء إعادة الترتيب."
            }
            val next = bundle.scheduledRules.toMutableList()
            val moving = next.removeAt(sourceIndex)
            val targetAfterRemoval = next.indexOfFirst { it.id == targetRuleId }
            require(targetAfterRemoval >= 0)
            next.add(targetAfterRemoval, moving)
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
