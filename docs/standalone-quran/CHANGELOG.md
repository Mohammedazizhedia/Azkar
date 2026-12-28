# Quran Replacement — Changelog

## 2026-12-28 — Project initialized
- Created isolated workstream on `standalone-quran-app`, based on Azkar `main` commit `773aa85`.
- Initial charter described a permanently separate application; corrected per user clarification.
- No application source code copied or changed yet.
- No APK or emulator run.

## 2026-12-28 — Audit pass 1
- Recorded source-backed inventory of current Mushaf features, stores, workers, data packages, tests and external providers.
- Identified Quranpedia study resources and MP3Quran word/letter/phoneme timing APIs for evaluation.
- Recorded stale documentation conflicts, audio-rights questions, Content Sync obligations, and Azkar-only coupling to resolve.
- Gate 0 remains open; no source code copied, no APK, no emulator, no changes to `main`.

## 2026-12-28 — Product direction corrected and confirmed
- New Mushaf replaces the current Azkar Mushaf after completion, quality gates and explicit user approval.
- Full parity with all existing Mushaf features is mandatory; approved new capabilities are added on top.
- Quran routines, targets, progress and completion integrate with the Azkar daily plan.
- Architecture is one reusable Quran implementation with Azkar-integrated and standalone APK hosts.
- Standalone APK is an on-demand build/test option, not a permanently disconnected product.
- Current Mushaf remains intact as rollback until replacement is accepted and stable.

## 2026-12-28 — Current Mushaf and ready-project research (Pass 2)
- Audited the current QVP renderer, page/letter store, installer, text source, study/audio/share stores, daily-plan contracts and related tests.
- Confirmed the canonical Penpot-ready Quran Reader board, component board, tokens, Mushaf preview and approved frame asset are already in the repository.
- Compared WARATTIL, Mushaf Imad, Quran for Android and Quran.ws. Decision: retain QVP as the primary renderer; use other apps as references, subject to their distinct code/data licenses.
- Recorded current reader completion gaps: viewport utilization, exact page/word data verification, study/audio package rights and acceptance, share, privacy, daily-plan end-to-end flow, accessibility and device validation.
- Identified architecture blocker: Quran implementation is not yet extracted from the monolithic `:androidApp` into reusable modules.
- No application source code copied, no APK, no emulator and no changes to `main`.

## 2026-12-28 — Closed plan, calendar reuse and sync-ready design
- Added canonical master implementation prompt, checkpoint/handoff ledger and future synchronization architecture.
- Expanded closed roadmap to include awrad center, khatma, memorization/revision/tasmee', Azkar calendar reuse and sync-readiness.
- Confirmed Azkar host must reuse the existing Azkar calendar/time/date system; no duplicate calendar.
- Confirmed standalone host has its own independent calendar/time adapter and data namespace.
- Future Quran + Azkar sync is planned as opt-in and local-first; no cloud provider, account requirement or network sync implementation is included.

## 2026-12-28 — Gate 0 audit pass 3
- Inspected Gradle modules/dependencies and the QVP artifact pin; confirmed only `:core-domain` and `:androidApp` exist.
- Traced Azkar operational date, Hijri correction, V2 date projection, Quran schedule repository/session identity and existing reminder scheduler.
- Added the explicit host calendar/time adapter contract and module dependency map.
- Inspected `quran-content` catalog and reports: text/page package metadata, Quranics V5 alignment report, four Quranpedia tafsir package records and Al-Muyassar report.
- Recorded that catalog metadata/report hashes are not substitutes for recomputing actual binary bytes or verifying signature/rights.
- Synced the latest Azkar main into the work branch as a merge parent; current main source changes are retained and the branch delta remains limited to Quran project documentation.
- No application source code changed, no Gradle build, no APK, no emulator, and no main ref update.


## 2026-12-28 — Gate 0 audit pass 4
- Re-verified branch heads and the 40-ahead/0-behind relationship; refreshed the documented main baseline.
- Enumerated the full repository tree and traced the direct MainActivity → QuranReaderScreen → QVP surface/store path, Gradle dependency set, Quran daily-plan session identity and reflection persistence.
- Confirmed the current stage 1/2 viewport requests share QVP MAGNIFY mode; actual viewport utilization remains unproven.
- Recorded two additional standalone blockers: reflection data is ordinary private SharedPreferences, and app backup is enabled in the manifest.
- Dependency/call-site closure remains partial; no app source changes, Gradle build, APK, emulator or main update.


