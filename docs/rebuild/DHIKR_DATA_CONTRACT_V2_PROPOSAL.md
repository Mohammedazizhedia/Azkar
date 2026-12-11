# Dhikr Data Contract v2 — Reconstruction Proposal

**Status:** proposal for review by evidence; not implemented  
**Task:** REBUILD-001  
**Baseline:** main `189c471dcf6932bc8c57a896dddc6657093b8651` and PR #122 candidate `482ccab0eae376978a325f9b3904907f127f6571`  
**Source ledger:** `docs/rebuild/FILE_LEDGER.md`

## 1. Goals and invariants

This proposal separates canonical religious content, placement identity, taxonomy groups, user-owned collections, editorial review, source provenance and personal counter state.

The following must remain true:

1. A canonical Dhikr record has one stable canonical ID and may appear in multiple placements.
2. A placement has its own stable ID. All progress and placement-owned preferences remain attached to that ID.
3. Move changes the placement's location/order but never its ID.
4. Copy creates a new placement ID and does not share mutable placement state.
5. The approved copy-count rule snapshots the source placement's current effective count as an independent count override on the new placement.
6. Empty groups/subgroups are valid durable definitions, not inferred only from current memberships.
7. Source reliability claims are not hadith grades and are not human editorial review.
8. Source repetition wording, parsed source count, editorial review, and the user's personal target are separate facts.
9. Existing v1 packages and user data remain recoverable until v2 migration is verified.
10. Unknown source data is preserved or reported; it is never silently discarded, normalized or upgraded to a trusted status.

## 2. Current v1 model

The current package schema v1 stores:
- canonical `DhikrContent` records;
- `DhikrPlacement` records with placement ID, canonical Dhikr ID, collection, position, repetition definition, section/subgroup IDs and titles;
- `groupOrder: List<String>`, which stores order keys only, not durable group definitions.

The current `CustomDhikrGroup` is a separate user-owned collection model and requires a non-empty Dhikr ID list. It cannot represent an empty group or an explicit parent/child hierarchy.

The current placement ID is also used as `Dhikr.id` in the display projection. Counter progress, favorites, notes, personal edits, count overrides, ordering and visibility history are keyed by that placement identity. Changing it can orphan all those records.

## 3. Proposed domain boundaries

### 3.1 Canonical content

Canonical content remains independent of placement:
- canonical ID;
- Arabic title/body/virtue;
- explicit reference/narrator/hadith grade;
- original source provenance;
- editorial review record;
- source repetition wording and parsed source count metadata.

A canonical text edit should be versioned once and reflected by all placements unless the user has explicitly created a separate personal placement-level presentation override.

### 3.2 Placement

A placement owns:
- stable placement ID;
- canonical Dhikr ID;
- collection/category;
- position/order;
- taxonomy group/subgroup membership;
- placement repetition override reference;
- timing/occasion metadata.

It does **not** own a duplicate copy of canonical religious text.

### 3.3 Taxonomy group definitions

Add a durable definition independent of placements:

- `id`: stable nonblank ID;
- `kind`: SECTION or SUBGROUP;
- `parentId`: null for section; required section ID for subgroup;
- `titleAr`: nonblank user/source title;
- `order`: nonnegative stable order within parent;
- `origin`: SOURCE_PACKAGE or USER_DEFINED;
- optional timestamps and source locator.

Validation:
- IDs unique;
- subgroup parent exists and is a SECTION;
- no cycles;
- sibling order deterministic;
- empty groups allowed;
- deleting a group must require an explicit policy for its placements (move to parent, ungroup, or cancel), never silently delete Dhikr or progress.

Keep these taxonomy definitions distinct from user-created collections.

### 3.4 User-owned collections and subgroups

Use a separate local model for user-owned collections:
- stable group ID;
- optional parent group ID;
- title, color, description;
- order;
- created/updated timestamps;
- explicit membership records keyed by placement ID.

Memberships should not be stored only as canonical Dhikr IDs, because one canonical record may have multiple placements. Empty user groups remain persisted even when they have zero memberships.

