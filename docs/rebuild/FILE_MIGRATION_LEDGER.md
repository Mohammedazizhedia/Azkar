# File and Feature Migration Ledger

Updated: 2026-12-11 (Egypt time)  
Baseline: `main@189c471dcf6932bc8c57a896dddc6657093b8651`  
Target: `rebuild/clean-application-2026-12-11`

This ledger is the sole owner of file-level migration dispositions. Empty rows are intentional until evidence is collected.

| Candidate/path | Origin ref | Baseline comparison | Pass A technical review | Pass B integration review | Disposition | Evidence / notes |
|---|---|---|---|---|---|---|
| PR #123 `ContentGroupDefinition.kt` + tests | PR #123 | Compared with baseline user-group model and PR #122 placement taxonomy | Stable two-level model; empty groups and parent validation | Not serialized/persisted; mixed source/user ownership; separate user groups already exist | REWORK | ADR-RB-002; no code migrated |

## Disposition definitions
- **ACCEPT** — correct, current, compatible, tested sufficiently for the planned batch.
- **REWORK** — behavior is valuable but implementation must be reconstructed/refactored.
- **REJECT** — obsolete, duplicate, unsafe, broken, or superseded with evidence.
- **DEFER** — insufficient evidence, unresolved dependency, or external acceptance pending.

## Review record requirements
Every entry must include:
- Exact source and baseline commit references.
- Relevant diff or content evidence.
- Call sites, dependencies, schema/data implications.
- Test/CI evidence and known gaps.
- Reviewer A conclusion and Reviewer B conclusion.
- Final disposition and migration commit, if accepted.

No silent bulk transfers. No destructive cleanup during this ledger's active review.

## Initial review queue (2026-12-11)

| Candidate | Source | Pass A | Pass B | Disposition |
|---|---|---|---|---|
| `SharedPreferencesDhikrPersonalizationRepository.kt` | PR #122 | Timing-note persistence and stable O(n log n) sorting observed | Preference compatibility, tests, ordering edge cases pending | DEFER |
| `ContentModels.kt` | PR #122 | Adds group order and occasion triggers; schema version remains 1 | Codec/schema/merge/import/export compatibility pending | DEFER |
| `ContentPackageJsonValidator.kt` | PR #122 | Optional groupOrder and occasionTriggers accepted | Strict malformed input and codec symmetry pending | DEFER |
| `AdhkarXlsxImporter.kt` | PR #122 | Timing-note import and explicit-count handling added; 76 lines removed | Generic fallback title regresses; removed helper reachability and fixtures unverified | REWORK | Restore differentiated fallback; verify deleted helpers |
| `AzkarEncyclopediaJsonImporter.kt` | PR #122 | Explicit titles/timing/triggers; no invented ijtihadi default | Generic title fallback regresses; alias conflicts/count parsing tests pending | REWORK | Preserve useful fallback titles and exact source data |
| `MainActivity.kt` | PR #122 | Very large integration diff (1469 additions / 598 deletions) | Responsibility, routes, state, side effects and parity pending | DEFER |
| `PrayerDashboardScreen.kt` | PR #122 | Substantial behavior/layout diff | Prayer calculations and interaction parity pending | DEFER |
| `DhikrPlacementOperations.kt` | PR #122 | Move preserves placement ID; copy generates new placement ID | Destination group existence/parent integrity not enforced | DEFER / REWORK | ADR-RB-002 |
| `ContentGroupDefinition.kt` + tests | PR #123 | Two-level taxonomy validator and empty groups supported | Pass B found mixed ownership and missing serialization/persistence integration | REWORK | ADR-RB-002 |
| MainActivity dead-code deletion | PR #93 | 249-line deletion identified | Reachability proof and exact-head CI pending | DEFER |
| Unused-import cleanup | PR #94 | 16 import deletions across 10 files | Exact-head compile/CI pending | DEFER |

Detailed findings: [INITIAL_CANDIDATE_REVIEW_2026-12-11.md](INITIAL_CANDIDATE_REVIEW_2026-12-11.md).


## Pass B decision update (2026-12-11)

- Canonical target: source taxonomy is package-owned; user collections are a separate user-owned hierarchy. See `ADR-RB-002-GROUP-TAXONOMY.md`.
- PR #123 group model: **REWORK** (useful validation concepts, but remove mixed ownership and integrate with versioned source taxonomy).
- PR #122 opaque `groupOrder`: **REWORK** (retain only as a V1 migration input when keys can be mapped unambiguously).
- PR #122 placement operations: **DEFER / REWORK** (stable placement identity is valuable; destination taxonomy validation is missing).
- Existing custom-group storage: **PRESERVE AS LEGACY INPUT**; no destructive preference migration.
- No application code has been migrated or changed.


