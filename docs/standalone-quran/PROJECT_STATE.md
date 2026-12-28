# Quran Replacement — Project State

- Status: Gate 0 remains open. Passes 1–2 and focused Pass 3 dependency/calendar/content metadata audits are documented.
- Working branch: `standalone-quran-app`.
- Latest main baseline synchronized into this branch: `2db77c0e9906ee6a36da2b465989dd106e018dbe`.
- Product outcome: new Mushaf replaces current Azkar reader only after feature parity, quality gates, migration tests and explicit user approval.
- Architecture: one canonical reusable Quran implementation with two hosts: Azkar-integrated and standalone Android.
- Azkar host: reuse existing Azkar calendar/time/date system for awrad, khatma, memorization/revision schedules and reminders. No second calendar/time engine.
- Standalone host: independent identity, storage, lifecycle and calendar/time adapter; no Azkar runtime dependency.
- Awrad center: multiple custom plans, schedule, actual reading progress, partial/multi-session completion, khatma, catch-up, reports and reminders.
- Memorization/revision/tasmee': hide/reveal, partial masking, tests, attempts and cautious audio comparison; no unsupported tajweed scoring.
- Future sync: planned only. Stable IDs, versioned records, progress events, offline queues, conflict handling, export/import and security boundaries are documented. No cloud provider/account/network sync implemented or approved.
- Current Azkar Mushaf remains intact as rollback. No application source code changed in this milestone.
- Main merge: prohibited until all gates pass and the user explicitly approves.
- APK: not requested; none produced. Emulator/device testing: not started.
- Pass 1: `FEATURE_AUDIT_PASS_1.md`.
- Pass 2: `CURRENT_MUSHAF_COMPLETION_AUDIT.md`, `READY_MUSHAF_AND_DESIGN_RESEARCH.md`.
- Pass 3 module/dependency map: `GATE0_DEPENDENCY_MAP.md`.
- Pass 3 calendar adapter contract: `CALENDAR_TIME_ADAPTER_CONTRACT.md`.
- Pass 3 content metadata audit: `CONTENT_PACKAGE_AUDIT_PASS_3.md`.
- Execution contract: `IMPLEMENTATION_PROMPT.md`.
- Checkpoints: `CHECKPOINTS.md`.
- Future sync plan: `SYNC_ARCHITECTURE.md`.
- Confirmed build architecture: only `:core-domain` and `:androidApp` exist. Quran UI/data/workers are predominantly inside `:androidApp`; `QuranReaderScreen.kt` is monolithic. No standalone host/module exists yet.
- Confirmed key dependencies: Kotlin 2.0.21 / AGP 8.7.3 / JDK 17; QVP 0.11.0 AAR is downloaded by a custom Gradle task and SHA-256 pinned; Quran text artifact is `ws.quran:quran-text:0.1.0`.
- Confirmed Azkar calendar integration points: `currentDailyPlanOperationalDate`, `IslamicCalendarEngine`, `IslamicCalendarPreferencesStore`, `DailyPlanV2MonthCalendarDataSource`, V2 recurrence/projection, `DailyPlanQuranRuleRepository`, `QuranPlanSessionContext`, and `DailyPlanAlarmScheduler`.
- Confirmed content metadata: content branch `quran-content` at `2b672955af9187e818331e2c0f3962a601bfc3b8`; Tanzil text and QVP page hashes are pinned; Quranics V5 report has 6,232 aligned ayahs with four segmentation and two orthographic exceptions; four Quranpedia tafsir manifests claim 6,236/6,236 coverage; Al-Muyassar report lists 6,236 entries.
- Content evidence boundary: binary package bytes and inner hashes have not been independently rechecked in this session; catalog signature has not been cryptographically verified; tafsir edition redistribution rights remain open. See `CONTENT_PACKAGE_AUDIT_PASS_3.md`.
- Confirmed privacy blocker: Quran reflections use ordinary private SharedPreferences; decide and test private/encrypted storage migration before standalone extraction.
- Open release blockers: transitive dependency/call-site closure, feature parity, package byte/hash/signature/license verification, viewport utilization, gestures/crashes/settings/landscape, end-to-end daily-plan completion, Share Studio, migration/rollback, accessibility and device acceptance.
- Latest verified work-branch HEAD: `09e3769b3f35d7524d9afb29b07ace5bc669a9de` (40 commits ahead of main, 0 behind at verification).
- Pass 4: expanded source inventory and direct integration trace; see `GATE0_DEPENDENCY_MAP.md`. The complete transitive call-site graph is still open.
- Next action: finish source/call-site closure and package byte/signature/rights evidence; then fix current reader P0 viewport/progress defects before Gate 1 extraction.


