package ai.bfb.azkar

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import ai.bfb.azkar.data.dailyplan.DailyPlanClosureSnapshot
import ai.bfb.azkar.data.dailyplan.DailyPlanClosureStore
import ai.bfb.azkar.data.dailyplan.DailyPlanDateResolution
import ai.bfb.azkar.data.dailyplan.DailyPlanProjectionCoordinator
import ai.bfb.azkar.data.dailyplan.DailyPlanRuleBundle
import ai.bfb.azkar.data.dailyplan.DailyPlanRuleStore
import ai.bfb.azkar.data.dailyplan.DailyPlanRuleAuthoringRepository
import ai.bfb.azkar.domain.dailyplan.*
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
class DailyPlanProjectionCoordinatorTest {
    @Test fun resolvesRulesForOpenDateAndReturnsImmutableClosureForClosedDate() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val rulePrefs = context.getSharedPreferences("test_daily_plan_coordinator_rules", Context.MODE_PRIVATE)
        val closurePrefs = context.getSharedPreferences("test_daily_plan_coordinator_closures", Context.MODE_PRIVATE)
        val date = LocalDate.of(2098, 7, 21)
        val oldRules = rulePrefs.getString("rule_bundle_v1", null)
        val oldClosure = closurePrefs.getString("closed_$date", null)
        try {
            val rules = DailyPlanRuleStore(context, rulePrefs)
            val closures = DailyPlanClosureStore(context, closurePrefs)
            rules.save(
                DailyPlanRuleBundle(
                    routines = listOf(
                        RoutineTemplateRule(
                            id = "daily-morning", revision = 1, placement = PlanPlacement.MORNING,
                            items = listOf(PlanItem("dhikr", PlanAxis.ADHKAR, "ذكر"))
                        )
                    )
                )
            )
            val coordinator = DailyPlanProjectionCoordinator(rules, closures)
            val open = coordinator.resolve(date)
            assertTrue(open is DailyPlanDateResolution.Open)
            assertEquals("dhikr", (open as DailyPlanDateResolution.Open).projection.items.single().item.id)

            val snapshot = DailyPlanClosureSnapshot(
                date = date, timezoneId = "UTC", closedAtEpochMillis = 4_000_000_000_000,
                planJson = "[]", axisScores = emptyList(), overallScore = 0.0,
                recordedItemCount = 0, totalItemCount = 0
            )
            closures.close(snapshot)
            val closed = coordinator.resolve(date)
            assertTrue(closed is DailyPlanDateResolution.Closed)
            assertEquals(snapshot, (closed as DailyPlanDateResolution.Closed).snapshot)
        } finally {
            restore(rulePrefs, "rule_bundle_v1", oldRules)
            restore(closurePrefs, "closed_$date", oldClosure)
        }
    }

    @Test fun sameV11PlacementCanBelongToDifferentAdhkarGroupsButNotTwiceInOneGroup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val rulePrefs = context.getSharedPreferences("test_daily_plan_group_authoring_rules", Context.MODE_PRIVATE)
        val closurePrefs = context.getSharedPreferences("test_daily_plan_group_authoring_closures", Context.MODE_PRIVATE)
        val date = LocalDate.of(2099, 8, 22)
        val oldRules = rulePrefs.getString("rule_bundle_v1", null)
        try {
            val rules = DailyPlanRuleStore(context, rulePrefs)
            val closures = DailyPlanClosureStore(context, closurePrefs)
            val authoring = DailyPlanRuleAuthoringRepository(rules, closures)
            fun item(id: String, groupId: String) = PlanItem(
                id = id,
                axis = PlanAxis.ADHKAR,
                title = "ذكر مشترك",
                canonicalContentId = "canonical-shared",
                sourcePlacementId = "v11-placement-shared",
                adhkarGroupId = groupId,
                adhkarProgressContextId = groupId
            )
            authoring.addOneTimeRule(date, "rule-group-a", PlanPlacement.MORNING, item("item-a", "group-a"))
            authoring.addOneTimeRule(date, "rule-group-b", PlanPlacement.MORNING, item("item-b", "group-b"))
            val restored = rules.load()
            assertEquals(setOf("group-a", "group-b"), restored.scheduledRules
                .flatMap { it.items }.mapNotNull { it.adhkarGroupId }.toSet())

            val duplicateInSameGroup = runCatching {
                authoring.addOneTimeRule(date, "rule-group-a-duplicate", PlanPlacement.MORNING, item("item-a-duplicate", "group-a"))
            }
            assertTrue("A V11 placement must remain unique within the same group.", duplicateInSameGroup.isFailure)
            assertEquals(2, rules.load().scheduledRules.size)
        } finally {
            restore(rulePrefs, "rule_bundle_v1", oldRules)
        }
    }

    private fun restore(prefs: android.content.SharedPreferences, key: String, value: String?) {
        val editor = prefs.edit()
        if (value == null) editor.remove(key) else editor.putString(key, value)
        editor.commit()
    }
}
