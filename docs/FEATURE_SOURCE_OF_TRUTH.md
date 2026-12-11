# Azkar — Feature Source of Truth & Double-Revision Register

**Audit checkpoint:** 2026-12-11 14:35 UTC  
**Repository:** `Mohammedazizhedia/Azkar`  
**Product baseline:** `main` at `189c471dcf6932bc8c57a896dddc6657093b8651`  
**Integration candidate:** Draft PR [#122](https://github.com/Mohammedazizhedia/Azkar/pull/122), head `482ccab0eae376978a325f9b3904907f127f6571`  
**Documentation/archive candidate:** Draft PR [#121](https://github.com/Mohammedazizhedia/Azkar/pull/121). Its pre-refresh head `edba40cdc1efaefcdaaf7951019aacab20ad6e9b` passed run #48785883630; the source-of-truth register and subsequent documentation updates were added afterward and require a new exact-head CI check. Always resolve the live PR head before relying on its status.

> This register is the navigation and provenance index, not permission to merge. `main` remains the currently integrated product baseline. PR #122 is a proposed candidate only: its exact current head fails Kotlin compilation and has unresolved data-integrity blockers. PR #121 is a proposed documentation/archive layer only and is not yet merged.

## 1. Live repository snapshot

| Item | Observed value |
|---|---|
| Default branch | `main` |
| Main commit | `189c471dcf6932bc8c57a896dddc6657093b8651` |
| MainActivity on main | 8,377 lines |
| Main production Kotlin files | 113 |
| Main test-source files (JVM + Android instrumentation) | 84 |
| PR #122 candidate MainActivity | 9,248 lines |
| PR #122 candidate production Kotlin files | 133 |
| PR #122 candidate test-source files | 99 |
| PR #122 changed files | 64 (+5,021 / -910) |
| Branch inventory | 106 branches (100 on page 1, 6 on page 2) |
| Pull requests | 95 total; 24 open at this checkpoint |
| Archive status | 9 historical status snapshots are reported byte-identical by blob SHA in PR #121; no branch or source file is deleted |

The pre-consolidation branch inventory in the archive is intentionally a historical 103-branch / 93-PR snapshot. It must not be described as the live inventory.

## 2. Authority rules — which copy to use

1. **Integrated behavior:** start from the current `main` tree and its exact commit SHA. This is the only currently integrated product baseline.
2. **Proposed improvements:** use a PR branch only after checking its live head SHA, base SHA, complete changed-file list, exact-head CI, review comments, dependencies and affected call sites.
3. **Candidate is not canonical:** a newer commit timestamp, branch name, PR title, successful older workflow, or Draft PR does not make its code the latest accepted implementation.
4. **Superseded work:** use archived snapshots and retained branch SHAs to recover missing requirements or behavior, not as a direct coding base. Port only reviewed deltas onto the current baseline.
5. **Per-file authority:** record the canonical path, source ref/SHA, related PR/commit, tests, CI run and remaining acceptance. A feature may have different source authorities for UI, domain, persistence, content and tests.
6. **No destructive cleanup during recovery:** retain old files, branches and source packages until final application acceptance, update/install continuity and target-device validation, followed by explicit user approval.

## 3. Core feature map

The paths below are the primary navigation points found in the current main tree. This is a map of ownership, not a claim that every feature is complete.

| Feature/workstream | Current integrated source on `main` | Newer candidate or historical source | Current truth / next gate |
|---|---|---|---|
| Dhikr runtime, counters and presentation | `MainActivity.kt`, `DhikrTextPresentation.kt`, `DhikrCompletionUndo.kt`, `DhikrVisibilityHistoryDialog.kt` | PR #103 and #122 add manager/domain work | Core runtime exists. Preserve placement IDs, progress, targets, favorites, notes, ordering, visibility history and undo. |
| Dhikr groups and personalization | `data/groups/SharedPreferencesCustomDhikrGroupRepository.kt`, `data/user/SharedPreferencesDhikrPersonalizationRepository.kt`, `domain/groups/CustomDhikrGroup.kt` | PR #103/#122; PR #97 tests; PR #106 order-scope extraction | Candidate adds independent subgroup ordering and tests. Empty group definitions and Move-vs-Copy identity are not yet safe/complete. |
| Encyclopedia / V11 import | `assets/content/azkar-encyclopedia-v11.source.json`; `domain/content/AdhkarXlsxImporter.kt`, `AdhkarCsvImporter.kt`, `AzkarEncyclopediaJsonImporter.kt`, `ContentPackageJsonCodec.kt`, `ContentPackageJsonValidator.kt`, `LocalContentPackageStore.kt` | PR #103/#122; import fixes #16–#19/#34; #92 cleanup ported into #122 | V11 source baseline is 288 canonical records / 347 placements / 25 sections; raw source retains 291 records. Real Android SAF import remains unaccepted. Do not delete XLSX support without call-site proof. |
| Encyclopedia management and occasions | Current main has the core content/domain foundation; route-integrated `DailyEncyclopediaManagerScreen.kt` and `HijriOccasionsScreen.kt` are in PR #122, not main | PR #98 is ancestor/overlap; #103–109 and #122 are the selected candidate line | Partial UI only: search/filter and personal-field edits; membership matrix/drag order exists, but explicit safe Move/Copy and full independent group/subgroup lifecycle remain open. Occasion-to-plan insertion must require user confirmation. |
| Daily Plan / Dhikr sessions | `DailyPlanDashboardScreen.kt`, `DailyPlanAlarmScheduler.kt`, `DailyPlanClosureCoordinator.kt`, `DailyPlanClosureStore.kt`, `DailyPlanSpecialDateStore.kt`, `domain/dailyplan/DailyPlanEngine.kt` | Merged #73/#78/#89; PR #101 indexing; #122 consolidation | Core plan, Hijri integration and unified Dhikr session navigation are integrated. Reminder delivery, visibility/undo, reports and device acceptance remain open. |
| Hijri calendar / occasions | `IslamicCalendarDialog.kt`, `domain/calendar/IslamicCalendarEngine.kt`, `data/calendar/IslamicCalendarPreferencesStore.kt` | Occasion engine/screens and tests in PR #122; spec in PR #102 | Calendar/occasion foundations exist. Verify offset, month/date navigation and occasion linkage; do not silently add tasks to the Daily Plan. |
| Prayer dashboard / calculations | `PrayerDashboardScreen.kt`, `PrayerAutomation.kt`, `domain/widget/PrayerTimeCalculator.kt`, `domain/widget/ArabicDashboardDate.kt`, `data/widget/SharedPreferencesPrayerDashboardRepository.kt` | PR #99/#110/#111/#112 chain is represented in PR #122; design-only PR #102 | Existing calculation, timetable, countdown, accountability and adjustment settings must be preserved. Visual redesign is not implemented by PR #102. Candidate resolver/header extraction is structural only. |
| Adhan / prayer reminders | `AdhanPlaybackService.kt`, `PrayerAutomation.kt`, prayer repositories and scheduler tests | PR #122 carries selected prayer source changes | Source exists; reboot, timezone/DST, Doze/OEM battery, permission, audio focus/URI and actual alarm delivery need separate acceptance. |
| Qibla and saved locations | `domain/widget/QiblaBearingCalculator.kt`, `domain/widget/SavedPrayerLocation.kt`, `data/widget/SharedPreferencesPrayerLocationsRepository.kt` | Relevant tests and location changes in current main history | Keep calculation and saved-location state independent from the prayer visual redesign. |
| Quran / Mushaf reader | `QuranReaderScreen.kt`, `QuranDownloadCenterDialog.kt`, `quranws/QuranWsHafsTextSource.kt`, `quranws/QuranWsPageSurface.kt` | Merged #67/#69/#72/#83/#85; PR #95 IO optimization in #122; `quran-content` is a separate content/publication branch | Reader and signed catalog foundations exist. Validate catalog fetch/signature, package download/install/rollback and offline/device behavior. Do not treat QVP validation as proof that QVP is the active reader source. |
| Quran persistence / offline packages | `data/quran/QuranOfflinePackageRepository.kt`, `QuranReaderLibraryStore.kt`, `QuranDownloadCenterRepository.kt`, `QuranPackageDownloadWorker.kt`, `data/quranws/*` | PR #95 is included in #122 | Preserve bookmarks, reading position, reflections and installed packages. Candidate IO change requires exact-head CI. |
| In-app bubble / Chain of Bubbles | `DhikrFloatingBubbleOverlay.kt`, `ChainOfBubblesOverlay.kt`, `domain/experience/BubbleDhikrSelector.kt` | Merged #77/#87 and related fixes | Feature implementation is already on main. Do not rebuild from old #71/#75/#76 branches. Remaining work is lifecycle, gesture conflicts, reading, accessibility and device acceptance. |
| Outside-app bubble | `OutsideAppDhikrBubbleService.kt`, `domain/experience/OutsideAppBubbleActivationPolicy.kt` | Merged #52/#87 and later fixes | Overlay source is integrated. Validate permission revocation, service recreation, reboot, OEM background limits and TalkBack. |
| Side curtain / ordering | MainActivity navigation/curtain integration and `data/user/SharedPreferencesDhikrPersonalizationRepository.kt` | Merged #88; earlier #47/#51/#56/#57/#81 are historical or superseded | Current main already includes the synchronized curtain work. Recheck persisted ordering and drag/drop behavior before changing it. |
| Widgets / Widget Studio | `AzkarWidget.kt`, `AzkarWidgetReceiver.kt`, `WidgetStudioScreen.kt`, `WidgetTemplateCanvasRenderer.kt`, `WidgetTemplateCatalog.kt`, `WidgetRefreshWorker.kt`, `data/widget/*` | `docs/WIDGET_STUDIO_SPEC.md`; PR #119 tracking | Studio and Glance foundations exist. Multiple-instance isolation, resize/reboot, actions, refresh and phone/tablet acceptance remain open. |
| Settings / visual system | `MainActivity.kt`, `domain/settings/AppSettings.kt`, `data/settings/SharedPreferencesSettingsRepository.kt`, `presentation/theme/ColorContrast.kt` | PR #121 preserves decisions; #7/#6 track visual system and Settings Studio | Many appearance controls live inside MainActivity; do not assume there is a separate settings screen/module. Map every control to persisted state and tests before refactoring. |
| Android architecture / MainActivity | `MainActivity.kt` plus extracted feature/domain/data files | Safety backup branch; PR #103–109 and #122 | Backup is preserved at `docs/safety/MainActivity.pre-decomposition-2026-12-11.kt` (blob `58999d0a3148d4fda4ce81b0861454546bde9916`). Current main is 8,377 lines; candidate #122 is 9,248 lines. Extraction is not complete. |
| Native HarmonyOS | No native ArkTS/ArkUI module in this repository tree | Issue #118 | Not implemented. Android-on-Harmony compatibility is not native HarmonyOS parity. |

## 4. Current candidate status and blockers

### PR #122 — source integration candidate

- Live head at this audit: `482ccab0eae376978a325f9b3904907f127f6571`; base: `main` at `189c471dcf6932bc8c57a896dddc6657093b8651`.
- Changed 64 files; 5,021 additions / 910 deletions.
- Exact-head Actions run #48786019437: stable Debug signing verification passed; APK build was skipped; Kotlin/test/lint job **failed**. The failing compile reports an experimental Material API use at `MainActivity.kt:4557`. The corresponding current-main `AppearanceSheet` has `@OptIn(ExperimentalMaterial3Api::class)`; the candidate version lacks that annotation. Confirm and fix on the candidate, then rerun CI on the new exact head.
- P0 data blockers from the PR review conversation (corrected against the retained 2026-12-10 user-decision roadmap):
  1. Move-vs-Copy membership save can assign a new placement ID and drop the old one, detaching user progress from the moved Dhikr.
  2. Imported source status `موثوق/verified` is mapped directly to internal `EditorialStatus.VERIFIED`; source assertion must remain provenance and must not replace human review.
  3. Empty custom groups/subgroups are derived from placements and may not survive reload without independent stable group definitions, parent metadata and order.
  4. Copy must initialize the new placement with an independent snapshot of the source placement's current effective count, as explicitly approved in the 2026-12-10 encyclopedia roadmap. This rule is not a blocker; verify the snapshot is persisted atomically and remains independent.
- Further acceptance gaps: manager UI is partial; the membership matrix includes drag/drop ordering, but its current save path still does not preserve placement identity for a Move; empty group/subgroup definitions are not independently persisted; repository/UI round-trip acceptance is missing; CI does not equal device acceptance.
- Do not merge this candidate while any of these blockers remain.

### PR #121 — documentation/archive candidate

- New reconstruction controls added after the initial register: [`docs/REBUILD_BLUEPRINT.md`](REBUILD_BLUEPRINT.md) defines the file-by-file rebuild method, architecture boundaries, performance/energy acceptance and safety gates; [`docs/rebuild/FILE_LEDGER.md`](rebuild/FILE_LEDGER.md) records per-file source decisions and the initial Dhikr identity/data-integrity queue.
- Exact-head run #48800507434 passed for head `214a22e1d71f5419734ddeabce65ac4700b1c810`; it does **not** validate the two later documentation commits. Recheck live head and CI.
- Base: `main` at `189c471dcf6932bc8c57a896dddc6657093b8651`. The pre-refresh head `edba40cdc1efaefcdaaf7951019aacab20ad6e9b` passed run #48785883630, but subsequent documentation changes require a fresh exact-head run.
- Exact-head run #48785883630: Kotlin/tests/lint and stable Debug keystore verification succeeded; APK job skipped. This validates its documentation branch build boundary, not application acceptance.
- Preserves nine historical state snapshots and a branch retention inventory; no source files or branches are deleted.
- Its status documents were stale relative to the latest PR #122 head and its failed CI at this checkpoint. Update the current SHA/checkpoint and blocker status before treating the docs candidate as the active handover.

## 5. Dependency and supersession rules

- PRs #103–109 are a stacked MainActivity extraction chain; review as one dependency line, not independent merges.
- PRs #99/#110/#111/#112 are a stacked prayer refresh/resolver/header chain; preserve the midnight/date mismatch guard.
- PR #98 overlaps with and is superseded by the #103 content-management line; do not merge both.
- PR #100 is the divergent prayer countdown alternative; the #99 chain is the selected candidate path.
- PRs #92–94 were individually reviewed for unreachable helpers/composables/imports and their safe changes were ported into #122. Keep their refs as provenance until #122 is accepted.
- PRs #91/#96/#102/#113 are documentation sources consolidated by #121; keep their refs until #121 is accepted.
- Bubble/curtain work already integrated by #52/#77/#87/#88 must not be reimplemented from closed or stale branches.
- Quran content/publication branch `quran-content` is separate from Android source integration; do not merge it into the app branch as ordinary Kotlin source.

## 6. Mandatory double-revision before every task

**Pass 1 — current project revision**
1. Read this register, current `PROJECT_STATE.md`, `ROADMAP.md`, `HANDOVER.md` and relevant decisions.
2. Read live GitHub main SHA and exact feature-owning PR/branch heads.
3. Inspect the current implementation, persistence contracts, call sites, tests and full changed-file list.
4. Record the exact files that are current and the exact files the task is allowed to touch.

**Pass 2 — archive revision**
1. Search the retained archive, historical snapshots and relevant branch/PR SHAs for newer or unique implementation details.
2. Compare per-file diffs and feature behavior, not just filenames or timestamps.
3. Recover any missing requirement, migration rule, test or user decision into the current task baseline.
4. Explicitly mark each older source as: retained reference, superseded by exact SHA, still unique/useful, or unresolved.

**Task gate**
- Do not start implementation until both passes agree on the source baseline and the feature's unresolved acceptance criteria.
- If the two passes disagree, stop coding and reconcile first.
- After a task, update this register with changed paths, source SHA, tests, exact-head CI run, remaining risks and acceptance status.
- Before the next task, repeat both passes; previous review is not a permanent exemption.

## 7. Archive policy

- Archive is a read-only reference library with source provenance: original branch/ref, commit SHA, PR, date, reason retained and any successor.
- Keep original branch refs during development and acceptance. Do not delete historical files or branches as a cleanup shortcut.
- Archive exact source only when needed to preserve a unique implementation or decision that is not otherwise recoverable from Git history.
- Delete archive material or branches only after final application acceptance, data migration/backup and install-update checks, target-device signoff, and explicit user approval.


## 8. Controlled reconstruction is now the selected execution method

- Master blueprint: [docs/REBUILD_BLUEPRINT.md](REBUILD_BLUEPRINT.md).
- Per-file evidence ledger: [docs/rebuild/FILE_LEDGER.md](rebuild/FILE_LEDGER.md).
- This is a controlled reconstruction from verified current and historical sources, not a blank rewrite and not permission to bulk-port PR #122.
- First proposed work unit is REBUILD-001 (Dhikr identity, placements, counters and group hierarchy). It remains gated on a fresh double revision and recorded acceptance contract.
- No application source file has been changed by this reconstruction setup; only documentation was added on the documentation candidate branch.


## 9. Reconstruction blueprint and first file audit

- Selected method and architecture/performance gates: [REBUILD_BLUEPRINT.md](REBUILD_BLUEPRINT.md).
- Per-file evidence and acceptance ledger: [rebuild/FILE_LEDGER.md](rebuild/FILE_LEDGER.md).
- REBUILD-001 is blocked pending full archive comparison. The 2026-12-10 roadmap confirms Copy must snapshot the source placement's effective count; do not reset a copy to the original default.
- Candidate #122 already contains useful drag-and-drop and O(n log n) stable sorting work, but its UI-level Move currently creates a new placement ID and empty group/subgroup definitions are not independently durable. Reuse only after the data contract and repository/UI tests are corrected.


## 10. Double-revision findings — Dhikr and import ancestry (2026-12-11)

- Correction: `refactor/dhikr-order-scope-utility-2026-12-11` and `refactor/content-import-utilities-2026-12-11` are ancestors of PR #122, not later alternatives. PR #122 is 31 commits ahead of the first and 35 commits ahead of the second. The #122 candidate is their more advanced integration, subject to its compile failure and data-integrity blockers.
- The retained V11 audit ledger `docs/content/verification/V11_HADITH_AUDIT_LEDGER.md` explicitly labels itself DRAFT / NOT RELIGIOUSLY VERIFIED. It inventories 291 raw records, 288 retained after exclusions, and states that source `reliability` labels such as «موثوق» are claims requiring independent verification.
- Current main and PR #122 candidate both still map «موثوق» / «verified» directly to `EditorialStatus.VERIFIED` in JSON and XLSX importers. This violates the V11 audit policy and can activate imported repetition counts. Track as P0; split source claims/provenance from editorial review state before accepting imported packages.
- Current main's XLSX importer has hardening from `fix/xlsx-import-fail-closed-2026-12-08` (same importer blob SHA as main): strict header detection, bounded ZIP/XML/worksheet processing, formula rejection and secure XML parsing. Preserve it; do not replace it with an older branch version. The #122 candidate adds useful matrix/count tests, which should be ported selectively after review.
- Detailed evidence, blob SHAs and REBUILD-001 acceptance criteria: [docs/rebuild/FILE_LEDGER.md](rebuild/FILE_LEDGER.md).


## 11. Daily Plan and Hijri — source reconciliation

- Main already contains the core DailyPlan engine, closure coordinator/store, special-date store, IslamicCalendar engine/preferences/dialog and their tests. The 2026-12-10 integration branch has identical checked core source blobs; do not duplicate these.
- PR #122 adds the `DailyPlanDhikrTaskIndexes` precomputation and tests, avoiding repeated full-list filtering for each row. Retain after exact-head CI and regression validation.
- Historical session-visibility branch regresses task-specific prayer navigation by changing a prayer-name callback to a parameterless callback. Keep the richer mainline callback.
- Detailed gates: `docs/rebuild/FILE_LEDGER.md`, REBUILD-003.

## 12. Prayer dashboard — source reconciliation

- PR #122 includes countdown tick isolation, 15-second refresh policy, `PrayerTimesResolver` and `PrayerExpandableHeader` extraction with corresponding tests. Standalone source PRs #99–112 had passing exact-head checks in the previous workstream inventory; #122 still fails Kotlin compilation elsewhere and is not validated as an integrated candidate.
- PR #102 is design documentation only; the newly created prayer redesign branch remains at the main SHA and has no implementation. Do not mark the new visual design complete.
- Detailed gates: `docs/rebuild/FILE_LEDGER.md`, REBUILD-004.

## 13. Quran and offline packages — source reconciliation

- Main and #122 contain the Madinah page installer, download worker, page store and Quran.ws page/text adapters. Metadata integrity fix is already integrated in `QuranOfflinePackage.kt`.
- #122 includes PR #95's background IO for package load/install/remove and page inventory; the standalone PR #95 exact-head run passed. Integrated #122 still requires its own CI and device validation.
- Preserve package signatures/checksums, page 1/604 validation, offline behavior, source/licensing and page/text mapping. Catalog signing-key rotation is a separate controlled security operation, not an automatic port.
- Detailed gates: `docs/rebuild/FILE_LEDGER.md`, REBUILD-005.

## 14. Bubbles, curtain, widgets and visual system

- Bubbles and side-curtain preferences/services are already present in main; historical palette/reading-speed/curtain branches are references, not automatic newer sources. Lifecycle, permission, gesture and OEM acceptance remains open. See REBUILD-006.
- Widget Studio is more complete than the old spec claimed: Glance widget, app-linked counter actions, per-instance settings, 24 fixed templates, independent content library (500-item cap), prayer/calendar/Qibla/accountability elements and 15-minute best-effort refresh are present. User-created unlimited templates, import/export, image backgrounds, arbitrary actions, responsive resize and HarmonyOS-native widget support are not accepted. The stale widget spec was reconciled. See REBUILD-007.
- Global/home appearance settings and offline Arabic font families are present; the home editor has preview/cancel/apply and per-card reset. IBM Plex Sans Arabic is already bundled. Full design-token coverage, global adhkar font-weight/width controls, WCAG contrast and full screen redesign remain open. See REBUILD-008.
- No `.ets`/`.arkts`/ArkUI module exists in main; native HarmonyOS remains a separate platform workstream. See REBUILD-009.


## 15. Security, backup and sync — source gap

- Current source has no SQLCipher, AES-GCM, Android Keystore/HUKS, Argon2id, app lock, WebDAV/Nextcloud or Cloudflare Worker sync implementation. User-owned settings/counters/notes/groups are in ordinary SharedPreferences/JSON stores.
- AndroidManifest currently has `allowBackup=true`; no explicit data-extraction/backup rules were found. Review potential inclusion of plaintext preferences/files before production. Do not change backup behavior without migration and restore plan.
- Design-only proposal: `docs/rebuild/DATA_SECURITY_SYNC_PROPOSAL.md`. No key material, encryption or backup policy was changed.

## 16. Localization and platform language

- Current resources contain only `values/strings.xml` with app name/widget description; no English resource set or locale configuration exists. MainActivity forces RTL globally. Device-language following and LTR English UI are not implemented.
- Detailed gap and acceptance: REBUILD-012 in `docs/rebuild/FILE_LEDGER.md`.


## 17. First reconstruction code increment

- Draft PR [#123](https://github.com/Mohammedazizhedia/Azkar/pull/123) adds a new pure domain model `ContentGroupDefinition.kt` and JVM tests. It is additive and based on main SHA `189c471dcf6932bc8c57a896dddc6657093b8651`.
- It models durable empty SECTION/SUBGROUP definitions and validates parent/order constraints. It is not wired to schema v1, persistence or UI and does not yet solve empty-group persistence.
- Exact-head CI run `48810070199` is queued for head `9513de92bca89857a8bca784d8a04820f4906e3d`; do not mark accepted until it completes.


## 18. Archive reconciliation and schema compatibility

- Dropbox archive code bundles are historical and use different package/Room architectures. Preserve them as requirement evidence; do not transplant old Quran/Prayer/Settings code wholesale.
- Current Quran reader already has page navigation, search, bookmarks, reflections, word-meaning UI and share cards; tafsir/recitation packages are not installed/accepted, read-aloud is a notice, and the second analytical-card mode / Ayah-to-custom-group export / multi-Ayah selection were not found in the inspected reader. These remain archive requirements.
- Prayer accountability supports outcomes, missed reasons, makeup, rawatib/night counts and day/week/month/year analytics. Follow-up default enablement is inconsistent between model/repository and spec; missed reason currently defaults to DELAY; notification has no NOT_YET quick action. The current solar arc is not the requested Fajr-to-Isha prayer arc.
- Critical schema finding: current main strict v1 schema rejects `groupOrder` and `occasionTriggers`; #122 candidate adds them while still declaring schemaVersion 1. Do not merge that expansion unchanged. A versioned v2 migration must preserve all candidate fields and current-main v1 data.
- First new domain increment: Draft PR #123 adds `ContentGroupDefinition.kt` and tests. It is additive only and not yet persisted or wired. Exact-head CI is pending.
- Full evidence and file-level decisions: `docs/rebuild/FILE_LEDGER.md`; proposed contracts: `docs/rebuild/DHIKR_DATA_CONTRACT_V2_PROPOSAL.md` and `docs/rebuild/DATA_SECURITY_SYNC_PROPOSAL.md`.


## 19. Dropbox archive and V11 provenance reconciliation

- Dropbox Elmoshaf, Settings and Azan Markdown originals were checked against `docs/archive/dropbox/AZKAR`; repository copies preserve all original lines and add only a provenance comment.
- Dropbox file named `موسوعة_الأذكار_الشاملة_V11.json` internally identifies as V10 and was last modified 2026-12-07. GitHub `azkar-encyclopedia-v11.source.json` internally identifies as V11 and was updated 2026-12-09.
- Both sources have 291 master records and identical IDs; all custom_count values are blank. Their only differences are Quranic quote wrapper normalization in 126 master records and 277 by-sheet projections. Other fields are unchanged.
- Reliability labels in source are claims, not editorial grades. Keep V11 DRAFT / NOT RELIGIOUSLY VERIFIED status and fix the importer promotion bug before accepting new imports.
