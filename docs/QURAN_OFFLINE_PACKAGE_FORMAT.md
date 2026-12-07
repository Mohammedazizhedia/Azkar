# Azkar Offline Quran Package — v1

This format is used by the Android reader's document-picker importer. It is designed for a complete offline Hafs/Uthmani package with strict provenance and integrity checks.

## ZIP entries

The archive must contain these four required files and may contain optional tajweed, word-meaning, and translation files:

- `manifest.json`
- `ayahs.json`
- `surahs.json`
- `LICENSE.txt`
- `word-meanings.json` (optional; required when `includesWordMeanings` is true)
- `translation.json` (optional; required when `includesTranslation` is true)
- `tajweed-ranges.json` (optional; required when `includesTajweedMetadata` is true)

No nested paths, duplicate entries, or other extra files are accepted. Limits are 20 MiB compressed archive, 32 MiB per entry, and 48 MiB total expanded data.

## manifest.json

The object uses the fields of `QuranPackageManifest` plus `surahsSha256`:

- `packageId`, `displayName`
- `riwaya`: `HAFS_AN_ASIM`
- `script`: `UTHMANI`
- `sourceName`, `sourceUrl`
- `licenseName`, `licenseUrl`
- `sourceVersion`
- `sha256`: lowercase/uppercase 64-character SHA-256 of the exact raw bytes of `ayahs.json`
- `surahsSha256`: lowercase/uppercase 64-character SHA-256 of the exact raw bytes of `surahs.json`
- `surahCount`: 114
- `ayahCount`: 6236
- `includesTajweedMetadata`: boolean (defaults to false)
- `tajweedSha256`: required 64-character SHA-256 of exact raw `tajweed-ranges.json` bytes when tajweed metadata is included
- `tajweedSourceName`, `tajweedSourceUrl`, `tajweedLicenseName`, `tajweedLicenseUrl`: all required when tajweed metadata is included; the source/license names must appear in `LICENSE.txt`
- `includesWordMeanings`: boolean (defaults to false)
- `wordMeaningsSha256`: required 64-character SHA-256 of exact raw `word-meanings.json` bytes when included
- `includesTranslation`: boolean (defaults to false)
- `translationSha256`: required 64-character SHA-256 of exact raw `translation.json` bytes when included

## ayahs.json

A UTF-8 JSON array of exactly 6,236 entries, sorted by surah and ayah:

```json
[
  {
    "surahNumber": 1,
    "ayahNumber": 1,
    "text": "EXACT UTHMANI SOURCE STRING",
    "pageNumber": 1,
    "juzNumber": 1,
    "hizbQuarter": 1
  }
]
```

The text value must be copied exactly from the named source release. Do not normalize Unicode, remove marks, insert line breaks, or change the verse. Page numbers must cover all 604 Madinah pages and be non-decreasing. Each surah must be complete and contiguous, starting at ayah 1.

## surahs.json

A UTF-8 JSON array with exactly 114 records:

```json
[
  { "surahNumber": 1, "arabicName": "الفاتحة" }
]
```

Names must be source-attributed and cover surah numbers 1 through 114 exactly once.



## Optional tajweed-ranges.json

A UTF-8 JSON array of source-verified character ranges. The package manifest must set `includesTajweedMetadata` to true and include `tajweedSha256`.

```json
[
  {
    "surahNumber": 1,
    "ayahNumber": 1,
    "startInclusive": 0,
    "endExclusive": 4,
    "rule": "GHUNNAH"
  }
]
```

Supported rule identifiers: `GHUNNAH`, `IDGHAM`, `IQLAB`, `IKHFA`, `QALQALAH`, `MADD`, `LAFZ_JALALAH`, and `OTHER`. Offsets are Kotlin/Java UTF-16 offsets into the exact source ayah. Every range must reference an existing ayah, remain within that ayah's exact string length, and be sorted by start offset. The app does not infer tajweed rules or color positions; only supplied ranges are rendered, and the reader provides an off switch. Tajweed source and redistribution-license attribution are mandatory and are checked against `LICENSE.txt`.

## Optional translation.json

A translation file must contain one complete, rights-verified edition. The top-level object carries its attribution, and its ayah array contains all 6,236 translations:

```json
{
  "translatorOrPublisher": "Publisher / translator",
  "edition": "Exact edition identifier",
  "sourceUrl": "https://example.org/translation",
  "licenseName": "Explicit redistribution license",
  "licenseUrl": "https://example.org/license",
  "ayahs": [
    { "surahNumber": 1, "ayahNumber": 1, "text": "Licensed translation text" }
  ]
}
```

The importer rejects duplicate, missing, or unknown ayah IDs and requires source and license attribution. The share-card renderer includes the translation only when this package is installed, and prints the translator/publisher, edition, source URL, and license URL. No AI-generated translation is used.

## Optional word-meanings.json

When included, this UTF-8 JSON array contains source-attributed word glosses:

```json
[
  {
    "surahNumber": 1,
    "ayahNumber": 1,
    "wordIndex": 2,
    "startInclusive": 7,
    "endExclusive": 19,
    "exactWord": "EXACT SOURCE SUBSTRING",
    "meaningArabic": "المعنى",
    "sourceName": "Named licensed dictionary or glossary",
    "sourceUrl": "https://example.org/source",
    "licenseName": "Explicit redistribution license",
    "licenseUrl": "https://example.org/license",
    "edition": "Specific edition/version",
    "isDifficultWord": true
  }
]
```

Offsets are Kotlin/Java UTF-16 string offsets into the exact ayah text. Each span must match the exact substring; spans must be ordered and non-overlapping, and word indexes must be unique and increasing. The app rejects records without source and license provenance. No heuristic meanings are generated. The app highlights only records explicitly marked as difficult.

## LICENSE.txt

The complete, unchanged source notice and redistribution terms must be included. The importer checks that the notice is present and names the manifest source/license. If word meanings or a translation are included, their source/publisher and license names must also appear in this notice. The notice must also be retained in the app's installed package archive.

## Import and safety behavior

- The importer checks archive size, entry count, allowed entry names, expanded size, source/license metadata, SHA-256, exact ayah count, unique and ordered ayah IDs, all 114 surahs, and all 604 page numbers before activating the package.
- The previous installed package is backed up during replacement and restored if activation fails.
- No package is auto-downloaded. The user explicitly chooses a local ZIP file through Android's document picker.
- Tajweed ranges, word glosses, translations, tafsir editions, and audio are separate versioned/licensed resources. The importer now supports checksummed tajweed ranges; this does not mean a tajweed dataset is bundled with the app.


## Integrity boundary
- SHA-256 fields detect accidental corruption and mismatches between the manifest and payload bytes. Because the manifest is inside the same ZIP, this is not a publisher digital signature and does not independently prove authenticity.
- Only install a package built from the named publisher's exact release and preserve its original notice. A future release pipeline should pin the publisher's expected checksum out-of-band before claiming publisher-verified authenticity.
