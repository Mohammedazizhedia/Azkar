package ai.bfb.azkar.domain.quran

import java.time.LocalDate
import java.time.LocalTime
import java.util.UUID

/** Stable Quran position in canonical Mushaf order (1..6236). */
@JvmInline
value class QuranOrdinal(val value: Int) {
    init { require(value in 1..6_236) }
}

data class QuranAyahReference(val surah: Int, val ayah: Int) {
    init { require(surah in 1..114 && ayah > 0) }
}

enum class QuranTargetUnit { AYAH, PAGE, SURAH, JUZ, HIZB }
data class QuranTargetRange(
    val unit: QuranTargetUnit,
    val start: Int,
    val endInclusive: Int = start
) {
    init {
        require(start > 0 && endInclusive >= start)
        when (unit) {
            QuranTargetUnit.AYAH -> require(endInclusive <= 6_236)
            QuranTargetUnit.PAGE -> require(endInclusive <= 604)
            QuranTargetUnit.SURAH -> require(start in 1..114 && endInclusive <= 114)
            QuranTargetUnit.JUZ -> require(start in 1..30 && endInclusive <= 30)
            QuranTargetUnit.HIZB -> require(start in 1..60 && endInclusive <= 60)
        }
    }
}

enum class QuranPlanKind { WIRD, KHATMAH, HIFZ, MURAJAAH }
enum class QuranPlanStatus { ACTIVE, PAUSED, COMPLETED, ARCHIVED }
enum class QuranRecurrence { ONCE, DAILY, WEEKLY, MONTHLY, YEARLY, CUSTOM_DAYS }

data class QuranScheduleRule(
    val recurrence: QuranRecurrence,
    val startDate: LocalDate,
    val endDate: LocalDate? = null,
    val weekdays: Set<Int> = emptySet(),
    val preferredTime: LocalTime? = null,
    val reminderEnabled: Boolean = false
) {
    init {
        require(endDate == null || !endDate.isBefore(startDate))
        require(weekdays.all { it in 1..7 })
        require(recurrence != QuranRecurrence.CUSTOM_DAYS || weekdays.isNotEmpty())
        require(recurrence != QuranRecurrence.WEEKLY || weekdays.isNotEmpty())
    }

    fun occursOn(date: LocalDate): Boolean {
        if (date.isBefore(startDate) || (endDate != null && date.isAfter(endDate))) return false
        return when (recurrence) {
            QuranRecurrence.ONCE -> date == startDate
            QuranRecurrence.DAILY -> true
            QuranRecurrence.WEEKLY, QuranRecurrence.CUSTOM_DAYS -> date.dayOfWeek.value in weekdays
            QuranRecurrence.MONTHLY -> date.dayOfMonth == startDate.dayOfMonth
            QuranRecurrence.YEARLY -> date.month == startDate.month && date.dayOfMonth == startDate.dayOfMonth
        }
    }
}

data class QuranStudyPlan(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val kind: QuranPlanKind,
    val target: QuranTargetRange,
    val schedule: QuranScheduleRule,
    val status: QuranPlanStatus = QuranPlanStatus.ACTIVE,
    val createdAtEpochMillis: Long,
    val updatedAtEpochMillis: Long = createdAtEpochMillis,
    val allowSharedReadingEvents: Boolean = false,
    val notes: String = ""
) {
    init {
        require(id.isNotBlank() && title.isNotBlank())
        require(createdAtEpochMillis > 0 && updatedAtEpochMillis >= createdAtEpochMillis)
        require(notes.length <= 4_000)
        require(kind != QuranPlanKind.KHATMAH || target == QuranTargetRange(QuranTargetUnit.PAGE, 1, 604) ||
            target.unit != QuranTargetUnit.PAGE || target.start == 1 && target.endInclusive == 604)
    }
}

data class QuranReadingEvent(
    val id: String = UUID.randomUUID().toString(),
    val sessionId: String,
    val startedAtEpochMillis: Long,
    val completedAtEpochMillis: Long,
    val firstOrdinal: QuranOrdinal,
    val lastOrdinal: QuranOrdinal,
    val verifiedRead: Boolean
) {
    init {
        require(id.isNotBlank() && sessionId.isNotBlank())
        require(startedAtEpochMillis > 0 && completedAtEpochMillis >= startedAtEpochMillis)
        require(lastOrdinal.value >= firstOrdinal.value)
    }
}

