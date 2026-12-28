

## 2026-12-28 — Existing Quranpedia archive bytes and verification CI
- Retrieved the original four tafsir archives from the pinned `quran-content` branch and independently confirmed exact byte lengths and SHA-256 values against the source catalog. All four matched; no package was rebuilt or substituted.
- CI run #7255 passed on the exact standalone branch head, including JVM/unit tests, Kotlin compilation, Android-test source compilation and debug/release lint.
- Instrumentation tests were compiled but not executed. Inner archive content/signature validation, rights review, remaining Gate 0 closure and device acceptance remain open.
- No APK/emulator/device run; `main` untouched.


## 2026-12-28 — Automated inner tafsir package verification
- Added a read-only validator that checks original Quranpedia ZIP archives from the pinned content branch: outer and inner hashes, manifest identity, all 114 surah files, ayah keys/counts, full coverage and aggregate content digest.
- Wired the validator into the Android verification workflow using a read-only checkout of `quran-content`; no source package is rebuilt or replaced.
- CI verification of this new gate is pending. No APK/emulator/device test; main untouched.


## 2026-12-28 — Signed catalog and source revision pin
- Added automated SHA-256 and Ed25519 signature verification for the signed Quran text/Madinah catalog, using the exact public key already pinned in the Android app.
- Pinned CI's read-only content checkout to the audited source commit rather than a moving branch.
- Tafsir catalog remains a distinct unsigned manifest; its archives are checked independently at outer and inner levels.
- Latest CI run pending. No APK/emulator/device test or main-branch change.


## 2026-12-28 — CI safety defaults
- Manual workflow dispatch now defaults to no APK; building requires explicit opt-in.
- Standalone Quran verification always runs the Quran source validation path, including QVP/page and Tanzil checks.
- A follow-up no-APK verification run is required to exercise the updated source-validation path.


## 2026-12-28 — CI run #7288 passed
- Signed catalog and four original Quranpedia tafsir archives validated; Quran.ws Tajweed payload/Hafs fingerprint validated.
- JVM/unit tests, Android test compilation, Kotlin debug/release compilation and debug/release lint passed.
- This run predates the current forced QVP/Tanzil source-validation workflow revision, so a follow-up `[verify]` run is required for those gates.
- No APK, emulator/device run or main-branch change.
