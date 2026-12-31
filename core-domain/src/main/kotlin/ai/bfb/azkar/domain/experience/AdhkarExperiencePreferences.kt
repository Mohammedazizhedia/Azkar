package ai.bfb.azkar.domain.experience

/**
 * User-owned presentation and interaction preferences for the Adhkar bubble.
 * Scheduling is opt-in; trigger offsets are intentionally represented as explicit values.
 */
data class DhikrBubblePreferences(
    val enabled: Boolean = false,
    val showInApp: Boolean = true,
    val showOutsideApp: Boolean = true,
    val requestLockScreenVisibility: Boolean = true,
    val opacityPercent: Int = 82,
    val sizeDp: Int = 64,
    val palette: BubblePalette = BubblePalette.AURORA,
    val motion: BubbleMotion = BubbleMotion.GENTLE_DRIFT,
    val motionEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val soundEnabled: Boolean = false,
    val durationMinutes: Int = 5,
    val morningTriggerEnabled: Boolean = false,
    val eveningTriggerEnabled: Boolean = false,
    val prayerTriggerEnabled: Boolean = false,
    val morningTimeMinuteOfDay: Int = 6 * 60,
    val eveningTimeMinuteOfDay: Int = 16 * 60,
    val quietHoursEnabled: Boolean = false,
    val quietStartMinuteOfDay: Int = 22 * 60,
    val quietEndMinuteOfDay: Int = 6 * 60,
    val chainEnabled: Boolean = false,
    val chainIntervalSeconds: Int = 45,
    val bubblesPerChain: Int = 5,
    val maxConcurrentBubbles: Int = 3,
    val chainCount: Int = 1,
    val chainBubbleSizeDp: Int = 52,
    val chainRiseDurationSeconds: Int = 45,
    /** When enabled, expanded bubbles use scrollable full-text reading instead of shrinking text to fit. */
    val longTextDisplayEnabled: Boolean = true
) {
    init {
        require(opacityPercent in 0..100)
        require(sizeDp in 40..160)
        require(durationMinutes in 1..240)
        require(morningTimeMinuteOfDay in 0..1439)
        require(eveningTimeMinuteOfDay in 0..1439)
        require(quietStartMinuteOfDay in 0..1439)
        require(quietEndMinuteOfDay in 0..1439)
        require(chainIntervalSeconds in 5..600)
        require(bubblesPerChain in 1..20)
        require(maxConcurrentBubbles in 1..10)
        require(chainCount in 0..100)
        require(chainBubbleSizeDp in 32..120)
        require(chainRiseDurationSeconds in 15..180)
    }
}

enum class BubblePalette { AURORA, PEARL, OCEAN, LAVENDER, CUSTOM }
enum class BubbleMotion { STILL, GENTLE_DRIFT, WIND_FLOAT }

enum class BubblePresentationState { HIDDEN, DORMANT_LEFT, DORMANT_RIGHT, EXPANDED }

enum class BubbleGesture { TAP, LONG_PRESS, FLICK_LEFT, FLICK_RIGHT, RESTORE }


enum class BubbleOverlayGestureAxis { UNDECIDED, VERTICAL_SCROLL, HORIZONTAL_DRAG }

/** Pure axis arbitration for the outside-app bubble; coordinates are pixels. */
object BubbleOverlayGestureClassifier {
    fun classify(dx: Int, dy: Int, touchSlop: Int): BubbleOverlayGestureAxis {
        val threshold = touchSlop.coerceAtLeast(1)
        val absX = kotlin.math.abs(dx)
        val absY = kotlin.math.abs(dy)
        return when {
            absX <= threshold && absY <= threshold -> BubbleOverlayGestureAxis.UNDECIDED
            absX > threshold && absX > absY * 1.2f -> BubbleOverlayGestureAxis.HORIZONTAL_DRAG
            absY > threshold -> BubbleOverlayGestureAxis.VERTICAL_SCROLL
            else -> BubbleOverlayGestureAxis.UNDECIDED
        }
    }
}

/**
 * Locks the first decisive axis until the pointer stream ends. This prevents a
 * diagonal drift after vertical reading has started from becoming a window drag.
 */
class BubbleOverlayGestureSession(private val touchSlop: Int) {
    var axis: BubbleOverlayGestureAxis = BubbleOverlayGestureAxis.UNDECIDED
        private set

    fun update(dx: Int, dy: Int): BubbleOverlayGestureAxis {
        if (axis == BubbleOverlayGestureAxis.UNDECIDED) {
            axis = BubbleOverlayGestureClassifier.classify(dx, dy, touchSlop)
        }
        return axis
    }

    fun reset() {
        axis = BubbleOverlayGestureAxis.UNDECIDED
    }
}

