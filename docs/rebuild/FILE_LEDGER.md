# Azkar — File-by-File Reconstruction Ledger

This ledger is append-only during the reconstruction. Never overwrite a completed task record; add a superseding record with the reason and exact source SHA.

## Status vocabulary

- `planned`: both source-review passes complete; implementation not started.
- `in_progress`: implementation started against the approved source baseline.
- `code_complete`: code and local tests prepared; exact-head CI not yet verified.
- `ci_verified`: exact-head CI passed; runtime/device acceptance may remain.
- `device_verified`: relevant target-device checks completed and evidenced.
- `accepted`: all task-specific gates passed and source register updated.
- `blocked`: conflict, regression, missing evidence or unresolved product decision.

## Task record template

Copy this section for each file or tightly coupled file set.

### [TASK-ID] — [Feature / responsibility]

- Status:
- Date:
- Target file(s):
- Responsibility and public contract:
- Pass A — current `main` SHA and source path:
- Pass A — callers, state owners, persistence and tests:
- Pass B — archive / branch / PR source SHAs:
- Per-file comparison and behavior deltas:
- Decision: adopt / retain / superseded / unresolved:
- Dependencies and allowed touch-set:
- User-data and migration impact:
- Performance, memory and battery impact:
- Tests and regression cases:
- Exact-head CI run / result:
- Manual or device acceptance:
- Risks / blockers:
- Follow-up documentation updated:
- Supersedes / superseded by:

---

## Initial queue

### REBUILD-001 — Dhikr identity, placements, counters and group hierarchy

- Status: blocked pending completion of Pass B and resolution of the identified data-integrity gaps; no application code has been changed.
- Risk class: critical — user progress and custom organization can be lost if identity or persistence changes incorrectly.
- Pass A — integrated main:
  - Baseline: `main` SHA `189c471dcf6932bc8c57a896dddc6657093b8651`.
  - `domain/groups/CustomDhikrGroup.kt` blob `6157b3f5f72c714a775d2b22898604e094e198ea`: custom groups require at least one Dhikr ID; there is no parent/subgroup relationship in this model.
  - `data/groups/SharedPreferencesCustomDhikrGroupRepository.kt` blob `d0eead2158fbd06053c78e41d1cc44eac20767a6`: persists group name, Dhikr IDs, timestamps, description and color in one JSON preference; no independently persisted empty group definitions or parent hierarchy.
  - `data/user/SharedPreferencesDhikrPersonalizationRepository.kt` blob `e7ebf7717c2b2c3f579124ee18e6bc1fbcc3466d`: personal edits/order are keyed by Dhikr/category; comparator calls `items.indexOf` and can degrade toward O(n²).
- Pass A — latest source integration candidate:
  - PR #122 head `482ccab0eae376978a325f9b3904907f127f6571`; full changed-file list reviewed (64 files).
  - `domain/content/DhikrPlacementOperations.kt` blob `ed62486a98279ca22865c2cdc5818c29f91da0d8`: domain `move` preserves placement ID; domain `copy` creates a caller-supplied new ID. Tests cover those helper semantics, but not the full repository/UI transaction.
  - `data/user/SharedPreferencesDhikrPersonalizationRepository.kt` blob `5c4bcea57736982129052d7eedc246de56463061`: fixes the O(n²) ordering comparator using stable indexed sorting (O(n log n)) and persists `timingNoteAr`; this is a candidate improvement to retain after CI and regression review.
  - `domain/content/ContentModels.kt` blob `758d5ce13a3f42b8b34f56d77cba92596c617836`: `ContentPackage.groupOrder` stores ordered keys, but there is no independent durable group-definition collection with parent metadata.
  - Candidate `MainActivity.kt` blob `d37b3210ea436fa5878f37707f8031005b98fc2d` contains drag-and-drop for adhkar and group headers in the encyclopedia membership matrix. It creates new placement IDs when adding a membership and saves an effective-count snapshot. Its text says removing the source membership represents a move, but the save path rebuilds the destination placement with a new ID rather than invoking the identity-preserving domain `move` helper. This remains a P0 risk until counter/progress identity is proven at repository/UI level.
  - The matrix's `additionalMatrixGroups` and title overrides are Compose state; `groupOrder` persists keys, but empty group/subgroup definitions and their parent relationship are not independently persisted. A group without placements can disappear after reload.
- Pass B — retained feature branch:
  - `feature/dhikr-encyclopedia-management-2026-12-10` head `cd119efd9bc224a2a2a3030e2e206ddc8897974a`; it is an ancestor of PR #122 (PR #122 is 73 commits ahead of it).
  - Its roadmap `docs/DHIKR_ENCYCLOPEDIA_MANAGEMENT_ROADMAP_2026-12-10.md` blob `1c7b3f7f8c2f65806a53eea4bf0139e0f90e83a5` contains explicit user decisions: move preserves the effective count; copy creates a separate placement and starts from the source placement's effective count; new placement from the combined library starts at the original count; edits to one placement do not affect another. Therefore the earlier concern that copy should automatically reset to a default count is **not** a valid blocker; follow this recorded user-approved snapshot rule.
  - The same roadmap records that multi-membership, local numbering, independent ordering, drag-and-drop group/subgroup ordering, and group/subgroup parent constraints were implemented in the candidate matrix, but persistence/round-trip and exact-head CI were still acceptance gates. Treat roadmap checkboxes as claims to verify against code and tests, not as proof by themselves.
  - Older branch `feature/adhkar-experience-redesign-2026-12-08-clean` is divergent from current main (14 commits ahead, 261 behind; merge base `01b0109b4408d4e0554d5d4dc1b91252fb7eb9f9`). It contains earlier visibility-history and ordering tests, but is not the current source for encyclopedia management.
- Confirmed decisions:
  - Copy count snapshot: use the source placement's current effective count as an independent override on the new placement, per the 2026-12-10 roadmap.
  - Move must preserve the placement ID and all attached progress/overrides.
  - Canonical Dhikr record and placement identity remain separate; multiple placements must not duplicate canonical text/source.
- Remaining P0 gaps:
  1. Wire the identity-preserving move operation through repository and UI; prove progress, effective count, notes/favorites or other placement-owned state survive.
  2. Persist group and subgroup definitions independently of placements, including stable ID, parent ID, title, order and empty groups.
  3. Separate source provenance from editorial verification; imported source status must not automatically grant human-reviewed `VERIFIED`.
  4. Add repository/UI round-trip tests for move, copy, reorder, empty group persistence, per-placement counts and rollback on failed writes.
  5. Finish Pass B across all relevant historical branches and archived snapshots before implementation.
- CI boundary: PR #122 exact-head run `48786019437` failed Kotlin compilation; its earlier passing runs do not validate the current head. PR #121's then-current head passed run `48800507434`, but that run predates the newly added blueprint/ledger commits; latest documentation-head run `48804333309` was pending at the last check.
- Required comparisons still to complete: PR #103–109 source/test ancestry; PR #97 persistence tests; every active branch touching placement identity, group hierarchy, order or count overrides; archive snapshots and the original V11/Excel import path.
- Do not proceed to implementation until the remaining double revision and acceptance contract are complete.
