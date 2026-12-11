# Azkar — Project Memory Index

**Updated:** 2026-12-11 15:15 UTC  
**Canonical main:** `189c471dcf6932bc8c57a896dddc6657093b8651`  
**Identity:** `ai.bfb.azkar` · `0.3.0-dev` · build `10`.

> This is a routing index, not a second project diary. Verify live GitHub state and exact CI head before taking action. Historical prompts and status snapshots under `docs/archive/` are references only.

## Non-negotiable rules

1. Preserve user data, V11 source identity, Quran provenance, offline-first behavior, RTL and tablet usability.
2. Do not silently reset corrupt stores, replace packages, or guess stable Dhikr identity migrations.
3. Keep Android Kotlin/Compose and native HarmonyOS ArkTS/ArkUI as separate deliverables.
4. Do not change package ID, signing identity, VERSION or BUILD_NUMBER without explicit approval.
5. No Release build or APK dispatch unless the user explicitly requests an evaluation build.
6. Never claim CI, APK, installation, device acceptance, publication or merge without exact evidence.
7. Religious source labels are not independent authentication; editorial/hadith review is a separate human gate.

## Canonical documents

- [Feature Source of Truth & Double-Revision Register](FEATURE_SOURCE_OF_TRUTH.md) — per-feature file ownership, current PR/source status, dependencies and mandatory pre-task review.

- Current facts: [`/PROJECT_STATE.md`](../PROJECT_STATE.md)
- Active roadmap: [`/ROADMAP.md`](../ROADMAP.md)
- Current handover: [`HANDOVER.md`](HANDOVER.md)
- Recovery audit: [`PROJECT_RECOVERY_AUDIT_2026-12-11.md`](PROJECT_RECOVERY_AUDIT_2026-12-11.md)
- Engineering decisions: [`DECISIONS.md`](DECISIONS.md)
- Requirements: [`MASTER_REQUIREMENTS.md`](MASTER_REQUIREMENTS.md)
- Test/acceptance plan: [`TEST_PLAN.md`](TEST_PLAN.md)
- Quran/Mushaf details: [`MUSHAF_ROADMAP.md`](MUSHAF_ROADMAP.md), [`quran/MUSHAF_INTEGRATION_STATUS.md`](quran/MUSHAF_INTEGRATION_STATUS.md)
- Content lifecycle: [`content/IMPORT_STANDARD.md`](content/IMPORT_STANDARD.md), [`content/CONTENT_LIFECYCLE.md`](content/CONTENT_LIFECYCLE.md)
- Archive index: [`archive/project-consolidation-2026-12-11/ARCHIVE_INDEX.md`](archive/project-consolidation-2026-12-11/ARCHIVE_INDEX.md)
- Branch review: [`archive/project-consolidation-2026-12-11/BRANCH_REVIEW_2026-12-11.md`](archive/project-consolidation-2026-12-11/BRANCH_REVIEW_2026-12-11.md)
- Previous GitHub roadmap body: [`archive/project-consolidation-2026-12-11/GITHUB_ISSUE_1_ROADMAP.md`](archive/project-consolidation-2026-12-11/GITHUB_ISSUE_1_ROADMAP.md)

## Verified integration checkpoints

- Bubble: #52, #77 and #87 merged; external overlay and in-app Chain of Bubbles source exists. Device acceptance remains open.
- Side curtain: #88 merged; device acceptance remains open.
- Daily Plan/Hijri: #73 and #89 merged; unified Dhikr session navigation #78 merged.
- Quran reader/catalog: #83 merged; signed catalog files are present on `quran-content`; in-app download/install/offline/device acceptance remains open.
- V11: canonical source blob `2d83b10d6f82bab92ed3ace96bf4e5f6e5d9a3ce`; technical baseline 288 records / 347 placements / 25 sections; editorial review remains open.
- Encyclopedia Manager / Hijri Occasions: partial screens are present only in PR #103–109; the manager currently offers search/filter and personal edits, not full placement management. Occasion-to-Daily-Plan automation is not implemented.

## Current open PR structure

- Consolidated source candidate: [Draft PR #122](https://github.com/Mohammedazizhedia/Azkar/pull/122), current head `482ccab0eae376978a325f9b3904907f127f6571`; exact-head CI #48786019437 failed Kotlin compilation; APK skipped; not merged.

- Project documentation recovery: [Draft PR #121](https://github.com/Mohammedazizhedia/Azkar/pull/121), latest head `6d19eea11e7ef7f05b1c4c5b9bf304017ae31c57`; no exact-head run found at 15:15 UTC; not merged.
- First reconstruction code: [Draft PR #123](https://github.com/Mohammedazizhedia/Azkar/pull/123), head `9513de92bca89857a8bca784d8a04820f4906e3d`; adds pure `ContentGroupDefinition.kt` and tests; exact-head run #48810070199 is in progress.
- Live inventory at 15:15 UTC: 107 branches / 96 PRs / 25 open PRs; the archive index retains the earlier 103-branch / 93-PR snapshot.

- MainActivity chain: #103–109 is represented in consolidated source candidate #122; not merged to main.
- Prayer chain: #99–112 is represented in #122; #100 was closed unmerged as a divergent alternative superseded by #99.
- Cleanup #92–94 is ported into #122; #95, #97 and #101 are represented in #122. Standalone PRs remain open only as provenance until #122 is accepted.
- Documentation PRs #91, #96, #102 and #113 are consolidated in #121; do not merge them independently.
- #98 overlaps with and is an ancestor of #103; its work is represented in #122, so do not merge separately.

See the recovery audit and active roadmap for exact SHAs, CI evidence and remaining gates.


## Recovery consolidation status — 2026-12-11 12:50 UTC

- PR #121 is the sole documentation/archive candidate; PR #122 is the sole source integration candidate. Both are Draft/open/unmerged.
- PR #122 current head is `482ccab0eae376978a325f9b3904907f127f6571`; its exact-head CI failed Kotlin compilation. The earlier successful head `bad5657...` and intermediate `4a09e39...` do not validate the current code. Review comments identify Move/Copy identity, empty-group persistence and imported editorial-status blockers.
- PR #121's pre-refresh head `edba40cdc1efaefcdaaf7951019aacab20ad6e9b` passed exact-head run #48785883630; subsequent documentation updates require a fresh exact-head run. It remains Draft/open/unmerged.
- #91/#96/#102/#113 docs are consolidated into #121. #92–#94 cleanup is ported into #122. Keep original PRs/branches until their replacement candidate is accepted.
- Current P0 blockers: source-file status must not grant internal VERIFIED; Move vs Copy must preserve placement identity/progress; empty custom group definitions need independent persistence. See #2, #8, #14 and #114.


## Reconstruction method — current checkpoint 2026-12-11 15:15 UTC

- Master blueprint: `docs/REBUILD_BLUEPRINT.md`.
- Per-file evidence: `docs/rebuild/FILE_LEDGER.md`.
- Data contracts: `docs/rebuild/DHIKR_DATA_CONTRACT_V2_PROPOSAL.md`, `docs/rebuild/DATA_SECURITY_SYNC_PROPOSAL.md`.
- First code increment is PR #123; no persistence/schema/UI wiring yet.
- P0 schema warning: PR #122 adds `groupOrder` and `occasionTriggers` under schemaVersion 1; current main's strict v1 validator rejects those fields. Do not merge unchanged.
