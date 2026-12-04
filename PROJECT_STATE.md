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
Android UI prototype is active; final visual identity and UI remain unapproved. Current focus is a safe, revision-aware content pipeline, followed by real category/group management and persistent counter sessions. The app still uses hard-coded sample content. Build/signing validation is intentionally deferred while feature development continues.

## Latest verified repository and CI facts
- Current HEAD is a content-model/documentation milestone; see the live commit history on `main`.
- Earlier implementation baseline: `b1a1162d7b6689a2d348245a8442f0f6c0778235`.
- Earlier Android Build workflow run #9 succeeded on commit `2385bbe3b8b5361cef79218bdcf324c9e8bece49`; artifact SHA-256 reported by GitHub: `94d47266954168cab3ff1a02df6f368604481cecca59df78d20e95362596adbc`.
- Run URL: https://github.com/Mohammedazizhedia/Azkar/actions/runs/47345148066
- Run #9 is historical evidence and does not validate current HEAD.
- User previously reported successful installation and launch on Huawei MatePad Air 2023; this is user-reported device evidence.

## Current implementation
- Android Kotlin + Jetpack Compose; namespace/applicationId `ai.bfb.azkar`; Debug adds `.debug`.
- Counter domain rules and repetition inheritance foundations exist; current UI still uses one sample category and hard-coded sample adhkar.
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
- Typed Kotlin domain models: `androidApp/src/main/java/ai/bfb/azkar/domain/content/ContentModels.kt`.
- Model tests: `androidApp/src/test/java/ai/bfb/azkar/domain/content/ContentModelsTest.kt` (authored, not executed).
- Runtime JSON encode/decode, strict dependency-free schema-v1 structural validation before decoding, atomic local staging/current storage, explicit draft-to-review transition, stable-ID diff preview, fingerprint-gated approval, and rollback to approved snapshots are implemented. `ContentRepository` and `LocalContentRepository` isolate storage mechanics. A first Compose content-management screen now supports JSON paste and Android document-picker import, strict validation, draft staging, draft-to-review, diff summary, fingerprint-gated approval, staged-revision selection, approved-revision history, and confirmed rollback. Pending batch pointers survive screen recreation. File reads are bounded to 5 MiB before JSON parsing. The approved package is displayed separately, and sample home-screen content is deliberately unchanged. Validator and codec round-trip/rejection JUnit tests are authored but not executed; Android instrumentation coverage for store lifecycle, immutability, fingerprint freshness, approval, and rollback is authored but not executed.
- Full Arabic bodies, virtues, and references from the original submission are not yet present in structured records. Preserve source text exactly when transcribing; do not infer missing text.
- Religious text and attributions remain user-submitted/unverified until independently reviewed.
- Resubmitted batches must be new revisions with a diff; never overwrite historical content or user-owned state.
- Seed content and user-owned state are separate. Progress, overrides, favorites, notes, sessions, and ordering must survive seed updates.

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
1. Audit validator coverage against the complete JSON Schema contract and add local store recovery edge-case tests.
2. Add detailed field-level diff drill-down and improve revision-history ordering/metadata; extend file import to XLSX only after secure parsing is designed.
3. Transcribe the original batch exactly, then connect approved repository content to the home screen while preserving user-owned state.
3. Transcribe the original first batch fully from its exact source; do not reconstruct missing text.
4. Migrate UI away from hard-coded sample data while preserving progress and overrides.
5. Implement real categories and durable counter sessions.
6. Keep builds/tests deferred until a user-approved validation checkpoint.

## Change history
- 2026-12-04: Android Compose prototype, basic Glance widget, version 0.2.0-dev/build 2.
- 2026-12-04: Verified successful Android Debug CI run #9 on commit 2385bbe (historical).
- 2026-12-04: Counter/repetition domain rules, JUnit coverage (not run), persisted sample category override UI, item override reset, manual-only build trigger; build 5.
- 2026-12-04: First content manifest, schema v1, lifecycle policy, typed Kotlin models, JSON codec, strict schema-v1 structural validator, atomic local package store, ContentRepository abstraction/adapter, Compose JSON import/review/approval screen, pending-review pointer persistence, stable-ID diff/review fingerprint, approval/rollback, and diff/validator/codec/store tests authored. No build/test execution; version/build unchanged.

## NEXT SESSION HANDOVER
- Review first: `PROJECT_STATE.md`, `docs/HANDOVER.md`, `docs/DECISIONS.md`, content schema/policy, `ContentModels.kt`, `CounterRules.kt`, and `MainActivity.kt`.
- Current code still uses hard-coded demonstration content; no runtime content integration is claimed.
- No build or tests were run for this content foundation.
- Exact next action: add file-based import and staged revision history/rollback controls; then transcribe the exact original user batch before replacing demo content. Keep counters and user overrides isolated.
- Never overwrite user-owned counter progress or settings during content refresh.
- Final visual work requires design approval; final project acceptance requires **اعتمد**.
