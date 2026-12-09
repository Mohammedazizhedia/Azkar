> **Current implementation and project routing:** [docs/MEMORY_INDEX.md](MEMORY_INDEX.md). This requirements baseline was consolidated on 2026-12-06; any version/build/status claims in this historical snapshot must be checked against the current main HEAD and live PR evidence before use.

# Azkar — Master Product Requirements & Implementation Audit

**Last consolidated:** 2026-12-06
**Repository:** https://github.com/Mohammedazizhedia/Azkar
**Status:** Active development; not a release or final acceptance
**App version:** 0.3.0-dev · **Last recorded app build:** 7
**Current execution rule:** Do not build. Source edits and GitHub maintenance only until the user explicitly asks for a build.

This document consolidates the user's requirements across Azkar-related conversations. It distinguishes source implementation from verified behavior. Earlier assistant claims are not evidence unless supported by repository code and validation.

## 1. Product vision and platforms
- Independent Azkar identity; do not merge its visual identity into SuperHub/HubSync.
- Android Native first (Kotlin, Jetpack Compose, Android Glance), with a separate native HarmonyOS implementation (ArkTS/ArkUI).
- Target Android phones and tablets, including Samsung S25 Ultra and Huawei MatePad 2023 / HarmonyOS 4.2 compatibility.
- Offline-first; no Google-services dependency in selected Google Mode A.
- Widgets are a first-class required feature.
- Preserve application ID and signing identity. Never create a replacement signing key or ask the user to uninstall an existing app to bypass update/signature problems.
- GitHub is the continuity source. Maintain PROJECT_STATE, CHANGELOG, ROADMAP, VERSION, BUILD_NUMBER, docs/DECISIONS, docs/RELEASE_HISTORY, docs/HANDOVER, and this requirements baseline.
- Never claim a push, build, test, install, or approval that did not happen. Final acceptance requires the user to say **اعتمد**.

## 2. Brand, visual language, and interaction
- Direction: **Spiritual Futurism** — calm, contemporary, spiritual, professional; Azkar remains visually independent.
- Refined Islamic geometry, restrained gold accents, aurora/mesh gradients, subtle glass/translucency, restrained neumorphism, purposeful micro-interactions, compact content-first composition.
- Retain all approved calm color directions; support Light, Dark, and System.
- Native RTL for Arabic and LTR where applicable. Arabic user navigation must be right-to-left.
- Avoid oversized cards, excessive empty margins, crowded stacked sections, and traditional long static lists.
- Long screens (adhkar, prayer, settings) use progressive disclosure and expandable/collapsible groups. Swipe may supplement, never replace visible controls, and must not conflict with scrolling or counter taps.
- Every setting and meaningful action needs a clear icon; maintain contrast (WCAG 4.5:1 target for normal text) and accessible touch targets.
- Offline typography: Cairo, IBM Plex Sans Arabic, Amiri, Inter, JetBrains Mono as appropriate. Never use DejaVu Sans.
- Independent font family/size controls for UI, adhkar, Quran, and numeric/counter text where useful; weight, line spacing, live preview, and 80–200% scale.
- Do not finalize visuals or mark them accepted before user review.

## 3. Adhkar information architecture
- Root **الأذكار** → main groups → expandable subgroups → individual adhkar. Do not show the full catalogue as one long initial list.
- Tap opens a group; a separate arrow expands/collapses child groups; final level shows individual adhkar.
- Keep back-level navigation obvious and preserve the user's position.
- Main groups and subgroups must be reorderable. User-created groups need create, rename, edit, duplicate, archive/delete, reorder, and membership editing.
- Individual adhkar must be editable and reorderable; support add/copy/archive/delete with confirmation and Undo/trash. Never silently alter sacred text.
- Parent group views may aggregate nested adhkar while keeping hierarchy clear.
- Search, favorites, and filters must not unexpectedly dump the full catalogue.
- Each dhikr card shows Arabic text, current count/progress, target count, and benefit; source/reference and grade remain accessible without overwhelming the reading surface.
- Keep text, virtue, source, grade, repetition alternatives, and display placement distinct.
- Preserve diacritics and exact user-supplied Arabic; no automatic normalization/correction of religious text.

