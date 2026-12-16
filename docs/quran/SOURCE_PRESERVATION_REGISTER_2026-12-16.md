# Quran Source Preservation Register — 2026-12-16

**Repository:** `Mohammedazizhedia/Azkar`  
**Branch:** `rebuild/clean-application-2026-12-11`  
**PR:** #124 (Draft/open/unmerged)  
**Policy:** Preserve source identity, original URL, pinned revision/version, retrieval date, license text, attribution, checksum and supersession history. Never silently replace, rewrite, or delete a source reference. A superseded or rights-withdrawn source remains in this historical register with its status clearly marked; content whose license requires deletion must be removed from distributable/local content copies while the audit record of the source and withdrawal remains.

## Source register

| Source ID | Scope | Immutable reference / version | Rights and use | Status |
|---|---|---|---|---|
| `tanzil-hafs-uthmani-v1.1` | Canonical Hafs Uthmani text | Tanzil download and text-license pages; package version pinned in app catalog when published | Follow Tanzil text license and attribution exactly; retain source notice and exact bytes | Existing text-source path; preserve |
| `quranpedia-dumps-2026-12-12` | Hafs text, colored Tajweed Mushaf, tafsir books, i'rab, asbab al-nuzul, meanings, morphology, syntax, qira'at, topics, translations, reciters indexes and other ayah services | Official manifest: https://api.quranpedia.net/dumps/manifest.json ; dump root: https://api.quranpedia.net/dumps/ ; version `2026-12-12` | App use is allowed under the official policy; republishing data as a downloadable dataset requires attribution to Quranpedia.net and version. Follow `changes` endpoint and delete withdrawn content from data copies | Verified official manifest/version; individual package hashes and per-book rights still require acquisition/audit |
| `tafsircenter-sqlite-dbbfa775` | Arabic/English/Bengali Quran + tafsir database candidate | Dataset revision: `dbbfa77518a724a10e72d8d7fd48d2d36a50fa9e`; file: https://huggingface.co/datasets/tafsircenter/tafsir-mcp-data/resolve/dbbfa77518a724a10e72d8d7fd48d2d36a50fa9e/quran.db | Dataset card declares CC BY 4.0 and attribution to Tafsir Center. This does not automatically clear every embedded edition; check edition-level rights/provenance individually | Immutable source pinned; SQLite bytes/schema not yet downloaded/audited |
| `quran-foundation-content-sync` | In-app Quran text, translations and tafsir resources where offered | Official Content Sync documentation: https://api-docs.quran.com/docs/tutorials/content-sync/getting-started/ | Use within the provider's app/sync terms; do not repackage raw content as standalone redistributable downloads | Secondary in-app sync path; credentials/resource availability to verify |
| `quranpedia-api-live` | Live Quranpedia content lookup and incremental corrections | https://api.quranpedia.net/v1 ; changes: https://quranpedia.net/api/v1/changes | Free live app/API use under policy; do not scrape or mirror instead of official dumps | Secondary live/sync path |
| `quran-ws-qvp-data-v0.7.0` | Madinah Hafs page assets | https://github.com/quran-ws/quran-engine/releases/tag/data-v0.7.0 ; archive `quran-engine-pages-hafs-kfgqpc.tar.gz`; SHA-256 `ea87660242ebdbffa9aad5014d3b055536df60f4472f9630dd196bc5cd9e0a04` | Preserve upstream notices and exact release identity | Archive validation recorded in prior exact-head CI; device acceptance pending |
| `kfgqpc-official-digital-assets` | Official Mushaf fonts/pages/artwork and related assets | https://qurancomplex.gov.sa/mushaf-printing ; https://dm.qurancomplex.gov.sa/ | Verify exact asset-level license/redistribution terms before bundling | Secondary official-source candidate; exact files and terms not yet pinned |

## Quranpedia 2026-12-12 manifest checkpoint

Official manifest reports:
- Version: `2026-12-12`
- Generated at: `2026-12-12T06:00:45+00:00`
- Manifest: https://api.quranpedia.net/dumps/manifest.json
- License: https://api.quranpedia.net/dumps/LICENSE.md
- Change feed: https://quranpedia.net/api/v1/changes?since=2026-12-12
- Official source domains: `quranpedia.net` and `api.quranpedia.net` only.

