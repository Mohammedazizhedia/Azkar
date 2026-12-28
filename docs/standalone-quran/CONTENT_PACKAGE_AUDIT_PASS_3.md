# Gate 0 — Quran Content Package Audit (Pass 3)

## Audited refs
- Quran work branch: `standalone-quran-app`.
- Content source branch: `quran-content` at `2b672955af9187e818331e2c0f3962a601bfc3b8`.
- This is a metadata/report inspection. Binary ZIP/TAR.GZ bytes were not downloaded or re-hashed in this pass.

## Signed Quran catalog metadata
`catalog.json` reports schema 1, catalog version 1.2, generated 2026-12-09:
- Tanzil Hafs Uthmani text package: 308,299 bytes; SHA-256 `67d5adde8a237c0a1b9dbaa7e34e55402e668d9507c1215d38914aeb0ffe320b`; CC BY 3.0; Hafs 'an Asim.
- Quran.ws/KFGQPC Madinah pages: release `data-v0.7.0`; 51,834,293 bytes; SHA-256 `ea87660242ebdbffa9aad5013d4b055536df60f4472f9630dd196bc5cd9e0a04`; catalog label says Quran.ws CC BY 4.0 data plus separate KFGQPC artwork terms.
- Separate `catalog.json.sha256` and `catalog.json.sig` exist. This pass did not cryptographically verify the signature or recompute package hashes from binary bytes.

## Word-meaning package report
`quranics-hafs-word-meanings-v5.report.json` reports:
- 6,236 Quran ayahs; 130,030 segmentation rows; 77,429 distinct word keys.
- 6,232 aligned ayahs; 77,383 aligned word positions; 76,524 Arabic glosses; 17,769 rare-word highlights.
- Four segmentation-exception ayahs intentionally skipped: 2:181, 8:6, 13:37, 37:130.
- Two orthographic word exceptions intentionally skipped: 12:39:1 and 12:41:1.
- Zero index failures and zero text failures in the report.
- Generated ZIP: 889,638 bytes; SHA-256 `4eeb3f8fd8457e83bd669c981d4c52d67db098f924a473b17d7038e83c63d748`.
- Report states CC BY 4.0 for Arabic glosses only; GPL morphology fields are excluded. Do not accidentally redistribute excluded morphology data or imply the whole upstream dataset shares one license.

## Tafsir packages in separate manifest
`tafsir-catalog.json` (manifest 2026-12-25) lists four Quranpedia editions with 6,236/6,236 ayah coverage claimed:
- Al-Baghawi, Dar Taybah, 4th edition; archive 4,432,901 bytes; SHA-256 `93a44ae788a9124e49190fa6cb056c3c762e37471e2ce1e6dd84da4cba8ee214`.
- Al-Sa'di, Al-Resalah, 1st edition (1420 AH/2000); archive 3,681,092 bytes; SHA-256 `147fdba757c6efaf1c28f5fc5a91e7a3a201b48cef68a80967f023f9e0e4e5da`.
- Al-Tabari, Al-Resalah, 1st edition (1420 AH/2000); archive 9,724,577 bytes; SHA-256 `38e29d2b8c38b23339c005c9c5c65ef7663afd3dc4f94230822463abd55c0971`.
- Ibn Kathir, Dar al-Kutub al-Ilmiyyah, 1st edition (1419 AH); archive 11,238,810 bytes; SHA-256 `0f9bce38ecf0f08c127f60d78214caf7313a4c8975db58f58d52f7580015379`.
- Manifest provides source book IDs, author, publisher, edition, source dump version, coverage, archive hash and content hash. It does not itself establish redistribution rights for every publisher/edition. Keep each edition disabled until its applicable rights and attribution are verified.

## Al-Muyassar report
`tafsir-al-muyassar-v1.0.1.report.json` reports QuranEnc edition `ar_qe_arabic_moyassar`, version 1.0.1, 114 surahs and 6,236 entries; generated ZIP 582,039 bytes; SHA-256 `0cd9df4eab11564531a4b831ab9e08cd6ad78a274e2855eb52dfeb2ad7f6613f`. Report says original text/footnotes are preserved and points to QuranEnc reuse terms. Terms and binary digest still require independent verification.

## Gate 0 conclusions
1. Content source branch and its manifests/reports are identifiable and pinned.
2. Quran text and Madinah page package have explicit source/version/hash metadata; actual archive bytes still need independent digest/manifest validation.
3. Word meanings have detailed alignment evidence with documented exclusions; do not claim all 6,236 ayahs have word gloss alignment.
4. Four tafsir package manifests claim full ayah coverage, but publisher/license rights are not established by those coverage fields.
5. A catalog signature file exists but signature verification must be executed with the pinned public key and exact canonical bytes.
6. No package should be advertised as available/offline/redistributable solely because a manifest entry exists.

## Remaining evidence tasks
- [ ] Obtain binary package bytes in an authorized CI/runtime and recompute every outer SHA-256 and inner manifest hash.
- [ ] Verify the catalog signature against the pinned public key using the production verifier.
- [ ] Verify actual 604-page QVP/QVL inventory and all sidecar identities in exact active package.
- [ ] Verify each tafsir edition's reuse/redistribution rights and attribution terms from its source/publisher.
- [ ] Verify Al-Muyassar terms and package hashes.
- [ ] Re-run Quranics package verification from the archive bytes and compare report to active Hafs/QVP text.
- [ ] Record all approved content packages and blocked packages in one release rights matrix.
