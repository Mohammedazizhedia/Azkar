## Preferred integration source — Quran Foundation Content Sync (2026-12-15)

- Official documentation: https://api-docs.quran.com/docs/tutorials/content-sync/getting-started/ and https://api-docs.quran.com/docs/tutorials/fonts/font-rendering/.
- Content Sync supports `quran_core`, `tafsirs`, `translations`, and other Quran resources. The `quran_core:1` snapshot includes canonical Uthmani text and word-level `text_uthmani_tajweed`; the font-rendering guide documents nested Tajweed rule markup and QCF V4 Tajweed page rendering (`code_v2` with Mushaf 19).
- This is the preferred technical path for a single verified source of Quran text + Tajweed + tafsir, with offline local storage and publisher version tracking. Content Sync requires app registration/credentials and must be refreshed at least every seven days when connectivity permits; no app credentials or local sync implementation are currently present in this repository.
- Implementation gate: obtain/register the app credentials through Quran Foundation Developer Console, implement authenticated sync + encrypted/atomic local snapshots + version/checksum verification + offline reader, preserve exact source text, and comply with content/source terms. Do not embed private credentials in the APK.
- QuranEnc remains a secondary candidate for specific tafsir editions because its API exposes Arabic tafsir listing/sura/ayah/range endpoints, but the exact offline redistribution permission and package format must be confirmed before caching/republication.

---

# Quran, Tafsir, and Recitation Data Governance

Last reviewed: 2026-12-04

## Quran text target

- Reading: Hafs 'an Asim.
- Script: Uthmani, exact source string preserved.
- Candidate text source: Tanzil Project Quran Text, Uthmani, version 1.1.
- Official download page: https://tanzil.net/download/
- License terms: https://tanzil.net/docs/text_license
- The published terms permit verbatim redistribution with source attribution and a link to Tanzil; changing the text is not permitted. Preserve the copyright/license notice in the package and app credits.
- Do not normalize, autocorrect, remove marks, or alter verse text for search, display, export, or rendering. A separate search-only normalized index is allowed and must never replace the display string.
- Every package must include source, version, license, SHA-256, riwaya, script, 114-surah/6236-ayah completeness metadata, and integrity verification before display.
- Colored tajweed requires a separately sourced and licensed rule/segment dataset. Do not infer tajweed colors from guessed character ranges. The UI must include a legend and an off switch.
- Page-faithful Madinah Mushaf rendering requires the selected licensed page images/font/layout assets and verified page/ayah mapping. Do not claim page-perfect rendering until that asset set is integrated and checked.

## Tafsir packages

Required selectable Arabic editions:
1. Tafsir Ibn Kathir.
2. Tafsir al-Tabari.
3. Tafsir al-Sa'di.
4. Tafsir al-Muyassar (optional).

Each edition is a separate optional downloadable package, with author/editor/publisher, edition/version, source URL, exact license and redistribution terms, SHA-256, language, and attribution. Render in a Bottom Sheet from the selected ayah. Keep source wording verbatim unless the edition license explicitly permits adaptation. Do not bundle or redistribute an edition until its exact source and license have been verified; a book being old or widely available does not itself prove the digital edition is public domain.

## Recitation

- Offline recitation and offline Adhan are product requirements.
- Each reciter/audio edition requires explicit redistribution rights, source attribution, file-level checksums, and an optional download manager.
- Do not bundle recordings based only on streaming availability or a generic API permission.

## Implementation boundary

Current Android code includes a provenance-checked offline package importer, a Quran reader shell, page/surah navigation, ayah sharing, source-attributed word-meaning contracts, offline Arabic text search, recent-search history, and local ayah bookmarks. No complete Quran text, official Madinah page artwork/font, tajweed dataset, tafsir corpus, or recitation audio is bundled. The importer accepts a user-selected ZIP package, but no approved publisher package is shipped with the app. The reader must remain explicit about missing resources; this document is a data-governance gate, not a claim that the Mushaf is complete.

## Word-level meanings and difficult-word glossary — source gate
- Candidate provider for Arabic word-level meaning data: Quranic Universal Library (QUL) / Tarteel. QUL states that resources may have different rights and that each resource's own licensing must be checked; a general statement that QUL data can be used in commercial projects is not a blanket license for every resource.
- Before importing any Arabic gloss/word-meaning dataset, pin the exact QUL resource ID, language, author/publisher, version, source checksum, redistribution terms, and required attribution. Keep the source wording and its meaning type (lexical gloss, contextual meaning, or explanatory note) distinct.
- Quranic Arabic Corpus morphology is a separate candidate only for linguistic annotations. Its FAQ describes GNU GPL terms and non-commercial research use; do not include it in a distributable commercial app without written permission/compatible licensing review.
- Do not synthesize an Arabic word meaning from an English gloss or machine translation and present it as a verified tafsir. If no vetted Arabic source is available, show no gloss rather than a guessed meaning.
- Word-level spans must be validated against the exact source ayah string. The app's visual "difficult word" flag is editorial metadata, not a claim that the word is objectively difficult for every reader.


