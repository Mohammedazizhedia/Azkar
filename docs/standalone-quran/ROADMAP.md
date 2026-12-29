

## Extracted-domain verification repair (2026-12-29)
- [x] Fix the single `:quran-domain:compileTestKotlin` failure in `TafsirOfflinePackageDecoderTest` using explicit byte-array concatenation.
- [ ] Pass exact-head no-APK CI after the repair.
- [ ] Only after CI passes, begin `:quran-data` extraction; preserve existing Azkar host behavior and archive-before-move discipline.
- No APK, emulator/device test or merge to `main`.
