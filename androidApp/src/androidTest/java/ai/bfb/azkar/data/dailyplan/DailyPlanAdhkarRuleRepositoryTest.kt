package ai.bfb.azkar.data.dailyplan

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import ai.bfb.azkar.domain.dailyplan.PlanAxis
import ai.bfb.azkar.domain.dailyplan.PlanItem
import ai.bfb.azkar.domain.dailyplan.PlanPlacement
import ai.bfb.azkar.domain.dailyplan.PlanRecurrence
import ai.bfb.azkar.domain.dailyplan.RoutineTemplateRule
import ai.bfb.azkar.domain.dailyplan.ScheduledPlanRule
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
class DailyPlanAdhkarRuleRepositoryTest {
    private val context get() = ApplicationProvider.getApplicationContext<Context>()

    @Test fun movesOnlyWithinMatchingPlacementAndRemovesWithoutTouchingOtherRules() {
        val date = LocalDate.of(2199, 4, 12)
        val prefs = context.getSharedPreferences("adhkar_rule_order_test", Context.MODE_PRIVATE)
        val closurePrefs = context.getSharedPreferences("adhkar_rule_order_closure_test", Context.MODE_PRIVATE)
        val oldRules = prefs.getString("rule_bundle_v1", null)
        val oldClosure = closurePrefs.getString("closed_$date", null)
        try {
            val store = DailyPlanRuleStore(context, prefs)
            val closure = DailyPlanClosureStore(context, closurePrefs)
            val rules = listOf("a", "b", "c").mapIndexed { index, id ->
                RoutineTemplateRule(
                    id = "adhkar-$id",
                    revision = 1,
                    placement = PlanPlacement.MORNING,
                    items = listOf(PlanItem("item-$id", PlanAxis.ADHKAR, "ذكر $id", canonicalContentId = "v11:$id")),
                    activeFrom = date,
                    recurrence = PlanRecurrence.Daily
                )
            }
            val unrelated = RoutineTemplateRule(
                id = "quran-other",
                revision = 1,
                placement = PlanPlacement.QURAN,
                items = listOf(PlanItem("quran", PlanAxis.QURAN, "ورد")),
                activeFrom = date,
                recurrence = PlanRecurrence.Daily
            )
            store.save(DailyPlanRuleBundle(routines = rules + unrelated))
            val repository = DailyPlanAdhkarRuleRepository(store, closure)

            repository.moveRoutineItemOrRule(date, "adhkar-c", "item-c", -1)
            assertEquals(
                listOf("adhkar-a", "adhkar-c", "adhkar-b", "quran-other"),
                store.load().routines.map { it.id }
            )

            repository.removeRoutineItem(date, "adhkar-c", "item-c")
            assertEquals(
                listOf("adhkar-a", "adhkar-b", "quran-other"),
                store.load().routines.map { it.id }
            )
        } finally {
            if (oldRules == null) prefs.edit().remove("rule_bundle_v1").commit()
            else prefs.edit().putString("rule_bundle_v1", oldRules).commit()
            if (oldClosure == null) closurePrefs.edit().remove("closed_$date").commit()
            else closurePrefs.edit().putString("closed_$date", oldClosure).commit()
        }
    }

    @Test fun movingOneDhikrToAnotherPeriodSplitsRuleAndPreservesProgressAndSibling() {
        val date = LocalDate.of(2199, 4, 14)
        val prefs = context.getSharedPreferences("adhkar_rule_move_period_test", Context.MODE_PRIVATE)
        val closurePrefs = context.getSharedPreferences("adhkar_rule_move_period_closure_test", Context.MODE_PRIVATE)
        val oldRules = prefs.getString("rule_bundle_v1", null)
        val oldClosure = closurePrefs.getString("closed_$date", null)
        try {
            val store = DailyPlanRuleStore(context, prefs)
            val closure = DailyPlanClosureStore(context, closurePrefs)
            val moving = PlanItem(
                id = "move-me",
                axis = PlanAxis.ADHKAR,
                title = "الذكر المنقول",
                canonicalContentId = "v11:moving",
                target = 5,
                completed = 3,
                sourcePlacementId = "placement-moving"
            )
            val sibling = PlanItem(
                id = "stay-here",
                axis = PlanAxis.ADHKAR,
                title = "الذكر المتبقي",
                canonicalContentId = "v11:sibling",
                sourcePlacementId = "placement-sibling"
            )
            store.save(DailyPlanRuleBundle(routines = listOf(
                RoutineTemplateRule(
                    id = "morning-rule",
                    revision = 4,
                    placement = PlanPlacement.MORNING,
                    items = listOf(moving, sibling),
                    activeFrom = date,
                    recurrence = PlanRecurrence.Daily
                )
            )))
            val repository = DailyPlanAdhkarRuleRepository(store, closure)
            repository.updateItem(
                date,
                "morning-rule",
                "move-me",
                moving.copy(target = 7, completed = 0),
                PlanPlacement.EVENING
            )

            val saved = store.load().routines
            assertEquals(2, saved.size)
            assertEquals(PlanPlacement.MORNING, saved[0].placement)
            assertEquals(5, saved[0].revision)
            assertEquals(listOf("stay-here"), saved[0].items.map { it.id })
            assertEquals(PlanPlacement.EVENING, saved[1].placement)
            assertEquals(listOf("move-me"), saved[1].items.map { it.id })
            assertEquals(7, saved[1].items.single().target)
            assertEquals(3, saved[1].items.single().completed)
            assertEquals("v11:moving", saved[1].items.single().canonicalContentId)
        } finally {
            if (oldRules == null) prefs.edit().remove("rule_bundle_v1").commit()
            else prefs.edit().putString("rule_bundle_v1", oldRules).commit()
            if (oldClosure == null) closurePrefs.edit().remove("closed_$date").commit()
            else closurePrefs.edit().putString("closed_$date", oldClosure).commit()
        }
    }


