# Multi-source Quran Download Plan — 2026-12-16

**Repository:** `Mohammedazizhedia/Azkar`  
**Target branch:** `rebuild/clean-application-2026-12-11`  
**PR:** #124 (Draft; do not merge as part of this task)  
**Baseline before this document:** `f94d3dc79479fca9e5a70a3359ad58f5c17842bc`

## Decision

Use more than one authoritative provider across the Quran download center. A second source is a verified fallback or complementary edition, not permission to merge conflicting text. Every downloadable edition is independently versioned, licensed, checksummed, attributed, and tested. Never expose a download action until the exact asset, rights, installer, and offline reader path are all verified.

Preserve the exact source text. Do not silently combine editions, infer missing text, recolor Quran glyphs, or use a source's general API availability as blanket permission to redistribute its data.

## Source matrix

| Content | Preferred source/path | Secondary source/path | Download policy / gate |
|---|---|---|---|
| Hafs Uthmani text | Tanzil Project, pinned Uthmani v1.1; verbatim package, CC BY 3.0 | Quranpedia official versioned Hafs mushaf dump; compare against canonical text before offering as an alternate source | Keep Tanzil as the current standalone `quran_text` package. Quranpedia is a separate edition candidate, never an automatic overwrite. |
| Madinah page layout | Quran.ws QVP Hafs `data-v0.7.0`, pinned archive and 604-page inventory | King Fahd Complex official Hafs digital Mushaf assets/font/vector release | QVP path already has contract, TAR.GZ worker/installer, page store and reader wiring in this branch. QVP archive CI validation is recorded; device acceptance remains open. KFGQPC assets require exact binary acquisition, checksum and font/image terms verification before packaging. |
| Arabic tafsir | Tafsir Center for Quranic Studies pinned SQLite corpus, revision `dbbfa77518a724a10e72d8d7fd48d2d36a50fa9e` | Quranpedia official versioned per-book dumps, subject to book-level rights/removal checks | Extract one edition per package. Saadi and Muyassar are the first explicit CC BY 4.0 candidates in the edition register. Tabari and Ibn Kathir require exact provenance/edition confirmation despite the classical works being public domain. Baghawi and all other works remain gated until their edition terms are confirmed. |
| Tafsir live/offline sync | Quran Foundation Content Sync `tafsirs` resources | Quranpedia live API inside the app | Content Sync is an in-app sync route only; follow its refresh requirements and do not republish raw content as standalone packages. Quranpedia API is not a bulk-mirroring route. |
| Translations | Quran Foundation Content Sync where the selected resource is offered | QuranEnc edition-specific resources; Quranpedia translation dumps where the exact work permits | Each language/translator is a separate edition. Verify current rights, version, attribution and removal/change policy. Do not infer blanket rights from provider/API availability. |
| Tajweed text/word annotations | Tafsir Center corpus candidate, subject to table/schema and row audit | Quranpedia official colored-tajweed Mushaf and ayah-service dumps | Keep Tajweed markup/word spans separate from canonical Quran text. Verify every span against the exact ayah string, define a visible legend and off switch, and do not infer colors from character offsets. |
| Word meanings, morphology, i'rab, roots | Tafsir Center corpus candidate, subject to schema/coverage audit | Quranpedia official meanings, morphology and i'rab service dumps | Keep lexical gloss, contextual meaning, morphology and grammatical analysis as distinct data types. Only enable a dataset after edition-level terms and coverage checks. |
| Qira'at metadata | Tafsir Center corpus candidate | Quranpedia official qira'at service / riwayah-specific Mushaf dumps | Optional advanced download, kept separate from the selected Hafs reading. No mixing qira'at variants into Hafs display text. |
| Asbab al-nuzool and Quran study notes | Tafsir Center corpus candidate | Quranpedia official asbab, notes, topics and similar-ayah services | Optional independently attributed datasets; preserve source references and partial-coverage indicators. |
| Recitation audio | Quran Foundation Content Sync / permitted in-app private cache | Quranpedia reciter/recitation catalogue as discovery metadata only; audio host/reciter terms must be checked separately | Audio files are not approved merely because a catalogue or streaming URL exists. Verify each reciter/recording's redistribution and offline-cache rights, checksums and attribution. |
| Official Mushaf fonts/artwork | King Fahd Complex official Hafs font/page assets | Quran.ws QVP page assets | Preserve font binaries and notices exactly; do not subset/convert/rename unless the exact asset terms permit it. Keep ornamental frame as a separate UI layer. |

