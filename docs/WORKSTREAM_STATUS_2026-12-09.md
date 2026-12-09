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
