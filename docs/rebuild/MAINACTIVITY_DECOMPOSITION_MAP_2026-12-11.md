# MainActivity Decomposition Map — 2026-12-11

## Source facts
- Baseline: `main@189c471dcf6932bc8c57a896dddc6657093b8651`.
- File: `androidApp/src/main/java/ai/bfb/azkar/MainActivity.kt`.
- Blob: `a84cf420663a6021208c8e4bf54cacc8c89e797a`.
- Size: 8,377 lines / 555,464 characters.
- Static declaration scan found 85 top-level function declarations, 2 class declarations, and 61 property declarations matching the scan's state/repository patterns. This is a source inventory, not a complete call graph.

## Responsibility regions (line ranges are navigation aids, not safe extraction boundaries)

| Region | Approx. lines | Observed responsibility | Extraction risk |
|---|---:|---|---|
| App shell, repositories, settings and shared state | 338–1,200 | App root, repository construction, loading/persistence, user state, visibility/undo, daily-plan session routing, counter/widget sync | Very high |
| Drawer taxonomy and collection projection | 1,200–3,900 | Navigation drawer, categories/subgroups, group ordering, collection filtering, navigation state | Very high |
| Shared presentation components | 3,973–5,500 | Header, greeting, Dhikr card, bottom navigation, appearance, focus/statistics/settings dialogs | High |
| Content management/import/editorial UI | 6,285–7,338 | Import helpers, content manager, revision history, status/diff, target resolution, curtain action card | High |
| Trash, integrity, group-order helpers | 7,375–7,486 | Order scope, icon mapping, collection labels, trash and integrity UI | Medium |
| Home dashboard and card customization | 7,496–8,377 | Background image lifecycle, home dashboard, per-card overrides, semantic/illustrated icons, feature cards and quick actions | High |

## Named functions/components observed
- App root and state orchestration: `AzkarApp`, `reloadFocusSessionStorage`, `persistFocusSession`, `reloadAppSettings`, `persistAppSettings`, `reloadCustomGroups`, `persistVisibilityOperation`, `undoLatestVisibilityChange`, `restoreAllHiddenAdhkar`, `beginDailyPlanDhikrSession`, `exitDailyPlanDhikrSessionForBrowse`, `restoreHiddenAdhkarWhenReturningHome`, `syncDailyPlanDhikr`, `syncDailyPlanDhikrTargets`, `recordCounterEvent`, `refreshLinkedWidgets`, `undoLastDhikrCompletion`.
- Navigation/group behavior: `moveDrawerCategory`, `moveDrawerCategoryTo`, `moveSubgroupTo`, `moveCurtainDhikrTo`, `openGroupEditor`, `moveCustomGroup`, `moveCustomGroupTo`.
- Presentation: `Header`, `GreetingPanel`, `DhikrCard`, `BottomBar`, `NavigationItem`, `AppearanceSheet`, `FocusModeDialog`, `StatisticsDialog`, `SettingsDialog`.
- Content: `ContentManagementScreen`, `ContentStatusCard`, `ContentDiffSummary`, `resolveTarget`, `ContentIntegrityCard`, `IntegrityMetric`.
- Home dashboard: `HomeDashboardScreen`, card-style helpers, `HomeDashboardSemanticIcon`, `HomeIllustratedIcon`, `AuroraProgressCard`, `AuroraFeatureCard`, `HomeDashboardTile`, `HomeQuickAction`.

## Safe decomposition order (proposal; no code movement authorized by this map alone)
1. Extract pure formatting, contrast, icon and ordering helpers with tests and no UI-state ownership.
2. Extract independent data/domain operations behind existing contracts; preserve storage keys and behavior.
3. Extract leaf UI components (e.g. stable card/panel components) with explicit parameter contracts.
4. Extract content-management and home-dashboard screens only after state and repository ownership are externalized.
5. Extract navigation/drawer only after mapping every destination, deep link, widget/bubble action and return path.
6. Rework the app root last, preserving the single source of truth for app-level navigation and state transitions.

## Required call graph before extraction
For each region, map:
- declarations and all call sites;
- state reads/writes and persistence effects;
- repository/service dependencies;
- navigation routes and return paths;
- coroutine scopes, launchers, receivers, alarms and widget side effects;
- test coverage and current gaps.

## Hard safety rule
Do not split by line ranges, move functions based on names alone, or replace MainActivity wholesale. Preserve an untouched source reference and validate behavior at every extraction step. No code was changed as part of this mapping.
