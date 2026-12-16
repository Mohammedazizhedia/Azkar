## Unreleased — 2026-12-16 — V2 Quran rule editing core
- Added immutable V2 domain operations for one-time Quran rules and add/update/remove/reorder of Quran items in routine and scheduled rules.
- Enforced Quran axis/placement, native target metadata, stable item identity, exact reorder permutations and reset-to-zero progress in rule definitions.
- Added unit tests for creation, native target retention, CRUD/reorder and invalid edits.
- This is the domain editing layer only; V2 editor UI, rule-store persistence integration and closed-date mutation guard remain pending.
- Exact-head CI for the new commits has not appeared yet. The previous #3206 run passed Kotlin/unit tests, Android test compilation, Lint, Quran source validation and stable Debug signing; APK job skipped.
- No APK, V2 cutover, merge or main-branch change.

