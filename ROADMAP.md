# Roadmap — 2026-12-28

## Milestone 1 — V13-only baseline
- [x] Make V13 the only bundled/runtime encyclopedia source.
- [x] Preserve all 439 canonical records and the complete source matrix, subgroup data, source evidence, count metadata, and editorial states.
- [x] Give V13 its own `encyclopedia-v13-###` record-ID namespace.
- [x] Remove obsolete cross-version lineage/merge metadata from the V13 JSON while preserving all records, evidence, counts, and memberships; advance dataset revision to 16.
- [x] Remove obsolete source, schema, validator, workflow, and test files.
- [x] Add one-time cleanup of old encyclopedia package snapshots without touching unrelated app data.
- [ ] Pass exact-main unit tests, Android-test compilation, Kotlin compilation, and lint after the cleanup changes.
- [ ] Confirm the reader displays all V13 groups, subgroups, and adhkar on the user's device after an explicitly requested APK.

## Milestone 2 — Dynamic V13 JSON updates
- [x] Reuse the existing in-app JSON file picker and matrix importer.
- [x] Stage imported V13 JSON as a DRAFT and retain the record-level review/diff/approval flow.
- [x] Keep a user-selected V13 revision active across app restarts instead of silently replacing it with the bundled seed.
- [x] Keep V11 available only as a draft input; it cannot become the active runtime encyclopedia.
- [ ] Add/complete regression tests for JSON import, activation, app-restart persistence, and rejection of unsupported source packages.
- [ ] Document the exact required metadata/revision rules for the next V13 JSON update in the existing management workflow.

## Milestone 3 — Daily Plan acceptance
- [x] Expand/collapse adhkar groups and show their members.
- [x] Add inline achieved/target counters with increment/decrement actions.
- [x] Verify saved group membership and roll back a partial group/rule save.
- [ ] Pass exact-main verification after the current changes.
- [ ] Device-check counter targets, decrement boundaries, persistence after reopening, and shared adhkar in multiple groups.

## Milestone 4 — Quran Reader viewport
- [x] Keep the last complete native page visible while loading the next page.
- [x] Add an explicit persisted Pages/Text choice; Pages remains the default.
- [x] Add guarded native magnification for expanded/focus stages.
- [ ] Measure actual page-area utilization across phone/tablet portrait/landscape.
- [ ] Verify pan, page turns, word taps, long-press selection, tajweed/highlights, ornaments, and page transitions at each stage.

## Closed-work rules
- Work only from the latest `main` state; do not reopen completed work without new evidence.
- Do not add new product paths or content unless requested.
- Verification-only commits use the `[verify]` prefix.
- No APK build and no emulator run without explicit user request.
