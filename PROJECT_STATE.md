# Azkar — Current Project State

**Last reconciled:** 2026-12-11 14:38 UTC  
**Canonical source:** `main` at `189c471dcf6932bc8c57a896dddc6657093b8651` (2026-12-10 03:00:37 UTC).  
**Project identity:** `ai.bfb.azkar` · `VERSION=0.3.0-dev` · `BUILD_NUMBER=10`.

> This file is the concise current-state record, not a chronological diary. Historical checkpoints are preserved under `docs/archive/`. Use [ROADMAP.md](ROADMAP.md) for active work and [docs/HANDOVER.md](docs/HANDOVER.md) to resume.

## 1. Current verification boundary

- Current main's own workflow #48461031553 was skipped.
- Documentation-only PR #113 changes no application source; its exact-head run [#48773721147](https://github.com/Mohammedazizhedia/Azkar/actions/runs/48773721147) succeeded on `487e6d7ec12bfd5c350e516a03c5484240ab97c8`. This validates the same Android source tree as main, but is not an APK build or device acceptance.
- At the pre-consolidation snapshot, all 22 then-open PR heads had completed successful PR workflows; they remained open/unmerged. The live inventory now contains 106 branches, 95 PRs and 24 open PRs. PR #121's current head `edba40cdc1efaefcdaaf7951019aacab20ad6e9b` passed exact-head documentation/source checks in run #48785883630 (APK skipped). PR #122's current head `482ccab0eae376978a325f9b3904907f127f6571` failed Kotlin compilation in run #48786019437; do not treat the earlier passing run as validation of this head.
- No APK was built in this audit. No physical-device acceptance is claimed.

## 2. Implemented source on main

- **V11 encyclopedia:** canonical bundled source is `androidApp/src/main/assets/content/azkar-encyclopedia-v11.source.json`. Technical projection baseline: 288 canonical records / 347 placements / 25 sections; raw source retains 291 records. Editorial/religious review remains open.
- **Dhikr experience:** counters, target changes that preserve progress, favorites, notes, groups, export, trash/undo, Focus Mode and visibility history are present in source. Do not replace canonical V11 IDs or user-state stores.
- **Encyclopedia manager / Hijri occasions:** PR #103 branch contains route-integrated manager and occasion screens, but they are not on main. The manager currently supports search/filter and personal text edits; full canonical editing, group/subgroup management and placement move/copy/reorder UI are not complete. The domain move/copy helper exists but is not wired into that screen. The occasion screen lists upcoming Hijri events and linked adhkar; automatic Daily Plan insertion/suggestions remain unimplemented.
- **Bubble:** outside-app overlay, in-app 3D bubble, Chain of Bubbles, palette/opacity, long-text settings, motion, haptics/sound and Apply/Cancel are present. PRs #52, #77 and #87 are merged. Device lifecycle/gesture/accessibility acceptance remains open.
- **Side curtain:** PR #88 is merged; device acceptance remains open.
- **Daily Plan/Hijri:** core integration PR #73, selective PR #89, and unified Dhikr session navigation #78 are merged. Further reminders, visibility/undo, reports, regression and device acceptance remain tracked in #23–25.
- **Prayer/Adhan/Qibla:** calculation, dashboard, scheduling, accountability, audio and Qibla source exist. Visual redesign and real alarm/audio/device reliability are not complete.
- **Quran/Mushaf:** PR #83 is merged. The `quran-content` branch contains `catalog.json`, signature, checksum and the Tanzil package; the signed catalog includes Tanzil and Quran.ws Madinah entries. In-app fetch/signature acceptance, install, offline reading and device validation remain open.
- **Widgets:** Widget Studio and multiple Glance instance foundations exist; lifecycle, resize, actions, Quran-wird parity and device acceptance remain open.
- **Platform:** this repository contains Android Kotlin/Jetpack Compose source. Native HarmonyOS ArkTS/ArkUI implementation is not present.

## 3. Active source and architecture work

- MainActivity on main is 8,377 lines.
- Safety branch `safety/mainactivity-pre-decomposition-2026-12-11` preserves the exact pre-extraction file from the #103 work branch; backup blob SHA `58999d0a3148d4fda4ce81b0861454546bde9916`. Do not overwrite or delete it.
- PR #103 contains broad content-management and architecture work; its MainActivity is 9,542 lines. PRs #104–109 form a dependent extraction chain and reduce that branch's MainActivity to 9,427 lines. This is incremental extraction, not completed decomposition.
- PRs #110–112 form a dependent prayer refresh/extraction chain on #99. They are not on main.
- PR #98 overlaps with #103 and is an ancestor/superseded candidate; do not merge both independently.
- PR #100 is an alternative prayer countdown branch; #99/#110–112 is the reviewed line because it includes a schedule-date mismatch guard.

