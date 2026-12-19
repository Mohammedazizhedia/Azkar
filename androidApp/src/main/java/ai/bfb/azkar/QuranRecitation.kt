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
import java.util.Locale

internal data class QuranRecitationOption(
    val id: Int,
    val reciterName: String,
    val recitationName: String,
    val server: String,
    val surahCount: Int
) {
    fun chapterUrl(surahNumber: Int): String {
        require(surahNumber in 1..114) { "رقم السورة خارج نطاق المصحف." }
        return server.trimEnd('/') + "/" + String.format(Locale.US, "%03d", surahNumber) + ".mp3"
    }
}

internal object QuranRecitationCatalog {
    private const val TAG = "QuranRecitationCatalog"
    private const val TIMED_READS_URL = "https://mp3quran.net/api/v3/ayat_timing/reads"
    private const val TIMED_SURAHS_URL = "https://mp3quran.net/api/v3/ayat_timing/soar?read="
    private const val CATALOG_PREFS = "quran_recitation_catalog"
    private const val AVAILABLE_SURAHS_CACHE_PREFIX = "available_surahs_"
    private const val CATALOG_JSON = "timed_reads_json"
    private const val CATALOG_FETCHED_AT = "fetched_at"
    private const val MAX_CACHED_CATALOG_CHARS = 1_500_000
    private const val MAX_API_RESPONSE_BYTES = 2 * 1024 * 1024

    fun load(context: Context? = null): List<QuranRecitationOption> {
        val preferences = context?.applicationContext?.getSharedPreferences(CATALOG_PREFS, Context.MODE_PRIVATE)
        val cachedJson = preferences?.getString(CATALOG_JSON, null)
        val freshResult = runCatching {
            getJsonOrArray(TIMED_READS_URL) as? JSONArray
                ?: throw IllegalStateException("استجابة قائمة القراء ذوي التوقيت غير صحيحة.")
        }
        if (freshResult.isSuccess) {
            val fresh = freshResult.getOrThrow()
            val parsed = parseTimedReads(fresh)
            if (parsed.isNotEmpty()) {
                val serialized = fresh.toString()
                if (serialized.length <= MAX_CACHED_CATALOG_CHARS) {
                    preferences?.edit()?.putString(CATALOG_JSON, serialized)?.apply()
                    preferences?.edit()?.putLong(CATALOG_FETCHED_AT, System.currentTimeMillis())?.apply()
                }
                return parsed
            }
        }
        val failure = freshResult.exceptionOrNull()
            ?: IllegalStateException("لم تُرجع مكتبة القراء تسجيلات موثوقة.")
        val cached = cachedJson?.takeIf { it.length <= MAX_CACHED_CATALOG_CHARS }
            ?.let { runCatching { parseTimedReads(JSONArray(it)) }.getOrNull() }
            ?.takeIf { it.isNotEmpty() }
        return cached ?: throw failure
    }

    /**
     * MP3Quran v3 exposes the exact timed-surah IDs separately from soar_count.
     * Cache that list so the library remains browsable offline and never assumes
     * that a partial catalogue contains the first N surahs.
     */
    fun availableSurahs(context: Context, readId: Int): List<Int> {
        require(readId > 0)
        val preferences = context.applicationContext.getSharedPreferences(CATALOG_PREFS, Context.MODE_PRIVATE)
        val cacheKey = AVAILABLE_SURAHS_CACHE_PREFIX + readId
        val cached = preferences.getString(cacheKey, null)
            ?.let { runCatching { parseAvailableSurahs(JSONArray(it)) }.getOrNull() }
            ?.takeIf { it.isNotEmpty() }
        val freshResult = runCatching {
            getJsonOrArray(TIMED_SURAHS_URL + readId) as? JSONArray
                ?: throw IllegalStateException("استجابة قائمة السور المتاحة للقارئ غير صحيحة.")
        }
        if (freshResult.isSuccess) {
            val fresh = freshResult.getOrThrow()
            val parsed = parseAvailableSurahs(fresh)
            if (parsed.isNotEmpty()) {
                preferences.edit().putString(cacheKey, JSONArray(parsed).toString()).apply()
                return parsed
            }
        }
        val failure = freshResult.exceptionOrNull()
            ?: IllegalStateException("لم تُرجع مكتبة القارئ سورًا ذات توقيت موثق.")
        return cached ?: throw failure
    }

    internal fun parseAvailableSurahs(rows: JSONArray): List<Int> =
        buildList {
            for (index in 0 until rows.length()) {
                val row = rows.optJSONObject(index) ?: continue
                val number = row.optInt("id", -1)
                if (number in 1..114) add(number)
            }
        }.distinct().sorted()

    internal fun parseTimedReads(reads: JSONArray): List<QuranRecitationOption> =
        buildList {
            for (i in 0 until reads.length()) {
                val read = reads.optJSONObject(i) ?: continue
                val id = read.optInt("id", -1)
                val server = read.optString("folder_url").trim()
                val trusted = runCatching {
                    val parsed = URL(server)
                    parsed.protocol == "https" && (
                        parsed.host.equals("mp3quran.net", ignoreCase = true) ||
                            parsed.host.endsWith(".mp3quran.net", ignoreCase = true)
                        )
                }.getOrDefault(false)
                if (id <= 0 || !trusted) continue
                add(
                    QuranRecitationOption(
                        id = id,
                        reciterName = read.optString("name").trim().ifBlank { "قارئ غير معروف" },
                        recitationName = read.optString("rewaya").trim().ifBlank { "رواية غير محددة" },
                        server = server,
                        surahCount = read.optInt("soar_count", 114).takeIf { it in 1..114 } ?: 114
                    )
                )
            }
        }.distinctBy { it.id }
            .sortedWith(compareBy<QuranRecitationOption> { it.reciterName }.thenBy { it.recitationName })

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
        return parseAyahStartMillis(timings, ayahNumber)
    }

    internal fun parseAyahStartMillis(timings: JSONArray, ayahNumber: Int): Int {
        require(ayahNumber > 0)
        for (i in 0 until timings.length()) {
            val item = timings.optJSONObject(i) ?: continue
            if (item.optInt("ayah", -1) == ayahNumber) {
                val startTime = item.optLong("start_time", -1L)
                require(startTime in 0..Int.MAX_VALUE.toLong()) {
                    "توقيت بداية الآية المحددة غير صالح؛ لن يتم تخمين موضع التشغيل."
                }
                return startTime.toInt()
            }
        }
        // Never guess a verse offset when the selected recording has no matching timing.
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
            connection.connect()
            require(connection.url.protocol == "https" && connection.url.host.equals("mp3quran.net", ignoreCase = true)) {
                "تم تحويل طلب بيانات التلاوة إلى مضيف غير موثوق."
            }
            val code = connection.responseCode
            check(code in 200..299) { "تعذر الاتصال بمكتبة التلاوات (HTTP $code)." }
            require(connection.contentLengthLong <= MAX_API_RESPONSE_BYTES) {
                "استجابة مكتبة التلاوات أكبر من الحد المسموح."
            }
            val body = connection.inputStream.use { input ->
                val output = java.io.ByteArrayOutputStream()
                val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                while (true) {
                    val count = input.read(buffer)
                    if (count < 0) break
                    require(output.size() + count <= MAX_API_RESPONSE_BYTES) {
                        "استجابة مكتبة التلاوات أكبر من الحد المسموح."
                    }
                    output.write(buffer, 0, count)
                }
                output.toString(Charsets.UTF_8.name())
            }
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
                onError("تعذر تشغيل ملف التلاوة. تحقق من الملف أو اتصال الإنترنت.")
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
