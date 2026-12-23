## 12. Landing hierarchy and direct reader navigation — 2026-12-23

- The new landing now includes the saved user-group tree in the canonical ordered hierarchy, with top-level groups and their one-level children visually distinguished. Each entry opens the existing group selection context; the existing repository remains the only owner of membership and ordering.
- Canonical collection cards expand subgroup choices in place. A subgroup tap opens the selected subgroup directly; the “عرض المجموعة” action opens the entire collection. Leaf collections open directly. The redesigned landing no longer relies on the legacy level-1 subgroup chooser for its canonical collection navigation.
- Remaining presentation parity work is explicit: the existing `DhikrCard` body is still rendered in the reader list. Its behaviors must be retained while replacing the old presentation; exact reader scroll restoration also remains open.

---

## 11. First live Adhkar UI slice — 2026-12-23

- Added `AdhkarLandingScreen.kt` and wired the root canonical collection route to it. The screen receives the existing ordered V11 category snapshot and emits navigation actions; it does not own persistence. Collection drag reorder, expansion, subgroup selection, open-all and favorites entry remain connected to existing state/actions.
- Added `AdhkarReaderScreen.kt` and inserted its progress header before the existing rendered dhikr list. It uses the already-resolved global or Daily Plan session maps and toggles the existing focus mode; it does not create a parallel counter.
- Existing level-2 launches from Daily Plan/Prayer/Home now render this progress surface because they share the same MainActivity route. Typed request, return metadata and session gateway remain the source of counter context.
- Incomplete parity: `DhikrCard` is still the current body renderer and level-1 subgroup selection still uses its previous presentation. Saved personal group hierarchy is still exposed through the existing curtain/drawer, not yet represented on the new landing. These are explicit next tasks, not completed claims.
- No content/data migration, no new navigation architecture, no build/tests/APK/emulator/device run.

---

## 10. Re-audit of existing Adhkar UI — 2026-12-23

- Current `main` source contains no `AdhkarReaderScreen.kt` or `AdhkarLandingScreen.kt`; the files in section 2 are still planned work, not existing implementation.
- The paired 3D collection cards and Daily Plan group chooser are already implemented, but their click paths still set the legacy `adhkarBrowseLevel` route in `MainActivity.kt`.
- `DhikrCard` is the current legacy content card. It already owns many important behaviors (Arabic text presentation, optional source/virtue, personal count, target editing, favorite, note, edit/trash, completion and reordering). The replacement must preserve these via callbacks/adapters or a deliberate extraction; do not copy counter/storage logic into a second card.
- This audit closes the ambiguity about prior UI work: **navigation/picker improvements exist; the new continuous Adhkar landing and reader do not.**
- Next implementation boundary: create the actual new screen around the typed launch contract and session gateway, preserve the existing data/operations, and only then migrate entry routes. No fallback legacy screen is to remain after the acceptance gate.
- No source changes, build, tests, APK, emulator or device run in this audit checkpoint.

---

# Azkar — App Experience Redesign Implementation Readiness

**Date:** 2026-12-23  
**Base:** `main` after Phase 0 audit documentation  
**Status:** First implementation slice committed on main; validation pending; legacy UI routes remain active.

## 1. Existing design documents and authority

- The 2026-12-23 locked decisions in `APP_EXPERIENCE_REDESIGN_DECISIONS_2026-12-23.md` govern the new four-destination app structure and full Adhkar replacement.
- `APP_EXPERIENCE_STATE_DATA_AUDIT_2026-12-23.md` is the current source audit for route, state, data and regression invariants.
- Older Adhkar drawer/bubble specifications remain valid for their individual features where they do not conflict with the 2026-12-23 locked product structure. Their old feature branch is not the active source of truth and must not be merged wholesale.
- Existing Mushaf visual acceptance is closed and out of scope for this redesign.

## 2. Exact source boundary

### First implementation slice — typed launch and route contract

