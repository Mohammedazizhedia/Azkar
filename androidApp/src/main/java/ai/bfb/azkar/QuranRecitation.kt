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
import ai.bfb.azkar.data.quran.QuranRecitationCatalogParser
import ai.bfb.azkar.data.quran.QuranRecitationOption as DataQuranRecitationOption
import ai.bfb.azkar.data.quran.QuranSurahAudioFile as DataQuranSurahAudioFile

internal typealias QuranSurahAudioFile = DataQuranSurahAudioFile
internal typealias QuranRecitationOption = DataQuranRecitationOption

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

    internal fun parseReciters(root: JSONObject): List<QuranRecitationOption> =
        QuranRecitationCatalogParser.parseReciters(root)

    internal fun parseNumberArray(rows: JSONArray): List<Int> =
        QuranRecitationCatalogParser.parseNumberArray(rows)

    internal fun parseSurahRows(rows: JSONArray): List<Int> =
        QuranRecitationCatalogParser.parseSurahRows(rows)

    fun surahAudioUrl(recitationCode: String, surahNumber: Int): String {
        requireValidCode(recitationCode)
        require(surahNumber in 1..114)
        val root = getJson("$API/recitations/${encodeCode(recitationCode)}/surahs/$surahNumber")
        return parseSurahAudioUrl(root)
    }

    internal fun parseSurahAudioUrl(root: JSONObject): String =
        QuranRecitationCatalogParser.parseSurahAudioUrl(root)

    internal fun parseSurahAudioFile(root: JSONObject): QuranSurahAudioFile =
        QuranRecitationCatalogParser.parseSurahAudioFile(root)

    fun ayahStartMillis(surahNumber: Int, recitationCode: String, ayahNumber: Int): Int {
        require(surahNumber in 1..114 && ayahNumber > 0)
        requireValidCode(recitationCode)
        val root = getJson("$API/recitations/${encodeCode(recitationCode)}/surahs/$surahNumber/ayah-timings")
        val data = root.optJSONObject("data") ?: root
        return parseAyahStartMillis(data.optJSONArray("ayahs") ?: JSONArray(), ayahNumber)
    }

    internal fun parseAyahStartMillis(timings: JSONArray, ayahNumber: Int): Int =
        QuranRecitationCatalogParser.parseAyahStartMillis(timings, ayahNumber)

    internal fun requireValidCode(code: String) = QuranRecitationCatalogParser.requireValidCode(code)
    private fun isValidCode(code: String) = QuranRecitationCatalogParser.isValidCode(code)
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
