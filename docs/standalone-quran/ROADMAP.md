

## Extracted-domain verification repair (2026-12-29)
- [x] Fix the single `:quran-domain:compileTestKotlin` failure in `TafsirOfflinePackageDecoderTest` using explicit byte-array concatenation.
- [ ] Pass exact-head no-APK CI after the repair.
- [ ] Only after CI passes, begin `:quran-data` extraction; preserve existing Azkar host behavior and archive-before-move discipline.
- No APK, emulator/device test or merge to `main`.


## Next milestone — extract `:quran-data` safely (2026-12-29)
- [x] Pass exact-head no-APK CI after the extracted-domain test repair (run #7366).
- [x] Inventory all 17 active Quran data files and inspect Gradle/module boundaries.
- [x] Define a host-provided Quran catalog trust contract; repository and worker now use the same Azkar provider, with no app `BuildConfig` key dependency.
- [ ] Separate recitation catalogue/audio contracts from app-owned classes and make QVP/QVL integration an explicit interface/module dependency.
- [ ] Add isolated tests for catalog parsing/signature verification, HTTP policy, package validation and storage recovery before moving production files.
- [ ] Create Android library `:quran-data`; migrate in small batches with archive-before-move and preserve Azkar storage/work identifiers.
- [ ] Run exact-head CI after each coherent migration batch; no APK/emulator/device test unless explicitly requested.
- `main` remains untouched; do not merge.


## Quran data module scaffold (2026-12-29)
- [x] Create Android library `:quran-data` with JDK 17, minSdk 26 and a one-way dependency on `:quran-domain`.
- [x] Wire `:androidApp` to the new library without moving or deleting current host implementations.
- [x] Add explicit CI tasks for `:quran-data:testDebugUnitTest` and `:quran-data:lintDebug`.
- [ ] Pass exact-head no-APK CI for the new module and Gradle graph.
- [ ] Introduce injected catalog trust-anchor configuration and decouple recitation/QVP host contracts.
- [ ] Add isolated tests, then migrate the verifier/parser/network helpers in the first production code batch.


## First production data extraction slice
- [x] Move the Ed25519 catalog verifier into `:quran-data` without changing its package or caller API.
- [x] Archive the old source before removing its active copy.
- [x] Add unit tests for valid signatures and tampered payloads.
- [ ] Pass exact-head no-APK CI for the moved verifier and module tests.
- [ ] Replace the application BuildConfig key read with an injected Quran data trust configuration.
- [ ] Move strict catalog parsing and the resumable HTTP helper only after their host contracts are tested.


## Catalog boundary extraction
- [x] Move catalog parser and catalog item model into `:quran-data`.
- [x] Replace parser dependencies on app-owned repository constants with a module-owned contract.
- [x] Archive old active sources and add parser validation tests.
- [ ] Pass exact-head no-APK CI for parser/model and signature verifier extraction.
- [x] Inject the pinned public-key trust configuration into the repository and route the worker through the same host provider.
- [ ] Extract host-neutral HTTP and catalog fetch seams before moving WorkManager orchestration.


## Recitation catalogue boundary
- [x] Extract recitation catalogue models and pure MP3Quran v4 parsing/validation into `:quran-data`.
- [x] Extract the host-independent resumable HTTP download helper and retryable HTTP policy; keep MP3Quran API calls and app storage orchestration in their current owners until boundaries are explicit.


## Quran.ws QVP/QVL host boundary
- [x] Add a `:quran-data` integration contract for Madinah pages validation, scheduling and installed-state checks.
- [x] Move Azkar-specific QVP/QVL worker/store operations behind the host adapter; keep package IDs, paths, version and WorkManager identifiers unchanged.
