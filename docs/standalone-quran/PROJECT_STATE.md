

## Pass 35 — repair extracted-domain test compilation (2026-12-29)
- CI run #7357 / `52413812350` completed all pinned Quran source/package validation steps successfully, including QVP/QVL, Tajweed/Hafs fingerprint, Tanzil, signed catalog and tafsir archives.
- The Gradle verification gate then failed only at `:quran-domain:compileTestKotlin`: `TafsirOfflinePackageDecoderTest.kt` attempted to call `.toByteArray()` on the result of adding an integer to a byte array.
- Replaced that malformed expression with explicit byte-array concatenation (`entries + byteArrayOf(32)`), preserving the tamper-test intent.
- Exact-head CI for this repair is pending. No APK, emulator or device test; `main` untouched.


## Exact-head verification request
- [verify] Re-run all no-APK CI after the extracted-domain test compilation repair. Do not begin `:quran-data` extraction until this gate passes.


[verify] ci(quran): rerun extracted domain and source integrity checks after test compilation repair.


## Pass 36 — exact-head domain and Quran source verification passed (2026-12-29)
- CI run #7366 / `52452321077` completed with conclusion `success` on exact HEAD `2ddb15992a3f18202a5a17d43aa857df1c2e9640`.
- All 19 verification steps completed successfully, including signed catalog/tafsir archive checks, Quranics word-meaning alignment, QVP/QVL, Tajweed/Hafs fingerprint, Tanzil package validation, `:quran-domain` unit tests, Android test compilation, Kotlin compilation and lint.
- Debug signing verification, APK build and emulator instrumentation jobs were skipped as intended. No APK was built and no emulator/device test was run.
- Branch HEAD rechecked at the start of the next extraction pass; `main` remains untouched.

## Pass 37 — Quran data module dependency audit (2026-12-29)
- Enumerated all 17 files under `androidApp/.../data/quran` and reviewed module Gradle configuration.
- Confirmed this is an Android data boundary, not a pure JVM module: repositories/stores require Android `Context`/SharedPreferences, workers require WorkManager, and page integration references the Quran.ws Android package/store.
- Identified host coupling that must be removed before extraction: `BuildConfig.QURAN_CATALOG_PUBLIC_KEY_X509`, app-owned recitation catalogue/audio models, and the download-center repository's direct QVP/QVL app package integration.
- Extraction must preserve the existing Azkar package names, preference keys, work names, installed files and user data. Public trust anchor must be injected as configuration; no module may read an application BuildConfig.
- No data files moved in this pass; extraction starts only after these dependency seams are made explicit and tests are added.


## Pass 38 — create reusable Android Quran data module (2026-12-29)
- Added `:quran-data` as an Android library (namespace `ai.bfb.azkar.quran.data`, minSdk 26, JDK 17), depending on `:quran-domain`.
- Added required data-layer runtime dependencies: WorkManager 2.10.0, BouncyCastle 1.87 and Commons Compress 1.27.1.
- Wired `:androidApp` to depend on the new library; no existing Quran data source files, preference keys, files, or work identifiers were moved or changed.
- Extended the no-APK CI gate to run `:quran-data:testDebugUnitTest` and `:quran-data:lintDebug`, while Android host compilation checks the module dependency graph.
- Exact-head verification is required before moving any production implementation. No APK/emulator/device test; `main` untouched.


## Pass 39 — first production data helper extracted (2026-12-29)
- Moved `QuranCatalogSignatureVerifier` from `:androidApp` to `:quran-data`, retaining package and call-site API compatibility.
- Archived the original file before deleting its active host copy.
- Added `:quran-data` unit tests covering successful Ed25519 verification and rejection of modified catalog bytes.
- Exact-head CI for the moved verifier and tests is pending. The earlier module-scaffold CI run is separate and does not verify this later change.
- The app still supplies the pinned key through its existing BuildConfig; do not move parser/repository/worker code until the key is injected through a host-neutral configuration.


