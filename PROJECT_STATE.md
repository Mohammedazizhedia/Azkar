## Widget canvas capacity guard — 2027-01-02
- Centralized new canvas-element placement in WidgetCanvasLayoutEngine.
- The starter canvas accepts 24 elements in distinct 3×8 cells; Add and Copy disable at capacity to prevent hidden overlap.
- Existing saved coordinates are preserved. The 24-element regression test and exact-main CI are pending; physical launcher acceptance remains open.

## Widget Factory live-preview and theme discoverability follow-up — 2027-01-02
- Made the independent theme gallery visible without first disabling app-theme inheritance. Selecting a gallery theme now automatically switches that widget instance to independent theme mode; the existing follow-app checkbox remains available.
- Replaced kind-only canvas labels with content-aware preview text for saved dhikr and free text, plus representative labels for dynamic widget elements.
- Canvas preview now honors each element's configured text color, background color, and opacity. The preview is explicitly labelled as representative rather than a live Glance rendering.
- Exact-main verification is pending. Physical launcher output and device acceptance remain open.

## Widget Factory repair — 2027-01-02
- Fixed the current-main Kotlin compile blocker in the shared Widget Factory preview: outer canvas height is captured explicitly instead of relying on an unavailable implicit BoxWithConstraints receiver.
- Replaced the old two-column placement with a visible three-column staggered placement and monotonic z-order for newly added canvas elements; existing saved element geometry is not rewritten.
- Exposed the supported independent theme catalogue as Arabic-labelled palette cards with live color swatches instead of hiding it in an English-only dropdown.
- Added quick text/background color presets beside the existing per-element HEX fields; existing per-element color persistence and Glance rendering remain the source of truth.
- The legacy DashboardWidgetElement path remains compatibility/fallback for already-saved widget configurations. New canvas designs keep canvasCompositionEnabled=true and render through the Widget Factory path; no second widget provider, store, or editor was added.
- Exact-main verification of this repair is pending. No APK, emulator, or physical-device acceptance is claimed.
- Remaining acceptance: test repeated additions and save/reload, validate all theme/color swatches against Glance output, confirm counter refresh and multiple widget instance isolation on phone/tablet launchers, then archive obsolete compatibility code only if migration tests prove it safe.

## Appearance Studio single-shell routing — 2027-01-01
- Moved the Adhkar reader's «تخصيص المظهر» entry point into the existing SettingsDialog by selecting its appearance destination; Appearance Studio now opens inside the same settings shell rather than as a second modal surface.
- Removed the obsolete standalone showAppearance route and its return-to-settings flag. The same AppearanceSheet content and controls remain embedded through the existing renderer.
- The Home appearance draft now follows the SettingsDialog open/close lifecycle. Import completion is accepted only while Settings is open; cancelled/late imports are still cleaned up.
- Apply continues to persist through the existing SharedPreferencesSettingsRepository / azkar_preferences; cancel/dismiss discards pending imported images and restores the persisted Home appearance. No new store, settings model, or parallel UI was introduced.
- Code commit: 2b590697ffebdb059cd9d1757080de7f374631a8.
- Exact-main verification is pending. No APK, no emulator, and no device acceptance.
- Remaining in this closed settings phase: add targeted navigation/draft lifecycle regression coverage, then continue parity integration for the remaining settings owners without changing their repositories.

## Settings navigation first integration slice — 2027-01-01
- Added a dedicated `استوديو المظهر` destination to the existing settings navigation grid, separating the former `المظهر` label for general settings into `عام`.
- The new destination routes to the already-active, full AppearanceSheet via the existing `onOpenAppearance` callback. No appearance controls, persistence keys, repositories, or reset/apply semantics were moved or rewritten.
- This is a navigation integration slice only, not completion of the unified settings hub. The current AppearanceSheet remains a separate surface until all of its inputs and actions can be hosted without losing parity.
- Code commit: `b455b38ffd723f52b0fc0ae5879643528eb757ff`.
- Exact-main verification is required for this code change. No APK and no emulator.

## Settings hub parity audit — 2027-01-01

- Re-read the exact current `main` implementations in `MainActivity.kt`, `AppSettings.kt`, and `SharedPreferencesSettingsRepository.kt` before planning any UI replacement.
- Confirmed the active settings UI is still split between the eight-section `SettingsDialog` (`general`, `day`, `experience`, `prayer`, `sources`, `quran`, `groups`, `items`) and the separate `AppearanceSheet`. The dialog also exposes navigation into the appearance studio, content revision management, Azkar management, Widget Studio, prayer dashboard, and Quran reader.
- Recorded the AppearanceSheet parity inventory: appearance mode; 30 selectable theme presets with per-preset light/dark palette customization (seven semantic colors); global semantic icon style; glass enable/material/opacity/glow/icon scale; global and adhkar-specific font families; adhkar letter spacing; reading font scale and line spacing with previews/presets; legacy/new adhkar card design choice; independent Quran font scale; card radius; Home background image library/selection/position/fit/overlay; Home card style/opacity/radius/padding/spacing/density; Home icon family/scale; Home typography inheritance/font family/scale/weight/line height/letter spacing; per-card overrides; reduce motion, haptics, sound; and reset/cancel/apply flows.
- Confirmed `AppSettings` is intentionally the platform-neutral settings contract, not the entire app preference database. It includes appearance mode, icon style, theme ID and palette customization map, time format, accessibility/typography/glass preferences, global repetition default, completion behavior, focus screen-on, ijtihadi-count preference, and Home appearance.
- Confirmed `SharedPreferencesSettingsRepository` persists this contract in the existing `azkar_preferences` store and performs legacy-key compatibility/migration. Other active controls are owned by their existing domain repositories/preferences (operational day, Quran reading, adhkar experience, prayer, reminders, content warning/verification, group/item targets and management). A replacement hub must compose these existing owners; it must not force them into a new parallel `AppSettings` or store.
- No settings code was changed in this audit. The safe implementation boundary is now explicit: first build a parity checklist and tests around the existing settings owners, then consolidate navigation while preserving each owner and its save/apply semantics. Do not remove the current dialog or sheet until all eight sections and the full AppearanceSheet inventory are reachable and regression-tested.
- No APK, emulator, new branch, or new preferences store.

## Icon catalog syntax correction — 2026-12-31
- Fixed the missing list separator between `ACTION_DOWNLOAD` and `ADHKAR_FAVORITES` in `AzkarIconCatalog.kt`; this was a Kotlin compile blocker introduced with the expanded 26-token catalog.
- The earlier exact-main run for commit `f0979d2` was skipped, not passed. A new `[verify]` run is required for the corrected main head.
- No APK build and no emulator.

## Icon coverage audit and V13 source-icon wiring — 2026-12-31
- Current implementation base before this audit: 23 stable semantic icon IDs with 69 VectorDrawable variants (line/filled/subtle-3D), one catalog and one resolver.
- Exact-main CI for the prior icon catalog commit `8e23691788ab85db7a8809e8e0c5cbae763a9d35` completed successfully in Actions run `53010571856`; the APK job was skipped as intended.
- Repository audit found V13 already carries emoji icon metadata for all 29 groups and their subgroups. The app was loading this map and using it in the landing collection/subgroup models, but the navigation drawer still rendered generic Material folder/category glyphs.
- Wired the existing V13 metadata into both category tiles and subgroup rows in the Adhkar drawer, retaining the existing Material glyph as a safe fallback. No new icon registry, IDs, or resource family was added.
- Remaining scope: audit and migrate the remaining Material icon consumers in Quran, prayer, settings, widget studio, and common actions to the existing catalog/semantic icon system; expand the catalog only where bespoke vector artwork is justified. No APK or emulator.

## Current verified state — Build 49 and settings/icon closeout — 2026-12-31
- Canonical main commit: `f107078f8c8d77fc1d29b8e74ac401b0371a6372`; version `13.0.0`, build `49`.
- GitHub Actions run `52978556732`: stable Debug signing-key verification, unit tests, Android test compilation, Kotlin compilation, and lint all passed. The update-compatible Debug APK was assembled, its application identity/version/signing certificate were verified, and artifact `azkar-debug-apk-9147` was uploaded. Emulator instrumentation execution was skipped; no physical-device acceptance is claimed.
- Build 49 is a verified candidate, not final completion of the requested settings/icon replacement.
- Confirmed remaining: the existing `SettingsDialog` and `AppearanceSheet` implementations are still active in `MainActivity.kt`; the full settings hub replacement, complete legacy icon-reference audit/replacement, and settings backup/import plus lossless persistence migration are not closed.
- Keep the existing `AppSettings` contract and `SharedPreferencesSettingsRepository` as the data source until every preference and reader/writer has a tested migration. Do not introduce a reduced duplicate state model or destructive reset.
- Next closed phase: replace the settings UI against the complete existing settings contract; migrate all entry points; route all icon consumers through the canonical semantic catalog; remove obsolete UI/icon code only after reference and regression tests pass; then run exact-main verification and issue a new update-compatible APK.

## Emerald Sanctuary settings/icon pack audit and compile correction — 2026-12-31
- Audited the supplied pack against the actual main architecture before integration. Existing AppSettings already owns global appearance, icon style, theme palettes, typography/accessibility, and home appearance; SharedPreferencesSettingsRepository is the active persistence adapter. Existing icon catalog, resolver, VectorDrawable assets, Quran download center, and native widget provider are already present.
- Did not add a second Settings contract, unused Compose entry point, fake DownloadManager queue, or a parallel widget-sync preferences channel. The supplied sample download controller reports synthetic progress and its reset/cache behavior is not safe to adopt as production code. A DataStore migration must preserve the full existing AppSettings schema and be wired to all current readers/writers before replacing the active store.
- Fixed the exact-main Kotlin compile blocker: HomeDashboardScreen already receives persisted iconStyle, but its body incorrectly referenced appSettings outside MainActivity scope. All such body references now use the existing parameter; no settings behavior or persisted values changed.
- Exact-main verification is queued by this [verify] commit. No APK and no emulator.

## Verification trigger — widget atomic counter guard and compile fix — 2026-12-31
- Run exact-main Kotlin compilation, unit tests, Android test compilation, and lint. Verify only; no APK and no emulator.

## Latest Widget verification follow-up — 2026-12-31
- Exact-main run `52968327053` failed at Kotlin compilation. Compiler output identified unrelated Home dashboard icon-style wiring: `appSettings` was referenced outside its scope, `DeepObsidianHomeActionCard` was passed an unsupported argument, and a local vector was referenced before declaration.
- Corrected the Home dashboard parameter flow and action-card signature; moved semantic vector initialization before the local composable.
- The Daily Plan atomic target-guard implementation and concurrency test remain in place. Exact-main re-verification is pending; no APK or emulator.

## Verification trigger — atomic Daily Plan widget target guard — 2026-12-31
- Trigger exact-main CI for the atomic counter ceiling and concurrent instrumentation regression test. Verify only; no APK and no emulator.

## Widget counter atomic target protection — 2026-12-31
- Replaced the widget's separate Daily Plan count-check/write sequence with an atomic `maxCount` guard inside `DailyPlanDhikrProgressStore.apply`, protected by the shared mutation lock.
- Widget decrement now delegates the zero floor to the same atomic store operation rather than performing a stale pre-read.
- Added a concurrent 40-action instrumentation regression test proving the active and cumulative plan counters stop at the configured target.
- Exact-main verification is pending for this follow-up. No APK, no emulator, and no device acceptance.

## Widget counter — Daily Plan V2 Adhkar integration — 2026-12-31
- Reused the existing `DHIKR_COUNTER` canvas element; no duplicate counter kind or parallel widget path was added.
- Added a backward-compatible per-counter `useDailyPlanAdhkar` source flag. When enabled, the card reads the current operational day's OpenV2 Adhkar projection, resolves only verified V13 placement/canonical identities, and displays the target and date/context-scoped progress from `DailyPlanDhikrProgressStore`.
- Widget +/− actions now write directly to the same date-scoped Daily Plan Adhkar ledger for plan-backed rows; manual/group counter cards continue using the existing global placement ledger unchanged.
- Preserves `adhkarProgressContextId`, so the same canonical dhikr in separate plan groups does not merge progress. Closed/unavailable plan dates fail closed instead of falling back to global counts.
- Added unit coverage for V2 Adhkar row filtering, canonical identity requirements, and context-aware deduplication. Added persistent config round-trip coverage.
- Exact-main GitHub Actions run `52964600234` passed on commit `212afec24049266ba12667272e0c9d2612c1455c`: unit tests, Android test compilation, Kotlin compilation, and lint. No APK, no emulator, and no device acceptance.

## Hidden adhkar restoration scope correction — 2026-12-31
- Corrected the shared collection-membership resolver to include hidden/dismissed placements when calculating group membership. This allows restore actions, completed-list detection/reset, and hidden-count display to see the exact members that were previously filtered out.
- Regression verification for this correction is pending on the exact `main` revision. No APK or emulator.

## Completed Adhkar list re-entry defect — 2026-12-31
- Root cause addressed: completed-list reset was triggered only by in-app navigation hooks. Backgrounding the app while the completed reader remained open did not change the Compose route, so no reset was queued and no re-entry effect ran on resume.
- Added process lifecycle handling: queue a reset on process `ON_STOP` and apply it on `ON_START` when the same Adhkar reader is still active. Navigation-based reset hooks remain intact.
- Completion detection now reads each counter from the persisted counter repository instead of preferring a potentially stale in-memory progress map.
- Reset is gated to non-empty, fully completed ordinary Adhkar readers; incomplete lists retain their counts, and Daily Plan/prayer sessions are excluded.
- Added domain policy tests for complete/incomplete lists, special sessions, empty lists, and the preference opt-out. Exact-main GitHub Actions run `52921092719` passed unit tests, Android test compilation, Kotlin debug/release compilation, and lint. No APK or device acceptance yet.

