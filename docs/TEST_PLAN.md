# Azkar — Verification and Release Test Plan

**Current evidence boundary:** Main baseline `189c471dcf6932bc8c57a896dddc6657093b8651`. PR #113 exact-head CI #48773721147 passed on the main-equivalent app source. PR #122 earlier head `bad5657...` passed run #48780475211; latest head `3c34e83a528c26929487efa924899976632ca293` includes an explicit group-order API guard and is awaiting its own CI. PR #121 is documentation-only and awaiting CI. No APK or physical-device acceptance is claimed. Historical table entries below are coverage targets unless tied to an exact run.

**Status:** Active. Current CI runs unit tests, Kotlin compilation, Android test-source compilation, Lint, Quran source-package validation and Debug keystore verification. The PR APK job is skipped; instrumentation tests are compiled but not executed by `connectedAndroidTest`. This does not imply APK creation or device acceptance.  
**Target:** Android Native first; HarmonyOS receives a separate native verification plan when its app exists.

## 1. Automated unit tests

| Area | Required checks | Current source |
|---|---|---|
| Counter rules | Increment/decrement bounds, target changes preserve progress, lowered target does not erase completed count | `domain/CounterRulesTest.kt` |
| Repetition inheritance | Item > category > global precedence; reset restores inheritance; parent changes do not erase overrides | `domain/CounterRulesTest.kt` |
| Settings model | Defaults, 16 stable theme IDs, font scale bounds, positive repetition default | `domain/settings/AppSettingsTest.kt` |
| Content models | Unique IDs, placement references, count policies, invalid model rejection | `domain/content/ContentModelsTest.kt` |
| Content codec/validator | Round-trip, malformed JSON, unsupported schema, invalid field types and references | Content codec/validator tests |
| Content diff | Added/removed/modified/unchanged classification and stable fingerprint | Content diff tests |

## 2. Android instrumentation tests

| Area | Required checks | Current source |
|---|---|---|
| Settings persistence | Legacy key reads, typed round-trip, malformed enum fallback, unrelated keys remain unchanged | `data/settings/SharedPreferencesSettingsRepositoryTest.kt` |
| Counter progress persistence | Existing `progress_<placementId>` keys load, save isolation, duplicate IDs, negative stored values normalize to zero | `data/counter/SharedPreferencesCounterProgressRepositoryTest.kt` |
| Focus session persistence | Active session round-trip, clear isolation, invalid stored state is not restored | `data/session/SharedPreferencesFocusSessionRepositoryTest.kt` |
| Focus session model | Valid timestamp ordering and nonnegative increment count | `domain/session/FocusSessionStateTest.kt` |
| Content store | Atomic staging/current recovery, immutable revisions, draft-to-review, fingerprint-gated approval, rollback | Content store tests |
| Migration safety | Existing target/category/item overrides and counter progress survive settings/content updates | To be added |

All listed tests are authored or planned; none are represented as executed until a real test run is recorded.

## 3. Compose and interaction tests

- Home collection switching: morning, evening, after-prayer, general.
- Approved local package is used exclusively when present; bundled DRAFT appears only when there is no approved package.
- Repetition picker appears only for `USER_SELECTABLE` options; fixed/editorial-review-required options remain unavailable.
- Choosing a repetition option preserves the current completed count and survives process restart.
- Settings changes survive restart and do not mutate counter/content data.
- Statistics match persisted current progress and do not label it as historical/daily data.
- Focus Mode can start, resume after process recreation, navigate within its collection, preserve counter progress, temporarily hide, and finish.
- Keep-screen-on only activates while Focus Mode is visible and the setting is enabled.
- Content import/review/approval/rollback never overwrites user-owned progress.
- Folder/document-picker errors are surfaced without crashing the app.

## 4. Manual device validation

- Install Debug on a clean install and on top of an existing Debug install.
- Verify no crash on first launch, content management, appearance, settings, collections, and statistics.
- Verify progress survives force-stop/relaunch and app update.
- Verify Arabic shaping, diacritics, RTL layout, large text, touch targets, screen reader labels, and tablet layout.
- Verify offline behavior and absence of Google-dependent services in the selected offline mode.
- Test low storage, interrupted import, malformed/oversized JSON, and app process recreation.

## 5. Release and signing gate

- Build Debug and signed Release from the same final source commit.
- Verify package ID, versionCode/versionName, signing certificate continuity, and release install-over-update without uninstalling.
- Record workflow run URL, artifact names, APK sizes, and SHA-256 checksums.
- Never expose or commit keystore bytes, passwords, aliases, or tokens.
- Do not claim release readiness if signing continuity or install-over-update is unverified.

## 6. Exit criteria

1. All implementation stages included in the approved product scope are complete or explicitly documented as platform-limited.
2. Unit, instrumentation, Compose/UI, and migration tests pass.
3. No known blocker or data-loss regression remains.
4. Debug and signed Release builds succeed from the final commit.
5. Artifacts and checksums are recorded, with a tested update path.
6. Final user acceptance remains separate from engineering verification.

| Favorites | Add/remove persists across app recreation and does not mutate counters/settings/content | `data/user/SharedPreferencesFavoritesRepositoryTest.kt` |

| Personal notes | Save/trim/delete by stable placement ID; verify note does not mutate canonical content | `data/user/SharedPreferencesNotesRepositoryTest.kt` |

- Focus session history: finishing atomically archives a valid summary and clears active state; malformed history is safely ignored; daily/seven-day aggregation respects device timezone boundaries.

- Completion behavior: KEEP_VISIBLE retains the card; HIDE_WITH_UNDO hides until next local date and Undo restores visibility/count; ADVANCE_WITH_UNDO scrolls to the next item and Undo restores prior position/count.
- Completion Undo edge cases: timeout, dismiss, last item in collection, target change while snackbar is open, and app recreation after a hidden completion.

## 7. Widget and launcher validation

