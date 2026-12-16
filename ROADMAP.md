## V2 Quran editor — core operations checkpoint (2026-12-16)
- [x] Add immutable domain operations for one-time Quran rules and add/update/remove/reorder inside routine and scheduled Quran rules.
- [x] Enforce native Quran target metadata, Quran-only placement, stable IDs, no rule-owned progress and exact reorder permutations.
- [x] Add unit coverage for creation, edit, deletion, reordering and invalid inputs.
- [ ] Build the dedicated V2 editor UI and connect it to DailyPlanRuleStore.
- [ ] Add persistence-level closure guard and readback/integration tests. Closed snapshots remain immutable.
- [ ] Exact-head CI for the new editor commits is pending; prior run #3206 passed the existing Kotlin/tests/Lint/Quran/signing suite, with APK skipped.
- Boundary: This is the V2 editing domain layer, not yet a user-facing editor. The existing V1 add-task dialog remains unchanged.

---
