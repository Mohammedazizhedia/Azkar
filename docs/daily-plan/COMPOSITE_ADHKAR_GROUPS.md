# Composite Adhkar Groups — Implementation State

## Approved behavior
- A user-created group may reference any existing user group, including another composite group.
- References are ordered and do not copy or mutate source groups or canonical Dhikr records.
- Recursive expansion emits canonical Dhikr/placement IDs once, preserving first-seen order.
- Missing references and cycles across subgroup and composite links are rejected.
- Daily Plan selection can add the resolved contents of a saved group to the selected plan group.
- Opening a saved group from the Adhkar landing or a Daily Plan group link resolves the current canonical group membership.

## Implemented on main
- Added ordered `includedGroupIds` to `UserDhikrGroup`.
- Upgraded the JSON codec to schema V3 and retained V2 decode compatibility.
- Added validated composite membership operations and recursive ID resolver.
- Routed the shared group selection resolver through hierarchical and composite references.
- Added a group-management picker to include existing groups without copying content.
- Updated Daily Plan group selection preview and action to use resolved composite membership.
- Updated Daily Plan's group-open action to open the canonical group's resolved membership.
- Updated Adhkar landing group counts to reflect resolved membership.
- Added domain tests for order, de-duplication, shared references, missing references, and cycles.

## Remaining before feature completion
- Finish the Daily Plan migration from the three legacy Adhkar presentations to the single canonical group-link presentation.
- Persist schedule links as references to group IDs with independent date/time/recurrence metadata, rather than relying only on per-Dhikr plan items.
- Verify migration preserves existing counters, completion history, and recurring schedules.
- Run core-domain and Android unit/instrumentation tests; no build, emulator, or APK validation has been performed for this change set.

## Safety constraints
- Never delete or rewrite source groups when creating a composite group.
- Never duplicate canonical Dhikr content or progress identity.
- Keep the existing V2 tree readable and preserve all legacy data.

## Daily Plan group-link implementation — 2026-12-24

- Added a separate authoring mode that selects any saved group and persists a single Adhkar-axis link item containing only the group ID and progress context.
- Existing Daily Plan rule storage owns the link's date, time, placement, recurrence, and active-until metadata. Group content remains owned by the user-group tree.
- Added in-place group-link editing that retains the original recurrence and active range while allowing placement/time changes.
- Daily Plan now renders only these canonical group links in its Adhkar section; legacy per-Dhikr Adhkar plan items remain in storage but are no longer rendered as the old mixed group/card presentations.
- Opening a link resolves the current recursive group membership and leaves target counts to the existing default/ijtihadi target resolver.
- Composite membership resolution now supports canonical-ID de-duplication across multiple V11 placements.
- Added instrumentation coverage for group-link schedule persistence and edits. Tests have not been executed; no compile, APK, emulator, or device validation is claimed.
