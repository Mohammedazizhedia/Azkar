# Android Architecture Refactor & Optimization Plan

**Status:** Approved by the user on 2026-12-11.  
**Scope:** Full decomposition of `MainActivity.kt` and related Android application orchestration.  
**Acceptance invariant:** No existing feature or service behavior may be lost.

## 1. Current baseline

- Source baseline: encyclopedia-management feature branch, PR #98.
- Refactor branch: `refactor/compose-architecture-preserve-features-2026-12-11`.
- Review PR: [#103](https://github.com/Mohammedazizhedia/Azkar/pull/103), targets `main` and consolidates the complete feature diff from PR #98 plus the refactor; Draft and unmerged.
- Before the first extraction, `MainActivity.kt` contained 9,622 lines and 634,602 characters.
- First batches moved the shared `Dhikr` UI model to `presentation/model/DhikrUiModel.kt`, color/contrast helpers to `presentation/theme/ColorContrast.kt`, and editorial-status color mapping to `presentation/content/EditorialStatusColors.kt`. The current MainActivity source is smaller than its 634,602-character baseline; the exact current size is rechecked from GitHub before handover.
- PR #103's selected source work is now represented in consolidated Draft PR #122. An earlier integration head passed exact-head CI run #48780475211; the latest source head must be checked independently. Do not treat an older green run as validation of later commits.

## 1A. Verified current Android integration inventory

The first source-level inventory shows that platform components already exist as separate files, but most application orchestration and feature state remain concentrated in `MainActivity.kt`.

- `MainActivity.kt`: 9,622 lines / 634,602 characters before the initial extractions; it contains the `MainActivity` launcher, `AzkarApp` orchestration, many persistence/repository constructions, feature state, screen routing and callbacks. A scan found 150 imports and 49 `show*`/return-state declarations (the latter includes dialogs and transient UI state, not only top-level routes).
- Existing platform/service files include `AdhanPlaybackService.kt`, `OutsideAppDhikrBubbleService.kt`, `PrayerAutomation.kt` (prayer alarm and boot receivers), `DailyPlanAlarmScheduler.kt` (Daily Plan alarm receiver), `WidgetRefreshWorker.kt`, `AzkarWidget.kt` and `AzkarWidgetReceiver.kt`.
- Other already-separated feature surfaces include Daily Plan, prayer dashboard, Quran reader/Download Center, Widget Studio, Hijri occasions, the content manager, and bubble/curtain overlays.
- The manifest currently declares notification, exact-alarm, boot, foreground-service, media-playback, special-use foreground-service and overlay permissions; it registers the Adhan and outside-app bubble services, prayer/Daily Plan/boot/widget receivers and FileProvider.
- The goal is not to duplicate or replace these services. The next pass must define explicit ownership/contracts between feature state, schedulers, receivers, workers and foreground services, then verify alarm IDs, PendingIntent identity, notification channels, boot/time/timezone rescheduling, permission gates and widget refresh semantics before changing any wiring.

## 2. Target architecture

The refactor will move toward explicit ownership boundaries. Package names are proposed; final names follow the existing Gradle/module conventions.

- **app / bootstrap:** application startup, dependency construction, platform capability registration.
- **navigation:** route definitions, navigation state, deep links, BackHandler policy and cross-feature navigation contracts.
- **core/model:** stable UI/domain presentation models that must not be redeclared inside MainActivity.
- **features/adhkar:** Dhikr experience, counters, completion/undo, favorites, notes, grouping, ordering, hidden/completed state and personalization.
- **features/content:** encyclopedia management, V11 import, editorial revisions, count rules, placement operations and Hijri occasion links.
- **features/dailyplan:** plan generation, task grouping, reminders, progress and date-scoped navigation.
- **features/quran:** reader, offline package lifecycle, Download Center, Quran wird and page progress.
- **features/prayer:** prayer calculations, dashboard, adhan scheduling and saved locations.
- **features/settings / appearance:** Settings Studio, design tokens, accessibility and home customization.
- **features/widgets:** Widget Studio, Glance providers, widget actions and refresh coordination.
- **platform/services:** Android foreground/background services, notifications, alarms, permissions, boot/time/timezone receivers, app shortcuts and external bubble/curtain integration.
- **data:** repositories, persistence adapters, migrations, backup/export and synchronization.

Do not create empty packages or move code merely to match this diagram. Each extraction must have a concrete owner and tests.

## 3. Non-negotiable compatibility invariants

Preserve:
- All existing screens, actions, navigation entry points, Back behavior and deep links.
- Dhikr IDs, placement IDs, source provenance, V11 asset bytes, count defaults, current counts, targets, favorites, notes, custom ordering, hidden/completed state and undo history.
- Daily Plan tasks, date boundaries, reminders, completion history, Hijri offsets, occasion matching and user edits.
- Quran package formats, signatures, page selection, installed-package fallback and download/install/remove lifecycle.
- Prayer calculation settings, time-zone behavior, alarms, adhan preferences and dashboard state.
- Widget IDs, action payloads, update scheduling and user layouts.
- Existing notification channel/IDs, PendingIntent request codes, service actions, receiver declarations, permission prompts and battery-optimization guidance.
- SharedPreferences keys, database schemas, file paths, backup/export formats and sync compatibility.
- RTL/LTR, Light/Dark, accessibility settings and tablet/phone responsive behavior.
- Existing Android application ID, signing identity, `VERSION` and `BUILD_NUMBER`.

The user’s existing V11 content remains the source of truth. Do not silently normalize, replace, or regenerate it.

## 4. Migration strategy

1. **Baseline and inventory:** map all composables, route flags, state variables, effects, callbacks, repositories, storage keys, Android components, services, receivers, widgets, permissions and workflows.
2. **Low-risk extraction:** move stable models and pure helpers without semantic changes. This is the current phase.
3. **Feature screen extraction:** move cohesive screens and local state together; preserve function signatures/callbacks until integration tests prove the new contract.
4. **State ownership:** introduce feature state holders/ViewModels only after identifying lifecycle, process-death and persistence expectations. Do not make ViewModels a cosmetic wrapper around a giant state object.
5. **Navigation decomposition:** centralize route contracts and back-stack behavior while preserving existing entry paths and return destinations.
6. **Service coordination:** define explicit service interfaces and a single source of truth for scheduling/refresh events; keep Android-specific lifecycle/permission behavior in platform adapters.
7. **Performance optimization:** measure recomposition, list work, IO, state fan-out, startup and service wakeups. Optimize only measured hot paths and preserve timing/UX semantics.
8. **Regression and integration:** exact-head CI, unit tests, Android test-source compilation, lint, source compatibility checks, then manual device acceptance.
9. **Consolidation:** merge stacked PRs sequentially only after each head is reviewed and verified. Do not merge the entire stack at once.

## 5. Required regression gates

- Counter target edits preserve completed progress; undo/restore remains exact.
- Reordering/moving/copying groups and placements preserves stable IDs and local numbering.
- Content import/review/approval/rollback preserves the previous active package on failure and never overwrites user state.
- Personal edits and ijtihadi count rules retain precedence and refresh behavior.
- Daily Plan task grouping, date rollover, reminders, progress and deep links remain unchanged.
- Hijri occasion matching, ±2-day offset, month/date/week rules and manual overrides remain correct.
- Quran absent/valid/corrupt package states, failed replacement, remove/install/refresh and selected page preservation remain correct.
- Prayer midnight, timezone/DST, app resume, prayer boundaries, countdown and adhan scheduling remain correct.
- Widget actions, refresh, configuration, reboot restoration and permissions remain correct.
- Services survive process recreation appropriately and do not duplicate alarms/notifications.
- RTL/LTR, font, density, contrast, scrolling and adaptive phone/tablet layouts remain correct.

## 6. Delivery boundaries

- Source refactor approval does not authorize feature deletion, product redesign beyond existing approved requirements, merge, APK generation, Release output, installation, or version/package/signing changes.
- CI success is not device acceptance.
- Keep PRs Draft until exact-head CI and review gates pass.
- Report every batch with files changed, behavior preserved, tests actually run, CI state, unresolved risks and next dependency.


## 1B. Consolidated candidate measurement — 2026-12-11

- Current `main` MainActivity baseline: **8,377 lines**.
- Consolidated PR #122 candidate after the verified cleanup batch: **9,248 lines**. It is **871 lines larger than main** because it also carries encyclopedia-management, occasion and integration feature code; this is not evidence of completed decomposition.
- The candidate MainActivity was 9,427 lines before porting the dead-composable cleanup; the current batch removed 179 unreachable lines. The XLSX importer went from 825 to 750 lines after removing two unreachable legacy helpers.
- The six small helper extractions #104–#109 removed only 115 lines from the earlier MainActivity snapshot. The full decomposition remains early-stage; state ownership, navigation, feature orchestration and service coordination are still concentrated in MainActivity.
- Safe cleanup from #92–#94 is included in PR #122 commits `afda1dbc016f6e0305152ce3bb908a076dc9ad9a` and `4a09e39fc9b9877f696d8155be91d1b3b7c3b2c4`. Standalone PRs remain open as provenance until the consolidated candidate is accepted.
- The exact current PR #122 head at this checkpoint is `4a09e39fc9b9877f696d8155be91d1b3b7c3b2c4`; exact-head CI is pending. Earlier successful CI on `bad5657...` does not validate the cleanup batch.
- The membership matrix still needs safe explicit Move/Copy semantics, independent empty-group definitions and the approved count policy. Do not merge or expand this stateful UI until #2/#14/#114 gates are satisfied.
- No APK, Release output, merge or physical-device acceptance is claimed.

