# V2 Immutable Closure Archive — Implementation Contract

Status: design checkpoint; implementation and device acceptance are not yet complete.
Base: `rebuild/clean-application-2026-12-11@acaaa55ed010769d0243714050a058e6ee055440`
Work branch: `work/v2-closure-archive-2026-12-17`

## Objective

Create a V2-native, immutable per-date archive for the daily plan. The archive is the sole source for closed-day V2 history and Achievement. It must not reuse the legacy V1 closure coordinator as its data source and must not change the V1 schema-3 archive contract.

## Required snapshot contents

Each closed date must persist, atomically and immutably:

- Operational date and IANA timezone ID.
- Closure timestamp and archive schema version.
- The exact V2 projection for that date, including stable rule IDs, item IDs, axis, placement, canonical/source placement identity, target, and typed Quran/prayer goal metadata.
- Full date-scoped V2 progress at closure:
  - Adhkar completed units/counts for each projected placement.
  - Quran visited-page sets for each projection ID and resolved page range.
  - Prayer task completion/numeric units and typed prayer-goal progress.
  - Any separately migrated typed `PrayerAccountabilityDay` payload, without flattening it into generic task progress.
- Per-axis completed/target units and scores, overall score, and recorded/total item counts.
- A deterministic content digest over canonical serialized snapshot data.

## Closure invariants

1. Closure and all V2 writes for the same date share the existing process-wide mutation lock.
2. A close operation reads projection and progress while holding that lock, validates them, and commits one complete snapshot.
3. A closed date rejects all later V2 rule/progress writes through the existing open-date guard.
4. Retrying closure with byte-equivalent canonical content is idempotent and returns the existing snapshot.
5. Retrying with different content fails closed. No silent overwrite, merge, or repair.
6. Missing/corrupt projection or progress must abort closure; never archive an empty plan as a fallback.
7. Historical reads use only the immutable V2 snapshot. Never recalculate closed-day scores from today's rules or legacy V1 stores.
8. V1 `DailyPlanClosureSnapshot`, schema version 3, and `DailyPlanClosureCoordinator` remain unchanged and continue to serve the existing V1 path.

## Architecture boundary

Add V2-specific types and storage alongside the existing legacy closure components, for example:

- `V2DailyPlanClosureSnapshot` (domain-neutral immutable DTO).
- `V2DailyPlanClosureStore` (separate preference namespace / schema).
- `V2DailyPlanClosureCoordinator` (accepts the V2 projection coordinator, V2 date progress store, and typed migration payload when verified).

Do not make the V2 store depend on `DailyPlanTask`, `DailyPlanStore`, `QuranTaskPageProgress`, or other legacy dashboard task models. Reuse the V2 projection and date-progress types already in the V2 pipeline.

## Score calculation

Use the same approved V2 scoring semantics for open-day projection and closed-day snapshot. Store the calculated values at closure, including the scoring algorithm version. Do not invent a second formula inside Achievement. If the current V2 projection does not expose sufficient unit-level totals, add a shared pure domain calculation and test it independently before wiring closure.

## Achievement/history contract

- Open date: derive live progress from the current V2 projection plus date-scoped V2 progress.
- Closed date: render exclusively from the immutable V2 closure snapshot.
- Date ranges: aggregate the stored per-axis and overall values; do not reproject closed dates.
- Missing V2 archive: show an explicit not-yet-migrated / legacy fallback state; never fabricate V2 history from V1.
- Typed prayer-accountability details remain a separate typed field and are not conflated with the V2 plan's prayer-goal counters.

## Required tests before acceptance

- Snapshot round-trip for all three axes and every typed field.
- Deterministic digest regardless of map/set iteration order.
- Same-content close retry is idempotent.
- Changed-content retry is rejected and original bytes remain unchanged.
- Concurrent progress write versus closure is serialized; no write can land after closure.
- Closed date blocks every V2 authoring/progress mutation.
- Date isolation and timezone preservation.
- Corrupt/missing snapshot fails closed without overwriting source data.
- Achievement reads open progress live and closed history only from archive.
- Regression tests prove V1 schema-3 encoding/decoding and V1 closure behavior are unchanged.

## Delivery gates

1. Exact-head CI: Kotlin compilation, unit tests, Android test compilation, lint, Quran validation, stable signing verification.
2. Device acceptance on the Huawei MatePad target: close a day, relaunch, verify history, and prove edits are blocked.
3. Only after those gates: connect V2 Achievement UI and proceed to the next integration batch.
4. No PR merge, V2 production cutover, APK build, package-ID change, or signing-key change is implied by this design checkpoint.
