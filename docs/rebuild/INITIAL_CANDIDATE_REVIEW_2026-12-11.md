# Initial Candidate Review — 2026-12-11

Scope: first-pass source inspection of selected high-impact files from PR #122 and PR #123 against immutable `main@189c471dcf6932bc8c57a896dddc6657093b8651`.

**Important:** This is not final approval. Pass B and execution tests are still required. Every candidate below remains DEFER.

## PR #122 — selected data/domain candidates

### 1. SharedPreferencesDhikrPersonalizationRepository.kt
- Baseline blob: `e7ebf7717c2b2c3f579124ee18e6bc1fbcc3466d`
- Candidate blob: `5c4bcea57736982129052d7eedc246de56463061`
- Pass A observation: candidate persists optional `timingNoteAr` in user-only edits and replaces comparator use of `items.indexOf` with indexed stable sorting, avoiding the previous O(n²)-like comparator path.
- Pass B required: verify backward compatibility for existing preference JSON, test timing-note round-trip and clearing semantics, stable ordering for unknown/new IDs, subgroup migration behavior, and all callers.
- Disposition: **DEFER**.

### 2. ContentModels.kt
- Baseline blob: `a0f916f9c93c24216f60677397c2e356e7e761e2`
- Candidate blob: `758d5ce13a3f42b8b34f56d77cba92596c617836`
- Pass A observation: adds `groupOrder` to `ContentPackage` and `occasionTriggers` to `DhikrPlacement`, with basic uniqueness checks for those fields. The declared schema version remains 1.
- Pass B required: confirm JSON codec/validator/schema agreement, null/absent behavior, old package compatibility, package diff/merge semantics, XLSX/JSON import/export preservation, and whether schema v1 can safely accept these additive fields under the strict contract.
- Disposition: **DEFER**.

### 3. ContentPackageJsonValidator.kt
- Baseline blob: `b48e5cf8c20b8b4c8c323ef769a69222e107cb9f`
- Candidate blob: `657a801ee8a488407c0d21deebf069c5d3f146dd`
- Pass A observation: validator permits optional `groupOrder`, accepts `occasionTriggers` on placements, and delegates trigger parsing to the domain parser.
- Pass B required: verify codec symmetry, JSON schema file parity, strict rejection of malformed/null/wrong-type values, round-trip tests, and no regression for existing V1 documents.
- Disposition: **DEFER**.

### 4. AdhkarXlsxImporter.kt
- Baseline blob: `40d0daf2c17e37e0c8f8365662089c70ac3aeb85`
- Candidate blob: `187f2a422637b34b9704e79198001124363af790`
- Pass A observation: diff removes 76 lines and adds 4; exact semantic change has not yet been fully reviewed.
- Pass B required: compare all workbook parsing branches, formulas/ZIP limits, taxonomy mapping, count semantics, duplicate handling, and test fixtures.
- Disposition: **DEFER**.

### 5. AzkarEncyclopediaJsonImporter.kt
- Pass A observation: candidate includes source-format detection and handling for legacy sheet/group data and V11 `master_items`; it adds occasion/timing metadata mapping.
- Pass B required: prove source text and IDs remain unchanged; verify every V11 section, subgroup, repetition token, unknown field, duplicate ID, and optional occasion path against fixtures and the canonical source JSON.
- Disposition: **DEFER**.

### 6. MainActivity.kt
- PR #122 compare: 1,469 additions / 598 deletions in this file.
- Pass A observation: broad navigation, screen, callback, and integration surface; too large to approve as one transfer.
- Pass B required: responsibility map, callback contract, state ownership, route parity, side-effect/threading review, and regression map for every screen/service entry.
- Disposition: **DEFER; decompose into cohesive changes before considering any migration**.

### 7. PrayerDashboardScreen.kt
- PR #122 compare: 121 additions / 141 deletions.
- Pass A observation: substantial screen behavior/layout change; not a simple visual-only transfer based on size.
- Pass B required: preserve prayer calculation, countdown/refresh, location, Qibla, accountability, and expand/collapse behavior; inspect tests and current dedicated prayer branches.
- Disposition: **DEFER**.

### 8. DhikrPlacementOperations.kt
- PR #122 compare identifies a new 97-line domain file and an 88-line test file.
- Pass A content could not be fetched in this review pass; no semantic approval.
- Pass B required: inspect source and tests, verify order operations preserve hidden placements and section/subgroup scope.
- Disposition: **DEFER**.

## PR #123 — durable group taxonomy model

