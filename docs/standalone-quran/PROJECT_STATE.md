

## Pass 29 — full pinned Quran source-validation CI passed (2026-12-28)
- CI run #7298 / `52376654538` completed successfully on exact head `cb37f3d0fd2d06a6bc879c19bd37888d148e3d3f`.
- Passed the forced Quran.ws Hafs QVP `data-v0.7.0` page package verification, Quran.ws Tajweed v0.3.0 payload/Hafs fingerprint verification, Tanzil offline source package build/validation/upload, signed catalog and all four Quranpedia tafsir archive checks, JVM unit tests, Android test-source compilation, Kotlin debug/release compilation and debug/release lint.
- This closes the CI gate for the currently pinned source set only. It does not close all Gate 0 sources: QVL letter-layer audit, Quranics V5 word-meanings package integrity/coverage/license and 99% download behavior, audio source rights/availability, and full source/resource/preference/worker/lifecycle closure remain open.
- No APK was built; emulator and instrumentation execution were skipped; no device testing; `main` remains untouched.

 
## Pass 30 — Quranics download recovery and strict QVL attachment (2026-12-28)
- Refactored the Quranics V5 worker to use the shared SHA-pinned resumable HTTP downloader. Transient I/O failures now preserve partial bytes for validated HTTP Range continuation; completed downloads still require the exact 889,638-byte size and pinned SHA-256 before install.
- Updated the word-meaning card so verification and package installation display indeterminate activity instead of a misleading fixed 99% bar.
- Added `scripts/verify-quranics-word-package.py` and wired it into the pinned read-only Quran source CI. It checks the original ZIP bytes and source report, package inventory, embedded manifest and hashes, exact canonical Hafs word spans/indices, CC BY 4.0 attribution, and exclusion of GPL morphology fields.
- QVP CI #7298 reported 604 QVL letter layers and validated their per-file hashes, QVL1 magic, header version and embedded page identity. Runtime review found two silent fallbacks: the reader swallowed QVL read failures and the Compose surface swallowed `attachLetters` failures. Both now fail closed rather than rendering a page without its required letter layer.
- New code and package-validator CI are pending exact-head verification. No APK, emulator or device test; `main` remains untouched.

 
## Pass 31 — Quranics/QVL validation gate passed (2026-12-28)
- CI run #7318 / `52380449183` completed successfully on code head `c87b6fa35ae9588833ae92c8e7572cf5708f386d`. All source checks passed, including the independent Quranics V5 archive validator, signed Quranpedia archives/catalog, Quran.ws QVP/QVL, Tajweed/Hafs fingerprint, Tanzil package, unit tests, Android test compilation, Kotlin debug/release compilation and lint.
- A follow-up code review found the download-center readiness check still described QVL as optional. Updated it to require readable QVP and matching QVL payloads for both first and last pages, consistent with the reader's fail-closed policy. This follow-up commit still requires exact-head CI.
- MP3Quran v4 documentation confirms audio URLs, byte sizes, SHA-256, range support and stable files, but the API docs themselves are marked UNLICENSED; the provider privacy page contains a broad copying/link statement. This does not yet establish recording-by-recording reciter/label rights for redistribution or offline packaging. Keep the audio rights gate open pending explicit recording scope/terms confirmation.
- No APK, emulator or device test; `main` remains untouched.


## Pass 32 — recitation audio integrity pinning (2026-12-29)
- MP3Quran v4 per-surah metadata now requires the provider's published byte count and SHA-256 in addition to a trusted HTTPS audio URL.
- The full-surah download worker checks HTTP 200/206 response size against the published byte count, checks range totals on 206, checks resumed 416 partial files against the same total and SHA-256, and verifies the completed partial file SHA-256 before atomic promotion.
- Parser tests now cover valid provider integrity metadata, untrusted hosts and missing size/hash metadata.
- Exact-head CI is pending. This is a transfer-integrity improvement, not a grant of redistribution rights; recording-level offline rights remain open. No APK/device test; main untouched.


## Verification request — latest code head
- Request exact-head CI for QVL-required installed-readiness and MP3Quran publisher byte-count/SHA-256 download enforcement. The code commits themselves did not carry the workflow's [verify] trigger, so earlier push runs were intentionally skipped; this marker queues the full no-APK verification now.


## Pass 33 — standalone host boundary audit (2026-12-29)
- Added ARCHITECTURE_EXTRACTION_PLAN.md after verifying the actual Gradle graph and Quran host coupling. Current modules remain only :core-domain and :androidApp; no standalone Quran app or extracted Quran Android library exists yet.
- The reader directly constructs Quran stores/services and MainActivity supplies Azkar-only theme, daily-plan page progress, immersive orientation and ayah-to-personal-dhikr export. Extraction must use one shared engine with explicit host adapters, not a copied reader.
- Defined target boundaries for pure Quran domain, Android data/download/rendering, reusable Compose UI and two hosts (Azkar + standalone), including host-specific calendar/time/notifications, isolated standalone data, preserved Azkar preferences and WorkManager namespaces.
- MP3Quran stream URL parsing remains compatible when optional download integrity fields are absent; offline installation alone requires the published byte count and SHA-256. Exact-head CI is still required for the latest audio/QVL code.


## Exact-head verification request
- Queue full no-APK CI for latest audio integrity parser/worker, QVL-required installed readiness and standalone host architecture checkpoint.


## Pass 34 — first standalone module extraction (2026-12-29)
- Created `:quran-domain` as a pure Kotlin/JVM module and moved Quran domain models, offline package/manifest contracts, tafsir decoder/models, word-meaning models, reflection, Quran wird engine/target resolver, search library, reading settings and reader-library models out of `:core-domain`/`:androidApp` active source sets.
- Moved the eight Quran-domain test files into `:quran-domain` and added the module test task to Android verification CI.
- Preserved all original source/test contents in `docs/standalone-quran/archive/legacy-quran-domain/`; stable Kotlin package names retained for compatibility.
- `:core-domain` and `:androidApp` now depend on `:quran-domain`. The Android data, renderer, reader UI and host coupling remain in `:androidApp`; standalone app module does not exist yet.
- Exact-head CI pending. No APK/emulator/device test; `main` untouched.


## Exact-head verification request
- Run the complete no-APK CI against the extracted :quran-domain module, QVP/QVL runtime manifest checks, MP3Quran publisher-integrity parsing and download verification, and all host-independent tests.
