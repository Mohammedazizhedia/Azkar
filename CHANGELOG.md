## 2027-01-02 — Widget canvas multi-add guard
- Centralized element placement in a 24-cell, three-column starter grid.
- Add and Copy disable at capacity; the previous modulo-based placement no longer silently stacks later elements over earlier ones.
- Added a JVM regression test for distinct positions and capacity handling. CI and device acceptance are pending.

## 2027-01-02 — Widget Factory preview and theme access
- The theme gallery is now visible while app-theme inheritance remains enabled; selecting an independent palette opts out for that widget only.
- Editor preview now shows saved free text/dhikr content and representative dynamic-element labels, and respects per-element text/background colors and opacity.
- Preview remains representative; live Glance and physical launcher parity are not claimed.
- Exact-main verification pending; no APK or device acceptance.

## 2027-01-02 — Widget Factory usability repair
- Fixed the nested canvas-height Kotlin compilation errors reported by Actions run 53307545428.
- New elements now use staggered three-column placement and monotonically increasing layer order; the editor shows the element count.
- Exposed supported independent widget themes in an Arabic palette gallery with live color swatches.
- Added quick text and background color presets while preserving existing per-element HEX settings.
- Kept the legacy dashboard renderer/decoder only as a compatibility fallback; no parallel widget path or store was introduced.
- Exact-main verification is pending. No APK or device acceptance is claimed.

## 2027-01-02 — Settings queued-write consistency follow-up
- Older successful settings writes no longer replace a newer optimistic UI snapshot while queued writes are pending.
- Home image cleanup now preserves images still referenced by a newer unsaved Home Appearance draft.
- Re-run the no-APK Kotlin, unit-test, Android test-compilation, and lint verification gate.

## 2027-01-02 — Settings persistence consistency
- Serialized Home Appearance apply through the same settings write mutex as other appearance changes; image cleanup and widget refresh now run only after the save succeeds.
- Added generation-aware recovery after the latest settings save fails, restoring the last durable settings snapshot without overwriting a newer in-flight edit.
- Verification requested for Kotlin compilation, unit tests, Android test compilation, and lint; no APK or emulator run requested.

## Unreleased — Mushaf semantic icon verified
- Confirmed the Mushaf reader's identity glyph resolves through the canonical `QURAN_MUSHAF` token and follows the persisted global icon style.
- Exact-main Actions run `53052395319` passed Kotlin compilation, unit tests, Android test compilation, and lint on commit `65ff6c272cd7bff0f5f6833c88d7d309d0577c7c`.
- APK assembly, signing-key verification, and emulator instrumentation were skipped. No APK or emulator.

## Unreleased — V13 source icons in Adhkar navigation drawer
- Exact-main verification trigger for V13 drawer icons and Home semantic-catalog routing; no APK or emulator.
- Exact-main verification trigger for the category and subgroup drawer integration; no APK or emulator.
- Reused the V13 source icon metadata already loaded by the app to render group and subgroup glyphs in the Adhkar navigation drawer.
- Routed Home dashboard Quran, settings, prayer-time, and collection glyphs through the existing semantic catalog so they honor the selected global icon style.
- Kept existing Material category/folder icons as fallback when source metadata is missing. No duplicate catalog or icon resources were introduced.
- Previous icon catalog CI run `53010571856` passed. Verification for this drawer update is pending. No APK or emulator.

## 2026-12-31 — Build 49 verified candidate
- Produced update-compatible Debug APK artifact `azkar-debug-apk-9147` from main commit `f107078f8c8d77fc1d29b8e74ac401b0371a6372` (version 13.0.0, build 49).
- Stable signing-key verification, unit tests, Android test compilation, Kotlin compilation, lint, APK identity/version verification, and signing-certificate verification passed in Actions run `52978556732`.
- Emulator instrumentation was skipped. Physical-device acceptance remains pending.
- The full settings hub replacement, complete icon-consumer migration, and safe persistence/backup migration remain open; Build 49 is not represented as final completion of those items.

## Unreleased — Emerald Sanctuary pack audit and Home icon-style compile fix
- Audited the supplied settings/icons pack against the existing AppSettings, SharedPreferences repository, Quran download workers, widget provider, icon catalog, and drawable resources.
- Avoided introducing duplicate settings models, an unconnected settings screen, synthetic download progress, or a second widget-sync store.
- Fixed Home dashboard compile errors by using the existing persisted iconStyle parameter instead of out-of-scope appSettings references.
- Exact-main verification pending. No APK or emulator.

## Unreleased — Widget verification compile blocker correction
- Corrected Home dashboard icon-style parameter propagation and local icon-vector declaration discovered by exact-main Kotlin compilation. This was separate from the Daily Plan counter ledger change.
- Re-verification of the atomic Daily Plan widget target guard is pending. No APK or emulator.

## Unreleased — Atomic Daily Plan widget target guard
- Moved the Daily Plan widget increment ceiling into the shared progress-store mutation lock, preventing concurrent widget taps from exceeding the planned target.
- Removed unnecessary pre-reads from widget increment/decrement actions; decrement relies on the ledger's non-negative clamp.
- Added a concurrent instrumentation regression test for target, contextual count, and cumulative count integrity. Exact-main verification pending; no APK or emulator.

## Unreleased — Widget Adhkar counter linked to Daily Plan V2
- Reused the existing Widget Factory Adhkar counter card and added an opt-in Daily Plan source per card; existing manual/group selection remains unchanged.
- Plan-backed cards read only today's OpenV2 Adhkar projection and the date-scoped ledger, preserving canonical dhikr identity and group progress context.
- Widget +/− taps now update the Daily Plan ledger itself, not the unrelated global placement counter.
- Added regression coverage for plan row identity/context and widget configuration persistence. Exact-main GitHub Actions run `52964600234` passed on commit `212afec24049266ba12667272e0c9d2612c1455c`; no APK or emulator.

## Unreleased — Completed Adhkar re-entry reset
- Fixed completed Adhkar readers not resetting after the app was backgrounded and reopened: process lifecycle now queues the completed-list reset on stop and applies it on foreground resume.
- Completion eligibility reads persisted counter values to avoid stale in-memory progress.
- Incomplete groups retain their saved counts; Daily Plan and prayer sessions are excluded from this reset.
- Added domain regression tests for complete/incomplete and special-session cases. Exact-main run `52921092719` passed unit tests, Android test compilation, Kotlin debug/release compilation, and lint. No APK.

## Unreleased — Daily Plan group linking and Widget Factory hardening
- Added V13 source groups to the Daily Plan group picker, saving new groups through the unified group manager before linking them.
- Added post-save persistence verification for group rules, scheduled placement, and canonical adhkar payloads.
- Protected newly created groups from rollback deletion when persisted plan rules already reference them after a verification error.
- Added multi-placement persistence to widget counter cards with legacy single-placement compatibility.
- Deduplicated canonical adhkar when combining saved groups and individual selections in a widget counter.
- Fixed app-theme inheritance so the widget preview and launcher use the app's real light/dark appearance while inheritance is enabled.
- Made inherited widget backgrounds resolve through the app-theme renderer as well, preventing stale independent presets from tinting the launcher card.
- Latest exact-main verification passed in run `52921092719` on `2aca728fdf9ba3cebe0e92a1beceb6c5b4011f77`. No APK or emulator.

## 2026-12-31 — Widget Factory closeout and Build 48 request
- Confirmed the canvas-based Widget Studio is the active editor and removed the obsolete legacy editor panel; retained old saved-config decoding/rendering only for safe migration of existing widgets.
- Verified the latest exact-main code in GitHub Actions run `52844514031`: unit tests, Android instrumentation test compilation, Kotlin debug/release compilation, and lint all passed on `56afdf9186c6233c8860236623aec2a2c768a4bf`.
- Integrated MET Norway weather into the Home dashboard using the same repository/cache and saved prayer-dashboard location as the widget.
- Build 48 (`13.0.0`, code 48) requested with the pinned installed-app-compatible debug certificate; no emulator run. Physical device review remains pending.

