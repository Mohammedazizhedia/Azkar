# Azkar — Project Recovery & Consolidation Audit

**Audit date:** 2026-12-11  
**Audited repository:** https://github.com/Mohammedazizhedia/Azkar  
**Canonical source snapshot:** `main` at `189c471dcf6932bc8c57a896dddc6657093b8651` (2026-12-10 03:00:37 UTC).  
**Working branch:** `chore/project-consolidation-2026-12-11` — documentation and archive recovery only; not merged.

> This is a repository-level recovery audit, not a claim that every source line or every device workflow has passed final acceptance. It records verified facts, known conflicts, and the safe next sequence.

## 1. Executive conclusion

The per-feature canonical path and mandatory two-pass review protocol are recorded in [FEATURE_SOURCE_OF_TRUTH.md](FEATURE_SOURCE_OF_TRUTH.md). It must be consulted and refreshed before every new task.

The user's concern about project organization is supported by repository evidence. The main issue is not simply the number of files; it is that multiple competing status documents, overlapping PRs, and stacked branches describe the same work at different points in time. This makes it possible to continue from an outdated snapshot or to duplicate an already implemented feature.

The recovery approach is therefore:

1. Treat current `main` source as the only production code baseline.
2. Reconcile all useful newer work from open PR branches without blindly merging stale branches.
3. Maintain one concise current project state, one active roadmap, one handover, and one routing index.
4. Preserve old status documents and branch heads in an archive until final application acceptance.
5. Resume implementation only after the consolidated baseline is reviewed and CI-validated.

## 2. Repository baseline and identity

| Item | Verified value |
|---|---|
| Main HEAD | `189c471dcf6932bc8c57a896dddc6657093b8651` |
| Main commit time | 2026-12-10 03:00:37 UTC |
| VERSION | `0.3.0-dev` |
| BUILD_NUMBER | `10` |
| Application ID | `ai.bfb.azkar` |
| Main tracked blobs | 343 |
| Documentation blobs | 86 |
| MainActivity on main | 8,377 lines |
| PrayerDashboardScreen on main | 1,342 lines |
| DailyPlanDashboardScreen on main | 2,220 lines |
| QuranReaderScreen on main | 1,182 lines |
| AdhkarXlsxImporter on main | 822 lines |

No package ID, version, build number, signing material, user data, or application source was changed by this audit batch.

## 3. Branch and pull-request inventory

At the pre-consolidation snapshot:

- 103 branches.
- 93 pull requests: 22 open and 71 closed.
- 40 PRs merged.
- 31 PRs closed without merge.
- 11 branches had no associated PR in the inventory.

The complete branch names, exact head SHAs, related PRs, and retention classification are in [BRANCH_RETENTION_INDEX.md](archive/project-consolidation-2026-12-11/BRANCH_RETENTION_INDEX.md).

### Important branch topology

**MainActivity extraction chain**
- PR #103 is the broad architecture/content-management branch.
- PRs #104 → #105 → #106 → #107 → #108 → #109 are stacked on one another; each edits `MainActivity.kt`.
- All six extraction PR heads have successful exact-head CI.
- MainActivity is 8,377 lines on main, 9,542 lines on the pre-extraction #103 branch, and 9,427 lines on #109 after the six small extractions. The #103 work adds substantial management functionality, so it is not yet a pure size-reducing decomposition. Do not describe it as a completed architectural split.

**Prayer refresh/extraction chain**
- PR #99 → #110 → #111 → #112 is another stacked chain.
- All four exact heads have successful CI.
- #110 adds refresh-policy tests; #111 extracts the prayer-time resolver; #112 extracts the expandable header.
- PR #100 is a divergent alternative to #99. The #99 implementation includes a schedule-date mismatch guard; the #100 alternative does not. Keep #99/#110–112 as the reviewed line and retain #100 as historical alternative, not as an additional merge candidate.

**Overlapping project documentation PRs**
- #91, #96, #102, and #113 all update overlapping root status documents and/or `docs/HANDOVER.md`.
- Their content should be reconciled into one documentation update, not merged independently in sequence.
- Exact-head CI succeeded on all four heads, but passing CI does not resolve contradictory documentation content.

**Overlapping content-management work**
- PR #98 and PR #103 touch substantially the same content-management files and tests.
- Git comparison shows #103 is 30 commits ahead of #98, includes the #98 work in its history, and adds further presentation/architecture files while extracting 80 lines from MainActivity.
- Treat #103 as the successor candidate; do not merge #98 and #103 separately. Review the resulting scope before any merge.

