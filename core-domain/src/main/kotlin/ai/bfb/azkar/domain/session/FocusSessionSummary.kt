package ai.bfb.azkar.domain.session

data class FocusSessionSummary(
    val collectionId: String,
    val startedAtEpochMillis: Long,
    val endedAtEpochMillis: Long,
    val totalIncrements: Int
) {
    init {
        require(collectionId.isNotBlank()) { "collectionId must not be blank" }
        require(startedAtEpochMillis > 0) { "startedAtEpochMillis must be positive" }
        require(endedAtEpochMillis >= startedAtEpochMillis) {
            "endedAtEpochMillis must not precede session start"
        }
        require(totalIncrements >= 0) { "totalIncrements must not be negative" }
    }

    val durationMillis: Long
        get() = endedAtEpochMillis - startedAtEpochMillis
}
