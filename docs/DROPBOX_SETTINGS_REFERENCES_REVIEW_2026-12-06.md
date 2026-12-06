# Dropbox Settings References — Technical Review
**Review date:** 2026-12-06  
**Repository reviewed:** `Mohammedazizhedia/Azkar`, branch `main`  
**Current source checkpoint inspected:** `main` (settings model/repository, manifest, Gradle configuration)  
**Disposition:** Use as a requirements/reference source only. Do not copy either document verbatim.

## 1. Sources inspected
1. `المطلوب - البرومت المنظم لتطبيق أذكار.md` — Dropbox path `/AZKAR/Settings/`; last modified 2026-12-06 15:11 UTC.
2. `جميع الأكواد والتعديلات المجمعة - تطبيق أذكار.md` — Dropbox path `/AZKAR/Settings/`; last modified 2026-12-06 15:11 UTC.

Both shared links resolve to public, view-only Dropbox files with download allowed. Their extracted text was reviewed.

## 2. Executive decision
- **Keep:** useful requirements for a settings experience, Arabic-first language/RTL intent, theme selection, font controls, reduced motion, haptics, and a user-controlled floating dhikr bubble as an optional future feature.
- **Do not transplant:** the supplied code assumes an older project snapshot and a different source layout/API contract. The live project already has a richer settings domain model and a `SharedPreferencesSettingsRepository`; replacing it with the supplied `AppSettings`/`SettingsRepository` would regress functionality and risk preference loss.
- **No Quran placeholder replacement:** current project documentation and source tree are beyond the placeholder state described in the first file. The supplied placeholder Quran screen must not replace the current reader/package work.
- **No HomeScreen replacement:** the sample home screen is a minimal four-card skeleton and would discard existing Home/Daily Plan functionality.
- **No version/package edits:** the links claim build 6 and describe the older `app/` source tree. The current project uses `androidApp/`, root `VERSION` and `BUILD_NUMBER`, and application ID `ai.bfb.azkar`. Current project baseline is 0.3.0-dev/build 10.

## 3. Compatibility findings

| Supplied item | Finding against current repository | Decision |
|---|---|---|
| `app/src/main/...` paths | Current Android module path is `androidApp/src/main/...`. | Reject paths; map concepts to current files only. |
| New `AppSettings` / `SettingsRepository` using Preferences DataStore | Current app has a platform-neutral `domain.settings.AppSettings` and `SharedPreferencesSettingsRepository` with extensive persisted fields and legacy-key compatibility. | Do not introduce a second settings store or parallel source of truth. |
| Proposed theme list of 16 | Current `ThemeId` already exposes 30 named theme IDs, with appearance mode and screen-specific Home customization. | Do not replace or truncate current themes. Review naming/palette coverage against existing tokens. |
| Proposed font controls | Current model already includes global/Quran font scales, font family choices, adhkar font family/spacing, line spacing, and accessibility bounds up to 2.0. | Reuse existing model and test UI binding/persistence/preview. |
| Proposed settings screen | The sample renders all themes as a long list, has a theme card with no content, does not expose all repository settings, and does not provide reset/inheritance/preview flows. | Do not copy. Rework the current Settings Studio as collapsible, icon-led RTL sections. |
| Proposed Home screen | Replaces the home with only morning/evening/prayer/Quran cards and omits current dashboard and Daily Plan behavior. | Reject replacement. |
| Quran placeholder | Explicitly says no verses/data; this is stale relative to current Quran/offline package work. | Reject. |
| New Gradle dependencies | Sample assumes a different module and older dependency baseline; current module already declares Compose, Material 3, Glance, WorkManager, etc. | No dependency addition without checking current resolved graph and actual missing symbols. |
| FloatingBubbleService | Feature is not currently declared in the inspected manifest. Sample is only a prototype and does not wire the saved settings into service lifecycle. | Treat as a separate opt-in feature, not a settings-only toggle. |

## 4. Specific technical risks in the supplied code

### Settings and themes
- Two competing persistence implementations would create split-brain settings and migration ambiguity.
- The sample's `settings.json` asset is used as defaults, but there is no schema migration strategy for the current app's existing preferences.
- Theme selection UI uses the current theme's card styling for every theme preview, so it does not faithfully preview each palette.
- The settings screen has no complete reset-to-default or inherit-global behavior, despite current app support for Home-level overrides.
- Reduce-motion, haptics, glass controls and several other settings are absent from the sample UI even though some are in its model.
- The sample's font ranges differ from the current model's accessibility bounds; current domain validation must remain authoritative.