- Verify the widget reads the same approved content package and counter progress as the app.
- Verify widget increment/decrement and app counter stay synchronized; counts never become negative.
- Verify per-instance configuration is independent while instances for the same placement share canonical progress.
- Verify widget actions after process death and device reboot, including rapid repeated taps and stale placement IDs.
- Verify approved package precedence over bundled DRAFT and no private notes appear in widget content.
- Verify compact/standard/expanded layouts, launcher resizing, Arabic shaping/diacritics, RTL, contrast, font scaling, and accessibility labels on phone and tablet.
- Verify every visible widget control performs its documented action and opens the app at the matching item where applicable.

## 8. Independent widget content and prayer/calendar validation

- Add, edit, pin, reorder, and delete Quranic text, dhikr, and free-text items; verify app restart persistence.
- Verify Arabic body text (including diacritics and Quranic marks) is preserved byte-for-byte/string-for-string by the content model and storage codec.
- Verify optional source/reference metadata is retained and never represented as independently verified.
- Verify independent widget content is isolated from canonical dhikr packages, notes, favorites, counter progress, and focus sessions.
- Verify unreadable/corrupt library storage is surfaced safely and is never silently overwritten as an empty library.
- Verify each widget instance can select its own text item/layout/theme without changing another instance.
- Verify Arabic weekday labels remain Arabic when selected, including locale changes and week-boundary transitions.
- Verify prayer-time output against a documented calculation method, location, Asr method, timezone, and reference timetable; test DST/timezone changes and manual overrides.
- Verify location permission is requested only after explicit prayer-time feature activation; verify manual location/timetable mode without location permission.
- Verify optional Hijri date clearly identifies its convention and handles regional one-day differences without presenting it as universally definitive.


### Multi-instance dashboard and prayer/calendar additions
- Create two or more Android widget instances; configure different ordered elements, selected text, theme, and layout for each; restart the app and verify each instance retains its own settings.
- Change/delete one widget configuration and verify all other widget IDs remain unchanged.
- Verify compact/standard/expanded render at launcher-provided sizes and across phone/tablet launchers; verify resize callbacks do not lose configuration.
- Verify Arabic weekday independent of device locale, Gregorian date rollover at local midnight, Hijri date convention disclosure, and bounded manual day adjustment.
- Verify next-prayer calculation at each prayer boundary, exact prayer time, after Isha, before Fajr, across date rollover, and across timezone changes; ensure Sunrise is not counted as a salah.
- Verify manual schedule validation and source labels. Verify no location permission is requested until an explicit opt-in location feature is activated.
- Verify calculated prayer times only after the chosen provider/method/location has been integrated and cross-checked against a documented reference timetable; test Asr method and high-latitude rule.
- Current added unit/instrumentation test sources are authored but NOT executed. These checks remain release-gate items.


- Test WorkManager refresh scheduling, process recreation, Doze/battery restrictions, and verify countdown staleness is bounded only on a best-effort basis; do not promise exact minute ticks.


- Verify Follow App theme changes after app theme/appearance changes; test all 16 dashboard palette mappings for contrast. Verify Arabic digit and 12/24-hour settings, seconds toggle, and Hijri adjustment bounds.\n- Delete one launcher widget, open Studio, and verify only its stale config is pruned; corrupt a config record and verify Studio surfaces the error without overwriting it.\n- Verify WorkManager's best-effort refresh across process death, reboot, Doze, battery saver, and launcher restarts; record actual countdown staleness rather than assuming 15-minute execution.


## Additional test coverage authored — 2026-12-04
- [x] Multi-format exporter unit tests: Arabic preservation, JSON escaping, CSV quoting, formula-injection mitigation, HTML escaping, empty-selection rejection.
- [x] CSV importer unit tests: quoted commas/quotes, Arabic preservation, collection mapping, selectable repetition options, malformed quotes, duplicate IDs, DRAFT status.
- [x] Prayer calculation unit tests: chronological Cairo times, Hanafi Asr comparison, invalid coordinates, manual-method rejection.
- [x] Counter analytics unit tests: daily totals, zero days, decrement exclusion, current streak.
- [x] Custom group instrumentation tests: persistence, update, delete, and invalid members.
- [x] Trash instrumentation tests: restore, expiry, permanent hidden state.
- [x] Prayer dashboard repository instrumentation test for calculated coordinates and method.
- [x] Widget config instrumentation test includes linked counter placement ID.
- [ ] Execute all new tests on current HEAD; authored tests are not execution evidence.
- [ ] Add emulator instrumentation coverage for Glance actions, multi-widget instances, resize, process recreation, and prayer countdown freshness.
- [ ] Verify share chooser and SAF export/import on a physical Android tablet.
- [ ] Verify exported CSV opens correctly in Microsoft Excel and LibreOffice; test malicious formula-leading cells.
- [ ] Validate prayer results against a trusted local authority timetable over several dates and methods before recommending production reliance.


## Current-HEAD CI checkpoint — 2026-12-04
- Trigger current source validation: unit tests, Android lint, Debug APK, and signed Release APK. This run is a development validation checkpoint, not a final release until all device and remaining feature acceptance gates are closed.


## Intermediate CI result and fixes — 2026-12-04
- Run 47412895887 on commit 1de634b2e10aeae6871a82e97e65720b7b9c64cf failed at Kotlin compilation. The compiler reported unsupported Glance defaultWeight references and calls to a nonexistent Glance updateAll API; no tests or APK packaging completed.
- Replaced unsupported weight modifiers with supported padding and introduced updateAllAzkarWidgets(context) using GlanceAppWidgetManager.getGlanceIds(...), then updated the worker and Studio call sites. These fixes require a fresh CI run.


- Run 47413471143 reached Kotlin compilation but failed because GlanceAppWidgetManager.getGlanceIds expects the GlanceAppWidget provider class, not the receiver class. Updated the call to AzkarWidget::class.java. No tests or APK packaging completed in that run; a fresh validation is required.


## Unit-test failures found and fixes — 2026-12-04
- Run 47413932111 compiled the Kotlin source and executed 59 unit tests; 9 failed. Eight content JSON codec/validator failures were caused by Android's unimplemented org.json stubs on the plain JVM test classpath. Added the real org.json JVM dependency for unit tests.
- One PrayerDashboardDataTest fixture was not actually out of order (12:00 followed 11:45); changed it to 11:30 so the assertion tests the intended invariant.
- This run did not reach lint or APK packaging. Re-run the suite on current HEAD after these fixes and the subsequent JSON export change.



