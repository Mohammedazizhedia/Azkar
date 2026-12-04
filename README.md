# Azkar — Android

**BFB.AI | Android Native foundation**

Azkar is an Arabic-first adhkar application under active development. The repository contains a working Android foundation and selected content/counter workflows; it is **not yet the complete product**. Engineering status and remaining scope are tracked in the project documents below.

## Current implementation

- Kotlin + Jetpack Compose Android app; application ID: ai.bfb.azkar.
- Arabic-first RTL home with morning, evening, after-prayer, and general collection filters.
- Versioned JSON content package flow: draft staging, review, diff preview, approval, approved history, and rollback.
- Approved local content takes precedence; bundled first-batch DRAFT is a clearly labelled fallback until an approved package exists.
- Repetition inheritance foundation (global/category/item), editable targets, and user-selectable count alternatives where the package policy permits.
- Counter progress persisted through a backward-compatible repository using existing preference keys.
- Current-progress statistics by dhikr and collection.
- Typed settings model and backward-compatible SharedPreferences adapter; only the currently exposed subset is wired to the UI.
- Basic Android Glance widget foundation; full Widget Studio is not implemented.

## Current limitations

- The 47 canonical records / 46 placements in batch 1 remain unverified DRAFT content; religious wording, virtues, references, and grading require editorial review.
- The full 16-theme library, Light/Dark/System appearance variants, final visual identity, and selected bilingual launcher icon asset are not yet implemented/approved.
- A basic resumable Focus Mode and active-session persistence are implemented. Eyes-free/one-handed interaction, completion hide/advance/undo, 30-day trash, favorites, notes, custom collections, and Excel import remain open.
- Daily/historical analytics, widget studio, prayer utilities, offline Quran/recitation, backup/sync/encryption, and native HarmonyOS app are not complete.
- Automated tests are authored in several areas but have not yet been executed for the latest implementation. Do not treat earlier CI runs as proof for current HEAD.

## Project status and continuity

- [PROJECT_STATE.md](PROJECT_STATE.md) — current implementation facts and open issues.
- [ROADMAP.md](ROADMAP.md) — staged product plan and acceptance gates.
- [docs/HANDOVER.md](docs/HANDOVER.md) — continuation instructions and latest implementation baseline.
- [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) — architecture and persistence boundaries.
- [docs/TEST_PLAN.md](docs/TEST_PLAN.md) — unit, instrumentation, UI, migration, device, and release verification plan.
- [docs/DECISIONS.md](docs/DECISIONS.md) — product and engineering decisions.
- [docs/STAGE_03_SCREEN_DESIGN.md](docs/STAGE_03_SCREEN_DESIGN.md) and [docs/STAGE_03_WIREFRAMES.md](docs/STAGE_03_WIREFRAMES.md) — screen and widget design baseline.
- [docs/BRAND_IDENTITY_PROPOSAL.md](docs/BRAND_IDENTITY_PROPOSAL.md) — Spiritual Futurism proposal and all 16 retained theme directions.

## Build and release

GitHub Actions → **Android Build** provides the Debug and signed Release build workflow. The final build is gated to the final commit message containing [build]; manual dispatch remains configured.

Local prerequisites:
- JDK 17
- Android SDK 35
- Gradle wrapper in the repository

The release keystore and passwords are supplied through GitHub Secrets/environment variables. Never commit signing material. Do not uninstall the existing app to work around a signing mismatch; verify certificate continuity and update-over-install first.

## Version

- Version: 0.2.0-dev
- Build number / Android versionCode: 5
- Application ID: ai.bfb.azkar

- Persistent favorites with a dedicated user-library store and favorites collection filter.

- Per-dhikr personal notes stored locally in a separate user-notes store; application-level encryption is not yet implemented.

- Focus Mode now records completed session summaries and provides basic today/seven-day activity analytics; streaks, heatmaps, and daily-plan analytics remain future work.

- Configurable list completion behavior: keep visible, hide with 10-second Undo, or advance with 10-second Undo; Focus Mode uses manual navigation.