## Madinah Mushaf page assets and fonts
- The King Fahd Complex's official technical guide describes a complete digital Madinah Mushaf made available as Illustrator artwork, PDF, high-quality images, and TrueType font, and states broad permission for personal/commercial software and publishing uses. The exact downloaded package and its accompanying usage notice must still be retained and checked before bundling.
- Official reference: https://qurancomplex.gov.sa/wp-content/uploads/isdarat/booklets/complextechguide.pdf (see the section on providing a digital copy for public use).
- KFGQPC font EULAs may prohibit modification or alteration of the font software. Bundle the original font file unmodified with its exact license notice; do not subset, convert, rename, or modify it unless the specific license explicitly allows that operation.
- Prefer official page images or the official page/font data package for faithful page rendering. Tanzil Uthmani text and page metadata can support searchable verse content and page mapping, but text alone is not a substitute for page artwork or a page-faithful font/layout package.


## Official Madinah Mushaf digital assets — rights evidence update (2026-12-04)
- Official King Fahd Complex page for **Madinah Mushaf for Printing** documents the complete Hafs digital edition as high-quality vector files and states that the digital copy may be used free of charge for personal/individual businesses, government and private institutions, paper printing, desktop publishing, media, websites, computer programs, and similar uses inside and outside Saudi Arabia. The restriction concerns physical Mushaf printing inside the Kingdom for commercial sale / commercial import, not ordinary app display or digital sharing.
- Official source: https://qurancomplex.gov.sa/mushaf-printing
- Official digital edition portal: https://dm.qurancomplex.gov.sa/
- Official technical guide describes the public digital Mushaf formats as PDF, Illustrator vectors, TrueType font, and high-quality images, and states the Hafs Madinah Mushaf is available for general use. Reference: https://qurancomplex.gov.sa/wp-content/uploads/isdarat/booklets/complextechguide.pdf
- Official Hafs computer-font page lists version 3.0 ZIP, 827.3 KB, SHA-256 `DB6329E457B912E012160EC1EAA5CF15BD2116F47EA0F466A6C8951EA5F95C29`: https://qurancomplex.gov.sa/fonts/hafs
- Official Madinah desktop-publishing package page lists version 3.16, 134.6 MB, SHA-256 `16E7DC5E91C6118F9FCEB87244862AFAC2A616ADC6472ADAC84E2836AC39E28A`: https://qurancomplex.gov.sa/mushaf-computer-publishing
- Implementation decision: use the official Hafs Madinah source assets for page-faithful display once the exact downloadable page/font files are acquired and their embedded notices/technical terms are preserved. Do not redistribute the Windows application installer as an Android asset. Prefer the official Unicode Hafs font or official page images; do not convert/subset/rename any font unless the exact font terms allow it.
- The official source route and general digital-use permission are now identified, but the actual binary asset package has not yet been downloaded, fingerprint-verified, integrated, or tested in Android. No claim of bundled Madinah pages/font is made.


## Additional official digital edition evidence — 2026-12-04
- The current official KFGQPC Mushaf-printing page lists a Hafs digital vector edition (AI) at 423.3 MB with SHA-256 `C2FA8D93A7C4F689B58EB32756E1AE56CD1B7CE4826F63E09723BE8B092224FB`. This is a separate release listing from the desktop-publishing installer and the smaller Unicode font; do not mix their checksums or package identities.
- Official digital portal `https://dm.qurancomplex.gov.sa/` separately lists a Hafs digital edition and its own displayed checksum. The exact download binary and checksum must be matched before selecting a package.
- The official technical guide also documents the separate Publications Images service (`http://publications-img.qurancomplex.gov.sa`), which historically contains complete Hafs Mushaf page images in five sizes, plus 29 translations and the Tafsir al-Muyassar publication. No stable public API or current downloadable package manifest was confirmed for that image service in this checkpoint.
- Current decision: retain the official AI/vector source as the rights-cleared reference; do not bundle the 423.3 MB source or claim page images have been installed. A device-appropriate Android page asset package and a verifiable word-hit map are still required for the exact page-and-word interaction requested.