## Current project state — 2026-12-31
- Canonical source remains `main`; latest code changes are on main. The latest completed full verification is run `52964600234` on commit `212afec24049266ba12667272e0c9d2612c1455c`: unit tests, Android test compilation, Kotlin compilation, and lint passed. The workflow also skipped APK and emulator jobs as requested.
- APK build and emulator jobs remain intentionally skipped. No APK is to be issued until Widget Factory and Daily Plan group linking are closed and verified; physical Huawei MatePad/phone acceptance will follow the approved build.
- Widget Factory uses the canvas editor and one active Glance receiver. The obsolete legacy editor panel is removed. Old saved-widget configuration decoding/rendering remains only as a compatibility migration fallback until a real installed-device upgrade is confirmed.
- Widget capabilities include independent widget-instance configuration, app-theme inheritance by default with opt-out, system font-family presets for Arabic and Latin text, canonical installed-Hafs Quran verse references, and MET Norway weather with saved-location reuse, attribution, offline cache, and refresh policy.
- The Home weather card now reads the same MET Norway repository/cache as the widget; no duplicate weather provider or GPS permission was introduced.
- Build 48 (`13.0.0`, versionCode 48) is requested using the pinned debug signing certificate matching the installed Build 10 certificate. Emulator remains skipped. Physical Huawei MatePad/phone acceptance remains after APK delivery.

 
## Daily Plan group linking + Widget Factory finalization — 2026-12-31
- Daily Plan now exposes V13 source groups alongside saved user groups. Choosing a V13 source group resolves its canonical members and routes group creation through the existing unified group manager before plan linking; no parallel group store was introduced.
- The production Daily Plan save path uses `addRulesAndVerify`: it reloads persisted rules and checks group IDs, placement/schedule, and the saved adhkar payload before the UI treats linking as successful.
- Widget counter cards persist multiple linked placement IDs while retaining the legacy single-placement field for old configurations. The repository encoder/decoder writes and reads the array, with a legacy fallback; round-trip regression coverage is included.
- Widget Studio group selection deduplicates canonical adhkar across source placements. Preview and launcher rendering now use the app's actual light/dark mode whenever app-theme inheritance is enabled; independent widget themes remain opt-out. Inherited launcher backgrounds also use the app-theme rendering path instead of a stale per-widget preset.
- Daily Plan failure cleanup now preserves a newly saved group if any plan rule already references it, preventing a post-persistence verification error from leaving orphaned rule-to-group references.
- Run `52914968915` passed unit tests, Android test compilation, Kotlin debug/release compilation, and lint before the final theme/deduplication commits. A new `[verify]` run is required for the latest main head.
- No APK, no emulator, and no claim of physical-device acceptance. Keep Build 48 as a non-acceptance build until the user's final widget and Daily Plan checks pass.

## Daily Plan saved-group linking correction — 2026-12-30
- Fixed the V2 dashboard's cached user-group snapshot: successful Daily Plan mutations now invalidate the snapshot, so a newly created/linked group is reloaded from the single canonical group repository before rendering.
- A missing group snapshot is now represented as null rather than an empty membership list. This prevents persisted plan members from being hidden while the group cache is stale or unavailable.
- Added a Compose instrumentation regression test that opens the Daily Plan adhkar editor, chooses an existing saved group, taps the actual link action, and verifies the callback receives the saved group ID and canonical member IDs.
- Exact-main CI must compile the new instrumentation test and run unit tests, Kotlin compilation, and lint. Per user preference, no emulator run.

## Widget Factory — MET Norway weather provider — 2026-12-30
- Replaced the weather placeholder with the global MET Norway Locationforecast/2.0 provider; no API key, Google Play Services, or added SDK is required.
- Reuses the explicitly saved prayer-dashboard coordinates and location label. The weather feature does not request location permission or start GPS.
- Caches provider responses per rounded coordinate pair, retains the last successful forecast offline, limits global refreshes to six-hour intervals, and backs off failed requests.
- Displays the nearest forecast point as an estimate, plus upcoming hourly values, daily min/max, humidity, wind, source attribution, and last-update time. It does not claim to be a station observation.
- WorkManager refreshes only when a visible weather canvas element exists. The Home dashboard weather card also reads the same `MetNoWeatherRepository` and cache; no second provider or separate weather store was added.
- Provider terms require an identifying User-Agent and attribution; requests identify the public project URL. Exact-main verification passed in run `52844514031`; Build 48 is now requested, with emulator skipped.

## Widget Factory — canonical Quran verse references — 2026-12-30
- Widget Studio selects surah and ayah from the user's installed offline Hafs package; configuration stores only `quran:<surah>:<ayah>`, and the launcher resolves the exact text from that package at render time.
- Free-form Quran entry is no longer offered for new widget content. Existing historical content records remain untouched.
- Package loading runs on IO and uses a process cache invalidated by installed package file metadata. Missing packages/references produce an explicit prompt.
- Per-AppWidget-ID settings are independently persisted and canvas elements are consumed by the launcher renderer. Removed the stale development warning that contradicted this behavior.
- Weather is now provided by MET Norway using the saved prayer-dashboard location, with an offline cache and no new location permission. CI verification is being repeated after correcting the deterministic weather fixture and Compose instrumentation assertions.
- This implementation is committed; exact-main CI run `52921092719` passed. No APK or emulator.

## Optional per-widget app-theme inheritance — 2026-12-30
- Each widget instance follows the app's selected theme and its saved palette customization by default.
- Added a per-instance «استخدام ثيم التطبيق للويدجت» setting. Turning it off switches that widget to its independent neutral palette without clearing its element-level colors or other design settings.
- The preference is stored in the existing widget configuration record; older records safely default to enabled.
- Added persistence regression coverage. Exact-main verification pending; no APK or emulator.

## Theme editor persistence and translucent-surface contrast — 2026-12-29
- The one persisted theme-customization map now stores seven semantic colors per preset and per appearance: background, card surface, accent, primary text, secondary text, deep emerald, and mid emerald. HEX values are validated before save and malformed stored variants are ignored safely.
- Appearance Studio edits only the currently selected preset and active light/dark variant; saving updates the shared palette resolver, while reset restores the selected preset's original colors. Global appearance reset clears custom palette overrides.
- Theme preview includes primary/secondary card text, a counter example, accent indicator, and a button whose foreground is selected for contrast.
- Contrast evaluation now composites translucent foregrounds and translucent surfaces over both dark and light backdrops before choosing the best shared foreground. When one foreground cannot meet AA on all possible surfaces, it returns the best worst-case result rather than a false pass.
- Added domain validation, SharedPreferences round-trip, customized palette resolution, and translucent-surface contrast tests. Latest exact-main verification is pending; no APK or emulator.

## Unified editable theme palettes — 2026-12-29
- Added one canonical persisted customization map keyed by the 12 selectable ThemeId values. Each preset stores independent light and dark variants for background, card surface, primary accent, primary text, secondary text, deep emerald, and mid emerald.
- The shared `AzkarVisualTokens.paletteFor` resolver now applies the selected preset's customization. The app root and Home dashboard use the same resolved palette; legacy Home HEX overrides remain retired and do not create a second color source.
- Appearance Studio now edits the selected preset and current light/dark variant, validates #RRGGBB input, saves persistently, and restores the preset defaults. Preview includes card title, secondary text/counter, accent, and a button with contrast-selected foreground.
- «ملاذ الزمرد» includes the requested light identity: cream #F6F4EF, white #FFFFFF, warm gold #C2933B, deep emerald #144D3A, and mid emerald #1B664D; matching dark emerald variants are defined separately.
- Added SharedPreferences round-trip coverage and palette resolver tests. Exact-main CI verification pending; no APK or emulator.

## Unified theme contrast and Home integration — 2026-12-29
- The active app-wide color source is `AzkarVisualTokens.paletteFor(themeId, isDark)`: the 12 selectable presets and their light/dark variants are resolved from this one palette registry. The Home dashboard consumes the same saved theme ID and appearance mode; its remaining settings control layout/material/typography, not a separate color palette.
- Hardened `ensureContrast` to evaluate foreground alpha after compositing, test one foreground against every supplied rendered surface, choose the nearest candidate that meets the requested contrast, and otherwise maximize worst-case contrast when the surfaces make the target mathematically impossible.
- Added regression tests for multiple dark card surfaces, translucent foregrounds, and impossible mixed black/white surfaces. Updated Appearance Studio copy to describe all 12 theme identities rather than incorrectly describing every theme as black/gold.
- Main Home remains live-data-driven: prayer dashboard, Quran entry, morning/evening progress, seven-day activity, Daily Plan items, library/tools navigation. No demo values were introduced.
- Exact-main verification is required. No APK and no emulator.

## Daily Plan quick-completion button placement — 2026-12-29
- Restored the intended quick-completion action for adhkar targets of 100+ and moved it inline beside the achieved/target counter, not below the counter block.
- The action remains visible only while achieved is below target; pressing it records the target value through the existing progress store and refreshes the plan. Smaller targets and completed items do not show it.
- Code committed to main; exact-main CI verification pending. No APK and no emulator.

## Daily Plan V13 tree selection and group linking — 2026-12-29
- Restored the original group-first workflow removed by the `Make Daily Plan link saved adhkar groups only` change: create a group from V13 selections, save it through the unified group manager, and link it to the daily plan; existing saved groups can still be linked explicitly.
- The selector now exposes the V13 source hierarchy, starts collapsed, expands collection → subgroup → dhikr, supports selecting whole collections/subgroups or individual adhkar, and preserves multiple subgroup memberships without duplicating a selected dhikr.
- Group membership and legacy content IDs are normalized against canonical V13 IDs before persistence and link validation. Required schedule time and optional shared-calendar end date remain in place.
- Exact-main compile/test/lint verification pending. No APK and no emulator.

## V13 terminology and exact-main verification — 2026-12-29
- Source group resolver and user-facing error terminology now consistently identify V13 as the active source. Updated the Daily Plan source-selection test fixture accordingly.
- Latest code includes the expanded V13 tree, member-level selection, saved-group content preview, canonical ID normalization, and ordered multi-group linking. No APK or emulator.

## Daily Plan multi-group link order — 2026-12-29
- Multiple selected user groups are linked in the exact saved order from the unified group manager, using the already-loaded repository snapshot. No extra store or repeated reads.

## V13 group-tree selection and Daily Plan link repair — 2026-12-29
- Reworked the unified group editor's V13 source tree: all groups start collapsed; opening a group exposes its subgroups; each subgroup expands to show its actual adhkar records, with independent checkboxes for group, subgroup, and individual members. Parent/subgroup toggles preserve sibling selections.
- Daily Plan's saved-group chooser now expands each saved group to show its resolved content and availability count. Member IDs are normalized to canonical V13/library IDs before resolving, validating, ordering, and linking; duplicate legacy aliases are deduplicated. Refresh drops links to deleted groups, and confirmation stays in link mode rather than silently switching to direct-item selection.
- Exact-main verification pending. The earlier verification run 52540145231 failed due to a missing closing brace in AdhkarLandingScreen.kt; the function boundary has now been restored. No APK or emulator.

## Adhkar group header actions and Daily Plan authoring correction — 2026-12-29
- Removed restore-hidden and counter-reset actions from the group-list/landing cards. The two actions now live in the opened collection header, scoped to the selected general group, subgroup, or user-created group; duplicate detached action row is removed from normal group browsing.
- Daily adhkar authoring now presents schedule placement and a required time first, followed by the optional shared-calendar end date and explicit saved-group selection. The selected group list starts unchecked; merely appearing in the chooser does not create a plan link.
- Link/save requires a selected group, a valid recurrence, and a chosen time. Exact-main compile and link-flow verification pending. No APK or emulator.

## Group header action placement correction — 2026-12-29
- Moved restore-hidden and reset-counter controls into the actual header row of each general group, subgroup, and user-created group; removed the separate action strip below the header.
- Controls are compact icon buttons with accessible Arabic descriptions, and keep the existing group-scoped shared operations.
- Exact-main compilation/layout verification pending. No APK or emulator.

## Unified group recovery and counter reset — 2026-12-29
- One application-wide scope resolver now identifies the exact placements for general groups, subgroups, and user-created groups.
- Each group header exposes the same two actions: restore hidden/completed-dismissed adhkar within that group, and confirmed counter reset within that group.
- The reader toolbar reuses the same reset operation; no parallel settings store or new reset preference was introduced. Existing automatic restoration settings remain the sole automatic policy.
- Reset preserves targets, text, group membership, ordering, hidden state, and cumulative history. Trash restoration remains separate.
- Exact-main verification pending. No APK or emulator.

## Daily Plan shared-calendar end date — 2026-12-29
- Replaced the Android system date picker in the Daily Plan adhkar rule editor with an in-app picker backed by the same `IslamicCalendarEngine` and saved Hijri offset (`IslamicCalendarPreferencesStore`) used by the unified Islamic calendar.
- The picker displays Hijri and Gregorian dates, follows the app calendar's Saturday-first month layout, and disables dates before the plan start date.
- Manual ISO date entry and Clear remain available. Blank end date remains valid and means open-ended recurrence.
- Source committed on `main`; exact-main Kotlin compilation/tests/lint remain pending. No APK or emulator.

## UI reliability follow-up — 2026-12-29
- Made the unified group editor vertically scrollable so source groups, direct library picker, color choices, member ordering, and Save remain reachable in a constrained dialog.
- Made the color palette horizontally scrollable with larger circular hit targets and a visible selected check/ring; fixed member-resolution failures being silently swallowed and exposed the underlying message.
- Added a manager refresh action and show the actual group-storage error instead of a generic message.
- Made the Daily Plan date/group-link dialog vertically scrollable; the end date remains the first step, before choosing saved groups. Saved-group read failures are now shown explicitly instead of appearing as an empty group list.
- Verification and APK build are pending for this exact `main` commit. No emulator run.

