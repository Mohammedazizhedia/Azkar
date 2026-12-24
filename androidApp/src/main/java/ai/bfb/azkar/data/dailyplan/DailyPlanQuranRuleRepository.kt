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
            val next = bundle.routines.toMutableList()
            if (updated.items.isEmpty()) next.removeAt(index) else next[index] = updated
            bundle.copy(routines = next) to updated
        }

    fun removeScheduledItem(date: LocalDate, ruleId: String, itemId: String): ai.bfb.azkar.domain.dailyplan.ScheduledPlanRule =
        mutateOpenDate(date) { bundle ->
            val index = bundle.scheduledRules.indexOfFirst { it.id == ruleId }
            require(index >= 0) { "قاعدة القرآن المجدولة غير موجودة." }
            val updated = DailyPlanQuranRuleEditor.removeItem(bundle.scheduledRules[index], itemId)
            val next = bundle.scheduledRules.toMutableList()
            if (updated.items.isEmpty()) next.removeAt(index) else next[index] = updated
            bundle.copy(scheduledRules = next) to updated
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

    /** Reorders Quran-only peer rules while preserving the slots occupied by other axes. */
    fun reorderRoutineRules(date: LocalDate, orderedRuleIds: List<String>) = mutateOpenDate(date) { bundle ->
        val selected = bundle.routines.filter { rule ->
            rule.id in orderedRuleIds && rule.placement == ai.bfb.azkar.domain.dailyplan.PlanPlacement.QURAN &&
                rule.items.isNotEmpty() && rule.items.all { it.axis == ai.bfb.azkar.domain.dailyplan.PlanAxis.QURAN }
        }
        require(selected.size == orderedRuleIds.size && orderedRuleIds.distinct().size == orderedRuleIds.size) {
            "قائمة أوراد القرآن المراد ترتيبها غير صالحة."
        }
        val peers = bundle.routines.filter { rule ->
            rule.placement == selected.firstOrNull()?.placement &&
                rule.items.isNotEmpty() && rule.items.all { it.axis == ai.bfb.azkar.domain.dailyplan.PlanAxis.QURAN }
        }
        require(peers.map { it.id }.toSet() == orderedRuleIds.toSet()) {
            "يجب ترتيب أوراد القرآن من نفس المجموعة فقط."
        }
        val byId = peers.associateBy { it.id }
        var nextIndex = 0
        val next = bundle.routines.map { rule ->
            if (rule.id in orderedRuleIds) byId.getValue(orderedRuleIds[nextIndex++]) else rule
        }
        bundle.copy(routines = next) to Unit
    }

    fun reorderScheduledRules(date: LocalDate, orderedRuleIds: List<String>) = mutateOpenDate(date) { bundle ->
        val selected = bundle.scheduledRules.filter { rule ->
            rule.id in orderedRuleIds && rule.placement == ai.bfb.azkar.domain.dailyplan.PlanPlacement.QURAN &&
                rule.items.isNotEmpty() && rule.items.all { it.axis == ai.bfb.azkar.domain.dailyplan.PlanAxis.QURAN }
        }
        require(selected.size == orderedRuleIds.size && orderedRuleIds.distinct().size == orderedRuleIds.size) {
            "قائمة أوراد القرآن المجدولة المراد ترتيبها غير صالحة."
        }
        val peers = bundle.scheduledRules.filter { rule ->
            rule.placement == selected.firstOrNull()?.placement &&
                rule.items.isNotEmpty() && rule.items.all { it.axis == ai.bfb.azkar.domain.dailyplan.PlanAxis.QURAN }
        }
        require(peers.map { it.id }.toSet() == orderedRuleIds.toSet()) {
            "يجب ترتيب أوراد القرآن المجدولة من نفس المجموعة فقط."
        }
        val byId = peers.associateBy { it.id }
        var nextIndex = 0
        val next = bundle.scheduledRules.map { rule ->
            if (rule.id in orderedRuleIds) byId.getValue(orderedRuleIds[nextIndex++]) else rule
        }
        bundle.copy(scheduledRules = next) to Unit
    }

    /** Moves an item inside a multi-item rule, or moves a single-item rule among Quran peers. */
    fun moveRoutineItemOrRule(date: LocalDate, ruleId: String, itemId: String, direction: Int) {
        require(direction == -1 || direction == 1)
        mutateOpenDate(date) { bundle ->
            val index = bundle.routines.indexOfFirst { it.id == ruleId }
            require(index >= 0) { "قاعدة ورد القرآن غير موجودة." }
            val current = bundle.routines[index]
            require(current.placement == ai.bfb.azkar.domain.dailyplan.PlanPlacement.QURAN &&
                current.items.all { it.axis == ai.bfb.azkar.domain.dailyplan.PlanAxis.QURAN })
            if (current.items.size > 1) {
                val itemIndex = current.items.indexOfFirst { it.id == itemId }
                require(itemIndex >= 0) { "عنصر القرآن المطلوب غير موجود." }
                val target = itemIndex + direction
                if (target !in current.items.indices) bundle to Unit else {
                    val ordered = current.items.map { it.id }.toMutableList()
                    java.util.Collections.swap(ordered, itemIndex, target)
                    val updated = DailyPlanQuranRuleEditor.reorderItems(current, ordered)
                    bundle.copy(routines = bundle.routines.toMutableList().also { it[index] = updated }) to Unit
                }
            } else {
                moveRoutineRuleWithinBundle(bundle, index, direction)
            }
        }
    }

    fun moveScheduledItemOrRule(date: LocalDate, ruleId: String, itemId: String, direction: Int) {
        require(direction == -1 || direction == 1)
        mutateOpenDate(date) { bundle ->
            val index = bundle.scheduledRules.indexOfFirst { it.id == ruleId }
            require(index >= 0) { "قاعدة القرآن المجدولة غير موجودة." }
            val current = bundle.scheduledRules[index]
            require(current.placement == ai.bfb.azkar.domain.dailyplan.PlanPlacement.QURAN &&
                current.items.all { it.axis == ai.bfb.azkar.domain.dailyplan.PlanAxis.QURAN })
            if (current.items.size > 1) {
                val itemIndex = current.items.indexOfFirst { it.id == itemId }
                require(itemIndex >= 0) { "عنصر القرآن المطلوب غير موجود." }
                val target = itemIndex + direction
                if (target !in current.items.indices) bundle to Unit else {
                    val ordered = current.items.map { it.id }.toMutableList()
                    java.util.Collections.swap(ordered, itemIndex, target)
                    val updated = DailyPlanQuranRuleEditor.reorderItems(current, ordered)
                    bundle.copy(scheduledRules = bundle.scheduledRules.toMutableList().also { it[index] = updated }) to Unit
                }
            } else {
                moveScheduledRuleWithinBundle(bundle, index, direction)
            }
        }
    }

    private fun moveRoutineRuleWithinBundle(bundle: DailyPlanRuleBundle, index: Int, direction: Int): Pair<DailyPlanRuleBundle, Unit> {
        val current = bundle.routines[index]
        val peers = bundle.routines.indices.filter { i ->
            i != index && bundle.routines[i].placement == current.placement &&
                bundle.routines[i].items.isNotEmpty() &&
                bundle.routines[i].items.all { it.axis == ai.bfb.azkar.domain.dailyplan.PlanAxis.QURAN }
        }
        val target = if (direction < 0) peers.lastOrNull { it < index } else peers.firstOrNull { it > index }
        if (target == null) return bundle to Unit
        val next = bundle.routines.toMutableList()
        val moved = next.removeAt(index)
        next.add(target, moved)
        return bundle.copy(routines = next) to Unit
    }

    private fun moveScheduledRuleWithinBundle(bundle: DailyPlanRuleBundle, index: Int, direction: Int): Pair<DailyPlanRuleBundle, Unit> {
        val current = bundle.scheduledRules[index]
        val peers = bundle.scheduledRules.indices.filter { i ->
            i != index && bundle.scheduledRules[i].placement == current.placement &&
                bundle.scheduledRules[i].items.isNotEmpty() &&
                bundle.scheduledRules[i].items.all { it.axis == ai.bfb.azkar.domain.dailyplan.PlanAxis.QURAN }
        }
        val target = if (direction < 0) peers.lastOrNull { it < index } else peers.firstOrNull { it > index }
        if (target == null) return bundle to Unit
        val next = bundle.scheduledRules.toMutableList()
        val moved = next.removeAt(index)
        next.add(target, moved)
        return bundle.copy(scheduledRules = next) to Unit
    }

    /** Removes a complete Quran rule without touching date-scoped reading progress. */
    fun removeRoutineRule(date: LocalDate, ruleId: String) {
        mutateOpenDate(date) { bundle ->
            val rule = bundle.routines.firstOrNull { it.id == ruleId }
                ?: throw IllegalArgumentException("قاعدة ورد القرآن غير موجودة.")
            require(rule.placement == ai.bfb.azkar.domain.dailyplan.PlanPlacement.QURAN && rule.items.isNotEmpty() && rule.items.all { it.axis == ai.bfb.azkar.domain.dailyplan.PlanAxis.QURAN }) {
                "لا يمكن حذف قاعدة تحتوي محاور أخرى."
            }
            bundle.copy(routines = bundle.routines.filterNot { it.id == ruleId }) to Unit
        }
    }

    fun removeScheduledRule(date: LocalDate, ruleId: String) {
        mutateOpenDate(date) { bundle ->
            val rule = bundle.scheduledRules.firstOrNull { it.id == ruleId }
                ?: throw IllegalArgumentException("قاعدة القرآن المجدولة غير موجودة.")
            require(rule.items.isNotEmpty() && rule.items.all { it.axis == ai.bfb.azkar.domain.dailyplan.PlanAxis.QURAN }) {
                "لا يمكن حذف قاعدة تحتوي محاور أخرى."
            }
            bundle.copy(scheduledRules = bundle.scheduledRules.filterNot { it.id == ruleId }) to Unit
        }
    }

    /** Moves a Quran rule one position among Quran rules of the same placement. */
    fun moveRoutineRule(date: LocalDate, ruleId: String, direction: Int) {
        require(direction == -1 || direction == 1)
        mutateOpenDate(date) { bundle ->
            val index = bundle.routines.indexOfFirst { it.id == ruleId }
            require(index >= 0) { "قاعدة ورد القرآن غير موجودة." }
            val current = bundle.routines[index]
            require(current.placement == ai.bfb.azkar.domain.dailyplan.PlanPlacement.QURAN && current.items.all { it.axis == ai.bfb.azkar.domain.dailyplan.PlanAxis.QURAN })
            val peers = bundle.routines.indices.filter { i ->
                i != index && bundle.routines[i].placement == current.placement &&
                    bundle.routines[i].items.isNotEmpty() &&
                    bundle.routines[i].items.all { it.axis == ai.bfb.azkar.domain.dailyplan.PlanAxis.QURAN }
            }
            val target = if (direction < 0) peers.lastOrNull { it < index } else peers.firstOrNull { it > index }
            if (target == null) bundle to Unit else {
                val next = bundle.routines.toMutableList()
                val moved = next.removeAt(index)
                next.add(target, moved)
                bundle.copy(routines = next) to Unit
            }
        }
    }

    fun moveScheduledRule(date: LocalDate, ruleId: String, direction: Int) {
        require(direction == -1 || direction == 1)
        mutateOpenDate(date) { bundle ->
            val index = bundle.scheduledRules.indexOfFirst { it.id == ruleId }
            require(index >= 0) { "قاعدة القرآن المجدولة غير موجودة." }
            val current = bundle.scheduledRules[index]
            require(current.items.all { it.axis == ai.bfb.azkar.domain.dailyplan.PlanAxis.QURAN })
            val peers = bundle.scheduledRules.indices.filter { i ->
                i != index && bundle.scheduledRules[i].placement == current.placement &&
                    bundle.scheduledRules[i].items.isNotEmpty() &&
                    bundle.scheduledRules[i].items.all { it.axis == ai.bfb.azkar.domain.dailyplan.PlanAxis.QURAN }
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
