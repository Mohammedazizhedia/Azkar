package ai.bfb.azkar

import ai.bfb.azkar.domain.prayer.*
import java.time.LocalDate
import java.time.LocalDateTime
import org.junit.Assert.assertEquals
import org.junit.Test

class DailyPlanPrayerProgressTest {
    private val date = LocalDate.of(2026, 12, 8)

    @Test fun fiveFardsAndRawatibAreIncludedInTheDailyPlanProgress() {
        val empty = PrayerAccountabilityDay.empty(date)
        assertEquals(
            listOf(0f),
            prayerDailyPlanProgressValues(empty)
        )
        val allFards = empty.prayers.map { record ->
            PrayerAccountabilityEngine.setOutcome(record, PrayerOutcome.IN_JAMAAH)
        }
        val completeRawatib = allFards.map { record ->
            PrayerAccountabilityEngine.setRawatib(
                record,
                before = record.prayer.rawatibBeforeRequired,
                after = record.prayer.rawatibAfterRequired
            )
        }
        val completeDay = empty.copy(prayers = completeRawatib)
        val summary = summarizeDailyPlanProgressIncludingPrayer(
            tasks = emptyList(),
            counterProgress = emptyMap(),
            counterTargets = emptyMap(),
            quranProgress = emptyMap(),
            planDate = date,
            today = date,
            now = LocalDateTime.of(date, java.time.LocalTime.NOON),
            prayerDay = completeDay
        )
        assertEquals(6, summary.completed)
        assertEquals(0, summary.partial)
        assertEquals(0, summary.notStarted)
        assertEquals(100, summary.percent)
    }

    @Test fun notYetAndMissedFardsDoNotCountAsCompletedAndMissedRemainsVisible() {
        val empty = PrayerAccountabilityDay.empty(date)
        val day = empty.replace(
            PrayerAccountabilityEngine.setOutcome(empty.record(FardPrayer.FAJR), PrayerOutcome.ON_TIME)
        ).replace(
            PrayerAccountabilityEngine.setOutcome(empty.record(FardPrayer.DHUHR), PrayerOutcome.NOT_YET)
        ).replace(
            PrayerAccountabilityEngine.setOutcome(empty.record(FardPrayer.ASR), PrayerOutcome.MISSED, MissedPrayerReason.WORK_OR_TRAVEL)
        )
        val withRawatib = day.replace(
            PrayerAccountabilityEngine.setRawatib(day.record(FardPrayer.FAJR), before = 2)
        ).replace(
            PrayerAccountabilityEngine.setRawatib(day.record(FardPrayer.DHUHR), before = 2)
        ).replace(
            PrayerAccountabilityEngine.setRawatib(day.record(FardPrayer.MAGHRIB), after = 2)
        )
        val summary = summarizeDailyPlanProgressIncludingPrayer(
            tasks = emptyList(),
            counterProgress = emptyMap(),
            counterTargets = emptyMap(),
            quranProgress = emptyMap(),
            planDate = date,
            today = date,
            now = LocalDateTime.of(date, java.time.LocalTime.NOON),
            prayerDay = withRawatib
        )
        assertEquals(1, summary.completed)
        assertEquals(1, summary.partial)
        assertEquals(1, summary.notStarted)
        assertEquals(1, summary.missed)
        assertEquals(50, summary.percent)
    }

    @Test fun notRecordedAndNotYetFardsAreNeutralInPlanPercentage() {
        val day = PrayerAccountabilityDay.empty(date).replace(
            PrayerAccountabilityEngine.setOutcome(
                PrayerAccountabilityDay.empty(date).record(FardPrayer.FAJR),
                PrayerOutcome.NOT_YET
            )
        )
        assertEquals(listOf(0f), prayerDailyPlanProgressValues(day))
    }

    @Test fun missingPrayerStoreDataDoesNotChangeExistingDhikrPlanProgress() {
        val summary = summarizeDailyPlanProgressIncludingPrayer(
            tasks = emptyList(),
            counterProgress = emptyMap(),
            counterTargets = emptyMap(),
            quranProgress = emptyMap(),
            planDate = date,
            today = date,
            now = LocalDateTime.of(date, java.time.LocalTime.NOON),
            prayerDay = null
        )
        assertEquals(0, summary.completed)
        assertEquals(0, summary.percent)
    }
}
