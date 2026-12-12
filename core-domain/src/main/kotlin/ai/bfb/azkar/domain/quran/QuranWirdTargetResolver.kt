package ai.bfb.azkar.domain.quran

enum class QuranWirdTargetKind { SURAH, JUZ, HIZB, PAGES }

data class QuranWirdPageRange(val firstPage: Int, val lastPage: Int) {
    init {
        require(firstPage in 1..604 && lastPage in firstPage..604) { "نطاق صفحات المصحف غير صالح." }
    }
}

/** Resolves a daily-plan Quran task to its complete Madinah Mushaf page range. */
object QuranWirdTargetResolver {
    fun resolveStartPage(corpus: List<QuranAyah>, surahArabicNames: Map<Int, String>, kind: QuranWirdTargetKind, title: String, detail: String = ""): Int =
        resolvePageRange(corpus, surahArabicNames, kind, title, detail).firstPage

    fun resolvePageRange(
        corpus: List<QuranAyah>,
        surahArabicNames: Map<Int, String>,
        kind: QuranWirdTargetKind,
        title: String,
        detail: String = ""
    ): QuranWirdPageRange {
        require(corpus.isNotEmpty()) { "لا توجد حزمة مصحف مثبتة." }
        val matchingAyahs = when (kind) {
            QuranWirdTargetKind.SURAH -> {
                val normalized = normalizeDigits(title).trim()
                val number = normalized.toIntOrNull() ?: surahArabicNames.entries.firstOrNull {
                    QuranSearchNormalizer.normalizeForSearch(it.value) == QuranSearchNormalizer.normalizeForSearch(normalized)
                }?.key ?: error("اسم السورة غير موجود في فهرس المصحف المثبت.")
                require(number in 1..114) { "رقم السورة يجب أن يكون بين 1 و114." }
                corpus.filter { it.surahNumber == number }
            }
            QuranWirdTargetKind.JUZ -> {
                val number = normalizeDigits(title).trim().toIntOrNull() ?: error("أدخل رقم الجزء من 1 إلى 30.")
                require(number in 1..30) { "رقم الجزء يجب أن يكون بين 1 و30." }
                corpus.filter { it.juzNumber == number }
            }
            QuranWirdTargetKind.HIZB -> {
                val number = normalizeDigits(title).trim().toIntOrNull() ?: error("أدخل رقم الحزب من 1 إلى 60.")
                require(number in 1..60) { "رقم الحزب يجب أن يكون بين 1 و60." }
                val firstQuarter = (number - 1) * 4 + 1
                corpus.filter { it.hizbQuarter in firstQuarter..(number * 4) }
            }
            QuranWirdTargetKind.PAGES -> {
                val values = Regex("\\d+").findAll(normalizeDigits(detail)).mapNotNull { it.value.toIntOrNull() }.toList()
                require(values.size == 2) { "حدد صفحتي بداية ونهاية الورد." }
                val start = values[0]
                val end = values[1]
                require(start in 1..604 && end in start..604) { "نطاق الصفحات يجب أن يكون من 1 إلى 604 وبترتيب صحيح." }
                corpus.filter { it.pageNumber in start..end }
            }
        }
        require(matchingAyahs.isNotEmpty()) { "لم يُعثر على موضع الورد في حزمة المصحف المثبتة." }
        val pages = matchingAyahs.map { it.pageNumber }
        return QuranWirdPageRange(pages.minOrNull()!!, pages.maxOrNull()!!)
    }

    private fun normalizeDigits(value: String): String = buildString(value.length) {
        value.forEach { char ->
            val digit = when (char) {
                in '٠'..'٩' -> char.code - '٠'.code
                in '۰'..'۹' -> char.code - '۰'.code
                else -> char.digitToIntOrNull()
            }
            append(if (digit == null) char else ('0'.code + digit).toChar())
        }
    }
}