## 4. Counters, completion, and user-owned data
- Per-dhikr target, per-group default target, and global default repetition settings with inheritance/override/reset.
- Imported Excel counts become initial defaults.
- Editing a target preserves completed progress: 2/3 becomes 2/5, not 0/5.
- Counter progress persists across navigation, process death, and app updates.
- Completion policies include keep visible, hide with Undo, and advance with Undo; hiding is not deletion.
- Latest requirement: after a completed card is hidden and user returns to Home, it should appear again when the list is reopened. Keep Undo available during the active reading session.
- Preserve favorites, notes, custom groups, trash, sessions, widget configuration, and counter events during imports, edits, and updates.
- Soft deletion/trash and restore remain available; manual deletion must not erase canonical seed content.
- Focus Mode recovers active sessions, retains progress, and archives completed-session history.

## 5. Daily plan, reminders, and schedule
- A professional **خطة اليوم / خطة الغد** entry is prominent on Home, not buried in settings.
- Users create/edit a plan day by day and schedule individual tasks. User examples: morning adhkar 6:00 AM, evening adhkar 4:00 PM, Quran portion 8:00 PM; these are examples, not fixed mandatory times.
- Plan items link to an adhkar group, an individual dhikr, or a Quran task/portion. Tapping the task row itself opens the corresponding destination.
- Show task state, completed/remaining counts, per-task progress, overall percentage, and daily completion.
- Allow choosing, editing, removing, reordering tasks and setting reminders before each task. Reminder lead time and schedule are user-configurable.
- Provide templates and create-tomorrow-from-scratch or copy/edit-previous-day without overwriting history.
- After local midnight, tomorrow's date-keyed plan naturally becomes today's plan. Keep yesterday's plan/history; do not destructively copy/delete or reset it.
- Counter reset behavior must be explicit and scoped to the intended daily task/session; never reset lifetime activity history.
- Plan history, planned-vs-completed, partial completion, missed tasks, and per-task counters remain accessible.

## 6. Analytics and achievements
- Keep daily, weekly, monthly, and yearly achievement views/history.
- Preserve counter event log and completed sessions; no UI change or date rollover may erase history.
- Include totals, planned-vs-completed percentage, task-level progress, trends/charts, streaks, and calendar heatmap where data supports them.
- Distinguish current counter state from historical activity; never present current count as a daily total.
- Timezone and daylight-saving boundaries need tests.
- Monthly/yearly reports and long-term heatmaps remain required where not already implemented.

## 7. Home dashboard and personalization
- Home prioritizes daily plan, today's progress, next prayer, Quran/reading, and entry points to adhkar and widgets.
- Cards are compact and content-first.
- Main-screen background, card opacity/transparency, theme, typography, and colors are controllable from Appearance Studio and must visibly affect Home.
- Keep theme directions and allow current-screen/global appearance adjustments where supported.
- Do not show a setting if it has no actual effect.

## 8. Prayer times, Qibla, and notifications
- Offline methods: Egyptian General Authority, Umm al-Qura, Muslim World League, North America, Karachi; Standard/Hanafi Asr; high-latitude rules; timezone; manual coordinates; per-prayer corrections.
- Explain calculated prayer times are estimates and cross-check with trusted local schedules.
- Optional device location is requested only after user action and permission; manual coordinate entry remains.
- Prayer screen prioritizes next prayer, countdown, and six daily times. Secondary solar path, weekly/monthly timetable, Qibla, and notification settings collapse/expand.
- Qibla bearing calculation exists; calibrated magnetic compass remains open.
- Offline Adhan audio/scheduling, reliable prayer notifications, DST boundaries, and verified local timetable sources remain required.
- Prayer screen must not waste space or place important content under system bars.

