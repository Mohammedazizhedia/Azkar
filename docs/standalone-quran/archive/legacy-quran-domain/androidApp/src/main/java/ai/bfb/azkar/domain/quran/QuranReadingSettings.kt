package ai.bfb.azkar.domain.quran

import java.time.DayOfWeek
import java.time.LocalDate

enum class MushafPaperTheme(val labelAr: String, val backgroundHex: String, val inkHex: String) {
    FOLLOW_AZKAR("متوافق مع ثيم أذكار", "", ""),
    MUSHAF_CREAM("ورق مصحف كريمي", "#FBF6E9", "#1E1B16"),
    PURE_WHITE("أبيض ناصع", "#FFFFFF", "#121417"),
    SOFT_SEPIA("بني هادئ (سيبيا)", "#F3E7D3", "#2A2118"),
    NIGHT_DARK("ليلي داكن", "#121518", "#EAECEF")
}

data class QuranReadingPreferences(
    val paperTheme: MushafPaperTheme = MushafPaperTheme.PURE_WHITE,
    val tajweedEnabled: Boolean = true,
    val highlightDifficultWords: Boolean = true,
    val difficultWordColorIndex: Int = 0,
    val selectedTafsirId: String = "ar.muyassar",
    val showSurahVirtueBanner: Boolean = true,
    val autoCompleteWirdOnReachEnd: Boolean = true,
    val landscapeEnabled: Boolean = false
) {
    init {
        require(difficultWordColorIndex in 0..5)
        require(selectedTafsirId in setOf("ar.muyassar", "ar.saddi", "ar.ibn-kathir", "ar.tabari", "ar.baghawi"))
    }
}

enum class QuranWirdUnit(val labelAr: String, val maxTotal: Int) {
    PAGES("صفحة", 604),
    HIZB("حزب", 60),
    JUZ("جزء", 30),
    SURAHS("سورة", 114)
}

enum class QuranRuleRecurrence(val labelAr: String) {
    DAILY("يومي"),
    WEEKLY("أسبوعي"),
    MONTHLY("شهري"),
    YEARLY("سنوي")
}

object QuranSurahCatalog {
    val namesAr = listOf(
        "الفاتحة", "البقرة", "آل عمران", "النساء", "المائدة", "الأنعام", "الأعراف", "الأنفال", "التوبة", "يونس",
        "هود", "يوسف", "الرعد", "إبراهيم", "الحجر", "النحل", "الإسراء", "الكهف", "مريم", "طه",
        "الأنبياء", "الحج", "المؤمنون", "النور", "الفرقان", "الشعراء", "النمل", "القصص", "العنكبوت", "الروم",
        "لقمان", "السجدة", "الأحزاب", "سبأ", "فاطر", "يس", "الصافات", "ص", "الزمر", "غافر",
        "فصلت", "الشورى", "الزخرف", "الدخان", "الجاثية", "الأحقاف", "محمد", "الفتح", "الحجرات", "ق",
        "الذاريات", "الطور", "النجم", "القمر", "الرحمن", "الواقعة", "الحديد", "المجادلة", "الحشر", "الممتحنة",
        "الصف", "الجمعة", "المنافقون", "التغابن", "الطلاق", "التحريم", "الملك", "القلم", "الحاقة", "المعارج",
        "نوح", "الجن", "المزمل", "المدثر", "القيامة", "الإنسان", "المرسلات", "النبأ", "النازعات", "عبس",
        "التكوير", "الانفطار", "المطففين", "الانشقاق", "البروج", "الطارق", "الأعلى", "الغاشية", "الفجر", "البلد",
        "الشمس", "الليل", "الضحى", "الشرح", "التين", "العلق", "القدر", "البينة", "الزلزلة", "العاديات",
        "القارعة", "التكاثر", "العصر", "الهمزة", "الفيل", "قريش", "الماعون", "الكوثر", "الكافرون", "النصر",
        "المسد", "الإخلاص", "الفلق", "الناس"
    )

    fun name(number: Int): String = namesAr.getOrElse(number - 1) { error("رقم السورة خارج النطاق.") }
}