## Unreleased — Daily Plan group linking
- Fixed saved-group links appearing empty when the Daily Plan dashboard held a stale group snapshot.
- Refresh the canonical group snapshot after plan mutations and distinguish an unavailable group from a genuinely empty membership.
- Added a UI regression test for choosing and linking an existing saved group from the Daily Plan dialog.

## 2026-12-30 — MET Norway weather provider for Widget Factory
- Verification gate requested on exact main; no APK or emulator.
- Replaced the weather placeholder with MET Norway Locationforecast 2.0 using HTTPS and an identifying application User-Agent; no API key or Google services.
- Reused the explicitly configured prayer-dashboard location and kept weather independent from GPS permissions.
- Added bounded forecast parsing, Arabic condition labels, current-estimate/hourly/daily summaries, and visible provider attribution.
- Added per-coordinate offline cache, six-hour global refresh cadence, failure backoff, and WorkManager refresh only when a visible weather element is configured.
- Added parser and condition-label unit tests. Exact-main verification pending; no APK or emulator.

## 2026-12-30 — Widget Factory canonical Quran verse references
- Added surah and ayah selection from the installed offline Hafs package.
- Widget settings store a stable Quran reference rather than duplicating ayah text; launcher rendering resolves the exact text from the installed package.
- Package loading runs on IO and caches decoded data until the installed package changes. Missing packages show an explicit install prompt.
- New free-form Quran text entry is disabled; existing historical records are preserved.
- Confirmed independent configuration per AppWidget ID and removed the outdated development warning.
- Verification pending; no APK or emulator.

## 2026-12-30 — Optional widget theme inheritance
- App-theme inheritance is enabled by default for each widget instance and can be disabled independently in Widget Studio.
- When disabled, the widget uses its own neutral palette; per-element color, background, typography, and layout customizations remain intact.
- Persisted the opt-out per widget with a backward-compatible default of enabled for existing configurations.
- Exact-main verification pending; no APK or emulator.

## 2026-12-30 — Widget typography presets
- Added six Arabic and six English/Latin font-family presets to Widget Studio, with in-place sample previews.
- Applied the selected system font to native Glance widget text based on Arabic/Latin script detection; each widget instance retains its own selections.
- Replaced free-text font-name entry fields that accepted unsupported names without changing launcher output. Unknown legacy values safely use the system default.
- Clarified that bundled app fonts remain app-only because Glance RemoteViews does not support custom app font files.
- Verification pending; no APK or emulator.

## 2026-12-29 — Complete editable theme palette controls
- Expanded the unified theme editor to seven roles: background, card surface, accent, primary text, secondary text, deep emerald, and mid emerald, each independently editable for light and dark mode.
- Persisted per-preset customization safely in the existing settings repository; added save, restore-original, and global appearance reset behavior.
- Updated the Emerald Sanctuary preset with the requested cream, white, warm-gold, and two emerald tones.
- Contrast resolver now accounts for alpha-composited translucent surfaces over dark and light backdrops; added regression coverage for this case.
- Exact-main verification pending; no APK or emulator.

## 2026-12-29 — Editable unified theme palettes
- Added persistent per-preset color editing to Appearance Studio, with separate light/dark variants and save/restore controls.
- The single `AzkarVisualTokens.paletteFor` resolver now applies the customized palette to the app and Home dashboard; no second Home color source was introduced.
- The «ملاذ الزمرد» identity now includes cream, white, warm gold, deep emerald, and mid emerald roles, with corresponding dark-mode colors.
- Added persistence and palette resolution regression tests. Exact-main verification pending; no APK or emulator.

## 2026-12-29 — Unified theme contrast and Home integration
- Kept the 12 ready-made theme identities and their light/dark variants under the single app-wide `AzkarVisualTokens.paletteFor` resolver; Home inherits the same saved theme and appearance mode.
- Reworked foreground contrast resolution to composite alpha correctly and test candidate text colors against every supplied surface. If one AA foreground cannot satisfy mutually incompatible surfaces, it now selects the strongest worst-case contrast rather than assuming black or white.
- Added tests for multi-surface card readability, translucent foregrounds, and mathematically incompatible light/dark surfaces.
- Corrected Appearance Studio copy: it now describes 12 distinct themes, not a single black-and-gold identity.
- Exact-main verification pending; no APK or emulator.

## 2026-12-29 — Main Home Serenity identity and ready-made themes
- Reorganized the home dashboard around the approved prayer/Quran/adhkar/activity/daily-plan/tools hierarchy, using live app data instead of fixed demo values.
- Added twelve ready-made themes, including «ملاذ الزمرد» (cream, emerald, and warm gold), with persistent app-wide selection and light/dark variants.
- Fixed the counter-row syntax error reported by the preceding verification run.
- Exact-main verification pending; no APK or emulator.

## 2026-12-29 — Place quick completion beside the Daily Plan counter
- The “إتمام” action for adhkar targets of 100+ now appears beside the achieved/target counter within the card.
- Preserved the existing threshold, hidden-after-completion behavior, and direct set-to-target progress action.
- Exact-main verification pending; no APK or emulator.

## 2026-12-29 — Restore V13 tree-based Daily Plan group creation
- Restored create-from-V13-tree and saved-group linking; groups are saved through the unified group manager before plan rules are written.
- Daily Plan picker shows all V13 groups/subgroups and their adhkar, collapsed by default with nested expansion and whole-group/subgroup/item selection.
- Preserved all subgroup memberships and normalized legacy aliases to canonical V13 content IDs. Required time and optional shared-calendar end date remain enforced.
- Verification pending; no APK or emulator.

## 2026-12-29 — V13 source selection terminology
- Updated source-selection documentation and validation messages to refer to the active V13 catalog, not V12. Updated the daily-plan source-selection test fixture.

## 2026-12-29 — Stable multi-group link ordering
- Daily Plan now links multiple selected groups in their saved unified-manager order.

## 2026-12-29 — Restore full V13 tree browsing and repair daily-plan group linking
- The unified group editor now exposes nested V13 content: collapsed parent groups, expandable subgroups, and the actual adhkar rows under each subgroup. Users can select a whole group, subgroup, or individual dhikr.
- The Daily Plan group chooser now previews the actual saved-group members and reports how many are available. Canonical ID normalization and legacy-alias deduplication are applied before linking; deleted/stale selections are cleared on refresh.
- The previous verification run failed on a missing closing brace in AdhkarLandingScreen.kt. That boundary was restored. Exact-main verification pending; no APK or emulator.

## 2026-12-29 — Adhkar group header and daily-plan linking correction
- Removed the group actions from the group-list cards and moved them to the header of the opened group; removed the duplicate action strip below the header.
- Reordered daily adhkar setup: required schedule time first, optional end date second, saved-group selection after. A saved group is not linked unless explicitly checked and confirmed.
- Save now requires a selected time and valid group selection. Exact-main verification pending; no APK or emulator.

## 2026-12-29 — Correct group action placement
- Moved restore-hidden and reset-counter controls into the header row itself for general groups, subgroups, and user-created groups; removed the detached action row beneath each group header.
- Kept the shared group-scoped operations and existing confirmation behavior. Exact-main compilation/layout verification pending; no APK or emulator.

## 2026-12-29 — Unified group recovery and counter reset
- Added the same two group-scoped actions to general, subgroup, and user-created group headers.
- Centralized placement resolution and counter reset so landing headers and the reader toolbar use one operation path.
- Restoring hidden items is limited to the selected group; resetting counters preserves targets, content, ordering, hidden state, and cumulative history.
- Existing automatic restoration preferences remain the only automatic policy; no parallel settings system was added.
- Exact-main verification pending. No APK or emulator.

## 2026-12-29 — Daily Plan shared-calendar end date
- Replaced the Android system date picker with an in-app date picker powered by the same Islamic calendar engine and saved Hijri adjustment used by the app's unified calendar.
- Displayed Hijri and Gregorian dates together and disabled dates earlier than the plan start date.
- Preserved optional end-date behavior, manual ISO entry, and clearing the date for open-ended recurrence.
- Exact-main verification pending; no APK or emulator.