| File | Planned action | Boundary |
|---|---|---|
| `core-domain/src/main/kotlin/ai/bfb/azkar/domain/navigation/AdhkarLaunchRequest.kt` | Add | Pure Kotlin immutable launch request, origin, counter mode and return token. No Android/Compose dependency. |
| `core-domain/src/test/kotlin/ai/bfb/azkar/domain/navigation/AdhkarLaunchRequestTest.kt` | Add | Validate required IDs, ordering, date/context requirements, return token and counter mode invariants. |
| `androidApp/src/main/java/ai/bfb/azkar/AdhkarSessionGateway.kt` | Add | Narrow session interface plus adapters for existing global placement counter and Daily Plan date/context ledger. No storage format changes. |
| `androidApp/src/androidTest/java/ai/bfb/azkar/AdhkarSessionGatewayTest.kt` | Add | Verify each counter mode writes only to its own existing repository and rejects closed Daily Plan dates. |
| `androidApp/src/main/java/ai/bfb/azkar/MainActivity.kt` | Modify minimally | Keep as composition root; parse legacy notification extras into the typed request and add one route handoff seam. Do not remove legacy screen or change user-facing navigation in this slice. |
| `androidApp/src/main/java/ai/bfb/azkar/DailyPlanAlarmScheduler.kt` | Inspect; modify only if needed | Keep existing intent extra names and values backward compatible. Prefer no change if current extras fully map to the request. |

### Subsequent UI migration slice — not part of the first implementation batch

| File | Planned action | Boundary |
|---|---|---|
| `androidApp/src/main/java/ai/bfb/azkar/AdhkarReaderScreen.kt` | Add | New reader screen consuming the typed request and session gateway. Keep V11 content immutable. |
| `androidApp/src/main/java/ai/bfb/azkar/AdhkarLandingScreen.kt` | Add | New collections/groups/favorites/personal adhkar landing. |
| `androidApp/src/main/java/ai/bfb/azkar/AzkarBottomNavigation.kt` | Modify | Four primary destinations: Prayer, Mushaf, Adhkar, Daily Plan. Settings becomes a secondary utility action. |
| `androidApp/src/main/java/ai/bfb/azkar/MainActivity.kt` | Modify in small slices | Wire Home, Daily Plan, Prayer, notification and bottom-navigation callbacks to new destinations; remove old route only after parity tests. |
| `androidApp/src/main/java/ai/bfb/azkar/DailyPlanDashboardV2Preview.kt` | Modify only at callback seam | Keep existing projection and task models; direct-open reader with exact ordered placement/context data. |
| `androidApp/src/main/java/ai/bfb/azkar/PrayerDashboardScreen.kt` | Prefer callback-only change | Preserve prayer behavior; hand post-prayer adhkar to the new reader and restore the originating prayer context. |
| `androidApp/src/main/java/ai/bfb/azkar/AzkarWidget.kt`, `OutsideAppDhikrBubbleService.kt` | Later optional handoff | Add an explicit open-reader action only after the core route is stable; preserve existing widget/bubble actions. |

## 3. First batch acceptance gates

1. Launch request is pure, immutable and tested without Android.
2. Placement order and placement identity survive request construction; canonical IDs do not replace placement IDs.
3. Global counter adapter reads/writes only `SharedPreferencesCounterProgressRepository`.
4. Daily Plan adapter reads/writes only `DailyPlanDhikrProgressStore` using the captured date and context; it respects closure locks and cumulative totals.
5. Legacy notification extras map to the same typed request without changing the notification contract.
6. Return token records origin, date/task/group, scroll anchor and reader focus; absent scroll state is represented explicitly, not guessed.
7. No existing route is redirected or removed in this batch.
8. No V11 content, group-tree, preference-key, package-ID or signing changes.
9. Focused tests pass before the first user-facing route is switched.

## 4. Work order

1. Read Context7 documentation for the exact Kotlin/Compose APIs selected before adding code that depends on them.
2. Add the pure domain launch contract and tests.
3. Add the Android session gateway and tests against existing stores.
4. Add legacy intent adapter and verify cold/warm notification launch mapping.
5. Review exact diff and test output; then stop at the first integration checkpoint.
6. Only after the contract is proven, migrate one route at a time: Daily Plan, Prayer, Home shortcuts, bottom navigation, then optional widget/bubble.
7. Remove legacy Adhkar route only after every route and regression test passes.

