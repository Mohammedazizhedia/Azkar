package ai.bfb.azkar.domain.prayer

import java.time.LocalDate
import java.time.Instant
import java.time.ZoneId
import org.junit.Assert.*
import org.junit.Test

class PrayerAccountabilityTest {
    private val date = LocalDate.of(2026, 12, 6)

    @Test fun followUpAfterMidnightRemainsAttachedToOriginalPrayerDate() {
        val zone = ZoneId.of("Africa/Cairo")
        val prayerAt = Instant.parse("2026-12-06T21:50:00Z") // 23:50 local time
        val followUpAt = prayerAt.plusSeconds(30 * 60L) // crosses midnight locally
        assertEquals(LocalDate.of(2026, 12, 6), accountabilityDateForPrayer(prayerAt, zone))
        assertEquals(LocalDate.of(2026, 12, 7), followUpAt.atZone(zone).toLocalDate())
    }

    @Test fun emptyDayContainsExactlyFiveDistinctFards() {
        val day = PrayerAccountabilityDay.empty(date)
        assertEquals(5, day.prayers.size)
        assertEquals(FardPrayer.entries.toSet(), day.prayers.map { it.prayer }.toSet())
        assertEquals(12, day.prayers.sumOf { it.prayer.rawatibRequired })
    }

    @Test fun jamaahIsCountedAsOnTimeAndNotMissed() {
        val record = PrayerAccountabilityEngine.setOutcome(
            PrayerAccountabilityRecord(date, FardPrayer.FAJR),
            PrayerOutcome.IN_JAMAAH
        )
        assertEquals(PrayerOutcome.IN_JAMAAH, record.outcome)
        assertNull(record.missedReason)
        assertFalse(record.makeupCompleted)
    }

    @Test fun firstJamaahGoalIsTrackedSeparatelyFromJamaahOutcome() {
        val jamaah = PrayerAccountabilityEngine.setOutcome(
            PrayerAccountabilityRecord(date, FardPrayer.FAJR),
            PrayerOutcome.IN_JAMAAH
        )
        val completed = PrayerAccountabilityEngine.setFirstJamaahCompleted(jamaah, true)
        assertEquals(PrayerOutcome.IN_JAMAAH, completed.outcome)
        assertTrue(completed.firstJamaahCompleted)
        val changedToOnTime = PrayerAccountabilityEngine.setOutcome(completed, PrayerOutcome.ON_TIME)
        assertFalse(changedToOnTime.firstJamaahCompleted)
    }

    @Test(expected = IllegalArgumentException::class)
    fun firstJamaahGoalCannotBeMarkedForAnOnTimeSoloPrayer() {
        PrayerAccountabilityEngine.setFirstJamaahCompleted(
            PrayerAccountabilityRecord(date, FardPrayer.FAJR, outcome = PrayerOutcome.ON_TIME),
            true
        )
    }

    @Test fun adhanAndPostPrayerCompletionAreCountedSeparately() {
        val empty = PrayerAccountabilityDay.empty(date)
        val day = empty.replace(
            empty.record(FardPrayer.FAJR).copy(
                adhanResponseCompleted = true,
                duaAfterAdhanCompleted = true,
                postPrayerAdhkarCompleted = true
            )
        )
        val summary = PrayerAccountabilityEngine.summarize(listOf(day))
        assertEquals(1, summary.adhanResponseCount)
        assertEquals(1, summary.duaAfterAdhanCount)
        assertEquals(1, summary.postPrayerAdhkarCount)
    }

    @Test fun missedPrayerCanBeResolvedWithoutChangingItsReason() {
        val missed = PrayerAccountabilityEngine.setOutcome(
            PrayerAccountabilityRecord(date, FardPrayer.ASR),
            PrayerOutcome.MISSED,
            MissedPrayerReason.WORK_OR_TRAVEL
        )
        val resolved = PrayerAccountabilityEngine.setMakeupCompleted(missed, true)
        assertTrue(resolved.makeupCompleted)
        assertEquals(MissedPrayerReason.WORK_OR_TRAVEL, resolved.missedReason)
    }

    @Test fun rawatibCountsAreBoundedByTheEstablishedTwelveRakaatStructure() {
        val day = PrayerAccountabilityDay.empty(date)
        val updated = day.replace(
            PrayerAccountabilityEngine.setRawatib(
                day.record(FardPrayer.DHUHR),
                before = 9,
                after = 2
            )
        )
        assertEquals(4, updated.record(FardPrayer.DHUHR).rawatibBeforeCompleted)
        assertEquals(2, updated.record(FardPrayer.DHUHR).rawatibAfterCompleted)
        assertEquals(12, updated.prayers.sumOf { it.prayer.rawatibRequired })
    }

