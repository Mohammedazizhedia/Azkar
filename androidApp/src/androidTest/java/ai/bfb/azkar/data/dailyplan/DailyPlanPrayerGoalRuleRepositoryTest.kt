package ai.bfb.azkar.data.dailyplan

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import ai.bfb.azkar.domain.dailyplan.*
import ai.bfb.azkar.domain.prayer.PrayerPlanGoal
import ai.bfb.azkar.domain.prayer.PrayerPlanGoalType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
class DailyPlanPrayerGoalRuleRepositoryTest {
    private val context get() = ApplicationProvider.getApplicationContext<Context>()

    @Test fun editsMovesAndRemovesOnlyUserGoalsAndKeepsStableIdentity() {
        val date = LocalDate.of(2199, 7, 12)
        val prefs = context.getSharedPreferences("prayer_goal_rules_test", Context.MODE_PRIVATE)
        val closurePrefs = context.getSharedPreferences("prayer_goal_closure_test", Context.MODE_PRIVATE)
        val oldRules = prefs.getString("rule_bundle_v1", null)
        val oldClosure = closurePrefs.getString("closed_$date", null)
        try {
            val store = DailyPlanRuleStore(context, prefs)
            val closure = DailyPlanClosureStore(context, closurePrefs)
            val items = listOf("a", "b").map { id ->
                PlanItem(id, PlanAxis.PRAYER, "هدف $id", prayerGoal = PrayerPlanGoal(PrayerPlanGoalType.NAFL, 2))
            }
            store.save(DailyPlanRuleBundle(routines = items.mapIndexed { index, item ->
                RoutineTemplateRule(
                    id = "prayer-goal-$index",
                    revision = 1,
                    placement = PlanPlacement.PRAYER,
                    items = listOf(item),
                    activeFrom = date,
                    recurrence = PlanRecurrence.Daily
                )
            }))
            val repository = DailyPlanPrayerGoalRuleRepository(store, closure)
            repository.updateItem(date, "prayer-goal-0", "a", items[0].copy(title = "هدف معدل", target = 4,
                prayerGoal = items[0].prayerGoal!!.copy(rakaatTarget = 4)))
            assertEquals("هدف معدل", store.load().routines.first().items.single().title)
            repository.moveItem(date, "prayer-goal-1", "b", -1)
            assertEquals(listOf("prayer-goal-1", "prayer-goal-0"), store.load().routines.map { it.id })
            repository.removeItem(date, "prayer-goal-1", "b")
            assertEquals(listOf("prayer-goal-0"), store.load().routines.map { it.id })
            assertEquals("a", store.load().routines.single().items.single().id)
        } finally {
            if (oldRules == null) prefs.edit().remove("rule_bundle_v1").commit()
            else prefs.edit().putString("rule_bundle_v1", oldRules).commit()
            if (oldClosure == null) closurePrefs.edit().remove("closed_$date").commit()
            else closurePrefs.edit().putString("closed_$date", oldClosure).commit()
        }
    }

    @Test fun closedDatesRejectPrayerGoalChanges() {
        val date = LocalDate.of(2199, 7, 13)
        val prefs = context.getSharedPreferences("prayer_goal_closed_test", Context.MODE_PRIVATE)
        val closurePrefs = context.getSharedPreferences("prayer_goal_closed_closure_test", Context.MODE_PRIVATE)
        val oldRules = prefs.getString("rule_bundle_v1", null)
        val oldClosure = closurePrefs.getString("closed_$date", null)
        try {
            val store = DailyPlanRuleStore(context, prefs)
            val closure = DailyPlanClosureStore(context, closurePrefs)
            val item = PlanItem("a", PlanAxis.PRAYER, "هدف", prayerGoal = PrayerPlanGoal(PrayerPlanGoalType.NAFL, 2))
            store.save(DailyPlanRuleBundle(routines = listOf(RoutineTemplateRule(
                id = "prayer-goal-a", revision = 1, placement = PlanPlacement.PRAYER,
                items = listOf(item), activeFrom = date, recurrence = PlanRecurrence.Daily
            ))))
            closure.close(DailyPlanClosureSnapshot(
                date = date, timezoneId = "Africa/Cairo", closedAtEpochMillis = System.currentTimeMillis().coerceAtLeast(1),
                planJson = "[]", axisScores = emptyList(), overallScore = 0.0, recordedItemCount = 0, totalItemCount = 0
            ))
            val repository = DailyPlanPrayerGoalRuleRepository(store, closure)
            assertThrows(IllegalStateException::class.java) { repository.removeItem(date, "prayer-goal-a", "a") }
        } finally {
            if (oldRules == null) prefs.edit().remove("rule_bundle_v1").commit()
            else prefs.edit().putString("rule_bundle_v1", oldRules).commit()
            if (oldClosure == null) closurePrefs.edit().remove("closed_$date").commit()
            else closurePrefs.edit().putString("closed_$date", oldClosure).commit()
        }
    }
}
