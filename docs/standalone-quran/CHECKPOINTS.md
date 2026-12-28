

## C17 — Existing Quranpedia archive bytes and exact-head CI verified (2026-12-28)
- [x] Retrieved the original four ZIP archives from `quran-content` at `2b672955af9187e818331e2c0f3962a601bfc3b8`; no content was regenerated or replaced.
- [x] Independently verified exact byte sizes and outer SHA-256 for all four files against `tafsir-catalog.json`; all four matched.
- [x] Run #7255 / `52353109577` passed on exact head `2fe5d1296acfa0581f379096e87415ff9b4e7c93` for Kotlin/unit tests, Android-test compilation, Kotlin compilation and debug/release lint.
- [x] The Android instrumentation test sources compiled; instrumentation execution was skipped (no emulator).
- [ ] Validate inner archive manifest/content hashes and catalog signature.
- [ ] Complete publisher rights/attribution review and all remaining Gate 0 dependency, storage, lifecycle and device checks.
- No APK, emulator/device test, or change to `main`.


## C18 — Inner tafsir archive validation added (2026-12-28)
- [x] Added a read-only Python validator for original Quranpedia ZIPs and their outer/inner hashes, manifests, 114 surah payloads, ayah coverage and aggregate content digest.
- [x] CI now checks out the pinned `quran-content` source branch read-only and runs the validator before Android verification.
- [ ] Await CI for this exact change; prior #7255 success predates the validator and workflow edit.
- [ ] Catalog signature, rights/attribution, remaining Quran source closure and device acceptance remain open.
- No APK, emulator, device test or main-branch change.


## C19 — Signed Quran catalog verification added (2026-12-28)
- [x] Added SHA-256 sidecar and Ed25519 signature validation using the pinned client public key.
- [x] Pinned source checkout to exact content commit `2b672955af9187e818331e2c0f3962a601bfc3b8`.
- [x] Kept tafsir catalog clearly separate: its package manifests/content are validated, but it is not claimed to be covered by `catalog.json.sig`.
- [ ] CI verification of this latest change pending.


## C20 — CI #7288 passed; forced QVP/Tanzil verification queued (2026-12-28)
- [x] CI #7288 / `52356461140`: signed catalog + four Quranpedia archives; Quran.ws Tajweed payload/Hafs fingerprint; JVM/unit tests; Android test compilation; Kotlin debug/release compilation; debug/release lint.
- [ ] Current standalone workflow forces QVP page-package and Tanzil offline-package validation; this `[verify]` commit triggers that full source path without APK or emulator.
- Instrumentation execution, APK generation, device testing and merge to `main` remain off.
