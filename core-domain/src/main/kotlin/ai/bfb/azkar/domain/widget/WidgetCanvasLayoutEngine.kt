package ai.bfb.azkar.domain.widget

/**
 * Converts normalized editor geometry into responsive rows for the Glance renderer.
 *
 * Freeform elements that overlap vertically belong to the same render row. Connected
 * overlap groups are calculated transitively so a tall/bridging element cannot leave
 * two visually intersecting rows as separate RemoteViews rows.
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
    /** The launcher canvas has finite space; refuse additions rather than silently stacking them. */
    const val MAX_CANVAS_ELEMENTS = 24

    /** Adds a new element to the next free cell in a stable 3-column, 8-row starter grid. */
    fun createNextElement(
        elements: List<WidgetCanvasElement>,
        kind: WidgetCanvasElementKind,
        id: String
    ): WidgetCanvasElement? {
        if (elements.size >= MAX_CANVAS_ELEMENTS || elements.any { it.id == id }) return null
        val occupiedCells = elements.map { it.x to it.y }.toSet()
        val index = (0 until MAX_CANVAS_ELEMENTS).firstOrNull { cell ->
            val x = (cell % 3) * 33
            val y = (cell / 3) * 12
            (x to y) !in occupiedCells
        } ?: return null
        return WidgetCanvasElement(
            id = id,
            kind = kind,
            x = (index % 3) * 33,
            y = (index / 3) * 12,
            width = 32,
            height = 11,
            zIndex = (elements.maxOfOrNull { it.zIndex } ?: -1) + 1
        )
    }

    /** Move one element one step in the stable z-order; higher indices render in front. */
    fun moveLayer(elements: List<WidgetCanvasElement>, elementId: String, direction: Int): List<WidgetCanvasElement> {
        if (direction !in -1..1 || direction == 0) return elements
        val ordered = elements.withIndex()
            .sortedWith(compareBy<IndexedValue<WidgetCanvasElement>> { it.value.zIndex }.thenBy { it.index })
            .map { it.value }
            .toMutableList()
        val index = ordered.indexOfFirst { it.id == elementId }
        val target = index + direction
        if (index !in ordered.indices || target !in ordered.indices) return elements
        val moving = ordered.removeAt(index)
        ordered.add(target, moving)
        return ordered.mapIndexed { layer, element -> element.copy(zIndex = layer) }
    }

    fun arrange(
        elements: List<WidgetCanvasElement>,
        mode: WidgetCanvasLayoutMode
    ): List<WidgetCanvasLayoutRow> {
        val visible = elements.filter { it.visible }
        if (visible.isEmpty()) return emptyList()

        return when (mode) {
            WidgetCanvasLayoutMode.SMART_GRID -> visible
                .groupBy { it.y }
                .toSortedMap()
                .map { (top, rowElements) ->
                    WidgetCanvasLayoutRow(
                        top = top,
                        height = rowElements.maxOf { it.height },
                        elements = rowElements.sortedWith(elementOrder)
                    )
                }

            WidgetCanvasLayoutMode.FREEFORM -> arrangeFreeform(visible)
        }
    }

    private fun arrangeFreeform(elements: List<WidgetCanvasElement>): List<WidgetCanvasLayoutRow> {
        val parents = IntArray(elements.size) { it }

        fun root(index: Int): Int {
            var current = index
            while (parents[current] != current) {
                parents[current] = parents[parents[current]]
                current = parents[current]
            }
            return current
        }

        fun join(first: Int, second: Int) {
            val firstRoot = root(first)
            val secondRoot = root(second)
            if (firstRoot != secondRoot) {
                // Stable root selection keeps grouping deterministic for the same input.
                parents[maxOf(firstRoot, secondRoot)] = minOf(firstRoot, secondRoot)
            }
        }

        for (first in elements.indices) {
            val firstElement = elements[first]
            val firstBottom = firstElement.y + firstElement.height
            for (second in first + 1 until elements.size) {
                val secondElement = elements[second]
                val secondBottom = secondElement.y + secondElement.height
                val overlapsVertically =
                    firstElement.y < secondBottom && firstBottom > secondElement.y
                if (overlapsVertically) join(first, second)
            }
        }

        return elements.indices
            .groupBy(::root)
            .values
            .map { indices ->
                // A Glance Box draws later children over earlier ones; keep low layers first.
                val rowElements = indices.map(elements::get).sortedWith(
                    compareBy<WidgetCanvasElement> { it.zIndex }
                        .thenBy { it.x }
                        .thenBy { it.id }
                )
                val top = rowElements.minOf { it.y }
                val bottom = rowElements.maxOf { it.y + it.height }
                WidgetCanvasLayoutRow(
                    top = top,
                    height = (bottom - top).coerceAtLeast(1),
                    elements = rowElements
                )
            }
            .sortedWith(compareBy<WidgetCanvasLayoutRow> { it.top }
                .thenBy { it.elements.minOf { element -> element.x } }
                .thenBy { it.elements.minOf { element -> element.zIndex } })
    }

    private val elementOrder =
        compareBy<WidgetCanvasElement> { it.x }
            .thenBy { it.zIndex }
            .thenBy { it.id }
}