## Daily adhkar group linking and management repair — 2026-12-29
- Daily Plan now places the optional repeat end date before the saved-group selection, with ISO date entry plus a calendar picker and clear action.
- Daily Plan now supports selecting and linking multiple saved groups in one operation. The same canonical dhikr may appear in more than one linked group and remains independently tracked under each group context.
- Saved groups can be refreshed from the Daily Plan selection dialog after creating or editing them in the unified manager.
- Unified group editor color choices now render as high-contrast circular swatches with a clear selected ring.
- Group creation now shows the resolved member count and blocks saving an empty group; the domain controller independently rejects empty groups.
- Added a regression test proving empty groups are not persisted.
- Daily Plan continues to link existing groups only; group creation and membership remain owned by the unified group manager.
- V13 remains the only active encyclopedia source. No V12 content is used.
- Exact-main Kotlin compilation, unit tests, Android-test compilation, and lint are pending. No emulator run.

## Unified palette final verification — 2026-12-29
- Final source changes are committed on `main`; run exact-main Kotlin, unit tests, Android-test compilation, and lint only.
- APK build and emulator remain disabled.

## Unified palette follow-up — 2026-12-29
- Follow-up implementation after the first failed CI also removed dormant palette selection state and legacy HEX callbacks from the AppearanceSheet API.
- Verify Kotlin compilation, unit tests, Android-test compilation, and lint against this exact tree.
- Do not build an APK or run an emulator for this verification.

- Home image protection overlay also uses canonical matte black; independent saved overlay colors are isolated from rendering. Source commit: `ce350b39`. Re-run exact-main no-APK checks; no emulator/APK.

- Follow-up isolation: retired light/dark multi-theme tables are now private and disconnected; `paletteFor` is the only active palette resolver. Source commit: `1950a5e0`. Re-run no-APK verification against the exact current `main` HEAD; no emulator/APK.

## Theme consolidation implementation — exact-main verification pending
- Source implementation commits include canonical palette routing, retired palette-table removal, widget/Home renderer consolidation, settings cleanup, and compile-safety corrections; all are on `main`.
- Regression test added at `androidApp/src/test/java/ai/bfb/azkar/AzkarUnifiedPaletteTest.kt`.
- Documentation commits record the new single-theme contract. Latest main verification must compile this exact tree; previous runs were skipped because their commits did not request the no-APK verification path.
- No APK build and no emulator requested.

## Current theme contract — 2026-12-29 (supersedes prior multi-palette notes)
- The active app theme is now one canonical system: matte black + matte gold in both appearance modes.
- Light mode uses a warm ivory canvas, near-black text/surfaces, and restrained matte-gold accents; dark mode uses deep matte-black canvas/surfaces, warm light text, and the same gold family.
- Every legacy ThemeId resolves to this same light/dark pair. Enum values and saved preferences remain readable for migration compatibility; they no longer select alternate palettes.
- Home follows global light/dark mode. Home-specific background/surface/accent/text/muted and per-card color overrides are isolated from active rendering; image placement, card geometry, density, typography, and non-color presentation preferences remain separate.
- Legacy custom app color pickers and the multi-theme picker were removed from the active appearance UI. Stored legacy HEX values remain untouched but no longer affect rendered app colors.
- Widget theme menus now expose only Follow app / Light / Dark; all old Aurora and named palette values remain readable but resolve to the canonical palette. Widget template previews and live widgets use the same resolver.
- Removed the retired multi-palette tables entirely. App background, widget backgrounds, Home cards, and shared action surfaces no longer branch on legacy ThemeId values.
- Appearance Studio now opens with only the theme section expanded; typography, glass, Home layout, and accessibility controls remain collapsed until requested. Removed per-card color pickers and advanced HEX entry; Home color customization no longer appears as a parallel system.
- Matte 3D gold relief is enabled for shared glass surfaces, icon tiles, primary buttons, and prayer countdown cards in both light and dark modes. Quran paper/tajweed/ayah semantics, editorial verification states, and status/error colors remain intentional semantic exceptions.
- Added regression tests asserting all legacy ThemeIds resolve to the same light/dark palettes and that matte-gold relief is available in both modes.
- Source-level audit covered the app appearance sheet, Home renderers, widget studio/live widget/template renderer, prayer dashboard, shared surfaces, and the main adhkar/daily-plan surfaces. Remaining fixed colors are semantic/domain-specific: Quran paper/tajweed/selection/ornaments, editorial status, warning/error, and image overlays. Exact-main CI is pending. No APK build and no emulator.

## Unified theme color system — 2026-12-29
- Matte 3D gold status: the five-layer brush is now connected to shared glass surfaces/icon tiles, primary action buttons, Daily Plan and adhkar reading cards, Home/drawer cards, settings navigation and content-management cards, appointment cards, and prayer dashboard cards. The opacity/glow gate was removed for dark gold surfaces. Treatment is dark-gold-only; light/non-gold themes and Quran semantic/paper colors remain unchanged. Regression coverage includes brush availability and gold/non-gold detection. Final audit of bespoke components and CI verification remain open; do not mark complete yet.

- Home theme correction: Follow-global and Home's explicit Light/Dark modes now resolve the selected ThemeId palette instead of a separate hardcoded black/gold set. Explicit Home color/image/overlay/per-card overrides remain intact.

- Final audit removed unused duplicate Aurora/Deep Obsidian color tables; legacy helper accessors derive from the canonical palette resolver. The custom-accent swatch check now uses a contrast-safe foreground.

- Centralized theme selection in `AzkarVisualTokens.paletteFor(themeId, isDark)`; the saved ThemeId and Light/Dark/System appearance now resolve through one palette resolver.
- Kept all existing theme IDs and their light/dark palette values intact; this is a source-of-truth consolidation, not a forced reset of user-selected themes.
- Added shared palette-derived roles for readable foreground-on-accent, success, and success-container colors.
- Migrated shared bottom navigation, selected Hijri calendar cells/actions, appointment active status, Daily Plan completion indicators, and adhkar reading completion status to those shared roles.
- Preserved intentional semantic colors (Quran tajweed, ayah selection/markers, editorial verification, warning/error states), user-configurable Quran ornament palettes, printed Quran paper, and bubble palette choices.
- Added resolver/role regression tests across every ThemeId in both appearance modes. Verification is queued with a no-APK `[verify]` commit; no emulator or APK requested.

# Project State — 2026-12-28

## Daily Plan adhkar legacy cleanup — 2026-12-29
- Legacy standalone adhkar rules sharing the same placement, progress context, and origin are consolidated into one collapsed group card; distinct progress contexts remain separate.
- Member title/cumulative preview rows stay hidden while a saved group is collapsed. The group starts collapsed on entering View.
- The empty-state message now checks both linked saved groups and legacy/direct adhkar rules, preventing a false “no groups” message while cards are visible.
- A legacy/direct group card has a guarded “حذف المجموعة القديمة” action. It removes only the represented adhkar items from open Daily Plan rules; it does not delete V13 records or closed-day archives.
- Unified group editor source lists de-duplicate repeated V13 group/subgroup IDs before composing LazyColumn items, avoiding duplicate-key crashes.
- V5 group decoding repairs duplicate display positions deterministically while preserving every group and membership. Duplicate group IDs or invalid content still fail closed; no data is silently dropped.
- Regression coverage added for duplicate-position recovery. Not yet compiled or run; no APK/emulator validation.

## Source of truth
- Repository: `Mohammedazizhedia/Azkar`
- Active branch: `main`
- This file, `ROADMAP.md`, and `CHANGELOG.md` describe the current project state. No alternate encyclopedia source is active.

## Adhkar encyclopedia — V13
- Sole bundled source: `androidApp/src/main/assets/content/azkar-encyclopedia-v13.source.json`.
- Dataset identity: `azkar-encyclopedia-v13`; release version `13.0.0`; revision **16**; schema version **3**.
- Source totals: 452 master records, 439 canonical unique adhkar, 29 parent groups, 110 subgroups, 651 source membership references.
- Runtime import totals: 439 canonical records, 649 placements, 27 parent groups, 108 subgroup IDs.
- Prayer runtime collection: 24 unique adhkar across 6 subgroups.
- All source records, text, source evidence, repetition metadata, group memberships, subgroup memberships, aliases, and editorial states are retained.
- Runtime IDs use the independent `encyclopedia-v13-###` namespace. The app has no fallback to another encyclopedia dataset.
- First V13 clean-baseline initialization clears old encyclopedia package snapshots only. It does not touch Quran data, prayer data, unrelated app preferences, or other application storage.
- V11 remains a draft input only; it is not an active runtime source.

## V13 JSON update lifecycle
- The existing Content Management screen accepts a JSON file from device storage.
- Import stages a DRAFT, validates it, shows record-level review and a diff, then requires approval before activation.
- A user-selected V13 revision remains active after app restart; the bundled seed does not silently overwrite it.
- This in-app JSON import/update path does not require a new APK.

### Required update contract
- Keep `update_metadata.dataset_id` fixed as `azkar-encyclopedia-v13`.
- Keep `release_version` in the `13.x.y` family; increment `revision` monotonically from the current value **16** for every accepted update.
- Keep root `schema_version` equal to `update_metadata.schema_version`; keep `minimum_app_content_schema_version` explicit.
- Required root fields: `title`, `schema_version`, `total_unique_items`, `total_source_records`, `total_master_records`, `master_items`, `group_catalog`, `subgroup_catalog`, `update_metadata`, and `update_contract`.
- Keep canonical IDs immutable and never reuse them; append new records with the next unused integer ID. Use `duplicateOf` only for a source-supported alias with retained evidence.
- `master_items[]` is the canonical record store. Groups and subgroups are many-to-many references; do not duplicate record payloads inside groups.
- Preserve existing source text, references, count variants, group classification, and editorial evidence unless the new JSON explicitly contains an approved correction.
- Recompute all declared totals, matrix audits, subgroup coverage, and changelog entries in the same update.
- Validate schema, IDs, alias cycles, group/matrix parity, subgroup coverage, and application import before activation.
- Keep old approved revisions available for review/rollback. Never overwrite user progress during content activation.
- The JSON schema and validator are the authoritative machine-readable contract: `docs/schemas/azkar-encyclopedia-v13.schema.json` and `scripts/validate_azkar_encyclopedia_v13.py`.

## Daily Plan — current implementation
- Expandable/collapsible adhkar groups with inline item previews.
- Direct increment/decrement controls use the existing daily progress store and group/date context.
- Group creation verifies persisted membership by reading it back and rolls back a newly created group if the combined save fails.
- Exact-main verification passed: workflow run `52277090700`.
- Device acceptance remains open for group visibility, counter targets, decrement limits, persistence after reopening, and shared adhkar across groups.

## Quran Reader — current implementation
- Native Pages mode is the default; Text mode is an explicit persisted alternative.
- Presentation stages: **0 Normal** (default Hafs page fit), **1 Expand** (native magnification and reduced chrome), **2 Focus** (native magnification with the page frame removed).
- Expanded stages request QVP MAGNIFY mode and expanded line leading without changing glyph geometry. The host must not call `zoomToStep` while MAGNIFY is active: QVP's step command switches the page back to STEPPED/reflow mode. The Android host now skips that command in MAGNIFY mode.
- The page-area target is still unaccepted: stage controls/chrome and actual viewport utilization need device review; do not claim the 70% issue is solved from source inspection alone.
- During page transitions, the last complete native page remains visible until the destination page and sidecar are ready.
- The signed catalog is available at `https://raw.githubusercontent.com/Mohammedazizhedia/Azkar/quran-content/catalog.json`; its Ed25519 signature was verified against the public key pinned in Android. It lists the Hafs Quran text and the 604-page Madinah page package.
- The Madinah page archive is a one-time download of approximately 51.8 MB; after installation, page reading is offline.
- Source-level implementation and CI are complete. Actual viewport utilization, gestures, and rendering still require the user's phone/tablet review in portrait and landscape. Do not claim the screen-area target is met until that review.

## Review APK — Build 41
- Version: `13.0.0`; build: **41**; application ID: `ai.bfb.azkar.debug`.
- APK: `Azkar_v13.0.0_build41_debug.apk`; size: **35,856,177 bytes**.
- Signing certificate SHA-256: `57fd77f3d60faa95c362668b89c83cfe80a4ffd32f9f68edcf731d5b2064ce3c`.
- APK SHA-256: `a62e4c5ab461cf2a1f0ed9fa1d57915fa2b292cda44a4655459894af1776a066`.
- Build workflow run `52278536291` passed package, version, and signature verification. Exact-main code verification run `52277090700` passed unit tests, Android-test compilation, Kotlin compilation, and lint.
- The build workflow did not run tests or an emulator; the separate verification workflow passed. No emulator was run.

## Release constraints
- Do not build an APK unless explicitly requested.
- Do not run an emulator unless explicitly requested.
- Do not modify V13 content or taxonomy without a specific request.
- Keep work on `main`; update this state, roadmap, and changelog with each meaningful milestone.

## Latest usability patch — 2026-12-28
- Daily Plan implementation commits: `2e6cf9017ab49dff550a809d1a0f35eaff914ce0` and `5b545fdf06f2f2cfe22c30f425529cc299033677`.
  - View workspace entry clears the expanded-group state.
  - All adhkar previews render inside one parent group card, with no separate member cards or links; the group-level `فتح المجموعة` action opens the complete canonical membership.
- Mushaf implementation commits: `4a3462c3bbb4f907958d8ea8eea18f61a93c60ce` and `a6e29251e8b4abba802839d91edd4fa721095950`.
  - Tablet study split requires an installed verified text package and an actually rendered study pane; otherwise the native page retains the full viewport and study details use the dialog fallback.
  - Back unwinds selection/focus/presentation states before exiting the reader; explicit focus-exit controls are visible.
