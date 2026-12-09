# Quran structural metadata provenance audit — 2026-12-09

## Scope

Read-only source audit of the current `main` implementation. This report distinguishes:
1. Quran text provenance;
2. structural metadata provenance (surah/page/juz/hizb-quarter boundaries);
3. proof that the metadata matches a specific printed Madinah Mushaf edition.

These are separate claims and must not be conflated.

## Current implementation evidence

- `scripts/build-quran-offline-package.py` downloads the Uthmani/Hafs text from Tanzil's export endpoint and structural metadata from `https://tanzil.net/res/text/metadata/quran-data.xml`.
- The builder reads `./pages/page`, `./juzs/juz`, and `./hizbs/quarter` from that XML, expects 604, 30, and 240 boundary records respectively, sorts the records by (surah, ayah), then assigns each ayah the most recent boundary index.
- The generated ZIP identifies Tanzil as the Quran-text source and includes a notice that separately identifies Tanzil.info Quran metadata v1.0 as the source for surah names and standard page/juz/hizb-quarter boundaries.
- `QuranOfflinePackage` checks all 6,236 expected ayahs, 114 surahs, contiguous ayah numbering, page coverage 1..604, non-decreasing page numbers, and (on the validated branch PR #42) complete ordered/non-decreasing Juz and Hizb-quarter metadata.
- These checks establish structural completeness and monotonicity of the supplied mapping. They do not independently establish that every boundary is identical to a particular official printed/digital King Fahd Complex Madinah Mushaf edition.

## Findings

### Verified
- Text-source attribution and the package's Tanzil license notice are explicit.
- The builder obtains page/juz/hizb-quarter boundaries from Tanzil's separately versioned metadata XML, not from the Quran text XML itself.
- The package and app enforce strong structural invariants after generation.
- The King Fahd Complex source page and official vector archive are recorded in `docs/quran/CONTENT_SOURCES_AND_LICENSES.md`; software-use permission is recorded there.

### Not yet verified
- No independent, edition-specific 604-page reference table from the King Fahd Complex has been imported and compared against all generated ayah-to-page boundaries.
- No page-image corpus has been validated for exact page order, dimensions, missing pages, or visual fidelity.
- The presence of all 604 page numbers is not proof that every ayah starts/ends on the exact expected page for the selected printed edition.
- The King Fahd Complex archive checksum recorded in the source/license document is a source archive checksum; it is not a checksum for a derived raster page package or for the Tanzil metadata XML.

## Required next verification batch

1. Obtain an independently downloadable, official edition-specific page/ayah index from the King Fahd Complex (or a documented official machine-readable equivalent) and record its release/version and license.
2. Pin the exact source artifact checksum out-of-band; retain the original source notice and retrieval date.
3. Normalize only the *comparison representation* (surah, ayah, page identifiers); never alter Quran text.
4. Compare all 6,236 ayah mappings against the reference and emit a deterministic mismatch report, including first/last ayah per page and all boundary transitions.
5. Add checked-in, source-attributed test fixtures with expected hashes and tests that fail on any mismatch.
6. Separately validate the 30 Juz and 240 Hizb-quarter boundaries against the same edition or an authoritative source explicitly specifying those boundaries.
7. Keep the roadmap gates open until source artifact, checksum, full comparison report, CI, and physical-device page acceptance are all recorded.

## Decision

Do not describe the current package as independently proven page-for-page identical to the official Madinah Mushaf. The accurate description is: **Tanzil Hafs/Uthmani text with Tanzil metadata v1.0 structural page/juz/hizb-quarter mapping, subject to independent edition-specific comparison**.

No application code, Quran text, user data, version/build number, package identity, signing configuration, or APK was changed by this audit.
