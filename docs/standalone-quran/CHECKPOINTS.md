# Quran Project — Checkpoints and Handoff Criteria

This file is the operational handoff ledger. Update it with every meaningful milestone. A checkpoint is accepted only when its evidence is recorded.

## Checkpoint C0 — Baseline and scope lock
- [x] Existing work branch identified: `standalone-quran-app`.
- [x] Work isolated from `main`; latest main was merged into this work branch as a second parent, with Quran project docs preserved.
- [x] One implementation / two hosts direction recorded.
- [x] Existing Azkar calendar/time reuse requirement recorded.
- [x] Future synchronization separated from current delivery and scoped.
- [x] Gradle module graph and QVP dependency pin inspected.
- [x] Azkar calendar/time and Quran daily-plan integration points traced.
- **Evidence:** `GATE0_DEPENDENCY_MAP.md`, `CALENDAR_TIME_ADAPTER_CONTRACT.md`, `CONTENT_PACKAGE_AUDIT_PASS_3.md`.
- **Transition to C1:** baseline is understood; Gate 0 evidence closure continues.

## Checkpoint C1 — Gate 0 evidence closure
- [ ] Complete transitive dependency and module coupling map.
- [ ] Complete feature parity matrix (working / partial / hidden / broken / missing).
- [ ] Verify exact 604-page QVP and QVL packages against manifests and checksums.
- [ ] Validate canonical text, ayah/page/word alignment and documented exceptions.
- [ ] Audit tafsir, translation, word, tajweed and Quran-science packages: edition, source, coverage, hash, license and offline behavior.
- [ ] Audit audio source rights, redirects, timing reliability, downloads and offline behavior.
- [ ] Close current reader P0 defects: viewport utilization, crash paths, gestures, settings and landscape.
- [ ] Validate Share Studio and reflection privacy/storage.
- [ ] Verify Azkar V2 daily plan mapping and existing calendar/time contracts.
- [ ] Define migration/rollback for all existing Quran user data.
- **Partial evidence:** source/configuration and Azkar calendar adapters inspected. Content branch metadata/reports inspected, including known word-alignment exceptions and separate tafsir manifest.
- **Still missing:** actual binary package re-hashing, cryptographic catalog signature verification, publisher rights for each tafsir edition, full transitive import/call-site graph, viewport and device acceptance.
- **Evidence:** `CONTENT_PACKAGE_AUDIT_PASS_3.md`, `GATE0_DEPENDENCY_MAP.md`, `CALENDAR_TIME_ADAPTER_CONTRACT.md`.
- **Transition to C2:** no unresolved P0; all P1 have an approved mitigation; feature/data/license baseline approved.

## Checkpoint C2 — Reusable core boundaries
- [ ] Define host-neutral Quran domain contracts and stable IDs.
- [ ] Define ports/adapters for calendar/time, notifications, storage, navigation, audio and downloads.
- [ ] Ensure Azkar calendar adapter delegates to the existing Azkar calendar/time system.
- [ ] Ensure standalone calendar adapter works without Azkar classes or runtime.
- [ ] Define data ownership and database boundaries for both hosts.
- [ ] Define future sync-ready event/schema contracts without implementing network sync.
- **Evidence:** architecture decision records, dependency graph, module API tests.
- **Transition to C3:** dependency direction enforced by build/module boundaries; no host leakage into Quran core.

## Checkpoint C3 — Extract shared implementation
- [ ] Extract Quran domain and reusable data contracts.
- [ ] Extract Android renderer/data stores/package installers/study/audio/share services.
- [ ] Keep QVP as renderer unless measured evidence justifies a documented change.
- [ ] Split monolithic reader into focused UI components.
- [ ] Keep Azkar and standalone hosts on one canonical Quran implementation.
- **Evidence:** module graph, compile/test results for each module, no duplicated feature implementation.
- **Transition to C4:** both hosts compile independently against the same canonical Quran modules.

## Checkpoint C4 — Two-host runtime and data continuity
- [ ] Azkar host uses current app navigation/settings/storage and Azkar calendar.
- [ ] Standalone host installs/launches without Azkar and owns separate identity/storage.
- [ ] Reading plans/awrad use the correct host calendar adapter.
- [ ] Migrate bookmarks, last position, sessions, notes, plans and preferences.
- [ ] Validate rollback and repeatable migrations on copies of test data.
- **Evidence:** host integration tests, migration fixtures, data diff, rollback test.
- **Transition to C5:** no data loss; no duplicate Azkar calendar; standalone has no Azkar runtime dependency.

## Checkpoint C5 — Product feature acceptance
- [ ] Mushaf feature parity and display modes.
- [ ] Quran encyclopedia and verified study packages.
- [ ] Recitation catalog/player/download/offline.
- [ ] Awrad center, khatma, calendar-aware scheduling and completion reports.
- [ ] Memorization, revision, hide/reveal and tasmee' workflows.
- **Evidence:** feature-level tests, dataset rights/coverage matrix, UX acceptance.
- **Transition to C6:** all required user flows pass and no P0/P1 regression remains.