Importer review details: `INITIAL_CANDIDATE_REVIEW_2026-12-11.md` (Importer-specific Pass B section).

## V1 contract audit update (2026-12-11)

See `CONTENT_V1_CONTRACT_AUDIT_2026-12-11.md` for exact baseline blob SHAs and findings.

| Candidate/path | Origin ref | Pass A technical review | Pass B integration review | Disposition | Evidence / notes |
|---|---|---|---|---|---|
| `ContentModels.kt`, `ContentPackageJsonCodec.kt`, `ContentPackageJsonValidator.kt`, V1 schema | baseline `main@189c471d` | V1 invariants and strict field/count validation inspected | V2 must be additive; preserve V1 decode/encode and add schema-version dispatch plus validator parity | PRESERVE V1 / ADD V2 | Static review only; no tests run |
| `SharedPreferencesCustomDhikrGroupRepository.kt` | baseline `main@189c471d` | Legacy key, fields, validation, reorder/delete behavior inspected | Separate user-owned data; empty groups/hierarchy need non-destructive migration and readback | PRESERVE AS LEGACY INPUT | No preference mutation |
| `SharedPreferencesDhikrPersonalizationRepository.kt` | baseline `main@189c471d` | Edit/order keys and subset-order merge inspected | Preserve edit JSON and scoped order; migration must be idempotent and retain hidden/out-of-subset positions | PRESERVE AS LEGACY INPUT / REWORK TARGET | Call-site and fixture coverage pending |
| `DhikrExporter.kt` | baseline `main@189c471d` | JSON selected-record export rebuilds through CSV importer | Not a lossless package backup; define distinct full-fidelity backup/restore | REWORK CONTRACT | No runtime change |
| `AzkarEncyclopediaJsonImporter.kt`, `AdhkarXlsxImporter.kt` | baseline `main@189c471d` | Source formats and bounded XLSX parser inspected | Preserve source wording/locators; duplicate-body metadata and candidate fallback behavior need fixture review | DEFER / REWORK CANDIDATE DIFFS | Static review only |


## Executed migration — 2026-12-11

| Candidate/path | Origin ref | Baseline comparison | Pass A technical review | Pass B integration review | Disposition | Evidence / notes |
|---|---|---|---|---|---|---|
| V1 content domain: `ContentModels.kt`, `ContentPackageJsonCodec.kt`, `ContentPackageJsonValidator.kt` and pure tests | Immutable baseline `main@189c471dcf6932bc8c57a896dddc6657093b8651` | Direct file move; package names and schema V1 semantics retained; Android app references remain package-compatible | Pure Kotlin domain models plus JSON codec/validator; `org.json` dependency isolated in JVM module; model/validator tests moved with implementation | Android app depends on `:core-domain`; V11 importer integration test remains in app module; no persistence keys, assets or user data touched | MIGRATED — CI PENDING | Commit `d8a78eced7e73c3f3b952bccebf734ccaf02bdf0`; PR #124; run `48831295922` queued/in progress at checkpoint. Final acceptance requires green exact-head CI. |


## Executed migration — prayer domain extraction (2026-12-11)

| Candidate/path | Origin ref | Pass A technical review | Pass B integration review | Disposition | Evidence / notes |
|---|---|---|---|---|---|
| `PrayerAccountability.kt`, `PrayerDhikrBundle.kt`, `PrayerDashboardData.kt` and corresponding unit tests | Immutable baseline `main@189c471dcf6932bc8c57a896dddc6657093b8651` | Pure Kotlin/JVM domain models and deterministic rules; dependencies are JDK `java.time` plus the same-package `PrayerName` type; no Android/Compose imports | Kept package names and public type names; moved `PrayerName` with its dashboard model so Android call sites remain source-compatible through the app's `:core-domain` dependency; tests moved with implementation | MIGRATED — EXACT-HEAD CI PENDING | Commit `4310b781d65226ef489c15168a5fed45bf048f2b`; six paths moved (three production, three tests). |
| `PrayerTimeCalculator.kt`, `QiblaBearingCalculator.kt` and corresponding unit tests | Immutable baseline `main@189c471dcf6932bc8c57a896dddc6657093b8651` | Deterministic calculations use Kotlin math and domain-owned prayer/time/coordinate models only | No algorithm or calculation constants changed; test fixtures retained; Android UI and location acquisition remain app-layer concerns | MIGRATED — EXACT-HEAD CI PENDING | Commit `685b152e2d83f88f4f09c0c5a0b0d3e2f3a5974a`; four paths moved (two production, two tests). |
| `ArabicDashboardDate.kt` and unit test | Immutable baseline `main@189c471dcf6932bc8c57a896dddc6657093b8651` | Pure date/locale formatting using JDK `java.time` chronology and `Locale` | Package and API retained; no Android UI dependency introduced | MIGRATED — EXACT-HEAD CI PENDING | Commit `ca1e76d7700e97007a31618d0b5dda5c0f3d8666`; two paths moved (one production, one test). |

