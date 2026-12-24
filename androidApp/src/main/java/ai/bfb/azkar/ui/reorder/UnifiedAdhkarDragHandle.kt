package ai.bfb.azkar.ui.reorder

import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

enum class UnifiedAdhkarDragAxis { VERTICAL, HORIZONTAL }

/**
 * Shared Compose drag lifecycle for Adhkar ordering surfaces.
 * Each layout supplies its coordinate resolver; gesture tracking, cancellation,
 * target notification and drop dispatch remain identical.
 */
fun Modifier.unifiedAdhkarDragHandle(
    itemId: String,
    handleCenter: Float,
    targetIds: List<String>,
    resolveTarget: (draggedPosition: Float) -> String?,
    onDrop: (targetId: String) -> Unit,
    onTargetChanged: (String?) -> Unit,
    axis: UnifiedAdhkarDragAxis = UnifiedAdhkarDragAxis.VERTICAL,
    onAutoScroll: suspend (draggedPosition: Float) -> Unit = {}
): Modifier = pointerInput(itemId, handleCenter, targetIds, axis) {
    coroutineScope {
        var draggedPosition = handleCenter
        var targetId: String? = itemId
        var dragging = false
        var hasMoved = false
        var autoScrollJob: kotlinx.coroutines.Job? = null

        fun updateTarget() {
            val next = resolveTarget(draggedPosition)?.takeIf { it in targetIds }
            targetId = next
            onTargetChanged(next)
        }

        detectDragGesturesAfterLongPress(
            onDragStart = { touchOffset ->
                val touchDelta = if (axis == UnifiedAdhkarDragAxis.HORIZONTAL) {
                    touchOffset.x - size.width / 2f
                } else {
                    touchOffset.y - size.height / 2f
                }
                draggedPosition = handleCenter + touchDelta
                targetId = itemId
                dragging = true
                hasMoved = false
                onTargetChanged(itemId)
                autoScrollJob = launch {
                    while (isActive && dragging) {
                        if (hasMoved) {
                            onAutoScroll(draggedPosition)
                            updateTarget()
                        }
                        delay(16)
                    }
                }
            },
            onDrag = { change, dragAmount ->
                change.consume()
                draggedPosition += if (axis == UnifiedAdhkarDragAxis.HORIZONTAL) dragAmount.x else dragAmount.y
                hasMoved = true
                updateTarget()
            },
            onDragEnd = {
                dragging = false
                autoScrollJob?.cancel()
                targetId?.takeIf { it != itemId }?.let(onDrop)
                targetId = null
                onTargetChanged(null)
            },
            onDragCancel = {
                dragging = false
                autoScrollJob?.cancel()
                targetId = null
                onTargetChanged(null)
            }
        )
    }
}
