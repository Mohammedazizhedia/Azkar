# Azkar — Phase 0 State, Data-Flow & Regression Audit

**Date:** 2026-12-23  
**Audited ref:** `main` @ `92585c8f9c53e86ec5700e03ffd6998825ea3892`  
**Scope:** Read-only source audit. No Kotlin changes, tests, build, APK, emulator or device session.

## 1. State ownership map

| Concern | Current owner / source | What it owns | Redesign rule |
|---|---|---|---|
| App-level routes | `MainActivity.kt` → `AzkarApp` | Independent booleans for Home, Prayer, Quran, Daily Plan, Settings, management screens and Adhkar browse level | Replace competing route booleans with one typed destination/back-stack owner; keep settings as a secondary overlay |
| Adhkar browse selection | `MainActivity.kt` | `selectedCollection`, `selectedSubgroupId`, `adhkarBrowseLevel`, expanded groups, selected items and list state | Move presentation/navigation state into the new Adhkar feature; never treat old browse level as reader identity |
| Global counter | `SharedPreferencesCounterProgressRepository` | Existing `progress_<placementId>` values in `azkar_preferences` | Preserve exact preference name/key format and placement IDs |
| Global target and personalization | `MainActivity.kt` + existing target/personalization repositories | Effective target, custom target switches, ijtihadi target resolution and per-placement personalization | Keep source count, resolved target and completed count separate |
| User group tree | `SharedPreferencesUserDhikrGroupRepository` | Canonical V2 tree; V1 flattened compatibility projection and fingerprint | Preserve V2 IDs/order/tree; do not rewrite from stale V1 |
| Daily Plan task model | `DailyPlanDashboardV2Preview.kt` + rule/projection repositories | Typed task definitions and projected occurrences | Reuse current V2 projection; no second task model |
| Daily Plan dhikr session | `MainActivity.kt` + `DailyPlanDhikrProgressStore` | Active date/context/member IDs, target overrides, temporary hidden/dismissed state, undo and visible counts | Extract a focused session controller without changing ledger semantics |
| Daily Plan date progress | `DailyPlanDateProgressStore` | Date-scoped Quran page/task progress and prayer day payload | Keep date identity and closure guard |
| Daily Plan lifecycle | `DailyPlanClosureStore`, `DailyPlanV2ClosureCoordinator`, `DailyPlanProjectionCoordinator` | Open/closed date resolution, projection, immutable closure/archive and mutation lock | Treat closed dates as immutable; preserve coordinator ordering |
| Prayer Dashboard | `PrayerDashboardScreen.kt` + prayer repositories | Prayer UI/accountability state and callback to post-prayer adhkar | New reader receives prayer return context; Prayer screen behavior remains unchanged |
| Quran reader | Existing Quran reader and V2 session context | Current page, Quran plan target and return path | Preserve accepted Mushaf; connect only through shared route contract |

## 2. Confirmed route and back-stack behavior

### App launch and notification
- `MainActivity.onCreate` passes the existing notification extras into `AzkarApp`: `open_daily_plan`, `open_plan_task_id`, `open_plan_task_dhikr_id`, and `open_plan_task_date`.
- The launch resolver reconstructs the task from the exact date's open projection, resolves requested IDs to canonical content, resolves effective targets, starts a date/context session, then enters the legacy Adhkar list at browse level 2.
- The new route adapter must accept old extras unchanged and translate them into a typed launch context. Invalid/missing task data must fail visibly and must not silently launch an unrelated dhikr.

### Daily Plan return
- Current return is represented by `returnToDailyPlanV2AfterDhikr`, `dailyPlanV2ReturnDate`, group title, session IDs and context ID.
- The explicit date is preserved, but this audit did not find a dedicated Adhkar-reader return object that captures Daily Plan scroll position, focused task/member and full navigation origin as one atomic value.
- The new navigation contract must capture the originating destination and its restoration token before leaving. Scroll restoration must be verified against the actual dashboard implementation rather than assumed.

### Prayer return
- Prayer → adhkar stores the matched placement IDs and uses `returnToPrayerDashboardAfterDhikr`.
- Back from the Adhkar list returns to Prayer Dashboard and closes the accountability panel. The new reader should return to the same Prayer Dashboard context and preserve selected prayer/accountability state.

### Legacy Adhkar Back behavior
- Multiple `BackHandler` blocks are installed for management routes, Daily Plan, the generic Adhkar exit and the Adhkar hierarchy.
- The Adhkar hierarchy handler uses `adhkarBrowseLevel` to move from reader/list to subgroup then collection root. Session-specific branches return to Daily Plan or Prayer before the ordinary hierarchy branch.
- This behavior is spread across booleans and ordered handlers. It is a migration risk: do not simply delete the legacy screen before equivalent Back behavior is covered by tests.

### Bottom navigation
- Current bottom bar has Home, Adhkar, Prayer, Quran and Settings; Daily Plan is not a first-class destination.
- Adhkar selection can leave the previous collection/browse state mounted. The replacement must open the new Adhkar landing deterministically.
- Settings currently overlays the active destination; preserve this secondary utility behavior.