- [x] Qibla bearing unit tests for Cairo direction and normalized range.
- [x] Content integrity report unit test for unverified records, missing metadata, duplicate body groups, and placement linkage.
- [ ] Verify Qibla bearing against a trusted reference calculator and physical-device compass before enabling compass guidance.
- [ ] Verify every Sharesheet MIME type and note opt-in behavior on Android tablet.

## Premium widget appearance and composition checks — 2026-12-04
- [x] Unit source covers background opacity bounds and SOLID/GLASS/TRANSPARENT configuration choices.
- [x] Instrumentation source covers persistence of per-instance GLASS mode and custom opacity.
- [ ] On Samsung One UI and tablet launchers, verify translucent/transparent background alpha, legibility over varied wallpapers, and fallback when the host forces an opaque surface.
- [ ] Verify the six composition presets (Time & Date, Prayer Board, Full Daily Dashboard, Texts & Adhkar, Dhikr Counter, Prayer & Qibla), then edit element selection/order and confirm independent persistence per AppWidget ID.
- [ ] Verify compact/standard/expanded sizing and user-driven launcher resize on S25 Ultra and tablet. Do not assume the selected density exactly maps to a fixed launcher grid size.
- [ ] Confirm actual widget text size, typography, Arabic shaping, and touch target accessibility at each size.

## Batch selection and export acceptance
- [x] Source supports selecting individual adhkar, all/current collection, multiple built-in collections, and custom groups.
- [x] Source supports Android Sharesheet plus TXT, Markdown, JSON DRAFT package, CSV, and HTML export.
- [ ] Run share/export/import round trips with multi-group selections, long Arabic text and diacritics, references, virtues, repetition targets, and optional personal notes.
- [ ] Verify JSON export imports as DRAFT and never silently replaces the approved package.
- [ ] Verify CSV in Excel and LibreOffice, including BOM, formula-injection safety, quotes, commas, and newlines.



## Intermediate successful CI checkpoint
- Run 47414578430 on commit 023bedda7c99d23c8d44f23f4314d6fb3d0fbd6a: 59/59 JVM unit tests passed; Android lint reported 0 errors and 9 warnings; Debug APK and signed Release APK tasks completed successfully; release SHA-256 matched the workflow checksum artifact.
- This was build 5 / 0.2.0-dev and predates subsequent code changes. It does not validate current HEAD.
- Workflow has since been extended to run connected Android instrumentation tests on an API 35 emulator and verify Debug/Release APK signatures and release version metadata. These new steps have not yet been executed.


## Build 6 full validation request — 2026-12-04
- Validate current HEAD for version 0.3.0-dev / build 6: JVM unit tests, API 35 emulator instrumentation, Android lint, Debug and signed Release APK builds, apksigner verification, package/version metadata, and checksums.


## Quran and prayer gates added — 2026-12-04
- [x] Quran package manifest validation: Hafs/Uthmani, source/license, 114 surahs, 6,236 ayahs, SHA-256 format.
- [x] SHA-256 package-byte verification test, exact ayah text model, search-only normalization, and tajweed range bounds test.
- [x] Tafsir edition metadata validation for the four requested Arabic editions.
- [x] Prayer per-prayer correction bounds and calculation tests; persistence round-trip source for all five corrections.
- [ ] Run these new tests on current HEAD.
- [ ] Obtain and verify the official Tanzil text file, preserve its copyright notice, compute checksum from the exact downloaded bytes, and perform ayah-count/content integrity checks.
- [ ] Verify exact license and publisher for each chosen digital tafsir edition before downloading or redistributing it.
- [ ] Verify tajweed color ranges against a trusted licensed dataset; never derive color rules from heuristic character scanning.
- [ ] Cross-check prayer outputs against official local timetables in Zagazig, Cairo, Alexandria, and other latitudes; include DST and seasonal boundaries.



- [x] XLSX importer unit tests authored for shared-string Arabic cells, first-sheet relationship lookup, formula rejection, unsafe ZIP path rejection, and archive-size limit.
- [ ] Execute the XLSX importer tests on current HEAD and test real workbooks produced by Microsoft Excel and LibreOffice, including inline strings, rich text, blank rows, alternate first-sheet paths, and malformed ZIP/XML.


## Build 6 follow-up validation — XLSX and widget synchronization
- [x] Added first-sheet XLSX importer with bounded ZIP/XML parsing, shared/inline strings, Arabic text preservation, macro/formula rejection, path traversal rejection, and size/row/column/cell limits.
- [x] Added XLSX unit fixtures for Arabic shared strings, formula rejection, unsafe ZIP path, and archive size limit.
- [x] Linked counter widgets now request refresh across every installed instance after app counter changes and after a linked-widget action.
- [ ] Execute the new XLSX tests and latest widget sync changes on current HEAD; validate against real Excel and LibreOffice files.

## Cross-screen regression additions — 2026-12-06
- [ ] From Prayer screen, open schedule setup from both the unconfigured state and the edit action; confirm neither route opens Widget Studio.
- [ ] Save calculated prayer settings with each supported calculation method; verify invalid coordinates/time zone and unsupported polar date fail visibly without corrupting the previous saved schedule.
- [ ] Save manual prayer times; verify all six HH:mm values are required and chronological.
- [ ] Verify Asr method, high-latitude rule, minute adjustments and 24-hour preference survive closing/reopening the Prayer screen.
- [ ] Verify failed persistence remains visible in the setup dialog and leaves the previous saved schedule intact.
- [ ] Confirm global font family/scale on Content Management, Daily Plan, Settings, Appearance Studio and bottom navigation, as well as existing primary screens.
- [ ] Verify Home Cancel discards draft image imports and closes without persisting; Apply persists and renders the selected background.
- [ ] Execute full action regression on Android phone and tablet, RTL, landscape, large text and system permission states.
- These are pending test cases; none have been run. No build/CI/device validation.


