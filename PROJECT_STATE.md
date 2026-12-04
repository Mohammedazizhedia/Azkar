# Azkar — Project State

**Last updated:** 2026-12-04  
**Product version:** 0.2.0-dev  
**Build number:** 5  
**Android versionCode:** 5  
**Repository:** https://github.com/Mohammedazizhedia/Azkar  
**Visibility:** Private  
**Branch:** main  
**Current platform implementation:** Android  
**Approved platform scope:** Android Native + HarmonyOS Native (parallel, platform-specific)

## Current phase
Android UI prototype is active; final visual identity and UI remain unapproved. Current focus is establishing a safe content pipeline, then real category/group management and persistent counter sessions. Counter and repetition inheritance foundations exist, but the UI still demonstrates hard-coded sample content only. Build/signing validation is intentionally deferred while feature development continues.

## Latest verified repository and CI facts
- Current HEAD is a documentation/content-contract milestone; see the live commit history on `main`.
- Latest implementation baseline: `b1a1162d7b6689a2d348245a8442f0f6c0778235`.
- Earlier Android Build workflow run #9 succeeded on commit `2385bbe3b8b5361cef79218bdcf324c9e8bece49`; artifact SHA-256 reported by GitHub: `94d47266954168cab3ff1a02df6f368604481cecca59df78d20e95362596adbc`.
- Run URL: https://github.com/Mohammedazizhedia/Azkar/actions/runs/47345148066
- The run #9 evidence is historical and does not validate current HEAD.
- User previously reported successful installation and launch on Huawei MatePad Air 2023; this is user-reported device evidence.

## Current implementation
- Android Kotlin + Jetpack Compose; namespace/applicationId `ai.bfb.azkar`; Debug adds `.debug`.
- Counter domain rules and repetition inheritance foundations are implemented; current UI still uses a single sample category and hard-coded sample dhikr.
- Global repetition default, sample category override, item override/reset, and counter progress are persisted using the current prototype's SharedPreferences approach.
- Four appearance palettes and font scaling controls exist as prototype features.
- Basic Android Glance widget foundation exists; it is not Widget Studio.
- Android build workflow is manual-only (`workflow_dispatch`).
- Release signing is configured but a new signed Release build and update-over-install are not verified.
- HarmonyOS native app implementation is not present in this Android project.

## Content intake and lifecycle
- First user batch manifest: `docs/content/SEED_BATCH_01.md` — 24 morning + 22 evening placements (46 total).
- Content package contract: `docs/content/CONTENT_SCHEMA_V1.schema.json`.
- Revision and data-protection policy: `docs/content/CONTENT_LIFECYCLE.md`.
- The schema/policy are repository contracts only; runtime Kotlin models, validation, repository, diff review, rollback, and UI integration remain unimplemented.
- Full Arabic bodies, virtues, and references from the original submission are not yet present in structured records. Preserve source text exactly when transcribing; do not infer missing text.
- Religious text and attributions remain user-submitted/unverified until independently reviewed.
- A resubmitted batch must be a new revision with a diff; it must not overwrite historical content or user-owned state.
- Seed content and user-owned state are separate. User progress, overrides, favorites, notes, sessions, and ordering must survive seed updates.

## What is not complete
- Full structured and editorially reviewed adhkar database and Excel import.
- Runtime content repository and safe revision-aware import workflow.
- Real editable groups/categories and complete global → category → individual repetition inheritance across actual data.
- Full session persistence/recovery, completion hiding, 10-second undo, 30-day trash, Focus/Eyes-free and related counter requirements.
- Final approved brand identity, full theme library, screen designs, and Widget Studio.
- Daily plan, dashboard, prayer times, qibla, Hijri calendar, offline Quran/tafsir/recitation.
- Backup, sync channels, encryption, professional intelligence additions, security review, and full test suite.
- Native HarmonyOS app and widgets.

## Current Android build configuration facts
- `VERSION` = `0.2.0-dev`; `BUILD_NUMBER` = `5`; Android versionCode reads BUILD_NUMBER.
- Android build workflow is manual-only; do not start it during feature development without the user's request.
- Release signing is configured through environment/repository secrets; do not commit keystores, passwords, or signing secrets.
- Do not change applicationId or signing identity without inspection and appropriate approval.

## User-approved product and engineering constraints
- Preserve all requirements from the master execution prompt and approved v5.0 scope; do not drop features.
- Android and HarmonyOS remain in scope with native platform implementations.
- Mode A: no Google Services/SDK inside the app.
- Spiritual Futurism; independent Azkar identity; no DejaVu Sans.
- Do not begin final visual implementation before user design approval.
- Final acceptance only after the user says **اعتمد**.
- Preserve counter progress when target changes.
- All six professional additions remain in scope: Azkar Intelligence, Smart Counter Recovery, Universal Widget Actions, Content Integrity Center, local Design Presets Marketplace, Device Compatibility Engine.
- Keep repository private unless explicitly requested otherwise.

## Current next steps
1. Implement typed Kotlin content models matching schema v1.
2. Add repository loading/validation and keep seed data separate from user state.
3. Implement batch revision diff, editorial approval, and rollback.
4. Transcribe the original first batch fully from its exact source, then integrate approved content.
5. Migrate UI away from hard-coded sample data.
6. Implement real categories and durable counter sessions.
7. Keep builds/tests deferred until a user-approved validation checkpoint.

## Change history
- 2026-12-04: Android Compose prototype, basic Glance widget, version 0.2.0-dev/build 2.
- 2026-12-04: Verified successful Android Debug CI run #9 on commit 2385bbe (historical).
- 2026-12-04: Counter/repetition domain rules, JUnit coverage (not run), persisted sample category override UI, item override reset, manual-only build trigger; build 5.
- 2026-12-04: First content manifest and versioned content schema/lifecycle policy; no app code, build number, or version changed.

## NEXT SESSION HANDOVER
- Review first: `PROJECT_STATE.md`, `docs/HANDOVER.md`, `docs/DECISIONS.md`, `docs/content/CONTENT_SCHEMA_V1.schema.json`, `docs/content/CONTENT_LIFECYCLE.md`, `CounterRules.kt`, and `MainActivity.kt`.
- Current code still uses hard-coded demonstration content. No runtime content integration is claimed.
- No build or tests were run for the content lifecycle foundation.
- Exact next action: implement typed Kotlin content models and repository based on schema v1, then create the batch revision/import diff workflow.
- Never overwrite user-owned counter progress or settings during content refresh.
- Preserve approval gates: final visual work requires design approval; final project acceptance requires **اعتمد**.
