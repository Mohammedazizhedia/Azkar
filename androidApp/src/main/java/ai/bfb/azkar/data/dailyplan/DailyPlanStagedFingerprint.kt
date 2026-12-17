package ai.bfb.azkar.data.dailyplan

import ai.bfb.azkar.domain.dailyplan.PlanDateOverride
import java.security.MessageDigest
import java.time.LocalDate

/**
 * Canonical SHA-256 for the exact staged V2 payload.
 *
 * The serialization intentionally preserves the original migration coordinator
 * format so already VERIFIED/COMMITTED journal fingerprints remain compatible.
 * Task and Quran ledgers are sorted by stable identity; set members are sorted;
 * date-override additions retain their user-visible order.
 */
object DailyPlanStagedFingerprint {
    fun compute(
        date: LocalDate,
        override: PlanDateOverride,
        progress: DailyPlanStagedProgressSnapshot
    ): String {
        val taskState = progress.taskProgress.toSortedMap().entries.joinToString("|") { (id, value) ->
            id + ":" + value.taskCompleted + ":" + value.completedDhikrIds.sorted().joinToString(",")
        }
        val quranState = progress.quranPageProgress.sortedBy { it.taskId }.joinToString("|") { value ->
            value.taskId + ":" + value.firstPage + ":" + value.lastPage + ":" +
                value.visitedPages.sorted().joinToString(",")
        }
        val canonical = buildString {
            append(date).append('\n')
            append(override.date).append('\n')
            override.additions.forEach { append(it.toString()).append('\n') }
            append("quran=").append(quranState).append('\n')
            append("tasks=").append(taskState)
            // Preserve byte-for-byte compatibility for existing journals without prayer data.
            progress.prayerDay?.let { prayer ->
                append('\n').append("prayer=").append(PrayerAccountabilityCanonical.serialize(prayer))
            }
            if (progress.projectedQuranPageProgress.isNotEmpty()) {
                val projectedQuranState = progress.projectedQuranPageProgress.toSortedMap()
                    .entries.joinToString("|") { (projectionId, value) ->
                        projectionId + ":" + value.sourceItemId + ":" + value.firstPage + ":" +
                            value.lastPage + ":" + value.visitedPages.sorted().joinToString(",")
                    }
                append('\n').append("projectedQuran=").append(projectedQuranState)
            }
        }
        return MessageDigest.getInstance("SHA-256")
            .digest(canonical.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }
    }
}