## Download-center package groups

1. **Core reading:** Hafs Uthmani text; Madinah page layout.
2. **Tafsir:** Ibn Kathir, al-Tabari, al-Sa'di, al-Muyassar, al-Baghawi and any additional individually cleared edition.
3. **Languages:** each translation as a separately named language/translator edition.
4. **Reading aids:** Tajweed rules/word spans, word meanings, morphology, i'rab, roots, qira'at metadata.
5. **Study aids:** asbab al-nuzool, topics, notes, similar ayahs, page benefits.
6. **Audio:** recitations per reciter and riwayah, only after recording-level rights review.

A package group may appear in the UI only when at least one signed, supported, installable package exists. Otherwise show an honest unavailable state rather than a decorative category or dead download button.

## Mandatory per-package manifest

- Stable package ID and schema version.
- Content title, edition, language, riwayah and script (where relevant).
- Publisher/provider, exact source URL, pinned revision/release and retrieval date.
- Exact license identifier, license URL/text, required attribution and redistribution scope.
- File size, SHA-256, archive format and internal inventory.
- Coverage counts and explicit missing/partial coverage metadata.
- Compatibility range, installer type, storage namespace and update/removal policy.
- Signature over the catalog bytes and verified package identity before install.

## Closed implementation sequence

### Gate 1 — acquire and audit sources
- Retrieve the pinned Tafsir Center SQLite object, verify its immutable revision and SHA-256, inspect schema, row counts, Arabic fields, duplicate/missing ayah keys, blank text and 6,236-ayah coverage for each selected tafsir.
- If the pinned SQLite file cannot be acquired or verified, do not silently switch to a moving `main` object. Record the retrieval failure and use the official Quranpedia versioned dump for a separately verified eligible edition.
- Retrieve the Quranpedia manifest/index and the selected individual files; verify each file's embedded license/version/hash and removed-book list.
- Retrieve exact KFGQPC digital assets only from official download pages and match the binary checksum to the specific listing.

### Gate 2 — build independent packages
- Build separate packages per tafsir/translation/annotation/audio edition; do not ship one mixed SQLite corpus as a single undifferentiated license.
- Preserve original source notices and attribution in every package and in the in-app credits.
- Validate exact coverage, references, Unicode preservation, Quran text immutability and word-span alignment.
- Add package-specific decoders, installers, storage namespaces, cancellation/resume, atomic install, update and removal behavior.

### Gate 3 — integrate and verify
- Extend the signed catalog only for package types with a complete installer and reader path.
- Add tests for signature, hash mismatch, malformed archives, duplicate keys, missing verses, partial downloads, resume, cancellation, low storage, rollback, update and removal.
- Test offline reading on Huawei MatePad 2023 and an Android phone: text, page rendering, tafsir sheet, language selection, Tajweed toggle/legend, word lookup, and audio playback where licensed.
- No APK or release claim until exact-head CI and device acceptance pass.

## Current truth at this checkpoint

- The branch already contains the signed-catalog foundation, Tanzil text path, Quran.ws Madinah page worker/installer/store, and Quran page reader route. Do not recreate them.
- The branch's current signed-catalog publication state and app-side download/device acceptance must be rechecked at the exact head before calling any package live.
- The Tafsir Center SQLite schema and rows have **not** yet been audited in this work batch; no tafsir package has been generated or added to the live catalog.
- Quranpedia is a second official source for versioned Quran/tafsir/annotation data, but every contemporary book and translation still needs exact rights review; removed IDs must be excluded and change updates respected.
- Quran Foundation Content Sync is a compliant in-app sync option for its covered resources, not a source for separately redistributable ZIPs.
- No APK was built, no app identity/signing/version was changed, PR #124 remains Draft/unmerged, and `main` was not modified.

## References

