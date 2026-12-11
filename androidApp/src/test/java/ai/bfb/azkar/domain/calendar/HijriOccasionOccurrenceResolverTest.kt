package ai.bfb.azkar.domain.calendar

import ai.bfb.azkar.domain.content.CountSelectionPolicy
import ai.bfb.azkar.domain.content.DhikrCollection
import ai.bfb.azkar.domain.content.DhikrPlacement
import ai.bfb.azkar.domain.content.HijriOccasionTrigger
import ai.bfb.azkar.domain.content.HijriOccasionTriggerType
import ai.bfb.azkar.domain.content.RepetitionDefinition
import java.time.LocalDate
import java.time.chrono.HijrahChronology
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HijriOccasionOccurrenceResolverTest {
    private fun placement(id: String, trigger: HijriOccasionTrigger? = null, timingNote: String? = null) =
        DhikrPlacement(
            id = id,
            dhikrId = "dhikr-$id",
            collection = DhikrCollection.GENERAL,
            position = 1,
            repetition = RepetitionDefinition(
                null,
                selectionPolicy = CountSelectionPolicy.EDITORIAL_REVIEW_REQUIRED
            ),
            timingNoteAr = timingNote,
            occasionTriggers = listOfNotNull(trigger)
        )

    @Test
    fun dayForUsesConfiguredHijriOffsetButKeepsGregorianDateAndWeekday() {
        val date = LocalDate.of(2026, 12, 11)
        val day = IslamicCalendarEngine.dayFor(date, offsetDays = 1)
        val expected = HijrahChronology.INSTANCE.date(date.plusDays(1))
        assertEquals(date, day.gregorianDate)
        assertEquals(expected.get(java.time.temporal.ChronoField.YEAR), day.hijriYear)
        assertEquals(expected.get(java.time.temporal.ChronoField.MONTH_OF_YEAR), day.hijriMonth)
        assertEquals(expected.get(java.time.temporal.ChronoField.DAY_OF_MONTH), day.hijriDay)
        assertTrue(day.isFriday)
    }

    @Test
    fun upcomingReturnsOnlyExplicitlyTaggedPlacementsOnMatchingHijriDays() {
        val firstRamadan = LocalDate.ofEpochDay(HijrahChronology.INSTANCE.date(1448, 9, 1).toEpochDay())
        val ramadan = placement(
            "ramadan",
            HijriOccasionTrigger("ramadan-month", HijriOccasionTriggerType.HIJRI_MONTH, hijriMonth = 9)
        )
        val unrelated = placement("unrelated", timingNote = "يقال في رمضان")
        val results = HijriOccasionOccurrenceResolver.upcoming(
            placements = listOf(ramadan, unrelated),
            startDate = firstRamadan,
            dayCount = 3
        )
        assertEquals(3, results.size)
        assertTrue(results.all { it.placements == listOf(ramadan) })
        assertEquals(listOf(1, 2, 3), results.map { it.day.hijriDay })
    }

    @Test
    fun exactDateTriggerAppearsOnlyOnItsMatchingDate() {
        val ashuraDate = LocalDate.ofEpochDay(HijrahChronology.INSTANCE.date(1448, 1, 10).toEpochDay())
        val ashura = placement(
            "ashura",
            HijriOccasionTrigger("ashura-date", HijriOccasionTriggerType.HIJRI_DATE, hijriMonth = 1, hijriDay = 10)
        )
        val results = HijriOccasionOccurrenceResolver.upcoming(
            placements = listOf(ashura),
            startDate = ashuraDate.minusDays(1),
            dayCount = 3
        )
        assertEquals(1, results.size)
        assertEquals(ashuraDate, results.single().day.gregorianDate)
    }

    @Test
    fun rejectsOutOfRangeWindows() {
        assertFalse(runCatching {
            HijriOccasionOccurrenceResolver.upcoming(emptyList(), LocalDate.of(2026, 12, 10), dayCount = 0)
        }.isSuccess)
        assertFalse(runCatching {
            HijriOccasionOccurrenceResolver.upcoming(emptyList(), LocalDate.of(2026, 12, 10), dayCount = 367)
        }.isSuccess)
    }
}
