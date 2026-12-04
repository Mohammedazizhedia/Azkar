# Content Lifecycle & Change Control

**Status:** Approved engineering policy for user-submitted content; the first batch remains a draft intake.
**Effective:** 2026-12-04

## Separation of concerns

- Seed content is versioned source material and may be revised or replaced.
- User-owned state is separate: completed counter progress, per-item/category/global repetition overrides, favorites, notes, ordering, and session state.
- Updating a seed package must never reset or overwrite user-owned state.
- Stable IDs identify canonical dhikr and placements. Morning/evening placements may point to one canonical dhikr record when the submitted body is identical.

## Versioning

- `schemaVersion` changes only when the package structure changes incompatibly.
- `contentVersion` identifies a released content snapshot.
- Every submitted batch has a stable `batch.id`, increasing `revision`, and lifecycle status: draft, review, approved, superseded.
- A revised submission creates a new revision; it does not silently rewrite the historical source snapshot.
- Preserve source wording and provenance. Never normalize Quranic or hadith text, tashkeel, punctuation, virtues, or attributions without an explicit editorial change record.

## Import/diff rules

1. Validate the package against `CONTENT_SCHEMA_V1.schema.json`.
2. Match records by stable ID, not title or array position.
3. Classify each incoming record as added, unchanged, modified, or removed.
4. Treat body text, virtue, reference, grading, repetition defaults/options, and timing as independently diffable fields.
5. A removal is a proposed tombstone, not a physical deletion. Require review before it affects published collections.
6. A body/reference/virtue/grade change requires editorial review. Never silently promote user-submitted attributions to verified.
7. Apply only approved content revisions. Keep the prior revision available for rollback.
8. Reconcile placements separately from canonical records so a shared dhikr can appear in multiple collections without duplicated text.

## Repetition and progress

- Represent count alternatives as explicit `options`; do not collapse 10/100 into an arbitrary default.
- If no safe default exists, keep `default: null` and require selection/review.
- Content defaults are only initial values. User overrides remain in a separate preference layer and win over imported defaults.
- Completed count and target remain independent. A target change never rewrites completed progress.
- Content refreshes must not reset sessions, progress, favorites, notes, or custom ordering.

## Religious editorial integrity

- Newly received material is `user_submitted_unverified` unless independently reviewed.
- Keep the exact submitted text and its provenance.
- Record editorial corrections as explicit revisions with rationale and source; do not silently edit.
- The current batch manifest is an inventory only. Its full text, virtue, and references have not yet been transcribed into the schema or integrated into the app.

## Current implementation boundary

The Android domain now includes typed package models, a schema-v1 JSON codec, an atomic local package store, explicit draft-to-review transition, stable-ID diff classification, review fingerprints, approval, and rollback to retained approved snapshots. The app UI in `MainActivity.kt` still uses hard-coded demonstration data and is not connected to this store. Full JSON Schema validation, runtime UI integration, user-state migration, and automated store/codec tests remain pending. Approval must be preceded by a fresh diff preview; the supplied fingerprint binds approval to the exact current/incoming package pair.