- Tafsir Center dataset (pinned revision): https://huggingface.co/datasets/tafsircenter/tafsir-mcp-data/tree/dbbfa77518a724a10e72d8d7fd48d2d36a50fa9e
- Tafsir Center dataset card and CC BY 4.0 attribution: https://huggingface.co/datasets/tafsircenter/tafsir-mcp-data
- Tafsir Center edition-level license register: https://huggingface.co/datasets/nassimjp/quran-tafsir/blob/main/LICENSES.md
- Quranpedia official versioned dumps and current change/removal policy: https://api.quranpedia.net/dumps?lang=en
- Quranpedia official API policy: https://api.quranpedia.net/v1
- Quran Foundation Content Sync: https://api-docs.quran.com/docs/tutorials/content-sync/getting-started/
- Tanzil text and license: https://tanzil.net/download/ and https://tanzil.net/docs/text_license
- King Fahd Complex digital Mushaf assets: https://qurancomplex.gov.sa/mushaf-printing and https://dm.qurancomplex.gov.sa/
- Quran.ws pinned page archive: https://github.com/quran-ws/quran-engine/releases/tag/data-v0.7.0

## Source preservation checkpoint — 2026-12-16

The append-only source registry is maintained at [SOURCE_PRESERVATION_REGISTER_2026-12-16.md](SOURCE_PRESERVATION_REGISTER_2026-12-16.md). Preserve source URLs, immutable revisions, license notices, attribution, hashes, and supersession/withdrawal history there; do not silently replace or delete source records.

The official Quranpedia manifest was inspected at `https://api.quranpedia.net/dumps/manifest.json`:
- Version `2026-12-12`, generated `2026-12-12T06:00:45+00:00`.
- It lists official separate datasets for Hafs, colored Tajweed, tafsir, i'rab, asbab al-nuzul, meanings, morphology, syntax, qira'at, translations, notes, topics and other services.
- It records the provider's 2026-11-30 copyright withdrawal list. Exclude those book IDs from any new data package and honor the provider's required deletion from any stored content copy.
- A catalogue entry or API response does not by itself prove that a particular modern edition may be republished as an offline download. Inspect the exact file's license/provenance before packaging.
- No Quranpedia archive or Tafsir Center SQLite bytes were downloaded in this checkpoint. The pinned SQLite acquisition was blocked by DNS/network resolution in the current execution environment. The repository now contains a read-only audit script and manual GitHub Actions workflow to fetch the exact pinned revision, report the file hash/schema/coverage, and upload the report without retaining the database artifact.

Audit workflow: `.github/workflows/audit-tafsir-source.yml`; script: `tools/audit_tafsir_sqlite.py`. Run manually from GitHub Actions when the workflow is available on the branch. This workflow does not build an APK, modify app data, publish a catalog, or activate any download.


### Quranpedia book-level candidate clarification — 2026-12-16

The official 2026-12-12 catalogue lists:
- Al-Baghawi, *Ma'alim al-Tanzil*: ID `2`, `tafsir-book-2.json.gz` (4.3 MB).
- Al-Sa'di, *Taysir al-Karim al-Rahman*: ID `3`, `tafsir-book-3.json.gz` (3.9 MB).
- Al-Tabari, *Jami' al-Bayan*: ID `4`, `tafsir-book-4.json.gz` (9.6 MB).
- Multiple distinct Muyassar editions: IDs `32`, `2012`, and `27809`; they must not be merged or assumed to share the same rights.

The official Quranpedia license permits app use and dataset republishing with source attribution plus dump version, but expressly leaves translations and contemporary works with their authors/publishers. Accordingly, the three classical-work entries are first candidates for file-level metadata/provenance/hash/coverage audit; each Muyassar edition remains a separate publisher-rights review. No candidate is cleared for signed offline distribution yet. The exact gzip file's embedded license metadata and manifest SHA-256 must be acquired and verified; the catalogue's listed size is not a checksum.

See the append-only [source preservation register](SOURCE_PRESERVATION_REGISTER_2026-12-16.md) for exact file names, sizes, rights interpretation and audit decision. Third-party morphology/syntax licenses remain separate from Quranpedia's general dataset permission.
