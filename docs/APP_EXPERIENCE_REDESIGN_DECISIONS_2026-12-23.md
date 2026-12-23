# Azkar — App Experience Redesign Decisions & Closed Execution Plan

**Date:** 2026-12-23  
**Authority:** User-approved product decisions  
**Source audit baseline:** `main` @ `92585c8f9c53e86ec5700e03ffd6998825ea3892`; the latest recorded APK artifact remains Build 21  
**Execution status:** Product scope locked; Phase 0 audit closed; typed Adhkar launch contract and separate progress gateways implemented on main; validation pending  
**Build policy:** No APK/build or emulator until explicitly requested or required by an agreed validation gate.

## 1. Locked product decisions

| Area | Decision | Product consequence |
|---|---|---|
| Home | **Four** | Four first-class destinations: Prayer, Mushaf/Quran, Adhkar, Daily Plan. |
| Daily Plan | **All** | One day-oriented task dashboard for prayer, Quran, morning/evening adhkar, daily/user groups and awrād, plus custom tasks. |
| Adhkar experience | **Replace** | The old Adhkar browse/read UI is not retained as a parallel or fallback experience. Every route opens the new experience directly. |

These are closed decisions, not options awaiting another selection.

## 2. Product structure

### Home — four destinations
- **Prayer:** prayer times, next/previous prayer, accountability and prayer-related calendar entry points.
- **Mushaf/Quran:** continue reading, daily wird and khatma progress. Preserve the accepted Mushaf design; do not reopen its visual work as part of this redesign.
- **Adhkar:** collections, user groups, favorites and personal awrād, entering the new Adhkar experience.
- **Daily Plan:** today's unified tasks and completion overview.

Home is the navigation hub, not a second task engine. Daily Plan remains independently reachable and owns the day-level task view.

### Daily Plan — unified daily task dashboard
The plan presents one coherent list/timeline grouped by suitable periods or task domains, with:
- Morning adhkar and evening adhkar.
- Daily adhkar collections and user-created groups (including multiple groups such as Daily 1 / Daily 2).
- Quran targets (surah, juz, hizb or page range) and reading progress.
- Five obligatory prayers and enabled prayer routines/accountability items.
- User-created/custom tasks and recurring items.

Each task has one primary action and a clear state: not started, in progress, completed, or unavailable with a useful reason. Opening an Adhkar task launches the new reader directly with its task/group context; completion returns to the same plan date and scroll position. Quran tasks open the correct reading range; prayer tasks open the relevant prayer/accountability context. No legacy Adhkar screen or extra “open new design” button may appear in these flows.

Keep current operational-day settings, recurring rules, duplicate suppression, group-scoped progress, completion/undo and closure/archive semantics. Do not build a parallel task database.

### Adhkar — one continuous experience
1. **Collections and groups:** clear hierarchy for source collections, subgroups, user groups, favorites and personal adhkar; fast search/filter; stable ordering and selection.
2. **Group contents:** consistent compact cards/rows with readable Arabic, source/virtue metadata, target count and completion state; no inconsistent legacy card variants.
3. **Focused reader:** one dhikr at a time or a deliberate continuous sequence, prominent Arabic text, source/virtue on demand, target vs completed count, fast counter controls, previous/next, hide/restore and session progress.
4. **Context-aware launch:** reader receives source placement IDs, group/progress-context ID, target overrides, date/task identity and return destination. Daily Plan, Prayer, Home shortcuts and group browsing use the same reader entry contract.
5. **Return behavior:** return to the originating screen/date/group and restore scroll/selection without reloading the full content tree unnecessarily.

Visual direction remains Emerald Sanctuary: deep matte surfaces, restrained non-glossy gold, refined Islamic geometry, tactile 3D cards used with restraint, strong Arabic typography, light/dark support, compact adaptive layouts and accessible motion controls.

## 3. Audit baseline on main

- The current source audit baseline is `main` @ `92585c8f9c53e86ec5700e03ffd6998825ea3892`. Build 21 remains the latest recorded APK artifact; the intervening commits are documentation-only.
- Build 21 introduced paired 3D cards in the Adhkar collection browser and Daily Plan group chooser. It did not replace the complete Adhkar reader experience.
- `MainActivity.kt` currently routes Daily Plan's `onOpenAdhkar` callback through the legacy Adhkar browsing state (`adhkarBrowseLevel = 2`). This is a confirmed route that must be replaced by the new reader destination.
- `DailyPlanDashboardScreen.kt` defines task kinds covering morning/evening adhkar, user collections, free dhikr, Quran targets and prayer routines.
- `DailyPlanDashboardV2Preview.kt` contains the active V2 plan experience and existing authoring/projection/progress/closure/calendar integrations.
- Reusable foundations include `azkar-encyclopedia-v11.source.json`, the user dhikr group repository, group-scoped progress stores, ijtihadi count rules, visibility history, Prayer Dashboard and Quran Reader.
- Build 21 workflow run `51347295602` completed successfully as an APK-only run. No tests or emulator were run for that artifact. User visual acceptance is not established by CI.