## Official Hafs Unicode font listing — 2026-12-04
- The current KFGQPC Hafs font page lists version 3.0 as a ZIP of 827.3 KB, with SHA-256 `DB6329E457B912E012160EC1EAA5CF15BD2116F47EA0F466A6C8951EA5F95C29`. The page says the font is set according to the Madinah Uthmani script and includes a digitally certified Word document containing the complete Quran text.
- The separate digital-vector page at `https://dm.qurancomplex.gov.sa/` currently displays SHA-256 `280C5D71CA16AAEEB3A343BE1B92C76FA6DF71D0671E202C026FDE12402D9EEF` for its Hafs vector download; the official main-site printing page separately displays `C2FA8D93A7C4F689B58EB32756E1AE56CD1B7CE4826F63E09723BE8B092224FB` for its 423.3 MB AI release. These are distinct release listings and must never be treated as the same binary.
- The technical guide describes 604 page-specific font files and a separate 16-font form, in addition to verse-per-file extraction. This may be a more practical route to preserving the familiar page layout than shipping 604 large raster images, but exact Android redistribution terms, file availability, page mapping, and word hit-testing metadata must be verified before integration.
- No official font or vector binary has been bundled in the app yet. The above values are source references for a later exact download/checksum verification, not proof that a binary has been acquired.


## Quran Foundation Content Sync — offline architecture and rights gate (reviewed 2026-12-05)
- Official developer terms: https://api-docs.quran.com/legal/developer-terms/
- Official Content Sync guide: https://api-docs.quran.com/docs/tutorials/content-sync/getting-started/
- Quran Foundation Content Sync publishes offline-sync resources for Quran core, public Mushaf layouts, translations, word-by-word resources, tafsir editions, recitations, and related content.
- If a resource is available through Content Sync, that is the only permitted path for obtaining and maintaining its offline copy. The app must apply changes and sync at least every 7 days when connectivity permits; after an outage it must sync promptly when connectivity returns.
- Quran Foundation content/raw API data may not be sold, sublicensed, or offered as a separate dataset/package/download. It may be presented inside the Azkar app under the Developer Terms. Do not put this content in the public source repository or a separately downloadable content ZIP.
- Mushaf snapshots provide metadata, page mappings, and positioned words; font files and page images are separate assets. The terms permit font/Mushaf image files to be cached or bundled only as an integrated part of the app, with an active Developer Console account and accessible attribution.
- API client secrets must remain on a controlled backend; do not embed a client secret in Android APK or repository. A secure backend/content-sync adapter is a prerequisite for a compliant Quran Foundation offline-sync integration.
- User-requested recitation downloads may remain in the app's private device storage for offline playback under the Developer Terms, with Quran Foundation and reciter attribution, current sync metadata, deletion/update handling, and no export of raw files.
- Architecture decision: keep the existing user-selected Tanzil ZIP importer as a distinct verbatim-copy path with its own license notice. Do not use that importer to package Quran Foundation API content. For the full live-maintained offline experience, implement a separate authenticated Content Sync client backed by a secure service, with local encrypted/versioned snapshots and a 7-day sync scheduler.


## Verified Arabic tafsir redistribution sources — 2026-12-16

This review distinguishes (a) a source that explicitly permits an offline downloadable package inside Azkar, (b) an API intended for live in-app display/sync, and (c) repositories whose licence applies only to selected editions. A general “publicly downloadable” label is not treated as permission.

### 1. Preferred offline corpus candidate — Tafsir Center for Quranic Studies

- Dataset: https://huggingface.co/datasets/tafsircenter/tafsir-mcp-data
- Pinned revision reviewed: `dbbfa77518a724a10e72d8d7fd48d2d36a50fa9e` (do not use a moving `main` reference in a release build).
- File: `quran.db`, SQLite; dataset card reports about 234 MB and 6,236 ayahs. The README lists Arabic tafsir works including al-Tabari, Ibn Kathir, al-Baghawi, al-Sa'di, al-Muyassar and al-Mukhtasar.
- Dataset card declares CC BY 4.0 and explicitly allows commercial use, sharing and adaptation with attribution to **Tafsir Center for Quranic Studies**: https://tafsir.net.
- Important per-edition check: the companion edition-level licence register at https://huggingface.co/datasets/nassimjp/quran-tafsir/blob/main/LICENSES.md is more specific than a single dataset badge:
  - Arabic Ibn Kathir: marked `public-domain` (underlying classical work); source attribution and provenance are still required.
  - Arabic al-Tabari: marked `public-domain` (underlying classical work); source attribution and provenance are still required.
  - Arabic al-Sa'di: marked `CC-BY-4.0`, digital text credited to Tafsir Center for Quranic Studies.
  - Arabic al-Muyassar: marked `CC-BY-4.0`, digital text credited to Tafsir Center for Quranic Studies.
- Release rule: use only the exact pinned dataset revision and the exact edition-level terms above; preserve each edition's author/source/version/attribution. Do not assume every other tafsir in the mixed corpus inherits CC BY 4.0. Before packaging, inspect the SQLite schema and rows, confirm complete verse coverage and text integrity, and create separate per-edition packages/manifests with SHA-256. Retain the original dataset licence and provenance files with the build record.