## Versioned APK/ZIP and Huawei installation trust checks
- [ ] On an authorized manual run, verify APK versionName is `0.3.0-dev-debug` and versionCode matches BUILD_NUMBER; verify application ID is `ai.bfb.azkar.debug`.
- [ ] Verify APK filename and ZIP filename include the exact VERSION and BUILD_NUMBER values.
- [ ] Open the ZIP and verify it contains the exact APK, BUILD-INFO.txt, SHA256SUMS.txt, and SIGNATURE-INFO.txt; verify APK and ZIP SHA-256 values.
- [ ] Confirm certificate SHA-256 fingerprint matches the expected signing identity before installing over any existing installation.
- [ ] Capture Huawei warning's exact text, security app/engine, and date. Distinguish sideloading/untrusted-source warning from malware/PUA detection.
- [ ] Submit a stable publisher-signed production package through Huawei's official review/false-positive process where appropriate; do not attempt to override installer/security UI.
- [ ] Install/update on Huawei without uninstalling; confirm app data survives and launch is available after normal installation.
- Workflow changes are unexecuted; no build, artifact, or Huawei acceptance is claimed.


## Prayer setup, accuracy and alarm regression
- [ ] Select Cairo, Giza, Alexandria and another Egyptian city; confirm each fills the expected coordinates and Africa/Cairo timezone; edit coordinates manually and save/reload.
- [ ] Verify Egyptian General Authority, Umm al-Qura, MWL, North America, Karachi, standard/Hanafi Asr, and high-latitude options with independently verified reference dates.
- [ ] Compare Cairo/Giza calculated times with the current official Egyptian authority timetable for winter and summer dates; record per-prayer differences before any tuning.
- [ ] Confirm leap-year dates remain chronological and Egypt's DST offset is reflected in local times.
- [ ] Change prayer settings while automation is enabled; confirm old alarms are cancelled and new ones scheduled.
- [ ] Disable every prayer automation option; confirm all previously scheduled prayer alarms are cancelled.
- [ ] Enable all automation modes; confirm the pending alarm count stays within the rolling seven-day window and replenishes at local midnight without cancelling same-minute sibling alarms.
- [ ] Validate notification permission, exact-alarm permission fallback, DND permission, boot rescheduling, date change and timezone change on Samsung and Huawei.
- Tests were authored but not executed; no build/CI/device validation.

- [ ] Execute the Cairo 2026-12-06 source fixture against the Egyptian Survey Authority published reference at https://www.esa.gov.eg/praytimes.aspx; extend to Giza and seasonal dates.


## Home Studio illustrated icon regression
- [ ] Select each of the six icon families, including the new original illustrated pack, and confirm each Home destination uses the expected artwork.
- [ ] Inspect all twelve illustrated icons at compact and large scales in light/dark modes and RTL.
- [ ] Verify selected icon family persists after app restart and old stored family names still load.
- [ ] Confirm icon contrast and touch-target spacing on phone and tablet.
- New icon family model test authored but not run; no build/device validation.


## Daily Plan reminder/progress regression
- [ ] Change a dhikr target after adding it to the plan; verify task progress, completed count, and Home plan percentage all use the current target.
- [ ] Schedule two task reminders for the same minute and verify both notifications are delivered; verify the dedicated midnight refresh advances the today/tomorrow window.
- [ ] Deny notification permission and verify task notifications are suppressed while the independent midnight refresh remains scheduled.
- [ ] Verify after midnight and after reboot that the current/tomorrow reminder window is correct.
- Source fixes are committed; no build or device validation has been run.


## Qibla compass orientation regression
- [ ] Verify Qibla direction in portrait and all supported display rotations, including Huawei tablet landscape.
- [ ] Verify magnetic declination correction and calibration prompts under high/medium/unreliable sensor accuracy.
- [ ] Confirm unsupported-sensor fallback displays the numeric true-north bearing.
- No hardware/build validation has been run.

- [ ] Create multiple tasks with reminders at the same minute; verify each notification is visible independently and opens the plan.

- [ ] Tap a Daily Plan dhikr in a subgroup and one without a subgroup; confirm the exact card opens without timing-dependent delay.
- [ ] Repeat for a completed/hidden card; confirm only that card becomes visible and its counter/history remain unchanged.

- [ ] Change each selected card override and confirm the live preview reflects style, opacity, radius, padding, colors, text/icon scale, and text contrast before Apply.

- [ ] Toggle Home typography inheritance on/off and compare preview font family/scale with the actual Home dashboard.

- [ ] Open Daily Plan from Home and press Back; confirm direct return to Home.
- [ ] Open Daily Plan from Adhkar drawer and press Back; confirm return to the same Adhkar screen.
- [ ] Open Daily Plan from a notification and press Back; confirm return to Home.


## Prayer accountability — authored, not executed

- Pure domain tests: five distinct Fard records, twelve-rakah rawatib baseline, congregation counted as on-time, missed reason retained when make-up is marked, rawatib counters bounded to per-prayer requirements, 30-minute follow-up default and per-prayer override, and analytics excluding unrecorded slots.
- Persistence tests still required: day round-trip, independent dates, follow-up config round-trip, malformed JSON/schema rejection, preservation of unrelated SharedPreferences keys, and process-restart recovery.
- Scheduler tests still required: follow-up for future prayer, follow-up for a prayer that has already entered but whose delay remains pending, disabled prayer, per-prayer override, timezone/DST rollover, exact-alarm denied fallback, notification permission denied, and midnight rolling-window refresh.
- Compose tests still required: expand/collapse, status changes, missed reason selection, make-up toggle, rawatib counters, Witr/Qiyam counters, per-prayer follow-up settings, and all four analytics periods.
- No tests, build, CI, or device validation were executed for this source batch.

- Added Android persistence test source for daily snapshot round-trip, date isolation, follow-up configuration round-trip, malformed-record preservation, and unrelated preference-key isolation. These instrumentation tests are authored but have not been run.
- Added notification-action verification cases: each of the three actions writes only the selected Fard outcome for the selected local date; not-yet action does not increment missed counts; missed is explicitly selected in the panel and retains its structured reason; existing rawatib/night data remains intact; no free-text note is stored; malformed local storage must not crash the receiver.

