package ai.bfb.azkar.domain.personal

import ai.bfb.azkar.domain.quran.QuranRiwaya
import ai.bfb.azkar.domain.quran.QuranScript
import org.json.JSONArray
import org.json.JSONObject

/** Strict schema-v1 codec. Invalid or newer data must never be treated as an empty library. */
object PersonalDhikrLibraryJsonCodec {
    const val CURRENT_SCHEMA_VERSION = 1

    fun decode(raw: String): PersonalDhikrLibrary {
        val root = JSONObject(raw)
        require(root.getInt("schemaVersion") == CURRENT_SCHEMA_VERSION) {
            "Unsupported personal Dhikr library schema."
        }
        val array = root.getJSONArray("records")
        val records = buildList {
            for (index in 0 until array.length()) {
                val item = array.getJSONObject(index)
                val sourceKind = PersonalDhikrSourceKind.valueOf(item.getString("sourceKind"))
                val quran = if (item.isNullOrMissing("quranSource")) null else decodeQuran(item.getJSONObject("quranSource"))
                add(
                    PersonalDhikrRecord(
                        id = item.getString("id"),
                        title = item.nullableString("title"),
                        text = item.getString("text"),
                        defaultRepetitionCount = item.getInt("defaultRepetitionCount"),
                        benefitOrNotes = item.nullableString("benefitOrNotes"),
                        sourceKind = sourceKind,
                        sourceLabel = item.nullableString("sourceLabel"),
                        sourceLocator = item.nullableString("sourceLocator"),
                        authenticationNote = item.nullableString("authenticationNote"),
                        quranSource = quran,
                        createdAtEpochMillis = item.getLong("createdAtEpochMillis"),
                        updatedAtEpochMillis = item.getLong("updatedAtEpochMillis"),
                        revision = item.getInt("revision")
                    )
                )
            }
        }
        return PersonalDhikrLibrary(records)
    }

    fun encode(library: PersonalDhikrLibrary): String {
        val records = JSONArray()
        library.records.forEach { record ->
            val item = JSONObject()
                .put("id", record.id)
                .putNullable("title", record.title)
                .put("text", record.text)
                .put("defaultRepetitionCount", record.defaultRepetitionCount)
                .putNullable("benefitOrNotes", record.benefitOrNotes)
                .put("sourceKind", record.sourceKind.name)
                .putNullable("sourceLabel", record.sourceLabel)
                .putNullable("sourceLocator", record.sourceLocator)
                .putNullable("authenticationNote", record.authenticationNote)
                .put("createdAtEpochMillis", record.createdAtEpochMillis)
                .put("updatedAtEpochMillis", record.updatedAtEpochMillis)
                .put("revision", record.revision)
                .put("quranSource", record.quranSource?.let(::encodeQuran) ?: JSONObject.NULL)
            records.put(item)
        }
        return JSONObject()
            .put("schemaVersion", CURRENT_SCHEMA_VERSION)
            .put("records", records)
            .toString(2)
    }

    private fun encodeQuran(source: PersonalDhikrQuranSource): JSONObject {
        val ayahs = JSONArray()
        source.ayahs.forEach { ayah ->
            ayahs.put(
                JSONObject()
                    .put("surahNumber", ayah.surahNumber)
                    .put("surahArabicName", ayah.surahArabicName)
                    .put("ayahNumber", ayah.ayahNumber)
                    .put("exactText", ayah.exactText)
            )
        }
        return JSONObject()
            .put("packageId", source.packageId)
            .put("packageDisplayName", source.packageDisplayName)
            .put("sourceName", source.sourceName)
            .put("sourceUrl", source.sourceUrl)
            .put("licenseName", source.licenseName)
            .put("licenseUrl", source.licenseUrl)
            .put("sourceVersion", source.sourceVersion)
            .put("packagePayloadSha256", source.packagePayloadSha256)
            .put("riwaya", source.riwaya.name)
            .put("script", source.script.name)
            .put("ayahs", ayahs)
    }

    private fun decodeQuran(json: JSONObject): PersonalDhikrQuranSource {
        val ayahs = json.getJSONArray("ayahs")
        val snapshots = buildList {
            for (index in 0 until ayahs.length()) {
                val item = ayahs.getJSONObject(index)
                add(
                    PersonalDhikrAyahSnapshot(
                        surahNumber = item.getInt("surahNumber"),
                        surahArabicName = item.getString("surahArabicName"),
                        ayahNumber = item.getInt("ayahNumber"),
                        exactText = item.getString("exactText")
                    )
                )
            }
        }
        return PersonalDhikrQuranSource(
            packageId = json.getString("packageId"),
            packageDisplayName = json.getString("packageDisplayName"),
            sourceName = json.getString("sourceName"),
            sourceUrl = json.getString("sourceUrl"),
            licenseName = json.getString("licenseName"),
            licenseUrl = json.getString("licenseUrl"),
            sourceVersion = json.getString("sourceVersion"),
            packagePayloadSha256 = json.getString("packagePayloadSha256"),
            riwaya = QuranRiwaya.valueOf(json.getString("riwaya")),
            script = QuranScript.valueOf(json.getString("script")),
            ayahs = snapshots
        )
    }

    private fun JSONObject.isNullOrMissing(key: String): Boolean = !has(key) || isNull(key)

    private fun JSONObject.nullableString(key: String): String? =
        if (isNullOrMissing(key)) null else getString(key)

    private fun JSONObject.putNullable(key: String, value: Any?): JSONObject =
        put(key, value ?: JSONObject.NULL)
}
