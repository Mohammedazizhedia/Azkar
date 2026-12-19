# Prayer migration staging store checkpoint — 2026-12-17

## Implemented in this checkpoint

- Added `DailyPlanPrayerMigrationStageStore.kt` in the V2 migration data layer.
- Uses a dedicated app-private preferences file: `azkar_daily_plan_prayer_migration_stage_v1`.
- Stage keys are scoped by both the migration ID and date.
- Stores the full typed `PrayerAccountabilityDay` independently from generic task progress and independently from the V1 prayer source.
- Preserves every `PrayerAccountabilityRecord` field: prayer identity, outcome, missed reason, makeup state, rawatib before/after, additional nawafil, adhan response, dua after adhan, first jamaah and post-prayer adhkar.
- Preserves the night record: shaf/witr and qiyam rak'ah counts.
- Enforces exactly the five unique obligatory prayer identities, strict enum decoding, date/key parity, and domain-model validation.
- Staging is immutable for a given migration ID/date; retries must match the existing typed value.
- Removal is restricted to the migration-scoped key.

## Explicitly not complete yet

This is the storage primitive only. It is **not yet wired** into:
1. `DailyPlanLegacyDatePayload` and the dry-run accepted payload.
2. `DailyPlanMigrationCoordinator` stage/readback/rollback sequence.
3. `DailyPlanStagedFingerprint` canonical hash.
4. `DailyPlanVerifiedMigrationReader` and the V2 read model.
5. Android instrumentation tests and exact-head CI.

Therefore prayer dates must continue to return `LegacyFallback`. No existing verified migration fingerprint is changed by this standalone store. No V1 source, V1 closure snapshot, live V2 progress, production dashboard, scheduler, or achievement path was modified.

## Next closed task

Integrate this store into the existing migration pipeline as one atomic typed payload:
- expose nullable prayer data only when the V1 day key exists; malformed data must fail closed;
- stage it alongside task/Quran migration data;
- include a deterministic serialization of every prayer field in the staged fingerprint while retaining byte-for-byte compatibility when prayer data is absent;
- read back and compare the complete typed value before marking the journal VERIFIED;
- rollback only the current migration's prayer stage on a safe failed attempt;
- carry the verified typed day separately through the V2 read model;
- retain the prayer fallback until all checks pass.

Acceptance requires instrumentation coverage for full-field round-trip, duplicate/missing prayer rejection, tampering, source drift, idempotent retry, rollback isolation and proof that V1 bytes remain unchanged, followed by exact-head CI. PR #124 remains Draft/open/unmerged; no APK or production cutover.
