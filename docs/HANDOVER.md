# Azkar — Current Engineering Handover

**Updated:** 2026-12-11 12:31 UTC  
**Canonical main:** `189c471dcf6932bc8c57a896dddc6657093b8651`.  
**Current recovery workspace:** `chore/project-consolidation-2026-12-11` — [Draft PR #121](https://github.com/Mohammedazizhedia/Azkar/pull/121), not merged.

## Resume from here

1. Review [the recovery audit](PROJECT_RECOVERY_AUDIT_2026-12-11.md).
2. Use root [PROJECT_STATE.md](../PROJECT_STATE.md) for current facts and root [ROADMAP.md](../ROADMAP.md) for active tasks.
3. Use [MEMORY_INDEX.md](MEMORY_INDEX.md) only as a routing index; current source and issue/PR evidence take precedence.
4. Do not merge stale branches wholesale. Review the dependent PR chains below as units.

## Current verification

- Main's own workflow #48461031553 was skipped.
- Docs-only PR #113 exact-head run #48773721147 succeeded; it changes no application source, so the tested app source matches main. No APK was produced and no physical-device acceptance is claimed.
- The 22 open PR heads in the pre-consolidation snapshot each had a completed successful PR workflow. The live open-PR count is now 24 after adding #121 and #122. PR #122 exact-head CI passed; PR #121 documentation CI is pending on its latest head.
- Version/build remain `0.3.0-dev` / `10`; application ID remains `ai.bfb.azkar`.

## Active PR topology

- **Current source integration candidate:** [Draft PR #122](https://github.com/Mohammedazizhedia/Azkar/pull/122), head `bad5657877ba9d4c92e2087287ea9b64e57b9252`. Exact-head CI run #48780475211 passed; APK job was skipped. It is not merged.
- **Documentation/archive candidate:** [Draft PR #121](https://github.com/Mohammedazizhedia/Azkar/pull/121), head `327f043b7356c9b41b3e05a9029669653a46721e`. Updated exact-head CI run #48783063900 was pending at this checkpoint.

- **MainActivity:** #103 → #104 → #105 → #106 → #107 → #108 → #109. Treat as one stacked chain. The safety backup is preserved at `safety/mainactivity-pre-decomposition-2026-12-11`.
- **Prayer:** #99 → #110 → #111 → #112. Treat as one stacked chain; retain the date-mismatch guard.
- **Independent candidates:** #95 Quran IO, #97 storage regression tests, #101 Daily Plan indexes, #92–94 cleanup.
- **Documentation overlap:** #91, #96, #102, #113 update shared status files. Their unique useful documents have been recovered into the consolidation workspace; do not merge them individually.
- **Content management:** #103 contains the #98 work in its history; do not merge both separately.
- **Alternative:** #100 is a divergent prayer countdown implementation without the date-mismatch guard; retain as historical comparison, not the preferred implementation.

## Important current facts

- V11 remains the only canonical bundled adhkar source; technical validation does not authenticate hadith or virtues.
- PR #103 contains partial route-integrated Encyclopedia Manager and Hijri Occasions screens. The manager does not yet wire the domain move/copy helper into the UI; full placement management is still open. The occasions screen lists upcoming dates and linked adhkar but does not automatically alter Daily Plan.
- Multi-sheet XLSX import exists in current main; the complete Android SAF picker-to-stage path still needs real workbook/device validation.
- Signed Quran catalog files are present on `quran-content`; app-side download/install/offline acceptance remains open.
- Bubble and side-curtain source is already on main through #52/#77/#87/#88. Continue quality/acceptance work; do not rebuild these features from old branches.
- Android source exists; native HarmonyOS ArkTS/ArkUI does not.

## Safety boundaries

- Preserve all user data and stable IDs.
- Do not replace corrupted data with empty defaults or guess Dhikr identity mappings.
- Do not alter application ID, signing identity, VERSION, BUILD_NUMBER or release policy.
- No Release build. No APK dispatch unless separately requested.
- Do not delete archive snapshots or branch refs until final application acceptance and explicit user approval.


## Recovery reconciliation update — 2026-12-11 12:31 UTC

- Live inventory: 105 branches, 95 PRs, 24 open PRs. The retained branch index is a historical 103-branch/93-PR snapshot.
- All nine archived status snapshots were verified against their source blob SHAs.
- Issue #1 now points to the canonical roadmap; its previous 9,844-character body is preserved in `docs/archive/project-consolidation-2026-12-11/GITHUB_ISSUE_1_ROADMAP.md`.
- Eight formerly unclassified branches are reviewed as superseded; see [BRANCH_REVIEW_2026-12-11.md](archive/project-consolidation-2026-12-11/BRANCH_REVIEW_2026-12-11.md). No branches or files were deleted.
- PR #122 exact-head CI passed. PR #121 is still open and its newest documentation commit requires its own exact-head CI result.
- Next: finish review of #121, then review #122's full source diff and integration boundaries. Do not merge either PR without separate approval.
