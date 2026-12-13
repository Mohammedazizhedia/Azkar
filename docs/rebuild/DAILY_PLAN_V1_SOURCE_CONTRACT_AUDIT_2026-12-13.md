# Daily Plan V1 source-contract audit — 2026-12-13

**Audited ref:** `be3d696212879c4bb3e86084d4234d13339d9cab`  
**Purpose:** establish the exact legacy data contract before migration journaling or switching live reads. Read-only source inspection; no user data was accessed or modified.

## Confirmed V1 contracts

### Date-keyed plan tasks
- Preference file: `azkar_daily_plans_v1`.
- One plan JSON array per ISO `LocalDate` key.
- Serialized task fields: `id`, `kind`, `title`, `detail`, `target`, `completed`, `dhikrId`, `scheduledTime`, `reminderMinutes`, `benefit`, `source`, `priority`, `prayerName`, `prayerSubtask`, `dhikrIds`, `completedDhikrIds`, `scheduleDayOffset`.
- Read path rejects malformed JSON/required identity and does not silently return an empty plan. Writes check the date's closure guard and validate the existing payload first.

### Quran page progress
- Same V1 preference file, key `quran_progress_<ISO date>`.
- JSON object keyed by exact task ID; each value contains `first`, `last`, `visited`.
- Reader validates page range (1..604), visited-page membership and task identity before writing. It refuses to replace unreadable progress.
- The current migration dry-run parses these fields but its validation must be proven equivalent to the reader's full range checks before parity is accepted.

### Prayer accountability
- Separate repository: `SharedPreferencesPrayerAccountabilityRepository`.
- One date-scoped JSON record per day in its own preference namespace; prayer outcomes and subtasks are not stored inside the DailyPlan V1 task array.
- Migration must not flatten or duplicate this repository. Achievement should read it as the source of truth.

### Closed-day protection
- DailyPlanStore wraps task and Quran-progress writes in `DailyPlanClosureStore.withOpenDate`.
- The V2 projection coordinator returns a stored closure snapshot for closed dates and only projects rules for open dates.
- Closed snapshots are immutable historical records; never regenerate them from current rules or current counters.

## Important routine-generation finding
- The current legacy Quran generator explicitly limits generation to today and the next date. This is legacy behavior, not the approved V2 product rule.
- The approved V2 rule is persistent routine templates projected automatically to every applicable operational day, with independent progress per date. Do not preserve the V1 today/next-day limitation as a V2 requirement, and do not expose a separate Tomorrow feature.
- Adhkar routine seeding is date-keyed and uses initialization markers; its complete eligibility/selection semantics still require a focused audit before replacing it.

## Migration blockers (must close before any V1→V2 write)
1. Compare the dry-run's Quran validation to V1 reader validation and add malformed-range fixtures.
2. Verify every V1 task kind's full semantic payload and completion behavior against the live task consumers.
3. Define parity over task identity/order, grouped member completion, targets, reminder/priority/source metadata, Quran pages, prayer records and closure snapshots.
4. Add a deterministic journal with source fingerprints, staged-write identity, idempotency, per-date readback, interrupted-run recovery and rollback.
5. Prove V1 source values remain byte-identical throughout dry-run/staging and preserve V1 as the live authority until all checks pass.

## Next implementation slice
Complete the source-contract tests and migration parity report first. Then integrate the projection coordinator behind a reversible selected-date read gate. No migration writes or live V2 switch in this slice.

## Follow-up implementation batch — 2026-12-13 22:05 Egypt

- Updated `DailyPlanMigrationDryRun` to apply the same Quran page constraints as the live V1 reader: nonblank task ID; `1 <= first <= last <= 604`; and every visited page inside the stored range.
- Added instrumentation coverage for first page below 1, reversed ranges, visited page below range and visited page above range. Invalid records are now diagnostics, not counted as migratable.
- This is validation hardening only. It does not migrate, stage, rewrite or delete user data.
- Tests have been authored but not yet confirmed by a completed CI run on the current head.

## Follow-up batch — duplicate identity protection (2026-12-13)

- Dry-run now tracks task IDs per date and reports duplicate IDs as migration errors; it does not silently map ambiguous task identities.
- Added an instrumentation test proving duplicate task IDs are rejected and the original V1 JSON remains byte-identical.
- Source audit confirmed prayer accountability is stored separately under `azkar_prayer_accountability_v1` (per-date `day_<date>` records) and must remain a separate source of truth, not be flattened into V2 task counters.
- Closure snapshots use schema 3 and preserve exact plan JSON plus frozen progress JSON. They remain immutable and are not regenerated from current rules.
- This batch remains read-only; no migration journal or V1/V2 write has been introduced.

## Follow-up batch — full date-source and closure parity (2026-12-13)

- Extended the read-only dry run to discover dates from the separate prayer namespace (`azkar_prayer_accountability_v1/day_<date>`) and closure namespace (`azkar_daily_plan_closures_v1/closed_<date>`), not only the task/Quran namespace.
- The per-date SHA-256 now covers raw V1 task JSON, Quran progress, prayer accountability and immutable closure snapshot payloads.
- Prayer records are loaded through the existing repository contract; all five obligatory prayers and date identity are validated by the domain model.
- Closure validation now checks the frozen date, required progress arrays, exact task JSON, all five prayer identities, prayer subtask values, night prayer values, and frozen Quran page ranges/visited pages against their date-keyed sources.
- Added tests for stable fingerprints, prayer/closure discovery, source drift after closure, malformed prayer/closure records and source preservation.
- A source mismatch makes that date non-migratable; it is never auto-corrected. This is diagnostics only: no user data is staged, migrated, rewritten or deleted.
- Exact-head CI is still required before treating this batch as verified.


## Exact-head compile repair — 2026-12-13

- Exact-head run `49158453022` on `009b9ea507d967677e70a3c8b848592b7fbb0108` failed in both Debug and Release Kotlin compilation.
- Root cause: prayer and closure date keys were appended in `apply { ... }` after `buildSet` had returned an immutable `Set`; Kotlin correctly rejected the unresolved `add` calls at lines 63 and 66.
- Repair commit `9e2c8c6358644332dd7ec3263dea5154fb0d1622` moves all three date namespaces into the `buildSet` builder, keeping the dry run read-only.
- Revalidation for the repaired head is required. No pass is claimed; no migration writes, dashboard switch, APK, device test or merge occurred.
