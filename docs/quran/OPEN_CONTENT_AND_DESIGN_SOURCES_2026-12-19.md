# Open Quran content and design sources — 2026-12-19

This register records source links that have been checked for format, provenance and reuse terms. A download page is not the same as an installed/offline Azkar package.

## Word meanings / difficult-word highlighting

### Quranics word segments (candidate package)

- Download page: https://quranics.net/ar/downloads.html
- Direct ZIP: https://quranics.net/downloads/quranics-words-v5-20261125.zip
- Resource: every word segment, root, lemma, morphology and meaning in four languages.
- License: Quranics glosses and research data CC BY 4.0; morphology from Quranic Arabic Corpus is GPL; Quran text remains subject to Tanzil terms. Keep these components separated in any derived package.
- Attribution: Quranics (2026), with source links and the exact dataset version.
- Generated offline Azkar package: https://raw.githubusercontent.com/Mohammedazizhedia/Azkar/quran-content/quranics-hafs-word-meanings-v5.zip\n- Package SHA-256: `00b85ff2e15ca2447a6019c96d3e6e7adeff49a0b5ccad2cc34af77bca82b829`; size 889,638 bytes; package version `1.1+quranics-v5-20261125`.\n- Validation: 6,232/6,236 ayahs and 77,383 word positions aligned; 76,524 positions have Arabic glosses; 17,769 low-frequency word occurrences are selected for highlighting (exact word form occurs at most twice). Four ayahs with incompatible segmentation and two orthographic word positions are intentionally excluded. Exact offsets are calculated from the unchanged active Hafs text; no fuzzy offsets are used.\n- The app now has a pinned-SHA WorkManager installer that installs this full validated package through the existing atomic Quran package repository. Exact-head CI and device acceptance are still required before declaring the app behavior fully verified.

### QuranicWords (secondary candidate, not selected for direct bundling)

- Repository: https://github.com/rmrashahriar/QuranicWords
- Dataset guide: https://github.com/rmrashahriar/QuranicWords/tree/main/dataset
- Release dataset: https://github.com/deanybytes/QuranicWords/releases/latest
- Coverage: 3,833 lemmas / 97.4% of text, with exact example ayah and word spans in its cited senses.
- License: dataset GPL-3.0-or-later; it derives morphology from Quranic Arabic Corpus. The verse translations retain their publishers' rights.
- Decision: do not bundle into Azkar's current codebase until GPL compatibility and per-edition translation rights are explicitly reviewed. It is not a complete token-by-token replacement for the active reader.

### Quranic Arabic Corpus

- Download: https://corpus.quran.com/download/
- Provides morphological annotations, not a complete Arabic gloss dictionary.
- Terms require attribution and link-back; the annotation file may not be changed. Use only in a compatible pipeline and preserve its notice.

## Tafsir resources

QUL is a downloadable resource library, not a general public API. Its docs specify JSON and SQLite resources and warn that resource schemas vary.

- QUL docs: https://qul.tarteel.ai/docs/getting-started
- Tafsir catalog: https://qul.tarteel.ai/resources/tafsir
- Tafsir Muyassar Arabic: https://qul.tarteel.ai/resources/tafsir/38
- Tafsir As-Saadi Arabic: https://qul.tarteel.ai/resources/tafsir/24
- Each resource page exposes JSON and SQLite download choices. The JSON format groups multi-ayah commentary; it is not the Azkar `entries[]` package format. Convert it through a tested adapter before installation.
- Legal gate: verify the exact edition's publisher terms and QUL terms before packaging or redistributing. A public download button alone does not establish redistribution rights.
- Current app behavior: the Download Center opens these resource pages with JSON/SQLite download choices. It does not yet install the downloaded tafsir files into Azkar's private tafsir store.

## Recitations

- QUL recitation resources: https://qul.tarteel.ai/resources/recitation
- QUL getting started: https://qul.tarteel.ai/docs/getting-started
- QUL provides full surah or ayah audio resources, JSON/SQLite metadata and segment timing for some recitations. The timing-data license does not automatically license the audio.
- The Azkar reader's existing MP3Quran catalog selects a reciter/riwaya and streams a selected surah. A Download action saves the selected surah MP3 to the public Downloads folder using Android DownloadManager.
- Audio package import into Azkar private storage, offline playback, full-sura integrity checks and rights validation are not claimed complete.

## Free visual assets suitable for an editable handoff

These are safer alternatives to a blocked Figma Starter connection. SVG assets can be imported as editable vectors in Figma, Inkscape or Penpot.

- FreeSVG Islamic geometric tile (CC0): https://reserve.freesvg.org/islamic-geometric-tile
- FreeSVG square-Kufic tasbih pattern (Public Domain / CC0): https://freesvg.org/tasbih-square-kufic-calligraphy-pattern
- FreeSVG Islamic tiling polygon pieces (CC0): https://freesvg.org/islamic-tiling-polygon-pieces-set
- Google Material Symbols (Apache 2.0): https://developers.google.com/fonts/docs/material_symbols
- Google SVG icon repository: https://github.com/google/material-design-icons
- Apache 2.0 requires retaining its license and notices; CC0 assets do not require attribution, but keep this register for provenance.

## Implementation status

- [x] Add in-app links to QUL tafsir resources and Quranics word-segment download page.
- [x] Add a reader action to download the selected reciter's current surah to Downloads.
- [x] Record source, license and schema caveats.
- [x] Generate the Quranics offline word-meaning package, pin its SHA-256, validate exact offsets against the active Hafs text, and add a WorkManager installer. Four segmentation exceptions and two orthographic exceptions are intentionally uncolored.
- [ ] Build the QUL-to-Azkar tafsir adapter, private storage, install/replace/remove and offline reader lookup.
- [ ] Validate audio licensing and implement private-storage install/offline playback if permitted.
- [ ] Import and adapt selected CC0 SVG assets into the active app design tokens/components; this is not an editable Figma file.
- [ ] Physical-device acceptance on Huawei MatePad and Android phone.

Do not report 100% completion until every unchecked acceptance gate passes.