All moves are source-preserving Git renames. No prayer rules, calculation methods, source wording, persistence keys, user records, app identity, version/build, or signing settings were changed. Exact-head CI and app integration remain mandatory before acceptance.


## Executed migration — saved location and widget contracts (2026-12-11)

| Candidate/path | Origin ref | Pass A technical review | Pass B integration review | Disposition | Evidence / notes |
|---|---|---|---|---|---|
| `SavedPrayerLocation.kt` | Immutable baseline `main@189c471dcf6932bc8c57a896dddc6657093b8651` | Platform-neutral value object; validates nonblank name, finite/ranged coordinates and IANA time-zone ID | Kept same package/API; added constructor boundary tests; Android location lookup and persistence remain app-owned | MIGRATED — EXACT-HEAD CI PENDING | Commit `821f6c82362ef03bf81bebc68a270a4d55a0a5bf`; one production source moved and one focused test added. |
| `DashboardWidgetConfig.kt`, `WidgetContentItem.kt` and existing unit tests | Immutable baseline `main@189c471dcf6932bc8c57a896dddc6657093b8651` | Pure configuration/content contracts and validation; no Android framework imports | Preserved IDs, element ordering, bounds and exact user-entered body text; AppWidget providers/rendering/scheduling and repository implementations stay Android-owned | MIGRATED — EXACT-HEAD CI PENDING | Commit `91e37c7322882aadcb348f249dc92e9753a50f92`; two production and two test sources moved. |

Current `:core-domain` tree: 18 production Kotlin files and 18 Kotlin test files. File count is not feature-completion or quality percentage. No user data, persistence keys, Android runtime behavior or app identity was changed.


## Executed migration — counter/session/visibility and content policies (2026-12-11)

| Source group | Technical/integration review | Disposition | Evidence |
|---|---|---|---|
| Counter progress/repetition rules, counter analytics, Islamic calendar engine, focus-session state/summary, smart suggestion engine, reversible visibility history | Pure Kotlin/JVM; standard `java.time`/collections only; same-package contracts retained; tests moved with production | MIGRATED — exact-head CI pending | Commit `8f16a04fd66420cebe22f60dc3fc87900636b6ef`; 7 production + 7 test files. |
| Bubble experience preferences/reducer, source-backed bubble selector, outside-app activation policy | Pure Kotlin state/policy; no Android window/service dependency in moved contracts; tests moved with implementation | MIGRATED — exact-head CI pending | Commit `5a0c362de1d7c3f379bd23954a2c61c32ff574b6`; 3 production + 4 test files. |
| Content import-format detection, integrity report, package diff/merger, strict UTF-8 decoder | Pure JVM contracts/utilities using JDK charset/security APIs; importer adapters and asset access remain app-side | MIGRATED — exact-head CI pending | Commit `3b49ae5fa3ece03eea0f09b049e5b2900e59371b`; 4 production + 3 pure tests. `ContentPackageMergerTest` and `ContentIntegrityReportTest` intentionally remain in Android tests because they exercise Android-layer importer adapters and V11 asset integration while consuming the extracted core API. |

Latest module inventory after these batches: 32 production Kotlin files and 32 Kotlin test files. No business rules, persisted user state, package identity, or content contract was intentionally changed.


## Executed migration — latest prayer dashboard implementation (2026-12-11)

| Source group | Origin | Technical/integration review | Disposition | Evidence |
|---|---|---|---|---|
| `PrayerDashboardScreen.kt` | Latest reviewed stacked PR chain #99 → #110 → #111 → #112 | One-second countdown isolated; parent refresh aligned to 15-second boundaries; midnight/date mismatch guard retained; nullable-coordinate smart-cast fix from rebuild reapplied | MIGRATED — exact-head CI passed; device acceptance pending | Commit `9f138d38dd8833725ad833798fcc8557f6f99b03`; source diff 124 additions / 140 deletions |
| `PrayerTimesResolver.kt`, `PrayerExpandableHeader.kt` | PR #112 head | Extracted pure time-resolution adapter and reusable expandable section header; package/API compatibility retained | MIGRATED — exact-head CI passed | Commit `9f138d38dd8833725ad833798fcc8557f6f99b03` |
| `PrayerDashboardRefreshPolicyTest.kt` | PR #110 policy | Covers aligned 15-second refresh boundaries and minimum-delay guard | ADDED — exact-head CI passed | Commit `9f138d38dd8833725ad833798fcc8557f6f99b03` |

