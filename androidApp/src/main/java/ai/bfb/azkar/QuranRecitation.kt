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

internal data class QuranRecitationOption(
    val id: Int,
    val reciterName: String,
    val recitationName: String,
    val server: String,
    val surahs: Set<Int>
) {
    fun chapterUrl(surahNumber: Int): String {
        require(surahNumber in 1..114 && surahNumber in surahs) {
            "هذه السورة غير متاحة في تسجيل هذا القارئ."
        }
        return server.trimEnd('/') + "/" + "%03d".format(surahNumber) + ".mp3"
    }
}

internal object QuranRecitationCatalog {
    private const val TAG = "QuranRecitationCatalog"
    private const val RECITERS_URL = "https://mp3quran.net/api/v3/reciters?language=ar"

    fun load(): List<QuranRecitationOption> {
        val root = getJson(RECITERS_URL)
        val reciters = root.optJSONArray("reciters") ?: JSONArray()
        val options = buildList {
            for (i in 0 until reciters.length()) {
                val reciter = reciters.optJSONObject(i) ?: continue
                val reciterName = reciter.optString("name").trim()
                val moshaf = reciter.optJSONArray("moshaf") ?: continue
                for (j in 0 until moshaf.length()) {
                    val edition = moshaf.optJSONObject(j) ?: continue
                    val id = edition.optInt("id", -1)
                    val server = edition.optString("server").trim()
                    if (id <= 0 || server.isBlank()) continue
                    val surahList = edition.optString("surah_list")
                    val surahs = surahList.split(',').mapNotNull { it.trim().toIntOrNull() }
                        .filter { it in 1..114 }.toSet()
                    if (surahs.isEmpty()) continue
                    add(
                        QuranRecitationOption(
                            id = id,
                            reciterName = reciterName.ifBlank { "قارئ غير معروف" },
                            recitationName = edition.optString("name").ifBlank { "رواية غير محددة" },
                            server = server,
                            surahs = surahs
                        )
                    )
                }
            }
        }
        return options.sortedWith(compareBy<QuranRecitationOption> { it.reciterName }.thenBy { it.recitationName })
    }

    fun ayahStartMillis(surahNumber: Int, recitationId: Int, ayahNumber: Int): Int {
        require(surahNumber in 1..114 && ayahNumber > 0)
        val url = "https://mp3quran.net/api/v3/ayat_timing?surah=$surahNumber&read=$recitationId"
        val response = getJsonOrArray(url)
        val timings = when (response) {
            is JSONArray -> response
            is JSONObject -> response.optJSONArray("ayat_timing")
                ?: response.optJSONArray("timings")
                ?: response.optJSONArray("data")
                ?: JSONArray()
            else -> JSONArray()
        }
        for (i in 0 until timings.length()) {
            val item = timings.optJSONObject(i) ?: continue
            if (item.optInt("ayah", -1) == ayahNumber) {
                return item.optInt("start_time", 0).coerceAtLeast(0)
            }
        }
        // No guessed seek position: the caller may still offer full-surah playback separately.
        throw IllegalStateException("لا تتوفر توقيتات موثقة لهذه الآية مع هذا التسجيل.")
    }

    private fun getJson(url: String): JSONObject = getJsonOrArray(url) as? JSONObject
        ?: throw IllegalStateException("استجابة فهرس القراء غير صحيحة.")

    private fun getJsonOrArray(rawUrl: String): Any {
        val connection = (URL(rawUrl).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 15_000
            readTimeout = 25_000
            setRequestProperty("Accept", "application/json")
            setRequestProperty("User-Agent", "Azkar-Android-QuranReader")
        }
        try {
            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val body = stream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            check(code in 200..299) { "تعذر الاتصال بمكتبة التلاوات (HTTP $code)." }
            val trimmed = body.trim()
            return if (trimmed.startsWith("[")) JSONArray(trimmed) else JSONObject(trimmed)
        } finally {
            connection.disconnect()
        }
    }
}

internal class QuranAyahAudioPlayer(context: Context) {
    private val appContext = context.applicationContext
    private val audioManager = appContext.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private var mediaPlayer: MediaPlayer? = null
    private var focusHeld = false
    private val focusListener = AudioManager.OnAudioFocusChangeListener { change ->
        if (change == AudioManager.AUDIOFOCUS_LOSS || change == AudioManager.AUDIOFOCUS_LOSS_TRANSIENT) stop()
    }

    fun play(url: String, startAtMillis: Int, onPlaying: (Boolean) -> Unit, onError: (String) -> Unit) {
        stop()
        @Suppress("DEPRECATION")
        val focus = audioManager.requestAudioFocus(focusListener, AudioManager.STREAM_MUSIC, AudioManager.AUDIOFOCUS_GAIN)
        if (focus != AudioManager.AUDIOFOCUS_REQUEST_GRANTED) {
            onError("تعذر الحصول على أولوية تشغيل الصوت.")
            return
        }
        focusHeld = true
        try {
            val player = MediaPlayer()
            mediaPlayer = player
            player.setAudioStreamType(AudioManager.STREAM_MUSIC)
            player.setDataSource(appContext, Uri.parse(url))
            player.setOnPreparedListener { prepared ->
                runCatching {
                    if (startAtMillis > 0) prepared.seekTo(startAtMillis)
                    prepared.start()
                    onPlaying(true)
                }.onFailure {
                    Log.e(TAG, "Unable to start Quran recitation", it)
                    stop()
                    onError("تعذر بدء التلاوة.")
                }
            }
            player.setOnCompletionListener {
                stop()
                onPlaying(false)
            }
            player.setOnErrorListener { _, what, extra ->
                Log.e(TAG, "Quran recitation playback error: $what/$extra")
                stop()
                onPlaying(false)
                onError("تعذر تشغيل ملف التلاوة. تحقق من اتصال الإنترنت.")
                true
            }
            player.prepareAsync()
        } catch (error: Exception) {
            Log.e(TAG, "Unable to prepare Quran recitation", error)
            stop()
            onError(error.message ?: "تعذر تجهيز التلاوة.")
        }
    }

    fun stop() {
        runCatching { mediaPlayer?.setOnPreparedListener(null) }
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

    fun release() = stop()

    companion object {
        private const val TAG = "QuranAyahAudioPlayer"
    }
}