## Pass 40 — catalog parser/model extraction (2026-12-29)
- Moved `QuranDownloadCatalogParser` and `QuranDownloadCatalogItem` to `:quran-data`; existing package/API shape retained.
- Added a host-neutral `QuranDownloadCatalogContract` for parser categories and approved Tanzil source/license metadata.
- Archived old parser/model files before deleting their active app-host definitions.
- Added parser tests for valid metadata and hash normalization, duplicate package IDs, insecure HTTP package URLs, and unknown categories.
- Pending exact-head CI. The application still owns catalog fetching/preferences and currently passes the pinned public key through BuildConfig; no worker or repository migration yet.


## Pass 41 — remove BuildConfig coupling from catalog verification (2026-12-29)
- Added `:quran-data`'s `QuranCatalogTrustProvider` contract; the reusable data module no longer needs an application BuildConfig reference.
- Added the Azkar host adapter `QuranCatalogTrust` containing the unchanged pinned Ed25519 public key.
- Updated `QuranDownloadCenterRepository` to accept the provider (with the existing Azkar provider as its default), and updated `QuranPackageDownloadWorker` to use that same provider.
- Removed the public key from `androidApp/build.gradle.kts` BuildConfig generation. No key rotation, signature behavior, WorkManager input, stored preference, package ID or file path changes.
- Coding slice complete; grouped verification is deferred until the next coherent extraction slice. No APK/emulator/device test; `main` untouched.


## Pass 42 — extract recitation catalogue contracts (2026-12-29)
- Added host-neutral `QuranRecitationCatalogParser` and the `QuranRecitationOption` / `QuranSurahAudioFile` models to `:quran-data`.
- Moved strict MP3Quran v4 parsing rules for reciter coverage, stable codes, trusted HTTPS audio URLs, published file size/SHA-256 and ayah timings behind the data module boundary.
- Kept the Azkar network/cache adapter and media player in the host; its existing internal API delegates to the extracted parser, and typealiases preserve current worker/UI references.
- No preference keys, cache format, worker names, storage paths, download behavior or playback behavior intentionally changed. Verification remains grouped until this coding batch is complete; no APK/emulator/device test; `main` untouched.


## Pass 43 — extract pinned HTTP download primitives (2026-12-29)
- Moved `PinnedHttpFileDownload` and `shouldRetryQuranDownloadHttpStatus` into `:quran-data` with the same package and behavior; visibility is public only where required for cross-module use.
- Archived both original host files before removing their active copies. Existing Quran text, tafsir and word-meaning workers continue to call the same helper APIs; no URL, range/resume, progress, file naming or retry policy changes intended.
- No tests run during this coding slice. Grouped verification follows completion of the extraction batch; no APK/emulator/device test; `main` untouched.


## Pass 44 — isolate Quran.ws Madinah page integration (2026-12-29)
- Added `QuranMadinahPagesIntegration` to `:quran-data` as the boundary for validation, scheduling and installed-state checks.
- Added the Azkar host adapter `QuranWsMadinahPagesIntegration`; it exclusively owns QVP/QVL contract validation, WorkManager request construction, package worker scheduling and page-store readiness checks.
- Updated `QuranDownloadCenterRepository` to depend on the integration contract and default to the Azkar adapter. Direct Quran.ws package/store/worker imports were removed from the repository.
- Preserved the existing unique work name, input keys, package IDs, QVP/QVL store path, version, network constraints and 604-page readiness behavior.
- No tests run during this coding slice; grouped verification remains pending. No APK/emulator/device test; `main` untouched.


## Pass 45 — extraction coding batch closed; grouped verification queued (2026-12-29)
- Completed the current data-boundary coding batch: host-provided catalog trust, reusable recitation catalogue models/parser, pinned resumable HTTP download primitives, and QVP/QVL host integration.
- Added focused `:quran-data` parser tests for published coverage normalization, invalid/unsupported recitation codes, trusted audio URLs and integrity metadata, and explicit ayah timing behavior.
- Earlier per-commit Actions events were intentionally skipped because their commit messages were not marked `[verify]`; they are not test results. The next exact-head `[verify]` run is the first verification for this combined batch.
- No APK, emulator/device test or main merge.


[verify] ci(quran): verify trust, recitation parser, HTTP helper and QVP/QVL integration extraction on exact HEAD. No APK or emulator.
