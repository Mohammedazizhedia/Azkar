# Handover — Azkar

## Repository
- Repository: https://github.com/Mohammedazizhedia/Azkar
- Visibility: Private
- Branch: `main`
- Current product version: `0.2.0-dev`
- Current build number / Android versionCode: `5`

## Verified build evidence
- Earlier GitHub Actions Android Build run #9 succeeded on commit `2385bbe3b8b5361cef79218bdcf324c9e8bece49`.
- Artifact: `azkar-debug-apk` (17,588,373 bytes).
- GitHub-reported artifact SHA-256: `94d47266954168cab3ff1a02df6f368604481cecca59df78d20e95362596adbc`.
- Run URL: https://github.com/Mohammedazizhedia/Azkar/actions/runs/47345148066
- This is historical evidence for that commit, not proof that the current HEAD was built.

## Current implementation facts
- Android Kotlin + Jetpack Compose project; namespace/applicationId `ai.bfb.azkar`.
- Debug build adds `.debug` to applicationId and `-debug` to versionName.
- Android build workflow is manual-only while feature work continues.
- Release signing is configured in Gradle/workflow but a new signed Release validation and update-over-install test remain pending.
- The UI still uses hard-coded demonstration adhkar in `MainActivity.kt`; it is not yet loading the user's content package.
- Four themes exist in the prototype; at least eight and a complete design system are still required.
- Glance widget is a basic foundation, not Widget Studio.
- HarmonyOS native implementation is not present in the current Android project.

## Current content foundation (2026-12-04)
- `docs/content/SEED_BATCH_01.md` inventories 24 morning and 22 evening placements with stable placement IDs and initial targets.
- `docs/content/CONTENT_SCHEMA_V1.schema.json` defines the versioned package shape, canonical dhikr records, collection placements, count options, provenance, and editorial status.
- `docs/content/CONTENT_LIFECYCLE.md` defines revisioning, diff classification, approval, rollback, and user-state isolation.
- The schema and policy are repository documentation/contracts only. Runtime loading, validation, import preview, diff approval, rollback, and app integration are not implemented.
- The complete Arabic bodies/virtues/references from the original user submission have not yet been transcribed into structured records. Do not reconstruct them from memory or invent omitted text.
- User resubmissions must create a new batch revision and a reviewable diff; never overwrite historical source material.
- Keep progress, count overrides, favorites, notes, sessions, and custom ordering outside seed content.

## Open issues
1. Implement runtime content models, repository, and schema validation.
2. Transcribe the user's first batch fully from its original message/source; preserve exact wording and mark religious attributions unverified until reviewed.
3. Implement revision-aware import preview/diff/approval/rollback and preserve user-owned state.
4. Replace sample category data with real editable groups/categories and stable IDs.
5. Persist counter sessions and implement completion hiding, 10-second Undo, 30-day trash for manual deletion, and recovery.
6. Unit tests exist but have not been executed; run them at a planned validation checkpoint.
7. Signed Release is configured but unvalidated. Do not promise update-over-install until package ID and signing certificate match are proven.

## Latest implementation baseline
- Counter rules live in `androidApp/src/main/java/ai/bfb/azkar/domain/CounterRules.kt`.
- Counter and repetition inheritance tests live in `androidApp/src/test/java/ai/bfb/azkar/domain/CounterRulesTest.kt`.
- Current UI and sample content are in `androidApp/src/main/java/ai/bfb/azkar/MainActivity.kt`.
- Build metadata is centralized in root `VERSION` and `BUILD_NUMBER`.
- The last implementation milestone remains commit `b1a1162d7b6689a2d348245a8442f0f6c0778235`; subsequent commits in this batch are documentation/content-contract commits.

## Next execution
1. Implement typed Kotlin content models that mirror schema v1, with explicit count options and source provenance.
2. Add a local content repository and safe content/user-data separation.
3. Add revision-aware diff/approval/rollback before allowing resubmissions to update published content.
4. Then migrate the UI from hard-coded sample records to repository data.
5. Continue with real categories and persistent sessions; keep APK/CI builds manual-only until the user requests a checkpoint.

## Session rules
- Read `PROJECT_STATE.md` and this file first.
- Treat code and successful CI/device evidence as truth; roadmap checkboxes are not proof.
- Preserve every approved requirement. Do not remove scope without explicit user approval.
- Final visual implementation requires user approval; final project acceptance requires the user to say **اعتمد**.
- Do not run APK builds/tests until the user requests a validation checkpoint; do not commit signing secrets.