Exact-head Actions run `48841446040`: Kotlin/tests/lint/Quran-source validation passed; stable Debug-keystore verification passed; Debug APK job skipped. No APK produced. No prayer settings repository, persisted preference keys, calculation rules, or stored settings were intentionally modified. Device-level behavior parity remains pending.


## Quran ayah contracts — selective domain migration (2026-12-11)
- Moved `QuranAyahReflection.kt` and `QuranWordMeaning.kt` with their existing JVM unit tests into `:core-domain`.
- Both production/test pairs were SHA-identical to immutable `main@189c471dcf6932bc8c57a896dddc6657093b8651` before transfer; package names and APIs remain unchanged.
- Kept `SharedPreferencesQuranAyahReflectionRepository`, Android reader/rendering, and persistence untouched in `:androidApp`.
- No Quran text, translation, license metadata, bookmarks, reflections, settings, or user data were changed.
- Exact-head CI is required before accepting the migration; no APK or Release artifact is produced.

| `QuranAyahReflection.kt`, `QuranWordMeaning.kt` and their existing unit tests | Immutable baseline `main@189c471dcf6932bc8c57a896dddc6657093b8651` (SHA-identical on rebuild before move) | Pure Kotlin/JVM value models, validation, exact-ayah offset matching, gesture resolution and share attribution; tests exercise bounds, exact text offsets and caption attribution | Kept package/API unchanged; SharedPreferences repository, reader UI, rendering and Android persistence remain app-owned | MIGRATED — exact-head CI pending | Prepared as source-preserving moves; no Quran text, license metadata, user reflections, bookmarks or settings changed. |


## Quran offline package model and validation tests (2026-12-11)
- Moved `QuranOfflinePackage.kt` and its existing `QuranOfflinePackageTest.kt` into `:core-domain` without content changes; both source files were SHA-identical to immutable `main` before transfer.
- The package contract now sits beside the already-migrated Quran package manifest/ayah models and Quran word-meaning/share contracts. It validates full 114-surah/6,236-ayah distribution, all 604 Madinah pages, 30 Juz, 240 Hizb quarters, exact word offsets, Tajweed ranges and licensed translation coverage.
- Android Quran package installation/storage, readers, renderers and persisted user settings remain in `:androidApp`; no installed Quran data or user state was modified.
- Exact-head CI for this additional migration is pending; no APK or Release artifact is produced.

| `QuranOfflinePackage.kt` and `QuranOfflinePackageTest.kt` | Immutable baseline `main@189c471dcf6932bc8c57a896dddc6657093b8651` (SHA-identical on rebuild before move) | Pure Kotlin offline-corpus validation and existing regression suite for canonical distribution, page/Juz/Hizb coverage, Tajweed, exact word spans, and translation/share attribution | Package install/storage, reader UI, rendering, persisted settings remain Android-owned | MIGRATED — exact-head CI pending | Source-preserving move; no offline package or user data changed. |


## Azkar count rules and Hijri occasion domain migration (2026-12-11)

| Source group | Origin | Technical/integration review | Disposition | Evidence |
|---|---|---|---|---|
| Ijtihadi count rule engine + 13 unit tests | PR #103 head 810cdc0c17d3d1bbddc9a94e7254c6b64accde97 | Pure Kotlin/JVM; precedence is placement override > most-specific matching rule > explicit legacy source-file ijtihadi count > source count; matching uses immutable source count; disabled rules ignored; conflicting equal-scope rules rejected. No Android imports. | MIGRATED to core-domain; app persistence/UI remain Android-owned. | Source copied from reviewed latest PR; exact-head CI pending. |
| Hijri occasion matcher/resolver + tests | PR #103 head 810cdc0c17d3d1bbddc9a94e7254c6b64accde97 | Pure Kotlin/JVM; explicit structured triggers only (no free-text guessing); uses existing IslamicCalendarEngine and content trigger contracts; bounded 1..366 day window and -2..+2 offset. | MIGRATED to core-domain; Android occasion screen and preferences remain app-owned. | Source copied from reviewed latest PR; exact-head CI pending. |

Current prepared core-domain inventory: 39 production Kotlin files + 38 Kotlin test files. This is a file count, not a feature-completion percentage. No user records, repetition progress, personalization keys, app identity, version, signing configuration, or APK outputs were changed.