enum class QuranDailyState { PLANNED, PARTIAL, COMPLETED, MISSED, RESCHEDULED, REST }
data class QuranDailyPlanEntry(
    val planId: String,
    val date: LocalDate,
    val targetStartOrdinal: QuranOrdinal,
    val targetEndOrdinal: QuranOrdinal,
    val completedOrdinals: Set<Int> = emptySet(),
    val state: QuranDailyState = QuranDailyState.PLANNED,
    val rescheduledTo: LocalDate? = null
) {
    init {
        require(planId.isNotBlank())
        require(targetEndOrdinal.value >= targetStartOrdinal.value)
        require(completedOrdinals.all { it in targetStartOrdinal.value..targetEndOrdinal.value })
        require(state != QuranDailyState.RESCHEDULED || rescheduledTo != null)
    }
}

enum class QuranMistakeKind { OMISSION, SUBSTITUTION, ORDER, REPETITION, HESITATION, OTHER }
data class QuranMemorizationMistake(
    val id: String = UUID.randomUUID().toString(),
    val reference: QuranAyahReference,
    val kind: QuranMistakeKind,
    val note: String = "",
    val occurredAtEpochMillis: Long
) {
    init { require(id.isNotBlank() && note.length <= 1_000 && occurredAtEpochMillis > 0) }
}

data class QuranHifzMastery(
    val reference: QuranAyahReference,
    val masteryPercent: Int = 0,
    val successfulReviews: Int = 0,
    val lapseCount: Int = 0,
    val lastReviewedAtEpochMillis: Long? = null,
    val nextReviewAtEpochMillis: Long? = null
) {
    init {
        require(masteryPercent in 0..100 && successfulReviews >= 0 && lapseCount >= 0)
        require(lastReviewedAtEpochMillis == null || lastReviewedAtEpochMillis > 0)
        require(nextReviewAtEpochMillis == null || nextReviewAtEpochMillis > 0)
    }
}

enum class QuranMaskMode { FULL_AYAH, SELECTED_WORDS, PROGRESSIVE, PAGE, SURAH }
data class QuranMemorizationSession(
    val id: String = UUID.randomUUID().toString(),
    val planId: String,
    val mode: QuranMaskMode,
    val references: List<QuranAyahReference>,
    val hiddenWordIndexes: Map<QuranAyahReference, Set<Int>> = emptyMap(),
    val revealedWordIndexes: Map<QuranAyahReference, Set<Int>> = emptyMap(),
    val startedAtEpochMillis: Long
) {
    init {
        require(id.isNotBlank() && planId.isNotBlank() && references.isNotEmpty())
        require(startedAtEpochMillis > 0)
        require(hiddenWordIndexes.keys.all { it in references })
        require(revealedWordIndexes.keys.all { it in references })
    }
}

data class QuranTasmeeAttempt(
    val id: String = UUID.randomUUID().toString(),
    val planId: String?,
    val references: List<QuranAyahReference>,
    /** App-private file path or content URI; never uploaded by this model. */
    val privateRecordingLocation: String?,
    val durationMillis: Long,
    val mistakes: List<QuranMemorizationMistake>,
    val textComparisonStatus: TextComparisonStatus,
    val createdAtEpochMillis: Long
) {
    init {
        require(id.isNotBlank() && references.isNotEmpty())
        require(privateRecordingLocation == null || privateRecordingLocation.isNotBlank())
        require(durationMillis >= 0 && createdAtEpochMillis > 0)
    }
}

enum class TextComparisonStatus { NOT_RUN, ASSISTIVE_ONLY, UNAVAILABLE }
data class QuranTopic(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val description: String = "",
    val sourceName: String,
    val sourceUrl: String,
    val edition: String,
    val tags: Set<String> = emptySet()
) {
    init {
        require(id.isNotBlank() && title.isNotBlank() && sourceName.isNotBlank())
        require(sourceUrl.startsWith("https://") && edition.isNotBlank())
        require(description.length <= 4_000 && tags.none { it.isBlank() })
    }
}

data class QuranTopicAyahLink(
    val topicId: String,
    val reference: QuranAyahReference,
    val relation: String = ""
) {
    init { require(topicId.isNotBlank() && relation.length <= 500) }
}

data class QuranStudyCollection(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val topicIds: Set<String> = emptySet(),
    val ayahs: Set<QuranAyahReference> = emptySet(),
    val createdAtEpochMillis: Long
) {
    init { require(id.isNotBlank() && title.isNotBlank() && createdAtEpochMillis > 0) }
}

data class QuranProgressSnapshot(
    val uniqueAyahsRead: Int,
    val uniquePagesRead: Int,
    val activePlans: Int,
    val completedPlans: Int,
    val hifzMasteryAverage: Int,
    val dueReviews: Int,
    val tasmeeAttempts: Int,
    val mistakeCount: Int
) {
    init {
        require(uniqueAyahsRead in 0..6_236 && uniquePagesRead in 0..604)
        require(activePlans >= 0 && completedPlans >= 0)
        require(hifzMasteryAverage in 0..100 && dueReviews >= 0)
        require(tasmeeAttempts >= 0 && mistakeCount >= 0)
    }
}