## 3A. Phase 0 — Confirmed route inventory (2026-12-23)

| Entry point | Current mainline behavior | Required target |
|---|---|---|
| Home morning/evening/after-prayer/favorites | Sets collection + browse level and opens legacy Adhkar hierarchy/list | Launch the new collection/group/reader route directly with correct collection context |
| Bottom navigation → Adhkar | Clears competing destinations but keeps current legacy browse level/state | Open the new Adhkar landing/collection experience predictably |
| Daily Plan V2 group action | `onOpenAdhkar` resolves placement IDs and target overrides, begins date/group session, then sets `adhkarBrowseLevel = 2` | Open new reader directly; preserve ordered placement IDs, group progress context, target overrides, task date and return location |
| Daily Plan V2 inline dhikr cards | Cards remain visible; a separate group-level “عرض المجموعة” TextButton also opens the list | One clear task action; remove the extra transition button and open the relevant reader context directly |
| Prayer Dashboard → post-prayer adhkar | Sets prayer session IDs and legacy browse level 2; boolean return flag restores Prayer Dashboard | Open same new reader with Prayer return context |
| Daily Plan notification | Scheduler sends `open_daily_plan`, task ID, dhikr ID and date to MainActivity; launch resolver starts the legacy route | Preserve notification/deep-link contract through a backward-compatible reader context adapter |
| In-app / outside-app bubble | Separate overlay surfaces with their own current-dhikr selection and service notification | Keep optional; provide an explicit “open in reader” action that hands off to the same reader route |

### Home and navigation structure gap
Current `AzkarBottomNavigation` exposes Home, Adhkar, Prayer, Quran and Settings. Daily Plan is absent from the primary bar. Current `HomeDashboardScreen` is a large vertically scrolling dashboard with many quick-action cards, rather than the approved four first-class modules. New navigation should expose Prayer, Quran, Adhkar and Daily Plan as the four primary destinations; Settings remains a secondary utility entry.

### Daily Plan integration gap
The V2 task model already covers morning/evening adhkar, user collections, free dhikr, Quran targets and prayer/routine tasks. Do not add a parallel task model. The current V2 group header has a separate group-open button while individual adhkar cards are also displayed. The redesign should make the task/group itself the direct launch affordance and return to the same date, workspace and scroll position.

### Performance review — hypotheses only
- MainActivity is a large route/state owner; route flags and Adhkar session state are coupled in one composition.
- HomeDashboard updates a clock every second for prayer countdown; plan completion snapshot is keyed by minute; Home progress callbacks derive counts by filtering the full Adhkar list.
- Adhkar content is filtered/ordered in MainActivity and rendered through a LazyColumn; list virtualization exists, but the state/derived-data boundaries need profiling.
- These are inspection candidates, not confirmed runtime bottlenecks. No profiler, emulator or physical-device measurement was run.

### External entry-point confirmation
The current Glance widget exposes linked-counter increment/decrement only; no route to the reader was found. The outside-app bubble service owns an overlay and persistent stop/restore notification, but no reader-launch action. The Daily Plan reminder notification is the external deep link that must preserve its task ID, dhikr ID and date contract.

## 4. Data and compatibility invariants

- V11 canonical Arabic text, references, provenance, canonical IDs and placement IDs are read-only during UI redesign.
- One canonical dhikr may appear in multiple groups/placements; preserve each placement's identity, order and group-scoped target/progress.
- Preserve existing progress, target overrides, ijtihadi rule precedence, favorites, notes, hidden/restore history and Trash semantics.
- Do not collapse group-specific counters into canonical global counters.
- Keep the existing Daily Plan V2 stores, migration journals, projection coordinator, operational-day rules, recurrence and closure archive. Extend only through backward-compatible changes if the audit proves they are necessary.
- Preserve package ID `ai.bfb.azkar.debug`, version/signing continuity and the stable signing certificate. No key or package changes.
- Do not regress the accepted Mushaf implementation or existing Prayer Dashboard behavior.

## 5. Closed execution roadmap

