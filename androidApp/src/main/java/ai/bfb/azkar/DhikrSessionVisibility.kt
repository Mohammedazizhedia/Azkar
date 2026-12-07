package ai.bfb.azkar

import android.content.SharedPreferences

/**
 * Completed-card hiding is a presentation-only session state. Clearing these
 * keys when a Dhikr list is reopened must never touch counter progress/history.
 */
internal fun clearCompletedDhikrVisibility(
    preferences: SharedPreferences,
    hiddenPreferenceKey: String,
    dismissedPreferenceKey: String
) {
    check(
        preferences.edit()
            .remove(hiddenPreferenceKey)
            .remove(dismissedPreferenceKey)
            .commit()
    ) { "تعذر استعادة ظهور الأذكار المكتملة" }
}

internal data class DhikrCompletionUndoAction(
    val dhikrId: String,
    val previousCount: Int,
    val target: Int
)

internal fun popDhikrCompletionUndoAction(
    stack: List<DhikrCompletionUndoAction>,
    dhikrId: String? = null
): Pair<List<DhikrCompletionUndoAction>, DhikrCompletionUndoAction?> {
    val index = if (dhikrId == null) stack.lastIndex else stack.indexOfLast { it.dhikrId == dhikrId }
    if (index !in stack.indices) return stack to null
    val action = stack[index]
    return stack.toMutableList().also { it.removeAt(index) } to action
}
