package ai.bfb.azkar.domain.dailyplan

/**
 * Lossless typed compatibility payload for fields present in legacy DailyPlanTask.
 * These values are descriptive/relational metadata; they do not become new owners
 * of Dhikr counters, prayer outcomes, or Quran page progress.
 */
data class LegacyDailyPlanTaskPayload(
    val legacyKind: String,
    val detail: String,
    val dhikrId: String? = null,
    val dhikrIds: List<String> = emptyList(),
    val completedDhikrIds: Set<String> = emptySet(),
    val reminderMinutes: Int = 10,
    val benefit: String? = null,
    val source: String? = null,
    val priority: Boolean = false,
    val prayerName: String? = null,
    val prayerSubtask: String? = null,
    val scheduleDayOffset: Int = 0,
    /** V1 task-level completion is distinct from Dhikr member/counter completion. */
    val legacyTaskCompleted: Boolean = false,
    val legacyTaskTarget: Int = 1,
    /** Exact V1 Quran target discriminator and its original reference/detail. */
    val quranTargetKind: String? = null,
    val quranTargetReference: String? = null
) {
    init {
        require(legacyKind.isNotBlank())
        require(reminderMinutes >= 0)
        require(legacyTaskTarget > 0)
        require(quranTargetKind == null || quranTargetKind in setOf("SURAH", "JUZ", "HIZB", "PAGES"))
        require(dhikrIds.distinct().size == dhikrIds.size)
        require(completedDhikrIds.all { it in dhikrIds }) {
            "Completed Dhikr IDs must belong to the task membership."
        }
        require(dhikrId == null || dhikrId.isNotBlank())
        require(dhikrIds.none(String::isBlank))
    }
}

/**
 * Quran page progress is date-scoped operational state, not a recurring rule field.
 * A V2 migration must store it separately and retain the original task ID.
 */
data class LegacyQuranPageProgress(
    val taskId: String,
    val firstPage: Int,
    val lastPage: Int,
    val visitedPages: Set<Int>
) {
    init {
        require(taskId.isNotBlank())
        require(firstPage in 1..604 && lastPage in firstPage..604)
        require(visitedPages.all { it in firstPage..lastPage })
    }
}
