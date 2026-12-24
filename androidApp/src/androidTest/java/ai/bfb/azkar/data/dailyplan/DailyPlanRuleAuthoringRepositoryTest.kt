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
    @Test fun groupLinkIsStoredAsOneReferenceWithIndependentScheduleAndCanBeEdited() {
        val date = LocalDate.now().plusDays(6010)
        val rules = context.getSharedPreferences("azkar_daily_plan_rules_v1", Context.MODE_PRIVATE)
        val closures = context.getSharedPreferences("azkar_daily_plan_closures_v1", Context.MODE_PRIVATE)
        val original = rules.getString("rule_bundle_v1", null)
        val closureKey = "closed_$date"
        val originalClosure = closures.getString(closureKey, null)
        try {
            val store = DailyPlanRuleStore(context)
            val closureStore = DailyPlanClosureStore(context)
            val authoring = DailyPlanRuleAuthoringRepository(store, closureStore)
            val adhkar = DailyPlanAdhkarRuleRepository(store, closureStore)
            val groupLink = PlanItem(
                id = "group-link-item",
                axis = PlanAxis.ADHKAR,
                title = "ورد المساء",
                scheduledAt = "19:45",
                adhkarGroupId = "canonical-evening-group",
                adhkarProgressContextId = "canonical-evening-group"
            )
            val created = authoring.createRoutineRule(
                date = date,
                ruleId = "group-link-routine",
                placement = PlanPlacement.EVENING,
                item = groupLink,
                recurrence = PlanRecurrence.Weekly(date, setOf(DayOfWeek.MONDAY, DayOfWeek.THURSDAY)),
                activeUntil = date.plusDays(30)
            )
            val persisted = store.load().routines.single { it.id == created.id }.items.single()
            assertEquals("canonical-evening-group", persisted.adhkarGroupId)
            assertEquals(null, persisted.canonicalContentId)
            assertEquals(null, persisted.sourcePlacementId)
            assertEquals("19:45", persisted.scheduledAt)
            assertEquals(PlanRecurrence.Weekly(date, setOf(DayOfWeek.MONDAY, DayOfWeek.THURSDAY)), created.recurrence)

            adhkar.updateGroupLink(
                date,
                created.id,
                groupLink.id,
                groupLink.copy(title = "ورد المساء المعدل", scheduledAt = "20:00"),
                PlanPlacement.THROUGHOUT_DAY
            )
            val edited = store.load().routines.single { it.id == created.id }
            assertEquals(PlanPlacement.THROUGHOUT_DAY, edited.placement)
            assertEquals(created.recurrence, edited.recurrence)
            assertEquals(date.plusDays(30), edited.activeUntil)
            assertEquals("20:00", edited.items.single().scheduledAt)
            assertEquals("canonical-evening-group", edited.items.single().adhkarGroupId)
            assertEquals(null, edited.items.single().canonicalContentId)
        } finally {
            if (original == null) rules.edit().remove("rule_bundle_v1").commit()
            else rules.edit().putString("rule_bundle_v1", original).commit()
            if (originalClosure == null) closures.edit().remove(closureKey).commit()
            else closures.edit().putString(closureKey, originalClosure).commit()
        }
    }

    @Test fun sameCanonicalGroupCanHaveIndependentScheduleLinksWithoutCopyingContent() {
        val date = LocalDate.now().plusDays(6011)
        val rules = context.getSharedPreferences("azkar_daily_plan_rules_v1", Context.MODE_PRIVATE)
        val closures = context.getSharedPreferences("azkar_daily_plan_closures_v1", Context.MODE_PRIVATE)
        val original = rules.getString("rule_bundle_v1", null)
        val closureKey = "closed_$date"
        val originalClosure = closures.getString(closureKey, null)
        try {
            val authoring = DailyPlanRuleAuthoringRepository(
                DailyPlanRuleStore(context), DailyPlanClosureStore(context)
            )
            val groupId = "shared-canonical-group"
            authoring.addRules(
                date,
                listOf(
                    DailyPlanRuleDraft(
                        ruleId = "shared-group-morning-link",
                        placement = PlanPlacement.MORNING,
                        item = PlanItem(
                            id = "shared-group-morning-item",
                            axis = PlanAxis.ADHKAR,
                            title = "المجموعة نفسها",
                            scheduledAt = "07:00",
                            adhkarGroupId = groupId,
                            adhkarProgressContextId = groupId
                        ),
                        recurrence = PlanRecurrence.Daily
                    ),
                    DailyPlanRuleDraft(
                        ruleId = "shared-group-evening-link",
                        placement = PlanPlacement.EVENING,
                        item = PlanItem(
                            id = "shared-group-evening-item",
                            axis = PlanAxis.ADHKAR,
                            title = "المجموعة نفسها",
                            scheduledAt = "19:00",
                            adhkarGroupId = groupId,
                            adhkarProgressContextId = groupId
                        ),
                        recurrence = PlanRecurrence.Weekly(date, setOf(DayOfWeek.FRIDAY))
                    )
                )
            )
            val restored = DailyPlanRuleStore(context).load()
            val links = restored.routines.filter { it.items.singleOrNull()?.adhkarGroupId == groupId }
            assertEquals(2, links.size)
            assertEquals(setOf("07:00", "19:00"), links.map { it.items.single().scheduledAt }.toSet())
            assertEquals(setOf(PlanPlacement.MORNING, PlanPlacement.EVENING), links.map { it.placement }.toSet())
            assertTrue(links.all { it.items.single().canonicalContentId == null && it.items.single().sourcePlacementId == null })
            assertEquals(setOf(groupId), links.map { it.items.single().adhkarProgressContextId }.toSet())
            assertEquals(PlanRecurrence.Daily, links.single { it.id == "shared-group-morning-link" }.recurrence)
            assertEquals(
                PlanRecurrence.Weekly(date, setOf(DayOfWeek.FRIDAY)),
                links.single { it.id == "shared-group-evening-link" }.recurrence
            )
        } finally {
            if (original == null) rules.edit().remove("rule_bundle_v1").commit()
            else rules.edit().putString("rule_bundle_v1", original).commit()
            if (originalClosure == null) closures.edit().remove(closureKey).commit()
            else closures.edit().putString(closureKey, originalClosure).commit()
        }
    }

    @Test fun addingCanonicalGroupLinkPreservesExistingLegacyRuleProgressAndClosedSnapshots() {
        val date = LocalDate.now().plusDays(6012)
        val archivedDate = date.plusDays(1)
        val rules = context.getSharedPreferences("azkar_daily_plan_rules_v1", Context.MODE_PRIVATE)
        val closures = context.getSharedPreferences("azkar_daily_plan_closures_v1", Context.MODE_PRIVATE)
        val progress = context.getSharedPreferences("azkar_daily_plan_dhikr_progress_v1", Context.MODE_PRIVATE)
        val originalRules = rules.getString("rule_bundle_v1", null)
        val originalClosure = closures.getString("closed_$archivedDate", null)
        val originalProgress = progress.getString("day_$date", null)
        val archivedSnapshot = DailyPlanClosureSnapshot(
            archivedDate,
            "Africa/Cairo",
            1_800_000_000_100,
            """[{"id":"frozen-legacy-item","title":"أذكار قديمة"}]""",
            listOf(ClosedPlanAxisScore(PlanAxis.ADHKAR, 1, 1, 1.0)),
            1.0,
            1,
            1,
            progressSnapshotJson = """{"legacy":"preserved"}"""
        )
        try {
            val store = DailyPlanRuleStore(context)
            val closureStore = DailyPlanClosureStore(context)
            val authoring = DailyPlanRuleAuthoringRepository(store, closureStore)
            authoring.addOneTimeRule(
                date,
                "legacy-adhkar-rule",
                PlanPlacement.MORNING,
                PlanItem(
                    id = "legacy-adhkar-item",
                    axis = PlanAxis.ADHKAR,
                    title = "مجموعة قديمة",
                    canonicalContentId = "legacy-canonical-dhikr",
                    sourcePlacementId = "legacy-placement",
                    adhkarGroupId = "legacy-group",
                    adhkarProgressContextId = "legacy-group"
                )
            )
            DailyPlanDhikrProgressStore(context).apply(
                date,
                "legacy-canonical-dhikr",
                "legacy-progress-event",
                DailyPlanDhikrProgressStore.Action.INCREMENT,
                contextId = "legacy-group"
            )
            val progressBefore = DailyPlanDhikrProgressStore(context).rawDate(date)
            closureStore.close(archivedSnapshot)

            authoring.addOneTimeRule(
                date,
                "new-canonical-group-link",
                PlanPlacement.EVENING,
                PlanItem(
                    id = "new-canonical-group-link-item",
                    axis = PlanAxis.ADHKAR,
                    title = "وردي الجديد",
                    adhkarGroupId = "new-composite-group",
                    adhkarProgressContextId = "new-composite-group",
                    scheduledAt = "19:30"
                )
            )

            val restored = store.load()
            assertEquals(
                "legacy-placement",
                restored.scheduledRules.single { it.id == "legacy-adhkar-rule" }.items.single().sourcePlacementId
            )
            assertEquals(
                "legacy-group",
                restored.scheduledRules.single { it.id == "legacy-adhkar-rule" }.items.single().adhkarProgressContextId
            )
            assertEquals(progressBefore, DailyPlanDhikrProgressStore(context).rawDate(date))
            assertEquals(1, DailyPlanDhikrProgressStore(context).load(date).count("legacy-canonical-dhikr", "legacy-group"))
            assertEquals(archivedSnapshot, closureStore.load(archivedDate))
        } finally {
            if (originalRules == null) rules.edit().remove("rule_bundle_v1").commit()
            else rules.edit().putString("rule_bundle_v1", originalRules).commit()
            if (originalClosure == null) closures.edit().remove("closed_$archivedDate").commit()
            else closures.edit().putString("closed_$archivedDate", originalClosure).commit()
            if (originalProgress == null) progress.edit().remove("day_$date").commit()
            else progress.edit().putString("day_$date", originalProgress).commit()
        }
    }

}
