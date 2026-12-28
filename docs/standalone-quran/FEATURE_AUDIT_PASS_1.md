# Standalone Quran — Existing Mushaf Feature & Source Audit (Pass 1)

Audit date: 2026-12-28  
Baseline: `main` commit `773aa85a8c074845f19fd890ad81551c268164e2`  
Work branch: `standalone-quran-app`  
Scope: read-only source inspection; no existing app code copied or modified.

## 1. Existing implementation inventory

| Area | Evidence in current Azkar source | Pass-1 status | Porting decision |
|---|---|---|---|
| Native Mushaf page renderer | Quran.ws QVP 0.11.0 AAR, `QuranWsPageSurface`, `QuranWsPageStore` | Integrated in current app; device acceptance not established | Port the native renderer + lifecycle wrapper + verified page store as one unit |
| 604 Madinah pages | QVP package contract/installer and signed catalog entry for `data-v0.7.0` | Source pinned; installation/visual acceptance must be re-run in standalone | Reuse installer/contract; revalidate all 604 QVP and QVL pairs |
| Hafs text | Quran.ws text adapter and Tanzil package/importer are separate sources | Both sources exist; never mix word offsets between them | Select one canonical display source after complete 6,236-ayah/page/word alignment audit; preserve alternative source provenance |
| Pages / Text modes | Persisted explicit choice in `QuranReaderScreen` | Implemented in source; first-load and device acceptance open | Port unchanged behavior, then test cold launch, rapid turns and corrupted page |
| Normal / expanded / focus | QVP presentation stages 0/1/2; native magnify and edge swipe | Source-level implementation; useful magnification and gestures not yet device-proven | Port only after viewport geometry and gesture test matrix |
| Original ornaments / frame | QVP `ornaments.qvo`, page frame, 3D cards, surah band, footer | Implemented with independent settings; some defaults intentionally off | Preserve original Mushaf mode as default; 3D optional |
| Reader typography | font scale, line spacing, word zoom and paper themes | Implemented; quality/legibility needs measured review | Rework controls to be consistent across both readers and native pages |
| Navigation | Page jump, surah picker, juz picker, page swipe, last page, surah/juz metadata | Implemented in reader | Port and validate all 604 pages and 114 surahs |
| Search | Offline text search, multi-term, surah/page/juz filters in domain engine, recent history | Engine supports filters; UI and exact hit navigation need audit | Port; improve filters/root search only after data source supports it |
| Bookmarks | Local ayah bookmarks and bookmarks panel | Implemented | Port with independent DB and export/import |
| Reading history/progress | Last page and Daily Plan page-open callback | Partial; page-open is not proof of reading | Build independent reading history and user-confirmed progress; do not copy Azkar Daily Plan coupling |
| Khatma / reading plan | Quran wird engine supports pages/hizb/juz/surah and sequential targets; current UI ties some behavior to Azkar Daily Plan | Domain support exists; standalone UX is incomplete | Port domain rules into Quran-only plan engine; no dependency on Azkar plan |
| Ayah selection | Multi-ayah selection, up to 30, selected-color overlay | Implemented | Port and test selection order/clear/reset |
| Share Studio | Image/text share, templates, preview, source/translation attribution | Implemented in current reader source and renderer | Port renderer, templates, fonts, FileProvider paths and export tests |
| Study panel | Ayah context with meanings / tafsir / translation tabs | UI exists; source coverage depends on installed packages | Port as modular study workspace |
| Word meanings | Quranics V5 exact QVP word keys + UTF-16 offsets, Arabic glosses | Dataset/report exists; 6,232 aligned ayahs, 76,524 glosses; 4 segmentation exceptions and 2 orthographic exceptions intentionally skipped | Reuse only with exact matching Hafs/QVP identity and full source/license metadata |
| Difficult-word highlighting | Exact word key + source text checks; configurable color | Implemented in source; device timing and all pages need acceptance | Port exact-match implementation, no fuzzy highlighting |
| Word long-press actions | Meaning, tafsir, listen | UI exists; listening depends on matching timing/audio availability | Port distinct word gesture and exact ayah/word identity |
| Tajweed colors | Quran.ws Dar al-Ma'arifa QTD scheme, QVP sidecar support | Download/store/validation exists; device/coverage acceptance open | Port as optional verified overlay with legend and disable control |
| Tafsir offline | Al-Muyassar + Al-Sa'di + Al-Baghawi + Al-Tabari + Ibn Kathir Dar al-Kutub packages and stores/workers | Package artifacts and pinned metadata exist; all package hashes, text coverage and display attribution must be independently rechecked | Port the generic store/decoder and per-edition metadata; do not hardcode claims of complete coverage until reverified |
| Translation | Study tab and QuranEnc source references | No fully verified active translation package confirmed in this pass | Add only after edition-specific terms and exact package coverage are verified |
| Reciter catalog | MP3Quran API v4, stable recitation code, riwayah/style and coverage | Implemented; catalog cache and offline browsing need acceptance | Port v4 adapter; never use numeric IDs |
| Recitation playback | Selected ayah, surah audio, local audio, ayah timing, player controls | Implemented in source | Port with audio-focus, interruption, lifecycle and offline tests |
| Audio library | User-triggered surah and ayah/range clip downloads, private storage, timing data, queue | Workers/store/queue implemented; acceptance doc still requires device tests | Port sequential queue, resumable downloads, integrity checks, explicit surah fallback |
| Word-synchronized recitation | Current app stores/uses ayah timing; API now documents word/letter/phoneme timing endpoints | Not implemented in current app | High-value new feature: add word highlight synchronized to playback using published timing and exact word positions; keep confidence/auto-generated notice |
| Download center | Signed catalog, package verification, progress/retry/cancel, imports, category screens | Significant implementation exists; catalog publication and optional category UX need audit | Port download domain as independent content manager |
| Personal notes/reflections | Local ayah reflections via SharedPreferences | Implemented, but currently unencrypted | Port only after privacy decision; prefer encrypted database and export controls |
| Daily-plan integration | Current reader can open Quran tasks and send selected ayat to Azkar | Azkar-specific coupling | Replace with standalone reading plan; keep optional deep-link/share contract only |
| Widgets/notifications | Existing app has Azkar widget/prayer notification system; Quran-related daily-plan reminders are coupled | Not a standalone Quran capability yet | Decide Quran-only reading reminder/widget separately; never copy prayer/adhkar services |

