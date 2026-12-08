package ai.bfb.azkar

/** A widget row derived only from the selected date's canonical Daily Plan task and its saved page range. */
internal data class QuranWirdWidgetItem(
    val taskId: String,
    val title: String,
    val visitedPages: Int?,
    val totalPages: Int?,
    val percent: Int?,
    val manuallyMarkedComplete: Boolean
)

internal fun quranWirdWidgetItems(
    tasks: List<DailyPlanTask>,
    progressByTaskId: Map<String, QuranTaskPageProgress>
): List<QuranWirdWidgetItem> =
    tasks.filter { it.kind.name.startsWith("QURAN_") }.map { task ->
        val progress = progressByTaskId[task.id]
        if (progress == null) {
            QuranWirdWidgetItem(
                taskId = task.id,
                title = task.title,
                visitedPages = null,
                totalPages = null,
                percent = null,
                // Quran task completion is page-range based in the canonical Daily Plan
                // progress model. A stale/manual task.completed flag must not imply reading.
                manuallyMarkedComplete = false
            )
        } else {
            val total = progress.lastPage - progress.firstPage + 1
            val visited = progress.visitedInRange.size
            QuranWirdWidgetItem(
                taskId = task.id,
                title = task.title,
                visitedPages = visited,
                totalPages = total,
                percent = (progress.fraction * 100).toInt(),
                manuallyMarkedComplete = false
            )
        }
    }
