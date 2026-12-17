# V2 Immutable Closure Archive — Implementation Audit

Date: 2026-12-17  
Audit base: `ee5768fc69b97bae9e88caf9096ad7789ddb76f0`  
Status: archive storage/gate foundation committed; live typed prayer ledger, coordinator, scoring, and Achievement integration remain open.

## Verified existing building blocks

1. `DailyPlanMutationLock` is a process-wide reentrant serialization boundary shared by Daily Plan stores.
2. `DailyPlanClosureStore.withOpenDate(date)` holds that lock while checking legacy closure state and executing a mutation.
3. `DailyPlanRuleStore` persists V2 routines, scheduled rules and date overrides; `DailyPlanProjectionEngine.project` creates the selected-date projection with stable `projectionId` values.
4. `DailyPlanDateProgressStore` persists date-scoped task progress, legacy Quran page progress and projection-scoped Quran page progress. Its current live schema is 4.
5. `DailyPlanDhikrProgressStore` persists date-scoped canonical Dhikr counts and replay-safe event IDs.
6. `PrayerAccountabilityDay` is a typed domain model. `DailyPlanPrayerMigrationStageStore` serializes it losslessly, but that store is migration-only and must not be reused as the live V2 ledger.
7. `DailyPlanAchievementRepository` and `DailyPlanClosureCoordinator` currently consume legacy V1 closure/progress inputs. They are not a V2 archive implementation.

## Critical integration gaps

- A V2 immutable snapshot/store foundation now exists, but no V2-native closure coordinator yet.
- The live V2 date-progress schema does not persist `PrayerAccountabilityDay`; the `prayerDay` property on `DailyPlanStagedProgressSnapshot` is only a read-model field for migration staging.
- The shared closure gate now checks both V1 and V2 closure keys; V2 archive corruption fails closed. This gate still needs integration tests across every mutation store and concurrency coverage.
- V2 achievement history must read only V2 immutable snapshots for V2-closed dates; it must not synthesize closed history from live rules or V1 summaries.
- Scores cannot be calculated by treating every item as a checkbox. Dhikr repetition counts, Quran visited pages/ranges, numeric prayer-goal units and ordinary prayer task completion need axis-specific projection-to-progress mapping.

## Storage and lock decision

Keep the V1 schema-3 archive untouched. Store V2 snapshots under a separate key prefix in the existing closure SharedPreferences file (for example, `closed_v2_<date>`) so the archive write and closure marker are one atomic SharedPreferences commit. Extend `DailyPlanClosureStore.withOpenDate` to reject either a V1 closure or a V2 closure marker while holding `DailyPlanMutationLock`. The V2 store must use the same preference file and lock, and must fail closed on a corrupt V2 marker.

This avoids a cross-file two-phase commit and ensures existing V2 progress/rule mutations automatically respect V2 closure through the shared gate. Do not change the V1 snapshot schema or its decoder.

## Required implementation sequence

1. Add a live, date-scoped typed prayer-accountability ledger with strict full-field encode/decode, backward-compatible reads, and closure-guarded writes. Keep migration staging isolated.
2. Build the V2 closure coordinator around the new archive primitive. It must hold the shared mutation lock across projection + all progress reads + snapshot persistence, reject a date closed in either archive, and prevent any mutation between snapshot capture and commit.
3. Add one versioned V2 scoring function used for both live Achievement and archive closure. Persist the scoring algorithm version in every snapshot.
4. Connect V2 Achievement to live current-day projections and immutable V2 archives only. Preserve existing V1 Achievement behavior until an explicit, separately gated migration/cutover.
5. Add Android instrumentation coverage for all progress types, typed prayer fields, deterministic digest, changed retry, closed-date write rejection across every store, concurrent close/write, timezone, and V1 regression.

## Acceptance gates

- Exact-head CI passes Kotlin compilation, unit tests, Android test compilation and lint.
- Device verification on Huawei MatePad confirms closure, reopening, date switching, and immutable historical rendering.
- Achievement/history uses only the accepted V2 archive for V2-closed dates.
- No V1 schema change, V1 data deletion, migration cutover, production V2 activation, APK build, package-ID change, or signing-key change is part of this batch.


## Implemented foundation checkpoint — 2026-12-17

- `DailyPlanV2ClosureArchiveStore` and `DailyPlanV2ClosureSnapshot` are now present on the work branch. They store V2 archives under `closed_v2_<date>` in the same SharedPreferences file as the V1 closure archive.
- Snapshot payloads carry schema and scoring algorithm versions, exact projection/progress/prayer/score JSON payloads, item totals, and a deterministic SHA-256 digest. Writes are synchronous, read back, and verified; identical retries are idempotent and changed retries are rejected.
- `DailyPlanClosureStore.withOpenDate` now rejects a valid V2 archive marker and fails closed on a corrupt one. V1 and V2 close operations reject conflicting records for the same date.
- Android instrumentation tests cover archive round-trip, idempotency, digest mismatch, V2 closure mutation blocking, and corrupt-marker preservation.
- This checkpoint is only the archive/gate foundation. No coordinator, typed live prayer ledger, scoring adapter, or Achievement wiring is claimed complete.