## Checkpoint C6 — Quality and device acceptance
- [ ] Phone/tablet portrait/landscape, RTL, light/dark, accessibility and large-font checks.
- [ ] Startup, render/navigation performance, memory, battery and storage measurements.
- [ ] Offline/recovery/download integrity and security/dependency/license checks.
- [ ] Both host CI builds and test suites pass.
- [ ] Huawei MatePad 2023 / HarmonyOS 4.2 acceptance when authorized.
- **Evidence:** CI run links, test reports, measurements and device acceptance record.
- **Transition to C7:** all P0/P1 closed and user can review a stable candidate.

## Checkpoint C7 — User review and controlled replacement
- [ ] Candidate reviewed by user.
- [ ] Explicit approval to replace current Mushaf.
- [ ] Merge plan and rollback plan reviewed.
- [ ] Only approved changes selectively merged to `main`.
- [ ] Existing reader retained as rollback until stability window passes.
- **Evidence:** approval reference, merge SHA, release notes and rollback verification.

## Checkpoint S — Future synchronization (separate roadmap)
- [ ] S0 stable IDs/schema/event model and migration.
- [ ] S1 local durable event/outbox interfaces, no network.
- [ ] S2 user-controlled export/import and conflict preview.
- [ ] S3 provider/security/privacy decision and explicit approval.
- [ ] S4 opt-in reading-position/session sync.
- [ ] S5 awrad/khatma/memorization/notes and approved Azkar progress sync.
- [ ] S6 offline conflict, restore, revoke, delete and security acceptance.

## Session handoff template
```text
Date:
Branch:
Verified HEAD:
Current gate/checkpoint:
Completed task IDs:
Changed paths:
Tests/checks and results:
Open blockers/risks:
Next single action:
Main untouched?:
APK/emulator/device run?:
```


## C1 — Evidence update, 2026-12-28 (partial)
- [x] Re-verified branch refs and clean ancestry relative to latest main: work branch 40 ahead / 0 behind.
- [x] Enumerated full repository tree: 674 files, 141 Quran-named paths.
- [x] Reconfirmed two-module Gradle graph and direct Android/QVP dependency set.
- [x] Traced direct MainActivity → reader → QVP surface/store path and Quran V2 session identity.
- [x] Confirmed reflection storage uses MODE_PRIVATE SharedPreferences and manifest backup is enabled; privacy migration remains a blocker.
- [ ] Full transitive imports/call-site closure for all 141 paths remains incomplete.
- [ ] Binary package/signature/rights and reader viewport/device gates remain open.
- **Evidence:** updated `GATE0_DEPENDENCY_MAP.md`; exact branch refs recorded in `PROJECT_STATE.md`.


## C2 — Source boundary review, 2026-12-28 (partial)
- [x] Enumerated 81 Quran-related Kotlin/Kotlin-DSL paths plus non-Kotlin workflows, scripts, resources, fonts, license notices and fixtures.
- [x] Reviewed direct imports and ownership for reader, QVP, package/download, audio, tafsir, bookmarks, reflections, share and Quran domain groups.
- [x] Traced host launch/return/navigation, V2 target resolution, session identity and page-progress callback in MainActivity.
- [x] Traced download center to WorkManager workers/stores and QVP store to signed package installer.
- [x] Recorded safe ownership boundaries and blockers in GATE0_DEPENDENCY_MAP.md.
- [ ] Exhaustive call-site/resource/preference/worker registration closure for all 141 Quran-named paths remains open.
- [ ] Binary package digest/signature/license gates remain open.
- [ ] Viewport, crash/gesture and end-to-end daily-plan/device acceptance remain open.
- **Evidence boundary:** source-text review only; no Gradle build or runtime/device execution.


## C3 — Preference, worker and manifest boundary (2026-12-28, partial)
- [x] Re-verified main and work-branch refs.
- [x] Enumerated reader-local preference key families and separate Quran SharedPreferences stores.
- [x] Traced download-center and recitation-dialog WorkManager launch points to worker families.
- [x] Inspected manifest host components/backup setting and QVP Gradle dependency pin.
- [ ] Resolve inconsistent compare ancestry counters before any branch synchronization.
- [ ] Complete preference/file-directory/resource/worker initialization and full reference closure.
- [ ] Independently verify binary payloads, signature and edition rights.
- [ ] Runtime viewport/crash/gesture/device and daily-plan progress acceptance remains open.
- Evidence boundary: GitHub source-text and tree review only. No build or runtime test. No app source changed; main untouched.