## 2026-12-29 — Daily plan and group manager UI reliability follow-up
- Made the Daily Plan end-date/group-link flow scrollable so its date, saved-group selection, schedule options, and save action remain reachable on smaller screens.
- Made the unified group editor scrollable and the color palette horizontally scrollable with larger touch targets and selected-state feedback.
- Added explicit source-selection and saved-group storage error messages, plus a refresh action in group management.
- Exact-main verification and APK build pending; no emulator run.

## 2026-12-29 — Daily adhkar group linking and manager reliability
- Moved the optional repeat end date ahead of saved-group selection in Daily Plan and added a calendar picker, ISO entry, and clear action.
- Daily Plan can now link multiple saved groups together; shared dhikr remain separate per-group entries and counters.
- Added an in-dialog refresh for saved groups so newly created or edited groups can be selected without stale data.
- Reworked group color swatches with a clear selected outline and direct click target.
- Group manager now displays the resolved member count and prevents empty groups from being saved.
- Added domain-level empty-group validation and a regression test.
- V13 remains the sole active encyclopedia source; no V12 content was introduced.
- Exact-main source verification and review APK are pending; no emulator run.

## 2026-12-29 — Remove dormant legacy appearance APIs
- Removed the unused palette-index state and old palette-selection callback from Appearance Studio.
- Removed dormant app/Home HEX color callbacks from the active AppearanceSheet API; persisted legacy preference fields remain untouched for compatibility.
- Kept the only user-facing global color control as System / Light / Dark mode for the unified matte black + gold palette.
- No APK or emulator. Exact-main no-APK verification pending.

## 2026-12-29 — Follow-up unified palette audit and settings cleanup
- Removed the retired light/dark multi-palette tables instead of leaving them as disconnected source code.
- Fixed widget rendering to always use the canonical app palette; widget theme UI now offers only Follow app, Light, and Dark. Old saved Aurora/named themes remain readable but no longer affect colors.
- Removed Aurora-specific widget preview rendering and old ThemeId-dependent app background/glass behavior.
- Removed Home per-card color pickers and advanced HEX controls; all Home card renderers now ignore legacy accent/surface HEX overrides while retaining saved values.
- Reorganized Appearance Studio so only the unified theme section opens initially; typography, glass, Home layout, and accessibility sections stay collapsed.
- Fixed Kotlin compile blockers exposed by the previous CI run: widget references to retired private palette lists, missing matte-gold button modifier, and prayer countdown card palette scope.
- No APK or emulator. Exact-main no-APK verification pending.

## 2026-12-29 — Single matte black + gold theme
- Replaced the active multi-palette resolver with one canonical light/dark palette pair: warm ivory + near-black + matte gold for light mode, deep matte black + warm text + the same matte gold family for dark mode.
- All legacy ThemeIds now resolve to the same pair; persisted IDs and old custom HEX preferences are retained for compatibility but isolated from rendered colors.
- Home now inherits the global mode and palette. Removed independent home theme/color controls and app custom-color controls; retained non-color layout, typography, density, and image presentation settings.
- Extended matte 3D gold relief to shared glass surfaces, icon tiles, and primary action buttons in both appearance modes.
- Added tests for identical palette resolution across all legacy ThemeIds and gold-relief availability in both modes.
- Quran paper/tajweed/ayah selection, editorial verification, and warning/error semantics remain intentionally independent.
- Exact-main CI and bespoke UI color audit pending. No APK or emulator.
## 2026-12-29 — Matte 3D gold treatment (expanded; final audit open)
- Connected the five-layer relief brush to rendered shared glass surfaces, icon tiles, primary action buttons, Daily Plan/adhkar reading cards, Home/drawer cards, settings navigation and content-management cards, appointment cards, and prayer dashboard cards.
- Removed the glass opacity/glow visibility gate for dark gold surfaces; full opacity and zero glow no longer suppress the gold edge.
- Kept the treatment limited to dark gold-accent palettes. Light themes and non-gold themes retain their prior surfaces and accents; Quran paper/tajweed semantic colors remain separate.
- Added regression coverage for relief brushes and gold-vs-non-gold theme gating. Remaining: audit bespoke components not using these shared paths and verify CI. No APK/emulator.

## 2026-12-29 — Home theme inheritance correction
- Home now resolves its selected Light/Dark/Follow-global mode through the same saved ThemeId palette as the rest of the app; previously it silently substituted a separate hardcoded black/gold palette.
- Explicit Home background, surface, accent, text, muted, image, overlay, and per-card overrides remain supported.
- This closes the remaining global-theme divergence found in the Home screen audit. Exact-main no-APK verification is queued.

## 2026-12-29 — Final theme color audit
- Removed the unused duplicate Aurora/Deep Obsidian color-token tables; compatibility helpers now derive their values from the same ThemeId palette resolver.
- Made the selected custom-accent swatch check mark choose a contrast-safe foreground.
- Audited remaining fixed colors in the main UI: Quran tajweed/selection and editorial states, home appearance overrides, Mushaf paper, warning indicators, and decorative glass/bubble effects are intentional semantic or user-controlled exceptions.
- Exact-main verification is triggered by this commit; no APK or emulator.

## 2026-12-29 — Unified theme color system
- Centralized the active light/dark palette lookup so every screen receives a palette resolved from the same saved theme ID and appearance mode.
- Added palette-derived contrast-safe accent foreground and semantic success roles.
- Replaced fixed white/green colors in shared navigation, Hijri calendar selection/actions, appointment status, and adhkar/Daily Plan completion indicators.
- Preserved functional Quran colors, editorial states, printed-page paper, and user-configurable ornamental/bubble colors as intentional semantic or domain-specific exceptions.
- Added regression tests covering all saved theme IDs in both appearance modes. Exact-main verification is queued; no APK/emulator.

## 2026-12-29 — Complete group source visibility and legacy identity
- Removed the hidden-item exclusion from the unified group manager's direct library picker; all V13 and personal-library records are available for grouping without changing their reader visibility.
- Refined legacy Daily Plan grouping identity so distinct adhkar group IDs/names remain separate while duplicate per-dhikr legacy rules for the same group collapse together.

## 2026-12-29 — CI compile correction
- Opted the AzkarApp composable into ExperimentalFoundationApi for the long-press completion undo control after CI identified the missing opt-in. Reverification pending.

## 2026-12-29 — Follow-up correction after failed verification
- Fixed the Daily Plan Kotlin compile blockers (refresh-token scope and expansion-key declaration order).
- Kept legacy adhkar memberships distinct across progress contexts and added collapsed/expandable legacy group cards.
- Prior verification run failed; a new exact-main no-APK verification is queued. Group-manager runtime crash still requires a device stack trace to confirm the root cause.

## 2026-12-29 — Daily Plan adhkar legacy grouping and manager hardening
- Consolidated legacy one-dhikr plan rules by placement/progress context/origin so old items no longer render as repeated independent group cards.
- Collapsed group member previews by default; fixed the empty-state condition to include direct/legacy adhkar rules.
- Added a confirmation action to remove an entire legacy group from open plan rules only, preserving V13 encyclopedia content and closed-day archives.
- De-duplicated V13 source and subgroup IDs before building group-editor list items to prevent duplicate LazyColumn keys.
- Repaired duplicate stored group display positions during V5 decode without dropping memberships; added a codec regression test.
- Verification pending; no APK or emulator run.

## 2026-12-28 — Restore saved-group linking from Daily Plan
- Added a saved-group picker to the Daily Plan adhkar editor. It links to the exact existing user-group ID and keeps the group's saved canonical membership; it does not duplicate or recreate the group.
- Rejects a link if any saved member is unavailable in the active V13/personal library instead of silently linking a partial group.
- Preserves group ID, progress context, and saved member order in the plan. Each link instance has unique plan-item IDs; failed plan saves delete only a group created by that same operation.
- Made canonical V5 group storage readable/writable when an old V1 projection has changed. Unverified legacy copies remain preserved and cannot lock current group operations. Successful V1 migration still archives the exact source snapshot.
- Added Android regression coverage for canonical V5 operation with changed legacy snapshots; not yet run.
- Build 46 was not accepted as resolving the user's group-management problem. No APK, emulator, or test run. V13 data unchanged.

