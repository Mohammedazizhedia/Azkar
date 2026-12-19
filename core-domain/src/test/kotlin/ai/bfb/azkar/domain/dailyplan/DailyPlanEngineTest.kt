package ai.bfb.azkar.domain.dailyplan

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class DailyPlanEngineTest {
    @Test fun customizedSnapshotWinsOverRollingTemplate() {
        val date = LocalDate.of(2026, 12, 11)
        val saved = DailyPlan(date, PlanDayKind.FRIDAY, emptyList(), true, 2)
        val resolved = DailyPlanEngine.resolvePlan(date, saved, listOf(PlanItem("x", PlanAxis.QURAN, "الملك")), 3)
        assertTrue(resolved.isCustomized)
        assertEquals(2, resolved.templateRevision)
        assertEquals(PlanDayKind.FRIDAY, resolved.dayKind)
    }

    @Test fun rollingTemplateResetsProgressAndDetectsFriday() {
        val date = LocalDate.of(2026, 12, 11)
        val resolved = DailyPlanEngine.resolvePlan(
            date, null, listOf(PlanItem("x", PlanAxis.QURAN, "الملك", completed = 2)), 4
        )
        assertEquals(PlanDayKind.FRIDAY, resolved.dayKind)
        assertEquals(0, resolved.items.single().completed)
        assertFalse(resolved.isCustomized)
    }

    @Test fun dedupUsesCanonicalIdNotTextSimilarity() {
        val items = listOf(
            PlanItem("a", PlanAxis.ADHKAR, "سبحان الله", "dhikr-1"),
            PlanItem("b", PlanAxis.ADHKAR, "سبحان الله", "dhikr-1"),
            PlanItem("c", PlanAxis.ADHKAR, "سبحان الله")
        )
        assertEquals(listOf("a", "c"), DailyPlanEngine.deduplicate(items).map { it.id })
    }

    @Test fun weightedSummaryRenormalizesMissingAxesAndCapsProgress() {
        val date = LocalDate.of(2026, 12, 9)
        val plan = DailyPlan(date, PlanDayKind.ORDINARY, listOf(
            PlanItem("p", PlanAxis.PRAYER, "الفجر", target = 1, completed = 2),
            PlanItem("d", PlanAxis.ADHKAR, "الصباح", target = 2, completed = 1)
        ), false, 1)
        val summary = DailyPlanEngine.summarize(plan, PlanWeights(0.5, 0.5, 0.0))
        assertEquals(0.75, summary.overallScore, 0.0001)
        assertEquals(1.0, summary.axes.first { it.axis == PlanAxis.PRAYER }.score, 0.0001)
    }

    @Test fun dedupDoesNotRemoveIdenticalIdsFromOtherAxes() {
        val items = listOf(
            PlanItem("d1", PlanAxis.ADHKAR, "ذكر", "shared-id"),
            PlanItem("q1", PlanAxis.QURAN, "سورة", "shared-id"),
            PlanItem("d2", PlanAxis.ADHKAR, "ذكر مكرر", "shared-id")
        )
        assertEquals(listOf("d1", "q1"), DailyPlanEngine.deduplicate(items).map { it.id })
    }

    @Test fun weightsRejectInfiniteAndNanValues() {
        assertFalse(runCatching { PlanWeights(Double.POSITIVE_INFINITY, 1.0, 1.0) }.isSuccess)
        assertFalse(runCatching { PlanWeights(Double.NaN, 1.0, 1.0) }.isSuccess)
    }

    @Test fun planRejectsDuplicateItemIds() {
        val date = LocalDate.of(2026, 12, 9)
        val duplicate = listOf(
            PlanItem("same", PlanAxis.PRAYER, "الفجر"),
            PlanItem("same", PlanAxis.ADHKAR, "الصباح")
        )
        assertFalse(runCatching {
            DailyPlan(date, PlanDayKind.ORDINARY, duplicate, false, 1)
        }.isSuccess)
    }

    @Test fun openTodayDoesNotErasePreviousConsistencyStreak() {
        val yesterday = LocalDate.of(2026, 12, 8)
        val today = yesterday.plusDays(1)
        fun summary(date: LocalDate, score: Double, closed: Boolean) = AccountabilitySummary(
            date, emptyList(), score, 1, 1, closed
        )
        val streak = DailyPlanEngine.consistencyStreak(
            listOf(summary(yesterday, .8, true), summary(today, .1, false)),
            today,
            .6
        )
        assertEquals(1, streak)
    }

    @Test fun closedTodayBelowThresholdResetsConsistencyStreak() {
        val yesterday = LocalDate.of(2026, 12, 8)
        val today = yesterday.plusDays(1)
        fun summary(date: LocalDate, score: Double, closed: Boolean) = AccountabilitySummary(
            date, emptyList(), score, 1, 1, closed
        )
        val streak = DailyPlanEngine.consistencyStreak(
            listOf(summary(yesterday, .8, true), summary(today, .4, true)),
            today,
            .6
        )
        assertEquals(0, streak)
    }

    @Test fun consistencyCountsOnlyClosedConsecutiveDays() {
        val start = LocalDate.of(2026, 12, 7)
        fun summary(date: LocalDate, score: Double, closed: Boolean) = AccountabilitySummary(
            date, emptyList(), score, 1, 1, closed
        )
        val streak = DailyPlanEngine.consistencyStreak(
            listOf(summary(start, .8, true), summary(start.plusDays(1), .9, true),
                summary(start.plusDays(2), .99, false)), start.plusDays(2), .6
        )
        assertEquals(2, streak)
        assertEquals(2, DailyPlanEngine.consistencyStreak(
            listOf(summary(start, .8, true), summary(start.plusDays(1), .9, true)),
            start.plusDays(1), .6
        ))
    }

    @Test fun explicitEidClassificationOverridesFridayAndTemplateIsFreshForThatDate() {
        val friday = LocalDate.of(2026, 12, 11)
        val plan = DailyPlanEngine.resolvePlan(
            friday,
            null,
            listOf(PlanItem("dhikr", PlanAxis.ADHKAR, "الصباح", completed = 2)),
            7,
            mapOf(friday to PlanDayKind.EID_ADHA)
        )
        assertEquals(PlanDayKind.EID_ADHA, plan.dayKind)
        assertEquals(0, plan.items.single().completed)
        assertEquals(7, plan.templateRevision)
    }

    @Test fun accountabilityRenormalizesToOnlyTheActiveAxisAndHandlesAnEmptyPlan() {
        val date = LocalDate.of(2026, 12, 9)
        val quranOnly = DailyPlan(
            date, PlanDayKind.ORDINARY,
            listOf(PlanItem("q", PlanAxis.QURAN, "ورد القرآن", target = 4, completed = 3)),
            false, 1
        )
        assertEquals(0.75, DailyPlanEngine.summarize(quranOnly).overallScore, 0.0001)

        val empty = DailyPlan(date, PlanDayKind.ORDINARY, emptyList(), false, 1)
        assertEquals(0.0, DailyPlanEngine.summarize(empty).overallScore, 0.0001)
        assertEquals(0, DailyPlanEngine.summarize(empty).totalItemCount)
    }

    @Test fun prayerCoachReturnsOneActionAndSkipsPreviouslySuggestedItems() {
        val candidates = listOf(
            PlanItem("fajr", PlanAxis.PRAYER, "الفجر"),
            PlanItem("adhan", PlanAxis.PRAYER, "إجابة الأذان", completed = 0),
            PlanItem("quran", PlanAxis.QURAN, "القرآن")
        )
        assertEquals("fajr", DailyPlanEngine.nextPrayerCoach(candidates)?.itemId)
        assertEquals("adhan", DailyPlanEngine.nextPrayerCoach(candidates, setOf("fajr"))?.itemId)
        assertEquals(null, DailyPlanEngine.nextPrayerCoach(candidates, setOf("fajr", "adhan")))
    }
    @Test fun legacyGroupedDhikrMetadataSurvivesProjectionWhileDailyCompletionResets() {
        val legacy = LegacyDailyPlanTaskPayload(
            legacyKind = "MORNING",
            detail = "أذكار الصباح",
            dhikrIds = listOf("d1", "d2", "d3"),
            completedDhikrIds = setOf("d1", "d3"),
            reminderMinutes = 15,
            benefit = "فضل الذكر",
            source = "مصدر قديم",
            priority = true,
            scheduleDayOffset = 1
        )
        val template = PlanItem(
            id = "legacy-morning",
            axis = PlanAxis.ADHKAR,
            title = "أذكار الصباح",
            target = 3,
            completed = 2,
            legacyPayload = legacy
        )
        val projection = DailyPlanEngine.resolvePlan(
            LocalDate.of(2026, 12, 14), null, listOf(template), 1
        )
        assertEquals(0, projection.items.single().completed)
        assertEquals(legacy, projection.items.single().legacyPayload)
        assertEquals(setOf("d1", "d3"), projection.items.single().legacyPayload?.completedDhikrIds)
    }

    @Test fun legacyQuranPageProgressRejectsPagesOutsideTheSavedRange() {
        val valid = LegacyQuranPageProgress(
            taskId = "quran-pages",
            firstPage = 10,
            lastPage = 14,
            visitedPages = setOf(10, 12, 14)
        )
        assertEquals(setOf(10, 12, 14), valid.visitedPages)
        assertFalse(runCatching {
            LegacyQuranPageProgress("quran-pages", 10, 14, setOf(9))
        }.isSuccess)
    }

    @Test fun legacyPayloadRejectsCompletedDhikrOutsideMembership() {
        assertFalse(runCatching {
            LegacyDailyPlanTaskPayload(
                legacyKind = "COLLECTION",
                detail = "مجموعة",
                dhikrIds = listOf("d1"),
                completedDhikrIds = setOf("d2")
            )
        }.isSuccess)
    }

}