- Widget tests added for accountability element persistence in per-instance configuration and catalog template mapping. Compose/Glance render and physical launcher refresh tests remain pending.

- Notification deep-link: body tap opens Prayer Dashboard and expands the accountability panel; Back returns to Home without leaving the panel forced open on later manual visits.
- Widget refresh: notification action enqueues one-time refresh and Glance renders the same saved local-date summary; launcher timing may be deferred by Android.

- Follow-up action `لم أصل بعد` records `NOT_YET`, does not increment missed counts, and remains excluded from finalized on-time percentages until the user updates the state.


## Offline Adhan audio — automated/manual verification status
- Source implementation: per-prayer local URI mapping, persisted read grants, foreground mediaPlayback service, audio focus, test-play/stop controls, and scheduler integration.
- [ ] Compile and run JVM tests on the current HEAD.
- [ ] Verify instrumentation and lint on the current HEAD.
- [ ] Select a distinct local recording for each prayer and verify persistence after process restart.
- [ ] Verify selected prayer only, disabled state, test-play, stop notification action, completion cleanup, and missing/revoked URI behavior.
- [ ] Verify audio-focus transient pause/resume, permanent loss, ducking, and overlap prevention.
- [ ] Verify alarm timing under exact/inexact scheduling, Doze, reboot, timezone/date changes, notification denial, and OEM battery restrictions.
- [ ] Test on Samsung S25 Ultra and Huawei MatePad; Android foreground service is not HarmonyOS-native support.
- [ ] Verify the user-selected recording is locally accessible and appropriately licensed; no default audio is bundled.


## Build 10 CI result — 2026-12-06
- [x] JVM unit tests: 151 passed, 0 failed.
- [x] Android instrumentation test source compilation.
- [ ] Emulator-backed instrumentation execution: skipped in push-triggered fast build; run via manual workflow dispatch.
- [x] Android lint: 0 errors (33 warnings remain; see `docs/BUILD_REVIEW_2026-12-06.md`).
- [x] Debug APK assembly.
- [x] APK application ID, versionCode 10, versionName 0.3.0-dev-debug, and signature verification.
- [x] Versioned APK ZIP, build manifest, APK SHA-256, and ZIP SHA-256 uploaded.
- [ ] Physical acceptance on Samsung S25 Ultra and Huawei MatePad; Adhan alarm/audio-focus/URI tests remain open.


## Recorded CI execution — Android Build #1325 (2026-12-06)
- Source commit: `24fcb2c7bf67748a2b81ea38a70761750b65c8c5`.
- JVM unit tests: 151 passed, 0 failed, 0 ignored.
- Android instrumentation test sources: compiled successfully.
- Emulator-backed instrumentation execution: skipped on the fast push build; not passed.
- Android lint: 0 errors, 33 non-blocking warnings.
- Debug APK assembly, package/version metadata check, APK signature verification, versioned ZIP, build manifest, and SHA-256 uploads: passed.
- Physical Samsung/Huawei acceptance: not performed.
- This run does not cover later source changes; eight commits after its source SHA through the audited checkpoint were documentation-only.
- Evidence: https://github.com/Mohammedazizhedia/Azkar/actions/runs/47672548672


## Import regression plan — 2026-12-06
- [ ] Run `:androidApp:testDebugUnitTest` including `AdhkarXlsxImporterTest` and `AdhkarCsvImporterTest`.
- [ ] Run the full JVM test suite after the multi-sheet importer changes.
- [ ] Import the exact uploaded workbook through Android SAF on a phone and tablet.
- [ ] Confirm only the nine category sheets are imported; index, consolidated sheet, and development map are excluded.
- [ ] Compare category counts and total expected records against the source workbook; no silent row drops or duplicates.
- [ ] Verify Arabic diacritics and exact body whitespace, benefits, source, file status/note, worksheet/row locator, and repetition source text.
- [ ] Verify ambiguous repetition strings do not receive an invented count and remain editorial-review-required.
- [ ] Verify all imported records remain DRAFT/USER_SUBMITTED_UNVERIFIED and approval gate blocks unverified content.
- [ ] Verify existing counters, favorites, notes, custom groups and current approved package are unchanged.
- [ ] Verify CSV round-trip with groupName and JSON staging up to the file picker's 10 MiB limit.


## Build 10 continuation — V10 import, ijtihadi counts, and editorial markers

### Automated test source added (not yet executed)
- JSON importer accepts 100 dynamic sections without a fixed section-count limit.
- Ijtihadi policy preserves defaults 4, 7, and 100; all other values default to 7; explicit source ijtihadi wording is retained separately.
- XLSX importer handles V10-style title rows and Arabic headers, parses numeric and Arabic-word repetition values, and retains source editorial status and subgroup labels.
- Consolidated XLSX membership matrix deduplicates exact-text canonical records while creating separate section placements; per-section tabs supply order, subgroup, and count wording.
- Technical app-feature proposal is not emitted as a countable dhikr.

### Manual device verification required
1. Import the original V10 XLSX through Content Management. Confirm it stages as DRAFT and does not replace the active content automatically.
2. Compare the generated canonical/placement counts with the workbook index (322 placements / 264 materials), accounting for the single non-dhikr technical proposal excluded from the app catalogue. Investigate any mismatch before approval.
3. Verify the three source states: موثوق, غير موثق, اجتهاد; verify under-review/rejected states remain distinct if present.
4. Verify count examples: default 4 → ijtihadi 4; 100 → 100; 7 → 7; 3/10/1/open-ended → 7. Confirm source ijtihadi wording is retained.
5. Toggle ijtihadi mode on/off. Confirm it is off on a fresh install, standard counts remain unchanged, counter progress is preserved, and custom per-dhikr targets remain in control.
6. Set different ijtihadi values for two sections and two subgroups; confirm each override affects only its own placement group and survives app restart.
7. Try side bar, corner, border, and global disable. Confirm color is not the sole status cue and expanded details show the status text.
8. Confirm favorites, notes, custom groups, order, trash, widget selections, and counters remain intact after staging/review/approval.

