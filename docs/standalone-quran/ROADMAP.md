

## CI run #7298 — full pinned source path passed (2026-12-28)
- [x] Forced Quran.ws Hafs QVP `data-v0.7.0` page-package verification.
- [x] Quran.ws Tajweed v0.3.0 payload and Hafs edition fingerprint verification.
- [x] Tanzil offline source package build, validation and artifact upload.
- [x] Signed catalog and four Quranpedia tafsir archive validation.
- [x] JVM/unit tests, Android test-source compilation, Kotlin debug/release compilation and debug/release lint.
- [ ] Audit Quran.ws QVL letter-layer source, package integrity and coverage.
- [ ] Audit Quranics V5 word-meanings package bytes/signature/license/coverage and reproduce the reported 99% download stall.
- [ ] Audit audio source rights, URL/redirect reliability, timing metadata and offline redistribution permission.
- [ ] Complete remaining dependency, storage, backup/restore, worker lifecycle and call-site closure.
- No APK, emulator/device test or merge to `main`.

 
## Gate 0 — Quranics V5 and QVL closure work (2026-12-28)
- [x] Record QVP archive evidence for 604 QVL layers: outer archive pin, per-file SHA-256, QVL1 magic, format version and embedded page identity are checked by CI/installer.
- [x] Make QVL read and native `attachLetters` failures explicit; a page must not silently render without its required letter layer.
- [x] Add an independent Quranics V5 archive/report validator covering pinned bytes, embedded hashes, canonical Hafs offsets/word indices, attribution and morphology-field exclusion.
- [x] Make Quranics V5 download resumable after transient I/O interruption using the shared pinned downloader.
- [x] Show verification/install as active indeterminate work rather than a fixed 99% progress bar.
- [ ] Pass exact-head CI for the new validator and Kotlin changes.
- [ ] Runtime-test QVL attachment on device and verify letter-level interactions; CI archive integrity alone does not prove renderer behavior.
- [ ] Audit MP3/audio rights and source availability; complete storage, backup/restore, worker lifecycle and device acceptance.

 
## Gate 0 — source audit status after CI #7318 (2026-12-28)
- [x] Quranics V5 archive/report validator passed: 6,236 canonical Hafs ayahs, 17,769 exact gloss records, pinned archive/payload hashes, CC BY 4.0 notices and GPL morphology-field exclusion.
- [x] QVP archive inventory includes all 604 QVL layers; per-file hashes and QVL1 header/version/page identities are verified.
- [x] Reader QVL load/attach now fails closed; download-center installed readiness now requires readable QVP+QVL for pages 1 and 604.
- [ ] Exact-head CI for the follow-up readiness change.
- [ ] Device/runtime verification of letter-level QVL rendering, taps and word alignment.
- [ ] Audio rights: confirm the actual redistribution/offline-cache scope for each recording or obtain explicit provider/rights-holder permission. API discoverability, URL availability, checksums and a general website copying statement are not a substitute for recording-specific clearance.
- [ ] Complete package storage/backup/restore, worker lifecycle, viewport/crash and device acceptance.


## Audio transfer-integrity hardening (2026-12-29)
- [x] Use MP3Quran v4 per-surah original-file bytes and SHA-256 metadata as integrity pins for full-surah downloads.
- [x] Verify full and resumed HTTP responses against the published byte count and verify the completed file SHA-256 before atomic promotion.
- [x] Reject missing/invalid provider integrity metadata rather than accepting an MP3 header alone.
- [ ] Exact-head CI and device test pause/resume/offline playback.
- [ ] Recording-level redistribution/offline-cache rights clearance remains a separate release gate.
