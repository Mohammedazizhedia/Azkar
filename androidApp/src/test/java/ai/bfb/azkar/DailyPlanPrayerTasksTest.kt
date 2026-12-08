package ai.bfb.azkar

import ai.bfb.azkar.domain.prayer.FardPrayer
import ai.bfb.azkar.domain.prayer.NightPrayerRecord
import ai.bfb.azkar.domain.prayer.PrayerAccountabilityDay
import ai.bfb.azkar.domain.prayer.PrayerOutcome
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class DailyPlanPrayerTasksTest {
    private val date = LocalDate.of(2026, 12, 8)

    @Test
    fun createsOnlySelectedPrayerAndSubtasksWithStableIdentity() {
        val tasks = createPrayerDailyPlanTasks(
            date = date,
            selectedPrayers = setOf(FardPrayer.FAJR, FardPrayer.MAGHRIB),
            selectedSubtasks = setOf(
                DailyTaskKind.PRAYER_FARD,
                DailyTaskKind.PRAYER_ADHAN_RESPONSE,
                DailyTaskKind.PRAYER_RAWATIB_BEFORE,
                DailyTaskKind.PRAYER_RAWATIB_AFTER
            ),
            schedule = null
        )
        assertTrue(tasks.all { it.prayerName == "FAJR" || it.prayerName == "MAGHRIB" })
        assertTrue(tasks.any { it.prayerName == "FAJR" && it.kind == DailyTaskKind.PRAYER_RAWATIB_BEFORE })
        assertTrue(tasks.any { it.prayerName == "MAGHRIB" && it.kind == DailyTaskKind.PRAYER_RAWATIB_AFTER })
        assertTrue(tasks.none { it.kind == DailyTaskKind.PRAYER_QIYAM })
        assertEquals(tasks.size, tasks.map { it.id }.distinct().size)
    }

    @Test
    fun mergeDoesNotDuplicatePrayerSubtasks() {
        val selection = createPrayerDailyPlanTasks(
            date,
            setOf(FardPrayer.FAJR),
            setOf(DailyTaskKind.PRAYER_FARD, DailyTaskKind.PRAYER_ADHAN_RESPONSE),
            null
        )
        val merged = mergeDailyPlanTasksByDhikrId(selection, selection)
        assertEquals(selection.size, merged.size)
    }

    @Test
    fun prayerTaskProgressReadsThePrayerAccountabilityRecord() {
        val day = PrayerAccountabilityDay.empty(date).replace(
            PrayerAccountabilityDay.empty(date).record(FardPrayer.FAJR).copy(
                outcome = PrayerOutcome.IN_JAMAAH,
                firstJamaahCompleted = true,
                rawatibBeforeCompleted = 1,
                adhanResponseCompleted = true,
                duaAfterAdhanCompleted = true,
                postPrayerAdhkarCompleted = true
            )
        )
        val tasks = createPrayerDailyPlanTasks(
            date,
            setOf(FardPrayer.FAJR),
            setOf(
                DailyTaskKind.PRAYER_FARD,
                DailyTaskKind.PRAYER_FIRST_JAMAAH,
                DailyTaskKind.PRAYER_RAWATIB_BEFORE,
                DailyTaskKind.PRAYER_ADHAN_RESPONSE,
                DailyTaskKind.PRAYER_WASILA_DUA,
                DailyTaskKind.PRAYER_POST_ADHKAR
            ),
            null
        ).associateBy { it.kind }

        assertEquals(1f, dailyPlanTaskProgress(tasks.getValue(DailyTaskKind.PRAYER_FARD), emptyMap(), prayerDay = day), 0.0001f)
        assertEquals(1f, dailyPlanTaskProgress(tasks.getValue(DailyTaskKind.PRAYER_FIRST_JAMAAH), emptyMap(), prayerDay = day), 0.0001f)
        assertEquals(0.5f, dailyPlanTaskProgress(tasks.getValue(DailyTaskKind.PRAYER_RAWATIB_BEFORE), emptyMap(), prayerDay = day), 0.0001f)
        assertEquals(1f, dailyPlanTaskProgress(tasks.getValue(DailyTaskKind.PRAYER_ADHAN_RESPONSE), emptyMap(), prayerDay = day), 0.0001f)
        assertEquals(1f, dailyPlanTaskProgress(tasks.getValue(DailyTaskKind.PRAYER_WASILA_DUA), emptyMap(), prayerDay = day), 0.0001f)
        assertEquals(1f, dailyPlanTaskProgress(tasks.getValue(DailyTaskKind.PRAYER_POST_ADHKAR), emptyMap(), prayerDay = day), 0.0001f)
    }

    @Test
    fun nightTasksUseRecordedNightPrayerProgress() {
        val empty = PrayerAccountabilityDay.empty(date)
        val day = empty.copy(night = NightPrayerRecord(date, shafAndWitrRakaat = 3, qiyamRakaat = 4))
        val tasks = createPrayerDailyPlanTasks(
            date,
            emptySet(),
            setOf(DailyTaskKind.PRAYER_QIYAM, DailyTaskKind.PRAYER_SHAF_WITR),
            null
        )
        assertEquals(2, tasks.size)
        assertTrue(tasks.all { it.prayerName == "NIGHT" })
        assertTrue(tasks.all { dailyPlanTaskProgress(it, emptyMap(), prayerDay = day) >= 0.9999f })
    }
}
