# Project consolidation archive index

**Snapshot date:** 2026-12-11  
**Pre-consolidation baseline:** `main` at `189c471dcf6932bc8c57a896dddc6657093b8651`.

This archive is a safety layer for the current project recovery. It preserves historical project-state documents and the complete pre-consolidation Git branch inventory. Nothing in this archive is deleted during development.

## Preserved exact snapshots

The following files were copied byte-for-byte from the pre-consolidation `main` tree:

- [Root PROJECT_STATE](snapshots/PROJECT_STATE.md) — original blob `3978a13e22bdcd8df0a13e1c725ffb1be138ddd2`.
- [Root ROADMAP](snapshots/ROOT_ROADMAP.md) — original blob `f68ba3344e81e41544f5497f3591449fa9852047`.
- [HANDOVER](snapshots/HANDOVER.md) — original blob `814ddf876239b7c17b14a0e3508f336850e75bcf`.
- [MEMORY_INDEX](snapshots/MEMORY_INDEX.md) — original blob `3fe2cfaf412e0456a971e51f2a9c81bc213f1fec`.
- [AGENT_TASKS](snapshots/AGENT_TASKS.md) — original blob `ec214c5b85eaca74c21441974e1886bf225ad867`.
- [Legacy PROJECT_STATUS](snapshots/PROJECT_STATUS.md) — original blob `f754dd9a3c4a75ffdd9d7b31625198615b7e9a9b`.
- [Legacy docs/ROADMAP](snapshots/DOCS_ROADMAP.md) — original blob `d31251db9ed62b544996393f66d0790dd53e19f5`.
- [Legacy WORKSTREAM_STATUS](snapshots/WORKSTREAM_STATUS_2026-12-09.md) — original blob `6e3fdac7abd1f27e9cf97488bec154d2ccbc5854`.
- [Legacy AGENT_EXECUTION_PLAN](snapshots/AGENT_EXECUTION_PLAN_2026-12-06.md) — original blob `6318a919b1c428e13e75c3572f35911122046668`.

The [branch retention index](BRANCH_RETENTION_INDEX.md) records all 103 existing branch names and exact head SHAs at the same baseline, plus their associated PR status. The safety backup branch is explicitly retained.

## Newer documents recovered from open workstreams

The consolidation branch also preserves the latest unique documents that existed only on open PR branches:

- `docs/ANDROID_ARCHITECTURE_REFACTOR.md` from PR #103.
- `docs/DHIKR_ENCYCLOPEDIA_MANAGEMENT_ROADMAP_2026-12-10.md` from PR #103.
- `docs/OPTIMIZATION_AUDIT_2026-12-10.md` from PR #96.
- `docs/PRAYER_CARD_CALENDAR_DESIGN_SPEC_2026-12-11.md` from PR #102.
- `docs/DAILY_PLAN_PR80_INTEGRATION_HANDOVER_2026-12-10.md` reconciled with the newer PR #91 copy, which correctly records PR #89 as merged.

These are retained as requirements/audit evidence; they do not by themselves authorize merging their associated code branches.

## Archive policy

1. Historical prompts, status snapshots, superseded plans, and old branch heads remain available until the complete application passes final review and acceptance.
2. Active requirements and current source specifications stay outside the archive.
3. Every archived item must have a reason, source SHA/path, and a link to its current replacement where applicable.
4. Do not delete archive content or branch refs until: all required code is on the canonical mainline; CI and data-integrity checks pass; update/install and target-device acceptance pass; no active issue or PR depends on the item; and the user explicitly approves final cleanup.
5. A historical document is not an implementation instruction. Always follow current source, current decisions, and the active roadmap.

## Current workspace

The consolidation is being prepared on `chore/project-consolidation-2026-12-11`, based on the unchanged mainline SHA above. It is not merged. No app code, package identity, version/build number, signing material, or APK artifact is changed by this documentation recovery batch.
