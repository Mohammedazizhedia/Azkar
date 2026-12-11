# Azkar — Current Engineering Handover

**Updated:** 2026-12-11 14:38 UTC  
**Canonical main:** `189c471dcf6932bc8c57a896dddc6657093b8651`.  
**Current recovery workspace:** `chore/project-consolidation-2026-12-11` — [Draft PR #121](https://github.com/Mohammedazizhedia/Azkar/pull/121), not merged.

## Resume from here

1. Review [the recovery audit](PROJECT_RECOVERY_AUDIT_2026-12-11.md).
2. Use root [PROJECT_STATE.md](../PROJECT_STATE.md) for current facts and root [ROADMAP.md](../ROADMAP.md) for active tasks.
3. Use [MEMORY_INDEX.md](MEMORY_INDEX.md) only as a routing index; current source and issue/PR evidence take precedence.
4. Do not merge stale branches wholesale. Review the dependent PR chains below as units.

## Current verification

- [Feature Source of Truth](FEATURE_SOURCE_OF_TRUTH.md) is the mandatory per-feature file map and double-revision gate. Before each task, compare the live implementation and candidate PRs first, then search the retained archive and historical branch SHAs; reconcile differences before coding.

- Main's own workflow #48461031553 was skipped.
- Docs-only PR #113 exact-head run #48773721147 succeeded; it changes no application source, so the tested app source matches main. No APK was produced and no physical-device acceptance is claimed.
- The pre-consolidation snapshot recorded 22 open PRs. Live inventory at 14:08 UTC: 106 branches / 95 PRs / 24 open PRs. PR #121 head `edba40cdc1efaefcdaaf7951019aacab20ad6e9b` passed run #48785883630 (APK skipped). PR #122 head `482ccab0eae376978a325f9b3904907f127f6571` failed Kotlin compilation in run #48786019437 (APK skipped).
- Version/build remain `0.3.0-dev` / `10`; application ID remains `ai.bfb.azkar`.

## Active PR topology

- **Current source integration candidate:** [Draft PR #122](https://github.com/Mohammedazizhedia/Azkar/pull/122), head `482ccab0eae376978a325f9b3904907f127f6571`. Exact-head run #48786019437 failed Kotlin compilation at `MainActivity.kt:4557`; APK job was skipped. It is not merged. P0 blockers: Move/Copy identity/progress, independent empty-group persistence and imported editorial provenance.
- **Documentation/archive candidate:** [Draft PR #121](https://github.com/Mohammedazizhedia/Azkar/pull/121). Pre-refresh head `edba40cdc1efaefcdaaf7951019aacab20ad6e9b` passed run #48785883630 (APK skipped); the latest source-of-truth/status documentation updates require a new exact-head run. It remains Draft/open/unmerged.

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

- Live inventory at 14:08 UTC: 106 branches, 95 PRs, 24 open PRs. The retained branch index is a historical 103-branch/93-PR snapshot.
- All nine archived status snapshots were verified against their source blob SHAs.
- Issue #1 now points to the canonical roadmap; its previous 9,844-character body is preserved in `docs/archive/project-consolidation-2026-12-11/GITHUB_ISSUE_1_ROADMAP.md`.
- Eight formerly unclassified branches are reviewed as superseded; see [BRANCH_REVIEW_2026-12-11.md](archive/project-consolidation-2026-12-11/BRANCH_REVIEW_2026-12-11.md). No branches or files were deleted.
- PR #122 current exact head fails Kotlin compilation; earlier passing runs do not validate it. PR #121 current exact head passed its CI checks; both PRs remain Draft/open/unmerged. No APK was built and no branches or files were deleted.
- Next: finish review of #121, then review #122's full source diff and integration boundaries. Do not merge either PR without separate approval.


## Controlled reconstruction handover — 2026-12-11 14:38 UTC

1. Start with [REBUILD_BLUEPRINT.md](REBUILD_BLUEPRINT.md); use [FILE_LEDGER.md](rebuild/FILE_LEDGER.md) for per-file evidence and acceptance.
2. The first unit is REBUILD-001: Dhikr identity, placements, counters and group hierarchy. Its preliminary review is recorded in the ledger and is blocked pending the remainder of Pass B and data-integrity acceptance design.
3. Important correction from the retained 2026-12-10 roadmap: Copy must snapshot the source placement's current effective count into a new independent placement. Do not reset it to the original default. Move must preserve the original placement ID and progress.
4. PR #122's domain Move helper preserves identity, but its current matrix save path creates a new ID for destination membership. Empty groups/subgroups also lack independent durable definitions. These are real blockers; the candidate's group drag-and-drop and ordering code should be reused only after repository round-trip proof.
5. The candidate's stable O(n log n) Dhikr ordering comparator is a useful optimization, pending exact-head CI/regression validation. No application source has been modified by the reconstruction setup.
6. PR #121's run #48800507434 passed only at its earlier head `214a22e1d71f5419734ddeabce65ac4700b1c810`; later docs commits need fresh exact-head CI. PR #122 remains Draft and failed Kotlin compilation on head `482ccab0eae376978a325f9b3904907f127f6571`.


## Latest reconstruction handover — 2026-12-11 14:45 UTC

- Order-scope and content-import utility branches are ancestors of PR #122, so the candidate is ahead of them by 31 and 35 commits respectively. Do not pick branch sources by their names or timestamps.
- V11 source audit says not religiously verified; JSON/XLSX importer currently promotes source reliability labels to editorial VERIFIED. Treat as P0.
- Main XLSX importer has important fail-closed and secure XML/ZIP protections; preserve them. The candidate adds tests and importer behavior that should be compared selectively.
- Move identity, independent group/subgroup persistence, count override transaction/recovery and source-vs-editorial provenance are the REBUILD-001 blockers.
- Next: finish archive and active-PR evidence review, then write acceptance tests and a migration-safe storage contract. Do not implement yet.


## Handover update — 2026-12-11 14:50 UTC

- REBUILD-001 remains blocked: Move must preserve placement identity across counter progress, favorites, notes, personal edits, count overrides, ordering and visibility history. Move/Copy intent must be explicit; empty group/subgroup definitions need durable schema support; source reliability claims must not be mapped to editorial VERIFIED.
- REBUILD-002 import path is present and comparatively robust in main: SAF reads on IO, 10 MiB bounded read, MIME/name/signature detection, strict UTF-8, CSV parser, XLSX bounded parser. The user's actual import failure has not been reproduced; parser unit tests are not a full Android document-provider acceptance test.
- Current main's visibility history feature is already present and matches historical source; do not duplicate it.
- PR #122 includes useful tests and features but exact-head Kotlin CI failed. PR #121's latest documentation head needs fresh exact-head CI.


## Reconstruction handover — multi-feature checkpoint 2026-12-11 15:00 UTC

- Master rules: `docs/REBUILD_BLUEPRINT.md`; per-file sources/acceptance: `docs/rebuild/FILE_LEDGER.md`; feature map: `docs/FEATURE_SOURCE_OF_TRUTH.md`.
- Dhikr/data integrity and import are the first priority. Move must preserve placement ID across all user-owned stores. Imported source reliability labels must not become editorial VERIFIED. The user's import failure remains unreproduced without the actual file.
- Daily Plan and Hijri core are already in main; candidate indexing is a useful optimization. Preserve prayer-specific navigation callback.
- Prayer candidate extraction/refresh changes are useful but not integrated into main. The requested prayer redesign is not implemented; PR #102 is spec only.
- Quran offline installer/worker already exist in main; candidate package IO backgrounding is a useful optimization. Preserve signature/license and page mapping contracts.
- Bubble/curtain features are integrated; test lifecycle and device restrictions before further work.
- Widget Studio has a real Glance/Studio implementation, but the old spec was stale. It has 24 bundled templates, a 500-item independent text library, limited actions and no image backgrounds/import-export. Device resize and concurrent counter taps need verification.
- Settings include home image backgrounds, independent theme, font and card customization, preview/cancel/apply; IBM Plex and other Arabic fonts are bundled. Full design system coverage and WCAG contrast remain open.
- Native ArkTS/ArkUI module is absent. Android compatibility is not native HarmonyOS parity.
- PR #121 current docs head needs exact-head CI; PR #122 exact-head Kotlin CI fails. No merge/build/device test is claimed.


## Security and localization handover — 2026-12-11 15:10 UTC

- No app-level encryption, Keystore/HUKS, Argon2id, app lock, encrypted backup, WebDAV/Nextcloud or Worker sync is present in current source. Ordinary SharedPreferences/JSON stores hold user data. AndroidManifest allows backup without explicit rules found in the tree. Read `docs/rebuild/DATA_SECURITY_SYNC_PROPOSAL.md`; do not modify manifest or migrate data until the plan is approved and rollback tested.
- App currently has only Arabic string resources and forces RTL globally; English/device locale following is not implemented. See REBUILD-012.


## First new code file — 2026-12-11 15:08 UTC

- Draft PR #123 / branch `rebuild/dhikr-group-domain-foundation-2026-12-11` adds `ContentGroupDefinition.kt` and its JVM tests. It is additive, accepts empty section/subgroup definitions and validates parent/order constraints.
- It is not yet wired to persistence or schema v1. Do not claim empty groups now persist after restart.
- Exact-head CI #48810070199 is queued; wait for result. Then repeat double revision on codec/store before the next implementation file.


## Latest handover — schema compatibility and archive review

- Do not merge PR #122's schema changes unchanged: it adds `groupOrder` and `occasionTriggers` while leaving schemaVersion=1, but main's strict v1 parser rejects them. The v2 proposal records how to preserve both current and candidate data.
- Draft PR #123 is the first additive domain model for empty taxonomy groups; it is not persisted yet. Exact-head CI #48810070199 remains in progress.
- Archive Quran code is not current source. Current reader lacks accepted recitation/tafsir packages, analytical-card mode, multi-Ayah selection and Ayah-to-custom-group export in the inspected screen.
- Prayer follow-up enabled default discrepancy, default DELAY reason, missing NOT_YET notification action and solar-vs-prayer arc mismatch are recorded in the ledger.
- Use `docs/rebuild/FILE_LEDGER.md` and the two proposals before the next file. Repeat double revision for codec/store.


## Live repository checkpoint — 2026-12-11 15:15 UTC

- Live inventory: 107 branches, 96 PRs, 25 open. The old 103/93 index is historical.
- PR #121 docs head needs exact-head CI; PR #122 exact-head Kotlin CI failed; PR #123 exact-head CI #48810070199 remains in progress.
- The first additive group-definition model is not wired to storage yet. Next file is blocked on CI and v1/v2 codec/store double revision.


## Dropbox and V11 source handover — 2026-12-11 15:20 UTC

- Repo copies of Elmoshaf/Settings/Azan Markdown archives match Dropbox originals except for a single provenance comment.
- GitHub V11 JSON is newer than Dropbox's V11-named file (which internally says V10). Same 291 IDs; only Quranic quote bracket normalization differs. `custom_count` is blank for all records.
- Dropbox V10 XLSX is present but not parsed yet. Do not claim import success/failure until a fixture is tested through SAF.
