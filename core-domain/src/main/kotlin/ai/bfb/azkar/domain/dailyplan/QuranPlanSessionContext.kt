package ai.bfb.azkar.domain.dailyplan

import java.time.LocalDate

/**
 * Immutable identity passed from a V2 projected Quran plan item to its reader session.
 *
 * The projection ID is deliberately distinct from a legacy DailyPlanTask ID: two
 * placements of the same canonical Quran source must never share page progress.
 */
data class QuranPlanSessionContext(
    val date: LocalDate,
    val projectionId: String,
    val sourceItemId: String,
    val firstPage: Int,
    val lastPage: Int
) {
    init {
        require(projectionId.isNotBlank()) { "Quran projection ID must not be blank." }
        require(sourceItemId.isNotBlank()) { "Quran source item ID must not be blank." }
        require(firstPage in 1..604 && lastPage in firstPage..604)
    }

    fun requirePageInRange(page: Int) {
        require(page in firstPage..lastPage) {
            "Visited page is outside the resolved Quran target."
        }
    }

    companion object {
        fun fromProjection(
            date: LocalDate,
            projected: ProjectedPlanItem,
            firstPage: Int,
            lastPage: Int
        ): QuranPlanSessionContext {
            require(projected.item.axis == PlanAxis.QURAN) {
                "Only a projected Quran item can open a Quran reader session."
            }
            return QuranPlanSessionContext(
                date = date,
                projectionId = projected.projectionId,
                sourceItemId = projected.item.id,
                firstPage = firstPage,
                lastPage = lastPage
            )
        }
    }
}
