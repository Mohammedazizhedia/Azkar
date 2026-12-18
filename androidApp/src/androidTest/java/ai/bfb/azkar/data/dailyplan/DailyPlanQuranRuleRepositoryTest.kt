package ai.bfb.azkar.data.dailyplan

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import ai.bfb.azkar.domain.dailyplan.*
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
class DailyPlanQuranRuleRepositoryTest {
    private val context get() = ApplicationProvider.getApplicationContext<Context>()

    @Test fun quranRulesCanBeReorderedAndRemovedWithoutChangingStableItemIds() {
        val date = LocalDate.now().plusDays(7000)
        val rules = context.getSharedPreferences("azkar_daily_plan_rules_v1", Context.MODE_PRIVATE)
        val closures = context.getSharedPreferences("azkar_daily_plan_closures_v1", Context.MODE_PRIVATE)
        val originalRules = rules.getString("rule_bundle_v1", null)
        val originalClosure = closures.getString("closed_$date", null)
        try {
            val repository = DailyPlanQuranRuleRepository(DailyPlanRuleStore(context), DailyPlanClosureStore(context))
            fun item(id: String, surah: String) = PlanItem(
                id = id,
                axis = PlanAxis.QURAN,
                title = "ورد $id",
                quranTarget = QuranPlanTarget(QuranPlanTargetKind.SURAH, surah)
            )
            repository.addOneTimeRule("quran-a", date, item("item-a", "18"))
            repository.addOneTimeRule("quran-b", date, item("item-b", "36"))
            repository.addOneTimeRule("quran-c", date, item("item-c", "67"))

            repository.moveScheduledItemOrRule(date, "quran-c", "item-c", -1)
            var restored = DailyPlanRuleStore(context).load()
            assertEquals(listOf("quran-a", "quran-c", "quran-b"), restored.scheduledRules.map { it.id })
            assertEquals("item-c", restored.scheduledRules[1].items.single().id)

            repository.removeScheduledItem(date, "quran-c", "item-c")
            restored = DailyPlanRuleStore(context).load()
            assertEquals(listOf("quran-a", "quran-b"), restored.scheduledRules.map { it.id })
        } finally {
            if (originalRules == null) rules.edit().remove("rule_bundle_v1").commit()
            else rules.edit().putString("rule_bundle_v1", originalRules).commit()
            if (originalClosure == null) closures.edit().remove("closed_$date").commit()
            else closures.edit().putString("closed_$date", originalClosure).commit()
        }
    }

    @Test fun routineRuleCanBeRemoved() {
        val date = LocalDate.now().plusDays(7001)
        val rules = context.getSharedPreferences("azkar_daily_plan_rules_v1", Context.MODE_PRIVATE)
        val closures = context.getSharedPreferences("azkar_daily_plan_closures_v1", Context.MODE_PRIVATE)
        val originalRules = rules.getString("rule_bundle_v1", null)
        val originalClosure = closures.getString("closed_$date", null)
        try {
            val repository = DailyPlanQuranRuleRepository(DailyPlanRuleStore(context), DailyPlanClosureStore(context))
            val item = PlanItem(
                id = "routine-item",
                axis = PlanAxis.QURAN,
                title = "ورد متكرر",
                quranTarget = QuranPlanTarget(QuranPlanTargetKind.JUZ, "2")
            )
            repository.createRoutineRule(date, "quran-routine", item, PlanRecurrence.Daily)
            repository.removeRoutineRule(date, "quran-routine")
            assertEquals(false, DailyPlanRuleStore(context).load().routines.any { it.id == "quran-routine" })
        } finally {
            if (originalRules == null) rules.edit().remove("rule_bundle_v1").commit()
            else rules.edit().putString("rule_bundle_v1", originalRules).commit()
            if (originalClosure == null) closures.edit().remove("closed_$date").commit()
            else closures.edit().putString("closed_$date", originalClosure).commit()
        }
    }

    @Test fun multiItemRoutineCanReorderAndRemoveOneQuranItemWithoutAffectingSiblings() {
        val date = LocalDate.now().plusDays(7002)
        val rules = context.getSharedPreferences("azkar_daily_plan_rules_v1", Context.MODE_PRIVATE)
        val closures = context.getSharedPreferences("azkar_daily_plan_closures_v1", Context.MODE_PRIVATE)
        val originalRules = rules.getString("rule_bundle_v1", null)
        val originalClosure = closures.getString("closed_$date", null)
        try {
            val repository = DailyPlanQuranRuleRepository(DailyPlanRuleStore(context), DailyPlanClosureStore(context))
            fun item(id: String, surah: String) = PlanItem(
                id = id,
                axis = PlanAxis.QURAN,
                title = "ورد $id",
                quranTarget = QuranPlanTarget(QuranPlanTargetKind.SURAH, surah)
            )
            repository.createRoutineRule(date, "multi-quran", item("multi-a", "18"), PlanRecurrence.Daily)
            repository.addToRoutine(date, "multi-quran", item("multi-b", "36"))
            repository.addToRoutine(date, "multi-quran", item("multi-c", "67"))

            repository.moveRoutineItemOrRule(date, "multi-quran", "multi-c", -1)
            var restored = DailyPlanRuleStore(context).load().routines.single { it.id == "multi-quran" }
            assertEquals(listOf("multi-a", "multi-c", "multi-b"), restored.items.map { it.id })

            repository.removeRoutineItem(date, "multi-quran", "multi-c")
            restored = DailyPlanRuleStore(context).load().routines.single { it.id == "multi-quran" }
            assertEquals(listOf("multi-a", "multi-b"), restored.items.map { it.id })
        } finally {
            if (originalRules == null) rules.edit().remove("rule_bundle_v1").commit()
            else rules.edit().putString("rule_bundle_v1", originalRules).commit()
            if (originalClosure == null) closures.edit().remove("closed_$date").commit()
            else closures.edit().putString("closed_$date", originalClosure).commit()
        }
    }
}
