PROJECT STATE — AZKAR

Project: Azkar
Organization: BFB.AI
Repository: Mohammedazizhedia/Azkar
Current Version: 0.1.0
Build Number: 1
Project Phase: Bootstrap
Last Verified: 2026-12-04

1. Current Status

The project is in its initial bootstrap and specification phase.

The product vision, platform strategy, major features, security requirements, design direction, and continuity rules have been agreed upon.

Important: Documentation and approved requirements do not mean implementation is complete.

2. Platform Strategy

Android

- Kotlin
- Jetpack Compose
- Glance

HarmonyOS

- ArkTS
- ArkUI
- Native HAP application

Shared

- Shared business logic where technically appropriate.
- Shared schemas and compatible tests.

3. Approved Core Requirements

- Offline-first architecture.
- No Google services or SDKs.
- Arabic and English support.
- RTL and LTR layouts.
- Quran and Adhkar offline support.
- Prayer times and Qibla.
- Advanced counters and session recovery.
- Customizable categories and content.
- Expandable widgets and Widget Studio.
- Daily, weekly, monthly, and yearly dashboard.
- Encrypted backup and synchronization.
- Optional app lock.
- Privacy-first architecture.

4. Approved Advanced Features

1. Azkar Intelligence.
2. Smart Counter Recovery.
3. Universal Widget Actions.
4. Content Integrity Center.
5. Local Design Presets Marketplace.
6. Device Compatibility Engine.

5. Implementation Status

Component| Status
Product requirements| Agreed
Platform architecture| Agreed
Visual identity direction| Agreed
Final UI approval| Pending
Android source code| Not verified
HarmonyOS source code| Not verified
Shared modules| Not verified
Database implementation| Not verified
Import/export| Not verified
Synchronization| Not verified
Security implementation| Not verified
Automated tests| Not verified
Android build| Not verified
HarmonyOS build| Not verified

6. Design Approval Gate

Do not start final production UI implementation before the user approves the visual design.

Required design deliverables:

- At least 16 screen mockups.
- Light and dark themes.
- RTL and LTR.
- Loading, empty, error, and success states.
- Accessibility and contrast review.

7. Security Requirements

- Encrypted local storage.
- Android Keystore / HarmonyOS HUKS integration.
- AES-256-GCM encrypted backups.
- Secure synchronization.
- No analytics or advertising trackers.
- Security documentation and threat modeling.
- Dependency and source-code security checks.

8. Versioning

- Initial version: 0.1.0
- Initial build number: 1
- Semantic Versioning required.
- Keep Android and HarmonyOS version metadata synchronized.
- Never reuse a released build number.

9. Current Blockers

- GitHub repository access must be verified.
- Initial repository files must be committed.
- Actual source-code structure has not yet been inspected.
- Implementation and CI status remain unverified.

10. Next Actions

1. Verify repository access and default branch.
2. Establish project documentation files.
3. Inspect the repository and latest commit.
4. Create the initial architecture.
5. Prepare the visual design preview.
6. Obtain user approval before final UI implementation.

11. Execution Rule

Update this file after every meaningful implementation batch.

Never mark a feature as completed without evidence from source code, tests, or a verified build.

Source of truth: GitHub repository and verified commit history.
