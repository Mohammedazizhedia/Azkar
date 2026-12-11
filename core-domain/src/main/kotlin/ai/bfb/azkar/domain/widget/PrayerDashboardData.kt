package ai.bfb.azkar.domain.widget

import java.time.Duration
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime

enum class PrayerName(val arabicLabel: String) {
    FAJR("الفجر"),
    SUNRISE("الشروق"),
    DHUHR("الظهر"),
    ASR("العصر"),
    MAGHRIB("المغرب"),
    ISHA("العشاء")
}

/** Explicitly sourced schedule for one local calendar date. */
data class PrayerTimesDay(
    val date: LocalDate,
    val fajr: LocalTime,
    val sunrise: LocalTime,
    val dhuhr: LocalTime,
    val asr: LocalTime,
    val maghrib: LocalTime,
    val isha: LocalTime,
    val sourceLabel: String
) {
    init {
        require(sourceLabel.isNotBlank())
        require(listOf(fajr, sunrise, dhuhr, asr, maghrib, isha)
            .zipWithNext().all { (a, b) -> a < b }) {
            "Prayer times must be in chronological order"
        }
    }

    fun prayerTime(name: PrayerName): LocalTime = when (name) {
        PrayerName.FAJR -> fajr
        PrayerName.SUNRISE -> sunrise
        PrayerName.DHUHR -> dhuhr
        PrayerName.ASR -> asr
        PrayerName.MAGHRIB -> maghrib
        PrayerName.ISHA -> isha
    }
}

data class NextPrayer(
    val name: PrayerName,
    val at: ZonedDateTime,
    val remaining: Duration
)

data class PreviousPrayer(
    val name: PrayerName,
    val at: ZonedDateTime,
    val elapsed: Duration
)

object PrayerCountdownCalculator {
    private val countedPrayers = listOf(
        PrayerName.FAJR, PrayerName.DHUHR, PrayerName.ASR,
        PrayerName.MAGHRIB, PrayerName.ISHA
    )

    /**
     * Sunrise is displayed but is not treated as a salah. If today's Isha has
     * passed, tomorrow's Fajr is used; callers must supply that date's schedule.
     */
    fun nextPrayer(
        now: ZonedDateTime,
        today: PrayerTimesDay,
        tomorrow: PrayerTimesDay
    ): NextPrayer {
        require(today.date == now.toLocalDate()) { "today schedule date does not match now" }
        require(tomorrow.date == today.date.plusDays(1)) { "tomorrow schedule must be the next date" }

        val nextToday = countedPrayers.firstOrNull { name ->
            now.toLocalTime() < today.prayerTime(name)
        }
        val targetDate = if (nextToday == null) tomorrow else today
        val targetName = nextToday ?: PrayerName.FAJR
        val targetTime = targetDate.prayerTime(targetName)
        val target = ZonedDateTime.of(targetDate.date, targetTime, now.zone)
        return NextPrayer(targetName, target, Duration.between(now, target).coerceAtLeastZero())
    }

    /**
     * Returns the most recent obligatory prayer. Before today's Fajr, yesterday's
     * Isha is used so the dashboard never shows a future prayer as "previous".
     */
    fun previousPrayer(
        now: ZonedDateTime,
        yesterday: PrayerTimesDay,
        today: PrayerTimesDay
    ): PreviousPrayer {
        require(today.date == now.toLocalDate()) { "today schedule date does not match now" }
        require(yesterday.date == today.date.minusDays(1)) { "yesterday schedule must be the previous date" }

        val previousToday = countedPrayers.lastOrNull { name ->
            now.toLocalTime() >= today.prayerTime(name)
        }
        val targetDate = if (previousToday == null) yesterday else today
        val targetName = previousToday ?: PrayerName.ISHA
        val target = ZonedDateTime.of(targetDate.date, targetDate.prayerTime(targetName), now.zone)
        return PreviousPrayer(targetName, target, Duration.between(target, now).coerceAtLeastZero())
    }

    private fun Duration.coerceAtLeastZero(): Duration = if (isNegative) Duration.ZERO else this
}

data class EgyptPrayerCity(val name: String, val latitude: Double, val longitude: Double, val timeZoneId: String = "Africa/Cairo")

