package ai.bfb.azkar.domain.quran

import org.json.JSONObject

/**
 * Decodes a standalone tafsir ZIP payload's JSON members after archive extraction.
 * The manifest SHA-256 is checked against the exact entries.json bytes before parsing.
 *
 * Expected manifest keys: packageId, edition, authorOrPublisher, sourceName, sourceUrl,
 * licenseName, licenseUrl, version, sha256, languageTag.
 * Expected entries.json: {"entries":[{"surahNumber":1,"ayahNumber":1,"commentary":"..."}]}
 */
object TafsirOfflinePackageDecoder {
    fun decode(manifestBytes: ByteArray, entriesBytes: ByteArray): TafsirOfflinePackage {
        require(manifestBytes.isNotEmpty() && entriesBytes.isNotEmpty())
        val json = JSONObject(manifestBytes.toString(Charsets.UTF_8))
        val manifest = TafsirPackageManifest(
            packageId = json.getString("packageId"),
            edition = TafsirEdition.valueOf(json.getString("edition")),
            authorOrPublisher = json.getString("authorOrPublisher"),
            sourceName = json.getString("sourceName"),
            sourceUrl = json.getString("sourceUrl"),
            licenseName = json.getString("licenseName"),
            licenseUrl = json.getString("licenseUrl"),
            version = json.getString("version"),
            sha256 = json.getString("sha256"),
            languageTag = json.optString("languageTag", "ar"),
            isOptionalDownload = json.optBoolean("isOptionalDownload", true)
        )
        require(QuranPackageIntegrity.sha256(entriesBytes).equals(manifest.sha256, ignoreCase = true)) {
            "Tafsir content checksum does not match its manifest."
        }
        val entriesJson = JSONObject(entriesBytes.toString(Charsets.UTF_8))
        val array = entriesJson.getJSONArray("entries")
        require(array.length() in 1..MAX_TAFSIR_ENTRIES) { "Tafsir entry count is outside supported bounds." }
        val entries = (0 until array.length()).map { index ->
            val item = array.getJSONObject(index)
            TafsirAyahEntry(
                surahNumber = item.getInt("surahNumber"),
                ayahNumber = item.getInt("ayahNumber"),
                commentary = item.getString("commentary")
            )
        }
        return TafsirOfflinePackage(manifest, entries)
    }

    private const val MAX_TAFSIR_ENTRIES = 100_000
}
