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
 * Seeds the approved Prayer-axis starter routine once, behind the same date-closure
 * guard as every other V2 authoring operation. It never touches V1 or closed snapshots.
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
                return@withOpenDate existing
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

    fun visibleDefaultItems(preferences: PrayerRoutinePreferences = preferencesStore.load()): List<PrayerRoutineDefaultItem> =
        PrayerRoutineDefaults.items().filter(preferences::isVisible)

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
