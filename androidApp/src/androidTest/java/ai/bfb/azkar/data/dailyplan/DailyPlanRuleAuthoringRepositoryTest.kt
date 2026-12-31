package ai.bfb.azkar.data.dailyplan

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import ai.bfb.azkar.domain.dailyplan.*
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.time.DayOfWeek
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
class DailyPlanRuleAuthoringRepositoryTest {
    private val context get() = ApplicationProvider.getApplicationContext<Context>()

    @Test fun createsRoutineAndOneTimeRulesForAdhkarAndPrayer() {
        val date = LocalDate.now().plusDays(6000)
        val rules = context.getSharedPreferences("azkar_daily_plan_rules_v1", Context.MODE_PRIVATE)
        val closures = context.getSharedPreferences("azkar_daily_plan_closures_v1", Context.MODE_PRIVATE)
        val original = rules.getString("rule_bundle_v1", null)
        val closureKey = "closed_$date"
        val originalClosure = closures.getString(closureKey, null)
        try {
            val repository = DailyPlanRuleAuthoringRepository(
                DailyPlanRuleStore(context), DailyPlanClosureStore(context)
            )
            val morning = repository.createRoutineRule(
                date = date,
                ruleId = "adhkar-morning-test",
                placement = PlanPlacement.MORNING,
                item = PlanItem("subh-test", PlanAxis.ADHKAR, "ذكر الصباح", canonicalContentId = "v11:1", scheduledAt = "07:15", sourcePlacementId = "v11:1--morning"),
                recurrence = PlanRecurrence.Weekly(date, setOf(DayOfWeek.MONDAY, DayOfWeek.THURSDAY)),
                activeUntil = date.plusDays(20)
            )
            val prayer = repository.addOneTimeRule(
                date = date,
                ruleId = "prayer-once-test",
                placement = PlanPlacement.PRAYER,
                item = PlanItem("prayer-test", PlanAxis.PRAYER, "صلاة الفجر")
            )
            val restored = DailyPlanRuleStore(context).load()
            assertEquals(PlanPlacement.MORNING, restored.routines.single { it.id == morning.id }.placement)
            assertEquals(setOf(DayOfWeek.MONDAY, DayOfWeek.THURSDAY),
                (restored.routines.single { it.id == morning.id }.recurrence as PlanRecurrence.Weekly).daysOfWeek)
            assertEquals(date.plusDays(20), restored.routines.single { it.id == morning.id }.activeUntil)
            assertEquals(PlanRecurrence.Once(date), restored.scheduledRules.single { it.id == prayer.id }.recurrence)
            assertEquals("v11:1--morning", restored.routines.single { it.id == morning.id }.items.single().sourcePlacementId)
            assertEquals("07:15", restored.routines.single { it.id == morning.id }.items.single().scheduledAt)
            assertEquals(0, restored.routines.single { it.id == morning.id }.items.single().completed)
            assertEquals(0, restored.scheduledRules.single { it.id == prayer.id }.items.single().completed)
        } finally {
            if (original == null) rules.edit().remove("rule_bundle_v1").commit()
            else rules.edit().putString("rule_bundle_v1", original).commit()
            if (originalClosure == null) closures.edit().remove(closureKey).commit()
            else closures.edit().putString(closureKey, originalClosure).commit()
        }
    }

