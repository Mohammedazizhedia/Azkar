package ai.bfb.azkar

import android.content.Context
import android.media.AudioManager
import android.media.MediaPlayer
import android.net.Uri
import android.util.Log
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.Locale

internal data class QuranSurahAudioFile(
    val url: String,
    val bytes: Long,
    val sha256: String
)

internal data class QuranRecitationOption(
    val code: String,
    val reciterName: String,
    val recitationName: String,
    val availableSurahs: List<Int>
) {
    val surahCount: Int get() = availableSurahs.size
}

internal object QuranRecitationCatalog {
    private const val API = "https://api.mp3quran.net/v4"
    private const val PREFS = "quran_recitation_catalog_v4"
    private const val CACHE = "reciters_with_recitations"
    private const val MAX_RESPONSE = 4 * 1024 * 1024

    fun load(context: Context? = null): List<QuranRecitationOption> {
        val prefs = context?.applicationContext?.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val cached = prefs?.getString(CACHE, null)?.takeIf { it.length <= 2_000_000 }?.let { runCatching { parseReciters(JSONObject(it)) }.getOrNull() }.orEmpty()
        return runCatching {
            val response = getJson("$API/reciters?include=recitations&has=ayah_timings&all=true&locale=ar")
            val options = parseReciters(response)
            require(options.isNotEmpty()) { "لم تُرجع مكتبة v4 تسجيلات متاحة." }
            prefs?.edit()?.putString(CACHE, response.toString())?.apply()
            options
        }.getOrElse { cached.ifEmpty { throw it } }
    }

    fun availableSurahs(context: Context, code: String): List<Int> {
        requireValidCode(code)
        val data = getJson("$API/recitations/${encodeCode(code)}/surahs?all=true").optJSONArray("data") ?: JSONArray()
        return parseSurahRows(data)
    }