- V13 source JSON, canonical records, groups, and memberships were not modified.
- Verification status: pending exact-main CI. No APK was built and no emulator was run.

## Mushaf viewport refinement — 2026-12-28
- Applied comparison-driven layout-only changes on `main`: removed redundant nested insets around the native page, reduced the reader header from 42dp to 40dp, and compacted the unified footer from 42dp to 38dp with tighter outer spacing.
- Preserved the page 531 Quran content, QVP native page renderer, green Surah header/ornament identity, and Juz/Hizb/page/Surah information.
- These changes increase the measured page viewport but are not yet device-accepted; page aspect-ratio fit and remaining width utilization must still be checked on phone/tablet in portrait and landscape.
- The latest CI failure exposed a Daily Plan `LaunchedEffect` key referencing `presentation.date` before `presentation` exists in scope. It has been corrected to key only on `selectedWorkspace`; exact-main verification is pending.
- No Quran content, V13 data, APK, or emulator state was changed.


 
## Mushaf settings consistency — 2026-12-28
- Tafsir preference validation now matches the repository's supported IDs and accepts Al-Baghawi.
- Android regression test added for Al-Baghawi save/load persistence.
- «استعادة الافتراضي» now restores all appearance controls, including native QVP ornaments, style, ayah marks, surah header, page frame, 3D cards/depth, fallback frame style/color/thickness/density/opacity, and media-player visibility.
- Appearance edits remain staged until «حفظ المظهر»; dismissing without saving does not persist the draft. Reopening the settings dialog reloads committed values.
- Printed Mushaf pages remain pure white by default. No Quran text/assets, V13, reading progress, or bookmarks changed.
- Verification pending. No APK or emulator.

 
## Mushaf settings follow-up — 2026-12-28
- Added a single draft-to-saved synchronization path for all appearance controls. Opening settings loads every committed value, including 3D depth; cancel/back/dismiss restores saved values and discards unsaved edits.
- Corrected the alternate native QVP printed-page card to use the page-card 3D toggle and matching page-card presentation. The text-card toggle is no longer wired to a printed page.
- QVP dependency remains pinned to `qvp-android-0.11.0.aar` with SHA-256 verification. No unsupported magnify setter, reflection, or synthetic gestures were introduced.
- Text-card 3D is renderer-bound to the text-reading surface; page-card 3D is renderer-bound to native printed pages. Native Focus presentation now uses QVP's page-view transform to fill the available viewport width; word zoom remains a separate control.
- No Quran text/assets, V13, progress, bookmarks, APK, or emulator were changed.

- Completed renderer-specific 3D binding: text-card 3D applies to the text-reading surface; page-card 3D applies to both native printed-page rendering branches. The two preferences are no longer cross-wired.

## Daily Plan adhkar progress and ordering pass — 2026-12-28
- Corrected group completion summaries to use active date/context counts rather than cumulative totals; cumulative totals are displayed separately at group and individual-dhikr level.
- Passed date/context cumulative totals into the expanded group reader cards.
- Added one-tap target completion for adhkar targets of 100 or more; the action writes the exact target through the existing progress ledger and updates cumulative totals by the delta.
- Added group-scoped active-counter reset with confirmation. It preserves cumulative totals and leaves other group contexts untouched.
- Group membership order and sequence numbering now derive from the complete section membership list, not the currently filtered presentation list, so hiding/filtering an item does not renumber or reorder its siblings.
- Long dhikr titles are omitted from the compact card header; the complete dhikr body remains unchanged.
- Added unit coverage for the large-target threshold and compact header title policy. Exact-main CI and device acceptance remain pending. No APK/emulator; V13 content untouched.
- Exact-main verification gate requested for the Daily Plan adhkar counter/order pass; awaiting GitHub Actions result.
- Added a date-wide «إجمالي تكرارات الأذكار» counter at the top of the Daily Plan view. It sums the independent unscoped and group-context cumulative ledgers, so a shared dhikr's separate context progress is counted as actually performed; group reset preserves this total. The value is scoped to the selected plan date, not a lifetime total.
- Exact-main verification gate requested for the overall adhkar total and the full Daily Plan counter/order patch; result pending.


## Daily Plan and group-management correction — Build 46 source
- The «إدارة مجموعاتي» curtain shortcut now opens Settings directly on the Groups management section; the batch-selection dialog's «إدارة المجموعات» link opens the same section instead of the General settings tab.
- Group management now supports searching existing groups, tapping the group name to edit, larger edit/delete controls, and up to 1,000 user groups (the prior hard limit was 100).
- Editing a group no longer auto-expands its selected V13 source groups. Source group and subgroup lists begin collapsed.
- Daily Plan group cards remain collapsed on entry and date change, while each member's cumulative total is visible in the collapsed group summary; group cumulative total remains in the header.
- No V13 source records or memberships were changed. APK build 46 requested; no emulator or tests.


## Build 46 packaging note
- Build 46 is the next APK-only review artifact after the group-management and cumulative-summary correction. It remains the Debug variant (ai.bfb.azkar.debug) signed with the existing pinned Debug certificate; it is not a Release APK for ai.bfb.azkar.

- Build 45 compile exposed one invalid effect key (`selectedDate` was not in the content composable scope); the collapse effect now keys off the in-scope `source` projection, which changes on date/source refresh. Build 46 contains this scope correction.

## Build 46 — verified APK artifact
- Source commit: b3371207e86a5b380dac6df2cdb2390e414fa789 on main.
- Workflow run: 52340297029 (success); signing key, Gradle assembly, package/version/signature verification, and artifact upload all passed.
- APK: Azkar_v13.0.0_build46_debug.apk; size 35,872,561 bytes.
- Application ID: ai.bfb.azkar.debug; versionName: 13.0.0-debug; versionCode: 46.
- Signing certificate SHA-256: 57fd77f3d60faa95c362668b89c83cfe80a4ffd32f9f68edcf731d5b2064ce3c.
- APK SHA-256: 46edd65a9dd6a48d6508ec216b2788b9151cb8ac3b01b292251b5f48c2ef6535.
- Artifact: azkar-current-main-debug-apk-1367 (GitHub artifact ID 18068233945).
- Tests and emulator: not run. The artifact is a separate Debug package and does not replace Release package ai.bfb.azkar.


## Unified user-group linking and storage resilience — 2026-12-28
- Restored the saved-group picker in the Daily Plan adhkar editor. Choosing a saved group links by its existing canonical group ID; it does not create a copy or rewrite the saved membership.
- Before creating the plan link, the editor verifies that every member of the selected saved group is available from the active V13/personal library. An incomplete mapping is rejected rather than creating a partial link.
- Daily Plan items retain the same group ID and progress context; member order follows the saved group's canonical order. Each plan-link instance receives unique item IDs. A failed plan save rolls back only a newly created group and never deletes a pre-existing linked group.
- Hardened the V5 user-group repository: once V5 exists it remains readable/writable even if an old V1 projection has drifted. Unverified legacy keys are retained rather than allowed to block current group CRUD or be silently cleared. A successful one-time V1 migration still archives its exact source snapshot before clearing the migrated keys.
- Added an Android regression test for V5 reads/writes with changed legacy snapshots. The test has been added but has not yet been run.
- Build 46 was not accepted by the user as resolving group management. This source pass addresses the missing Daily Plan saved-group link and a storage-lockout failure mode; add/edit/delete still require exact-main verification and user-device confirmation.
- No V13 JSON, canonical records, source memberships, or V13 taxonomy were changed. No APK, emulator, or test run was started.


## Unified adhkar and group management — 2026-12-28
- The single Settings → Groups management destination now owns both the personal adhkar library and saved-group management.
- Personal adhkar creation/editing/reordering remains in the library manager. The group editor only selects existing V13 and personal-library records; its duplicate inline "create dhikr" path was removed.
- Personal adhkar can be moved to the existing 30-day trash from the same management destination. Trashed records are hidden from the personal library and from active group-member selection; restore remains available through the existing Trash screen.
- Saved-group creation/edit/delete/reorder remains in the same destination and continues to store canonical IDs/references, not copied adhkar payloads.
- No V13 source records, memberships, or taxonomy were changed. No plan progress or historical records were intentionally rewritten.
- Exact-main compile/tests/lint verification is pending. No APK or emulator has been run for this patch.


## Daily Plan uses managed groups only — 2026-12-28
- Removed group creation and membership editing from the Daily Plan adhkar editor. New adhkar and groups must first be created/edited/deleted in the single Settings → Groups management destination.
- Daily Plan now selects an existing saved group, previews its exact canonical members read-only, and links those members by the existing group ID. It rejects missing or partial membership; it never creates, copies, or deletes a group.
- Editing an existing single plan item remains a plan-level schedule/content reference edit; it does not mutate the source adhkar or saved group.
- The personal library manager owns personal-record create/edit/reorder/trash. The group manager owns group create/edit/delete/reorder. The Daily Plan is a consumer/linker only.
- Exact-main verification pending. V13 source and memberships, existing daily-plan progress, and closed-day archives were not changed.


## Daily Plan adhkar groups — ownership and scheduling
- The single source of truth for creating, naming, composing, editing, reordering, and deleting adhkar groups is Settings → Groups / Adhkar Management. The Daily Plan entry opens that same manager; it does not own a second group editor.
- The manager composes saved groups from V13 parent groups, V13 subgroups, and individual records from the unified personal/library picker. Membership is deduplicated and ordered; source V13 content remains unchanged.
- Daily Plan links a saved group by its stable group ID and owns only its placement, time, recurrence, and active date range. Editing the group in the central manager updates the linked content; closed-day progress snapshots remain immutable.
- Recurrence supports daily, selected weekdays, selected monthly dates, and multiple annual month/day dates. Annual multi-date rules are persisted with backward compatibility for existing single-date YEARLY rules.
- Current implementation pass: annual multi-date domain rule, editor selection, JSON persistence, and domain/store regression tests added. Exact-main CI is pending; no emulator.

- Daily Plan group links now resolve current membership and current group name from the central manager at render time. Added/removed/reordered members therefore update the linked plan view without rewriting the stored plan rule or touching prior progress ledgers; deleted/empty groups show an empty state.

## Daily Plan cumulative Adhkar totals — 2026-12-29
- Added an all-time repetition total by summing the date-scoped cumulative ledgers, while keeping the selected-date total separate. Future-dated ledger entries are excluded.
- Added achieved/target Adhkar unit totals for the selected date and lifetime: immutable V2/legacy closed-day summaries plus the current live operational day for lifetime totals.
- Historical archives remain read-only. The calculation uses Long totals to avoid overflow and does not combine active session counters with cumulative repetition totals.
- Added Android regression coverage for all-time repetition aggregation and daily/lifetime achieved-to-target aggregation. Exact-main CI verification is pending; no APK or emulator.
- Push workflow runs `52454259957` and `52454259966` were skipped by workflow conditions; no automated tests, Android compilation, lint, or APK build ran for this commit.

## Focus-mode Adhkar audit — 2026-12-29
- Audited both focus presentations: the inline focused reader counter in `AdhkarCounterSection` and the separate full-screen recoverable session in `MainActivity.FocusModeDialog`. The earlier press-effect patch covered only the inline reader; the full-screen session had its own clickable counter and still showed the default Material ripple.
- Removed the pressed/ripple overlay from the full-screen counter as well. Its button role remains accessible, it no longer accepts increments after reaching the target, and its foreground text now selects a contrast-safe color against the accent fill.
- The full-screen reading area now scrolls long adhkar on short screens, is capped at 760dp for comfortable tablet line length, and uses the saved adhkar font family and accessibility font scale. The full circular counter (including its ring) is the ripple-free tap target.
- Clarified the session metric label as «إجمالي التسبيحات» because it records successful increments, not decrements or every raw touch.
- Added a confirmed per-adhkar counter reset that sets only the active placement count to zero while preserving its target, the session's successful-increment total, and lifetime/date cumulative history. Added in-focus target editing with positive-number validation; target changes persist through the existing per-placement preferences and preserve the achieved count.
- The target editor accepts Arabic-Indic, Persian, and Western digits and normalizes them before validation and saving.
- Expanded the focus header with the active dhikr name and its position in the session. The footer now has bounded previous/next controls, increment/decrement, progress percentage, reset, target editing, finish, and temporary hide actions.
- Source review confirmed counter changes still use the existing global placement progress, successful increments update the recoverable session total, previous/next navigation persists the active placement, dismissing retains the active session, and finishing archives the session summary.
- Verification is source-level only. Exact-main compilation/tests/lint and visual review on phone and MatePad remain pending. No APK or emulator.


## Mushaf focus-stage viewport width — 2026-12-29
- Expand remains the intermediate native presentation with its existing fit/line-leading behavior and controls.
- Focus now computes the page scale from the current QVP fitted width and the actual measured viewport, then applies the native QVP zoom-about-center and clamp operations. It does not create a second renderer or alter the printed Quran artwork.
- The Focus scale is reapplied after viewport-size changes and the fitted view is restored when returning to Expand/Normal.
- Source commit: `9d75e89369501415ee8422af24d87d123bcc4449`.
- Exact-main verification run `52455846383` was queued at handoff. Device visual acceptance on phone and Huawei MatePad, portrait and landscape, remains open. No APK or emulator.


## Mushaf original/3D navigation presentation — 2026-12-29
- The global 3D switch now controls raised styling for the Juz/Hizb navigation surface; the page-number and Surah tiles obey their effective page/Surah 3D settings.
- When 3D is disabled, the tiles lose the raised face, gold border, and elevation while their existing navigation actions remain available.
- Source commit: `3262bbc1b78173767d89a0ff19fcc23883a4179a`.
- Exact-main verification and visual acceptance remain pending. No APK or emulator.


