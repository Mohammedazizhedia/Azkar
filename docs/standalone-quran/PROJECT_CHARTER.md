# Azkar Quran — Replacement Reader and Standalone Build Charter

## Product decision
Build the next-generation Quran/Mushaf experience as the future replacement for the current Quran reader inside Azkar. The same Quran implementation must also be buildable as a separate installable APK on demand. The standalone build is a testing/distribution option, not a separate product that stays disconnected from Azkar.

## Delivery architecture
- Develop on `standalone-quran-app` while preserving current `main` unchanged until the replacement passes its gates.
- Structure the Quran implementation as a reusable, independently buildable feature/core (Quran domain, data, UI and resources) with two host paths:
  1. Azkar host: integrates the new reader into the existing app and its daily plan.
  2. Standalone host: a lightweight separate Android application with its own application ID, launcher identity and independent build task.
- Prefer shared Quran implementation and shared Quran data contracts over two diverging copies. The standalone host must not require the Azkar app to be installed or running.
- Keep the existing Azkar reader available as a fallback until the new reader passes acceptance. Do not delete or overwrite it early.
- Merge the completed replacement into `main) only after the full quality gate and explicit user approval. Until then, no changes to `main`.
- Verify the proposed standalone application ID (initial candidate: `ai.bfb.azkar.quran`) before implementation.

## Required Azkar integration
The integrated replacement must preserve **all existing Mushaf capabilities and behavior**, not merely the visible reader screen. Audit and carry forward the current reader's data, navigation, study, audio, sharing, downloads, settings, and offline features, fixing known defects rather than preserving broken behavior.
- Apply the Azkar daily plan to the new Mushaf: reading goals/routines, progress, scheduled targets and completion state must integrate with the existing daily plan without duplicate or disconnected Quran plans.
- Preserve Azkar navigation, lifecycle, design system, settings conventions and relevant existing user data. Plan a safe migration for bookmarks, last position, reading progress, notes and preferences.
- Keep Azkar-specific daily plan and interoperability adapters outside the reusable Quran core where practical, but deliver them as part of the integrated replacement.
- No parallel permanent reader experiences after acceptance: the new implementation becomes the default/current Mushaf; the old reader is retained only as a rollback path until stability is proven.

## Standalone APK requirements
- Separate application ID, app name/icon, storage namespace, preferences, database, notifications/workers where needed, and version/build identity.
- Can compile, install, launch, and operate without the Azkar application.
- Includes the same core Mushaf capabilities as the integrated version. Host-specific Azkar daily-plan features are replaced in standalone by an equivalent Quran-only reading-plan surface, while the integrated host uses the real Azkar daily plan.
- Provide a dedicated Gradle task/build variant for standalone APK. Do not build it unless explicitly requested.

## Compatibility and platform
- Reuse Azkar family visual language: emerald, matte dark, restrained gold, ivory/page paper, Arabic typography, RTL and matching interaction patterns.
- Android phones and tablets, portrait/landscape, light/dark, offline-first, no Google services.
- Primary device acceptance: Huawei MatePad 2023 / HarmonyOS 4.2.

## Product scope — preserve and extend
Port/adapt every proven current Mushaf capability, including:
- Quran text and verified 604-page Madinah Mushaf; Hafs 'an Asim; page/surah/juz/hizb navigation, search, last position, bookmarks, progress, khatma and reading goals.
- Pages and Text readers; normal/expanded/focus viewport stages; traditional ornament mode and optional 3D style; frame, ornaments, page medallions, surah heading and footer metadata; font/contrast/reading controls.
- Ayah selection, multi-ayah share, text/image share templates and preview, notes/reflections, word actions, tafsir panel, difficult-word meanings and tajweed layers.
- Recitation library, reciter/riwayah catalog, playback, ayah timing, downloads, offline playback, queues, repeat and memorization workflows.
- Tafsir and Quran sciences: al-Muyassar, al-Sa'di, al-Baghawi, al-Tabari, distinct Ibn Kathir editions where licensing and provenance are verified; translations, word meanings/roots, grammar/i'rab, asbab al-nuzul, similar verses and approved study resources.
- Signed content catalog, download center, package verification, checksums, progress/retry/resume/cancel, storage management, offline install/remove and source/version/license display.
- Daily plan integration, reading reminders, khatma, search, bookmarks, notes, accessibility, responsive study layouts and robust loading/error/empty states.
- Evaluate distinctive extensions only after source, licensing, accuracy and offline policy checks.

## Content and trust rules
- Quran text, ayah boundaries, page mapping and canonical ordering are immutable and source-pinned.
- Optional datasets remain isolated by content type, edition, language, source, version, license and checksum.
- No fabricated tafsir, attribution, recitation, timing, virtue or metadata.
- Distinguish bundled, downloadable, synced-online and external-link content.
- Do not redistribute datasets or audio unless the applicable license permits it.

## Quality gates
- Source/dependency audit and complete feature parity matrix before porting.
- Data audit: 114 surahs, 6,236 ayahs, 604 pages, ordering/mapping and source integrity.
- Package audit: metadata, coverage, hash, license, install/remove, offline behavior and interrupted-download recovery.
- Integration audit: daily plan, existing Azkar navigation/settings, user-data migration and rollback.
- UI audit: phone/tablet, portrait/landscape, light/dark, RTL, large text, accessibility, safe areas, no clipping/overlap.
- Functional audit: navigation, selection, audio, study panels, search, bookmarks, notes, share, downloads and offline launch.
- CI: compile both hosts, unit tests, lint, source validation, dependency/license checks.
- No APK or emulator unless explicitly requested. A feature is not done until acceptance evidence is recorded.

## Definition of done
One canonical Quran implementation that replaces the current Azkar Mushaf after approval, retains all current Mushaf features, adds approved new features, integrates fully with the Azkar daily plan, migrates existing user data safely, and can independently produce a standalone APK on demand. The old reader remains a rollback option until the replacement is accepted and stable.
