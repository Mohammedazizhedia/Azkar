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
Android UI prototype is active; final visual identity and UI remain unapproved. Current execution focus is real category/group management, persistent counter sessions, and safe completion/undo/recovery. Counter and repetition inheritance foundations are implemented, but UI currently demonstrates only one sample category. Build/signing validation is intentionally deferred while feature development continues.

## Latest verified repository and CI facts
- Latest implementation commit: `b1a1162d7b6689a2d348245a8442f0f6c0778235` (counter progress protection and persisted global repetition default).
- Documentation reconciliation commits: `2c42f2e40dacd831a978b69659e15499088344f9` (DECISIONS), `14097563930ae97d118f1033535bff1cb9d91ef5` (ROADMAP), `f4b29077660ec66b260af8a8f3b932727d6caaaa` (CHANGELOG), `89afd8ceeba1698408d3cac2ed1aa51476d2dc37` (HANDOVER).
- Android Build workflow run #9 on implementation commit `2385bbe...` completed successfully.
- Artifact: `azkar-debug-apk`, 17,588,373 bytes.
- GitHub-reported artifact SHA-256: `94d47266954168cab3ff1a02df6f368604481cecca59df78d20e95362596adbc`.
- CI run: https://github.com/Mohammedazizhedia/Azkar/actions/runs/47345148066
- User previously reported successful installation and launch on Huawei MatePad Air 2023. This is user-reported device evidence; no Samsung S25 Ultra test has been verified in this repository session.

## Last completed implementation work
- Arabic Jetpack Compose demonstration home screen.
- Sample dhikr cards with text, virtue/source placeholders, progress, increment/decrement, and target editing.
- Prototype behavior preserves completed count when the target changes.
- Global default repetition and per-dhikr override prototype.
- Four appearance palettes and font scaling controls.
- Basic Android Glance widget receiver and content.

## What is not complete
- Final approved brand identity and screen designs; current four themes are prototype presets, not the required final theme library.
- Full verified adhkar database and user Excel import.
- Complete global → category → individual repetition inheritance.
- Full session persistence/recovery, undo/trash, Focus/Eyes-free and related counter requirements.
- Widget Studio, expandable widget template library, Universal Widget Actions, and native HarmonyOS widgets.
- Daily plan, dashboard, prayer times, qibla, Hijri calendar, offline Quran/tafsir/recitation.
- Backup, sync channels, encryption, professional intelligence additions, security review, and full test suite.
- HarmonyOS native app implementation is not present in the current Android project.

## Current Android build configuration facts
- namespace/applicationId: `ai.bfb.azkar`.
- Debug adds applicationId suffix `.debug` and versionName suffix `-debug`.
- Android build workflow is manual-only (`workflow_dispatch`) while feature development continues. It builds Debug and signed Release using repository secrets when explicitly started; signed Release has not yet been validated by a new CI run.
- Release build/signing is configured in Gradle and GitHub Actions, but a signed Release artifact has not yet been validated by CI.
- User has configured repository signing secrets. Release signing has not yet been verified by a CI build; update-over-install is not guaranteed until package/certificate compatibility is tested.
- Do not change applicationId or signing identity without inspection and appropriate user approval.
- Do not commit keystores, passwords, or signing secrets.

## Latest repository synchronization
- Updated: `PROJECT_STATE.md`, `docs/HANDOVER.md`, `ROADMAP.md`, `CHANGELOG.md`, `docs/DECISIONS.md`, `docs/RELEASE_HISTORY.md`, and `BUILD_NUMBER`.
- Application code and Android build workflow were changed in this development batch.
- No files deleted; no secrets or keystore files committed.
- Product version remains `0.2.0-dev`; build number / Android versionCode is `5`.
- Android build workflow is manual-only; no build or test run was started for the latest changes.

## Known issues / open questions
1. Replace the single demonstration category with actual editable groups/categories and stable category IDs.
2. Persist counter sessions and implement completion hiding, 10-second Undo, 30-day trash for manual deletion, and recovery.
3. Expand unit tests to cover settings persistence and category/item inheritance integration; execute tests at a planned checkpoint.
4. Validate signed Release and update-over-install only after user requests a build and package/certificate compatibility is established.
5. Clarify the three expected downloadable outputs from the earlier HubSync comparison when that delivery stage is reached.
7. Review repository history and workflow permissions before any future code/workflow change.

