# V1 Content Contract Audit — 2026-12-11

**Scope:** Baseline content/domain/import/export and user-group persistence surfaces.  
**Baseline:** `main@189c471dcf6932bc8c57a896dddc6657093b8651`  
**Target:** `rebuild/clean-application-2026-12-11`  
**Status:** Source inspection complete for the files listed below; no code changed and no tests executed.

## Files inspected

| File | Baseline blob SHA | Role |
|---|---|---|
| `ContentModels.kt` | `a0f916f9c93c24216f60677397c2e356e7e761e2` | V1 domain models and constructor invariants |
| `ContentPackageJsonCodec.kt` | `9c8cb1b85b17491ecefd3dc4d91ed9051a354dfe` | V1 JSON decode/encode |
| `ContentPackageJsonValidator.kt` | `b48e5cf8c20b8b4c8c323ef769a69222e107cb9f` | Runtime structural validator |
| `CONTENT_SCHEMA_V1.schema.json` | `472a94c314f18010cd1a466dd405a7868c995eb9` | Published V1 JSON Schema |
| `AzkarEncyclopediaJsonImporter.kt` | `3d797c14f9730816fb2286db9d1e909329d7e86d` | Legacy encyclopedia JSON to V1 draft |
| `AdhkarXlsxImporter.kt` | `40d0daf2c17e37e0c8f8365662089c70ac3aeb85` | Bounded XLSX ingestion |
| `DhikrExporter.kt` | `7f6424d822ceaa7dddc5463ff802c7d6460e4167` | Selected-record export formats |
| `CustomDhikrGroup.kt` | `<see baseline tree; content reviewed>` | User-owned custom group domain |
| `SharedPreferencesCustomDhikrGroupRepository.kt` | `d0eead2158fbd06053c78e41d1cc44eac20767a6` | Legacy user-group persistence |
| `SharedPreferencesDhikrPersonalizationRepository.kt` | `e7ebf7717c2b2c3f579124ee18e6bc1fbcc3466d` | Per-Dhikr edits and per-scope order |

## Confirmed V1 contract behavior

1. `ContentPackage` requires the current schema version, nonblank content version, unique canonical Dhikr IDs, unique placement IDs, and valid placement-to-Dhikr references.
2. A V1 placement stores `sectionId/sectionTitleAr` and `subgroupId/subgroupTitleAr` inline. Model construction requires a section title when a section ID exists and a section plus subgroup title when a subgroup ID exists.
3. The V1 JSON validator rejects unknown fields at object boundaries, validates identifiers/enums/counts, and enforces fixed-count/default/options rules. It does not build a canonical taxonomy graph or enforce consistency of repeated section/subgroup IDs and titles across all placements.
4. The V1 codec serializes nullable metadata explicitly as JSON null and decodes through the runtime validator. V1 must remain a separately supported decoder/encoder after V2 is introduced.
5. The V1 JSON Schema and Kotlin validator are separate implementations. Their parity is a test requirement; source inspection alone does not establish parity.

## Confirmed user-owned persistence behavior

- Custom groups are stored in SharedPreferences file `azkar_custom_groups`, key `custom_dhikr_groups_v1`.
- Persisted group fields: `id`, `name`, `dhikrIds`, `createdAt`, `updatedAt`, `description`, and `colorHex`.
- Repository supports load, upsert, reorder (requires an exact permutation of all current IDs), and delete. It rejects duplicate IDs on read and duplicate names on upsert.
- Legacy custom groups are a distinct user-owned data set; do not fold them into the source taxonomy package.
- Personalization is stored separately in `azkar_dhikr_personalization`: per-Dhikr edit JSON under `edit_<id>`, order under `order_<categoryId>`. Subgroup order can inherit a legacy parent order via the `::subgroup::` marker, then persist independently.
- The personalization order merge deliberately replaces only slots occupied by the reordered subset; hidden/out-of-subset IDs retain their slots. This behavior needs dedicated migration and drag/drop regression tests.
- No preference-key rename, destructive migration, or user-data rewrite is approved.

## Import/export surface observations

- The encyclopedia JSON importer accepts at least two legacy source shapes: the older `title/total/sheets` form and the V11-style `master_items/total_unique_items/by_sheet` form. It creates a V1 draft package and derives stable IDs/taxonomy metadata while retaining source text and provenance.
- The XLSX importer is a custom bounded ZIP/XML reader (archive/uncompressed size, entry, row, column, dense-cell and cell-length limits); it rejects formula evaluation and macros, reads cached values, supports multiple workbook layouts, and has special handling for consolidated/category sheets.
- These importers are ingestion adapters, not substitutes for the canonical package codec/validator. V2 migration must preserve their source identifiers, sheet/row locators, exact source wording, count metadata, and placement identity.
- `DhikrExporter` exports selected display records. Its JSON branch builds a CSV representation and re-imports it as a new draft package; it is therefore not a lossless round-trip of a full source package (canonical IDs, full provenance, source taxonomy definitions, and package batch identity are not represented by the selected-record export model). Keep this distinction explicit: selected-record export and full content-package backup are different product contracts.
- The XLSX importer deduplicates canonical Dhikr by body while retaining placements. The full duplicate/conflicting-metadata behavior still needs targeted fixture review before accepting any candidate rewrite.

## V2 design implications / required gates

1. Preserve strict V1 decode/encode unchanged; add explicit schema-version dispatch rather than mutating V1 semantics.
2. Introduce canonical source groups and placement `groupId` only in V2; validate unique IDs, parent type/existence, sibling order, and placement foreign keys in both JSON Schema and Kotlin runtime validation.
3. Add deterministic V1-to-V2 migration diagnostics for repeated IDs with inconsistent titles/parents, title-only groups, and unknown legacy order keys.
4. Migrate user groups and personalization separately, with idempotent markers, readback verification, and rollback. Never overwrite progress or per-Dhikr edits during content refresh.
5. Define two export contracts: selected-record interchange (may be intentionally reduced) and full-fidelity package backup/restore (must preserve package identity, taxonomy, provenance, and all source fields).
6. Add golden fixtures from actual V1 packages, plus synthetic positive and negative V2 fixtures. Verify schema/runtime validator parity and codec round trips.
7. Exercise custom-group empty-state, reorder-subset, rename, move, delete, restart persistence, corrupt-preference recovery, and old-key migration.

## Review disposition

- V1 models/codec/schema/validator: **PRESERVE AS V1 COMPATIBILITY SURFACE; ADD V2 BESIDE THEM**.
- Custom group SharedPreferences repository: **PRESERVE AS LEGACY USER-DATA INPUT; MIGRATE NON-DESTRUCTIVELY ONLY AFTER TARGET STORE TESTS**.
- Personalization repository: **PRESERVE DATA AND KEY SHAPES; MIGRATION/ORDER BEHAVIOR REQUIRES TESTS**.
- JSON/XLSX importers: **REWORK ONLY WHERE CANDIDATE DIFFS REGRESS SOURCE LABELS OR METADATA; RETAIN BOUNDED PARSING AND SOURCE PROVENANCE**.
- Selected-record exporter: **DO NOT LABEL AS FULL PACKAGE BACKUP; SPECIFY A SEPARATE LOSSLESS BACKUP CONTRACT**.

## Evidence boundary

This is a static source review of the exact baseline blobs listed above. No Gradle task, Kotlin test, Android instrumentation test, schema validator, build, APK, or device test was run in this batch. No application source was changed.
