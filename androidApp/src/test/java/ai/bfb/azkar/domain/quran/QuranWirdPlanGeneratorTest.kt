package ai.bfb.azkar.domain.quran

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.Month
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class QuranWirdPlanGeneratorTest {
    @Test
    fun generatesTomorrowPagesAfterTodaysSequentialRange() {
        val today = LocalDate.of(2026, 12, 7)
        val config = QuranWirdScheduleConfig(
            variableUnit = QuranWirdUnit.PAGES,
            variableAmountPerDay = 10,
            currentCursor = 1,
            fixedAndDayRules = emptyList()
        )
        val tomorrow = QuranWirdPlanGenerator.generateForDate(config, today.plusDays(1), dayOffset = 1).single()
        assertEquals(QuranWirdTargetKind.PAGES, tomorrow.targetKind)
        assertEquals(11, tomorrow.rangeStart)
        assertEquals(20, tomorrow.rangeEnd)
    }

    @Test
    fun projectsLaterFutureDaysWithoutRepeatingTheFirstDailyRange() {
        val date = LocalDate.of(2026, 12, 7)
        val config = QuranWirdScheduleConfig(
            variableUnit = QuranWirdUnit.PAGES,
            variableAmountPerDay = 10,
            currentCursor = 1,
            fixedAndDayRules = emptyList()
        )
        val dayThree = QuranWirdPlanGenerator.generateForDate(config, date.plusDays(2), dayOffset = 2).single()
        assertEquals(21, dayThree.rangeStart)
        assertEquals(30, dayThree.rangeEnd)
    }

    @Test
    fun createsOneDeepLinkableTaskPerJuzOrHizbUnit() {
        val date = LocalDate.of(2026, 12, 7)
        val juz = QuranWirdPlanGenerator.generateForDate(
            QuranWirdScheduleConfig(variableUnit = QuranWirdUnit.JUZ, variableAmountPerDay = 2, fixedAndDayRules = emptyList()),
            date
        )
        assertEquals(listOf(1, 2), juz.map { it.rangeStart })
        assertTrue(juz.all { it.targetKind == QuranWirdTargetKind.JUZ })

        val hizb = QuranWirdPlanGenerator.generateForDate(
            QuranWirdScheduleConfig(variableUnit = QuranWirdUnit.HIZB, variableAmountPerDay = 2, fixedAndDayRules = emptyList()),
            date
        )
        assertEquals(listOf(1, 2), hizb.map { it.rangeStart })
        assertTrue(hizb.all { it.targetKind == QuranWirdTargetKind.HIZB })
    }

    @Test
    fun defaultFixedRulesRespectDaysOfWeek() {
        val friday = LocalDate.of(2026, 12, 11)
        val thursday = friday.minusDays(1)
        val fridayRules = QuranWirdPlanGenerator.generateForDate(
            QuranWirdScheduleConfig(variableAmountPerDay = 1), friday
        ).filterNot { it.isVariableSequential }
        val thursdayRules = QuranWirdPlanGenerator.generateForDate(
            QuranWirdScheduleConfig(variableAmountPerDay = 1), thursday
        ).filterNot { it.isVariableSequential }
        assertTrue(fridayRules.any { it.rangeStart == 18 })
        assertFalse(thursdayRules.any { it.rangeStart == 18 })
        assertTrue(thursdayRules.any { it.rangeStart == 67 })
    }


    @Test
    fun fixedSurahRulesSupportDailyWeeklyMonthlyAndYearlyRecurrence() {
        val monthly = QuranScheduledSurahRule(
            id = "monthly_test",
            surahNumber = 36,
            surahNameAr = QuranSurahCatalog.name(36),
            recurrence = QuranRuleRecurrence.MONTHLY,
            dayOfMonth = 12
        )
        val yearly = QuranScheduledSurahRule(
            id = "yearly_test",
            surahNumber = 18,
            surahNameAr = QuranSurahCatalog.name(18),
            recurrence = QuranRuleRecurrence.YEARLY,
            dayOfMonth = 18,
            monthOfYear = 2
        )
        assertTrue(monthly.appliesTo(LocalDate.of(2027, 1, 12)))
        assertFalse(monthly.appliesTo(LocalDate.of(2027, 1, 13)))
        assertTrue(yearly.appliesTo(LocalDate.of(2027, Month.FEBRUARY, 18)))
        assertFalse(yearly.appliesTo(LocalDate.of(2027, Month.MARCH, 18)))

        val monthlyGenerated = QuranWirdPlanGenerator.generateForDate(
            QuranWirdScheduleConfig(variableAmountPerDay = 1, fixedAndDayRules = listOf(monthly)),
            LocalDate.of(2027, 1, 12)
        ).filterNot { it.isVariableSequential }
        assertEquals(listOf(36), monthlyGenerated.map { it.rangeStart })
    }

    @Test
    fun surahCatalogContainsAll114NamesInCanonicalNumberOrder() {
        assertEquals(114, QuranSurahCatalog.namesAr.size)
        assertEquals("الفاتحة", QuranSurahCatalog.name(1))
        assertEquals("الناس", QuranSurahCatalog.name(114))
    }

    @Test
    fun wrapsAtTheEndWithoutSkippingRemainingPagesOrUnits() {
        val date = LocalDate.of(2026, 12, 7)
        val config = QuranWirdScheduleConfig(
            variableUnit = QuranWirdUnit.PAGES,
            variableAmountPerDay = 10,
            currentCursor = 601,
            fixedAndDayRules = emptyList()
        )
        val ranges = QuranWirdPlanGenerator.generateForDate(config, date)
        assertEquals(listOf(601 to 604, 1 to 6), ranges.map { it.rangeStart to it.rangeEnd })
        assertEquals(7, QuranWirdPlanGenerator.advanceCursorAfterCompletion(config).currentCursor)

        val juz = QuranWirdPlanGenerator.generateForDate(
            QuranWirdScheduleConfig(variableUnit = QuranWirdUnit.JUZ, variableAmountPerDay = 4, currentCursor = 29, fixedAndDayRules = emptyList()),
            date
        )
        assertEquals(listOf(29, 30, 1, 2), juz.map { it.rangeStart })
    }

    @Test
    fun advancesSequentialCursorWithoutChangingUnit() {
        val config = QuranWirdScheduleConfig(variableUnit = QuranWirdUnit.PAGES, variableAmountPerDay = 10, currentCursor = 1)
        val next = QuranWirdPlanGenerator.advanceCursorAfterCompletion(config)
        assertEquals(11, next.currentCursor)
        assertEquals(QuranWirdUnit.PAGES, next.variableUnit)
    }
}
