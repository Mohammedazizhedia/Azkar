# Baseline Architecture Map — 2026-12-11

## Verified build/module structure
- Gradle root project: `Azkar`.
- Included Gradle module: `:androidApp` only.
- Android implementation: Kotlin + Jetpack Compose + Material 3 + Glance App Widgets.
- Toolchain: Android Gradle Plugin 8.7.3, Kotlin 2.0.21, Gradle wrapper/configured CI Gradle 8.9, JDK 17, compile/target SDK 35, min SDK 26.
- No HarmonyOS/ArkTS module is present in the inspected baseline tree. HarmonyOS is a separate deliverable and must not be represented as already implemented.
- Application namespace/ID: `ai.bfb.azkar`.
- `VERSION=0.3.0-dev`; `BUILD_NUMBER=10`.
- Debug application ID suffix is `.debug`; release signing configuration exists in Gradle but release artifacts are prohibited by current project instructions.
- Quran.ws QVP AAR is downloaded by a Gradle task and checked against a pinned SHA-256 before use.

## Baseline source concentration
- `MainActivity.kt`: **8,377 lines** (blob `a84cf420663a6021208c8e4bf54cacc8c89e797a`).
- The baseline tree has 197 Kotlin source/test files total; the source tree also contains domain, data, presentation-like UI files, platform services, and tests under the same Android module.
- A formal package-level dependency map does not yet exist. Package names alone are not proof of architectural isolation.
- Current architecture documentation (`docs/ARCHITECTURE.md`) describes target logical boundaries, but explicitly records that MainActivity remains concentrated and several contracts are not fully wired.

## Logical areas observed in source tree
1. App shell/navigation and Compose screens.
2. Dhikr/content domain models, validation, importers, local content storage.
3. User preferences, counter progress, favorites, notes, visibility/trash, group ordering.
4. Daily Plan scheduling, closure, alarms, progress, calendar.
5. Prayer calculation, dashboard, accountability, automation, Adhan service.
6. Quran text/package/catalog verification, download workers, Madinah page storage/renderer.
7. Widgets/Glance, Widget Studio, content catalog and renderers.
8. Bubble/curtain overlays and activation policies.
9. Theme/design tokens, typography, fonts and visual components.
10. Unit tests and Android instrumentation tests.

## Dependency direction to enforce in the rebuild
- Presentation -> domain contracts/use cases.
- Data -> domain contracts; platform-specific storage/Android APIs stay in data/platform adapters.
- Domain must not depend on Android Context, Compose, UI classes, or Android framework types.
- Platform services (alarms, notifications, overlays, Glance, location, audio) must be behind narrow interfaces where practical.
- Content schema/import/export must be a separate concern from user-owned counter/progress/preferences.
- Quran text and Madinah page assets retain independent source/provenance contracts.
- No Google Services/SDK may be introduced into the approved no-Google mode.

## High-risk boundaries before decomposition
- MainActivity navigation/state/callback surface (8,377 lines).
- User data persistence and preference key compatibility.
- Canonical content vs user-owned edits/order/counts.
- Prayer/Daily Plan shared scheduling and accountability.
- Quran signed catalog, package integrity, and offline page store.
- Widget actions and external bubble/curtain service lifecycle.

## Next architecture work
- Build a call-site and ownership map for MainActivity responsibilities.
- Map each repository and domain type to its consumers and persistence keys.
- Identify side effects and lifecycle owners (alarms, services, receivers, workers, overlay).
- Define target module/package boundaries from verified dependency edges, not speculative folder names.
- Do not split MainActivity or move classes until its route/state/side-effect graph is documented.