## 2026-12-28 — Build 46 delivered
- Built and verified Azkar 13.0.0 Build 46 from main after the Daily Plan collapsed-summary and group-management repairs.
- The existing stable Debug signing certificate was verified; APK package, versionCode 46, versionName 13.0.0-debug, and signature all passed.
- APK SHA-256: 46edd65a9dd6a48d6508ec216b2788b9151cb8ac3b01b292251b5f48c2ef6535.
- Workflow run 52340297029 succeeded and artifact 18068233945 was uploaded.
- No tests or emulator were run. Debug package ID remains ai.bfb.azkar.debug, distinct from Release ai.bfb.azkar.

## 2026-12-28 — Daily Plan cumulative visibility and group management repair
- Made each adhkar's cumulative total visible in the group summary even while the group content remains collapsed; group cumulative totals remain in the header.
- Reset all Daily Plan groups to collapsed on entry and whenever the source/date projection changes.
- Routed «إدارة مجموعاتي» directly to Settings → Groups; fixed the batch selector's «إدارة المجموعات» shortcut to open the same section.
- Added group-name search, tappable group rows for editing, larger edit/delete controls, and raised the user-group storage limit from 100 to 1,000.
- Editing a group starts with V13 source groups collapsed. No V13 content or memberships changed.
- Build 46 requested; APK-only workflow, no emulator or tests.

## 2026-12-28 — Mushaf settings consistency pass
- Fixed the Quran reading preference validator to accept every tafsir ID already supported by the persistence repository, including Al-Baghawi.
- Added an Android regression test proving the Al-Baghawi selection survives save/load.
- Corrected «استعادة الافتراضي» in the Mushaf appearance dialog so it resets every QVP ornament switch/style and every fallback-frame/3D/player option to the same defaults used by initial preference state.
- The appearance dialog continues to stage changes until «حفظ المظهر»; dismiss/cancel does not persist the draft. Reopening reloads the saved values.
- Preserved the pure-white printed-page default, native Quran page assets/text, V13, reading progress, and bookmarks. No APK or emulator.
- Exact-main verification requested by this commit; result pending.

## 2026-12-28 — Mushaf viewport comparison corrections
- Applied the supplied page-531 comparison as a layout-only correction: removed nested default-stage page insets, tightened the native reader header and footer, and reduced footer spacing while preserving the green surah identity and all page metadata.
- Kept the native QVP printed-page rendering and verse geometry intact; no Quran text, page assets, or V13 content changed.
- Fixed a Daily Plan effect key that referenced an out-of-scope `presentation` value; it now keys only off `selectedWorkspace`, which is in scope and resets groups when entering View.
- Exact-main verification is required after these changes. No APK or emulator.

## 2026-12-28 — [verify] Mushaf magnify-mode correction
- Fixed the native QVP host calling `zoomToStep(1)` while presentation stages requested `MAGNIFY`. QVP's step command changes the zoom state back to `STEPPED`, so the expanded page could reflow instead of remaining the original printed page under native magnification.
- The host now skips step commands while `MAGNIFY` is active and retains normal step selection in the other zoom modes.
- This fixes the source-level mode conflict; it does not establish that the 70% viewport issue is solved. Actual page-area utilization remains pending device review. No APK or emulator.

## 2026-12-28 — V13 and Mushaf review APK Build 41
- Closed the V13-only source baseline at revision 16 and documented the future JSON update contract: fixed dataset identity, monotonically increasing revision, immutable canonical IDs, matrix integrity, review/diff/approval, and restart persistence.
- Removed the final obsolete version-specific assertion from the encyclopedia codec test; the test now verifies V13's independent IDs only.
- Exact-main verification run `52277090700` passed unit tests, Android-test compilation, Kotlin compilation, and lint.
- Updated the APK workflow naming and built signed Debug APK `Azkar_v13.0.0_build41_debug.apk` from main; run `52278536291` passed package, version, and signature verification.
- Application ID: `ai.bfb.azkar.debug`; signing certificate SHA-256: `57fd77f3d60faa95c362668b89c83cfe80a4ffd32f9f68edcf731d5b2064ce3c`.
- APK SHA-256: `a62e4c5ab461cf2a1f0ed9fa1d57915fa2b292cda44a4655459894af1776a066`; size: 35,856,177 bytes.
- Quran reader candidate includes Normal/Expand/Focus native page stages; the signed catalog and 604-page Madinah package are available. Physical-device viewport and gesture acceptance remains with the user.
- No emulator was run.

## 2026-12-28 — Final V13-only documentation cleanup
- Rewrote the V13 workspace contract around the sole active dataset and its JSON update process.
- Removed retired-version comparisons from all V13 batch notes; repository paths, active code, V13 source metadata, and current project docs no longer contain the retired version.
- Exact-main verification is requested by this commit. No APK or emulator.

## 2026-12-28 — V13-only encyclopedia baseline and update lifecycle
- Advanced the dataset metadata to revision 16 and removed obsolete lineage/merge references from the V13 JSON without changing record texts, source citations, count variants, memberships, or editorial states.
- Made V13 the only bundled/runtime encyclopedia and removed the retired source, schema, validator, workflow, and import-test files.
- Changed imported record IDs to the independent `encyclopedia-v13-###` namespace; no old-ID migration is required.
- Added a one-time clean-baseline reset for stored encyclopedia package snapshots. It does not touch unrelated app data; V11 draft packages may remain.
- Kept the existing in-app JSON file picker, matrix importer, draft staging, record review, diff, and approval workflow.
- Fixed startup installation so a user-selected V13 revision remains current after app restart instead of being silently replaced by the bundled seed.
- Added regression coverage for the clean baseline and user-selected update persistence.
- Exact-main verification of these changes is pending. No APK or emulator.

## 2026-12-28 — Inline counters for expanded Daily Plan groups
- Added per-adhkar achieved counts and direct plus/minus controls inside expanded group previews.
- Mutations use the existing daily progress store, date, and group context, then refresh the dashboard.
- Group creation verifies persisted membership by reading it back and rolls back a newly created group if saving the related plan rules fails.
- A previous exact-main verification passed on workflow run `52270044378`; the latest V13-only cleanup changes still need a fresh verification.
- No APK or emulator.

## 2026-12-28 — V13 full visibility and prayer collection
- Restored every source-defined subgroup membership in the reader, landing counts, navigation, filters, reorder, and batch selection.
- Consolidated the prayer presentation into «أذكار وأدعية الصلاة»: 24 unique adhkar across six runtime subgroups.
- Runtime totals: 439 canonical records, 649 placements, 27 parent groups, and 108 subgroup IDs. Source totals remain 452 master records, 439 canonical records, 29 parent groups, and 651 membership references.
- No V13 source text or editorial status was changed.

## 2026-12-28 — Quran Reader source updates
- Kept the last readable native page visible while the next page and optional letter layer load.
- Added an explicit persisted Pages/Text mode; Pages is the default and no longer falls through to text cards during loading.
- Added native QVP magnification for expanded/focus stages and guarded deferred zoom against stale page requests.
- Actual viewport fit and gesture behavior still require physical-device validation. No APK or emulator.

## 2026-12-28 — Daily Plan and Mushaf usability corrections
- Daily Plan: returning to the View workspace now resets adhkar group expansion so every group starts collapsed.
- Daily Plan: all adhkar previews now sit inside one parent group card; members have no separate cards or navigation links. The single group action opens the complete group using its canonical, deduplicated membership.
- Mushaf: the tablet study split is shown only when a verified text package exists and the pane is actually active; otherwise the page uses the full viewport and study details fall back to a dialog.
- Mushaf: Back now unwinds selection, focus, and presentation stages before leaving the reader; explicit exit controls restore the normal reader.
- No encyclopedia V13 content, taxonomy, or memberships were changed. No APK or emulator run was requested or started.

