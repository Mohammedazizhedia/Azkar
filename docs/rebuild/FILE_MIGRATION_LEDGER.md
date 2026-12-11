# File and Feature Migration Ledger

Updated: 2026-12-11 (Egypt time)  
Baseline: `main@189c471dcf6932bc8c57a896dddc6657093b8651`  
Target: `rebuild/clean-application-2026-12-11`

This ledger is the sole owner of file-level migration dispositions. Empty rows are intentional until evidence is collected.

| Candidate/path | Origin ref | Baseline comparison | Pass A technical review | Pass B integration review | Disposition | Evidence / notes |
|---|---|---|---|---|---|---|
| (inventory pending) | — | — | — | — | DEFER | No file has been approved for migration yet. |

## Disposition definitions
- **ACCEPT** — correct, current, compatible, tested sufficiently for the planned batch.
- **REWORK** — behavior is valuable but implementation must be reconstructed/refactored.
- **REJECT** — obsolete, duplicate, unsafe, broken, or superseded with evidence.
- **DEFER** — insufficient evidence, unresolved dependency, or external acceptance pending.

## Review record requirements
Every entry must include:
- Exact source and baseline commit references.
- Relevant diff or content evidence.
- Call sites, dependencies, schema/data implications.
- Test/CI evidence and known gaps.
- Reviewer A conclusion and Reviewer B conclusion.
- Final disposition and migration commit, if accepted.

No silent bulk transfers. No destructive cleanup during this ledger's active review.

## Initial review queue (2026-12-11)

| Candidate | Source | Pass A | Pass B | Disposition |
|---|---|---|---|---|
| `SharedPreferencesDhikrPersonalizationRepository.kt` | PR #122 | Timing-note persistence and stable O(n log n) sorting observed | Preference compatibility, tests, ordering edge cases pending | DEFER |
| `ContentModels.kt` | PR #122 | Adds group order and occasion triggers; schema version remains 1 | Codec/schema/merge/import/export compatibility pending | DEFER |
| `ContentPackageJsonValidator.kt` | PR #122 | Optional groupOrder and occasionTriggers accepted | Strict malformed input and codec symmetry pending | DEFER |
| `AdhkarXlsxImporter.kt` | PR #122 | Large deletion-heavy diff identified | Full semantic and fixture comparison pending | DEFER |
| `AzkarEncyclopediaJsonImporter.kt` | PR #122 | V11/legacy source paths and occasion metadata observed | Full source fidelity and fixture coverage pending | DEFER |
| `MainActivity.kt` | PR #122 | Very large integration diff (1469 additions / 598 deletions) | Responsibility, routes, state, side effects and parity pending | DEFER |
| `PrayerDashboardScreen.kt` | PR #122 | Substantial behavior/layout diff | Prayer calculations and interaction parity pending | DEFER |
| `DhikrPlacementOperations.kt` | PR #122 | New domain/test files identified; source fetch pending | Full source/test review pending | DEFER |
| `ContentGroupDefinition.kt` + tests | PR #123 | Two-level taxonomy validator and empty groups supported in source | Serialization, persistence, importer/exporter and overlap review pending | DEFER |
| MainActivity dead-code deletion | PR #93 | 249-line deletion identified | Reachability proof and exact-head CI pending | DEFER |
| Unused-import cleanup | PR #94 | 16 import deletions across 10 files | Exact-head compile/CI pending | DEFER |

Detailed findings: [INITIAL_CANDIDATE_REVIEW_2026-12-11.md](INITIAL_CANDIDATE_REVIEW_2026-12-11.md).
