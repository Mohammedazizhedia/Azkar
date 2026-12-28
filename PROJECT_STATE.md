# Project State — 2026-12-28

## Source of truth
- Repository: `Mohammedazizhedia/Azkar`
- Active branch: `main`
- This file, `ROADMAP.md`, and `CHANGELOG.md` describe the current project state. Older encyclopedia paths and compatibility work are retired.

## Adhkar encyclopedia — V13 only
- Sole bundled source: `androidApp/src/main/assets/content/azkar-encyclopedia-v13.source.json`.
- Dataset revision: 16.
- Source totals: 452 master records, 439 canonical unique adhkar, 29 parent groups, 110 subgroups, 651 source membership references.
- Runtime import totals: 439 canonical records, 649 placements, 27 parent groups, 108 subgroup IDs.
- Prayer runtime collection: 24 unique adhkar across 6 subgroups.
- The source JSON retains all 452 master records, 439 canonical records, record text, source evidence, repetition metadata, group memberships, subgroup memberships, aliases, and editorial states. Revision 16 only cleans obsolete version-lineage labels and update metadata.
- Runtime IDs now use the independent `encyclopedia-v13-###` namespace. No previous-version ID migration is required or planned.
- The app does not fall back to an older encyclopedia package. On the first V13 clean-baseline initialization, old encyclopedia package snapshots are cleared once; V11 draft packages may remain. Other app preferences, Quran data, prayer data, and unrelated application storage are not touched.
- V11 remains an optional historical draft input only. It is not an active or bundled runtime source.

## V13 JSON update lifecycle
- The Content Management screen already supports selecting a JSON file from device storage.
- Source JSON is parsed into a DRAFT, validated, and staged locally.
- The user can review record-level editorial status, inspect the content diff, and approve a revision through the existing workflow.
- A user-selected V13 revision remains active after app restarts; the bundled seed cannot silently overwrite it.
- Future updates use the same dataset identity and schema with an incremented revision; current revision is 16. Keep canonical source IDs and the many-to-many group/subgroup matrix consistent; do not change record text or editorial evidence unless the new JSON explicitly contains the reviewed change.
- This in-app import path updates content without requiring a new APK. Updating the bundled seed in GitHub remains the fallback for source-controlled releases.

## Daily Plan — current implementation
- Expandable/collapsible adhkar groups with inline item previews.
- Direct increment/decrement controls use the existing daily progress store and group/date context.
- Group creation verifies persisted membership by reading it back and rolls back a newly created group if the combined save fails.
- Latest exact-main verification before the V13-only cleanup passed on workflow run `52270044378`. The newer cleanup and update-lifecycle changes still require a fresh exact-main verification.
- Device acceptance remains open for group expansion, counters, decrement limits, persistence after reopening, and shared adhkar across groups.

## Quran Reader — current implementation
- Native Pages mode is the default; Text mode is an explicit persisted alternative.
- The last readable page remains visible during destination-page loading, and page bytes/letter sidecar/rendered identity are committed together.
- Expanded/focus stages use native QVP magnification with separate controls and guarded deferred zoom.
- Actual viewport utilization and gestures still require measurement on phone/tablet in portrait/landscape. Do not claim the fit task complete without device evidence.

## Release constraints
- Do not build an APK unless explicitly requested.
- Do not run an emulator unless explicitly requested.
- Do not modify V13 content or taxonomy without a specific request.
- Keep work on `main`; update this state, roadmap, and changelog with each meaningful milestone.
