# Daily Plan adhkar group replacement — 2026-12-26

## Architecture
The Daily Plan owns its adhkar groups as first-class V2 plan data. A group consists of a generated plan-group ID, a user-entered name, and V11 canonical dhikr members. Every member is saved as a V2 plan item with the group's ID/name and its source placement. The plan no longer creates or links a global user-owned group tree.

## Selection correctness
- Every new creation session clears stale editing state and increments a session key.
- The editor keys selected placements, group name, search, schedule, time, and recurrence state to that session.
- A new group starts with no selected placements.
- Section/subgroup/item checkboxes only reflect the current session selection and can be toggled off.
- The save list is built from all V11 placements, not only the current search results.
- Members are de-duplicated by canonical dhikr ID before persistence.

## Legacy removal
- Removed the mixed editor source file and the legacy group-link authoring API.
- Removed the old group-link renderer and repository access from the Daily Plan dashboard.
- On load, active V2 rules and date overrides drop adhkar group items that have the old group ID but no plan-owned group name. Unrelated ungrouped adhkar are retained.
- Closed-day snapshots remain immutable and are not rewritten.

## Verification
An Android instrumentation regression test covers plan-owned group-name round-trip and legacy group-link purge. Kotlin compilation, tests, Android test compilation and lint must pass before treating the work as verified. No APK build or emulator run is included.