## 4. CI evidence

The current main HEAD's own Actions run #48461031553 was skipped.

However, documentation-only PR #113 changes only `CHANGELOG.md`, `PROJECT_STATE.md`, `ROADMAP.md`, and `docs/HANDOVER.md`; its exact-head run #48773721147 succeeded on `487e6d7ec12bfd5c350e516a03c5484240ab97c8`. Since it does not change application source, this is successful CI evidence for the same Android source tree currently on main. It is not an APK build or device acceptance.

At the pre-consolidation snapshot, the 22 then-open PR heads were queried and each returned a completed successful pull-request workflow run. This did not mean those PRs were merged or prove device behavior. The two recovery PRs were created afterward: #121 is awaiting its newest docs-only CI; #122 passed exact-head CI run #48780475211. No APK was built.

## 5. Verified current feature/source facts

### Dhikr bubble and side curtain

The current main tree contains:
- `DhikrFloatingBubbleOverlay.kt`
- `ChainOfBubblesOverlay.kt`
- `OutsideAppDhikrBubbleService.kt`
- `BubbleDhikrSelector.kt`
- `AdhkarExperienceSettingsSection.kt`

The outside-app bubble and curtain safeguards were integrated through PR #52; the 3D bubble experience through #77; later reading/palette/opacity/chain refinements were consolidated in #87. The current settings source exposes opacity, size, long-text display, duration, palette, chain enablement/interval/count/size/rise duration, motion, haptics, sound, Apply and Cancel.

Therefore the old #120 estimate of 25% is stale. Source-level estimates are now approximately: outside-app lifecycle #48 80%, bubble/chain experience #70 75%, lifecycle/gestures/accessibility #120 60%. These are scope estimates only; Android/Huawei device acceptance remains open.

### XLSX import

Current main `AdhkarXlsxImporter.kt` is an 822-line bounded multi-worksheet importer. It enumerates workbook worksheets, supports the consolidated sheet path, imports eligible category sheets, excludes index/consolidated/taxonomy sheets from duplicate projection, and parses numbered worksheet rows. README statements that XLSX reads only the first worksheet are obsolete.

PR #92 removes three legacy helpers (`firstWorksheetPath`, `parseWorksheet`, `csvEscape`). In current main each has only its declaration and no call site; PR #92 exact-head CI succeeded. This is a safe dead-code candidate, but it does not repair or prove the full Android file-picker-to-stage flow. Preserve all active multi-sheet logic and require real-workbook/SAF validation.

### Quran/Mushaf

PR #83 is merged. The `quran-content` branch currently contains:
- `catalog.json`
- `catalog.json.sig`
- `catalog.json.sha256`
- `tanzil-hafs-uthmani-v1_1.zip`

The signed catalog includes Tanzil and Quran.ws Madinah package entries, with the Quran.ws data pinned to `data-v0.7.0`. This contradicts older status statements saying the catalog branch does not exist or publication is pending. App-side download, signature acceptance, installation, offline reading and physical-device acceptance remain separate gates.

### V11 content

The bundled V11 JSON remains the canonical technical source. Its technical projection baseline is 288 canonical records / 347 placements / 25 sections; the raw source retains 291 records. This is not independent religious/editorial authentication. SAF import on target devices and human review of text, sources, hadith grades and virtues remain open.

### Encyclopedia manager and Hijri occasions — partial, not complete

- PR #103 routes both `DailyEncyclopediaManagerScreen` and `HijriOccasionsScreen` from MainActivity, but the screens are not on main.
- The manager currently provides category/subgroup filters, search, expandable records and personal edits through `onSavePersonalEdit`. It does not yet provide the complete canonical content/group/subgroup and placement-level management workflow requested.
- `DhikrPlacementOperations.move/copy` exists in the domain layer. Move preserves the placement ID/user counter identity, assigns the next local destination position and renumbers the source group; copy assigns a new placement ID and next local position. The helper is not yet wired into the manager screen.
- The occasion screen lists upcoming Hijri events and linked adhkar with an adjustable date offset. It does not automatically edit a Daily Plan; any future suggestion must be explicit and user-confirmed.
- Domain tests cover move/copy numbering and repetition-count snapshots: move keeps the placement ID and appends locally; copy keeps the source, creates a new ID, appends locally and snapshots the source repetition configuration. The helper itself does not write counter-progress storage. Because the copied placement has a new ID, the exact new-copy progress behavior needs an explicit acceptance test against the user's approved rule before integration.