- Follow-up: dialog dismissal now restores all draft controls from committed settings, and opening the dialog synchronizes every field including 3D depth.
- Corrected the alternate native QVP page-surface branch to use the page-card 3D preference; the text-card preference is no longer incorrectly applied to a printed Mushaf page.
- Exact-main verification for this follow-up is running; APK and emulator remain intentionally disabled.

- Completed renderer separation: the text-card 3D preference now decorates the text-reader surface, while both native printed-page surfaces use the page-card 3D preference.
- Exact-main verification for all settings fixes is queued; no APK/emulator.

## 2026-12-28 — Daily Plan adhkar counters and stable group ordering
- Corrected group completion calculations to use active counts, not cumulative totals.
- Exposed per-group and per-dhikr cumulative repetition totals in the Daily Plan view and expanded group reader.
- Added a one-tap «إكمال الهدف» action for targets of 100 or more, applying the target through the existing date/context ledger.
- Added a confirmed group reset that clears only active counts for the selected group context and preserves cumulative totals.
- Stabilized member order and sequence numbering against visibility filtering by deriving them from complete section membership.
- Long titles no longer occupy the compact card header; full dhikr text is unchanged.
- Added unit tests for the large-target threshold and long-title header policy. CI/device verification pending. No APK or emulator.
## 2026-12-28 — Overall Daily Plan adhkar counter
- Added a prominent total counter for all adhkar repetitions on the selected plan date, in addition to per-dhikr and per-group cumulative values.
- The aggregate sums the unscoped and independent group-context cumulative ledgers and uses a Long total to avoid integer overflow. It is preserved when active group counters are reset.
- Added a unit test for aggregation across multiple independent contexts. No APK or emulator.

## 2026-12-28 — Unify personal adhkar and group management
- Removed the second personal-dhikr creation dialog from the group editor. New personal adhkar are authored only in the personal library manager; group editing selects existing library records and V13 references.
- Added a delete action for personal adhkar that moves records into the existing 30-day trash, keeps the record available for restoration, and hides trashed IDs from the active library and group-member picker.
- Kept group creation, editing, deletion, and ordering in the same Settings → Groups destination. Canonical group IDs and V13 source memberships remain unchanged.
- V13 content and daily-plan progress/history were not modified. Exact-main verification pending; no APK/emulator.

## 2026-12-28 — Daily Plan links managed groups only
- Removed the ability to create a new adhkar group from the Daily Plan editor.
- Daily Plan now requires an existing saved group from the unified manager, previews its canonical membership read-only, and creates plan links by that exact group ID.
- Partial or unavailable group membership is rejected. Daily Plan no longer creates, edits, or deletes group definitions.
- Exact-main verification pending; no APK or emulator.


## 2026-12-28 — Daily Plan annual multi-date scheduling
- Confirmed the single group-management owner remains Settings → Groups / Adhkar Management; Daily Plan links saved groups and owns schedule settings only.
- Added annual schedules with multiple selected month/day dates, including leap-day behavior. Existing single-date YEARLY records remain readable.
- Added domain tests and a persisted JSON round-trip regression test. Exact-main CI pending; no APK or emulator.


## 2026-12-28 — Exact-main verification and authorized APK gate
- The Daily Plan group-management ownership and annual multi-date recurrence implementation are ready for exact-main verification.
- Run the Kotlin/unit-test, Android-test compilation, Kotlin compilation, and lint gates before packaging the authorized stable-signed Debug APK.
- Emulator execution remains disabled.

- Daily Plan linked-group rendering now reads the current saved group name and ordered member IDs from the central manager. Membership edits immediately affect the plan reader, counters, and reset scope without rewriting plan rules; empty/deleted groups no longer keep displaying stale members.

## 2026-12-29 — Daily Plan daily and lifetime totals
- Added separate selected-date and all-time cumulative Adhkar repetition totals.
- Added achieved / target sums for the selected date and across archived history plus the current live day.
- Lifetime repetition totals aggregate the saved date ledgers and exclude future-dated entries. Lifetime achieved/target totals read immutable archives and add the current operational day once.
- Added Android regression tests for date-ledger aggregation and achieved/target totals. CI/device verification pending. No APK or emulator.
- Push workflow runs `52454259957` and `52454259966` were skipped by workflow conditions; no automated tests, Android compilation, lint, or APK build ran for this commit.

## 2026-12-29 — Focus-mode Adhkar audit and counter correction
- Audited the inline focused reader and the separate full-screen focus session. The previous ripple fix covered only the inline reader; the full-screen dialog had an independent counter click handler.
- Removed the default pressed/ripple overlay from the full-screen counter, retained its accessible button role, disabled increment after target completion, and improved foreground contrast against the accent fill.
- Made long focus text vertically scrollable, capped the reading column for tablet readability, honored the saved adhkar font and accessibility scale, and expanded the ripple-free tap target to the full circular counter.
- Renamed the session metric to «إجمالي التسبيحات» to match its successful-increment semantics.
- Added confirmed current-adhkar counter reset without erasing cumulative totals or session history, and added validated in-focus target editing that preserves the achieved count.
- The target field accepts Arabic-Indic, Persian, and Western digits.
- Improved the focus header with dhikr title and session position; completed the footer with navigation bounds, progress, reset, target edit, finish, and temporary hide controls.
- Reviewed session progress persistence, previous/next placement persistence, dismiss/resume behavior, and finish-to-history behavior without changing their storage contract.
- Exact-main build/tests/lint and device visual verification remain pending. No APK/emulator.


## 2026-12-29 — Mushaf focus-stage viewport width
- Corrected the distinction between Expand and Focus: Focus now calculates the native QVP scale needed to use the available page viewport width, rather than reusing Expand's fit scale.
- Uses QVP's native `viewZoomAbout` and `viewClamp`; it keeps the printed page artwork intact, clamps the page to avoid blank edge strips, reapplies the target after viewport resizing, and restores the fitted view when leaving Focus.
- No Quran text/source, page assets, navigation, selection, bookmarks, or Daily Plan data changed.
- Exact-main verification run `52455846383` was queued at handoff. No APK, emulator, or physical-device validation was run.


## 2026-12-29 — Mushaf original/3D card presentation
- Corrected the global 3D-card switch so Juz/Hizb and page-number navigation tiles actually return to their flat/original presentation when 3D is disabled.
- Corrected the Juz tile so it follows the global 3D switch rather than the Surah-card-only switch. The page-number and Surah tiles now consistently remove their raised surface, border, and elevation when their effective 3D setting is off.
- All navigation click actions remain active in both presentations.
- Source commit: `3262bbc1b78173767d89a0ff19fcc23883a4179a`. Exact-main verification is pending; no APK/emulator/device acceptance.


## 2026-12-29 — Adhkar group and reading-card header refinement
- Kept group identity and member count in the screen toolbar only; the progress summary no longer repeats the title, subtitle, or member-count tile.
- Simplified the summary to completed adhkar / total, completed repetitions / target, and a compact progress bar.
- Removed its duplicate focus-mode button; the toolbar remains the single focus-mode control.
- Standardized each adhkar card header across phone/tablet widths, removed the repeated category label, and retained the dhikr title, sequence, completion status, favorite/edit/tools, and reorder actions.
- Source commits: `cd22d7e4d64cb73c085f2682a631a3da29231874`, `8602165518db2a823ef74dbc11a8f811844d947e`, `142d27fa8736ec92fae6e9a21bdc71783ad96c09`.
- Verification pending; no APK or emulator.


## 2026-12-29 — Daily Plan header deduplication follow-up
- Removed the repeated category/group label from the dedicated Daily Plan adhkar card header; the sequence marker and dhikr title remain.
- Removed the duplicate edit command from the overflow menu. The direct edit icon remains the only edit entry point; notes and trash remain in the overflow menu.
- Exact-main verification and phone/MatePad visual review remain pending. No APK or emulator.