    internal fun parseReciters(root: JSONObject): List<QuranRecitationOption> {
        val reciters = root.optJSONArray("data") ?: JSONArray()
        return buildList {
            for (i in 0 until reciters.length()) {
                val reciter = reciters.optJSONObject(i) ?: continue
                val name = reciter.optString("name").ifBlank { reciter.optString("name_latin") }.ifBlank { "قارئ غير معروف" }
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
                    add(QuranRecitationOption(code, name, listOf(riwayah, style).filter { it.isNotBlank() }.joinToString(" • "), surahs))
                }
            }
        }.distinctBy { it.code }.sortedWith(compareBy<QuranRecitationOption> { it.reciterName }.thenBy { it.recitationName })
    }

    internal fun parseNumberArray(rows: JSONArray): List<Int> = buildList {
        for (i in 0 until rows.length()) rows.optInt(i, -1).takeIf { it in 1..114 }?.let(::add)
    }.distinct().sorted()

    internal fun parseSurahRows(rows: JSONArray): List<Int> = buildList {
        for (i in 0 until rows.length()) {
            val row = rows.optJSONObject(i) ?: continue
            row.optInt("surah", row.optInt("number", -1)).takeIf { it in 1..114 }?.let(::add)
        }
    }.distinct().sorted()

    fun surahAudioUrl(recitationCode: String, surahNumber: Int): String {
        requireValidCode(recitationCode)
        require(surahNumber in 1..114)
        val root = getJson("$API/recitations/${encodeCode(recitationCode)}/surahs/$surahNumber")
        return parseSurahAudioUrl(root)
    }

    internal fun parseSurahAudioUrl(root: JSONObject): String {
        val original = originalSurahAudioObject(root)
        val raw = original.optString("url")
        val audio = URL(raw)
        require(audio.protocol == "https" && (audio.host.equals("mp3quran.net", true) || audio.host.endsWith(".mp3quran.net", true))) {
            "رابط ملف التلاوة غير موثوق."
        }
        return raw
    }

    internal fun parseSurahAudioFile(root: JSONObject): QuranSurahAudioFile {
        val url = parseSurahAudioUrl(root)
        val original = originalSurahAudioObject(root)
        val bytes = original.optLong("bytes", -1L)
        val sha256 = original.optString("sha256")
        require(bytes in 1..100L * 1024L * 1024L) { "حجم ملف التلاوة المنشور غير صالح." }
        require(Regex("^[a-fA-F0-9]{64}$").matches(sha256)) { "بصمة ملف التلاوة المنشورة غير صالحة." }
        return QuranSurahAudioFile(url, bytes, sha256.lowercase(Locale.ROOT))
    }

    private fun originalSurahAudioObject(root: JSONObject): JSONObject {
        val data = root.optJSONObject("data") ?: error("استجابة ملف السورة غير صحيحة.")
        val files = data.optJSONObject("files") ?: error("لم يُرجع المصدر ملفات صوتية لهذه السورة.")
        return files.optJSONObject("original") ?: error("ملف التلاوة الأصلي غير متاح.")
    }

    fun ayahStartMillis(surahNumber: Int, recitationCode: String, ayahNumber: Int): Int {
        require(surahNumber in 1..114 && ayahNumber > 0)
        requireValidCode(recitationCode)
        val root = getJson("$API/recitations/${encodeCode(recitationCode)}/surahs/$surahNumber/ayah-timings")
        val data = root.optJSONObject("data") ?: root
        return parseAyahStartMillis(data.optJSONArray("ayahs") ?: JSONArray(), ayahNumber)
    }

    internal fun parseAyahStartMillis(timings: JSONArray, ayahNumber: Int): Int {
        require(ayahNumber > 0)
        for (i in 0 until timings.length()) {
            val row = timings.optJSONArray(i) ?: continue
            if (row.length() < 3 || row.optInt(0, -1) != ayahNumber) continue
            val start = row.optLong(1, -1L)
            require(start in 0..Int.MAX_VALUE.toLong()) { "توقيت بداية الآية غير صالح؛ لن يتم تخمين موضع التشغيل." }
            return start.toInt()
        }
        throw IllegalStateException("لا تتوفر توقيتات موثقة لهذه الآية مع هذا التسجيل.")
    }

    internal fun requireValidCode(code: String) {
        require(isValidCode(code)) { "كود التلاوة غير صالح." }
    }
    private fun isValidCode(code: String) = Regex("^[a-z0-9-]+/r[1-9][0-9]*$").matches(code)
    private fun encodeCode(code: String) = code.split('/').joinToString("/") { URLEncoder.encode(it, "UTF-8") }

    private fun getJson(rawUrl: String): JSONObject {
        val connection = (URL(rawUrl).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"; connectTimeout = 15_000; readTimeout = 25_000
            setRequestProperty("Accept", "application/json"); setRequestProperty("Accept-Language", "ar")
            setRequestProperty("User-Agent", "Azkar-Android-QuranReader")
        }
        try {
            connection.connect()
            require(connection.url.protocol == "https" && connection.url.host.equals("api.mp3quran.net", ignoreCase = true)) { "تم تحويل طلب فهرس التلاوات إلى مضيف غير موثوق." }
            val status = connection.responseCode
            if (status == 429 || status == 503) throw java.io.IOException("مكتبة التلاوات تطلب الانتظار قبل إعادة المحاولة (HTTP $status).")
            check(status in 200..299) { "تعذر الاتصال بمكتبة التلاوات (HTTP $status)." }
            require(connection.contentLengthLong <= MAX_RESPONSE)
            val bytes = connection.inputStream.use { input ->
                val out = java.io.ByteArrayOutputStream()
                val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                while (true) { val n = input.read(buffer); if (n < 0) break; require(out.size() + n <= MAX_RESPONSE); out.write(buffer, 0, n) }
                out.toByteArray()
            }
            return JSONObject(String(bytes, Charsets.UTF_8))
        } finally { connection.disconnect() }
    }
}

