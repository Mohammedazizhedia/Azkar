package ai.bfb.azkar.domain.widget

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WidgetCanvasLayoutEngineTest {
    private fun element(
        id: String,
        x: Int,
        y: Int,
        width: Int = 50,
        height: Int = 20,
        visible: Boolean = true,
        z: Int = 0
    ) = WidgetCanvasElement(
        id = id,
        kind = WidgetCanvasElementKind.FREE_TEXT,
        x = x,
        y = y,
        width = width,
        height = height,
        visible = visible,
        zIndex = z
    )

    @Test fun layerOrderMovesSelectedElementForwardAndBackwardWithoutChangingOtherProperties() {
        val elements = listOf(
            element("back", 0, 0, z = 0),
            element("middle", 0, 20, z = 1),
            element("front", 0, 40, z = 2)
        )
        val forward = WidgetCanvasLayoutEngine.moveLayer(elements, "middle", 1)
        assertEquals(listOf("back", "front", "middle"), forward.sortedBy { it.zIndex }.map { it.id })
        assertEquals(20, forward.first { it.id == "middle" }.y)
        val backward = WidgetCanvasLayoutEngine.moveLayer(forward, "middle", -1)
        assertEquals(listOf("back", "middle", "front"), backward.sortedBy { it.zIndex }.map { it.id })
    }

    @Test fun layerOrderKeepsBoundaryElementsAndUnknownIdsUnchanged() {
        val elements = listOf(element("back", 0, 0, z = 0), element("front", 0, 20, z = 1))
        assertEquals(elements, WidgetCanvasLayoutEngine.moveLayer(elements, "back", -1))
        assertEquals(elements, WidgetCanvasLayoutEngine.moveLayer(elements, "front", 1))
        assertEquals(elements, WidgetCanvasLayoutEngine.moveLayer(elements, "missing", 1))
    }

    @Test fun smartGridBuildsResponsiveRowsAndOrdersCellsFromLeftToRight() {
        val rows = WidgetCanvasLayoutEngine.arrange(
            listOf(element("right", 50, 0), element("lower", 0, 30), element("left", 0, 0)),
            WidgetCanvasLayoutMode.SMART_GRID
        )
        assertEquals(2, rows.size)
        assertEquals(listOf("left", "right"), rows[0].elements.map { it.id })
        assertEquals("lower", rows[1].elements.single().id)
        assertEquals(30, rows[1].top)
    }

    @Test fun freeformGroupsVerticallyOverlappingElementsAndKeepsIndependentRows() {
        val rows = WidgetCanvasLayoutEngine.arrange(
            listOf(
                element("base", 0, 10, height = 30),
                element("overlap", 50, 20, height = 20),
                element("next", 0, 60)
            ),
            WidgetCanvasLayoutMode.FREEFORM
        )
        assertEquals(2, rows.size)
        assertEquals(listOf("base", "overlap"), rows[0].elements.map { it.id })
        assertEquals(10, rows[0].top)
        assertEquals(30, rows[0].height)
        assertEquals("next", rows[1].elements.single().id)
    }

    @Test fun freeformOverlappingElementsAreOrderedBackToFrontByLayer() {
        val rows = WidgetCanvasLayoutEngine.arrange(
            listOf(
                element("front", 0, 0, z = 5),
                element("back", 50, 0, z = 1)
            ),
            WidgetCanvasLayoutMode.FREEFORM
        )
        assertEquals(listOf("back", "front"), rows.single().elements.map { it.id })
    }

    @Test fun freeformMergesEveryRowConnectedByABridgingElement() {
        val rows = WidgetCanvasLayoutEngine.arrange(
            listOf(
                element("first", 0, 0, height = 20),
                element("second", 0, 20, height = 20),
                element("bridge", 50, 15, height = 20)
            ),
            WidgetCanvasLayoutMode.FREEFORM
        )
        assertEquals(1, rows.size)
        assertEquals(0, rows.single().top)
        assertEquals(40, rows.single().height)
        assertEquals(listOf("first", "second", "bridge"), rows.single().elements.map { it.id })
    }

    @Test fun freeformDoesNotMergeRowsThatOnlyTouchAtTheirEdges() {
        val rows = WidgetCanvasLayoutEngine.arrange(
            listOf(element("first", 0, 0), element("second", 0, 20)),
            WidgetCanvasLayoutMode.FREEFORM
        )
        assertEquals(2, rows.size)
    }

    @Test fun hiddenElementsAreExcludedAndEmptyCanvasProducesNoRows() {
        assertTrue(
            WidgetCanvasLayoutEngine.arrange(
                listOf(element("hidden", 0, 0, visible = false)),
                WidgetCanvasLayoutMode.SMART_GRID
            ).isEmpty()
        )
        assertTrue(WidgetCanvasLayoutEngine.arrange(emptyList(), WidgetCanvasLayoutMode.FREEFORM).isEmpty())
    }

    @Test fun freeformRowsAreDeterministicForEqualCoordinates() {
        val input = listOf(element("z", 0, 0, z = 2), element("a", 0, 0, z = 1))
        val first = WidgetCanvasLayoutEngine.arrange(input, WidgetCanvasLayoutMode.FREEFORM)
        val second = WidgetCanvasLayoutEngine.arrange(input.reversed(), WidgetCanvasLayoutMode.FREEFORM)
        assertEquals(first.map { it.elements.map(WidgetCanvasElement::id) }, second.map { it.elements.map(WidgetCanvasElement::id) })
    }
 
    @Test fun repeatedAdditionsUseDistinctCellsAndStopBeforeCanvasOverflow() {
        val added = mutableListOf<WidgetCanvasElement>()
        repeat(WidgetCanvasLayoutEngine.MAX_CANVAS_ELEMENTS) { index ->
            added += requireNotNull(
                WidgetCanvasLayoutEngine.createNextElement(added, WidgetCanvasElementKind.FREE_TEXT, "item-$index")
            )
        }
        assertEquals(24, added.size)
        assertEquals(24, added.map { it.id }.distinct().size)
        assertEquals(3, added.map { it.x }.distinct().size)
        assertEquals(8, added.map { it.y }.distinct().size)
        assertEquals(24, added.map { it.x to it.y }.distinct().size)
        assertTrue(added.all { it.x in 0..66 && it.y in 0..84 })
        assertEquals(null, WidgetCanvasLayoutEngine.createNextElement(added, WidgetCanvasElementKind.CLOCK, "overflow"))
    }

    @Test fun addingAfterDeletingAnElementReusesTheFirstFreeCellWithoutCollision() {
        val added = mutableListOf<WidgetCanvasElement>()
        repeat(5) { index ->
            added += requireNotNull(
                WidgetCanvasLayoutEngine.createNextElement(added, WidgetCanvasElementKind.FREE_TEXT, "item-$index")
            )
        }
        val remaining = added.filterNot { it.id == "item-1" }.toMutableList()
        val replacement = requireNotNull(
            WidgetCanvasLayoutEngine.createNextElement(remaining, WidgetCanvasElementKind.CLOCK, "replacement")
        )
        assertEquals(added[1].x to added[1].y, replacement.x to replacement.y)
        assertEquals(remaining.size + 1, (remaining + replacement).map { it.x to it.y }.distinct().size)
    }

}
