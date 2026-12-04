AZKAR — SESSION HANDOVER

Project Identity

- Name: Azkar
- Organization: BFB.AI
- Repository: https://github.com/Mohammedazizhedia/Azkar
- Initial Version: 0.1.0
- Build Number: 1

Purpose

This document transfers project context between ChatGPT sessions and prevents repeated planning, lost decisions, or accidental removal of approved requirements.

Mandatory Start-of-Session Procedure

Before making changes:

1. Read "PROJECT_STATE.md".
2. Read this file.
3. Read "ROADMAP.md".
4. Read "docs/DECISIONS.md".
5. Inspect the latest GitHub commit.
6. Inspect the actual source tree.
7. Compare documented progress with actual implementation.

Do not assume that previous plans were implemented.

Approved Decisions

- Native Android using Kotlin and Jetpack Compose.
- Native HarmonyOS using ArkTS and ArkUI.
- No Google services or SDKs.
- Offline-first design.
- Privacy-first architecture.
- Independent settings engine.
- Final UI implementation requires user approval.
- No approved feature may be removed without permission.

Current Verified Position

The project is at Bootstrap / Planning.

The requirements have been documented, but repository implementation, source files, builds, and tests must be independently verified.

Mandatory End-of-Session Procedure

After every implementation batch:

1. Update "PROJECT_STATE.md".
2. Update "CHANGELOG.md".
3. Update "ROADMAP.md".
4. Update "VERSION" and "BUILD_NUMBER" when applicable.
5. Update "docs/DECISIONS.md" if a decision changes.
6. Update this handover file.
7. Record created, modified, and deleted files.
8. Record tests and actual results.
9. Record commit SHA and Push status.
10. State the next exact action.

Session Record

- Date: 2026-12-04
- Phase: Bootstrap
- Verified implementation: Not yet established
- GitHub commit: Not yet verified
- Build status: Not yet verified
- Next action: Verify repository access and establish initial documentation.

Critical Rule

Never claim that a commit, push, build, test, or release succeeded unless its result has been verified.