## Hijri trigger dependency repair (2026-12-11)
- Exact-head CI run `48854930233` exposed unresolved `HijriOccasionTrigger` / `HijriOccasionTriggerType` references in the newly migrated matcher; the source contract was still in Android's content-domain package in PR #103.
- Added the source-backed `HijriOccasionTrigger.kt` contract to `:core-domain` with package/API and JSON behavior preserved. This completes the direct compile dependency for the matcher; rerun exact-head CI before marking the batch accepted.
- Prepared inventory is now 40 production Kotlin files + 38 Kotlin test files. The failed CI remains a failed validation until a new run passes; no APK was built and main remains unchanged.


## Hijri occasion compile integration repair — 2026-12-11

- Exact-head run `48856758079` passed stable Debug-keystore verification and both Quran source-package validation steps, but failed at `:core-domain:compileKotlin`.
- Compiler findings: `DhikrPlacement.occasionTriggers` was missing from the migrated V1 model/codec/strict validator/schema; `IslamicCalendarEngine.dayFor` was missing although the occurrence resolver calls it.
- The source PR #103 contains both API additions. Repair is limited to additive optional trigger metadata and a pure date resolver; no persisted user progress or preference keys are involved.
- Added regression coverage for structured weekday trigger validation and day resolution with Hijri offset. Exact-head CI must pass before this batch is accepted.
- Existing `groupOrder` remains excluded pending V2 taxonomy decision; PR #123 remains REWORK. No group hierarchy or user-group persistence is being migrated in this repair.


## Exact-head verification and V1 contract follow-up — 2026-12-11

| Candidate/path | Source | Pass A | Pass B | Disposition | Evidence |
|---|---|---|---|---|---|
| Hijri occasion trigger integration repair | e60e4602645d7646543b468fca13f2a69c94ae8c | Model/codec/strict validator/schema and dayFor API restored additively | Exact-head Android unit tests, test compilation, Debug/Release Kotlin compilation, Debug/Release Lint, Quran source-package validation and stable Debug certificate verification all passed | VERIFIED — CI PASS | Run 48858276681; APK job skipped; no APK/Release output |
| V1 codec round-trip and null-schema parity | 9ff34003229dcd597b07ba2aabc271e606d5f9da | Adds structured-trigger encode/decode equality test; schema now permits null where validator/codec already treat null as empty | Exact-head CI not yet run; no promotion to active rebuild branch until CI result | STAGING — CI PENDING | Staging branch work/content-v1-codec-contract-2026-12-11 |

The successful run validates only commit e60e460; it does not validate the follow-up staging commit. No application data, preference keys, package identity, version, signing configuration, or main branch were changed.


## Dhikr placement domain hardening — staging review (2026-12-11)

| Candidate/path | Origin | Pass A | Pass B | Disposition | Evidence |
|---|---|---|---|---|---|
| ContentGroupDefinition.kt + tests | Reworked from PR #123 concepts | Source-only two-level taxonomy; empty groups; stable IDs; unique sibling order; subgroup parent must be a section; mixed USER_DEFINED origin removed | Not serialized as V2 package taxonomy yet; exact-head tests pending | STAGING / CI PENDING | work/dhikr-placement-domain-2026-12-11 |
| DhikrPlacementOperations.kt + tests | Reworked from PR #103 implementation | Move preserves placement identity and repetition; copy creates new placement ID; destination IDs resolved against taxonomy; stable renumber by stored position | User progress remains outside placement; no UI or persistence adapter changed; exact-head tests pending | STAGING / CI PENDING | work/dhikr-placement-domain-2026-12-11 |

No changes to custom_dhikr_groups_v1, azkar_custom_groups, personalization keys, user records, app UI, or main. Do not promote until exact-head CI succeeds and user-owned hierarchy migration is separately specified.


## User-owned hierarchical group model and storage adapter — staging review (2026-12-11)

| Candidate/path | Origin | Pass A | Pass B | Disposition | Evidence |
|---|---|---|---|---|---|
| UserDhikrGroupTree.kt + tests | New domain model, legacy CustomDhikrGroup mapping | Separate user-owned hierarchy; empty groups; stable IDs; parent validation; membership operations; deterministic ordering | V1 model remains unchanged; duplicate legacy names preserved; exact-head CI pending | STAGING / CI PENDING | work/dhikr-placement-domain-2026-12-11 |
| UserDhikrGroupJsonCodec.kt + tests | New V2 persistence contract | Strict schema version, required fields, unknown-field rejection, round-trip coverage | JSON contract tests pending exact-head CI | STAGING / CI PENDING | work/dhikr-placement-domain-2026-12-11 |
| SharedPreferencesUserDhikrGroupRepository.kt + Android tests | New Android adapter | V2 canonical key; V1 read compatibility; atomic V2 + flattened V1 projection; corrupt V2 fails closed | Device data untouched; no DI/UI call sites yet; real-device backup/read-only migration review pending | STAGING / CI PENDING | work/dhikr-placement-domain-2026-12-11 |

