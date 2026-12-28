# Gate 0 — Quran Content Package Audit (Pass 4)

## Scope and source identity
- Work branch: `standalone-quran-app`.
- Existing content source: `quran-content` at `2b672955af9187e818331e2c0f3962a601bfc3b8`.
- This pass used the original four ZIP archives already stored in that source branch. No archive was regenerated, repacked, replaced or copied into a parallel source.
- Each archive was retrieved in base64 form from the repository file API, decoded to its original bytes, and checked for exact byte length and SHA-256 over the complete byte sequence. The SHA implementation was checked against the standard SHA-256 `abc` test vector before hashing the archives.

## Four Quranpedia tafsir archives — outer-byte verification
| Package | Exact bytes | Catalog SHA-256 | Result |
|---|---:|---|---|
| Al-Baghawi | 4,432,901 | `93a44ae788a9124e49190fa6cb056c3c762e37471e2ce1e6dd84da4cba8ee214` | Match |
| Al-Sa'di | 3,681,092 | `147fdba757c6efaf1c28f5fc5a91e7a3a201b48cef68a80967f023f9e0e4e5da` | Match |
| Al-Tabari | 9,724,577 | `38e29d2b8c38b23339c005c9c5c65ef7663afd3dc4f94230822463abd55c0971` | Match |
| Ibn Kathir — Dar al-Kutub | 11,238,810 | `0f9bce38ecf0f08c127f60d78214caf7313a4c8975db58f58d52f7580015379a` | Match |

All four byte counts and outer SHA-256 values match the existing `quran-content/tafsir-catalog.json` declarations exactly. This confirms that the catalog pins and the current worker constants identify the same existing archive bytes.

## Exact-head CI
- Standalone work branch head: `2fe5d1296acfa0581f379096e87415ff9b4e7c93`.
- Workflow run #7255 / `52353109577`: success.
- Passed: Kotlin/unit tests, Kotlin compilation, Android instrumentation test source compilation, and debug/release lint.
- Instrumentation tests were compiled only; no emulator execution occurred.
- No APK was produced. `main` was not modified.

## What this proves — and what it does not
1. The four original source archives are byte-for-byte consistent with their published outer size/SHA-256 pins.
2. The corrected worker pin constants and downloader regression tests pass the current branch's CI verification.
3. This does not yet validate each archive's inner manifest, per-surah checksums, aggregate content digest, source-book provenance, or the authenticity of the catalog signature.
4. It does not establish publisher redistribution rights. Each edition remains gated until the relevant rights and attribution are verified.
5. It does not certify the QVP/QVL 604-page package, Tanzil text, Quranics word meanings, audio sources, viewport behavior, or device acceptance.

## Remaining Gate 0 tasks
- [ ] Verify the catalog signature with the pinned public key and production verifier.
- [ ] Extract each existing archive and independently compare inner manifest, all 114 surah payload hashes/byte counts, ayah keys/counts, and aggregate content digest.
- [ ] Verify publisher/source redistribution and attribution rights for every tafsir edition; do not enable a blocked edition on coverage evidence alone.
- [ ] Verify the Al-Muyassar package bytes and reuse terms.
- [ ] Verify active Quran text, 604-page QVP/QVL inventory, Tajweed and word-meaning package bytes/signatures against the exact active edition.
- [ ] Complete full source/resource/preference/worker/lifecycle closure, migration tests, and phone/MatePad geometry and device acceptance.

Gate 0 remains open. No APK, emulator, physical-device test, or merge to `main` was performed.


## Official Quranpedia usage-policy review
- The official Quranpedia API policy says personal, commercial, open-source and closed-source projects may use the service/content, except use against Islam. It states attribution is optional inside apps, but required when republishing the data itself as a downloadable database/dataset; it directs consumers to official versioned data files rather than scraping. Policy: https://quranpedia.net/api-docs (Usage policy section).
- The inspected archives identify Quranpedia as source and embed the declared official dump policy/license text; the validator checks these declarations and attribution text against each inner manifest.
- Current intended use is offline content inside the Quran app, not publication of a standalone downloadable dataset. Under the published policy, app attribution is optional; retaining visible source/version attribution is still recommended. Do not expose the ZIPs as independent public datasets without the required source link and version attribution.
- The official dumps page notes content is corrected over time and points to its changes endpoint. Keep this snapshot pinned for reproducibility; future content refreshes must be explicit, versioned and revalidated rather than silently following a moving branch.
- This policy review is about Quranpedia's official dataset terms; it does not authorize unrelated assets or third-party packages outside that dataset.
