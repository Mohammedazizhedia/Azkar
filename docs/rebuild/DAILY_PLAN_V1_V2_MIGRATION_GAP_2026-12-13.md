# Daily Plan V1 → V2 migration gap audit — 2026-12-13

**Status: BLOCKED — schema is not yet lossless. No migration executed.**  
**Branch:** `rebuild/clean-application-2026-12-11`

## Evidence inspected

- `androidApp/src/main/java/ai/bfb/azkar/DailyPlanDashboardScreen.kt`: legacy `DailyPlanTask` and `DailyPlanStore`.
- `core-domain/src/main/kotlin/ai/bfb/azkar/domain/dailyplan/DailyPlanEngine.kt`: V2 `PlanItem` / `DailyPlan`.
- `core-domain/src/main/kotlin/ai/bfb/azkar/domain/dailyplan/DailyPlanRules.kt`: rule definitions and projection.
- `androidApp/src/main/java/ai/bfb/azkar/data/dailyplan/DailyPlanRuleStore.kt`: schema-v1 rule persistence.

## What V1 actually stores

A date-keyed JSON array under SharedPreferences namespace `azkar_daily_plans_v1`. Each task can carry:
- identity, task kind, title and detail;
- target and task completion;
- a single `dhikrId`, and/or `dhikrIds[]` for grouped membership;
- `completedDhikrIds[]` for per-member completion;
- scheduled time, reminder lead, priority and schedule-day offset;
- benefit/source metadata;
- prayer name and prayer subtask;
- Quran page-range progress is stored separately under `quran_progress_<date>`, with first/last page and visited-page set.

The legacy store also coordinates writes against `DailyPlanClosureStore`; closed dates must remain immutable.

## V2 shape inspected

Current `PlanItem` has: `id`, `axis`, `title`, optional `canonicalContentId`, `target`, `completed`, optional `scheduledAt`, and optional `sourceTemplateId`.

Rule persistence stores routine/scheduled definitions and date overrides separately. It intentionally resets definition-item completion to zero. It does not itself migrate legacy date-keyed task records, Quran progress, or closure snapshots.

## Loss / ambiguity that blocks automatic conversion

1. A V1 grouped task can represent many Dhikr IDs and a subset of completed members. One V2 `canonicalContentId` cannot represent that membership or the per-member completion set.
2. V1 prayer tasks encode prayer identity and subtask kind. Mapping them to a generic PRAYER axis/title loses machine-readable prayer linkage and cannot guarantee that the existing prayer-accountability repository remains authoritative.
3. V1 Quran tasks can describe Surah/Juz/Hizb/page-range targets; separate page progress contains visited pages. The current generic V2 item cannot faithfully encode target kind/range or visited-page state.
4. V1 includes reminder lead, priority, benefit/source and schedule-day offset. These have no equivalent fields in the current V2 `PlanItem`.
5. V1 task completion and Dhikr counter completion are not interchangeable. Group completion is derived from member IDs, while counter values/targets are held by other repositories. A migration must not invent a single completed integer from a Boolean.
6. Date closure snapshots are immutable historical evidence, not rule definitions. They must never be regenerated from today's rules or rewritten during migration.

## Required V2 compatibility contract before migration

- Extend the plan item/task contract with typed payloads for Dhikr membership and per-member completion references, prayer identity/subtask linkage, and Quran target kind/range/page-progress linkage.
- Preserve reminder lead, priority, schedule-day offset and source/benefit metadata where they are user-visible or behaviorally significant.
- Keep authoritative progress ownership explicit: Dhikr counters remain in the Dhikr counter store; prayer outcomes remain in prayer accountability; Quran visited pages remain date-scoped. The plan projection may reference these sources, not duplicate or overwrite them.
- Define deterministic stable IDs and collision handling. Unknown legacy enum values or invalid IDs must produce a migration report and preserve the raw V1 payload.
- Add a dry-run report with per-date counts, unmapped fields, conflicts, and source hashes before any write.
- Migration must be idempotent, transactional per date or use a recoverable journal, and read back every written V2 record before marking completion.
- Preserve the original V1 keys and raw values until verified V2 readback, historical parity checks, and an explicit rollback window have passed.
- Closed-date closure snapshots remain byte-for-byte untouched. Verify date-by-date parity against existing V1 task display and completion before enabling V2 as the read path.

## Safe implementation sequence