## Pass 5 status — 2026-12-28
- Audit start ref: work branch `9cf4dc385ea599c4fc8d0b66edc912ddb349d199`; latest main baseline remains `2db77c0e9906ee6a36da2b465989dd106e018dbe`.
- Repository source inventory and direct runtime boundary review expanded to 81 Quran-related Kotlin/Kotlin-DSL paths plus associated resources, workflows, scripts, assets, tests and provenance docs.
- Main host ownership is now clearer: `MainActivity` owns navigation, Azkar calendar/daily-plan/session, page-progress callback and personal-dhikr export; the reader owns extensive local preferences and constructs most Quran data/player stores.
- Extraction must not relocate host calendar/reminders/personal dhikr or copy the app manifest wholesale. Split the monolithic reader before moving it.
- **Gate 0 remains open:** exhaustive reference closure, local preference migration, binary hash/signature verification, redistribution rights, viewport/crash/gesture acceptance and end-to-end plan progress remain unproven.
- No app source/build files changed; no Gradle build, APK, emulator or main ref update.


## Pass 6 — 2026-12-28
- Rechecked refs: main=2db77c0e9906ee6a36da2b465989dd106e018dbe; standalone-quran-app=85459199228606313b589d058f811dc2e1673b4f.
- GitHub compare metadata is inconsistent: ahead=49/behind=1/status=diverged while merge base equals the exact main SHA and the file delta lists only 13 standalone Quran documentation files. No ancestry-sensitive operation is authorized until parent-chain evidence resolves this.
- Pass 6 traced reader-local preference families and independent Quran persistence stores, worker creation in the two download dialogs, manifest host components/backup setting, and QVP Gradle pin.
- Migration candidates include azkar_quran_reader, azkar_quran_reading_settings_v1, azkar_quran_reflections, azkar_quran_library and azkar_quran_download_center plus audio/package filesystem state. See Pass 6 in GATE0_DEPENDENCY_MAP.md.
- Standalone manifest must be purpose-built: current manifest has allowBackup=true and Azkar-only services/receivers/widget/FileProvider declarations.
- Gate 0 remains open; no application source/build change, build, APK, emulator or device test. Main untouched.
- Next: resolve branch ancestry discrepancy; complete repository-wide reference/resource/preference/data-directory closure; then binary integrity/signature/rights evidence. Do not start module extraction before Gate 0.