## 9. Quran, tafsir, and recitation
- Offline Quran (Hafs 'an Asim, Uthmani script) with verified source/license/version, 114 surahs / 6,236 ayahs, integrity checksum, and exact text preservation.
- Mushaf page-faithful reader benchmark selected by user: Madarsoft Quran (com.madarsoft.quran); implement page navigation, page/juz/hizb metadata, last-position recovery, bookmarks, search, and khatma within Azkar identity.
- Amiri Quran font and Quran typography independent from UI/adhkar.
- Optional tafsir downloads: Ibn Kathir, al-Tabari, al-Sa'di, al-Muyassar only after exact edition and redistribution license verification.
- Offline recitation with licensed audio and download controls.
- Tajweed ranges and search normalization never mutate displayed canonical ayah text.
- Do not claim Quran/tafsir/recitation completion while licensed content and reader are absent.

## 10. Widgets and Widget Studio
- Widgets are mandatory and should be discoverable on supported launchers.
- Multiple independent widget instances and sizes; each controls layout, elements, content, fonts, colors, background, opacity, and actions.
- Presets: Time & Date, Prayer Board, Full Daily Dashboard, Texts & Adhkar, Dhikr Counter, Prayer & Qibla.
- Background modes solid/glass/transparent; opacity and device-specific alpha behavior disclosed. Glass is not live blur.
- Content may combine adhkar, Quranic text, prayer, date/time, Qibla, counters.
- Independent text editor preserves exact Arabic text, source/reference, pinning, and reorder.
- App-linked counter +/− actions use canonical counter repository; widget and app stay synchronized.
- Save/import/export widget templates and presets; universal widget actions remain required.
- Validate pinning/discovery, resizing, process death, reboot, multi-instance isolation, battery limits, RTL and Arabic shaping on S25 Ultra and tablet.
- Android may defer refresh; never promise exact per-minute updates.
- HarmonyOS requires a separate native widget implementation.

## 11. Content import, integrity, and religious review
- Versioned immutable content packages staged DRAFT → REVIEW → APPROVED with diff fingerprint, audit, and rollback.
- First user batch (Mawsu'at al-Adhkar batch 1): 24 morning placements + 22 evening placements, 47 canonical records / 46 placements; remains DRAFT and user-submitted/unverified.
- Preserve repetition alternatives and timing notes exactly as supplied.
- Support JSON, Excel-compatible CSV, XLSX import with bounded parsing and formula/macro/path defenses; export/share TXT, Markdown, JSON, CSV, HTML.
- Imports always stage as DRAFT and never overwrite counters, favorites, notes, sessions, custom groups, trash, or widget settings.
- Content Integrity Center reports missing references/virtues, duplicates, and unlinked placements but does not claim religious authenticity.
- Independent human editorial review is required before religious approval.

## 12. Backup, sync, and privacy/security
- No Google Drive dependency.
- User-controlled encrypted backup/restore and local export.
- WebDAV / Nextcloud and local-network QR/NSD sync; optional user-owned relay/Cloudflare Worker as later scope.
- Android Keystore / HarmonyOS HUKS, SQLCipher or equivalent encrypted database, AES-256-GCM, Argon2id or scrypt key derivation, recovery-key design, conflict-safe sync.
- Encrypt sensitive notes and backups; notes are currently plaintext and must not be described as encrypted.
- Minimize permissions; location opt-in; no background location tracking.
- Threat model, dependency/SBOM/SAST review, privacy/permissions documentation, and safe migration remain open.

## 13. Professional additions requested
1. Azkar Intelligence — user-controlled, explainable routines and suggestions.
2. Smart Counter Recovery — recover progress from validated activity snapshots and detect conflicts.
3. Universal Widget Actions — reusable actions across widget elements.
4. Content Integrity Center — deeper provenance/revision/source review.
5. Local Design Presets Marketplace — local import/export/share of presets, no mandatory cloud marketplace.
6. Device Compatibility Engine — device/launcher capability checks and widget diagnostics.
Additional ideas: Ramadan mode, child mode, encrypted dua journal, multiple profiles, shortcuts, wearables where supported.

## 14. Current source and validation audit

### Source implemented (not equivalent to verified)
- Android Kotlin/Compose foundation; content schema/codec/validator and revision lifecycle.
- Counter persistence, target-change progress preservation, selectable repetition options, Focus Mode recovery, favorites, notes, custom groups, multi-select, export/share, trash/Undo.
- CSV/JSON and bounded first-worksheet XLSX import source.
- Counter event log, daily/7-day/30-day summaries, current streak, session history.
- Widget Studio and per-AppWidget-ID configuration, six composition presets, app-linked counter, date/time/prayer/Qibla widget fields.
- Offline prayer calculation engine and Qibla bearing calculation.
- Preliminary app/widget theme families, appearance settings, font scale 80–200%, Amiri Quran preview and Quran typography control.
- Progressive group-first adhkar browser; prayer secondary panels and Settings Studio groups collapse/expand; RTL root direction.
- Daily plan screen/date-keyed storage, task add/delete, local AlarmManager reminders for today/tomorrow, 7-day plan chart, and task progress exist in source; task editing/reordering, full templates, reminder lifecycle QA, and complete analytics are not yet accepted.

### Partial or needs review
- Settings Studio is an initial increment, not a complete polished control center; verify every control is wired and affects intended screens.
- Home transparency is bound to home card surfaces in latest source; physical appearance and all Home surfaces need review.
- Daily-plan task row navigation, target-aware percentage, and midnight date refresh are source edits awaiting verification.
- Temporary completed-adhkar visibility restoration is source-edited for system Back and bottom Home; validate all navigation paths and preserve Undo semantics.
- Status-bar insets are source-edited; portrait phone/tablet header and touch targets need physical validation.
- Prayer dashboard compaction is partial; verify latest visual pass on devices.
- Widgets exist in source but user has reported not seeing them on tablet; launcher discovery/pinning/resizing remains open.
- Content batch 1 remains DRAFT/unverified.
- Analytics has daily/rolling 7-day/30-day data; complete monthly/yearly reporting and heatmaps remain open.
- XLSX parser is implemented but real-workbook compatibility remains open.

### Not implemented / open
- Native HarmonyOS app and widgets.
- Complete licensed offline Quran/Mushaf assets, tafsir corpora, recitation, Adhan.
- Basic local plan reminders are source-implemented for today/tomorrow (scheduled task time, configurable 0–60 minute lead, notification permission); reminder reliability, reboot/reschedule behavior, richer editing, task reorder, and templates/goal workflow still need completion/validation.
- Complete monthly/yearly analytics/heatmaps.
- Full custom-group CRUD/reorder and item reorder.
- Encrypted notes/database, backup/restore, sync/WebDAV/Nextcloud/QR/relay.
- Full six professional additions.
- Compass sensor calibration and verified local prayer timetable source.
- Final accessibility/security/performance audits and physical-device acceptance.

## 15. Latest user feedback and open acceptance checks (2026-12-06)
1. Portrait adhkar header overlaps phone status bar; action icons are not tappable. Verify safe top inset and touch targets.
2. Completed adhkar hidden from list must reappear after return to Home; preserve current-session Undo and all counter/history data.
3. Main-screen transparency control must actually change Home cards/surfaces.
4. Daily plan must open and let user tap a task to reach exact dhikr/Quran target.
5. Tomorrow's plan becomes today's after local midnight without destroying history.
6. Daily/weekly/monthly/yearly achievement history remains intact.
7. Keep the noticeably improved current UI direction; do not revert.
8. Current user instruction: **no builds**. Source/GitHub edits only.

## 16. Build and continuity rules
- App version 0.3.0-dev; last recorded app build 7.
- Do not increment BUILD_NUMBER until a new installable build is explicitly requested.
- Future development workflow is manual-dispatch only and Debug-only. No Release APK in this test workflow.
- Actions run #1295 (ID 47643755919) had already started before the user's no-build instruction. Do not initiate another run; do not treat its eventual outcome as physical-device acceptance.
- Never commit signing material, secrets, API tokens, or keystore bytes.
- Never claim build success, APK availability, installation, or device validation without direct evidence.
- Do not call the project approved or release-ready before user says **اعتمد**.


## 17. Daily and tomorrow plan — bulk group and individual dhikr selection (2026-12-06)
- Add a complete adhkar group to Today or Tomorrow with one explicit action.
- Expand a group to select/deselect individual adhkar; support mixed selection (whole group plus exclusions) and individual-only selection.
- Use stable dhikr IDs in plan tasks, never visible order/index. Reordering or renaming source content must not retarget saved plan tasks.
- Resolve group membership to stable IDs when selection is confirmed; prevent duplicate dhikr entries for the same plan date.
- Keep Today and Tomorrow date-scoped and independent. Preserve task schedules, reminders, completion state, counter progress, counter event history, and daily/weekly/monthly/yearly achievements.
- Acceptance cases and persistence invariants are recorded in docs/DAILY_PLAN_SELECTION_SPEC.md.
- **Status: requirement recorded only; implementation and validation are pending.** Do not claim this feature exists until source and tests are updated.


## 17.1 Daily Plan multi-group selection — source implementation update (2026-12-06)
- Source now provides an expandable main-group/subgroup picker for both Today and Tomorrow.
- Supports selecting multiple whole groups, selecting subgroups, individual adhkar, excluding individual adhkar after selecting a parent group, and Select All / Clear All.
- Selected records are persisted as individual plan tasks linked by stable Dhikr.id / DailyPlanTask.dhikrId, never by list position.
- Same-date duplicate dhikr tasks are filtered by identity; non-dhikr tasks such as Quran tasks remain in the plan.
- JVM tests were added for duplicate prevention, stable IDs under reordered input, and non-dhikr preservation.
- **Status: source and tests authored; no tests/build/device validation run.** Do not describe this as device-verified.

## 18. Home Studio personalization (2026-12-06)
- User requested full control over Home transparency, colors, themes, fonts, background, icon families and icon size, and Home card appearance.
- Canonical detailed specification and acceptance criteria: [HOME_STUDIO_SPEC.md](HOME_STUDIO_SPEC.md).
- Requirements include Home-only overrides with global inheritance, live preview/apply/cancel/reset, coherent icon families, per-card overrides, safe persistence, responsive RTL/LTR and contrast.
- Preserve current compact HYBRID Home composition, all existing theme IDs/preferences, and every user-data store.
- **Status: requirements/specification recorded; source implementation not yet claimed.** Standing instruction remains no build/no build-number increment.

## 18.1 Home Studio — first source implementation update (2026-12-06)
- Added Home-only settings and persistence for background/surface/accent colors, card style/opacity/radius, icon family treatment/scale, and optional independent Home typography.
- Wired settings into major Home dashboard surfaces; global theme and non-Home screen settings remain independent.
- Added model validation tests; not executed. No build/CI/device validation.
- Remaining requirements and acceptance gates remain in `docs/HOME_STUDIO_SPEC.md`; source implementation is partial, not a completed Home Studio.

### Home Studio source status addendum
- Home-only model, persistence, color controls, card presets, icon treatments/scale, optional Home typography, and contrast-aware foreground adjustment are now present in Android source.
- Implementation remains partial: no image background, true independent icon artwork packs, per-card override, transactional preview, or device acceptance. No build/test run.

### Home Studio source implementation update — 2026-12-06
- Source now includes device-image background library, image fit and two-axis focal position; editor preview and live Home share the same alignment.
- Text-protection overlay is rendered and constrained to 25–85% opacity.
- Five icon artwork treatments are wired through major dashboard icon placements.
- Per-card controls include style, opacity, radius, padding, spacing, colors, text scale, and icon scale; global values remain fallback.
- Home-only theme mode and font family/scale/weight/line-height/letter-spacing controls are applied to the dashboard and sample preview.
- Apply saves; Cancel discards unsaved changes. Source-level validation tests added but not run.
- Device QA on phone/tablet remains pending. No build/test/CI. Version 0.3.0-dev / build 7 unchanged.


## 19. Version visibility, versioned ZIP/APK, and Huawei installation trust (2026-12-06)
- Keep root VERSION and BUILD_NUMBER as the only version/build source of truth. Current values remain 0.3.0-dev / 7 until a new installable build is explicitly requested.
- Show version and build number visibly in the app, Android APK metadata (versionName/versionCode), APK filename, ZIP filename, and ZIP build manifest. Artifact names must also include version/build.
- The manual Debug workflow source now prepares a versioned APK and a ZIP containing APK, BUILD-INFO.txt, SHA256SUMS.txt, and SIGNATURE-INFO.txt; it also emits a ZIP checksum. This is workflow code only, not an already-generated artifact.
- Huawei threat warnings must be handled through traceable package identity, signing-certificate continuity, transparent permissions, and Huawei's normal false-positive review/AppGallery process. Never suppress or bypass platform security checks or claim the app can force an "open anyway" option.
- Preserve the existing application ID and signing key. Before changing signing configuration, inspect the certificate fingerprint of the currently installed APK; do not ask the user to uninstall to work around signing mismatch.
- Never commit keystore bytes, private keys, passwords, aliases, or tokens. A production publisher key must be stored as protected CI secrets and remain stable.
- Detailed status and acceptance gates: [HUAWEI_INSTALL_TRUST.md](HUAWEI_INSTALL_TRUST.md).
- No build/test/CI/device validation was performed; version/build unchanged.


## 20. Offline Adhan audio — source implementation update (2026-12-06)
- Added user-selected local audio per prayer, persisted URI grants, independent prayer toggles, playback gain, test-play and stop controls.
- Added Android foreground mediaPlayback service with audio focus; it uses the existing rolling prayer alarm scheduler and does not download or bundle audio.
- Adhan-only scheduling is independent of the notification/smart-silent prayer selection. The audio feature is disabled by default.
- Build/test/device validation is pending the current-HEAD run. This explicit user request supersedes the older no-build instruction; candidate build number is 9.
- HarmonyOS-native implementation and actual device acceptance remain separate gates.
