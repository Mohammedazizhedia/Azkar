## Widget canvas multi-add reliability — 2027-01-02
- [x] Centralize new-element placement in the domain layout engine.
- [x] Prevent Add and Copy from exceeding 24 canvas cells or wrapping over existing items.
- [x] Add regression coverage for 24 distinct positions and overflow refusal.
- [ ] Pass exact-main CI and verify saved/reopened layouts on a physical launcher.

## Widget Factory preview parity and theme discoverability — 2027-01-02
- [x] Show the theme gallery even while follow-app inheritance is enabled; choosing a palette switches only the selected widget to independent appearance.
- [x] Preview saved dhikr/free text content instead of displaying only generic element-kind labels.
- [x] Apply saved element text/background colors and opacity in the editor preview.
- [ ] Verify exact main with unit tests, Android test compilation, Kotlin debug/release compilation, and lint.
- [ ] Add regression tests for repeated additions and saved theme/color/content round trips.
- [ ] Compare editor preview against Glance output at actual launcher sizes and validate on Huawei/HarmonyOS plus a standard Android launcher.
- [ ] Keep old DashboardWidgetElement decoding isolated as migration compatibility until safe retirement is proven.

## Widget Factory additions, themes, colors, and legacy isolation — 2027-01-02
- [x] Fix the exact-main Kotlin compile blocker in WidgetFactoryCanvas caused by nested implicit height receivers.
- [x] Make new canvas elements use a three-column staggered placement and increasing z-order; show the current element count. Preserve existing saved element coordinates.
- [x] Replace the hidden English-only independent-theme dropdown with an Arabic palette gallery and visible swatches for every supported widget theme.
- [x] Surface quick text/background color presets alongside the existing per-element HEX controls.
- [x] Keep the old DashboardWidgetElement renderer/decoder as compatibility fallback only; do not delete migration support or create a parallel provider/store.
- [ ] Run exact-main unit tests, Android test compilation, Kotlin debug/release compilation, and lint.
- [ ] Add regression coverage for repeated element additions, stable save/reload, theme selection, and color persistence.
- [ ] Validate real Glance output, widget resize/clipping, Arabic typography, multiple instances, and counter/Daily Plan synchronization on a physical phone/tablet.
- [ ] Archive/remove old compatibility implementation only after migration and fallback tests prove it is unused and safe. No APK until the Widget Factory acceptance gate is complete and explicitly authorized.

## Settings save-recovery compile repair — 2027-01-02
- Verification trigger commit follows the corrected source and test commits; check Actions against this exact head.
- [x] Move `shouldApplySettingsRecovery` into the existing `SettingsFlowPolicy` object; remove the stray duplicate top-level declaration that caused the Kotlin parser error.
- [x] Move `settingsRecoveryAppliesOnlyWhileItsFailedSaveIsStillTheLatestRequest` inside the existing test class.
- [ ] Verify exact main with unit tests, Android test compilation, Kotlin debug/release compilation, and lint. No APK or emulator.
- Recovery helper now guards the post-suspend durable snapshot reload so an older failed save cannot overwrite a newer request.

## Appearance Studio single-shell routing — 2027-01-01
- [x] Route the Adhkar reader's appearance entry point into the existing SettingsDialog Appearance Studio destination.
- [x] Remove the standalone appearance modal route; keep the complete existing AppearanceSheet controls embedded in the shared settings shell.
- [x] Bind Home appearance draft lifetime to Settings open/close; retain image import cleanup and existing apply/cancel persistence behavior.
- [ ] Add targeted regression coverage for entry-point routing and draft/import lifecycle.
- [ ] Run exact-main verification (unit tests, Android test compilation, Kotlin compilation, lint); no APK or emulator.
- Verification trigger: [verify] docs commit after code commit 2b590697ffebdb059cd9d1757080de7f374631a8.

## Settings hub navigation integration — 2027-01-01
- [x] Add a dedicated Appearance Studio destination to settings navigation while keeping the existing complete AppearanceSheet implementation and its callback.
- [x] Distinguish general settings from appearance settings in the navigation labels.
- [ ] Exact-main CI verification of commit `b455b38ffd723f52b0fc0ae5879643528eb757ff`.
- [ ] Continue integrating the AppearanceSheet into the same navigation shell only after all callbacks and state inputs can be passed losslessly; preserve its reset/apply/cancel behavior.

## Settings hub parity audit — 2027-01-01
- [x] Inspect exact current `SettingsDialog`, `AppearanceSheet`, `AppSettings`, and `SharedPreferencesSettingsRepository` on `main`.
- [x] Inventory all eight active settings sections and the complete appearance/home/typography/theme/icon/glass/accessibility controls before UI replacement.
- [x] Confirm the canonical settings contract is intentionally partial and other settings remain owned by their existing repositories/preferences; preserve these owners and their persistence semantics.
- [ ] Design the unified navigation shell around the existing settings owners without changing storage or dropping features.
- [ ] Add parity/source regression coverage for all eight sections, AppearanceSheet controls, save/apply/reset behavior, and settings entry-point navigation.
- [ ] Only after parity tests pass, migrate users to the unified shell and retire old surfaces. Exact-main verification required; no APK or emulator.

## Mushaf semantic icon integration — 2027-01-01
- [x] Replace the Mushaf identity/hero book glyph with the stable `QURAN_MUSHAF` semantic token.
- [x] Pass the existing persisted global `AppSettings.iconStyle` into the reader; line, filled, and subtle-3D artwork now follow the app-wide icon preference.
- [x] Keep contextual reader controls (menu, paging, play/stop, download, search, share, back) as action icons rather than creating redundant semantic tokens.
- [x] Verify exact main commit `65ff6c272cd7bff0f5f6833c88d7d309d0577c7c`: Kotlin compilation, unit tests, Android test compilation, and lint passed in Actions run `53052395319`. APK and emulator remained skipped.

## Icon system follow-up — 2027-01-01
- [x] Keep settings navigation on stable semantic tokens; no raw icon-ID strings in its section mapping.
- [x] Apply the persisted global icon style to the prayer settings shortcuts for prayer times, widgets, and Mushaf.
- [x] Keep generic transient actions (refresh, notifications, back, reorder, edit, delete, play, share) on Material icons; do not add semantic catalog entries without a stable product-level meaning.
- [x] Audit the existing Quran reader, prayer dashboard, widget studio, adhkar management, group manager, and Daily Plan screens. Their remaining Material icons are predominantly contextual actions and navigation controls, not missing semantic product icons.
- [ ] Verify the exact latest main commit with unit tests, Android test compilation, Kotlin compilation, and lint. APK and emulator remain disabled.

## Icon catalog and global style wiring — 2026-12-31
- [x] Fix the missing comma in the 26-entry semantic icon catalog that blocked Kotlin compilation.
- [x] Pass the persisted global `AppSettings.iconStyle` into `SettingsDialog`; settings-section icons now resolve through the selected line/filled/subtle-3D variant instead of being pinned to line style.
- [ ] Verify exact current `main`: unit tests, Android test compilation, Kotlin compilation, and lint. No APK or emulator.

## Icon coverage audit follow-up — 2026-12-31
- [x] Verify previous semantic catalog commit `8e23691788ab85db7a8809e8e0c5cbae763a9d35`: Actions run `53010571856` passed; APK job skipped.
- [x] Audit V13 icon metadata: 29 top-level groups and their subgroup records already supply icon glyphs.
- [x] Wire the existing V13 group/subgroup icon metadata into Adhkar navigation drawer tiles; keep Material fallback when metadata is absent.
- [x] Route Home dashboard Quran, settings, prayer-time, and collection icons through the existing catalog and global icon style.
- [ ] Migrate remaining icon consumers in Quran, prayer, settings, Widget Studio, and common actions through the one semantic icon catalog; do not create a parallel registry.
- [ ] Add targeted UI/source regression checks, then run exact-main tests, compilation, and lint. No APK until explicitly requested.

## Active closeout — full settings and icon replacement — 2026-12-31
- [x] Verify Build 49 on exact main: unit tests, Android test compilation, Kotlin compilation, lint, signing-key check, APK identity/version/certificate check.
- [x] Produce update-compatible Build 49 APK artifact: `azkar-debug-apk-9147`.
- [ ] Replace the active SettingsDialog/AppearanceSheet UI with the complete Emerald Sanctuary settings hub, preserving every current setting and action.
- [ ] Settings hub parity gate: preserve all eight current SettingsDialog sections (`general`, `day`, `experience`, `prayer`, `sources`, `quran`, `groups`, `items`) and the full separate AppearanceSheet controls before replacing either surface; do not adopt the supplied five-category reduced model.
- [ ] Audit every app and widget icon consumer; route active consumers through the semantic catalog and ensure the selected style resolves to genuinely distinct assets where specified.
- [ ] Add complete settings backup/import round-trip and malformed-input coverage.
- [ ] Design and test lossless persistence migration before changing the active settings repository.
- [ ] Remove obsolete settings UI and obsolete icon implementations only after all references, migration behavior, and regression tests are verified.
- [ ] Re-run exact-main CI and build a new update-compatible APK after this phase.
- Build 49 is a candidate for interim testing, not proof that the full settings/icon replacement is complete. Emulator and physical-device acceptance remain separate.

## Emerald Sanctuary settings/icon pack integration — 2026-12-31
- [x] Compare the supplied pack with the current settings, downloads, widget, icon, and resource architecture before adding code.
- [x] Confirm global appearance, icon style, theme palettes, accessibility/typography, and home appearance already live in AppSettings and the existing settings repository.
- [x] Confirm the current icon catalog/resolver and existing VectorDrawable resources; avoid adding duplicate catalog/resolver paths or references to nonexistent drawable resources.
- [x] Reject the sample fake download queue and side-channel widget sync as production implementations; keep Quran WorkManager downloads and native widget refresh as canonical paths.
- [x] Fix Home dashboard references to appSettings.iconStyle outside its scope by using the already-passed iconStyle parameter.
- [ ] Exact-main unit tests, Android test compilation, Kotlin debug/release compilation, and lint.
- [ ] Implement a complete AppSettings backup/import codec with round-trip and malformed-input tests.
- [ ] Plan and test a lossless SharedPreferences-to-DataStore migration across all existing settings keys before switching the active repository.
- [ ] Extend icon catalog coverage only for drawable assets that actually exist; test uniqueness and style fallback.
- No APK or emulator.

## Widget verification follow-up — 2026-12-31
- [x] Inspect failed exact-main run `52968327053`; the Kotlin errors were in Home dashboard icon-style plumbing (`appSettings` out of scope, extra arguments to `DeepObsidianHomeActionCard`, and local `vector` declared after its use), not in the Daily Plan counter ledger.
- [x] Pass the persisted global icon style through `HomeDashboardScreen` and `DeepObsidianHomeActionCard`; declare the semantic vector before the local composable uses it.
- [ ] Re-run exact-main unit tests, Android test compilation, debug/release Kotlin compilation, and lint. No APK or emulator.
- [ ] Physical launcher acceptance for Daily Plan sync, target cap, multi-instance behavior, and refresh.

## Widget Daily Plan counter — concurrent target protection — 2026-12-31
- [x] Move the target ceiling into the Daily Plan ledger mutation so concurrent launcher taps cannot race between a pre-read and increment.
- [x] Route decrement through the ledger's atomic zero-floor behavior.
- [x] Add a 40-concurrent-action instrumentation regression test for date/context-scoped active and cumulative counts.
- [ ] Exact-main unit tests, Android test compilation, Kotlin compilation, and lint.
- [ ] Huawei MatePad/phone acceptance for bidirectional plan progress and launcher refresh.
- No APK or emulator.

## Widget counter — Daily Plan V2 Adhkar integration — 2026-12-31
- [x] Reuse the existing counter card; do not add a second counter element.
- [x] Add a backward-compatible per-card opt-in for automatic Daily Plan Adhkar source.
- [x] Resolve today's OpenV2 Adhkar projection using the existing operational-day resolver.
- [x] Read the same date-scoped V2 ledger using canonical dhikr ID and group progress context.
- [x] Route widget increment/decrement actions to the Daily Plan ledger; keep manual counter behavior unchanged.
- [x] Add projection filtering/context deduplication and persistence regression coverage.
- [x] Exact-main unit tests, Android test compilation, Kotlin compilation, and lint — GitHub Actions run `52964600234` passed on `212afec24049266ba12667272e0c9d2612c1455c`.
- [ ] Huawei MatePad/phone acceptance for Daily Plan sync, multi-instance cards, and launcher refresh.
- [ ] No APK until Widget Factory and Daily Plan group-linking gates are closed and explicitly authorized.

## Hidden adhkar restoration scope correction — 2026-12-31
- [x] Keep hidden/dismissed placements in the canonical collection-scope membership set so restore/reset can resolve them.
- [x] Apply the same complete membership set to completed-list eligibility and hidden-count display.
- [x] Exact-main unit tests, Android test compilation, Kotlin compilation, and lint — GitHub Actions run `52964600234` passed on `212afec24049266ba12667272e0c9d2612c1455c`.
- [ ] Huawei MatePad/phone acceptance remains device-gated. No APK or emulator.

