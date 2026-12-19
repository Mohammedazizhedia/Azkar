# Content Package V2 — Contract Design

**Status:** DESIGN DRAFT — requires review before implementation. A machine-readable draft schema and synthetic fixture now exist; they are not yet approved.  
**Owner:** Clean rebuild / content-domain  
**Related decision:** `ADR-RB-002-GROUP-TAXONOMY.md`

## 1. Goals

- Represent source sections and subgroups independently from Dhikr placements.
- Preserve empty groups and stable ordering.
- Store group titles once, with stable IDs separate from localized display text.
- Preserve content provenance and all source repetition wording.
- Keep user collections, counters, favorites, notes, completion, hidden/trash state, and personal order outside the source package.
- Read existing V1 packages without loss and migrate deterministically.

## 2. Proposed V2 package shape

Top-level:
- `schemaVersion: 2`
- `contentVersion`
- `batch`
- `dhikr[]` — canonical text records, unchanged in ownership.
- `groups[]` — canonical source taxonomy, including empty sections/subgroups.
- `placements[]` — display/use instances referencing canonical Dhikr and optional group ID.

### Group record
| Field | Type | Rule |
|---|---|---|
| id | string | Stable, unique identifier; not a display title |
| kind | SECTION / SUBGROUP | Explicit hierarchy node type |
| titleAr | string | Non-blank, bounded; stored once |
| order | integer | Non-negative; unique among siblings in same scope |
| parentId | string or null | Null for SECTION; required SECTION ID for SUBGROUP |
| sourceLocator | string or null | Optional source provenance locator |

V2 source groups do not carry a user-defined origin. Ownership is defined by the containing source package.

### Placement record
- Keep stable `id`, `dhikrId`, `collection`, `position`, and `repetition`.
- Add optional `groupId`, referencing either a SECTION (direct membership) or SUBGROUP.
- Remove duplicated `sectionTitleAr` and `subgroupTitleAr` from V2 placements.
- The parent SECTION for a subgroup placement is derived through the group definition.
- Keep `timingNoteAr`, structured `occasionTriggers`, and `sourceItemId` with the placement.
- A missing group ID means the placement is ungrouped; it does not imply a generated group.

## 3. Referential and ordering invariants

1. Every group ID is unique within the package.
2. A SECTION has no parent; a SUBGROUP has exactly one existing SECTION parent.
3. A placement's non-null `groupId` must reference an existing group.
4. Group IDs and placement IDs are stable across rename/reorder.
5. Group sibling order is unique within (kind, parentId); root sections share the null-parent scope.
6. Placement position is ordered within its collection and direct group scope. Any duplicate-position policy must be explicit; do not silently renumber source order during decode.
7. Empty groups are retained even when no placement references them.
8. Multiple placements may reference the same canonical Dhikr only with distinct placement IDs.
9. Moving a placement changes its group and scoped position but not placement ID, Dhikr ID, repetition/source fields, or user counter key.
10. Renaming a group changes only its title metadata; no member text or identity changes.

## 4. V1 compatibility and migration

### Decoder strategy
- Keep a strict V1 decoder and a strict V2 decoder.
- Dispatch by `schemaVersion`; do not allow V2 fields to leak into V1 validation or vice versa.
- V1 encode/decode remains available for legacy interchange until an explicit deprecation decision.

### Deterministic V1-to-V2 conversion
For every V1 package:
1. Copy batch and canonical Dhikr records without editing any text, references, editorial status, or provenance.
2. Scan placements in original order and collect distinct section/subgroup definitions by stable ID.
3. If the same ID appears with different titles or inconsistent parent relationships, fail migration with a diagnostic identifying every conflicting placement; never select a winner silently.
4. For a subgroup, require a resolvable parent section.
5. Where a legacy title exists but the legacy ID is absent, derive a deterministic migration-only ID from a documented normalized source key and retain the exact original title. Record the generated-ID mapping in migration diagnostics so a later source refresh can reconcile it.
6. Preserve every placement ID, Dhikr ID, collection, position, repetition, timing note, occasion trigger, and source item ID.
7. Translate legacy `groupOrder` keys only through explicit recognized key patterns that resolve to generated/known group IDs. Preserve unresolved keys in a migration report; do not attach them to arbitrary groups.
8. V1 cannot express empty group definitions. Do not invent empty groups during conversion.
9. Validate the complete V2 graph after conversion. Conversion must be deterministic: same V1 bytes and migration version produce equivalent V2 data and mappings.