**Validation status:** no build or tests have been run for this source checkpoint; physical-device validation is pending.


## Adhkar Experience Redesign — new verification cases (2026-12-08)
- [ ] Visibility history: HIDE undo restores the same stable placement IDs.
- [ ] Visibility history: RESTORE and SHOW_ALL undo re-hide only IDs affected by that action.
- [ ] Multiple visibility operations undo in reverse chronological order, one at a time.
- [ ] Undone operations remain in the audit history with an undo timestamp.
- [ ] History persists across process death/restart and remains bounded to 500 operations.
- [ ] Malformed/unsupported history data is surfaced without silently overwriting it.
- [ ] Show All affects only the current collection and never restores trash/deleted records.
- [ ] Counter progress, targets, notes, favorites, plans and canonical content remain unchanged by visibility operations.
- [ ] Drawer trigger, gesture, scrim and drawer content are absent on every non-Adhkar route.
- [ ] RTL edge gesture and visible trigger work without conflicting with system back, vertical scrolling, counter taps, card swipe and focus navigation.
- [ ] Drawer hierarchy, expanded state, ordering and within-group dhikr order survive restart.
- [ ] Top bars and subtitle counts remain readable on narrow phones, tablets and large font settings.
- [ ] Clock formatting covers 00:00, 12:00, 13:05, system locale and both 12/24-hour modes without changing alarm instants.
- [ ] Opacity controls cover 0%, intermediate values and 100%; contrast is independently checked.
- [ ] Per-dhikr source repetition values remain intact; no unintended global 33 fallback.
- [ ] Quran marker/template regression tests cover already-wrapped source text, unwrapped text, Al-Mu'awwidhatayn, basmala and citations.
- [ ] Bubble tap, long press, disable, permission denial, revocation and app restart behavior are verified.
- **Current status:** test cases are planned; newly authored visibility-history unit tests have not been executed. No branch-head build validation is recorded.

- [x] Pure Kotlin domain smoke check: reverse-order undo, exact Show All visibility-channel restoration, and stale snackbar guard passed using the local Kotlin compiler.
- [ ] Run actual :androidApp:testDebugUnitTest for repository branch head.
- [ ] Compile Compose and run lint for exact branch head.
- [ ] Verify persistent Show All and sequential Undo after process restart on Android.
- [ ] Verify drawer gesture and menu trigger are absent on Home and every non-Adhkar route.

- [ ] Show All snapshot handles a placement that appears in both legacy hidden and dismissed sets without crashing.
- [ ] Undo an operation from a previous date does not modify the current day's hidden/dismissed sets.
- [ ] Nested subgroup entries in the drawer open the correct subgroup and scroll to the selected stable placement ID.
- [ ] Drawer maximum width remains compact on phone and capped on tablet.

- [ ] Drag a category across several positions; confirm persisted order after restart and verify vertical drawer scrolling still works.
- [ ] Drag a dhikr within one subgroup; confirm only that subgroup's order changes and other subgroups remain unchanged.
- [ ] Reorder while other dhikr are hidden; confirm hidden placement order is preserved when restored.
- [ ] Verify semantic category icons and Adhkar-only tool contents visually in RTL.

- [ ] Run TimeFormattingTest for SYSTEM, HOUR_12 and HOUR_24 overrides.
- [ ] Verify Prayer, Home and Daily Plan labels all update immediately when app-level clock preference changes.
- [ ] Verify 12-hour midnight/noon and 24-hour 00:00/12:00/13:05 in Arabic locale.
- [ ] Run OpacityRangeTest; verify sliders can select 0%, intermediate values and 100% and retain values after restart.
- [ ] Verify 0% surface opacity does not fade text; check contrast on light/dark backgrounds.
- [ ] Verify gradient color picker tap/drag, hue selection, brightness/saturation, debounce, reset and advanced HEX compatibility.


## Adhkar experience expansion — additional acceptance tests (2026-12-08)

### Bubble
- [ ] Single tap expands bubble and exposes dhikr/action controls without accidental counter increment.
- [ ] Long press triggers glass-pop/dissolve and hides bubble; restore remains possible from settings/edge dock.
- [ ] Drag moves bubble; flick to left/right edge docks it; tap dock restores it.
- [ ] Opacity 0/50/100%, size limits, all palettes, motion levels and reduced-motion preference persist.
- [ ] In-app and external overlay toggles are independent; lock-screen attempt is platform-gated and documented.
- [ ] Morning/evening/prayer triggers obey user schedule, duration, quiet hours, haptics and sound settings.
- [ ] Overlay permission denial/revocation, notification permission denial, process restart and OEM background limits degrade gracefully.

### Curtain
- [ ] Both right- and left-edge swipes open; swipe/back dismisses without stealing system navigation or vertical scrolling.
- [ ] Master curtain visibility and hamburger visibility are independent and persist.
- [ ] List, compact-list and grid-card modes render correctly and persist across restart/phone/tablet widths.
- [ ] Icons, labels, density, width, edge activation and reduced-motion settings apply immediately.
- [ ] Group/subgroup/dhikr drag reorder remains within parent scope and survives restart; accessible move controls work.

### Rename and ordering
- [ ] Rename custom group persists; duplicate/blank/overlong names are rejected with a clear message.
- [ ] Canonical categories use user-owned display aliases; source title/body/reference/IDs remain unchanged.
- [ ] Reordering adhkar/groups preserves counts, targets, favorites, notes, plan membership, hidden state and history.

### Hidden restoration
- [ ] Existing short Undo behavior remains unchanged.
- [ ] Long-press Undo restores all hidden items, preserves chronological history and does not touch Trash.
- [ ] Restore-on-exit-incomplete and restore-on-leave-return settings are independently enabled/disabled.
- [ ] Automatic restore is recorded as a durable undoable event and preserves counter progress/targets.


