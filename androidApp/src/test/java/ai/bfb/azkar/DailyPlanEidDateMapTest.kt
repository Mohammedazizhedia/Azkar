package ai.bfb.azkar

import ai.bfb.azkar.domain.dailyplan.PlanDayKind
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.chrono.HijrahChronology

class DailyPlanEidDateMapTest {
    @Test fun infersBothEidsWithinTheSelectedDateWindow() {
        val fitr = LocalDate.ofEpochDay(HijrahChronology.INSTANCE.date(1448, 10, 1).toEpochDay())
        val adha = LocalDate.ofEpochDay(HijrahChronology.INSTANCE.date(1448, 12, 10).toEpochDay())

        val dates = mergeDailyPlanEidDates(fitr, emptyMap(), hijriOffsetDays = 0)

        assertEquals(PlanDayKind.EID_FITR, dates[fitr])
        assertEquals(PlanDayKind.EID_ADHA, dates[adha])
    }

    @Test fun explicitManualEidClassificationOverridesInferredHijriDate() {
        val fitr = LocalDate.ofEpochDay(HijrahChronology.INSTANCE.date(1448, 10, 1).toEpochDay())
        val manual = mapOf(fitr to PlanDayKind.EID_ADHA)

        val dates = mergeDailyPlanEidDates(fitr, manual, hijriOffsetDays = 0)

        assertEquals(PlanDayKind.EID_ADHA, dates[fitr])
    }

    @Test fun manualDatesOutsideTheInferenceWindowArePreserved() {
        val selected = LocalDate.of(2026, 12, 9)
        val manualDate = selected.plusDays(500)
        val manual = mapOf(manualDate to PlanDayKind.EID_FITR)

        val dates = mergeDailyPlanEidDates(selected, manual, hijriOffsetDays = 0)

        assertEquals(PlanDayKind.EID_FITR, dates[manualDate])
    }

    @Test fun invalidHijriAdjustmentIsRejectedBeforeClassification() {
        val result = runCatching {
            mergeDailyPlanEidDates(LocalDate.of(2026, 12, 9), emptyMap(), hijriOffsetDays = 3)
        }
        assertEquals(true, result.isFailure)
    }
}