V1 storage key custom_dhikr_groups_v1 and preference file azkar_custom_groups are preserved. The adapter has not been deployed or run against the user's device data. No destructive migration or preference clearing is authorized.


## User-owned group downgrade conflict guard — 2026-12-11
| Candidate | Pass A | Pass B | Disposition | Evidence |
|---|---|---|---|---|
| SharedPreferencesUserDhikrGroupRepository + Android tests | SHA-256 fingerprint is computed from exact UTF-8 V1 projection bytes; fingerprint, V1 and V2 are committed atomically. V2 is decoded before compatibility validation so malformed canonical JSON remains a codec error. | If V1 is absent/changed or fingerprint is absent, loading fails closed and preserves both payloads. No automatic V1/V2 winner selection; no device data touched. | IMPLEMENTED — exact-head CI pending | Added tests for changed V1, missing fingerprint, unchanged projection and corrupt V2. Pre-change exact-head CI: run 48862715096 passed; APK job skipped. |

The fingerprint is a conflict detector, not a merge mechanism. Explicit recovery/reconciliation is still required before any rollout to device data.


## Management command facade — 2026-12-11
| Candidate | Pass A | Pass B | Disposition | Evidence |
|---|---|---|---|---|
| UserDhikrGroupManagementController | Pure Kotlin facade; all mutations delegate to existing validated domain operations and repository save; no Android/Compose dependency. | Tests cover persisted hierarchy, stable IDs/membership, reorder, reparent, explicit subtree deletion and rejected-command no-save behavior. | IMPLEMENTED — exact-head CI pending | New core-domain source and test files. UI integration deliberately deferred until both V1 call sites are migrated together. |


## MainActivity user-group UI audit — 2026-12-11
| Area | Existing V1 callsites | Risk / required disposition |
|---|---|---|
| Batch selection and custom-group editor | V1 load, reorder, upsert, delete; member order is edited in the dialog | Must consume the V2 tree/controller; subgroup selection must resolve stable dhikr IDs. |
| Settings group management | V1 load, reorder, upsert, delete; name/description/color/member editing | Must become hierarchy-aware and use the same V2 controller/state source. |
| Cross-screen storage | Both current state owners instantiate SharedPreferencesCustomDhikrGroupRepository independently | Do not migrate one path alone; V2 fingerprint intentionally fails closed if a legacy V1 writer changes the compatibility projection. |

Exact-head controller CI run 48878583446 passed. No device preferences have been inspected or changed. No APK/Release, merge, or main update.


## V2 hierarchical selection contract — 2026-12-11
| Source | Pass A | Pass B | Disposition |
|---|---|---|---|
| UserDhikrGroupTreeSelection.kt + tests | Root selection resolves root plus direct subgroup membership; subgroup selection resolves only itself; stable IDs deduplicated; empty groups supported | Four focused JVM tests added; exact-head CI pending | IMPLEMENTED — awaiting exact-head CI and UI integration |


## Hierarchical group selection — exact-head CI verified (2026-12-12)
| Candidate | Pass A | Pass B | Disposition | Evidence |
|---|---|---|---|---|
| UserDhikrGroupTreeSelection.kt + tests | Root includes own and direct subgroup members; subgroup is scoped; stable IDs deduplicated; empty groups valid | Four unit tests passed on exact branch head; MainActivity integration remains outstanding | DOMAIN CONTRACT VERIFIED — UI NOT INTEGRATED | CI run 48889416568 on cfac882e614f1b144397ea96d50ddb51fdfa1f26 |

No device data/preferences were accessed or changed. Both V1 UI paths remain active; no V2 UI write is authorized until coordinated conversion.

 
## Quran download and prayer UI audit — 2026-12-12