## Completed Adhkar re-entry verification — 2026-12-31
- [x] Queue completed-list reset when the app process backgrounds while an ordinary Adhkar reader is open.
- [x] Apply pending reset when the app returns to foreground without requiring a route or collection change.
- [x] Determine completion from persisted counter values; keep incomplete groups and special sessions unchanged.
- [x] Add domain tests for reset eligibility and preference opt-out.
- [x] Run exact-main unit tests, Android test compilation, Kotlin debug/release compilation, and lint — GitHub Actions run `52921092719` passed on `2aca728fdf9ba3cebe0e92a1beceb6c5b4011f77`.
- [ ] Verify on Huawei MatePad/phone that completed content returns with zeroed session counters while incomplete content resumes its previous counts.

## Final verification gate — Daily Plan + Widget Factory — 2026-12-31
- [x] Add V13 source groups to the Daily Plan saved-group picker through the unified group manager.
- [x] Verify persisted Daily Plan group rules and payloads by reloading the canonical rule store after save.
- [x] Persist multiple dhikr placement IDs in one widget counter card, retaining legacy single-ID compatibility.
- [x] Deduplicate canonical dhikr when adding individual items or whole saved groups to a widget counter.
- [x] Align Widget Studio preview and launcher dark mode with the app whenever follow-app-theme is enabled.
- [x] Render inherited widget backgrounds from the app theme rather than a stale per-widget preset.
- [x] Prevent Daily Plan failure cleanup from deleting a group after plan rules have already persisted references to it.
- [x] Run exact-main `[verify]` after the latest theme and selection changes: unit tests, Android test compilation, Kotlin debug/release compilation, and lint — run `52921092719` passed.
- [ ] Close any remaining Daily Plan link edge cases and confirm a saved V13 group appears correctly in the plan after reopening.
- [ ] Review widget multi-item counter layout, independent counters, theme inheritance/opt-out, and legacy config migration on the Huawei MatePad/phone.
- [ ] Build a new update-compatible APK only after the widget and Daily Plan gates above are closed; no emulator unless explicitly requested.

## Widget Factory closeout and Build 48 — 2026-12-31
- [x] One active Glance widget provider and the canvas-based Widget Studio are the current implementation; the obsolete legacy editor panel has been removed.
- [x] Preserve the old configuration decoder/renderer only as a migration fallback for existing saved widgets; do not remove it until an installed-device upgrade confirms migration safety.
- [x] Complete exact-main verification: unit tests, Android instrumentation test compilation, Kotlin debug/release compilation, and lint passed in run `52844514031` (commit `56afdf9186c6233c8860236623aec2a2c768a4bf`).
- [x] Integrate the MET Norway forecast source into both the widget and Home weather card using the saved prayer-dashboard location and shared repository/cache; no GPS permission or Google services.
- [x] Keep Quran widget content bound to installed Hafs package references, with per-widget configuration and app-theme inheritance enabled by default plus opt-out.
- [ ] Build and verify update-compatible Build 48 using the pinned installed-app signing certificate; emulator intentionally skipped.
- [ ] User acceptance on Huawei MatePad/phone: widget placement, weather sizing/location, font fallback, theme inheritance/opt-out, and saved-widget migration.

## Daily Plan group-linking regression — 2026-12-30
- [x] Refresh the canonical saved-group snapshot after successful Daily Plan mutations.
- [x] Preserve persisted plan members when a group snapshot is temporarily unavailable; do not treat a missing group as an empty group.
- [x] Add Compose instrumentation coverage for selecting a saved group and invoking the real Daily Plan link action.
- [x] Verify exact-main unit tests, Android instrumentation test compilation, Kotlin debug/release compilation, and lint — GitHub Actions run `52844514031` passed on `56afdf9186c6233c8860236623aec2a2c768a4bf`.
- [ ] Build update-compatible Build 48 with the pinned signing certificate; build requested on 2026-12-31. Emulator intentionally skipped per user request.

## Widget Factory — MET Norway weather integration — 2026-12-30
- [x] Select a global weather provider whose data may be used commercially under CC BY 4.0; use MET Norway Locationforecast 2.0.
- [x] Reuse the already configured prayer-dashboard location; do not request GPS/location permission or poll device location.
- [x] Implement HTTPS client, bounded JSON response parsing, identifying User-Agent, Arabic weather-code descriptions, temperature/humidity/wind/precipitation fields.
- [x] Cache by rounded coordinates, retain last successful response offline, apply six-hour refresh interval for Egypt/global forecasts, and back off failed requests.
- [x] Refresh only while a visible weather canvas element is configured; display attribution and data freshness.
- [x] Render current-estimate, next-hour, and multi-day forecast summaries in the widget canvas.
- [x] [verify] Exact-main unit tests, Android test compilation, Kotlin compilation, and lint passed in run `52844514031` on commit `56afdf9186c6233c8860236623aec2a2c768a4bf`.
- [ ] Confirm weather location flow and widget sizing on phone/tablet during Build 48 review.

## Widget Factory — canonical offline Quran verse binding — 2026-12-30
- [x] Select surah and ayah from the installed Hafs package metadata and ayah records.
- [x] Persist only `quran:<surah>:<ayah>` in each widget element; resolve verse text at render time from the installed package.
- [x] Load the package on IO and cache decoded data by package file modification time and size.
- [x] Show a clear install/selection state when package/reference is unavailable; do not use free-form text as canonical Quran.
- [x] Preserve historical free-form records while disabling new free-form Quran entry.
- [x] Confirm independent per-AppWidget-ID configuration and canvas rendering; remove obsolete development warning.
- [x] [verify] Exact-main unit tests, Android test compilation, Kotlin compilation, and lint passed in run `52844514031` on commit `56afdf9186c6233c8860236623aec2a2c768a4bf`.
- [x] Select MET Norway as the shared weather provider with explicit saved-location reuse, attribution, offline cache, and refresh policy.

## Optional widget theme inheritance — 2026-12-30
- [x] Follow the selected app theme by default, including the saved light/dark palette customization.
- [x] Add a per-widget setting to disable app-theme inheritance.
- [x] Preserve widget-level element colors and all other customizations when inheritance is disabled.
- [x] Keep older saved widget configurations compatible (default enabled).
- [x] Add configuration persistence regression coverage.
- [x] [verify] Exact-main unit tests, Android test compilation, Kotlin compilation, and lint passed in run `52844514031` on commit `56afdf9186c6233c8860236623aec2a2c768a4bf`.


## Theme override regression-test correction — 2026-12-30
- [x] Corrected the palette isolation test: an unrelated preset is resolved without passing the Emerald Sanctuary override; production callers select overrides by the active `ThemeId` from the single settings map.
- [ ] [verify] Re-run exact-main unit tests, Android test compilation, Kotlin compilation, and lint; no APK or emulator.
## Theme editor persistence and translucent-surface contrast — 2026-12-29
- Verification trigger: `[verify]` exact-main unit tests, Android test compilation, debug/release Kotlin compilation, and lint only. No APK or emulator.
- [x] Persist seven semantic colors for each selected preset's light/dark variants in the single canonical theme map.
- [x] Validate HEX values and safely ignore malformed persisted overrides.
- [x] Save and restore preset colors from Appearance Studio; clear overrides on global appearance reset.
- [x] Preview card title, secondary text, counter, accent, and button foreground.
- [x] Evaluate alpha-composited foreground and translucent surfaces against dark/light backdrops.
- [x] Add domain, persistence, palette-resolution, and translucent-background tests.
- [ ] [verify] Run exact-main unit tests, Android test compilation, Kotlin compilation, and lint.
- [ ] Review rendered text, numbers, icons, and button contrast on phone/tablet after the next user APK test.
- [ ] Build APK only after explicit request.

## Unified editable theme palettes — 2026-12-29
- Verification trigger: `[verify]` exact-main unit tests, Android test compilation, debug/release Kotlin compilation, and lint only; no APK/emulator.
- [x] One persisted customization map keyed by the 12 selectable presets; no parallel HEX color store.
- [x] Independent light/dark palette overrides for background, card surface, accent, primary/secondary text, deep emerald, and mid emerald.
- [x] Apply customized palette centrally to the app and Home dashboard.
- [x] Add HEX validation, save, live preview, and restore-original controls in Appearance Studio.
- [x] Add SharedPreferences persistence and selected-palette resolver tests.
- [ ] [verify] Run exact-main unit tests, Android test compilation, Kotlin compilation, and lint.
- [ ] Review all card types, icon roles, and action-button foregrounds across phone/tablet after the next user APK test.
- [ ] Build APK only after explicit request.

## Unified theme source and readable Home cards — 2026-12-29
- [x] Keep the 12 preset identities and light/dark pairs in the single `AzkarVisualTokens.paletteFor` registry.
- [x] Keep Home bound to the same persisted theme ID and app appearance mode; Home-specific controls remain layout/material/typography controls rather than a second color palette.
- [x] Resolve text contrast after alpha compositing and evaluate all supplied surfaces, including a best-worst-case fallback when AA is impossible across mutually opposite surfaces.
- [x] Add regression tests for multi-surface contrast, translucent foregrounds, and impossible mixed backgrounds.
- [x] Correct the theme studio description to match the 12 available identities.
- [ ] [verify] Run exact-main unit tests, Android test compilation, Kotlin compilation, and lint.
- [ ] Review actual card text, secondary text, counters, icons, and button foregrounds on phone/tablet after the next user APK test.
- [ ] Build APK only after explicit request.

## Daily Plan quick-completion action — 2026-12-29
- [x] Show “إتمام” for adhkar targets of 100+ while achieved is below target.
- [x] Place the action beside the achieved/target counter inside the card.
- [x] Preserve direct completion-to-target behavior and hide the action after completion.
- [ ] [verify] Verify exact-main compile, tests, Android test compilation, and lint.
- [ ] Build APK only after explicit request.

## Daily Plan tree and group-link restoration — 2026-12-29
- [x] Restore group creation from V13 tree selection (regression introduced by the saved-groups-only change).
- [x] Keep explicit linking of previously saved unified-manager groups.
- [x] Render V13 collections and every subgroup collapsed by default; expand collection, subgroup, then individual adhkar.
- [x] Allow selecting full collection, subgroup, or individual dhikr; preserve multi-membership identity without duplicate selection.
- [x] Normalize legacy aliases and validate complete membership before linking; rollback a newly created group if rule persistence fails.
- [x] Require schedule time; keep end date optional and use the shared calendar.
- [ ] [verify] Run Kotlin unit tests, debug/release compilation, Android test compilation, and lint on exact main.
- [ ] Build APK only after explicit request.

## V13 terminology and exact-main verification — 2026-12-29
- Verification trigger: exact-main unit tests, Android test compilation, Kotlin compilation, and lint only; no APK/emulator.
- [x] Use V13 terminology for all source group selections and validation errors.
- [ ] Verify latest main: unit tests, Android test compilation, Kotlin compilation, and lint.
- [ ] Confirm daily-plan group links persist and reopen with the same members, schedule time, recurrence, and optional end date.
- [ ] Build APK only after explicit request.

## Daily Plan multi-group link order — 2026-12-29
- Verification trigger: exact-main Kotlin tests, Android test compilation, compilation, and lint; no APK/emulator.
- [x] Preserve unified manager ordering when multiple saved groups are linked.
- [ ] Verify exact-main Kotlin/tests/lint and group-link persistence.

## V13 group-tree selection and Daily Plan link repair — 2026-12-29
- Verification trigger: exact-main unit tests, Kotlin compilation, Android test compilation, and lint only; no APK/emulator.
- [x] Keep every V13 source group collapsed by default.
- [x] Expand a parent group to show its subgroups; expand each subgroup to show the actual adhkar content.
- [x] Allow selecting a full group, subgroup, or individual adhkar while preserving sibling selections.
- [x] Show saved-group contents and availability in the Daily Plan chooser.
- [x] Normalize canonical/legacy member IDs and deduplicate aliases before link validation and ordering.
- [x] Keep link mode active after group confirmation; refresh removes stale/deleted selections.
- [ ] Pass exact-main unit tests, Android compilation, and lint; confirm group-link persistence.
- [ ] Build APK only after explicit request.

## Adhkar group header and daily-plan linking correction — 2026-12-29
- Verification trigger: exact-main Kotlin tests, compilation, and lint; emulator and APK remain disabled.
- [x] Remove restore/reset controls from the group-selection landing list.
- [x] Place both controls in the opened group header for general groups, subgroups, and user-created groups; remove duplicate detached controls.
- [x] Put required time and schedule placement before optional end date and saved-group selection.
- [x] Require time and explicit group selection before saving a daily adhkar link.
- [ ] Verify exact-main Kotlin compilation, daily-plan link persistence, and group-scope actions.
- [ ] Build APK only after explicit request.

## Group header action placement correction — 2026-12-29
- [x] Remove the detached action strip below group cards.
- [x] Place restore-hidden and reset-counter icon buttons in the header row of general groups, subgroups, and user-created groups.
- [x] Keep the shared group-scoped operations and existing confirmation behavior.
- [ ] Pass exact-main Android compilation and review header fit on phone/tablet.
- [ ] Build APK only when explicitly requested.

