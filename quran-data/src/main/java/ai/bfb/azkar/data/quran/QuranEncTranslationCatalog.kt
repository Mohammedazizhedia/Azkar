package ai.bfb.azkar.data.quran

import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

data class QuranEncTranslationEdition(
    val key: String,
    val languageCode: String,
    val direction: String,
    val title: String,
    val description: String,
    val version: String,
    val lastUpdatedEpochSeconds: Long,
    val databaseUrl: String?
)

object QuranEncTranslationCatalogParser {
    private val keyPattern = Regex("^[a-z0-9_]{2,80}$")
    private val languagePattern = Regex("^[a-z]{2,3}$")

    fun parse(payload: String): List<QuranEncTranslationEdition> {
        val translations = JSONObject(payload).optJSONArray("translations")
            ?: throw IllegalArgumentException("QuranEnc translation catalogue has no translations array.")
        val seen = HashSet<String>()
        return buildList {
            for (index in 0 until translations.length()) {
                val item = translations.optJSONObject(index)
                    ?: throw IllegalArgumentException("QuranEnc catalogue contains an invalid edition entry.")
                val key = item.optString("key").trim()
                val language = item.optString("language_iso_code").trim().lowercase()
                val title = item.optString("title").trim()
                val version = item.optString("version").trim()
                val direction = item.optString("direction", "ltr").trim().lowercase()
                require(keyPattern.matches(key)) { "QuranEnc returned an invalid translation key." }
                require(languagePattern.matches(language)) { "QuranEnc returned an invalid language code." }
                require(title.isNotBlank() && version.isNotBlank()) {
                    "QuranEnc edition is missing its title or version."
                }
                require(direction == "ltr" || direction == "rtl") {
                    "QuranEnc edition has an unsupported text direction."
                }
                require(seen.add(key)) { "QuranEnc returned a duplicate translation key." }
                val databaseUrl = item.optString("database_url").trim().takeIf {
                    it.isNotEmpty() && it.lowercase() != "null"
                }
                databaseUrl?.let(::requireTrustedDownloadUrl)
                add(
                    QuranEncTranslationEdition(
                        key = key,
                        languageCode = language,
                        direction = direction,
                        title = title,
                        description = item.optString("description").trim(),
                        version = version,
                        lastUpdatedEpochSeconds = item.optLong("last_update", 0L).coerceAtLeast(0L),
                        databaseUrl = databaseUrl
                    )
                )
            }
        }.sortedWith(compareBy<QuranEncTranslationEdition> { it.languageCode }.thenBy { it.title })
    }

    private fun requireTrustedDownloadUrl(value: String) {
        val parsed = runCatching { URL(value) }.getOrElse {
            throw IllegalArgumentException("QuranEnc returned an invalid database URL.")
        }
        require(parsed.protocol.equals("https", ignoreCase = true) &&
            parsed.host.lowercase() in setOf("quranenc.com", "www.quranenc.com") &&
            parsed.userInfo == null && parsed.port in listOf(-1, 443) &&
            parsed.path.startsWith("/downloads/sqlite/")
        ) { "QuranEnc database URL is outside the approved source." }
    }
}

object QuranEncHafsAyahCounts {
    private val counts = intArrayOf(
        7, 286, 200, 176, 120, 165, 206, 75, 129, 109, 123, 111, 43, 52, 99, 128, 111, 110,
        98, 135, 112, 78, 118, 64, 77, 227, 93, 88, 69, 60, 34, 30, 73, 54, 45, 83, 182, 88,
        75, 85, 54, 53, 89, 59, 37, 35, 38, 29, 18, 45, 60, 49, 62, 55, 78, 96, 29, 22, 24,
        13, 14, 11, 11, 18, 12, 12, 30, 52, 52, 44, 28, 28, 20, 56, 40, 31, 50, 40, 46, 42,
        29, 19, 36, 25, 22, 17, 19, 26, 30, 20, 15, 21, 11, 8, 8, 19, 5, 8, 8, 11, 11, 8, 3,
        9, 5, 4, 7, 3, 6, 3, 5, 4, 5, 6
    )

    fun ayahCount(surah: Int): Int {
        require(surah in 1..114)
        return counts[surah - 1]
    }

    fun totalAyahs(): Int = counts.sum()
}