## 2026-12-28 — Gate 0 audit pass 5
- Reviewed Kotlin source/import boundaries across reader/QVP, page package pipeline, study packages, audio, persistence, search/share, Quran domain and V2 plan contracts.
- Enumerated supporting workflows, scripts, assets, licenses, resource paths, content fixtures and docs as part of the extraction closure.
- Traced MainActivity host composition, reader-local persistence, V2 session/page-progress callback, download-center worker wiring and QVP page-store/installer chain.
- Established explicit ownership rules: Azkar calendar/daily-plan/reminders and personal-dhikr export remain host adapters; Quran domain/UI/data are shared modules; standalone host supplies its own calendar/time adapter.
- Confirmed a 3,800+ line reader screen and multiple local preference keys make direct file relocation unsafe.
- Binary archive bytes/signature and rights remain unverified; no Gradle build, APK, emulator, source-code changes or main ref update.


## 2026-12-28 — Gate 0 audit pass 6
- Enumerated reader-local preference key families for page position, text scale/spacing, audio selection, word/ayah colors, frame/ornament/3D presentation and share customization.
- Identified separate Quran preference stores for reading settings/wird, reflections, bookmarks/library and download-center state; filesystem-backed audio and content packages remain in migration scope.
- Traced WorkManager launch points in the Quran download center and recitation library dialogs through page/text/meaning/tafsir/audio worker families.
- Inspected manifest: backup is enabled and Azkar-specific services, receivers, widget and FileProvider are declared; standalone host requires a separate manifest.
- Reconfirmed QVP 0.11.0 SHA pin and Quran text dependency; no Quran module/standalone host exists yet.
- GitHub compare metadata showed an unresolved ancestry inconsistency; no merge/rebase/ref update performed.
- Gate 0 remains open. No application source/build changes, build, APK, emulator or device test.


## 2026-12-28 — Synchronize latest main Mushaf magnify correction
- Inspected the five commits added to main after the previous work baseline.
- Integrated the QVP MAGNIFY correction into the isolated Quran workstream: do not call zoomToStep while MAGNIFY is active, preventing an unintended switch to STEPPED/reflow.
- Preserved the viewport acceptance gate: no claim that the page-area utilization issue is solved until phone/tablet device review.
- Merged main into standalone-quran-app; working branch is 55 ahead / 0 behind and retains only standalone Quran documentation as its delta from main.
- Main Kotlin/tests/lint check was in progress when checked; no APK or emulator run was started here.


## 2026-12-28 — CI result after main viewport correction
- Main verification run 52308767442 failed in Kotlin compilation with unresolved reference 'presentation' at DailyPlanDashboardV2Preview.kt:600:39 (release and debug compile).
- The failing file was not part of the five-commit viewport-fix delta; recorded as a separate mainline blocker, with no unrelated source change made in the Quran workstream.
- Tajweed payload check passed; Quran catalog/page validation was skipped by the workflow detector. Signing verification, APK build and emulator tests were skipped.
- The QVP fix is not CI-verified or device-accepted because compilation failed before completion.


## 2026-12-28 — Viewport comparison refinement and touch-safe sizing
- Synced the latest main changes into the standalone Quran workstream.
- Removed redundant nested page insets while retaining native QVP printed-page rendering and verse geometry.
- Settled reader chrome source dimensions at 40dp top bar, 38dp combined footer and 34dp page/surah picker controls to balance available page space and touch usability.
- Corrected the Daily Plan effect key to use selectedDate.
- Exact-main CI run 52310514220 was queued at the last check; no pass/fail result yet. No APK, emulator or device test.


## 2026-12-28 — Persistent storage and standalone host boundary
- Enumerated durable page, ornament, offline text, tajweed, tafsir, recitation/timing/clip, bookmarks/search, reflection, reading settings and download-center stores.
- Recorded 38 Quran reader preference keys and their owning SharedPreferences file for migration planning.
- Identified cache/quran-share as temporary share output exposed through the current FileProvider; do not migrate it as user content.
- Recorded allowBackup=true and the need for a standalone-specific backup/privacy policy; reflections require deliberate handling.
- WorkManager 2.10.0 is present; no custom WorkerFactory or explicit initialize call was found in the inspected paths. Merged-manifest startup verification remains open.
- No source/build changes or runtime tests.


## 2026-12-28 — Corrected diagnosis of Daily Plan compile blocker
- Latest exact-main CI still fails because selectedDate is not in scope inside DailyPlanDashboardV2Content.
- Traced the composable boundary: parent owns selectedDate; child receives DailyPlanDashboardSource?, which exposes date. Recommended effect key is source?.date with selectedWorkspace.
- No unrelated Daily Plan source edit was made in the Quran workstream. Tajweed payload check passed; QVP/catalog/Tanzil validation and APK/emulator/signing jobs were skipped.


