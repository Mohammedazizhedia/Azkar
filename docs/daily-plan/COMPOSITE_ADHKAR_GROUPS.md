# Composite Adhkar Groups — Implementation State

## Approved behavior
- A user-created group may reference any existing user group, including another composite group.
- References are ordered and do not copy or mutate source groups or canonical Dhikr records.
- Recursive expansion emits canonical Dhikr IDs once, preserving first-seen order.
- Missing references and cycles across subgroup and composite links are rejected.
- Daily Plan links refer to canonical group IDs; schedule placement, time, recurrence and active range belong to the link, not to group content.
- Tapping a Daily Plan group row opens the current canonical group membership.

## Implemented on main
- Added ordered `includedGroupIds` to `UserDhikrGroup`.
- Upgraded the JSON codec to schema V3 and retained V2 decode compatibility.
- Added validated composite membership operations and recursive ID resolution.
- Routed shared group selection through hierarchical and composite references with canonical-ID de-duplication.
- Added a group-management picker to include existing groups without copying content.
- Daily Plan authoring supports selecting an existing group or creating a new named composite group from the plan; the new group stores ordered references to selected existing groups, then the plan saves a reference-only link.
- Existing plan-link edit preserves the group ID and recurrence while changing only link schedule fields.
- Daily Plan View presents explicit group links only; the three legacy mixed Adhkar presentations are hidden from the new view, while their rule/progress records remain stored unchanged.
- Added tests for recursive membership, ordering, duplicate removal, cycle rejection, V2 codec compatibility, link schedule edits and independent schedule links to one group.
- Added an Android instrumentation regression test asserting that adding a canonical group link leaves an existing legacy plan rule, its date-scoped progress ledger, and an unrelated frozen closure snapshot byte-for-byte unchanged.

## Verification gate
- Added an Android instrumentation regression test that asserts a newly added canonical group link leaves an existing legacy rule, date-scoped progress ledger and unrelated frozen closure snapshot byte-for-byte unchanged.
- Recursive membership, canonical-ID de-duplication, ordering, cycle rejection, V2 codec compatibility, link editing and independent schedules have focused domain/repository coverage.
- The last verification run reached Kotlin compilation, unit tests and Android test compilation, then failed at lint. The lint finding has been rewritten at source level; a fresh verification-only run on the latest `main` is required before marking the feature complete.
- No APK, emulator or device validation has been performed or requested.

## Safety constraints
- Never delete or rewrite source groups when creating a composite group.
- Never duplicate canonical Dhikr content or progress identity.
- Keep the existing V2 tree readable and preserve all legacy plan rules, date progress and frozen closure snapshots.
