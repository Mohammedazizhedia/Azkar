package ai.bfb.azkar.domain.dailyplan

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import java.time.LocalDate

class DailyPlanQuranRuleEditorTest {
    private val date = LocalDate.of(2026, 12, 16)

    private fun item(id: String, title: String = id, reference: String = "18") = PlanItem(
        id = id,
        axis = PlanAxis.QURAN,
        title = title,
        target = 10,
        completed = 7,
        quranTarget = QuranPlanTarget(QuranPlanTargetKind.SURAH, reference)
    )

    @Test fun createsOneTimeQuranRuleWithNativeTargetAndNoProgress() {
        val rule = DailyPlanQuranRuleEditor.createOneTimeRule("kahf-friday", date, item("kahf"))
        assertEquals(PlanPlacement.QURAN, rule.placement)
        assertEquals(PlanRecurrence.Once(date), rule.recurrence)
        assertEquals(QuranPlanTarget(QuranPlanTargetKind.SURAH, "18"), rule.items.single().quranTarget)
        assertEquals(0, rule.items.single().completed)
    }

    @Test fun addUpdateRemoveAndReorderPreserveStableItemIds() {
        val original = RoutineTemplateRule(
            "daily-quran", 2, PlanPlacement.QURAN, listOf(item("one"), item("two"))
        )
        val added = DailyPlanQuranRuleEditor.addItem(original, item("three"))
        val edited = DailyPlanQuranRuleEditor.updateItem(added, "two", item("two", "البقرة", "2"))
        val reordered = DailyPlanQuranRuleEditor.reorderItems(edited, listOf("three", "two", "one"))
        assertEquals(listOf("three", "two", "one"), reordered.items.map { it.id })
        assertEquals("البقرة", reordered.items[1].title)
        assertEquals(0, reordered.items[1].completed)
        val removed = DailyPlanQuranRuleEditor.removeItem(reordered, "two")
        assertEquals(listOf("three", "one"), removed.items.map { it.id })
        assertEquals(listOf("one", "two"), original.items.map { it.id })
    }

    @Test fun rejectsQuranItemWithoutNativeTargetOrWithWrongAxis() {
        assertThrows(IllegalArgumentException::class.java) {
            DailyPlanQuranRuleEditor.createOneTimeRule(
                "bad", date, PlanItem("bad", PlanAxis.QURAN, "بدون هدف")
            )
        }
        assertThrows(IllegalArgumentException::class.java) {
            DailyPlanQuranRuleEditor.createOneTimeRule(
                "bad", date, PlanItem("bad", PlanAxis.ADHKAR, "ذكر")
            )
        }
    }

    @Test fun rejectsChangingIdentityOrIncompleteReorder() {
        val rule = ScheduledPlanRule(
            "once", PlanPlacement.QURAN, listOf(item("a"), item("b")), PlanRecurrence.Once(date)
        )
        assertThrows(IllegalArgumentException::class.java) {
            DailyPlanQuranRuleEditor.updateItem(rule, "a", item("replacement"))
        }
        assertThrows(IllegalArgumentException::class.java) {
            DailyPlanQuranRuleEditor.reorderItems(rule, listOf("a"))
        }
    }

    @Test fun refusesEditingRulesOutsideQuranPlacement() {
        val rule = RoutineTemplateRule(
            "morning", 1, PlanPlacement.MORNING, listOf(PlanItem("a", PlanAxis.ADHKAR, "ذكر"))
        )
        assertThrows(IllegalArgumentException::class.java) {
            DailyPlanQuranRuleEditor.addItem(rule, item("q"))
        }
    }
    @Test fun createsWeeklyQuranRoutineThatRepeatsEverySelectedWeekday() {
        val rule = DailyPlanQuranRuleEditor.createRoutineRule(
            ruleId = "kahf-every-friday",
            activeFrom = date,
            item = item("kahf", "سورة الكهف"),
            recurrence = PlanRecurrence.Weekly(
                anchorDate = date,
                daysOfWeek = setOf(java.time.DayOfWeek.FRIDAY)
            )
        )
        assertEquals(PlanPlacement.QURAN, rule.placement)
        assertEquals(PlanRecurrence.Weekly(date, setOf(java.time.DayOfWeek.FRIDAY)), rule.recurrence)
        assertEquals(0, rule.items.single().completed)
        assertEquals(true, rule.appliesOn(LocalDate.of(2026, 12, 18)))
        assertEquals(true, rule.appliesOn(LocalDate.of(2026, 12, 25)))
        assertEquals(false, rule.appliesOn(LocalDate.of(2026, 12, 24)))
    }

    @Test fun routineCreationRejectsOnceAndInvalidActiveRange() {
        assertThrows(IllegalArgumentException::class.java) {
            DailyPlanQuranRuleEditor.createRoutineRule(
                "not-routine", date, item("q"), PlanRecurrence.Once(date)
            )
        }
        assertThrows(IllegalArgumentException::class.java) {
            DailyPlanQuranRuleEditor.createRoutineRule(
                "bad-range", date, item("q"), PlanRecurrence.Daily, activeUntil = date.minusDays(1)
            )
        }
    }

}
