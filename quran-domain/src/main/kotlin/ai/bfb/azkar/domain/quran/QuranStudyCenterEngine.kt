package ai.bfb.azkar.domain.quran

import java.time.LocalDate
import java.time.temporal.ChronoUnit

/** Pure deterministic engines; host adapters own clocks, persistence and notifications. */
object QuranStudyCenterEngine {
    fun scheduledDates(plan: QuranStudyPlan, from: LocalDate, through: LocalDate): List<LocalDate> {
        require(!through.isBefore(from))
        if (plan.status != QuranPlanStatus.ACTIVE) return emptyList()
        return generateSequence(from) { it.plusDays(1) }
            .takeWhile { !it.isAfter(through) }
            .filter(plan.schedule::occursOn)
            .toList()
    }

    /**
     * Counts only verified, unique reading events. Reopened sessions and duplicate event IDs
     * cannot inflate progress. Ranges are intersected with the plan target in canonical order.
     */
    fun completedOrdinals(
        targetStart: Int,
        targetEndInclusive: Int,
        events: List<QuranReadingEvent>,
        planId: String? = null
    ): Set<Int> {
        require(targetStart in 1..6_236 && targetEndInclusive in targetStart..6_236)
        return events.asSequence()
            .filter { it.verifiedRead && (planId == null || planId in it.assignedPlanIds) }
            .distinctBy { it.id }
            .flatMap { event ->
                (maxOf(targetStart, event.firstOrdinal.value)..minOf(targetEndInclusive, event.lastOrdinal.value)).asSequence()
            }
            .toSet()
    }

    /** Resolve a user target to the exact contiguous range in the verified canonical ayah index. */
    fun resolveTargetOrdinals(target: QuranTargetRange, corpus: List<QuranAyah>): IntRange {
        require(corpus.size == 6_236) { "يجب استخدام فهرس المصحف الكامل الموثق." }
        require(corpus.first().surahNumber == 1 && corpus.first().ayahNumber == 1)
        require(corpus.zipWithNext().all { (a, b) ->
            (b.surahNumber == a.surahNumber && b.ayahNumber == a.ayahNumber + 1) ||
                (b.surahNumber == a.surahNumber + 1 && b.ayahNumber == 1)
        }) { "فهرس الآيات غير مرتب ترتيبًا مصحفيًا صحيحًا." }
        if (target.unit == QuranTargetUnit.AYAH) return target.start..target.endInclusive
        val matches = corpus.mapIndexedNotNull { index, ayah ->
            val selected = when (target.unit) {
                QuranTargetUnit.AYAH -> false
                QuranTargetUnit.PAGE -> ayah.pageNumber in target.start..target.endInclusive
                QuranTargetUnit.SURAH -> ayah.surahNumber in target.start..target.endInclusive
                QuranTargetUnit.JUZ -> ayah.juzNumber in target.start..target.endInclusive
                QuranTargetUnit.HIZB -> ayah.hizbQuarter in ((target.start - 1) * 4 + 1)..(target.endInclusive * 4)
            }
            if (selected) index + 1 else null
        }
        require(matches.isNotEmpty()) { "النطاق المحدد غير موجود في فهرس المصحف." }
        return matches.first()..matches.last()
    }

    /** Resolves a page/surah/juz/hizb target to canonical ayah references in Mushaf order. */
    fun resolveTargetReferences(target: QuranTargetRange, corpus: List<QuranAyah>): List<QuranAyahReference> {
        val ordinals = resolveTargetOrdinals(target, corpus)
        return ordinals.map { ordinal ->
            val ayah = corpus[ordinal - 1]
            QuranAyahReference(ayah.surahNumber, ayah.ayahNumber)
        }
    }

    /** Sequential plans distribute the complete target once across their scheduled dates. */
    fun allocateSequentialRanges(
        target: IntRange,
        dates: List<LocalDate>
    ): Map<LocalDate, IntRange> {
        require(!target.isEmpty() && target.first in 1..6_236 && target.last in target.first..6_236)
        require(dates.isNotEmpty() && dates.distinct().size == dates.size)
        val orderedDates = dates.sorted()
        val itemCount = target.last - target.first + 1
        val activeDays = minOf(orderedDates.size, itemCount)
        val base = itemCount / activeDays
        val extra = itemCount % activeDays
        var cursor = target.first
        return orderedDates.take(activeDays).mapIndexed { index, date ->
            val count = base + if (index < extra) 1 else 0
            val range = cursor..(cursor + count - 1)
            cursor += count
            date to range
        }.toMap()
    }

