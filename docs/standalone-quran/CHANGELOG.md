

## 2026-12-28 — Full pinned Quran source-validation CI passed (#7298)
- Forced QVP `data-v0.7.0` page package verification, Tajweed v0.3.0/Hafs fingerprint validation and Tanzil offline package build/validation/upload all passed.
- Signed catalog and four original Quranpedia tafsir archive checks passed.
- JVM/unit tests, Android test-source compilation, Kotlin debug/release compilation and debug/release lint passed.
- Remaining source closure includes QVL, Quranics V5 word meanings and audio rights/reliability; full storage/lifecycle and device acceptance remain open.
- No APK/emulator/device run; `main` untouched.

 
## 2026-12-28 — Quranics download recovery and QVL fail-closed behavior
- Quranics V5 now uses the shared resumable, HTTPS-host-allowlisted, size-pinned downloader; partial bytes survive transient I/O failures and are resumed only through validated HTTP Range responses.
- Verification and installation now show active indeterminate progress rather than appearing stuck at 99%.
- Added an independent CI validator for the pinned Quranics V5 ZIP, source report, embedded Quran hashes, exact word offsets/indices, source/license attribution and exclusion of GPL morphology fields.
- QVP source verification confirms all 604 QVL layers and their per-file digests/header identities. Reader loading and QVP attachment now fail closed if a required layer is unavailable or rejected.
- Exact-head CI is pending. No APK, emulator/device run or main-branch change.

 
## 2026-12-28 — Quranics and QVL source gate passed (#7318)
- Full source-validation and Android compile/test/lint CI passed, including Quranics V5, QVP/QVL, Tajweed/Hafs, Tanzil, signed catalog and Quranpedia archives.
- Follow-up: download-center readiness now checks QVP and QVL together; exact-head CI pending.
- Audio redistribution/offline rights remain a separate open gate; no APK, emulator/device test or main merge.


## 2026-12-29 — Verify MP3Quran audio downloads against publisher metadata
- Full-surah download now requires MP3Quran v4 original-file byte count and SHA-256, validates HTTP range totals and verifies final bytes before installation.
- Added parser tests for trusted URL and required integrity metadata.
- Exact-head CI/device verification pending; offline redistribution rights remain open.


## 2026-12-29 — Extract pure Quran domain module
- Added `:quran-domain` and moved Quran domain models, package contracts, wird/search/settings and reader-library models into it.
- Moved the eight domain test files and added `:quran-domain:test` to CI.
- Archived all original files under `docs/standalone-quran/archive/legacy-quran-domain/`; stable package names retained.
- Exact-head CI pending; no APK, emulator/device run or main merge.