data class QuranScheduledSurahRule(
    val id: String,
    val surahNumber: Int,
    val surahNameAr: String,
    val daysOfWeek: Set<DayOfWeek> = emptySet(),
    val preferredTimeHHmm: String = "21:00",
    val enabled: Boolean = true,
    val recurrence: QuranRuleRecurrence = if (daysOfWeek.isEmpty()) QuranRuleRecurrence.DAILY else QuranRuleRecurrence.WEEKLY,
    val dayOfMonth: Int = 1,
    val monthOfYear: Int = 1
) {
    init {
        require(id.matches(Regex("^[a-z0-9][a-z0-9._-]*$")))
        require(surahNumber in 1..114 && surahNameAr.isNotBlank())
        require(preferredTimeHHmm.matches(Regex("^(?:[01]\\d|2[0-3]):[0-5]\\d$")))
        require(dayOfMonth in 1..28 && monthOfYear in 1..12)
        require(recurrence != QuranRuleRecurrence.WEEKLY || daysOfWeek.isNotEmpty()) {
            "اختر يومًا واحدًا على الأقل للجدولة الأسبوعية."
        }
    }

    fun appliesTo(date: LocalDate): Boolean = enabled && when (recurrence) {
        QuranRuleRecurrence.DAILY -> true
        QuranRuleRecurrence.WEEKLY -> date.dayOfWeek in daysOfWeek
        QuranRuleRecurrence.MONTHLY -> date.dayOfMonth == dayOfMonth
        QuranRuleRecurrence.YEARLY -> date.dayOfMonth == dayOfMonth && date.monthValue == monthOfYear
    }
}

data class QuranWirdScheduleConfig(
    val enabled: Boolean = true,
    val variableUnit: QuranWirdUnit = QuranWirdUnit.PAGES,
    val variableAmountPerDay: Int = 10,
    val currentCursor: Int = 1,
    val variablePreferredTimeHHmm: String = "20:00",
    val fixedAndDayRules: List<QuranScheduledSurahRule> = defaultRecommendedRules()
) {
    init {
        require(variableAmountPerDay in 1..variableUnit.maxTotal)
        require(currentCursor in 1..variableUnit.maxTotal)
        require(variablePreferredTimeHHmm.matches(Regex("^(?:[01]\\d|2[0-3]):[0-5]\\d$")))
        require(fixedAndDayRules.map { it.id }.distinct().size == fixedAndDayRules.size)
    }

    companion object {
        fun defaultRecommendedRules(): List<QuranScheduledSurahRule> = listOf(
            QuranScheduledSurahRule("rule_mulk_daily", 67, "الملك"),
            QuranScheduledSurahRule("rule_waqiah_daily", 56, "الواقعة", preferredTimeHHmm = "21:30"),
            QuranScheduledSurahRule("rule_kahf_friday", 18, "الكهف", setOf(DayOfWeek.FRIDAY), "10:00", recurrence = QuranRuleRecurrence.WEEKLY),
            QuranScheduledSurahRule("rule_baqarah_sat_tue", 2, "البقرة", setOf(DayOfWeek.SATURDAY, DayOfWeek.TUESDAY), "17:00", recurrence = QuranRuleRecurrence.WEEKLY)
        )
    }
}

data class GeneratedQuranWirdItem(
    val stableTaskId: String,
    val date: LocalDate,
    val titleAr: String,
    val subtitleAr: String,
    val scheduledTimeHHmm: String,
    val targetKind: QuranWirdTargetKind,
    val rangeStart: Int,
    val rangeEnd: Int,
    val isVariableSequential: Boolean,
    val targhibTarhibReminderAr: String? = null
)

