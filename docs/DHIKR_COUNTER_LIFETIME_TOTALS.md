# Dhikr counter and lifetime progress ledger

## Contract
- Active ordinary-reader progress remains stored under the legacy `progress_<placementId>` key.
- Lifetime repetitions are stored separately under `lifetime_total_<canonicalDhikrId>`.
- A dhikr shown in several collections or user groups shares one lifetime total because the key is its canonical content identity, not its placement ID.
- Daily Plan presentation counts remain date/context scoped. The same lifetime total is visible on the card without mixing or seeding the daily session counter.
- Increment and decrement events update lifetime totals once per event ID. Event IDs are persisted in a bounded replay-protection set.
- Resetting the active counter does not change the lifetime total. Decrement/undo corrects the lifetime total by one. Changing a target or hiding/dismissing a completed dhikr does not change either total.
- Existing non-zero placement counters seed a canonical total baseline by summing active legacy placement counts for that canonical dhikr; an already saved lifetime total is never lowered.

## Validation
- Instrumentation tests cover canonical aggregation, duplicate event protection, correction by decrement, and reset isolation.
- CI must pass unit tests, Android test compilation, lint, APK signing/identity validation, and APK upload before this work is closed.


## Implementation record — 2026-12-27
- Canonical lifetime totals are persisted separately from active placement counters.
- Ordinary reader and focus-mode increments/decrements update the canonical lifetime ledger; resetting the active counter leaves the lifetime total intact.
- Ordinary and Daily Plan reading cards display the shared canonical total.
- Instrumentation coverage was added for canonical identity, duplicate event IDs, decrement correction, and reset isolation.
- Release gate requested: [verify][build]. Emulator remains disabled.