Manifest withdrawal rule:
- On `2026-11-30`, Quranpedia withdrew book IDs for copyright reasons: `206, 284, 329, 347, 468, 521, 655, 1554, 1573, 1574, 2757, 2758, 14504, 14598, 14671, 14724, 14730, 14753, 14781, 14793, 15160, 15173, 15358, 15371, 15372, 15504, 15560, 15712, 16841, 18952, 27777, 27788, 27789, 27807`.
- Those IDs must never be included in a new package. If any local/source mirror contains their withdrawn content, remove that content from the distributable copy as required by the provider notice. Keep this historical audit record.

Official dump catalogue exposes, among other things:
- Mushaf Hafs `mushafs-1.json.gz`; colored Tajweed Mushaf `mushafs-11.json.gz`.
- Ayah service files: `tafsir.json.gz`, `e3rab.json.gz`, `asbab.json.gz`, `meanings.json.gz`, `morphology.json.gz`, `syntax.json.gz`, `qiraat.json.gz`, `topics.json.gz`, `translations.json.gz`, `notes.json.gz`, `similar.json.gz`, `nasekh.json.gz`, and others.
- One file per tafsir book; examples shown in the catalogue include Tabari book ID `4`, Sa'di book ID `3`, al-Baghawi book ID `2`, and multiple editions titled `التفسير الميسر`. A book's presence in the catalogue is not blanket permission to republish it. Check the exact file's embedded license, publisher, source and edition rights before packaging.
- The manifest/file inventory and exact SHA-256 must be captured for every acquired file; no hash is inferred from file name or size.

## Preservation and update rules

1. **Append-only source history:** new versions add a new record/checkpoint; never overwrite old revision metadata.
2. **No silent source substitution:** a fallback source is a separate edition with its own identity and reader metadata.
3. **Separate package per edition:** do not mix texts under one generic license or package ID.
4. **Rights before bytes:** no package enters the signed catalog until the exact content edition's redistribution/offline terms are approved.
5. **Hash before parse/install:** retain downloaded archive and extracted-file hashes; verify before parsing and again before installation.
6. **Provider withdrawal compliance:** keep the historical source/withdrawal record, but remove withdrawn copyrighted content from local/distributable copies where the provider requires it.
7. **Freshness tracking:** store provider version, `built_at`, last sync date and last successful changes-feed cursor. For Quranpedia, refetch only official changed resources and process its `removed` list.
8. **Source attribution in UI:** show provider, edition, version, license/attribution and source details in package information.
9. **Offline integrity:** downloaded content must remain usable offline after successful verification; update failure must not corrupt the currently installed package.
10. **No false availability:** categories and source links can be retained for future use, but a download button appears only when a signed catalog entry, verified asset, installer and offline reader path all exist.

## Acquisition audit — current attempt

- The pinned Tafsir Center dataset card and exact revision were verified through the official Hugging Face dataset page.
- An attempt to fetch `quran.db` from the pinned revision was blocked in this execution environment by DNS/network resolution failure. Therefore no SQLite file, local checksum, table inventory, verse coverage report or extracted tafsir package is claimed.
- The next valid acquisition must fetch the exact pinned URL above from a network-enabled build/CI environment, record SHA-256 and size, and then audit schema, per-edition rows, language, missing/duplicate ayah keys, blank text and coverage. Do not fall back to a moving `main` revision.
- Quranpedia's current manifest was read and version/withdrawal metadata recorded. The large individual dump assets were not downloaded in this work batch; their exact SHA-256 values must be read from the manifest and verified after acquisition.

## References

- Quranpedia official dump catalogue: https://api.quranpedia.net/dumps?lang=en
- Quranpedia official manifest: https://api.quranpedia.net/dumps/manifest.json
- Quranpedia usage policy: https://api.quranpedia.net/
- Quranpedia changes feed: https://quranpedia.net/api/v1/changes?since=2026-12-12
- Tafsir Center pinned dataset card: https://huggingface.co/datasets/tafsircenter/tafsir-mcp-data/tree/dbbfa77518a724a10e72d8d7fd48d2d36a50fa9e
- Tafsir Center edition-level license register: https://huggingface.co/datasets/nassimjp/quran-tafsir/blob/main/LICENSES.md
- Quran Foundation Content Sync: https://api-docs.quran.com/docs/tutorials/content-sync/getting-started/
- Tanzil download/license: https://tanzil.net/download/ ; https://tanzil.net/docs/text_license
- Quran.ws pinned QVP release: https://github.com/quran-ws/quran-engine/releases/tag/data-v0.7.0
- King Fahd Complex: https://qurancomplex.gov.sa/mushaf-printing ; https://dm.qurancomplex.gov.sa/