## 2. Existing source/content repositories

### Current app source (`main`)
146 Quran-related path matches in the repository tree, including reader, QVP, domain models, stores, download workers, tests, source audits and design specs. Relevant roots:
- `androidApp/src/main/java/ai/bfb/azkar/QuranReaderScreen.kt`
- `androidApp/src/main/java/ai/bfb/azkar/quranws/`
- `androidApp/src/main/java/ai/bfb/azkar/data/quran/`
- `androidApp/src/main/java/ai/bfb/azkar/data/quranws/`
- `core-domain/src/main/kotlin/ai/bfb/azkar/domain/quran/`
- `docs/quran/`, `docs/design/MUSHAF_VISUAL_SYSTEM_V1.md`, and `docs/rebuild/QURAN_READER_REDESIGN_SPEC_2026-12-15.md`

### Content branch (`quran-content`)
Current branch head inspected: `2b672955af9187e818331e2c0f3962a601bfc3b8`. It contains:
- signed catalog files (`catalog.json`, signature and SHA file);
- verified 604-page Madinah QVP archive reference;
- Quranics V5 word-meaning package + audit report;
- Al-Muyassar QuranEnc package + report;
- Quranpedia packages for Al-Baghawi, Al-Sa'di, Al-Tabari and Ibn Kathir Dar al-Kutub;
- `tafsir-catalog.json` with per-edition source IDs, edition/publisher, versions, coverage, sizes and SHA-256 values.

The branch contains binary package artifacts, but this pass did not download and recompute every archive digest from the binary bytes. Do not treat catalog metadata alone as a completed binary integrity audit.

### Important data findings
- Quranics V5 report: 6,236 Quran ayahs; 6,232 aligned ayahs; 77,383 aligned word positions; 76,524 Arabic glosses; 17,769 selected rare-word highlights; zero index/text failures; four segmentation-exception ayahs and two orthographic-exception words deliberately skipped.
- Al-Baghawi, Al-Sa'di and Al-Tabari catalog records claim 6,236/6,236 ayahs and 100% coverage.
- Ibn Kathir Dar al-Kutub package #331 catalog record claims 6,236/6,236; a different Quranpedia book #136 is not the same edition and an older dump report recorded only 6,057 entries. Keep editions distinct.
- Al-Muyassar report: QuranEnc edition 1.0.1, 6,236 entries, original text and footnotes preserved.
- Quranpedia's dump page now lists more than tafsir: meanings, morphology, syntax/i'rab, asbab al-nuzul, similar verses, topics, qira'at, nasikh/mansukh, waqf/ibtida, notes/reflections, translations, fatwas, reciter index and a large tafsir-book catalog. Every individual resource/book still requires its own source/license/edition review.