    @Test fun editingDhikrPersistsRecurrenceAndEndDate() {
        val date = LocalDate.of(2199, 5, 3)
        val activeUntil = date.plusMonths(3)
        val prefs = context.getSharedPreferences("adhkar_rule_schedule_edit_test", Context.MODE_PRIVATE)
        val closurePrefs = context.getSharedPreferences("adhkar_rule_schedule_edit_closure_test", Context.MODE_PRIVATE)
        val oldRules = prefs.getString("rule_bundle_v1", null)
        val oldClosure = closurePrefs.getString("closed_$date", null)
        try {
            val store = DailyPlanRuleStore(context, prefs)
            val closure = DailyPlanClosureStore(context, closurePrefs)
            val item = PlanItem(
                id = "scheduled-item",
                axis = PlanAxis.ADHKAR,
                title = "ذكر محفوظ",
                canonicalContentId = "v11:dhikr",
                sourcePlacementId = "placement-dhikr"
            )
            val sibling = PlanItem(
                id = "schedule-sibling",
                axis = PlanAxis.ADHKAR,
                title = "ذكر شقيق",
                canonicalContentId = "v11:sibling",
                sourcePlacementId = "placement-sibling"
            )
            store.save(DailyPlanRuleBundle(routines = listOf(
                RoutineTemplateRule(
                    id = "schedule-edit-rule",
                    revision = 1,
                    placement = PlanPlacement.MORNING,
                    items = listOf(item, sibling),
                    activeFrom = date,
                    recurrence = PlanRecurrence.Daily
                )
            )))
            val weekly = PlanRecurrence.Weekly(
                anchorDate = date,
                daysOfWeek = setOf(java.time.DayOfWeek.MONDAY, java.time.DayOfWeek.FRIDAY),
                intervalWeeks = 2
            )
            DailyPlanAdhkarRuleRepository(store, closure).updateItem(
                date = date,
                ruleId = "schedule-edit-rule",
                itemId = item.id,
                replacement = item.copy(title = "ذكر بعد التعديل"),
                newRecurrence = weekly,
                newActiveUntil = activeUntil,
                updateSchedule = true
            )

            val saved = store.load().routines
            assertEquals(2, saved.size)
            val originalRule = saved.single { it.id == "schedule-edit-rule" }
            val editedRule = saved.single { it.id != "schedule-edit-rule" }
            assertEquals(PlanRecurrence.Daily, originalRule.recurrence)
            assertEquals(null, originalRule.activeUntil)
            assertEquals(listOf("schedule-sibling"), originalRule.items.map { it.id })
            assertEquals(weekly, editedRule.recurrence)
            assertEquals(activeUntil, editedRule.activeUntil)
            assertEquals("ذكر بعد التعديل", editedRule.items.single().title)
        } finally {
            if (oldRules == null) prefs.edit().remove("rule_bundle_v1").commit()
            else prefs.edit().putString("rule_bundle_v1", oldRules).commit()
            if (oldClosure == null) closurePrefs.edit().remove("closed_$date").commit()
            else closurePrefs.edit().putString("closed_$date", oldClosure).commit()
        }
    }


