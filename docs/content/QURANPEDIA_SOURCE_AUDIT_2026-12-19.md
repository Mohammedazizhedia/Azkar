# Quranpedia and MP3Quran source audit — 2026-12-19

## Collection result

- First collector run: GitHub Actions run [50451944077](https://github.com/Mohammedazizhedia/Azkar/actions/runs/50451944077).
- Uploaded artifact: `Azkar-V2-External-Sources`, 22,585,128 bytes; artifact expires 2027-01-18.
- Downloaded and inspected the nested ZIP. It contains three Quranpedia tafsir GZIP files, one meanings GZIP file, the Quranpedia license, and the MP3Quran reciter/recitation catalogues.
- The initial collector incorrectly rejected `openapi-v4.json` because it expected every JSON file to contain a `data` property. The file was removed and recorded in `MISSING_FILES.txt`. The workflow validator has now been corrected to accept OpenAPI/Swagger documents separately; a fresh exact-head collector run is required to confirm the schema is retained.

## Quranpedia coverage and schemas

- Dataset/license version in the dump: `2026-12-12`; license document version: `2026-12-16`.
- Tafsir book #3 — تيسير الكريم الرحمن (Al-Sa'di): 6,236 unique ayah records.
- Tafsir book #4 — جامع البيان في تأويل آي القرآن (Al-Tabari): 6,236 unique ayah records.
- Tafsir book #136 — تفسير القرآن العظيم (Ibn Kathir): 6,057 unique ayah records, 179 fewer than the 6,236-ayah corpus. Do not label this specific dump a complete full-Quran edition.
- **Do not conflate book #136 with the installed offline edition.** The app's pinned Ibn Kathir Dar al-Kutub package is Quranpedia book #331, a separate edition with 6,228 unique ayah records and eight catalogued gaps. The package worker pins the archive SHA and requires exactly 6,228 installed ayahs; the package builder and store now enforce a 6,228 minimum.
- Tafsir rows use `ayahs[]` records with `surah`, `ayah`, and HTML-bearing `content`. The HTML must be sanitized/handled safely and source text preserved.
- Meanings dump: 4,799 ayah records and 20,244 word-meaning entries across four books: #491 السراج في بيان غريب القرآن (6,104 word entries), #1424 كلمات القرآن (5,903), #208 تذكرة الأريب في تفسير الغريب (5,491), and #327 التبيان في تفسير غريب القرآن (2,746).
- Meaning entries in this Quranpedia dump expose word text and meaning but do not provide a canonical QVP word index/offset. Do not use this dump to color Mushaf words by fuzzy text matching.
- Azkar's installed difficult-word package is a **separate Tanzil Hafs Uthmani v1.1 + Quranics v5 package**, not the Quranpedia meanings dump. Its pinned report records 130,030 source segment rows, 77,429 distinct word keys, 6,232 aligned ayahs, 77,383 aligned word positions, 76,524 Arabic glosses and 17,769 rare-word highlights. Four segmentation-exception ayahs and two orthographic-exception words are deliberately left unhighlighted; index/text failure counts are zero. See [the pinned package report](https://github.com/Mohammedazizhedia/Azkar/blob/quran-content/quranics-hafs-word-meanings-v5.report.json).
- The package builder starts from the canonical `tanzil-hafs-uthmani-v1_1.zip` and copies its original archive entries before adding the word-meaning index; it is an atomic full-package update, not a fuzzy overlay or a replacement with the unrelated Quranpedia meanings dump.
- The package carries exact QVP `surah:ayah:wordIndex` identities and UTF-16 start/end offsets. The app validates each span against the unchanged Hafs ayah string, rejects overlaps/duplicate word indexes, and renders by exact offsets only. Source/license attribution is checked during package installation.

## License and integration boundary

- Quranpedia states that in-app use is free. Redistributing these dumps as a downloadable dataset requires attribution to Quranpedia.net and the dump version. The source states that data is continuously corrected and points to `/api/v1/changes?since=2026-12-12` for updates.
- The collector does not download recitation audio. MP3Quran reciter and recitation catalogues are not a private offline audio library.
- Offline packages for Al-Muyassar, Al-Sa'di, Al-Tabari, Al-Baghawi and Ibn Kathir book #331 are generated, SHA-pinned and wired to in-app WorkManager installers plus validated local storage. PR #155 repairs the reader's direct download entry points, applies the Wi-Fi/metered preference, adds cancellation/removal controls, deletes partial files on cancellation, and aligns the #331 coverage floor with the pinned 6,228 count. Exact-head CI and device/airplane-mode acceptance remain open.
- Difficult-word highlighting uses the separate pre-aligned Tanzil/Quranics package described above; PR #155 routes the reader action to its in-app installer and fixes cancellation cleanup. Exact-head CI, install/readback and offline highlighting acceptance remain open.
- The eight missing ayahs in book #331 are not fabricated or silently filled; the reader must preserve explicit coverage and fallback behavior. The separate book #136 dump remains an unintegrated 6,057-record alternative.
- The collector does not download recitation audio. MP3Quran reciter and recitation catalogues are not a private offline audio library.