## 4. Data and safety constraints

Preserve all existing user data and identities: counter progress, target overrides, favorites, notes, custom groups, group/item ordering, visibility history, prayer settings/history/audio URI permissions, Quran position/bookmarks/reflections, and widget-instance settings.

Never silently:
- turn corrupt stored data into an empty collection;
- overwrite a corrupt staged/current content package;
- migrate or remap Dhikr state by guessed IDs;
- replace V11 or Quran text/source/page provenance;
- enable permissions, alarms, audio, overlays or sync without user action.

Personal notes are currently stored locally in plaintext. Encrypted local storage/backup and sync require a reviewed migration and rollback plan first.

## 5. Current project control

- [Active roadmap](ROADMAP.md)
- [Project recovery audit](docs/PROJECT_RECOVERY_AUDIT_2026-12-11.md)
- [Documentation consolidation PR #121](https://github.com/Mohammedazizhedia/Azkar/pull/121) — Draft, not merged.
- [Source integration PR #122](https://github.com/Mohammedazizhedia/Azkar/pull/122) — Draft, not merged; current head `482ccab0...` fails Kotlin compilation and has unresolved Move/Copy identity, editorial provenance and empty-group persistence blockers.
- [Memory routing index](docs/MEMORY_INDEX.md)
- [Current handover](docs/HANDOVER.md)
- [Engineering decisions](docs/DECISIONS.md)
- [Test and acceptance plan](docs/TEST_PLAN.md)
- [Feature source-of-truth and mandatory double-revision register](docs/FEATURE_SOURCE_OF_TRUTH.md)
- [Archive index and retention policy](docs/archive/project-consolidation-2026-12-11/ARCHIVE_INDEX.md)
- [Branch retention inventory](docs/archive/project-consolidation-2026-12-11/BRANCH_RETENTION_INDEX.md)

## 6. Release identity

Keep `VERSION=0.3.0-dev`, `BUILD_NUMBER=10`, application ID and Debug signing identity unchanged unless the user explicitly approves a separate identity/version change. No Release build is authorized. No APK dispatch unless the user explicitly requests an evaluation build.


## 7. Recovery reconciliation — 2026-12-11 12:31 UTC

- Live Git inventory at 14:08 UTC: **106 branches / 95 PRs / 24 open PRs**. The archived branch inventory is intentionally the earlier 103-branch / 93-PR snapshot; its baseline is not overwritten.
- Nine archived status-document snapshots were checked by Git blob SHA and all nine match their original source files exactly.
- The previous GitHub Issue #1 roadmap body is preserved in `docs/archive/project-consolidation-2026-12-11/GITHUB_ISSUE_1_ROADMAP.md`; Issue #1 now points to the single current roadmap and recovery workspace.
- Eight previously unclassified no-PR branches were compared with current main and classified as superseded historical work. Their refs remain untouched; no branch was deleted. See [branch review](docs/archive/project-consolidation-2026-12-11/BRANCH_REVIEW_2026-12-11.md).
- [PR #121](https://github.com/Mohammedazizhedia/Azkar/pull/121): exact-head run #48800507434 passed for head `214a22e1d71f5419734ddeabce65ac4700b1c810`; later blueprint, ledger and register commits supersede that tested head and require a fresh exact-head CI result. PR remains Draft/open/unmerged.
- [PR #122](https://github.com/Mohammedazizhedia/Azkar/pull/122) current head `482ccab0eae376978a325f9b3904907f127f6571`; exact-head run #48786019437: stable Debug keystore passed, APK skipped, Kotlin compilation failed at `MainActivity.kt:4557` on an experimental Material API call. The prior successful run #48780475211 belongs to an older head and does not validate this one. The UI-level Move path still needs to preserve placement identity; independent empty-group/subgroup definitions and source-vs-human editorial status remain blockers. Copy count snapshot is explicitly approved to use the source placement's effective count, per the 2026-12-10 encyclopedia roadmap.
- `VERSION=0.3.0-dev`, `BUILD_NUMBER=10`, package identity and signing configuration remain unchanged.


## 6. Controlled reconstruction — 2026-12-11

- Selected method: rebuild responsibilities file by file from verified current and historical sources; this is not a blank rewrite and not a bulk port of PR #122.
- Master rules: [docs/REBUILD_BLUEPRINT.md](docs/REBUILD_BLUEPRINT.md). Per-file source and acceptance ledger: [docs/rebuild/FILE_LEDGER.md](docs/rebuild/FILE_LEDGER.md). Feature-level provenance remains in [docs/FEATURE_SOURCE_OF_TRUTH.md](docs/FEATURE_SOURCE_OF_TRUTH.md).
- First audited work unit: Dhikr identity, placements, counters and group hierarchy. Initial review found a correct identity-preserving domain Move helper, but the current candidate membership-matrix save path still constructs a new placement ID for a move; repository/UI acceptance is missing. Empty group definitions are not independently durable. The approved Copy rule is to snapshot the source placement's effective count into an independent new placement.
- No application source was changed by this setup. All changes so far are documentation on Draft PR #121. Repeat the two source-review passes before implementation.


## 7. Expanded double revision — Dhikr and import pipeline (2026-12-11 14:45 UTC)

- The order-scope and content-import utility branches are ancestors of PR #122 (31 and 35 commits behind its head respectively), not newer alternatives. PR #122 integrates their code but still has unresolved data-integrity issues and a Kotlin compile failure.
- The V11 audit ledger explicitly says DRAFT / NOT RELIGIOUSLY VERIFIED. Both current main and PR #122 JSON/XLSX importers still map source «موثوق»/`verified` labels to `EditorialStatus.VERIFIED`; this can also activate repetition counts. P0 content-integrity issue.
- Current main XLSX importer includes fail-closed/header and bounded secure XML/ZIP safeguards from `fix/xlsx-import-fail-closed-2026-12-08`; preserve those. Candidate matrix/count tests should be selectively retained.
- `ContentPackage.groupOrder` stores only ordered keys, not durable group definitions. `CustomDhikrGroup` requires non-empty Dhikr IDs, so empty groups cannot persist. Count overrides live in a separate SharedPreferences store; matrix save writes overrides before staged package revision and needs crash/recovery acceptance.
- REBUILD-001 remains blocked pending full archive/PR review and an explicit persistence contract. No app source code changed; only documentation on PR #121.


## 8. File import and user-data identity audit — 2026-12-11 14:50 UTC

- The current main and #122 use the same format detector, strict UTF-8 decoder, CSV importer and bounded stream-read helpers. The SAF path reads/parses on Dispatchers.IO, uses a 10 MiB cap and supports JSON/CSV/XLSX. The older `fix/adhkar-file-import` branch is superseded by current main's stricter CSV parser and tests.
- The user's earlier import failure is not reproduced; parser utility tests exist, but a full SAF/provider-to-staged-package round trip on the Huawei tablet is not evidenced. Do not say the issue is fixed until the user's sample file is tested.
- Counter progress, favorites, notes, personal edits, count overrides and visibility history are keyed by placement ID. The matrix Move path creating a new ID can orphan all of these states. Treat as P0 data integrity.
- Existing reversible visibility history is already in main; no reimplementation needed. Candidate #122 includes Android storage tests from PR #97, but its exact-head CI fails before they can be treated as verified.
- Detailed file refs, SHAs and acceptance gates: `docs/rebuild/FILE_LEDGER.md`. No application source changed.


## 9. Multi-feature source audit checkpoint — 2026-12-11 15:00 UTC

- REBUILD-001 Dhikr identity/groups/counts/provenance: blocked on schema and persistence acceptance; Move identity affects progress, favorites, notes, personal edits, count overrides, ordering and visibility history.
- REBUILD-002 import pipeline: source code is robust (bounded SAF IO, format detection, strict UTF-8, CSV/XLSX/JSON parsers), but the user's actual failing file has not been reproduced; no fix claimed.
- REBUILD-003 Daily Plan/Hijri: core engine/closure/calendar already in main; candidate adds precomputed task indexes; preserve task-specific prayer navigation.
- REBUILD-004 Prayer: candidate includes countdown isolation, refresh policy, resolver and header extraction; PR #102 is design-only, new screen design not implemented.
- REBUILD-005 Quran: installer/worker/page store already in main; candidate includes package IO backgrounding; offline/device/package validation remains open.
- REBUILD-006 Bubbles/curtain: core features integrated; lifecycle/OEM/gesture acceptance open.
- REBUILD-007 Widgets: Glance/Studio and core actions exist; fixed 24 templates, 500-item text library, no user template import/export or image background; responsive resize and concurrent taps unverified.
- REBUILD-008 Settings/design: extensive appearance controls and offline fonts exist; full tokenization, global adhkar weight/width, contrast audit and complete screen redesign remain open.
- REBUILD-009 Platform: no native ArkTS/ArkUI module exists.
- Full per-file sources and gates: `docs/rebuild/FILE_LEDGER.md`. No application code, APK, package ID, signing or version changed.


## 10. Security and localization audit — 2026-12-11 15:10 UTC

- REBUILD-011: no SQLCipher/AES-GCM/Keystore/HUKS/Argon2id/app lock/WebDAV/Nextcloud/Worker sync implementation found. User-owned state is in ordinary SharedPreferences/JSON. Manifest has `allowBackup=true` and no explicit backup rules were found. Design proposal created; no encryption or backup policy changed.
- REBUILD-012: only `values/strings.xml` exists; no English resources or locale config. MainActivity forces RTL unconditionally. Device-language following and LTR English UI remain unimplemented.
- Design proposals and detailed evidence are in `docs/rebuild/` and `docs/rebuild/FILE_LEDGER.md`.


## 11. First reconstruction code increment — 2026-12-11 15:08 UTC

- Created branch `rebuild/dhikr-group-domain-foundation-2026-12-11` from main SHA `189c471dcf6932bc8c57a896dddc6657093b8651`.
- Opened Draft PR [#123](https://github.com/Mohammedazizhedia/Azkar/pull/123): new `ContentGroupDefinition.kt` and `ContentGroupDefinitionTest.kt` (2 files, 241 additions). Pure additive domain model; no schema, repository, UI or user data changed.
- CI run `48810070199` is queued on exact head `9513de92bca89857a8bca784d8a04820f4906e3d`; tests have not yet been verified.
- Next work is blocked on exact-head CI and a fresh double revision of v1 codec/store migration. No merge or APK build.


## 12. Archive and schema review update — 2026-12-11 15:15 UTC

- Dropbox archive code snapshots are historical, use old package/Room architecture, and remain preserved. Their requirements have been reconciled against current Quran/Prayer/Settings sources.
- Quran reader has page navigation/search/bookmarks/reflections/word meanings/share; actual recitation and licensed tafsir content remain unaccepted, and analytical-card mode/Ayah-to-custom-group export/multi-Ayah selection were not found in the inspected screen.
- Prayer follow-up defaults are inconsistent: model/repository default enabled=true but spec says disabled. Missed reason auto-defaults to DELAY; notification lacks NOT_YET action. Current solar arc is not the requested Fajr-to-Isha prayer arc.
- Schema P0: main v1 rejects `groupOrder` and `occasionTriggers`; #122 adds both under schemaVersion=1. v2 migration must explicitly preserve these fields and support known source variants.
- First additive source file is in Draft PR #123; exact-head CI run #48810070199 remains in progress. No merge or APK build.


## 13. Live GitHub inventory — 2026-12-11 15:15 UTC

- Main SHA remains `189c471dcf6932bc8c57a896dddc6657093b8651`.
- 107 branches; 96 PRs total; 25 open; 71 closed (40 merged, 31 closed without merge). The 103/93 inventory is retained as a historical pre-consolidation snapshot.
- PR #121 latest docs head is the live branch head; no exact-head run found at last check. PR #122 remains failed on exact-head Kotlin CI. PR #123 exact-head CI #48810070199 is still in progress.
- First new Kotlin model/test are in PR #123. No merge, APK build or device test.


## 14. Dropbox archive and V11 exact comparison — 2026-12-11 15:20 UTC

- Repository archive copies for Elmoshaf/Settings/Azan Markdown preserve Dropbox originals and add only one provenance comment.
- Dropbox V11-named JSON is internally V10; GitHub V11 source is newer (last source commit 2026-12-09). Both have 291 records and identical IDs; 126 master texts and 277 by-sheet text entries differ only by Quranic wrapper normalization. No count/source/reliability fields differ. `custom_count` is blank in all records.
- Dropbox V10 XLSX file exists (129,039 bytes, modified 2026-12-07) but binary workbook contents have not been parsed. The user's import failure remains unreproduced.