    fun progressPercent(targetCount: Int, completedCount: Int): Int {
        require(targetCount > 0 && completedCount >= 0)
        return ((completedCount.coerceAtMost(targetCount) * 100.0) / targetCount).toInt()
    }

    /** Distributes remaining pages across remaining calendar days without rewriting history. */
    fun allocateKhatmahPages(
        firstRemainingPage: Int,
        lastPage: Int,
        today: LocalDate,
        targetDate: LocalDate
    ): Map<LocalDate, IntRange> {
        require(firstRemainingPage in 1..604 && lastPage in firstRemainingPage..604)
        require(!targetDate.isBefore(today))
        val days = ChronoUnit.DAYS.between(today, targetDate).toInt() + 1
        val remaining = lastPage - firstRemainingPage + 1
        val base = remaining / days
        val extra = remaining % days
        var cursor = firstRemainingPage
        return (0 until days).associate { offset ->
            val count = base + if (offset < extra) 1 else 0
            val date = today.plusDays(offset.toLong())
            val range = cursor..(cursor + count - 1)
            cursor += count
            date to range
        }
    }

    /** Conservative spaced review: lapses shorten the interval; mastery grows only on success. */
    fun recordReview(
        current: QuranHifzMastery,
        successful: Boolean,
        reviewedAtEpochMillis: Long
    ): QuranHifzMastery {
        require(reviewedAtEpochMillis > 0)
        val successes = if (successful) current.successfulReviews + 1 else 0
        val lapses = current.lapseCount + if (successful) 0 else 1
        val mastery = when {
            successful -> (current.masteryPercent + (100 - current.masteryPercent) / 3 + 1).coerceAtMost(100)
            else -> (current.masteryPercent - 20).coerceAtLeast(0)
        }
        val intervalDays = when {
            !successful -> 1L
            successes == 1 -> 1L
            successes == 2 -> 3L
            successes == 3 -> 7L
            successes == 4 -> 14L
            else -> 30L
        }
        return current.copy(
            masteryPercent = mastery,
            successfulReviews = successes,
            lapseCount = lapses,
            lastReviewedAtEpochMillis = reviewedAtEpochMillis,
            nextReviewAtEpochMillis = reviewedAtEpochMillis + intervalDays * DAY_MILLIS
        )
    }

    fun dueReviews(items: List<QuranHifzMastery>, nowEpochMillis: Long): List<QuranHifzMastery> {
        require(nowEpochMillis > 0)
        return items.filter { it.nextReviewAtEpochMillis?.let { due -> due <= nowEpochMillis } == true }
            .sortedWith(compareBy<QuranHifzMastery> { it.nextReviewAtEpochMillis }.thenBy { it.masteryPercent })
    }

    fun progressSnapshot(
        plans: List<QuranStudyPlan>,
        readAyahOrdinals: Set<Int>,
        readPageNumbers: Set<Int>,
        mastery: List<QuranHifzMastery>,
        tasmeeAttempts: List<QuranTasmeeAttempt>,
        nowEpochMillis: Long
    ): QuranProgressSnapshot {
        require(readAyahOrdinals.all { it in 1..6_236 })
        require(readPageNumbers.all { it in 1..604 })
        require(nowEpochMillis > 0)
        val average = if (mastery.isEmpty()) 0 else mastery.sumOf { it.masteryPercent } / mastery.size
        return QuranProgressSnapshot(
            uniqueAyahsRead = readAyahOrdinals.size,
            uniquePagesRead = readPageNumbers.size,
            activePlans = plans.count { it.status == QuranPlanStatus.ACTIVE },
            completedPlans = plans.count { it.status == QuranPlanStatus.COMPLETED },
            hifzMasteryAverage = average,
            dueReviews = dueReviews(mastery, nowEpochMillis).size,
            tasmeeAttempts = tasmeeAttempts.size,
            mistakeCount = tasmeeAttempts.sumOf { it.mistakes.size }
        )
    }

    private const val DAY_MILLIS = 86_400_000L
}