    @Test fun followUpIsEnabledByDefaultAfterThirtyMinutes() {
        val config = PostPrayerFollowUpConfig()
        assertTrue(config.enabled)
        assertEquals(30, config.defaultDelayMinutes)
        assertTrue(config.isEnabledFor(FardPrayer.FAJR))
    }

    @Test fun followUpDefaultsToThirtyMinutesAndSupportsPerPrayerOverrides() {
        val config = PostPrayerFollowUpConfig(
            enabled = true,
            perPrayerDelayMinutes = mapOf(FardPrayer.FAJR to 45)
        )
        assertEquals(30, config.delayFor(FardPrayer.MAGHRIB))
        assertEquals(45, config.delayFor(FardPrayer.FAJR))
        assertTrue(config.isEnabledFor(FardPrayer.ISHA))
    }

    @Test fun summaryIncludesAdditionalNawafilAndNightPrayerSeparately() {
        val day = PrayerAccountabilityDay.empty(date).replace(
            PrayerAccountabilityDay.empty(date).record(FardPrayer.FAJR).copy(additionalNawafilRakaat = 4)
        ).copy(night = NightPrayerRecord(date, shafAndWitrRakaat = 3, qiyamRakaat = 8))
        val summary = PrayerAccountabilityEngine.summarize(listOf(day))
        assertEquals(4, summary.additionalNawafilRakaat)
        assertEquals(3, summary.shafAndWitrRakaat)
        assertEquals(8, summary.qiyamRakaat)
    }

    @Test fun notYetIsNotCountedAsMissedOrInTheFinalizedPercentageDenominator() {
        val empty = PrayerAccountabilityDay.empty(date)
        val day = empty.replace(
            PrayerAccountabilityEngine.setOutcome(empty.record(FardPrayer.FAJR), PrayerOutcome.NOT_YET)
        ).replace(
            PrayerAccountabilityEngine.setOutcome(empty.record(FardPrayer.DHUHR), PrayerOutcome.IN_JAMAAH)
        )
        val summary = PrayerAccountabilityEngine.summarize(listOf(day))
        assertEquals(2, summary.recordedFards)
        assertEquals(1, summary.notYetCount)
        assertEquals(0, summary.missedCount)
        assertEquals(100, summary.onTimePercent)
    }

    @Test fun summaryExcludesUnrecordedSlotsFromOutcomePercentages() {
        val day = PrayerAccountabilityDay.empty(date)
        val updated = day.replace(
            PrayerAccountabilityEngine.setOutcome(day.record(FardPrayer.FAJR), PrayerOutcome.IN_JAMAAH)
        ).replace(
            PrayerAccountabilityEngine.setOutcome(day.record(FardPrayer.DHUHR), PrayerOutcome.MISSED, MissedPrayerReason.SLEEP)
        )
        val summary = PrayerAccountabilityEngine.summarize(listOf(updated))
        assertEquals(2, summary.recordedFards)
        assertEquals(50, summary.jamaahPercent)
        assertEquals(50, summary.onTimePercent)
        assertEquals(1, summary.unresolvedMissedCount)
    }
    @Test fun missedPrayerReportListsAllMissedRecordsNewestFirstAndKeepsMakeupState() {
        val olderDate = date.minusDays(2)
        val newerDate = date.minusDays(1)
        val older = PrayerAccountabilityDay.empty(olderDate).replace(
            PrayerAccountabilityRecord(
                olderDate,
                FardPrayer.ISHA,
                outcome = PrayerOutcome.MISSED,
                missedReason = MissedPrayerReason.SLEEP
            )
        )
        val newer = PrayerAccountabilityDay.empty(newerDate).replace(
            PrayerAccountabilityRecord(
                newerDate,
                FardPrayer.FAJR,
                outcome = PrayerOutcome.MISSED,
                missedReason = MissedPrayerReason.WORK_OR_TRAVEL,
                makeupCompleted = true
            )
        )
        val report = missedPrayerRecords(listOf(older, newer))
        assertEquals(listOf(newerDate, olderDate), report.map { it.date })
        assertEquals(listOf(FardPrayer.FAJR, FardPrayer.ISHA), report.map { it.prayer })
        assertTrue(report.first().makeupCompleted)
        assertEquals(MissedPrayerReason.WORK_OR_TRAVEL, report.first().missedReason)
    }


}