### ContentGroupDefinition.kt + ContentGroupDefinitionTest.kt
- PR contains two new files (117 model/validator lines and 124 test lines).
- Pass A observation: explicit SECTION/SUBGROUP model, source/user origin, stable order, parent validation, unique sibling ordering, and empty-group support. The hierarchy is intentionally limited to two levels.
- Pass B required: establish whether this is the canonical taxonomy owner or overlaps with PR #122's `groupOrder`/placement taxonomy; define serialization, schema migration, persistence, import/export, rename/reorder semantics, and user-defined vs source-defined group lifecycle.
- Test source covers duplicate IDs, missing/wrong parent, duplicate sibling order, and empty groups; tests have not been executed here.
- Disposition: **DEFER**. Promising domain candidate, not yet an integrated feature.

## Other PR-level observations
- PR #121 changes root governance docs substantially and adds snapshots/archive content; selective documentation review only.
- PR #89 is closed and its compare result is diverged from main (10 ahead / 2 behind); it is not a safe branch-level migration source.
- PR #93 removes 249 lines from MainActivity; dead-code reachability and exact-head CI must be verified before accepting deletions.
- PR #94 removes 16 imports across 10 files; low semantic scope, but still requires exact-head compilation and confirmation no generated/qualified references are affected.

## Review outcome
No source candidate is approved in this checkpoint. The next review should resolve the group taxonomy design first, then validate the schema/codec/importer contract as one cohesive data-domain unit before any UI integration is moved.


## Pass B — group/content domain integration review (2026-12-11)

### Cross-model findings
- Baseline V1 `DhikrPlacement` duplicates section/subgroup IDs and Arabic titles on each placement. This cannot represent empty source groups and makes rename consistency depend on updating all member placements.
- PR #122 adds optional `groupOrder: List<String>` to `ContentPackage` and V1 JSON. The schema, codec, and validator were updated together, but keys are opaque strings with no canonical group-definition relation or referential validation. A V1 package can therefore carry an order key that does not identify any group. Candidate `ContentPackageJsonCodecTest` adds round-trip and legacy-absence coverage, but does not close the group-key referential-integrity gap.
- PR #123's `ContentGroupDefinition` supports stable IDs, SECTION/SUBGROUP parent validation, explicit sibling order, and empty groups. Its unit tests are well targeted, but the model is not serialized or persisted. It includes `USER_DEFINED` origin despite its package-taxonomy-only comment.
- Baseline user collections are already separate: `domain/groups/CustomDhikrGroup.kt` and `data/groups/SharedPreferencesCustomDhikrGroupRepository.kt`. They support rename/reorder and retain color/description/timestamps, but require non-empty membership and have no subgroup parent model. This is user-owned data and must not be merged into source package taxonomy.
- PR #122 `DhikrPlacementOperations` preserves placement ID for move and creates a new ID for copy, which is the correct direction for preserving per-placement counter identity. It does not validate destination group definitions because none exist in its current contract.

### Pass B conclusion
**The current PR #122/#123 group work is not safe to integrate as-is.** The two models solve parts of different ownership domains. A canonical source taxonomy plus a separate user-owned group hierarchy is required. The target and migration rules are now recorded in `ADR-RB-002-GROUP-TAXONOMY.md`.

### Updated dispositions
| Candidate | Pass B result | Final disposition |
|---|---|---|
| PR #123 `ContentGroupDefinition.kt` + tests | Domain validation useful; ownership and integration incomplete | **REWORK** |
| PR #122 `ContentPackage.groupOrder` + codec/schema | V1 codec symmetry improved, but opaque keys lack referential integrity | **REWORK** |
| PR #122 `DhikrPlacementOperations.kt` + tests | Stable ID semantics useful; destination validation must use canonical taxonomy | **DEFER / REWORK** |
| Baseline `CustomDhikrGroup` | Valuable legacy user data; non-empty-only flat model is insufficient for target hierarchy | **PRESERVE AS LEGACY INPUT** |

### Other PR #122 candidates
All unrelated PR #122 candidates remain DEFER. This Pass B review does not approve the prayer, calendar, Quran, widget, importer, MainActivity, or personalization changes.


## Importer-specific Pass B findings — PR #122 (2026-12-11)

### `AzkarEncyclopediaJsonImporter.kt`
The PR diff adds support for explicit title fields, timing-note aliases, structured occasion triggers, and explicit ijtihadi count values. It also changes title fallback behavior and removes the previous suggested-count inference.

**Positive, evidence-backed behavior**
- Adds source-field aliases for `whenToSay`, `when_to_say`, `timingNoteAr`, `occasion`, `occasion_ar`, and `timing`.
- Adds structured `occasionTriggers` / `occasion_triggers` parsing on both legacy sheet items and V11 master rows, preserving the trigger object rather than inferring it from prose.
- Stops inventing an ijtihadi count when the source has no explicit custom count. This is safer for source fidelity than assigning 4/7/100 heuristics to a user record.
- Adds tests for explicit title/timing/trigger metadata and explicit ijtihadi values.