### User-owned data migration is separate
- Migrate `custom_dhikr_groups_v1` independently from package migration.
- Preserve group IDs, names, members, order, timestamps, description, and color.
- New user-group model may support empty groups and subgroup parent IDs, but legacy records decode unchanged.
- Do not delete/rename the old preference key until a verified new-store readback and rollback path exist.
- Preserve existing personalization order keys and per-dhikr edit JSON. Any new scope keys require one-time migration markers and idempotent behavior.

## 5. JSON schema and codec requirements

Current draft artifacts:
- `docs/rebuild/drafts/CONTENT_SCHEMA_V2.draft.schema.json` — derived from the reviewed V1 candidate schema and adjusted for canonical group definitions plus placement `groupId`.
- `docs/rebuild/drafts/content-package-v2.synthetic-fixture.json` — synthetic-only example covering section, subgroup, empty section, and a stable placement ID. It contains no authenticated religious content.
- Both JSON documents were parsed on readback; this verifies JSON syntax only. No JSON Schema validator or Kotlin runtime validator has been executed.

- Publish a separate `CONTENT_SCHEMA_V2.schema.json`; do not mutate the meaning of V1.
- Set `additionalProperties: false` at every object boundary.
- Define exact enum tokens and nullable/optional semantics.
- Validate numeric bounds, identifier patterns, string bounds, unique IDs, sibling order, and all foreign-key references.
- Codec encode/decode must be symmetric for null, absent, empty, and populated arrays.
- Include schema-vs-runtime validator parity tests so every accepted JSON fixture is accepted by both validators and every rejected fixture is rejected by both.
- Golden fixtures cover real legacy packages and a representative V2 package with empty groups, nested subgroup definitions, repeated Dhikr placements, and full provenance.

## 6. User-group model (separate contract)

Suggested independent user model:
- `id`, `name`, `parentId?`, `order`, `createdAt`, `updatedAt`, optional `description`, optional appearance settings.
- Empty user groups are valid.
- Parent may be null (root) or another root-level group according to the approved hierarchy depth. If the product requirement is exactly section/subgroup, enforce two levels; do not allow arbitrary recursive trees accidentally.
- Membership is represented by stable Dhikr/placement IDs in a separate membership relation, not by duplicating canonical text.
- Rename/reorder/move/delete semantics are explicit; deleting a group never deletes a Dhikr or source package placement.

## 7. Required test matrix

| Area | Required cases |
|---|---|
| V1 decoder | Existing real fixtures, omitted optional fields, nullable metadata, strict unknown-field rejection |
| V1 migration | Section only, subgroup, ungrouped placement, title without ID, conflicting same ID, duplicate IDs, unknown groupOrder keys |
| V2 graph | Empty groups, valid subgroup, missing parent, parent is subgroup, orphan groupId, duplicate group ID/order |
| Round trip | Every field, empty arrays, null/absent fields, occasion triggers, repetition source text |
| Stability | Rename and reorder preserve IDs; move preserves placement identity; copy creates new identity |
| User storage | Empty groups, subgroup hierarchy, duplicate names, reorder subset, restart persistence, legacy v1 preferences |
| Data safety | Corrupt old preferences are preserved and surfaced; migration is idempotent; rollback remains possible |
| Integration | Package refresh cannot overwrite user groups or progress; all import/export formats preserve group definitions |

## 8. Implementation sequence after approval

1. Finalize V2 schema and fixtures.
2. Implement pure domain types and validators.
3. Implement V1 reader and deterministic migration function.
4. Implement V2 codec and schema parity tests.
5. Add repository/store support with atomic, non-destructive persistence.
6. Migrate user groups independently with idempotent readback.
7. Update import/export and package diff/merge.
8. Update placement operations and all call sites.
9. Only then integrate presentation and drag/drop UI.

No implementation or build is authorized by this design document alone.