## Unified group recovery and counter reset — 2026-12-29
- [x] Use one application-wide group-scope resolver for general groups, subgroups, and user-created groups.
- [x] Put restore-hidden and confirmed reset-counter actions on each corresponding group header.
- [x] Reuse the same counter reset operation from the reader toolbar; preserve existing automatic restoration settings without duplicate preferences.
- [ ] Pass exact-main unit tests, Android compilation, and lint.
- [ ] Review the group-header layout on phone and tablet; no APK or emulator until explicitly requested.

## Daily Plan end-date calendar integration — 2026-12-29
- [x] Keep the repeat end date optional; blank means no end date.
- [x] Replace the Android system date picker with the app's shared Islamic calendar engine and persisted Hijri offset.
- [x] Show both Hijri and Gregorian dates; prevent choosing a date before the plan start.
- [x] Retain direct ISO entry and the clear action.
- [ ] Pass exact-main Kotlin compilation, unit tests, Android-test compilation, and lint (verification queued by the following [verify] commit).
- [ ] User review on phone and tablet after an explicitly requested APK; no emulator/device run.

## Milestone 23 — Daily adhkar group linking and manager reliability
- [x] Make both Daily Plan and group-manager dialogs vertically scrollable on phones and narrow screens.
- [x] Keep end date first, before saved-group selection; report saved-group loading failures explicitly.
- [x] Make group color swatches horizontally scrollable, large enough to tap, and visibly selected.
- [x] Expose source-membership resolution errors rather than silently treating them as an empty selection.
- [x] Add a manager refresh action and surface the actual persistence/load error.
- [ ] Pass exact-main Kotlin compilation, unit tests, Android-test compilation, and lint.
- [ ] Produce the review APK after source verification; no emulator/device run.

## Milestone 23 — Daily adhkar group linking and manager reliability
- [x] Move the optional repeat end date to the first step of Daily Plan group linking.
- [x] Provide date picker, direct ISO date entry, and clear action.
- [x] Refresh the saved-group list from Daily Plan after changes in the unified manager.
- [x] Support multi-select saved groups in Daily Plan; preserve same dhikr in separate group contexts and independent counters.
- [x] Make group color swatches visibly selectable and reliably clickable.
- [x] Show resolved group membership and prevent saving empty groups in the UI and domain layer.
- [x] Add regression coverage for empty-group rejection.
- [ ] Pass exact-main Kotlin compilation, unit tests, Android-test compilation, and lint.
- [ ] Produce the review APK after source verification; no emulator/device run.

## Milestone 22 — One matte black + gold theme
- [x] Replace all active ThemeId palette selection with one canonical light/dark pair.
- [x] Use matte black and matte gold accents in both modes; retain warm ivory/light reading surfaces and accessible text contrast.
- [x] Isolate legacy custom HEX colors and per-home/per-card color overrides from rendering without deleting saved user data.
- [x] Remove the multi-theme and independent custom-color controls from active appearance settings, including per-card HEX pickers and widget Aurora/theme palette choices.
- [x] Collapse nonessential Appearance Studio sections by default; open only the unified theme section initially.
- [x] Route widget previews, live widgets, prayer countdown cards, and all Home card renderers through the canonical palette.
- [x] Make Home inherit the global appearance mode and canonical palette.
- [x] Extend matte-gold 3D relief to shared surfaces, icon tiles, and primary buttons in light and dark modes.
- [x] Add regression tests for all legacy ThemeIds and both appearance modes.
- [x] Audit app appearance, Home renderers, widget studio/live widget/template renderer, prayer dashboard, shared surfaces, and adhkar/daily-plan surfaces; remaining literals are semantic/domain-specific (Quran paper/tajweed/selection/ornaments, editorial status, warnings/errors, image overlays).
- [ ] Pass exact-main Kotlin compilation, unit tests, Android-test compilation, and lint.
- [ ] Review both modes on phone and Huawei MatePad; no APK/emulator unless explicitly requested.

**Supersedes earlier Milestone 21 assumptions that multiple palettes remain active.** The old ThemeId values are retained only for persisted-data compatibility.
## Milestone 21 — Unified theme color system
- [x] Connect the layered relief brush to shared glass surfaces and semantic icon tiles.
- [x] Remove the glass opacity/glow gate that hid gold edging at full opacity and zero glow.
- [x] Apply dark-gold relief to primary action buttons, Daily Plan/adhkar reading cards, Home/drawer cards, settings navigation/content-management cards, appointment cards, and prayer dashboard cards.
- [x] Limit the treatment to dark gold-accent palettes; preserve light/non-gold themes and Quran paper/tajweed semantics.
- [x] Add regression coverage for Deep Obsidian relief brushes and non-gold theme gating.
- [ ] Audit remaining bespoke surfaces and text/icon treatments that bypass the shared components; close only after exact-main CI passes.

- [x] Make Home Follow-global/Light/Dark modes inherit the selected ThemeId palette while retaining explicit Home overrides.

- [x] Remove unused duplicate visual-token color tables and route legacy helper accessors through the canonical palette resolver.
- [x] Make the selected custom-accent swatch icon contrast-safe.

- [x] Route theme ID and appearance mode through one canonical palette resolver.
- [x] Preserve every existing saved theme ID and its light/dark palette mapping.
- [x] Centralize foreground-on-accent and success semantic roles.
- [x] Migrate shared navigation, calendar selection/actions, appointment status, and adhkar/Daily Plan completion indicators.
- [x] Keep Quran tajweed/selection, verification/status semantics, paper surface, and user-selected ornament/bubble palettes independent.
- [x] Add regression tests for every theme in light and dark modes.
- [ ] Pass exact-main unit tests, Kotlin compilation, Android-test compilation, and lint (no APK/emulator).
- [ ] Review remaining intentional local colors and verify appearance on phone and Huawei MatePad.

# Roadmap — 2026-12-28

## Daily Plan adhkar legacy cleanup — 2026-12-29
- [x] Consolidate legacy direct adhkar cards by placement/progress context/origin.
- [x] Keep saved-group member previews collapsed by default.
- [x] Correct the false empty-state message when direct/legacy adhkar rules exist.
- [x] Add guarded removal of legacy group items from open plan rules only; preserve V13 and closed archives.
- [x] De-duplicate V13 source/subgroup list keys in the unified group editor.
- [x] Normalize duplicate persisted group positions without dropping group data; add a regression test.
- [ ] Run exact-main unit tests, Kotlin compilation, Android-test compilation, and lint (no emulator/APK); verification is queued by this documentation commit.
- [ ] User acceptance: open manager without crash, delete old groups, scroll to last group, verify all V13 groups/adhkar and collapsed state.

## Milestone 1 — V13-only baseline
- [x] Make V13 the sole bundled/runtime encyclopedia source.
- [x] Preserve all 439 canonical records and the complete source matrix, subgroup data, source evidence, count metadata, and editorial states.
- [x] Give V13 its independent `encyclopedia-v13-###` record-ID namespace.
- [x] Remove obsolete lineage/merge metadata without changing record text, evidence, counts, or memberships; dataset revision is 16.
- [x] Remove obsolete source, schema, validator, workflow, and test paths; keep V11 draft-only.
- [x] Add one-time cleanup of old encyclopedia package snapshots without touching unrelated app data.
- [x] Pass exact-main unit tests, Android-test compilation, Kotlin compilation, and lint (run `52277090700`).
- [ ] Confirm all V13 groups, subgroups, and adhkar are visible on the user's device after APK installation.

## Milestone 2 — Dynamic V13 JSON updates
- [x] Reuse the existing in-app JSON file picker and matrix importer.
- [x] Stage imported V13 JSON as a DRAFT and retain record-level review, diff, and approval.
- [x] Keep a user-selected V13 revision active across app restarts instead of silently replacing it with the bundled seed.
- [x] Keep V11 as a draft input only; it cannot become the active runtime encyclopedia.
- [x] Add regression coverage for source import, canonical IDs, group/subgroup matrix, update persistence, and invalid package rejection.
- [x] Document the required dataset identity, release version, monotonic revision, schema version, stable-ID, matrix, and validation rules in `PROJECT_STATE.md` and the V13 schema.

## Milestone 3 — Daily Plan acceptance
- [x] Expand/collapse adhkar groups and show their members.
- [x] Add inline achieved/target counters with increment/decrement actions.
- [x] Verify saved group membership and roll back a partial group/rule save.
- [x] Pass exact-main verification after the current changes (run `52277090700`).
- [ ] Device-check counter targets, decrement boundaries, persistence after reopening, and shared adhkar in multiple groups.

## Milestone 4 — Quran Reader viewport
- [x] Keep the last complete native page visible while loading the next page.
- [x] Add an explicit persisted Pages/Text choice; Pages remains the default.
- [x] Add three native page-presentation stages: Normal, Expand, and Focus.
- [x] Keep QVP MAGNIFY mode active in expanded stages by skipping `zoomToStep` (which resets QVP to STEPPED/reflow); preserve printed row geometry.
- [ ] Confirm actual page-area utilization after this correction on phone/tablet in portrait/landscape.
- [x] Verify the signed catalog and its pinned Ed25519 signature; catalog contains the 604-page Madinah package.
- [ ] Measure actual page-area utilization on phone/tablet in portrait/landscape.
- [ ] Device-verify pan, page turns, word taps, long-press selection, tajweed/highlights, ornaments, and transitions at each stage.

## Milestone 5 — Review APK
- [x] Build signed Debug APK `13.0.0 / 41` from current `main`.
- [x] Verify application ID, version, and signing certificate.
- [x] Verify exact-main unit tests, Android-test compilation, Kotlin compilation, and lint.
- [x] Keep emulator execution disabled.
- [ ] User installs and reviews the APK on phone and Huawei MatePad; capture only concrete defects for the next focused patch.

## Closed-work rules
- Work only from the latest `main` state; do not reopen completed work without new evidence.
- Do not add new product paths or content unless requested.
- Verification-only commits use the `[verify]` prefix.
- APK builds and emulator runs require explicit user authorization; this request authorized Build 41 only.

## Milestone 6 — Daily Plan group and Mushaf navigation fixes
- [x] Reset adhkar group expansion when entering the View workspace; all groups begin collapsed.
- [x] Render all adhkar members inside one parent group card, without separate member cards or links; provide one group-level action to open the full group.
- [x] Prevent the tablet split pane from reserving space unless the verified text pane is actually rendered; otherwise use the full page viewport and dialog fallback.
- [x] Add predictable Back behavior through selection, focus, and presentation stages, plus explicit focus exit.
- [ ] Run exact-main unit tests, Android-test compilation, Kotlin compilation, and lint.
- [ ] User rechecks group opening/collapse and Mushaf layout/navigation on phone and MatePad in portrait and landscape.
- APK build and emulator remain disabled until explicitly requested.

## Milestone 7 — Mushaf comparison-based viewport refinement
- [x] Remove redundant nested page padding in the native Madinah page container.
- [x] Compact the reader top bar and the combined Juz/Hizb/page/Surah footer without removing their content.
- [x] Preserve the page renderer, verse layout, and green Surah header identity.
- [x] Correct the Daily Plan effect key that blocked Kotlin compilation.
- [ ] Pass exact-main unit tests, Android-test compilation, Kotlin compilation, and lint.
- [ ] Device-check page 531 and other pages in portrait/landscape; do not infer final width/fit from source alone.
- APK and emulator remain disabled unless explicitly requested.


 
## Milestone 8 — Mushaf settings consistency
- [x] Align selected-tafsir validation with the persistence repository, including Al-Baghawi.
- [x] Add save/load regression coverage for Al-Baghawi.
- [x] Make «استعادة الافتراضي» reset every QVP ornament and fallback-frame/3D/player setting.
- [x] Keep dialog edits staged until explicit save; dismissing the dialog does not persist them.
- [ ] Verify settings survive app restart on the user's phone and MatePad.
- [ ] Complete a source-level audit of which settings apply to native printed pages versus text-card fallback, and remove/label any controls that do not affect the active renderer.
- [ ] Exact-main unit tests, Android-test compilation, Kotlin compilation, and lint.
- No APK or emulator unless explicitly requested.

 
## Mushaf settings follow-up — 2026-12-28
- [x] Centralize draft synchronization from committed appearance preferences; cancel/back/dismiss now discard unsaved changes.
- [x] Synchronize every draft field, including global 3D depth, whenever the settings dialog opens.
- [x] Bind both native QVP printed-page surfaces to the page-card 3D preference, not the text-card preference.
- [x] Bind text-card 3D to the text-reader surface; keep both native printed-page surfaces bound to the page-card 3D preference.
- [ ] Verify on device after a user-requested APK; no APK/emulator in this milestone.
- [ ] QVP 0.11.0 exposes no confirmed public programmatic magnify setter in the current integration; keep actual printed-page zoom separate from word zoom and do not use reflection or synthetic gestures.