## 2026-12-29 — Adhkar Cover Mode
- Added a separate immersive Cover Mode for Adhkar reading: hides group/app chrome and bottom navigation, uses the full viewport, and offers a dedicated exit control plus Back handling.
- Kept Cover Mode separate from Focus Mode and Quran immersive mode; existing adhkar counters and persistence remain unchanged.
- Focus/Cover transitions explicitly switch modes to prevent overlapping presentation states.
- Verification pending: exact-main compilation, tests, lint, and device review. No APK/emulator.


## 2026-12-29 — Adhkar staged zoom navigation
- Replaced accidental tap-to-hide/show behavior on the adhkar reading list with staged two-finger pinch navigation: Normal → Cover → Focus on zoom-out, and Focus → Cover → Normal on zoom-in.
- Each pinch gesture advances at most one stage. Empty-space taps no longer change presentation mode; ordinary one-finger scrolling and counter controls are preserved.
- Source commit: `7b5477e4d4ec64dcd3bbbd49099e7226b2d14626`.
- Verification pending; no APK/emulator/device validation.

- Follow-up: retained the existing Daily Plan session tap-to-reveal behavior; staged pinch transitions apply to ordinary adhkar group reading.


## 2026-12-29 — Unified group recovery and counter reset
- Consolidated visible group recovery into one `استرجاع المخفي` action; removed competing group-header undo/long-press and history shortcuts, including the drawer shortcut.
- Added confirmed `تصفير العدادات` for the current collection/group. It resets counters only, retaining targets, content, order, and hidden state; cumulative/lifetime totals remain unchanged.
- Daily Plan and prayer sessions are excluded from this group reset action.
- Commits: `e81c0e4e2b85e5c8a95084fc4bda3b1ea0a3df27`, `ac453194da1fb9718c257948a648ea1d9733766f`.
- Build/tests/device verification pending; no APK/emulator.

- Follow-up code commit: `96b274f4406eb847d7b0b244b1e543e23cbede0e` (reset handler ordering cleanup).

- Final follow-up: removed snackbar undo for hide-only actions so hidden content is restored through the single group recovery control; counter-completion undo remains a separate rollback of the counter action. Latest source commit: `efea31149b8587541058da3530b6f5ea8facc7a3`.


## 2026-12-29
- Replaced repeated completion snackbar undo prompts with one persistent undo control: tap = undo one completion; long press = undo all available completion steps.
- Kept the existing completion undo stack and its visibility/counter rollback behavior.
- Source commit: `7ef070b0006cd7a2a9699c8f70d5296a65890e56`.


## 2026-12-29 — Unified appearance cleanup
- Retired persisted legacy theme and custom color selections; legacy values no longer select or override the active palette.
- Removed per-card accent/surface override persistence and old saved accent palette storage.
- Kept typography, layout, image selection, accessibility and semantic Quran/status colors separate from the app-wide palette.
- Fixed the AppearanceSheet parameter contract identified by CI.


## 2026-12-29 — Appearance system cleanup and card typography
- Deleted legacy theme/color settings from the domain model, including independent Home and per-card color overrides.
- Removed `AppSettings.themeId`; global light/dark mode and the canonical palette now drive app-wide colors.
- Legacy stored color keys are retired on save without affecting unrelated user preferences.
- Arabic adhkar card text now uses a readable high-contrast body color with restrained, contrast-safe gold emphasis for divine-name occurrences and separate metadata/reference roles.
- Restored the missing font-scale callback in AppearanceSheet.

- Widgets now inherit the app-wide light/dark palette; their independent theme selector has been removed. Quran navigation cards now use canonical app colors while Mushaf paper and Tajweed/selection colors remain semantic.


## 2026-12-29 — In-card semantic text palette
- Reconnected the existing `adhkarText` token to the established multi-tone Arabic reading surface shared by ordinary and Daily Plan cards.
- Enforced contrast-safe foreground colors for body text, divine-name emphasis, basmala, reference labels and muted leading text.
\n\n## 2026-12-29 — Build compatibility fix\n- Restored `HomeThemeMode` as a legacy compatibility enum after CI found unresolved references in `MainActivity` and the settings repository. Active Home appearance remains bound to the global palette.\n
- [verify] Validate restored HomeThemeMode compatibility and unified palette integration on main; no APK or emulator.\n\n- Adhkar details: replaced the final hard-coded presentation warning color with the canonical palette accent. Preserved Quran-specific tajweed and reading semantics.\n

- 2026-12-29: Daily Plan adhkar recurrence end date is optional. Empty means no end date; a supplied date is validated against the start date. Group linking and selection flow remains unchanged.


## 2026-12-29 — Align design-token tests with the unified palette
- Replaced obsolete tests that referenced removed `palettes` and `darkPalettes` collections and legacy per-theme identities.
- Tests now cover canonical palette parity for every legacy theme ID in light/dark modes, font-scale bounds, semantic foreground/success roles, and current matte-gold relief tokens.
- Source commit: `6b46bd0fda2bc94b7d4c49d1cb117b1051043eb5`.
- Exact-main verification pending; no APK/emulator.


## 2026-12-29 — Correct Daily Plan source round-trip test for V13
- Fixed the stale test expectation from `v12_morning` to `v13_morning` in the save/reload test for the unified user-group controller.
- This aligns the assertion with the V13-only source fixture; no runtime content was changed.
- Fix commit: `873db7fe74653faaa1dd6264581e69c8705d67b8`.
- Exact-main verification pending; no APK/emulator.


## 2026-12-29 — Daily Plan adhkar save/edit correctness
- Fixed recurrence-kind transitions during edit: routine → one-time now migrates into scheduled rules, and scheduled one-time → recurring migrates into routine rules.
- Preserved the edited item's ID, completion count and enabled state, as well as all sibling items in the original rule.
- Added instrumentation tests for both transitions and aligned the group-controller test fixture and validation wording with V13.
- Confirmed required/optional editor fields and the create-group rollback path; exact-main verification pending. No APK/emulator.

## 2026-12-29 — Restore Daily Plan large-target «إتمام» action
- Restored the missing one-tap «إتمام» action in Daily Plan reading-session cards; existing expanded-dashboard member cards retain their action.
- The button appears for targets ≥100 while achieved is below target, and sets achieved directly to target using the existing date/context ledger.
- Preserved session completion, undo, completion-behavior, and cumulative progress handling.
- Fixed missing imports for RoutineTemplateRule and ScheduledPlanRule exposed by the previous exact-main CI run.
- Source commits: 50ac73fd47fa9c5b9a81e37b3457efa7ace9a78a, 8f31ea8d62a61e87d9faccec87c085fbe2032134, 364a5e007f9ffc16066220725d32a548875fd9bd.
- Verification pending; no APK or emulator.


## 2026-12-30 — Widget Factory Hijri calendar
- Added a full Saturday-first Hijri month grid to the widget canvas calendar element, reusing the canonical Islamic calendar engine and its per-widget adjustment setting.
- Added current-day, Friday, and Islamic-event visual emphasis plus the current event label where applicable.


## 2026-12-30 — Home dashboard uses the unified theme palette
- Routed the selected theme's secondary and tertiary colors into the existing Home dashboard and replaced the prayer hero's fixed emerald/gold colors with palette-driven roles.
- Added contrast resolution for prayer hero text, progress, and accent details over the active gradient.
- Added separate header shortcuts for notifications (linked to the existing Prayer settings section) and general settings; no duplicate notification settings screen was created.
- Preserved existing live data sources and the five-destination bottom navigation. Verification pending; no APK or emulator.


## 2026-12-30 — Widget rotation control
- Activated the periodic-content toggle: rotating adhkar now advances by its configured interval only when enabled; disabling it pins the first item.
- Added deterministic unit coverage for empty, frozen, interval-boundary, and maximum-interval cases.


## 2026-12-30 — Isolate legacy and V1 paths
- Removed the inactive null-backed legacy custom-background branch from root palette composition; glass opacity now composites only over the active selected theme.
- Added an explicit legacy/V1 boundary document: archived V1 UI and tests stay outside active source sets; historical migration readers remain isolated to protect user data and are not valid V2 authoring paths.
- No migration data, historical records, V13 content, or V2 behavior was deleted.


