# Azkar Clean Rebuild — Task Tracker

Updated: 2026-12-11 (Egypt time)  
Branch: `rebuild/clean-application-2026-12-11`

| ID | Task | Status | Exit evidence |
|---|---|---|---|
| RB-000 | Establish isolated rebuild branch from immutable baseline | DONE | Branch exists at baseline commit |
| RB-001 | Publish roadmap, state, protocol, and migration ledger | DONE | Files committed on rebuild branch |
| RB-002 | Inventory all repository files on baseline | IN PROGRESS | Recursive tree captured: 463 entries / 343 files; semantic and pagination review pending |
| RB-003 | Inventory branches, PRs, CI runs, and workstreams | IN PROGRESS | 96 PRs observed; first 100 branches observed; pagination and classification pending |
| RB-004 | Map architecture, module dependencies, and entry points | IN PROGRESS | Initial module map and MainActivity responsibility-region map recorded; call-site/state graph pending |
| RB-005 | Double-review each migration candidate | TODO | Two reviews + disposition per file |
| RB-006 | Create/adjust clean architecture skeleton | BLOCKED BY RB-002..RB-005 | Approved architecture decision |
| RB-007 | Migrate approved feature batches with regression tests | BLOCKED BY RB-006 | Batch commits + passing checks |
| RB-008 | Feature parity, security, data migration, and UX verification | TODO | Exact-head test report |
| RB-009 | Physical acceptance on target tablet and Android phone | TODO | Recorded device checklist/results |
| RB-010 | Archive old materials and retire duplicates | LOCKED | Only after RB-008/RB-009 and explicit acceptance |

## Rules
- Update this tracker after every completed execution batch.
- A task is DONE only when its exit evidence exists.
- Do not mark CI/device/build checks passed based on source inspection alone.
- Do not delete or overwrite source branches during inventory.
