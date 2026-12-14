package ai.bfb.azkar.data.dailyplan

/**
 * Process-wide serialization boundary for Daily Plan state mutations.
 * Reentrant so a coordinator can hold the lock across several store operations.
 */
object DailyPlanMutationLock {
    @PublishedApi
    internal val monitor = Any()

    inline fun <T> withLock(action: () -> T): T = synchronized(monitor, action)
}
