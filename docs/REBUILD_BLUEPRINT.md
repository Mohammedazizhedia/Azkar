# Azkar — Clean Reconstruction & File-by-File Execution Blueprint

**Created:** 2026-12-11  
**Status:** Approved execution method; implementation has not started  
**Repository:** `Mohammedazizhedia/Azkar`  
**Integrated baseline:** `main` — resolve and record the live SHA at the start of every task  
**Working rule:** reconstruct deliberately from verified behavior; never replace the application wholesale or copy a stale branch blindly.

## 1. Purpose

Build a coherent, maintainable reference implementation of Azkar by reviewing and rebuilding its responsibilities file by file. The goal is not a visual rewrite alone and not a destructive greenfield replacement. It is a controlled reconstruction that retains every accepted capability and user-data contract while removing accidental complexity, duplicated ownership, unnecessary work and performance costs.

The existing `main`, all open PRs, historical branches, archived snapshots and the preserved pre-decomposition `MainActivity` remain evidence sources. None is automatically authoritative for every file.

## 2. Source selection: the mandatory double revision

Before touching a file or feature, complete both passes and record evidence.

### Pass A — current implementation

- Resolve the live `main` SHA and inspect the exact file, imports, callers, state owners, persistence, tests and runtime lifecycle.
- Inspect every relevant open PR/branch at its current head, its base, full changed-file list, dependencies, comments and exact-head CI.
- Identify what is integrated, what is only proposed, and what is actually exercised.
- Capture the current behavior and data contract before refactoring.

### Pass B — historical and archive comparison

- Inspect relevant archived snapshots and historical branch/PR commits, including sources not merged into main.
- Compare per-file diffs and behavior, not dates, branch names or file lengths.
- Recover unique requirements, bug fixes, migrations, tests and design decisions.
- Mark each source as `adopt`, `retain as reference`, `superseded`, or `unresolved`, with exact SHA and reason.

### Reconciliation gate

No implementation starts until Pass A and Pass B agree on the chosen behavior, file boundaries, dependencies and acceptance tests. If evidence conflicts, record the conflict and resolve it before coding.

After each completed task, update the file ledger, source register, project state, roadmap and handover as applicable. Repeat both passes before the next task.

## 3. Reconstruction principles

1. Preserve behavior before changing structure.
2. One clear owner for each state, policy and side effect.
3. Keep UI, domain rules, persistence, platform services and content validation separate.
4. Prefer small cohesive files with explicit contracts over a single giant activity or broad utility classes.
5. Do not create abstractions without a demonstrated reuse, isolation or testability benefit.
6. Avoid speculative frameworks, unnecessary dependencies, reflection-heavy patterns and duplicated caches.
7. Keep Android-native implementation honest; Android compatibility on HarmonyOS is not native ArkTS/ArkUI support.
8. Keep religious content provenance separate from editorial verification. Imported claims never become human-reviewed facts automatically.
9. Preserve user data and provide explicit migrations for any schema or identity change.
10. Never equate successful compilation with functional, lifecycle, battery or device acceptance.

## 4. Target responsibility boundaries

The following is the intended responsibility map, not a mandate to create one file for every bullet. Each file is created only when its ownership and contract are clear.

### Application and navigation
- Application bootstrap and dependency composition.
- Navigation graph and typed destinations.
- Feature entry points and shared adaptive layout.
- Main activity limited to platform/window setup and app host responsibilities.
- Back handling, deep links, saved-state restoration and process recreation.

### Presentation and design system
- Central design tokens for colors, typography, spacing, shape, elevation and motion.
- Theme selection and independent home/dashboard appearance settings.
- Reusable accessible components and RTL/LTR layout policy.
- Feature screens split by user task, not by arbitrary widget fragments.
- Preview/apply/cancel behavior for settings that must not persist before Apply.

### Dhikr and content domain
- Dhikr identity and placement identity kept distinct.
- Counter and target policies.
- Completion, hide, undo, restore and history policies.
- Group/subgroup definitions with stable IDs, parent IDs and explicit order.
- Move preserves identity and progress; Copy creates a distinct placement under an explicit count-initialization rule.
- Personal edits, favorites, notes and content provenance.
- Encyclopedia import, validation, deduplication, editorial review and content package installation.
- Drag-and-drop ordering with persisted stable order and accessible alternatives.

