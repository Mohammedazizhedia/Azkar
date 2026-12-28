# Azkar Encyclopedia V13 — Active Workspace

## Current baseline
- V13 is the sole active and bundled encyclopedia source.
- Canonical file: `androidApp/src/main/assets/content/azkar-encyclopedia-v13.source.json`.
- Dataset: revision 16, release 13.0.0.
- Source totals: 452 master records, 439 canonical unique adhkar, 29 parent groups, 110 subgroups, 651 source membership references.
- Runtime totals: 439 canonical records, 649 placements, 27 parent groups, 108 subgroup IDs.
- Prayer collection: 24 unique adhkar across 6 subgroups.
- Runtime IDs use `encyclopedia-v13-###`.
- V11 may be imported as a draft for reference, but it is never an active runtime source.

## Content integrity rules
1. Preserve every canonical record, source record, original text, source citation, repetition variant, editorial status, and source membership unless a separately reviewed JSON update explicitly changes it.
2. Keep one canonical payload per dhikr. Represent multiple group/subgroup appearances as references in the many-to-many membership matrix.
3. Never invent a fixed repetition count, virtue, attribution, or devotional timing.
4. Keep open counts open and ijtihadi values separate from source-established values.
5. Resolve duplicate aliases only when the source evidence supports the relationship; preserve alias records and provenance in the JSON.
6. Do not reclassify groups or subgroups without explicit approval.
7. Update all derived totals, audits, indexes, subgroup coverage, and the change ledger in the same JSON revision.

## Future JSON update procedure
1. Start from the latest V13 file on `main` and verify its blob SHA.
2. Keep `update_metadata.dataset_id` equal to `azkar-encyclopedia-v13`.
3. Increment `update_metadata.revision` and update `updated_at`.
4. Keep existing canonical IDs immutable; assign new records the next unused IDs.
5. Update the source matrix and group/subgroup catalogs together. Do not duplicate record payloads inside groups.
6. Add a concise entry to `dataset_changelog` and `v13_workspace.change_ledger`.
7. Run the V13 schema/semantic validator and Android importer regression tests.
8. Commit the validated JSON and related tests/docs to `main`.

## In-app dynamic update
- The Content Management screen accepts a JSON file from device storage.
- The importer validates the matrix and converts the source to a DRAFT package.
- The user reviews record-level editorial states and the content diff before approval.
- An approved or explicitly activated V13 revision remains current after app restart; the bundled seed does not silently replace it.
- This in-app path updates the local encyclopedia without requiring a new APK.
- Remote manifest delivery is not required for the current workflow and remains outside the active scope.

## Release boundaries
- No APK build unless explicitly requested.
- No emulator run unless explicitly requested.
- No new adhkar content unless explicitly requested.
- Keep all work on `main`; update `PROJECT_STATE.md`, `ROADMAP.md`, and `CHANGELOG.md` at each meaningful milestone.
