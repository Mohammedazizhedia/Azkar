package ai.bfb.azkar.domain.experience

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AdhkarExperiencePreferencesTest {
    @Test fun longDhikrIsHiddenByDefaultAndCanBeEnabledExplicitly() {
        assertFalse(DhikrBubblePreferences().longTextDisplayEnabled)
        assertTrue(DhikrBubblePreferences(longTextDisplayEnabled = true).longTextDisplayEnabled)
    }

    @Test fun bubbleOpacitySupportsFullZeroToHundredRange() {
        assertEquals(0, DhikrBubblePreferences(opacityPercent = 0).opacityPercent)
        assertEquals(100, DhikrBubblePreferences(opacityPercent = 100).opacityPercent)
    }

    @Test(expected = IllegalArgumentException::class)
    fun bubbleRejectsOpacityOutsideRange() {
        DhikrBubblePreferences(opacityPercent = 101)
    }

    @Test fun chainRiseDurationDefaultsToFortyFiveSecondsAndAcceptsBothLimits() {
        assertEquals(45, DhikrBubblePreferences().chainRiseDurationSeconds)
        assertEquals(15, DhikrBubblePreferences(chainRiseDurationSeconds = 15).chainRiseDurationSeconds)
        assertEquals(180, DhikrBubblePreferences(chainRiseDurationSeconds = 180).chainRiseDurationSeconds)
    }

    @Test(expected = IllegalArgumentException::class)
    fun chainRiseDurationRejectsValuesBelowFifteenSeconds() {
        DhikrBubblePreferences(chainRiseDurationSeconds = 14)
    }

    @Test(expected = IllegalArgumentException::class)
    fun chainRiseDurationRejectsValuesAboveOneHundredEightySeconds() {
        DhikrBubblePreferences(chainRiseDurationSeconds = 181)
    }

    @Test fun chainOfBubblesPreferencesExposeIndependentBoundedValues() {
        val preferences = DhikrBubblePreferences(
            chainEnabled = true,
            chainIntervalSeconds = 120,
            bubblesPerChain = 7,
            maxConcurrentBubbles = 4,
            chainCount = 0,
            chainBubbleSizeDp = 72,
            chainRiseDurationSeconds = 18
        )
        assertTrue(preferences.chainEnabled)
        assertEquals(120, preferences.chainIntervalSeconds)
        assertEquals(7, preferences.bubblesPerChain)
        assertEquals(4, preferences.maxConcurrentBubbles)
        assertEquals(0, preferences.chainCount)
        assertEquals(72, preferences.chainBubbleSizeDp)
        assertEquals(18, preferences.chainRiseDurationSeconds)
    }

    @Test(expected = IllegalArgumentException::class)
    fun chainRejectsUnboundedConcurrency() {
        DhikrBubblePreferences(maxConcurrentBubbles = 11)
    }

    @Test(expected = IllegalArgumentException::class)
    fun chainRejectsInvalidInterval() {
        DhikrBubblePreferences(chainIntervalSeconds = 4)
    }

    @Test fun bubbleScheduleTimesAcceptMinuteOfDayBounds() {
        val preferences = DhikrBubblePreferences(
            morningTimeMinuteOfDay = 0,
            eveningTimeMinuteOfDay = 1439,
            quietStartMinuteOfDay = 1439,
            quietEndMinuteOfDay = 0
        )
        assertEquals(0, preferences.morningTimeMinuteOfDay)
        assertEquals(1439, preferences.eveningTimeMinuteOfDay)
    }

    @Test(expected = IllegalArgumentException::class)
    fun bubbleRejectsInvalidMorningScheduleTime() {
        DhikrBubblePreferences(morningTimeMinuteOfDay = 1440)
    }

    @Test fun bubbleGesturesMatchApprovedInteraction() {
        assertEquals(BubblePresentationState.EXPANDED,
            BubbleInteractionReducer.reduce(BubblePresentationState.DORMANT_LEFT, BubbleGesture.TAP))
        assertEquals(BubblePresentationState.HIDDEN,
            BubbleInteractionReducer.reduce(BubblePresentationState.EXPANDED, BubbleGesture.LONG_PRESS))
        assertEquals(BubblePresentationState.DORMANT_RIGHT,
            BubbleInteractionReducer.reduce(BubblePresentationState.EXPANDED, BubbleGesture.FLICK_RIGHT))
        assertEquals(BubblePresentationState.EXPANDED,
            BubbleInteractionReducer.reduce(BubblePresentationState.DORMANT_RIGHT, BubbleGesture.RESTORE))
    }

    @Test fun hiddenBubbleCannotBeReopenedByTapButCanBeRestoredExplicitly() {
        assertEquals(BubblePresentationState.HIDDEN,
            BubbleInteractionReducer.reduce(BubblePresentationState.HIDDEN, BubbleGesture.TAP))
        assertEquals(BubblePresentationState.EXPANDED,
            BubbleInteractionReducer.reduce(BubblePresentationState.HIDDEN, BubbleGesture.RESTORE))
    }

    @Test fun curtainSupportsBothEdgesAndIndependentHamburgerVisibility() {
        val preferences = AdhkarCurtainPreferences(
            openFromRightEdge = true,
            openFromLeftEdge = true,
            showHamburgerTrigger = false,
            presentation = DrawerPresentation.GRID_CARDS
        )
        assertTrue(preferences.openFromRightEdge)
        assertTrue(preferences.openFromLeftEdge)
        assertFalse(preferences.showHamburgerTrigger)
        assertEquals(DrawerPresentation.GRID_CARDS, preferences.presentation)
    }

    @Test fun completedReaderResetIsQueuedWhenLeavingForBackgroundOrNavigation() {
        val defaults = HiddenAdhkarRestorationPreferences()
        assertTrue(defaults.resetCompletedListOnReentry)
        assertTrue(
            HiddenAdhkarRestorationPolicy.shouldQueueCompletedListResetOnExit(
                preferences = defaults,
                isReaderOpen = true,
                isSpecialSession = false,
                memberCount = 4,
                completedMemberCount = 4
            )
        )
    }

    @Test fun completedReaderResetIsNotQueuedForIncompleteOrSpecialSessions() {
        val defaults = HiddenAdhkarRestorationPreferences()
        assertFalse(
            HiddenAdhkarRestorationPolicy.shouldQueueCompletedListResetOnExit(
                preferences = defaults,
                isReaderOpen = true,
                isSpecialSession = false,
                memberCount = 4,
                completedMemberCount = 3
            )
        )
        assertFalse(
            HiddenAdhkarRestorationPolicy.shouldQueueCompletedListResetOnExit(
                preferences = defaults,
                isReaderOpen = true,
                isSpecialSession = true,
                memberCount = 4,
                completedMemberCount = 4
            )
        )
        assertFalse(
            HiddenAdhkarRestorationPolicy.shouldQueueCompletedListResetOnExit(
                preferences = defaults,
                isReaderOpen = false,
                isSpecialSession = false,
                memberCount = 4,
                completedMemberCount = 4
            )
        )
        assertFalse(
            HiddenAdhkarRestorationPolicy.shouldQueueCompletedListResetOnExit(
                preferences = defaults,
                isReaderOpen = true,
                isSpecialSession = false,
                memberCount = 0,
                completedMemberCount = 0
            )
        )
    }

    @Test fun completedReaderResetCanBeDisabledWithoutAffectingIncompleteRestoreRules() {
        val preferences = HiddenAdhkarRestorationPreferences(resetCompletedListOnReentry = false)
        assertFalse(
            HiddenAdhkarRestorationPolicy.shouldQueueCompletedListResetOnExit(
                preferences = preferences,
                isReaderOpen = true,
                isSpecialSession = false,
                memberCount = 2,
                completedMemberCount = 2
            )
        )
    }

    @Test fun automaticRestorePoliciesAreIndependent() {
        val exitOnly = HiddenAdhkarRestorationPreferences(
            restoreWhenLeavingIncompleteCategory = true,
            restoreWhenLeavingAndReturning = false
        )
        assertTrue(HiddenAdhkarRestorationPolicy.shouldRestoreOnExit(exitOnly, categoryWasCompleted = false))
        assertFalse(HiddenAdhkarRestorationPolicy.shouldRestoreOnExit(exitOnly, categoryWasCompleted = true))
        assertFalse(HiddenAdhkarRestorationPolicy.shouldRestoreOnReturn(exitOnly, didLeaveCategory = true))

        val returnOnly = HiddenAdhkarRestorationPreferences(
            restoreWhenLeavingIncompleteCategory = false,
            restoreWhenLeavingAndReturning = true
        )
        assertTrue(HiddenAdhkarRestorationPolicy.shouldRestoreOnReturn(returnOnly, didLeaveCategory = true))
        assertFalse(HiddenAdhkarRestorationPolicy.shouldRestoreOnReturn(returnOnly, didLeaveCategory = false))
    }

    @Test fun overlayGestureClassifierKeepsVerticalReadingSeparateFromHorizontalDrag() {
        assertEquals(BubbleOverlayGestureAxis.UNDECIDED,
            BubbleOverlayGestureClassifier.classify(4, 3, 8))
        assertEquals(BubbleOverlayGestureAxis.VERTICAL_SCROLL,
            BubbleOverlayGestureClassifier.classify(5, 24, 8))
        assertEquals(BubbleOverlayGestureAxis.HORIZONTAL_DRAG,
            BubbleOverlayGestureClassifier.classify(30, 8, 8))
        assertEquals(BubbleOverlayGestureAxis.VERTICAL_SCROLL,
            BubbleOverlayGestureClassifier.classify(12, 20, 8))
    }

    @Test fun overlayGestureClassifierRequiresClearHorizontalDominance() {
        assertEquals(BubbleOverlayGestureAxis.VERTICAL_SCROLL,
            BubbleOverlayGestureClassifier.classify(10, 9, 8))
        assertEquals(BubbleOverlayGestureAxis.HORIZONTAL_DRAG,
            BubbleOverlayGestureClassifier.classify(-32, 6, 8))
    }

    @Test fun overlayGestureSessionLocksVerticalReadingAgainstLaterDiagonalDrift() {
        val session = BubbleOverlayGestureSession(touchSlop = 8)

        assertEquals(BubbleOverlayGestureAxis.VERTICAL_SCROLL, session.update(3, 18))
        assertEquals(BubbleOverlayGestureAxis.VERTICAL_SCROLL, session.update(42, 20))
        assertEquals(BubbleOverlayGestureAxis.VERTICAL_SCROLL, session.axis)

        session.reset()
        assertEquals(BubbleOverlayGestureAxis.UNDECIDED, session.axis)
    }

    @Test fun overlayGestureSessionLocksHorizontalDragUntilReset() {
        val session = BubbleOverlayGestureSession(touchSlop = 8)

        assertEquals(BubbleOverlayGestureAxis.HORIZONTAL_DRAG, session.update(24, 4))
        assertEquals(BubbleOverlayGestureAxis.HORIZONTAL_DRAG, session.update(25, 40))
        session.reset()
        assertEquals(BubbleOverlayGestureAxis.VERTICAL_SCROLL, session.update(2, 30))
    }

}


class CurtainOrderTest {
    @Test fun movesAnItemBeforeItsTargetFromEitherDirection() {
        assertEquals(listOf("b", "a", "c", "d"), CurtainOrder.moveBefore(listOf("a", "b", "c", "d"), "a", "c"))
        assertEquals(listOf("a", "d", "b", "c"), CurtainOrder.moveBefore(listOf("a", "b", "c", "d"), "d", "b"))
    }

    @Test fun rejectsSameItemAndUnknownIdsWithoutChangingTheInput() {
        val original = listOf("a", "b", "c")
        assertEquals(null, CurtainOrder.moveBefore(original, "a", "a"))
        assertEquals(null, CurtainOrder.moveBefore(original, "missing", "b"))
        assertEquals(null, CurtainOrder.moveBefore(original, "a", "missing"))
        assertEquals(listOf("a", "b", "c"), original)
    }

    @Test fun movingBeforeItsCurrentSuccessorIsANoOp() {
        assertEquals(null, CurtainOrder.moveBefore(listOf("a", "b", "c"), "b", "c"))
    }
}
