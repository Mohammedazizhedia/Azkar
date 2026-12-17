# V2 Immutable Closure Archive — Implementation Audit

Date: 2026-12-17  
Audit base: `ee5768fc69b97bae9e88caf9096ad7789ddb76f0`  
Status: archive storage/gate, live typed prayer ledger, closure coordinator, axis scoring, and data-layer Achievement aggregation implemented on the work branch; exact-head CI and expanded/device acceptance remain open.

## Verified existing building blocks

1. `DailyPlanMutationLock` is a process-wide reentrant serialization boundary shared by Daily Plan stores.
2. `DailyPlanClosureStore.withOpenDate(date)` holds that lock while checking legacy closure state and executing a mutation.
3. `DailyPlanRuleStore` persists V2 routines, scheduled rules and date overrides; `DailyPlanProjectionEngine.project` creates the selected-date projection with stable `projectionId` values.
4. `DailyPlanDateProgressStore` persists date-scoped task progress, legacy Quran page progress and projection-scoped Quran page progress. Its current live schema is 4.
5. `DailyPlanDhikrProgressStore` persists date-scoped canonical Dhikr counts and replay-safe event IDs.
6. `PrayerAccountabilityDay` is a typed domain model. `DailyPlanPrayerMigrationStageStore` serializes it losslessly, but that store is migration-only and must not be reused as the live V2 ledger.
7. `DailyPlanAchievementRepository` and `DailyPlanClosureCoordinator` currently consume legacy V1 closure/progress inputs. They are not a V2 archive implementation.

## Critical integration gaps

- The V2 immutable snapshot/store and V2-native closure coordinator are now implemented.
- The live V2 typed prayer-accountability ledger now persists `PrayerAccountabilityDay` separately from the migration-only staging store; its full payload is included in the V2 closure archive.
- The shared closure gate now checks both V1 and V2 closure keys; V2 archive corruption fails closed. This gate still needs integration tests across every mutation store and concurrency coverage.
- `DailyPlanV2AchievementRepository` now reads V2 immutable snapshots for V2-closed dates and the current open V2 projection only; it does not synthesize historical V2 days from V1 summaries.
- Axis-specific scoring is now implemented for Dhikr repetition counts, Quran visited pages/ranges, numeric prayer-goal units, ordinary prayer task completion, and typed default-prayer records (fard, rawatib, adhan response/dua, post-prayer adhkar, qiyam and shaf/witr). Exact UI/runtime parity still needs acceptance.

## Storage and lock decision

Keep the V1 schema-3 archive untouched. Store V2 snapshots under a separate key prefix in the existing closure SharedPreferences file (for example, `closed_v2_<date>`) so the archive write and closure marker are one atomic SharedPreferences commit. Extend `DailyPlanClosureStore.withOpenDate` to reject either a V1 closure or a V2 closure marker while holding `DailyPlanMutationLock`. The V2 store must use the same preference file and lock, and must fail closed on a corrupt V2 marker.

This avoids a cross-file two-phase commit and ensures existing V2 progress/rule mutations automatically respect V2 closure through the shared gate. Do not change the V1 snapshot schema or its decoder.

## Required implementation sequence

1. [x] Add a live, date-scoped typed prayer-accountability ledger with strict full-field encode/decode and closure-guarded writes. Migration staging remains isolated.
2. [x] Build the V2 closure coordinator around the archive primitive; hold the shared mutation lock across projection, all progress reads, scoring and snapshot persistence.
3. [x] Add versioned axis-specific V2 scoring and persist the scoring algorithm version in every snapshot.
4. [x] Add a V2 Achievement data repository reading current open projections and immutable V2 archives only. Existing V1 Achievement remains unchanged.
5. [ ] Expand instrumentation coverage for concurrent close/write, corrupted archive preservation, timezone transitions, all progress subtypes, and V1 closure regression; pass exact-head CI and device acceptance.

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


## Implementation update — 2026-12-17 (supersedes the earlier open-gap notes)

- Added `DailyPlanV2PrayerProgressStore` as a live, date-scoped typed prayer ledger. It is not the migration staging store and every write uses the shared closure gate.
- Added archive-facing read access to the existing V2 date-progress store without changing its schema.
- Added `DailyPlanV2ClosureCoordinator`. It holds `DailyPlanMutationLock` across rule projection, date progress, Dhikr counts/events, typed prayer reads, axis scoring, and immutable archive persistence.
- The snapshot retains ordered projected placements and source identities, native Quran/prayer targets, legacy source metadata, all progress ledgers, full typed prayer JSON, per-axis totals, scoring version, timezone, close instant, and SHA-256 digest.
- Prayer scoring maps the approved stable default item IDs to typed fard outcomes, Rawatib, adhan response, post-adhan dua, post-prayer adhkar, qiyam, and shaf/witr records. Custom prayer goals continue to use bounded numeric task progress.
- Added `DailyPlanV2AchievementRepository`; it aggregates V2 archives and only the current open V2 projection. It never backfills missing historical dates from V1.
- `DailyPlanProjectionCoordinator` now returns a V2 closed result before attempting live projection or legacy migration fallback.
- Added instrumentation tests for typed prayer round-trip, typed prayer scoring, archive idempotency, Achievement aggregation, and rejecting date-progress/Dhikr/prayer writes after closure.
- Exact-head CI is still running/pending on the latest branch commits. No CI pass or device acceptance is claimed yet. V1 remains authoritative; no merge, APK, or production V2 activation.

### Final refinement checkpoint — 2026-12-17
- Progress is scored by stable projection identity, matching the V2 preview and reader writes.
- Adhkar member selections, Quran visited pages, custom prayer numeric units, and typed prayer defaults feed the axis score. MISSED/NOT_YET obligatory prayers are not treated as complete.
- Added coverage for close/write concurrency, V1/V2 closure conflict, changed archive retry rejection, and both live and archived Achievement summaries.
- The branch's exact-head CI is the next gate. Remaining acceptance includes corrupt-archive/recovery edge cases, timezone boundary tests, and actual device workflow validation.

### Closed-day read path update
V2 archive reads are now carried through `DailyPlanDateResolution.ClosedV2` → `DailyPlanDashboardSource.ClosedV2` → `DailyPlanDashboardV2Presentation.ClosedV2`. The opt-in preview displays frozen V2 totals/score read-only. Adapter tests verify the exact snapshot is preserved; full destination navigation and device acceptance remain open.


## 2026-12-17 — implementation and CI status superseding initial audit

The implementation checklist items 1–4 are complete: live typed prayer ledger, immutable V2 archive, lock-spanning closure coordinator, versioned axis scoring and V2 Achievement aggregation. The expanded instrumentation test source covers concurrent close/write, corrupt archive marker preservation, digest mismatch, typed prayer round-trip/scoring, V1 closure conflict, changed retry, post-close writes, and live/closed Achievement.

- Passed CI: [#50067735268](https://github.com/Mohammedazizhedia/Azkar/actions/runs/50067735268) on 824291c66fa97f2f813054cc14ed61568296fd3b.
- Current exact-head CI: [#50070665013](https://github.com/Mohammedazizhedia/Azkar/actions/runs/50070665013) on c3e90b28c84d311417033a2bd5b2c2fad997aba4 is pending.
- Device acceptance and complete Create/View/Achievement UI wiring remain open. No production V2 activation or V1 history migration is claimed.