internal class QuranAyahAudioPlayer(context: Context) {
    private val appContext = context.applicationContext
    private val audioManager = appContext.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private var mediaPlayer: MediaPlayer? = null
    private var focusHeld = false
    private var onPlayingChanged: ((Boolean) -> Unit)? = null
    private val focusListener = AudioManager.OnAudioFocusChangeListener { change ->
        if (change == AudioManager.AUDIOFOCUS_LOSS || change == AudioManager.AUDIOFOCUS_LOSS_TRANSIENT) {
            stop()
            onPlayingChanged?.invoke(false)
        }
    }
    fun play(url: String, startAtMillis: Int, onPlaying: (Boolean) -> Unit, onError: (String) -> Unit) {
        stop()
        @Suppress("DEPRECATION")
        val focus = audioManager.requestAudioFocus(focusListener, AudioManager.STREAM_MUSIC, AudioManager.AUDIOFOCUS_GAIN)
        if (focus != AudioManager.AUDIOFOCUS_REQUEST_GRANTED) { onError("تعذر الحصول على أولوية تشغيل الصوت."); return }
        focusHeld = true
        onPlayingChanged = onPlaying
        try {
            val player = MediaPlayer(); mediaPlayer = player; player.setAudioStreamType(AudioManager.STREAM_MUSIC)
            player.setDataSource(appContext, Uri.parse(url))
            player.setOnPreparedListener { prepared ->
                runCatching { if (startAtMillis > 0) prepared.seekTo(startAtMillis); prepared.start(); onPlaying(true) }
                    .onFailure { Log.e(TAG, "Unable to start Quran recitation", it); stop(); onError("تعذر بدء التلاوة.") }
            }
            player.setOnCompletionListener { stop(); onPlaying(false) }
            player.setOnErrorListener { _, what, extra ->
                Log.e(TAG, "Quran recitation playback error: $what/$extra"); stop(); onPlaying(false)
                onError("تعذر تشغيل ملف التلاوة. تحقق من الملف أو اتصال الإنترنت."); true
            }
            player.prepareAsync()
        } catch (error: Exception) { Log.e(TAG, "Unable to prepare Quran recitation", error); stop(); onError(error.message ?: "تعذر تجهيز التلاوة.") }
    }
    fun pause(): Boolean = runCatching {
        val player = mediaPlayer ?: return false
        if (!player.isPlaying) return false
        player.pause()
        true
    }.getOrDefault(false)

    fun resume(): Boolean = runCatching {
        val player = mediaPlayer ?: return false
        if (player.isPlaying) return true
        player.start()
        true
    }.getOrDefault(false)

    fun seekTo(positionMs: Int) {
        runCatching {
            val player = mediaPlayer ?: return
            player.seekTo(positionMs.coerceIn(0, player.duration.coerceAtLeast(0)))
        }
    }

    fun currentPositionMs(): Int = runCatching { mediaPlayer?.currentPosition ?: 0 }.getOrDefault(0)
    fun durationMs(): Int = runCatching { mediaPlayer?.duration ?: 0 }.getOrDefault(0)

    fun setVolume(volume: Float) {
        val safeVolume = volume.coerceIn(0f, 1f)
        runCatching { mediaPlayer?.setVolume(safeVolume, safeVolume) }
    }

    fun stop() {
        runCatching {
            mediaPlayer?.setOnPreparedListener(null)
            mediaPlayer?.setOnCompletionListener(null)
            mediaPlayer?.setOnErrorListener(null)
        }
        runCatching { mediaPlayer?.stop() }
        runCatching { mediaPlayer?.reset() }
        runCatching { mediaPlayer?.release() }
        mediaPlayer = null
        if (focusHeld) {
            @Suppress("DEPRECATION")
            runCatching { audioManager.abandonAudioFocus(focusListener) }
            focusHeld = false
        }
    }
    fun release() {
        stop()
        onPlayingChanged = null
    }
    companion object { private const val TAG = "QuranAyahAudioPlayer" }
}