### Daily Plan and calendar
- Plan definitions and task membership.
- Daily execution/session state.
- Scheduling and reminder policy isolated from UI.
- Hijri calendar calculation, offset preferences and special-date rules.
- Occasion suggestions require user confirmation before changing the plan.
- Reports derived from persisted events, not expensive recomputation on every screen recomposition.

### Prayer, Adhan and Qibla
- Prayer calculation inputs and calculation engine.
- Prayer-time resolution and date/time-zone mismatch guards.
- Alarm scheduling policy separate from playback service.
- Adhan audio focus, permissions, exact-alarm fallback and recovery behavior.
- Qibla bearing and saved locations separate from dashboard presentation.
- UI refresh must not trigger unnecessary recalculation or rescheduling.

### Quran and offline content
- Quran text source and page metadata contracts.
- Reader state, bookmarks, reading position and notes.
- Download catalog, integrity/signature validation, package installation and rollback.
- All disk/network/package work off the main thread.
- Offline reading must remain functional without network access.

### Bubbles, curtain and widgets
- In-app overlays and outside-app service have separate lifecycle owners.
- Permission revocation, service restart, reboot and OEM restrictions are explicit states.
- Gesture ownership must not conflict with scrolling, drag-and-drop or accessibility.
- Widget templates, per-instance configuration, actions and refresh policy remain isolated.
- Avoid frequent polling and redundant widget updates.

### Platform and storage
- Repository interfaces around durable data.
- Explicit migrations, transactional writes and corruption recovery.
- Android services and platform adapters isolated from domain rules.
- Future native HarmonyOS module is a separately scoped platform implementation, not a false claim of parity.

## 5. Performance, memory and energy acceptance

Every implementation task must state its expected runtime cost and demonstrate that it does not introduce avoidable work.

### CPU and responsiveness
- Keep disk, parsing, import/export, hashing, network and large calculations off the UI thread.
- Use structured concurrency, lifecycle-aware collection and cancellation.
- Debounce user-driven search/filter input where appropriate.
- Precompute or memoize only stable expensive derivations; avoid stale or duplicated caches.
- Keep Compose state narrow; do not make unrelated screens recompose from broad mutable state.
- Use stable keys and immutable UI models for lazy lists.
- Avoid repeated object creation, sorting, parsing or date calculation inside composable bodies.

### Memory
- Bound caches and large in-memory content sets.
- Do not retain Activity, View, Context or screen references beyond their lifecycle.
- Stream or page large imports and content where practical.
- Release media, bitmap and overlay resources when no longer needed.
- Test process recreation and large-list navigation for leaks and retained state.

### Battery and background work
- No busy loops or high-frequency polling.
- Schedule work only when required; use platform scheduling constraints and backoff.
- Stop observers, sensors, location updates, audio and overlays when inactive or permission is revoked.
- Recalculate prayer times only when relevant inputs change.
- Avoid excessive widget refresh and notification rescheduling.
- Handle Doze, App Standby, reboot, timezone changes and OEM battery restrictions explicitly.

### Rendering and accessibility
- Avoid unnecessary blur, overdraw, large shadows and continuously animated backgrounds.
- Respect reduced motion and system animation scales.
- Keep touch targets, contrast, semantics, TalkBack order and font scaling correct.
- Verify RTL and LTR, phone and tablet layouts, light and dark themes.

## 6. Data integrity and backward compatibility

The following user-owned state is protected: counter progress, target counts, completion history, hidden/completed state, undo data, custom Dhikr, groups/subgroups, group and Dhikr ordering, favorites, notes, personal text/virtue/source edits, Daily Plan selections and completion, reminders, prayer calculation settings and saved locations, Quran position/bookmarks/notes, widget instances/settings, theme and personalization.

Rules:
- Never change a stable identifier merely to simplify UI code.
- A move must preserve the moved entity's identity and attached progress.
- A copy must receive a new identity and must not share mutable state.
- Empty custom groups and subgroups must persist independently of their current placements.
- Import source assertions and editorial approval are different fields and workflows.
- Migrations must be versioned, transactional where possible, idempotent and tested against old data.
- Unknown or invalid imported data must be reported, not silently discarded or upgraded to trusted status.
- Keep backup/restore and rollback paths for data-affecting changes.

## 7. File-by-file workflow and ledger

Every file or tightly coupled file set gets a record in `docs/rebuild/FILE_LEDGER.md` before implementation.