The current custom-group schema needs a migration plan before it is replaced. Do not guess how to map a canonical Dhikr membership when multiple placements exist; preserve the legacy membership and surface ambiguous cases for resolution.

## 4. Provenance and editorial review

### 4.1 Separate fields

Proposed source metadata:
- source kind/file/batch;
- source locator or original item ID;
- original source label exactly as supplied (for example «موثوق»);
- optional source-reliability claim as raw text;
- source submission timestamp.

Proposed editorial review metadata:
- editorial status: USER_SUBMITTED_UNVERIFIED / UNDER_REVIEW / VERIFIED / IJTIHAD / REJECTED;
- review event ID;
- reviewed timestamp;
- reviewer identity or accountable review source;
- review notes and explicit evidence/reference.

A source claim such as «موثوق» is stored as a claim from the source, not as `EditorialStatus.VERIFIED`, and not as a hadith grade. Only an explicit editorial review event can establish VERIFIED.

### 4.2 Repetition is a separate authority track

Do not make source reliability or hadith verification the implicit switch for the user's counter target.

Keep separate:
- exact original repetition wording;
- parsed source count when unambiguous;
- source count review state;
- selectable alternatives;
- user personal target/override;
- effective count used by the counter.

A source label must never silently activate an unreviewed count as an authoritative religious ruling. At the same time, migration must not erase the source's explicit count or unexpectedly reset an existing user's target.

### 4.3 V11 migration caution

The V11 audit ledger identifies 291 raw records, 288 retained records, and explicitly says the dataset is DRAFT / NOT RELIGIOUSLY VERIFIED. It also says source reliability labels are not hadith grading.

For new V11 imports:
- preserve the original reliability claim;
- default editorial status to USER_SUBMITTED_UNVERIFIED or UNDER_REVIEW;
- do not map «موثوق»/«verified» source text directly to VERIFIED;
- retain explicit repetition text and parsed counts as source data;
- keep editorial approval and count-use policy separate.

For existing installed/approved v1 packages, do not blindly demote every VERIFIED record or change effective targets. First identify whether independent review evidence exists. If no review evidence exists, mark the record as legacy status requiring audit in a migration report, preserve the previous package snapshot, and require an explicit migration policy before changing user-visible status/count behavior.

## 5. Move and Copy command contract

Do not infer user intent from a final membership set when the operation is ambiguous. The UI/domain layer must express an explicit command.

### Move

Input:
- source placement ID;
- destination collection/section/subgroup;
- destination order.

Rules:
- keep the same placement ID;
- keep canonical Dhikr ID;
- update only destination/order fields;
- preserve counter progress, favorite state, notes, personal edits, count override, ordering history and visibility history;
- save the new package revision with a single validated operation.

### Copy

Input:
- source placement ID;
- generated destination placement ID;
- destination collection/section/subgroup;
- destination order.

Rules:
- create a new placement ID;
- retain the canonical Dhikr ID;
- snapshot the source placement's current effective count as an independent placement override;
- do not share mutable state with the source placement;
- default favorite=false, note empty and personal placement text overrides empty unless a separately approved clone option is selected;
- subsequent edits/count changes to source and copy remain independent.

### Ambiguous matrix transition

If the matrix cannot uniquely determine whether a removed membership plus added membership means Move or Copy, require an explicit user intent choice. Never silently create a new ID while describing the operation as Move.

## 6. Persistence and crash recovery

Current package revisions use AtomicFile; placement count overrides live in a separate SharedPreferences store. A Copy currently writes the count override before committing the package and attempts cleanup on caught failure. Process death between those writes is not covered by an atomic transaction.

Preferred direction:
- keep Move as a package-only identity-preserving mutation;
- implement Copy with a durable operation journal or a single transactional persistence boundary;
- journal states: PREPARED -> OVERRIDE_WRITTEN -> PACKAGE_COMMITTED -> COMPLETE;
- on recovery, complete a valid pending operation or remove only an orphan override whose destination placement is absent from all active/staged/approved/rollback packages;
- never prune overrides based only on the current screen's visible list;
- keep rollback snapshots and idempotent recovery.