## Milestone 9 — Daily Plan adhkar counters, group reset, and stable order
- [x] Separate active progress from cumulative totals in group completion summaries.
- [x] Display cumulative totals for each group and each adhkar in the expanded group reader.
- [x] Add one-tap completion only for targets of 100+; update the ledger by the achieved-count delta.
- [x] Add confirmed reset for the selected group context while preserving cumulative totals and other groups.
- [x] Derive member ordering and sequence numbers from full group membership, independent of visibility filtering.
- [x] Omit long dhikr titles from the compact header without truncating the dhikr text.
- [ ] Pass exact-main unit tests, Android-test compilation, Kotlin compilation, and lint.
- [ ] User verifies counters, group reset isolation, hide/show ordering, and cumulative values on device.
- APK and emulator remain disabled unless explicitly requested.
- [x] Add one visible overall cumulative counter for all adhkar repetitions on the selected plan date, aggregating unscoped and independent group-context totals.
- [ ] Exact-main unit tests, Android-test compilation, Kotlin compilation, and lint for the overall counter and preceding adhkar changes.
- [ ] User device review of overall total, individual/group totals, reset isolation, and stable ordering after hiding/showing adhkar.


## Milestone 10 — Daily Plan totals and user-group management
- [x] Show each member's cumulative total without expanding the group content.
- [x] Keep all Daily Plan groups collapsed on entry and date changes.
- [x] Make «إدارة مجموعاتي» open the actual group-management section.
- [x] Add search and direct edit/delete access for large group lists.
- [x] Raise the user-created group capacity to 1,000.
- [x] Keep V13 source groups collapsed when editing a saved group.
- [x] Verify Build 46 package ID/version/signature and deliver the artifact (run 52340297029; artifact 18068233945).
- [ ] User reviews edit, delete, create, and group-link behavior on device.


## Milestone 11 — Restore canonical saved-group links and storage availability
- [x] Add saved-group selection to Daily Plan adhkar authoring.
- [x] Link by the existing canonical group ID without duplicating group contents or overwriting membership.
- [x] Verify the complete saved membership is available from V13/personal records before linking.
- [x] Preserve group ID, progress context, canonical member order, and unique plan-item identity.
- [x] Roll back only newly created groups when the plan save fails; never delete a pre-existing linked group.
- [x] Keep V5 canonical groups readable/writable when stale legacy snapshots fail integrity verification; preserve unverified legacy data.
- [x] Add Android regression coverage for V5 behavior with changed legacy snapshots (test added, not run).
- [ ] Run exact-main Kotlin compilation, unit tests, Android-test compilation, and lint.
- [ ] Diagnose and device-confirm the user's remaining create/edit/delete behavior with the actual persisted group store; Build 46 was not accepted as resolving it.
- APK and emulator remain disabled until explicitly requested.

## Milestone 12 — One owner for adhkar and group management
- [x] Keep personal adhkar create/edit/reorder in the personal library manager.
- [x] Remove duplicate personal-adhkar creation from the group editor.
- [x] Add soft-delete to the existing 30-day trash with restore compatibility.
- [x] Hide trashed personal records from the active personal library and group-member picker.
- [x] Keep saved-group create/edit/delete/reorder in the same Settings → Groups destination.
- [x] Make Daily Plan select and link existing saved groups only; remove group creation and membership editing from the plan editor.
- [x] Preview the exact canonical group membership read-only and reject missing/partial membership.
- [ ] Pass exact-main Kotlin compilation, unit tests, Android-test compilation, and lint.
- [ ] Review create/edit/trash/restore and saved-group linking on phone and MatePad.
- [ ] Build the authorized Debug APK only after verification passes; no emulator.
- [ ] Pass exact-main Kotlin compilation, unit tests, Android-test compilation, and lint for the saved-group-only Daily Plan editor.


## Milestone 13 — Daily Plan adhkar group schedule completion
- [x] Preserve one group-management owner in Settings → Groups / Adhkar Management; Daily Plan is a shortcut and consumer, not a duplicate editor.
- [x] Keep composite group creation in the central manager using V13 groups/subgroups and individual library records, with deduplicated ordered membership.
- [x] Keep Daily Plan links on stable saved-group IDs; the plan owns only schedule/placement/time/range.
- [x] Add annual recurrence with multiple selected month/day dates while retaining legacy single-date YEARLY decoding.
- [x] Add domain recurrence coverage and JSON store round-trip coverage for annual multi-date rules.
- [ ] Pass exact-main unit tests, Android-test compilation, Kotlin compilation, and lint.
- [ ] Review group creation/edit/merge/delete and schedule behavior on phone and MatePad.
- [ ] Build the authorized Debug APK after verification; no emulator.

## Milestone 14 — Daily and lifetime Adhkar totals
- [x] Keep the selected-date cumulative repetition total visible.
- [x] Add the all-time cumulative repetition total across saved plan dates.
- [x] Add selected-date achieved / target units.
- [x] Add lifetime achieved / target units from immutable closed-day archives plus the current live operational day.
- [x] Add regression tests for lifetime ledger aggregation and daily/lifetime achieved-target sums.
- [ ] Pass exact-main unit tests, Android-test compilation, Kotlin compilation, and lint.
- [ ] User reviews selected-date and lifetime totals on phone and MatePad.
- APK and emulator remain disabled unless explicitly requested.


## Milestone 15 — Focus-mode Adhkar review
- [x] Inspect both inline focused-reader and full-screen session counter implementations.
- [x] Remove the default press/ripple overlay from both counter surfaces.
- [x] Improve full-screen counter text contrast and stop incrementing after target completion.
- [x] Clarify the session total label and review progress/session persistence paths.
- [x] Add confirmed per-adhkar counter reset without clearing cumulative totals or session history.
- [x] Add in-focus target editing with validation and preserve current achieved count.
- [x] Complete focus header/footer information and actions; disable previous/next at session boundaries.
- [x] Add scrolling for long focus text, a tablet-friendly reading width, and saved adhkar typography/accessibility scaling.
- [ ] Pass exact-main Kotlin compilation, unit tests, Android-test compilation, and lint.
- [ ] Review counter taps, toolbar reveal/hide, target completion, previous/next navigation, resume, and finish on phone and MatePad in portrait and landscape.
- APK and emulator remain disabled unless explicitly requested.


## Milestone 9 — Mushaf Focus width utilization
- [x] Keep Normal as the unchanged default printed-page fit.
- [x] Keep Expand as the intermediate QVP native presentation without reflowing the printed rows.
- [x] Make Focus calculate a native zoom that fills the measured viewport width and clamp it against blank edge exposure.
- [x] Reapply Focus sizing after viewport changes and restore the fitted view when exiting Focus.
- [ ] Pass exact-main unit tests, Android-test compilation, Kotlin compilation, and lint (run `52455846383`).
- [ ] Verify width, vertical pan, page navigation, and page transitions on phone and Huawei MatePad in portrait and landscape.
- No APK or emulator unless explicitly requested.


## Milestone 10 — Mushaf original and 3D navigation styles
- [x] Make the global 3D switch remove raised styling from Juz/Hizb navigation surfaces.
- [x] Make the page-number tile follow the page-card 3D setting and the Surah tile follow the Surah-card setting.
- [x] Keep Juz, Hizb, page, and Surah navigation actions active when 3D styling is disabled.
- [ ] Pass exact-main unit tests, Android-test compilation, Kotlin compilation, and lint.
- [ ] Visually verify original/3D styles on phone and Huawei MatePad in portrait and landscape.
- No APK or emulator unless explicitly requested.


## Milestone 16 — Adhkar group and card header deduplication
- [x] Keep group title/member count in the screen toolbar as the single source of group identity.
- [x] Remove repeated title, subtitle, member count, and focus-mode action from the progress summary.
- [x] Retain distinct group progress measures and a compact progress bar.
- [x] Use one responsive adhkar-card header structure across narrow and wide layouts.
- [x] Remove repeated category/group label from ordinary and dedicated Daily Plan cards while preserving sequence, title, counters, and reorder actions.
- [x] Remove duplicate edit entry from the overflow menu; keep the direct edit icon as the single edit action and retain note/trash in overflow.
- [ ] Pass exact-main Kotlin compilation, unit tests, Android-test compilation, and lint.
- [ ] Review header spacing, truncation, and touch targets on phone and Huawei MatePad in portrait and landscape.
- No APK or emulator unless explicitly requested.


## Milestone 17 — Adhkar Cover Mode
- [x] Add a dedicated Cover Mode separate from Focus Mode and Quran immersive mode.
- [x] Hide group/app chrome and bottom navigation while reading; reclaim system-bar inset space and request immersive-sticky system bars.
- [x] Add a visible exit affordance and Back-to-exit behavior.
- [x] Keep existing adhkar cards, counters, targets, group membership, and persistence semantics unchanged.
- [ ] Pass exact-main Kotlin compilation, unit tests, Android-test compilation, and lint.
- [ ] Verify text fit, system-bar restoration, tap-to-reveal chrome, Back exit, and rotation on phone and Huawei MatePad in portrait and landscape.
- No APK or emulator unless explicitly requested.


## Milestone 18 — Adhkar staged zoom navigation
- [x] Make Normal → Cover → Focus a single staged two-finger zoom-out flow.
- [x] Make Focus → Cover → Normal the reverse two-finger zoom-in flow.
- [x] Limit each gesture to one stage transition; prevent accidental stage skipping.
- [x] Remove tap-to-toggle behavior from empty reading-list space.
- [ ] Pass exact-main Kotlin compilation, unit tests, Android-test compilation, and lint.
- [ ] Verify pinch thresholds, single-finger scrolling, counter taps, and all stage transitions on phone and Huawei MatePad in portrait and landscape.
- No APK or emulator unless explicitly requested.

- [x] Preserve the separate Daily Plan session tap-to-reveal behavior; staged pinch navigation applies to ordinary group reading.


## Milestone 19 — Unified group recovery and reset
- [x] Replace competing manual group restore controls with one `استرجاع المخفي` action.
- [x] Remove group-header undo/long-press and history shortcut, plus drawer history shortcut.
- [x] Add confirmed reset of all current group counters to zero without changing targets, text, order, hidden state, or cumulative/lifetime totals.
- [x] Exclude Daily Plan and prayer sessions from the group reset action.
- [ ] Verify Kotlin compilation, unit tests, Android-test compilation, and lint on exact `main`.
- [ ] Verify restore and reset on ordinary categories and user-created groups on phone/tablet.
- No APK or emulator unless explicitly requested.

- [x] Keep the reset handler ordered after its helper dependencies; follow-up code commit `96b274f4406eb847d7b0b244b1e543e23cbede0e`.

- [x] Route hide-only recovery through the single group restore control; retain only counter-completion undo as rollback of the associated counter action. Latest source commit `efea31149b8587541058da3530b6f5ea8facc7a3`.


## Milestone 20 — Single-step / undo-all control
- [x] Replace repeated completion snackbar undo prompts with one persistent control.
- [x] Single tap reverses one latest completion; long press reverses all remaining completion entries.
- [x] Preserve the existing Daily Plan versus ordinary-group undo stacks and counter/visibility rollback behavior.
- [ ] Pass exact-main Kotlin compilation, unit tests, Android-test compilation, and lint.
- [ ] Verify single-step and long-press-all behavior on phone and Huawei MatePad.
- No APK or emulator unless explicitly requested.

- [x] Correct the Daily Plan compile errors found by CI and preserve legacy adhkar across separate progress contexts.
- [x] Make legacy direct-group cards collapsed by default and expandable.
- [ ] Confirm unified group manager runtime crash using device stack trace and verify the last item is reachable on tablet.
- [ ] Pass exact-main Kotlin tests/compilation/lint; no APK/emulator.

- [x] Fix ExperimentalFoundationApi opt-in reported by CI for completion undo long-press.
- [ ] Re-run exact-main verification and review any remaining failures.

- [x] Include hidden V13/library records in the unified group manager picker without changing hidden/visible reader state.
- [x] Keep distinct legacy group names/IDs separate while collapsing duplicate member rules.
- [ ] Verify Android compile/tests/lint on exact main; confirm management crash and final-item scrolling on device.


## Appearance system closure — 2026-12-29
- [x] Ignore legacy theme IDs and palette selector values.
- [x] Retire app/Home custom HEX color persistence and Home theme override persistence.
- [x] Stop serializing per-card custom accent/surface overrides.
- [x] Remove the obsolete saved-accent palette storage from AppearanceSheet.
- [x] Repair AppearanceSheet parameter contract that caused the previous Kotlin compilation failure.
- [ ] Audit every Compose screen, dialog, card, widget and preview for hard-coded presentation colors; route non-semantic colors through the canonical palette.
- [ ] Pass unit tests, Android test compilation, Kotlin compilation and lint before closing.


<!-- [verify] unified palette cleanup validation -->

<!-- [verify] latest unified appearance settings tests -->


## Unified appearance completion — 2026-12-29
- [x] Remove legacy custom HEX appearance fields from AccessibilitySettings and HomeAppearanceSettings.
- [x] Remove per-card custom accent/surface color overrides and the independent Home theme mode.
- [x] Remove AppSettings.themeId; all app screens resolve through one canonical palette and global light/dark mode.
- [x] Clear legacy appearance preference keys without deleting unrelated typography, layout, image, or accessibility preferences.
- [x] Add contrast-safe multitone Arabic typography inside adhkar cards (body text + accent emphasis + muted metadata/reference roles).
- [ ] Complete repository-wide Compose color-literal audit across all screens, dialogs, cards, previews and widgets.
- [ ] Pass Kotlin compilation, unit tests, Android test compilation and lint.