## 3. Data identity and counter invariants

### V11 content and placement identity
- Canonical content is loaded from `androidApp/src/main/assets/content/azkar-encyclopedia-v11.source.json`.
- Reader order must be an ordered list of placement IDs, not a list of canonical IDs. Resolve canonical content only for rendering and canonical progress lookup.
- One canonical dhikr may have multiple placements. A group-specific plan context must remain attached to the placement/progress context; do not deduplicate away placement identity before target/context resolution.

### Global counters vs Daily Plan counters
- Global counter storage is `azkar_preferences` with `progress_<placementId>` keys.
- Daily Plan storage is a separate date-keyed ledger with active counts, contextual active counts, cumulative totals, contextual totals and replay-protection event IDs.
- Daily Plan mutations are guarded by the shared mutation lock and open-date closure check. Replayed event IDs are ignored.
- A full session reset clears only active presentation counts for the selected context; cumulative totals and replay-protection history remain.
- Existing tests explicitly cover cross-date isolation, replay safety, closed-date immutability, context isolation, legacy canonical readback, schema migration, completion reset and preservation of totals.
- Therefore the new reader must route each counter event to exactly one progress adapter selected by launch context. It must never mirror a Daily Plan increment into the global counter or initialize a new plan date from lifetime progress.

### User groups
- V2 group tree is canonical. V1 is a compatibility projection only.
- If V2 exists, the repository verifies that the stored V1 projection still matches its saved fingerprint. Mismatch or missing fingerprint fails closed; it does not silently overwrite either representation.
- Existing tests cover V1 migration/readback, V2 canonical writes, projection fingerprint conflicts and corrupt V2 behavior.

### Daily Plan projection and closure
- The projection coordinator resolves the selected date; the dashboard source distinguishes open V2, closed legacy, closed V2 and unavailable/legacy fallback.
- Date progress and dhikr progress are guarded by closure state; closed dates must remain read-only.
- The reader must receive the exact task date and `adhkarProgressContextId`; it must not infer the date from `LocalDate.now()` after launch.

## 4. Performance inventory — source observations only

| Area | Confirmed source pattern | Risk / required treatment |
|---|---|---|
| Route composition | One large `AzkarApp` composition in a 9,774-line `MainActivity.kt` | Isolate route state and feature screens incrementally; avoid a one-shot rewrite |
| Home countdown | Home receives clock-driven prayer countdown updates | Keep ticking state scoped to the countdown component, not the whole app shell |
| Home progress | Morning/evening completion is calculated by filtering `allAdhkar` and counting completed items in Home arguments | Precompute collection aggregates when source/target/progress revisions change |
| Adhkar data | Collection/group filtering and target/progress lookup are assembled in MainActivity; visible list uses lazy list state | Move immutable projection/derived lists out of the route owner; key caches by explicit revisions |
| Reader list state | MainActivity owns a shared `LazyListState` and pending target scroll for plan launch | Reader should own its own list/focus state and expose a small restoration token |
| Session writes | Daily Plan store performs synchronized, read-back-verified SharedPreferences writes | Keep writes off hot composition paths; preserve synchronous durability guarantees where currently required |
| User group tree | Repository loads/decodes canonical tree and verifies V1 fingerprint | Load once per repository/revision; do not re-decode on every counter action |
| Mushaf | Accepted screen and visual implementation are outside this redesign | No visual rewrite; route integration only |

No profiler or physical-device measurement has been run. These are code-level optimization candidates, not proven runtime bottlenecks. The performance acceptance plan must measure baseline and post-change frame time, recomposition counts, memory and battery on the target tablet and a phone; do not optimize by speculation.

## 5. Regression checklist — required before replacing legacy routes

### Navigation and restoration
- [ ] Home → Adhkar opens the new landing/collection screen, never the retired UI.
- [ ] Home morning/evening/after-prayer/favorites open the matching new collection directly.
- [ ] Daily Plan task → reader → Back returns to the same date, task/group and scroll position.
- [ ] Prayer → post-prayer adhkar → Back returns to the same Prayer Dashboard/accountability context.
- [ ] Notification extras open the exact task/date; cold and warm launches are covered.
- [ ] Android system Back and toolbar Back have the same intended behavior at each new reader depth.
- [ ] Settings overlay preserves the current destination and returns to it.
- [ ] Switching among the four primary destinations clears stale reader/session context.

### Content, groups and ordering
- [ ] V11 master record count and canonical IDs are unchanged.
- [ ] Placement IDs and order remain stable across source groups and user groups.
- [ ] One canonical dhikr in two groups keeps distinct placement/context counters where required.
- [ ] Group hierarchy, ordering, favorites, personal adhkar and notes remain intact.
- [ ] Hidden, dismissed, restore history and Trash remain lossless.