Do not introduce a large persistence framework unless the project-wide storage audit proves it is needed. Compare a small operation journal against a Room transaction before selecting the implementation.

## 7. Schema v2 migration

A future v2 package may add:
- `groups`: first-class taxonomy definitions;
- explicit source-reliability claim metadata;
- editorial review events/evidence;
- separate source repetition review metadata.

Migration requirements:
1. Decode v1 without modifying the source file.
2. Derive group definitions from existing placements, retaining stable section/subgroup IDs and exact titles.
3. Preserve v1 `groupOrder` as a legacy order input; do not discard unresolved keys that have no title.
4. Preserve every canonical ID, placement ID, repetition field, provenance locator, batch revision and content string byte-for-byte where possible.
5. Preserve approved and staged package snapshots.
6. Keep user progress/favorites/notes/personalization/count overrides untouched.
7. Write v2 to a new revision only after validation; retain the v1 snapshot for rollback.
8. Be idempotent: running migration twice produces the same v2 package.
9. On any error, keep v1 readable and report the reason; never overwrite with an empty package.

No schema version bump should be made until the v1 fixture inventory and migration tests are complete.

## 8. Required tests before implementation is accepted

### Domain
- Move preserves placement ID and all destination metadata.
- Copy gets a new ID and independent mutable state.
- Copy count snapshot equals source effective count.
- Empty section/subgroup and empty user group round-trip.
- Parent constraints, cycles, duplicate IDs and ordering are validated.
- Source reliability claim cannot produce editorial VERIFIED.
- Exact repetition source text is preserved; ambiguous count is not guessed.

### Repository / migration
- v1 -> v2 migration preserves every record and placement ID.
- Migration idempotence and rollback.
- Staged, approved, superseded and corrupt package behavior.
- Move after reload retains progress/favorites/notes/personal edits/count overrides/visibility history.
- Copy after reload has an independent count override.
- Crash simulation at each Copy journal phase recovers without data loss or orphan state.
- Concurrent operations do not overwrite each other's changes.

### UI
- Explicit Move and Copy semantics are visible and understandable.
- Drag-and-drop reorder preserves identity.
- Ambiguous transitions request intent.
- Empty groups remain visible after process death/restart.
- RTL/LTR and accessibility semantics work.
- No operation changes unrelated counter progress or active Daily Plan selections.

## 9. Implementation order after approval of this contract

1. Add domain tests for Move/Copy and group-tree validation.
2. Add v1 fixtures and migration tests.
3. Add the group-definition model and codec v2 in isolation.
4. Add repository persistence and recovery journal.
5. Wire explicit Move/Copy commands into the matrix UI.
6. Correct source provenance/editorial status import mapping.
7. Add full round-trip Android tests.
8. Run exact-head CI; only then consider integrating this unit.

**No application code is changed by this proposal.** It is a design contract to reconcile before the first schema or repository mutation.


## Implementation reference — 2026-12-11

The first additive model is in Draft PR [#123](https://github.com/Mohammedazizhedia/Azkar/pull/123): `androidApp/src/main/java/ai/bfb/azkar/domain/content/ContentGroupDefinition.kt`. It is a domain-only model and does not yet implement v2 serialization or durable repository storage. Its CI is pending.


## 12. Candidate v1 extension compatibility note

The current main v1 schema is strict and excludes root `groupOrder` and placement `occasionTriggers`. PR #122 adds both as optional fields to its schema/codec/validator while keeping `schemaVersion=1`. Since both validators use strict additional-property rejection, a package written by the candidate can be rejected by current main. Do not adopt that expansion under v1 unchanged.

The v2 migration must preserve:
- all `groupOrder` keys and their order, including keys that cannot yet be mapped to a titled group definition;
- each placement's `occasionTriggers` exactly, including event keys/month/day/ranges/weekday triggers;
- all existing v1 fields and package revisions.

Before implementation, decide whether to support the known candidate-v1 extension as a transitional legacy variant (if it may have been exported/installed) or explicitly document that it was never released and only support strict main-v1. In either case, v2 must have a new explicit schema version and fixtures for every supported input shape.
