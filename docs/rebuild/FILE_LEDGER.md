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

- Status: planned only after a fresh double revision; no implementation has started under this ledger.
- Risk class: critical — user progress and custom organization can be lost if identity or persistence changes incorrectly.
- Required comparisons: current `main`; PR #122 current head and its full diff; PR #103–109 relevant domain changes; PR #97 persistence tests; all retained group/order/counter branches and archive snapshots.
- Required proof: Move preserves placement identity and progress; Copy creates an independent identity; empty groups/subgroups persist; order is stable; custom count policy is explicit; import provenance does not become editorial verification.
- Do not proceed until the source comparison and acceptance tests are recorded in this entry.
