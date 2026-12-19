package ai.bfb.azkar.domain.prayer

import ai.bfb.azkar.domain.widget.PrayerName
import java.time.LocalDate
import java.time.Instant
import java.time.ZoneId

enum class FardPrayer(
    val prayerName: PrayerName,
    val rawatibBeforeRequired: Int,
    val rawatibAfterRequired: Int
) {
    FAJR(PrayerName.FAJR, 2, 0),
    DHUHR(PrayerName.DHUHR, 4, 2),
    ASR(PrayerName.ASR, 0, 0),
    MAGHRIB(PrayerName.MAGHRIB, 0, 2),
    ISHA(PrayerName.ISHA, 0, 2);

    val arabicLabel: String get() = prayerName.arabicLabel
    val rawatibRequired: Int get() = rawatibBeforeRequired + rawatibAfterRequired
}

enum class PrayerOutcome { NOT_RECORDED, NOT_YET, IN_JAMAAH, ON_TIME, MISSED }

enum class PrayerAnalyticsPeriod(val labelAr: String) { DAY("اليوم"), WEEK("الأسبوع"), MONTH("الشهر"), YEAR("السنة") }

enum class MissedPrayerReason(val labelAr: String, val preventionTipAr: String) {
    SLEEP("النوم أو الإرهاق", "مراجعة النوم وضبط تذكير مناسب"),
    WORK_OR_TRAVEL("العمل أو التنقل", "تحديد استراحة ومكان مناسب للصلاة"),
    FORGETFULNESS("النسيان أو الانشغال", "تفعيل تذكير قبل خروج الوقت"),
    DELAY("التأجيل أو التسويف", "تقديم الصلاة على المهام غير العاجلة"),
    HEALTH_OR_OTHER("عارض صحي أو سبب آخر", "تسجيل ملاحظة وخطوة مناسبة للحالة")
}

data class PrayerAccountabilityRecord(
    val date: LocalDate,
    val prayer: FardPrayer,
    val outcome: PrayerOutcome = PrayerOutcome.NOT_RECORDED,
    val missedReason: MissedPrayerReason? = null,
    val makeupCompleted: Boolean = false,
    val rawatibBeforeCompleted: Int = 0,
    val rawatibAfterCompleted: Int = 0,
    val additionalNawafilRakaat: Int = 0,
    val adhanResponseCompleted: Boolean = false,
    val duaAfterAdhanCompleted: Boolean = false,
    val firstJamaahCompleted: Boolean = false,
    val postPrayerAdhkarCompleted: Boolean = false
) {
    init {
        require((missedReason == null && outcome != PrayerOutcome.MISSED) || outcome == PrayerOutcome.MISSED) {
            "A missed-prayer reason is only valid for a missed prayer"
        }
        require(!makeupCompleted || outcome == PrayerOutcome.MISSED)
        require(rawatibBeforeCompleted in 0..prayer.rawatibBeforeRequired)
        require(rawatibAfterCompleted in 0..prayer.rawatibAfterRequired)
        require(additionalNawafilRakaat in 0..200)
        require(!firstJamaahCompleted || outcome == PrayerOutcome.IN_JAMAAH) {
            "First-jamaah completion can only be recorded for a prayer marked as performed in jamaah"
        }
    }

    val rawatibCompleted: Int get() = rawatibBeforeCompleted + rawatibAfterCompleted
}

data class NightPrayerRecord(
    val date: LocalDate,
    val shafAndWitrRakaat: Int = 0,
    val qiyamRakaat: Int = 0
) {
    init {
        require(shafAndWitrRakaat in 0..11)
        require(qiyamRakaat in 0..200)
    }
}

data class PrayerAccountabilityDay(
    val date: LocalDate,
    val prayers: List<PrayerAccountabilityRecord>,
    val night: NightPrayerRecord = NightPrayerRecord(date)
) {
    init {
        require(prayers.size == FardPrayer.entries.size)
        require(prayers.map { it.prayer }.toSet() == FardPrayer.entries.toSet())
        require(prayers.all { it.date == date })
        require(night.date == date)
    }

    fun record(prayer: FardPrayer): PrayerAccountabilityRecord =
        prayers.first { it.prayer == prayer }

    fun replace(record: PrayerAccountabilityRecord): PrayerAccountabilityDay {
        require(record.date == date)
        return copy(prayers = prayers.map { if (it.prayer == record.prayer) record else it })
    }

    companion object {
        fun empty(date: LocalDate) = PrayerAccountabilityDay(
            date = date,
            prayers = FardPrayer.entries.map { PrayerAccountabilityRecord(date, it) }
        )
    }
}

/** Returns the detailed missed-prayer history for the selected analytics range, newest first. */
fun missedPrayerRecords(days: List<PrayerAccountabilityDay>): List<PrayerAccountabilityRecord> =
    days.asSequence()
        .flatMap { it.prayers.asSequence() }
        .filter { it.outcome == PrayerOutcome.MISSED }
        .sortedWith(compareByDescending<PrayerAccountabilityRecord> { it.date }.thenBy { it.prayer.ordinal })
        .toList()

data class PostPrayerFollowUpConfig(
    val enabled: Boolean = true,
    val defaultDelayMinutes: Int = 30,
    val perPrayerDelayMinutes: Map<FardPrayer, Int> = emptyMap(),
    val disabledPrayers: Set<FardPrayer> = emptySet()
) {
    init {
        require(defaultDelayMinutes in 5..180)
        require(perPrayerDelayMinutes.values.all { it in 5..180 })
    }

    fun delayFor(prayer: FardPrayer): Int =
        perPrayerDelayMinutes[prayer] ?: defaultDelayMinutes

    fun isEnabledFor(prayer: FardPrayer): Boolean = enabled && prayer !in disabledPrayers
}

