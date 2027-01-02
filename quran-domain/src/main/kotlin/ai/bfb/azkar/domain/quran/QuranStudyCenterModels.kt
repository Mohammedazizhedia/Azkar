package ai.bfb.azkar.domain.quran

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName
import kotlinx.serialization.builtins.SetSerializer
import java.time.LocalDate
import java.time.LocalTime
import java.util.UUID

/** Stable Quran position in canonical Mushaf order (1..6236). */
@Serializable
@JvmInline
value class QuranOrdinal(val value: Int) {
    init { require(value in 1..6_236) }
}

@Serializable
data class QuranAyahReference(val surah: Int, val ayah: Int) {
    init { require(surah in 1..114 && ayah > 0) }
}

@Serializable
enum class QuranTargetUnit { AYAH, PAGE, SURAH, JUZ, HIZB }
@Serializable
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

@Serializable
enum class QuranAllocationMode { FIXED_RANGE, SEQUENTIAL }

@Serializable
enum class QuranPlanKind { WIRD, KHATMAH, HIFZ, MURAJAAH }
@Serializable
enum class QuranPlanStatus { ACTIVE, PAUSED, COMPLETED, ARCHIVED }
@Serializable
enum class QuranRecurrence { ONCE, DAILY, WEEKLY, MONTHLY, YEARLY, CUSTOM_DAYS }

@Serializable
data class QuranScheduleRule(
    val recurrence: QuranRecurrence,
    @kotlinx.serialization.Serializable(with = QuranLocalDateSerializer::class)
    val startDate: LocalDate,
    @kotlinx.serialization.Serializable(with = QuranNullableLocalDateSerializer::class)
    val endDate: LocalDate? = null,
    val weekdays: Set<Int> = emptySet(),
    @kotlinx.serialization.Serializable(with = QuranNullableLocalTimeSerializer::class)
    val preferredTime: LocalTime? = null,
    val reminderEnabled: Boolean = false,
    /** Selected calendar day numbers for monthly recurrence; empty keeps legacy startDate behavior. */
    val monthDays: Set<Int> = emptySet(),
    /** Selected annual dates in ISO MM-DD form; empty keeps legacy startDate behavior. */
    val yearlyDates: Set<String> = emptySet()
) {
    init {
        require(endDate == null || !endDate.isBefore(startDate))
        require(weekdays.all { it in 1..7 })
        require(monthDays.all { it in 1..31 })
        require(yearlyDates.all { value -> runCatching { java.time.MonthDay.parse("--$value") }.isSuccess })
        require(recurrence != QuranRecurrence.CUSTOM_DAYS || weekdays.isNotEmpty())
        require(recurrence != QuranRecurrence.WEEKLY || weekdays.isNotEmpty())
    }

    fun occursOn(date: LocalDate): Boolean {
        if (date.isBefore(startDate) || (endDate != null && date.isAfter(endDate))) return false
        return when (recurrence) {
            QuranRecurrence.ONCE -> date == startDate
            QuranRecurrence.DAILY -> true
            QuranRecurrence.WEEKLY, QuranRecurrence.CUSTOM_DAYS -> date.dayOfWeek.value in weekdays
            QuranRecurrence.MONTHLY -> if (monthDays.isEmpty()) {
                date.dayOfMonth == minOf(startDate.dayOfMonth, date.lengthOfMonth())
            } else date.dayOfMonth in monthDays
            QuranRecurrence.YEARLY -> {
                val selected = yearlyDates.ifEmpty { setOf("%02d-%02d".format(startDate.monthValue, startDate.dayOfMonth)) }
                "%02d-%02d".format(date.monthValue, date.dayOfMonth) in selected
            }
        }
    }
}

@Serializable
data class QuranStudyPlan(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val kind: QuranPlanKind,
    val target: QuranTargetRange,
    val schedule: QuranScheduleRule,
    val allocationMode: QuranAllocationMode = QuranAllocationMode.FIXED_RANGE,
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
    }
}

@Serializable
data class QuranReadingEvent(
    val id: String = UUID.randomUUID().toString(),
    val sessionId: String,
    val startedAtEpochMillis: Long,
    val completedAtEpochMillis: Long,
    val firstOrdinal: QuranOrdinal,
    val lastOrdinal: QuranOrdinal,
    val verifiedRead: Boolean,
    val assignedPlanIds: Set<String> = emptySet()
) {
    init {
        require(id.isNotBlank() && sessionId.isNotBlank() && assignedPlanIds.none { it.isBlank() })
        require(startedAtEpochMillis > 0 && completedAtEpochMillis >= startedAtEpochMillis)
        require(lastOrdinal.value >= firstOrdinal.value)
    }
}

@Serializable
enum class QuranDailyState { PLANNED, PARTIAL, COMPLETED, MISSED, RESCHEDULED, REST }
@Serializable
data class QuranDailyPlanEntry(
    val planId: String,
    @kotlinx.serialization.Serializable(with = QuranLocalDateSerializer::class)
    val date: LocalDate,
    val targetStartOrdinal: QuranOrdinal,
    val targetEndOrdinal: QuranOrdinal,
    val completedOrdinals: Set<Int> = emptySet(),
    val state: QuranDailyState = QuranDailyState.PLANNED,
    val reminderId: String? = null,
    @kotlinx.serialization.Serializable(with = QuranNullableLocalDateSerializer::class)
    val rescheduledTo: LocalDate? = null
) {
    init {
        require(planId.isNotBlank())
        require(targetEndOrdinal.value >= targetStartOrdinal.value)
        require(completedOrdinals.all { it in targetStartOrdinal.value..targetEndOrdinal.value })
        require(state != QuranDailyState.RESCHEDULED || rescheduledTo != null)
    }
}