## 2026-12-30 — Continue canonical palette unification
- Routed Material 3 secondary and tertiary color roles through the selected theme and its saved per-variant overrides; added contrast resolution for both roles.
- Reused the root-resolved palette on the Home dashboard, eliminating its parallel theme-resolution call.
- Added regression coverage for the Emerald preset's secondary/tertiary roles and customized role overrides. Semantic Quran and status colors remain intentionally independent.


## 2026-12-30 — Align widgets with the selected app theme
- Launcher widgets now inherit the selected app theme and saved light/dark color overrides instead of always rendering Obsidian Halo.
- Widget Canvas backgrounds and template previews now receive the same palette as the app; Widget Studio previews use the root-resolved palette.
- Explicit per-widget custom color overrides remain supported and are not overwritten by global theme changes.

- Removed the renderer's implicit Obsidian fallback; widget Canvas rendering now requires the caller to provide the selected resolved palette explicitly.


## 2026-12-30 — Widget Factory bundled font support
- Connected Widget Studio and launcher widgets to the same existing offline font assets through the central AzkarFonts loader.
- Added Amiri Quran, IBM Plex Arabic, Noto Naskh Arabic, Noto Kufi Arabic and Readex Pro for Arabic, plus Readex Pro and IBM Plex for Latin.
- Glance widgets rasterize bundled-font text with Android StaticLayout/TextPaint and display it as bounded bitmap images; system font choices remain native Glance text and short action glyphs remain native for interaction.
- No second font asset collection was added. Verification pending; no APK or emulator.

- Fixed bundled-font sizing for Hijri month-grid weekday/day cells so rasterized labels respect each cell's 1/7 widget width.


## 2026-12-30 — Fix widget theme preview initialization order
- Moved the preview palette calculation below the selected widget config state, preventing an initialization-order reference to `config` before declaration.
- Kept the default app-theme inheritance behavior and independent palette option unchanged. Exact-main CI pending; no APK or emulator.

- Replaced hardcoded dark/light gradient colors in the shared geometric canvas with the active caller's background and surface colors; updated Prayer, Quran reader, and appointments call sites.

- Removed fixed Obsidian/Aurora resolver shortcuts from `AzkarVisualTokens`; remaining palette helpers require an explicit theme identity or an already-resolved palette.


## 2026-12-30 — Unified theme palette audit closed
- Removed implicit fixed-theme palette shortcuts and routed shared screen gradients through active palette roles.
- Widget theme inheritance remains default-on and can be disabled per widget.
- Audited active app Kotlin sources; no stale references to removed palette helpers remain. Android Verification and Release Candidate run `52694761691` passed (unit tests, Android test compilation, Kotlin compilation, lint). No APK or emulator.

- Completed the remaining color-literal classification: semantic statuses, Quran reading/annotation colors, explicit bubble-effect palettes, image readability scrims, and color-picker control colors remain intentionally local rather than becoming alternate global theme sources.


## 2026-12-30 — إغلاق تدقيق استوديو المظهر والثيمات
- معاينة محرر الألوان أصبحت تستخدم نفس `AzkarVisualTokens.paletteFor` مع قيم المسودة الحالية؛ المعاينة تتحدث قبل الحفظ ولا تنشئ مصدر ألوان موازيًا.
- زر استعادة الألوان يعيد الوضع الحالي (فاتح أو داكن) فقط، ويحافظ على تخصيص الوضع الآخر للثيم نفسه.
- أُضيف اختبار يثبت تقاعد مفاتيح HEX القديمة عند حفظ الإعدادات الموحدة مع الحفاظ على الإعدادات الأخرى مثل الهدف العام.
- تظل ألوان المصحف/التجويد والتنبيهات الوظيفية وتخصيصات مظهر الفقاعات إعدادات دلالية أو محلية منفصلة، وليست مصدرًا بديلًا لألوان واجهات التطبيق.
- تحقق Android CI مطلوب لهذا التغيير؛ لا APK ولا تشغيل محاكي ضمن هذه المرحلة.

- بوابة التحقق لهذه الدفعة موسومة `[verify]` لتشغيل اختبارات Kotlin وAndroid compilation وlint دون بناء APK أو تشغيل محاكي.

- إصلاح خطأ ترجمة اختبار تقاعد مفاتيح الألوان القديمة: استخدام `org.junit.Assert.assertFalse` المؤهل صراحةً. لا تغيير في سلوك التطبيق.


## 2026-12-30 — Home dashboard review
- Audited the existing HomeDashboardScreen against the latest Deep Obsidian Matte decision.
- Preserved one live Daily Plan card and one Quran resume card; duplicate daily-wird and last-read cards remain removed.
- Confirmed shared palette and Home Studio integration. Exact-main CI passed (run 52725313960); device visual acceptance remains open. No APK/emulator.


## 2026-12-30 — Home dashboard regression coverage
- Added a stable Compose test tag and instrumentation assertions for the Home dashboard root and its main sections.
- No new screen or route; visual/device acceptance remains pending. No APK/emulator.

## 2026-12-30 — Group recovery controls consistency
- Kept restore-hidden and reset-counter actions in the opened group header for primary, subgroup, and user-created groups; no actions are shown on the main collection list.
- Removed the duplicate action strip from Daily Plan sessions and excluded Daily Plan/Prayer sessions from group-management actions.
- Added a Compose regression test for the group header controls. Verification pending; no APK/emulator.


## 2026-12-30 — Daily Plan adhkar save regression tests
- Added unit tests for canonical group/subgroup membership resolution and duplicate suppression.
- Added an Android Compose regression test that presses the actual adhkar editor Save button, persists a scheduled rule through the V2 authoring repository, then reloads and asserts the saved rule, selected dhikr, group context, schedule time, and recurrence.
- Full instrumentation execution and APK workflow remain pending; no APK artifact is claimed yet.


## 2026-12-30 — Deterministic weather forecast point selection
- Fixed a wall-clock race in the MET Norway parser: current forecast selection now receives an explicit reference timestamp. Cached snapshots still resolve against current time, while tests use a stable fixture time.
- The earlier quality report exposed one weather assertion mismatch (20.0°C expected, 20.5°C selected). This fix addresses the underlying time-source inconsistency; latest-main CI is pending.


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


## 2026-12-30 — Widget Factory legacy editor cleanup and paused Build 48
- Removed the obsolete legacy element-list/preset/reorder editor from Widget Studio. It edited the deprecated `elements` list while the active canvas renderer reads `canvasElements`, so it was a misleading parallel control surface.
- Kept the legacy configuration fields, JSON reader, deterministic `toCanvasComposition()` migration, and defensive renderer fallback. These are still required to read and preserve installed users' old widget settings; they are not a second registered widget provider.
- Reviewed the other fixes queued behind the cancelled Build 48: V13 Daily Plan group creation/linking and canonical membership validation, group-snapshot refresh after mutations, MET Norway weather/cache, group-header restore/reset controls, canonical theme propagation, and the approved Home dashboard are already present on `main`.
- Build 48 remains paused by user instruction. No APK, signing, or emulator job is authorized until Widget Factory acceptance is complete.


## 2026-12-30 — Exact-main verification after Widget Factory cleanup
- Verified exact `main` revision with GitHub Actions run `52838477245`: unit tests, Android test compilation, Kotlin debug/release compilation, and lint all passed.
- Android instrumentation was compiled but not executed; no emulator/device launcher acceptance was performed.
- Build 48/APK remains paused by user instruction. No APK, signing, or emulator job was run.


## 13.0.0 — 2026-12-31 follow-up
- Fixed V13 Home shortcut routing by preserving top-level collection identity independently from section IDs.
- Extended completed-list reset handling to saved groups through canonical group membership and added collection-routing regression tests.
- Follow-up work remains open for Daily Plan group linking, complete Widget Studio settings, multi-group adhkar cards, and group re-entry behavior. Build 48 is not the acceptance build for these follow-up fixes.