data class PrayerAccountabilitySummary(
    val recordedFards: Int,
    val notYetCount: Int,
    val jamaahCount: Int,
    val onTimeCount: Int,
    val missedCount: Int,
    val unresolvedMissedCount: Int,
    val jamaahPercent: Int,
    val onTimePercent: Int,
    val rawatibCompletedRakaat: Int,
    val rawatibRequiredRakaat: Int,
    val additionalNawafilRakaat: Int,
    val shafAndWitrRakaat: Int,
    val qiyamRakaat: Int,
    val mostCommonMissedReason: MissedPrayerReason?,
    val adhanResponseCount: Int,
    val duaAfterAdhanCount: Int,
    val firstJamaahCount: Int,
    val postPrayerAdhkarCount: Int
)

object PrayerAccountabilityEngine {
    fun setOutcome(
        current: PrayerAccountabilityRecord,
        outcome: PrayerOutcome,
        reason: MissedPrayerReason? = null
    ): PrayerAccountabilityRecord {
        require((outcome == PrayerOutcome.MISSED) || reason == null)
        return when (outcome) {
            PrayerOutcome.MISSED -> current.copy(
                outcome = outcome,
                missedReason = reason ?: current.missedReason,
                makeupCompleted = false,
                firstJamaahCompleted = false
            )
            else -> current.copy(
                outcome = outcome,
                missedReason = null,
                makeupCompleted = false,
                firstJamaahCompleted = if (outcome == PrayerOutcome.IN_JAMAAH) current.firstJamaahCompleted else false
            )
        }
    }

    fun setFirstJamaahCompleted(
        current: PrayerAccountabilityRecord,
        completed: Boolean
    ): PrayerAccountabilityRecord {
        require(!completed || current.outcome == PrayerOutcome.IN_JAMAAH) {
            "First-jamaah goal is available only when the prayer is recorded as jamaah"
        }
        return current.copy(firstJamaahCompleted = completed)
    }

    fun setMakeupCompleted(
        current: PrayerAccountabilityRecord,
        completed: Boolean
    ): PrayerAccountabilityRecord {
        require(current.outcome == PrayerOutcome.MISSED) {
            "Only a prayer recorded as missed can be marked as made up"
        }
        return current.copy(makeupCompleted = completed)
    }

    fun setRawatib(
        current: PrayerAccountabilityRecord,
        before: Int = current.rawatibBeforeCompleted,
        after: Int = current.rawatibAfterCompleted
    ): PrayerAccountabilityRecord = current.copy(
        rawatibBeforeCompleted = before.coerceIn(0, current.prayer.rawatibBeforeRequired),
        rawatibAfterCompleted = after.coerceIn(0, current.prayer.rawatibAfterRequired)
    )

    fun summarize(days: List<PrayerAccountabilityDay>): PrayerAccountabilitySummary {
        val records = days.flatMap { it.prayers }
        val recorded = records.filter { it.outcome != PrayerOutcome.NOT_RECORDED }
        val finalized = records.filter { it.outcome == PrayerOutcome.IN_JAMAAH || it.outcome == PrayerOutcome.ON_TIME || it.outcome == PrayerOutcome.MISSED }
        val missed = finalized.filter { it.outcome == PrayerOutcome.MISSED }
        val reasons = missed.mapNotNull { it.missedReason }.groupingBy { it }.eachCount()
        val rawatibDone = records.sumOf { it.rawatibCompleted }
        val rawatibRequired = days.sumOf { day -> day.prayers.sumOf { it.prayer.rawatibRequired } }
        val jamaah = finalized.count { it.outcome == PrayerOutcome.IN_JAMAAH }
        val onTime = finalized.count { it.outcome == PrayerOutcome.ON_TIME || it.outcome == PrayerOutcome.IN_JAMAAH }
        val denominator = finalized.size.coerceAtLeast(1)
        return PrayerAccountabilitySummary(
            recordedFards = recorded.size,
            notYetCount = recorded.count { it.outcome == PrayerOutcome.NOT_YET },
            jamaahCount = jamaah,
            onTimeCount = onTime,
            missedCount = missed.size,
            unresolvedMissedCount = missed.count { !it.makeupCompleted },
            jamaahPercent = (jamaah * 100 / denominator),
            onTimePercent = (onTime * 100 / denominator),
            rawatibCompletedRakaat = rawatibDone,
            rawatibRequiredRakaat = rawatibRequired,
            additionalNawafilRakaat = records.sumOf { it.additionalNawafilRakaat },
            shafAndWitrRakaat = days.sumOf { it.night.shafAndWitrRakaat },
            qiyamRakaat = days.sumOf { it.night.qiyamRakaat },
            mostCommonMissedReason = reasons.maxByOrNull { it.value }?.key,
            adhanResponseCount = records.count { it.adhanResponseCompleted },
            duaAfterAdhanCount = records.count { it.duaAfterAdhanCompleted },
            firstJamaahCount = records.count { it.firstJamaahCompleted },
            postPrayerAdhkarCount = records.count { it.postPrayerAdhkarCompleted }
        )
    }
}

/** Keeps a prayer's accountability attached to the local date on which the prayer time occurred, even if its follow-up notification crosses midnight. */
fun accountabilityDateForPrayer(prayerAt: Instant, zone: ZoneId): LocalDate = prayerAt.atZone(zone).toLocalDate()