1. Finalize typed V2 payload and progress-ownership contracts.
2. Add pure mapping functions and golden fixtures for every `DailyTaskKind`, grouped Dhikr, prayer subtask, Quran target kind and malformed/unknown legacy payload.
3. Add dry-run diagnostics and deterministic idempotency tests.
4. Implement an Android migration coordinator that reads raw V1 values without mutation and checks closure state.
5. Run dry-run and parity validation for all available dates; do not switch reads yet.
6. Write V2 records with a migration journal; verify exact readback; retain V1 backups.
7. Integrate the dashboard behind a reversible read-path switch only after tests and device acceptance.

## Explicit non-actions at this checkpoint

- No V1 SharedPreferences values were read from a real user device or modified.
- No migration, deletion, preference-key rename, closure rewrite, or read-path switch was performed.
- No Kotlin migration code, APK, build, CI pass, merge, or device acceptance is claimed.

## Current decision

**Do not implement a lossy adapter from `DailyPlanTask` to the current `PlanItem`.** First extend and test the V2 contract. The existing `DailyPlanRuleStore` is a rule-definition store, not a V1 data migration.


## Follow-up implementation slice — typed compatibility payload

- Added `LegacyDailyPlanTaskPayload` as optional metadata on V2 `PlanItem`, including grouped Dhikr IDs/member completion references, prayer identity/subtask, reminders, priority, schedule-day offset and source/benefit.
- Extended `DailyPlanRuleStore` JSON round-trip for this optional field. Rule definitions continue to serialize `completed=0`; the compatibility payload does not become the authoritative counter store.
- Added separate `LegacyQuranPageProgress` value contract for date-scoped Quran range and visited pages, with validation.
- Added domain tests for projection retention/reset and invalid legacy references.
- Completed in the follow-up batch: pure `LegacyDailyPlanTaskMapper` explicitly maps all 17 persisted V1 `DailyTaskKind` values to ADHKAR/QURAN/PRAYER; unknown kinds and invalid grouped-member references fail closed. It preserves V1 task completion/target separately from V2 progress, grouped Dhikr membership/member completion, prayer identity/subtask, Quran target kind/reference, scheduled time, reminders, priority, benefit/source and day offset. Rule-store codec round-trip and domain mapping tests were added.
- Remaining gaps: Quran progress still has no V2 date-scoped persistence/journal; no dry-run, raw-payload backup, date parity or migration readback exists; no production coordinator or dashboard projection wiring exists.
- Exact-head CI is required; no device data has been touched.


## Follow-up implementation slice — exhaustive V1 task-kind mapper (2026-12-13)

- Added `LegacyDailyPlanTaskRecord` and `LegacyDailyPlanTaskMapper` in `core-domain`; all 17 persisted V1 enum values are explicitly mapped to their V2 axis.
- Unknown task kinds, empty Adhkar identity, duplicate group membership and completed member IDs outside the group fail closed rather than silently dropping data.
- V1 task completion and target are retained as compatibility metadata, not converted into V2 `completed`/counter values. Grouped Dhikr completion remains per-member. Prayer identity/subtask and Quran target kind/reference remain machine-readable.
- `DailyPlanRuleStore` JSON codec now round-trips the expanded metadata. Added domain tests for all task kinds and failure cases, plus Android instrumentation coverage for metadata persistence.
- No migration, user preference access, Quran page-progress transfer, read-path switch, APK, merge or device test occurred.


## Follow-up implementation slice — date progress store and coordinator (2026-12-13)

- Added `DailyPlanDateProgressStore`, a versioned per-date store for Quran visited-page migration staging. It validates task IDs/page ranges, rejects duplicate task IDs, preserves corrupt raw values and blocks writes to closed dates through the closure guard.
- Added `DailyPlanProjectionCoordinator`: open dates are projected from `DailyPlanRuleStore`; closed dates return the existing immutable `DailyPlanClosureSnapshot` and are not recomputed from current rules.
- Added Android instrumentation tests for date isolation, corrupt payload preservation, open-date projection and closed-date handling.
- These are additive foundations only. No V1 page-progress record was copied, no dry-run/parity/journal/readback/rollback has been run, and the live dashboard still uses V1.


## Follow-up implementation slice — read-only migration diagnostics (2026-12-13)

- Added `DailyPlanMigrationDryRun` to enumerate date-keyed V1 task and Quran-progress values, map every task through the strict mapper, validate visited pages, inspect closure state, and report per-date counts/errors and SHA-256 source fingerprints.
- It is read-only. Instrumentation tests verify V1 preference values remain unchanged, fingerprints are deterministic, and unknown task kinds are reported as unmappable.
- Migration journal/writes, V2 readback, parity checks, rollback retention and live dashboard integration remain open.
