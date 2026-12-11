# ADR-RB-002 — Canonical group taxonomy and user-owned collections

**Status:** APPROVED AS TARGET DESIGN; implementation deferred until schema and migration tests are specified.  
**Date:** 2026-12-11  
**Scope:** Clean rebuild domain/data contract. This decision does not modify the legacy application.

## Context and verified findings

The current baseline and candidate work contain three overlapping representations:

1. `DhikrPlacement` stores `sectionId/sectionTitleAr/subgroupId/subgroupTitleAr` on every placement. Group titles and identity are therefore repeated on each member, and an empty section/subgroup cannot be represented by placements alone.
2. PR #122 adds `ContentPackage.groupOrder: List<String>`, but the keys are opaque strings. The model checks only non-blank/unique values; it cannot verify that every key identifies an existing group, distinguish group kind, or resolve rename/reparent semantics. The V1 JSON schema does allow the optional field, and the candidate codec serializes it, but there is no canonical group-definition table.
3. PR #123 adds a two-level `ContentGroupDefinition` and validator. It supports empty groups and explicit ordering, but is not wired to package serialization, schema, persistence, repository, importer/exporter, or placement membership. Its `USER_DEFINED` origin is inconsistent with the model comment that it is package taxonomy only.
4. The existing `CustomDhikrGroup` is user-owned data in a separate SharedPreferences repository. It stores a non-empty list of Dhikr IDs, supports rename/reorder, but does not support empty groups or parent/subgroup hierarchy. It must not be silently conflated with source taxonomy.

## Decision

### A. Separate canonical source taxonomy from user-created collections

- **Source package taxonomy** belongs to the versioned content package. It represents source/editorial sections and subgroups, including empty groups, source order, titles, and provenance.
- **User collections** belong to user-owned storage, never to the canonical source package. They represent the user's own organization and must remain independent of source package approval/revision.
- User counters, current repetition targets, completion history, favorites, notes, hidden/trash state, personal ordering, and display preferences remain separate user data. A content update must not overwrite them.

### B. Canonical source taxonomy model

Target logical model:
- `ContentGroupDefinition(id, kind, titleAr, parentId, order, provenance)`
- `ContentGroupKind = SECTION | SUBGROUP`
- A SECTION has no parent; a SUBGROUP must reference exactly one SECTION.
- IDs are stable, unique, and independent of display titles.
- Titles are stored once in the definition, not repeated on every placement.
- Empty sections and subgroups are valid.
- Sibling order is unique within the same parent scope; deterministic ID tie-break is used only for legacy normalization, not to mask invalid duplicate explicit order.
- Source package definitions must not carry `USER_DEFINED` origin. Source provenance is explicit and immutable.

### C. Placement membership

- A placement references a stable `sectionId` and optional `subgroupId`; it does not own section/subgroup display titles.
- The domain validator verifies that referenced groups exist, subgroup parent equals the placement section, and collection/scope constraints are satisfied.
- The placement ID remains stable across move/reorder operations so user counter/progress identity is preserved.
- A copy operation creates a new placement ID and does not clone canonical Dhikr text.
- A placement may appear in more than one collection only through distinct placement IDs.

### D. User-owned group hierarchy

- User groups/subgroups have a separate domain model and repository from source taxonomy.
- They support empty groups, rename, drag/drop reorder, stable IDs, parent-child validation, and explicit delete/move-member policy.
- Deleting a user group must not delete canonical Dhikr or source placements. Membership removal is a user-organization operation only.
- Existing `CustomDhikrGroup` preferences require a lossless migration path; do not rewrite or clear their key before migration verification.
- The old non-empty constraint may be relaxed only in the new model; old stored groups must still decode.

### E. Versioned package compatibility

- Do not silently reinterpret or break schema V1.
- V1 decoder remains supported as a legacy reader.
- Introduce a new schema version only after the V2 contract and JSON Schema are finalized.
- V1-to-V2 migration derives group definitions from existing placement section/subgroup fields. It must:
  1. preserve every Dhikr ID, placement ID, collection, position, repetition/source wording, timing note, source item ID, and editorial/provenance field;
  2. deduplicate definitions by stable group ID;
  3. reject or quarantine conflicting titles/parent relationships for the same ID instead of silently choosing one;
  4. preserve empty-group data if present in an explicit group source; never invent empty groups from missing placements;
  5. translate any `groupOrder` keys only when a documented, deterministic key mapping exists; unknown keys are retained in migration diagnostics and not discarded silently.
- User-owned group and personalization migration is separate from the package V1-to-V2 migration.

## Required acceptance tests

1. V1 golden fixtures decode without loss and can be migrated deterministically.
2. V2 encode/decode round-trip preserves all group, placement, content, and provenance fields.
3. Unknown fields, duplicate IDs/orders, missing parents, wrong parent kinds, orphan placement references, and conflicting duplicate definitions are rejected with path-specific diagnostics.
4. Empty source and user groups survive persistence and app restart.
5. Rename changes one group title without rewriting every member or changing IDs/counters.
6. Reorder changes only order metadata; drag/drop subset operations preserve hidden/unselected siblings.
7. Move preserves placement ID and all user progress; copy creates a new placement ID and independent progress.
8. Content package refresh cannot overwrite user-owned groups, counters, favorites, notes, or custom order.
9. Existing `custom_dhikr_groups_v1` data migrates losslessly, including order, colors, descriptions, timestamps, and membership.
10. Import/export round-trips all fields and retains source provenance.

## Candidate dispositions implied by this decision

- PR #123 `ContentGroupDefinition.kt`: **REWORK** — retain its useful two-level validator concepts, but remove mixed ownership and wire it into a canonical V2 package taxonomy.
- PR #122 `groupOrder`: **REWORK** — do not accept opaque string ordering as the canonical taxonomy; map legacy keys during V1 migration only where unambiguous.
- PR #122 `DhikrPlacementOperations.kt`: **DEFER / REWORK** — preserve the stable-placement-ID approach, but validate destination group membership and integrate with the canonical group repository.
- Existing `CustomDhikrGroup`: **PRESERVE AS LEGACY INPUT** — migrate to the new user-group repository; do not copy its non-empty-only model as the final design.

## Non-goals

- This decision does not authorize source-code migration from PR #122/#123.
- It does not authorize deletion, reset, or replacement of legacy SharedPreferences.
- It does not alter Quran/prayer/business logic or user-facing UI in the legacy branch.
- It does not claim tests or builds have run.
