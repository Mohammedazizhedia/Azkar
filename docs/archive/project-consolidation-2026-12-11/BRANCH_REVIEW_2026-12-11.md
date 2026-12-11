# Branch review and retention decisions — 2026-12-11

**Repository:** `Mohammedazizhedia/Azkar`  
**Pre-consolidation baseline:** `main` at `189c471dcf6932bc8c57a896dddc6657093b8651`  
**Policy:** Archive/supersede for navigation only. No branch is deleted or rewritten.

## Live inventory reconciliation

The retained `BRANCH_RETENTION_INDEX.md` is an immutable pre-consolidation snapshot:

- 103 branches and 93 PRs at the snapshot point.
- 22 open PRs and 71 closed PRs (40 merged, 31 closed without merge).
- 11 branches without an associated PR: 8 unclassified work branches plus `main`, `quran-content`, and the MainActivity safety branch.

Four project/recovery branches were created after that snapshot (two consolidation candidates, the parked prayer redesign branch, and the first reconstruction code branch):

| Branch | Current reviewed head | PR | Status |
|---|---|---|---|
| `chore/project-consolidation-2026-12-11` | See live PR #121 head; docs refreshed after the pre-refresh head `edba40cdc1efaefcdaaf7951019aacab20ad6e9b` | #121 | Active documentation/archive candidate; pre-refresh CI passed, latest documentation refresh requires exact-head CI |
| `integration/source-consolidation-2026-12-11` | `482ccab0eae376978a325f9b3904907f127f6571` | #122 | Active source integration candidate; exact-head Kotlin compilation failed, P0 data blockers remain |
| `feature/prayer-dashboard-redesign-phase1-2026-12-11` | `189c471dcf6932bc8c57a896dddc6657093b8651` | — | Parked empty branch created from main; no UI/source changes. Do not start redesign until the double-revision audit is complete. |
| `rebuild/dhikr-group-domain-foundation-2026-12-11` | `9513de92bca89857a8bca784d8a04820f4906e3d` | #123 | First additive reconstruction code branch; pure taxonomy domain model + JVM tests, exact-head CI in progress. |

Therefore the live count at this review is 107 branches and 96 PRs, with 25 open PRs (71 closed: 40 merged, 31 closed without merge). The original inventory remains a historical snapshot; the four post-snapshot branches are recorded here rather than rewriting its baseline.

## Review of the eight formerly unclassified branches

| Branch | Evidence compared with current `main` | Decision |
|---|---|---|
| `docs/v11-adhkar-verification-ledger-2026-12-09` | Same ledger path exists on main. Branch blob `788a991d069e70893beb2f8816b42a94b45a3d2a` is 3,621 lines; main blob `da491c25287fc173b1d05bf0b02c46a7b54a15e6` is 3,674 lines and includes later Al-Mulk/source-projection corrections. | Superseded by main; retain branch as historical evidence. |
| `feature/adhkar-experience-redesign-2026-12-08-clean` | Branch MainActivity is 6,934 lines (blob `71e7fd181c270361a0a5ab6b3996be9844121c55`); main is 8,377 lines (blob `a84cf420663a6021208c8e4bf54cacc8c89e797a`). The visibility/undo scope logic from its final commits is present on main with Daily Plan session-specific state, later drawer behavior and drag/drop. Main also retains the visibility regression test. | Superseded by main; do not transplant the older MainActivity. |
| `feature/bubble-experience-main-integration-2026-12-09` | Its final commits are transfer/handover notes for PR #71. The implementation was superseded by merged PRs #52, #77 and #87; current bubble/service/chain files are present on main. | Superseded by merged bubble line; retain as historical handover only. |
| `feature/daily-plan-dhikr-session-2026-12-07` | Its final source commit replaces reorder arrows with labelled menus. Current main has true drag handles for category/subgroup/dhikr ordering and a newer acceptance checklist in `docs/TEST_PLAN.md`. | Superseded by main's drag-and-drop implementation; do not reintroduce menu-only ordering. |
| `feature/mushaf-reader-redesign-2026-12-07` | Its QuranReaderScreen blob `741cd339fe9598707ac3162bf177c7d82b606a80` is 925 lines and lacks the later Focus Mode/Study Lens flow. Main's QuranReaderScreen is 1,182 lines and includes Focus Mode, context-preserving Study Lens, adaptive tablet pane and TalkBack action. | Superseded by current main Quran reader. |
| `fix/curtain-cards-icons-reorder-2026-12-09` | Its final commit adds an older 13-line acceptance checklist to `docs/TEST_PLAN.md`. Main has the later 574-line plan with drag/drop cancellation, accessibility, edge auto-scroll and device checks. | Checklist superseded by main test plan; retain branch for history. |
| `work/complete-mushaf-download-center-2026-12-08` | Its final workflow commit enables a manual Release APK path (`build_release_apk=true`), which conflicts with the current approved Debug-only evaluation policy. Main has the later 1,182-line reader, 483-line Download Center and current verification workflow without PR APK generation. | Do not merge this branch or its workflow. Its implementation history is superseded by main/merged Quran work. |
| `work/mushaf-download-center-integrity` | Its final commit is a documentation checkpoint. Its reader (1,122 lines), Download Center (462 lines) and Mushaf roadmap (355 lines) are older than main (1,182 / 483 / 453 lines respectively). Main includes the Study Lens, published signed catalog and later package paths. | Superseded by main; retain as historical implementation record. |

