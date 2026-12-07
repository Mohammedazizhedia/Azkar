# Mushaf and Quran-wird integration — 2026-12-07

## Dropbox source audit

Reviewed the exact files in `/AZKAR/Elmoshaf`:

- User prompt and requirements: https://www.dropbox.com/scl/fi/4jus3w8j135tsogvh6naz
- Consolidated Kotlin reference code: https://www.dropbox.com/scl/fi/74lu4zwzxls9gyqpw66g8
- Adhkar JSON source: https://www.dropbox.com/scl/fi/artwqhx2aupx9axl6f8be

The Elmoshaf folder contains the prompt and the consolidated code document, but **no Quran text package, Madinah page images, font files, tajweed dataset, tafsir files, word-glossary files, translation package, or recitation audio**. The only JSON found at the Azkar root is the adhkar encyclopedia, not Quran text.

The Dropbox JSON is 133,034 characters and contains 235 adhkar placements across 8 sections. Its imported DRAFT representation already exists at `androidApp/src/main/assets/content/azkar-encyclopedia-draft.v1.json`, and the source copy is retained at `docs/content/source/azkar_encyclopedia.source.v1.json`.

## Implemented in this branch

### Adhkar JSON merge
- Added `ContentPackageMerger` and startup integration to merge the legacy Dropbox DRAFT package with the V10 imported DRAFT package.
- Exact Arabic body matches share one canonical content record; distinct section placements are retained and receive collision-safe IDs.
- Existing primary V10 IDs are preserved to avoid changing their saved counter-personalization keys.
- Duplicate benefits, references, narrators, grades, and source locators are retained as distinct source text rather than silently overwritten.
- The merged batch remains `DRAFT`; this is data consolidation, not hadith grading or religious approval.
- Regression test currently asserts 389 canonical texts and 584 placements. This is an expected test result, not yet a passed CI result.

### Reader settings and tajweed package support
- Added independent persisted Mushaf paper themes: app theme, cream, white, sepia, and night.
- Added persisted controls for tajweed display, difficult-word highlighting, and highlight color.
- Extended the offline Quran package schema to accept optional `tajweed-ranges.json` only when the manifest declares it and its SHA-256 matches. Ranges are validated against exact UTF-16 positions in the unchanged ayah text. No tajweed rules are inferred.
- The settings screen records the chosen tafsir edition, but the tafsir files are not included or presented as installed. The app explicitly says so.
- Surah-virtue cards remain deferred until a source-attributed, licensed data package is supplied.

### Daily Quran wird and plan
- Added a persistent daily schedule model supporting pages, hizb, juz, and surah units.
- Added fixed schedule rules: Al-Mulk daily, Al-Waqiah daily, Al-Kahf on Friday, and Al-Baqarah on Saturday/Tuesday. These are editable/enablable in settings and do not claim special virtues.
- Today/tomorrow plan generation adds missing Quran tasks only, retains existing tasks and progress, and uses the existing reminder scheduler.
- Quran page visits continue to feed the existing per-task progress store. When all variable-wird tasks for the day are fully read, the next cursor advances once if automatic advancement is enabled.
- The app can deep-link generated tasks through the existing surah/juz/hizb/page resolver.

## Still blocked on source assets

These requirements are **not complete** until their exact source files are supplied/downloaded, license-reviewed, checksum-pinned, and tested:

1. Complete 6236-ayah Hafs/Uthmani offline Quran ZIP.
2. Official page-faithful Madinah Mushaf page artwork and the permitted font/layout assets.
3. Licensed tajweed range dataset (the importer/renderer contract is now supported, but no dataset is bundled).
4. Arabic word-meaning glossary with exact ayah offsets and source/licensing.
5. Complete licensed tafsir packages: Ibn Kathir, al-Tabari, al-Sa'di, and al-Muyassar.
6. Licensed translation package, if selected.
7. Offline recitation audio packages and download manager.
8. Quran widget integration using the selected ayah/reading state.
9. Tablet/phone visual acceptance for page rendering, font sizing, RTL, themes, and reading gestures.

The existing official source references are recorded in `docs/QURAN_TAFSIR_SOURCES.md`; they identify possible sources but do not mean their binaries are present in Dropbox or in the APK.

## Validation state

- Target remains `0.3.0-dev`, build 10, Debug only.
- Previous current-main build run `47803574031` failed: 203 tests executed, 6 failed. The Arabic hundred-count normalization and XLSX taxonomy/unverified-count defects have been corrected on this feature branch.
- New tests and this integration still require CI verification.
- No APK is claimed for this branch until its own workflow completes and artifacts are checked.


## Build retry — 2026-12-07 11:06 UTC
- The first post-merge workflow run #47806199349 was cancelled during Gradle setup after subsequent documentation pushes to main interrupted its concurrency group. This does not indicate a source-code test result. A fresh current-HEAD Debug verification is triggered by this commit.