## Mushaf exact-main verification trigger — 2026-12-29
- Verification target includes focus-stage viewport-width sizing and restoration plus original/3D navigation styling.
- Source commits: `9d75e89369501415ee8422af24d87d123bcc4449` and `3262bbc1b78173767d89a0ff19fcc23883a4179a`.
- This documentation commit requests exact-main unit tests, Android-test compilation, Kotlin compilation, and lint. APK and emulator remain disabled.


## Adhkar group and reading-card headers — 2026-12-29
- Removed repeated group identity from the progress summary: the screen toolbar remains the single owner of the group title, member count, and focus-mode entry point.
- Reduced the group summary to two non-duplicated progress measures: completed adhkar / total adhkar and completed repetitions / target repetitions, with one compact progress bar.
- Removed the second focus-mode action from the summary; the existing toolbar action remains the only entry/exit control.
- Unified adhkar-card header structure across narrow and wide layouts: metadata/actions on the first row, completion state on the second. Removed the repeated category/group label from every card; kept sequence number, dhikr title, management actions, favorite, and reorder handle.
- Source commits: `cd22d7e4d64cb73c085f2682a631a3da29231874`, `8602165518db2a823ef74dbc11a8f811844d947e`, `142d27fa8736ec92fae6e9a21bdc71783ad96c09`.
- Source-level review only. Exact-main Kotlin compilation, tests, lint, and phone/MatePad visual acceptance remain pending. No APK or emulator.


## Adhkar header follow-up — 2026-12-29
- Audited the dedicated Daily Plan card as well as the ordinary reading card; Daily Plan uses its own renderer, so the previous shared-card cleanup did not remove its repeated category label.
- Removed the category/group label from the Daily Plan card header; it now uses the sequence marker and the dhikr title only.
- Removed the duplicate «تعديل الذكر» entry from the overflow menu. The direct edit icon remains the single edit entry point; the overflow menu retains note and trash actions.
- Commits: `a53de6b43a7d6fe8b5c9091367fbb61d5e2a3e25`, `ffb65c06d5e1ae5b16a719a8a1c9b76a5ce3a8bb`.
- Source review only; exact-main compilation/tests/lint and phone/MatePad visual review remain pending. No APK or emulator.


## Adhkar Cover Mode — 2026-12-29
- Added a dedicated Adhkar Cover Mode, separate from Focus Mode and Quran immersive mode.
- Cover Mode hides the Adhkar toolbar/group header and bottom navigation, removes reserved status/navigation-bar padding, and requests Android immersive-sticky system bars.
- Added a persistent-in-session close affordance while chrome is hidden and Back handling that exits Cover Mode before leaving the reader.
- The reader surface remains the existing Adhkar list/cards and counter behavior; no counter, target, group, or persistence semantics were changed.
- Cover Mode is available only from an opened adhkar list and is mutually exclusive with Focus Mode.
- Source commits: `d0356221b9529f771a84ee39c1cc02f4ee50afaa`, `e94dc6e8d708851355fb73d6f00699e58c44427d`, `ea66065e1c7c8adb59ab5808b760984c9e13b724`.
- Source-level implementation only. Exact-main compilation, tests, lint, and phone/MatePad visual acceptance remain pending. No APK or emulator.


## Adhkar presentation stages — pinch navigation
- Normal → Cover → Focus is now a single staged presentation flow controlled by two-finger pinch zoom.
- Pinch-out advances one stage only; pinch-in returns one stage only. A single gesture cannot skip stages.
- Removed tap-to-toggle chrome from the Adhkar list, so tapping empty space below a dhikr no longer enters or exits Cover Mode.
- Two-finger zoom gestures are consumed by stage navigation while one-finger scrolling and card/counter actions remain available.
- Source commit: `7b5477e4d4ec64dcd3bbbd49099e7226b2d14626`.
- Compilation and device gesture validation are pending; no APK or emulator was run.

- Follow-up guard: the existing Daily Plan session tap-to-reveal behavior is preserved; pinch-only stage navigation applies to ordinary opened adhkar groups.


## Group restore and counter reset controls
- The group reader now has one visible manual recovery action: `استرجاع المخفي` for hidden items in the current group/subgroup.
- Removed the group-header undo/long-press restore and history shortcut, plus the drawer history shortcut, to avoid competing recovery paths. Internal visibility history remains available to support operation integrity and completion undo.
- Added `تصفير العدادات` with confirmation. It sets all counters in the current collection/group to zero while preserving targets, dhikr text, order, and hidden/visible state. It does not reset lifetime or cumulative activity totals.
- Daily Plan / prayer sessions cannot use the group counter reset control.
- Source commits: `e81c0e4e2b85e5c8a95084fc4bda3b1ea0a3df27`, `ac453194da1fb9718c257948a648ea1d9733766f`.
- Compilation and device verification pending; no APK/emulator.

- Implementation follow-up commit `96b274f4406eb847d7b0b244b1e543e23cbede0e` places the collection reset handler after its widget-refresh helper and is the latest code commit for this change.

- Final recovery-path cleanup: hide-item snackbars no longer offer a second restore action; they direct users to the single group `استرجاع المخفي` control. Immediate undo for a counter-completion action remains tied to undoing that counter operation. Latest source commit: `efea31149b8587541058da3530b6f5ea8facc7a3`.


## 2026-12-29 — Unified completion undo
- Completion rollback is exposed through one persistent `تراجع (N)` control in the adhkar reader.
- A normal tap reverses exactly one most-recent completion; a long press reverses the remaining completion undo stack.
- Removed per-completion snackbar prompts/actions from both hide-on-complete and advance-on-complete behaviors.
- The undo stack remains session-scoped for Daily Plan and ordinary-group scoped otherwise. Counter history and visibility rollback continue through the existing undo handler.
- Source commit: `7ef070b0006cd7a2a9699c8f70d5296a65890e56`.
- Compilation, tests, lint, and device verification remain pending; no APK/emulator.

- Follow-up review found and fixed two Kotlin compile blockers in Daily Plan rendering: an out-of-scope refresh token reference and an expansion key used before declaration. Legacy direct adhkar are now de-duplicated within each placement/context group (not globally across contexts) and start collapsed with an explicit expand/collapse control.
- Earlier verification run failed on those compile errors; latest exact-main verification is required. Group-manager runtime crash remains unconfirmed without a device stack trace.

- CI on the previous exact-main commit failed because MainActivity used Foundation ExperimentalFoundationApi combinedClickable without opting in. Added the required opt-in at the AzkarApp composable; rerun pending.

- Unified group manager picker now includes hidden V13/library records as selectable options; hidden status controls reader visibility, not whether a record can be organized into a user group. This closes a confirmed omission in the prior `filterNot(hiddenDhikrIds)` projection.
- Legacy plan groups now retain separate identities by placement, progress context, origin, adhkar group ID, and group name; collapse state uses that identity, preventing different groups from merging.

- Exact-main verification requested after the expanded matte-gold integration; the workflow must run with the `[verify]` commit marker. No APK build and no emulator run requested.

- Final no-APK verification queued against the complete matte-gold implementation and current `main` HEAD; no emulator run requested.


## Unified appearance cleanup — 2026-12-29
- One active palette resolver remains the source for app UI surfaces; legacy `theme_id` / `palette` values are ignored.
- Settings persistence no longer loads or writes custom HEX colors for the app or Home, nor per-Home theme overrides. Legacy color keys are removed on the next settings save; unrelated typography, layout, image-library, and accessibility preferences remain intact.
- Per-card custom accent/surface overrides are no longer serialized or restored.
- The AppearanceSheet contract was repaired (palette, font scale, Quran font scale, dismiss callback) after the prior CI run exposed unresolved references.
- Remaining work: complete a repository-wide Compose color-literal audit and ensure every screen/card consumes the canonical palette; validate with CI. No APK or emulator run.


## Unified palette + multitone card typography — 2026-12-29
- Removed legacy custom HEX fields, legacy Home theme mode/color fields, and per-card accent/surface color overrides from the domain settings model.
- Removed the old `AppSettings.themeId` setting. The app now resolves every screen through the canonical matte-black/matte-gold palette and the global light/dark mode.
- Settings repository no longer hydrates or writes the retired appearance settings; it clears legacy persisted keys during settings save while preserving non-color typography, image, layout, and accessibility preferences.
- AppearanceSheet font-scale callback contract restored after CI identified unresolved `onFont` references.
- Reading cards now use high-contrast theme text for the Arabic body; divine-name occurrences receive restrained accent emphasis, while basmala/reference/metadata retain their semantic accent/muted roles. Accent emphasis is contrast-checked against the reading surface.
- No APK build or emulator run. Final CI and repository-wide color audit remain pending.

- Follow-up cross-surface pass: widget appearance now ignores saved widget-specific theme selectors and follows the app's global light/dark setting; Widget Studio no longer exposes an independent theme selector. Quran chrome cards for Juz/Surah now use the app palette, while Mushaf paper, Tajweed rules and ayah selection colors remain purpose-specific semantic reading colors.


## In-card semantic text colors — 2026-12-29
- Reused the existing `AdhkarTextSurface` multi-tone design; no new text-color system or settings were invented.
- The existing roles remain: high-contrast Arabic body, dedicated `palette.adhkarText` emphasis for Allah's name, accent for basmala/reference, and muted tone for leading metadata.
- Connected `palette.adhkarText` to the shared reading surface for both ordinary adhkar and Daily Plan cards.
- Added contrast enforcement (4.5:1 target) against the reading surface for body, emphasis, accent labels, and muted metadata in light/dark modes.
\n\n- 2026-12-29: Restored the legacy `HomeThemeMode` enum strictly for source compatibility after CI exposed unresolved references. Home appearance continues to follow the single global palette; no independent Home color mode was reintroduced.\n\n- 2026-12-29 audit: removed the remaining hard-coded warning tint from Adhkar details; it now uses the active palette accent, so the details panel follows the unified light/dark color system. Quran page, tajweed, selection, and word-meaning colors remain intentional reader-specific semantics.\n

- 2026-12-29: Daily Plan adhkar recurrence end date is optional. Empty means no end date; a supplied date is validated against the start date. Group linking and selection flow remains unchanged.


## Daily Plan V13 picker verification follow-up — 2026-12-29
- CI on `e40fb419228d2b00a7aeb800de80120ae63700e1` exposed stale `AzkarDesignTokensTest` references to removed `palettes`/`darkPalettes` collections and obsolete per-theme palette expectations.
- Updated the test to assert the active canonical light/dark palette contract across all legacy `ThemeId` values, retain font-scale coverage, and validate current matte-gold semantic tokens.
- Fix commit: `6b46bd0fda2bc94b7d4c49d1cb117b1051043eb5`.
- Exact-main `[verify]` rerun pending. No APK and no emulator.


## Daily Plan V13 source round-trip test correction — 2026-12-29
- Confirmed the failing assertion was in `DailyPlanGroupSourceSelectionTest.dailyPlanMembershipRoundTripsThroughTheSameUserGroupController`: the fixture used `v13_morning` but expected the obsolete `v12_morning` source ID after save/reload.
- Corrected the expected source ID to `v13_morning`; no V12 content or runtime fallback was introduced.
- Fix commit: `873db7fe74653faaa1dd6264581e69c8705d67b8`.
- Exact-main no-APK verification is pending. No emulator and no APK.


## Widget Factory foundation — 2026-12-29
- User approved: placement mode = both smart-grid and freeform; editing = direct visual editing plus properties panel; export target = native Android home-screen widgets first.
- Inspected current `main` baseline at `ffe123046ce07b0342e47dee017f3eeff103de77`. Existing Widget Studio, 24-template catalog, per-instance configuration, prayer/date elements, and Glance receiver/renderer are retained; the previous spec overstated pending work in some areas and is now superseded by the live code audit.
- Added the first backward-compatible Widget Factory domain/persistence foundation: normalized canvas element geometry, grid/freeform mode, element visibility and z-order, data bindings, Arabic/Latin font overrides, text/background colors, opacity, and rotating-content interval.
- Added domain tests for freeform configuration, element bindings/style, normalized canvas bounds, and duplicate IDs.
- Next: component palette + blank canvas + direct drag/resize editor, then Glance composition renderer and component data adapters. Exact-main tests/compile/lint pending. No APK and no emulator.


## Daily Plan adhkar required/optional fields and edit-save audit — 2026-12-29
- Confirmed in the V13 group-first editor: group name is required only for creating a new group; scheduled display time is mandatory; end date is optional and may be cleared; placement and recurrence are explicit selections. Weekly recurrence requires at least one day, monthly requires one or more valid days, and yearly uses the selected month/day.
- Confirmed creation saves the unified group first, verifies saved canonical membership, adds plan rules, and rolls back the newly-created group if rule creation/linking fails. Saved-group linking does not copy or mutate the saved group.
- Found and fixed an edit bug: changing a routine adhkar item to Once previously attempted to keep `PlanRecurrence.Once` inside `RoutineTemplateRule` (which rejects it); changing a scheduled item to a recurring cadence also left it in the scheduled collection. `DailyPlanAdhkarRuleRepository.updateItem` now migrates the edited item between routine and scheduled collections, preserving item ID, completion count, enabled state, and sibling items.
- Added Android instrumentation coverage for both recurrence-type transitions; aligned the group controller test fixture and validation wording with V13.
- Fix commits: `9cd07963d56a516f6a41481dc742ca8bff3b4fda`, `e2d52e12f5afcbf16fe7b2c4e7f471ada284835e`, `aeff48af46b11acd0f7978d971209e0bd348cd21`, `c64b176a7611c63f6b337b07ba25d531825b845f`.
- Verification pending on exact `main`; no APK or emulator.

