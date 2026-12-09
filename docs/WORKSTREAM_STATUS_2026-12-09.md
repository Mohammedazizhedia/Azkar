## 2026-12-10 — Target-change consistency

- All target-changing settings paths recompute plan completion from current counter versus effective target, preserving the counter.
- Completion updates are batched across every task containing the affected Dhikr ID, including both Morning/Evening groups when a member is shared.
- Added tests for group and single-item completion synchronization. Counter-reset and device acceptance remain to be verified.

## 2026-12-10 — Deferred notification recovery

- Daily Plan reminders are queued if Android notification permission, app notifications or the Daily Plan channel is disabled; replay on resume only within 12 hours after revalidating the current task and current global/missed-reminder toggles; disabling global plan reminders clears pending plan alerts.
- Prayer follow-ups are queued when notifications/app/channel are unavailable; replay on resume within six hours and suppress if the prayer outcome is already recorded as performed/missed.
- Added unit coverage for both freshness windows and prayer outcome suppression. Exact-head CI and real device delivery remain pending.

## 2026-12-10 — Detailed missed-prayer history

- Added a selected-period missed-prayer report, newest first, with date, prayer, reason, makeup status and prevention tip.
- Preview five entries; allow expanding the full list.
- Added domain regression test for ordering and preserved makeup status.
- Exact-head CI remains pending; notification permission recovery/delivery and device acceptance remain open.

## 2026-12-10 — Current validation gate

- Legacy duplicate regression found on obsolete heads is fixed in the current branch, with tests that preserve intentional morning/evening shared members.
- Keep PR #80 Draft until CI succeeds on the current exact head; no APK or physical-device validation has been performed.

## 2026-12-10 — Legacy duplicate cleanup

- Existing and incoming manual Dhikr duplicates are removed by canonical V11 ID.
- Default Morning/Evening cards remain distinct with intentional shared daily-awrad/major-hizb members.
- Regression tests added; current head still needs exact-head CI.
## 2026-12-10 — Future-date defaults

- Automatic routine seeding applies to any selected future date; past plans remain unchanged.
- Alarm scheduler remains limited to upcoming local dates and is reconciled on resume.
## 2026-12-10 — Copy/Quran separation

- Copy Today → Tomorrow preserves generated Quran tasks on the target date and does not duplicate source-generated Quran Wird tasks.
- Custom non-Quran tasks are copied with completion reset and V11 member de-duplication.
## 2026-12-10 — Tomorrow plan copy

- Copy Today → Tomorrow preserves tomorrow's automatic defaults, copies custom tasks only, resets completion, and deduplicates Dhikr by canonical V11 ID.
- Current PR remains Draft/unmerged; exact-head CI and device acceptance are still required.
## 2026-12-10 — Grouped task integrity

- Canonical V11 master IDs now prevent duplicate manual additions across different placements.
- Daily closure snapshots archive grouped member counters and aggregate progress.
- Routine sessions preserve the requested morning/evening category order.
- PR #80 remains Draft/unmerged; exact-head CI and device acceptance remain outstanding.
## 2026-12-10 — Automatic Daily Plan and focused prayer follow-up

- Automatic per-date V11 group tasks added: morning, evening, sleep, with explicit order and canonical-ID de-duplication.
- Default times: 06:00, 16:00, and 00:00 at next local midnight. Morning/evening reminder lead 10 minutes; schedule controls are editable.
- Group cards show aggregate progress and open ordered sessions; shared daily awrad/major-hizb progress is not reset between morning/evening.
- Quran Wird remains separate. Prayer follow-up defaults to enabled/30 minutes only without stored preference; alarms reconcile on app resume.
- Notification deep link opens the selected prayer branch; five branches are collapsible.
- PR #80 remains Draft/unmerged. CI #48423826621 was triggered on earlier head `5a4f1954...`; current head requires a fresh exact-head run. No APK/device acceptance claimed.
## 2026-12-10 — Daily Plan automatic defaults and prayer UX

- Added auto-seeded compact V11 groups for morning, evening and sleep with explicit category order, canonical de-duplication, aggregate progress and ordered sessions.
- Default schedule: 06:00 morning, 16:00 evening, 00:00 next local midnight sleep; morning/evening reminder lead 10 minutes; editable from Daily Plan.
- Quran Wird remains a separate 20:00 task stream. V11 `الأحزاب الكبرى` are Dhikr catalogue entries, not Quran hizb.
- Prayer follow-up defaults to enabled/30 minutes only when no saved user preference exists. Notification deep link focuses the relevant prayer; five branches are collapsible.
- PR #80 remains Draft/unmerged. Exact-head CI and physical-device acceptance are outstanding. No APK is generated.
## Daily Plan reminder delivery safeguards — 2026-12-09

- Verified exact-head CI run #48409821886 succeeded on PR #80 head `efb4159c3e7a2fb94a716f67777e5cfc4316d07f`; APK build was skipped.
- Receiver delivery now rechecks persisted task existence, Dhikr completion and current priority for missed reminders.
- MainActivity.onResume reschedules the upcoming reminder window after users return from notification settings.
- Added JVM tests for stale/deleted/completed tasks, priority gating, local-midnight lead time and DST gap/overlap.
- PR #80 remains Draft/unmerged. The next patch requires exact-head CI; physical permission/delivery tests and Huawei MatePad/Android acceptance remain open.

