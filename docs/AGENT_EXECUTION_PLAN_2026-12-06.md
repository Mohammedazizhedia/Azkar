# Azkar — Centralized Specialist-Agent Execution Plan

**Date:** 2026-12-06  
**Coordinator:** Central Project Manager  
**Repository:** https://github.com/Mohammedazizhedia/Azkar  
**Task board:** [`AGENT_TASKS.md`](../AGENT_TASKS.md)  
**Master roadmap:** [GitHub Issue #1](https://github.com/Mohammedazizhedia/Azkar/issues/1)  
**UX acceptance scope:** [GitHub Issue #2](https://github.com/Mohammedazizhedia/Azkar/issues/2)

## 1. Operating model

The project is organized into specialist workstreams: project integration, content/import, prayer/Adhan, Android architecture, UI/UX/accessibility, data safety/security, QA/compatibility, and HarmonyOS feasibility.

These are centrally coordinated specialist roles, not a claim that eight independent background agents have been deployed. Each workstream receives a bounded task, inspects the current implementation, proposes a minimal patch, adds or updates tests, and reports evidence. Integration is sequential where files overlap. In particular, avoid parallel edits to `MainActivity.kt`, which currently contains 5,773 lines and owns several major UI flows.

## 2. Repository audit snapshot

- Repository access: public, connected, read/write permission available.
- Default branch: `main`.
- Current audited HEAD before this plan: `65dedaa41e82367eafb9fc31d8a20040bd4c41ff`.
- Product version: `0.3.0-dev`.
- Current build number: `10`.
- Android namespace/application ID: `ai.bfb.azkar`; Debug adds `.debug`.
- Production source tree: 67 Kotlin files; JVM test tree: 30 Kotlin files; Android instrumentation tree: 15 Kotlin files.
- Android source includes content importers, local content lifecycle/store, counters, groups, daily plan, prayer calculation and scheduling, Adhan foreground playback, Quran reader, Glance widgets, and Home/Settings customization.
- No ArkTS/ArkUI or native HarmonyOS project source exists in the repository.

### Last verified CI evidence

GitHub Actions run [#1325](https://github.com/Mohammedazizhedia/Azkar/actions/runs/47672548672) succeeded on source commit `24fcb2c7bf67748a2b81ea38a70761750b65c8c5`:

- 151 JVM tests passed.
- Android instrumentation sources compiled.
- Emulator-backed instrumentation execution was skipped in this fast push build.
- Lint: zero errors and 33 warnings.
- Debug APK, version metadata, signature verification, versioned ZIP, build manifest, and checksums were uploaded.
- The eight commits from that build source commit to the audited HEAD modified documentation only; no production source changes were detected in that range.

This is evidence for build 10's source commit, not a claim that emulator or physical-device acceptance passed.

### Signing and delivery risk

The build review records that the Debug certificate differs from build 8. A Debug APK signed with a different certificate may not update an earlier installation. Never recommend uninstalling an app with user data as a workaround. A stable protected signing identity and a device-side certificate comparison are required before promising update continuity. Huawei's security warning cannot be programmatically suppressed by the app.

## 3. Priority findings

### P0 — Reported file import does not work

The source already contains:
- JSON source-format and application-package import.
- CSV parsing with Arabic text preservation and bounded input.
- XLSX parsing of the first worksheet with archive/XML safety limits.
- Android Storage Access Framework selection through `OpenDocument()`.
- DRAFT staging and a separate activation action.

The UI launches the picker with `*/*`, reads up to 10 MiB, uses MIME type and display name to classify JSON/CSV/XLSX, and stages the result. Legacy `.xls` is explicitly rejected. Existing tests cover CSV/XLSX parser behavior and bundled encyclopedia conversion, but the current tree has no dedicated instrumentation test for the complete picker → URI read → type detection → parse → stage path.

**Plan:** reproduce the failure using actual JSON, CSV, and XLSX files and the Android document providers on Samsung and Huawei; capture provider MIME/name/URI behavior and the visible error; add end-to-end instrumentation tests; then patch only the failing boundary. Verify malformed/cancelled/oversized file cases and ensure no approved package or user progress is overwritten. Do not infer the cause before reproduction.

### P0 — Prayer and Adhan validation

The app includes offline astronomical prayer estimates, Egypt city presets, configurable calculation preferences, rolling alarm scheduling, and a local-file Adhan playback foreground service. A Cairo official-table regression fixture exists, but multi-date/multi-city calibration and physical behavior are still open.

**Plan:** compare against official Egyptian Survey Authority city/date tables across seasons, preserve the estimate label, test timezone/DST and calculation choices, then validate exact/inexact alarms, Doze, reboot, notification permission, URI permission persistence, audio focus, stop/completion, and vendor battery restrictions on Samsung and Huawei. HarmonyOS-native playback is separate work.

### P1 — Core adhkar, groups, and data safety

**Plan:** test the complete hierarchy, editing and ordering, per-item target changes without losing completed progress, completion hide/Undo behavior, custom groups, favorites, notes, trash/restore, import/export, and persistence after process death/update. Imported text and references remain unverified until human editorial review. Never normalize sacred text automatically.

### P1 — Home, Daily Plan, and Settings Studio

**Plan:** validate today's/tomorrow's task editing, reminders, progress calculations, exact task navigation, midnight rollover, notification permissions, and persistence. Review all Settings Studio controls for real behavior, inheritance/reset semantics, contrast, font previews, RTL, screen-reader semantics, and phone/tablet density.

### P1 — Widgets and Quran

**Plan:** validate multiple independent widget IDs, resize/configuration, linked counters, action routing, text library persistence, theme mapping, and offline Quran navigation/content licensing. Avoid claiming precise minute-by-minute widget updates; Android controls refresh timing.

### P2 — Security, privacy, accessibility, and performance

**Plan:** inventory permissions and stores, assess plaintext personal notes, verify safe failure behavior for corrupt data, review backup policy and imported-file boundaries, test low storage/process death, and measure startup/rendering on phone/tablet. No destructive migration without a rollback path.

### P2 — HarmonyOS native path

No native HarmonyOS source is present. Create a separate ArkTS/ArkUI architecture and parity plan only after the Android domain contracts and acceptance tests stabilize. Do not present Android APK compatibility as native HarmonyOS support.

## 4. Execution gates

| Gate | Required evidence | Rule |
|---|---|---|
| G0 Baseline | Exact HEAD, version/build, last green SHA, open risks, synchronized docs | No source edits until baseline is clear |
| G1 Import | Reproduction, picker integration tests, parser regression tests, DRAFT safety | Highest-priority repair |
| G2 Prayer/Adhan | Calculation fixtures, scheduler/audio tests, device checklist | No accuracy or playback claim without evidence |
| G3 Core UX/data | Regression tests for counters, groups, hierarchy, editing, Undo, persistence | Preserve existing user data |
| G4 Home/settings/widgets/Quran | Feature and responsive UI checks | No inert controls or misleading UI |
| G5 Security/compatibility | Permission/data review, accessibility/performance/device results | No critical/high defect left open |
| G6 Evaluation | User-authorized Debug-only workflow, exact SHA, APK/ZIP, checksums, certificate record | Do not dispatch a build without authorization |

## 5. Documentation and reporting discipline

After each completed task:
1. Update `AGENT_TASKS.md` with status, evidence, and blockers.
2. Update `PROJECT_STATE.md`, `ROADMAP.md`, `CHANGELOG.md`, and `docs/HANDOVER.md` as appropriate.
3. Keep the master GitHub roadmap issue synchronized.
4. Record exact commit SHA and CI run URL.
5. Distinguish source implemented, unit-tested, instrumentation-tested, emulator-tested, and physically device-tested.

## 6. Immediate next task

Start with **B-01: reproduce and isolate the broken adhkar file-import path**. Do not change the parser or picker based on guesswork. Use test fixtures and provider diagnostics to establish whether the failure is file selection, URI access, MIME/name detection, parser compatibility, staging, or user-visible error handling.

The user's next adhkar content batch will be supplied later; no new religious content is to be fabricated or silently substituted.


## 7. Additional specialist workstreams and encyclopedia-to-app pipeline — 2026-12-06
Four roles have been added to the central workstream map:
- **I — Adhkar Encyclopedia Editorial & Source Verification:** full worksheet/record audit, source verification, explicit موثوق/غير موثق/اجتهاد labels, missing-text research, variant tracking, and reviewed workbook + attributed JSON package.
- **J — Settings Studio & Personalization:** settings behavior/persistence audit, RTL collapsible information architecture, global/screen-specific customization, accessibility, and migration safety.
- **K — Quran/Mushaf Integrity:** trusted dataset provenance, Arabic text and basmala verification, offline behavior, licensing, and text-integrity tests.
- **L — Visual System & Cross-App UI:** unified design tokens and component review across all screens, responsive phone/tablet layouts, Arabic typography, contrast, and RTL.

### Encyclopedia-to-app integration contract
1. Preserve the original XLSX and create a separately versioned reviewed copy.
2. Record source worksheet, row, category/group, original wording, exact citation, verification status, reviewer note, and variant identity for every item.
3. Separate Qur'anic text, hadith text, transmitted devotional formulas, and user-supplied/ijtihadi formulas. Do not infer hadith status from the presence of a citation or a claimed virtue.
4. Research missing requested items from primary/authoritative editions; if the exact wording or attribution cannot be verified, retain a pending record with evidence and do not invent/reconstruct it.
5. Export a schema-versioned JSON package with stable IDs, source provenance, review state, and checksums. Validate all records and detect duplicates/variants before app import.
6. Import into the app's existing DRAFT/review/approval lifecycle. Preserve counters, favorites, notes, custom groups, and user progress; never overwrite approved content silently.
7. Promote to approved content only after editorial acceptance and regression tests. Then document the content package version and exact source hash in the repository.
8. Do not dispatch a build until the user requests an evaluation build; when authorized, Debug-only unless the user explicitly changes that policy.

### Current progress truth
As of 2026-12-06 17:30 UTC, the active task board records the work as not yet executed: no reproducible import failure diagnosis, no workbook modification, no reviewed content package, and no app content merge are claimed. The latest main HEAD is `3fa4794b5d546183906cf85eaa32f990f14b7d2f`; recent Actions #1340–#1345 are documentation-triggered skips. Last verified application CI evidence remains build 10 / run #1325 on `24fcb2c`.


## Execution checkpoint — 2026-12-06 17:55 UTC
### Import investigation result
The exact uploaded workbook was inspected as an OOXML ZIP without modifying it. It contains 12 sheets:
1. فهرس الأذكار والإحصائيات (index)
2. الشيت المجمع الشامل (consolidated view)
3–11. nine category sheets: morning, evening, prayer, sleep, occasions, ruqyah, daily awrad, treasures, and salat upon the Prophet
12. خريطة تطوير الأقسام (development map)

The category sheets use seven columns: مسلسل، الذكر، عدد المرات، الفائدة، السند، التوثيق، ملاحظة التوثيق. The previous importer read only worksheet 1 and required distinct title and body columns; this did not match the workbook's layout. The consolidated sheet also duplicates category records and must not be imported alongside them.

### Changes committed to main
- `AdhkarXlsxImporter` now enumerates worksheets, skips index/consolidated/map sheets, imports matching category sheets, keeps section and row provenance, and preserves exact text cells.
- Source, benefit, file-provided documentation status and note are retained in the DRAFT record; every record remains USER_SUBMITTED_UNVERIFIED.
- Exact numeric repetition values are parsed; nonnumeric wording is preserved verbatim and marked EDITORIAL_REVIEW_REQUIRED.
- Multi-sheet regression test covers skipping index/consolidated sheets, category mapping, source/status preservation, ambiguous count handling, and whitespace preservation.
- CSV `groupName` support and JSON staging limit alignment were ported to main with regression coverage.
- Draft PR #3 was closed as superseded because its changes were ported directly to main; it was not merged.

### Verification boundary
No Gradle tests, CI, APK build, SAF/device test, workbook modification, reviewed JSON export, or content merge has been performed in this checkpoint. Issue #4 is the validation gate. Do not mark B complete until the exact uploaded workbook passes tests and device import with the expected record count and no duplicates/data loss.


## Workstream issue routing — 2026-12-06 18:00 UTC
- Importer code validation / SAF / preservation tests: Issue #4.
- Quran and mushaf source/data integrity: Issue #5.
- Settings Studio behavior and persistence audit: Issue #6.
- Cross-app visual system and responsive UI audit: Issue #7.
- Editorial review and workbook/JSON preparation: Issue #8.
These are centrally coordinated work packages; the coordinator remains responsible for dependencies, evidence, integration, and final acceptance.
