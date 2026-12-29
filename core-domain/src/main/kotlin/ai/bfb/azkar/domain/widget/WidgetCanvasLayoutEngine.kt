package ai.bfb.azkar.domain.widget

/**
 * Converts the editor's normalized canvas geometry into rows that can be
 * represented by Android RemoteViews through Jetpack Glance.
 *
 * This is intentionally a responsive row/column approximation, not an
 * arbitrary-position canvas. Coordinates and widths remain normalized so
 * the same design adapts to different launcher sizes.
 */
data class WidgetCanvasLayoutRow(
    val top: Int,
    val height: Int,
    val elements: List<WidgetCanvasElement>
) {
    init {
        require(top in 0..99)
        require(height in 1..100)
        require(elements.isNotEmpty())
    }
}

object WidgetCanvasLayoutEngine {
    fun arrange(
        elements: List<WidgetCanvasElement>,
        mode: WidgetCanvasLayoutMode
    ): List<WidgetCanvasLayoutRow> {
        val visible = elements.filter { it.visible }
        if (visible.isEmpty()) return emptyList()

        val rows = when (mode) {
            WidgetCanvasLayoutMode.SMART_GRID -> visible
                .groupBy { it.y }
                .toSortedMap()
                .map { (top, rowElements) ->
                    WidgetCanvasLayoutRow(
                        top = top,
                        height = rowElements.maxOf { it.height },
                        elements = rowElements.sortedWith(compareBy<WidgetCanvasElement> { it.x }.thenBy { it.zIndex })
                    )
                }
            WidgetCanvasLayoutMode.FREEFORM -> {
                val mutableRows = mutableListOf<MutableRow>()
                visible.sortedWith(compareBy<WidgetCanvasElement> { it.y }.thenBy { it.x }.thenBy { it.zIndex })
                    .forEach { element ->
                        val overlapping = mutableRows.lastOrNull { row ->
                            element.y < row.bottom && element.y + element.height > row.top
                        }
                        if (overlapping == null) {
                            mutableRows += MutableRow(element.y, element.y + element.height, mutableListOf(element))
                        } else {
                            overlapping.top = minOf(overlapping.top, element.y)
                            overlapping.bottom = maxOf(overlapping.bottom, element.y + element.height)
                            overlapping.elements += element
                        }
                    }
                mutableRows.sortedBy { it.top }.map { row ->
                    WidgetCanvasLayoutRow(
                        top = row.top,
                        height = (row.bottom - row.top).coerceAtLeast(1),
                        elements = row.elements.sortedWith(compareBy<WidgetCanvasElement> { it.x }.thenBy { it.zIndex })
                    )
                }
            }
        }
        return rows
    }

    private data class MutableRow(
        var top: Int,
        var bottom: Int,
        val elements: MutableList<WidgetCanvasElement>
    )
}