### Latest code-specific cases
- [ ] Existing Undo short tap still reverses exactly one latest operation.
- [ ] Long-press Undo restores hidden IDs across all collections and writes one durable SHOW_ALL event.
- [ ] Undoing the global SHOW_ALL event re-hides only the exact affected IDs.
- [ ] Bubble RESTORE explicitly reopens a HIDDEN bubble; TAP alone does not.
- [ ] SharedPreferences round-trip all bubble/curtain/restoration fields, with external overlay and triggers disabled by default.
- [ ] Malformed preference JSON raises a visible error and leaves the original bytes untouched.


### 2026-12-08 — Experience settings integration checks
- [ ] Settings tab is visible and opens the new Bubble/Curtain/Restoration section.
- [ ] Every bubble setting persists after process restart; default external + lock-screen request flags are true while the master switch remains off.
- [ ] Opacity slider accepts exact endpoints 0% and 100%; size and duration remain within domain bounds.
- [ ] Every curtain access-method combination remains valid; disabling all access methods disables the curtain, and re-enabling restores a valid edge route.
- [ ] List, compact-list and grid-card selections persist; icon/label, width, icon size and reduced-motion settings round-trip.
- [ ] Both restoration policies persist independently and do not mutate counters or Trash.
- [ ] Run exact-head JVM tests, Android instrumentation compilation/tests, lint and Debug assemble; record CI evidence before claiming pass.
- [ ] Verify no regressions to counter progress, content import, prayer, Mushaf, daily plan, widgets or custom groups.


## 2026-12-08 — Runtime curtain preference integration
- Main Adhkar navigation now reloads curtain preferences when Settings closes.
- Curtain master visibility now gates drawer gestures; hamburger trigger is hidden by default and appears only when its independent preference is enabled.
- Applied configured drawer width, icon visibility/size and label visibility to the Adhkar drawer.
- Kept the standard RTL edge gesture for the right edge and added a left-edge horizontal-swipe recognizer, gated by the Adhkar route and left-edge preference.
- Entry-method validation prevents an enabled curtain from becoming unreachable; disabling the last configured access method disables the curtain.
- Grid-card rendering is still pending: its preference is persisted, but the live drawer remains list-based. Full density application and gesture conflict QA are also pending.
- Bubble rendering/overlay/schedule delivery and automatic hidden-restore execution remain open. No latest-head Gradle, Android compile, lint, CI, APK or device validation is claimed.


## 2026-12-08 — Canonical category display aliases
- Added an edit-name action to each Adhkar category's existing options menu.
- Saving a category name writes a user-owned display alias under a separate preference key; it does not mutate source category titles, canonical content, IDs or citations.
- Added “استعادة الاسم الأصلي” to remove the alias and restore the source label.
- Drawer category labels and the Adhkar top-bar title now resolve the alias. Custom user-created group rename remains available through the existing group editor.
- Alias persistence/UI tests and phone/tablet validation remain pending; this code has not been compiled or executed by Gradle yet.


## 2026-12-08 — Automatic hidden restoration and curtain Grid
- Wired the two persisted hidden-restoration policies into Adhkar collection navigation.
- “Restore when leaving an incomplete category” checks the collection's saved progress against each dhikr's current target; when incomplete, it records a durable RESTORE visibility operation and restores only hidden/dismissed placements in that collection.
- “Restore when leaving and returning” tracks collections left during navigation and restores that collection on return. Home/dashboard exits are also tracked; the four home shortcuts call the same collection transition handler.
- Automatic RESTORE operations preserve the prior hidden/dismissed channels in history, so the existing one-step Undo can reverse the automatic restoration. Counter progress and Trash are not written by this path.
- Added a unit test that verifies Undo of an automatic RESTORE re-hides the exact previous placements in the original channels.
- Implemented the curtain GRID_CARDS presentation with two-column category tiles and per-tile menu actions for rename and ordered move up/down. List mode retains existing drag handles and menu; compact-list presentation remains a distinct stored preference but its density styling still needs finishing.
- Exact-head Gradle tests, Android compilation, lint, CI, APK and device validation remain pending. These changes are source-level only until the build workflow reports success.


## 2026-12-08 — In-app floating bubble renderer
- Added `DhikrFloatingBubbleOverlay.kt` and connected it to the app-level content overlay, controlled by the persisted master switch and in-app visibility preference.
- Initial renderer uses translucent multi-colour gradients, soft glass highlight/border/shadow, adjustable opacity and size, optional wind-like drift, and an expandable dhikr card sourced from the current visible adhkar.
- Single tap expands/collapses; long press triggers a scale/fade glass-pop and hides the bubble for the current app session; drag moves it and crossing the horizontal threshold docks it to the opposite edge. Haptic and click sound follow the saved toggles.
- Closing Settings reloads bubble preferences and restores a bubble dismissed during the current session when the feature remains enabled.
- This is an initial in-app renderer, not the final visual acceptance. It does not yet provide the external Android overlay service/permission flow, lock-screen behavior, schedule delivery, editable custom gradient, burst particle/glass-fragment effect, or HarmonyOS implementation.
- Build/tests/CI/APK/device verification remain unconfirmed; the PR is still draft and no Actions run exists for the current branch head.


## 2026-12-08 — Compact-list density and bubble integration follow-up
- Compact-list mode now reduces drawer text/icon sizing and outer list padding while preserving the selected custom icon-size control.
- Updated the PR summary to distinguish the initial in-app bubble renderer from unfinished external-overlay, scheduling, final glass-fragment animation and device-QA work.
- The workflow definition is `.github/workflows/build-android.yml`; it runs unit tests, Android-test Kotlin compilation, lint and Debug APK assembly for pull requests targeting `main`. No Actions run is currently recorded for this draft PR head, so no compile/test/APK result is claimed.


## 2026-12-08 — Bubble schedule time controls
- Added persisted minute-of-day values for morning and evening bubble reminders (defaults 06:00 and 16:00) and retained configurable quiet-hours start/end values (defaults 22:00–06:00).
- Added native time-picker controls for morning, evening and quiet-hours boundaries in Bubble Settings.
- Extended the additive JSON preference repository with backward-compatible defaults for the new fields.
- Added JVM bounds tests and Android instrumentation round-trip coverage for reminder/quiet-hour times.
- These are preference controls only: the actual notification/overlay scheduler still needs to consume them, respect quiet hours and handle Android exact-alarm/notification permission state. No build or test execution is claimed.


