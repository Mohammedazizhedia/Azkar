package ai.bfb.azkar.domain.calendar

import ai.bfb.azkar.domain.content.DhikrPlacement
import ai.bfb.azkar.domain.content.HijriOccasionTrigger
import ai.bfb.azkar.domain.content.HijriOccasionTriggerType

/** Matches only explicit structured triggers; free-text notes are never guessed. */
object HijriOccasionMatcher {
    fun matches(trigger: HijriOccasionTrigger, day: IslamicCalendarDay): Boolean =
        when (trigger.type) {
            HijriOccasionTriggerType.ISLAMIC_EVENT ->
                day.event != IslamicCalendarEvent.NONE && trigger.eventKey == day.event.name
            HijriOccasionTriggerType.HIJRI_MONTH -> trigger.hijriMonth == day.hijriMonth
            HijriOccasionTriggerType.HIJRI_DATE ->
                trigger.hijriMonth == day.hijriMonth && trigger.hijriDay == day.hijriDay
            HijriOccasionTriggerType.HIJRI_DAY_RANGE ->
                trigger.hijriMonth == day.hijriMonth &&
                    day.hijriDay in trigger.startHijriDay!!..trigger.endHijriDay!!
            HijriOccasionTriggerType.WEEKDAY ->
                trigger.weekdayIso == day.gregorianDate.dayOfWeek.value
        }

    fun placementsForDay(
        placements: List<DhikrPlacement>,
        day: IslamicCalendarDay
    ): List<DhikrPlacement> = placements.filter { placement ->
        placement.occasionTriggers.any { matches(it, day) }
    }
}