### Prayer, Daily Plan and architecture

- PRs #73 and #89 are merged for Daily Plan/Hijri and the selective prayer/accountability integration; #78 is merged for unified Dhikr session navigation.
- Prayer dashboard, scheduling, Qibla, accountability and Adhan source exist, but visual redesign and real alarm/audio/device acceptance remain open.
- The main app is Android Kotlin/Compose. Native HarmonyOS ArkTS/ArkUI source is not present in this repository.
- The MainActivity safety branch and exact pre-decomposition file are retained; its blob matched the pre-extraction #103 source. Do not replace that backup.

## 6. Documentation drift and duplicate sources of truth

The active tree contains several status sources with conflicting dates and facts:

| File | Current size | Audit finding |
|---|---:|---|
| `PROJECT_STATE.md` | 2,250 lines | Append-only status log with contradictory historical checkpoints. |
| `ROADMAP.md` | 1,344 lines | Contains stale states and repeated workstream snapshots. |
| `CHANGELOG.md` | 1,388 lines | Historical log; preserve chronology, avoid using it as live status. |
| `docs/HANDOVER.md` | 1,442 lines | Multiple handovers; some say Quran publication is pending after it was published. |
| `docs/MEMORY_INDEX.md` | 75 lines | Wrong main baseline and stale PR statuses; e.g. #89 is described as open although merged, and #74 as open although closed. |
| `docs/PROJECT_STATUS.md` | 409 lines | 2026-12-05 status, not current. |
| `docs/ROADMAP.md` | 326 lines | 2026-12-08 coordinator snapshot; duplicates root roadmap and has obsolete ownership/status. |
| `docs/WORKSTREAM_STATUS_2026-12-09.md` | 301 lines | Historical checkpoint, not current status. |
| `AGENT_TASKS.md` | 641 lines | Historical task board with stale baseline and ownership instructions. |

The README is also stale in several places:
- It says current main has not had a fresh build/test run, despite the successful exact-head CI on docs-only PR #113 using the same application source.
- It says XLSX is first-worksheet only, while the current importer is multi-sheet.
- It describes the Quran catalog/package as unavailable despite the verified `quran-content` publication.
- It links to the old `AGENT_TASKS.md` execution board.

## 7. Consolidation and archive decisions

The consolidation workspace preserves exact pre-change snapshots of:
- root `PROJECT_STATE.md` and `ROADMAP.md`;
- `docs/HANDOVER.md` and `docs/MEMORY_INDEX.md`;
- `AGENT_TASKS.md`;
- legacy `docs/PROJECT_STATUS.md`, `docs/ROADMAP.md`, and `docs/WORKSTREAM_STATUS_2026-12-09.md`;
- `docs/AGENT_EXECUTION_PLAN_2026-12-06.md`.

The exact original blob SHAs are recorded in [ARCHIVE_INDEX.md](archive/project-consolidation-2026-12-11/ARCHIVE_INDEX.md). Newer unique workstream documents from PRs #91, #96, #102 and #103 have also been recovered into this workspace.

The next consolidation step is to replace the active status files with concise current documents and leave pointer stubs at legacy paths. The historical copies remain untouched in the archive. Branch refs remain untouched.

## 8. Next execution sequence

