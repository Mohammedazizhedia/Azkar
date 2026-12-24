# Unified Adhkar Reordering — Architecture Decision

**Status:** Accepted implementation direction  
**Branch:** `main`  
**Baseline inspected:** `901ab0e443ef4b7685dc7d2c0b04f3b6b79193af`  
**Date:** 2026-12-24

## Decision

Do not restart the Adhkar feature from zero and do not retain the four independent drag implementations.

Use the existing persisted sibling-order operation in `UserDhikrGroupManagementPanel` (`controller.reorderSiblings(parentId, orderedIds)`) as the closest sound persistence model. Replace its UI gesture code and the other reorder paths with one shared reorder system. The management panel is the persistence reference, not the final implementation to copy unchanged.

## One reorder contract

Every reorderable item is described by:
- a stable item ID;
- an explicit sibling-scope ID (same parent/list only);
- its current ordered IDs;
- a measured row position in one shared coordinate space;
- a persistence adapter for that item's owner.

The shared lifecycle is: **start → track pointer → resolve sibling target → drop → validate scope → persist → refresh → reopen verification**.

The engine must:
- reject cross-scope drops unless a separate explicit move operation is invoked;
- support root groups, nested child groups, source collections/subgroups, canonical user groups, and adhkar placements;
- preserve non-moving items and stable ordering;
- resolve canonical dhikr identity without losing the displayed placement identity;
- support composite groups and recursively included groups;
- persist immediately on drop and surface failures instead of silently leaving local-only order;
- avoid mixing root/viewport/list coordinate systems;
- support scroll containers and edge auto-scroll through the same gesture implementation;
- keep accessibility alternatives (move up/down) wired to the same ordering contract.

## Existing paths to converge

1. Reader Adhkar item reorder and `persistCurrentDhikrOrder` / `sameCurrentUserGroup` in `MainActivity.kt`.
2. Landing collection, subgroup, and user-group reorder in `AdhkarLandingScreen.kt`.
3. User-group sibling reorder in `UserDhikrGroupManagementPanel.kt`.
4. Group-member selection ordering in the group editor (currently local until Save).
5. Drawer/category ordering in `MainActivity.kt` only where it represents the same Adhkar ordering contract; unrelated drawer layout behavior must not be changed.

## Known defects to close

- Reader ownership validation only includes a selected group and its direct children; composite/nested membership is not resolved recursively.
- Landing uses its own root-coordinate center map and gesture implementation.
- Group management uses another bounds map and gesture implementation.
- Reader and drawer each have separate drag/auto-scroll implementations.
- Group-editor member order is local until the enclosing form is saved.
- Existing tests validate order merging only; they do not validate gesture → target → persistence → reload.

## Migration and safety

- Keep all existing user group IDs, memberships, positions, canonical dhikr IDs, counters, progress ledgers, plan links, and legacy serialized data.
- Do not delete old implementations in the first migration step. Move superseded code into a clearly named archive/deprecated package only after all call sites have migrated and tests pass.
- No new branch: work on `main`.
- No APK build and no emulator unless explicitly requested.
- Do not touch Quran/Mushaf code.

## Closed implementation roadmap

1. **Inventory + contract:** map each path's gesture, target resolution, validation, persistence and reload; freeze the shared API.
2. **Shared core:** implement pure sibling-order policy and canonical/composite ownership resolver with unit tests.
3. **Shared Compose gesture:** one drag handle/controller with one coordinate model, edge auto-scroll, cancellation and target feedback.
4. **Adapters:** migrate group tree, landing collections/subgroups, reader placements, group editor, and eligible drawer ordering to the shared contract.
5. **Persistence closure:** remove local-only reorder states; persist on drop/save as appropriate; verify reopen order and failure handling.
6. **Retire duplicates:** archive legacy implementations; remove active call sites only after parity tests.
7. **Verification:** unit tests for all scopes and composite membership; compile, Android test compilation and lint in CI. Physical-device gesture acceptance remains a separate user APK test.

## Acceptance gate

No reorder implementation is considered complete until every supported surface passes: same-scope reorder, first/last item, nested parent scope, composite group membership, scroll/edge auto-scroll, cancel, persistence failure, app/screen reopen, and preservation of counters/progress/plan links.
