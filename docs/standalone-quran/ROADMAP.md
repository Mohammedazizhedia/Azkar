

## Gate 0 — verified existing tafsir archives (2026-12-28)
- [x] Use the four existing archives from the pinned `quran-content` branch; no regenerated or parallel package.
- [x] Independently recompute outer SHA-256 and exact byte size for Al-Baghawi, Al-Sa'di, Al-Tabari and Ibn Kathir; all four match the source catalog.
- [x] Pass run #7255 on exact head `2fe5d1296acfa0581f379096e87415ff9b4e7c93`: JVM/unit tests, Kotlin compilation, Android-test compilation and debug/release lint.
- [ ] Verify archive inner manifest/content digests and source provenance using extracted archive bytes.
- [ ] Verify signed catalog with the production public key/verifier.
- [ ] Close publisher/edition redistribution and attribution rights before enabling distribution.
- [ ] Continue full source/resource/preference/worker/lifecycle closure and phone/MatePad geometry acceptance.
- No APK, emulator, device test or merge to `main`.


## Gate 0 — inner archive validation automation (2026-12-28)
- [x] Add read-only Python validator for the four original Quranpedia ZIPs, including outer/inner hashes, 114 surah files, ayah keys/counts, 6,236-ayah coverage and aggregate content hash.
- [x] Add read-only checkout of pinned `quran-content` branch to CI and run the validator before Android checks.
- [ ] Pass CI on the exact validator/workflow commit; do not treat the earlier #7255 run as verification of this new check.
- [ ] Verify signed catalog and edition redistribution/attribution rights.
- [ ] Continue remaining content package/source closure and phone/MatePad acceptance.
- No APK, emulator or merge to `main`.


## Gate 0 — signed catalog and source pin
- [x] Pin the read-only Quran content checkout to exact commit `2b672955af9187e818331e2c0f3962a601bfc3b8`.
- [x] Add sidecar SHA-256 and Ed25519 signature verification against the public key pinned in Android Gradle configuration.
- [ ] Pass CI on the exact signature-verification change.
- [ ] Continue QVP/QVL, Tanzil, word-meaning and audio package evidence plus legal/attribution and device gates.


## CI safety and source validation
- [x] Make manual APK build opt-in by default (default false).
- [x] Force Quran source validation for `standalone-quran-app` verification runs, including page/text package checks.
- [ ] Verify the forced QVP/Tanzil source-validation path on a new no-APK run.


## CI run #7288 — completed successfully (2026-12-28)
- [x] Signed catalog and four Quranpedia archives validated.
- [x] Quran.ws Tajweed payload and Hafs edition fingerprint validated.
- [x] JVM/unit tests, Android test compilation, Kotlin debug/release compilation and debug/release lint passed.
- [ ] Run a new standalone `[verify]` commit to exercise the forced QVP 604-page package and Tanzil offline-package validation added to the current workflow revision.
- Instrumentation execution, APK build, emulator/device testing and merge to `main` remain intentionally off.