- A draft source integration candidate exists at [PR #122](https://github.com/Mohammedazizhedia/Azkar/pull/122). It combines selected #103–109, #99/#110–112, #95, #97, #101 and the safe #92–94 cleanup ports. Its current exact head `482ccab0eae376978a325f9b3904907f127f6571` failed Kotlin compilation in run #48786019437; it is not merged and does not represent completed MainActivity decomposition.


1. Complete the documentation consolidation on this branch and verify every archive copy against its source blob.
2. Completed: Issue #1 now points to the single active roadmap; its full previous body is archived.
3. Reconcile source PRs into one controlled integration plan:
   - review #103/#104–109 as one dependent MainActivity chain;
   - review #99/#110–112 as one dependent prayer chain;
   - assess #95, #97, #101 and #92–94 independently;
   - do not merge #98 separately from its successor #103;
   - preserve #100 as an alternative until the prayer implementation decision is closed.
4. Run exact-head CI on the consolidated code candidate; inspect failures and full diff. No APK build.
5. Resume implementation across separate files/workstreams only after the baseline is recorded.
6. Keep all old branches and archive snapshots until final application safety and target-device acceptance; delete only after explicit final approval.

## 9. Non-negotiable safety boundaries

- Preserve V11 source and all user data: counters, favorites, notes, personalization, custom groups, ordering, prayer settings/history, Quran position and widget configuration.
- Never silently reset corrupted data or replace a source package.
- Do not change application ID, signing identity, VERSION, BUILD_NUMBER or release policy without explicit approval.
- No Release build. No APK dispatch unless separately requested.
- CI success is not device acceptance. Do not claim Huawei, Android phone, HarmonyOS-native, alarm/audio or offline-reader acceptance without evidence.
- Archive means preserve, not delete. The archive remains until final acceptance and explicit user approval.


## 10. Live reconciliation after branch review — 2026-12-11 12:31 UTC

- Live Git inventory at 14:08 UTC: **106 branches / 95 PRs / 24 open PRs**. The 103-branch / 93-PR inventory remains a deliberately preserved pre-consolidation snapshot.
- Archive integrity: **9/9** status-file snapshots have exact matching Git blob SHAs.
- Issue #1 has been changed into a navigation pointer. Its original 9,844-character body is preserved at [GITHUB_ISSUE_1_ROADMAP.md](archive/project-consolidation-2026-12-11/GITHUB_ISSUE_1_ROADMAP.md).
- The eight formerly unclassified branches were compared against main and reviewed as superseded; evidence and retention decisions are in [BRANCH_REVIEW_2026-12-11.md](archive/project-consolidation-2026-12-11/BRANCH_REVIEW_2026-12-11.md). Their refs remain intact. No branches or historical files were deleted.
- PR #122 current head `482ccab0eae376978a325f9b3904907f127f6571` failed exact-head Kotlin compilation in run #48786019437 at `MainActivity.kt:4557`; stable Debug signing passed and APK generation was skipped. The older successful run #48780475211 was for a prior head and is not current validation.
- PR #121 pre-refresh head `edba40cdc1efaefcdaaf7951019aacab20ad6e9b` passed exact-head run #48785883630 (Kotlin/tests/lint and stable Debug keystore checks; APK skipped). Subsequent documentation updates require a fresh exact-head run; it remains Draft/open/unmerged.
- The source review identified follow-up safety work: personalization JSON currently falls back silently to the original Dhikr object on parse failure; this belongs in P0 #114. The importer also maps a source-file label such as «موثوق» directly to internal `VERIFIED`; this conflicts with independent editorial authentication and must be corrected under #8 before imported records can be treated as approved.
- Daily Plan corruption handling is stronger than the old issue #11 description: load fails visibly, raw backup export and explicit reset are provided, and instrumentation tests cover corrupt JSON preservation. Keep issue #11 open until the relevant tests are executed and missing-field cases are covered; do not treat the old issue text as current source truth.
- The signed Quran catalog is on the separate `quran-content` publication branch; do not merge that branch into Android source. The reader's Focus Mode, Study Lens and tablet companion code are present on main.
- Release identity remains `0.3.0-dev` / build `10`; no APK or physical-device acceptance is claimed.


## 11. Live inventory and reconstruction update — 2026-12-11 15:15 UTC

- The immutable pre-consolidation inventory remains 103 branches / 93 PRs. Live inventory has since grown to 107 branches / 96 PRs total, 25 open and 71 closed (40 merged, 31 closed without merge). Four post-snapshot branches are recorded in `archive/project-consolidation-2026-12-11/BRANCH_REVIEW_2026-12-11.md`.
- PR #121 latest docs head `6d19eea11e7ef7f05b1c4c5b9bf304017ae31c57`; exact-head workflow result not found at this check.
- PR #122 remains Draft/open at `482ccab0eae376978a325f9b3904907f127f6571`; exact-head Kotlin CI #48786019437 failed. Source review found a schema compatibility defect: candidate adds `groupOrder` and `occasionTriggers` while retaining schemaVersion 1, but current main's strict v1 schema rejects them.
- PR #123 is the first additive reconstruction code branch, Draft/open at `9513de92bca89857a8bca784d8a04820f4906e3d`; it adds a standalone taxonomy group model and tests. Exact-head CI #48810070199 is still in progress.
- The feature-by-feature double-revision and per-file acceptance system is now in `REBUILD_BLUEPRINT.md`, `FEATURE_SOURCE_OF_TRUTH.md` and `docs/rebuild/FILE_LEDGER.md`. No branch was merged/deleted; no APK/device acceptance is claimed.