| Area | Pass A technical audit | Pass B integration/runtime audit | Disposition |
|---|---|---|---|
| Signed Quran catalog v1.2 | Catalog branch contains catalog JSON, detached signature and SHA-256; entries are Tanzil Hafs Uthmani v1.1 and Quran.ws Madinah Hafs data-v0.7.0 | Download Center dialog is opened by QuranReaderScreen and schedules category-specific WorkManager workers. Device download/install/offline read not tested. | SOURCE + WIRING VERIFIED; DEVICE ACCEPTANCE PENDING |
| Primary Quran text download | Worker verifies signed catalog entry, exact size, SHA-256 and package manifest before install | Unmetered-only is default; HTTP redirects are disabled; failure UI does not surface detailed worker output. Actual user failure cause not established. | REWORK / ADD DIAGNOSTICS + TESTS |
| Prayer dashboard | Pure time resolver and countdown logic retained; parent refresh 15-second aligned, child countdown one-second, date mismatch guard | Current branch screen is a logic/refresh improvement, not the requested full visible redesign; device screenshot acceptance pending. | MIGRATED LOGIC; VISUAL REDESIGN DEFERRED |
| V2 user-group UI | One canonical V2 manager and tree-based read-only selection in MainActivity; no V1 repository/selection references remain | Exact-head CI run 48954485235 passed; device preference migration not run. | CODE + CI VERIFIED; DEVICE ACCEPTANCE PENDING |

No device preferences or Quran packages were accessed or changed. No main merge or Release build.

 
## Quran clean-install vs update-in-place observation — 2026-12-12

| Scenario | User-reported result | Interpretation | Required follow-up |
|---|---|---|---|
| Update existing app in place | Quran packages did not download | Possible stale WorkManager unique work, persisted failure/queued state, package metadata/path migration or storage state | Reproduce while preserving app data; inspect scheduler and state migration |
| Delete app and clean install | Both Quran packages downloaded | Catalog and download path can succeed in a clean-install state on this device | Verify package install/offline read and compare clean vs upgraded persisted state |

This is user-reported evidence, not a confirmed root-cause diagnosis. Do not ask the user to uninstall again; preserve user data during further tests.

## Quran update-path remediation note (2026-12-12)

The Quran Download Center previously treated ENQUEUED and BLOCKED WorkManager work as active and offered only cancellation, while repository enqueue used ExistingWorkPolicy.KEEP. This can strand an update-preserved queued request and prevent a fresh request. The new explicit restart path treats only RUNNING as active and uses REPLACE when the user explicitly restarts a queued/blocked request. Unit tests cover the state classification. This is a mitigation based on static evidence; exact-head CI and update-over-existing device reproduction remain required. No app data was read or changed.

## Quran retry correction and prayer UI pass (2026-12-12)

The initial CI run identified a missing import for the queued-work state classifier. The import was added. Review then narrowed REPLACE to the explicit restartWaitingWork path; default enqueue remains KEEP to avoid replacing an active download after repeated taps. PrayerCountdownCard visual density was reduced without moving business logic. These changes are pending latest-head CI and device acceptance.


## Shared prayer timetable resolver consolidation — 2026-12-12