## 3. External extensions with strong product value

| Extension | Potential capability | Integration boundary |
|---|---|---|
| Quranpedia current dumps/API | 147+ tafsir books, meanings, grammar/i'rab, asbab, similar ayat, topics, qira'at, waqf, reflection notes, translations and surah metadata | In-app use and downloadable-database redistribution have different attribution rules; preserve each file's LICENSE/version and audit each book |
| MP3Quran API v4 | Reciter/riwayah catalog, audio, ayah timings, word timings, letter timings and phoneme timings (beta) | API docs state it is UNLICENSED; treat as an API service, not an audio redistribution license. Validate each final audio host and provider terms |
| Quran Foundation Content Sync | Canonical Quran core, Mushafs, tafsirs, translations, word-by-word resources, recitations and chapter content | Only permitted offline-copy path for resources available through Content Sync; sync at least every 7 days when online; requires registered credentials and secure backend relay; never embed client secret |
| QUL (Tarteel) | Broad downloadable corpus of Quran resources and tooling | Resource-by-resource license and provenance review; QUL is a resource library, not a blanket redistribution license |
| KFGQPC official digital Mushaf | Official Hafs digital page/font/artwork sources | Preserve exact source package, terms and notices; do not modify protected font assets without permission |
| QuranEnc | Specific tafsir/translation editions and API | Edition-specific rights, attribution, version and update policy |

## 4. Audit contradictions and blockers

1. Some older docs state that tafsir/word packages are absent or unapproved. Current `main` source has Quranpedia and Al-Muyassar download/install paths, and `quran-content` contains corresponding package files. Reconcile documentation with actual code and artifacts; do not rely on stale prose.
2. The signed `catalog.json` inspected on `quran-content` is version 1.2 generated 2026-12-09 and currently lists the Quran text and Madinah page packages. The tafsir catalog is a separate manifest generated 2026-12-25. Standalone needs a unified versioned catalog model without confusing these two trust domains.
3. Quran Foundation Content Sync is the compliant route for any resource it makes available; its seven-day update obligation and backend credential requirement must be designed before adding offline copies from that provider.
4. MP3Quran API docs are marked UNLICENSED. Availability of a streaming URL or API response does not by itself grant the right to redistribute audio binaries. Keep audio user-requested/private and verify provider terms.
5. Current reflections use unencrypted SharedPreferences. Standalone should not repeat that design without an explicit privacy/encryption decision.
6. Page-stage magnification, gesture interactions, visual viewport utilization, crash behavior, and phone/tablet acceptance are not proven by source inspection or CI alone.
7. Current Azkar reader still contains direct Daily Plan callbacks and an action to add selected verses to Azkar. These must be removed/replaced in the standalone product, not copied as dependencies.
8. Current code includes duplicate reader/study UI sections and historical compatibility paths; port the smallest verified canonical implementation rather than blindly copying the whole file.

## 5. Next audit tasks (Gate 0 remains open)

- [ ] Inspect every Quran-related source file, helper, resource, test and worker for transitive Azkar dependencies.
- [ ] Reproduce all 6,236 ayah mappings against the selected KFGQPC/Quran.ws source; compare page, juz, hizb and word identity separately.
- [ ] Download each content archive in a permitted environment; recompute outer and inner hashes; inspect license files and exact coverage.
- [ ] Audit MP3Quran v4 API schema, redirects, clip endpoints, word/letter timing reliability and audio rights.
- [ ] Build a provider matrix for Quranpedia, QUL, Quran Foundation, QuranEnc, MP3Quran and KFGQPC.
- [ ] Create component-level copy/adapt/rebuild mapping and an independent Gradle/module architecture.
- [ ] Record every discovered feature's acceptance test and current evidence.

## 6. Decision after Pass 1

The current Azkar Mushaf is a substantial feature base, not just a page reader. It already contains native Mushaf rendering, two reader modes, reading navigation, study, offline tafsir/word data installation, tajweed layers, sharing, notes, and a sophisticated recitation library. The standalone app should preserve those capabilities while replacing Azkar-only integration and adding word-synchronized recitation plus the broader Quranpedia/QUL study resources where rights and data integrity permit.

**Gate 0 is not complete. No source code has been copied and no APK/device acceptance is claimed.**