    @Test fun bulkAddRulesPersistsGeneralSourcePlacementsInTheSelectedMorningSchedule() {
        val date = LocalDate.now().plusDays(6006)
        val rules = context.getSharedPreferences("azkar_daily_plan_rules_v1", Context.MODE_PRIVATE)
        val closures = context.getSharedPreferences("azkar_daily_plan_closures_v1", Context.MODE_PRIVATE)
        val original = rules.getString("rule_bundle_v1", null)
        val closureKey = "closed_$date"
        val originalClosure = closures.getString(closureKey, null)
        try {
            val repository = DailyPlanRuleAuthoringRepository(
                DailyPlanRuleStore(context), DailyPlanClosureStore(context)
            )
            repository.addRules(
                date,
                listOf(
                    DailyPlanRuleDraft(
                        ruleId = "bulk-general-source",
                        placement = PlanPlacement.MORNING,
                        item = PlanItem(
                            id = "general-source-item",
                            axis = PlanAxis.ADHKAR,
                            title = "ورد عام ضمن خطة الصباح",
                            canonicalContentId = "v11:general:1",
                            sourcePlacementId = "v11:general:1--general",
                            target = 7,
                            scheduledAt = "07:30"
                        ),
                        recurrence = PlanRecurrence.Daily
                    ),
                    DailyPlanRuleDraft(
                        ruleId = "bulk-morning-source",
                        placement = PlanPlacement.MORNING,
                        item = PlanItem(
                            id = "morning-source-item",
                            axis = PlanAxis.ADHKAR,
                            title = "ذكر الصباح",
                            canonicalContentId = "v11:morning:1",
                            sourcePlacementId = "v11:morning:1--morning",
                            target = 3
                        )
                    )
                )
            )

            val restored = DailyPlanRuleStore(context).load()
            val generalRoutine = restored.routines.single { it.id == "bulk-general-source" }
            val morningOnce = restored.scheduledRules.single { it.id == "bulk-morning-source" }
            assertEquals(PlanPlacement.MORNING, generalRoutine.placement)
            assertEquals(PlanPlacement.MORNING, morningOnce.placement)
            assertEquals("v11:general:1--general", generalRoutine.items.single().sourcePlacementId)
            assertEquals("v11:morning:1--morning", morningOnce.items.single().sourcePlacementId)
            assertEquals("07:30", generalRoutine.items.single().scheduledAt)
            assertEquals(PlanRecurrence.Daily, generalRoutine.recurrence)
            assertEquals(0, generalRoutine.items.single().completed)
            assertEquals(0, morningOnce.items.single().completed)
        } finally {
            if (original == null) rules.edit().remove("rule_bundle_v1").commit()
            else rules.edit().putString("rule_bundle_v1", original).commit()
            if (originalClosure == null) closures.edit().remove(closureKey).commit()
            else closures.edit().putString(closureKey, originalClosure).commit()
        }
    }

    @Test fun rejectsInvalidScheduledAtWithoutWritingAnyRule() {
        val date = LocalDate.now().plusDays(6004)
        val rules = context.getSharedPreferences("azkar_daily_plan_rules_v1", Context.MODE_PRIVATE)
        val original = rules.getString("rule_bundle_v1", null)
        try {
            val repository = DailyPlanRuleAuthoringRepository(
                DailyPlanRuleStore(context), DailyPlanClosureStore(context)
            )
            assertThrows(IllegalArgumentException::class.java) {
                repository.addOneTimeRule(
                    date, "invalid-time", PlanPlacement.MORNING,
                    PlanItem("invalid-time-item", PlanAxis.ADHKAR, "ذكر", scheduledAt = "25:90")
                )
            }
            assertFalse(DailyPlanRuleStore(context).load().scheduledRules.any { it.id == "invalid-time" })
        } finally {
            if (original == null) rules.edit().remove("rule_bundle_v1").commit()
            else rules.edit().putString("rule_bundle_v1", original).commit()
        }
    }