**Regression / unresolved risks**
- The baseline derives a useful fallback title from the first clause of the source text (or a source-ID-based label). The PR replaces that fallback with the generic title `ذكر` for records without an explicit title. V11 currently has no populated title field in the inspected source records, so this can make many distinct records share the same generic title. The same issue appears in the XLSX importer fallback.
- `parseExplicitIjtihadiCount` needs focused tests for Arabic number words, compound values, ambiguous phrases, and non-count editorial wording; it must never turn an arbitrary note into an active target.
- Trigger aliases need strict conflict behavior when both aliases are present with different values, and clear null/wrong-type diagnostics.
- Tests are source evidence only; they have not been executed against the candidate head.

**Disposition: REWORK.** Keep explicit source metadata and the no-invented-count correction; restore a useful deterministic title fallback (without modifying source text), add conflict/ambiguity tests, and validate exact V11 fixture parity.

### `AdhkarXlsxImporter.kt`
- Adds a timing/occasion column and preserves its value on each placement. This is useful and source-faithful.
- Changes missing-title fallback from a section-plus-serial label to the generic `ذكر`; this loses useful differentiation for imported rows. Restore a deterministic label based on the source worksheet and serial (or an explicit title if supplied).
- Removes `firstWorksheetPath` and `parseWorksheet` helpers (76 deleted lines overall). The patch does not itself prove all helper behavior is obsolete; verify call sites and compile/test coverage before retaining the deletion.
- Candidate tests now expect explicit ijtihadi values from the workbook rather than the previous suggested defaults. This aligns with the no-inference rule, but test the blank/malformed/Arabic-word cases and preserve exact source wording.

**Disposition: REWORK.** Preserve timing-note support and explicit ijtihadi values; restore useful fallback titles and prove removed helper methods are unreachable through compilation and importer fixtures.

### `ContentPackageJsonCodec.kt`, validator, and V1 schema
- PR #122 updates codec, validator, and JSON Schema together for optional `groupOrder` and `occasionTriggers`; the legacy package without `groupOrder` defaults to an empty list.
- The candidate adds round-trip and duplicate-key tests. These changes improve codec symmetry.
- Remaining issue: `groupOrder` keys are not checked against actual section/subgroup definitions; V1 has no canonical group table. This is the reason for the REWORK decision in ADR-RB-002, not a claim that JSON Schema and codec are wholly unsynchronized.
- Preserve V1 compatibility; the clean rebuild should introduce the explicit taxonomy under a separately versioned V2 contract.

**Disposition: REWORK for groupOrder integration; occasion-trigger additions remain a candidate pending full model/schema/test review.**

### Data-integrity note
The V11 source's existing `custom_count` fields were previously inspected as blank. Therefore, a non-null ijtihadi count must not be manufactured during import. Keep the original source count and source wording untouched, and keep any user-selected target in user-owned personalization storage rather than the canonical source package.

## Exact-head CI evidence update — 2026-12-11

- PR #122 head `482ccab0eae376978a325f9b3904907f127f6571`: workflow run `48786019437` completed **FAILURE**. The failing job was “Verify Kotlin, tests, lint, and Quran source package (no APK)”; its combined unit-test / Android-test-compilation / Kotlin-compilation / lint step failed. The stable Debug keystore verification passed. The Debug APK job was **SKIPPED**. The exact failing diagnostic was not available from the accessible job metadata, so no root cause is asserted.
- PR #123 head `9513de92bca89857a8bca784d8a04820f4906e3d`: workflow run `48810070199` completed **SUCCESS**. Kotlin, tests, lint, Quran package validation, and Debug keystore verification jobs passed; APK job was **SKIPPED**.
- PR #123's green CI proves its two added domain files compile/test on that head; it does not resolve the missing schema/persistence integration and mixed ownership identified in ADR-RB-002.
- PR #122 remains a failed integration candidate and must not be used as a branch-level migration source until the failure is diagnosed and fixed.

### Root-cause localization for PR #122 CI failure
The failed job log is now available. Both `:androidApp:compileDebugKotlin` and `:androidApp:compileReleaseKotlin` fail at `MainActivity.kt:4557:5`, on the `ModalBottomSheet(...)` call inside `AppearanceSheet`. Kotlin emits an `e:` diagnostic that the Material API is experimental. The function is declared `@Composable private fun AppearanceSheet` without a local `@OptIn(ExperimentalMaterial3Api::class)` annotation in the inspected region. This is the concrete compile blocker to address on the source candidate before any selective migration. The CI job did not proceed to a successful full verification; do not infer unrelated test/lint outcomes from the aggregate failure.