## Daily Plan large-target completion action — 2026-12-29
- Restored the one-tap «إتمام» action in the Daily Plan reading-session card path, in addition to the existing expanded-dashboard member cards.
- The action is available only for targets of 100 or more while achieved is below target; pressing it sets achieved directly to the target through the existing date/context progress ledger.
- Session completion still uses the established completion/undo behavior, records the achieved delta, and preserves the daily-plan session lifecycle.
- The existing unit test covers the 99/100 threshold and hides the action after completion.
- Also fixed missing RoutineTemplateRule and ScheduledPlanRule imports discovered by exact-main CI.
- Source commits: 50ac73fd47fa9c5b9a81e37b3457efa7ace9a78a, 8f31ea8d62a61e87d9faccec87c085fbe2032134, 364a5e007f9ffc16066220725d32a548875fd9bd.
- Exact-main verification pending. No APK or emulator.


## Widget Factory visual editor — 2026-12-29
- Added the first visual canvas surface inside the existing Widget Studio; it supports selecting and dragging visible elements using normalized coordinates.
- Added the component palette for clock, weekday, Gregorian/Hijri date, monthly calendar, prayer times, next prayer/countdown, static/rotating adhkar, linked dhikr counter, Quran verse/progress, qibla, weather placeholder, free text, divider, and spacer.
- Added smart-grid/freeform mode selection and a blank-canvas action. Components are stored in the selected AppWidget instance configuration.
- Added per-element inspector controls for visibility, duplication/removal, font size, opacity, width and height; added per-widget Arabic/Latin font-family and motion preferences.
- This is the editor/configuration layer only. Arbitrary component data adapters and live Jetpack Glance rendering are not yet complete; do not describe these elements as already rendered on the launcher.
- Multiple installed widget instances continue to use their independent AppWidget IDs and per-instance configuration. The factory editor edits the currently selected instance.
- Next: verify this UI on exact main, then implement real component rendering/data adapters and adaptive launcher size behavior. No APK or emulator.


## Widget Factory — Glance renderer integration (2026-12-29)
- The existing Glance widget now prefers the saved canvas composition when one exists; hidden canvas items stay hidden, including the all-hidden case. Legacy widget layouts remain the fallback for configurations with no canvas composition.
- Canvas kinds map to existing app sources: clock/day/Gregorian/Hijri date, prayer times/next prayer/countdown, Qibla, V2 Quran daily-wird progress, and linked dhikr counter actions.
- Static adhkar and Quran verse blocks can reference saved Widget Studio content. Rotating adhkar selects from saved adhkar content using each element's configured interval. Free text, divider and spacer are rendered; month view currently shows month/year only.
- Per-element text/background colors, opacity and font size are applied in Glance. Arabic/Latin font-family preferences are persisted but still need an actual launcher font adapter.
- Explicit limitation: Glance renders through RemoteViews layouts (Box/Row/Column), not arbitrary Compose canvas coordinates. Current freeform mode orders elements by normalized y/x and renders them in a vertical flow; exact x/y placement, width/height geometry and true smart-grid row layout are not yet implemented.
- Weather remains a placeholder pending a reliable source/permission/cache policy. The monthly calendar is a month/year label, not a full month grid. Quran verse blocks use user-saved library content, not an automatic live Quran verse source.
- Next: implement responsive row/column geometry for launcher sizes, add canonical data adapters for remaining kinds, then validate multiple independent AppWidget instances. No APK or emulator.


## Main Home Serenity identity and ready-made themes — 2026-12-29
- Reworked the existing Main dashboard composition around a standalone Gregorian/Hijri date pill, wide prayer hero, full-width Quran resume card, balanced morning/evening cards, 7-day activity, live Daily Plan preview, and 2×2 library/tools grid.
- Preserved the existing data sources for prayer schedule/countdown, Quran last-read page, adhkar progress, activity totals, and projected Daily Plan tasks; no sample counters or fixed prayer/date values were introduced.
- The next-prayer calculation now refreshes from the live clock so the countdown does not remain stale between prayer boundaries.
- Added twelve distinct ready-made theme presets, including the requested cream/emerald/gold «ملاذ الزمرد» identity, plus indigo, sandstone, jade, obsidian/gold, pearl/sage, plum, desert, rose, gray, and beige directions. Theme selection is persisted and applied app-wide in both light and dark modes; legacy theme IDs map to the nearest retained preset.
- Fixed the missing closing brace in `AdhkarCounterSection.kt` identified by workflow `52594663330` (Kotlin parser error at line 255).
- Commits: `6349442d388b746a216e753202c0ba3b3db21462`, `c3097207d8a5b682bfa62c29806d753de06af372`, `ff521826bf79e2ec1e92fb3f9e4ea00aa2e1d640`, `944c8f33bfb3c226af9a8597d70a453c46c821e3`, `33e596961e8e555b1e5482f6e34358a6aa1e75f8`, `07691eca53d4db3c08d4f1643387399f2f82abbc`, `02f40d79a629737e0754bcd4c17b9788bd8c3e58`, `d42874f48506a43f509230f9e015e4440aadd869`, `87ba72a9ec08adea7148c5bc61ebe576285ad1a8`, `a17ca8b1d2795b6ecb4ed4f42cf14ec1aa7a9a18`.
- Verification pending on exact main. No APK or emulator.
- Verification request queued from exact main after the Home Serenity and twelve-theme changes; no APK or emulator.


### Rotating adhkar refresh policy — 2026-12-29
- Rotating saved adhkar now uses a minimum 15-minute interval, matching Android WorkManager's minimum periodic refresh window. The editor exposes 15-minute increments up to 24 hours.
- Existing saved canvas records with shorter intervals are migrated upward to 15 minutes when loaded; new model instances validate the same lower bound.
- Added a domain test for the minimum interval. Actual launcher refresh remains best-effort because Android/launcher scheduling may defer background work.

- The selected-element inspector now accepts independent HEX text and background colors, with a one-tap reset to the widget theme. The Glance renderer applies these colors together with per-element opacity and font size.


## Widget Factory — responsive layout slice (2026-12-29)

- Added a domain-level normalized layout planner shared by Smart Grid and Freeform modes.
- The Glance launcher renderer now maps saved x/width positions into responsive horizontal rows using the actual launcher widget size.
- Freeform preview now carries an explicit approximation warning; exact arbitrary z-order is not promised.
- Calendar and date display must continue to read the single shared IslamicCalendarEngine; widget date code is a presentation adapter only.
- CI validation pending; no APK or emulator run.


## Widget Factory — independent design library

- [x] Add reusable designs separate from installed AppWidget IDs.
- [x] Reuse the existing dashboard widget configuration codec; no parallel JSON schema.
- [x] Add save, apply, duplicate, update-from-current, and delete actions in Widget Studio.
- [ ] Verify repository persistence and UI compilation with GitHub Actions.
- [ ] Add explicit export/pin flow for multiple widget instances and validate on target launchers.


## Widget Factory — Hijri month grid increment (2026-12-30)
- The `CALENDAR_MONTH` canvas element now renders a complete Hijri month grid using the shared `IslamicCalendarEngine`; no widget-specific date conversion was introduced.
- The grid follows the engine's Saturday-first alignment, displays Hijri month/year, highlights the current Gregorian day, and accents Friday and canonical Islamic event days. The current day's event label is shown when applicable.
- The widget honors the existing per-instance Hijri adjustment and Arabic/Latin digit preference. This remains subject to launcher-size visual validation; no APK or emulator was run.


## Home dashboard palette integration — 2026-12-30
- Continued work on the existing `HomeDashboardScreen`; no parallel home screen or sample data path was introduced.
- The prayer hero now reads its two gradient roles from the active global theme palette, while foreground and progress colors are contrast-resolved against that gradient. Other themes no longer inherit fixed emerald/gold values.
- Added separate header shortcuts for notifications and general settings. The notification shortcut opens the existing Prayer settings section, where prayer and reminder controls already live. The bottom navigation and existing settings entry points remain unchanged.
- Home dashboard receives the selected theme's `secondary` and `tertiary` palette roles; existing prayer, Quran, adhkar, activity, and Daily Plan data sources remain unchanged.
- Exact-main verification is required after this change; no APK or emulator.


## Widget Factory — rotation control activation (2026-12-30)
- Connected the Studio's periodic-content toggle to the live rotating-adhkar renderer: enabled mode advances by the selected interval; disabled mode consistently pins the first item.
- Centralized slot selection in a pure domain policy and added boundary/interval regression tests. Android's existing 15-minute WorkManager refresh remains best-effort; exact minute scheduling is not promised.
- At this point in the implementation, custom bundled font rendering had not yet been connected; the later “bundled font rendering for launcher widgets” section records the completed follow-up.


## Legacy / V1 boundary — 2026-12-30
- Removed the inactive null-backed legacy custom-background/HEX branch from the root palette composition. App surfaces now derive from the selected canonical palette, with glass opacity composited over that palette only.
- The V1 Daily Plan dashboard and V1-only tests remain archived under `docs/archive/legacy/`, outside active Android source sets. They are not runtime routes.
- Historical migration readers, payload codecs, journal/staging stores and read-only adapters remain isolated compatibility infrastructure. They must not become V2 authoring paths or write back into V1 stores; retain them until verified migration and historical-data parity requirements are closed.
- V13 remains the only active adhkar encyclopedia. V1 labels/identifiers in migration documentation or storage keys are historical compatibility markers, not active content versions.
- Do not delete historical user data or migration code as part of UI cleanup. Any future removal requires proving no remaining user data depends on it and preserving a recoverable archive.


## Canonical palette continuation — 2026-12-30
- Material 3 `secondary` and `tertiary` now map to the selected theme's canonical palette roles (including per-theme customizations), rather than aliasing muted/accent colors.
- The Home dashboard reuses the root-resolved palette instead of independently resolving the same theme a second time.
- Root contrast resolution now evaluates both secondary roles against the active background and glass-composited surface. Semantic Quran paper, tajweed, editorial status, and error colors remain intentionally separate.
- The remaining app-wide pass is to inspect component-level literals and remove only decorative theme forks; semantic/status colors and user-controlled Quran paper colors are not to be merged into the theme palette.


## Widget palette alignment — 2026-12-30
- Launcher widgets now resolve the selected app ThemeId and its saved light/dark palette customization instead of hardcoding Obsidian Halo.
- Widget Canvas background and template previews receive the same resolved palette as the live widget; the studio preview uses the root-resolved palette supplied by MainActivity.
- Per-widget user-selected text/background colors remain intentional local overrides. Quran paper, tajweed, editorial status, and error/success roles remain semantic or content-specific colors, not alternate global theme sources.

- Follow-up hardening: widget Canvas renderer APIs now require an explicit resolved `Palette`; they cannot silently fall back to a fixed Obsidian theme when a caller omits the app palette.


## Widget Factory — curated Arabic and Latin font controls (2026-12-30)
- Replaced arbitrary free-text font names with six curated Arabic and six Latin system-family presets, each with a live sample preview in Widget Studio.
- Connected Glance text rendering to the selected family and detects Arabic-script text separately from Latin text; per-widget defaults remain independent, and element-level saved overrides take precedence when present.
- Uses Android system font families supported by Glance RemoteViews. Custom bundled fonts (Amiri, IBM Plex Arabic, Noto Naskh/Kufi, Readex Pro) remain available to app Compose screens but are not advertised as available inside launcher widgets.
- Existing arbitrary saved font strings remain readable; unknown values safely fall back to the system default.
- Verification pending on this exact main update. No APK or emulator.


## Widget Factory — bundled font rendering for launcher widgets (2026-12-30)
- Extended the shared `AzkarFonts` loader as the single source for bundled font assets and Typeface/Compose-family resolution; Widget Studio preview and launcher rendering now consume the same bundled files.
- Added five bundled Arabic choices (Amiri Quran, IBM Plex Arabic, Noto Naskh Arabic, Noto Kufi Arabic, Readex Pro) and two bundled Latin choices (Readex Pro, IBM Plex) alongside native system choices.
- Added a bounded bitmap text renderer for Glance RemoteViews. It uses Android StaticLayout/TextPaint for Arabic shaping, bidi ordering, joining and diacritics, then sends the rendered bitmap to the widget. System-family choices remain native text; short action glyphs remain native for compact click targets.
- Bitmap output is bounded by width and line count to limit launcher RemoteViews payloads. App font assets remain packaged once and are decoded/cached in app-private storage; no duplicate font files were introduced.
- Exact-main verification pending. No APK, emulator, or device visual acceptance.

- Follow-up hardening: bitmap text output now has a 1,200 px width / 384 px height cap and a 3 MiB LRU cache to reduce repeat rasterization and RemoteViews bitmap memory pressure. Device-side payload and rendering validation remains pending.

- Calendar-cell sizing fix: bundled-font bitmap text now receives the actual 1/7 month-grid cell width for weekday labels and day numbers, avoiding full-widget-width image sizing inside compact cells.


## Widget theme inheritance — initialization fix (2026-12-30)
- Moved the Widget Studio preview palette derivation below the selected widget configuration state, so it reads the active widget's `followAppTheme` value only after that state is initialized.
- The widget inherits the app palette by default; turning inheritance off retains the independent widget palette path. Per-element customizations remain separate.
- Exact-main verification is pending. No APK or emulator.

- Follow-up palette cleanup: the shared geometric canvas gradient now interpolates the caller-provided background and surface colors instead of embedding fixed dark/light hex colors. Prayer, Quran reader, and appointments pass their own resolved surface role; the fallback canvas paints the supplied background directly.

- Removed fixed-theme resolver shortcuts from `AzkarVisualTokens`: palette/color helpers now require an explicit `ThemeId` and resolve through `paletteFor`; gradient and background helpers receive the resolved `Palette`. The separate `colorsA`/`paletteA` fixed Aurora path is no longer exposed.


