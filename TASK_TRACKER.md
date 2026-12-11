# Azkar Clean Rebuild — Task Tracker

Updated: 2026-12-11 (Egypt time)  
Branch: `rebuild/clean-application-2026-12-11`

| ID | Task | Status | Exit evidence |
|---|---|---|---|
| RB-000 | Establish isolated rebuild branch from immutable baseline | DONE | Branch exists at baseline commit |
| RB-001 | Publish roadmap, state, protocol, and migration ledger | DONE | Canonical governance files committed |
| RB-002 | Inventory all repository files on baseline | IN PROGRESS | Recursive tree complete: 463 entries / 343 files; semantic ownership/dependency classification pending |
| RB-003 | Inventory branches, PRs, CI runs, and workstreams | IN PROGRESS | 108 branches / 96 PRs listed; PR #122 failed run and PR #123 passed run recorded; full matrix pending |
| RB-004 | Map architecture, module dependencies, and entry points | IN PROGRESS | Initial module map and MainActivity responsibility regions recorded; call-site/state graph pending |
| RB-005 | Double-review each migration candidate | IN PROGRESS | Group taxonomy Pass B and importer slices reviewed; PR #122 CI failure blocks branch-level reuse; other candidates pending |
| RB-006 | Create/adjust clean architecture skeleton | BLOCKED | Wait for architecture and data-contract decisions |
| RB-007 | Migrate approved feature batches with regression tests | BLOCKED | No source migration before skeleton and tests are ready |
| RB-008 | Feature parity, security, data migration, and UX verification | TODO | Exact-head test report |
| RB-009 | Physical acceptance on target tablet and Android phone | TODO | Recorded device checklist/results |
| RB-010 | Archive old materials and retire duplicates | LOCKED | Only after RB-008/RB-009 and explicit acceptance |
| RB-011 | Finalize V2 content schema and golden migration fixtures | IN PROGRESS | Draft JSON Schema and synthetic fixture exist; semantic validation and real V1 golden fixtures pending |
| RB-012 | Map legacy V1 importers/exporters and user preference keys | IN PROGRESS | PR #122 JSON/XLSX importer diffs reviewed; full field/fixture matrix pending |

## Rules
- Update this tracker after every completed execution batch.
- A task is DONE only when its exit evidence exists.
- Do not mark CI/device/build checks passed based on source inspection alone.
- Do not delete or overwrite source branches during inventory.
