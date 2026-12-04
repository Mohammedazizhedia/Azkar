# Azkar Roadmap

All approved requirements remain in scope. A checkbox is marked complete only when supported by code and/or test evidence. Reordering or deferring a feature does not remove it.

## Stage 0 — Requirements and technical baseline
- [x] Private GitHub repository exists and is accessible.
- [x] Android project baseline and continuity documents exist.
- [x] Version/build baseline currently recorded as 0.2.0-dev / 5.
- [ ] Reconcile all repository documentation and centralize version metadata.
- [ ] Confirm final application identity with the user.
- [ ] Confirm Android/HarmonyOS build strategy and shared-module boundaries.

## Stage 1 — Research and prioritization
- [ ] Competitor and feature research.
- [ ] Prioritized delivery plan with dependencies and acceptance criteria.

## Stage 2 — Brand identity
- [ ] Spiritual Futurism brand system and Azkar-specific identity.
- [ ] Typography, color, spacing, iconography, motion, accessibility tokens.
- [ ] At least 8 approved theme directions/presets.
- [ ] User approval gate before final visual implementation.

## Stage 3 — Screen and widget design
- [ ] Screen mockups and responsive phone/tablet layouts.
- [ ] RTL/LTR and Light/Dark variants.
- [ ] Loading, Empty, Error, Success states.
- [ ] Appearance preview and Widget Studio preview.
- [ ] User approval gate before final UI implementation.

## Stage 4 — Core architecture and settings
- [ ] Layered architecture, navigation, dependency strategy.
- [ ] Independent settings engine and persistence.
- [ ] Database schema, migrations, repository layer.
- [ ] Localization and accessibility foundations.
- [ ] Theme/font changes apply immediately without restart.

## Stage 5 — Adhkar and counter
- [x] Initial Arabic Compose demonstration screen and sample dhikr cards.
- [x] Basic increment/decrement and target editing.
- [x] Preserve current progress when changing target in the prototype.
- [x] Prevent progress from decreasing when the target is lowered below the completed count.
- [x] Persist the global repetition default across app launches.
- [x] Add testable counter and global/category/item repetition inheritance domain rules.
- [x] Add JUnit tests for counter and inheritance invariants.
- [x] Integrate domain counter rules and global default fallback in the Compose screen.
- [x] Persist and edit category-level repetition override (sample category foundation).
- [x] Reset category overrides to global inheritance.
- [x] Reset item overrides to inherited category/global values.
- [x] Make Android build workflow manual-only during feature development.
- [ ] Verified content database with text, source, virtue, and hadith grading where available.
- [ ] Category/global/per-item repetition inheritance.
- [ ] Session persistence, recovery, Focus Mode, Eyes-free, one-handed use.
- [ ] Completion hiding, 10-second Undo, 30-day trash for manual deletion.
- [ ] Favorites, notes, rename/reorder/move/custom sections.
- [ ] Import pipeline for the user's Excel workbook and other approved formats.

## Stage 6 — Daily plan and dashboard
- [ ] Editable daily plans and reusable templates.
- [ ] Daily/weekly/monthly/yearly progress.
- [ ] Streaks, heatmap, goal-vs-completion analytics.

## Stage 7 — Widgets and Widget Studio
- [x] Basic Android Glance widget foundation only.
- [ ] Expandable template library; no fixed 30-template cap.
- [ ] Multiple sizes/layouts and dynamic content.
- [ ] Universal Widget Actions and interactive controls.
- [ ] Backgrounds, transparency, gradients, typography, colors, presets.
- [ ] Save/import/export widget configurations.
- [ ] Native HarmonyOS widgets implemented separately in ArkTS/ArkUI.

## Stage 8 — Prayer utilities
- [ ] Prayer times and selectable calculation methods.
- [ ] Qibla and Hijri calendar.
- [ ] Offline Adhan, DST, and location/city selection without Google services.

## Stage 9 — Quran and recitation
- [ ] Offline Quran (Hafs).
- [ ] Search, bookmarks, reading progress, khatma.
- [ ] Optional tafsir packages with license and checksum validation.
- [ ] Offline recitation.

## Stage 10 — Sync, backup, and security
- [ ] Encrypted backup/restore.
- [ ] WebDAV/Nextcloud.
- [ ] Local-network QR/NSD sync.
- [ ] Optional user-owned Cloudflare Worker relay.
- [ ] Conflict-safe synchronization and E2EE design.
- [ ] SQLCipher/AES-256-GCM and platform keystore integration.
- [ ] Threat model, privacy/security documentation.

## Stage 11 — Professional intelligence and expansion
- [ ] Azkar Intelligence.
- [ ] Smart Counter Recovery.
- [ ] Universal Widget Actions.
- [ ] Content Integrity Center.
- [ ] Local Design Presets Marketplace.
- [ ] Device Compatibility Engine.
- [ ] Ramadan, tasbih, child mode, encrypted dua journal, profiles, shortcuts, wearables where supported.

## Stage 12 — Quality, compatibility, and security
- [ ] Unit, integration, UI, migration, and import/export tests.
- [ ] Samsung S25 Ultra and Android tablet validation.
- [ ] HarmonyOS native compatibility validation.
- [ ] Accessibility, performance, SAST, dependency review, SBOM, MobSF.
- [ ] Verify no Google SDK/services in Mode A.

## Stage 13 — Build, release, and delivery
- [x] Debug APK build workflow succeeds on current HEAD (run #9, commit 2385bbe).
- [ ] Release APK build.
- [ ] Stable signing strategy approved and configured through secrets.
- [ ] Verify update-over-install without uninstalling.
- [ ] Version/About/build metadata consistency.
- [ ] SHA256, release notes, README Arabic/English, privacy and permissions docs.
- [ ] Final user acceptance: **اعتمد**.

## Current execution focus
Continue core app development: replace demonstration-only category data with real editable groups, then implement durable sessions, completion handling, Undo, and recovery. APK build/CI validation is deferred until a suitable checkpoint or user request. Do not change package ID or signing identity.



## Content batch 1 intake (2026-12-04)
- [x] Register 24 morning and 22 evening entries in a stable-ID seed manifest.
- [ ] Transcribe every Arabic body, virtue, source, grading, and timing field into structured content records.
- [ ] Editorially verify Quranic text, hadith wording, references, grading, and virtue descriptions.
- [ ] Integrate seed records into the app's persistent content repository without overwriting user customizations.