### Counters and target rules
- [ ] Global counter increments/decrements/reset update only the global repository.
- [ ] Daily Plan counters update only the date/context ledger.
- [ ] Partial session progress survives exit/reopen.
- [ ] Full session completion clears active context counts but preserves cumulative totals.
- [ ] Target changes affect remaining count only; completed count is unchanged.
- [ ] General → group → placement override precedence remains unchanged.
- [ ] Undo restores the correct placement/context and visibility state.
- [ ] Closed dates reject every reader mutation.

### Daily Plan, prayer and Quran
- [ ] Morning/evening defaults and duplicate suppression remain correct.
- [ ] Multiple user groups remain separate tasks and contexts.
- [ ] Recurrence and operational-day boundaries remain on the existing V2 engine.
- [ ] Completion, reminders, calendar summaries and closure archive agree on the same target/progress.
- [ ] Prayer Dashboard behavior is unchanged apart from the new reader handoff.
- [ ] Mushaf page/range launch and accepted visual presentation remain unchanged.

### Accessibility and device behavior
- [ ] RTL, large Arabic text, font selection and screen-reader labels.
- [ ] Reduced motion, high contrast and light/dark appearance.
- [ ] Phone and tablet layouts, rotation and system Back gestures.
- [ ] Battery/RAM and scroll/frame performance measured on physical devices.

## 6. Proposed navigation contract (design only; not implemented)

Use a typed immutable launch request rather than a collection of independent route booleans:

- `destination`: one of Home, Prayer, Quran, Adhkar, Daily Plan, Settings/management utility.
- `origin`: Home shortcut, Adhkar landing/group, Daily Plan task, Prayer adhkar, notification, bubble/widget handoff.
- `orderedPlacementIds`: exact placement order to render.
- `canonicalDhikrIds`: resolved content IDs only when needed; never a substitute for placement identity.
- `collectionId` / `groupId` and `progressContextId`.
- `targetOverrides`: effective target snapshot for the launched session, preserving rule resolution at launch.
- `planDate`, `taskProjectionId` and `taskId` where applicable.
- `counterMode`: GlobalPlacement or DailyPlanDateContext.
- `returnToken`: originating destination plus selected date/task/group, scroll anchor and reader focus index.
- `initialPlacementId`: optional first item to focus.

The reader should depend on a small session interface for reading the current count, applying a counter action, resolving target, marking completion and hide/restore. Implement two adapters over existing repositories (global and Daily Plan) without merging their ledgers.

Route state owner, launch-context resolver and counter adapters should be introduced as small, independently testable units. MainActivity remains the composition root during migration; do not split or rename hundreds of unrelated files in one batch.

## 7. Phase 0 disposition

- [x] Confirm main head and repository file layout.
- [x] Map route/state ownership and current Back behavior.
- [x] Trace Daily Plan notification, date/context session and Prayer handoff.
- [x] Verify global vs date/context counter storage and user-group V2 invariants.
- [x] Inventory current performance candidates without claiming measurements.
- [x] Prepare pre-migration regression checklist and proposed typed launch contract.
- [x] Implementation readiness review: exact first-batch files and boundaries are recorded in `APP_EXPERIENCE_IMPLEMENTATION_READINESS_2026-12-23.md`.
- [x] First typed launch/progress-gateway source slice added after this read-only audit; see the post-audit implementation checkpoint below.
- [ ] Build/test/device gates remain separate and are not authorized by this audit.

**Stop point:** Phase 0 source audit is complete. No source implementation has begun. The next work item is the first controlled implementation batch: typed route/launch context plus compatibility adapters, with focused tests before switching any user-facing entry point. No APK, build or emulator is part of this batch.


## 8. Post-audit implementation checkpoint

Phase 0 remains closed. The first controlled implementation slice is now present on `main`:
- Typed launch request and return token added in core-domain.
- Separate global-placement and Daily Plan date/context adapters added; no storage format changes.
- Existing Daily Plan task and notification entry points now capture the request while still opening the legacy UI.
- JVM/instrumentation test source added but not executed.

Important compatibility detail: Daily Plan supports both explicit group-context counters and legacy date-wide counters where context is null. The typed contract preserves both. The dashboard now passes group identity and actual progress context independently, keeps mixed contexts in separate launch batches, and preserves all projected task IDs plus a first-task return anchor. No measured scroll offset is fabricated; wiring the anchor to the dashboard's owned scroll state remains open.

**Current stop point:** no live entry point has been redirected to the new reader. No build, test, APK, emulator or device validation was performed. Next work is to finish the handoff metadata and perform focused validation when authorized.


### 8.1 Follow-up — grouped Daily Plan handoff

- Group ID and progress-context ID are now separate request fields populated from their respective PlanItem properties.
- Dashboard batches are keyed by the pair (adhkarGroupId, adhkarProgressContextId) to avoid cross-context counter contamination.
- All projected task IDs are captured for grouped sessions; singular task and return anchor are retained where possible.
- Tests were authored but not run. No user-facing route was redirected, and no build/APK/emulator/device run was performed.
