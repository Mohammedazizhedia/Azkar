# Repository Inventory — 2026-12-11

## Baseline and scope
- Repository: `Mohammedazizhedia/Azkar`
- Immutable baseline: `main@189c471dcf6932bc8c57a896dddc6657093b8651`
- Baseline tree: `25e9d4916c27a84a819a8a7402dc61997893bba1`
- Recursive Git tree returned `truncated=false`.
- Tracked tree entries: **463** total = **343 blobs** and **120 directories**.
- Blob extension counts: **197 Kotlin**, **84 Markdown**, **7 Python**, **8 XML/other configuration classes combined across listed extensions**, plus JSON, YAML, Gradle Kotlin scripts, assets, fonts, and resources. Exact extension counts are retained in this report's inventory note below.
- This is a source-tree inventory, not a claim that every binary asset has been semantically inspected.

## Exact extension inventory
| Extension | Blob count |
|---|---:|
| kt | 197 |
| md | 84 |
| py | 7 |
| yml | 2 |
| kts | 3 |
| xml | 8 |
| json | 7 |
| png | 12 |
| base64 | 8 |
| txt | 6 |
| pro | 1 |
| properties | 1 |
| sh | 2 |
| gitignore | 1 |
| no extension | 4 |
| **Total** | **343** |

## Pull-request inventory checkpoint
- GitHub returned **96 pull requests** in the requested all-states page (up to 100 per page).
- Branch pagination completed: **108 branches** returned (100 on page 1, 8 on page 2). This is the full count returned by the API during this checkpoint.
- The PR and branch inventories are therefore **partial but useful for triage**, not exhaustive.
- The clean rebuild branch is isolated at the source baseline; no feature branch has been merged into it during this inventory.

## High-priority candidate review set

### PR #122 — source consolidation (321 commits ahead of main; compare endpoint reports 64 changed files)
Status: OPEN / DRAFT / UNMERGED. It is a comparison source only; do not merge wholesale.

Observed candidate paths include:
- `MainActivity.kt` — large integration diff (1,469 additions / 598 deletions); highest integration risk.
- `PrayerDashboardScreen.kt` — substantial UI/behavior diff.
- `DailyPlanDashboardScreen.kt` — targeted diff.
- Content contract/import changes: `ContentModels.kt`, `ContentPackageJsonCodec.kt`, `ContentPackageJsonValidator.kt`, `ContentRepository.kt`, `LocalContentPackageStore.kt`, `AdhkarXlsxImporter.kt`, `AzkarEncyclopediaJsonImporter.kt`.
- New domain operations and utilities: `DhikrPlacementOperations.kt`, `IjtihadiCountRuleEngine.kt`, `DailyPlanDhikrTaskIndexes.kt`, `ContentImportUtilities.kt`.
- New screens: `DailyEncyclopediaManagerScreen.kt`, `HijriOccasionsScreen.kt`.
- New presentation mappers/components and corresponding unit tests.
- Multiple new Android tests for persistence and content handling.

Initial disposition: **DEFER pending two-pass review** for every path. PR size/commit count does not imply quality or completeness. No file is approved by this inventory alone.

### PR #123 — Dhikr group domain foundation
- Two commits, two added files: `ContentGroupDefinition.kt` and `ContentGroupDefinitionTest.kt`.
- Status OPEN / DRAFT / UNMERGED.
- Candidate value: durable taxonomy/domain representation and tests.
- Initial disposition: **DEFER pending schema compatibility, domain ownership, importer/exporter, persistence, and UI call-site review**.

### PR #121 — project consolidation/documentation
- 159 commits ahead; broad documentation changes and archive snapshots.
- Contains `docs/REBUILD_BLUEPRINT.md`, `docs/FEATURE_SOURCE_OF_TRUTH.md`, architecture notes, and a large archive proposal.
- It rewrites/truncates several root governance documents and adds historical snapshots. This is a documentation source, not an implementation source.
- Initial disposition: **DEFER**; selectively inspect useful requirements/decisions only. Do not replace the clean-rebuild roadmap or memory with its snapshots.

### PRs #113, #102, #96 — optimization and prayer design documentation
- #113: status/roadmap/handover only.
- #102: prayer card/calendar design specification plus status docs.
- #96: optimization audit and status docs.
- Initial disposition: **DEFER pending provenance/currentness review**, then selectively incorporate validated requirements into canonical docs.

### PR #89 — Daily Plan/prayer integration
- Compare endpoint reports the branch as **diverged** (10 ahead, 2 behind) from current main.
- Changes include Daily Plan scheduler/coordinator/dashboard, MainActivity, prayer automation/accountability, and tests.
- Initial disposition: **DEFER** until the divergence is reconciled and exact-head CI evidence is checked. Do not cherry-pick the branch as a whole.

### PRs #93 and #94 — MainActivity cleanup and unused imports
- #93 removes a large unreachable-composable block from MainActivity.
- #94 removes unused imports across several files.
- Initial disposition: **DEFER** until exact source reachability and exact-head CI are verified; do not treat deletions as automatically safe.

## Initial engineering observations
1. The baseline is a compact but highly concentrated Android application: 197 Kotlin files, with a large root-package UI surface and a substantial MainActivity.
2. The baseline contains unit and Android instrumentation tests; tests must be mapped to behavior and ownership before restructuring.
3. Content, Quran, prayer, Daily Plan, widgets, bubble/curtain, and design-system work all coexist. Migration order must follow dependency boundaries rather than branch chronology.
4. The repository includes bundled fonts, content assets, licenses, and signing-related files. These require provenance/security handling and must not be blindly copied or exposed.
5. Several open PRs are divergent or broad. Exact-head CI and file-level comparison are mandatory.

## Next inventory actions
- Fetch remaining branch-list pages and PR pages until exhausted.
- Build a full branch-to-PR map, classify merged/unmerged/stale/diverged candidates.
- Review #122 and #123 file contents in two passes, beginning with domain/data contracts before UI integration.
- Inspect baseline architecture, Gradle modules, manifest, app identity, version/build, signing configuration, and test commands.
- Expand the ledger with per-file decisions only after source content and call sites are inspected.

## Evidence boundary
This report is based on the GitHub recursive tree and compare/list endpoints observed on 2026-12-11. It does not claim compilation, tests, device acceptance, feature parity, or any migration.

## Architecture map
See [BASELINE_ARCHITECTURE_2026-12-11.md](BASELINE_ARCHITECTURE_2026-12-11.md): one Gradle module `:androidApp`, 8,377-line `MainActivity.kt`, Kotlin/Compose/Glance stack, JDK 17, AGP 8.7.3, Kotlin 2.0.21, compile/target SDK 35, min SDK 26. No HarmonyOS/ArkTS module exists in this baseline.


## Exact-head CI check (2026-12-11)
- PR #122 `482ccab0`: run `48786019437` failed in combined unit-test / Android test compilation / Kotlin compilation / lint step; Debug APK job skipped. Root cause not established from accessible metadata.
- PR #123 `9513de92`: run `48810070199` succeeded for Kotlin/tests/lint and other verification jobs; Debug APK job skipped.
- A passing PR #123 CI does not mean its unintegrated group model is ready for migration. A failing PR #122 integration run blocks its use as a whole-branch source.
