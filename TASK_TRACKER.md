## V2 Quran rule editing core — implementation checkpoint (2026-12-16)
- [x] Added immutable V2 domain operations for creating a one-time Quran rule and adding, updating, removing and reordering Quran items in routine/scheduled rules.
- [x] Enforced Quran placement, Quran axis, native nonblank target metadata, stable item IDs, exact reorder permutations and zero progress in rule definitions.
- [x] Added focused unit tests for one-time rule creation, native target preservation, CRUD/reorder, invalid target/axis, identity changes and non-Quran rule rejection.
- [ ] Connect these operations to a dedicated V2 UI and DailyPlanRuleStore persistence.
- [ ] Add persistence-level closed-date guard and integration tests before exposing mutations; historical closed snapshots must remain immutable.
- [ ] Exact-head CI for commits e387bc8285b1c49993340614ce825688f1b218bf and 42d7cefbf2e3dd08c0853cbd49ef952d41abe372 has not appeared yet.
- [x] Prior exact-head CI #3206 passed: Kotlin/unit tests, Android test compilation, Lint, Quran package validation and stable Debug signing. APK job skipped.
- [ ] No APK, merge, V1 mutation or V2 cutover is claimed. PR #124 remains Draft/open.

## V2 Quran target editor — implementation boundary audit (2026-12-16)
- [x] Confirm first-class QuranPlanTarget / QuranPlanTargetKind exists in the V2 PlanItem model, with Quran-axis validation and nonblank reference validation.
- [x] Confirm the existing add-task dialog still creates V1 DailyPlanTask values only; it is not the V2 editor.
- [x] Confirm V2 preview launch resolves native target first and falls back to legacy target metadata.
- [ ] Complete the dedicated V2 editor UI, persistence, closure guard and readback before enabling mutations.

---
