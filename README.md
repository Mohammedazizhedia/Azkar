# Azkar — Android

**BFB.AI · Arabic-first native application**

Azkar is an Arabic-first adhkar application under active development. The repository contains implemented Android workflows for adhkar, counters, content review, custom groups, multi-item sharing/export, analytics, and configurable widgets. Current `main` source has not been validated by a fresh build/test run; the last successful evaluation build is historical evidence only. Quran task progress now preserves malformed stored data and surfaces a selected-date read error; the regression instrumentation source is not yet executed. Physical-device acceptance remains pending.

## Implemented source capabilities

- Kotlin + Jetpack Compose Android app; application ID: ai.bfb.azkar.
- Arabic-first RTL home with morning, evening, after-prayer, general, and favorites filters.
- Versioned JSON content packages with draft staging, review, diff, approval, history, and rollback.
- Approved local content takes precedence; bundled first-batch DRAFT is a clearly labelled fallback. The first batch contains 47 canonical records / 46 placements and remains unverified.
- Counter progress persistence, selectable repetition alternatives, progress-preserving target changes, Focus Mode recovery, favorites, and local personal notes.
- Multi-select individual adhkar, current collection, several built-in groups, and reusable custom groups.
- Multi-format Android Sharesheet sharing and TXT, Markdown, JSON, CSV, and HTML export. CSV includes UTF-8 BOM and spreadsheet formula-injection mitigation.
- JSON and Excel-compatible CSV import into DRAFT packages. Direct XLSX import iterates eligible category worksheets with bounded ZIP/XML parsing and excludes index/consolidated/development-map sheets; real-workbook and Android provider compatibility tests remain open.
- Thirty-day trash with Undo and restore; expired entries remain hidden. Canonical content is not mutated by soft deletion.
- Local counter event history, daily / 7-day / 30-day analytics, activity bars, current streak, and privacy-first time-aware suggestions for unfinished adhkar.
- Widget Studio with multiple independent widget instances, configurable layouts, twenty-eight named theme directions, independent text content, and Arabic date/time.
- Dashboard widget with Hijri/Gregorian dates, weekday, prayer times, next prayer, countdown, independent text, and an app-linked counter element using the canonical counter repository.
- Offline prayer-time calculation methods with manual coordinates, timezone, Asr method, and high-latitude rules. Calculations are estimates and must be checked against a trusted local timetable.
- System / Light / Dark appearance, sixteen preliminary app palettes, font scaling, reduced motion, and counter haptics.

## Known limitations — do not treat as completed

- The selected bilingual Arabic/English launcher artwork is stored at `brand/icon/azkar-launcher-original.png`; Android density and adaptive icon resources are generated from it. The repository artwork was recovered from the previously shared Dropbox copy and has not been verified byte-for-byte against the separate Google Drive file.
- Final visual mockups, user design approval, Arabic typography/diacritics review, full accessibility audit, and phone/tablet UI verification remain open.
- Prayer location is opt-in: the user can select a curated Egyptian city or enter coordinates manually. Calculated prayer times are estimates and require comparison with official local timetables. Local-file Adhan selection, per-prayer settings, and Android foreground playback source are implemented, but alarm delivery, URI persistence, audio focus, and physical-device playback remain unverified.
- Android may defer widget refresh. Countdown updates are best-effort, not minute-accurate. Widget resizing and multi-instance behavior need physical-device testing.
- Direct XLSX import is source-implemented for the first worksheet; real Excel/LibreOffice compatibility validation remains open.
- Content batch 1 is still DRAFT and unverified. No religious text or attribution is claimed to be editorially approved.
- Personal notes are stored locally in plaintext. Encrypted backup/restore, sync, and full security review are not implemented.
- A complete licensed Quran/Hafs, tafsir, and recitation package, and native HarmonyOS application/widgets are not yet present. The repository currently contains Android Kotlin/Compose source only.
- Professional additions such as Azkar Intelligence, Smart Counter Recovery, Content Integrity Center, design preset marketplace, and compatibility diagnostics remain open.

## Project status and continuity

