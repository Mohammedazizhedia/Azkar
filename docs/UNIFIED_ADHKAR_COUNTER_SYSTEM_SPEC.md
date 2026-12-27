# Unified Adhkar Counter System — Approved Specification

Date: 2026-12-27
Status: Approved behavior; implementation present on main; exact-main verification pending.

## Content-source boundary
- V12 remains the sole active Android content source.
- V13 remains a separate draft under work. No merge, runtime switch, or replacement of V12 until the user explicitly says V13 is ready.

## One operational-day setting for the whole app
Expose exactly these three choices in Settings:
1. Midnight: 00:00 (12:00 AM) to the next midnight.
2. Fajr to the next Fajr.
3. Maghrib to the next Maghrib.

Persist one app-wide setting and make every daily counter/summary resolve its date/window through it. Migrate the existing Daily Plan-only preference into the shared setting without losing the saved choice. Fajr/Maghrib modes use the configured prayer timezone and prayer times; if unavailable, show a clear actionable error and do not silently switch modes.

## Counter layers
1. **Placement counter:** independent for each occurrence of a dhikr inside each group/subgroup. A reset here affects only that placement's active count.
2. **Daily total:** aggregate of accepted increments across all placements during the selected operational day. Decrements/undo correct the same day's aggregate; rollover selects a new bucket and never deletes old buckets.
3. **Canonical dhikr lifetime total:** sum of accepted activity for the canonical dhikr across all of its group placements. Existing saved lifetime values are preserved and migration may only raise a baseline, never lower it.
4. **App-wide lifetime total:** one number for all adhkar, incremented once per accepted tap regardless of group, subgroup, screen, or plan surface. A genuine decrement/undo reverses one accepted increment. Resets that only reset a presentation/session counter do not reduce this lifetime aggregate.

## Safety and consistency rules
- A tap must be applied exactly once across the event ledger and all relevant aggregates; event IDs provide replay protection.
- Daily aggregation keys use the app-wide operational date, not device midnight unless that mode is selected.
- Starting a new operational day affects only the daily bucket. It does not clear placement progress, canonical lifetime totals, or the app-wide lifetime total.
- Hiding completed items, dismissing them, or restoring visibility never changes any count.
- Group/placement reset is not a daily or lifetime reset. Any future explicit reset of daily/lifetime history must be separately named, scoped, confirmed, and non-default.
- Existing user progress and legacy preferences must be migrated non-destructively. Do not infer missing history or fabricate old daily totals from current counters.

## Implementation sequence and acceptance gates
1. Add a single shared operational-day preference repository and migration from the existing Daily Plan preference; expose the three choices in Settings.
2. Route Daily Plan and every ordinary adhkar counter/daily summary through the same operational-date resolver.
3. Add a durable, replay-safe event/aggregate ledger for daily totals and the app-wide lifetime total; preserve the existing per-placement and per-canonical lifetime stores.
4. Add visible UI for daily and app-wide totals without conflating them with a placement counter.
5. Add migration, rollover, duplicate-event, decrement/undo, reset-scope, hide/show, multi-group placement, and restart-persistence tests.
6. Update project state, changelog, roadmap, run exact-main CI, then build a review APK only after all gates pass. Do not run an emulator unless separately requested.

## Current implementation observed on main
- `OperationalDaySettingsRepository` is the app-wide source of truth. It exposes Midnight, Fajr-to-Fajr, and Maghrib-to-Maghrib; migrates the former Daily Plan preference only when the shared value is absent; verifies the new value before retiring the legacy key; and preserves a corrupt legacy value rather than silently replacing it.
- `DailyPlanOperationalDate.kt` resolves Fajr/Maghrib using the saved prayer dashboard configuration and its timezone. If prayer settings are missing or invalid, daily attribution is unresolved; lifetime aggregates remain available without inventing a date.
- Settings UI exposes the single shared selector. Daily Plan operational dates, weekly activity grouping, dashboard daily totals, in-app counters, and Glance widget counters use the shared mode/resolver.
- `OperationalDayCounterAggregateRepository` stores event IDs, daily buckets, canonical lifetime totals, and the app-wide lifetime total in one SQLite transaction. A replayed event ID is ignored; a new operational day does not delete older buckets; same-day undo adjusts the daily net; unresolved-date events still update lifetime totals.
- In-app reader, Daily Plan session, focus mode, and Glance widget increment/decrement paths pass one event ID to the placement/session update and aggregate ledger. Activity-history persistence is secondary to the aggregate transaction.
- Existing canonical lifetime totals are migrated once as a non-lowering baseline. Current placement counts may raise canonical baselines; historical daily totals are not fabricated from current counts.
- Existing tests cover shared-setting migration/precedence/corrupt-value preservation, Fajr/Maghrib/midnight boundaries, replay protection, same-day undo, rollover, unresolved prayer boundaries, and legacy-total migration. Exact-main CI remains the release gate; no APK or emulator is authorized by this work.

## Legacy-setting retirement — mandatory
- The new shared app-wide operational-day setting is the only source of truth after migration. Do not leave the old Daily Plan setting or any other legacy day-boundary preference independently editable or active.
- On first launch after upgrade, read the legacy Daily Plan choice once, map it to the equivalent new shared choice, persist and verify the new value, then mark migration complete. If the new shared value already exists, it wins; never overwrite it with a stale legacy value.
- After verified migration, remove legacy controls and stop reading legacy keys during normal operation. Keep only a one-time migration reader (and, if needed for rollback diagnostics, a non-user-facing migration marker); do not keep two live settings synchronized.
- Remove/deprecate duplicate settings UI, duplicate preference stores, and old code paths. All screens and counters must read the same shared repository/resolver.
- Do not delete unrelated user preferences or counter history. Retire only superseded operational-day settings after successful migration and read-back verification.
- Add tests proving: legacy selection migrates correctly; an existing new selection is never overwritten; migration is idempotent; old settings cannot change runtime behavior; and every counter surface observes the same selected mode.