## 5. Explicit exclusions

- No APK/build, emulator or device run in this work slice.
- No package ID or signing-key changes.
- No data migration, counter key rename, group-tree rewrite or V11 source edit.
- No Mushaf visual changes.
- No wholesale MainActivity rewrite and no broad parallel edits to shared navigation files.
- No merging the old Adhkar feature branch into main.

**Next execution point:** first implementation batch (domain launch contract + tests, then Android session gateway + tests). The first route remains unchanged until these gates are satisfied.


## 6. First implementation checkpoint — source written

- [x] Added `core-domain/.../navigation/AdhkarLaunchRequest.kt` and JVM regression test source.
- [x] Added `AdhkarSessionGateway.kt` with global and Daily Plan adapters; no repository keys or schemas changed.
- [x] Added Android instrumentation test source for global/plan isolation, date/context separation and closed-date rejection.
- [x] Captured typed launch context in `MainActivity.kt` for existing Daily Plan task and notification entry points. The legacy reader remains the visible route.
- [x] Preserved collection identity, plan date, optional group progress context, placement-level target overrides and focused placement; notification return date must match the captured plan date.
- [ ] Execute focused tests and compile; not run because this checkpoint does not authorize a build/test run.
- [x] Extend the Daily Plan callback to pass group ID and actual progress-context ID separately, all projected task IDs, and a stable first-task return anchor. Mixed progress contexts are split into separate launch batches.
- [ ] Connect the return anchor to a real dashboard scroll-state owner; no scroll offset is currently available from this dashboard callback.

**Current stop point:** typed contract, adapters and Daily Plan grouped handoff metadata are committed on `main`; live route replacement has not started. Next is to connect the captured return anchor to the dashboard's actual scroll state, then integrate the new reader with its session gateway before any route is redirected. Focused validation remains pending authorization. No APK, build, emulator or device run.


## 7. Grouped Daily Plan handoff — source complete

- The callback now distinguishes adhkarGroupId from adhkarProgressContextId instead of treating the group ID as the progress context.
- Dashboard launch batches are grouped by both values, so a group with legacy/null-context items and explicit-context items cannot be opened against one incorrect counter context.
- Every projected task ID is preserved in the launch request; taskId remains populated for single-task sessions and notification compatibility.
- Return token preserves group ID, optional singular task ID, first-task anchor and focused placement. A scroll offset is deliberately absent because no owned scroll-state value is exposed here.
- Regression test source added for grouped identity and invalid task ID sets; not run.


## 8. Daily Plan gateway integration — source complete

- The current Daily Plan session path now instantiates the typed gateway from the immutable launch request.
- Active session counts are loaded through the adapter and SET writes are routed through it with the captured date/context.
- The gateway carries the store's adjustTotal semantics, so presentation-only counter reset does not decrement cumulative totals. Full session completion remains on the existing resetActiveSession operation.
- All reader exit paths clear the adapter; legacy Daily Plan paths without a typed request retain their direct-store fallback.
- Instrumentation test source added for presentation-only reset. Not run.
- Next: route global-placement reads/writes through the same adapter, then build the replacement reader against the unified session contract. No route replacement, build, APK, emulator or device validation.


## 9. Global counter gateway integration — source complete

- MainActivity now reads the ordinary placement progress map through GlobalPlacementAdhkarSessionGateway.
- Standard reader increments/decrements/resets, completion undo, focus-mode counter mutations, and count preservation during target edits use the same adapter contract.
- The adapter still persists to the existing progress_<placementId> keys. Linked-widget refresh and counter analytics remain in their prior callbacks.
- Instrumentation test source covers global SET/decrement/reset against the legacy key; not run.
- Both progress scopes now have gateway-backed session operations. The replacement reader UI and route migration remain outstanding. Do not remove the old UI until the new reader carries over required behaviors and is validated.
- No build/APK/emulator/device run.
