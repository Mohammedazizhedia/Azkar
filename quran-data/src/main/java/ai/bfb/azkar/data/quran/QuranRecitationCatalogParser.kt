package ai.bfb.azkar.data.quran

import java.net.URL
import java.util.Locale
import org.json.JSONArray
import org.json.JSONObject

/** Host-neutral MP3Quran v4 catalogue models and strict response parsers. */
data class QuranSurahAudioFile(
    val url: String,
    val bytes: Long,
    val sha256: String
)

data class QuranRecitationOption(
    val code: String,
    val reciterName: String,
    val recitationName: String,
    val availableSurahs: List<Int>
) {
    val surahCount: Int get() = availableSurahs.size
}

object QuranRecitationCatalogParser {
    fun parseReciters(root: JSONObject): List<QuranRecitationOption> {
        val reciters = root.optJSONArray("data") ?: JSONArray()
        return buildList {
            for (i in 0 until reciters.length()) {
                val reciter = reciters.optJSONObject(i) ?: continue
                val name = reciter.optString("name")
                    .ifBlank { reciter.optString("name_latin") }
                    .ifBlank { "قارئ غير معروف" }
                val recitations = reciter.optJSONArray("recitations") ?: continue
                for (j in 0 until recitations.length()) {
                    val item = recitations.optJSONObject(j) ?: continue
                    val code = item.optString("code")
                    if (!isValidCode(code) || !item.optBoolean("has_ayah_timings", false)) continue
                    val coverage = item.optJSONObject("coverage") ?: continue
                    val surahs = coverage.optJSONArray("surahs")?.let(::parseNumberArray).orEmpty()
                    if (surahs.isEmpty()) continue
                    val riwayah = item.optJSONArray("riwayahs")?.optJSONObject(0)?.optString("code").orEmpty()
                    val style = item.optString("style").ifBlank { "تلاوة" }
                    add(QuranRecitationOption(
                        code, name,
                        listOf(riwayah, style).filter { it.isNotBlank() }.joinToString(" • "),
                        surahs
                    ))
                }
            }
        }.distinctBy { it.code }
            .sortedWith(compareBy<QuranRecitationOption> { it.reciterName }.thenBy { it.recitationName })
    }

    fun parseNumberArray(rows: JSONArray): List<Int> = buildList {
        for (i in 0 until rows.length()) {
            rows.optInt(i, -1).takeIf { it in 1..114 }?.let(::add)
        }
    }.distinct().sorted()

    fun parseSurahRows(rows: JSONArray): List<Int> = buildList {
        for (i in 0 until rows.length()) {
            val row = rows.optJSONObject(i) ?: continue
            row.optInt("surah", row.optInt("number", -1))
                .takeIf { it in 1..114 }?.let(::add)
        }
    }.distinct().sorted()

    fun parseSurahAudioUrl(root: JSONObject): String {
        val raw = originalSurahAudioObject(root).optString("url")
        val audio = URL(raw)
        require(audio.protocol == "https" &&
            (audio.host.equals("mp3quran.net", true) || audio.host.endsWith(".mp3quran.net", true))) {
            "رابط ملف التلاوة غير موثوق."
        }
        return raw
    }

    fun parseSurahAudioFile(root: JSONObject): QuranSurahAudioFile {
        val url = parseSurahAudioUrl(root)
        val original = originalSurahAudioObject(root)
        val bytes = original.optLong("bytes", -1L)
        val sha256 = original.optString("sha256")
        require(bytes in 1..100L * 1024L * 1024L) { "حجم ملف التلاوة المنشور غير صالح." }
        require(Regex("^[a-fA-F0-9]{64}$").matches(sha256)) { "بصمة ملف التلاوة المنشورة غير صالحة." }
        return QuranSurahAudioFile(url, bytes, sha256.lowercase(Locale.ROOT))
    }

    fun parseAyahStartMillis(timings: JSONArray, ayahNumber: Int): Int {
        require(ayahNumber > 0)
        for (i in 0 until timings.length()) {
            val row = timings.optJSONArray(i) ?: continue
            if (row.length() < 3 || row.optInt(0, -1) != ayahNumber) continue
            val start = row.optLong(1, -1L)
            require(start in 0..Int.MAX_VALUE.toLong()) {
                "توقيت بداية الآية غير صالح؛ لن يتم تخمين موضع التشغيل."
            }
            return start.toInt()
        }
        throw IllegalStateException("لا تتوفر توقيتات موثقة لهذه الآية مع هذا التسجيل.")
    }

    fun requireValidCode(code: String) {
        require(isValidCode(code)) { "كود التلاوة غير صالح." }
    }

    fun isValidCode(code: String): Boolean =
        Regex("^[a-z0-9-]+/r[1-9][0-9]*$").matches(code)

    private fun originalSurahAudioObject(root: JSONObject): JSONObject {
        val data = root.optJSONObject("data") ?: error("استجابة ملف السورة غير صحيحة.")
        val files = data.optJSONObject("files") ?: error("لم يُرجع المصدر ملفات صوتية لهذه السورة.")
        return files.optJSONObject("original") ?: error("ملف التلاوة الأصلي غير متاح.")
    }
}
