package ai.bfb.azkar.data.quranws

import org.json.JSONObject
import ws.quran.qvp.QvpLayer
import ws.quran.qvp.QvpPage
import ws.quran.qvp.Selector
import java.nio.ByteBuffer
import java.nio.ByteOrder

/** Parse QVP's canonical one-based surah:ayah:word identity. */
internal fun parseQvpWordIdentity(wordKey: String): Triple<Int, Int, Int>? {
    val parts = wordKey.split(':')
    if (parts.size != 3) return null
    val surah = parts[0].toIntOrNull() ?: return null
    val ayah = parts[1].toIntOrNull() ?: return null
    val word = parts[2].toIntOrNull() ?: return null
    return if (surah in 1..114 && ayah > 0 && word > 0) Triple(surah, ayah, word) else null
}

/**
 * Verified QTD1 Tajweed spans, decoded without depending on unreleased QVP SDK APIs.
 *
 * The official QTD1 file contains exact Hafs word/code-point ranges and the publisher's
 * per-class colours. QVP 0.11.0 already supports QVL letter layers and word-character selectors,
 * so the same official spans can be applied natively without regex or fuzzy text matching.
 */
class QuranWsTajweedScheme private constructor(
    val schemeId: String,
    val riwayah: String,
    val editionId: String,
    val editionSha256: String,
    val classCount: Int,
    val legendCount: Int,
    private val drawsByAyah: Map<Pair<Int, Int>, List<Draw>>
) {
    data class Draw(
        val word: Int,
        val first: Int,
        val last: Int,
        val colorRgba: Int,
        val marksOnly: Boolean
    )

    fun drawsForAyah(surah: Int, ayah: Int): List<Draw> =
        drawsByAyah[surah to ayah].orEmpty()

    /** Applies only spans whose exact (surah, ayah, word) identity exists on this page. */
    fun applyTo(page: QvpPage): List<Int> {
        if (!page.hasLetters()) return emptyList()
        val handles = ArrayList<Int>()
        page.words.forEach { pageWord ->
            // QTD1 uses a one-based word number. Match the same canonical identity
            // used by the word-meaning overlay instead of relying on QVP's display index.
            val identity = parseQvpWordIdentity(pageWord.wordKey) ?: return@forEach
            val draws = drawsForAyah(identity.first, identity.second)
            draws.forEach { draw ->
                if (draw.word == identity.third) {
                    val selectors = if (draw.marksOnly) {
                        // Android QVP 0.11 exposes letter marks and word-level marks with
                        // their exact qpc offsets. Select only marks inside the QTD1 span,
                        // including cut pieces; never recolour the base letter.
                        val markPaths = buildSet {
                            page.letters(pageWord.index)
                                .flatMap { it.marks }
                                .filter { it.path >= 0 && it.at in draw.first..draw.last }
                                .forEach { add(it.path) }
                            for (pathIndex in pageWord.firstPath until (pageWord.firstPath + pageWord.nPaths)) {
                                val role = page.pathLetter(pathIndex)
                                if (role?.letter == -1 && role.at in draw.first..draw.last) add(pathIndex)
                            }
                        }
                        markPaths.map { pathIndex -> Selector.path(pathIndex) }
                    } else {
                        listOf(Selector.wordChars(pageWord.index, draw.first, draw.last))
                    }
                    selectors.forEach { selector ->
                        val handle = page.style(
                            selector,
                            draw.colorRgba,
                            transitionMs = 0,
                            layer = QvpLayer.THEME
                        )
                        if (handle != 0) handles += handle
                    }
                }
            }
        }
        return handles
    }

    companion object {
        const val EXPECTED_EDITION_ID = "hafs-quran-text"
        const val EXPECTED_EDITION_SHA256 =
            "9e8f389fd43a2b5d159d080c2153cc1b67373663a560bc4fc294267b852d4d88"

        private const val HEADER_BYTES = 16
        private const val MAX_HEADER_BYTES = 1024 * 1024
        private const val MAX_RECORDS = 500_000
        private const val EXPECTED_SURAH_COUNT = 114
        private const val EXPECTED_AYAH_COUNT = 6236

        fun parse(bytes: ByteArray): QuranWsTajweedScheme {
            require(bytes.size >= HEADER_BYTES) { "ملف التجويد أقصر من ترويسة QTD1." }
            require(bytes[0] == 'Q'.code.toByte() &&
                bytes[1] == 'T'.code.toByte() &&
                bytes[2] == 'D'.code.toByte() &&
                bytes[3] == '1'.code.toByte()
            ) { "ترويسة QTD1 غير صحيحة." }

            val input = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
            val version = input.get(4).toInt() and 0xff
            val classCount = input.get(5).toInt() and 0xff
            val surahCount = input.getShort(6).toInt() and 0xffff
            val recordCountLong = input.getInt(8).toLong() and 0xffffffffL
            val headerLengthLong = input.getInt(12).toLong() and 0xffffffffL

            require(version == 1) { "إصدار QTD1 غير مدعوم." }
            require(classCount in 1..127) { "عدد فئات ألوان التجويد غير صالح." }
            require(surahCount == EXPECTED_SURAH_COUNT) { "ملف التجويد ليس مفهرسًا على 114 سورة." }
            require(recordCountLong in 1..MAX_RECORDS.toLong()) { "عدد سجلات التجويد غير صالح." }
            require(headerLengthLong in 1..MAX_HEADER_BYTES.toLong()) { "حجم بيانات ترويسة التجويد غير صالح." }

            val headerLength = headerLengthLong.toInt()
            val headerEnd = HEADER_BYTES.toLong() + headerLength
            val alignedHeaderEnd = (headerEnd + 3L) and -4L
            require(alignedHeaderEnd <= bytes.size.toLong()) { "ترويسة التجويد مبتورة." }
            val header = JSONObject(String(bytes, HEADER_BYTES, headerLength, Charsets.UTF_8))
            require(header.optString("format") == "quran-tajweed-draws") {
                "تنسيق بيانات ألوان التجويد غير معروف."
            }
            val schemeId = header.optString("scheme")
            val riwayah = header.optString("riwayah")
            val edition = header.optJSONObject("edition")
            val editionId = edition?.optString("id").orEmpty()
            val editionSha256 = edition?.optString("sha256").orEmpty()
            val classes = header.optJSONArray("classes")
            val legend = header.optJSONArray("legend")
            require(schemeId == "dar-al-maarifa") { "ملف التجويد لا يطابق مخطط دار المعرفة." }
            require(riwayah == "hafs-an-asim") { "مخطط التجويد لا يطابق رواية حفص عن عاصم." }
            require(editionId == EXPECTED_EDITION_ID) {
                "مخطط التجويد لا يطابق طبعة نص حفص المعتمدة."
            }
            require(editionSha256.equals(EXPECTED_EDITION_SHA256, ignoreCase = true)) {
                "بصمة نص التجويد لا تطابق طبعة حفص المعتمدة. المتوقع: $EXPECTED_EDITION_SHA256 — الموجود: $editionSha256"
            }
            require(classes != null && classes.length() == classCount) {
                "عدد فئات التلوين لا يطابق بيانات الترويسة."
            }
            require(legend != null && legend.length() > 0) { "مخطط التجويد لا يحتوي مفتاح ألوان." }

            var offset = alignedHeaderEnd
            val colorBytes = classCount.toLong() * 4L
            require(offset + colorBytes <= bytes.size.toLong()) { "جدول ألوان التجويد مبتور." }
            val colors = IntArray(classCount) { index ->
                input.getInt((offset + index * 4L).toInt())
            }
            offset += colorBytes

            val surahBytes = surahCount.toLong() * 2L
            require(offset + surahBytes <= bytes.size.toLong()) { "جدول آيات السور مبتور." }
            val ayahCounts = IntArray(surahCount) { index ->
                input.getShort((offset + index * 2L).toInt()).toInt() and 0xffff
            }
            offset = (offset + surahBytes + 3L) and -4L
            val totalAyahs = ayahCounts.sum()
            require(totalAyahs == EXPECTED_AYAH_COUNT) {
                "عدد آيات ملف التجويد لا يطابق مصحف حفص الكامل."
            }

            val indexBytes = (totalAyahs.toLong() + 1L) * 4L
            require(offset + indexBytes <= bytes.size.toLong()) { "فهرس سجلات الآيات مبتور." }
            val recordOffsets = IntArray(totalAyahs + 1) { index ->
                input.getInt((offset + index * 4L).toInt())
            }
            offset += indexBytes
            val recordCount = recordCountLong.toInt()
            require(recordOffsets.first() == 0 && recordOffsets.last() == recordCount) {
                "حدود سجلات التجويد لا تطابق عدد السجلات."
            }
            for (index in 0 until recordOffsets.lastIndex) {
                val startOffset = recordOffsets[index]
                val endOffset = recordOffsets[index + 1]
                require(startOffset in 0..recordCount && endOffset in startOffset..recordCount) {
                    "ترتيب فهرس سجلات التجويد غير صالح."
                }
            }
            require(offset + recordCount.toLong() * 4L == bytes.size.toLong()) {
                "حجم ملف التجويد لا يطابق أطوال الأقسام المعلنة."
            }

            val byAyah = LinkedHashMap<Pair<Int, Int>, List<Draw>>()
            var globalAyah = 0
            for (surahIndex in 0 until EXPECTED_SURAH_COUNT) {
                for (ayahIndex in 0 until ayahCounts[surahIndex]) {
                    val start = recordOffsets[globalAyah]
                    val end = recordOffsets[globalAyah + 1]
                    if (end > start) {
                        val draws = ArrayList<Draw>(end - start)
                        for (recordIndex in start until end) {
                            val recordOffset = (offset + recordIndex.toLong() * 4L).toInt()
                            val word = input.get(recordOffset).toInt() and 0xff
                            val first = input.get(recordOffset + 1).toInt() and 0xff
                            val last = input.get(recordOffset + 2).toInt() and 0xff
                            val classByte = input.get(recordOffset + 3).toInt() and 0xff
                            val classIndex = classByte and 0x7f
                            require(word > 0 && first <= last && classIndex < classCount) {
                                "سجل تجويد يحتوي عنوان كلمة أو نطاقًا أو فئة غير صالح."
                            }
                            draws += Draw(
                                word = word,
                                first = first,
                                last = last,
                                colorRgba = colors[classIndex],
                                marksOnly = (classByte and 0x80) != 0
                            )
                        }
                        byAyah[(surahIndex + 1) to (ayahIndex + 1)] = draws
                    }
                    globalAyah++
                }
            }

            return QuranWsTajweedScheme(
                schemeId = schemeId,
                riwayah = riwayah,
                editionId = editionId,
                editionSha256 = editionSha256,
                classCount = classCount,
                legendCount = legend.length(),
                drawsByAyah = byAyah
            )
        }
    }
}