<!-- [verify] validate deleted legacy appearance model and multi-tone card text -->

- [x] Make home-screen widgets inherit the global app palette and appearance mode; remove independent widget theme selection from Widget Studio.
- [x] Route Quran chrome cards (Juz/Surah) through canonical surface/accent/text tokens while preserving Mushaf paper and Tajweed/selection semantics.

<!-- [verify] validate canonical palette on app, widgets, Quran chrome and card typography -->


## Existing in-card text palette follow-through — 2026-12-29
- [x] Reuse the existing `AdhkarTextSurface` multi-tone system instead of introducing a parallel design.
- [x] Connect the existing `adhkarText` palette role to the divine-name emphasis inside the Arabic body.
- [x] Apply contrast-safe colors to the main body, emphasis, basmala, reference label, and leading metadata.
- [ ] Verify Kotlin compilation, unit tests, Android test compilation and lint.

<!-- [verify] existing in-card semantic color roles -->
\n\n- [x] Restore source-compatible legacy Home theme enum without restoring a separate Home appearance system; re-run exact-head verification.\n\n- [x] Audit remaining Adhkar details warning tint and route it through the canonical palette.\n

- 2026-12-29: Daily Plan adhkar recurrence end date is optional. Empty means no end date; a supplied date is validated against the start date. Group linking and selection flow remains unchanged.


## Daily Plan V13 tree picker — verification follow-up
- [x] Restore the V13 source tree picker and preserve saved-group linking.
- [x] Keep group/subgroup branches collapsed initially and support selecting whole groups, subgroups, individual adhkar, or mixed selections.
- [x] Require a display time; keep the end date optional and use the shared calendar.
- [x] Repair stale design-token unit tests to match the canonical unified palette.
- [x] Correct the Daily Plan save/reload test to expect the V13 source ID (`v13_morning`) rather than the stale V12 ID.
- [ ] Pass exact-main unit tests, Android test compilation, Kotlin compilation, and lint.
- [ ] Device review remains with the user; no APK or emulator unless explicitly requested.


<!-- [verify] V13 Daily Plan group picker round-trip and exact-main Kotlin/tests/lint; no APK -->


## Widget Factory — approved architecture and first foundation — 2026-12-29
- [x] Confirmed the existing Widget Studio and Glance renderer on current `main`; retain them as the single implementation path.
- [x] Add a backward-compatible composition model supporting smart-grid and freeform modes.
- [x] Add normalized reusable component geometry, visibility, z-order, data bindings, independent typography, colors, opacity, and rotation interval.
- [x] Persist the new composition fields per AppWidget instance without resetting existing saved configurations.
- [x] Add domain validation tests for canvas bounds and unique element IDs.
- [ ] Build the component palette and full-size blank canvas in the existing Widget Studio.
- [ ] Implement direct visual drag/resize plus a synchronized properties panel.
- [ ] Connect all component kinds to canonical app data and live Glance rendering.
- [ ] Complete per-element appearance controls and adaptive default sizing.
- [ ] Validate native launcher export, resize behavior, process recreation, and phone/tablet layouts.
- [ ] Run exact-main unit tests, Android compilation, and lint. No APK unless explicitly requested.


## Daily Plan adhkar editor hardening — 2026-12-29
- [x] Audit mandatory/optional fields: group name only for new groups, display time required, end date optional/clearable, placement and recurrence selected explicitly.
- [x] Verify create-group save → canonical membership check → plan-rule write; rollback newly created group on failure.
- [x] Fix routine ↔ one-time recurrence edits by migrating the edited item to the correct rule collection.
- [x] Add instrumentation tests for both recurrence transitions and align controller fixture/validation wording with V13.
- [ ] Pass exact-main unit tests, Android test compilation, Kotlin compilation and lint.
- [ ] Device confirmation remains with user; no APK/emulator unless explicitly requested.

<!-- [verify] Daily Plan adhkar required/optional fields, save/edit transitions, V13 group management tests; no APK -->

## Daily Plan «إتمام» action restoration — 2026-12-29
- [x] Preserve the 100+ target threshold and hide the action once achieved reaches target.
- [x] Keep the existing expanded-dashboard group/member-card action.
- [x] Wire the same one-tap action into the Daily Plan reading-session cards, including both card presentations.
- [x] Set achieved directly to target through the existing date/context ledger and preserve completion undo/session behavior.
- [x] Fix missing rule-model imports found by the previous CI run.
- [ ] Pass exact-main unit tests, Android compilation, and lint.
- [ ] User device confirmation; no APK/emulator unless explicitly requested.

<!-- [verify] Restore Daily Plan 100+ target completion action and validate rule repository imports; no APK or emulator -->


## Widget Factory visual editor — 2026-12-29
- [x] Add canvas editor surface to existing Widget Studio.
- [x] Add component palette for prayer, date/calendar, adhkar/counter, Quran, qibla, weather placeholder, text and layout components.
- [x] Support smart-grid/freeform selection and blank canvas.
- [x] Support direct selection and dragging with normalized geometry.
- [x] Add component inspector: visibility, duplicate/delete, font size, opacity, width/height.
- [x] Add independent Arabic/Latin font-family and motion preferences per widget.
- [ ] Render all factory components with real app data in Jetpack Glance.
- [x] Add an in-app native Android launcher pin request and keep per-AppWidget configuration selection in the existing Studio.
- [ ] Validate many simultaneous widget instances and launcher-specific pin/resize behavior on approved devices.
- [ ] Complete per-element colors, themes, adaptive default sizes and launcher resize handling.
- [ ] Pass exact-main tests, Android compilation and lint. No APK unless explicitly requested.


## Widget Factory — Glance renderer integration (2026-12-29)
- [x] Prefer saved canvas composition over legacy element list; preserve legacy fallback for older configurations.
- [x] Respect per-element visibility, including a canvas with all items hidden.
- [x] Map clock, weekday, Gregorian/Hijri dates, prayer times, next prayer, countdown, Qibla and Quran daily-wird progress to existing app sources.
- [x] Connect static/rotating adhkar and saved Quran verse content; connect linked dhikr counter actions.
- [x] Render free text, divider and spacer; apply per-element text/background color, opacity and font size.
- [ ] Implement responsive Smart Grid rows and actual normalized freeform geometry. Current freeform only orders by y/x; Glance RemoteViews does not provide arbitrary Compose-canvas positioning.
- [ ] Implement a full monthly calendar grid and a trusted weather source.
- [ ] Apply persisted Arabic/Latin font preferences to launcher text and define motion refresh behavior.
- [ ] Validate multiple independent widget instances, launcher resizing, tests and lint. No APK unless explicitly requested.


## Main Home Serenity identity and theme presets — 2026-12-29
- [x] Reorder the main dashboard into the approved home-screen hierarchy while retaining live app data hooks.
- [x] Add separate Hijri/Gregorian date pill, wide prayer hero, Quran resume card, morning/evening pair, 7-day activity, live daily-plan preview, and library/tools grid.
- [x] Refresh the prayer countdown from the live clock.
- [x] Add twelve ready-made app-wide theme presets and persist the selected theme.
- [x] Keep legacy ThemeId values readable through palette aliases.
- [x] Repair the unmatched closing brace found by the previous exact-main CI run.
- [ ] Pass unit tests, Android test compilation, Kotlin compilation, and lint on exact main.
- [ ] User device review on phone and Huawei tablet; no APK or emulator unless explicitly requested.

<!-- [verify] Main Home Serenity identity + 12 ready-made themes; no APK or emulator -->

- [x] Align rotating adhkar interval with Android's 15-minute periodic refresh minimum; migrate older shorter saved values upward and test the constraint.
- [ ] Verify current-main compilation, unit tests, Android test compilation and lint after renderer integration.

- [x] Add per-element HEX text/background color controls and theme reset in the canvas inspector.


## Widget Factory — next implementation slice

- [x] Add a normalized row planner for Smart Grid and Freeform.
- [x] Consume normalized horizontal positions and widths in the Glance renderer using the current launcher widget size.
- [x] Warn in the editor about the RemoteViews freeform approximation.
- [ ] Validate compilation, unit tests, and lint on GitHub Actions.
- [ ] Add independent design-library persistence and apply/copy/delete operations.
- [ ] Complete full calendar grid and shared weather/data-source decisions.
- [ ] Validate multiple launcher sizes and independent widget instances; no APK until explicitly requested.


## Widget Factory — design library slice

- Added a dedicated persisted design library independent of launcher widget instances.
- Reuses the established widget configuration repository/codec via an isolated preferences store, preventing duplicated serialization logic.
- Widget Studio now supports save, apply, duplicate, update, and delete. Applying a design targets the selected installed widget instance; the instance is only changed after the existing save action.
- Verification pending; no APK or emulator run.


## Widget Factory next increments
- [x] Replace Hijri month/year summary with a complete Hijri month grid sourced from `IslamicCalendarEngine`.
- [ ] Verify grid legibility across compact/standard/expanded launcher sizes and portrait/tablet layouts.
- [ ] Apply supported Arabic/Latin font choices in the Glance renderer, or clearly limit/remove unsupported controls.
- [ ] Connect weather to an explicit reliable provider/cache; keep unavailable state honest.
- [ ] Bind Quran verse display to the canonical offline Quran source rather than user-entered saved text.
- [ ] Validate independent design-library persistence and multiple installed widget instances.


## Main Home — global palette and notification entry
- [x] Feed the active theme's secondary/tertiary roles into the existing Home dashboard.
- [x] Remove fixed emerald/gold colors from the prayer hero; resolve foreground/progress contrast against the selected theme gradient.
- [x] Add separate, functional header shortcuts for notifications (existing Prayer settings section) and general settings.
- [ ] Pass unit tests, Android test compilation, Kotlin compilation, and lint on exact main.
- [ ] Review phone and tablet layouts on user device; no APK or emulator unless explicitly requested.


<!-- [verify] Home dashboard unified palette + header actions; no APK or emulator -->


## Widget Factory continuation — 2026-12-30
- [x] Wire the periodic-content toggle to rotating adhkar and add deterministic domain tests.
- [x] Keep system families as native Glance text and render bundled app fonts to bounded bitmaps because pinned Glance does not accept app Typeface objects in RemoteViews.
- [ ] Replace the weather placeholder with a real provider/cache and honest unavailable state.
- [ ] Connect Quran verse widgets to canonical offline Quran data, not free-form content entries.
- [ ] Validate full Hijri calendar sizing and design-library persistence on actual launcher sizes after user-approved APK.


## Legacy / V1 isolation — 2026-12-30
- [x] Remove the inactive root-level legacy custom-background/HEX fallback; canonical palette remains the only app-surface color source.
- [x] Record the V1 source-set boundary and distinguish archived UI from retained lossless migration infrastructure.
- [ ] Audit all remaining compatibility references and prove they are migration/read-only only; do not remove historical-data readers prematurely.
- [ ] Verify exact-main unit tests, Android test compilation, Kotlin compilation and lint. No APK or emulator unless explicitly requested.


<!-- [verify] Legacy/V1 isolation and root palette cleanup; no APK or emulator -->


## Canonical palette — continuation (2026-12-30)
- [x] Route Material 3 secondary/tertiary roles through the selected theme palette and its saved overrides.
- [x] Reuse the root-resolved palette on Home; do not resolve a second theme palette inside the dashboard route.
- [x] Apply root contrast resolution to secondary/tertiary roles and cover preset/custom role resolution in unit tests.
- [ ] Audit remaining component-level hardcoded colors, separating decorative theme colors from semantic status, Quran paper, tajweed, and image-protection colors before migration.
- [ ] Verify exact-main CI; no APK or emulator.


## Unified palette — widget alignment (2026-12-30)
- [x] Remove the hardcoded Obsidian palette from launcher widget resolution; use the selected app theme and saved variant customization.
- [x] Pass the resolved palette into widget background rendering and template previews.
- [x] Pass the root-resolved app palette into Widget Studio preview; retain explicit per-widget custom color overrides.
- [ ] Verify exact-main Kotlin compilation, unit tests, and lint; no APK or emulator.

- [x] Make widget Canvas rendering require an explicit palette so future call sites cannot silently introduce a second fixed theme source.


<!-- [verify] Verify selected-theme palette propagation to launcher widgets and widget previews; no APK or emulator -->


## Widget Factory — typography
- [x] Replace inert free-text font names with curated Arabic and Latin system-family selectors.
- [x] Add six Arabic and six English/Latin choices with sample previews.
- [x] Apply the selected system family to Glance text according to detected script, preserving per-instance preferences.
- [ ] Verify Android compilation, unit tests and lint on exact main.
- [x] Use the existing shared app font assets and AzkarFonts loader for both Compose preview and widget bitmap rendering; validate bitmap payload and device appearance after an approved APK.