## Retain permanently during recovery

- `main`: production source baseline.
- `quran-content`: published content branch, not an app-source branch. It contains `catalog.json`, detached signature/checksum and the Tanzil ZIP; do not merge this content branch into Android source.
- `safety/mainactivity-pre-decomposition-2026-12-11`: exact MainActivity safety snapshot; preserve unchanged.
- All branches backing open PRs until their work is integrated and verified or explicitly rejected.
- All merged and closed-unmerged branches until final app acceptance and explicit deletion approval.

## Non-destructive next actions

1. Keep PR #121 and #122 separate: documentation/archive versus source integration.
2. Keep current docs aligned with the live 107-branch / 96-PR / 25-open-PR inventory; distinguish the 22 pre-consolidation open PRs from the four post-snapshot branches.
3. Update stale roadmap pointers only after preserving their exact prior content.
4. Do not merge, delete, force-push or rename historical branches during recovery.
5. Do not claim Android instrumentation execution or physical-device acceptance from instrumentation source compilation.


## Reconciliation of the 24 open PRs — 2026-12-11

The following mapping prevents duplicate work while preserving each original branch/PR as evidence:

| PR group | Consolidation decision |
|---|---|
| #91, #96, #102, #113 | Their unique documentation artifacts are present in this recovery branch: Daily Plan integration handover, Optimization audit, Prayer/Calendar design specification, and the active workstream state. Root status files were rewritten into concise canonical records; old main snapshots are preserved in the archive. These PRs are superseded by #121 as a single documentation candidate; keep their branches until #121 is accepted. |
| #92, #93, #94 | Verified unused XLSX helpers, unreferenced legacy dashboard composables, and 16 unused imports were ported into #122 in commits `afda1dbc016f6e0305152ce3bb908a076dc9ad9a` and `4a09e39fc9b9877f696d8155be91d1b3b7c3b2c4`. Standalone PRs remain open as provenance until #122 passes and is accepted. |
| #95, #97, #98, #99, #101, #103–#112 | Their code/test work is represented in the consolidated source candidate #122. #98 is an ancestor/overlap of #103 and must not be merged independently. |
| #100 | Closed unmerged as a divergent alternative; PR #99 is the single prayer countdown refresh path. |
| #121 | This documentation/archive candidate. |
| #122 | This source integration candidate. It remains Draft/open and has data-integrity blockers documented in its review conversation and issues #2, #8, #14, #114. |

At the 14:08 UTC audit, PR #122's current head was `482ccab0eae376978a325f9b3904907f127f6571`; exact-head run #48786019437 failed Kotlin compilation at `MainActivity.kt:4557`, while the stable Debug keystore check passed and APK generation was skipped. PR #121's pre-refresh head `edba40cdc1efaefcdaaf7951019aacab20ad6e9b` passed run #48785883630, but the later source-register/status updates require a fresh exact-head run. The parked prayer branch remains identical to main and has no implementation. Always check the live PR/branch head before acting.

No PR was merged, no original branch was deleted, and no user data or release identity was changed.


## Live inventory refresh and first reconstruction PR — 2026-12-11 15:15 UTC

- Current `main` remains `189c471dcf6932bc8c57a896dddc6657093b8651`.
- Live inventory: **107 branches**, **96 PRs total**, **25 open**, **71 closed** (40 merged, 31 closed without merge). The original `BRANCH_RETENTION_INDEX.md` snapshot of 103 branches / 93 PRs remains immutable history.
- Post-snapshot branches now include four entries in the table above; #123 is the first new source-code reconstruction PR.
- PR #121 current documentation head is `6d19eea11e7ef7f05b1c4c5b9bf304017ae31c57`; no exact-head workflow run was returned at this check. Earlier head successes do not validate this latest head.
- PR #122 remains Draft/open at `482ccab0eae376978a325f9b3904907f127f6571`; exact-head Kotlin run #48786019437 failed.
- PR #123 is Draft/open at `9513de92bca89857a8bca784d8a04820f4906e3d`; run #48810070199 is in progress (stable Debug keystore verification succeeded; Kotlin/tests/lint job has not completed).
- The new source audit has identified a schema compatibility defect in #122: `groupOrder` and `occasionTriggers` are added while schemaVersion remains 1, but current main's strict v1 validator rejects those fields. Do not merge #122 unchanged.
- No branch or PR was merged/deleted/force-pushed; no APK or device test was performed.