## C4 — Latest main synchronization and viewport fix (2026-12-28)
- [x] Inspected all five commits added to main after the prior baseline.
- [x] Reviewed QVP host fix: MAGNIFY mode bypasses zoomToStep to avoid switching into STEPPED/reflow.
- [x] Merged latest main into standalone-quran-app with a two-parent commit; no source conflict.
- [x] Verified work branch is 55 ahead / 0 behind and only 13 standalone Quran documentation paths differ from main.
- [ ] Record the pending Kotlin/tests/lint verification result.
- [ ] Device-verify page utilization, page geometry, pan/zoom and gestures; do not infer acceptance from source change.
- Gate 0 remains open. No APK, emulator or device test was initiated.


## C5 — CI result recorded (2026-12-28)
- [x] Retrieved full workflow job logs for main verification run 52308767442.
- [x] Identified exact compiler blocker: DailyPlanDashboardV2Preview.kt:600:39 unresolved reference 'presentation' (debug/release Kotlin compile).
- [x] Confirmed failing source file is outside the QVP viewport correction change set; keep as a separate mainline blocker.
- [x] Confirmed Tajweed payload check passed; APK, emulator and signing-key jobs were skipped.
- [ ] Correct the unrelated daily-plan compile blocker in its own scoped work.
- [ ] Re-run no-APK verification and then device-verify QVP magnification/viewport.
- QVP fix remains source-reviewed only; no device acceptance.


## C6 — Comparison-based viewport and touch-safe sizing (2026-12-28)
- [x] Synced latest main viewport refinements into standalone Quran branch.
- [x] Recorded final source dimensions for this pass: top bar 40dp, footer 38dp, page/surah picker controls 34dp.
- [x] Integrated Daily Plan selectedDate effect-key correction.
- [x] Verified work branch 68 ahead / 0 behind; only 13 standalone Quran docs differ from main.
- [ ] Record exact-main CI run 52310514220 after completion (queued at last check).
- [ ] Physical-device acceptance for page utilization, aspect ratio, touch targets, gestures and landscape.
- No APK/emulator/device test; Gate 0 remains open.


## C7 — Persistence and host boundary (2026-12-28, partial)
- [x] Enumerated durable Quran filesystem roots and temporary share/download cache paths.
- [x] Recorded reader preference inventory (38 keys) and separate bookmark/reflection/wird/download stores.
- [x] Identified current backup=true and FileProvider cache-only scope; standalone policy remains to be designed.
- [x] Confirmed WorkManager dependency; no app-owned WorkerFactory/explicit initialization in reviewed paths.
- [ ] Confirm merged-manifest and AndroidX Startup behavior.
- [ ] Finish indirect resource/lifecycle closure and migration tests.
- [ ] Verify binaries/signature/rights and device acceptance.
- No source/build changes; no APK/emulator/device test.


## C8 — Daily Plan compile blocker precisely scoped (2026-12-28)
- [x] Captured exact latest compiler failure: selectedDate unresolved at DailyPlanDashboardV2Preview.kt:600:39.
- [x] Traced parent/child composable boundary and confirmed child has source?.date, not selectedDate.
- [x] Identified correct candidate effect key: LaunchedEffect(selectedWorkspace, source?.date).
- [ ] Apply fix in owning daily-plan source workflow and rerun CI.
- [ ] Re-run Quran page/catalog validation and device acceptance after Kotlin gate passes.
- No source patch in Quran workstream; no APK/emulator.


## C9 — Main sync and corrected verification (2026-12-28)
- [x] Merged PR #251 from main into standalone-quran-app only; main remains unchanged by the merge.
- [x] Verified standalone-quran-app is 84 ahead / 0 behind and differs from main only in the 13 standalone Quran documentation files.
- [x] Confirmed the final Daily Plan effect key is LaunchedEffect(selectedWorkspace); earlier selectedDate/source?.date notes are superseded.
- [x] Exact-main run 52311438277 passed Kotlin, unit tests, Android-test compilation and lint.
- [ ] Finish indirect resource/lifecycle/reference closure and migration tests.
- [ ] Independently verify all relevant package bytes, hashes, signatures and rights.
- [ ] Physical-device acceptance for page utilization, page aspect ratio, gestures and landscape.
- No APK/emulator/device test; Gate 0 remains open.



## C10 — Reader preference and viewport source audit (2026-12-28)
- [x] Enumerated the 38 direct keys in azkar_quran_reader.
- [x] Confirmed separate azkar_quran_reading_settings_v1 JSON keys: reading_preferences, wird_schedule.
- [x] Traced stage 0/1/2 into QVP CONTINUOUS/MAGNIFY and fillHeight behavior.
- [x] Recorded that fillHeight toggles call relayout() and resetView(); MAGNIFY must not call zoomToStep.
- [ ] Complete preference read/write call-site matrix and migration tests.
- [ ] Verify QVP layout geometry and page-area utilization on phone/tablet, portrait/landscape.
- [ ] Complete package byte/signature/license and merged-manifest checks.
- No runtime code/build/APK/emulator/device test; Gate 0 remains open.