/** Pure reducer so gesture semantics can be tested without Android/Compose runtime. */
object BubbleInteractionReducer {
    fun reduce(state: BubblePresentationState, gesture: BubbleGesture): BubblePresentationState =
        when (gesture) {
            BubbleGesture.TAP -> when (state) {
                BubblePresentationState.HIDDEN -> BubblePresentationState.HIDDEN
                else -> BubblePresentationState.EXPANDED
            }
            BubbleGesture.LONG_PRESS -> BubblePresentationState.HIDDEN
            BubbleGesture.FLICK_LEFT -> if (state == BubblePresentationState.HIDDEN) state else BubblePresentationState.DORMANT_LEFT
            BubbleGesture.FLICK_RIGHT -> if (state == BubblePresentationState.HIDDEN) state else BubblePresentationState.DORMANT_RIGHT
            BubbleGesture.RESTORE -> BubblePresentationState.EXPANDED
        }
}

enum class DrawerPresentation { LIST, COMPACT_LIST, GRID_CARDS }

data class AdhkarCurtainPreferences(
    val enabled: Boolean = true,
    val openFromRightEdge: Boolean = true,
    val openFromLeftEdge: Boolean = true,
    val showHamburgerTrigger: Boolean = false,
    val presentation: DrawerPresentation = DrawerPresentation.LIST,
    val showIcons: Boolean = true,
    val showLabels: Boolean = true,
    val iconSizeDp: Int = 18,
    val widthPercent: Int = 72,
    val reduceMotion: Boolean = false
) {
    init {
        require(iconSizeDp in 16..32)
        require(widthPercent in 60..90)
        require(openFromRightEdge || openFromLeftEdge || showHamburgerTrigger || !enabled) {
            "An enabled curtain needs at least one access method"
        }
    }
}

enum class AdhkarCompletedListResetScope {
    ALL_COLLECTIONS,
    SUBGROUPS_ONLY
}

data class HiddenAdhkarRestorationPreferences(
    val restoreWhenLeavingIncompleteCategory: Boolean = false,
    val restoreWhenLeavingAndReturning: Boolean = false,
    /** Reset completed repetitions and reveal the list only after it is opened again. */
    val resetCompletedListOnReentry: Boolean = true,
    /** Either reset whole source collections with their subgroups, or subgroups individually. */
    val resetScope: AdhkarCompletedListResetScope = AdhkarCompletedListResetScope.ALL_COLLECTIONS
)

/**
 * Evaluates automatic restore triggers. Persistence/history recording is performed by
 * the visibility-history use case, not by this pure policy helper.
 */
object HiddenAdhkarRestorationPolicy {
    fun shouldQueueCompletedListResetOnExit(
        preferences: HiddenAdhkarRestorationPreferences,
        isReaderOpen: Boolean,
        isSpecialSession: Boolean,
        memberCount: Int,
        completedMemberCount: Int
    ): Boolean = preferences.resetCompletedListOnReentry &&
        isReaderOpen && !isSpecialSession && memberCount > 0 && completedMemberCount == memberCount

    fun shouldRestoreOnExit(
        preferences: HiddenAdhkarRestorationPreferences,
        categoryWasCompleted: Boolean
    ): Boolean = preferences.restoreWhenLeavingIncompleteCategory && !categoryWasCompleted

    fun shouldRestoreOnReturn(
        preferences: HiddenAdhkarRestorationPreferences,
        didLeaveCategory: Boolean
    ): Boolean = preferences.restoreWhenLeavingAndReturning && didLeaveCategory

    fun shouldResetCompletedListOnReentry(
        preferences: HiddenAdhkarRestorationPreferences,
        listWasCompleted: Boolean,
        didLeaveList: Boolean
    ): Boolean = preferences.resetCompletedListOnReentry && listWasCompleted && didLeaveList
}

interface AdhkarExperiencePreferencesRepository {
    fun loadBubble(): DhikrBubblePreferences
    fun saveBubble(value: DhikrBubblePreferences)
    fun loadCurtain(): AdhkarCurtainPreferences
    fun saveCurtain(value: AdhkarCurtainPreferences)
    fun loadRestoration(): HiddenAdhkarRestorationPreferences
    fun saveRestoration(value: HiddenAdhkarRestorationPreferences)
}


/** Pure, testable ordering primitive shared by curtain category, subgroup and Dhikr lists. */
object CurtainOrder {
    /** Moves [movingId] immediately before [targetId], or returns null for invalid/no-op moves. */
    fun <T> moveBefore(items: List<T>, movingId: T, targetId: T): List<T>? {
        if (movingId == targetId) return null
        val fromIndex = items.indexOf(movingId)
        val targetIndex = items.indexOf(targetId)
        if (fromIndex < 0 || targetIndex < 0) return null
        val reordered = items.toMutableList()
        val moving = reordered.removeAt(fromIndex)
        val insertionIndex = reordered.indexOf(targetId)
        if (insertionIndex < 0) return null
        reordered.add(insertionIndex, moving)
        return reordered.takeIf { it != items }
    }
}