object QuranWirdPlanGenerator {
    fun generateForDate(
        config: QuranWirdScheduleConfig,
        targetDate: LocalDate,
        dayOffset: Int = 0
    ): List<GeneratedQuranWirdItem> {
        if (!config.enabled) return emptyList()
        require(dayOffset >= 0)
        val result = mutableListOf<GeneratedQuranWirdItem>()
        val max = config.variableUnit.maxTotal
        val amount = config.variableAmountPerDay
        val start = (((config.currentCursor - 1) + (dayOffset * amount)) % max) + 1
        val values = (0 until amount).map { offset -> ((start - 1 + offset) % max) + 1 }

        when (config.variableUnit) {
            QuranWirdUnit.PAGES -> {
                val ranges = mutableListOf<IntRange>()
                var rangeStart = values.first()
                var previous = rangeStart
                values.drop(1).forEach { value ->
                    if (value != previous + 1) {
                        ranges += rangeStart..previous
                        rangeStart = value
                    }
                    previous = value
                }
                ranges += rangeStart..previous
                ranges.forEachIndexed { index, range ->
                    result += GeneratedQuranWirdItem(
                        stableTaskId = "quran_wird_var_${targetDate}_PAGES_$start-$index",
                        date = targetDate,
                        titleAr = "الورد القرآني المتتابع",
                        subtitleAr = "من صفحة ${range.first} إلى ${range.last}",
                        scheduledTimeHHmm = config.variablePreferredTimeHHmm,
                        targetKind = QuranWirdTargetKind.PAGES,
                        rangeStart = range.first,
                        rangeEnd = range.last,
                        isVariableSequential = true
                    )
                }
            }
            QuranWirdUnit.HIZB, QuranWirdUnit.JUZ, QuranWirdUnit.SURAHS -> {
                val kind = when (config.variableUnit) {
                    QuranWirdUnit.HIZB -> QuranWirdTargetKind.HIZB
                    QuranWirdUnit.JUZ -> QuranWirdTargetKind.JUZ
                    else -> QuranWirdTargetKind.SURAH
                }
                values.forEach { value ->
                    val label = when (config.variableUnit) {
                        QuranWirdUnit.HIZB -> "الحزب"
                        QuranWirdUnit.JUZ -> "الجزء"
                        else -> "السورة"
                    }
                    result += GeneratedQuranWirdItem(
                        stableTaskId = "quran_wird_var_${targetDate}_${config.variableUnit.name}_$value",
                        date = targetDate,
                        titleAr = value.toString(),
                        subtitleAr = "ورد متغير يومي • $label $value",
                        scheduledTimeHHmm = config.variablePreferredTimeHHmm,
                        targetKind = kind,
                        rangeStart = value,
                        rangeEnd = value,
                        isVariableSequential = true
                    )
                }
            }
        }

        config.fixedAndDayRules.filter { it.appliesTo(targetDate) }.forEach { rule ->
            result += GeneratedQuranWirdItem(
                stableTaskId = "quran_wird_rule_${targetDate}_${rule.id}",
                date = targetDate,
                titleAr = rule.surahNumber.toString(),
                subtitleAr = "قراءة سورة ${rule.surahNameAr}",
                scheduledTimeHHmm = rule.preferredTimeHHmm,
                targetKind = QuranWirdTargetKind.SURAH,
                rangeStart = rule.surahNumber,
                rangeEnd = rule.surahNumber,
                isVariableSequential = false
            )
        }
        return result
    }

    fun advanceCursorAfterCompletion(config: QuranWirdScheduleConfig): QuranWirdScheduleConfig {
        val max = config.variableUnit.maxTotal
        val next = ((config.currentCursor - 1 + config.variableAmountPerDay) % max) + 1
        return config.copy(currentCursor = next)
    }
}

data class QuranWidgetContentState(
    val surahNameAr: String,
    val ayahNumber: Int,
    val ayahTextAr: String,
    val noteOrVirtueAr: String? = null,
    val isFromDailyWird: Boolean = true
)

object QuranWidgetFormatter {
    fun formatSharePayload(state: QuranWidgetContentState): String {
        val base = "﴿${state.ayahTextAr}﴾\\n[سورة ${state.surahNameAr} : آية ${state.ayahNumber}]"
        return if (state.noteOrVirtueAr.isNullOrBlank()) base else "$base\\n${state.noteOrVirtueAr}"
    }
}
