

## C21 — Full pinned Quran source-validation CI passed (2026-12-28)
- [x] Run #7298 / `52376654538` passed on exact head `cb37f3d0fd2d06a6bc879c19bd37888d148e3d3f`.
- [x] Forced QVP `data-v0.7.0` 604-page source verification and Tajweed v0.3.0/Hafs fingerprint validation passed.
- [x] Tanzil offline source package built, validated and uploaded by CI.
- [x] Signed Quran catalog and four original Quranpedia tafsir archives validated.
- [x] JVM tests, Android test compilation, Kotlin debug/release compilation and debug/release lint passed.
- [ ] QVL letter-layer, Quranics V5 word meanings and audio source audits remain open, along with full storage/lifecycle/device acceptance.
- No APK, emulator, device test or main-branch change.

 
## C22 — Quranics V5 and QVL source evidence passed (2026-12-28)
- [x] CI #7318 passed signed catalog, four Quranpedia tafsir archives, independent Quranics V5 package validation, QVP/QVL, Tajweed/Hafs, Tanzil, unit tests, Android test compilation, Kotlin debug/release and lint.
- [x] Quranics coverage/hash/word-span/license checks passed for 6,236 ayahs and 17,769 gloss records.
- [x] QVL 604-file inventory and header/hash checks passed; runtime read/attach failures fail closed.
- [ ] Follow-up exact-head CI for QVL-required installed-readiness check.
- [ ] QVL device rendering/touch acceptance and audio recording rights remain open; no APK/device run and `main` untouched.


## C23 — MP3Quran publisher-integrity enforcement added (2026-12-29)
- [x] Parse original audio URL, byte count and SHA-256 from MP3Quran v4 per-surah metadata.
- [x] Full-surah downloads verify expected size/range and final SHA-256 before atomic promotion; resumed 416 completion verifies both.
- [x] Unit tests cover required metadata and trusted URL.
- [ ] Exact-head CI and physical-device resume/offline acceptance.
- Audio rights remain gated; no APK or main merge.
