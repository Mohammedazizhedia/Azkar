package ai.bfb.azkar.domain.session

/**
 * Recoverable active focus session. This is user-owned state and must remain
 * independent from versioned dhikr content packages.
 */
data class FocusSessionState(
    val collectionId: String,
    val activePlacementId: String,
    val startedAtEpochMillis: Long,
    val lastActivityAtEpochMillis: Long,
    val totalIncrements: Int = 0
) {
    init {
        require(collectionId.isNotBlank()) { "collectionId must not be blank" }
        require(activePlacementId.isNotBlank()) { "activePlacementId must not be blank" }
        require(startedAtEpochMillis > 0) { "startedAtEpochMillis must be positive" }
        require(lastActivityAtEpochMillis >= startedAtEpochMillis) {
            "lastActivityAtEpochMillis must not precede session start"
        }
        require(totalIncrements >= 0) { "totalIncrements must not be negative" }
    }
}

interface FocusSessionRepository {
    fun loadActive(): FocusSessionState?
    fun saveActive(session: FocusSessionState)
    fun history(): List<FocusSessionSummary>
    fun finishActive(endedAtEpochMillis: Long): FocusSessionSummary?
    fun clearActive()
}