## Unified theme palette audit — verified (2026-12-30)
- Removed implicit fixed Obsidian/Aurora resolver shortcuts from `AzkarVisualTokens`; color/palette access now requires the selected `ThemeId` and optional saved customization, while gradient/background helpers receive a resolved `Palette`.
- Scanned the app's main Kotlin UI/source set for legacy palette helper references. Active screens resolve their palette from the selected app theme; no remaining calls to the removed fixed-theme helpers were found. Kotlin compilation also confirms there are no stale call sites across compiled source sets.
- Replaced the shared Emerald Sanctuary canvas's hardcoded light/dark gradient endpoints with the caller-provided background and surface roles. Prayer, Quran reader, and appointments pass their resolved palette values.
- Widget theme inheritance remains enabled by default with a per-widget opt-out. Quran-specific semantic colors and ornamental colors remain separate by design.
- Verification: Android Verification and Release Candidate run `52694761691` passed, including unit tests, Android test compilation, Kotlin compilation, and lint. No APK or emulator was run.

- Classified the remaining literal colors during the UI inventory: editorial/review states and warning/error states are semantic status colors; Quran paper, Tajweed, selection/marker, difficult-word, and ornament colors belong to the Quran's independent reading/annotation controls; bubble palettes are explicit user-owned bubble-effect preferences; image scrims are readability overlays; gradient-picker rainbow/black/white values are color-selection controls. These are not competing global theme resolvers.


## 2026-12-30 — إغلاق تدقيق استوديو المظهر والثيمات
- معاينة محرر الألوان أصبحت تستخدم نفس `AzkarVisualTokens.paletteFor` مع قيم المسودة الحالية؛ المعاينة تتحدث قبل الحفظ ولا تنشئ مصدر ألوان موازيًا.
- زر استعادة الألوان يعيد الوضع الحالي (فاتح أو داكن) فقط، ويحافظ على تخصيص الوضع الآخر للثيم نفسه.
- أُضيف اختبار يثبت تقاعد مفاتيح HEX القديمة عند حفظ الإعدادات الموحدة مع الحفاظ على الإعدادات الأخرى مثل الهدف العام.
- تظل ألوان المصحف/التجويد والتنبيهات الوظيفية وتخصيصات مظهر الفقاعات إعدادات دلالية أو محلية منفصلة، وليست مصدرًا بديلًا لألوان واجهات التطبيق.
- تحقق Android CI مطلوب لهذا التغيير؛ لا APK ولا تشغيل محاكي ضمن هذه المرحلة.


## Home dashboard review — 2026-12-30
- Reviewed the existing HomeDashboardScreen against the latest Deep Obsidian Matte decision and Home Studio source specification; retained the existing route and data sources.
- Removed duplicate «ورد اليوم» and «آخر موضع قراءة» remain the active decision; Home has one live Daily Plan card and one Quran resume card.
- Current source order and components are recorded in `docs/HOME_STUDIO_SPEC.md`. Dedicated Home visual/device acceptance remains open; no APK/emulator.
- Exact-main verification run `52725313960` succeeded for unit tests, Android test compilation, Kotlin compilation, and lint.


## Home dashboard regression coverage — 2026-12-30
- Added Compose semantics anchor `home.dashboard.root` and instrumentation assertions for the existing Home dashboard's primary sections. No new route or duplicated screen.
- CI/device execution pending; visual acceptance remains open.

## Group recovery controls — 2026-12-30
- Kept restore-hidden and reset-counter actions in the opened group header for primary groups, subgroups, and user-created groups; they remain absent from the main adhkar collection list.
- Removed the duplicate recovery/reset action strip from Daily Plan reading sessions and excluded both Daily Plan and Prayer sessions from group-management controls.
- Reset remains confirmation-gated and affects counters only; restore remains scoped to the currently opened group/subgroup. Added Compose coverage for both header actions.
- Verification requested by `[verify]` commits; no APK or emulator has been created.


## Daily Plan — adhkar save and group-link regression coverage — 2026-12-30
- Added unit coverage for mapping complete V13 groups, subgroups, and standalone selections into canonical group memberships without duplicate direct members.
- Added an Android Compose test that taps the adhkar editor's Save button, sends the selected dhikr and schedule through the authoring callback, writes a real V2 rule using `DailyPlanRuleAuthoringRepository`, and reads it back from `DailyPlanRuleStore` to verify the persisted content, group context, time, and recurrence.
- Exact-main CI verification is pending. The Android instrumentation test must execute on the emulator job (not merely compile) before this save path is accepted. No APK is considered ready until the complete workflow passes.


## Verification follow-up — deterministic weather forecast test — 2026-12-30
- Corrected MET Norway current-point selection to use an explicit forecast reference time. Live refresh uses the current fetch time; cached snapshots use the actual current time, and tests can supply a deterministic reference time.
- Updated the weather parser regression test to pass its fixed clock, eliminating a wall-clock boundary race that previously selected the next hour (20.5°C) instead of the intended current point (20.0°C).
- Re-run verification on the latest main revision is still required; no APK has been produced.


## Widget Factory closed-plan implementation — 2026-12-30
- Added deterministic one-step layer ordering for canvas elements; front/back controls now operate on the selected canvas element and preserve its other properties.
- Replaced the generic placeholder preview with a second canvas-layout preview using the same normalized positions, dimensions, visibility, and z-order representation as the editor. Preview copy explicitly distinguishes layout preview from launcher rendering.
- Existing per-AppWidget configuration persistence and design-library save/apply/duplicate/update/delete flows were reviewed; instrumentation coverage already asserts independent instance round-trips and deletion isolation.
- Added domain tests for layer ordering, boundary behavior, and unknown IDs. Full CI and launcher/device visual acceptance remain required; no APK or emulator.


## Widget Factory renderer parity — 2026-12-30
- Replaced the canvas renderer's sequential horizontal rows with positioned Glance Box layers. Each element now uses its normalized x/y/width/height inside its overlapping row group; draw order is low-to-high zIndex so higher layers appear in front.
- Kept the legacy non-canvas widget path as a normal row layout. Canvas mode anchors to the top of the widget and fills the remaining canvas height so normalized vertical coordinates stay meaningful.
- Added a domain regression test that verifies overlapping freeform elements are ordered back-to-front by layer.
- The earlier verification failure was an unrelated Daily Plan test import and was corrected on main. This run is verify-only; no emulator or APK. CI result and launcher visual acceptance remain pending.


## Widget design library persistence coverage — 2026-12-30
- Added Android instrumentation coverage for saving and reloading multiple reusable widget designs with independent configurations, updating one design without overwriting another, and deleting one without affecting the rest.
- These tests complement the existing per-AppWidget instance round-trip and deletion-isolation tests. Execution remains part of the verification/device gate; no APK.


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


## Current merge review — Widget Factory cleanup and paused APK — 2026-12-30
- Removed the obsolete legacy element-list/preset/reorder panel from the existing Widget Studio. The panel mutated `DashboardWidgetConfig.elements` while the active editor/renderer used `canvasElements`; retaining it would expose controls that did not affect the current canvas.
- Kept the legacy JSON fields and decoder, `toCanvasComposition()` conversion, and defensive renderer fallback. They preserve existing installed AppWidget IDs and settings during upgrade; do not delete them until the migration has been accepted on real launchers.
- Rechecked the stopped Build 48 scope against current `main`: Daily Plan V13 create/link, canonical alias/member validation, rollback on failed rule save, refresh-token group snapshot reload, saved-group link instrumentation coverage, MET Norway provider and deterministic forecast tests, group-header restore/reset controls, unified app/widget palette, and Home Serenity layout are integrated.
- The post-cleanup exact-main verification run `52838477245` passed unit tests, Android test compilation, Kotlin debug/release compilation, and lint on the revision containing the cleanup and saved-group persistence regression.
- This run did not execute Android instrumentation on a device/emulator. Physical launcher acceptance on Huawei MatePad/HarmonyOS and a phone remains open.
- Build 48/APK remains frozen; do not invoke `[build]` or emulator workflows without the user's later approval.


## User-reported acceptance blockers — 2026-12-31
- Fixed V13 collection routing: each displayed placement now retains its top-level collection (`morning`, `evening`, `after_prayer`, `general`) separately from its section/category ID. Home shortcuts and category-scoped flows match either identity, preventing V13 sections from appearing empty when opened from Home.
- Extended the completed-list reset queue/consumer to resolve membership through the canonical collection resolver, including saved user groups. Existing reset preferences still govern when a completed group is reset; counter targets remain unchanged.
- Regression coverage added for V13 section-to-home collection routing.
- Remaining acceptance blockers: inspect and repair the Daily Plan group-linking lifecycle end-to-end; complete Widget Studio configuration settings; support multiple groups/members in a single adhkar widget card; verify group exit/re-entry restoration and reset behavior against intended settings. No new APK until these blockers are closed and exact-main verification passes.


## Daily Plan group-link integrity follow-up — 2026-12-31
- The existing V2 authoring repository now verifies the exact persisted schedule after a fresh store read: one-time date, recurring active range, and recurrence pattern, in addition to group membership payload and placement.
- Added Android instrumentation coverage for one-time and weekly links within the same saved group, including schedule time, group ID, and zeroed initial session progress.
- This closes a readback assertion gap only; the wider saved/edited membership, reopen, and progress-context lifecycle remains open pending end-to-end verification.
- Exact-main CI is pending. No APK or emulator was built or run.


## Widget Factory overlapping-group counter correction — 2026-12-31
- The widget renderer now deduplicates resolved selections by canonical dhikr ID after loading current content, so overlapping saved groups cannot show the same dhikr twice in one counter card.
- The first selected placement remains the counter identity; each unique dhikr retains its own stored counter. Blank legacy identities remain separate.
- Added a domain regression test. Exact-main verification pending; no APK/emulator.


## Daily Plan saved-group edit/reopen correction — 2026-12-31
- Reopening an existing plan rule now restores its shared saved-group ID when all selected members belong to that same group.
- The editor refreshes selected members from the current canonical group manager membership, so edits made to a saved group are reflected when the plan rule is reopened. A missing or partially resolvable group still fails closed rather than saving a partial link.
- Added Compose instrumentation coverage for editing a saved group's membership, reopening the plan editor, saving both refreshed members, and verifying their shared group ID, progress-context ID, group name, and initial progress. Exact-main CI pending; instrumentation not executed on device; no APK/emulator.


## Widget Studio per-element typography — 2026-12-31
- Added selected-element Arabic and Latin font selectors using the existing bundled/system presets.
- Added an inherit-global-font action that clears the element overrides. The Glance renderer already applies element-level font selections over the widget-wide defaults.
- Exact-main verification pending; no APK or emulator.


## Daily Plan saved-group edit/reopen correction — 2026-12-31
- Existing plan rows now recover their saved-group ID from the original selection when reopened.
- A single-row edit remains scoped to that row if the saved group has since gained or lost members; it does not silently expand into a multi-item edit or become blocked by a full-group membership comparison. The selected row keeps its group name and progress context on save.
- Multi-member editor sessions continue to refresh against the canonical group manager and require complete membership resolution.
- Compose instrumentation covers changed group membership, reopening a single row, and persisted group/progress context. Exact-main verification pending; no APK/emulator.


## Widget Factory — independent counter-card correction (2026-12-31)
- The renderer now resolves linked placement IDs by canvas element ID instead of reusing the first counter's list for every counter card.
- Canonical deduplication is performed within each card, not globally across cards; each selected placement retains its own progress identity.
- Legacy single-placement fallback is limited to configurations with exactly one visible canvas counter.
- Domain regression tests cover two separately configured cards, overlapping placement IDs, an empty second card, and the single-card legacy fallback.
- Exact-main CI and launcher/device acceptance are pending. APK remains frozen.


## Widget Factory counter-card isolation — 2026-12-31
- Fixed the renderer's shared-first-counter behavior: each visible canvas counter resolves its own linked placement list by stable canvas element ID.
- Canonical dhikr deduplication remains scoped to each card; the same canonical dhikr can intentionally appear in separate cards with separate placement progress.
- Legacy single-placement fallback is retained only for one-counter canvas configurations, preventing accidental inheritance by a second empty card.
- Added domain regression tests and Android SharedPreferences round-trip coverage for multiple independent counter cards.
- Exact-main CI is pending; Android instrumentation execution and physical launcher acceptance are not claimed. APK remains frozen.

## Widget Studio native launcher pin flow — 2026-12-31
- Added a direct native Android launcher pin request from the existing Widget Studio.
- The action reports that the launcher request was sent, not that the user has accepted it; launchers without pin-request support retain the existing manual add-from-widget-list path.
- The user returns to Widget Studio after launcher approval to configure the newly registered AppWidget instance. Per-instance persistence and selection remain unchanged.
- Exact-main CI and real launcher acceptance pending. No APK built.


## Widget Studio duplicate launcher-action cleanup — 2026-12-31
- Removed the duplicate launcher-pin button from the onboarding card; the existing direct pin action remains in the widget-instance settings flow, while onboarding retains manual add-widget guidance.
- Confirmed the app minSdk is 26, matching the Android 8.0 pin-request API baseline.
- Verification passed on the preceding renderer/pin commit (`d61aa90`); the UI cleanup commit (`420a8d5`) did not trigger the verification workflow, so exact-head verification is still pending. APK remains frozen; no emulator/device test.