@Serializable
enum class QuranMistakeKind { OMISSION, SUBSTITUTION, ORDER, REPETITION, HESITATION, OTHER }
@Serializable
data class QuranMemorizationMistake(
    val id: String = UUID.randomUUID().toString(),
    val reference: QuranAyahReference,
    val kind: QuranMistakeKind,
    val note: String = "",
    val occurredAtEpochMillis: Long
) {
    init { require(id.isNotBlank() && note.length <= 1_000 && occurredAtEpochMillis > 0) }
}

@Serializable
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

@Serializable
enum class QuranMaskMode { FULL_AYAH, SELECTED_WORDS, PROGRESSIVE, PAGE, SURAH }

@Serializable
data class QuranWordMask(
    val reference: QuranAyahReference,
    val hiddenWordIndexes: Set<Int>,
    val revealedWordIndexes: Set<Int> = emptySet()
) {
    init {
        require(hiddenWordIndexes.all { it >= 0 })
        require(revealedWordIndexes.all { it >= 0 && it in hiddenWordIndexes })
    }
}

@Serializable
data class QuranMemorizationSession(
    val id: String = UUID.randomUUID().toString(),
    val planId: String,
    val mode: QuranMaskMode,
    val references: List<QuranAyahReference>,
    val wordMasks: List<QuranWordMask> = emptyList(),
    val startedAtEpochMillis: Long,
    val currentReference: QuranAyahReference? = null
) {
    init {
        require(id.isNotBlank() && planId.isNotBlank() && references.isNotEmpty())
        require(startedAtEpochMillis > 0)
        require(wordMasks.all { it.reference in references })
        require(wordMasks.map { it.reference }.distinct().size == wordMasks.size)
        require(currentReference == null || currentReference in references)
    }
}

@Serializable
enum class QuranTasmeeWordStatus {
    CORRECT,
    APPARENT_OMISSION,
    APPARENT_INSERTION,
    UNCERTAIN,
    UNATTEMPTED
}

/** Local word-level feedback; the canonical Quran text remains unchanged. */
@Serializable
data class QuranTasmeeWordFeedback(
    val passageWordIndex: Int,
    val reference: QuranAyahReference,
    val expectedWord: String?,
    val recognizedWord: String?,
    val status: QuranTasmeeWordStatus
) {
    init {
        require(passageWordIndex >= 0)
        require(expectedWord == null || expectedWord.isNotBlank() && expectedWord.length <= 100)
        require(recognizedWord == null || recognizedWord.isNotBlank() && recognizedWord.length <= 100)
        require(expectedWord != null || recognizedWord != null)
        when (status) {
            QuranTasmeeWordStatus.CORRECT,
            QuranTasmeeWordStatus.UNCERTAIN ->
                require(expectedWord != null && recognizedWord != null)
            QuranTasmeeWordStatus.APPARENT_OMISSION,
            QuranTasmeeWordStatus.UNATTEMPTED ->
                require(expectedWord != null && recognizedWord == null)
            QuranTasmeeWordStatus.APPARENT_INSERTION ->
                require(expectedWord == null && recognizedWord != null)
        }
    }
}

@Serializable
data class QuranTasmeeAttempt(
    val id: String = UUID.randomUUID().toString(),
    val planId: String?,
    val references: List<QuranAyahReference>,
    /** App-private file path or content URI; never uploaded by this model. */
    val privateRecordingLocation: String?,
    val durationMillis: Long,
    val mistakes: List<QuranMemorizationMistake>,
    val textComparisonStatus: TextComparisonStatus,
    val createdAtEpochMillis: Long,
    /** Local recognizer transcript only; never uploaded or synced. */
    val recognizedTranscript: String? = null,
    val recognitionScore: Double? = null,
    val scorePercent: Int? = null,
    val overallPercent: Int? = null,
    val wordFeedback: List<QuranTasmeeWordFeedback> = emptyList()
) {
    fun withRecognitionUnavailable(): QuranTasmeeAttempt =
        if (textComparisonStatus == TextComparisonStatus.ASSISTIVE_ONLY) this
        else copy(textComparisonStatus = TextComparisonStatus.UNAVAILABLE)

    init {
        require(id.isNotBlank() && references.isNotEmpty())
        require(privateRecordingLocation == null || privateRecordingLocation.isNotBlank())
        require(durationMillis >= 0 && createdAtEpochMillis > 0)
        require(recognizedTranscript == null || recognizedTranscript.length <= 20_000)
        require(recognitionScore == null || recognitionScore.isFinite() && recognitionScore in 0.0..1.0)
        require(scorePercent == null || scorePercent in 0..100)
        require(overallPercent == null || overallPercent in 0..100)
        require(wordFeedback.all { it.reference in references })
        require(wordFeedback.map { it.passageWordIndex }.distinct().size == wordFeedback.size)
        require(
            recognizedTranscript == null && wordFeedback.isEmpty() &&
                scorePercent == null && overallPercent == null ||
                textComparisonStatus == TextComparisonStatus.ASSISTIVE_ONLY
        )
    }
}

@Serializable
enum class TextComparisonStatus { NOT_RUN, ASSISTIVE_ONLY, UNAVAILABLE }
@Serializable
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

@Serializable
data class QuranTopicAyahLink(
    val topicId: String,
    val reference: QuranAyahReference,
    val relation: String = ""
) {
    init { require(topicId.isNotBlank() && relation.length <= 500) }
}

@Serializable
data class QuranStudyCollection(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val topicIds: Set<String> = emptySet(),
    val ayahs: Set<QuranAyahReference> = emptySet(),
    val createdAtEpochMillis: Long
) {
    init { require(id.isNotBlank() && title.isNotBlank() && createdAtEpochMillis > 0) }
}

@Serializable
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
