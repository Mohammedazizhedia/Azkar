package ai.bfb.azkar.ui.reorder

import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * The shared Compose drag lifecycle for Adhkar ordering surfaces.
 *
 * Callers provide geometry/target resolution for their own layout, while
 * gesture start, tracking, cancellation, target notification and drop are
 * identical across surfaces.
 */
fun Modifier.unifiedAdhkarDragHandle(
    itemId: String,
    handleCenterY: Float,
    targetIds: List<String>,
    resolveTarget: (draggedCenterY: Float) -> String?,
    onDrop: (targetId: String) -> Unit,
    onTargetChanged: (String?) -> Unit,
    onAutoScroll: suspend (draggedCenterY: Float) -> Unit = {}
): Modifier = pointerInput(itemId, handleCenterY, targetIds) {
    coroutineScope {
        var draggedCenterY = handleCenterY
        var targetId: String? = itemId
        var dragging = false
        var autoScrollJob: kotlinx.coroutines.Job? = null

        fun updateTarget() {
            val next = resolveTarget(draggedCenterY)?.takeIf { it in targetIds && it != itemId }
            targetId = next
            onTargetChanged(next ?: itemId)
        }

        detectDragGesturesAfterLongPress(
            onDragStart = { touchOffset ->
                draggedCenterY = handleCenterY + touchOffset.y - size.height / 2f
                targetId = itemId
                dragging = true
                onTargetChanged(itemId)
                autoScrollJob = launch {
                    while (isActive && dragging) {
                        onAutoScroll(draggedCenterY)
                        updateTarget()
                        delay(16)
                    }
                }
            },
            onDrag = { change, dragAmount ->
                change.consume()
                draggedCenterY += dragAmount.y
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