## Emerald Sanctuary visual settings and icon integration — 2026-12-31
- Recovered the user's `azkar-settings-icons-pack.zip` from the Library and inspected every entry before integration. Its settings contract/repository/entry point are a partial sample: they introduce a second settings schema, omit the active AppSettings fields, and include synthetic download progress plus a side-channel widget store. Those pieces are not used as production code.
- Integrated the semantic icon pack into the existing `ai.bfb.azkar` catalog instead of adding a parallel catalog. The catalog now defines 23 semantic IDs covering Adhkar, Quran, prayer, Daily Plan, widgets, settings categories, and actions.
- Added 11 missing vector resources for Quran, Dhuhr, Asr, Sunnah/Qiyam, plan completion/progress, settings categories, and download action. Existing pack vectors were already present in main and were reused rather than duplicated.
- Expanded the Appearance Studio theme picker to show the eight primary brand identities as visual palette cards, with an expandable view of all existing presets. Icon-style choices now include live semantic previews, and SettingsDialog category tabs resolve through the new semantic icon catalog.
- These are the first verified integration steps, not a claim that the full settings replacement is closed. Remaining gates: replace the old SettingsDialog navigation/screen with the new unified settings hub while retaining all active setting capabilities; implement full AppSettings export/import and lossless persistence migration; audit and remove superseded UI/icon code only after no references remain; verify widget theme refresh against the canonical app theme; run exact-main tests/lint and build an update-compatible APK.

## Settings control-center UI follow-up — 2026-12-31
- Replaced the old horizontal settings tabs with a semantic 4-column control-center grid using the new catalog IDs; selected sections use the global palette's accent state.
- The Appearance Studio now presents the eight primary brand themes as visual swatch cards and expands to the full preset library on demand. Each choice remains persisted by the existing canonical AppSettings repository and global palette resolver.
- Added visual icon samples to the global icon-style selector. The current screen retains the existing functional settings controls and their real repositories; no duplicate settings persistence or fake download/widget adapters were introduced.
- Latest UI changes require exact-main CI before an update-compatible APK. A complete audit of obsolete setting subcomponents and storage migration is still required before deleting any remaining legacy persistence or compatibility code.
## Build 49 candidate — settings and icons — 2026-12-31
- Build number incremented to 49 for the user-requested update-compatible APK candidate.
- Candidate includes the semantic icon catalog/resources, visual theme-card picker, semantic control-center navigation, and all already-integrated Widget Factory and Daily Plan V2 updates.
- Build is gated on exact-main tests/lint and pinned Debug signing-certificate verification. No emulator run is requested.


## Semantic icon coverage extension — 2026-12-31
- Expanded the canonical catalog from 23 to 26 stable semantic IDs: Favorites, Tasbih, and Qibla now each have line, filled, and subtle-3D VectorDrawable resources.
- Connected those IDs to the existing home semantic-icon renderer; replaced the remaining hard-coded morning icon ID with the stable token constant.
- Updated the existing catalog contract test and icon-pack index. No parallel catalog, settings store, or APK was created.
- Exact-head CI for commit 2783e8b is queued/pending; do not treat the change as verified until that run completes. Full Quran, prayer, Widget Studio, and remaining settings/action Material-icon migration remains open.


## Mushaf semantic icon verification — 2027-01-01
- Exact `main` commit `65ff6c272cd7bff0f5f6833c88d7d309d0577c7c` passed GitHub Actions run `53052395319`: Kotlin compilation, unit tests, Android test compilation, and lint.
- Confirmed `QuranReaderScreen` accepts `IconStyleOption`, resolves the Mushaf hero glyph through `AzkarIconTokens.QURAN_MUSHAF`, and receives the persisted `appSettings.iconStyle` at its `MainActivity` call site.
- Stable signing verification, emulator instrumentation, and APK assembly were skipped by workflow configuration. No APK or emulator was used.
- Next: continue migrating remaining genuine product-level icon consumers to the canonical catalog; retain contextual Material action icons and avoid duplicate catalogs.

## Settings hub parity audit — 2027-01-01
- Current `SettingsDialog` has eight live sections: `general`, `day`, `experience`, `prayer`, `sources`, `quran`, `groups`, and `items`; `AppearanceSheet` is a separate active surface with theme, typography, icon style, glass, home-card, image, accessibility, and reset controls.
- `AppSettings` already persists appearance mode, global icon style, theme and palette customizations, time format, accessibility/typography, repetition defaults, completion behavior, focus-screen behavior, and home appearance. `SharedPreferencesSettingsRepository` remains the persistence boundary.
- The supplied five-category sample UI is not a replacement: it omits current live sections and many persisted controls. Any new hub must preserve all eight sections and the full AppearanceSheet feature set, plus the separate experience/settings repositories and operational-day settings.
- No new settings model/store, widget settings channel, or migration was added. This is a parity audit only; implementation must be staged behind feature-parity and regression tests before retiring current surfaces.

## Settings navigation icon follow-up — 2027-01-01
- Added the dedicated `SETTINGS_APPEARANCE` semantic icon mapping to the Appearance Studio entry in the existing settings section grid.
- This is a presentation-only correction; navigation still opens the existing AppearanceSheet and all settings repositories/callbacks remain unchanged.
- Commit: `2af497e4d382363573a6c6bf5918bc073599bcd2`.
- Exact-main CI has not yet reported a run for this commit; do not treat it as compiled/tested. No APK or emulator.

## Appearance route return behavior — 2027-01-01
- Added an explicit one-shot return route when Appearance Studio is opened from Settings: closing, cancelling, or successfully applying the home-appearance draft returns to the Settings dialog instead of leaving the user at the underlying screen.
- Appearance opened from the adhkar tools menu remains a standalone entry and does not unexpectedly open Settings on close.
- The existing apply/cancel image cleanup, draft reset, and canonical `AppSettings` persistence callbacks are preserved.
- Code commit: `32710e2d5052257cfd15796f5f05df089f7aac2b`. Exact-main CI has not reported a run; compilation/tests remain unverified. No APK or emulator.

- Follow-up source-order correction: `closeAppearanceRoute()` is declared after the `showSettings` state it updates (`81c42e61ff59d16fc372e3e4f86330692a5e1dee`). The latest source was re-fetched and the declaration order verified. CI for this follow-up has not yet reported a run.


## Appearance Studio integration audit — 2027-01-01
- Re-verified current `main`: Appearance Studio is still a separate `ModalBottomSheet`; SettingsDialog only exposes navigation entries that route out to that sheet. The return-route fix improves continuity but is not an embedded unified settings surface.
- Audited the full integration boundary: the studio currently owns a large control tree plus 40+ callbacks, immediate canonical `AppSettings` writes, a staged HomeAppearance draft, image-import lifecycle/cleanup, reset confirmation, and an external home-preview context. A safe embed must preserve those behaviors and the independent direct-entry route; moving only the visible Column or changing the selected tab would break lifecycle or persistence semantics.
- No partial/duplicate settings store or second Appearance UI was added. The next implementation slice is to extract the existing studio body into a reusable content surface, then host that same surface inside SettingsDialog while retaining the standalone sheet wrapper for direct entry. Only after parity tests should the old navigation route be retired.
- Exact-main workflow runs for `81c42e61ff59d16fc372e3e4f86330692a5e1dee`: Android verification was cancelled; debug APK workflow was skipped. No successful verification is claimed. No APK or emulator.


## Unified Settings / Appearance — implementation slice 1 (2027-01-01)
- The existing Appearance Studio control tree is now rendered through one reusable composable content lambda. The same controls, state, callbacks, AppSettings persistence, HomeAppearance draft, image import cleanup, and reset confirmation are shared between the embedded Settings section and the standalone sheet entry.
- SettingsDialog now opens the Appearance section in-place from its section tile and appearance shortcuts; it no longer navigates away to a second sheet. The standalone AppearanceSheet wrapper remains available for its independent direct-entry route.
- Embedded rendering uses the parent SettingsDialog scroll container rather than adding a second nested vertical-scroll container. The standalone sheet retains its own scroll behavior.
- No parallel preferences, settings repository, or duplicate appearance controls were introduced. The existing onOpenAppearance callback was removed from SettingsDialog after the in-place route replaced it.
- Verification is pending: no successful GitHub Actions run is associated with the exact implementation head yet. No APK or emulator was used.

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


## Unified Settings — single-shell verification closeout — 2027-01-01
- Exact-main GitHub Actions run `53119790346` for commit `73e24488ae718cf74c6a6037f294a4346d9541c8` completed with `success`.
- The required verification job passed unit tests, Android test compilation, Kotlin compilation, lint, icon asset verification, and Quran Tajweed payload verification. The workflow explicitly skipped APK assembly, signing-key verification, and emulator instrumentation execution; no APK or device acceptance is claimed.
- The Appearance Studio is now reached inside the existing SettingsDialog shell. The obsolete standalone route was removed while preserving the current AppearanceSheet control content, `azkar_preferences` persistence, Home Appearance draft lifecycle, and temporary image cleanup.
- Source-level test inventory found no dedicated Appearance/Settings navigation or draft lifecycle regression test in the current `androidApp/src/test` top-level suite. This remains an explicit follow-up rather than a claimed test.
- Next closed slice: add focused testable routing/draft lifecycle coverage around the existing owners, then continue integrating remaining settings sections without migrating or duplicating their repositories.


## Settings regression guard — 2027-01-01
- Added a pure settings-flow policy used by the live SettingsDialog: unknown initial destinations now safely fall back to `general`; all nine current destinations, including `appearance`, are explicitly supported.
- Routed asynchronous Home background imports through a generation/session guard. Results from an earlier settings session or after Settings closes are rejected and continue through the existing temporary-file cleanup path.
- Added JVM regression tests for all destination values, invalid destination fallback, and current/stale/closed-session import acceptance.
- Code commit: `8640f19dc1eb56bdc73c59b2a914b3b441738857`.
- Exact-main CI is pending at the time of this update. This does not yet prove full draft apply/cancel persistence or Android device behavior.

## Home appearance image lifecycle guard — 2027-01-01
- Added tested import planning: keep the newest 12 image URIs, select the newest retained import, and mark only newly imported files trimmed by the cap for deletion.
- Added tested apply cleanup planning: delete removed persisted images and unused pending imports while retaining selected/kept images.
- Wired MainActivity's existing import and apply paths to the pure policy; persistence remains in the existing AppSettings/settingsRepository flow.
- Regression tests cover nine settings destinations, invalid fallback, stale/closed-session import rejection, 12-image retention, trimming, and apply cleanup.
- Code head: `5d230813bda8cbe5ec93c41d94122ba1c98c95f6`. CI run 9380 is pending; no test success is claimed yet.

## Latest implementation update — 2027-01-01
- Settings image-import compile issue fixed in `MainActivity.kt`; CI for the first corrected commit was subsequently superseded while verification was running.
- Follow-app widget refresh is now requested after successful global appearance persistence and successful home-appearance apply, using the existing `WidgetRefreshWorker`.
- The current verification run must complete before treating Kotlin compilation, tests, or lint as passed. No APK was produced.


## Settings recovery generation race fix — 2027-01-02
- Found and fixed a narrow asynchronous race in `persistAppSettings`: a failed save could pass the initial generation check, suspend while reloading persisted settings, and then overwrite a newer edit that arrived during the reload.
- Recovery now rechecks that its failed-save generation is still current after the repository read completes, for both successful reload and reload failure handling.
- Added pure policy regression coverage for current and stale recovery generations; existing `azkar_preferences` repository remains the only AppSettings persistence owner.
- Code and regression test commits are recorded in the current main history; exact-main CI verification is required. No APK or emulator.


## Settings and visual identity integration — 2027-01-02
- Canonical settings contract/store/UI remain `AppSettings` → `SharedPreferencesSettingsRepository` → `MainActivity.SettingsDialog/AppearanceSheet`; no parallel store or implementation path was added.
- Theme source is `AzkarVisualTokens`; widgets follow the app palette by default and retain explicit per-widget opt-out.
- Semantic icon route is tokens → catalog → resolver → drawable assets → screen consumers. Bottom navigation is now connected to that route for all five destinations.
- Save-side effects are generation-guarded so stale writes cannot trigger image cleanup or widget refresh. Exact-main predecessor CI run 9475 passed; this integration commit requires its own exact-head CI.
- Stray root-level settings policy copies are archived; canonical files remain under the Android module.


## Semantic icon wiring — 2027-01-02
- Shared renderer added to existing `AzkarIconResolver.kt`; saved global style now consistently selects line/filled/subtle-3D while preserving native 3D colors.
- All nine SettingsDialog sections now use explicit catalog routing, including `items`; unknown section keys fail closed. Mapping is unit-tested.
- Settings Studio section headers, bottom navigation, prayer settings destinations, and Quran reader menu/settings/search/download/share actions use the shared renderer.
- Existing single settings contract/repository and theme source remain unchanged; no new store, branch, or implementation path.
- Remaining work: inventory every remaining Material/legacy icon reference, then archive only proven-unused assets; exact-head CI for this latest wiring batch is pending.


## Group picker duplicate-key crash hardening — 2027-01-02
- Hardened the existing `AdhkarGroupMemberPicker` in place: canonical dhikr IDs are deduplicated before section grouping and LazyColumn item creation, so repeated V13 placement projections cannot emit duplicate `member:<id>` keys.
- Added `AdhkarGroupMemberPickerTest` to verify that duplicate canonical IDs produce one row and preserve the first canonical option.
- This is a source-level prevention for a confirmed duplicate-key risk in the existing Compose list. A device crash stack trace has not been supplied, so it is not yet claimed as the complete root cause of every reported group crash.
- Code commits: `46157424b3eb2f0b3fe54763428915b42695e9e4`, `5b4d6ec0ba31f189c0450e6b2c461b1454ee8bf5`, `f25f95cb2ac4b924210cc8109cfac950375f68d6`.
- Exact-main verification is pending. No APK, no emulator, and no device acceptance.

- Extended global semantic icon style to the adhkar landing favorites tile, management center categories, encyclopedia search, prayer dashboard header, and widget studio header. These screens now receive `AppSettings.iconStyle` from MainActivity; no local icon preference was introduced.
