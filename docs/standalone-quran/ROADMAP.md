

## Current authoritative status — 2026-12-29 (supersedes earlier pending checkboxes)

### Completed
- [x] `:quran-domain` extracted with its domain tests.
- [x] `:quran-data` Android library created and wired to Azkar host.
- [x] Catalog signature verifier, strict catalog parser/model, recitation parser/models, pinned resumable HTTP helper/policy and QVP/QVL integration contract extracted.
- [x] Host trust-anchor injection completed; no application BuildConfig dependency remains in the reusable module.
- [x] Signed catalog HTTP fetch + signature/schema validation extracted into `QuranSignedCatalogClient`; Azkar repository now delegates catalog loading to it.
- [x] Quran text download worker now uses the same signed catalog client/parser instead of maintaining a second JSON/signature validation implementation.
- [x] Added focused signed-client tests for valid signatures, invalid signatures and rejection of non-HTTPS catalog URLs.

### Current gate
- [ ] Run one grouped exact-HEAD no-APK CI for this coherent extraction batch, including `:quran-domain:test`, `:quran-data:testDebugUnitTest`, Android compilation and lint.
- No APK, emulator or device tests. `main` remains untouched.

### Next implementation slice
1. Extract package installation/storage contracts and implementations while preserving existing Azkar files, cache roots, preference keys and package IDs.
2. Move tafsir and word-meaning download workers behind host-neutral contracts; retain host-specific WorkManager scheduling through adapters.
3. Complete `:quran-data` ownership before beginning `:quran-reader-ui` extraction.
