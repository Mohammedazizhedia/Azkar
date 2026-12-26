package ai.bfb.azkar.domain.personal

import ai.bfb.azkar.domain.quran.QuranRiwaya
import ai.bfb.azkar.domain.quran.QuranScript

enum class PersonalDhikrSourceKind { MANUAL, EXTERNAL, QURAN }

data class PersonalDhikrAyahSnapshot(
    val surahNumber: Int,
    val surahArabicName: String,
    val ayahNumber: Int,
    /** Exact Uthmani string from the verified installed Quran package. */
    val exactText: String
) {
    init {
        require(surahNumber in 1..114)
        require(surahArabicName.isNotBlank() && surahArabicName.length <= 80)
        require(ayahNumber >= 1)
        require(exactText.isNotBlank())
    }
}

data class PersonalDhikrQuranSource(
    val packageId: String,
    val packageDisplayName: String,
    val sourceName: String,
    val sourceUrl: String,
    val licenseName: String,
    val licenseUrl: String,
    val sourceVersion: String,
    /** SHA-256 recorded in the installed package manifest for its ayah payload. */
    val packagePayloadSha256: String,
    val riwaya: QuranRiwaya,
    val script: QuranScript,
    val ayahs: List<PersonalDhikrAyahSnapshot>
) {
    init {
        require(packageId.isNotBlank() && packageDisplayName.isNotBlank())
        require(sourceName.isNotBlank() && sourceUrl.startsWith("https://"))
        require(licenseName.isNotBlank() && licenseUrl.startsWith("https://"))
        require(sourceVersion.isNotBlank())
        require(packagePayloadSha256.matches(Regex("^[a-fA-F0-9]{64}$")))
        require(script == QuranScript.UTHMANI) { "Only exact Uthmani text can be imported as Quran-derived Dhikr." }
        require(ayahs.isNotEmpty())
        require(ayahs.zipWithNext().all { (first, second) ->
            first.surahNumber < second.surahNumber ||
                (first.surahNumber == second.surahNumber && first.ayahNumber < second.ayahNumber)
        }) { "Selected Quran ayat must be unique and in Mushaf order." }
    }

    fun exactCombinedText(): String = ayahs.joinToString("\n") { it.exactText }

    companion object {
        fun fromVerifiedPackage(
            manifest: ai.bfb.azkar.domain.quran.QuranPackageManifest,
            surahArabicNames: Map<Int, String>,
            availableAyahs: List<ai.bfb.azkar.domain.quran.QuranAyah>,
            selectedKeys: List<Pair<Int, Int>>
        ): PersonalDhikrQuranSource {
            require(manifest.script == QuranScript.UTHMANI)
            require(selectedKeys.isNotEmpty() && selectedKeys.distinct().size == selectedKeys.size)
            val byKey = availableAyahs.associateBy { it.surahNumber to it.ayahNumber }
            val orderedKeys = selectedKeys.sortedWith(compareBy<Pair<Int, Int>>({ it.first }, { it.second }))
            val snapshots = orderedKeys.map { key ->
                val ayah = requireNotNull(byKey[key]) { "Selected ayah is missing from the verified Quran package: " + key }
                PersonalDhikrAyahSnapshot(
                    surahNumber = ayah.surahNumber,
                    surahArabicName = requireNotNull(surahArabicNames[ayah.surahNumber]),
                    ayahNumber = ayah.ayahNumber,
                    exactText = ayah.text
                )
            }
            return PersonalDhikrQuranSource(
                packageId = manifest.packageId,
                packageDisplayName = manifest.displayName,
                sourceName = manifest.sourceName,
                sourceUrl = manifest.sourceUrl,
                licenseName = manifest.licenseName,
                licenseUrl = manifest.licenseUrl,
                sourceVersion = manifest.sourceVersion,
                packagePayloadSha256 = manifest.sha256,
                riwaya = manifest.riwaya,
                script = manifest.script,
                ayahs = snapshots
            )
        }
    }
}

/**
 * User-owned durable Dhikr content. It is separate from the immutable V12 encyclopedia source package.
 * Quran-derived wording is an exact offline source snapshot and cannot be edited in-place.
 */
data class PersonalDhikrRecord(
    val id: String,
    val title: String?,
    val text: String,
    val defaultRepetitionCount: Int,
    val benefitOrNotes: String? = null,
    val sourceKind: PersonalDhikrSourceKind = PersonalDhikrSourceKind.MANUAL,
    val sourceLabel: String? = null,
    val sourceLocator: String? = null,
    /** User-provided source/authentication note; never implies editorial verification. */
    val authenticationNote: String? = null,
    val quranSource: PersonalDhikrQuranSource? = null,
    val createdAtEpochMillis: Long,
    val updatedAtEpochMillis: Long,
    val revision: Int = 1
) {
    init {
        require(id.isNotBlank() && id.length <= 128)
        require(title == null || (title.isNotBlank() && title.length <= 120))
        require(text.isNotBlank() && text.length <= 100_000)
        require(defaultRepetitionCount in 1..1_000_000)
        require(benefitOrNotes == null || benefitOrNotes.length <= 4_000)
        require(sourceLabel == null || sourceLabel.length <= 300)
        require(sourceLocator == null || sourceLocator.length <= 2_048)
        require(authenticationNote == null || authenticationNote.length <= 1_000)
        require(createdAtEpochMillis > 0 && updatedAtEpochMillis >= createdAtEpochMillis)
        require(revision >= 1)
        require((sourceKind == PersonalDhikrSourceKind.QURAN) == (quranSource != null)) {
            "Quran source metadata is required only for Quran-derived Dhikr."
        }
        quranSource?.let {
            require(text == it.exactCombinedText()) {
                "Quran-derived Dhikr text must exactly match the ordered source ayat."
            }
        }
    }

    val isTextEditable: Boolean get() = sourceKind != PersonalDhikrSourceKind.QURAN

    companion object {
        fun fromQuranSelection(
            id: String,
            title: String?,
            source: PersonalDhikrQuranSource,
            defaultRepetitionCount: Int,
            benefitOrNotes: String? = null,
            createdAtEpochMillis: Long
        ): PersonalDhikrRecord = PersonalDhikrRecord(
            id = id,
            title = title,
            text = source.exactCombinedText(),
            defaultRepetitionCount = defaultRepetitionCount,
            benefitOrNotes = benefitOrNotes,
            sourceKind = PersonalDhikrSourceKind.QURAN,
            sourceLabel = source.sourceName,
            sourceLocator = compactAyahLocator(source.ayahs),
            quranSource = source,
            createdAtEpochMillis = createdAtEpochMillis,
            updatedAtEpochMillis = createdAtEpochMillis
        )
    }
}

data class PersonalDhikrLibrary(val records: List<PersonalDhikrRecord>) {
    init {
        require(records.map { it.id }.distinct().size == records.size) {
            "Personal Dhikr IDs must be unique."
        }
    }
}


private fun compactAyahLocator(ayahs: List<PersonalDhikrAyahSnapshot>): String {
    val parts = mutableListOf<String>()
    var index = 0
    while (index < ayahs.size) {
        val first = ayahs[index]
        var last = first
        while (index + 1 < ayahs.size) {
            val next = ayahs[index + 1]
            if (next.surahNumber != last.surahNumber || next.ayahNumber != last.ayahNumber + 1) break
            last = next
            index++
        }
        parts += if (last.ayahNumber == first.ayahNumber) first.surahNumber.toString() + ":" + first.ayahNumber
        else first.surahNumber.toString() + ":" + first.ayahNumber + "-" + last.ayahNumber
        index++
    }
    return parts.joinToString(",")
}