## Adhkar experience redesign — explicit interaction acceptance (2026-12-08)
### True drag-and-drop ordering
- [ ] Drag a dhikr card by its dedicated handle and drop it directly before/after a non-adjacent target; verify the final order matches the drop location rather than a sequence of fixed-step swaps.
- [ ] Drag a subgroup within its own parent category; verify it cannot escape to another category.
- [ ] Drag a category/group within its permitted parent scope; verify stable IDs, aliases, source taxonomy and content references remain unchanged.
- [ ] Drag custom-group members to arbitrary positions; verify membership selection and order are both retained after save/reopen.
- [ ] Verify cancel, pointer interruption, app backgrounding and process recreation do not persist a partial drag.
- [ ] Verify hidden/completed placements retain their intended slots and relative order when visible items are reordered.
- [ ] Verify order persists after app restart and remains isolated between category and subgroup scopes.
- [ ] Verify TalkBack/accessibility alternatives remain available when drag gestures are not usable.

### Bubble and curtain interaction
- [ ] Verify short tap expands/collapses without incrementing or otherwise activating the underlying dhikr counter.
- [ ] Verify long press completes the full glass-fragment burst before dismissal; verify it does not trigger on a normal tap or drag.
- [ ] Verify drag bounds on phone/tablet, edge docking on both sides, and tap-to-restore from docked state.
- [ ] Verify curtain open/close gestures from both edges without intercepting vertical list scroll, Android Back, counter taps, or bubble gestures.
- [ ] Verify List, compact-list and Grid layouts render distinct intended density and preserve hierarchy/actions.
- [ ] Verify all gesture/accessibility cases on a phone and the Huawei MatePad 2023 tablet.

### Exact-head validation gate
- [ ] Run `:androidApp:testDebugUnitTest`, `:androidApp:compileDebugAndroidTestKotlin`, `:androidApp:lintDebug`, and `:androidApp:assembleDebug` against the final feature-branch head.
- [ ] Record the exact commit SHA, Actions run URL, job result, artifact names and APK checksum; do not infer success from authored test files.
- [ ] Keep the PR draft and do not merge to `main` until code review, tests and user acceptance are complete.


## 2026-12-08 — Clean Adhkar integration checkpoint
- Integration candidate: `integration/adhkar-experience-main-sync-2026-12-08` (PR #41), based on current main after Quran/widget fixes #38, #39 and #40 were merged.
- Reconstructed all 31 changed paths from PR #31 on current main without merging/rebasing/cherry-picking its divergent 242-commit history; original PR #31 remains open and untouched.
- Three-way integration preserves current prayer accountability navigation, prayer tasks in Daily Plan, Quran reader and widget work.
- Curtain category/subgroup drag uses stable pointer-input keys and measured root-coordinate targets; added edge auto-scroll for the curtain and free-position category drag in Grid-cards. Main adhkar and custom-group reorder use the existing nearest-visible-target helper with list auto-scroll.
- First exact-head CI attempt exposed compile errors in the new bubble pointer bounds, missing DrawerPresentation/scrollBy imports and stale list-switch restoration calls. Fixes were committed to the integration branch; the latest head still requires a fresh exact-head CI result.
- Remaining acceptance: external Android overlay/lock-screen service and scheduled bubble reminders; physical-device gesture QA; final reduced-motion/burst QA; confirm persisted reorder after reopening on phone/tablet. No APK was built or produced.
- Guardrails unchanged: application ID `ai.bfb.azkar`, version `0.3.0-dev`, build number `10`; no signing secrets or catalog publishing used.

 
## 2026-12-10 — Consolidated bubble acceptance
- [x] Add JVM coverage for the 45-second rise default, valid 15/180-second endpoints, and rejection outside the supported range.
- [x] Keep in-app and outside-app opacity semantics aligned: fade bubble fill/border/shadow/highlight while keeping dhikr text and the collapse control readable.
- [x] Expose the Lavender palette alongside Aurora, Pearl, and Ocean in the settings selector.
- [ ] Exact-head CI passes on `integration/bubble-consolidation-2026-12-10`; verify the tested SHA is the current branch head.
- [ ] Confirm Debug APK job actually runs and uploads an APK (quality-report artifacts alone are not an APK).
- [ ] Verify APK package ID, version/build, and Debug signing certificate; do not alter Release signing or secrets.
- [ ] Set rise duration to 15, 45, and 180 seconds; confirm longer duration moves more slowly and preferences survive restart.
- [ ] Expand a bubble mid-rise; confirm it remains at the same position while reading/scrolling; collapse and confirm smooth resume without a jump.
- [ ] Verify PEARL, OCEAN, LAVENDER, and AURORA fallback palettes in the in-app chain.
- [ ] Verify opacity at 0%, 25%, 50%, 75%, and 100%; document endpoint semantics and text readability.
- [ ] Verify the external overlay with permission granted and both feature switches enabled: app background/foreground, blank candidate while content loads, later valid text, fresh service start, notification Restore/Stop, and service restart.
- [ ] Install and test on an Android phone and Huawei MatePad 2023 (HarmonyOS 4.2/Android compatibility path if available).
- [ ] Do not close/delete PR #84/#86 until the consolidated implementation is merged and verified on main.


## PR #88 synchronized validation — 2026-12-10
- [x] Preserve #87's 45-second default, 15/180-second endpoints, invalid-range rejection tests, Lavender selector and settings labels while retaining curtain 72% width / 18dp icon defaults.
- [x] Retain the pure `CurtainOrder.moveBefore` helper and its existing JVM regression coverage.
- [ ] Run exact-head Kotlin/unit tests, Android test-source compilation, lint and Quran package checks on the synchronized #88 SHA. APK job must remain skipped.
- [ ] Verify category/subgroup/Dhikr drag targets, scoped ordering, persisted order, cancellation, RTL and controlled edge auto-scroll on phone and Huawei MatePad 2023.
- [ ] Verify compact card/icon presentation, touch targets, TalkBack descriptions and no interference with vertical scrolling or counter taps.
- No APK or physical-device result is claimed.