## Pass 7 — latest main synchronization
- Latest main baseline synchronized: d084af600784530a345ccc59704283903464b402.
- The main QVP correction (c609d829) was inspected and merged into the working branch. In MAGNIFY mode, the host skips zoomToStep because QVP changes to STEPPED/reflow; other zoom modes retain step selection.
- Working branch merge commit: 8a648966ace4404f2aa6724f37aee34af2d63224; compare after merge: 55 ahead / 0 behind; only docs/standalone-quran/* differ from main.
- Main's Kotlin/tests/lint verification check was in progress at inspection; signing check was skipped. No APK or emulator run was started here. The viewport fix remains unaccepted on physical devices.
- Main untouched by this session. Gate 0 remains open; no extraction/build/APK/emulator.


## Pass 8 — CI finding
- Main verification run 52308767442 failed at Kotlin compilation: DailyPlanDashboardV2Preview.kt:600:39 has unresolved reference 'presentation' (release compile task; debug compile reports the same error).
- This file was not part of the five-commit main delta that introduced the QVP magnify correction. Track it as a separate mainline build blocker; no unrelated source edit was made in the Quran workstream.
- Tajweed payload check passed. Quran catalog/page archive checks were skipped by the workflow source-change detector. APK, emulator and signing-key checks were skipped; no APK was created.
- The QVP fix remains source-reviewed only, not CI-verified or device-accepted.


## Pass 9 — 2026-12-28
- Synced latest main head cb92fdd45c8e109ec26d0ea6fedacd5e6f57541e into the isolated Quran workstream.
- Current Mushaf layout source dimensions: reader top bar 40dp, unified footer 38dp, page-jump/surah picker cards 34dp. Redundant page insets removed; native QVP page rendering and verse geometry retained.
- Daily Plan Kotlin scope issue corrected on main: LaunchedEffect uses selectedDate, not presentation.date.
- Exact-main CI run 52310514220 is queued. Intermediate verification runs were skipped/cancelled; no passing verification claim.
- Work branch merge commit f4f49b12ab79f6ed95113d243c56245a5ccdb901; compare 68 ahead / 0 behind, with only 13 standalone Quran documentation paths as the delta.
- Gate 0 remains open. No build/APK/emulator/device test. Main untouched by this session.


## Pass 10 — data and storage ownership
- Recorded durable Quran data roots: quran-ws/madinah-pages-data-v0.7.0; quran-ws/ornaments-data-v0.7.0; quran-ws/tajweed-v0.3.0; quran/offline-hafs-package.zip; quran/recitations; quran/tafsir; and cache/quran-share (temporary).
- Reader preference scan found 38 keys under azkar_quran_reader; separate stores exist for bookmarks/search history, reflections, reading settings/wird, and download-center catalog URL. These all require explicit migration contracts.
- Current manifest has allowBackup=true and a FileProvider exposing cache/quran-share only. Standalone manifest and backup policy must be purpose-built; reflections need deliberate privacy/export treatment.
- WorkManager 2.10.0 is present; no app-owned WorkerFactory/explicit initialize call was found in the inspected paths. Merged manifest/startup confirmation remains open.
- Amiri font carries OFL 1.1 notice. Tanzil asset notice says text data is not bundled in this app source at this path; revalidate exact release notice before bundling.
- Gate 0 remains open; no source/build changes or runtime tests.


## Pass 11 — compile gate diagnosis
- Exact-main run 52310514220 failed: DailyPlanDashboardV2Preview.kt:600:39 unresolved reference selectedDate in DailyPlanDashboardV2Content. The parent Screen owns selectedDate; the child receives source?.date. Correct scope-safe effect key: LaunchedEffect(selectedWorkspace, source?.date).
- No source patch was made in the Quran workstream. Keep the daily-plan compile correction separate.
- Tajweed payload check passed; QVP page package/catalog/Tanzil validation were skipped. Kotlin/tests/lint failed; signing/APK/emulator jobs skipped.
- Viewport change remains unverified by CI and device. Gate 0 open.


## Pass 12 — main synchronization and corrected verification (2026-12-28)
- Rechecked refs: main remains 3dc0301b3badce9b459c78f888d023b7578fa263; standalone-quran-app is c64f470ec11e51e1acecbe68d98070e26dd4dd85.
- Merged PR #251 (main -> standalone-quran-app) into the work branch only. The six main commits are now in the work branch; main was not modified by this merge.
- Branch comparison is now 84 commits ahead / 0 behind; merge base equals current main. The only branch-specific paths relative to main remain the 13 docs/standalone-quran files.
- The corrected Daily Plan effect now keys on selectedWorkspace only. The earlier selectedDate/source?.date diagnosis is superseded by the final mainline correction.
- Exact-main workflow 52311438277 passed Kotlin compilation, unit tests, Android-test compilation, and lint. QVP/Tanzil source-validation steps were skipped because the run did not detect those source changes; the separate Tajweed payload check passed.
- PR workflow 52314219968 completed successfully but skipped the Kotlin/tests/lint job; use the exact-main run above as the code-verification evidence.
- No APK, emulator, or physical-device test was run. Mushaf viewport utilization, gestures, rendering and landscape behavior remain unaccepted pending device review.
- Gate 0 remains open. No Quran extraction or new Quran runtime implementation was made in this pass.



## Pass 13 — reader preferences and viewport source audit (2026-12-28)
- Enumerated 38 direct QuranReaderScreen.kt keys in azkar_quran_reader; the exact key inventory is recorded in GATE0_DEPENDENCY_MAP.md Pass 12.
- Confirmed a second independent settings file, azkar_quran_reading_settings_v1, with JSON keys reading_preferences and wird_schedule; this repository also persists paper theme, landscape, tajweed, difficult-word color, tafsir selection and scheduled-surah rules.
- Confirmed stage 0 uses QVP default/CONTINUOUS fit; stages 1 and 2 request MAGNIFY plus fillHeight=true. Stage 1 retains its compact control footer; stage 2 removes footer/frame and keeps a focus-exit action.
- fillHeight expands printed line leading without stretching glyphs; changing it invokes QVP relayout/reset. No explicit host global-scale calculation exists in the inspected path. Actual page-area utilization remains unmeasured and device acceptance is open.
- No source/build code changed. Gate 0 remains open; no APK/emulator/device test.



## Pass 14 — upstream QVP layout semantics (2026-12-28)
- Reviewed upstream QVP 0.11.0 source at commit 3b65c408c4e97c8ad852379669a29c41fb121503; the annotated Git tag is reported validly signed by GitHub. AAR bytes are not independently re-hashed in this pass.
- Confirmed fillHeight only opens vertical leading between printed lines; it does not enlarge horizontal text width or stretch glyphs. Printed-page fit uses the native fit matrix and preserves aspect ratio.
- Current host stages 1 and 2 share MAGNIFY + fillHeight. Stage 2 removes frame/footer chrome, but no distinct width-first initial magnification exists. Landscape can remain height-limited and visually narrow.
- This is the next P0 viewport investigation, not a confirmed visual defect measurement. Need geometry measurements and device acceptance before altering layout.
- No runtime code/build change; Gate 0 remains open.



## Pass 15 — latest main settings fixes applied selectively (2026-12-28)
- main advanced after the prior checkpoint by six commits (tafsir preference validation, Al-Baghawi persistence test, complete appearance reset, and documentation).
- A PR attempting to merge main wholesale into standalone-quran-app was non-mergeable due to overlapping documentation changes. PR #252 was closed unmerged; no changes were merged into main.
- Applied the three runtime/test changes selectively on standalone-quran-app:
  1. selectedTafsirId validator now accepts ar.baghawi, matching the supported tafsir repository.
  2. Added baghawiTafsirChoicePersists() Android regression test.
  3. «استعادة الافتراضي» resets QVP ornaments/style/ayah marks/surah header/page frame as well as the existing fallback-frame/3D/player options.
- These source edits are committed on the standalone branch only. They have not yet been built or executed on the standalone branch.
- The upstream exact-main CI result from the earlier run does not verify these newly synchronized commits. A fresh standalone-branch CI run is still required.
- No APK/emulator/device test. Viewport geometry and Gate 0 remain open.



## Pass 16 — Tafsir preference regression coverage (2026-12-28)
- Expanded the Android instrumentation test from a Baghawi-only round trip to all five supported IDs: ar.muyassar, ar.saddi, ar.ibn-kathir, ar.tabari, ar.baghawi.
- Added a persisted unknown-ID fallback test to ensure corrupted/obsolete saved values safely resolve to ar.muyassar.
- The selected-tafsir ID set is consistent across the domain validator, reading-settings repository fallback, and reader UI package/book mappings for all five IDs.
- Commit: a5139110751e171ce2ede6f57bf7fbf4c80949f0.
- CI has not run on this branch after the latest test change. The workflow supports manual dispatch and pull requests; ordinary pushes to standalone-quran-app do not trigger its verification job. No PR to main was opened solely to trigger CI.
- No APK, emulator, or device test. Main remains untouched; Gate 0 remains open.



## Pass 17 — Tafsir offline lifecycle hardening (2026-12-28)
- Fixed a real integrity gap: Quranpedia commentary lookup and installed coverage previously trusted the stored manifest count without revalidating the package after process restart. They now route through `installedManifest()`, which verifies the complete archive, all 114 surah payload byte counts and SHA-256 values, ayah keys/counts, and aggregate digest before reporting coverage or exposing commentary. The validated manifest is cached for the process.
- Added `PinnedHttpFileDownload`: immutable SHA-pinned packages now retain partial files on transient I/O failure and request the remaining byte range on retry. It validates HTTPS redirect hosts, HTTP 206 Content-Range start/end/total, chunk length, expected final size, and still requires the pinned SHA-256 before installation. If the server ignores Range and returns 200, the file is safely restarted rather than appended.
- Updated both QuranEnc Al-Muyassar and Quranpedia tafsir download workers to use the resumable downloader. A stopped/cancelled request may retain a partial cache file for a later retry; incomplete or untrusted files are never installed.
- Added Android instrumentation coverage for a complete 6,236-ayah Quranpedia fixture surviving store recreation and for a corrupted installed archive being rejected after reopening the store.
- Existing coverage audit: the Ibn Kathir package builder explicitly expects eight missing Dar al-Kutub ayahs and supplements only those exact keys from the separately identified Quranpedia book 136, preserving fallback provenance; no synthetic or guessed commentary is created. The current package gate requires 6,236 verified records.
- CI/build/device execution remains pending. No APK, emulator, or device test. Main remains untouched; Gate 0 remains open.



## Pass 18 — CI verification enabled (2026-12-28)
- Added `standalone-quran-app` to the Android verification workflow's push branch allowlist. A commit marked `[verify]` now runs Kotlin/unit tests, Android test compilation, and debug/release lint on this work branch; this path does not build an APK or run an emulator.
- Triggered verification run #7216 / run ID `52321149571` for source head `18cc0adb838a0126cbdfc6e8e7a7615eec915919`.
- At checkpoint update, CI passed checkout, JDK, Gradle setup, Android SDK setup, launcher asset checks, branch change detection, and Tajweed payload/fingerprint validation. Kotlin/tests/lint job was still running; no result claimed yet.
- Main remains untouched. Branch comparison at this checkpoint: 126 commits ahead / 18 behind. Do not merge or sync wholesale; resolve divergence selectively.
- No APK, emulator, or device test.

## Pass 19 — verification recovery and download-range regression tests (2026-12-28)
- The first standalone verification run #7216 failed in the Android instrumentation test source because the test called `availableAyahCount()` on `TafsirPackageManifest`, which does not expose that API. Corrected the assertion to use the store's public `coverageCount()` path.
- Follow-up run #7237 / `52325872364` passed the Kotlin/unit-test/Android-test-compilation/lint job on commit `25ec396acf47f488d6072c658b510bf7c0f8582b`. This confirms compilation of the instrumentation fixtures; emulator instrumentation execution was skipped and is not claimed.
- Added a transport seam to `PinnedHttpFileDownload` and JVM unit tests for validated HTTP 206 append behavior and safe restart when a server ignores Range with HTTP 200.
- Latest test commit: `da8ddc0dc06075704ba1df92ed308c53cd44c432`. Verification run #7242 / `52337272590` is queued for this exact head; its result is pending.
- No APK or emulator was run. `main` remains untouched; standalone branch remains isolated. Gate 0 remains open.
- CI trigger checkpoint: validate the transport-injected range downloader and its new JVM regression tests at the current branch head; no release artifact is requested.


## Pass 20 — range-download failure-path coverage and CI confirmation (2026-12-28)
- Rechecked the latest branch head: `ad9d6acac992a104834af88e22a3ad3b6687d6d9`; latest `main` head is `d4b3534915b3a51100db24f884b2c44c0b7c22e9`. GitHub compare reports 138 ahead / 41 behind and `diverged`; no merge, rebase or main update performed.
- Verification run #7247 / `52337422437` completed successfully on the exact branch head. The job ran Kotlin/unit tests, Android test compilation, Kotlin compilation and debug/release lint. The unit-test task completed successfully; the Android instrumentation source compiled but the emulator job was skipped.
- The run also passed launcher asset and Tajweed payload/fingerprint checks. Quran package source-validation steps were skipped because this commit did not change those sources.
- Added two focused JVM regression cases: reject a mismatched HTTP 206 Content-Range without altering the existing partial file, and preserve bytes received before a simulated transient stream interruption. These additions are not yet CI-verified at this checkpoint.
- The prior two tests remain: append only a validated byte range, and restart from byte zero when the server ignores Range with HTTP 200.
- Gate 0 remains open. Actual package archive re-hashing/signature verification, rights review, complete dependency closure, viewport/device acceptance and end-to-end user-flow validation remain outstanding.
- No APK, emulator or physical-device test was run. `main` remains untouched.

- Verification trigger: `[verify]` commit requested for the two new downloader failure-path tests at head `0e1f64de7c6eaf24bff9ee17315047cad8e42e26`; no APK or emulator requested.


## Pass 21 — Quranpedia tafsir archive pin correction (2026-12-28)
- Cross-checked all four Quranpedia tafsir download worker pins against the live `quran-content/tafsir-catalog.json` and Git tree file sizes.
- Found all four archive sizes and SHA-256 values in the worker were stale and did not match the currently published archive catalog. This would reject valid downloads at size/SHA verification.
- Corrected Baghaوي, Saadi, Tabari and Ibn Kathir pins to the catalog's `archiveSizeBytes` and `archiveSha256` values.
- Added a JVM regression test that locks all four package IDs, sizes, archive hashes and complete 6,236-ayah target counts to the reviewed pins.
- This is a source-metadata correction; actual archive bytes have not yet been downloaded and independently re-hashed in this environment. The remote catalog/tree metadata is the evidence used here.
- Verification of this correction is pending. No APK, emulator or device test; `main` remains untouched.

- Verification trigger: `[verify]` commit queued after correcting all four Quranpedia archive pins and adding the package-pin regression test; no APK or emulator requested.
