## Scope ownership update — 2026-12-08 18:30 UTC

- Bubble and side-curtain implementation, including PR #31 and all directly related files, is owned by the user's separate conversation. Do not edit or merge those files from this workstream.
- This workstream owns Prayer/Adhan, Mushaf, core Dhikr/Daily Plan excluding bubble/curtain, import/editorial safety, Widget Studio, Settings Studio, visual system, integration and QA.
- Do not claim independent agents are running. The role matrix describes review responsibilities only unless an actual agent runtime produces attributable reports.
- Shared-file ownership must be explicit before implementation. Helpers/reviewers do not merge; integration requires exact commit, diff and test evidence.
- Current verified main at this checkpoint: `8d315638a4c4488fa488c6fb76a5c6dc787dc692`. Product remains `0.3.0-dev` / build `10`; Debug only.
- PR #28 and PR #30 are merged; PR #29 is closed unmerged; PR #32 is open with successful PR workflow #1856 but no proof of catalog publication or device acceptance.
# Azkar Agents — Active Task Board

**Repository:** https://github.com/Mohammedazizhedia/Azkar  
**Coordinator:** Central Project Manager (ChatGPT)  
**Baseline checked:** 2026-12-07 07:50 UTC  
**Current branch:** `main`  
**Latest code-bearing source checkpoint:** `ea25f9134fd90ccb32a86d1410d70661b5456404`  
**Note:** subsequent commits reconcile documentation only; source checkpoint and version/build are unchanged.  
**Product version:** `0.3.0-dev` · **Build:** `10`

> This board defines specialist workstreams and ownership boundaries. It does not claim that independent background agents or parallel workers have been launched. Work is coordinated centrally, with separate reviews and explicit acceptance gates.

## Global rules

- [ ] Inspect existing implementation and tests before changing code.
- [ ] Preserve counters, notes, favorites, custom groups, trash, widget settings, content revisions, and existing package identity.
- [ ] Never silently alter Quranic/prophetic text, diacritics, virtues, sources, or attribution.
- [ ] Imported religious content remains DRAFT / unverified until human review.
- [ ] Keep Android evaluation output Debug-only. Do not generate Release APKs.
- [ ] Do not increment BUILD_NUMBER for documentation or source edits; increment only for an explicitly requested evaluation build.
- [ ] No build dispatch until the user requests an evaluation build.
- [ ] Do not claim device, emulator, Huawei trust, or HarmonyOS validation without evidence.
- [ ] Keep changes small, tested, and documented. Avoid concurrent edits to the large `MainActivity.kt`.

## Specialist workstreams

### A — Central Project Manager / Integrator
- [ ] Reconcile stale status fields across `PROJECT_STATE.md`, `README.md`, `docs/HANDOVER.md`, `docs/ROADMAP.md`, and `docs/RELEASE_HISTORY.md`.
- [ ] Keep this board and the master GitHub roadmap issue synchronized.
- [ ] Review cross-feature dependencies and approve integration only after tests.

### B — Content Import & Adhkar Agent — P0
- [ ] Reproduce file import with JSON, CSV, XLSX from Android SAF on Samsung and Huawei providers.
- [ ] Verify MIME type, display-name fallback, URI read access, file-size limits, Arabic UTF-8/BOM, and error visibility.
- [ ] Test real Excel/LibreOffice XLSX files, including shared strings, inline strings, blank cells, multiple worksheets, and provider variations.
- [ ] Verify imported packages stage as DRAFT and never overwrite approved content or user counters.
- [ ] Add instrumentation tests for picker-to-stage flow and error/cancel cases.
- [ ] Improve parsing off the main thread if measurements show blocking; keep UI state updates on the main dispatcher.
- [ ] Preserve all source text verbatim; do not load the user's next adhkar batch until it is supplied.

### C — Prayer & Adhan Agent — P0
- [ ] Audit the complete prayer setup flow: city, coordinates, timezone, calculation method, Asr method, adjustments, and manual fallback.
- [ ] Compare calculated times with official Egyptian city/date tables across multiple seasons and cities.
- [ ] Test alarm scheduling, exact/inexact fallback, reboot, timezone/date changes, Doze, and permission denial.
- [ ] Test selected audio URI persistence, foreground playback, stop/completion, audio focus, and per-prayer mapping.
- [ ] Keep calculations clearly labelled as estimates; do not imply official certification.
- [ ] Document HarmonyOS-native Adhan as a separate implementation.

### D — Android Architecture & Runtime Agent
- [ ] Map the 67 Kotlin production files and identify oversized presentation/state boundaries.
- [ ] Review lifecycle, state restoration, background work, exceptions, and startup behavior.
- [ ] Extract small, testable components incrementally; do not rewrite the app wholesale.
- [ ] Preserve application ID `ai.bfb.azkar` and Debug suffix `.debug`.

### E — UI/UX & Accessibility Agent
- [ ] Validate Arabic-first RTL on phone and tablet, including landscape and font scaling.
- [ ] Audit Home Studio, Daily Plan, adhkar tree, reading/counter, Settings Studio, Prayer Dashboard, and Widget Studio.
- [ ] Verify each visible control has a working action and clear feedback.
- [ ] Check contrast, touch targets, screen-reader labels, text clipping, scrolling, and empty/error states.
- [ ] Keep the approved Spiritual Futurism direction and avoid large decorative whitespace.

### F — Data Safety & Security Agent
- [ ] Inventory every persistence store and user-owned field.
- [ ] Test malformed/corrupt storage recovery without silently replacing data with empty defaults.
- [ ] Review backup policy, plaintext notes, URI permissions, imported-file limits, and logs.
- [ ] Review Android permissions and Huawei installation/signing continuity.
- [ ] Never request, expose, or commit secrets or signing material.

### G — QA & Compatibility Agent
- [ ] Review all 30 JVM test files and 15 instrumentation test files; identify missing coverage.
- [ ] Maintain a reproducible regression matrix for import, counters, groups, Daily Plan, prayer, Adhan, widgets, and settings.
- [ ] Run JVM tests, instrumentation, lint, and Debug build only when authorized.
- [ ] Separate CI evidence from real Samsung/Huawei device acceptance.

### H — HarmonyOS Feasibility Agent
- [ ] Confirm native HarmonyOS source is absent from the current repository.
- [ ] Produce a separate ArkTS/ArkUI architecture and feature parity plan.
- [ ] Do not represent Android APK compatibility as a native HarmonyOS implementation.