### Phase 0 — Source audit and route inventory (current)
- [x] Confirm exact main head and Build 21 baseline.
- [x] Confirm Build 21 workflow completed; record that it was APK-only with no tests/emulator.
- [x] Identify the Daily Plan → legacy Adhkar route seam in MainActivity.
- [x] Map primary routes: Home shortcuts, Adhkar bottom navigation, Daily Plan V2, Prayer Dashboard and Daily Plan notification deep link.
- [x] Check external widgets and bubble: widget currently has linked-counter increment/decrement actions only; outside-app bubble notification has stop/restore controls and no in-app reader launch.
- [x] Record route matrix and confirmed legacy-route seam.
- [x] Complete screen/state ownership, return/back-stack, repository/ID/counter and performance hotspot inventory; see [state/data audit](APP_EXPERIENCE_STATE_DATA_AUDIT_2026-12-23.md).
- [x] Prepare the pre-migration regression checklist and typed launch-context proposal.
- [ ] Complete implementation-readiness review and confirm the exact first source batch before changing user-facing routes.

### Phase 1 — Unified navigation contract and new reader shell
- Define one typed launch context for source collection/group, ordered placement IDs, progress-context ID, target overrides, task date and return destination.
- Build the new reader shell as the only Adhkar reading destination.
- Redirect all known entry points to that shell; remove legacy-screen fallback paths after equivalent behavior is covered.
- Preserve back/return state and support phone/tablet adaptive layouts.

### Phase 2 — Rebuild the Adhkar experience
- Rework collection/group discovery and hierarchy as one coherent system.
- Rebuild group contents and the focused reader; standardize cards, typography, count controls and navigation.
- Integrate hide/restore/history, favorites, notes, target rules, source metadata and personal adhkar.
- Keep the bubble/curtain as optional supporting affordances, not as a substitute for the core reader redesign.

### Phase 3 — Daily Plan integration
- Make the dashboard the single daily task overview across prayer, Quran, adhkar and custom tasks.
- Ensure each Adhkar task opens the new reader directly with correct date, group and independent progress context.
- Ensure task completion updates the plan and returns to the same date/position.
- Verify morning/evening defaults, multiple user groups, duplicate suppression, recurrence and operational-day boundaries.

### Phase 4 — Home and cross-module integration
- Consolidate the home navigation around the four approved destinations.
- Connect Prayer and Mushaf to the same navigation/return conventions without reopening accepted Mushaf visuals.
- Verify prayer-related adhkar open the new reader directly and return to the right prayer context.

### Phase 5 — Performance, accessibility and regression closure
- Profile and reduce content reloads, unnecessary Compose recompositions and expensive transition work.
- Keep counter updates isolated from unrelated screen state; lazy-load large group content; preserve scroll and reader position.
- Validate smooth transitions, RTL gestures, large Arabic text, reduced motion, battery/RAM behavior and phone/tablet density.
- Run targeted unit/instrumentation/UI checks and Android compile/lint when authorized.
- Produce an APK only at the agreed user validation checkpoint; no emulator unless explicitly requested.

## 6. Parallel work lanes (safe, coordinated)
- **Navigation lane:** route inventory, launch context and back-stack/return contract.
- **Adhkar lane:** reader and collection UI inventory, state/performance hotspots.
- **Daily Plan lane:** task-kind coverage, projection/progress/closure contracts and direct-open behavior.
- **Regression lane:** V11 data, group-scoped counters, prayer/Quran contracts and existing test coverage.

The lanes are audit/design work first. Source changes must be serialized where they touch MainActivity or shared navigation state; no conflicting parallel edits.

## 7. Acceptance gates
- No route from Home, Daily Plan or Prayer opens the retired Adhkar UI.
- Adhkar tasks open the new reader directly with the correct ordered placements, target rules, date and group-specific progress.
- Completion, partial progress, undo, hide/restore and returning to the plan are lossless.
- Multiple user groups remain independent; source content and stable IDs are unchanged.
- All daily task domains appear in one plan and open their correct module.
- Home exposes the four approved destinations.
- No duplicate old/new screens or extra transition buttons remain.
- Targeted tests and build checks pass before an APK validation request; physical-device visual acceptance remains separate from CI.

## 8. Current stop point
**The first source implementation slice is committed on `main`:** typed launch/return request, separate counter adapters, test source and Daily Plan/notification request capture. The legacy reader remains active. Focused tests/build were not run. Next is to complete stable Daily Plan return metadata (task/group/scroll) before migrating direct navigation; then integrate Prayer and Home entry points and replace the legacy Adhkar experience. No APK/build or emulator is authorized.