- **Current full-app audit and closed recovery plan (2026-12-18):** [docs/APP_AUDIT_AND_RECOVERY_PLAN_2026-12-18.md](docs/APP_AUDIT_AND_RECOVERY_PLAN_2026-12-18.md). This audit supersedes stale task sequencing until the new plan is accepted.

- [PROJECT_STATE.md](PROJECT_STATE.md) — current implementation facts, limitations, and handover.
- [ROADMAP.md](ROADMAP.md) — staged product plan and acceptance gates.
- [docs/HANDOVER.md](docs/HANDOVER.md) — continuation instructions and latest implementation baseline.
- [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) — architecture and persistence boundaries.
- [docs/TEST_PLAN.md](docs/TEST_PLAN.md) — unit, instrumentation, UI, migration, device, and release verification plan.
- [docs/WIDGET_STUDIO_SPEC.md](docs/WIDGET_STUDIO_SPEC.md) — widget modes, configuration, and constraints.
- [docs/DECISIONS.md](docs/DECISIONS.md) — product and engineering decisions.
- [docs/BRAND_IDENTITY_PROPOSAL.md](docs/BRAND_IDENTITY_PROPOSAL.md) — Spiritual Futurism proposal and retained theme directions.

## Build and release

GitHub Actions → **Android Build** is Debug-only. Push commits containing `[build]` and manual dispatch can trigger the workflow; ordinary documentation/source commits do not. Do not dispatch another build until the user explicitly requests an evaluation build.

Prerequisites for local development:
- JDK 17
- Android SDK 35
- Gradle 8.9

Release signing material is supplied through GitHub Secrets/environment variables. Never commit keystores, passwords, API tokens, or signing material. Do not uninstall the existing app to work around a signing mismatch; verify certificate continuity and update-over-install first.

**Validation status:** current-HEAD GitHub Actions run `47488459882` is in progress. It must complete JVM tests, compile instrumentation tests, emulator instrumentation, Android lint, Debug/Release packaging, and signing verification before the latest source can be considered validated. Do not treat an older artifact as validating the latest source.

## Version

- Version: 0.3.0-dev
- Build number / Android versionCode: 10
- Application ID: ai.bfb.azkar



- Multi-format share and export: TXT, Markdown, JSON DRAFT content package, CSV, and HTML.
- Technical content-integrity indicators and offline Qibla bearing widget element (true-north degrees only).



**Intermediate validation note:** an earlier checkpoint (build 5 / 0.3.0-dev) passed 59 JVM unit tests, Android lint with 0 errors / 9 warnings, and Debug/signed Release packaging. This does not validate the current build 6 source; the current-HEAD emulator, signature, and device acceptance checks remain pending.



- Import accepts JSON content packages, Excel-compatible CSV, and bounded first-worksheet XLSX workbooks. XLSX compatibility still requires testing with real Excel/LibreOffice files; imports remain DRAFT until review.


## Repository hygiene
- Removed obsolete one-time signing-key bootstrap and ZIP extraction workflows. Release signing now uses the already-configured repository secrets; the root project is maintained directly.
- The Android build workflow has read-only repository permission and verifies committed launcher assets without downloading remote artwork or pushing generated commits back to `main`.
- The obsolete nested 0.1.0 project snapshot and 0.2.0-dev ZIP archive were removed from the active tree; the current root Gradle project is the single build source.
- The identical seed JSON in `docs/content` and Android assets is intentional: one is the review/source copy and one is the packaged runtime asset. Launcher round/square resource pairs are also retained because Android references them independently.


## Complete product requirements
See docs/MASTER_REQUIREMENTS.md for the consolidated cross-conversation requirements, implementation audit, open work, and acceptance criteria.


## Centralized agent execution
- Work board: [AGENT_TASKS.md](AGENT_TASKS.md).
- Specialist execution plan: [docs/AGENT_EXECUTION_PLAN_2026-12-06.md](docs/AGENT_EXECUTION_PLAN_2026-12-06.md).
- Active P0: reproduce and repair the reported adhkar file-import failure. JSON, CSV, and first-sheet XLSX parser source exists, but the complete picker-to-stage flow lacks dedicated instrumentation coverage.
- Native HarmonyOS/ArkTS source is not yet present; it is a separate platform deliverable.