## Daily Plan Dhikr session visibility follow-up — 2026-12-09

- PR #78 unified task-to-session navigation merged into main at `4a1abfa0b5bbded73b19c399692f7c65e5bd45bf`.
- PR #80 branch: `feature/daily-plan-session-visibility-2026-12-09`.
- Session-local hide/dismiss state and a separate undo stack have been added. Reopening the same plan date/member set restores visibility without resetting counter/history.
- Added JVM tests; CI passed on previous head `2f8c5c3`; current head `fe8721b` requires a fresh run.
- Issue #24 remains open for reminder audit, missed-task reporting, rollover edge cases, navigation coverage, and Huawei MatePad/Android acceptance. No APK/device test is claimed.
## Latest verified checkpoint — Daily Plan and Hijri calendar merged (2026-12-09 19:56 UTC)

- **Authoritative main HEAD:** `aa0292077118722577cf0dde8cf3d8fa2c86a111` (merge commit for PR #73; first parent `128f77c35fd7b63a754f6afa57df330f67992c15`).
- **PR #73:** [feat: integrate Daily Plan and Hijri calendar on current main](https://github.com/Mohammedazizhedia/Azkar/pull/73) is merged; merge commit `aa0292077118722577cf0dde8cf3d8fa2c86a111`. It merged 21 changed files (+2,462 / -63).
- **PR #43:** closed without merge; it remains a historical source/reference only. Its divergent branch was not merged or rebased.
- **Exact-HEAD CI:** [run #2249](https://github.com/Mohammedazizhedia/Azkar/actions/runs/48387286609), run ID `48387286609`, succeeded on `d56e2a80f148010cb47ac420505bd6a32aaa5a68`, the exact PR #73 head before merge.
  - Stable Debug keystore/certificate verification passed.
  - Quran.ws Hafs QVP `data-v0.7.0` archive passed pinned outer SHA-256 `ea87660242ebdbffa9aad5014d3b055536df60f4472f9630dd196bc5cd9e0a04`, full inventory/internal hashes, 604 QVP1 pages, 604 word sidecars, 114 surah-name QVP/SVG assets and 604 letter layers.
  - Tanzil offline source package validation and artifact upload passed.
  - Gradle unit tests, Debug/Release Kotlin compilation, Android instrumentation-source compilation, Debug/Release lint completed successfully; Gradle reported `BUILD SUCCESSFUL` (68 actionable tasks).
  - Quality report artifact: `azkar-quality-reports`, ID `16328471089`; Tanzil package artifact: `azkar-quran-offline-package-tanzil-v1.1`, ID `16327835029`. Both are temporary Actions artifacts with expiry 2026-12-23.
  - Instrumentation sources were compiled, not executed on a device. APK job was skipped; **no APK was built or delivered**.
- **Acceptance still open:** verify runtime behavior, Hijri selection/offset and manual Eid precedence, closed-day immutability, adhkar/Quran/prayer navigation, RTL, scrolling and phone/tablet layout on Huawei MatePad 2023 and an Android phone.
- **Quran integration boundary:** Daily Plan Quran task routing still resolves the target via the existing offline corpus and `QuranWirdTargetResolver`. QVP package verification does not mean Quran.ws/QVP is already the active reader source; reader integration remains a separate task.
- **Identity preserved:** `VERSION=0.3.0-dev`, `BUILD_NUMBER=10`, application ID `ai.bfb.azkar`, and existing signing identity remain unchanged. No Release build or physical-device acceptance is claimed.
- This checkpoint supersedes the earlier pre-merge status entries below; those entries are retained as historical audit records.

# Current authoritative workstream status — 2026-12-09

**Observed main HEAD at integration start:** `0f7b233469531e9efc3b3b563917e5e1680bb72d`  
**Daily Plan integration branch:** `integration/daily-plan-mainline-2026-12-09`  
**Source transplant commit:** `b4aa2aae6becdae30f952cf0a6417ecf631a4473`  
**Version/build:** `0.3.0-dev` / `10`; application ID `ai.bfb.azkar`.

## Daily Plan integration
- Clean-base review PR [#73](https://github.com/Mohammedazizhedia/Azkar/pull/73) is open as Draft, unmerged, with base `main`. Use the latest Actions run attached to the exact current PR head as the validation source; older branch/commit runs do not validate a later head.
- PR #43 remains open, Draft, unmerged and non-mergeable. Current GitHub head: `2ed659e3bee2880f7de2cd94bd912b3ed51bc74e`; base: `9dda899b7c9fd0fa46b07caf7d7048a84dfb1187`; compare with current main: 120 ahead / 145 behind. Its old ancestry is not used for integration.
- A clean branch was created directly from current main. Fourteen Kotlin source/test files and `docs/DAILY_PLAN.md` were transplanted by their exact reviewed file blobs.
- Current-main `MainActivity.kt` and its callback wiring remain unchanged. Static API inspection found the Daily Plan screen signature compatible with current dhikr, prayer and Quran callbacks; Quran navigation remains on the current `QuranWirdTargetResolver` path.
- The transfer includes the offline Hijri calendar, local adjustment, manual Eid dates, immutable closure archive, fail-closed write protection, dashboard scroll fix and calendar action.
- No source overlap was found between the PR #43 code files and the 145 commits introduced on main after the merge base. Shared documentation was reconciled separately on this integration branch.
- Exact-head Actions run [#2243](https://github.com/Mohammedazizhedia/Azkar/actions/runs/48373303823) passed on `aea40c66567e4472539b5237e69f3184ebdde34c`: 362 JVM tests (0 failures/0 ignored), Kotlin compilation, Android instrumentation-source compilation, Debug/Release lint (0 errors; 36 warnings), Quran.ws QVP and Tanzil package validation, and stable Debug signing verification. The report artifact was inspected. Instrumentation sources were compiled, not executed; APK job skipped; no APK or device acceptance.

## Preservation and ownership
- Current-main Quran.ws/QVP installer and Quran sources, V11 content, prayer/Adhan, outside-app bubble/curtain, Android workflow, signing configuration and version/build files are preserved.
- Bubble/curtain implementation remains owned by its separate workstream; no implementation file in that scope was changed.
- Keep `VERSION=0.3.0-dev`, `BUILD_NUMBER=10`, application ID and existing signing identity unchanged.
- The old PR #43 remains open as a reference until the clean integration PR is reviewed; do not merge or rebase it.

## Next gates
1. Open a Draft PR from the clean integration branch to main.
2. Inspect Actions on the exact PR head, including JVM tests, Kotlin compilation, Android test-source compilation, lint, Quran package validation and stable Debug signing verification.
3. Resolve all failures before device testing.
4. Verify Hijri date selection, manual/inferred Eid precedence, closed-day immutability, plan-to-dhikr and plan-to-Quran navigation, RTL, full-page scrolling and phone/tablet layouts.
5. No APK or Release output unless separately requested.

---

# Azkar — Workstream Status & Execution Roadmap

**Checkpoint:** 2026-12-09 05:27 UTC  
**Repository:** https://github.com/Mohammedazizhedia/Azkar  
**Baseline:** `VERSION=0.3.0-dev`, `BUILD_NUMBER=10`, application ID `ai.bfb.azkar`  
**Build policy:** Debug only when explicitly authorized. No APK was produced by this checkpoint.

This is an append-only coordinator snapshot for the Quran/Mushaf, Prayer/Adhan, Daily Plan, and import workstreams. It deliberately avoids editing the bubble/curtain implementation files and avoids rewriting the shared project-state documents while several active PRs are changing them.

## 1. Quran and Mushaf integrity

### Current source work
- [PR #42 — Quran structural metadata validation](https://github.com/Mohammedazizhedia/Azkar/pull/42), branch `fix/quran-metadata-integrity-2026-12-09`.
  - Requires all 30 Juz and 240 Hizb-quarter values and monotonic order.
  - Latest test increment adds rejection cases for invalid surah numbers/names, ayah sequence gaps, discontinuous surah transitions, and page metadata moving backwards.
  - Latest head: `b615accecbf83089773cf64e5235658012968774`.
  - Exact-head workflow #2003 (`48235592291`) is pending; no passing result is claimed yet.
- [PR #46 — Quran metadata provenance audit](https://github.com/Mohammedazizhedia/Azkar/pull/46), exact-head workflow #1990 (`48232378217`) succeeded. It documents that structural completeness does not prove page-for-page equivalence to a particular King Fahd Complex Madinah Mushaf edition.
- [PR #49 — pin Tanzil metadata source checksum](https://github.com/Mohammedazizhedia/Azkar/pull/49), exact-head workflow #1991 (`48232495480`) succeeded. The builder verifies the reviewed Tanzil metadata bytes against SHA-256 `8867c1d88191472adec9db694b3cd9f135b1a2ef580574d32cf888dcb22c5c7a` and fails closed on mismatch.

### Still required
- Compare all 6,236 ayah/page assignments and structural boundaries against an approved, licensed, edition-specific KFGQPC reference.
- Resolve the documented 56 ayah-page assignment differences and 25 page-boundary differences before changing runtime mapping.
- Confirm source license and provenance for the exact reference corpus.
- Verify offline package installation, reader page transitions, bookmarks, and package rollback on phone/tablet.
- Keep tafsir and recitation marked unavailable until licensed packages are supplied and verified.

**Status:** structural safeguards and provenance documentation are progressing; official-edition mapping and device acceptance remain open under [Issue #5](https://github.com/Mohammedazizhedia/Azkar/issues/5).

## 2. Prayer times, Adhan, and notifications

### Current source work
- [PR #45 — iqama time-boundary regression tests](https://github.com/Mohammedazizhedia/Azkar/pull/45), branch `test/prayer-iqama-time-boundaries-2026-12-09`.
  - JVM cases cover local midnight, spring DST gap, and autumn DST overlap.
  - Added Android instrumentation coverage for independent per-prayer Adhan audio URI, selected prayer slots, and volume persistence.
  - Latest head: `026a20290f3b6da37a9cd1cf96ca272b5768191c`.
  - Exact-head workflow #2004 (`48235873365`) is in progress; instrumentation sources are compiled by the workflow but are not executed on a physical device.
- Current scheduler source uses a rolling seven-day window and a single midnight refresh. Boot, date/time, timezone, exact-alarm permission-state, and package-replacement events request rescheduling.
- The calculator is explicitly labelled as an estimate, supports calculation method, Asr method, high-latitude rule, and per-prayer minute adjustments. Existing tests cover Cairo reference samples, Egyptian city preset chronology, timezone offsets, and polar-day fallback to a verified manual timetable.

### Still required
- Compare multiple Egyptian cities and dates/seasons against authoritative local timetables with a documented tolerance.
- Validate exact/inexact AlarmManager behavior, notification permission denial, Doze, reboot, force-stop, timezone/date changes, and OEM restrictions.
- Validate actual Adhan playback start/stop, audio focus, selected URI permission persistence, and each prayer's independent mapping on Huawei and Samsung.
- Do not describe calculated values as officially certified.

**Status:** source and regression coverage exist; actual alarm delivery and audio behavior remain open under [Issue #10](https://github.com/Mohammedazizhedia/Azkar/issues/10).

## 3. Daily Plan and Smart Accountability

### Current source work
- [PR #43 — Daily Plan & Smart Accountability foundation](https://github.com/Mohammedazizhedia/Azkar/pull/43), branch `feature/daily-plan-accountability-2026-12-09`.
- The branch contains the platform-neutral day/plan engine, weighted accountability scoring, canonical-ID deduplication, one-action prayer coaching, versioned immutable closed-day archive, a coordinator reading existing Dhikr/Quran/prayer progress, persistence-level guards for closed dates, and an offline Hijri calendar with Eid classification.
- Latest reviewed PR head: `2bca768f0432a2cbb9d8716b3e04377922c8bb27`.
- Added engine regression cases include Eid-over-Friday precedence, rolling-template progress reset, active-axis normalization, empty-plan scoring, and coach de-duplication. The test increment began at `6d4ccc88dfb6e4dc63b62136c2b304bac84d9b0d` and is present in the branch history.
- No workflow run is available for the exact current PR head. Earlier run #1996 passed an older commit only and is not evidence for the current head.
- GitHub reports the branch diverged from current main (99 commits ahead, 3 behind) and the PR is not mergeable at this checkpoint. Do not merge or rebase blindly; reconcile the shared documentation changes first.

### Still required
- Exact-head Kotlin/unit-test/Android-test-compilation/lint verification.
- Review every closed-date write path and preserve fail-closed behavior for unreadable archives.
- Design an explicit audited correction/reopen operation before allowing historical changes.
- Complete unified Dhikr sessions and correct deep links so tapping a Dhikr plan task opens the selected Dhikr list/session, not the plan dashboard.
- Complete Quran range sequencing/deep links, prayer coaching, period analytics, and user-controlled reminders without creating duplicate progress stores.
- Test Today/Tomorrow rollover, undo, RTL, accessibility, and phone/tablet layout.

**Status:** substantial foundation is authored, but latest-head CI and product acceptance are still open.

## 4. Adhkar file import

### Current source work
- The XLSX fail-closed repair was merged through [PR #34](https://github.com/Mohammedazizhedia/Azkar/pull/34), merge commit `8e5f94eb2a51185a29607de08db2ded32b08b6e9`.
- Exact-head workflow #1865 passed JVM tests, Android test-source compilation, Kotlin compilation, and lint.
- Eligible category sheets with malformed XML, missing headers, missing essential metadata columns, or no importable rows now fail the import with a worksheet-specific Arabic error rather than silently producing a partial draft.
- [Issue #12](https://github.com/Mohammedazizhedia/Azkar/issues/12) is closed as completed because the source defect and regression tests were merged and CI-validated.
- [Issue #4](https://github.com/Mohammedazizhedia/Azkar/issues/4) remains open. The approved V10_2 workbook still needs end-to-end Android Storage Access Framework (SAF) acceptance.

### Still required
- Import the exact approved workbook through SAF on the target Android/HarmonyOS-compatible workflow.
- Verify all 25 groups, 290 Dhikr materials, and 347 memberships from the approved V10_2 source, with no consolidated-sheet duplicates.
- Verify Arabic diacritics, references, benefits, source-status labels, and original count wording remain intact.
- Confirm imported data is staged as DRAFT only and does not overwrite the active package or user counters, favorites, notes, or progress.
- Reproduce JSON, CSV, and XLSX provider behavior on Huawei/Samsung when a verified Debug build is authorized.

**Status:** source repair is CI-validated; real workbook/SAF/device acceptance remains open.

## 5. Shared-file and parallel-work boundaries

- Bubble/curtain implementation remains owned by its separate workstream. Do not edit `MainActivity.kt`, `AndroidManifest.xml`, `AdhkarExperienceSettingsSection.kt`, `OutsideAppDhikrBubbleService.kt`, or related bubble/curtain code as part of the work above.
- Bubble/curtain integration PR #52 is separate; its exact-head CI #2001 succeeded, APK jobs were skipped, and device QA remains pending. This checkpoint does not modify or approve that PR.
- Prefer isolated domain, data, and test files for Quran, prayer, Daily Plan, and import. Coordinate before touching shared navigation or settings.
- Do not merge Draft PRs, build/download APKs, create Release output, change package identity, version/build, or signing configuration without explicit authorization.

## 6. Execution order

1. Resolve any failures from exact-head workflows #2003 (Quran) and #2004 (Prayer); rerun only after fixes.
2. Reconcile PR #43's three-commit base drift and shared documentation conflicts without discarding its feature work; then obtain exact-head CI.
3. Continue Quran edition-specific provenance and real-corpus comparison without replacing runtime data prematurely.
4. Complete Prayer/Adhan test coverage, then perform physical notification/alarm/audio acceptance.
5. Complete exact V10_2 workbook SAF import acceptance; keep issue #4 open until verified.
6. Finish Daily Plan's audited correction path, unified Dhikr sessions, Quran links, prayer coaching, analytics, and reminders.
7. Update the canonical project-state and roadmap documents after the active feature branches are reconciled, so shared documentation does not create avoidable merge conflicts.

**No APK, device test, Quran text replacement, catalog publication, Release build, or PR merge was performed by this checkpoint.**


## Reconciliation checkpoint — 2026-12-09 07:30 +02:00

This addendum supersedes earlier status statements above where the branch head or Actions run has since changed. It is intentionally append-only so the earlier checkpoint remains auditable.

### Exact current PR and CI state
- **Quran structural validation — PR #42:** current head `b615accecbf83089773cf64e5235658012968774`; workflow #2003 (`48235592291`) is still running. SDK/JDK/Gradle setup, launcher asset validation, Quran catalog signing tests, Tanzil package validation, and source-package upload have passed. Kotlin/unit tests, Android test-source compilation, and lint remain in progress. No APK is produced by this workflow.
- **Tanzil metadata pin — PR #49:** exact-head workflow #1991 (`48232495480`) succeeded on `515473da4b8256005dcf7b5b74d4cad621f57e98`. This validates the builder pin/tests, not official Mushaf page mapping.
- **Prayer/Adhan — PR #45:** current head `026a20290f3b6da37a9cd1cf96ca272b5768191c`; workflow #2004 (`48235873365`) is still running. Setup and Quran package validation passed; Kotlin/unit tests, Android test-source compilation, and lint are in progress. Its new instrumentation test sources are compiled by CI but not executed on a device.
- **Daily Plan — PR #43:** current head reported by GitHub is `c9d03b2c448fa618f0b3e3b5fbae650768edff18`; PR remains Draft, unmerged, and `mergeable=false`. Its base SHA is `9dda899b7c9fd0fa46b07caf7d7048a84dfb1187`, older than current main `51a8fc703997eb6e8d99dbd8d717645255aac0e3`. No pull_request workflow run is currently returned for the exact current head. Earlier passing runs are for older commits and must not be used as validation of this head. Do not blindly rebase or merge; inspect/reconcile the changed-file diff and base drift first.
- **Coordinator documentation — PR #53:** head `759267c433ba7b87cee64914431b31708bb44b86`; exact-head workflow #2005 (`48236129358`) is still running. This addendum will trigger a new workflow after commit.
- **Bubble/curtain integration — PR #52:** separate ownership; latest observed head `0869d301d8d3d59d3cceb508d8a07d7a14643e2c`, workflow #2018 (`48236663026`) was pending with no job details yet. This workstream does not modify its files.

### Import audit correction and acceptance
- Main currently contains `AdhkarXlsxImporter.kt` and JVM regression tests. The importer reads category worksheets, intentionally excludes index/consolidated/taxonomy sheets for the V9-style workbook, preserves Arabic text/source/benefit/documentation notes and source locators, and stages the result as DRAFT. The consolidated-workbook path is also handled separately when membership columns are detected.
- Issue #4 remains open for end-to-end SAF acceptance; Issue #12 is closed for the earlier source defect. No actual Android SAF acceptance is evidenced by source tests alone.
- Important dataset distinction: the V9 workbook audit records **271 non-empty dhikr text cells across nine category sheets** (excluding the consolidated sheet), whereas the V10_2 acceptance target is separately stated as **25 groups / 290 materials / 347 memberships**. These are different source versions/counting units and must not be conflated. Verify the exact approved workbook/version before asserting expected counts.
- Import acceptance must reconcile category sheets vs consolidated memberships, verify no duplicate placements, preserve diacritics and source fields, keep every imported record in DRAFT/USER_SUBMITTED_UNVERIFIED, and prove existing user progress/favorites/notes remain unchanged. This requires the exact workbook through Android SAF on a real target device; no such test is claimed here.

### Next safe actions
1. Let #2003 and #2004 finish, inspect failed steps/logs if either fails, and rerun only the corrected exact head.
2. Obtain a valid exact-head CI run for PR #43 after resolving its three-commit base drift and any changed-file conflicts; keep its closed-day fail-closed/serialization protections intact.
3. Continue Quran corpus comparison only against an approved licensed edition reference; do not replace runtime page metadata based solely on structural checks or the recovered Tanzil snapshot.
4. Keep prayer calculator outputs labelled as estimates until Egyptian city/date comparisons and device alarm/audio tests are documented.
5. Keep Issue #4 open until the exact approved workbook is imported through SAF and counts/data preservation are reconciled.
6. Do not edit bubble/curtain implementation, shared navigation, prayer runtime, or import runtime as part of this documentation-only coordinator update.

**This checkpoint changes documentation only. No application source, runtime data, version/build/package/signing, APK, merge, or device state was changed.**


## CI result follow-up — 2026-12-09 07:31 +02:00
- Prayer/Adhan PR #45 exact-head workflow #2004 (`48235873365`) has now completed successfully on `026a20290f3b6da37a9cd1cf96ca272b5768191c`. This confirms the current JVM/unit tests, Android instrumentation-source compilation, Kotlin compilation, lint, and Quran source-package validation. It does **not** execute the instrumentation tests on a device and does not validate actual AlarmManager delivery or Adhan playback.
- Coordinator PR #53's first documentation-only workflow #2005 (`48236129358`) completed successfully on its previous head. This new append-only checkpoint creates a fresh exact-head run; its result must be checked separately.
- Quran PR #42 workflow #2003 (`48235592291`) remains in progress at this check; its Kotlin/test/lint step has not yet completed. Do not report it as passed until the run concludes successfully.


## V10_2 source JSON structural audit — 2026-12-09 07:33 +02:00
A read-only audit was performed against the Library copy `azkar-encyclopedia-v10_2.source.json` (943,229 bytes). No source file or application data was modified.

- The file declares 291 `master_items`; one record (ID 260) belongs only to the technical group `مقترح - خصائص التطبيق`. Excluding that technical-only record leaves 290 content records and 25 user-facing groups.
- The authoritative `master_items[].groups` matrix contains **348** content memberships after excluding the technical row. This differs from the earlier documented target of 347 and must be reconciled with the approved source/version before accepting a final count.
- The per-group `by_sheet` projection contains 346 content item rows. It is short by two entries in `مقترح - أدعية القرآن`: master IDs 221 and 224 have that group in their authoritative `groups` arrays, but their exact texts are absent from the corresponding `by_sheet` item rows. Other compared group projections matched the master matrix.
- The current V11 JSON importer uses `master_items[].groups` as the authoritative placement matrix, so those two memberships are still created. However, `by_sheet` is also used to recover subgroup headings; the two missing rows therefore cannot receive their source subgroup metadata. This is a source consistency defect, not a reason to invent or reconstruct subgroup assignments.
- All 291 master records have the expected keys; 290 user-facing content rows have nonblank text, default-count text, source, and reliability. Two user-facing records have blank benefits. The importer preserves a missing benefit as null rather than inventing one.
- Import regression acceptance should now assert: 290 non-technical canonical records; 25 user-facing groups; 348 authoritative memberships pending source-owner reconciliation; exactly two projection gaps (IDs 221 and 224) with a visible review warning or fail-closed policy; one excluded technical row; and preservation of all original Arabic/source/count fields. Do not silently rewrite the Library source JSON or claim the older 347 count is confirmed.

**Decision:** retain the master membership matrix as the placement source of truth, but do not mark the V10_2 import accepted until the 347-vs-348 count and the two missing `by_sheet` rows are resolved against the approved source. Keep all imported material DRAFT / USER_SUBMITTED_UNVERIFIED.


## Engineering follow-up — 2026-12-09 07:39 +02:00
- Quran PR #42: the prior exact-head run #2003 failed one newly added test because it constructed an invalid `QuranAyah` before entering `assertThrows`; the model correctly rejected the invalid value at construction time. The test was corrected to assert the model-level copy operation itself. Fix commit: `d849faea4cb0db39cfc6bebd9d65bfcb5d2365c0`. Fresh exact-head run #2024 (`48237212993`) is in progress; the Kotlin/unit-test/Android-test-compilation/lint step has not completed yet.
- Import PR #54: created isolated branch `fix/matrix-import-projection-audit-2026-12-09`. It changes only `AzkarEncyclopediaJsonImporter.kt` and its JVM test. The importer now reports missing/ambiguous/unmatched `by_sheet` projection metadata while retaining authoritative `master_items[].groups` placements, and avoids guessing subgroup ownership when duplicate texts make mapping ambiguous. It also uses the source title instead of hard-coding V11. Exact-head run #2027 (`48237549850`) is in progress; no test pass is claimed yet.
- Prayer PR #45 exact-head run #2004 remains successful. Its instrumentation sources were compiled, not device-executed.
- The latest coordinator documentation change is on PR #53; run #2023 (`48237107531`) is queued. Check its exact-head result after completion.
- PR #43 remains Draft/unmerged with no exact-head CI run for its current SHA `c9d03b2c448fa618f0b3e3b5fbae650768edff18`; base drift and documentation overlap remain to be reconciled before merge.

**No PR was merged and no APK was produced.**


## Latest verification and implementation checkpoint — 2026-12-09 07:42 +02:00
- **Quran PR #42:** corrected exact-head workflow #2024 (`48237212993`) completed successfully on `d849faea4cb0db39cfc6bebd9d65bfcb5d2365c0`. JVM tests, Android test-source compilation, Kotlin compilation, lint, and Quran source-package validation passed. Debug/Release APK jobs were skipped. This is structural validation, not official-edition corpus acceptance.
- **Prayer PR #45:** exact-head workflow #2004 (`48235873365`) succeeded. Its new instrumentation source was compile-checked only; device alarm/audio acceptance remains open.
- **Import PR #54:** latest head `549473305c2ac267bafb207e07656e6081308e15` includes the missing-projection and duplicate-text ambiguity regression tests. Exact-head workflow #2032 (`48237758391`) is pending; do not claim test success yet. Scope remains the importer plus its JVM test only.
- **Daily Plan PR #43:** added the inferred Hijri Eid-to-closure snapshot regression test in commit `496c959b1ca6b799570c0200b774ebd0fa2d2097`. No pull_request workflow run is returned for this exact SHA. PR remains Draft and non-mergeable; base/documentation drift remains unresolved. Issue #24 was updated with this gate.
- **Coordinator PR #53:** latest documentation head `8d9e06c7a2369028e5438de3863b90e4bf0c31cb`; exact-head workflow #2028 (`48237605635`) is pending. Earlier run #2005 passed on an older documentation-only commit, not this head.
- **Import Issue #4**, **Quran Issue #5**, **Prayer Issue #10**, and **Daily Plan Issue #24** received status comments with the above evidence and remaining acceptance gates.

**No PR merged, no runtime Quran data changed, no workbook/source JSON modified, and no APK/Release/device acceptance was produced.**

---

## Reconciliation addendum — 2026-12-09 06:08 UTC

This addendum supersedes stale status statements above where they conflict with the live repository state. Earlier V9/V10.2 audits remain historical audit records only; **V11 is the sole current encyclopedia source**.

### Canonical content source
- The canonical bundled source on `main` is `androidApp/src/main/assets/content/azkar-encyclopedia-v11.source.json`.
- V11 remains the approved source line; do not restore V10.2 or retain a parallel V10.2 asset as an active import source.
- PR #55 (`fix/v11-quran-surah-al-mulk-routing-2026-12-09`) is the active V11 importer/review workstream, current head `c7b5ce66dd07a70818e63458b22b3105c2df5181`. Exact-head workflow #2062 (`48240615772`) is still in progress at this checkpoint. Do not claim its tests passed or merge it until the current review is complete and exact-head CI succeeds.
- V11 decisions to preserve: Surah Al-Mulk stays in the Quran/Mushaf source and is not projected as a Dhikr card; source-provided wording/counts are preserved; proposed categories remain visibly marked as proposals; no staged or approved user batches may be silently overwritten. Expected import projection currently recorded by PR #55 is 289 Dhikr records / 348 placements / 25 groups / zero unclassified placements, subject to the active source review.

### Verified active workstream snapshots
- **Bubble + curtain:** PR #52 merged successfully into `main` as `dc80bb283d4236155e8af6392c706a48430b21d2`. Exact-head CI #2045 (`48239096565`) succeeded on source head `d11b24c5bec65f66be24a6331496e67446a645f1`. No APK was built. Physical-device QA remains open.
- **Quran structural metadata:** PR #42 current head `d849faea4cb0db39cfc6bebd9d65bfcb5d2365c0`; exact-head workflow #2024 (`48237212993`) succeeded. This is structural validation, not page-for-page official Mushaf edition acceptance.
- **Tanzil metadata pin:** PR #49 current head `515473da4b8256005dcf7b5b74d4cad621f57e98`; exact-head workflow #1991 (`48232495480`) succeeded.
- **Quran metadata provenance:** PR #46 current head `b12e803cf218fbb4e81140e654334c5de6eac4b4`; exact-head workflow #1990 (`48232378217`) succeeded.
- **Prayer/Adhan boundary tests:** PR #45 current head `026a20290f3b6da37a9cd1cf96ca272b5768191c`; exact-head workflow #2004 (`48235873365`) succeeded. Instrumentation sources were compiled, not executed on physical hardware.
- **Daily Plan:** PR #43 current head `496c959b1ca6b799570c0200b774ebd0fa2d2097`; no workflow run is recorded for this exact head and GitHub reports it non-mergeable/dirty. Keep it independent; reconcile base drift and shared-file conflicts before merge.
- **Coordinator documentation:** this PR #53 head is `af96e340aa140b34e0f36bfe61260d3d2654480d`; exact-head workflow #2033 (`48237877270`) succeeded. This addendum creates a new commit and therefore requires a fresh exact-head workflow.

### Superseded integration candidates
- PR #52 is the accepted integration source and is now merged. PR #51, #57, #50 and #47 are older source/integration candidates for the same bubble/curtain scope; do not merge them separately or reapply their changes. Retain their history for traceability until their closure is coordinated.
- PR #54 was closed unmerged after its V11 matrix/projection audit was ported into PR #55.
- Do not delete historical audit notes merely because they refer to V10.2. They are retained as historical evidence, but they must not be used as the current content baseline.

### Build gate
No APK is produced by the verification workflow. A Debug APK may be built only from a single verified, integrated `main` state after the V11 review/import fixes and other selected ready workstreams have been reconciled and exact-head CI has passed. Do not label an APK current if it omits any merged/latest accepted update. Device QA remains separately reported; CI does not substitute for device testing.


## Mainline reconciliation refresh — 2026-12-09 06:11 UTC

- Current `main` is `fc855d2c945f92648600e099db76c57c8d8fc970`.
- Since the previous addendum, PR #44 was merged as `fc855d2c945f92648600e099db76c57c8d8fc970`; it corrects only the scheduler's stale seven-day-window KDoc and does not change runtime scheduling.
- PR #52, #42, #49, and #45 remain merged as recorded above. Their physical-device and/or official-edition acceptance gates remain open where stated.
- V11 review PR #55 has continued to move in the parallel review conversation. Latest observed head is `30ee9eb76fcd044008a88185250f09f6879fa164`; no exact-head workflow run was visible for that SHA at this checkpoint. GitHub reports the branch dirty against current main because its shared documentation snapshots predate the merged mainline updates. The V11 review owner has been notified; this coordinator branch does not edit PR #55 or its implementation files.
- Daily Plan PR #43 remains at `496c959b1ca6b799570c0200b774ebd0fa2d2097`, with no exact-head CI and unresolved base/shared-file reconciliation. Keep it isolated.
- PR #58 carries the Quran provenance documentation and comparison fixture onto current main. Its exact-head workflow #2068 (`48241537558`) is in progress; do not merge until it succeeds.
- This documentation PR's previous exact-head run #2064 applies only to the preceding document commit. The refresh itself requires a new exact-head CI run.
- No APK has been produced. No release, version/build/package/signing change has been made.


## Final coordination refresh — 2026-12-09 06:17 UTC

- Current `main` is `6ffca51d062ca6fca6d12f8cdbfd72d9ab15de77`. PR #58 has merged; exact-head CI #2068 (`48241537558`) succeeded on `47cae15f35557971fe13300370fbce7101ec8f92`.
- **V11 remains the only bundled encyclopedia source.** The active review PR #55 has continued moving; latest observed head is `82acd4063bbf2badbdb1ca6d9a7d7cecef6e28d8`. Run #2062 failed on the older head `c7b5ce66dd07a70818e63458b22b3105c2df5181`; no exact-head workflow is visible for the current head. PR #55 remains dirty against main because its shared project documents predate the mainline merges. The parallel V11 reviewer has been notified; do not overwrite or merge this branch from the coordinator.
- **Daily Plan orphan work:** branch `feature/daily-plan-dhikr-session-2026-12-07` at `fc70b230847afd62d2e90aa270368ec393567f43` has 33 commits and no PR. It contains session-scoped completion visibility/undo, missed-dhikr reminders, per-task reminder controls, overdue/partial task reporting, and subgroup-aware grouping. These symbols/features are not present in current main. It overlaps PR #43 files and has no exact-head CI; PR #43 has been notified to compare it before declaring Daily Plan complete. Do not merge either snapshot blindly.
- **Daily Plan PR #43:** GitHub head remains `496c959b1ca6b799570c0200b774ebd0fa2d2097`; a separate report referenced `5afd04646d47876a25efda9ecee91424917ef04d`, which is not the current GitHub PR head. No exact-head CI exists and the PR remains dirty/non-mergeable. Keep its feature branch untouched pending reconciliation.
- **Adhkar redesign PR #31:** PR #41 already merged a clean integration of earlier work, and PR #52 separately merged the hardened external bubble/curtain. PR #31 remains a large divergent WIP with shared-file overlap and no exact-head CI; extract only remaining approved deltas on a current-main branch. Do not merge its historical branch wholesale.
- **Orphan branch audit:** `feature/adhkar-experience-redesign-2026-12-08-clean` is an older subset superseded by PR #41/#31; `feature/mushaf-reader-redesign-2026-12-07` is fully behind main; the two `work/*mushaf-download-center*` branches are older snapshots of download-center files already present in the later mainline integrations. No branch was deleted.
- This refresh creates a new documentation commit. Run #2070 validates only the previous document head; a fresh exact-head run is required for this commit.
- No APK has been produced. `VERSION=0.3.0-dev` and `BUILD_NUMBER=10` remain unchanged; the JSON content source version V11 is distinct from the app build number.


## Daily Plan PR #73 compile correction — 2026-12-09 18:16 UTC

- Exact-head verification run #2225 on `cbc9ae0dfbd803de47ef3e5ad7e2e9d08e486ce7` completed with failure in the Kotlin/Gradle step. The stable Debug keystore verification passed; Quran.ws QVP archive verification and Tanzil offline source package validation passed.
- The compiler reported one source error: `DailyPlanDashboardScreen.kt:853` referenced unresolved `Icons.Default.Today`.
- Fixed the calendar button to use the supported Material `DateRange` icon and added its explicit import. Commit: `f3cc2dfcbdae63c9bb3a0da2551807d5293b15fe`.
- PR #73 remains open and Draft. The previous run #2225 applies to the old head and is not evidence of a passing build for the fix.
- No workflow run/check is yet visible for the corrected head. The GitHub contents commit did not produce a new Actions run in the observed API results; a fresh CI execution is still required before marking the fix verified.
- APK job was skipped; no APK/release/device test was produced. Version/build, application ID and signing material were not changed.


## PR #73 exact-head CI synchronization — 2026-12-09 18:23 UTC

- PR #73 current head is `7ceaec71e3a4716c9061290e2eafa1e755b8d397`; run #2241 (`48371998548`) was triggered on the immediately preceding code-fix commit `f3cc2dfcbdae63c9bb3a0da2551807d5293b15fe` before the subsequent status-documentation commit.
- At this checkpoint, run #2241 is still in progress. The stable Debug signing job and Quran.ws QVP plus Tanzil package validation steps have passed; Gradle unit tests, Android test compilation, Kotlin compilation and lint are still running.
- Treat #2241 as useful validation of the source-code fix, but not as exact-current-PR-head evidence. A fresh pull_request run on the current PR head is required before approval/merge.
- Job log retrieval returned an upstream BlobNotFound response while the job was active; this is a log retrieval limitation, not evidence of a build failure.
- No APK, release, merge, version/build/package ID change, or signing-key change has occurred.