Required fields:
- Task ID and feature.
- Proposed target path and responsibility.
- Current-main source path/ref/SHA.
- Best historical/archive source/ref/SHA.
- Relevant PRs and dependency order.
- Existing callers and state/persistence contracts.
- Adopted behavior and rejected alternatives, with reasons.
- Data migration impact and user-data risk.
- Performance/battery/memory considerations.
- Tests added or updated and their expected coverage.
- Exact-head CI run and result.
- Manual/device acceptance still required.
- Final status: planned, in progress, code complete, CI verified, device verified, accepted, or blocked.

A task is not complete merely because a file was created. Its callers, tests, lifecycle, persistence and documentation must be reconciled.

## 8. Required verification gates

### Static and automated
- Kotlin compilation and lint.
- Unit tests for domain policies and deterministic calculations.
- Repository/persistence tests including recreation and migration.
- UI/state tests for navigation, RTL, accessibility semantics and critical interactions.
- Regression tests for every preserved behavior touched by the task.
- Exact-head CI on the commit being reported.

### Runtime and device
- Debug-only evaluation build when separately authorized.
- Install/update over the previous evaluation build without losing user data.
- Phone and tablet layout and interaction.
- Huawei MatePad / HarmonyOS compatibility checks where available.
- Background, reboot, Doze, permissions, timezone and process-death tests for affected services.
- Measure responsiveness, memory and battery impact where a task changes runtime behavior.

CI success is not device acceptance. A skipped APK job is not a build. No device result is claimed without a recorded test.

## 9. Execution order

1. **Baseline and safety:** confirm repository state, build configuration, package identity, signing boundary, backup and data contracts.
2. **Architecture map:** identify state owners, navigation, persistence and service boundaries before extracting more UI.
3. **Core domain and storage:** stabilize Dhikr identity, group hierarchy, counters, personalization and migrations.
4. **Content pipeline:** import/export, source provenance, validation and editorial workflow.
5. **Daily Plan and Hijri:** preserve scheduling and session semantics, then isolate screens and reports.
6. **Prayer, Adhan and Qibla:** calculations, refresh policy, scheduling, playback and lifecycle.
7. **Quran and offline packages:** text, page mapping, package integrity, persistence and IO.
8. **Bubbles, curtain and widgets:** lifecycle, gesture/accessibility, instances and refresh policy.
9. **Settings and visual system:** tokens, RTL/LTR, adaptive layouts and personalization.
10. **Integration and acceptance:** regression, migrations, install/update, target-device validation and release readiness.

This order may change only when a verified dependency or critical defect requires it; record the reason.

## 10. Safety boundaries and non-goals

- `main` remains untouched as the integrated baseline during reconstruction.
- Existing branches, PRs and archive snapshots are retained until final acceptance.
- No PR is merged merely because it is old, green or convenient.
- No Release APK is produced; evaluation remains Debug-only.
- Do not change application ID, signing material, `VERSION` or `BUILD_NUMBER` without separate explicit approval.
- No APK build, installation or real-device test is claimed unless actually performed and recorded.
- Do not delete importers, assets, old screens or data stores until call-site, migration and rollback evidence proves they are safe to remove.
- Do not claim native HarmonyOS implementation until a real ArkTS/ArkUI module and its validation exist.

## 11. Immediate next action

Continue the feature-level double revision against the live repository and archive. The first additive implementation unit has now been created in Draft PR #123: `ContentGroupDefinition.kt` plus JVM tests, based on main SHA `189c471dcf6932bc8c57a896dddc6657093b8651`. It is a pure domain model only; it does not change schema v1, persistence, UI or user data. Exact-head CI run #48810070199 is still in progress. After it completes, repeat Pass A/Pass B specifically for the v1 codec/schema/store migration and resolve the discovered v1 compatibility issue before adding persistence. No bulk port of PR #122 is authorized by this blueprint.


## 12. First implementation checkpoint — 2026-12-11 15:15 UTC

- First new Kotlin file and test are in Draft PR [#123](https://github.com/Mohammedazizhedia/Azkar/pull/123), branch `rebuild/dhikr-group-domain-foundation-2026-12-11`.
- The implementation is additive and intentionally isolated. Empty group definitions are representable in the domain but are not yet persisted across restart.
- The v1 codec audit found a compatibility defect: #122 adds `groupOrder` and `occasionTriggers` under schemaVersion 1, while main's strict v1 parser rejects them. A versioned v2 migration must be designed before persistence wiring.
- Wait for exact-head CI #48810070199, then double-revise the codec, validator, schema, store and tests before the next file.