## Widget Factory — shared bundled font engine
- [x] Reuse the existing app-wide offline font asset loader as the single source of bundled typefaces.
- [x] Add curated bundled Arabic and Latin font choices to Widget Studio, with the same typefaces in preview and widget rendering.
- [x] Render bundled font text to bounded bitmaps for Glance RemoteViews using Android text shaping; keep system fonts and short interactive glyphs native.
- [ ] Verify exact-main Kotlin compilation, unit tests and lint; no APK or emulator.
- [ ] After user-approved APK, visually inspect Arabic diacritics, mixed-direction text, clipping and launcher memory/payload behavior on phone and MatePad. Bitmap renderer caps dimensions, caches up to 3 MiB, and uses actual Hijri calendar cell widths.


## Widget theme inheritance — final integration fix
- [x] Ensure Widget Studio derives its preview palette after the selected widget configuration is initialized.
- [ ] Verify Kotlin compilation, unit tests, Android test compilation, and lint on exact main.
- [ ] Continue source-wide audit for any remaining legacy fixed-theme wrappers; preserve Quran-specific semantic and ornamental colors as independent roles.
- No APK or emulator.

- [x] Replace fixed hex gradient colors in the shared geometric canvas with the caller-provided background/surface roles.
- [x] Route Prayer, Quran reader, and appointments canvas backgrounds directly through their supplied palette values.
- [ ] Verify exact-main Kotlin compilation, unit tests, Android test compilation, and lint.

- [x] Remove implicit Obsidian/Aurora palette shortcuts from the shared visual-token API; callers must supply the active theme identity or resolved palette.
- [ ] Compile exact main and repair any call sites exposed by the API cleanup.


## Unified theme palette — closed
- [x] One selected app theme and one resolved palette feed application surfaces and widgets by default.
- [x] Remove implicit fixed Obsidian/Aurora palette resolver shortcuts; helpers require an explicit theme or resolved palette.
- [x] Replace fixed shared canvas gradient colors with palette background/surface roles.
- [x] Keep widget theme inheritance on by default, with a per-widget opt-out that preserves widget-local customizations.
- [x] Audit active app Kotlin sources for removed helper references; verify compilation across source sets.
- [x] Verify unit tests, Android test compilation, Kotlin compilation, and lint on main.
- Quran-specific semantic colors and ornament palettes remain intentionally independent of the app theme.
- Verification run: `52694761691` — success. No APK or emulator.

- [x] Classify remaining literal colors so only actual global UI palette colors are centralized; preserve semantic statuses, Quran reading/annotation colors, user-selected bubble-effect palettes, image scrims, and color-picker control colors as intentional local roles.


## 2026-12-30 — إغلاق تدقيق استوديو المظهر والثيمات
- معاينة محرر الألوان أصبحت تستخدم نفس `AzkarVisualTokens.paletteFor` مع قيم المسودة الحالية؛ المعاينة تتحدث قبل الحفظ ولا تنشئ مصدر ألوان موازيًا.
- زر استعادة الألوان يعيد الوضع الحالي (فاتح أو داكن) فقط، ويحافظ على تخصيص الوضع الآخر للثيم نفسه.
- أُضيف اختبار يثبت تقاعد مفاتيح HEX القديمة عند حفظ الإعدادات الموحدة مع الحفاظ على الإعدادات الأخرى مثل الهدف العام.
- تظل ألوان المصحف/التجويد والتنبيهات الوظيفية وتخصيصات مظهر الفقاعات إعدادات دلالية أو محلية منفصلة، وليست مصدرًا بديلًا لألوان واجهات التطبيق.
- تحقق Android CI مطلوب لهذا التغيير؛ لا APK ولا تشغيل محاكي ضمن هذه المرحلة.


## Home dashboard final review — 2026-12-30
- [x] Audit the existing Home route and confirm no duplicate Home screen/route was introduced.
- [x] Confirm the Deep Obsidian Matte decision: one Daily Plan card and one Quran resume card; no duplicate daily-wird or last-read cards.
- [x] Confirm Home uses the shared resolved app palette and existing Home Studio controls.
- [x] Exact-main CI: unit tests, Android test compilation, Kotlin compilation, and lint passed (run 52725313960).
- [ ] Add focused Home rendering/interaction regression coverage where practical.
- [ ] Visual acceptance on phone and tablet: portrait/landscape, RTL, light/dark, large font, card density and touch targets. No APK until explicitly requested.


## Home dashboard regression tests — 2026-12-30
- [x] Add stable semantics tag to the existing Home dashboard root.
- [x] Add Compose instrumentation assertions for the primary Home sections.
- [ ] Compile and run instrumentation test on a device/emulator only after explicit approval; no APK/device run requested yet.
- [ ] Complete phone/tablet visual acceptance for RTL, portrait/landscape, light/dark, and large font.

## Group recovery controls — 2026-12-30
- [x] Keep restore-hidden and reset-counter controls in the opened group header across primary, subgroup, and user-created group views.
- [x] Keep these controls out of the main collection list and Daily Plan/Prayer reading sessions; remove the duplicate session action strip.
- [x] Add Compose coverage for the restore and reset header actions.
- [ ] Close exact-main CI verification before the next APK release.


## Daily Plan — create/link save verification — 2026-12-30
- [x] Add unit tests for full-group, subgroup-plus-standalone, and partial-group membership resolution with duplicate canonical IDs.
- [x] Add a Compose save-button regression test that persists a V2 rule through the production authoring repository and reads it back from storage.
- [ ] Verify the new instrumentation test executes successfully on the emulator, not just Android test compilation.
- [ ] Verify create-new-group + link and existing-group link transactions, including rollback when rule persistence fails.
- [ ] Build and deliver the requested APK only after the full verification workflow succeeds.


## CI follow-up — weather time-selection race — 2026-12-30
- [x] Make current forecast-point selection deterministic using an explicit reference timestamp.
- [x] Keep cached forecast display aligned to current wall-clock time while allowing deterministic parser tests.
- [ ] Re-run unit tests, Android test compilation, Kotlin compilation, lint, and the new daily-plan save instrumentation test on the latest main SHA.
- [ ] Build and publish the APK only after the full verification workflow succeeds.


## Release gate execution — 2026-12-30
- [ ] Run the exact-main quality gate and Android emulator instrumentation gate for the Daily Plan save/persistence regression test.
- [ ] Confirm the emulator test result before building the update-compatible Debug APK with the pinned signing certificate.


## Widget Factory closed-plan implementation — 2026-12-30
- Added deterministic one-step layer ordering for canvas elements; front/back controls now operate on the selected canvas element and preserve its other properties.
- Replaced the generic placeholder preview with a second canvas-layout preview using the same normalized positions, dimensions, visibility, and z-order representation as the editor. Preview copy explicitly distinguishes layout preview from launcher rendering.
- Existing per-AppWidget configuration persistence and design-library save/apply/duplicate/update/delete flows were reviewed; instrumentation coverage already asserts independent instance round-trips and deletion isolation.
- Added domain tests for layer ordering, boundary behavior, and unknown IDs. Full CI and launcher/device visual acceptance remain required; no APK or emulator.


## Daily Plan verification correction — 2026-12-30
- [x] Fix the missing domain import in the canonical source-membership unit test, found by the latest CI compiler.
- [ ] Re-run unit tests, Android test compilation, Kotlin compilation, and lint on the corrected main commit.
- [ ] Execute Daily Plan save persistence instrumentation; create an APK only after explicit user request.


## Widget Factory renderer parity — 2026-12-30
- Replaced the canvas renderer's sequential horizontal rows with positioned Glance Box layers. Each element now uses its normalized x/y/width/height inside its overlapping row group; draw order is low-to-high zIndex so higher layers appear in front.
- Kept the legacy non-canvas widget path as a normal row layout. Canvas mode anchors to the top of the widget and fills the remaining canvas height so normalized vertical coordinates stay meaningful.
- Added a domain regression test that verifies overlapping freeform elements are ordered back-to-front by layer.
- The earlier verification failure was an unrelated Daily Plan test import and was corrected on main. This run is verify-only; no emulator or APK. CI result and launcher visual acceptance remain pending.


## Widget design library persistence coverage — 2026-12-30
- Added Android instrumentation coverage for saving and reloading multiple reusable widget designs with independent configurations, updating one design without overwriting another, and deleting one without affecting the rest.
- These tests complement the existing per-AppWidget instance round-trip and deletion-isolation tests. Execution remains part of the verification/device gate; no APK.


## Daily Plan release gate — 2026-12-30
- [ ] Exact-main unit tests, Android test compilation, Kotlin debug/release compilation, and lint; prior run 52748118503 was cancelled before completion and is not a passing result.
- [ ] Android instrumentation remains unexecuted; do not start an emulator unless explicitly requested.
- [ ] Build and deliver an update-compatible signed APK only after explicit user request.


## Widget Factory renderer compile correction — 2026-12-30
- Closed the widget class scope after the positioned Box refactor and constrained SPACER content to its own normalized element bounds.
- Added instrumentation coverage for the reusable design library: independent save/load, updating one design without overwriting another, and deletion isolation.
- Previous exact-main verify identified the missing class brace in the new renderer; this revision triggers verify-only CI. No APK or emulator.


## Widget Factory renderer scope and preview wording — 2026-12-30
- Closed the remaining outer AzkarWidget class scope after the positioned canvas renderer refactor.
- Updated the Freeform editor note to describe actual overlap/layer rendering rather than the retired sequential-row limitation.
- Verify-only CI is required on this exact main revision. No emulator or APK.


## Widget Factory final quality gate — 2026-12-30
- [x] Smart-grid and freeform layout engine: deterministic grouping, transitive overlap grouping, hidden-item filtering, and back-to-front layer order covered by domain tests.
- [x] Canvas renderer: positioned Glance layers use normalized x/y/width/height and z-order; the legacy non-canvas renderer remains unchanged.
- [x] Editor: canvas preview uses the same normalized placement, dimensions, visibility, and z-order contract; layer forward/back controls are implemented.
- [x] Independent persistence: per-AppWidget configurations and reusable design-library save/update/delete isolation have dedicated Android instrumentation tests.
- [ ] Exact-main quality gate: unit tests, debug/release Kotlin compilation, Android test compilation, and lint must pass on this revision.
- [ ] Android instrumentation execution and launcher visual acceptance on phone/tablet remain device-gated; not run without explicit approval.
- [ ] No APK is part of this verification-only gate.


## Daily Plan group-linking Build 48 release gate — 2026-12-30
- [x] Exact-main verification passed on b6cbd57aa89b2ae2bc18a654f9b5dac3a0b80895: unit tests, Android test compilation, Kotlin debug/release compilation, and lint.
- [ ] Build update-compatible APK V13.0.0 Build 48 using the pinned signing certificate.
- [x] Emulator intentionally skipped per user request.


## Widget Factory legacy-to-canvas convergence — 2026-12-30
- New widget instances are initialized on the Widget Factory canvas renderer with a useful conversion of the established default elements.
- Existing saved legacy widget configurations remain on the compatibility renderer until the user explicitly previews and saves the conversion in Widget Studio.
- Added an explicit persisted canvas-mode flag so an intentionally empty canvas stays empty instead of silently falling back to the legacy element list.
- Added a deterministic conversion for every legacy dashboard element, including prayer accountability, selected content, linked dhikr counter, Qibla, and Quran progress.
- Old configuration records without the new flag remain readable and retain their previous rendering behavior.
- Verification required on the exact resulting main revision; Android launcher visual acceptance remains device-gated. No APK or emulator in this change.
- Compatibility refinement: saved canvas configurations created before the explicit mode flag are recognized from their non-empty `canvasElements` array; old legacy-only records remain on the compatibility renderer.
- Legacy conversion allocates weighted vertical space so prayer times, accountability, Quran progress, selected content, and linked counters receive more room than compact date labels.

## Widget Factory merge-readiness gate — 2026-12-30
- [x] One registered AppWidget receiver and one native Glance runtime remain the installed-widget entry point.
- [x] New widget instances and applied catalog templates use the Widget Factory canvas renderer.
- [x] Legacy dashboard configurations have an explicit, previewable conversion covering every legacy element type.
- [x] Existing saved canvas configurations without the new mode flag retain canvas rendering; legacy-only records retain compatibility rendering.
- [x] An intentionally empty canvas is represented distinctly and does not fall back to legacy content.
- [x] Domain and Android instrumentation coverage added for conversion, empty-canvas persistence, legacy compatibility, and template application.
- [ ] Exact-main verification: unit tests, debug/release Kotlin compilation, Android test compilation, and lint.
- [ ] Android instrumentation execution and launcher visual acceptance remain device-gated; do not run without explicit user approval.
- [ ] Retire the compatibility renderer only after installed legacy instances have been migrated and phone/tablet acceptance is confirmed.
- No APK or emulator is part of this verification gate.