## 2026-12-28 — Main synchronization and corrected verification
- Merged the six latest main commits into standalone-quran-app through PR #251; no merge into main occurred.
- The branch is now 84 commits ahead / 0 behind; only the 13 standalone Quran documentation files differ from main.
- Recorded the final Daily Plan effect key as selectedWorkspace only; supersedes earlier scope diagnoses.
- Exact-main run 52311438277 passed Kotlin compilation, unit tests, Android-test compilation and lint. The PR-triggered run skipped that job; no APK/emulator was produced.
- Mushaf device acceptance, package-byte verification and Gate 0 closure remain pending.



## 2026-12-28 — Reader preference and viewport audit
- Recorded all 38 direct reader preference keys and the separate reading-settings/wird JSON store.
- Traced the three presentation stages through Compose and QVP: stages 1/2 use MAGNIFY and fillHeight; stage 2 removes frame/footer chrome.
- Identified fillHeight relayout/reset behavior and QVP overlay dependence on its view matrix.
- No viewport utilization claim is made; geometry, page proportions and gestures still need phone/tablet acceptance.
- Documentation-only pass; no APK/emulator/device test.



## 2026-12-28 — Upstream QVP 0.11.0 viewport contract
- Reviewed the signed upstream source tag and confirmed fillHeight opens vertical line leading only.
- Confirmed current stages 1 and 2 share MAGNIFY + fillHeight; focus mode removes frame/footer but has no distinct initial width-first scale.
- Recorded the need for page geometry reports before changing the reader's zoom behavior.
- No application code, AAR binary, APK, emulator or device test changed.



## 2026-12-28 — Selective mainline settings fixes
- Added Al-Baghawi to the accepted selected-tafsir IDs and added a save/load regression test.
- Corrected appearance «استعادة الافتراضي» to reset all QVP ornament, style, ayah mark, surah header and page frame settings alongside fallback/3D/player controls.
- PR #252 was closed unmerged because of overlapping documentation changes; these code/test changes were applied selectively to the standalone branch. Main was not modified.
- Standalone CI and device verification remain pending.



## 2026-12-28 — Tafsir preference regression coverage
- Replaced the single Baghawi-only persistence test with round-trip coverage for all five supported tafsir IDs.
- Added fallback coverage for unknown persisted IDs.
- Standalone CI and device verification remain pending; no APK/emulator was run.



## 2026-12-28 — Tafsir offline lifecycle hardening
- Quranpedia package availability and commentary lookup now validate the full installed archive after process recreation.
- Added resumable byte-range downloads for pinned Al-Muyassar and Quranpedia tafsir archives.
- Added instrumentation tests for package persistence after store recreation and rejection of corrupted installed archives.
- Verification remains pending; no APK/emulator/device test.

## 2026-12-28 — Tafsir lifecycle verification and range-download tests
- Fixed the Android instrumentation fixture API mismatch found by standalone CI; the store's public coverage query is now used.
- Standalone verification run #7237 passed Kotlin/unit tests, Android-test compilation and lint. Instrumentation fixtures compiled but were not run on an emulator.
- Added JVM regression tests for validated HTTP 206 append and HTTP 200 restart when the server ignores a Range request.
- Run #7242 is queued against the test commit; no pass/fail claim until it completes.
- No APK, emulator, or main-branch changes.



## 2026-12-28 — Range downloader failure-path hardening
- Added regression tests proving a mismatched HTTP 206 Content-Range is rejected before the partial file is modified.
- Added a simulated interrupted-stream test proving bytes received before a transient I/O failure remain available for the next retry.
- CI run #7247 passed on the preceding commit, including JVM unit tests, Android test compilation, Kotlin compilation and debug/release lint. The new two tests still require a fresh CI run.
- No APK, emulator, device test or merge to `main`.


## 2026-12-28 — Quranpedia tafsir package pin correction
- Found and corrected stale expected archive sizes and SHA-256 values for all four Quranpedia tafsir editions. The old values disagreed with the current `quran-content/tafsir-catalog.json` and published file sizes.
- Added a JVM regression test for all four package IDs, sizes, hashes and complete ayah counts.
- The source catalog metadata is now aligned with the worker; actual downloaded archive bytes still require independent SHA-256 verification.
- CI pending; no APK/emulator/device run and no change to `main`.