- Exact-head CI run [48961441113](https://github.com/Mohammedazizhedia/Azkar/actions/runs/48961441113) passed on commit `aae23295cc7182cf20e78b07e4257d8452204ed4`: Kotlin/unit tests, Android test compilation, Kotlin compilation, Lint, Quran source-package validation, stable Debug signing verification, APK identity/version/certificate verification, and Debug APK artifact upload all succeeded.
- The Settings → Prayer preview in `MainActivity.kt` independently duplicated manual/calculated schedule construction even though `PrayerDashboardScreen` already uses `prayerTimesFor`.
- Replaced the duplicate branch with the shared `prayerTimesFor(config, date)` adapter. Added `PrayerTimesResolverTest` coverage for manual schedules and calculated schedules with minute adjustments.
- Code commits: `48e1ceba7d3af2b96c12770dd8715c3af2616275` and `d4c8928c31f71af9ce3470c50b8cc949f59fad95`. New exact-head CI is required; these commits are not yet validated.
- This is a targeted deduplication only. Prayer settings UI extraction, complete prayer feature inventory/provenance comparison, alarms/adhan/qibla acceptance and visual redesign remain outstanding. No stored settings, calculation rules, user data, app identity, VERSION, BUILD_NUMBER or signing key were changed.


## Prayer automation domain extraction — 2026-12-12

- Source reviewed against `main@189c471dcf6932bc8c57a896dddc6657093b8651`; `PrayerAutomation.kt` blob `e5b4ca83328fe44bbd5b94ce982b59bb85b5602b` is unchanged on the rebuild branch at `214470ded35d2a51710030324741c5326461c316`.
- Moved pure Kotlin prayer-automation rules and value models (`IqamaReminderMode`, `IqamaReminderSetting`, `PrayerAutomationPreferences`, iqama-eligible prayer list, and deferred-follow-up predicates) into `:core-domain` under `domain/prayer`.
- Moved the existing pure JVM model/rule tests with them. Kept `PrayerAutomationRepository`, SharedPreferences key migration/serialization, AlarmManager scheduling, receivers, notifications, and Do Not Disturb operations in `:androidApp` because they require Android platform APIs or persistence.
- Updated the prayer dashboard and repository instrumentation test imports. No preference keys, serialized values, defaults, alarm actions, app identity, version, signing identity, or user data are changed.
- Migration commit: `3db1cf0325bad48627f3bffa6f5935669db51d46`.
- The successful no-APK quality job in workflow #2765 is for parent commit `214470ded35d2a51710030324741c5326461c316`, not this migration commit; exact-head validation remains open.
- No APK build was included in this migration commit.

## Exact-head prayer automation validation — 2026-12-12

- Workflow [#2766](https://github.com/Mohammedazizhedia/Azkar/actions/runs/48966646355) completed successfully on migration commit `3db1cf0325bad48627f3bffa6f5935669db51d46`. Kotlin/unit tests, Android test compilation, Kotlin compilation, Lint, Quran source-package validation, and stable Debug signing verification passed. This run also produced `azkar-debug-apk-2766` (29,771,215 bytes), signed with the pinned Debug certificate. It is an older code checkpoint, not the latest branch head.
- Workflow [#2769](https://github.com/Mohammedazizhedia/Azkar/actions/runs/48966859177) completed successfully on current branch head `8597a44c875860e75e3f00ac5fae4f8c023d2f38`. Kotlin/unit tests, Android test compilation, Kotlin compilation, Lint, Quran source-package validation, and stable Debug-keystore verification passed. APK job was skipped as intended by the manual-only build policy.
- The current head therefore validates the prayer automation extraction and the subsequent APK-policy/governance changes. No current-head APK was requested or produced.
- Prayer settings UI remains embedded in `SettingsDialog` in `MainActivity.kt`; extraction is not yet implemented. Before extraction, map state ownership, time-zone clock lifecycle, resolver errors, repository reload behavior, navigation callbacks, and the Widget Studio/Prayer Dashboard entry points. Keep stored preference keys and data unchanged.
- No device-level prayer or Quran update-in-place acceptance is implied by CI. PR #124 remains Draft/open; `main@189c471dcf6932bc8c57a896dddc6657093b8651` is unchanged.



## Daily Plan V1 → V2 migration audit — 2026-12-13

| Candidate | Pass A technical review | Pass B data/integration review | Disposition | Evidence / notes |
|---|---|---|---|---|
| Legacy `DailyPlanTask` / `DailyPlanStore` → V2 `PlanItem` / rule bundle | V1 date-keyed JSON includes grouped Dhikr membership and member completion, prayer identity/subtask, Quran target types and separate visited-page progress, reminders, priority, day offset and metadata | Current V2 `PlanItem` cannot represent all legacy fields; rule store is definitions-only and separate from progress/closure stores | **BLOCKED — EXTEND V2 CONTRACT FIRST** | `docs/rebuild/DAILY_PLAN_V1_V2_MIGRATION_GAP_2026-12-13.md`. No user-device data accessed; no migration or destructive mutation. |

Migration acceptance requires typed payload parity, golden fixtures for all legacy task kinds, dry-run diagnostics, date-by-date progress parity, idempotent journaled writes, exact readback and unchanged immutable closure snapshots. Keep V1 raw values for rollback until explicit acceptance.


## Daily Plan typed compatibility payload slice — 2026-12-13

| Component | Change | Safety boundary | Validation |
|---|---|---|---|
| V2 `PlanItem` | Optional `LegacyDailyPlanTaskPayload` added for V1 task metadata | Definition completion remains reset to zero; no counter ownership transfer | Domain tests authored; exact-head CI pending |
| V2 rule codec | Optional metadata JSON round-trip | Existing schema-v1 payloads without the field remain readable | Exact-head CI pending |
| Quran progress contract | Separate `LegacyQuranPageProgress` value type | Date-scoped visited pages are not folded into recurring rules | Domain validation tests authored |

Still not migrated: legacy date-keyed task records, date-keyed Quran progress maps, raw V1 backup/journal, closure snapshots. No device data accessed or changed.


## 2026-12-24 — Verified dead-code cleanup scope

- `MainActivity.kt`: removed private `Header`, `BottomBar`, `NavigationItem`, `StatisticsDialog`, `HomeDashboardTile` and `HomeQuickAction` only after confirming their definitions had no live call sites. Removed `CounterAnalytics` and `DateTimeFormatter` imports left unused by that cleanup.
- Whole-file cleanup is still DEFER: the current ledger identifies historical archive material, legacy daily-plan migration payloads/mappers and tests, plus prior deferred candidates whose runtime/build/fixture reachability is not fully proven. No entire file was deleted in this pass.