/** Curated city-centre coordinates for offline setup; users can still edit coordinates manually. */
object EgyptPrayerCities {
    val all = listOf(
        EgyptPrayerCity("القاهرة", 30.0444, 31.2357),
        EgyptPrayerCity("الجيزة", 30.0131, 31.2089),
        EgyptPrayerCity("الإسكندرية", 31.2001, 29.9187),
        EgyptPrayerCity("طنطا", 30.7865, 31.0004),
        EgyptPrayerCity("المنصورة", 31.0409, 31.3785),
        EgyptPrayerCity("الزقازيق", 30.5877, 31.5020),
        EgyptPrayerCity("الإسماعيلية", 30.5965, 32.2715),
        EgyptPrayerCity("السويس", 29.9668, 32.5498),
        EgyptPrayerCity("بورسعيد", 31.2653, 32.3019),
        EgyptPrayerCity("دمياط", 31.4175, 31.8144),
        EgyptPrayerCity("دمنهور", 31.0341, 30.4682),
        EgyptPrayerCity("الفيوم", 29.3084, 30.8428),
        EgyptPrayerCity("بني سويف", 29.0661, 31.0994),
        EgyptPrayerCity("المنيا", 28.1099, 30.7503),
        EgyptPrayerCity("أسيوط", 27.1809, 31.1837),
        EgyptPrayerCity("سوهاج", 26.5569, 31.6948),
        EgyptPrayerCity("قنا", 26.1551, 32.7160),
        EgyptPrayerCity("الأقصر", 25.6872, 32.6396),
        EgyptPrayerCity("أسوان", 24.0889, 32.8998),
        EgyptPrayerCity("الغردقة", 27.2579, 33.8116),
        EgyptPrayerCity("شرم الشيخ", 27.9158, 34.3299),
        EgyptPrayerCity("مرسى مطروح", 31.3543, 27.2373),
        EgyptPrayerCity("العريش", 31.1321, 33.8033)
    )
}

enum class PrayerTimeSource { MANUAL, CALCULATED }
enum class PrayerCalculationMethod {
    EGYPTIAN_GENERAL_AUTHORITY, UMM_AL_QURA, MUSLIM_WORLD_LEAGUE,
    NORTH_AMERICA, KARACHI, MANUAL
}
enum class AsrJuristicMethod { STANDARD, HANAFI }
enum class HighLatitudeRule { MIDDLE_OF_NIGHT, ONE_SEVENTH, ANGLE_BASED }

data class PrayerMinuteAdjustments(
    val fajr: Int = 0,
    val dhuhr: Int = 0,
    val asr: Int = 0,
    val maghrib: Int = 0,
    val isha: Int = 0
) {
    init { require(listOf(fajr, dhuhr, asr, maghrib, isha).all { it in -30..30 }) { "Prayer adjustments must be between -30 and +30 minutes" } }
}


/** Parse a user-entered minute offset without silently converting invalid input to zero. */
fun parsePrayerMinuteAdjustment(value: String): Int {
    val parsed = value.toIntOrNull()
        ?: throw IllegalArgumentException("أدخل رقمًا صحيحًا لتصحيح وقت الصلاة.")
    require(parsed in -30..30) { "تصحيح كل صلاة يجب أن يكون بين -30 و+30 دقيقة." }
    return parsed
}

data class PrayerDashboardPreferences(
    val locationLabel: String,
    val timeZoneId: String,
    val source: PrayerTimeSource = PrayerTimeSource.MANUAL,
    val calculationMethod: PrayerCalculationMethod = PrayerCalculationMethod.MANUAL,
    val asrMethod: AsrJuristicMethod = AsrJuristicMethod.STANDARD,
    val highLatitudeRule: HighLatitudeRule = HighLatitudeRule.MIDDLE_OF_NIGHT,
    val use24HourClock: Boolean = true,
    val manualFajr: String? = null,
    val manualSunrise: String? = null,
    val manualDhuhr: String? = null,
    val manualAsr: String? = null,
    val manualMaghrib: String? = null,
    val manualIsha: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val minuteAdjustments: PrayerMinuteAdjustments = PrayerMinuteAdjustments()
) {
    init {
        require(locationLabel.isNotBlank())
        require(runCatching { ZoneId.of(timeZoneId) }.isSuccess) { "invalid time zone" }
        if (source == PrayerTimeSource.CALCULATED) {
            require(calculationMethod != PrayerCalculationMethod.MANUAL)
            require(latitude != null && latitude in -90.0..90.0)
            require(longitude != null && longitude in -180.0..180.0)
        } else if (latitude != null || longitude != null) {
            require(latitude != null && latitude in -90.0..90.0)
            require(longitude != null && longitude in -180.0..180.0)
        }
        if (source == PrayerTimeSource.MANUAL) {
            val manualTimes = listOf(manualFajr, manualSunrise, manualDhuhr, manualAsr, manualMaghrib, manualIsha)
            val parsedTimes = manualTimes.map { value ->
                LocalTime.parse(requireNotNull(value) {
                    "manual prayer schedule must provide six valid HH:mm times"
                })
            }
            require(parsedTimes.zipWithNext().all { (first, second) -> first < second }) {
                "manual prayer times must be in chronological order"
            }
        }
    }
}
