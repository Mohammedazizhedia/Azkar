package ai.bfb.azkar.data.dailyplan

import ai.bfb.azkar.domain.dailyplan.*
import java.time.LocalDate
import java.time.LocalTime

data class DailyPlanRuleDraft(
    val ruleId: String,
    val placement: PlanPlacement,
    val item: PlanItem,
    /** Null means a one-time rule on the selected date. */
    val recurrence: PlanRecurrence? = null,
    val activeUntil: LocalDate? = null
)

/**
 * Shared V2 authoring boundary for Adhkar, Quran and Prayer.
 * All writes are serialized with closure and remain isolated from V1 stores.
 */
class DailyPlanRuleAuthoringRepository(
    private val ruleStore: DailyPlanRuleStore,
    private val closureStore: DailyPlanClosureStore
) {
    /** Saves a complete multi-item authoring action in one closure-guarded transaction. */
    fun addRules(date: LocalDate, drafts: List<DailyPlanRuleDraft>) {
        require(drafts.isNotEmpty()) { "اختر عنصرًا واحدًا على الأقل قبل الحفظ." }
        mutateOpenDate(date) { initial ->
            var updated = initial
            drafts.forEach { draft ->
                validate(draft.ruleId, draft.placement, draft.item, updated)
                if (draft.recurrence == null) {
                    val rule = ScheduledPlanRule(
                        id = draft.ruleId,
                        placement = draft.placement,
                        items = listOf(draft.item.copy(completed = 0)),
                        recurrence = PlanRecurrence.Once(date)
                    )
                    updated = updated.copy(scheduledRules = updated.scheduledRules + rule)
                } else {
                    require(draft.recurrence !is PlanRecurrence.Once) {
                        "العنصر المتكرر يحتاج جدول تكرار، وليس موعدًا لمرة واحدة."
                    }
                    require(draft.activeUntil == null || draft.activeUntil >= date) {
                        "تاريخ نهاية القاعدة يجب ألا يسبق تاريخ بدايتها."
                    }
                    val rule = RoutineTemplateRule(
                        id = draft.ruleId,
                        revision = 1,
                        placement = draft.placement,
                        items = listOf(draft.item.copy(completed = 0)),
                        activeFrom = date,
                        activeUntil = draft.activeUntil,
                        recurrence = draft.recurrence
                    )
                    updated = updated.copy(routines = updated.routines + rule)
                }
            }
            updated to Unit
        }
    }

    /**
     * Persists a complete adhkar-group link and verifies the exact rules and item
     * payloads after a fresh store read. The caller must not dismiss the editor
     * unless this method returns successfully.
     */
    fun addRulesAndVerify(date: LocalDate, drafts: List<DailyPlanRuleDraft>) {
        require(drafts.isNotEmpty()) { "المجموعة لا تحتوي على أذكار قابلة للربط." }
        require(drafts.all { it.item.axis == PlanAxis.ADHKAR && !it.item.adhkarGroupId.isNullOrBlank() }) {
            "كل عناصر ربط المجموعة يجب أن تحمل معرّف المجموعة."
        }
        require(drafts.map { it.item.adhkarGroupId }.distinct().size == 1) {
            "لا يمكن ربط أكثر من مجموعة في عملية حفظ واحدة."
        }
        require(drafts.map { it.item.canonicalContentId }.distinct().size == drafts.size) {
            "توجد أذكار مكررة داخل المجموعة المختارة."
        }
        addRules(date, drafts)
        val saved = ruleStore.load()
        drafts.forEach { draft ->
            val persistedItems = if (draft.recurrence == null || draft.recurrence is PlanRecurrence.Once) {
                val persistedRule = saved.scheduledRules.singleOrNull { it.id == draft.ruleId }
                    ?: error("لم يظهر رابط المجموعة بعد إعادة قراءة التخزين.")
                check(persistedRule.placement == draft.placement) {
                    "تم حفظ المجموعة بموعد مختلف عن الموعد المحدد."
                }
                check(persistedRule.recurrence == PlanRecurrence.Once(date)) {
                    "تاريخ ربط المجموعة لم يُحفظ كما هو محدد."
                }
                persistedRule.items
            } else {
                val persistedRule = saved.routines.singleOrNull { it.id == draft.ruleId }
                    ?: error("لم يظهر رابط المجموعة المتكررة بعد إعادة قراءة التخزين.")
                check(persistedRule.placement == draft.placement) {
                    "تم حفظ المجموعة بموعد مختلف عن الموعد المحدد."
                }
                check(persistedRule.activeFrom == date && persistedRule.activeUntil == draft.activeUntil) {
                    "فترة ربط المجموعة لم تُحفظ كما هي محددة."
                }
                check(persistedRule.recurrence == draft.recurrence) {
                    "تكرار ربط المجموعة لم يُحفظ كما هو محدد."
                }
                persistedRule.items
            }
            check(persistedItems.singleOrNull() == draft.item.copy(completed = 0)) {
                "بيانات أحد أذكار المجموعة لم تُحفظ كاملة."
            }
        }
    }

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
            "العنصر المتكرر يحتاج جدول تكرار، وليس موعدًا لمرة واحدة."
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
        require(item.scheduledAt == null || runCatching { LocalTime.parse(item.scheduledAt) }.isSuccess) {
            "وقت تنفيذ العنصر غير صالح؛ استخدم صيغة HH:mm بنظام 24 ساعة."
        }
        require(ruleId.isNotBlank()) { "معرّف قاعدة الخطة مطلوب." }
        require((bundle.routines.map { it.id } + bundle.scheduledRules.map { it.id }).none { it == ruleId }) {
            "معرّف قاعدة الخطة مستخدم بالفعل."
        }
        if (item.axis == PlanAxis.ADHKAR && !item.sourcePlacementId.isNullOrBlank()) {
            val groupPlacementKey = (item.adhkarGroupId ?: "ungrouped") + "|" + item.sourcePlacementId
            val existingGroupPlacementKeys = (bundle.routines.flatMap { it.items } +
                bundle.scheduledRules.flatMap { it.items })
                .filter { it.axis == PlanAxis.ADHKAR && !it.sourcePlacementId.isNullOrBlank() }
                .map { (it.adhkarGroupId ?: "ungrouped") + "|" + it.sourcePlacementId }
                .toSet()
            require(groupPlacementKey !in existingGroupPlacementKeys) {
                "موضع الذكر المحدد موجود بالفعل داخل هذه المجموعة؛ اختر موضعًا آخر أو راجع العنصر الموجود."
            }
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