object QuranEncTranslationResponseValidator {
    fun validateSurahResponse(payload: String, expectedSurah: Int, expectedAyahCount: Int): Int {
        require(expectedSurah in 1..114 && expectedAyahCount > 0)
        val rows = JSONObject(payload).optJSONArray("result")
            ?: throw IllegalArgumentException("QuranEnc surah response has no result array.")
        require(rows.length() == expectedAyahCount) {
            "QuranEnc surah $expectedSurah has ${rows.length()} verses; expected $expectedAyahCount."
        }
        for (index in 0 until rows.length()) {
            val row = rows.optJSONObject(index)
                ?: throw IllegalArgumentException("QuranEnc surah response contains an invalid verse.")
            val surah = row.optString("sura").toIntOrNull()
            val ayah = row.optString("aya").toIntOrNull()
            require(surah == expectedSurah && ayah == index + 1) {
                "QuranEnc verse order or reference is invalid in surah $expectedSurah."
            }
            require(row.optString("id").toIntOrNull() != null) {
                "QuranEnc verse is missing its source record identifier."
            }
            require(row.optString("arabic_text").isNotBlank() && row.optString("translation").isNotBlank()) {
                "QuranEnc verse is missing its original text or translation."
            }
        }
        return rows.length()
    }
}

/** Network access is restricted to QuranEnc HTTPS endpoints; downloaded verse JSON is retained verbatim. */
object QuranEncTranslationCatalogClient {
    const val SOURCE_URL = "https://quranenc.com"
    const val TERMS_URL = "https://quranenc.com/en/home/api/terms"
    private const val CATALOG_URL =
        "https://quranenc.com/api/v1/translations/list/?localization=ar"
    private const val MAX_CATALOG_BYTES = 8L * 1024L * 1024L
    private const val MAX_SURAH_BYTES = 8L * 1024L * 1024L
    private val trustedHosts = setOf("quranenc.com", "www.quranenc.com")

    fun loadCatalog(): List<QuranEncTranslationEdition> =
        QuranEncTranslationCatalogParser.parse(get(CATALOG_URL, MAX_CATALOG_BYTES))

    fun fetchSurah(translationKey: String, surahNumber: Int): String {
        require(translationKey.matches(Regex("^[a-z0-9_]{2,80}$")))
        require(surahNumber in 1..114)
        return get(
            "https://quranenc.com/api/v1/translation/sura/$translationKey/$surahNumber",
            MAX_SURAH_BYTES
        )
    }

    private fun get(address: String, maxBytes: Long): String {
        val requested = URL(address)
        require(requested.protocol.equals("https", true) && requested.host.lowercase() in trustedHosts) {
            "QuranEnc request is outside the approved HTTPS source."
        }
        val connection = requested.openConnection() as HttpURLConnection
        try {
            connection.requestMethod = "GET"
            connection.connectTimeout = 20_000
            connection.readTimeout = 45_000
            connection.instanceFollowRedirects = false
            connection.setRequestProperty("Accept", "application/json")
            connection.setRequestProperty("User-Agent", "QuranStandalone-Android")
            connection.connect()
            val finalUrl = connection.url
            require(finalUrl.protocol.equals("https", true) && finalUrl.host.lowercase() in trustedHosts &&
                finalUrl.userInfo == null && finalUrl.port in listOf(-1, 443)
            ) { "QuranEnc redirected to an untrusted host." }
            val status = connection.responseCode
            if (status == 429 || status in 500..599) {
                throw IOException("QuranEnc temporarily returned HTTP $status.")
            }
            require(status == HttpURLConnection.HTTP_OK) { "QuranEnc request failed with HTTP $status." }
            val declared = connection.contentLengthLong
            require(declared < 0L || declared <= maxBytes) { "QuranEnc response exceeds the allowed size." }
            val output = ByteArrayOutputStream()
            connection.inputStream.use { input ->
                val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                var received = 0L
                while (true) {
                    val count = input.read(buffer)
                    if (count < 0) break
                    received += count
                    require(received <= maxBytes) { "QuranEnc response exceeds the allowed size." }
                    output.write(buffer, 0, count)
                }
            }
            return output.toString(Charsets.UTF_8.name())
        } finally {
            connection.disconnect()
        }
    }
}
