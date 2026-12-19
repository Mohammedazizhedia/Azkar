package ai.bfb.azkar.domain.calendar

import ai.bfb.azkar.domain.content.CountSelectionPolicy
import ai.bfb.azkar.domain.content.DhikrCollection
import ai.bfb.azkar.domain.content.DhikrPlacement
import ai.bfb.azkar.domain.content.HijriOccasionTrigger
import ai.bfb.azkar.domain.content.HijriOccasionTriggerType
import ai.bfb.azkar.domain.content.RepetitionDefinition
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HijriOccasionMatcherTest {
    private fun placement(trigger: HijriOccasionTrigger) = DhikrPlacement(
        id = "placement-${trigger.id}",
        dhikrId = "dhikr-${trigger.id}",
        collection = DhikrCollection.GENERAL,
        position = 1,
        repetition = RepetitionDefinition(null, selectionPolicy = CountSelectionPolicy.EDITORIAL_REVIEW_REQUIRED),
        occasionTriggers = listOf(trigger)
    )

    private fun day(
        date: LocalDate,
        month: Int,
        day: Int,
        event: IslamicCalendarEvent = IslamicCalendarEvent.NONE
    ) = IslamicCalendarDay(date, 1448, month, day, event, date.dayOfWeek.value == 5, false)

    @Test
    fun matchesNamedIslamicEventOnlyOnThatEvent() {
        val trigger = HijriOccasionTrigger("arafah", HijriOccasionTriggerType.ISLAMIC_EVENT, eventKey = "ARAFAH")
        assertTrue(HijriOccasionMatcher.matches(trigger, day(LocalDate.of(2027, 5, 16), 12, 9, IslamicCalendarEvent.ARAFAH)))
        assertFalse(HijriOccasionMatcher.matches(trigger, day(LocalDate.of(2027, 5, 17), 12, 10, IslamicCalendarEvent.EID_ADHA)))
    }

    @Test
    fun matchesHijriMonthDateAndInclusiveDayRange() {
        val month = HijriOccasionTrigger("ramadan", HijriOccasionTriggerType.HIJRI_MONTH, hijriMonth = 9)
        val date = HijriOccasionTrigger("ashura", HijriOccasionTriggerType.HIJRI_DATE, hijriMonth = 1, hijriDay = 10)
        val range = HijriOccasionTrigger("first-ten", HijriOccasionTriggerType.HIJRI_DAY_RANGE, hijriMonth = 12, startHijriDay = 1, endHijriDay = 10)
        assertTrue(HijriOccasionMatcher.matches(month, day(LocalDate.of(2027, 2, 1), 9, 15)))
        assertTrue(HijriOccasionMatcher.matches(date, day(LocalDate.of(2027, 6, 1), 1, 10)))
        assertTrue(HijriOccasionMatcher.matches(range, day(LocalDate.of(2027, 5, 16), 12, 10)))
        assertFalse(HijriOccasionMatcher.matches(range, day(LocalDate.of(2027, 5, 17), 12, 11)))
    }

    @Test
    fun matchesWeekdayUsingIsoNumberingAndReturnsOnlyExplicitlyTaggedPlacements() {
        val friday = HijriOccasionTrigger("friday", HijriOccasionTriggerType.WEEKDAY, weekdayIso = 5)
        val other = placement(HijriOccasionTrigger("ramadan", HijriOccasionTriggerType.HIJRI_MONTH, hijriMonth = 9))
        val fridayPlacement = placement(friday)
        val context = day(LocalDate.of(2026, 12, 11), 6, 1)
        assertEquals(listOf(fridayPlacement), HijriOccasionMatcher.placementsForDay(listOf(other, fridayPlacement), context))
    }

    @Test
    fun rejectsInvalidTriggerRangesAndMissingEventKeys() {
        assertFalse(runCatching {
            HijriOccasionTrigger("bad", HijriOccasionTriggerType.HIJRI_DAY_RANGE, hijriMonth = 12, startHijriDay = 11, endHijriDay = 2)
        }.isSuccess)
        assertFalse(runCatching {
            HijriOccasionTrigger("bad-event", HijriOccasionTriggerType.ISLAMIC_EVENT)
        }.isSuccess)
    }
}