### I — Adhkar Encyclopedia Editorial & Source Verification Agent — P0
- [ ] Audit every worksheet and every record in the user's uploaded encyclopedia; preserve source wording and original rows.
- [ ] Verify Qur'anic text against a trusted mushaf source and hadith wording/attribution/grade against primary or authoritative hadith references; distinguish text authenticity from claimed virtues.
- [ ] Label each record explicitly: موثوق / غير موثق / اجتهاد, with evidence, exact source, volume/page or hadith identifier, and review date; never upgrade a claim without evidence.
- [ ] Research missing requested items (including Hizb al-Nasr, Hizb al-Bahr, Hizb al-Ikhfa, Fath al-Aqfal, al-Mishishiyya, and Salat al-In'am); preserve variant recensions separately and mark unresolved items rather than reconstructing text.
- [ ] Include the user-supplied Salat al-Madad as user-provided ijtihadi wording, not a Prophetic hadith; do not add other user-restricted texts without explicit approval.
- [ ] Produce a reviewed workbook plus a machine-readable, source-attributed content package and a discrepancy report. No sacred-text normalization or deletion.

### J — Settings Studio & Personalization Agent — P1
- [ ] Audit every setting against actual behavior, persistence, defaults, inheritance, reset, preview, and accessibility.
- [ ] Organize settings into collapsible RTL-first sections with an icon and clear description for every item; support global and screen-specific overrides.
- [ ] Test fonts, Arabic typography, sizes, colors, contrast, motion, haptics, audio, counters, prayer, widgets, and data controls.
- [ ] Remove or label inert controls; preserve existing user preferences and provide safe migration tests.

### K — Quran / Mushaf Integrity Agent — P1
- [ ] Audit the Quran reader, surah/ayah navigation, last-position persistence, search, offline availability, and typography.
- [ ] Verify every Arabic ayah and basmala placement against an identified trusted mushaf dataset; record dataset provenance, edition, license, and checksums.
- [ ] Keep translation/tafsir clearly separated from the Arabic mushaf; verify licensing before bundling or downloading.
- [ ] Add integrity tests for surah/ayah counts, ordering, text hashes, basmala handling, and offline operation. Never generate missing Quran text.

### L — Visual System & Cross-App UI Agent — P1
- [ ] Establish a coherent design-token and component inventory for Spiritual Futurism across Home, Adhkar, Prayer, Quran, Widgets, and Settings.
- [ ] Review visual hierarchy, density, whitespace, cards, icon artwork, motion, responsive tablet layouts, light/dark themes, and RTL/LTR.
- [ ] Ensure shared typography and per-screen/per-card overrides behave consistently; maintain readable contrast and touch targets.
- [ ] Provide screen-by-screen findings and implementation acceptance criteria; do not mark design complete without phone/tablet evidence.

## Execution order and exit gates

1. **P0 — Baseline and documentation integrity:** align status to version 0.3.0-dev/build 10; preserve the known CI evidence and signing warning.
2. **P0 — File import:** reproduce the reported failure end-to-end; add tests before changing the import pipeline.
3. **P0 — Prayer and Adhan runtime:** audit scheduling/audio behavior and calculation accuracy; device checks remain explicitly pending.
4. **P1 — Core adhkar and data safety:** verify hierarchy, edits/reordering, target-count preservation, swipe-to-hide/Undo, favorites, trash, custom groups, and persistence.
5. **P1 — Home/Daily Plan and Settings Studio:** verify reminder lifecycle, exact task navigation, customization persistence, RTL, and tablet layout.
6. **P1 — Widgets and Quran:** validate multi-instance behavior, widget actions, offline content integrity, and source/licensing boundaries.
7. **P2 — Accessibility, performance, privacy/security, and compatibility:** close critical/high findings and document accepted limitations.
8. **P2 — HarmonyOS native plan:** separate ArkTS/ArkUI implementation and device test strategy.
9. **Evaluation gate:** only after user authorization, dispatch Debug-only workflow, record exact SHA, results, APK/ZIP artifacts, checksums, and signing fingerprint. Physical-device acceptance is separate.

## Verified baseline facts

- Repository is public and connected with read/write permission; default branch is `main`.
- Latest code-bearing source checkpoint is `e8442497a5c69a2cf38713addea2bee2f8d894f1`; documentation reconciliation commits follow it.
- The last verified source/build commit is `24fcb2c7bf67748a2b81ea38a70761750b65c8c5`; subsequent commits include Android source and test-source changes, so the old build evidence does not validate current HEAD.
- GitHub Actions run #1325 succeeded on build commit `24fcb2c`: 151 JVM tests passed; instrumentation sources compiled; emulator execution was skipped; lint had 0 errors and 33 warnings; Debug APK, version metadata, signature verification, ZIP, and checksums were uploaded.
- Version `0.3.0-dev`; `BUILD_NUMBER=10`; Android Debug application ID `ai.bfb.azkar.debug`.
- Debug signing certificate differs from build 8. Do not assume update-over-install compatibility; do not tell the user to uninstall before backing up local data.
- Import source supports JSON, CSV, and first-worksheet XLSX; legacy `.xls` is explicitly unsupported. Android picker-to-stage flow has no dedicated instrumentation coverage in the current test tree.
- Prayer calculations are offline estimates; multi-date/multi-city official comparison and device scheduling tests remain open.
- Local Adhan audio selection/playback source exists; physical playback and alarm behavior are not verified.
- The repository contains Android Kotlin/Compose source only; no native HarmonyOS/ArkTS source was found.

## Current active item

**B-01: Reproduce and repair the reported adhkar file-import failure.**

Do not mark complete until the exact failure is reproduced or isolated, the fix has automated coverage, and a current authorized validation run passes.


## Updated coordination checkpoint — 2026-12-06 17:30 UTC
- Audited current GitHub main HEAD: `3fa4794b5d546183906cf85eaa32f990f14b7d2f`. Recent commits through this HEAD are documentation-only.
- Latest Actions entries #1340–#1345 are marked `skipped` because these are documentation pushes; they are not new application builds or test runs. Last verified application evaluation remains build 10 / run #1325 on source SHA `24fcb2c7bf67748a2b81ea38a70761750b65c8c5`.
- The task board is a plan/ownership map, not evidence that autonomous background agents have run. At this checkpoint, no new import fix, workbook edit, source integration, or device validation is recorded.
- Added specialist roles I–L: encyclopedia editorial/source verification, Settings Studio, Quran/mushaf integrity, and cross-app visual system.
- **Active sequence:** B-01 reproduce import failure → I-01 finish and source-audit workbook → export approved content package → integrate via existing DRAFT/review/approval lifecycle with preservation tests → K Quran integrity → J/L UI and settings work. Prayer/Adhan remains parallel P0 validation.
- Content integration gate: no workbook content is copied into approved app data until the reviewed workbook and machine-readable package pass source checks, duplicate/variant checks, schema validation, and explicit human review. Keep imported content DRAFT until approval.
- The uploaded workbook was discoverable in this conversation but its parsed content was not readable through Files; Excel editing/analysis was unavailable in the previous attempt. Therefore the workbook remains unchanged and no content package has been produced.


## Execution update — 2026-12-06 17:55 UTC
- [x] B: inspect the exact uploaded XLSX package structure and confirm the import failure mechanism.
- [x] B: implement multi-worksheet XLSX intake on main; skip the index, consolidated duplicate sheet, and development map; parse the nine category worksheets.
- [x] B: preserve original Arabic text cell content, benefits, source, file-supplied documentation status/notes, worksheet and row provenance, and raw repetition wording. Ambiguous repetition wording is marked EDITORIAL_REVIEW_REQUIRED rather than guessed.
- [x] B: add regression coverage for multi-sheet workbooks, consolidated-sheet exclusion, status mapping, and exact whitespace preservation.
- [x] B: port CSV groupName recognition and JSON staging size-limit alignment from superseded draft PR #3.
- [ ] B: run unit tests/full JVM suite and Android SAF end-to-end tests. Do not call importer fixed until these pass.
- [ ] I: finish full editorial/hadith/Quran review and generate reviewed XLSX + attributed JSON package. No workbook edit or content merge has happened yet.
- [ ] J/K/L: continue Settings, Mushaf, and visual audits; track evidence in issues #5–#7.
- Coordination: issues #4–#7 now track import validation, Quran integrity, Settings Studio, and cross-app UI respectively.
- Build policy: no new APK/build was dispatched in this update.


### Live issue map — 2026-12-06 18:00 UTC
- [ ] Importer validation and Android SAF: [Issue #4](https://github.com/Mohammedazizhedia/Azkar/issues/4)
- [ ] Quran/mushaf integrity: [Issue #5](https://github.com/Mohammedazizhedia/Azkar/issues/5)
- [ ] Settings Studio audit: [Issue #6](https://github.com/Mohammedazizhedia/Azkar/issues/6)
- [ ] Cross-app visual system: [Issue #7](https://github.com/Mohammedazizhedia/Azkar/issues/7)
- [ ] Encyclopedia editorial verification and reviewed export: [Issue #8](https://github.com/Mohammedazizhedia/Azkar/issues/8)
- [ ] Prayer times and Adhan scheduling/playback validation: [Issue #10](https://github.com/Mohammedazizhedia/Azkar/issues/10)


### M — External Settings References Review (Dropbox) — P1
- [x] Inspect both user-provided Dropbox Markdown documents and confirm shared-link targets.
- [x] Compare supplied paths, settings model, themes, UI snippets, Quran placeholder, and floating-bubble implementation with the current Android module.
- [x] Record compatibility findings and safe reuse decisions in `docs/DROPBOX_SETTINGS_REFERENCES_REVIEW_2026-12-06.md`.
- [ ] Settings Studio specialist: create a control-to-model-to-persistence matrix using the existing `AppSettings` and `SharedPreferencesSettingsRepository`; add missing round-trip/reset/preview tests before changing UI.
- [ ] Android runtime specialist: deliver a separate floating-bubble feasibility and lifecycle proposal for target SDK 35; do not implement until permission, start/stop, notification, background-start, and Huawei checks are accepted.
- [ ] Project Manager: integrate only accepted requirements; reject duplicate DataStore, stale Home/Quran replacements, and any migration that risks existing preferences.


## Documentation sync — 2026-12-06 19:46 UTC
- Updated `PROJECT_STATE.md` and `ROADMAP.md` with the confirmed version/build 0.3.0-dev / 10, Dropbox Mushaf code-review decisions, 13-stage checklist ratios, delivery estimates, and current validation gates.
- Documentation commits: `2cd4c35` (Project State) and `0c8870a` (Roadmap); current HEAD is `0c8870a81ec985330e71f78ff4fd2a7bcd239ac2`.
- No source code, APK, content package, or user data changed. No build was dispatched.


## Source execution update — 2026-12-06 19:55 UTC
- [x] Import workstream: add generic-provider content sniffing and move SAF file processing/staging off the UI thread; add detector unit tests. Issue #4 updated with implementation and validation gates.
- [x] Quran workstream: add persistent local ayah reflections and reader editor; add sequential wird engine with correct wrap-around and exact ayah index resolution; add tests. Issue #5 updated.
- [ ] QA: run Gradle unit suite and lint against the current source head; tests authored but not executed.
- [ ] Android device validation: SAF import on Samsung/Huawei; prayer/Adhan alarm/audio behavior; reflection persistence instrumentation.
- [ ] Quran integration: connect wird slice to Daily Plan/Glance and add full-corpus page/juz/hizb boundary tests.
- [ ] Security: encrypt reflection storage before any backup/sync support.
- Source checkpoint before this docs sync: `46b390f46f50ddc4b77a09ce679890ea91811a89`. Version/build remain `0.3.0-dev / 10`. No build or APK generated.


### QA follow-up — 2026-12-06 20:00 UTC
- [x] Quran wird engine rejects duplicate/non-sequential corpus entries and test covers surah gaps.
- [x] CSV detector no longer classifies semicolon text as supported CSV.
- [ ] Run current source tests/lint. Latest source checkpoint: `073e983b280bc962728f4ae927b16c8d60c45700`; no successful CI evidence yet.


## Executive directive — 2026-12-06 19:55 UTC
- User authorized closing only work that has genuinely passed its acceptance gate; incomplete implementation or unexecuted tests must remain open.
- Completed subtask M reference retrieval/comparison/compatibility review is closed. Its implementation matrix, floating-bubble feasibility proposal, and integration decisions remain open; Issue #9 stays open.
- Parallel workstreams are authorized in principle, with the central integrator responsible for dependency order, code ownership, conflict avoidance, review, and status synchronization.
- This board is a specialist work allocation, not evidence that autonomous background agents are running. Do not claim background execution unless a real agent runtime reports it.
- Active P0: (B) importer validation and (C) Prayer/Adhan accuracy/runtime validation; (I) encyclopedia source review proceeds in parallel but must not merge unverified content.
- Parallel P1: (J) Settings Studio audit, (K) Quran/Mushaf integrity and reader integration, (L) visual system audit, (D/F) architecture and data safety, (G) QA matrix, (H) HarmonyOS architecture proposal.
- Avoid concurrent edits to MainActivity.kt and shared settings/navigation files. Each workstream must submit a bounded change, tests/evidence, changed-file list, and unresolved risks before integration.
- Close an issue only when every mandatory acceptance criterion is evidenced. If implementation exists but current tests/device checks are pending, retain the issue as open and label the completed subtask only.
- Build/version guardrail: keep 0.3.0-dev / build 10; no build dispatch or APK claim until the user explicitly asks for an evaluation build.


## Execution checkpoint — 2026-12-06 20:16 UTC
- [x] B: static review found CSV repetition wording could be silently coerced to count 1; corrected the importer to retain source wording and mark ambiguous values for editorial review.
- [x] B: added Arabic-Indic digit parsing for CSV counts while retaining the original text.
- [x] B: added regression tests for ambiguous Arabic wording and Arabic-Indic digits.
- [ ] B: execute the new tests/current JVM suite; complete SAF picker-to-stage instrumentation; reproduce on Samsung and Huawei file providers.
- [x] C: static source/manifest review of Adhan foreground playback and alarm rescheduling; findings recorded in Issue #10.
- [ ] C: verify URI permission persistence, Android background foreground-service policy, Doze, reboot/timezone, audio focus, and physical Samsung/Huawei behavior.
- Source commit: `a93a0388fd0c6b6c0b3bc3e0ed724d598900ed5f`; test commit: `9b0a93fa7dba0f6ba3e5246c5450611ca11ff68b`.
- GitHub Actions run #1414 for the test commit was `skipped`; it is not test evidence. No build or APK was dispatched.
- Documentation synchronization commit follows this checkpoint. Version/build remain `0.3.0-dev / 10`.


## Follow-up correctness guard — 2026-12-06 20:23 UTC
- CSV importer follow-up: ambiguous non-numeric repetition text now yields `defaultCount = null` with `EDITORIAL_REVIEW_REQUIRED`; it no longer exposes a guessed count of 1 to downstream UI. Valid numeric alternatives still choose a value from the supplied alternatives.
- Source commit: `ddbb818b80bab545fc685ddc3a669bf45d1844bc`.
- Regression test updated to assert a null default and editorial-review policy; test source commit: `2530a7b55c882b259271db0c0b4a08bd6ad92b4a`.
- Build workflow is intentionally manual-only and creates a Debug APK; it was not dispatched because this continuation is not authorization to produce a new APK. Push-triggered run #1417 was skipped by the workflow's explicit guard and is not test evidence.


## Execution checkpoint — 2026-12-06 20:28 UTC
- Repository `main` was re-checked before edits; pre-work HEAD was `69be0cef01c595299f46abc40fd031f1f64eba3e`. Version/build files still read `0.3.0-dev / 10`.
- [x] B: added regression cases for Eastern Arabic-Indic digits and explicit selectable alternatives when the source repetition phrase is ambiguous; the original phrase remains in source/note fields.
- [x] K: added sequential Surah-boundary, exact corpus-end versus wrap-around, and invalid-range tests for Quran wird slicing.
- [ ] B/K: execute these and the full JVM suite; authored tests are not test evidence.
- [ ] B: SAF picker-to-stage instrumentation and real Samsung/Huawei provider reproduction remain open.
- [ ] C: official multi-city/date prayer calibration and alarm/audio device acceptance remain open.
- [ ] K: full-corpus fixtures, Daily Plan/Glance integration, and encrypted reflection storage remain open.
- Test commits: `74f31ca9cb0ee0c2b64ea1a43a461fb1b38add37`, `2c59bea6c68ff10bc0155e8f69d3529d8de4c843`.
- Documentation commit for changelog: `2f644112021f855159dd105f0fa583ab31b86f8c`.
- No build workflow dispatched, no APK generated, no version/build increment, and no issue closed.


## Settings Studio test increment — 2026-12-06 20:31 UTC
- [x] J: added an instrumentation round-trip test for Home appearance settings, including image-library selection, background positioning/fit, overlay, theme, typography, and per-card overrides.
- [ ] J: execute instrumentation on emulator/device; inspect actual Settings Studio controls and complete the control-to-model-to-persistence matrix.
- Existing `AppSettings` and `SharedPreferencesSettingsRepository` remain the single source of truth; no new store or preference migration was introduced.
- Test commit: `56147c89b0211a5594679a8a4e5a340a2c709673`. Changelog sync commit: `522b283a3ea46c42baa77ad291c1e2734f97ab98`.
- No build/APK, no version/build increment, and no issue closure.


## Reconciled execution checkpoint — 2026-12-06 20:32 UTC
- [x] Re-read `main`, `VERSION`, and `BUILD_NUMBER`: HEAD `e8442497a5c69a2cf38713addea2bee2f8d894f1`, version `0.3.0-dev`, build/versionCode `10`.
- [x] Corrected the stale HEAD references in this board and `PROJECT_STATE.md`.
- [x] Checked Actions for current HEAD: run #47698092501 completed with conclusion `skipped`; it is not a test result.
- [ ] Current-HEAD JVM tests, lint, instrumentation execution, and Debug build remain unverified. No workflow was dispatched and no APK was generated.
- [ ] P0 importer and prayer/Adhan runtime acceptance remain open; P1 Quran/Settings integration and device review remain open.


## Quran reader navigation follow-up — 2026-12-06
- [x] Fix task-origin return: Daily Plan → Quran reader → Back returns to the same plan; standalone reader → Back returns Home.
- [x] Clear active Quran task/date/range context on bottom-navigation destination changes to prevent stale task association.
- [ ] Add/execute navigation regression coverage and verify Daily Plan progress refresh after return on phone/tablet.
- [ ] Run current-HEAD JVM tests, lint, instrumentation compile/execution, and device acceptance when authorized.
- Source commits: `00d65d3dc4c787eab4ecd97e04b7b24386941042`, `8e94758856e1004dfe9eb4bd25e572c063ce47a7`.
- No build/APK; version/build remain `0.3.0-dev / 10`.


## Coordinator continuation — 2026-12-06 21:17 UTC
- [x] Reconciled repository history: latest code-bearing checkpoint is `a14b9ae6190f0efd6c3ee780500d787edb106b3f`; current `main` HEAD is documentation-only `a56accd5b44a1567d04757356c19716b2239446c`.
- [x] Verified current-HEAD Actions run #1483 (`47701835328`) is `skipped`; it provides no test/build evidence.
- [x] Reviewed the Quran reader task-progress callback and the daily-plan return-navigation correction. The reader only records the requested start page after the offline package is available, then records subsequent page changes for an active task. The page-visit metric remains distinct from verified reading.
- [ ] Current-source automated tests, instrumentation execution, lint, and device acceptance remain unverified. No build workflow was dispatched and no APK was generated.
- [ ] Continue with importer reproduction and testable parser/provider cases; physical Samsung/Huawei SAF validation still requires device execution.
- Version/build unchanged: `0.3.0-dev / 10`.


## Data-integrity follow-up — 2026-12-06 21:20 UTC
- [x] Quran progress storage no longer converts malformed JSON or invalid page entries into an empty map; read failure is surfaced in the selected Daily Plan and writes abort rather than overwrite the original payload.
- [x] Added instrumentation regression source asserting malformed progress is reported and the raw preference value remains unchanged.
- [x] Corrected the Daily Plan declaration order so Quran progress is loaded before completion/percentage derivation.
- [ ] Execute the new instrumentation test and full current-source JVM/lint/compile checks when the user authorizes validation. No build was dispatched; no APK generated.
- [ ] Weekly-history summaries currently use a zero-progress fallback for malformed historical-day data; add a visible integrity warning before marking the data-safety task complete.
- Source commits: `4ce59f2769aadf9eb0c9090973249a4643507bc7`, `53bf3836a731f43da1d4840d9073894d8a032fd4`, `a139dcfc029098eb0adf07a6eac2987802dae372`.
- Version/build unchanged: `0.3.0-dev / 10`.

## Newly identified data-safety defect — Daily Plan storage

- **Issue #11:** [P1 — Preserve Daily Plan data when saved JSON is malformed](https://github.com/Mohammedazizhedia/Azkar/issues/11).
- **Evidence:** originally found at `a139dcfc029098eb0adf07a6eac2987802dae372`; corrected in source commits `c54dbdd8f90ac9f68ad7ec0e5428f8d33077708c` and `136a3fd87c0c48331a55acff2ba9af5d04a2e2cc`. The store now rejects corrupt reads/writes, displays an integrity error, and offers backup-gated recovery.
- **Status:** source and regression-test code are implemented; automated execution and physical-device validation remain pending. Keep issue open until validation evidence is recorded.
- **Priority:** handle before broad Daily Plan device acceptance because silent loss of user-created schedules is a data-integrity risk.

## Newly identified XLSX import integrity defect — no silent partial imports

- **Issue #12:** [P0 — Do not silently skip malformed category worksheets during XLSX import](https://github.com/Mohammedazizhedia/Azkar/issues/12).
- **Evidence:** source checkpoint `a139dcfc029098eb0adf07a6eac2987802dae372`; `AdhkarXlsxImporter.importDraft` catches worksheet parsing errors and silently skips the sheet whenever the workbook contains multiple worksheets. A category worksheet can therefore be omitted while the remaining records are returned as a normal DRAFT package.
- **Required:** fail the import with a sheet-specific error, or produce an explicit skipped-sheet report requiring confirmation; add multi-sheet regression coverage. Intentional index/consolidated exclusions remain explicit.
- **Status:** tracked only; no source fix or passing test is claimed. Keep P0 importer validation open.

## Daily Plan data-integrity defect

- **Issue #11:** malformed saved task JSON is now reported rather than converted to an empty list. Writes are blocked until a JSON backup is exported and the user explicitly confirms resetting that date. A stale backup cannot reset changed data. Instrumentation test source covers backup-gated reset; execution and device validation remain open.

## XLSX importer fail-fast correction — 2026-12-06
- [x] Removed the multi-sheet catch-and-skip behavior: a missing or malformed eligible worksheet now aborts the entire import with an error naming the worksheet. Intentional index/consolidated/taxonomy exclusions remain unchanged.
- [x] Added regression test source with one valid category and one malformed category; it asserts that import fails and identifies the malformed sheet rather than returning a partial DRAFT package.
- [ ] Execute the focused importer tests and full JVM suite; add/verify picker-to-stage and real Samsung/Huawei provider coverage. Test source is not evidence of a passing run.
- Source commit: `eb023768778e4ef6915ad204f5799d6f054de701`; regression test commit: `1b1802f8982ad236c29caf719c8c3ebe6a0ea925`.
- Issue #12 remains open until tests and end-to-end validation pass. Version/build remain `0.3.0-dev / 10`; no build or APK generated.

## Content package storage integrity — 2026-12-06
- [x] Fixed ambiguity in `LocalContentPackageStore.readIfExists`: only a missing file returns null; malformed/unreadable JSON now raises an explicit integrity error and remains untouched.
- [x] Staging refuses to replace a corrupt existing revision. Draft activation and rollback validate the current package before replacing it; approval already validates current content through diff calculation.
- [x] Added instrumentation test source for corrupt staged revision preservation and refusal to overwrite a corrupt current package during activation/rollback.
- [ ] Run instrumentation tests, full JVM suite, lint/compile, and verify content-management UI handles integrity errors. Issue #13 remains open.
- Source commit: `fb58b5eb5209bcb10e07d7b98b7948042e4461f2`; test commits: `2c8a6cf3cbde6c42ea4c5373ba57628c7197a110`, `6ce2fa61814512790c5940ff660a61dba2787e1d`.
- No tests/build/APK. Version/build unchanged: `0.3.0-dev / 10`.

## Strict UTF-8 import handling — 2026-12-06
- [x] Added a shared UTF-8 decoder configured to report malformed/unmappable byte sequences instead of silently inserting replacement characters into Arabic CSV/JSON content.
- [x] Routed SAF CSV and JSON text decoding through the strict decoder; UTF-8 BOM is removed explicitly after successful decoding.
- [x] Added unit test source for Arabic diacritics round-trip, malformed byte rejection, and BOM handling.
- [ ] Run strict-decoder and importer tests, full JVM suite, lint/compile, and actual file-provider tests. No passing test is claimed.
- MainActivity commit: `dfba7e4f5f9591d4bbfcaf48c24903e301cc6374`; decoder commit: `9b803577b1dc8f624240430b45273821bb02e090`; tests: `e3c5af646a1bb678f9c6c6ee511cb8416087b32e`.
- Issue #4 remains open; version/build unchanged: `0.3.0-dev / 10`; no APK generated.

## CSV structural integrity correction — 2026-12-06
- [x] Replaced permissive quote toggling with a strict field-state parser: quotes are accepted only at the beginning of a field; escaped quotes and multiline quoted cells are preserved; malformed quotes and trailing characters after a closing quote now fail with a clear error rather than shifting subsequent columns.
- [x] Added regression test source for malformed quote placement, trailing characters, and multiline Arabic text.
- [ ] Execute focused CSV tests and full JVM suite; test real exports from Excel/LibreOffice and Android SAF providers. No passing test is claimed.
- Parser source commit: `6ca34960e5cb36af6af538fc015200bb88ee38fe`; newline literal correction: `eebdc72ca43b0bec8a723854b5a53a8f7a85dda8`; tests: `6ee27997453d8334098da538c727447c9ac43260`.
- Issue #4 remains open pending test execution and workbook/device acceptance. Version/build unchanged: `0.3.0-dev / 10`; no build/APK generated.

## Daily Plan corrupt-data protection — 2026-12-06
- [x] `DailyPlanStore.load(date)` now reports malformed JSON, missing/invalid task fields, and invalid task kinds instead of converting the saved plan into an empty list.
- [x] `DailyPlanStore.save(date, ...)` validates the existing saved value before writing, so corrupt raw data cannot be overwritten by normal save operations. Dhikr completion and copy-from-today also pass through guarded reads.
- [x] Daily Plan shows an explicit error for the selected corrupt date; weekly history marks unreadable dates and shows an integrity warning instead of silently treating them as zero-activity days.
- [x] Added instrumentation test source proving malformed saved plan is reported and a replacement save leaves the original raw preference unchanged.
- [x] Added explicit recovery flow: export the exact raw JSON with Android document picker, then separately confirm replacing it with an empty plan; reset verifies the stored value still matches the exported backup.
- [x] Added instrumentation test source for matching-backup reset and stale-backup rejection.
- [ ] Run the instrumentation test, full JVM suite, lint/compile, and device validation. Issue #11 remains open.
- Source commits: `c54dbdd8f90ac9f68ad7ec0e5428f8d33077708c`, `136a3fd87c0c48331a55acff2ba9af5d04a2e2cc`, `ba92f77d3c316c265722bbdc4d0a29375d18865f`; test commits: `ea805fb7070edcaf3efef0d7a81d79165837436d`, `ad06f4d4057337b7eca9d327861859b5626459a2`.
- No tests executed, no build/APK generated. Version/build unchanged: `0.3.0-dev / 10`.


## Execution update — 2026-12-06
- **Build 10:** workflow `47706432584` succeeded for source commit `a42d16e8b6591eebe209a789ee5e2e5de3d8918f`. 188/188 JVM tests passed; instrumentation test sources compiled; emulator tests were skipped because the run was push-triggered. Debug lint and APK verification succeeded (33 warnings, 0 errors). Debug APK and ZIP artifacts were uploaded.
- **Version/build:** unchanged at `0.3.0-dev / 10`.
- **New unvalidated source commits:** `abdfaeb6ee78485f4b3cfb5921ea9e37aff803da` surfaces content-store read errors on the home screen and blocks fallback staging after read failure; `71247f8b45132375f3874e6559aba9b408dd4e5b` adds safe error handling in Content Management and blocks imports while storage integrity is uncertain.
- **Next gate:** run JVM tests, instrumentation compilation, lint, and a new Debug build for these newer source commits; then inspect the five remaining lint warning groups and conduct Huawei/Samsung device validation. Do not claim device/runtime validation from emulator-source compilation alone.


## User-data continuity gate — 2026-12-06
- Reviewed counters, favorites, notes, personalization, content identity, and revision diff behavior.
- Confirmed user state is keyed by placement IDs. Same IDs preserve values; changed/removed IDs can leave existing values orphaned (retained locally but not automatically mapped to a new ID).
- Added removed-placement detection and a warning in the pre-approval diff. Commits: `7f464c880ad3f0f8571f24af397481708b723c39`, `37901723d199bdde2ad29c5fd3e6db4ffb309384`, `dc9ff1ff14371f8da0dabaf26598407d8617e632`.
- Issue #14 tracks deterministic ID migration and a preview covering progress, favorites, notes, edits, custom groups, and daily plans. Do not implement fuzzy migration without explicit identity policy and regression tests.
- These UI/source changes are not included in Build 10 and have not yet been tested.


## Prayer screen visual refinement — 2026-12-06
- User reported thick, distracting grey-blue frames around Prayer screen panels.
- Removed the outline from the next-prayer countdown card and the selected prayer-time row; removed the outline from expandable section headers.
- Disabled the shared glass border on every Prayer dashboard glass panel (setup, sun path, today's times, timetable, automation, qibla), preserving their surface fill, spacing, content, and accent highlight.
- Removed the outer outline from the Prayer Accountability card and cleaned its unused import.
- Source paths: `androidApp/src/main/java/ai/bfb/azkar/PrayerDashboardScreen.kt`, `androidApp/src/main/java/ai/bfb/azkar/PrayerAccountabilityPanel.kt`.
- This is a visual-only source change; not yet built or tested on emulator/device. Keep the app's selected theme colors and all Prayer functionality unchanged.

## Super Master Advisor operating mode — user-approved 2026-12-06
- [x] Replace autonomous decision-making with an advisory-only model.
- [x] User is the sole final decision-maker for product, technical, content, release, and risk decisions.
- [x] Advisor may inspect evidence, analyze, coordinate specialist perspectives, prepare proposals, and recommend the best option.
- [ ] For each material change, present evidence, recommendation, alternatives, risks, safeguards, rollback, and the exact approval being requested.
- [ ] Do not implement/commit source or product changes, dispatch builds, publish artifacts, approve religious content, or migrate data without explicit approval for that action.
- [ ] Keep project continuity documents aligned after user-authorized work; distinguish documentation commits from source validation.
- [x] Prohibit deletion/disablement of the app/repository, deletion or silent overwrite of user data, package/signing identity changes, and unapproved version/build changes.
- [x] No recurring automation or independent background-agent operation is authorized.

Canonical policy: `docs/SUPER_MASTER_ADVISOR.md`. Specialist labels are review perspectives only unless actual independent execution is evidenced.



## V10 workbook handoff — 2026-12-07 07:50 UTC
- Correct source file located in Dropbox: `/AZKAR/Alzekr Encyclopedia/موسوعة_الأذكار_الشاملة_V10_محدث.xlsx` (129,039 bytes; modified 2026-12-07 06:30:42 UTC).
- Workbook index: 26 content/proposal sections; 322 section placements; 264 unique materials in the consolidated sheet. The index classifies 294 placements as `موثوق`, 4 as `غير موثق`, and 24 as `اجتهاد`. These are source-file labels, not independent religious verification.
- Existing Android XLSX importer on source checkpoint `ea25f9134fd90ccb32a86d1410d70661b5456404` already includes V10 title-row handling, consolidated membership matrix, dynamic section columns, section-sheet subgroup/count recovery, exact-text deduplication, and excludes the technical-only `مقترح - خصائص التطبيق` row from countable adhkar.
- **Not yet done:** the V10 workbook has not been run through Android SAF and staged into the app's local DRAFT content repository. Do not claim workbook data is bundled/merged into the app until that succeeds. The next real acceptance step is import the exact V10 file on-device, verify counts/sections/text/repetition and DRAFT staging, then build/validate current HEAD.
- Current main HEAD before this handoff: `9bcf99edfdbf7598d9a12267386721d1f403fc1f`. Latest source-bearing checkpoint: `ea25f9134fd90ccb32a86d1410d70661b5456404`. Product version/build remain `0.3.0-dev / 10`.


## V10_2 + Daily Plan execution update — 2026-12-07
- Implemented V10_2 matrix-first JSON import support and bundled the exact user-provided source as an Android asset. The app's existing startup importer stages it as a DRAFT; it does not silently replace an existing current package.
- Added searchable in-app membership matrix editing with immutable revision creation. Canonical dhikr text and source fields are preserved.
- Import accounting: 291 source master records; 1 technical-only row excluded; 290 canonical dhikr; 25 groups; 347 membership checkmarks plus 1 unassigned record placement.
- Source discrepancy: 346 category-sheet rows versus 347 non-technical matrix marks; two matrix marks have no corresponding category-sheet row; item 69 is listed in a category sheet but has no matrix mark. Matrix is authoritative for membership.
- Daily Plan now deduplicates by stable dhikr ID across both saved tasks and a newly selected multi-group batch. It retains Quran/non-dhikr tasks.
- Daily Plan date refresh now checks local midnight and app resume. The plan stored under tomorrow's date becomes today's naturally; history and counters are not copied or reset.
- Unit/instrumentation test sources updated; not executed. No build dispatched. Version/build remain 0.3.0-dev / 10.


## Final GitHub checkpoint — 2026-12-07
- Current `main` HEAD: `ad829bd87bd090039b21d77c50d43b8c43af0411`.
- The V10_2 source asset is `androidApp/src/main/assets/content/azkar-encyclopedia-v10_2.source.json`; the previous v3 source asset remains in the repository for rollback/reference.
- The matrix importer/UI and Daily Plan changes are source commits only. Automated tests have not been run and no APK/build artifact is claimed. Version/build remain `0.3.0-dev / 10`.


## 2026-12-07 — Consolidated carry-over from 2026-12-06 (Widgets / Prayer / Quran / Settings)

This checkpoint records source changes already present on `main` and separates them from unvalidated or still-missing work. Specialist labels remain review workstreams, not autonomous background agents.

### Widgets / Glance
- Existing Android Widget Studio source includes multiple independent AppWidget instances, per-instance layout/elements/theme/text choices, preview/pinning/order, Arabic clock/date/Hijri date, prayer timetable/next prayer/countdown, selected text, and linked dhikr counter actions.
- Existing refresh is best-effort (WorkManager request about every 15 minutes plus provider fallback); Android may defer it. Minute-accurate countdown is not guaranteed.
- **Still open from yesterday:** connect Quran wird tasks and their task-specific page progress to Glance; validate widget instance isolation, actions, resize/layout, backgrounds/transparency and refresh on real launchers/devices. HarmonyOS requires a separate native ArkTS/ArkUI widget.
- Do not call Widget Studio complete based on source presence alone.

### Prayer / Adhan
- Existing source includes offline solar calculation choices, Asr/high-latitude rules, manual coordinate/timetable fallback, per-prayer schedule/audio mapping, local-URI foreground media playback, audio focus and cleanup, exact/inexact alarm fallback, and boot/date/time/timezone rescheduling.
- 2026-12-06/07 visual cleanup removed distracting outlines from Prayer panels, selected/upcoming rows and edit-settings action; non-selected prayer rows now share the main surface.
- **Still open:** official Egyptian timetable comparisons across cities/seasons; URI permission persistence; Android 14+ foreground-service start restrictions; exact/inexact delivery under Doze; reboot/timezone/force-stop/permission-denial paths; audio focus and Huawei/Samsung playback. Keep calculated times labelled as estimates.
- Source commits include `6f0609d`, `6c62a36`, `e6efb21`, `294905b`, and `df8e07b`. These do not constitute device validation.

### Quran / Mushaf
- Existing source includes a local ayah-reflection repository and reader write/edit/delete action; sequential fixed/variable wird engine; full page-range resolver for Surah/Juz/Hizb/page targets; Daily Plan navigation into the reader; date/task-scoped unique page-open progress; and return-to-origin navigation when leaving the reader.
- Page-range tests, boundary tests, instrumentation persistence tests and progress tests were authored. They have not been executed.
- **Still open:** connect the Quran wird/progress to Glance; verify page/juz/hizb boundaries against the actual licensed corpus; verify the installed offline corpus provenance, riwaya/script, 6,236 ayahs, 114 surahs, page map and checksums; encrypt reflections before backup/sync; test on phone/tablet. Progress currently records pages opened in range, not proof of reading or reflection.
- Tafsir, asbab and audio recitation remain unavailable until sourced/licensed packages are verified. Never generate or silently repair Quran text.
- Relevant source commits include `ba086b9`, `1513b21`, `695c3df`, `00d65d3`, and `8e94758`.

### Settings Studio / Home Studio
- Existing settings work includes a collapsible Appearance Studio, typed settings repository over existing preferences, global typography and Quran/adhkar font scaling, Home theme, backgrounds/image-library URIs, background positioning/fit/overlay, card style/opacity, icon-family selection, and per-card overrides.
- An Android instrumentation round-trip test was authored for Home Studio custom colors, card style/opacity, icon family, typography, image-library URI/selection, background fit/position/overlay, Home theme and per-card overrides.
- **Still open:** finish the control → model → persistence → preview/reset matrix; verify every visible control is live; ensure global and per-screen/per-card inheritance and reset isolation; audit RTL, icons/descriptions, contrast and tablet layout. The test is not run, and device evidence is absent.
- Keep existing SharedPreferences stores; do not introduce a duplicate DataStore or destructive migration.

### Validation and governance
- Current product version remains `0.3.0-dev`; build/versionCode remain `10`.
- No new build or APK is authorized by this checkpoint. Tests listed above remain authored/unexecuted unless a later run explicitly records otherwise.
- Keep issues #5 (Quran), #6 (Settings), #7 (cross-app UI), and #10 (Prayer/Adhan) open until their acceptance evidence is attached.
- The coordinator integrates specialist findings centrally; no autonomous or always-on agent execution is claimed.


## Agent escalation, helper assignment & coordination protocol — 2026-12-08

This protocol is active for every specialist workstream. It defines mandatory reporting and how the coordinator assigns supporting review roles. It does not imply that independent background agents have been launched; specialist roles are review perspectives unless a real agent runtime or a named GitHub contributor supplies an attributable report.

### Mandatory escalation rule
- Before starting a task likely to span multiple files/modules, alter a shared contract, touch user data/persistence, affect prayer scheduling/audio, alter Quranic content/navigation, change app-wide settings/navigation, or require multiple validation layers, the workstream owner must send the coordinator a Large Task Alert.
- The alert should arrive before implementation. If discovered mid-task, stop at a safe checkpoint and report immediately.
- The coordinator decides whether to split the work and assigns one or more helper roles. The owner remains accountable; helpers receive bounded support tasks and may not broaden scope independently.
- No two workstreams may edit the same shared file concurrently. Shared-file ownership and integration order must be agreed first. MainActivity.kt, navigation, shared settings/theme, persistence schemas, and build workflows are centrally coordinated.
- A helper returns findings or a patch proposal to the owner/coordinator; it must not merge directly into main or overwrite another workstream branch.
- Record owner, helpers, branch/issue, file boundaries, dependencies, acceptance tests, risks, and status in this board or its linked issue.

### Large Task Alert — required report
1. Workstream/task ID and owner.
2. Goal and user-visible outcome.
3. Why it is large (files/modules, cross-feature dependencies, data/security/religious-text risk, or test complexity).
4. Exact files/components expected to change; flag shared files.
5. Work completed, with commit/PR links and test evidence.
6. Remaining subtasks and proposed sequence.
7. Blockers, assumptions, unresolved decisions, and rollback plan.
8. Helper skills needed (architecture, Android runtime, UX/accessibility, data safety, Quran/content verification, prayer/Adhan, QA/build).
9. Proposed acceptance criteria and tests.

### Coordinator response and helper allocation
- Acknowledge the alert and either keep the task single-owner or assign named specialist helper roles with a precise deliverable and file boundary.
- For cross-feature work, appoint an integration reviewer and QA reviewer where useful.
- Helpers work in parallel only on non-overlapping files or read-only reviews. If overlap is unavoidable, use sequential handoff and compare/rebase before integration.
- The owner consolidates helper findings, resolves disagreements with evidence, and submits one integration proposal. The coordinator checks duplicate work, contract drift, regressions, and user-data risks.
- No implementation, merge, release/build dispatch, signing change, content approval, or data migration occurs without applicable user authorization and project acceptance gates.

### Standard status vocabulary
- Proposed — alert received; no work started.
- Assigned — owner/helpers and boundaries recorded.
- In progress — implementation/review underway.
- Blocked — dependency or decision prevents safe progress.
- Ready for integration — bounded changes and evidence submitted.
- Integrated — coordinator verified the merge/commit.
- Validated — required automated checks passed on the exact integrated SHA.
- Device accepted — physical-device evidence recorded separately.
- Closed — all mandatory acceptance criteria met.

Never convert authored tests into passing tests, CI success into device acceptance, source presence into feature completion, or a proposed helper assignment into evidence that a real independent agent executed it.


## Active large-task allocation — 2026-12-08 18:30 UTC

Coordinator checkpoint: the open GitHub issue board was reviewed. No attributable specialist-agent completion report was found in the inspected issue/task-board evidence. The allocations below are coordinator-owned work packages and review responsibilities, not claims that independent background agents have started or replied. Owners remain accountable for reporting and integration.

| Work package | Accountable owner | Supporting reviewer roles | Boundaries / deliverables | Dependencies and gate |
|---|---|---|---|---|
| Prayer core + Adhan runtime (Issues #10, #27) | Prayer & Adhan workstream (C) | Android Runtime (D), QA/Compatibility (G), UX/Accessibility (E) | C owns calculation, alarm and audio behavior; D reviews lifecycle/foreground-service/URI persistence only; G builds test matrix and evidence; E reviews compact Qibla/dashboard layout. Keep separate source ownership; no shared navigation edits without coordinator handoff. | First resolve source-vs-UX scope and preserve existing settings. Automated checks, Egyptian multi-city fixtures, then Huawei/Samsung device evidence. |
| Quran / Mushaf integrity (Issue #5) | Quran Integrity (K) | Data Safety (F), Android Runtime (D), QA (G), UX (E) | K owns corpus provenance, ayah/page/juz/hizb validation and reader requirements; F reviews package integrity/rollback/reflection storage; D reviews reader lifecycle/offline I/O; G owns boundary/integrity tests; E read-only typography/RTL review. | No generated or silently repaired Quran text. Tafsir/audio stay unavailable pending licensed verified sources. |
| Daily Plan + Dhikr orchestration (Issues #23–25) | Daily Plan/Dhikr owner | Architecture (D), Data Safety (F), QA (G), UX (E) | One owner for selection/dedup/session navigation/reminders; F reviews persistence and recovery; D reviews contracts/deep links; G tests date rollover/undo/duplicate suppression; E reviews interaction clarity. Do not edit Prayer calculation or Quran corpus. | Coordinate with Prayer bundle and Quran wird via stable task contracts; no simultaneous edits to shared MainActivity/navigation. |
| Adhkar import + encyclopedia (Issues #4, #8, #12) | Import owner (B) and Editorial owner (I), separately | Data Safety (F), QA (G), Quran/content verification (K) | B owns parser/SAF/staging; I owns source-by-source editorial audit and reviewed export; F checks preservation/DRAFT lifecycle; G tests malformed/multi-sheet imports. K checks Quran quotations only. | Import validation and editorial approval are distinct gates. No auto-approval or replacement of V10_2 source. |
| Widget Studio / Glance (Issue #15) | Widget owner | Android Runtime (D), Daily Plan owner, QA (G), UX (E) | Widget owner owns Glance UI/actions/instance state; D reviews scheduling and platform constraints; Daily Plan owner supplies task contract; G validates multi-instance/actions; E checks layouts. | Integrate Quran wird only after Daily Plan contract is stable. HarmonyOS widget remains a separate ArkTS plan. |
| Settings Studio + Visual System (Issues #6, #7, #2) | Settings owner (J) and Visual System owner (L), split | Data Safety (F), Android Runtime (D), QA (G), Accessibility/UX (E) | J owns control→model→persistence matrix and settings behavior; L owns tokens/components and visual consistency; F reviews migrations/data retention; D reviews architecture; G tests round-trip/reset; E performs RTL/contrast/touch review. | J and L must not concurrently edit shared theme/settings files. L proposes tokens; J approves settings bindings; coordinator schedules sequential integration. |
| Bubble + Curtain (PR #31) | Adhkar Experience owner | Android Runtime (D), UX (E), QA (G), Data Safety (F) | Owner reports current branch/PR delta and large-task alert; D reviews overlay/service lifecycle; E reviews gesture/visual states; G reviews permissions/device matrix; F reviews settings/data persistence. | PR is Draft; compare all feature branches and avoid integration until CI and ownership boundaries are explicit. |
| Integration + evaluation pipeline | Central coordinator | QA (G), Runtime (D), Security (F) | Coordinator owns branch comparison, merge order, status documents and conflict resolution; G verifies test evidence; D reviews runtime/build configuration; F checks signing/data safety. | No build dispatch unless user authorizes evaluation build. Debug-only; preserve signing identity and package ID. |

### Required report cadence
- Each owner must submit a Large Task Alert before broad implementation, then a concise checkpoint after each bounded batch: completed, remaining, changed files, commit/PR, tests actually run, failures, blockers, helper findings, and next handoff.
- If no independent agent runtime is available, the coordinator performs read-only specialist reviews sequentially and labels them as coordinator reviews; no fabricated agent replies or parallel execution claims.
- Immediate coordination priority: (1) Prayer/Adhan and Mushaf read-only branch/source audit; (2) Daily Plan contract and widget dependency audit; (3) import/editorial gate; (4) settings/visual shared-file ownership; (5) Bubble/Curtain branch conflict review.
- This allocation does not authorize source edits, merge, data migration, content approval, or build dispatch. User-approved governance remains in force.


## Verified execution update — 2026-12-08 18:46 UTC

- **XLSX fail-closed repair merged:** PR #34 merged as `8e5f94eb2a51185a29607de08db2ded32b08b6e9` after exact-head CI #1865 passed Kotlin compilation, JVM tests, Android test compilation and lint. Added worksheet-specific failure for missing headers, missing count/benefit/source columns and empty eligible category sheets. No APK was built. Issues #4 and #12 remain open for actual workbook import through Android SAF and Huawei/Samsung device acceptance.
- **Quran catalog publishing:** PR #33 remains draft. Exact-head CI #1864 passed catalog builder/signature tests, Tanzil package validation, JVM tests, Android test compilation, Kotlin compilation and lint. The APK job was skipped. No signing secret was accessed and no catalog was published.
- **Quran wird widget:** PR #35 remains draft and exact-head CI is pending. It adds a Glance element backed by the existing date-keyed DailyPlanStore, with exact task-ID matching and no inferred page range or second progress store.
- **Prayer/Adhan:** source audit is documented in issue #10. Multi-city/season official fixtures and physical Huawei/Samsung alarm/audio evidence remain outstanding.
- **Daily Plan/Dhikr:** stable-ID multi-select and deduplication exist. Mixed-category plan-session navigation remains incomplete because the current MainActivity callback opens one item's original category/subgroup rather than all selected date-plan Dhikr IDs. This shared-file change is held until the separate Bubble/Curtain conversation's ownership window is clear.
- **Scope boundary:** Bubble and side-curtain implementation remains with the user's separate conversation. Do not modify its files here.
- **Version/build:** preserve `0.3.0-dev` / build `10`; Debug only. No APK or Release artifact was created in this batch.
- **No PR other than #34 was merged in this batch.** No physical-device acceptance is claimed.


## 2026-12-08 19:43 UTC — Verified continuation checkpoint

- PR #36 (signed Tanzil catalog publisher) merged to `main` at `c3f6b662245733485bbad264ffb9876b3749e5e2`. Exact-head CI #1877 succeeded: publisher/signature unit tests, Tanzil package validation, JVM tests, Android test compilation, Kotlin compilation and lint. APK job was skipped. No catalog signing secret was accessed and no catalog was published; the manual publish workflow still requires the dedicated `AZKAR_QURAN_CATALOG_PRIVATE_KEY_BASE64` secret and explicit authorization.
- Quran-wird Glance work was moved from stale PR #37 to clean current-main PR #38 (`feature/quran-wird-widget-clean-after-catalog-2026-12-08`) after #36 merged. Old PR #37 is closed as superseded. PR #38 contains only the widget implementation/tests (no duplicated status-doc edits); exact-head CI run #1880 is in progress. Do not merge until that run succeeds and the diff is reviewed.
- The widget reads the existing date-keyed `DailyPlanStore`, matches Quran progress by exact task ID, and does not infer page ranges or create a second progress store. Huawei/Samsung launcher resize/refresh acceptance remains outstanding.
- XLSX fail-closed importer fix PR #34 remains merged at `8e5f94eb2a51185a29607de08db2ded32b08b6e9`; actual Android SAF workbook import and device acceptance are still open.
- Prayer/Adhan multi-city/season fixtures and physical alarm/audio evidence remain open. Daily Plan mixed-category session navigation remains held because it touches shared `MainActivity` while the separate Bubble/Curtain work is active.
- Bubble/Curtain ownership remains with the separate conversation; no files from that workstream were changed here.
- Preserve `VERSION=0.3.0-dev`, `BUILD_NUMBER=10`, and `applicationId=ai.bfb.azkar`. No APK was built, no Release output was created, no device test was claimed, and no production catalog was published.


## 2026-12-08 20:20 UTC — Coordinator continuation audit

- Rechecked live GitHub state. Current `main` head at audit start: `b859b3f563c166bb09f341b57a7ad1f12e9c16be`; it records the verified catalog-publisher merge and Quran-widget CI checkpoint.
- PR #38 (`feature/quran-wird-widget-clean-after-catalog-2026-12-08`, head `777316025d8ebf44792a4fe7b1158fbfb69be70e`) exact-head Actions run `48145131382` completed successfully: publisher/signature tests, Tanzil package validation, JVM tests, Android test compilation, Kotlin compilation and lint passed; APK job was skipped. Reviewed all eight changed paths; none overlap PR #31. PR #38 remains Draft and unmerged. Do not change its draft state or merge without explicit approval.
- Functional review confirmed widget reads the device-local date's canonical `DailyPlanStore`, matches progress by exact task ID, uses only saved page ranges, and surfaces corrupt-store errors rather than inventing empty progress. A semantic edge remains to review: the widget's manual-completion label can reflect `task.completed`, while the canonical Quran progress calculation is page-range based and ignores that flag. Keep PR #38 Draft until this distinction is explicitly resolved.
- PR #31 remains Draft on `feature/adhkar-experience-redesign-2026-12-08`, current observed head `b48d7155a41ccd0e0af85114e12cdea5bf0c84e1`. Its changed paths remain reserved; no edits, rebases, cherry-picks, or merge performed.
- Older Mushaf work branches `work/complete-mushaf-download-center-2026-12-08` and `work/mushaf-download-center-integrity` are heavily diverged from current main (96/94 commits ahead and 165 behind at audit time). Do not merge them wholesale; relevant Download Center implementation has already been consolidated into main through the earlier integration and catalog publisher PR.
- PR #32 is still open but duplicates the earlier catalog-publisher work now merged through PR #36; do not merge it. No signing secret was accessed and no production catalog was published.
- Remaining Mushaf gates: publish a durable signed catalog/package only after the matching Ed25519 secret is provisioned and the user authorizes manual dispatch; complete the 604-page KFGQPC page-image pipeline and reader integration; validate corpus mappings and checksum against a trusted external reference; physical offline phone/tablet acceptance; keep tafsir/translation/tajweed/audio unavailable until exact licensed packages exist.
- No source code was changed in this audit. No APK, release artifact, device test, catalog publication, PR merge, or version/build/package/signing change was performed. Preserve `0.3.0-dev` / build `10` / `ai.bfb.azkar`.


## 2026-12-08 20:24 UTC — Official Madinah page-art source verified

- Reviewed the current official King Fahd Glorious Quran Printing Complex page: https://qurancomplex.gov.sa/mushaf-printing .
- The page identifies the Hafs digital Madinah Mushaf as an Illustrator vector archive, size 423.3 MB, with published SHA-256 `C2FA8D93A7C4F689B58EB32756E1AE56CD1B7CE4826F63E09723BE8B092224FB`. It explicitly permits use of the digital version free of charge in computer programs, websites, publishing and other listed uses inside and outside Saudi Arabia.
- Official download target exposed by the page: `https://qurancomplex.gov.sa/files/downloads/1441-mushaf-hafs-ai.zip`. This archive has not yet been downloaded, hash-verified, inspected, rendered, or added to the app.
- A separate official subdomain page currently shows a different SHA-256 for its Hafs archive. Do not mix mirrors or accept either archive without verifying the bytes against the exact source page used for the download. The primary `qurancomplex.gov.sa/mushaf-printing` page above is the current source selected for the next validation step.
- Next safe step: download the exact official archive, verify the published SHA-256 before extraction, inspect archive structure and page count, then prototype 604-page rendering and independent page-to-master mapping checks. No page images or Quran text have been fabricated.


## 2026-12-08 20:26 UTC — Quran widget semantic fix and source-download blocker

- Found and corrected a mismatch in the Quran-wird widget branch: it previously treated a stale `DailyPlanTask.completed` flag as a manual Quran completion label even though the canonical Daily Plan Quran progress model is page-range based. The widget now reports completion only from exact saved page-range progress; the regression test asserts that a manual task flag does not imply Quran reading progress.
- PR #38 branch commits: helper fix `148e628b858d38a206fb6dea31af7b35ef30e4b7`; regression test `fbf0f418ea0de8be57f639fd7bf2f3f0d3b955d8` (current exact head). CI run `48153129512` is in progress for that exact head; do not claim it passed until completed. APK remains out of scope.
- Attempted to retrieve the official KFGQPC archive from the exact primary-page download URL, but the execution environment could not resolve the host (network/DNS failure). No archive was downloaded, extracted, hash-verified, rendered, or committed. Keep the 604-page image pipeline blocked; do not substitute the alternate official subdomain archive because it publishes a different checksum.
- No app source changes on main, no PR merge, no version/build/package/signing change. Main was updated only in this append-only coordinator log.


## 2026-12-08 20:28 UTC — Quran reader interaction correction (isolated PR #39)

- Static review found a mismatch in `QuranReaderScreen.kt`: normal tap on a highlighted difficult word was routed to the long-press options callback, although the visible instruction and `QuranWordTapAction.SHOW_MEANING` contract say it should open the meaning.
- Corrected only the normal-tap dispatch to call `onMeaning(meaning)`; long-press word options and whole-ayah share behavior remain unchanged.
- Opened draft PR #39: https://github.com/Mohammedazizhedia/Azkar/pull/39 ; exact head `19013109450d3ca4c79e43487a64baff03ec27e4`. It changes only `QuranReaderScreen.kt` and has no file overlap with PR #31. CI was queued at audit time; no pass is claimed.
- PR #38 exact head `fbf0f418ea0de8be57f639fd7bf2f3f0d3b955d8` remains in CI at audit time (Kotlin/unit tests/Android test compilation/lint step in progress); no pass is claimed for the post-fix head.
- PR #31 remains draft and untouched. No APK, merge, rebase, cherry-pick, signing change, or package/version/build change.



## 2026-12-08 20:37 UTC — CI verification and bounded Quran package loading (PR #40)

- Re-checked exact-head GitHub Actions results: PR #38 head `fbf0f418ea0de8be57f639fd7bf2f3f0d3b955d8` completed successfully (run `48153129512`; Kotlin/unit tests/Android test compilation/lint and Quran source-package verification passed; APK job skipped).
- PR #39 head `19013109450d3ca4c79e43487a64baff03ec27e4` completed successfully (run `48153915331`; same verification job passed; APK job skipped).
- Both PRs remain draft and unmerged. GitHub currently reports both mergeable, but their compare histories are diverged from current main; do not merge/rebase/cherry-pick without an explicit integration review. PR #38 changes eight widget files; PR #39 changes only `QuranReaderScreen.kt`.
- Audited the offline Quran package loader and found `QuranOfflinePackageRepository.load()` used `File.readBytes()` before enforcing the existing 20 MiB archive limit. This could allocate an oversized/corrupted local archive before validation.
- Fixed the read path on isolated branch `fix/quran-package-load-bounded-read-2026-12-08`: the installed archive now streams through the existing bounded reader and applies `MAX_ARCHIVE_BYTES` during the read. No package format or content validation behavior changed.
- Opened draft PR #40: https://github.com/Mohammedazizhedia/Azkar/pull/40 ; exact head `d443aad60cc642a743a763af62c1981e5494122d`; one file changed. Exact-head CI check `147794053498` was queued at this checkpoint; no pass is claimed yet.
- PR #31 remains open and untouched. The PR #40 changed path is outside the Adhkar PR #31 file set. No MainActivity, Bubble/Curtain, package/version/build/signing changes, APK, merge, rebase, cherry-pick, or catalog publication occurred.
- Main source remains unchanged; this entry is coordinator documentation only. Preserve `0.3.0-dev` / build `10` / `ai.bfb.azkar`.


- Follow-up checkpoint: PR #40 check `147794053498` has started; checkout and JDK setup passed, Gradle setup is currently running, and later validation steps are pending. Do not claim CI success yet.
- Retried a HEAD-only request to the exact official KFGQPC archive URL; DNS resolution still fails in the execution environment. No large download was attempted and no archive bytes were received.


## 2026-12-08 20:40 UTC — Quran package pipeline review checkpoint

- Reviewed the offline package domain contract and publisher builder. The package model enforces 6,236 Hafs ayahs, per-surah canonical counts, 114 surahs, all 604 Madinah page numbers, contiguous ayah IDs, and optional licensed translation/word-meaning/tajweed provenance and exact-span checks.
- Reviewed the catalog parser and download-center UI. Non-text categories are visibly marked unavailable and their download button is disabled; only the approved Tanzil Quran-text category can be installed. No fake catalog or package links are presented when no catalog URL is configured.
- Reviewed the publisher workflow: it is manual-only, gated on main plus explicit publish confirmation, requires the separate `AZKAR_QURAN_CATALOG_PRIVATE_KEY_BASE64` secret matching the pinned Ed25519 public key, and does not read Android signing secrets or build an APK. No secret was accessed and no publish action was dispatched.
- Reviewed the source builder: it fetches Tanzil's exact Uthmani XML and metadata, preserves source verse strings, checks the canonical surah counts and 604-page/30-juz/240-quarter coverage, then writes the package and embedded license notice. This source build was verified by the current CI run, not independently executed in this chat environment.
- PR #40 remains draft. At this checkpoint, source package validation/upload and catalog builder/signature tests have succeeded, but the Gradle unit tests + Android test compilation + Kotlin compilation + lint step is still in progress. Exact-head overall CI is not yet complete.
- No further source changes were warranted by this read-only audit. PR #31 and the Bubble/Curtain workstream remain untouched. No APK, package/version/build/signing change, merge, rebase, cherry-pick, or catalog publication.


## 2026-12-08 21:37 UTC — Clean Adhkar integration merged; Debug evaluation workflow started

- Live main before integration was `da5b1f9f111d4a18b609448b180ef16165f53af4`. Clean integration PR #41 was based directly on that commit, compared as 16 commits ahead / 0 behind, with no merge-base divergence.
- PR #41 reconstructed the 31 changed paths from PR #31 on current main without merging, rebasing, or cherry-picking PR #31's 242-commit divergent history. It combined the shared MainActivity, Daily Plan, Prayer Dashboard and project-document changes while preserving the current prayer, Quran and widget code.
- PR #41 exact-head CI run #1910 (`48164812506`) passed: Quran catalog/signature tests, Tanzil offline source-package validation, JVM unit tests, Android test-source compilation, Debug/Release Kotlin compilation and Debug/Release lint. Gradle reported BUILD SUCCESSFUL (67 actionable tasks). Warnings remain, including three unchecked generic casts in SharedPreferencesAdhkarExperiencePreferencesRepository and existing deprecated Android/Compose APIs. This run intentionally skipped both APK jobs.
- PR #41 was marked Ready and merged with merge commit `cfc9190e9888a66cab53148533dc20601d67f273`; main now points to that commit. PR #31 remains open/Draft and untouched as provenance; do not merge it because its integrated work is now on main through PR #41.
- Confirmed earlier merges: PR #34 (XLSX fail-closed validation), PR #36 (signed Quran catalog publisher), PR #38 (Quran wird Glance widget), PR #39 (word meaning tap), and PR #40 (bounded Quran package reads). PR #29 was closed unmerged, but its Focus Mode, Study Lens, TalkBack action and adaptive tablet Study Lens work are present on main through the merged PR #30; the current QuranReaderScreen contains Focus Mode, Study Lens and the >=840dp tablet side pane. PRs #32/#33 are superseded by #36; #35/#37 are superseded by #38; PR #21 was superseded by merged PR #22.
- The merge commit title contains `[build]`, which triggered main push workflow #1911 (`48167204272`) for the merged SHA. At this checkpoint the verification job had passed the Android SDK setup and Quran source-package/signature stages and was still running its Gradle verification step; the dependent Debug APK job had not started. Do not claim an APK until that job and artifact upload complete.
- Preserve `VERSION=0.3.0-dev`, `BUILD_NUMBER=10`, release application ID `ai.bfb.azkar`, Debug application ID `ai.bfb.azkar.debug`; no Release APK or signing-secret use is authorized.
- Remaining acceptance is explicitly not complete: physical Huawei/Samsung gesture, visual, persistence and RTL tests; external Android bubble overlay permission/lifecycle and real scheduled reminder delivery; final reduced-motion/gesture-conflict QA; real device verification of drag cancellation/edge auto-scroll/reorder persistence; full 604-page KFGQPC image reader pipeline; licensed optional Quran packages; actual Android SAF workbook import/device validation; and Prayer/Adhan multi-city seasonal/alarm/audio validation. CI success is not device acceptance.


## 2026-12-08 21:40 UTC — Audit of remaining unmerged feature branches

- Reviewed the remaining GitHub branch inventory after PR #41 merge; the only open pull request is the original PR #31, intentionally retained as provenance.
- Old Mushaf branches `work/mushaf-download-center-integrity` and `work/complete-mushaf-download-center-2026-12-08` remain heavily diverged from current main (94/96 commits ahead and 211 behind their old merge base). Their Ed25519 verifier and verifier tests are byte-identical to main. Current main's Download Center dialog, catalog repository, worker and parser are newer/more extensive; the old branch versions are not safe cherry-pick candidates. No code from these branches needs merging.
- Daily Plan branches `feature/daily-plan-dhikr-session-2026-12-07` and `feature/daily-plan-dhikr-experience-2026-12-07` are stale/diverged. Their `DhikrCompletionUndo.kt`, undo tests, `DailyPlanAlarmScheduler.kt` and scheduler tests match current main exactly. Their MainActivity and DailyPlanDashboard snapshots are older than main; current main has date-aware task navigation, the newer history-based visibility/undo flow, and stricter prioritized missed-reminder checks. Do not merge or cherry-pick these branches wholesale.
- `feature/adhkar-experience-redesign-2026-12-08-clean` contains code files identical to current main; its older opacity/history tests differ, while main has the newer per-control settings tests. PR #41 contains every changed path from PR #31 (zero missing paths) plus the workflow/debug gate and an additional settings regression test.
- Import repair branches are stale. The current main XLSX importer and regression suite are substantially more complete than the older isolated import branches; PR #34's fail-closed validation is already merged. Keep actual Android SAF/provider acceptance open; do not cherry-pick old importer implementations over main.
- `feature/mushaf-reader-redesign-2026-12-07` and `feature/azkar-v11-mushaf-integration-2026-12-07` have no commits ahead of main. Old Quran widget/catalog branches are superseded by merged PRs #38 and #36.
- Result: no additional unmerged branch was found that should be merged into the current main tree. Remaining work is acceptance/QA and explicitly tracked unfinished product capabilities, not blind branch integration.


## 2026-12-08 21:47 UTC — Debug evaluation APK built and verified (Workflow #1911)

- Main push Workflow #1911 (`48167204272`) completed successfully on application source commit `cfc9190e9888a66cab53148533dc20601d67f273`. The later main commits in this checkpoint are documentation-only and do not change the built application source.
- Verification job passed: Quran catalog/signature tests, Tanzil offline source-package validation, JVM unit tests, Android test-source compilation, Debug/Release Kotlin compilation, and Debug/Release lint. The Gradle verification build reported BUILD SUCCESSFUL in 6m18s.
- Debug APK job passed all steps: `assembleDebug`, package/version identity verification, and artifact upload. Verified package metadata: application ID `ai.bfb.azkar.debug`, versionCode `10`, versionName `0.3.0-dev-debug`. The release-signed APK job was skipped.
- Artifact: `azkar-debug-apk-1911`, artifact ID `16221432473`, available until 2026-12-22 21:46 UTC. ZIP SHA-256: `64371bf24f677316dda4d04064c89dc914fbd3a6763a51a8b115eaa3b3f8e418`.
- Extracted APK filename: `Azkar_v0.3.0-dev_build10_debug.apk`; size 25,588,568 bytes. Independently calculated APK SHA-256: `5cb5b3a5ce199996165886008db2032a43e361284958188c273480c9d8db47dc`, matching the `SHA256SUMS.txt` entry inside the artifact ZIP.
- Quality reports artifact ID `16221941251`; Tanzil offline source package artifact ID `16217764820` (308,457 bytes). These are separate artifacts, not APK contents.
- No Release APK was generated, no release signing secrets were used, and VERSION/BUILD_NUMBER/application ID were not changed. No physical-device installation or interaction test is claimed.
- Next acceptance: install and test on Huawei MatePad 2023 and a current Android phone; verify update/install behavior, RTL, curtain/bubble gestures, reorder persistence, counters/Undo/history, notifications, Quran offline reading and prayer/Adhan behavior. If an existing Debug installation refuses to update, do not uninstall before backing up local data; signing continuity with older Debug builds has not been established.