    @Test fun closedDateRejectsSharedAuthoringWrites() {
        val date = LocalDate.now().plusDays(6001)
        val rules = context.getSharedPreferences("azkar_daily_plan_rules_v1", Context.MODE_PRIVATE)
        val closures = context.getSharedPreferences("azkar_daily_plan_closures_v1", Context.MODE_PRIVATE)
        val original = rules.getString("rule_bundle_v1", null)
        val closureKey = "closed_$date"
        val originalClosure = closures.getString(closureKey, null)
        try {
            DailyPlanClosureStore(context).close(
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
            val repository = DailyPlanRuleAuthoringRepository(
                DailyPlanRuleStore(context), DailyPlanClosureStore(context)
            )
            assertThrows(IllegalStateException::class.java) {
                repository.addOneTimeRule(
                    date, "must-not-save", PlanPlacement.EVENING,
                    PlanItem("adhkar-closed", PlanAxis.ADHKAR, "ذكر")
                )
            }
            assertFalse(DailyPlanRuleStore(context).load().scheduledRules.any { it.id == "must-not-save" })
        } finally {
            if (original == null) rules.edit().remove("rule_bundle_v1").commit()
            else rules.edit().putString("rule_bundle_v1", original).commit()
            if (originalClosure == null) closures.edit().remove(closureKey).commit()
            else closures.edit().putString(closureKey, originalClosure).commit()
        }
    }

    @Test fun rejectsAxisPlacementMismatchAndDuplicateRuleIds() {
        val date = LocalDate.now().plusDays(6002)
        val rules = context.getSharedPreferences("azkar_daily_plan_rules_v1", Context.MODE_PRIVATE)
        val original = rules.getString("rule_bundle_v1", null)
        try {
            val repository = DailyPlanRuleAuthoringRepository(
                DailyPlanRuleStore(context), DailyPlanClosureStore(context)
            )
            assertThrows(IllegalArgumentException::class.java) {
                repository.addOneTimeRule(
                    date, "wrong-axis", PlanPlacement.QURAN,
                    PlanItem("adhkar", PlanAxis.ADHKAR, "ذكر")
                )
            }
            repository.addOneTimeRule(
                date, "same-id", PlanPlacement.PRAYER,
                PlanItem("prayer-1", PlanAxis.PRAYER, "الفجر")
            )
            assertThrows(IllegalArgumentException::class.java) {
                repository.createRoutineRule(
                    date, "same-id", PlanPlacement.MORNING,
                    PlanItem("adhkar-1", PlanAxis.ADHKAR, "ذكر"),
                    PlanRecurrence.Daily
                )
            }
        } finally {
            if (original == null) rules.edit().remove("rule_bundle_v1").commit()
            else rules.edit().putString("rule_bundle_v1", original).commit()
        }
    }

    @Test fun rejectsDuplicateAdhkarPlacementButAllowsAnotherPlacementOfSameCanonicalDhikr() {
        val date = LocalDate.now().plusDays(6005)
        val rules = context.getSharedPreferences("azkar_daily_plan_rules_v1", Context.MODE_PRIVATE)
        val original = rules.getString("rule_bundle_v1", null)
        try {
            val repository = DailyPlanRuleAuthoringRepository(
                DailyPlanRuleStore(context), DailyPlanClosureStore(context)
            )
            repository.addOneTimeRule(
                date, "adhkar-morning-once", PlanPlacement.MORNING,
                PlanItem("adhkar-morning-item", PlanAxis.ADHKAR, "ذكر الصباح", canonicalContentId = "v11:shared-dhikr", sourcePlacementId = "v11:shared-dhikr--morning")
            )
            repository.addOneTimeRule(
                date, "adhkar-evening-once", PlanPlacement.EVENING,
                PlanItem("adhkar-evening-item", PlanAxis.ADHKAR, "الذكر نفسه مساءً", canonicalContentId = "v11:shared-dhikr", sourcePlacementId = "v11:shared-dhikr--evening")
            )
            assertThrows(IllegalArgumentException::class.java) {
                repository.createRoutineRule(
                    date, "adhkar-morning-duplicate", PlanPlacement.MORNING,
                    PlanItem("adhkar-morning-duplicate-item", PlanAxis.ADHKAR, "ذكر الصباح", canonicalContentId = "v11:shared-dhikr", sourcePlacementId = "v11:shared-dhikr--morning"),
                    PlanRecurrence.Daily
                )
            }
            val restored = DailyPlanRuleStore(context).load()
            assertEquals(2, (restored.routines.flatMap { it.items } + restored.scheduledRules.flatMap { it.items })
                .count { it.canonicalContentId == "v11:shared-dhikr" })
        } finally {
            if (original == null) rules.edit().remove("rule_bundle_v1").commit()
            else rules.edit().putString("rule_bundle_v1", original).commit()
        }
    }

    @Test fun bulkAuthoringIsAtomicWhenAnySelectedPlacementIsInvalid() {
        val date = LocalDate.now().plusDays(6003)
        val rules = context.getSharedPreferences("azkar_daily_plan_rules_v1", Context.MODE_PRIVATE)
        val closures = context.getSharedPreferences("azkar_daily_plan_closures_v1", Context.MODE_PRIVATE)
        val original = rules.getString("rule_bundle_v1", null)
        val closureKey = "closed_$date"
        val originalClosure = closures.getString(closureKey, null)
        try {
            val repository = DailyPlanRuleAuthoringRepository(
                DailyPlanRuleStore(context), DailyPlanClosureStore(context)
            )
            assertThrows(IllegalArgumentException::class.java) {
                repository.addRules(
                    date,
                    listOf(
                        DailyPlanRuleDraft(
                            "bulk-duplicate-id", PlanPlacement.MORNING,
                            PlanItem("bulk-first-item", PlanAxis.ADHKAR, "ذكر أول")
                        ),
                        DailyPlanRuleDraft(
                            "bulk-duplicate-id", PlanPlacement.EVENING,
                            PlanItem("bulk-second-item", PlanAxis.ADHKAR, "ذكر ثان")
                        )
                    )
                )
            }
            val restored = DailyPlanRuleStore(context).load()
            assertFalse(restored.routines.any { it.id == "bulk-duplicate-id" })
            assertFalse(restored.scheduledRules.any { it.id == "bulk-duplicate-id" })
        } finally {
            if (original == null) rules.edit().remove("rule_bundle_v1").commit()
            else rules.edit().putString("rule_bundle_v1", original).commit()
            if (originalClosure == null) closures.edit().remove(closureKey).commit()
            else closures.edit().putString(closureKey, originalClosure).commit()
        }
    }


    @Test fun verifiedGroupLinkPersistsExactOnceAndRecurringSchedule() {
        val date = LocalDate.now().plusDays(6030)
        val rulePreferences = context.getSharedPreferences("verified_group_link_rules_test", Context.MODE_PRIVATE)
        val closurePreferences = context.getSharedPreferences("verified_group_link_closures_test", Context.MODE_PRIVATE)
        val originalRules = rulePreferences.getString("rule_bundle_v1", null)
        val closureKey = "closed_$date"
        val originalClosure = closurePreferences.getString(closureKey, null)
        try {
            val repository = DailyPlanRuleAuthoringRepository(
                DailyPlanRuleStore(context, rulePreferences),
                DailyPlanClosureStore(context, closurePreferences)
            )
            val groupId = "verified-daily-plan-group"
            repository.addRulesAndVerify(
                date,
                listOf(
                    DailyPlanRuleDraft(
                        ruleId = "verified-group-once",
                        placement = PlanPlacement.MORNING,
                        item = PlanItem(
                            id = "verified-group-once-item",
                            axis = PlanAxis.ADHKAR,
                            title = "ذكر المجموعة لمرة واحدة",
                            canonicalContentId = "v13:verified:once",
                            sourcePlacementId = "v13:verified:once--morning",
                            adhkarGroupId = groupId,
                            target = 5,
                            scheduledAt = "07:15"
                        )
                    ),
                    DailyPlanRuleDraft(
                        ruleId = "verified-group-weekly",
                        placement = PlanPlacement.EVENING,
                        item = PlanItem(
                            id = "verified-group-weekly-item",
                            axis = PlanAxis.ADHKAR,
                            title = "ذكر المجموعة المتكرر",
                            canonicalContentId = "v13:verified:weekly",
                            sourcePlacementId = "v13:verified:weekly--evening",
                            adhkarGroupId = groupId,
                            target = 3,
                            scheduledAt = "19:30"
                        ),
                        recurrence = PlanRecurrence.Weekly(date, setOf(DayOfWeek.MONDAY, DayOfWeek.FRIDAY)),
                        activeUntil = date.plusDays(90)
                    )
                )
            )

            val saved = DailyPlanRuleStore(context, rulePreferences).load()
            val once = saved.scheduledRules.single { it.id == "verified-group-once" }
            val weekly = saved.routines.single { it.id == "verified-group-weekly" }
            assertEquals(PlanRecurrence.Once(date), once.recurrence)
            assertEquals(PlanPlacement.MORNING, once.placement)
            assertEquals("07:15", once.items.single().scheduledAt)
            assertEquals(groupId, once.items.single().adhkarGroupId)
            assertEquals(0, once.items.single().completed)
            assertEquals(PlanRecurrence.Weekly(date, setOf(DayOfWeek.MONDAY, DayOfWeek.FRIDAY)), weekly.recurrence)
            assertEquals(date, weekly.activeFrom)
            assertEquals(date.plusDays(90), weekly.activeUntil)
            assertEquals(PlanPlacement.EVENING, weekly.placement)
            assertEquals("19:30", weekly.items.single().scheduledAt)
            assertEquals(groupId, weekly.items.single().adhkarGroupId)
            assertEquals(0, weekly.items.single().completed)
        } finally {
            if (originalRules == null) rulePreferences.edit().remove("rule_bundle_v1").commit()
            else rulePreferences.edit().putString("rule_bundle_v1", originalRules).commit()
            if (originalClosure == null) closurePreferences.edit().remove(closureKey).commit()
            else closurePreferences.edit().putString(closureKey, originalClosure).commit()
        }
    }

}