## Widget Factory convergence update — 2026-12-30
- Legacy saved widget configurations now migrate automatically to the Widget Factory canvas on first repository access. Migration keeps the original AppWidget ID, selected content, linked dhikr placement, layout, theme, digits, Hijri adjustment, seconds, and background settings.
- Migration is persisted immediately and is covered by Android instrumentation assertions. New saves are normalized to canvas compositions, and a widget with no stored configuration receives a canvas-based default.
- The legacy renderer remains as a defensive compatibility fallback until the user confirms launcher appearance on the target phone and Huawei MatePad/HarmonyOS environment. It is not a second registered widget or provider.
- Exact-main verification is required for this migration change. Instrumentation execution and physical launcher acceptance remain open; no APK or emulator was produced.


## Widget Factory merge gate update — 2026-12-30
- [x] Existing legacy widget configurations migrate automatically on first access and are persisted as canvas compositions.
- [x] New repository saves are normalized to canvas; new widget instances and templates start in canvas mode.
- [x] Migration regression coverage checks preserved AppWidget ID, selected content, linked counter, layout, theme, digits, Hijri adjustment, seconds, and background settings.
- [x] One registered receiver and one native widget runtime remain; no duplicate provider is introduced.
- [ ] Exact-main unit tests, Android test compilation, debug/release compilation, and lint for this migration commit.
- [ ] Run Android instrumentation and verify launcher behavior on the Huawei MatePad/HarmonyOS target and a phone only after user approval.
- [ ] Remove the now-defensive compatibility renderer only after device acceptance confirms migrated instances render correctly. No APK is required for this gate.


## Widget Factory auto-migration exact-main verification — 2026-12-30
- [ ] Run unit tests, debug/release Kotlin compilation, Android test compilation, and lint on the migration implementation.
- [ ] Android instrumentation execution and launcher acceptance remain device-gated; no APK or emulator without explicit approval.


## Widget template geometry and battery component — 2026-12-30
- Catalog templates now create canvas elements directly from their normalized x/y/width/height values instead of flattening them into a generic vertical legacy list.
- Applied templates retain element order, font presets and sizes, explicit text colors, digit preference, background mode/opacity, and freeform geometry. The template preview now uses the same normalized canvas coordinates.
- Counter/ring/progress decorative parts are consolidated into one functional counter or Quran-progress canvas element instead of generating duplicate controls.
- Dedicated battery element is live through Android BatteryManager without adding a permission. Quran templates bind to the offline Quran verse selector; adhkar templates bind to the saved dhikr selector; custom text templates open the free-text property.
- Instrumentation coverage checks template geometry, theme/background settings, battery/Quran/dhikr semantics, and that every catalog template produces valid canvas elements.
- Exact-main verification is pending. No APK or emulator.


## Widget Factory exact-main verification and merge gate — 2026-12-30
- [x] Widget Factory source integration is already on `main` at `b31f11ba502a9c0db0063a25ab04dd8f020aa039`; no separate Widget Factory pull request remains to merge.
- [x] Exact-main verification run `52788942234` succeeded: unit tests, Android test compilation, Kotlin debug/release compilation, and lint.
- [x] One registered AppWidget receiver and one Jetpack Glance runtime remain; template geometry and battery component are included.
- [x] Legacy saved configurations are automatically migrated and persisted as canvas compositions while preserving AppWidget IDs and saved settings.
- [ ] Android instrumentation execution and launcher visual acceptance on Huawei MatePad/HarmonyOS plus a phone remain device-gated; they were not run in this verification run.
- [ ] Keep the compatibility renderer until installed-widget behavior is accepted on real launchers. Do not delete this fallback based only on compilation/unit-test success.
- No APK or emulator was produced for this verification gate.


## Widget Factory cleanup and integration audit — 2026-12-30
- [x] Remove the obsolete legacy element-list/preset/reorder panel from Widget Studio; it edited `elements` while the active canvas uses `canvasElements`.
- [x] Keep only the canvas editor as the active composition surface.
- [x] Preserve old configuration decoding, migration, AppWidget IDs, and the defensive renderer fallback so installed users do not lose saved widget settings.
- [x] Confirm Widget Factory source, templates, weather, Quran verse binding, fonts, shared palette, design library, and migration are already integrated on `main`; no separate Widget Factory branch/PR needs merging.
- [x] Confirm the Build 48 companion fixes are present on `main`: Daily Plan V13 create/link/save validation and rollback, saved-group snapshot refresh, group-link regression coverage, MET Norway provider/cache/parser tests, group-header restore/reset actions, canonical theme propagation, and Home Serenity dashboard.
- [x] Prior exact-main gate `52788942234` passed unit tests, Android test compilation, Kotlin debug/release compilation, and lint before this editor cleanup.
- [x] [verify] Exact-main run `52838477245` passed unit tests, Android test compilation, Kotlin debug/release compilation, and lint after this cleanup.
- [ ] Run instrumentation and visually accept migrated/new widgets on Huawei MatePad/HarmonyOS and a phone only with user approval.
- [ ] Retire migration/fallback code only after device acceptance and proof that no installed legacy configurations remain at risk.
- [ ] Keep APK builds frozen until the Widget Factory is fully accepted; no `[build]` or emulator job in this gate.


## Saved-group link persistence regression — 2026-12-30
- [x] Strengthen the existing-group Daily Plan UI regression: selecting a saved group now flows into a real `DailyPlanRuleAuthoringRepository` write and is read back from `DailyPlanRuleStore`.
- [x] Assert persisted group ID/name, canonical dhikr ID, scheduled time, placement, and daily recurrence; clear isolated test preferences after the assertion.
- [x] [verify] Exact-main run `52838477245` passed unit tests, Android test compilation, Kotlin debug/release compilation, and lint on this revision. No APK or emulator.


## Shared MET Norway provider — app and widgets — 2026-12-30
- [x] Use the same `MetNoWeatherRepository`, coordinate key, cache, freshness policy, Arabic condition mapping, and provider attribution in the app home dashboard and native widgets.
- [x] Load the last successful forecast first for offline display, then refresh stale data asynchronously on the IO dispatcher using the explicitly configured prayer-dashboard coordinates; no GPS permission or second provider.
- [x] Show location, current temperature/condition, humidity, wind, daily range, source attribution, and cached update time on the home dashboard.
- [ ] [verify] Run unit tests, Android test compilation, Kotlin debug/release compilation, and lint on exact main. No APK or emulator.
- App-wide display is source-integrated; live network behavior and layout acceptance remain pending device review. APK remains frozen until Widget Factory acceptance.


## Shared weather and large-counter quick completion — 2026-12-30
- [x] Home dashboard now reads the same MET Norway cache/provider as native widgets; stale refresh runs on IO using the saved prayer-dashboard coordinates and does not request GPS.
- [x] Show weather location, current temperature/condition, humidity, wind, daily range, attribution, and cached update time on the app home screen.
- [x] Extend the existing large-target quick-complete action to ordinary adhkar reading as well as Daily Plan: target >= 100 and incomplete only.
- [x] The action writes the target count through the existing counter gateway, records the full delta once, refreshes linked widgets, and keeps the existing undo and completion-behavior rules. Old card layout uses the same action; focus-mode layout remains unchanged.
- [ ] [verify] Run unit tests, Android test compilation, Kotlin debug/release compilation, and lint on exact main. No APK or emulator.
- Build 48/APK remains frozen until Widget Factory acceptance is complete.


## Home routing and saved-group reset — 2026-12-31
- [x] Keep V13 top-level collection identity distinct from the nested section/category ID.
- [x] Route Home morning/evening/after-prayer shortcuts and category-based browsing through the combined collection matcher.
- [x] Allow saved user groups to enter and consume the completed-list reset queue through canonical group membership.
- [x] Add regression tests for morning/evening V13 section routing.
- [ ] Review Daily Plan group linking end-to-end against the single canonical group manager; prove saved and edited membership, persistence, reopen, and progress context.
- [ ] Audit any remaining Widget Studio settings and complete real-launcher acceptance; per-element typography and multi-group counter selection/rendering are now implemented.
- [ ] Validate group hide/restore and counter reset on exit/re-entry, including user groups and custom groups.
- [ ] Run exact-main verification after all blockers are fixed. Do not build APK before closure.


## Daily Plan group-link schedule integrity — 2026-12-31
- [x] Strengthen the existing canonical authoring repository's post-save readback: one-time links must retain the selected date; recurring links must retain active-from, active-until, and the exact recurrence pattern.
- [x] Add Android instrumentation coverage for one-time and weekly group links, including placement, time, group ID, and initial progress state.
- [ ] Exact-main verification of this follow-up is pending. Android instrumentation execution remains device-gated; no APK or emulator.
- [ ] Continue the broader saved/edited group membership, reopen, and progress-context lifecycle audit before closing the Daily Plan blocker.


## Widget Factory overlapping-group counter — 2026-12-31
- [x] Deduplicate the final resolved adhkar list by canonical dhikr identity before rendering a widget counter, preserving the first selected placement and its independent counter.
- [x] Keep legacy entries with blank canonical identity independent instead of accidentally collapsing them.
- [x] Add a domain regression test for overlapping saved groups and multiple placements of the same canonical dhikr.
- [ ] Exact-main verification requested for saved-group edit preservation, progress context, Widget Studio fonts, and overlapping-group counter deduplication. No APK or emulator.


## Daily Plan saved-group edit/reopen correction — 2026-12-31
- [x] Restore the saved group ID when reopening a plan rule whose selected members share that group identity.
- [x] Rebuild selected members from the latest canonical group-manager membership on reopen, rather than the stale per-item selection snapshot.
- [x] Add Compose instrumentation coverage: edit a linked group in the unified manager, reopen the Daily Plan editor, save the refreshed members, and verify shared group identity, progress context, name, and initial progress in persisted rules.
- [ ] Exact-main verification pending. Physical instrumentation remains device-gated; no APK or emulator.


## Widget Studio per-element typography — 2026-12-31
- [x] Expose Arabic and Latin font overrides for the selected canvas element using the existing supported font presets.
- [x] Add an explicit reset action so an element can inherit the widget-wide font settings again.
- [x] Renderer already consumes per-element font overrides; this change exposes the persisted model capability in the editor.
- [ ] Exact-main verification pending. No APK or emulator.


## Daily Plan saved-group edit/reopen correction — 2026-12-31
- [x] Restore the canonical saved-group ID when editing a plan row whose item belongs to that group.
- [x] Keep single-row edits scoped to that one dhikr even if the saved group's current membership changed; preserve its group/progress context without incorrectly requiring the entire group to be selected.
- [x] Multi-member editor sessions refresh from the unified group manager and retain complete-membership validation.
- [x] Add Compose instrumentation coverage for editing a changed linked group and verifying the saved row retains group ID, progress-context ID, name, and progress state.
- [ ] Exact-main verification pending. No APK or emulator.


## Daily Plan saved-group edit/reopen correction — 2026-12-31
- [x] Restore the canonical saved-group ID when editing a plan row whose item belongs to that group.
- [x] Keep single-row edits scoped to that one dhikr even if the saved group's current membership changed; preserve its group/progress context without incorrectly requiring the entire group to be selected.
- [x] Multi-member editor sessions refresh from the unified group manager and retain complete-membership validation.
- [x] Add Compose instrumentation coverage for editing a changed linked group and verifying the saved row retains group ID, progress-context ID, name, and progress state.
- [ ] Exact-main verification pending. No APK or emulator.


## Widget Factory independent counter cards — 2026-12-31
- [x] Resolve selected placement IDs separately for each visible canvas counter element.
- [x] Keep canonical-dhikr deduplication scoped to its own card; two cards may intentionally show the same dhikr with independent placement counters.
- [x] Restrict the legacy single-placement fallback to a canvas with exactly one counter, preventing an unconfigured second card from inheriting another card's selection.
- [x] Add domain tests for multiple independent counters, overlapping placement selections, empty cards, and single-counter legacy fallback.
- [ ] Exact-main CI: unit tests, Android test compilation, debug/release compilation, and lint.
- [ ] Physical launcher acceptance and remaining Widget Factory closeout checks remain open. No APK or emulator.


## Widget Factory independent counter-card verification — 2026-12-31
- [x] Resolve each canvas counter from its own selected placement IDs; no shared first-card selection.
- [x] Keep canonical identity deduplication local to each card, so repeated content in separate cards keeps separate placement progress.
- [x] Keep legacy fallback limited to a single counter card.
- [x] Add domain tests for per-card resolution and fallback boundaries.
- [x] Add Android persistence instrumentation coverage for two counter cards with independent overlapping selections.
- [ ] Exact-main CI must pass unit tests, Android test compilation, Kotlin debug/release compilation, and lint.
- [ ] Instrumentation execution and real launcher acceptance remain separate device/emulator gates; no APK.

## Widget Studio native launcher pin flow — 2026-12-31
- [x] Add an in-app request to pin a new native Azkar AppWidget through Android's launcher-supported pin API.
- [x] Keep the existing manual launcher-list fallback when the launcher does not support direct pin requests.
- [x] Explain that launcher approval must be completed externally and the Studio reopened to select/configure the new AppWidget ID.
- [ ] Exact-main verification and launcher acceptance pending. No APK or emulator.

- [verify] Exact-main gate for independent counter-card rendering/persistence and native launcher pin request; no APK or emulator.


