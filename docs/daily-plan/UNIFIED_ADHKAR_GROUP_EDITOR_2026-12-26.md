# Unified adhkar group authoring — 2026-12-26

## Goal
Replace every user-facing group creation/editing path with one shared authoring experience. The Daily Plan group-first flow is the behavioral reference (using the active V12 content package): name first, then choose members with fully reversible selection, then save. Editing reopens the same editor with current values and membership preloaded.

## Scope
- Daily Plan adhkar groups.
- User-created root groups and subgroups in the Adhkar management center.
- Any other user-facing entry point that creates or edits a user-owned adhkar group.
- New personal dhikr creation from within the group member picker.

## Shared interaction contract
1. Start a new group with a clean editor session: no stale edit target, no inherited checked members, and no sticky search/schedule state.
2. Ask for the group name before member selection.
3. Show the same searchable V12/source-package picker everywhere; section/subgroup bulk selection and individual selection are all reversible.
4. Show current membership when editing; users can add, remove, and reorder members before saving.
5. Add-new-dhikr is available in the picker. It creates one personal-library record with a stable ID, then makes that record selectable immediately. It must not clone the record when the same dhikr is placed in more than one group.
6. Keep schedule/time/recurrence controls only in contexts that schedule groups (Daily Plan); do not create a second schedule engine in the global group manager.
7. Group rename, member changes, and metadata edits use the same editor and validation rules.
8. Deleting a group removes group organization only. It must not delete canonical encyclopedia content, personal dhikr records, counters, or historical closed-day snapshots.

## Data and safety rules
- Keep one canonical dhikr record; group membership stores references/IDs only.
- Preserve V12/V12 source-package taxonomy and membership. This task does not authorize reclassifying or rewriting canonical encyclopedia groups.
- Preserve stable dhikr IDs, personal-library records, source metadata, counts, counters, and existing group order.
- A new editor session always starts clean. An edit session loads only the selected group's current members.
- Keep Daily Plan persistence behind its V2 plan adapter unless a later migration is explicitly designed and verified; share authoring UI/validation, not unsafe cross-store writes.
- Legacy create/edit screens and duplicate entry points are removed only after all callers are migrated and regression tests cover their replacement.

## Closed implementation plan
- [ ] Inventory every group create/edit entry point and identify its persistence adapter.
- [ ] Extract the shared group name/member editor and selection state into one reusable component.
- [ ] Integrate the shared editor into the Daily Plan flow.
- [ ] Integrate the shared editor into the global user-group manager; combine separate rename/details and member-selection dialogs.
- [ ] Add the inline new-personal-dhikr action and make the saved record immediately selectable.
- [ ] Migrate any remaining user-facing group creation entry points to the shared component.
- [ ] Remove obsolete editor/dialog code and unused callbacks only after call-site audit.
- [ ] Add tests for clean create state, reversible selection, edit preload, member removal/reorder, duplicate prevention, add-new-dhikr, and preservation of counts/content.
- [ ] Run Kotlin compilation, unit tests, Android test compilation, and lint on exact main.
- [ ] Device acceptance after a later explicitly authorized APK build. No APK or emulator is part of this task unless requested.

## Current baseline
- Work starts from main at 532c0dcf0956b0bf5547f5530fb9f7b68db1a855.
- Daily Plan already has its plan-owned group-first authoring path.
- Global user groups already have a V2 tree/controller, but their UI splits group details and member editing into separate dialogs.
- Personal dhikr already has a separate library/editor; it must be made available from the shared member picker without duplicating records.
- The source taxonomy matrix editor is not treated as a user-created-group editor; canonical taxonomy changes remain approval-gated.
