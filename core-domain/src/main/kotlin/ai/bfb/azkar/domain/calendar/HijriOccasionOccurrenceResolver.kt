package ai.bfb.azkar.domain.calendar

import ai.bfb.azkar.domain.content.DhikrPlacement
import java.time.LocalDate

/**
 * Resolves upcoming occasion-linked placements from explicit structured source rules.
 * Free-text timing notes are deliberately not interpreted here.
 */
data class HijriOccasionOccurrence(
    val day: IslamicCalendarDay,
    val placements: List<DhikrPlacement>
)

object HijriOccasionOccurrenceResolver {
    fun upcoming(
        placements: List<DhikrPlacement>,
        startDate: LocalDate,
        dayCount: Int = 30,
        offsetDays: Int = 0
    ): List<HijriOccasionOccurrence> {
        require(dayCount in 1..366) { "The upcoming window must contain between 1 and 366 days." }
        require(offsetDays in -2..2) { "Hijri date adjustment must be between -2 and +2 days." }
        return (0 until dayCount).mapNotNull { index ->
            val day = IslamicCalendarEngine.dayFor(startDate.plusDays(index.toLong()), offsetDays)
            val matches = HijriOccasionMatcher.placementsForDay(placements, day)
            matches.takeIf { it.isNotEmpty() }?.let { HijriOccasionOccurrence(day, it) }
        }
    }
}
