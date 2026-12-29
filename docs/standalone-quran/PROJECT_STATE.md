

## Pass 46 — signed catalog client and shared worker validation (2026-12-29)
- Added `:quran-data`'s `QuranSignedCatalogClient` to own trusted HTTPS fetching, response-size limits, Ed25519 signature verification and strict catalog parsing.
- `QuranDownloadCenterRepository.loadCatalog` now delegates to the reusable client. Azkar preferences, URL editing, storage checks, WorkManager scheduling and QVP/QVL adapter remain host-owned.
- Updated `QuranPackageDownloadWorker` to validate the downloaded signed catalog through the same client/parser, removing its duplicate JSON schema/signature implementation while retaining the Tanzil source/license/Hafs gates and expected-size check.
- Added client unit tests for successful signed parsing, invalid signature rejection and HTTP URL rejection before opening a connection.
- No preference key, catalog URL, public key, package ID, worker name, cache path, download range behavior or install path was intentionally changed.
- This is a coding-only pass. Grouped exact-HEAD no-APK CI is pending; no APK, emulator/device test or merge to `main`.

### Next bounded data extraction slice
- Extract the Quran package install/store seam and its host-specific storage root adapter without changing installed package layout.
- Then extract tafsir and word-meaning workers behind host-neutral validation/install contracts while leaving WorkManager orchestration host-owned until explicitly abstracted.


[verify] ci(quran): verify signed catalog client, shared worker validation and extracted data modules on exact HEAD. No APK or emulator.