## 13.0.0 — 2026-12-31 hidden-content restoration correction
- Fixed collection membership resolution to include hidden and dismissed adhkar, allowing restore/reset actions and completed-list reset detection to operate on the full group instead of an already-filtered visible subset.
- Exact-main verification is pending; no APK or emulator.


## 13.0.0 — 2026-12-31 Daily Plan schedule readback guard
- Daily Plan group-link saves now verify the persisted one-time date or recurring active range and recurrence pattern after reloading storage.
- Added instrumentation coverage for one-time and weekly links with group identity, selected placement/time, and initial progress state.
- Broader group edit/reopen/progress acceptance remains open. No APK or emulator.


## 13.0.0 — 2026-12-31 widget group overlap correction
- Widget adhkar counter cards now suppress duplicate canonical adhkar when selected saved groups overlap, while preserving each unique dhikr's own counter.
- Added regression coverage for overlap and legacy blank identities. No APK/emulator.


## 13.0.0 — 2026-12-31 Daily Plan saved-group reopen
- Daily Plan edit now retains the linked saved-group identity and refreshes selected members from the unified group manager on reopen.
- Added Compose instrumentation coverage for group membership edits and the reopened plan editor. No APK/emulator.


## 13.0.0 — 2026-12-31 Widget Studio typography
- Added per-element Arabic and Latin font controls in Widget Studio, with a reset to inherit widget-wide font choices.
- No APK or emulator.


## 13.0.0 — 2026-12-31 Daily Plan group edit preservation
- Reopened plan rows retain their saved-group identity and progress context. Single-item edits remain scoped to the selected row when the canonical group's membership changes.
- Multi-member sessions refresh from the canonical manager and validate the complete group. No APK/emulator.


### Fixed — Widget Factory independent counter cards (2026-12-31)
- Each canvas counter now renders only its own selected adhkar placements.
- Deduplication remains card-local, preserving independent counter state across separate cards.
- Legacy single-counter configurations retain their fallback without leaking it into additional unconfigured cards.
- Added domain regression coverage; exact-main CI pending. No APK built.


### Fixed — independent Widget Factory counter cards (2026-12-31)
- Counter cards no longer reuse the first card's selected adhkar list.
- Each card resolves and deduplicates its own placements, preserving separate counter state.
- Added resolver unit tests and persistence instrumentation coverage for multiple cards.
- Exact-main verification pending; no APK built.

### Added — native Widget Studio launcher pin request (2026-12-31)
- Widget Studio can request that the Android launcher pin a new Azkar widget instance.
- Unsupported launchers retain the manual add-widget instructions; no second provider or configuration path was added.
- Exact-main verification pending. No APK built.


### Changed — Widget Studio launcher-action cleanup (2026-12-31)
- Removed the duplicate pin action from the onboarding card while retaining the single instance-settings pin action and manual launcher guidance.
- The preceding renderer/pin commit passed unit tests, Android test compilation, Kotlin compilation, and lint (run `52957131321`). The follow-up UI-only commit did not trigger CI; exact-head verification is pending. No APK or emulator.

## Unreleased — Emerald Sanctuary visual settings and semantic icon integration
- Recovered and inspected the full user-supplied ZIP. Kept its incomplete duplicate settings store, fake download queue, and parallel widget preference channel out of production.
- Expanded the canonical semantic icon catalog to 23 IDs and added 11 missing vector resources; existing supplied vectors were reused without duplication.
- Updated the Appearance Studio to present eight primary themes as visual color cards, with an expandable view of all presets.
- Added live previews to the global icon-style selector and semantic icons to settings section navigation.
- Full settings hub replacement, lossless settings backup/migration, cleanup of superseded UI/assets, final verification, and update-compatible APK remain open.

## Unreleased — Settings control-center and theme picker redesign
- Replaced the horizontal settings tabs with a responsive semantic category grid.
- Redesigned the theme chooser as visual palette cards for the eight primary identities, with an expandable view of the complete preset library.
- Added live icon-style previews and semantic icons for settings categories.
- Kept the canonical settings repository and current settings actions connected while the full legacy-component and migration audit continues.
## 2026-12-31 — Build 49 candidate
- Incremented BUILD_NUMBER to 49 for the requested update-compatible Debug APK.
- Candidate includes the Emerald Sanctuary settings/theme/icon UI changes and the latest integrated Widget Factory, Daily Plan V2 group-linking, and Adhkar progress updates.
- APK packaging remains gated by successful verification and the existing installed-app-compatible signing certificate.


### Added — semantic icon coverage extension (2026-12-31)
- Expanded the canonical icon registry to 26 stable semantic IDs, adding Favorites, Tasbih, and Qibla with line, filled, and subtle-3D temporary artwork.
- Connected the new IDs to the existing home semantic-icon renderer and replaced a raw morning icon ID with its token constant.
- Updated catalog regression tests and the icon-pack index. Exact-head CI is pending; no APK built.

### Verification — 2027-01-01
- Re-run full Kotlin compilation, unit tests, Android test compilation, and lint against the current `main` head after the settings import fix and follow-app widget refresh integration.
- Widget refresh is requested only after successful settings persistence; independent widget themes remain opt-out and retain per-widget configuration.
- No APK is requested or produced by this verification commit.

## 2027-01-02 — Settings image-import regression test
- Corrected the 12-image import test expectation: with 12 existing images and 3 newer imports, the retained last 12 are the 9 newest existing images plus all 3 imports; no imported file is rejected.
- Production import policy was unchanged. The correction aligns the regression test with the existing `takeLast(limit)` behavior.
- CI verification requested on the resulting `main` commit; no APK built.


## Unreleased — Guard settings recovery against newer edits
- Closed a race where a failed settings save could begin reloading the durable snapshot, then overwrite a newer optimistic UI edit when that asynchronous reload completed.
- Recovery now rechecks the save generation after the suspendable repository read before changing either the visible settings snapshot or its error state.
- Added a regression test for current versus stale recovery generations. Existing repository ownership and persistence remain unchanged; no new store, APK, or emulator.


## 2027-01-02 — Settings and semantic navigation convergence
- Exact-main verification run 9475 passed on `3a011910529a084c6cb7b5e8900f136a751979ac`: unit tests, Android test compilation, Kotlin compilation, and lint; no APK was built.
- Post-save callbacks and widget refresh now run only for the latest successful settings generation; a latest failed save refreshes widgets after durable-state recovery.
- Bottom navigation now resolves all five destinations through the canonical semantic icon catalog and persisted global icon style; added the missing Home semantic token and three replaceable artwork variants.
- Archived stray root-level settings policy copies without changing the canonical Android source/test paths. Added a settings-to-UI/internal execution map.


## 2027-01-02 — Settings and icon connection
- Centralized semantic icon rendering through the existing resolver and applied the saved global icon style across settings sections, Appearance Studio, bottom navigation, prayer settings, and Quran reader controls.
- Added explicit mappings and unit coverage for all nine SettingsDialog sections; unknown keys fail closed.
- Kept generic utility affordances and legacy resources until a complete usage audit establishes that removal is safe.


## 2027-01-02 — Group picker stability
- Prevent duplicate canonical dhikr IDs from producing duplicate Compose LazyColumn keys in the unified group-member picker.
- Added a regression test for repeated V13 placement projections.
- Exact-main CI verification pending; no APK or emulator run.

- Connected additional secondary-screen entry icons (adhkar favorites, management center, encyclopedia search, prayer dashboard, widget studio) to the same semantic resolver and persisted global icon style.

## 2027-01-02 — Daily plan group linking and recurrence layout
- Fixed saved-group linking to resolve members from the unified personal library as well as the active V13 source, without duplicating canonical encyclopedia records.
- Require complete member resolution before linking a saved group; unavailable members now block an incomplete link instead of silently saving a partial group.
- Reworked recurrence choices (daily, once, weekly, monthly, yearly) into full-width vertical selectable rows.
- Added regression coverage for personal-library member resolution and V13 de-duplication.