## Widget Studio duplicate launcher-action cleanup — 2026-12-31
- [x] Remove the duplicate onboarding pin button; keep the single direct pin action in the existing widget-instance settings flow.
- [x] Preserve manual launcher instructions in onboarding for launchers without pin support.
- [x] Confirm Android minSdk is 26, matching the native pin API baseline.
- [ ] Exact-main verification for this UI cleanup pending; physical launcher acceptance and remaining Widget Factory closeout remain open. No APK or emulator.

## Emerald Sanctuary settings and icon replacement — 2026-12-31
- [x] Recover and inspect the complete uploaded ZIP from the Library.
- [x] Reject duplicate/partial settings repository, fake download queue, and side-channel widget preferences from the sample pack.
- [x] Consolidate the pack's semantic icons into the existing canonical icon catalog (23 semantic IDs).
- [x] Add the missing 11 VectorDrawable resources and map every catalog ID through the existing resolver.
- [x] Add catalog uniqueness, full semantic coverage, and style-fallback regression tests.
- [x] Redesign the Appearance Studio's primary theme selector as eight visual brand cards with an expandable complete preset list.
- [x] Add icon-style previews and use semantic catalog icons in settings section navigation.
- [ ] Replace the remaining old SettingsDialog navigation and presentation with the new unified settings hub; retain every current functional control.
- [ ] Complete AppSettings JSON backup/import with round-trip, malformed-input, and unsupported-version tests.
- [ ] Implement a lossless migration for every active setting key before removing the old persistence adapter; preserve the original store for rollback until verified.
- [ ] Verify global palette/font/icon settings propagate to all app screens and existing Widget Factory instances through the canonical source.
- [ ] Remove superseded settings UI/icon code only after repository-wide reference and data-compatibility audits.
- [ ] Exact-main Kotlin/unit/Android-test-compilation/lint verification, then update-compatible APK build using the pinned installed-app certificate. No emulator unless requested.

## Settings control-center UI follow-up — 2026-12-31
- [x] Replace the horizontal settings tab strip with the semantic control-center grid.
- [x] Replace theme chips with eight visual primary theme cards and an expandable all-themes view.
- [x] Add visual icon previews for global icon style and semantic settings section navigation.
- [ ] Finish auditing each legacy settings subcomponent and map every active control to the final new hub before removing old UI code.
- [ ] Complete settings backup/import and verify a lossless migration plan for all active preference keys before replacing persistence.
- [ ] Exact-main verification on the final combined settings/icon changes, then build an update-compatible APK with the pinned installed-app signing certificate.


## Semantic icon coverage extension — 2026-12-31
- [x] Extend the existing icon token/catalog/resolver only; no parallel registry.
- [x] Add stable semantic IDs and three temporary visual variants for Favorites, Tasbih, and Qibla.
- [x] Connect the three IDs to the existing home semantic-icon renderer and use the morning token constant instead of a raw string.
- [x] Update catalog regression coverage and the icon-pack index.
- [ ] Exact-main CI for commit 2783e8b must pass before this slice is marked verified.
- [ ] Continue the repository-wide audit/migration of Quran, prayer, Widget Studio, settings, and common actions; preserve V13 group/subgroup glyph metadata and existing settings/widget behavior.

## Appearance Studio navigation polish — 2027-01-01
- [x] Map the Appearance Studio navigation entry to the existing `SETTINGS_APPEARANCE` semantic icon token.
- [x] Preserve the existing AppearanceSheet route and canonical settings callbacks/repositories.
- [ ] Exact-main Kotlin/unit/Android-test-compilation/lint verification remains pending; the preceding workflow runs were skipped and this commit has no reported push run yet.
- [ ] Continue the full AppearanceSheet-to-unified-hub integration only after its complete control/callback parity is preserved. No APK or emulator.

## Appearance Studio route continuity — 2027-01-01
- [x] Return to the Settings dialog after closing/cancelling/applying Appearance Studio when it was opened from Settings.
- [x] Keep direct Appearance Studio entry from adhkar tools independent of Settings.
- [x] Preserve image import cleanup and home-appearance draft apply/cancel behavior.
- [ ] Full in-dialog Appearance Studio content integration and control-parity regression coverage remain open.
- [ ] Exact-main CI verification for code commit `32710e2d5052257cfd15796f5f05df089f7aac2b` remains pending. No APK or emulator.

- [x] Place the route-close helper after the Settings visibility state it updates; source-order verified in commit `81c42e61ff59d16fc372e3e4f86330692a5e1dee`.
- [ ] Exact-main CI for the route-continuity change and source-order correction remains pending.


## Unified Settings / Appearance integration — 2027-01-01 follow-up
- [x] Re-audit the exact `main` AppearanceSheet and SettingsDialog boundaries before refactoring.
- [x] Confirm the existing route-continuity change does not yet embed Appearance Studio in SettingsDialog.
- [ ] Extract the existing Appearance Studio controls into one reusable content surface without duplicating state, repositories, image lifecycle, or callbacks.
- [ ] Host that same content surface inside SettingsDialog and retain the standalone direct-entry wrapper.
- [ ] Add regression coverage for theme/font/icon/glass/home-card edits, image import/apply/cancel cleanup, reset, and returning to the correct Settings section.
- [ ] Run exact-head Kotlin/unit/Android-test-compilation/lint CI successfully before marking the integration complete. No APK or emulator.


## Closed slice: embed Appearance Studio in Settings — 2027-01-01
- [x] Reuse the current Appearance Studio content in both embedded and standalone presentation modes.
- [x] Render the Appearance section inside SettingsDialog without navigating to a separate sheet.
- [x] Preserve existing AppSettings persistence, HomeAppearance draft/apply/cancel, image import cleanup, reset confirmation, and standalone direct entry.
- [x] Remove the obsolete SettingsDialog navigation callback after the in-place section became authoritative.
- [ ] Verify Kotlin compilation, unit tests, Android test compilation, and lint on the exact main head; workflow evidence is not yet available.
- [ ] Follow-up regression review: confirm all appearance section shortcuts select the in-dialog section and that home image cancellation cleans pending imports.
- APK and emulator remain out of scope.

## Appearance Studio embedded lifecycle review — 2027-01-01
- [x] Recheck exact-main image-import generation handling: imports completing after cancellation or leaving both Appearance Studio and Settings are deleted instead of being attached to a stale draft.
- [x] Centralize pending Home Appearance draft discard; invoke it for cancel, sheet dismissal, Settings dismissal, and every route that leaves Settings.
- [x] Confirm embedded Appearance Studio uses the SettingsDialog's single outer scroll container; standalone mode retains its own sheet scroll and dismissal wrapper.
- [x] Confirm Apply persists the draft before replacing live AppSettings, then removes superseded and unselected imported image files; failed saves retain the draft for retry.
- [x] Confirm reset confirmation and all existing Appearance Studio controls remain shared in embedded and standalone modes.
- [ ] Exact-head verification required: Kotlin compilation, unit tests, Android test compilation, and lint. No APK and no emulator.

## Appearance Studio compile gate — 2027-01-01
- CI run `53101235862` exposed one Kotlin compile error: the image-picker callback referenced `showSettings` before its declaration.
- Fixed on `main` in `6058e00` by moving the existing remembered state declaration above the callback; no duplicate state or behavior change.
- Re-running the verification workflow on this exact source revision. APK and emulator remain disabled.
- Gate status: pending CI result.


## Unified Settings verification closeout — 2027-01-01
- [x] Verify the in-dialog Appearance Studio integration on exact `main` commit `73e24488ae718cf74c6a6037f294a4346d9541c8`.
- [x] GitHub Actions run `53119790346` passed unit tests, Android test compilation, Kotlin compilation, lint, icon asset verification, and Quran Tajweed payload verification.
- [x] Keep APK assembly, signing-key verification, and emulator instrumentation skipped for this verification-only slice.
- [ ] Add focused regression coverage for Settings destination routing and Home Appearance draft/image-import lifecycle; no dedicated test currently exists in the top-level settings test inventory.
- [ ] Continue parity integration of remaining settings owners while preserving their current repositories and persistence semantics.


## Settings regression guard — 2027-01-01
- [x] Add a pure settings destination policy and wire SettingsDialog initial routing through it.
- [x] Guard asynchronous Home image imports against stale generations and closed Settings sessions.
- [x] Add JVM tests for all nine destinations, invalid fallback, and import session acceptance.
- [ ] Confirm exact-main CI for code commit `8640f19dc1eb56bdc73c59b2a914b3b441738857`.
- Verification trigger: `[verify] docs: verify settings regression guard`.
- [ ] Add coverage for complete Home appearance draft apply/cancel and temporary-file cleanup; current tests cover the async acceptance guard only.
- [ ] Continue settings-owner parity integration without creating a second persistence store.

## Home appearance image lifecycle guard — 2027-01-01
- [x] Extract pure image import retention and apply-cleanup policy.
- [x] Wire the existing MainActivity image import/apply flows to that policy without adding a store.
- [x] Add regression tests for newest-12 retention, trimmed-import cleanup, persisted-image removal, and pending-image retention.
- [ ] Confirm CI run 9380 for code head `5d230813bda8cbe5ec93c41d94122ba1c98c95f6`.
- [ ] Add UI-level coverage for apply/cancel interaction and verify Android document-picker behavior on device.

## 2027-01-01 — Settings image-import compile gate
- Fixed the unresolved `merged` reference in `MainActivity.kt`; the image-library status now reports `importPlan.retainedUris.size`, matching the policy result and the 12-image cap.
- The previous verification run failed at Kotlin compilation before unit tests could execute. A fresh `[verify]` run is required to confirm compilation, tests, and lint.
- No APK was requested or produced by this work.

## 2027-01-01 — Widget appearance propagation
- Follow-app widgets now receive an explicit refresh after a successful global appearance save (theme, palette, typography/accessibility appearance controls) and after the home-appearance draft is successfully applied.
- Refresh is requested only after persistence succeeds; failed saves do not trigger a widget refresh. The existing WidgetRefreshWorker and existing settings repository remain the only paths.
- Verification for the change is pending on GitHub Actions. No APK was built.


## Settings persistence race closeout — 2027-01-02
- [x] Recheck the failed-save generation after the asynchronous durable-snapshot reload, before applying rollback or reporting recovery failure.
- [x] Add regression coverage proving stale recovery generations cannot replace newer settings edits.
- [ ] Verify the corrected exact main head with unit tests, Android test compilation, Kotlin compilation, and lint. No APK or emulator.
- Follow-up correction: the recovery guard is now a member of `SettingsFlowPolicy`, and the regression test is inside its test class.
- Verification trigger: this documentation commit uses the required `[verify]` prefix.

- Follow-up compile-safety correction: keep `shouldApplySettingsRecovery` as a member of `SettingsFlowPolicy` so the activity and JVM test use the same API.


## Settings / visual identity closure — 2027-01-02
- [x] Confirm one settings domain contract and one active persistence adapter; no duplicate DataStore or settings store.
- [x] Route five bottom-navigation icons through the semantic icon catalog and global icon style.
- [x] Guard post-save cleanup/callback/widget effects against stale save generations.
- [x] Archive stray root-level policy/test copies; retain canonical Android source/test paths.
- [x] Document settings, theme, widget, and icon execution paths.
- [ ] Run exact-head CI for this integration commit.
- [ ] Complete source-wide legacy drawable reference audit before archiving/removing old icon resources.
- [ ] Verify all secondary screens and widget previews consume the same palette/style tokens; no APK or emulator in this gate.

- Verification trigger: run unit tests, Android test compilation, Kotlin debug/release compilation, and lint on the integrated settings/icon commit above; no APK or emulator.


## Settings and icon connection — 2027-01-02
- [x] Central semantic icon renderer in existing resolver path.
- [x] Explicit and tested icon routing for all nine settings sections.
- [x] Apply persisted global icon style to settings studio, bottom navigation, prayer settings, and key Quran reader actions.
- [ ] Complete repository-wide reference audit for remaining legacy/Material icons.
- [ ] Archive only assets with no active references and confirm all theme/settings controls remain connected.
- [ ] Pass exact-head unit tests, Android compilation, and lint.

- Exact-head verification trigger for the settings/icon integration: run unit tests, Android test compilation, Kotlin compilation, and lint only; no APK.


## Group crash hardening — 2027-01-02
- [x] Deduplicate canonical dhikr IDs before building the existing group-member picker's LazyColumn sections and member keys.
- [x] Add a regression test proving repeated V13 projections of the same canonical ID render as one selectable item.
- [ ] Pass exact-main unit tests, Android test compilation, Kotlin compilation, and lint.
- [ ] Continue auditing the existing group-management entry points and persistence/migration paths; do not declare device crash-free without a captured stack trace and device acceptance.
- No APK and no emulator.

- Exact-main verification trigger after the documentation sync: `[verify] Run group picker stability regression checks (no APK)`.

- [x] Pass the persisted global icon style into the adhkar landing, management center, encyclopedia manager, prayer dashboard, and widget studio.
- [ ] Run exact-head unit tests, Android test compilation, Kotlin compilation, and lint after all screen call sites are connected.

- [build] User explicitly authorized the Debug APK after the three readiness checks; run the repository's guarded verify + pinned-signing + APK pipeline on main. Emulator remains disabled.
