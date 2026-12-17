package ai.bfb.azkar.data.prayer

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import ai.bfb.azkar.data.dailyplan.DailyPlanClosureSnapshot
import ai.bfb.azkar.data.dailyplan.DailyPlanClosureStore
import ai.bfb.azkar.data.dailyplan.DailyPlanRuleStore
import ai.bfb.azkar.domain.dailyplan.PlanAxis
import ai.bfb.azkar.domain.dailyplan.PlanPlacement
import ai.bfb.azkar.domain.dailyplan.PlanRecurrence
import ai.bfb.azkar.domain.prayer.PrayerRoutineCategory
import ai.bfb.azkar.domain.prayer.PrayerRoutineDefaults
import ai.bfb.azkar.domain.prayer.PrayerRoutinePreferences
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
class DailyPlanPrayerRoutineRepositoryTest {
    private val context get() = ApplicationProvider.getApplicationContext<Context>()

    @Test
    fun seedsAllTwentyEightDailyPrayerRulesOnceWithStableIdsAndRawatibTargets() {
        val date = LocalDate.now().plusDays(6100)
        withIsolatedStores(date) { rules, closures, prefs ->
            val repository = DailyPlanPrayerRoutineRepository(rules, closures, prefs)
            val first = repository.ensureDefaults(date)
            val second = repository.ensureDefaults(date)
            assertEquals(28, first.size)
            assertEquals(first.map { it.id }, second.map { it.id })
            assertTrue(first.all { it.placement == PlanPlacement.PRAYER })
            assertTrue(first.all { it.recurrence == PlanRecurrence.Daily })
            assertTrue(first.all { it.activeFrom == date && it.enabled })
            assertTrue(first.all { it.items.single().axis == PlanAxis.PRAYER })
            val rawatib = first.filter { it.items.single().id.contains("rawatib") }
            assertEquals(12, rawatib.sumOf { it.items.single().target })
            assertEquals(PrayerRoutineDefaults.items().map { it.id }.toSet(), first.flatMap { it.items }.map { it.id }.toSet())
        }
    }

    @Test
    fun disabledCategoriesAreSeededButNotEnabledAndVisibilityDoesNotDeleteRules() {
        val date = LocalDate.now().plusDays(6101)
        withIsolatedStores(date) { rules, closures, prefs ->
            val defaults = PrayerRoutinePreferences(
                visibleCategories = PrayerRoutineCategory.entries.toSet() - PrayerRoutineCategory.DUHA,
                enabledCategories = PrayerRoutineCategory.entries.toSet() - PrayerRoutineCategory.QIYAM
            )
            prefs.save(defaults)
            val repository = DailyPlanPrayerRoutineRepository(rules, closures, prefs)
            val seeded = repository.ensureDefaults(date)
            val duha = seeded.single { it.items.single().id == "prayer-default-duha" }
            val qiyam = seeded.single { it.items.single().id == "prayer-default-qiyam" }
            assertTrue(duha.enabled)
            assertFalse(qiyam.enabled)
            assertFalse(repository.visibleDefaultItems().any { it.id == "prayer-default-duha" })
            assertTrue(rules.load().routines.any { it.id == duha.id })
        }
    }

    @Test
    fun partialOrUnknownExistingDefaultSetFailsClosedWithoutOverwriting() {
        val date = LocalDate.now().plusDays(6102)
        withIsolatedStores(date) { rules, closures, prefs ->
            val repository = DailyPlanPrayerRoutineRepository(rules, closures, prefs)
            repository.ensureDefaults(date)
            val bundle = rules.load()
            rules.save(bundle.copy(routines = bundle.routines.dropLast(1)))
            val partial = rules.rawBundle()
            assertThrows(IllegalStateException::class.java) { repository.ensureDefaults(date) }
            assertEquals(partial, rules.rawBundle())
        }
    }

    @Test
    fun closedDateCannotSeedPrayerDefaults() {
        val date = LocalDate.now().plusDays(6103)
        withIsolatedStores(date) { rules, closures, prefs ->
            closures.close(
                DailyPlanClosureSnapshot(
                    date = date,
                    timezoneId = "Africa/Cairo",
                    closedAtEpochMillis = System.currentTimeMillis().coerceAtLeast(1),
                    planJson = "[]",
                    axisScores = emptyList(),
                    overallScore = 0.0,
                    recordedItemCount = 0,
                    totalItemCount = 0
                )
            )
            assertThrows(IllegalStateException::class.java) {
                DailyPlanPrayerRoutineRepository(rules, closures, prefs).ensureDefaults(date)
            }
            assertTrue(rules.load().routines.isEmpty())
        }
    }

    private inline fun withIsolatedStores(
        date: LocalDate,
        block: (DailyPlanRuleStore, DailyPlanClosureStore, SharedPreferencesPrayerRoutinePreferencesRepository) -> Unit
    ) {
        val rulesPrefs = context.getSharedPreferences("azkar_daily_plan_rules_v1", Context.MODE_PRIVATE)
        val closurePrefs = context.getSharedPreferences("azkar_daily_plan_closures_v1", Context.MODE_PRIVATE)
        val prayerPrefs = context.getSharedPreferences("azkar_prayer_routine_preferences_v2", Context.MODE_PRIVATE)
        val originalRules = rulesPrefs.getString("rule_bundle_v1", null)
        val originalClosure = closurePrefs.getString("closed_$date", null)
        val originalPrayer = prayerPrefs.getString("routine_preferences", null)
        try {
            rulesPrefs.edit().remove("rule_bundle_v1").commit()
            closurePrefs.edit().remove("closed_$date").commit()
            prayerPrefs.edit().remove("routine_preferences").commit()
            block(
                DailyPlanRuleStore(context),
                DailyPlanClosureStore(context),
                SharedPreferencesPrayerRoutinePreferencesRepository(context, prayerPrefs)
            )
        } finally {
            restore(rulesPrefs, "rule_bundle_v1", originalRules)
            restore(closurePrefs, "closed_$date", originalClosure)
            restore(prayerPrefs, "routine_preferences", originalPrayer)
        }
    }

    private fun restore(prefs: android.content.SharedPreferences, key: String, value: String?) {
        if (value == null) prefs.edit().remove(key).commit()
        else prefs.edit().putString(key, value).commit()
    }
}
