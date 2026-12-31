package ai.bfb.azkar

import ai.bfb.azkar.data.dailyplan.ProjectedQuranPageProgress
import ai.bfb.azkar.domain.dailyplan.PlanAxis
import ai.bfb.azkar.domain.dailyplan.ProjectedPlanItem

/** A widget row derived only from a V2 Quran projection and its projection-scoped page progress. */
internal data class QuranWirdWidgetItem(
    val taskId: String,
    val title: String,
    val visitedPages: Int?,
    val totalPages: Int?,
    val percent: Int?,
    val manuallyMarkedComplete: Boolean
)

internal fun quranWirdWidgetItems(
    items: List<ProjectedPlanItem>,
    progressByProjectionId: Map<String, ProjectedQuranPageProgress>
): List<QuranWirdWidgetItem> =
    items.filter { it.item.axis == PlanAxis.QURAN }.map { projected ->
        val progress = progressByProjectionId[projected.projectionId]
        if (progress == null) {
            QuranWirdWidgetItem(
                taskId = projected.projectionId,
                title = projected.item.title,
                visitedPages = null,
                totalPages = null,
                percent = null,
                manuallyMarkedComplete = false
            )
        } else {
            val total = progress.lastPage - progress.firstPage + 1
            val visited = progress.visitedPages.size
            QuranWirdWidgetItem(
                taskId = projected.projectionId,
                title = projected.item.title,
                visitedPages = visited,
                totalPages = total,
                percent = (visited * 100 / total).coerceIn(0, 100),
                manuallyMarkedComplete = false
            )
        }
    }


internal data class AdhkarWirdWidgetItem(
    val projectionId: String,
    val placementId: String,
    val canonicalDhikrId: String,
    val progressContextId: String?,
    val title: String,
    val target: Int
)

internal fun adhkarWirdWidgetItems(items: List<ProjectedPlanItem>): List<AdhkarWirdWidgetItem> =
    items.asSequence()
        .filter { it.item.axis == PlanAxis.ADHKAR }
        .mapNotNull { projected ->
            val placementId = projected.item.sourcePlacementId ?: return@mapNotNull null
            val canonicalId = projected.item.canonicalContentId ?: return@mapNotNull null
            AdhkarWirdWidgetItem(
                projected.projectionId, placementId, canonicalId,
                projected.item.adhkarProgressContextId, projected.item.title,
                projected.item.target.coerceAtLeast(1)
            )
        }
        .distinctBy { it.canonicalDhikrId + "|" + it.progressContextId.orEmpty() }
        .toList()
