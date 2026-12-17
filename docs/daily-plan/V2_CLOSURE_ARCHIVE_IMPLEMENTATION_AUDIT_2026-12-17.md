# V2 Immutable Closure Archive — Implementation Audit

Date: 2026-12-17  
Audit base: `ee5768fc69b97bae9e88caf9096ad7789ddb76f0`  
Status: implementation prerequisites verified; archive code not yet added.

## Verified existing building blocks

1. `DailyPlanMutationLock` is a process-wide reentrant serialization boundary shared by Daily Plan stores.
2. `DailyPlanClosureStore.withOpenDate(date)` holds that lock while checking legacy closure state and executing a mutation.
3. `DailyPlanRuleStore` persists V2 routines, scheduled rules and date overrides; `DailyPlanProjectionEngine.project` creates the selected-date projection with stable `projectionId` values.
4. `DailyPlanDateProgressStore` persists date-scoped task progress, legacy Quran page progress and projection-scoped Quran page progress. Its current live schema is 4.
5. `DailyPlanDhikrProgressStore` persists date-scoped canonical Dhikr counts and replay-safe event IDs.
6. `PrayerAccountabilityDay` is a typed domain model. `DailyPlanPrayerMigrationStageStore` serializes it losslessly, but that store is migration-only and must not be reused as the live V2 ledger.
7. `DailyPlanAchievementRepository` and `DailyPlanClosureCoordinator` currently consume legacy V1 closure/progress inputs. They are not a V2 archive implementation.

## Critical integration gaps

- No V2-native immutable closure snapshot/store/coordinator exists yet.
- The live V2 date-progress schema does not persist `PrayerAccountabilityDay`; the `prayerDay` property on `DailyPlanStagedProgressSnapshot` is only a read-model field for migration staging.
- The current closure gate checks only legacy closure keys. A V2 closure marker must also block every existing V2 mutation path.
- V2 achievement history must read only V2 immutable snapshots for V2-closed dates; it must not synthesize closed history from live rules or V1 summaries.
- Scores cannot be calculated by treating every item as a checkbox. Dhikr repetition counts, Quran visited pages/ranges, numeric prayer-goal units and ordinary prayer task completion need axis-specific projection-to-progress mapping.

## Storage and lock decision

Keep the V1 schema-3 archive untouched. Store V2 snapshots under a separate key prefix in the existing closure SharedPreferences file (for example, `closed_v2_<date>`) so the archive write and closure marker are one atomic SharedPreferences commit. Extend `DailyPlanClosureStore.withOpenDate` to reject either a V1 closure or a V2 closure marker while holding `DailyPlanMutationLock`. The V2 store must use the same preference file and lock, and must fail closed on a corrupt V2 marker.

This avoids a cross-file two-phase commit and ensures existing V2 progress/rule mutations automatically respect V2 closure through the shared gate. Do not change the V1 snapshot schema or its decoder.

## Required implementation sequence

1. Add a live, date-scoped typed prayer-accountability ledger (or extend date-progress schema to the next version) with strict full-field encode/decode, backward-compatible reads, and closure-guarded writes. Keep migration staging isolated.
2. Add `V2DailyPlanClosureSnapshot` with date, timezone, closure instant, schema/score algorithm versions, exact projected items and stable identities, full per-date progress payload, typed prayer accountability, per-axis scores, overall score, item counts, and deterministic SHA-256 digest.
3. Add `V2DailyPlanClosureStore` with strict validation, atomic write, readback, immutable idempotent retry, changed-payload rejection, corruption fail-closed behavior and date-range reads.
4. Add `V2DailyPlanClosureCoordinator` that holds the shared mutation lock across projection + all progress reads + snapshot persistence. It must reject a date already closed in either archive, and no mutation may slip between the read snapshot and closure commit.
5. Add one versioned V2 scoring function used for both live Achievement and archive closure. Persist the scoring algorithm version in every snapshot.
6. Connect V2 Achievement to live current-day projections and immutable V2 archives only. Preserve existing V1 Achievement behavior until an explicit, separately gated migration/cutover.
7. Add Android instrumentation coverage for full round-trip, all progress types, typed prayer fields, deterministic digest, idempotency, changed retry, corruption, closed-date write rejection across every store, concurrent close/write, timezone, and V1 regression.

## Acceptance gates

- Exact-head CI passes Kotlin compilation, unit tests, Android test compilation and lint.
- Device verification on Huawei MatePad confirms closure, reopening, date switching, and immutable historical rendering.
- Achievement/history uses only the accepted V2 archive for V2-closed dates.
- No V1 schema change, V1 data deletion, migration cutover, production V2 activation, APK build, package-ID change, or signing-key change is part of this batch.
