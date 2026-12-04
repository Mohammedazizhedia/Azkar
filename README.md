# Azkar — Android

**BFB.AI | Android-first foundation**

This repository contains the initial Android-only foundation for Azkar. It is a bootstrap build, not the complete application. Product requirements and planned modules are tracked in `PROJECT_STATE.md` and `ROADMAP.md`.

## Current scope
- Native Android app: Kotlin + Jetpack Compose.
- Arabic-first starter screen with RTL support.
- No Google services or analytics are included.
- Android build workflow via GitHub Actions.

## Build
The GitHub Actions workflow is available at **Actions → Android Build**. It builds a debug APK and uploads it as an artifact.

Local prerequisites:
- JDK 17
- Android SDK 35
- Gradle 8.9

Run:
```bash
gradle --version
gradle :androidApp:assembleDebug
```

## Version
- Version: `0.1.0`
- Build number: `1`
- Application ID: `ai.bfb.azkar`

## Important
This is the project bootstrap only. Prayer times, Quran, adhkar database, widgets, synchronization, encryption, import/export, and the full design system remain planned work and must not be represented as implemented.

## Active design documents
- Screen and widget specification: [`docs/STAGE_03_SCREEN_DESIGN.md`](docs/STAGE_03_SCREEN_DESIGN.md)
- Detailed responsive wireframes and interaction blueprint: [`docs/STAGE_03_WIREFRAMES.md`](docs/STAGE_03_WIREFRAMES.md)
- Brand proposal and 16 retained theme directions: [`docs/BRAND_IDENTITY_PROPOSAL.md`](docs/BRAND_IDENTITY_PROPOSAL.md)