### 2. Official downloadable dumps — Quranpedia / OsoulCenter

- Official dumps: https://api.quranpedia.net/dumps?lang=en
- Official API: https://api.quranpedia.net/v1
- Latest reviewed dump page: version `2026-12-12`; individual tafsir books are provided as versioned `.json.gz` files with SHA-256 checksums.
- The official Quranpedia data licence (version 2026-12-12) expressly permits use inside apps and permits republishing all or part of the data as a downloadable database/dataset if the publisher credits **Quranpedia.net**, links to it, and states the dump version. It says classical tafsir works in its data are shared heritage, while translations and contemporary works remain the intellectual property of their respective rights holders.
- The dump is actively corrected. Publishers must keep copies current using the changes endpoint and must remove books withdrawn for copyright reasons. The 2026-12-12 page lists books removed on 2026-11-30; never use a removed book ID from an older dump.
- Useful candidates listed by the official dump include al-Tabari `جامع البيان في تأويل آي القرآن` (book ID 4, 9.6 MB), and multiple editions of `التفسير الميسر`. The Sa'di work appears as `تيسير الكريم الرحمن` (ID 3), but because the licence expressly reserves contemporary works to their rights holders, do not package it from this dump without separate confirmation of the digital edition's rights.
- The official live API is free for apps and does not require authentication, but its policy prohibits bulk scraping/mirroring; limits are 120 requests/minute and 10,000/day. Use it live within the app or use the official versioned dumps—never crawl the API to build a replacement corpus.
- Before adopting any Quranpedia book, verify its exact edition metadata and current removal status in the same version's books index. Retain the dump version, file SHA-256, attribution and changes-sync checkpoint.

### 3. Quran Foundation Content Sync — live/offline sync inside the app, not a distributable corpus

- Developer terms: https://api-docs.quran.foundation/legal/developer-terms/
- Content Sync supports `tafsirs` resources and local offline snapshots. For resources available through Content Sync, this is the only permitted way to obtain and maintain offline copies; sync at least every seven days when connectivity permits.
- The Developer Terms expressly prohibit selling, sublicensing or redistributing Quran Foundation content/raw API data as a standalone dataset, feed, API or downloadable package. A private backend serving the app's end-user experience is allowed under the terms, subject to ongoing sync requirements.
- Therefore this is a valid path for a connected in-app experience with compliant Content Sync, but it is **not** the source for Azkar's independently downloadable tafsir package. Do not take ordinary API responses and bundle them offline.

### 4. Sources not approved as blanket licences

- QuranEnc: edition-specific sources may be useful, but do not assume its API availability grants offline redistribution. Obtain and archive the exact current terms/permission for each Arabic edition before creating a downloadable package.
- OpenITI releases: some works are under `CC-BY-NC-SA-4.0`; that is non-commercial and share-alike. Do not include those editions in a commercial/freemium distribution unless the applicable terms and intended use are confirmed compatible.
- Generic mirrors, scraped Shamela text, random GitHub JSON, or an author's death date alone are not sufficient evidence of the digitized edition's rights.

### Implementation recommendation

1. Start with a minimal offline Arabic set from the pinned Tafsir Center database: al-Sa'di and al-Muyassar under CC BY 4.0, plus Ibn Kathir and al-Tabari only after the edition-level public-domain provenance is carried into each package. This gives the app a clearly attributed, verifiable starting corpus.
2. Keep the source data separate per edition. Do not ship the full 234 MB database if only selected tafsirs are needed.
3. Build one signed `tafsir` package per edition with source URL, pinned source revision, author/editor, edition, licence identifier and URL, required attribution, language, 6,236-ayah coverage report, exact-text validation, archive SHA-256, and package version.
4. Keep an update/removal check for the source. For Quranpedia, consume its official changes feed and honour removals; for the pinned Tafsir Center dataset, monitor new revisions and re-verify licence metadata before updating.
5. Keep Quran Foundation Content Sync as a separate optional live-sync route; do not mix its content into the redistributable offline package.
6. No corpus is approved for release until its actual SQLite/JSON content, completeness, verse mapping, and exact edition-level rights are independently checked in the repository pipeline.

### Research references

- Quranpedia official data licence: https://api.quranpedia.net/dumps/LICENSE.md
- Quranpedia official dumps and book index: https://api.quranpedia.net/dumps?lang=en
- Quranpedia API usage policy: https://api.quranpedia.net/
- Tafsir Center dataset and schema notes: https://huggingface.co/datasets/tafsircenter/tafsir-mcp-data/tree/dbbfa77518a724a10e72d8d7fd48d2d36a50fa9e
- Edition-level rights register: https://huggingface.co/datasets/nassimjp/quran-tafsir/blob/main/LICENSES.md
- Quran Foundation developer terms: https://api-docs.quran.foundation/legal/developer-terms/
