package ai.bfb.azkar.data.prayer

import ai.bfb.azkar.data.dailyplan.DailyPlanClosureStore
import ai.bfb.azkar.data.dailyplan.DailyPlanRuleStore
import ai.bfb.azkar.domain.dailyplan.PlanAxis
import ai.bfb.azkar.domain.dailyplan.PlanPlacement
import ai.bfb.azkar.domain.dailyplan.PlanRecurrence
import ai.bfb.azkar.domain.dailyplan.PlanItem
import ai.bfb.azkar.domain.dailyplan.RoutineTemplateRule
import ai.bfb.azkar.domain.prayer.PrayerRoutineCategory
import ai.bfb.azkar.domain.prayer.PrayerRoutineDefaultItem
import ai.bfb.azkar.domain.prayer.PrayerRoutineDefaults
import ai.bfb.azkar.domain.prayer.PrayerRoutinePreferences
import java.time.LocalDate

/**
 * Seeds and versions the approved Prayer-axis starter routine.
 * Stable logical rule IDs preserve projection IDs and per-date progress across revisions.
 */
class DailyPlanPrayerRoutineRepository(
    private val ruleStore: DailyPlanRuleStore,
    private val closureStore: DailyPlanClosureStore,
    private val preferencesStore: SharedPreferencesPrayerRoutinePreferencesRepository
) {
    fun ensureDefaults(date: LocalDate): List<RoutineTemplateRule> =
        closureStore.withOpenDate(date) {
            val bundle = ruleStore.load()
            val expected = PrayerRoutineDefaults.items()
            val existing = bundle.routines.filter { it.id.startsWith(RULE_PREFIX) }
            if (existing.isNotEmpty()) {
                val expectedIds = expected.map { ruleId(it.id) }.toSet()
                val existingIds = existing.map { it.id }.toSet()
                check(existingIds == expectedIds) {
                    "قواعد الصلاة الافتراضية غير مكتملة أو تحتوي إصدارًا غير معروف؛ لم نعدّلها."
                }
                val (updated, active) = reconcileEnabledState(bundle, date, preferencesStore.load())
                if (updated != bundle) ruleStore.save(updated)
                return@withOpenDate active
            }

            val occupiedIds = (bundle.routines.map { it.id } + bundle.scheduledRules.map { it.id }).toSet()
            val preferences = preferencesStore.load()
            val seeded = expected.map { item ->
                val id = ruleId(item.id)
                require(id !in occupiedIds) { "معرّف قاعدة الصلاة الافتراضية مستخدم بالفعل: $id" }
                RoutineTemplateRule(
                    id = id,
                    revision = 1,
                    placement = PlanPlacement.PRAYER,
                    items = listOf(item.toPlanItem()),
                    activeFrom = date,
                    enabled = preferences.isEnabled(item),
                    recurrence = PlanRecurrence.Daily
                )
            }
            ruleStore.save(bundle.copy(routines = bundle.routines + seeded))
            seeded
        }

    /**
     * Saves user preferences first, then applies enablement as a dated rule revision.
     * If the rule write is interrupted, ensureDefaults() safely reconciles from saved preferences.
     * Visibility remains presentation-only and never deletes or disables a rule.
     */
    fun updatePreferences(date: LocalDate, value: PrayerRoutinePreferences): List<RoutineTemplateRule> =
        closureStore.withOpenDate(date) {
            val bundle = ruleStore.load()
            val expectedIds = PrayerRoutineDefaults.items().map { ruleId(it.id) }.toSet()
            val existingIds = bundle.routines.filter { it.id.startsWith(RULE_PREFIX) }.map { it.id }.toSet()
            check(existingIds == expectedIds) {
                "يجب تهيئة مجموعة الصلاة الافتراضية كاملة قبل تحديث إعداداتها."
            }
            preferencesStore.save(value)
            val (updated, active) = reconcileEnabledState(bundle, date, value)
            if (updated != bundle) ruleStore.save(updated)
            active
        }

    fun visibleDefaultItems(preferences: PrayerRoutinePreferences = preferencesStore.load()): List<PrayerRoutineDefaultItem> =
        PrayerRoutineDefaults.items().filter(preferences::isVisible)

    private fun reconcileEnabledState(
        bundle: ai.bfb.azkar.data.dailyplan.DailyPlanRuleBundle,
        date: LocalDate,
        preferences: PrayerRoutinePreferences
    ): Pair<ai.bfb.azkar.data.dailyplan.DailyPlanRuleBundle, List<RoutineTemplateRule>> {
        val expected = PrayerRoutineDefaults.items()
        val rules = bundle.routines.toMutableList()
        expected.forEach { item ->
            val id = ruleId(item.id)
            val versions = rules.filter { it.id == id }
            check(versions.isNotEmpty()) { "قاعدة الصلاة الافتراضية مفقودة: $id" }
            val current = versions.singleOrNull { version ->
                (version.activeFrom == null || date >= version.activeFrom) &&
                    (version.activeUntil == null || date <= version.activeUntil)
            } ?: return@forEach
            val desiredEnabled = preferences.isEnabled(item)
            if (current.enabled == desiredEnabled) return@forEach

            val nextRevision = (versions.maxOf { it.revision }) + 1
            val next = current.copy(
                revision = nextRevision,
                activeFrom = date,
                activeUntil = current.activeUntil,
                enabled = desiredEnabled
            )
            val index = rules.indexOf(current)
            if (current.activeFrom == date) {
                // Same-day edits replace the not-yet-historical revision without creating
                // zero-length or overlapping date windows.
                rules[index] = next
            } else {
                val currentActiveFrom = current.activeFrom
                check(currentActiveFrom == null || currentActiveFrom < date) {
                    "لا يمكن إصدار تعديل قبل بداية القاعدة الحالية."
                }
                rules[index] = current.copy(activeUntil = date.minusDays(1))
                rules.add(next)
            }
        }
        val updated = bundle.copy(routines = rules)
        val active = expected.mapNotNull { item ->
            rules.singleOrNull { rule ->
                rule.id == ruleId(item.id) &&
                    (rule.activeFrom == null || date >= rule.activeFrom) &&
                    (rule.activeUntil == null || date <= rule.activeUntil)
            }
        }
        return updated to active
    }

    private fun ruleId(itemId: String): String = RULE_PREFIX + itemId

    private fun PrayerRoutineDefaultItem.toPlanItem(): PlanItem = PlanItem(
        id = id,
        axis = PlanAxis.PRAYER,
        title = when (category) {
            PrayerRoutineCategory.OBLIGATORY ->
                "صلاة ${requireNotNull(prayer).arabicLabel}"
            PrayerRoutineCategory.RAWATIB_BEFORE ->
                "السنة القبلية لصلاة ${requireNotNull(prayer).arabicLabel} (${rakaatTarget} ركعات)"
            PrayerRoutineCategory.RAWATIB_AFTER ->
                "السنة البعدية لصلاة ${requireNotNull(prayer).arabicLabel} (${rakaatTarget} ركعات)"
            PrayerRoutineCategory.ADHAN_RESPONSE ->
                "ترديد أذان ${requireNotNull(prayer).arabicLabel}"
            PrayerRoutineCategory.DUA_AFTER_ADHAN ->
                "دعاء ما بعد أذان ${requireNotNull(prayer).arabicLabel}"
            PrayerRoutineCategory.POST_PRAYER_ADHKAR ->
                "أذكار ما بعد صلاة ${requireNotNull(prayer).arabicLabel}"
            PrayerRoutineCategory.DUHA -> "صلاة الضحى"
            PrayerRoutineCategory.QIYAM -> "قيام الليل"
            PrayerRoutineCategory.SHAF_WITR -> "الشفع والوتر"
        },
        target = rakaatTarget ?: 1
    )

    private companion object {
        const val RULE_PREFIX = "prayer-default:"
    }
}
