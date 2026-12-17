# V1 → V2 Prayer Migration Protocol

**Status:** implementation contract; no prayer data has been migrated on user devices.
**Scope:** extend the existing dry-run / journal / staged-readback bridge. Do not create a second migration system.

## Decision: preserve the typed prayer day as an independent payload

Do not flatten PrayerAccountabilityDay into LegacyDailyPlanTaskProgress or manufacture generic checkbox items for every field. That would lose distinctions between outcomes, missed reasons, makeup, Rawatib before/after, Adhan response, post-Adhan dua, first-Jamaah, post-prayer adhkar, additional Nawafil, Qiyam, and Shaf/Witr.

The migration payload must retain the canonical typed domain object:
- PrayerAccountabilityDay.date
- exactly one PrayerAccountabilityRecord for each FardPrayer
- every PrayerAccountabilityRecord field, including nullable missedReason
- NightPrayerRecord.qiyamRakaat and shafAndWitrRakaat

Duha and user-authored PrayerPlanGoal are V2-native concepts. They are not inferred from V1 and must never be synthesized during migration.

## Required bridge extension

1. Extend DailyPlanLegacyDatePayload with nullable prayerDay. It is null only when the V1 prayer-day key is absent. When present, decode through the existing PrayerAccountabilityRepository.loadDay(date); malformed or incomplete records fail the dry run.
2. Add a migration-only prayer staging store with keys scoped by migrationId + date. It stores the typed prayer day separately from live V2 progress and never writes the V1 preference namespace or the live V2 date-progress key.
3. Stage prayer payload in the same migration attempt as task overrides and Quran/task progress. Include a deterministic canonical serialization of every prayer field in the staged SHA-256 fingerprint. Keep the existing fingerprint byte format unchanged for dates with no prayer payload so previously VERIFIED/COMMITTED journal entries remain readable.
4. During readback, decode the staged prayer day and compare the full typed value with the source payload. Recompute the combined fingerprint before the journal can become VERIFIED.
5. In DailyPlanVerifiedMigrationReader, remove the blanket prayer-record fallback only after the staged prayer record exists, matches the current source fingerprint, and passes the full readback fingerprint. Missing, corrupt, partial, or conflicting staged prayer data remains LegacyFallback.
6. Carry the verified PrayerAccountabilityDay? in the V2 date-resolution/read model as an independent field. Do not map it to generic task completion. Keep Prayer-axis V2 rules and V2-authored goals separate from historical V1 accountability.
7. Closed V1 dates remain on the existing immutable V1 snapshot path until a separate V2 closure archive has passed parity and recovery tests. Do not rewrite a closed date as an open projection.

## Safety and acceptance tests

- No V1 preference value changes before/after dry run, staging, readback, rollback, or V2 preview.
- Round-trip all five prayer records and all fields, including every PrayerOutcome, each MissedPrayerReason, null/non-null reason, makeup, Rawatib bounds, Nawafil, Adhan, dua, Jamaah, post-prayer adhkar, and both night counters.
- Reject missing/duplicate prayer identities, invalid enum values, invalid dates, invalid counter bounds, and partial records without silently defaulting data.
- Tampering with any single staged prayer field invalidates the staged fingerprint and returns LegacyFallback.
- Changing the V1 prayer source after staging invalidates the source fingerprint and returns LegacyFallback.
- Retry of an identical stage is idempotent; rollback removes only migration-scoped staged data and never touches V1 or live V2 data.
- Existing no-prayer migration fingerprints and VERIFIED/COMMITTED journal entries remain backward compatible.
- Exact-head CI, Android instrumentation, migration parity/recovery, and device acceptance are required before removing the fallback or considering production activation.

## Explicit non-goals

- No migration commit/cutover or V1 deletion.
- No use of V1 DailyPlanAchievementRepository for V2.
- No changes to prayer-time scheduling or notification semantics in this migration slice.
- No APK, merge, package ID change, or signing identity change.