### Floating bubble / Android runtime
- Overlay permission is special user approval: declare `SYSTEM_ALERT_WINDOW`, send the user to `Settings.ACTION_MANAGE_OVERLAY_PERMISSION`, and verify `Settings.canDrawOverlays()`. A toggle alone cannot grant it.
- The sample declares `specialUse` foreground service. Android 14+ requires a suitable foreground-service type and its permission; special-use justification is reviewed for Play distribution. This is not a generic permission to keep arbitrary background work alive.
- Current app targets SDK 35. Android 15 narrows the overlay-based background-start exemption: when relying on it, the overlay must already be visible before starting the foreground service. The start flow must be user initiated and tested against background-start restrictions.
- The sample starts foreground mode in `onCreate()` without showing the complete start/stop/permission state machine. It has no persistent stop action, no settings-driven service reconciliation, and does not use its stored interval or size settings to change behavior.
- Notification channel/icon, service teardown, process recreation, permission revocation, battery restrictions, and Huawei behavior need explicit design and tests.
- A persistent overlay can interfere with other apps and is not appropriate as an always-on default. Keep disabled by default and make its behavior transparent and easy to stop.

## 5. Accepted requirements to carry into Settings Studio
1. Arabic-first labels and true RTL layout; English may be enabled only through the app's supported localization path.
2. Collapsible sections with an icon, title, concise explanation, and clear current value.
3. Global appearance: System/Light/Dark, theme palette, and accessible previews.
4. Typography: global, Quran, and adhkar-specific font controls, with bounded scale and line-height previews.
5. Accessibility and interaction: reduce motion, haptics, touch-friendly controls, contrast-safe palettes.
6. Screen-specific appearance: Home/card overrides should explicitly support Follow global / Custom and a one-tap reset to inherited values.
7. Every control must be connected to the existing repository, persist across process restart, and have a test for its read/write path.
8. No user preference migration or destructive reset without preserving the existing values and adding migration tests.

## 6. Work assignment and acceptance gates
**Project Manager / Integrator**
- Own the decision not to transplant stale code.
- Keep this review linked from the task board and roadmap.
- Approve only minimal changes against the current settings model.

**Settings Studio specialist**
- Build a control-to-model matrix for every visible setting: UI control → domain field → repository key → default → preview effect → reset/inheritance behavior.
- Identify settings that exist in storage but have no visible UI, and controls that are visible but have no behavior.
- Add/extend repository round-trip, migration, RTL, reset, and preview tests before UI changes.
- Reuse existing settings domain types and repository; no parallel DataStore store.

**Android runtime / permissions specialist**
- Prepare a separate technical proposal for the floating bubble.
- Include Android 12–15 background-start behavior, overlay consent, Android 14+ foreground service declarations, notification permission/channel, stop path, process death, and Huawei vendor behavior.
- Do not implement or enable the feature until the project owner approves the user-facing behavior and QA plan.

**QA / accessibility specialist**
- Validate Arabic RTL, font scaling, contrast, touch targets, TalkBack labels, landscape/tablet density, and persistence after process death.
- No feature is accepted based solely on compilation.

### Acceptance criteria
- No duplicate settings source of truth.
- Existing stored preferences remain readable and unchanged by the review.
- All visible settings have working behavior and persistence.
- Theme and typography previews reflect the actual selected values.
- Per-screen/per-card overrides clearly inherit and reset.
- Floating bubble remains absent/disabled until its permission, lifecycle, security, and compatibility design passes review.

## 7. Official Android references checked
- `SYSTEM_ALERT_WINDOW` requires explicit user approval through the overlay management screen and can be checked with `Settings.canDrawOverlays()`: https://developer.android.com/reference/android/Manifest.permission
- Android 14+ foreground services require an appropriate type and corresponding declaration: https://developer.android.com/about/versions/14/changes/fgs-types-required
- `specialUse` is for valid foreground-service cases not covered by other types and requires a manifest subtype explanation: https://developer.android.com/about/versions/14/changes/fgs-types-required
- Android 15 requires a visible overlay when relying on the overlay exemption to start a foreground service from the background: https://developer.android.com/develop/background-work/services/fgs/restrictions-bg-start

## 8. Final status
**Review complete. Code transplant rejected.** The links contain useful ideas but their implementation is stale and incompatible with the current repository architecture. The next safe action is a focused Settings Studio audit and a separate floating-bubble feasibility proposal. No APK build was started and no application source code was changed as part of this review.