## User-approved product and engineering constraints
- Preserve all requirements from the master execution prompt and previously approved v5.0 scope; do not drop features to simplify delivery.
- Android and HarmonyOS are both in scope and should be developed in parallel with native platform implementations.
- Mode A: no Google Services/SDK in the app.
- Spiritual Futurism; Azkar identity independent of SuperHub; no DejaVu Sans.
- Do not begin final visual implementation before user design approval.
- Final acceptance only after the user says **اعتمد**.
- Preserve counter progress when target changes.
- All six professional additions remain in scope: Azkar Intelligence, Smart Counter Recovery, Universal Widget Actions, Content Integrity Center, local Design Presets Marketplace, Device Compatibility Engine.
- Keep repository private unless the user explicitly requests otherwise.

## Last commit and branch
- Latest implementation commit: `e47bfe05931a6f8d0e534e679313c58d6f5f3fbf`.
- Latest documentation commit before this state-file update: `89afd8ceeba1698408d3cac2ed1aa51476d2dc37`.
- Branch: `main`.

## Next execution step
Implement real editable category/group data and persistent counter sessions. Keep Android builds manual-only and do not start them until the user requests a build or approves a validation checkpoint.

## Change history
- 2026-12-04: Android Compose prototype, basic Glance widget, version 0.2.0-dev/build 2.
- 2026-12-04: Verified successful Android Debug CI run #9 on commit 2385bbe.
- 2026-12-04: Added counter/repetition domain rules, JUnit test coverage, persisted sample category override UI, item override reset, and manual-only build trigger. Build number 5; build/test validation deferred.

## NEXT SESSION HANDOVER
- **Last point reached:** GitHub private repository access is working; the master execution prompt is now reflected in the project records.
- **Last batch completed:** Implemented counter/repetition domain rules, persisted sample-category override UI, per-item reset-to-inherited behavior, and disabled automatic build triggers; synchronized project documentation.
- **Not completed:** Real group/category management, persistent sessions/recovery, full undo/trash, verified content database/Excel import, final design approval, signed Release validation, HarmonyOS native app, and wider product roadmap.
- **Review first:** `PROJECT_STATE.md`, `docs/HANDOVER.md`, `CounterRules.kt`, `CounterRulesTest.kt`, `MainActivity.kt`, and `.github/workflows/build-android.yml`.
- **Tests required:** Unit tests exist but have not been executed; run them at a planned checkpoint. Do not start APK build unless requested.
- **Next exact action:** Implement editable group/category data and persistent counter sessions before moving to completion/undo/recovery.low change.
- **Warnings:** Current Debug applicationId has `.debug`; Debug-only workflow; no stable signing key verified; do not promise update-over-install yet. Do not change applicationId or commit signing secrets. Final UI requires user approval and final acceptance requires **اعتمد**.


## Latest code batch — 2026-12-04
- Added pure Kotlin domain rules for counter state and repetition inheritance (item override > category override > global default).
- Added persisted category-level repetition override for the current sample category, with reset-to-global support.
- Added per-item override reset so the item returns to its category/global inherited value.
- Changed Android build workflow to manual-only to prevent pushes during feature development from automatically starting builds.
- Added JUnit tests covering target changes, over-target progress, decrement behavior, inheritance precedence, and preserving overrides when the global value changes.
- Integrated domain counter rules into the Compose screen and made the persisted global default the fallback for items without a stored target.
- Commits: `bb023589ca20956dbd8eb9bfc52dc87ba051b966`, `884cdd4b67b183361f0838152e13cf3a63e285e7`, `3ef1b395bd5ecc3ac2b316f8155575c0927a37ed`, `a881e61444bb80d46c25f8df485fd0bae6a3f110`, `598137350df6867d360cce6bcb9ffd75da322540`, `b1a1162d7b6689a2d348245a8442f0f6c0778235`.
- Build number advanced to 5; product version remains 0.2.0-dev.
- CI/build intentionally not run at the user's request; compile/test validation remains pending.

## Prior code batch — 2026-12-04
- Fixed counter increment behavior so reducing a target below completed progress cannot cause the next increment to reduce saved progress.
- Persisted the global repetition default in SharedPreferences.
- Commit: `e47bfe05931a6f8d0e534e679313c58d6f5f3fbf`.


## Content intake — batch 1 (2026-12-04)
- Captured the user's first adhkar batch as a repository manifest at `docs/content/SEED_BATCH_01.md`.
- Inventory: 24 morning entries + 22 evening entries = 46 session entries.
- Initial targets recorded, including explicit alternatives (10/100) and post-Fajr timing.
- This is an intake manifest only: full Arabic bodies, virtues, and references still require structured transcription; hadith/content verification is not complete.
- No APK build or tests were run. Product version and build number are unchanged.
