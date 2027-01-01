package ai.bfb.azkar.quranws

import android.graphics.Rect
import android.view.View
import android.widget.TextView
import androidx.core.view.ViewCompat
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import androidx.customview.widget.ExploreByTouchHelper
import ws.quran.qvp.QvpHit
import ws.quran.qvp.QvpPageView

/**
 * Exposes QVP's own visible word geometry and Arabic labels as virtual descendants of the
 * existing page container. The Quran remains rendered only by QVP.
 */
internal class QuranWsWordAccessibility(
    host: View,
    private val pageView: QvpPageView
) : ExploreByTouchHelper(host) {
    init {
        host.importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_YES
        pageView.importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
        pageView.isFocusable = false
        ViewCompat.setAccessibilityDelegate(host, this)
    }

    fun refresh() {
        invalidateRoot()
    }

    override fun getVirtualViewAt(x: Float, y: Float): Int {
        val page = pageView.page ?: return INVALID_ID
        return runCatching {
            page.hitAreasView().firstOrNull { area ->
                x >= area.x0 && x <= area.x1 && y >= area.y0 && y <= area.y1
            }?.word ?: INVALID_ID
        }.getOrDefault(INVALID_ID)
    }

    override fun getVisibleVirtualViews(virtualViewIds: MutableList<Int>) {
        val page = pageView.page ?: return
        runCatching {
            page.hitAreasView().forEach { area ->
                if (area.word in page.words.indices &&
                    area.x1 > 0f && area.y1 > 0f &&
                    area.x0 < pageView.width && area.y0 < pageView.height
                ) {
                    virtualViewIds.add(area.word)
                }
            }
        }
    }

    override fun onPopulateNodeForVirtualView(
        virtualViewId: Int,
        node: AccessibilityNodeInfoCompat
    ) {
        val page = pageView.page
        val word = page?.words?.getOrNull(virtualViewId)
        val area = runCatching {
            page?.hitAreasView()?.firstOrNull { it.word == virtualViewId }
        }.getOrNull()
        if (word == null || area == null) {
            node.contentDescription = ""
            node.isVisibleToUser = false
            node.setBoundsInParent(Rect())
            return
        }

        val label = runCatching { page.wordLabel(virtualViewId).orEmpty() }
            .getOrDefault("")
            .ifBlank { word.text }
        node.className = TextView::class.java.name
        node.text = word.text
        node.contentDescription = label
        node.isFocusable = true
        node.isClickable = true
        node.addAction(AccessibilityNodeInfoCompat.ACTION_CLICK)
        node.setBoundsInParent(
            Rect(
                kotlin.math.floor(area.x0).toInt(),
                kotlin.math.floor(area.y0).toInt(),
                kotlin.math.ceil(area.x1).toInt(),
                kotlin.math.ceil(area.y1).toInt()
            )
        )
    }

    override fun onPerformActionForVirtualView(
        virtualViewId: Int,
        action: Int,
        arguments: android.os.Bundle?
    ): Boolean {
        if (action != AccessibilityNodeInfoCompat.ACTION_CLICK) return false
        val page = pageView.page ?: return false
        val word = page.words.getOrNull(virtualViewId) ?: return false
        pageView.onWordTap?.invoke(
            word,
            QvpHit(
                word = word.index,
                path = -1,
                decoration = -1,
                line = word.line,
                distance = 0f,
                isExact = true
            )
        )
        sendEventForVirtualView(
            virtualViewId,
            android.view.accessibility.AccessibilityEvent.TYPE_VIEW_CLICKED
        )
        return true
    }
}