## C11 — Upstream QVP 0.11.0 viewport semantics (2026-12-28)
- [x] Inspected exact v0.11.0 source tag and Android QvpPageView/layout/zoom implementation.
- [x] Confirmed fillHeight expands vertical line leading only; no glyph stretch or horizontal text-width increase.
- [x] Confirmed stages 1/2 currently share MAGNIFY + fillHeight; stage 2 removes more chrome/frame but has no separate initial scale.
- [ ] Generate page geometry measurements for representative pages and all phone/tablet orientations.
- [ ] Verify ornament/border bounds, page aspect ratio, touch and overlay alignment.
- [ ] Decide whether stage 1 or focus needs a distinct width-first scale/pan contract.
- No app source/build/APK/emulator/device test; Gate 0 remains open.



## C12 — Selective settings synchronization (2026-12-28)
- [x] Al-Baghawi added to selected-tafsir validation allowlist.
- [x] Added Android save/load regression test for ar.baghawi.
- [x] Appearance reset now restores all native QVP and fallback frame/3D/player controls.
- [x] PR #252 closed unmerged due documentation conflicts; equivalent code/test changes applied directly to standalone-quran-app. Main untouched.
- [ ] Verify on standalone CI; no successful branch build yet.
- [ ] Verify appearance state after process restart on phone/MatePad.
- No APK/emulator/device test.



## C13 — Tafsir preference regression coverage (2026-12-28)
- [x] All five supported tafsir IDs confirmed in domain and reader mappings.
- [x] Instrumentation test now round-trips all five IDs.
- [x] Unknown persisted ID fallback to ar.muyassar is covered.
- [ ] Standalone CI execution pending; branch workflow is not push-triggered.
- [ ] Device test after process restart and offline package switch pending.
- No APK/emulator/device test.



## C14 — Tafsir offline lifecycle hardening (2026-12-28)
- [x] Quranpedia lookup and installed coverage require full package validation after a process restart.
- [x] Added resumable range download for the Al-Muyassar and Quranpedia tafsir workers.
- [x] Retained final pinned SHA-256 verification and atomic store installation.
- [x] Added Android instrumentation fixtures for restart recovery and corrupted package rejection.
- [ ] CI execution pending; workflow has no push trigger for `standalone-quran-app`, and no workflow-dispatch action is available in the current GitHub connection.
- [ ] Real network range support and interruption/restart must be verified in CI/device testing.
- No APK/emulator/device test.



## C15 — Standalone verification run started (2026-12-28)
- [x] Added standalone branch to workflow push allowlist.
- [x] Triggered no-APK/no-emulator verification run #7216 at `18cc0adb838a0126cbdfc6e8e7a7615eec915919`.
- [x] Setup, source-change detection, launcher assets and Tajweed fingerprint steps passed.
- [ ] Kotlin, unit tests, Android test compilation and lint still running at checkpoint.
- Main untouched; no merge.

## C16 — Tafsir lifecycle verification recovery (2026-12-28)
- [x] Run #7216 exposed an Android instrumentation test compile error: `TafsirPackageManifest` has no `availableAyahCount()` method.
- [x] Corrected the fixture assertion to use `TafsirOfflinePackageStore.coverageCount()`.
- [x] Run #7237 (`52325872364`) passed Kotlin/unit tests, Android-test compilation and lint. The Android instrumentation tests were compiled but not executed; emulator job skipped.
- [x] Added JVM tests for correct HTTP 206 range append and safe HTTP 200 full restart when Range is ignored.
- [ ] Run #7242 (`52337272590`) for exact test commit `da8ddc0dc06075704ba1df92ed308c53cd44c432` is queued; await result.
- [ ] Verify invalid Content-Range, transient interrupted-stream retention, and physical network/server behavior.
- No APK, emulator or merge to main.



## C1 — latest evidence update (2026-12-28)
- [x] JVM downloader regression tests cover validated range append, ignored-Range restart, mismatched range rejection and interrupted-stream partial retention.
- [x] Run #7247 passed Kotlin/unit tests, Android test compilation and debug/release lint on its exact head.
- [ ] Run the expanded downloader tests in CI; they were added after #7247.
- [ ] Actual 604-page package bytes/signature, tafsir and audio redistribution rights, complete dependency closure, viewport/device acceptance and full user-flow validation remain open.


## C1 — tafsir package pin evidence
- [x] Compared all four Quranpedia worker pins with `quran-content/tafsir-catalog.json` archive size/hash declarations and Git tree file sizes.
- [x] Corrected stale pins and added a JVM pin-regression test.
- [ ] CI and byte-level archive verification remain pending.