    @Test fun editingScheduledDhikrRecurrenceDoesNotChangeSiblingItems() {
        val date = LocalDate.of(2199, 6, 7)
        val activeUntil = date.plusMonths(2)
        val prefs = context.getSharedPreferences("adhkar_scheduled_edit_test", Context.MODE_PRIVATE)
        val closurePrefs = context.getSharedPreferences("adhkar_scheduled_edit_closure_test", Context.MODE_PRIVATE)
        val oldRules = prefs.getString("rule_bundle_v1", null)
        val oldClosure = closurePrefs.getString("closed_$date", null)
        try {
            val store = DailyPlanRuleStore(context, prefs)
            val closure = DailyPlanClosureStore(context, closurePrefs)
            val edited = PlanItem("scheduled-edit", PlanAxis.ADHKAR, "ذكر مجدول", canonicalContentId = "v11:scheduled")
            val sibling = PlanItem("scheduled-sibling", PlanAxis.ADHKAR, "ذكر آخر", canonicalContentId = "v11:sibling")
            store.save(DailyPlanRuleBundle(scheduledRules = listOf(
                ScheduledPlanRule(
                    id = "scheduled-shared-rule",
                    placement = PlanPlacement.THROUGHOUT_DAY,
                    items = listOf(edited, sibling),
                    recurrence = PlanRecurrence.Daily,
                    activeFrom = date
                )
            )))
            val weekly = PlanRecurrence.Weekly(
                anchorDate = date,
                daysOfWeek = setOf(java.time.DayOfWeek.TUESDAY, java.time.DayOfWeek.SATURDAY),
                intervalWeeks = 2
            )
            DailyPlanAdhkarRuleRepository(store, closure).updateItem(
                date = date,
                ruleId = "scheduled-shared-rule",
                itemId = edited.id,
                replacement = edited.copy(title = "ذكر مجدول بعد التعديل"),
                newRecurrence = weekly,
                newActiveUntil = activeUntil,
                updateSchedule = true
            )
            val saved = store.load().scheduledRules
            assertEquals(2, saved.size)
            val original = saved.single { it.id == "scheduled-shared-rule" }
            val updated = saved.single { it.id != "scheduled-shared-rule" }
            assertEquals(PlanRecurrence.Daily, original.recurrence)
            assertEquals(null, original.activeUntil)
            assertEquals(listOf(sibling.id), original.items.map { it.id })
            assertEquals(weekly, updated.recurrence)
            assertEquals(activeUntil, updated.activeUntil)
            assertEquals(listOf(edited.id), updated.items.map { it.id })
        } finally {
            if (oldRules == null) prefs.edit().remove("rule_bundle_v1").commit()
            else prefs.edit().putString("rule_bundle_v1", oldRules).commit()
            if (oldClosure == null) closurePrefs.edit().remove("closed_$date").commit()
            else closurePrefs.edit().putString("closed_$date", oldClosure).commit()
        }
    }

    @Test fun rejectsMutationsForClosedDates() {
        val date = LocalDate.of(2199, 4, 13)
        val prefs = context.getSharedPreferences("adhkar_rule_closed_test", Context.MODE_PRIVATE)
        val closurePrefs = context.getSharedPreferences("adhkar_rule_closed_closure_test", Context.MODE_PRIVATE)
        val oldRules = prefs.getString("rule_bundle_v1", null)
        val oldClosure = closurePrefs.getString("closed_$date", null)
        try {
            val store = DailyPlanRuleStore(context, prefs)
            val closure = DailyPlanClosureStore(context, closurePrefs)
            store.save(DailyPlanRuleBundle(routines = listOf(
                RoutineTemplateRule(
                    id = "adhkar-closed",
                    revision = 1,
                    placement = PlanPlacement.MORNING,
                    items = listOf(PlanItem("closed-item", PlanAxis.ADHKAR, "ذكر")),
                    activeFrom = date,
                    recurrence = PlanRecurrence.Daily
                )
            )))
            closure.close(DailyPlanClosureSnapshot(
                date = date,
                timezoneId = "Africa/Cairo",
                closedAtEpochMillis = System.currentTimeMillis().coerceAtLeast(1),
                planJson = "[]",
                axisScores = emptyList(),
                overallScore = 0.0,
                recordedItemCount = 0,
                totalItemCount = 0
            ))
            val repository = DailyPlanAdhkarRuleRepository(store, closure)
            org.junit.Assert.assertThrows(IllegalStateException::class.java) {
                repository.removeRoutineItem(date, "adhkar-closed", "closed-item")
            }
        } finally {
            if (oldRules == null) prefs.edit().remove("rule_bundle_v1").commit()
            else prefs.edit().putString("rule_bundle_v1", oldRules).commit()
            if (oldClosure == null) closurePrefs.edit().remove("closed_$date").commit()
            else closurePrefs.edit().putString("closed_$date", oldClosure).commit()
        }
    }

