package ai.bfb.azkar.domain.quran

import java.security.MessageDigest

/**
 * Immutable provenance contract for a distributable Quran text package.
 * The loader must verify SHA-256 before exposing any verse to the UI.
 */
data class QuranPackageManifest(
    val packageId: String,
    val displayName: String,
    val riwaya: QuranRiwaya,
    val script: QuranScript,
    val sourceName: String,
    val sourceUrl: String,
    val licenseName: String,
    val licenseUrl: String,
    val sourceVersion: String,
    val sha256: String,
    val surahCount: Int,
    val ayahCount: Int,
    val includesTajweedMetadata: Boolean,
    val includesWordMeanings: Boolean = false,
    val includesTranslation: Boolean = false,
    val tajweedSourceName: String? = null,
    val tajweedSourceUrl: String? = null,
    val tajweedLicenseName: String? = null,
    val tajweedLicenseUrl: String? = null
) {
    init {
        require(packageId.isNotBlank() && displayName.isNotBlank())
        require(sourceName.isNotBlank() && sourceUrl.startsWith("https://"))
        require(licenseName.isNotBlank() && licenseUrl.startsWith("https://"))
        require(sourceVersion.isNotBlank())
        require(sha256.matches(Regex("^[a-fA-F0-9]{64}$"))) { "A 64-character SHA-256 is required" }
        require(surahCount == 114) { "A complete Mushaf package must contain 114 surahs" }
        require(ayahCount == 6236) { "Hafs Mushaf package must contain 6236 ayahs" }
        if (includesTajweedMetadata) {
            require(!tajweedSourceName.isNullOrBlank() && !tajweedLicenseName.isNullOrBlank())
            require(tajweedSourceUrl?.startsWith("https://") == true && tajweedLicenseUrl?.startsWith("https://") == true)
        }
    }
}

object QuranPackageIntegrity {
    fun sha256(bytes: ByteArray): String = MessageDigest.getInstance("SHA-256")
        .digest(bytes).joinToString("") { "%02x".format(it) }

    fun verify(bytes: ByteArray, manifest: QuranPackageManifest): Boolean =
        sha256(bytes).equals(manifest.sha256, ignoreCase = true)
}

enum class QuranRiwaya { HAFS_AN_ASIM }
enum class QuranScript { UTHMANI }

data class QuranAyah(
    val surahNumber: Int,
    val ayahNumber: Int,
    /** Exact source string: do not normalize, autocorrect, or remove Quranic marks. */
    val text: String,
    val pageNumber: Int,
    val juzNumber: Int,
    val hizbQuarter: Int
) {
    init {
        require(surahNumber in 1..114)
        require(ayahNumber > 0)
        require(text.isNotBlank())
        require(pageNumber in 1..604)
        require(juzNumber in 1..30)
        require(hizbQuarter in 1..240)
    }
}

data class TajweedRange(
    val startInclusive: Int,
    val endExclusive: Int,
    val rule: TajweedRule
) {
    init {
        require(startInclusive >= 0 && endExclusive > startInclusive)
    }
}

enum class TajweedRule {
    GHUNNAH, IDGHAM, IQLAB, IKHFA, QALQALAH, MADD, LAFZ_JALALAH, OTHER
}

data class QuranAyahDisplay(
    val ayah: QuranAyah,
    val tajweedRanges: List<TajweedRange> = emptyList()
) {
    init {
        require(tajweedRanges.all { it.endExclusive <= ayah.text.length })
        require(tajweedRanges.zipWithNext().all { (a, b) -> a.startInclusive <= b.startInclusive })
    }
}

object QuranSearchNormalizer {
    /** Search-only normalization. Never use this value as display or export text. */
    fun normalizeForSearch(value: String): String {
        val withoutMarks = value.replace(Regex("[\\u064B-\\u065F\\u0670\\u06D6-\\u06ED]"), "")
        return withoutMarks.replace('أ', 'ا').replace('إ', 'ا').replace('آ', 'ا')
            .replace('ى', 'ي').replace('ؤ', 'و').replace('ئ', 'ي')
            .replace(Regex("\\s+"), " ").trim()
    }
}

enum class TafsirEdition {
    IBN_KATHIR, AT_TABARI, AS_SA_DI, AL_BAGHAWI, AL_MUYASSAR
}

data class TafsirFallbackSource(
    val sourceName: String,
    val sourceUrl: String,
    val sourceBookId: Int,
    val bookName: String,
    val publisher: String,
    val edition: String,
    val editor: String,
    val dumpVersion: String
) {
    init {
        require(sourceName.isNotBlank() && sourceUrl.startsWith("https://"))
        require(sourceBookId > 0 && bookName.isNotBlank() && publisher.isNotBlank())
        require(edition.isNotBlank() && editor.isNotBlank() && dumpVersion.isNotBlank())
    }
}

data class TafsirPackageManifest(
    val packageId: String,
    val edition: TafsirEdition,
    val authorOrPublisher: String,
    val sourceName: String,
    val sourceUrl: String,
    val licenseName: String,
    val licenseUrl: String,
    val version: String,
    val sha256: String,
    val languageTag: String = "ar",
    val isOptionalDownload: Boolean = true,
    /** Exact ayah keys sourced from the supplemental edition, e.g. `16:73`. */
    val fallbackAyahs: Set<String> = emptySet(),
    val fallbackSource: TafsirFallbackSource? = null
) {
    init {
        require(packageId.isNotBlank() && authorOrPublisher.isNotBlank())
        require(sourceName.isNotBlank() && sourceUrl.startsWith("https://"))
        require(licenseName.isNotBlank() && licenseUrl.startsWith("https://"))
        require(version.isNotBlank())
        require(sha256.matches(Regex("^[a-fA-F0-9]{64}$")))
        require(languageTag.isNotBlank())
        require(fallbackAyahs.isEmpty() == (fallbackSource == null)) {
            "Supplemental tafsir ayahs and their source attribution must be supplied together."
        }
        require(fallbackAyahs.all { key ->
            val parts = key.split(':')
            parts.size == 2 && (parts[0].toIntOrNull() ?: 0) in 1..114 && (parts[1].toIntOrNull() ?: 0) > 0
        }) { "Supplemental tafsir ayah references are invalid." }
    }
}
