package ai.bfb.azkar.domain.experience

/** Pure activation gate shared by the Android overlay controller and JVM tests. */
object OutsideAppBubbleActivationPolicy {
    fun shouldRun(
        bubbleEnabled: Boolean,
        outsideAppEnabled: Boolean,
        overlayPermissionGranted: Boolean
    ): Boolean = bubbleEnabled && outsideAppEnabled && overlayPermissionGranted
}