    @Test fun changingRoutineToOnceMovesEditedItemIntoScheduledRulesAndKeepsSiblingRoutine() {
        val date = LocalDate.of(2199, 7, 8)
        val prefs = context.getSharedPreferences("adhkar_routine_to_once_test", Context.MODE_PRIVATE)
        val closurePrefs = context.getSharedPreferences("adhkar_routine_to_once_closure_test", Context.MODE_PRIVATE)
        val oldRules = prefs.getString("rule_bundle_v1", null)
        val oldClosure = closurePrefs.getString("closed_$date", null)
        try {
            val store = DailyPlanRuleStore(context, prefs)
            val item = PlanItem("routine-item", PlanAxis.ADHKAR, "ذكر", canonicalContentId = "v13:dhikr", sourcePlacementId = "v13:dhikr--morning", scheduledAt = "07:30", completed = 2)
            val sibling = PlanItem("routine-sibling", PlanAxis.ADHKAR, "ذكر آخر", canonicalContentId = "v13:sibling", sourcePlacementId = "v13:sibling--morning")
            store.save(DailyPlanRuleBundle(routines = listOf(
                RoutineTemplateRule("routine-source", 3, PlanPlacement.MORNING, listOf(item, sibling), activeFrom = date, recurrence = PlanRecurrence.Daily)
            )))
            DailyPlanAdhkarRuleRepository(store, DailyPlanClosureStore(context, closurePrefs)).updateItem(
                date, "routine-source", item.id, item.copy(title = "ذكر مرة واحدة"),
                newRecurrence = PlanRecurrence.Once(date), newActiveUntil = null, updateSchedule = true
            )
            val saved = store.load()
            assertEquals(listOf(sibling.id), saved.routines.single().items.map { it.id })
            val scheduled = saved.scheduledRules.single()
            assertEquals(PlanRecurrence.Once(date), scheduled.recurrence)
            assertEquals(item.id, scheduled.items.single().id)
            assertEquals("ذكر مرة واحدة", scheduled.items.single().title)
            assertEquals(2, scheduled.items.single().completed)
        } finally {
            if (oldRules == null) prefs.edit().remove("rule_bundle_v1").commit() else prefs.edit().putString("rule_bundle_v1", oldRules).commit()
            if (oldClosure == null) closurePrefs.edit().remove("closed_$date").commit() else closurePrefs.edit().putString("closed_$date", oldClosure).commit()
        }
    }

    @Test fun changingScheduledOnceToRoutineMovesEditedItemIntoRoutinesAndKeepsSiblingScheduled() {
        val date = LocalDate.of(2199, 7, 9)
        val prefs = context.getSharedPreferences("adhkar_once_to_routine_test", Context.MODE_PRIVATE)
        val closurePrefs = context.getSharedPreferences("adhkar_once_to_routine_closure_test", Context.MODE_PRIVATE)
        val oldRules = prefs.getString("rule_bundle_v1", null)
        val oldClosure = closurePrefs.getString("closed_$date", null)
        try {
            val store = DailyPlanRuleStore(context, prefs)
            val item = PlanItem("once-item", PlanAxis.ADHKAR, "ذكر", canonicalContentId = "v13:dhikr", sourcePlacementId = "v13:dhikr--evening", scheduledAt = "20:15", completed = 1)
            val sibling = PlanItem("once-sibling", PlanAxis.ADHKAR, "ذكر آخر", canonicalContentId = "v13:sibling", sourcePlacementId = "v13:sibling--evening")
            store.save(DailyPlanRuleBundle(scheduledRules = listOf(
                ScheduledPlanRule("scheduled-source", PlanPlacement.EVENING, listOf(item, sibling), PlanRecurrence.Once(date), activeFrom = date)
            )))
            val weekly = PlanRecurrence.Weekly(date, setOf(java.time.DayOfWeek.MONDAY, java.time.DayOfWeek.THURSDAY))
            DailyPlanAdhkarRuleRepository(store, DailyPlanClosureStore(context, closurePrefs)).updateItem(
                date, "scheduled-source", item.id, item.copy(title = "ذكر متكرر"),
                newRecurrence = weekly, newActiveUntil = date.plusMonths(2), updateSchedule = true
            )
            val saved = store.load()
            assertEquals(listOf(sibling.id), saved.scheduledRules.single().items.map { it.id })
            val routine = saved.routines.single()
            assertEquals(weekly, routine.recurrence)
            assertEquals(date.plusMonths(2), routine.activeUntil)
            assertEquals(item.id, routine.items.single().id)
            assertEquals("ذكر متكرر", routine.items.single().title)
            assertEquals(1, routine.items.single().completed)
        } finally {
            if (oldRules == null) prefs.edit().remove("rule_bundle_v1").commit() else prefs.edit().putString("rule_bundle_v1", oldRules).commit()
            if (oldClosure == null) closurePrefs.edit().remove("closed_$date").commit() else closurePrefs.edit().putString("closed_$date", oldClosure).commit()
        }
    }

}
